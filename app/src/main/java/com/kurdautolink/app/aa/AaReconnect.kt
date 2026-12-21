package com.kurdautolink.app.aa

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeoutOrNull
import com.kurdautolink.app.core.BridgeMetrics
import android.os.SystemClock

/**
 * Coordinates the Android Auto connection loop with exponential-style backoff on failures
 * and a conflated wakeup signal so callers can trigger an immediate retry without queuing duplicates.
 */
internal class AaReconnect {
    // CONFLATED drops redundant signals while a retry or wait is already pending.
    private val wakeups = Channel<Unit>(Channel.CONFLATED)

    /** Signals the reconnect loop to wake immediately and run the next attempt. */
    fun wake() { wakeups.trySend(Unit) }

    /**
     * Repeatedly invokes [attempt] until the coroutine is cancelled, backing off along [RETRY_MS]
     * after failures and waiting 3 seconds between healthy checks after a successful connection.
     */
    suspend fun run(attempt: suspend () -> Boolean) {
        var failures = 0
        while (currentCoroutineContext().isActive) {
            // A wake posted before this iteration began is stale. Drop it so a previous
            // transport event cannot cause an immediate duplicate attempt after recovery.
            while (wakeups.tryReceive().isSuccess) { }
            // A transport callback can fail while a socket or Wi-Fi group is being replaced.
            // Treat that single failure like a failed connection and keep the recovery loop
            // alive. Cancellation still propagates so shutdown remains immediate.
            var timedOut = false
            var exception = false
            val attemptStarted = SystemClock.elapsedRealtime()
            val connected = try {
                val result: Boolean? = withTimeoutOrNull(ATTEMPT_TIMEOUT_MS) { attempt() }
                if (result == null) {
                    timedOut = true
                    false
                } else result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                exception = true
                false
            }
            BridgeMetrics.reconnectAttempt(connected, timedOut, SystemClock.elapsedRealtime() - attemptStarted, exception)
            val wait = if (connected) {
                failures = 0
                3000L
            } else {
                RETRY_MS[failures].also { failures = minOf(failures + 1, RETRY_MS.lastIndex) }
            }
            val interruptedByWake = withTimeoutOrNull(wait) {
                wakeups.receive()
                // Drain any wakeup posted concurrently with receive() before looping.
                while (wakeups.tryReceive().isSuccess) { }
                true
            } ?: false
            BridgeMetrics.reconnectWait(wait, interruptedByWake)
        }
    }

    private companion object {
        const val ATTEMPT_TIMEOUT_MS = 8_000L
        val RETRY_MS = longArrayOf(250, 500, 1000, 3000)
    }
}



