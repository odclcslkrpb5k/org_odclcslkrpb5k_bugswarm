package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.abs

/**
 * Tilt, turned into steering. Gravity comes from the sensor in the device's own axes; [screen]
 * turns it into the screen's axes for the way the screen is turned ([rotation], quarter turns as
 * Android's Surface.ROTATION_0..270 count them; the game is landscape either way up). [steer] is
 * then how far from level, -1..1: tilting the right edge down steers right. Level is however she
 * held it when play began (or when she last set it).
 */
object Tilt {
    /** Gravity in the screen's axes: x towards the screen's right edge, y towards its top. */
    fun screen(gx: Float, gy: Float, rotation: Int): Pair<Float, Float> =
        when (Math.floorMod(rotation, QUARTERS)) {
            0 -> gx to gy
            1 -> -gy to gx
            2 -> -gx to -gy
            else -> gy to -gx
        }

    /**
     * Steering across from the screen-axis gravity [now] against [level]: none within [DEAD], full
     * at the [sensitivity]'s tilt, in metres a second squared from level.
     */
    fun steer(
        now: Pair<Float, Float>,
        level: Pair<Float, Float>,
        sensitivity: Sensitivity = Sensitivity.NORMAL,
    ): Float {
        // The sensor reads "up": the right edge down tips up towards the left (-x), so steer is the
        // opposite of the change.
        val d = level.first - now.first
        val past = abs(d) - DEAD
        if (past <= 0f) return 0f
        return (past / (sensitivity.full - DEAD)).coerceAtMost(1f) * if (d > 0) 1f else -1f
    }

    private const val QUARTERS = 4
    const val DEAD: Float = 0.6f
}

/**
 * How much tilt steers fully, which she (or a parent) can change on the start screen: a gentle
 * setting needs a bigger tilt, a quick one a smaller. Saved with the best score; saved by position,
 * so append.
 */
enum class Sensitivity(
    /** Tilt for full steer, in metres a second squared from level (about 30, 20 and 14 degrees). */
    val full: Float
) {
    GENTLE(GENTLE_TILT),
    NORMAL(NORMAL_TILT),
    QUICK(QUICK_TILT);

    /** The next setting round: gentle, normal, quick, gentle. */
    fun next(): Sensitivity = entries[(ordinal + 1) % entries.size]
}

private const val GENTLE_TILT = 5f
private const val NORMAL_TILT = 3.5f
private const val QUICK_TILT = 2.4f
