package com.kurdautolink.app.carlife

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeRelayGateTest {
    @Test fun framesWaitForCodecConfig() {
        val gate = BridgeRelayGate()
        val session = Any()
        val bytes = ByteArray(4)
        gate.arm(session, true)
        assertFalse(gate.acceptsFrame(session, bytes, 0, bytes.size))
        assertTrue(gate.acceptConfig(session, byteArrayOf(0, 0, 1, 103)))
        assertTrue(gate.acceptsFrame(session, bytes, 0, bytes.size))
    }

    @Test fun staleSessionCannotFeedReplacement() {
        val gate = BridgeRelayGate()
        val oldSession = Any()
        val newSession = Any()
        gate.arm(oldSession, true)
        gate.acceptConfig(oldSession, byteArrayOf(1))
        gate.arm(newSession, true)
        assertFalse(gate.acceptsFrame(oldSession, ByteArray(1), 0, 1))
        assertFalse(gate.acceptConfig(oldSession, byteArrayOf(2)))
        assertTrue(gate.acceptConfig(newSession, byteArrayOf(3)))
    }

    @Test fun invalidFrameWindowIsRejected() {
        val gate = BridgeRelayGate()
        val session = Any()
        gate.arm(session, true)
        gate.acceptConfig(session, byteArrayOf(1))
        val bytes = ByteArray(4)
        assertFalse(gate.acceptsFrame(session, bytes, -1, 1))
        assertFalse(gate.acceptsFrame(session, bytes, 3, 2))
        assertFalse(gate.acceptsFrame(session, bytes, 0, 0))
    }
}
