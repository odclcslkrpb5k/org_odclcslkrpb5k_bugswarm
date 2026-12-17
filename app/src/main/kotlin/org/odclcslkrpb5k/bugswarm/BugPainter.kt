package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import androidx.core.graphics.withRotation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import org.odclcslkrpb5k.bugswarm.core.Bug
import org.odclcslkrpb5k.bugswarm.core.BugKind
import org.odclcslkrpb5k.bugswarm.core.BugModels
import org.odclcslkrpb5k.bugswarm.core.Field
import org.odclcslkrpb5k.bugswarm.core.Game
import org.odclcslkrpb5k.bugswarm.core.Pop
import org.odclcslkrpb5k.bugswarm.core.Voxels

/**
 * The swarm and what flies about: each bug its model of cubes, nose the way it heads (a firefly
 * glowing round its tail, a diving bug a little bigger as if nearer); the stingers' glowing seeds;
 * popped bugs bursting into sparkles in their colors and gold coins tumbling up.
 */
class BugPainter(private val art: Art, private val cubes: VoxelPainter) {
    fun bugs(canvas: Canvas, sc: Screen, g: Game) {
        for (b in g.bugs) {
            if (b.y > Field.HEIGHT + OFF || b.x < -OFF || b.x > Field.WIDTH + OFF) continue
            draw(canvas, sc, b, g.tick)
        }
    }

    /** Bug [b] at [tick], where it is on [sc]. */
    fun draw(canvas: Canvas, sc: Screen, b: Bug, tick: Long) {
        val x = sc.x(b.x)
        val y = sc.y(b.y)
        val model = BugModels.of(b, tick)
        if (b.kind == BugKind.FIREFLY && model.any { it.color == 'L' }) {
            art.fill.color = see(GLOW, GLOW_ALPHA)
            canvas.drawCircle(x, y, sc.u * GLOW_SIZE, art.fill)
        }
        val turn = (b.heading / TURN).roundToInt() * TURN
        val near = if (b.flying == org.odclcslkrpb5k.bugswarm.core.Flying.DIVING) NEAR else 1f
        val cube = sc.u * near * if (b.kind.boss) QUEEN_CUBE else CUBE
        // Hit without popping, it flinches: a flash, and a queen jolts up and rocks.
        val flinch = (1f - (tick - b.hitAt).toFloat() / FLINCH_TICKS).coerceIn(0f, 1f)
        val jolt = if (b.kind.boss) sc.u * JOLT * flinch else 0f
        val rock = if (b.kind.boss) sin(tick * ROCK_SPEED) * ROCK * flinch else 0f
        // An angry queen glows red, pulsing.
        val anger = if (b.angry) ANGER * (1 + sin(tick * ANGER_SPEED)) / 2 else 0f
        cubes.flash = maxOf(flinch * FLASH, anger)
        cubes.flashColor = if (flinch * FLASH >= anger) WHITE else ANGRY_RED
        cubes.draw(canvas, model, Voxels.onField(turn, rock), x to y - jolt, cube)
        cubes.flash = 0f
    }

    /** The stingers' seeds: glowing green, pulsing. */
    fun seeds(canvas: Canvas, sc: Screen, g: Game) {
        val pulse = 1f + PULSE * sin(g.tick * PULSE_SPEED)
        for (s in g.seeds) {
            val x = sc.x(s.x)
            val y = sc.y(s.y)
            art.fill.color = see(SEED, SEED_HALO)
            canvas.drawCircle(x, y, sc.u * SEED_SIZE * 2 * pulse, art.fill)
            art.fill.color = see(SEED, 1f)
            canvas.drawCircle(x, y, sc.u * SEED_SIZE * pulse, art.fill)
        }
    }

    /** Popped bugs: sparkles flying out in the bug's colors and fading, coins tumbling up. */
    fun pops(canvas: Canvas, sc: Screen, g: Game) {
        for (p in g.pops) {
            val k = (g.tick - p.at).toFloat() / p.lasts
            when {
                p.plate >= 0 -> plate(canvas, sc, p, k)
                p.kind.boss -> Unit
                else -> {
                    sparkles(canvas, sc, p, k)
                    coins(canvas, sc, p, k)
                }
            }
        }
    }

