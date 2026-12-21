package com.kurdautolink.app.core

import android.os.SystemClock
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Process-local counters for the genuine Android Auto bridge.
 *
 * These values are diagnostic evidence only. They are reset when the process starts and are
 * intentionally kept on-device. They help separate transport, codec, and head-unit limits.
 */
object BridgeMetrics {
    private val startedAt = AtomicLong(0L)
    private val aaFrames = AtomicLong(0L)
    private val aaRenderedFrames = AtomicLong(0L)
    private val aaDroppedFrames = AtomicLong(0L)
    private val directFrames = AtomicLong(0L)
    private val directKeyframes = AtomicLong(0L)
    private val carFrames = AtomicLong(0L)
    private val carDroppedFrames = AtomicLong(0L)
    private val touchEvents = AtomicLong(0L)
    private val touchLatencyTotalUs = AtomicLong(0L)
    private val audioBytes = AtomicLong(0L)
    private val audioQueuePeakMs = AtomicLong(0L)
    private val audioWriteMaxMs = AtomicLong(0L)
    private val audioWriteTotalMs = AtomicLong(0L)
    private val audioWriteCount = AtomicLong(0L)
    private val aaFrameTimes = AtomicLong(0L)
    private val aaFpsMilli = AtomicLong(0L)
    private val aaLateFrames = AtomicLong(0L)
    private val touchDispatchTotalUs = AtomicLong(0L)
    private val touchDispatchMaxUs = AtomicLong(0L)
    private val touchDispatchCount = AtomicLong(0L)
    private val reconnectAttempts = AtomicLong(0L)
    private val reconnectSuccesses = AtomicLong(0L)
    private val reconnectFailures = AtomicLong(0L)
    private val reconnectTimeouts = AtomicLong(0L)
    private val reconnectConsecutiveFailures = AtomicLong(0L)
    private val reconnectMaxConsecutiveFailures = AtomicLong(0L)
    private val reconnectLastAttemptMs = AtomicLong(0L)
    private val reconnectTotalAttemptMs = AtomicLong(0L)
    private val reconnectMaxAttemptMs = AtomicLong(0L)
    private val reconnectExceptions = AtomicLong(0L)
    private val reconnectRefusals = AtomicLong(0L)
    private val reconnectEpisodeStartedAt = AtomicLong(0L)
    private val reconnectLastRecoveryMs = AtomicLong(0L)
    private val reconnectTotalRecoveryMs = AtomicLong(0L)
    private val reconnectMaxRecoveryMs = AtomicLong(0L)
    private val reconnectEpisodeCount = AtomicLong(0L)
    private val reconnectHealthyChecks = AtomicLong(0L)
    private val reconnectMaxHealthyChecks = AtomicLong(0L)
    private val reconnectLastWaitMs = AtomicLong(0L)
    private val reconnectTotalWaitMs = AtomicLong(0L)
    private val reconnectMaxWaitMs = AtomicLong(0L)
    private val reconnectWakeInterrupts = AtomicLong(0L)
    private val connectionCount = AtomicLong(0L)
    private val totalConnectionMs = AtomicLong(0L)
    private val shortestConnectionMs = AtomicLong(Long.MAX_VALUE)
    private val longestConnectionMs = AtomicLong(0L)
    private val lastConnectionMs = AtomicLong(0L)
    private val aaSize = AtomicReference<Pair<Int, Int>?>(null)
    private val carSize = AtomicReference<Pair<Int, Int>?>(null)
    private val mode = AtomicReference("idle")
    private val reconnectLastOutcome = AtomicReference("none")

    fun connectionStarted() {
        startedAt.set(SystemClock.elapsedRealtime())
        connectionCount.incrementAndGet()
        mode.set("connected")
    }

    fun connectionEnded() {
        val start = startedAt.getAndSet(0L)
        if (start > 0L) {
            val duration = (SystemClock.elapsedRealtime() - start).coerceAtLeast(0L)
            lastConnectionMs.set(duration)
            totalConnectionMs.addAndGet(duration)
            shortestConnectionMs.updateAndGet { minOf(it, duration) }
            longestConnectionMs.updateAndGet { maxOf(it, duration) }
        }
        mode.set("idle")
    }

