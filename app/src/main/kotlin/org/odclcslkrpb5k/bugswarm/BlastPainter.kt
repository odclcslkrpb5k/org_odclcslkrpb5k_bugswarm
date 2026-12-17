package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import org.odclcslkrpb5k.bugswarm.core.Bug
import org.odclcslkrpb5k.bugswarm.core.BugModels
import org.odclcslkrpb5k.bugswarm.core.Field
import org.odclcslkrpb5k.bugswarm.core.Flying
import org.odclcslkrpb5k.bugswarm.core.Game
import org.odclcslkrpb5k.bugswarm.core.Pop
import org.odclcslkrpb5k.bugswarm.core.Sprites
import org.odclcslkrpb5k.bugswarm.core.Voxels

/**
 * A queen's end: a white flash over everything, the screen shaking, two shockwaves rolling out,
 * fireballs bursting one after another around her, her cubes flying apart and tumbling down, and a
 * fountain of gold coins. About three seconds.
 */
class BlastPainter(private val art: Art, private val cubes: VoxelPainter) {
    private fun blasts(g: Game): List<Pop> = g.pops.filter { it.kind.boss && it.plate < 0 }

    /** How far to shake the field now: hard at first, dying away within a second. */
    fun shake(sc: Screen, g: Game): Pair<Float, Float> {
        val p = blasts(g).maxByOrNull { it.at } ?: return 0f to 0f
        val k = 1f - (g.tick - p.at).toFloat() / SHAKE_TICKS
        if (k <= 0f) return 0f to 0f
        val a = sc.u * SHAKE * k * k
        return a * sin(g.tick * SHAKE_X) to a * cos(g.tick * SHAKE_Y)
    }

    /** The flash, over everything, in a blast's first moment. */
    fun flash(canvas: Canvas, g: Game) {
        val p = blasts(g).maxByOrNull { it.at } ?: return
        val k = 1f - (g.tick - p.at).toFloat() / FLASH_TICKS
        if (k > 0f) canvas.drawColor(see(WHITE, k * FLASH))
    }

    fun draw(canvas: Canvas, sc: Screen, g: Game) {
        for (p in blasts(g)) {
            val age = g.tick - p.at
            val k = age.toFloat() / p.lasts
            waves(canvas, sc, p, age)
            shatter(canvas, sc, p, age)
            fireballs(canvas, sc, p, age)
            coins(canvas, sc, p, k)
        }
    }

    private fun waves(canvas: Canvas, sc: Screen, p: Pop, age: Long) {
        for (n in 0 until WAVES) {
            val t = (age - n * WAVE_GAP).toFloat() / WAVE_TICKS
            if (t !in 0f..1f) continue
            art.line.color = see(if (n == 0) WHITE else GOLD, 1 - t)
            art.line.strokeWidth = sc.u * WAVE_WIDTH * (1 - t)
            canvas.drawCircle(sc.x(p.x), sc.y(p.y), sc.u * WAVE_REACH * sqrt(t), art.line)
        }
    }

    /** Her cubes flying out from where they were, then falling, fading as they go. */
    private fun shatter(canvas: Canvas, sc: Screen, p: Pop, age: Long) {
        val model = BugModels.of(Bug(0, p.kind, 0, 0, Flying.HOME, 0, p.x, p.y), p.at)
        val placed = cubes.placed(model, Voxels.onField(Bug.DOWN))
        val t = age.toFloat() / Field.RATE
        val fade = (1f - age.toFloat() / p.lasts).coerceIn(0f, 1f)
        val size = sc.u * CUBE
        for ((i, c) in placed.withIndex()) {
            if (i % SHARD_EVERY != 0) continue
            val ox = c.x * CUBE
            val oy = c.y * CUBE
            val d = sqrt(ox * ox + oy * oy).coerceAtLeast(MIN_D)
            val speed = SHARD_SPEED * (SHARD_LEAST + Field.unit(p.at, i.toLong(), 1))
            val x = sc.x(p.x + ox + ox / d * speed * t)
            val y = sc.y(p.y + oy + (oy / d * speed + SHARD_UP) * t - GRAVITY * t * t)
            art.fill.color = see(Sprites.PALETTE.getValue(c.color) and RGB, fade)
            val half = size * (SHARD_SIZE - fade * SHARD_GROW) / 2
            canvas.drawRect(x - half, y - half, x + half, y + half, art.fill)
        }
    }

