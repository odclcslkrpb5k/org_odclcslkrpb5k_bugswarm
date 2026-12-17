package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.abs

/**
 * Turns the sum of every sound playing into samples that never clip: when the sum would pass
 * [LIMIT] the whole chunk is turned down at once, just enough, and the level comes back up a little
 * each chunk after (clipping each sample was harsh distortion when a spread of rapid fire popped a
 * big swarm). Quiet sums pass unchanged. One per sound stream; not thread-safe.
 */
class Mixer {
    /** How loud the mix is let through now, 0..1. */
    var gain: Float = 1f
        private set

    /** The first [n] of [sum] into [out]. */
    fun mix(sum: IntArray, out: ShortArray, n: Int) {
        var peak = 0
        for (i in 0 until n) peak = maxOf(peak, abs(sum[i]))
        val wanted = if (peak > LIMIT) LIMIT.toFloat() / peak else 1f
        val next = if (wanted < gain) wanted else minOf(wanted, gain + RELEASE)
        // Down at once (so nothing clips); back up gliding through the chunk (so it never clicks).
        val from = minOf(gain, next)
        for (i in 0 until n) {
            val g = from + (next - from) * i / n
            out[i] = (sum[i] * g).toInt().coerceIn(-LIMIT, LIMIT).toShort()
        }
        gain = next
    }

    companion object {
        /** The loudest sample let through: a little under full scale. */
        const val LIMIT: Int = 29_000

        /**
         * How much the level comes back up a chunk (about 23 ms): to full in about half a second.
         */
        const val RELEASE: Float = 0.04f
    }
}
