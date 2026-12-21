package com.kurdautolink.app.aa

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AaReconnectTest {
    @Test fun aHungAttemptTimesOutAndRecoveryContinues() = runTest {
        val reconnect = AaReconnect()
        val attempts = mutableListOf<Long>()
        var count = 0
        val job = backgroundScope.launch {
            reconnect.run {
                attempts += testScheduler.currentTime
                count++
                if (count == 1) awaitCancellation()
                true
            }
        }
        runCurrent()
        assertEquals(listOf(0L), attempts)
        advanceTimeBy(8_000)
        runCurrent()
        assertEquals(listOf(0L), attempts)
        advanceTimeBy(250)
        runCurrent()
        assertEquals(listOf(0L, 8_250L), attempts)
        job.cancel()
    }

    @Test fun anAttemptFailureDoesNotKillRecoveryAndTheNextAttemptCanReconnect() = runTest {
        val reconnect = AaReconnect()
        val attempts = mutableListOf<Long>()
        var count = 0
        val job = backgroundScope.launch {
            reconnect.run {
                attempts += testScheduler.currentTime
                count++
                if (count == 1) error("temporary transport failure")
                true
            }
        }
        runCurrent()
        assertEquals(listOf(0L), attempts)
        advanceTimeBy(249)
        runCurrent()
        assertEquals(1, attempts.size)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf(0L, 250L), attempts)
        job.cancel()
    }

    @Test fun eofWakesTheWorkerImmediatelyAndBurstNotificationsAreConflated() = runTest {
        val reconnect = AaReconnect()
        val attempts = mutableListOf<Long>()
        backgroundScope.launch { reconnect.run { attempts += testScheduler.currentTime; true } }
        runCurrent()
        advanceTimeBy(73)
        repeat(10) { reconnect.wake() }
        runCurrent()
        assertEquals(listOf(0L, 73L), attempts)
        advanceTimeBy(2999)
        runCurrent()
        assertEquals(2, attempts.size)
    }

    @Test fun staleWakeBeforeWorkerStartDoesNotCreateDuplicateAttempt() = runTest {
        val reconnect = AaReconnect()
        val attempts = mutableListOf<Long>()
        reconnect.wake()
        val job = backgroundScope.launch { reconnect.run { attempts += testScheduler.currentTime; true } }
        runCurrent()
        assertEquals(listOf(0L), attempts)
        job.cancel()
    }

    @Test fun failedAttemptsBackOffAndCancellationStopsRecovery() = runTest {
        val reconnect = AaReconnect()
        val attempts = mutableListOf<Long>()
        val job = backgroundScope.launch { reconnect.run { attempts += testScheduler.currentTime; false } }
        runCurrent()
        advanceTimeBy(8000)
        runCurrent()
        assertEquals(listOf(0L, 250L, 750L, 1750L, 4750L, 7750L), attempts)
        job.cancel()
        reconnect.wake()
        advanceTimeBy(10000)
        runCurrent()
        assertEquals(6, attempts.size)
    }

    @Test fun reconnectAttemptPublishesTimingFields() = runTest {
        val reconnect = AaReconnect()
        val job = backgroundScope.launch { reconnect.run { true } }
        runCurrent()
        assertTrue(com.kurdautolink.app.core.BridgeMetrics.summary().contains("reconnectLastAttemptMs="))
        job.cancel()
    }

    @Test fun transportExceptionIsRecordedAsExceptionOutcome() = runTest {
        val reconnect = AaReconnect()
        val job = backgroundScope.launch { reconnect.run { error("temporary transport failure") } }
        runCurrent()
        val summary = com.kurdautolink.app.core.BridgeMetrics.summary()
        assertTrue(summary.contains("reconnectLastOutcome=exception"))
        assertTrue(summary.contains("reconnectExceptions="))
        job.cancel()
    }

    @Test fun failedEpisodePublishesRecoveryTimingAfterSuccess() = runTest {
        val reconnect = AaReconnect()
        var count = 0
        val job = backgroundScope.launch {
            reconnect.run {
                count++
                count > 1
            }
        }
        runCurrent()
        advanceTimeBy(250)
        runCurrent()
        assertTrue(com.kurdautolink.app.core.BridgeMetrics.summary().contains("reconnectLastRecoveryMs="))
        job.cancel()
    }
}



