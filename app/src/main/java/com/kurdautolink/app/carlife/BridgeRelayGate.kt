package com.kurdautolink.app.carlife

/**
 * Guards the direct encoded Android Auto to CarLife video path.
 *
 * A CarLife session can be replaced while Android Auto is still delivering frames. The gate
 * prevents an old callback from feeding the new session and prevents access units from being
 * sent before SPS/PPS configuration has reached CarLife.
 */
internal class BridgeRelayGate {
    private var owner: Any? = null
    private var enabled = false
    private var configReady = false

    @Synchronized
    fun arm(session: Any, enabled: Boolean) {
        owner = session
        this.enabled = enabled
        configReady = false
    }

    @Synchronized
    fun acceptConfig(session: Any, config: ByteArray): Boolean {
        if (!enabled || owner !== session || config.isEmpty()) return false
        configReady = true
        return true
    }

    @Synchronized
    fun acceptsFrame(session: Any, bytes: ByteArray, offset: Int, length: Int): Boolean {
        if (!enabled || !configReady || owner !== session) return false
        return offset >= 0 && length > 0 && offset <= bytes.size && length <= bytes.size - offset
    }

    @Synchronized
    fun disarm() {
        owner = null
        enabled = false
        configReady = false
    }
}
