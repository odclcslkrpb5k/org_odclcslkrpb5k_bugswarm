package org.odclcslkrpb5k.bugswarm.core

/**
 * Her ship: steered by tilt along the bottom, leaning into its moves; held, it fires steadily (a
 * spread three at a time, rapid fire twice as often, sidekicks beside her firing the same way).
 * Shots, seeds and power-ups move on, and are gone off the screen.
 */
internal object Arms {
    fun steer(g: Game, c: Controls): Game {
        val s = c.steer.coerceIn(-1f, 1f)
        val x =
            (g.x + s * SPEED * Field.DT).coerceIn(Field.SHIP_EDGE, Field.WIDTH - Field.SHIP_EDGE)
        return g.copy(x = x, bank = g.bank + (s - g.bank) * BANK_EASE)
    }

    fun fire(g: Game, c: Controls): Game {
        if (!c.firing || g.tick < g.nextShot) return g
        val nose = Field.SHIP_Y + NOSE
        val spread = g.has(PowerKind.SPREAD)
        val sidekicks = g.sidekicks.flatMap { volley(it, nose - SIDEKICK_BACK, spread) }
        val every = if (g.has(PowerKind.RAPID)) RAPID_EVERY else EVERY
        val shots = g.shots + volley(g.x, nose, spread) + sidekicks
        return g.copy(shots = shots, nextShot = g.tick + every, fired = g.fired + 1)
            .hear(Happened.FIRED)
    }

    /** One ship's shots from ([x], [y]): three fanned with a spread, else one. */
    private fun volley(x: Float, y: Float, spread: Boolean): List<Shot> =
        if (spread) listOf(Shot(x, y, -SPREAD_VX), Shot(x, y), Shot(x, y, SPREAD_VX))
        else listOf(Shot(x, y))

    /**
     * Where sidekick [i] flies: left of her, right, further left, further right; one that would be
     * off the screen flies on her other side instead.
     */
    fun sidekickX(g: Game, i: Int): Float {
        val side = if (i % 2 == 0) -1f else 1f
        val gap = SIDEKICK_GAP * (1 + i / 2)
        val x = g.x + side * gap
        val inside = x in SIDEKICK_EDGE..Field.WIDTH - SIDEKICK_EDGE
        return if (inside) x else g.x - side * gap
    }

    fun move(g: Game): Game =
        g.copy(
            shots =
                g.shots
                    .map { it.copy(x = it.x + it.vx * Field.DT, y = it.y + SHOT_SPEED * Field.DT) }
                    .filter { it.y < Field.HEIGHT + OFF },
            seeds =
                g.seeds
                    .map { it.copy(x = it.x + it.vx * Field.DT, y = it.y - SEED_SPEED * Field.DT) }
                    .filter { it.y > -OFF },
            drops =
                g.drops.map { it.copy(y = it.y - DROP_SPEED * Field.DT) }.filter { it.y > -OFF },
        )

    /** Her speed at full tilt, units a second. */
    const val SPEED: Float = 10f
    private const val BANK_EASE = 0.15f
    const val NOSE: Float = 0.5f
    const val SHOT_SPEED: Float = 18f
    private const val SPREAD_VX = 3f
    private val EVERY = Field.ticks(0.2f)
    private val RAPID_EVERY = Field.ticks(0.1f)
    const val SIDEKICK_GAP: Float = 1.2f
    private const val SIDEKICK_BACK = 0.3f
    private const val SIDEKICK_EDGE = 0.4f
    const val SEED_SPEED: Float = 3.6f
    private const val DROP_SPEED = 2.2f
    private const val OFF = 0.5f
}
