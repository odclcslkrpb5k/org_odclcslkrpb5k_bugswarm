package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.sin
import org.odclcslkrpb5k.bugswarm.core.Field

/**
 * Deep space behind the swarm: three layers of stars drifting down the screen (the near ones faster
 * and bigger, all twinkling), and soft nebulae drifting slower still.
 */
class SkyPainter(private val art: Art) {
    fun draw(canvas: Canvas, tick: Long) {
        val w = canvas.width.toFloat()
        val h = canvas.height.toFloat()
        val t = tick.toFloat() / Field.RATE
        canvas.drawColor(SPACE)
        for (n in NEBULAE.indices) {
            val x = w * Field.unit(SEED, n.toLong(), 1)
            val y =
                ((Field.unit(SEED, n.toLong(), 2) + t * NEBULA_SPEED) % WRAP) * h * WRAP -
                    h * NEBULA_OVER
            val r = h * (NEBULA_LEAST + Field.unit(SEED, n.toLong(), 3) * NEBULA_MORE)
            art.fill.shader =
                RadialGradient(x, y, r, see(NEBULAE[n], NEBULA_ALPHA), 0, Shader.TileMode.CLAMP)
            canvas.drawCircle(x, y, r, art.fill)
            art.fill.shader = null
        }
        for (layer in 0 until LAYERS) {
            val speed = LAYER_SPEED[layer]
            val size = h * LAYER_SIZE[layer]
            for (i in 0 until STARS) {
                val n = (layer * STARS + i).toLong()
                val x = w * Field.unit(SEED, n, STAR_X)
                val y = ((Field.unit(SEED, n, STAR_Y) + t * speed) % 1f) * h
                val twinkle = TWINKLE + (1 - TWINKLE) * (sin(t * TWINKLE_SPEED + n) + 1) / 2
                art.fill.color = see(STAR, twinkle * LAYER_LIGHT[layer])
                canvas.drawCircle(x, y, size, art.fill)
            }
        }
    }

    private companion object {
        const val SPACE = 0xFF0B0B1E.toInt()
        const val STAR = 0xE8E8FF
        const val SEED = 2027L
        const val LAYERS = 3
        const val STARS = 45
        val LAYER_SPEED = floatArrayOf(0.02f, 0.05f, 0.11f)
        val LAYER_SIZE = floatArrayOf(0.0012f, 0.0019f, 0.0028f)
        val LAYER_LIGHT = floatArrayOf(0.45f, 0.7f, 1f)
        const val STAR_X = 4
        const val STAR_Y = 5
        const val TWINKLE = 0.55f
        const val TWINKLE_SPEED = 2.3f
        val NEBULAE = intArrayOf(0x5E35B1, 0x00897B, 0xAD1457)
        const val NEBULA_SPEED = 0.004f
        const val NEBULA_ALPHA = 0.22f
        const val NEBULA_LEAST = 0.25f
        const val NEBULA_MORE = 0.25f
        const val NEBULA_OVER = 0.25f
        const val WRAP = 1.5f
    }
}
