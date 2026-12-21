package com.kurdautolink.app.core

import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeMetricsTest {
    @Test fun summaryIncludesPhysicalTestTimingAndReconnectFields() {
        BridgeMetrics.touch()
        BridgeMetrics.touchDispatch(120)
        BridgeMetrics.reconnectAttempt(true)
        val summary = BridgeMetrics.summary()
        assertTrue(summary.contains("avgTouchDispatchUs="))
        assertTrue(summary.contains("reconnectSuccessRatePct="))
        assertTrue(summary.contains("totalConnectionMs="))
        assertTrue(summary.contains("longestConnectionMs="))
        assertTrue(summary.contains("aaRenderRatePct="))
        assertTrue(summary.contains("carDropRatePct="))
        assertTrue(summary.contains("audioWriteCount="))
        assertTrue(summary.contains("reconnectFailureRatePct="))
        assertTrue(summary.contains("reconnectLastAttemptMs="))
        assertTrue(summary.contains("reconnectAverageAttemptMs="))
        assertTrue(summary.contains("reconnectMaxAttemptMs="))
        assertTrue(summary.contains("reconnectLastOutcome="))
        assertTrue(summary.contains("reconnectExceptions="))
        assertTrue(summary.contains("reconnectRefusals="))
        assertTrue(summary.contains("reconnectLastRecoveryMs="))
        assertTrue(summary.contains("reconnectAverageRecoveryMs="))
        assertTrue(summary.contains("reconnectMaxRecoveryMs="))
        assertTrue(summary.contains("reconnectEpisodeCount="))
        assertTrue(summary.contains("reconnectRecoveryActive="))
        assertTrue(summary.contains("reconnectActiveRecoveryMs="))
        assertTrue(summary.contains("reconnectConsecutiveFailures="))
        assertTrue(summary.contains("reconnectHealthyChecks="))
        assertTrue(summary.contains("reconnectMaxHealthyChecks="))
        assertTrue(summary.contains("reconnectLastWaitMs="))
        assertTrue(summary.contains("reconnectAverageWaitMs="))
        assertTrue(summary.contains("reconnectMaxWaitMs="))
        assertTrue(summary.contains("reconnectWakeInterrupts="))
    }
}
