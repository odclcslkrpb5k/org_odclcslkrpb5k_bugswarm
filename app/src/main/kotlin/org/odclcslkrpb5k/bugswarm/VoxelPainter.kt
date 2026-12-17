package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import org.odclcslkrpb5k.bugswarm.core.Placed
import org.odclcslkrpb5k.bugswarm.core.Sprites
import org.odclcslkrpb5k.bugswarm.core.View
import org.odclcslkrpb5k.bugswarm.core.Voxel
import org.odclcslkrpb5k.bugswarm.core.Voxels

/**
 * Draws a model's placed cubes ([Voxels.place]), farthest first, each a square a little bigger than
 * its spacing (so no gaps show), farther ones a little darker so the shape reads. A model turned
 * the same way again is not placed again: the last few hundred are kept (a swarm sitting in its
 * places is the same few models, the same way round, every frame).
 */
class VoxelPainter(private val art: Art) {
    /** A model (the very list: models are made once and kept) turned one of [TURNS] ways. */
    private class Key(val model: List<Voxel>, val view: View) {
        override fun equals(other: Any?): Boolean =
            other is Key && other.model === model && other.view == view

        override fun hashCode(): Int = System.identityHashCode(model) * PRIME + view.hashCode()
    }

    private val placed =
        object : LinkedHashMap<Key, List<Placed>>(KEPT, LOAD, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, List<Placed>>?) =
                size > KEPT
        }

    /** How far every cube is washed towards [flashColor] (0 none, 1 all): a bug flinching. */
    var flash: Float = 0f
    var flashColor: Int = WHITE

    /** The cubes of [model] turned to [view], kept. */
    fun placed(model: List<Voxel>, view: View): List<Placed> =
        placed.getOrPut(Key(model, view)) { Voxels.place(model, view) }

    /** [model] turned to [view], its middle at ([cx], [cy]), [u] pixels a cube. */
    fun draw(canvas: Canvas, model: List<Voxel>, view: View, at: Pair<Float, Float>, u: Float) {
        draw(canvas, placed(model, view), at, u)
    }

    /** [cubes] already placed, their middle at [at], [u] pixels a cube. */
    fun draw(canvas: Canvas, cubes: List<Placed>, at: Pair<Float, Float>, u: Float) {
        if (cubes.isEmpty()) return
        val far = cubes.first().near
        val span = (cubes.last().near - far).coerceAtLeast(1f)
        val half = u * CUBE / 2
        val (cx, cy) = at
        for (p in cubes) {
            val light = DARKEST + (1 - DARKEST) * (p.near - far) / span
            val shaded = shade(Sprites.PALETTE.getValue(p.color), light)
            art.fill.color = if (flash > 0f) wash(shaded, flashColor, flash) else shaded
            val x = cx + p.x * u
            val y = cy - p.y * u
            canvas.drawRect(x - half, y - half, x + half, y + half, art.fill)
        }
    }

    private companion object {
        /** [color] with its red, green and blue scaled by [light]. */
        fun shade(color: Int, light: Float): Int {
            fun channel(shift: Int) = (((color ushr shift) and BYTE) * light).toInt() shl shift
            return (color and ALPHA_MASK) or channel(RED) or channel(GREEN) or channel(0)
        }

        /** [color] washed [k] of the way towards [to]. */
        fun wash(color: Int, to: Int, k: Float): Int {
            fun channel(shift: Int): Int {
                val a = (color ushr shift) and BYTE
                val b = (to ushr shift) and BYTE
                return (a + ((b - a) * k).toInt()) shl shift
            }
            return (color and ALPHA_MASK) or channel(RED) or channel(GREEN) or channel(0)
        }

        const val WHITE = 0xFFFFFF
        const val KEPT = 400
        const val LOAD = 0.75f
        const val PRIME = 31
        const val CUBE = 1.1f
        const val DARKEST = 0.62f
        const val BYTE = 0xFF
        const val RED = 16
        const val GREEN = 8
        const val ALPHA_MASK = -0x1000000
    }
}
