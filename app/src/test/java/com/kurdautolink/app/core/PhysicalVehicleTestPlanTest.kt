package com.kurdautolink.app.core

import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicalVehicleTestPlanTest {
    @Test fun planContainsRepeatableVehicleEvidenceSteps() {
        val plan = PhysicalVehicleTestPlan.lines().joinToString("\n")
        assertTrue(plan.contains("Hangsheng T3_3000C"))
        assertTrue(plan.contains("baseline:"))
        assertTrue(plan.contains("reconnect:"))
        assertTrue(plan.contains("sustained:"))
        assertTrue(plan.contains("drive:"))
        assertTrue(plan.contains("connection duration fields"))
        assertTrue(plan.contains("does not mark the vehicle or APK as tested"))
    }
}
