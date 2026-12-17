package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.odclcslkrpb5k.bugswarm.core.Field
import org.odclcslkrpb5k.bugswarm.core.Game
import org.odclcslkrpb5k.bugswarm.core.Tow
import org.odclcslkrpb5k.bugswarm.core.TowTruck
import org.odclcslkrpb5k.bugswarm.core.View

/**
 * Her ship towed: it bursts with sparks and tumbles where it was hit; the space tow truck comes
 * down beside it, its light flashing, hooks it, and hauls it away to the left; then her ship flies
 * back up from below, good as new.
 */
class TowPainter(
    private val art: Art,
    private val cubes: VoxelPainter,
    private val ship: ShipPainter,
) {
    fun draw(canvas: Canvas, sc: Screen, g: Game) {
        val since = g.towSince ?: return
        val age = g.tick - since
        val width = sc.u * SHIP
        val hit = sc.x(g.x) to sc.y(Field.SHIP_Y)
        when {
            age < Tow.TRUCK_AT -> {
                ship.rolled(canvas, hit, width, age * TUMBLE, g.tick)
                sparks(canvas, sc, hit, age)
            }
            age < Tow.BACK_AT -> hauled(canvas, sc, g, age)
            else -> {
                val k = (age - Tow.BACK_AT).toFloat() / (Tow.TICKS - Tow.BACK_AT)
                val y = BELOW + (Field.SHIP_Y - BELOW) * (1 - (1 - k) * (1 - k))
                ship.draw(canvas, sc.x(Field.WIDTH / 2) to sc.y(y), width, 0f, g.tick)
            }
        }
    }

    /**
     * The truck down from above, beside her wreck (facing left, its crane at the back, on the
     * right), then away to the left with her on its line behind it.
     */
    private fun hauled(canvas: Canvas, sc: Screen, g: Game, age: Long) {
        val k = (age - Tow.TRUCK_AT).toFloat() / (Tow.BACK_AT - Tow.TRUCK_AT)
        val arrive = (k / ARRIVE).coerceAtMost(1f)
        val leave = ((k - ARRIVE) / (1 - ARRIVE)).coerceIn(0f, 1f)
        val stop = g.x - LINE
        val truckX = stop + (-OUT - stop) * leave * leave
        val drop = (1 - arrive) * (1 - arrive)
        val truckY = sc.y(Field.SHIP_Y + TRUCK_UP + (Field.HEIGHT + OUT) * drop)
        val shipX = if (k < ARRIVE) g.x else truckX + LINE
        val lit = (g.tick / FLASH) % 2 == 0L
        val model = if (lit) TowTruck.LIT else TowTruck.DARK
        cubes.draw(canvas, model, TRUCK_VIEW, sc.x(truckX) to truckY, sc.u * TRUCK_CUBE)
        if (k >= ARRIVE * HOOKED) {
            art.line.color = see(LINE_COLOR, 1f)
            art.line.strokeWidth = sc.u * LINE_WIDTH
            canvas.drawLine(sc.x(truckX + HOOK), truckY, sc.x(shipX), sc.y(Field.SHIP_Y), art.line)
        }
        ship.rolled(canvas, sc.x(shipX) to sc.y(Field.SHIP_Y), sc.u * SHIP, ADRIFT, g.tick)
    }

    private fun sparks(canvas: Canvas, sc: Screen, at: Pair<Float, Float>, age: Long) {
        val k = age.toFloat() / Tow.TRUCK_AT
        for (i in 0 until SPARKS) {
            val a = i * 2 * PI.toFloat() / SPARKS + age * SPARK_TURN
            val r = sc.u * SPARK_REACH * (k + Field.unit(age, i.toLong(), 1) * (1 - k))
            art.fill.color = see(if (i % 2 == 0) YELLOW else ORANGE, 1 - k)
            canvas.drawCircle(at.first + cos(a) * r, at.second + sin(a) * r, sc.u * SPARK, art.fill)
        }
    }

    private companion object {
        const val SHIP = 1.15f
        const val TUMBLE = 0.12f
        const val ADRIFT = 0.5f
        const val BELOW = -1.5f
        const val ARRIVE = 0.35f
        const val HOOKED = 0.8f
        const val OUT = 4f
        const val LINE = 2.2f
        const val HOOK = 1.1f
        const val TRUCK_UP = 0.35f
        const val TRUCK_CUBE = 0.11f
        const val FLASH = 10L
        val TRUCK_VIEW = View(yaw = PI.toFloat(), pitch = 0.35f)
        const val LINE_COLOR = 0xB0BEC5
        const val LINE_WIDTH = 0.04f
        const val SPARKS = 14
        const val SPARK_TURN = 0.05f
        const val SPARK_REACH = 1.2f
        const val SPARK = 0.07f
        const val YELLOW = 0xFFD54F
        const val ORANGE = 0xFF8F00
    }
}
