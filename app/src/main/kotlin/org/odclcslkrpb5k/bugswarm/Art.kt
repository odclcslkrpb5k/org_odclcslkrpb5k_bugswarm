package org.odclcslkrpb5k.bugswarm

import android.graphics.Color
import android.graphics.Paint
import org.odclcslkrpb5k.bugswarm.core.Field

/** The paints the screens share. Main thread or the render thread only. */
class Art {
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    val line =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
    val text =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            isFakeBoldText = true
            setShadowLayer(SHADOW, 0f, 0f, Color.BLACK)
        }

    private companion object {
        const val SHADOW = 6f
    }
}

/**
 * The play field on a [w] by [h] canvas: [u] pixels a unit, the field centred across (it has the
 * screen's shape, so it fills a 16:10 screen); y up in the field, down on the screen.
 */
class Screen(val w: Float, val h: Float) {
    val u: Float = h / Field.HEIGHT
    private val left = (w - Field.WIDTH * u) / 2

    fun x(fx: Float): Float = left + fx * u

    fun y(fy: Float): Float = h - fy * u
}

/** [color] (opaque RGB) at [alpha] 0..1. */
fun see(color: Int, alpha: Float): Int =
    ((alpha.coerceIn(0f, 1f) * OPAQUE).toInt() shl ALPHA_SHIFT) or (color and RGB)

private const val OPAQUE = 255
private const val ALPHA_SHIFT = 24
private const val RGB = 0xFFFFFF
