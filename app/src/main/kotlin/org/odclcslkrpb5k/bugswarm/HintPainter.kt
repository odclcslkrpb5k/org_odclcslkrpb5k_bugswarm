package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import androidx.core.graphics.withRotation
import kotlin.math.sin
import org.odclcslkrpb5k.bugswarm.core.Hint
import org.odclcslkrpb5k.bugswarm.core.Session

/**
 * Hints for a player who cannot read, see-through over play: a tablet rocking side to side (tilt to
 * steer), or a ghost hand pressing and holding with rings spreading (hold to fire).
 */
class HintPainter(private val art: Art, private val icons: Icons) {
    fun draw(canvas: Canvas, s: Session) {
        when (s.hints.showing) {
            Hint.TILT -> tablet(canvas, s.tick)
            Hint.FIRE -> hold(canvas, s.tick)
            null -> Unit
        }
    }

    private fun tablet(canvas: Canvas, tick: Long) {
        val h = canvas.height.toFloat()
        val cx = canvas.width / 2f
        val cy = h * TABLET_Y
        val tw = h * TABLET_W
        val th = tw * TABLET_SHAPE
        canvas.withRotation(sin(tick * ROCK_SPEED) * ROCK, cx, cy) {
            art.fill.color = see(EDGE_COLOR, SEE)
            drawRoundRect(
                cx - tw / 2,
                cy - th / 2,
                cx + tw / 2,
                cy + th / 2,
                th * ROUND,
                th * ROUND,
                art.fill,
            )
            art.fill.color = see(SCREEN_COLOR, SEE)
            val e = th * EDGE
            drawRect(cx - tw / 2 + e, cy - th / 2 + e, cx + tw / 2 - e, cy + th / 2 - e, art.fill)
        }
    }

    /** The hand presses, holds (rings spreading from its fingertip as shots go), and lifts. */
    private fun hold(canvas: Canvas, tick: Long) {
        val h = canvas.height.toFloat()
        val x = canvas.width * HAND_X
        val y = h * HAND_Y
        val k = (tick % CYCLE).toFloat() / CYCLE
        val pressed = k in PRESS_FROM..PRESS_TO
        if (pressed) {
            for (ring in 0 until RINGS) {
                val r = ((k - PRESS_FROM) * RING_SPEED + ring.toFloat() / RINGS) % 1f
                art.line.color = see(RING, (1 - r) * RING_ALPHA)
                art.line.strokeWidth = h * RING_WIDTH
                canvas.drawCircle(x, y, h * RING_REACH * r, art.line)
            }
        }
        val size = h * HAND * if (pressed) PRESSED else 1f
        icons.hand(canvas, x, y, size, HAND_ALPHA)
    }

    private companion object {
        const val TABLET_Y = 0.3f
        const val TABLET_W = 0.2f
        const val TABLET_SHAPE = 0.65f
        const val ROUND = 0.16f
        const val EDGE = 0.12f
        const val ROCK = 20f
        const val ROCK_SPEED = 0.07f
        const val EDGE_COLOR = 0xCCCCCC
        const val SCREEN_COLOR = 0x3D4C64
        const val SEE = 0.7f
        const val HAND_X = 0.78f
        const val HAND_Y = 0.55f
        const val CYCLE = 150L
        const val PRESS_FROM = 0.2f
        const val PRESS_TO = 0.8f
        const val PRESSED = 0.9f
        const val RINGS = 3
        const val RING_SPEED = 2f
        const val RING = 0x4DD0E1
        const val RING_ALPHA = 0.8f
        const val RING_WIDTH = 0.006f
        const val RING_REACH = 0.12f
        const val HAND = 0.16f
        const val HAND_ALPHA = 200
    }
}
