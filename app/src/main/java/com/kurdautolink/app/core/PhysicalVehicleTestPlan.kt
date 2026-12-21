package com.kurdautolink.app.core

/**
 * Repeatable evidence plan for the first real Hangsheng T3_3000C session.
 * The plan describes measurements and evidence only. It does not mark a vehicle as compatible.
 */
object PhysicalVehicleTestPlan {
    fun lines(): List<String> = listOf(
        "target: Hangsheng T3_3000C in Toyota Corolla Levin",
        "purpose: record evidence for the bridge before judging everyday readiness",
        "before: install this APK, charge the phone, disable battery saver, and enable required Android Auto and accessibility permissions",
        "baseline: export a report after a cold app launch and record phone battery, thermal state, display size, radio state, and codec capabilities",
        "connect: start with the vehicle parked, use the configured CarLife path, and wait for the Android Auto screen",
        "measure: record aaSize, carSize, aaFpsMilli, aaLateFrames, aaDropped, aaRenderRatePct, carDropped, carDropRatePct, avgTouchDispatchUs, audioWriteCount, audioWriteAvgMs, audioWriteMaxMs, reconnect counters, reconnectConsecutiveFailures, reconnectHealthyChecks, reconnectMaxHealthyChecks, reconnectLastWaitMs, reconnectAverageWaitMs, reconnectMaxWaitMs, reconnectWakeInterrupts, reconnectLastAttemptMs, reconnectAverageAttemptMs, reconnectMaxAttemptMs, reconnectLastOutcome, reconnectExceptions, reconnectRefusals, reconnectLastRecoveryMs, reconnectAverageRecoveryMs, reconnectMaxRecoveryMs, reconnectEpisodeCount, reconnectRecoveryActive, reconnectActiveRecoveryMs, and connection duration fields",
        "reconnect: while parked, end and restore the vehicle link three times, exporting a report after each restored session",
        "sustained: leave navigation and audio active for at least 30 minutes, then export a report before stopping the session",
        "drive: if the parked checks pass, repeat the session for the planned drive and export a report immediately afterward",
        "pass evidence: no unexplained disconnect, no growing dropped-frame count, stable audio, responsive touch, matching negotiated sizes, and a longest session covering the planned drive",
        "limitation: this checklist is preparation only. It does not mark the vehicle or APK as tested until reports are collected from the actual head unit"
    )
}
