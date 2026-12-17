package org.odclcslkrpb5k.bugswarm.core

/**
 * The game going on: her ship towed away and back; a wave cleared, a pause, the next flying in (a
 * queen's every fourth); the swarm's beat, quicker as it thins; old pops and power-ups gone.
 */
object Progress {
    internal fun step(g: Game): Game = beat(next(cleared(expire(g))))

    /** Wave [n] setting off now. */
    internal fun begin(g: Game, n: Int): Game {
        val bugs = Waves.make(g.seed, n, g.tick)
        return g.copy(
            wave = n,
            waveSince = g.tick,
            cols = Waves.cols(n),
            count = bugs.size,
            bugs = bugs,
            nextId = bugs.size,
            clearedAt = null,
            seeds = emptyList(),
            nextDive = g.tick + FIRST_DIVE,
            nextSeed = g.tick + FIRST_DIVE,
            nextLaunch = g.tick + FIRST_DIVE,
            nextBeat = g.tick,
        )
    }

    private fun expire(g: Game): Game {
        return g.copy(
            pops = g.pops.filter { g.tick - it.at < it.lasts },
            powers = g.powers.expire(g.tick),
        )
    }

    private fun cleared(g: Game): Game =
        if (g.clearedAt == null && g.bugs.isEmpty())
            g.copy(clearedAt = g.tick).hear(Happened.CLEARED)
        else g

    private fun next(g: Game): Game {
        val at = g.clearedAt
        val pause = if (Waves.boss(g.wave)) QUEEN_PAUSE else PAUSE
        if (at == null || g.tick - at < pause || g.towing) return g
        val n = g.wave + 1
        return begin(g, n).hear(if (Waves.boss(n)) Happened.BOSS else Happened.WAVE)
    }

    private fun beat(g: Game): Game {
        val quiet = g.clearedAt != null || g.towing || g.count == 0
        if (quiet || g.tick < g.nextBeat) return g
        val share = g.bugs.size.toFloat() / g.count
        val every = BEAT_QUICK + ((BEAT_SLOW - BEAT_QUICK) * share).toLong()
        return g.copy(nextBeat = g.tick + every).hear(Happened.BEAT)
    }

    private val FIRST_DIVE = Field.ticks(5f)
    private val PAUSE = Field.ticks(2.5f)

    /** After a queen: her blast plays out before the next wave flies in. */
    private val QUEEN_PAUSE = Field.ticks(4.5f)
    val POP_TICKS: Long = Field.ticks(1f)
    val BLAST_TICKS: Long = Field.ticks(3f)
    private val BEAT_SLOW = Field.ticks(0.9f)
    private val BEAT_QUICK = Field.ticks(0.3f)
}

/** Her ship towed: wrecked, the truck hauls it away, and it flies back with full shields. */
object Tow {
    internal fun step(g: Game): Game {
        val since = g.towSince ?: return g
        val age = g.tick - since
        return when {
            age == TRUCK_AT -> g.hear(Happened.TOWED)
            age >= TICKS ->
                g.copy(
                        towSince = null,
                        shield = Game.SHIELD,
                        guardUntil = g.tick + Hits.GUARD,
                        x = Field.WIDTH / 2,
                        bank = 0f,
                    )
                    .hear(Happened.BACK)
            else -> g
        }
    }

    /** The whole tow; the truck arrives [TRUCK_AT] in; her ship flies back in from [BACK_AT]. */
    val TICKS: Long = Field.ticks(6f)
    val TRUCK_AT: Long = Field.ticks(1.2f)
    val BACK_AT: Long = Field.ticks(4.6f)
}
