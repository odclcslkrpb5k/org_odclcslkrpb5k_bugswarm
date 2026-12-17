package org.odclcslkrpb5k.bugswarm.core

/**
 * Her ship: steered by tilt along the bottom, leaning into its moves; held, it fires steadily (a
 * spread three at a time, rapid fire twice as often, a helper drone firing beside her). Shots,
 * seeds and power-ups move on, and are gone off the screen.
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
        val main =
            if (g.has(PowerKind.SPREAD))
                listOf(Shot(g.x, nose, -SPREAD_VX), Shot(g.x, nose), Shot(g.x, nose, SPREAD_VX))
            else listOf(Shot(g.x, nose))
        val drone =
            if (g.has(PowerKind.DRONE)) listOf(Shot(droneX(g), nose - DRONE_BACK)) else emptyList()
        val every = if (g.has(PowerKind.RAPID)) RAPID_EVERY else EVERY
        return g.copy(
                shots = g.shots + main + drone,
                nextShot = g.tick + every,
                fired = g.fired + 1,
            )
            .hear(Happened.FIRED)
    }

    /** Where her helper drone flies: beside her on the left, or the right near the left edge. */
    fun droneX(g: Game): Float {
        val left = g.x - DRONE_GAP
        return if (left < Field.SHIP_EDGE) g.x + DRONE_GAP else left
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
    const val DRONE_GAP: Float = 1.3f
    private const val DRONE_BACK = 0.3f
    const val SEED_SPEED: Float = 3.6f
    private const val DROP_SPEED = 2.2f
    private const val OFF = 0.5f
}
