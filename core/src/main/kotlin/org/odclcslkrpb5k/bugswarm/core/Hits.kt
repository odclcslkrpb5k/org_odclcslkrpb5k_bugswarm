package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.abs

/**
 * What touches what: her shots pop bugs (a beetle's shell cracks first, a queen's plates come off
 * first; a jelly splits in two; a firefly drops a power-up); a diving bug or a seed that reaches
 * her ship costs a shield (a moment's guard after, a bubble takes it for her; the last one tows
 * her); she takes a power-up by flying into it.
 */
internal object Hits {
    fun step(g: Game): Game = take(ship(shoot(g)))

    /** What her shots did this tick, gathered as it goes. */
    private class Tally(val g: Game) {
        val bugs = g.bugs.toMutableList()
        val shots = mutableListOf<Shot>()
        val drops = g.drops.toMutableList()
        val pops = g.pops.toMutableList()
        val heard = g.heard.toMutableList()
        var score = g.score
        var nextId = g.nextId
        var dropsMade = g.dropsMade

        fun done(): Game =
            g.copy(
                bugs = bugs,
                shots = shots,
                drops = drops,
                pops = pops,
                heard = heard,
                score = score,
                nextId = nextId,
                dropsMade = dropsMade,
            )
    }

    private fun shoot(g: Game): Game {
        val t = Tally(g)
        for (s in g.shots) {
            val i = t.bugs.indexOfFirst { hit(s, it) }
            if (i < 0) t.shots += s else struck(t, i)
        }
        return t.done()
    }

    /** Whether shot [s] is on bug [b] (or passed through it this tick). */
    private fun hit(s: Shot, b: Bug): Boolean {
        val r = b.kind.size
        val step = Arms.SHOT_SPEED * Field.DT
        return b.y < Field.HEIGHT && abs(s.x - b.x) < r && s.y >= b.y - r - step && s.y <= b.y + r
    }

    /** Bug [i] hit. */
    private fun struck(t: Tally, i: Int) {
        val b = t.bugs[i]
        when {
            b.plates > 0 -> {
                t.bugs[i] = b.copy(plates = b.plates - 1, hitAt = t.g.tick)
                t.score += PLATE_POINTS
                t.pops += Pop(b.kind, b.x, b.y, t.g.tick, plate = b.plates - 1)
                t.heard += Happened.CLANK
            }
            b.hits > 1 -> {
                t.bugs[i] = b.copy(hits = b.hits - 1, hitAt = t.g.tick)
                t.heard += Happened.CLANK
            }
            else -> popped(t, i)
        }
    }

    private fun popped(t: Tally, i: Int) {
        val b = t.bugs.removeAt(i)
        t.score += b.kind.points
        t.pops += Pop(b.kind, b.x, b.y, t.g.tick)
        t.heard += if (b.kind.boss) Happened.BOSS_DOWN else Happened.POPPED
        if (b.kind == BugKind.JELLY) {
            for (side in listOf(-1f, 1f)) {
                t.bugs +=
                    b.copy(
                        id = t.nextId++,
                        kind = BugKind.JELLYLET,
                        hits = 1,
                        flying = Flying.RETURNING,
                        since = t.g.tick,
                        offset = side * SPLIT,
                        fromX = b.x + side * SPLIT,
                        fromY = b.y,
                    )
            }
            t.heard += Happened.SPLIT
        }
        if (b.kind == BugKind.FIREFLY) {
            val pick =
                Field.unit(t.g.seed, t.dropsMade.toLong(), DROP_SALT) * PowerKind.entries.size
            t.drops += Drop(PowerKind.entries[pick.toInt() % PowerKind.entries.size], b.x, b.y)
            t.dropsMade++
        }
    }

    /** Divers and seeds that reach her ship: gone, and one hit to her (at most) this tick. */
    private fun ship(g: Game): Game {
        if (g.towing) return g
        val divers =
            g.bugs.filter { it.flying == Flying.DIVING && near(g, it.x, it.y, it.kind.size) }
        val seeds = g.seeds.filter { near(g, it.x, it.y, SEED_SIZE) }
        if (divers.isEmpty() && seeds.isEmpty()) return g
        val pops = divers.map { Pop(it.kind, it.x, it.y, g.tick) }
        val out =
            g.copy(
                bugs = g.bugs - divers.toSet(),
                seeds = g.seeds - seeds.toSet(),
                pops = g.pops + pops,
            )
        return hurt(if (divers.isEmpty()) out else out.hear(Happened.POPPED))
    }

    private fun near(g: Game, x: Float, y: Float, r: Float): Boolean =
        abs(x - g.x) < r + SHIP_HALF_WIDTH && abs(y - Field.SHIP_Y) < r + SHIP_HALF_HEIGHT

    private fun hurt(g: Game): Game =
        when {
            g.tick < g.guardUntil -> g
            g.has(PowerKind.BUBBLE) -> g.hear(Happened.BLOCKED)
            g.shield > 1 ->
                g.copy(shield = g.shield - 1, guardUntil = g.tick + GUARD).hear(Happened.HURT)
            else ->
                g.copy(
                        shield = 0,
                        towSince = g.tick,
                        score = (g.score - TOW_COST).coerceAtLeast(0),
                        calmThrough = g.wave + 1,
                        powers = Powers(),
                        shots = emptyList(),
                        tows = g.tows + 1,
                    )
                    .hear(Happened.WRECKED)
        }

    /** She takes a power-up she flies into (not while towed). */
    private fun take(g: Game): Game {
        if (g.towing) return g
        val got = g.drops.firstOrNull { near(g, it.x, it.y, DROP_SIZE) } ?: return g
        return g.copy(drops = g.drops - got, powers = g.powers.take(got.kind, g.tick))
            .hear(Happened.PICKED)
    }

    private const val PLATE_POINTS = 20
    private const val SPLIT = 0.4f
    private const val DROP_SALT = 21
    private const val SEED_SIZE = 0.12f
    private const val DROP_SIZE = 0.4f
    const val SHIP_HALF_WIDTH: Float = 0.5f
    private const val SHIP_HALF_HEIGHT = 0.35f

    /** A moment's guard after a hit, so one swoop does not cost two. */
    val GUARD: Long = Field.ticks(1.5f)

    /** Points a tow costs. */
    const val TOW_COST: Int = 50
    val POWER_TICKS: Long = Field.ticks(15f)
}
