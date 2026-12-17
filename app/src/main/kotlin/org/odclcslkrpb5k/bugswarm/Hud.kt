package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import android.graphics.Paint
import org.odclcslkrpb5k.bugswarm.core.Field
import org.odclcslkrpb5k.bugswarm.core.Game

/** The best score so far, and whether this game has passed the best before it. */
class Best(val score: Int, val beaten: Boolean)

/**
 * What she sees over play, without words: her score (top left), the best with the gold trophy (top
 * right, glowing once she passes it), the wave as a little bug and its number (top middle), a
 * queen's strength as a bar under it, and her shield as three pips under her ship.
 */
class Hud(private val art: Art, private val icons: Icons) {
    fun draw(canvas: Canvas, sc: Screen, g: Game, best: Best) {
        val u = sc.u
        art.text.textSize = u * TEXT
        art.text.textAlign = Paint.Align.LEFT
        art.text.color = WHITE
        canvas.drawText("${g.score}", u * MARGIN, u * TEXT_Y, art.text)
        art.text.textAlign = Paint.Align.RIGHT
        art.text.color = if (best.beaten && (g.tick / GLOW_TICKS) % 2 == 0L) WHITE else GOLD
        canvas.drawText("${best.score}", sc.w - u * MARGIN, u * TEXT_Y, art.text)
        val trophyX = sc.w - u * MARGIN - art.text.measureText("${best.score}") - u * TROPHY_GAP
        icons.trophy(canvas, trophyX, u * TROPHY_Y, u * TROPHY)
        wave(canvas, sc, g)
        queen(canvas, sc, g)
        if (!g.towing) shield(canvas, sc, g)
    }

    /** A little bug (a dot with two wings) and the wave's number, top middle. */
    private fun wave(canvas: Canvas, sc: Screen, g: Game) {
        val u = sc.u
        val cx = sc.w / 2 - u * WAVE_SHIFT
        val cy = u * TROPHY_Y
        art.fill.color = see(WING, WING_ALPHA)
        canvas.drawOval(cx - u * WING_W, cy - u * WING_H, cx, cy + u * WING_H / 2, art.fill)
        canvas.drawOval(cx, cy - u * WING_H, cx + u * WING_W, cy + u * WING_H / 2, art.fill)
        art.fill.color = see(BUG, 1f)
        canvas.drawCircle(cx, cy, u * BODY, art.fill)
        art.text.textAlign = Paint.Align.LEFT
        art.text.color = WHITE
        art.text.textSize = u * WAVE_TEXT
        canvas.drawText("${g.wave}", cx + u * WING_W * 2, u * WAVE_Y, art.text)
    }

    /** A queen's strength: plates and hits left, as a bar under the wave. */
    private fun queen(canvas: Canvas, sc: Screen, g: Game) {
        val q = g.bugs.firstOrNull { it.kind.boss } ?: return
        val full =
            q.kind.hits +
                if (q.kind == org.odclcslkrpb5k.bugswarm.core.BugKind.ARMORED_QUEEN) PLATES else 0
        val k = (q.hits + q.plates).toFloat() / full
        val u = sc.u
        val left = sc.w / 2 - u * BAR / 2
        val top = u * BAR_Y
        art.fill.color = see(BAR_BACK, BAR_BACK_ALPHA)
        canvas.drawRoundRect(
            left,
            top,
            left + u * BAR,
            top + u * BAR_H,
            u * BAR_H,
            u * BAR_H,
            art.fill,
        )
        art.fill.color = see(QUEEN, 1f)
        canvas.drawRoundRect(
            left,
            top,
            left + u * BAR * k,
            top + u * BAR_H,
            u * BAR_H,
            u * BAR_H,
            art.fill,
        )
    }

    /** Three pips under her ship: lit for the shield she has left. */
    private fun shield(canvas: Canvas, sc: Screen, g: Game) {
        val u = sc.u
        val y = sc.y(Field.SHIP_Y - PIPS_BELOW)
        for (i in 0 until Game.SHIELD) {
            val x = sc.x(g.x + (i - 1) * PIP_GAP)
            art.fill.color = if (i < g.shield) see(PIP_COLOR, 1f) else see(PIP_OUT, PIP_OUT_ALPHA)
            canvas.drawCircle(x, y, u * PIP, art.fill)
        }
    }

    private companion object {
        const val TEXT = 0.55f
        const val TEXT_Y = 0.75f
        const val MARGIN = 0.35f
        const val TROPHY = 0.55f
        const val TROPHY_Y = 0.52f
        const val TROPHY_GAP = 0.45f
        const val GLOW_TICKS = 15L
        const val WHITE = -0x1
        const val GOLD = 0xFFFFD54F.toInt()
        const val WAVE_SHIFT = 0.4f
        const val WING = 0xB2EBF2
        const val WING_ALPHA = 0.8f
        const val WING_W = 0.28f
        const val WING_H = 0.2f
        const val BUG = 0x9575CD
        const val BODY = 0.12f
        const val WAVE_TEXT = 0.45f
        const val WAVE_Y = 0.68f
        const val PLATES = 6
        const val BAR = 5f
        const val BAR_Y = 0.95f
        const val BAR_H = 0.14f
        const val BAR_BACK = 0x37474F
        const val BAR_BACK_ALPHA = 0.8f
        const val QUEEN = 0xD81B60
        const val PIPS_BELOW = 0.62f
        const val PIP_GAP = 0.3f
        const val PIP = 0.08f
        const val PIP_COLOR = 0x4DD0E1
        const val PIP_OUT = 0x455A64
        const val PIP_OUT_ALPHA = 0.7f
    }
}