    /** Fireballs bursting one after another around her: white hot, then yellow, orange, gone. */
    private fun fireballs(canvas: Canvas, sc: Screen, p: Pop, age: Long) {
        for (n in 0 until FIREBALLS) {
            val t = (age - n * FIRE_GAP).toFloat() / FIRE_TICKS
            if (t !in 0f..1f) continue
            val a = Field.unit(p.at, n.toLong(), 2) * 2 * PI.toFloat()
            val r = if (n == 0) 0f else FIRE_SPREAD * Field.unit(p.at, n.toLong(), 3)
            val x = sc.x(p.x + cos(a) * r)
            val y = sc.y(p.y + sin(a) * r)
            val size = sc.u * FIRE_SIZE * (if (n == 0) BIG else 1f) * sqrt(t)
            art.fill.color = see(ORANGE, (1 - t) * FIRE_ALPHA)
            canvas.drawCircle(x, y, size, art.fill)
            art.fill.color = see(YELLOW, (1 - t) * FIRE_ALPHA)
            canvas.drawCircle(x, y, size * INNER, art.fill)
            art.fill.color = see(WHITE, (1 - t * 2).coerceAtLeast(0f))
            canvas.drawCircle(x, y, size * CORE, art.fill)
        }
    }

    private fun coins(canvas: Canvas, sc: Screen, p: Pop, k: Float) {
        for (i in 0 until COINS) {
            val a = (i.toFloat() / COINS - HALF) * COIN_FAN
            val speed = COIN_SPEED * (SHARD_LEAST + Field.unit(p.at, i.toLong(), 4))
            val t = k * p.lasts / Field.RATE
            val x = sc.x(p.x + sin(a) * speed * t)
            val y = sc.y(p.y + cos(a) * speed * t - GRAVITY * t * t)
            val spin = kotlin.math.abs(cos(t * COIN_SPIN + i))
            val r = sc.u * COIN
            art.fill.color = see(GOLD, 1 - k * k)
            canvas.drawOval(x - r * spin, y - r, x + r * spin, y + r, art.fill)
        }
    }

    private companion object {
        const val WHITE = 0xFFFFFF
        const val GOLD = 0xFFD54F
        const val YELLOW = 0xFFEE58
        const val ORANGE = 0xFF6D00
        const val RGB = 0xFFFFFF
        const val SHAKE_TICKS = 60f
        const val SHAKE = 0.3f
        const val SHAKE_X = 2.1f
        const val SHAKE_Y = 2.9f
        const val FLASH_TICKS = 18f
        const val FLASH = 0.8f
        const val WAVES = 2
        const val WAVE_GAP = 12L
        const val WAVE_TICKS = 50f
        const val WAVE_WIDTH = 0.35f
        const val WAVE_REACH = 9f
        const val CUBE = 0.1f
        const val SHARD_EVERY = 2
        const val SHARD_SPEED = 6f
        const val SHARD_LEAST = 0.4f
        const val SHARD_UP = 2f
        const val SHARD_SIZE = 1.6f
        const val SHARD_GROW = 0.4f
        const val MIN_D = 0.05f
        const val GRAVITY = 4f
        const val FIREBALLS = 7
        const val FIRE_GAP = 9L
        const val FIRE_TICKS = 40f
        const val FIRE_SPREAD = 1.8f
        const val FIRE_SIZE = 0.9f
        const val BIG = 2f
        const val FIRE_ALPHA = 0.85f
        const val INNER = 0.65f
        const val CORE = 0.35f
        const val COINS = 24
        const val HALF = 0.5f
        const val COIN_FAN = 2.2f
        const val COIN_SPEED = 7f
        const val COIN_SPIN = 9f
        const val COIN = 0.12f
    }
}
