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
    private val connectionCount = AtomicLong(0L)
    private val lastConnectionMs = AtomicLong(0L)
    private val aaSize = AtomicReference<Pair<Int, Int>?>(null)
    private val carSize = AtomicReference<Pair<Int, Int>?>(null)
    private val mode = AtomicReference("idle")

    fun connectionStarted() {
        startedAt.set(SystemClock.elapsedRealtime())
        connectionCount.incrementAndGet()
        mode.set("connected")
    }

    fun connectionEnded() {
        val start = startedAt.getAndSet(0L)
        if (start > 0L) lastConnectionMs.set((SystemClock.elapsedRealtime() - start).coerceAtLeast(0L))
        mode.set("idle")
    }

    fun aaNegotiated(width: Int, height: Int) { aaSize.set(width to height) }
    fun carNegotiated(width: Int, height: Int) { carSize.set(width to height) }
    fun setMode(value: String) { mode.set(value) }
    fun aaFrame() { aaFrames.incrementAndGet() }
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

    fun summary(): String {
        val touchCount = touchEvents.get()
        val avgTouchUs = if (touchCount == 0L) 0L else touchLatencyTotalUs.get() / touchCount
        val aa = aaSize.get()?.let { "${it.first}x${it.second}" } ?: "unknown"
        val car = carSize.get()?.let { "${it.first}x${it.second}" } ?: "unknown"
        return "mode=${mode.get()} connections=${connectionCount.get()} lastConnectionMs=${lastConnectionMs.get()} " +
            "aaSize=$aa carSize=$car aaFrames=${aaFrames.get()} aaRendered=${aaRenderedFrames.get()} " +
            "aaDropped=${aaDroppedFrames.get()} directFrames=${directFrames.get()} directKeyframes=${directKeyframes.get()} " +
            "carFrames=${carFrames.get()} carDropped=${carDroppedFrames.get()} touchEvents=$touchCount " +
            "avgTouchLatencyUs=$avgTouchUs audioBytes=${audioBytes.get()} audioQueuePeakMs=${audioQueuePeakMs.get()}"
    }
}
