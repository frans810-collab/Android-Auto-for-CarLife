package com.kurdautolink.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RealtimeAudioPacerTest {
    @Test fun startsWithSmallLeadAndAdvancesByPcmDuration() {
        val pacer = RealtimeAudioPacer(192_000, leadMs = 40)
        val start = 1_000_000_000L
        assertEquals(40_000_000L, pacer.delayBefore(9_600, start))
        assertEquals(90_000_000L, pacer.delayBefore(9_600, start))
        assertEquals(40_000_000L, pacer.delayBefore(9_600, start + 100_000_000L))
    }

    @Test fun resetPreventsOldConnectionBacklogFromDelayingNewAudio() {
        val pacer = RealtimeAudioPacer(192_000, leadMs = 20)
        val start = 5_000_000_000L
        pacer.delayBefore(192_000, start)
        pacer.reset(start + 1_000_000_000L)
        assertEquals(20_000_000L, pacer.delayBefore(3_840, start + 1_000_000_000L))
        assertTrue(pacer.delayBefore(3_840, start + 1_000_000_000L) >= 20_000_000L)
    }
}
