package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.cos
import kotlin.math.sin

/** A cube of a model: [x] across (right +), [y] up, [z] forward (the nose +), and its color key. */
data class Voxel(val x: Float, val y: Float, val z: Float, val color: Char)

/** A cube on the screen: across and up from the model's middle (in cubes), how near, its color. */
data class Placed(val x: Float, val y: Float, val near: Float, val color: Char)

/**
 * Which way the camera sees a model: rolled by [roll] (radians, + dips the right side), turned by
 * [yaw] (+ swings the nose right), and seen from [pitch] above (+) or below (-).
 */
data class View(val roll: Float = 0f, val yaw: Float = 0f, val pitch: Float = 0f)

/**
 * Models made of cubes, and how they look from the camera, which looks down on the play field from
 * a little behind her ship (so a model shows its top and a sliver of its front).
 */
object Voxels {
    /**
     * How the camera sees a model on the field heading [heading] (radians: 0 right, up +; its nose
     * that way on the screen), rolled [roll] (+ dips its right side).
     */
    fun onField(heading: Float, roll: Float = 0f): View =
        View(roll = roll, yaw = QUARTER - heading, pitch = PITCH)

    /** [voxels] turned to [view] and laid on the screen, farthest first (so nearer ones cover). */
    fun place(voxels: List<Voxel>, view: View): List<Placed> {
        val cr = cos(view.roll)
        val sr = sin(view.roll)
        val cy = cos(view.yaw)
        val sy = sin(view.yaw)
        val cp = cos(view.pitch)
        val sp = sin(view.pitch)
        return voxels
            .map { v ->
                val x1 = v.x * cr + v.y * sr
                val y1 = v.y * cr - v.x * sr
                val x2 = x1 * cy + v.z * sy
                val z2 = v.z * cy - x1 * sy
                Placed(x2, y1 * cp + z2 * sp, y1 * sp - z2 * cp, v.color)
            }
            .sortedBy { it.near }
    }

    /**
     * A model from a top-down picture [rows] (the first row the nose), [layers] cubes thick: the
     * picture's colors on top, [under] below (a color for each of the picture's, else the same).
     * [towards] turns its nose to the camera instead of away.
     */
    fun fromTop(
        rows: List<String>,
        under: Map<Char, Char>,
        layers: Int,
        towards: Boolean,
    ): List<Voxel> {
        val width = rows.maxOf { it.length }
        val facing = if (towards) -1f else 1f
        return rows.indices.flatMap { r ->
            rows[r]
                .withIndex()
                .filter { it.value != '.' }
                .flatMap { (c, color) ->
                    (0 until layers).map { k ->
                        Voxel(
                            c - (width - 1) / 2f,
                            (layers - 1) / 2f - k,
                            facing * ((rows.size - 1) / 2f - r),
                            if (k == 0) color else under[color] ?: color,
                        )
                    }
                }
        }
    }

    /** How wide [voxels] are, side to side, in cubes. */
    fun width(voxels: List<Voxel>): Float = voxels.maxOf { it.x } - voxels.minOf { it.x } + 1

    private const val QUARTER = (Math.PI / 2).toFloat()

    /** Looking down at the field from a little behind her (about 66 degrees). */
    const val PITCH: Float = 1.15f
}