    /** A queen's armour plate shot off: spinning away from her and falling, with silver sparks. */
    private fun plate(canvas: Canvas, sc: Screen, p: Pop, k: Float) {
        val (px, pz) = BugModels.PLATE_AT[p.plate]
        // She faces down the screen: her model's right is the screen's left.
        val ox = -px * QUEEN_CUBE
        val oy = -pz * QUEEN_CUBE
        val away = if (ox < 0) -1f else 1f
        val x = sc.x(p.x + ox + away * PLATE_FLY * k)
        val y = sc.y(p.y + oy + PLATE_RISE * k - PLATE_FALL * k * k)
        val half = sc.u * PLATE_SIZE * (1 - k * SHRINK / 2)
        canvas.withRotation(k * PLATE_SPIN * away, x, y) {
            art.fill.color = see(SILVER, 1 - k * k)
            drawRect(x - half, y - half, x + half, y + half, art.fill)
        }
        for (i in 0 until PLATE_SPARKS) {
            val a = i * 2 * PI.toFloat() / PLATE_SPARKS + p.at
            val r = sc.u * REACH * k
            art.fill.color = see(WHITE, 1 - k)
            canvas.drawCircle(x + cos(a) * r, y + sin(a) * r, sc.u * SPARKLE * (1 - k), art.fill)
        }
    }

    private fun sparkles(canvas: Canvas, sc: Screen, p: Pop, k: Float) {
        val count = if (p.kind.boss) BIG_SPARKLES else SPARKLES
        val reach = sc.u * (if (p.kind.boss) BIG_REACH else REACH) * (1 - (1 - k) * (1 - k))
        val color = SPARKLE_COLORS.getValue(p.kind)
        for (i in 0 until count) {
            val a = i * 2 * PI.toFloat() / count + p.at
            val r = reach * (SPARKLE_LEAST + (1 - SPARKLE_LEAST) * Field.unit(p.at, i.toLong(), 1))
            art.fill.color = see(if (i % WHITE_EVERY == 0) WHITE else color, 1 - k)
            val size = sc.u * SPARKLE * (1 - k * SHRINK)
            canvas.drawCircle(sc.x(p.x) + cos(a) * r, sc.y(p.y) + sin(a) * r, size, art.fill)
        }
    }

    private fun coins(canvas: Canvas, sc: Screen, p: Pop, k: Float) {
        val coins = if (p.kind.boss) BIG_COINS else COINS
        for (i in 0 until coins) {
            val spread = (i - (coins - 1) / 2f) * COIN_SPREAD
            val x = sc.x(p.x + spread * k)
            val y = sc.y(p.y + COIN_RISE * k - COIN_DROP * k * k)
            val spin = kotlin.math.abs(cos(k * COIN_SPIN + i))
            val r = sc.u * COIN
            art.fill.color = see(GOLD, 1 - k * k)
            canvas.drawOval(x - r * spin, y - r, x + r * spin, y + r, art.fill)
        }
    }

    private companion object {
        const val OFF = 1.5f
        const val TURN = (2 * PI / 64).toFloat()
        const val CUBE = 0.062f
        const val QUEEN_CUBE = 0.1f
        const val NEAR = 1.12f
        const val FLINCH_TICKS = 10f
        const val FLASH = 0.75f
        const val JOLT = 0.18f
        const val ROCK = 0.25f
        const val ROCK_SPEED = 1.3f
        const val ANGER = 0.35f
        const val ANGER_SPEED = 0.25f
        const val ANGRY_RED = 0xFF1744
        const val SILVER = 0xB0BEC5
        const val PLATE_SIZE = 0.2f
        const val PLATE_FLY = 2.5f
        const val PLATE_RISE = 1.5f
        const val PLATE_FALL = 4f
        const val PLATE_SPIN = 540f
        const val PLATE_SPARKS = 6
        const val GLOW = 0xC6FF00
        const val GLOW_ALPHA = 0.25f
        const val GLOW_SIZE = 0.55f
        const val SEED = 0x76FF03
        const val SEED_HALO = 0.3f
        const val SEED_SIZE = 0.09f
        const val PULSE = 0.2f
        const val PULSE_SPEED = 0.3f
        const val SPARKLES = 12
        const val BIG_SPARKLES = 40
        const val REACH = 0.9f
        const val BIG_REACH = 2.5f
        const val SPARKLE_LEAST = 0.5f
        const val SPARKLE = 0.07f
        const val SHRINK = 0.6f
        const val WHITE = 0xFFFFFF
        const val WHITE_EVERY = 3
        const val GOLD = 0xFFD54F
        const val COINS = 2
        const val BIG_COINS = 8
        const val COIN_SPREAD = 0.5f
        const val COIN_RISE = 1.6f
        const val COIN_DROP = 0.8f
        const val COIN_SPIN = 9f
        const val COIN = 0.1f
        val SPARKLE_COLORS =
            mapOf(
                BugKind.BEETLE to 0x26A69A,
                BugKind.JELLY to 0xF48FB1,
                BugKind.JELLYLET to 0xF48FB1,
                BugKind.MOTH to 0x9575CD,
                BugKind.FIREFLY to 0xC6FF00,
                BugKind.STINGER to 0xFFD54F,
                BugKind.MITE to 0xD81B60,
                BugKind.ARMORED_QUEEN to 0x9575CD,
                BugKind.SWARM_QUEEN to 0xC6FF00,
            )
    }
}
