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

    /** [model] turned to [view], its middle at ([cx], [cy]), [u] pixels a cube. */
    fun draw(canvas: Canvas, model: List<Voxel>, view: View, at: Pair<Float, Float>, u: Float) {
        val cubes = placed.getOrPut(Key(model, view)) { Voxels.place(model, view) }
        draw(canvas, cubes, at, u)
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
            art.fill.color = shade(Sprites.PALETTE.getValue(p.color), light)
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

        /** How many ways a model turns, for keeping: headings are rounded to these. */
        const val TURNS = 64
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
