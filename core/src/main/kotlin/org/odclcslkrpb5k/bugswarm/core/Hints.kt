package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.abs

/** The things a hint shows her how to do. Saved by position: append only. */
enum class Hint(
    /** How many times she does it before its hint retires. */
    val learnedAfter: Int,
    /** Ticks without doing it, where it would help, before its hint comes back (or 0: never). */
    val stuckTicks: Long,
) {
    /**
     * Tilt the tablet to steer (learned by seconds of steering): only in the first wave, and never
     * back once learned (coming back whenever she held still, it flashed up at random).
     */
    TILT(TILT_LEARNED, 0L),

    /** Hold a finger anywhere to fire (learned by shots). */
    FIRE(FIRE_LEARNED, FIRE_STUCK),
}

private const val TILT_LEARNED = 5
private const val FIRE_LEARNED = 10
private val FIRE_STUCK = Field.ticks(6f)

/**
 * What she has learned, for a player who cannot read: each [Hint] shows (a ghost hand acting it
 * out) while she plays, after a moment, until she has done it [Hint.learnedAfter] times; and comes
 * back if she goes [Hint.stuckTicks] without doing it. One hint at a time; none while she is towed.
 * Hints never stop the game. What she has learned is kept between games ([learned]); a parent can
 * [reset] it.
 */
class Hints {
    /** How many times she has done each hint's thing, by [Hint] position. */
    val learned: IntArray = IntArray(Hint.entries.size)

    /** Ticks, where each hint would help, since she last did its thing. */
    private val since = LongArray(Hint.entries.size)

    /** Ticks of steering not yet counted as a second. */
    private var steering = 0L

    /** The hint to show now, if any. */
    var showing: Hint? = null
        private set

    /** Forgets everything learned (a parent's reset, for a new player). */
    fun reset() {
        learned.fill(0)
        since.fill(0)
        showing = null
    }

    /** Takes in a tick that went from [before] to [after] with [c]. */
    fun step(before: Game, after: Game, c: Controls) {
        if (after.towing) {
            showing = null
            return
        }
        if (abs(c.steer) > STEERING && ++steering >= Field.RATE) {
            steering = 0
            did(Hint.TILT)
        }
        if (after.fired > before.fired) did(Hint.FIRE)
        for (h in Hint.entries) since[h.ordinal]++
        showing = Hint.entries.firstOrNull { due(it) && (it != Hint.TILT || after.wave == 1) }
    }

    private fun did(h: Hint) {
        learned[h.ordinal] = (learned[h.ordinal] + 1).coerceAtMost(MOST)
        since[h.ordinal] = 0
    }

    /** Whether [h] is shown: still being learned, or she seems stuck; after a moment either way. */
    private fun due(h: Hint): Boolean {
        val t = since[h.ordinal]
        val learning = learned[h.ordinal] < h.learnedAfter
        val stuck = h.stuckTicks > 0 && t >= h.stuckTicks
        return t >= DELAY_TICKS && (learning || stuck)
    }

    private companion object {
        /** A moment before a hint shows, so it never flashes up as play begins. */
        val DELAY_TICKS = Field.ticks(1.5f)
        const val STEERING = 0.5f

        /** Counts stop here: they are kept in a byte. */
        const val MOST = 100
    }
}