    fun aaNegotiated(width: Int, height: Int) { aaSize.set(width to height) }
    fun carNegotiated(width: Int, height: Int) { carSize.set(width to height) }
    fun setMode(value: String) { mode.set(value) }
    fun aaFrame(presentationUs: Long? = null) {
        aaFrames.incrementAndGet()
        val now = SystemClock.elapsedRealtimeNanos()
        val previous = aaFrameTimes.getAndSet(now)
        if (previous > 0L) {
            val intervalNs = now - previous
            if (intervalNs > 25_000_000L) aaLateFrames.incrementAndGet()
            if (intervalNs in 1_000_000L..200_000_000L) aaFpsMilli.set(1_000_000_000_000L / intervalNs)
        }
    }
    fun aaRendered() { aaRenderedFrames.incrementAndGet() }
    fun aaDropped() { aaDroppedFrames.incrementAndGet() }
    fun directFrame(key: Boolean) {
        directFrames.incrementAndGet()
        if (key) directKeyframes.incrementAndGet()
        mode.set("direct-video")
    }
    fun carFrame() { carFrames.incrementAndGet() }
    fun carDropped() { carDroppedFrames.incrementAndGet() }
    fun touch(receivedAtNs: Long? = null) {
        touchEvents.incrementAndGet()
        if (receivedAtNs != null) {
            val us = ((System.nanoTime() - receivedAtNs) / 1_000L).coerceAtLeast(0L)
            touchLatencyTotalUs.addAndGet(us)
        }
    }
    fun audio(bytes: Int, queuedMs: Int? = null) {
        audioBytes.addAndGet(bytes.toLong().coerceAtLeast(0L))
        if (queuedMs != null) audioQueuePeakMs.updateAndGet { maxOf(it, queuedMs.toLong()) }
    }
    fun audioWrite(durationMs: Long) {
        audioWriteCount.incrementAndGet()
        audioWriteTotalMs.addAndGet(durationMs.coerceAtLeast(0L))
        audioWriteMaxMs.updateAndGet { maxOf(it, durationMs.coerceAtLeast(0L)) }
    }
    fun touchDispatch(durationUs: Long) {
        val value = durationUs.coerceAtLeast(0L)
        touchDispatchCount.incrementAndGet()
        touchDispatchTotalUs.addAndGet(value)
        touchDispatchMaxUs.updateAndGet { maxOf(it, value) }
    }
    fun reconnectAttempt(success: Boolean, timedOut: Boolean = false, durationMs: Long = 0L, exception: Boolean = false) {
        reconnectAttempts.incrementAndGet()
        val duration = durationMs.coerceAtLeast(0L)
        reconnectLastAttemptMs.set(duration)
        reconnectTotalAttemptMs.addAndGet(duration)
        reconnectMaxAttemptMs.updateAndGet { maxOf(it, duration) }
        val outcome = when {
            success -> "success"
            timedOut -> "timeout"
            exception -> "exception"
            else -> "refused"
        }
        reconnectLastOutcome.set(outcome)
        if (success) {
            reconnectSuccesses.incrementAndGet()
            reconnectConsecutiveFailures.set(0L)
            val healthy = reconnectHealthyChecks.incrementAndGet()
            reconnectMaxHealthyChecks.updateAndGet { maxOf(it, healthy) }
            val episodeStarted = reconnectEpisodeStartedAt.getAndSet(0L)
            if (episodeStarted > 0L) {
                val recovery = (SystemClock.elapsedRealtime() - episodeStarted).coerceAtLeast(0L)
                reconnectLastRecoveryMs.set(recovery)
                reconnectTotalRecoveryMs.addAndGet(recovery)
                reconnectMaxRecoveryMs.updateAndGet { maxOf(it, recovery) }
            }
        } else {
            reconnectFailures.incrementAndGet()
            reconnectHealthyChecks.set(0L)
            if (reconnectEpisodeStartedAt.compareAndSet(0L, SystemClock.elapsedRealtime())) {
                reconnectEpisodeCount.incrementAndGet()
            }
            if (timedOut) reconnectTimeouts.incrementAndGet()
            if (exception) reconnectExceptions.incrementAndGet() else if (!timedOut) reconnectRefusals.incrementAndGet()
            val consecutive = reconnectConsecutiveFailures.incrementAndGet()
            reconnectMaxConsecutiveFailures.updateAndGet { maxOf(it, consecutive) }
        }
    }

    fun reconnectWait(waitMs: Long, interruptedByWake: Boolean) {
        val wait = waitMs.coerceAtLeast(0L)
        reconnectLastWaitMs.set(wait)
        reconnectTotalWaitMs.addAndGet(wait)
        reconnectMaxWaitMs.updateAndGet { maxOf(it, wait) }
        if (interruptedByWake) reconnectWakeInterrupts.incrementAndGet()
    }

