package org.odclcslkrpb5k.bugswarm.core

/**
 * A kind of space bug: how many [hits] pop it, its [points], how big it is ([size], its reach from
 * its middle for hits, in units). Saved nowhere; order free.
 */
enum class BugKind(val hits: Int, val points: Int, val size: Float) {
    /** Marches in the bottom rows; its shell takes two hits. */
    BEETLE(BEETLE_HITS, BEETLE_POINTS, NORMAL),

    /** Drifts; popped, it splits into two little jellies. */
    JELLY(1, JELLY_POINTS, NORMAL),

    /** A little jelly, split from a big one. */
    JELLYLET(1, SMALL_POINTS, SMALL),

    /** Dives at her ship most often, and loops back. */
    MOTH(1, MOTH_POINTS, NORMAL),

    /** Blinks; popped, it drops a power-up. */
    FIREFLY(1, FIREFLY_POINTS, FIREFLY_SIZE),

    /** Fires slow glowing seeds she can dodge or shoot. */
    STINGER(1, STINGER_POINTS, NORMAL),

    /** The swarm queen's little ones: they dive straight at her and are gone. */
    MITE(1, MITE_POINTS, SMALL),

    /** A queen in armour: her plates pop off one by one, then she does. */
    ARMORED_QUEEN(ARMORED_HITS, QUEEN_POINTS, QUEEN_SIZE),

    /** A queen who sends out mites, and takes many hits. */
    SWARM_QUEEN(SWARM_HITS, QUEEN_POINTS, QUEEN_SIZE);

    val boss: Boolean
        get() = this == ARMORED_QUEEN || this == SWARM_QUEEN
}

private const val BEETLE_HITS = 2
private const val BEETLE_POINTS = 10
private const val JELLY_POINTS = 15
private const val SMALL_POINTS = 10
private const val MOTH_POINTS = 25
private const val FIREFLY_POINTS = 20
private const val STINGER_POINTS = 30
private const val MITE_POINTS = 5
private const val ARMORED_HITS = 8
private const val SWARM_HITS = 24
private const val QUEEN_POINTS = 500
private const val NORMAL = 0.45f
private const val SMALL = 0.3f
private const val FIREFLY_SIZE = 0.4f
private const val QUEEN_SIZE = 1.3f

/** How a bug is flying. */
enum class Flying {
    /** Flying in along a curve to its place in the swarm. */
    ENTERING,

    /** In its place in the swarm, swaying with it. */
    HOME,

    /** Swooping down at her ship. */
    DIVING,

    /** Flying back to its place (from the top after a dive, or from where a jelly split). */
    RETURNING,
}

/**
 * A bug: its place in the swarm ([col], [row], nudged [offset] across), how it flies now and since
 * which tick, where it is ([x], [y]) and which way it heads ([heading], radians, 0 right, up +),
 * hits left, and for a queen in armour her [plates]. A flight keeps where it began ([fromX],
 * [fromY]), where a dive aims ([aimX]) and which way it loops ([side], -1 or 1); a stinger fires
 * once a dive ([fired]).
 */
data class Bug(
    val id: Int,
    val kind: BugKind,
    val col: Int,
    val row: Int,
    val flying: Flying,
    val since: Long,
    val x: Float,
    val y: Float,
    val side: Float = 1f,
    val offset: Float = 0f,
    val heading: Float = DOWN,
    val hits: Int = kind.hits,
    val plates: Int = 0,
    val fromX: Float = x,
    val fromY: Float = y,
    val aimX: Float = x,
    val fired: Boolean = false,
    val hitAt: Long = NEVER,
    val sway: Float = 0f,
) {
    /** A queen at half her strength or less: she sways and attacks faster. */
    val angry: Boolean
        get() = kind.boss && hits * 2 <= kind.hits

    /** Moved to ([nx], [ny]), heading the way it moved (or still, as it was). */
    fun to(nx: Float, ny: Float): Bug {
        val dx = nx - x
        val dy = ny - y
        val moved = dx * dx + dy * dy > STILL
        return copy(x = nx, y = ny, heading = if (moved) kotlin.math.atan2(dy, dx) else heading)
    }

    companion object {
        /** Facing down the screen, at her. */
        const val DOWN: Float = (-Math.PI / 2).toFloat()

        /** Not hit yet. */
        const val NEVER: Long = -1_000L
        private const val STILL = 1e-6f
    }
}

/**
 * A popped bug, for the sparkles and coins drawn where it was, [at] the tick it popped; or, with a
 * [plate] (its number, from 0), a queen's armour plate shot off and flying away. A queen's own pop
 * is her blast, and lasts longer.
 */
data class Pop(val kind: BugKind, val x: Float, val y: Float, val at: Long, val plate: Int = -1) {
    val lasts: Long
        get() = if (kind.boss && plate < 0) Progress.BLAST_TICKS else Progress.POP_TICKS
}
