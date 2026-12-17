package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import kotlin.math.roundToInt
import org.odclcslkrpb5k.bugswarm.core.ShipModel
import org.odclcslkrpb5k.bugswarm.core.Sprites
import org.odclcslkrpb5k.bugswarm.core.Voxels

/**
 * Her ship drawn from its model of cubes ([ShipModel]), seen from above and a little behind, nose
 * up the screen; rolled into turns ([bank], -1 left to 1 right) and any [spin] on top (a tumble);
 * flames of cubes flickering behind each engine.
 */
class ShipPainter(private val cubes: VoxelPainter) {
    /** Her ship [width] across, centred on [at], leaning [bank], at [tick]. */
    fun draw(canvas: Canvas, at: Pair<Float, Float>, width: Float, bank: Float, tick: Long) {
        paint(canvas, at, width, bank * ROLL, tick)
    }

    /** As [draw], rolled [roll] radians (a wreck tumbling). */
    fun rolled(canvas: Canvas, at: Pair<Float, Float>, width: Float, roll: Float, tick: Long) {
        paint(canvas, at, width, roll, tick)
    }

    private fun paint(
        canvas: Canvas,
        at: Pair<Float, Float>,
        width: Float,
        roll: Float,
        tick: Long,
    ) {
        val lengths =
            ShipModel.ENGINES.indices.map { i ->
                val flicker = flicker(tick / FLICKER_TICKS + i * ENGINE_SALT)
                (FLAME * (1f - FLICKER + FLICKER * flicker)).roundToInt().coerceAtLeast(1)
            }
        val view = Voxels.onField(UP, roll)
        val placed = Voxels.place(ShipModel.VOXELS + ShipModel.flames(lengths), view)
        cubes.draw(canvas, placed, at, width / Sprites.SHIP.width)
    }

    private companion object {
        /** A number in 0..1, the same for the same [n], scrambled. */
        fun flicker(n: Long): Float {
            var h = (n * MIX).toInt()
            h = h xor (h ushr SHIFT)
            return (h and MASK) / MASK.toFloat()
        }

        const val UP = (Math.PI / 2).toFloat()

        /** A full roll into a turn, in radians (about 26 degrees). */
        const val ROLL = 0.45f
        const val FLAME = 4f
        const val FLICKER = 0.45f
        const val FLICKER_TICKS = 3L
        const val ENGINE_SALT = 7
        const val MIX = -0x61C8864680B583EBL
        const val SHIFT = 15
        const val MASK = 0xFF
    }
}
