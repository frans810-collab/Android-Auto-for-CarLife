package com.kurdautolink.app.core

/**
 * Keeps PCM writes close to their real-time sample clock. A small lead is allowed so the
 * head unit can absorb normal Wi-Fi jitter, while a large backlog is caught up by the existing
 * queue policy instead of making audio increasingly late.
 */
internal class RealtimeAudioPacer(
    private val bytesPerSecond: Int,
    private val leadMs: Long = 40L
) {
    private var nextAtNs = 0L

    @Synchronized
    fun reset(nowNs: Long = System.nanoTime()) {
        nextAtNs = nowNs + leadMs * 1_000_000L
    }

    @Synchronized
    fun delayBefore(bytes: Int, nowNs: Long = System.nanoTime()): Long {
        if (bytes <= 0) return 0L
        if (nextAtNs == 0L) reset(nowNs)
        val delay = (nextAtNs - nowNs).coerceAtLeast(0L)
        nextAtNs += bytes.toLong() * 1_000_000_000L / bytesPerSecond
        // If the writer was paused for a long time, restart from a bounded lead instead of
        // carrying an obsolete delay into the next connection.
        if (nextAtNs < nowNs - 250_000_000L) nextAtNs = nowNs + leadMs * 1_000_000L
        return delay
    }
}
