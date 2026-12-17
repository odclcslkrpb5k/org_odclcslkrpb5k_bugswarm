package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.sin

/**
 * Where bugs fly. The swarm's places sway side to side and step down a little at a time (never
 * close to her); bugs fly in along curves from the top corners, dive in a loop out and down past
 * her, come back from the top, and settle in their places. Queens sway wider, high up.
 */
internal object Flight {
    /** Where [b]'s place in the swarm is now. */
    fun home(g: Game, b: Bug): Pair<Float, Float> {
        val t = (g.tick - g.waveSince).toFloat() / Field.RATE
        if (b.kind.boss) return Field.WIDTH / 2 + sin(b.sway) * QUEEN_SWAY to QUEEN_Y
        val x =
            Field.WIDTH / 2 + (b.col - (g.cols - 1) / 2f) * SPACING_X + sin(t * SWAY_SPEED) * SWAY
        val down = ((g.tick - g.waveSince) / STEP_TICKS * STEP).coerceAtMost(LOWEST)
        return x + b.offset to TOP - b.row * SPACING_Y - down
    }

    /** Every bug moved a tick along its flight; mites that dived past her are gone. */
    fun fly(g: Game): Game = g.copy(bugs = g.bugs.mapNotNull { move(g, it) })

    private fun move(g: Game, bug: Bug): Bug? {
        // A queen's sway runs on from where it was, quicker when she is angry (never a jump).
        val speed = if (bug.angry) QUEEN_SWAY_SPEED * ANGRY else QUEEN_SWAY_SPEED
        val b = if (bug.kind.boss) bug.copy(sway = bug.sway + speed * Field.DT) else bug
        val (hx, hy) = home(g, b)
        return when (b.flying) {
            Flying.ENTERING -> entering(g, b, hx, hy)
            Flying.HOME -> b.to(hx, hy).copy(heading = Bug.DOWN)
            Flying.DIVING -> diving(g, b)
            Flying.RETURNING -> {
                val t = (g.tick - b.since).toFloat() / RETURN_TICKS
                if (t >= 1f) b.to(hx, hy).copy(flying = Flying.HOME, heading = Bug.DOWN)
                else {
                    val k = Field.smooth(t)
                    b.to(b.fromX + (hx - b.fromX) * k, b.fromY + (hy - b.fromY) * k)
                }
            }
        }
    }

    /** In from a top corner, swooping low across and up into its place. */
    private fun entering(g: Game, b: Bug, hx: Float, hy: Float): Bug {
        val t = ((g.tick - b.since).toFloat() / ENTER_TICKS).coerceAtLeast(0f)
        if (t >= 1f) return b.to(hx, hy).copy(flying = Flying.HOME, heading = Bug.DOWN)
        val sx = Field.WIDTH / 2 + b.side * (Field.WIDTH / 2 + OUTSIDE)
        val x = Field.bezier(t, sx, Field.WIDTH / 2 - b.side, hx + b.side * WIDE, hx)
        val y = Field.bezier(t, Field.HEIGHT + 1, SWOOP_Y, hy - WIDE, hy)
        return b.to(x, y)
    }

    /** A loop up and out, then down past her; from the top back to its place (a mite is gone). */
    private fun diving(g: Game, b: Bug): Bug? {
        val t = (g.tick - b.since).toFloat() / Field.ticks(DIVE_SECONDS / Waves.pace(g))
        if (t < 1f) {
            val x =
                Field.bezier(t, b.fromX, b.fromX + b.side * LOOP, b.aimX - b.side, b.aimX + b.side)
            val y = Field.bezier(t, b.fromY, b.fromY + LOOP_UP, LOW, BELOW)
            return b.to(x, y)
        }
        if (b.kind == BugKind.MITE) return null
        return b.copy(
            flying = Flying.RETURNING,
            since = g.tick,
            x = b.x,
            y = Field.HEIGHT + 1,
            fromX = b.x,
            fromY = Field.HEIGHT + 1,
            fired = false,
        )
    }

    const val TOP: Float = 8.4f
    const val SPACING_X: Float = 1.45f
    const val SPACING_Y: Float = 1.05f
    private const val SWAY = 1.1f
    private const val SWAY_SPEED = 0.55f
    private val STEP_TICKS = Field.ticks(10f)
    private const val STEP = 0.25f

    /** The lowest the swarm steps: its bottom row stays well above her. */
    private const val LOWEST = 1.5f
    private const val QUEEN_SWAY = 4.5f
    private const val QUEEN_SWAY_SPEED = 0.45f
    const val QUEEN_Y: Float = 7.9f

    /** How much faster an angry queen sways and attacks. */
    const val ANGRY: Float = 1.7f
    private val ENTER_TICKS = Field.ticks(2.6f)
    private val RETURN_TICKS = Field.ticks(1.6f)
    private const val DIVE_SECONDS = 3.2f
    private const val OUTSIDE = 1.5f
    private const val WIDE = 2.5f
    private const val SWOOP_Y = 3.4f
    private const val LOOP = 2.5f
    private const val LOOP_UP = 1.8f
    private const val LOW = 2.5f
    private const val BELOW = -1.5f
}
