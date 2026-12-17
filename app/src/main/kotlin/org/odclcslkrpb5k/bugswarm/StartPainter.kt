package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import android.graphics.RectF
import androidx.core.graphics.withRotation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.odclcslkrpb5k.bugswarm.core.Bug
import org.odclcslkrpb5k.bugswarm.core.BugKind
import org.odclcslkrpb5k.bugswarm.core.Field
import org.odclcslkrpb5k.bugswarm.core.Flying
import org.odclcslkrpb5k.bugswarm.core.Sensitivity

/**
 * The start screen, without words: a swarm queen hovering at the top with bugs circling her, the
 * big play button in the middle, the best score with its trophy, and the tilt sensitivity button (a
 * tilted tablet and three bars, as many lit as the setting is quick) at the bottom right.
 */
class StartPainter(
    private val art: Art,
    private val bugs: BugPainter,
    private val icons: Icons,
) {
    fun draw(canvas: Canvas, tick: Long, best: Int, setting: Sensitivity) {
        val sc = Screen(canvas.width.toFloat(), canvas.height.toFloat())
        val queen = Bug(0, BugKind.SWARM_QUEEN, 0, 0, Flying.HOME, 0, Field.WIDTH / 2, QUEEN_Y)
        bugs.draw(canvas, sc, queen.copy(y = QUEEN_Y + sin(tick * BOB_SPEED) * BOB), tick)
        CIRCLING.forEachIndexed { i, kind ->
            val a = tick * ORBIT_SPEED + i * 2 * PI.toFloat() / CIRCLING.size
            val x = Field.WIDTH / 2 + cos(a) * ORBIT_X
            val y = QUEEN_Y + sin(a) * ORBIT_Y
            val heading = a + PI.toFloat() / 2
            bugs.draw(
                canvas,
                sc,
                Bug(i + 1, kind, 0, 0, Flying.HOME, 0, x, y, heading = heading),
                tick,
            )
        }
        val r = play(sc)
        art.fill.color = see(BUTTON, BUTTON_ALPHA)
        canvas.drawCircle(r.centerX(), r.centerY(), r.width() / 2, art.fill)
        icons.play(canvas, r.centerX() + r.width() * NUDGE, r.centerY(), r.width() * PLAY_IN)
        art.text.textSize = sc.u * BEST_TEXT
        art.text.textAlign = android.graphics.Paint.Align.LEFT
        art.text.color = GOLD
        val bx = sc.w / 2 - sc.u * BEST_SHIFT
        icons.trophy(
            canvas,
            bx - sc.u * TROPHY_GAP,
            sc.y(BEST_Y) - sc.u * TROPHY_UP,
            sc.u * TROPHY,
        )
        canvas.drawText("$best", bx, sc.y(BEST_Y), art.text)
        sensitivity(canvas, sc, setting)
    }

    /** Where the play button is. */
    private fun play(sc: Screen): RectF {
        val r = sc.u * PLAY
        return RectF(sc.w / 2 - r, sc.y(PLAY_Y) - r, sc.w / 2 + r, sc.y(PLAY_Y) + r)
    }

    /** Where the sensitivity button is: bottom right. */
    private fun button(sc: Screen): RectF =
        RectF(
            sc.w - sc.u * (MARGIN + BUTTON_W),
            sc.h - sc.u * (MARGIN + BUTTON_H),
            sc.w - sc.u * MARGIN,
            sc.h - sc.u * MARGIN,
        )

    private fun sensitivity(canvas: Canvas, sc: Screen, setting: Sensitivity) {
        val u = sc.u
        val r = button(sc)
        art.fill.color = see(BUTTON, BUTTON_ALPHA)
        canvas.drawRoundRect(r, u * CORNER, u * CORNER, art.fill)
        canvas.withRotation(-TABLET_TILT, r.left + u * TABLET_X, r.centerY()) {
            art.fill.color = see(WHITE, 1f)
            drawRoundRect(
                r.left + u * (TABLET_X - TABLET_W / 2),
                r.centerY() - u * TABLET_H / 2,
                r.left + u * (TABLET_X + TABLET_W / 2),
                r.centerY() + u * TABLET_H / 2,
                u * BAR_W / 2,
                u * BAR_W / 2,
                art.fill,
            )
        }
        for (i in Sensitivity.entries.indices) {
            art.fill.color = if (i <= setting.ordinal) GOLD else see(DIM, 1f)
            val x = r.left + u * (BARS_X + i * BAR_GAP)
            val top = r.bottom - u * (BAR_BASE + (i + 1) * BAR_STEP)
            canvas.drawRect(x, top, x + u * BAR_W, r.bottom - u * BAR_BASE, art.fill)
        }
    }

    /** Whether ([x], [y]) on a [w] by [h] screen is on the play button (generously). */
    fun onPlay(x: Float, y: Float, w: Float, h: Float): Boolean {
        val sc = Screen(w, h)
        return play(sc).apply { inset(-sc.u * SLACK, -sc.u * SLACK) }.contains(x, y)
    }

    /** Whether ([x], [y]) is on the sensitivity button (generously). */
    fun onSensitivity(x: Float, y: Float, w: Float, h: Float): Boolean {
        val sc = Screen(w, h)
        return button(sc).apply { inset(-sc.u * SLACK, -sc.u * SLACK) }.contains(x, y)
    }

    private companion object {
        const val QUEEN_Y = 7.6f
        const val BOB = 0.15f
        const val BOB_SPEED = 0.05f
        val CIRCLING =
            listOf(BugKind.MOTH, BugKind.FIREFLY, BugKind.BEETLE, BugKind.STINGER, BugKind.JELLY)
        const val ORBIT_SPEED = 0.012f
        const val ORBIT_X = 4.2f
        const val ORBIT_Y = 1.4f
        const val PLAY = 1.1f
        const val PLAY_Y = 3.6f
        const val PLAY_IN = 0.9f
        const val NUDGE = 0.06f
        const val BUTTON = 0x37474F
        const val BUTTON_ALPHA = 0.7f
        const val GOLD = 0xFFFFD54F.toInt()
        const val WHITE = 0xFFFFFF
        const val DIM = 0x546E7A
        const val BEST_TEXT = 0.6f
        const val BEST_Y = 1.4f
        const val BEST_SHIFT = 0.2f
        const val TROPHY = 0.6f
        const val TROPHY_GAP = 0.45f
        const val TROPHY_UP = 0.2f
        const val MARGIN = 0.3f
        const val BUTTON_W = 1.9f
        const val BUTTON_H = 1.1f
        const val CORNER = 0.2f
        const val TABLET_TILT = 20f
        const val TABLET_X = 0.6f
        const val TABLET_W = 0.75f
        const val TABLET_H = 0.5f
        const val BARS_X = 1.15f
        const val BAR_GAP = 0.22f
        const val BAR_W = 0.14f
        const val BAR_BASE = 0.25f
        const val BAR_STEP = 0.18f
        const val SLACK = 0.3f
    }
}
