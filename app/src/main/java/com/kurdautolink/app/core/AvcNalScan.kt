package com.kurdautolink.app.core

/** Small H.264 NAL type scanner used for relay diagnostics. */
internal object AvcNalScan {
    fun types(bytes: ByteArray, offset: Int = 0): Set<Int> {
        val result = LinkedHashSet<Int>()
        var i = offset
        while (i + 3 < bytes.size) {
            val startLength = when {
                bytes[i] == 0.toByte() && bytes[i + 1] == 0.toByte() && bytes[i + 2] == 1.toByte() -> 3
                bytes[i] == 0.toByte() && bytes[i + 1] == 0.toByte() && bytes[i + 2] == 0.toByte() && bytes[i + 3] == 1.toByte() -> 4
                else -> 0
            }
            if (startLength > 0) {
                val nal = i + startLength
                if (nal < bytes.size) result.add(bytes[nal].toInt() and 0x1f)
                i = nal
            } else {
                i++
            }
        }
        return result
    }
}
