package org.odclcslkrpb5k.bugswarm.core

/**
 * The waves: who flies in, how fast, and how often they dive. Every fourth wave is a queen's (in
 * armour, with a row of moths; or the swarm queen alone, sending out mites). Other waves grow from
 * two rows of six to four rows of eight: beetles at the bottom, moths, jellies, stingers on top,
 * with fireflies (power-ups) among them; from the sixth some bugs are mixed at random. A wave after
 * a tow is calmer.
 */
internal object Waves {
    /** Whether wave [n] is a queen's. */
    fun boss(n: Int): Boolean = n % BOSS_EVERY == 0

    /** How many columns wave [n]'s swarm has. */
    fun cols(n: Int): Int = if (boss(n)) BOSS_COLS else minOf(FIRST_COLS + (n - 1) / 2, MOST_COLS)

    /** Wave [n]'s bugs for [seed], setting off from [tick] (row by row, alternate sides). */
    fun make(seed: Long, n: Int, tick: Long): List<Bug> {
        if (boss(n)) return queen(n, tick)
        val rows = rows(n)
        val cols = cols(n)
        return (0 until rows).flatMap { row ->
            (0 until cols).map { col ->
                val i = row * cols + col
                val side = if (row % 2 == 0) -1f else 1f
                val start = tick + row * ROW_GAP + col * BUG_GAP
                val kind = kind(seed, n, i, rows - 1 - row)
                Bug(i, kind, col, row, Flying.ENTERING, start, OFF_X, Field.HEIGHT + 1, side = side)
            }
        }
    }

    private fun rows(n: Int): Int = minOf(FIRST_ROWS + (n - 1) / 2, MOST_ROWS)

    /** The kind of bug [i] in wave [n], [fromBottom] rows up (a few fireflies among them). */
    private fun kind(seed: Long, n: Int, i: Int, fromBottom: Int): BugKind {
        val fireflies = 1 + n / FIREFLY_EVERY
        val pick = (Field.unit(seed, n.toLong(), i) * rows(n) * cols(n)).toInt()
        val mixed = n >= MIXED_FROM && Field.unit(seed, n.toLong() * MIX + i, 1) < MIXED_SHARE
        return when {
            fromBottom > 0 && pick < fireflies -> BugKind.FIREFLY
            mixed -> ROWS[(Field.unit(seed, i.toLong(), n) * ROWS.size).toInt() % ROWS.size]
            else -> ROWS[fromBottom]
        }
    }

    private fun queen(n: Int, tick: Long): List<Bug> {
        val armored = (n / BOSS_EVERY) % 2 == 1
        val kind = if (armored) BugKind.ARMORED_QUEEN else BugKind.SWARM_QUEEN
        val plates = if (armored) PLATES else 0
        val queen =
            Bug(0, kind, 0, 0, Flying.ENTERING, tick, OFF_X, Field.HEIGHT + 1, plates = plates)
        if (!armored) return listOf(queen)
        return listOf(queen) +
            (0 until BOSS_COLS).map { col ->
                val side = if (col % 2 == 0) -1f else 1f
                val start = tick + ROW_GAP + col * BUG_GAP
                Bug(
                    col + 1,
                    BugKind.MOTH,
                    col,
                    2,
                    Flying.ENTERING,
                    start,
                    OFF_X,
                    Field.HEIGHT + 1,
                    side,
                )
            }
    }

    /** How fast the swarm flies in [g]: a little faster each wave, slower when calm. */
    fun pace(g: Game): Float {
        val p = (1f + (g.wave - 1) * PACE_PER_WAVE).coerceAtMost(MOST_PACE)
        return if (calm(g)) p * CALM_PACE else p
    }

    /** Whether [g] is calmer, after a tow. */
    fun calm(g: Game): Boolean = g.wave <= g.calmThrough

    /** Ticks between one dive and the next in [g] (shorter each wave, longer when calm). */
    fun diveEvery(g: Game): Long {
        val s = (FIRST_DIVE - (g.wave - 1) * DIVE_FASTER).coerceAtLeast(QUICKEST_DIVE)
        return Field.ticks(if (calm(g)) s * CALM_DIVES else s)
    }

    /** How many bugs may dive at once in [g]. */
    fun divers(g: Game): Int = minOf(1 + g.wave / 2, MOST_DIVERS)

    private val ROWS = listOf(BugKind.BEETLE, BugKind.MOTH, BugKind.JELLY, BugKind.STINGER)
    private const val BOSS_EVERY = 4
    private const val BOSS_COLS = 6
    private const val FIRST_COLS = 6
    private const val MOST_COLS = 8
    private const val FIRST_ROWS = 2
    private const val MOST_ROWS = 4
    private const val FIREFLY_EVERY = 3
    private const val MIXED_FROM = 6
    private const val MIXED_SHARE = 0.2f
    private const val MIX = 7919L
    private const val PLATES = 6
    private val ROW_GAP = Field.ticks(1.1f)
    private val BUG_GAP = Field.ticks(0.12f)
    private const val PACE_PER_WAVE = 0.06f
    private const val MOST_PACE = 1.6f
    private const val CALM_PACE = 0.8f
    private const val FIRST_DIVE = 3.2f
    private const val DIVE_FASTER = 0.25f
    private const val QUICKEST_DIVE = 0.9f
    private const val CALM_DIVES = 1.6f
    private const val MOST_DIVERS = 4

    /** Where a bug waits before it flies in: off the screen (its path starts from a corner). */
    private const val OFF_X = -2f
}
