package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import android.graphics.RectF
import kotlin.math.sin
import org.odclcslkrpb5k.bugswarm.core.Drop
import org.odclcslkrpb5k.bugswarm.core.Field
import org.odclcslkrpb5k.bugswarm.core.Game
import org.odclcslkrpb5k.bugswarm.core.PowerKind

/**
 * Her side of things beside the ship: her shots (glowing bolts), power-ups falling (a glowing gem
 * with its sign: a fan of three for spread, double arrows for rapid fire, a ring for the bubble, a
 * little ship for the drone), her shield bubble, and a ring round her ship running down as a
 * power-up wears off.
 */
class ShotPainter(private val art: Art) {
    private val box = RectF()

    fun shots(canvas: Canvas, sc: Screen, g: Game) {
        val w = sc.u * BOLT_WIDTH
        val l = sc.u * BOLT_LENGTH
        for (s in g.shots) {
            val x = sc.x(s.x)
            val y = sc.y(s.y)
            art.fill.color = see(BOLT, BOLT_HALO)
            box.set(x - w * 2, y - l, x + w * 2, y + l * HALO_TAIL)
            canvas.drawRoundRect(box, w * 2, w * 2, art.fill)
            art.fill.color = see(BOLT_CORE, 1f)
            box.set(x - w / 2, y - l, x + w / 2, y + l)
            canvas.drawRoundRect(box, w, w, art.fill)
        }
    }

    fun drops(canvas: Canvas, sc: Screen, g: Game) {
        val pulse = 1f + PULSE * sin(g.tick * PULSE_SPEED)
        for (d in g.drops) gem(canvas, sc.x(d.x), sc.y(d.y), sc.u * GEM * pulse, d)
    }

    private fun gem(canvas: Canvas, x: Float, y: Float, r: Float, d: Drop) {
        val color = COLORS.getValue(d.kind)
        art.fill.color = see(color, GEM_HALO)
        canvas.drawCircle(x, y, r * HALO, art.fill)
        art.fill.color = see(color, 1f)
        canvas.drawCircle(x, y, r, art.fill)
        sign(canvas, x, y, r * SIGN, d.kind)
    }

    /** Power-up [kind]'s sign, in white, [r] across from the middle at ([x], [y]). */
    private fun sign(canvas: Canvas, x: Float, y: Float, r: Float, kind: PowerKind) {
        art.fill.color = see(WHITE, 1f)
        art.line.color = see(WHITE, 1f)
        art.line.strokeWidth = r * STROKE
        when (kind) {
            PowerKind.SPREAD ->
                for (k in -1..1) canvas.drawLine(x, y + r, x + k * r * FAN, y - r, art.line)
            PowerKind.RAPID ->
                for (k in 0..1) {
                    val top = y - r + k * r * CHEVRON
                    canvas.drawLine(x - r, top + r * CHEVRON, x, top, art.line)
                    canvas.drawLine(x, top, x + r, top + r * CHEVRON, art.line)
                }
            PowerKind.BUBBLE -> canvas.drawCircle(x, y, r * RING, art.line)
            PowerKind.DRONE -> {
                canvas.drawLine(x, y - r, x - r, y + r, art.line)
                canvas.drawLine(x, y - r, x + r, y + r, art.line)
                canvas.drawLine(x - r, y + r, x + r, y + r, art.line)
            }
        }
    }

    /**
     * Her shield bubble (when she has it), and a ring for each power-up she has, one inside the
     * other, each running down as its time does.
     */
    fun power(canvas: Canvas, sc: Screen, g: Game, ship: Pair<Float, Float>) {
        val (x, y) = ship
        if (g.has(PowerKind.BUBBLE)) {
            val wobble = 1f + WOBBLE * sin(g.tick * WOBBLE_SPEED)
            art.fill.color = see(COLORS.getValue(PowerKind.BUBBLE), BUBBLE_ALPHA)
            canvas.drawCircle(x, y, sc.u * BUBBLE * wobble, art.fill)
        }
        art.line.strokeWidth = sc.u * RING_WIDTH
        PowerKind.entries
            .filter { g.has(it) }
            .forEachIndexed { n, kind ->
                val left = (g.powers.until(kind) - g.tick).toFloat() / Game.POWER_TICKS
                val r = sc.u * (RING_SIZE + n * RING_STEP)
                box.set(x - r, y - r, x + r, y + r)
                art.line.color = see(COLORS.getValue(kind), RING_ALPHA)
                canvas.drawArc(box, -QUARTER, FULL * left, false, art.line)
            }
    }

    private companion object {
        const val BOLT = 0x4DD0E1
        const val BOLT_CORE = 0xE0F7FA
        const val BOLT_WIDTH = 0.05f
        const val BOLT_LENGTH = 0.16f
        const val BOLT_HALO = 0.35f
        const val HALO_TAIL = 2f
        const val GEM = 0.26f
        const val GEM_HALO = 0.3f
        const val HALO = 1.6f
        const val SIGN = 0.5f
        const val STROKE = 0.28f
        const val FAN = 0.9f
        const val CHEVRON = 0.8f
        const val RING = 0.8f
        const val PULSE = 0.12f
        const val PULSE_SPEED = 0.2f
        const val WHITE = 0xFFFFFF
        const val WOBBLE = 0.04f
        const val WOBBLE_SPEED = 0.25f
        const val BUBBLE = 0.85f
        const val BUBBLE_ALPHA = 0.3f
        const val RING_SIZE = 1.0f
        const val RING_WIDTH = 0.06f
        const val RING_STEP = 0.14f
        const val RING_ALPHA = 0.8f
        const val QUARTER = 90f
        const val FULL = 360f
        val COLORS =
            mapOf(
                PowerKind.SPREAD to 0xFF8F00,
                PowerKind.RAPID to 0xE53935,
                PowerKind.BUBBLE to 0x4DD0E1,
                PowerKind.DRONE to 0x66BB6A,
            )
    }
}

/** Where on [sc] her ship is drawn in [g] (towed: as the tow has it). */
fun shipAt(sc: Screen, g: Game): Pair<Float, Float> = sc.x(g.x) to sc.y(Field.SHIP_Y)
