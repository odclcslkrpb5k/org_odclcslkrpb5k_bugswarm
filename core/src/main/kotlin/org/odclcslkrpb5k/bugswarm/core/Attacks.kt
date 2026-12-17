package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.abs

/**
 * The swarm's attacks: now and then a bug leaves its place to dive at her (moths most often,
 * stingers next); a stinger fires a seed once a dive, and stingers in the swarm fire now and then;
 * a queen in armour fires two seeds at a time; the swarm queen sends out mites. Nothing attacks
 * while she is towed or between waves.
 */
internal object Attacks {
    fun step(g: Game): Game = if (g.towing || g.clearedAt != null) g else queens(sting(dive(g)))

    private fun dive(g: Game): Game {
        if (g.tick < g.nextDive) return g
        val diving = g.bugs.count { it.flying == Flying.DIVING && it.kind != BugKind.MITE }
        val ready = g.bugs.filter { it.flying == Flying.HOME && !it.kind.boss }
        val every = Waves.diveEvery(g)
        val later = g.tick + (every * (LEAST_WAIT + Field.unit(g.seed, g.tick, WAIT_SALT))).toLong()
        if (diving >= Waves.divers(g) || ready.isEmpty()) return g.copy(nextDive = later)
        val total = ready.sumOf { weight(it.kind) }
        var pick = (Field.unit(g.seed, g.tick, PICK_SALT) * total).toInt()
        val chosen = ready.first { b -> (pick < weight(b.kind)).also { pick -= weight(b.kind) } }
        val side = if (chosen.x < Field.WIDTH / 2) -1f else 1f
        val aim = (g.x + g.bank * LEAD).coerceIn(Field.SHIP_EDGE, Field.WIDTH - Field.SHIP_EDGE)
        val diver =
            chosen.copy(
                flying = Flying.DIVING,
                since = g.tick,
                fromX = chosen.x,
                fromY = chosen.y,
                aimX = aim,
                side = side,
            )
        return g.copy(bugs = g.bugs.map { if (it.id == chosen.id) diver else it }, nextDive = later)
    }

    private fun weight(kind: BugKind): Int =
        when (kind) {
            BugKind.MOTH -> MOTH_WEIGHT
            BugKind.STINGER -> STINGER_WEIGHT
            BugKind.BEETLE,
            BugKind.JELLY,
            BugKind.JELLYLET,
            BugKind.FIREFLY,
            BugKind.MITE,
            BugKind.ARMORED_QUEEN,
            BugKind.SWARM_QUEEN -> 1
        }

    private fun sting(g: Game): Game = swarmStings(divingStings(g))

    /** Stingers diving fire once, low enough. */
    private fun divingStings(g: Game): Game {
        var seeds = g.seeds
        val bugs =
            g.bugs.map { b ->
                val ready = b.kind == BugKind.STINGER && b.flying == Flying.DIVING && !b.fired
                if (ready && b.y < SEED_AT) {
                    seeds = seeds + seed(g, b.x, b.y)
                    b.copy(fired = true)
                } else b
            }
        val out = g.copy(bugs = bugs, seeds = seeds)
        return if (seeds.size > g.seeds.size) out.hear(Happened.SEED) else out
    }

    /** Now and then a stinger in the swarm fires. */
    private fun swarmStings(g: Game): Game {
        if (g.tick < g.nextSeed) return g
        val home = g.bugs.filter { it.kind == BugKind.STINGER && it.flying == Flying.HOME }
        val every = Field.ticks(if (Waves.calm(g)) SEED_EVERY * 2 else SEED_EVERY)
        val out = g.copy(nextSeed = g.tick + every)
        if (home.isEmpty()) return out
        val b = home[(Field.unit(g.seed, g.tick, SEED_SALT) * home.size).toInt() % home.size]
        return out.copy(seeds = out.seeds + seed(g, b.x, b.y)).hear(Happened.SEED)
    }

    /** A queen in armour fires two seeds; the swarm queen sends a mite, a few at a time. */
    private fun queens(g: Game): Game {
        val q = g.bugs.firstOrNull { it.kind.boss && it.flying == Flying.HOME }
        if (q == null || g.tick < g.nextLaunch) return g
        val every = QUEEN_EVERY / Waves.pace(g) / if (q.angry) Flight.ANGRY else 1f
        val next = g.copy(nextLaunch = g.tick + Field.ticks(every))
        if (q.kind == BugKind.ARMORED_QUEEN) {
            val two = listOf(seed(g, q.x - SPLAY, q.y - 1), seed(g, q.x + SPLAY, q.y - 1))
            return next.copy(seeds = g.seeds + two).hear(Happened.SEED)
        }
        if (g.bugs.count { it.kind == BugKind.MITE } >= MOST_MITES) return next
        val side = if (g.x < q.x) -1f else 1f
        val mite =
            Bug(g.nextId, BugKind.MITE, 0, 0, Flying.DIVING, g.tick, q.x, q.y - 1, side = side)
                .copy(aimX = g.x)
        return next.copy(bugs = g.bugs + mite, nextId = g.nextId + 1).hear(Happened.LAUNCHED)
    }

    /** A seed from ([x], [y]) falling towards where she is now. */
    private fun seed(g: Game, x: Float, y: Float): Seed {
        val fall = ((y - Field.SHIP_Y) / Arms.SEED_SPEED).coerceAtLeast(MIN_FALL)
        val vx =
            ((g.x - x) / fall).let { if (abs(it) > MOST_VX) MOST_VX * kotlin.math.sign(it) else it }
        return Seed(x, y - SEED_BELOW, vx)
    }

    private const val LEAST_WAIT = 0.7f
    private const val WAIT_SALT = 11
    private const val PICK_SALT = 12
    private const val SEED_SALT = 13
    private const val MOTH_WEIGHT = 5
    private const val STINGER_WEIGHT = 3

    /** How far ahead of her a diver aims, as she leans into a move. */
    private const val LEAD = 1.5f
    private const val SEED_AT = 6.5f
    private const val SEED_EVERY = 4f
    private const val QUEEN_EVERY = 1.6f
    private const val SPLAY = 0.7f
    private const val MOST_MITES = 5
    private const val MIN_FALL = 0.5f
    private const val MOST_VX = 1.5f
    private const val SEED_BELOW = 0.3f
}
