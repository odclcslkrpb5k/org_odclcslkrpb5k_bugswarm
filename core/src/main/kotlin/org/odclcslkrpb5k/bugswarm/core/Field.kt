package org.odclcslkrpb5k.bugswarm.core

/**
 * The play field: [WIDTH] by [HEIGHT] units (the screen's shape, 16:10), x to the right, y up. Her
 * ship flies along the bottom at [SHIP_Y]; the swarm gathers at the top. Time runs in ticks, [RATE]
 * a second.
 */
object Field {
    const val WIDTH: Float = 16f
    const val HEIGHT: Float = 10f
    const val RATE: Long = 60L
    const val DT: Float = 1f / RATE

    /** Where her ship flies, and how near the sides it may go. */
    const val SHIP_Y: Float = 1.1f
    const val SHIP_EDGE: Float = 0.9f

    /** [seconds] as ticks. */
    fun ticks(seconds: Float): Long = (seconds * RATE).toLong()

    /** A number in 0..1 for ([seed], [n], [salt]), the same every time, scrambled. */
    fun unit(seed: Long, n: Long, salt: Int): Float {
        var h = seed xor (n * MIX_A) xor (salt * MIX_B)
        h = (h xor (h ushr SHIFT)) * MIX_C
        h = h xor (h ushr SHIFT)
        return (h and MASK).toFloat() / (MASK + 1)
    }

    /** A cubic Bezier curve's coordinate at [t] (0..1) through [a], [b], [c] and [d]. */
    fun bezier(t: Float, a: Float, b: Float, c: Float, d: Float): Float {
        val u = 1 - t
        return u * u * u * a + CUBIC * u * u * t * b + CUBIC * u * t * t * c + t * t * t * d
    }

    /** [t] (0..1) eased in and out. */
    fun smooth(t: Float): Float {
        val k = t.coerceIn(0f, 1f)
        return k * k * (SMOOTH - 2 * k)
    }

    private const val MIX_A = -0x61C8864680B583EBL
    private const val MIX_B = 0x2545F4914F6CDD1DL
    private const val MIX_C = -0x40A7B892E31B1A47L
    private const val SHIFT = 31
    private const val MASK = 0xFFFFFFL
    private const val SMOOTH = 3f
    private const val CUBIC = 3f
}

/** What she is doing this tick: [steer] -1..1 (the tablet's tilt), [firing] (a finger held). */
data class Controls(val steer: Float = 0f, val firing: Boolean = false)