    fun summary(): String {
        val touchCount = touchEvents.get()
        val avgTouchUs = if (touchCount == 0L) 0L else touchLatencyTotalUs.get() / touchCount
        val dispatchCount = touchDispatchCount.get()
        val avgTouchDispatchUs = if (dispatchCount == 0L) 0L else touchDispatchTotalUs.get() / dispatchCount
        val reconnectCount = reconnectAttempts.get()
        val reconnectSuccessRate = if (reconnectCount == 0L) 0 else reconnectSuccesses.get() * 100L / reconnectCount
        val reconnectFailureRate = if (reconnectCount == 0L) 0 else reconnectFailures.get() * 100L / reconnectCount
        val reconnectAverageAttemptMs = if (reconnectCount == 0L) 0 else reconnectTotalAttemptMs.get() / reconnectCount
        val reconnectAverageWaitMs = if (reconnectCount == 0L) 0 else reconnectTotalWaitMs.get() / reconnectCount
        val recoveryCount = reconnectSuccesses.get().coerceAtLeast(1L)
        val reconnectAverageRecoveryMs = if (reconnectTotalRecoveryMs.get() == 0L) 0 else reconnectTotalRecoveryMs.get() / recoveryCount
        val activeRecoveryStarted = reconnectEpisodeStartedAt.get()
        val reconnectActiveRecoveryMs = if (activeRecoveryStarted == 0L) 0L else (SystemClock.elapsedRealtime() - activeRecoveryStarted).coerceAtLeast(0L)
        val aa = aaSize.get()?.let { "${it.first}x${it.second}" } ?: "unknown"
        val car = carSize.get()?.let { "${it.first}x${it.second}" } ?: "unknown"
        val connections = connectionCount.get()
        val shortest = if (shortestConnectionMs.get() == Long.MAX_VALUE) 0L else shortestConnectionMs.get()
        val received = aaFrames.get()
        val renderRate = if (received == 0L) 0 else aaRenderedFrames.get() * 100L / received
        val carReceived = carFrames.get()
        val carDropRate = if (carReceived == 0L) 0 else carDroppedFrames.get() * 100L / carReceived
        return "mode=${mode.get()} connections=$connections lastConnectionMs=${lastConnectionMs.get()} " +
            "totalConnectionMs=${totalConnectionMs.get()} shortestConnectionMs=$shortest longestConnectionMs=${longestConnectionMs.get()} " +
            "aaSize=$aa carSize=$car aaFrames=$received aaRendered=${aaRenderedFrames.get()} aaRenderRatePct=$renderRate " +
            "aaDropped=${aaDroppedFrames.get()} directFrames=${directFrames.get()} directKeyframes=${directKeyframes.get()} " +
            "carFrames=$carReceived carDropped=${carDroppedFrames.get()} carDropRatePct=$carDropRate touchEvents=$touchCount " +
            "avgTouchLatencyUs=$avgTouchUs avgTouchDispatchUs=$avgTouchDispatchUs touchDispatchMaxUs=${touchDispatchMaxUs.get()} " +
            "audioBytes=${audioBytes.get()} audioQueuePeakMs=${audioQueuePeakMs.get()} " +
            "audioWriteCount=${audioWriteCount.get()} audioWriteAvgMs=${if (audioWriteCount.get() == 0L) 0 else audioWriteTotalMs.get() / audioWriteCount.get()} " +
            "audioWriteMaxMs=${audioWriteMaxMs.get()} aaFpsMilli=${aaFpsMilli.get()} aaLateFrames=${aaLateFrames.get()} " +
            "reconnectAttempts=$reconnectCount reconnectSuccesses=${reconnectSuccesses.get()} reconnectFailures=${reconnectFailures.get()} " +
            "reconnectTimeouts=${reconnectTimeouts.get()} reconnectMaxConsecutiveFailures=${reconnectMaxConsecutiveFailures.get()} " +
            "reconnectConsecutiveFailures=${reconnectConsecutiveFailures.get()} " +
            "reconnectLastAttemptMs=${reconnectLastAttemptMs.get()} reconnectAverageAttemptMs=$reconnectAverageAttemptMs " +
            "reconnectMaxAttemptMs=${reconnectMaxAttemptMs.get()} reconnectLastOutcome=${reconnectLastOutcome.get()} " +
            "reconnectExceptions=${reconnectExceptions.get()} reconnectRefusals=${reconnectRefusals.get()} " +
            "reconnectLastRecoveryMs=${reconnectLastRecoveryMs.get()} reconnectAverageRecoveryMs=$reconnectAverageRecoveryMs " +
            "reconnectMaxRecoveryMs=${reconnectMaxRecoveryMs.get()} " +
            "reconnectEpisodeCount=${reconnectEpisodeCount.get()} reconnectRecoveryActive=${activeRecoveryStarted != 0L} reconnectActiveRecoveryMs=$reconnectActiveRecoveryMs " +
            "reconnectHealthyChecks=${reconnectHealthyChecks.get()} reconnectMaxHealthyChecks=${reconnectMaxHealthyChecks.get()} " +
            "reconnectLastWaitMs=${reconnectLastWaitMs.get()} reconnectAverageWaitMs=$reconnectAverageWaitMs " +
            "reconnectMaxWaitMs=${reconnectMaxWaitMs.get()} reconnectWakeInterrupts=${reconnectWakeInterrupts.get()} " +
            "reconnectSuccessRatePct=$reconnectSuccessRate reconnectFailureRatePct=$reconnectFailureRate"
    }
}
