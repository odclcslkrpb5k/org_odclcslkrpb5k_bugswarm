package org.odclcslkrpb5k.bugswarm.core

/** A power-up: spread shot, rapid fire, a shield bubble, or a helper drone that fires too. */
enum class PowerKind {
    SPREAD,
    RAPID,
    BUBBLE,
    DRONE,
}

/**
 * Her power-ups, which add up: spread shot, rapid fire and the bubble each until a tick (taking one
 * again starts its time afresh); sidekicks one for each taken, each until its own tick, up to
 * [MOST_SIDEKICKS]. Everything she has fires the way she does: a sidekick with her rapid spread
 * fires a rapid spread too.
 */
data class Powers(
    val spreadUntil: Long = 0,
    val rapidUntil: Long = 0,
    val bubbleUntil: Long = 0,
    val sidekicks: List<Long> = emptyList(),
) {
    /** Until when she has [kind] (for sidekicks, the last to go), or 0. */
    fun until(kind: PowerKind): Long =
        when (kind) {
            PowerKind.SPREAD -> spreadUntil
            PowerKind.RAPID -> rapidUntil
            PowerKind.BUBBLE -> bubbleUntil
            PowerKind.DRONE -> sidekicks.maxOrNull() ?: 0
        }

    /** With [kind] taken at [tick]. */
    fun take(kind: PowerKind, tick: Long): Powers {
        val until = tick + Hits.POWER_TICKS
        return when (kind) {
            PowerKind.SPREAD -> copy(spreadUntil = until)
            PowerKind.RAPID -> copy(rapidUntil = until)
            PowerKind.BUBBLE -> copy(bubbleUntil = until)
            PowerKind.DRONE -> copy(sidekicks = (sidekicks + until).takeLast(MOST_SIDEKICKS))
        }
    }

    /** Without the sidekicks whose time is up at [tick]. */
    fun expire(tick: Long): Powers = copy(sidekicks = sidekicks.filter { it > tick })

    companion object {
        const val MOST_SIDEKICKS: Int = 4
    }
}

/** One of her shots, flying up (drifting [vx] across, for a spread). */
data class Shot(val x: Float, val y: Float, val vx: Float = 0f)

/** A stinger's slow glowing seed, falling towards where she was. */
data class Seed(val x: Float, val y: Float, val vx: Float)

/** A power-up a firefly dropped, floating down; she flies into it to take it. */
data class Drop(val kind: PowerKind, val x: Float, val y: Float)

/** What the screen should play a sound for. */
enum class Happened {
    FIRED,
    POPPED,

    /** A hit that did not pop: a beetle's shell cracked, a queen's plate off, a queen hit. */
    CLANK,

    /** A jelly split in two. */
    SPLIT,
    HURT,

    /** Her shield bubble took a hit for her. */
    BLOCKED,

    /** Her last shield gone: her ship bursts (the tow truck comes after, with [TOWED]). */
    WRECKED,
    TOWED,

    /** Her ship back from the tow. */
    BACK,
    PICKED,
    SEED,

    /** The swarm queen sent out a mite. */
    LAUNCHED,
    WAVE,
    BOSS,
    BOSS_DOWN,
    CLEARED,

    /** The swarm's beat: quicker as it thins. */
    BEAT,
}

/**
 * A game, stepped a tick at a time from its [seed]: her ship's place ([x]) and lean ([bank]), her
 * shots, the swarm ([bugs], wave [wave], its [cols] columns, [count] bugs when it began), the
 * stingers' seeds, power-ups falling and hers ([powers]), her [shield] (three hits; the third tows
 * her away and back, [towSince]), her [score]. No game over: waves keep coming, a queen every
 * fourth, and the wave after a tow is calmer ([calmThrough]). [heard] is what this tick did.
 */
data class Game(
    val seed: Long,
    val tick: Long = 0,
    val wave: Int = 1,
    val waveSince: Long = 0,
    val cols: Int = Waves.cols(1),
    val count: Int = 0,
    val bugs: List<Bug> = emptyList(),
    val nextId: Int = 0,
    val x: Float = Field.WIDTH / 2,
    val bank: Float = 0f,
    val shots: List<Shot> = emptyList(),
    val seeds: List<Seed> = emptyList(),
    val drops: List<Drop> = emptyList(),
    val pops: List<Pop> = emptyList(),
    val powers: Powers = Powers(),
    val shield: Int = SHIELD,
    val guardUntil: Long = 0,
    val towSince: Long? = null,
    val calmThrough: Int = 0,
    val clearedAt: Long? = null,
    val nextShot: Long = 0,
    val nextDive: Long = 0,
    val nextSeed: Long = 0,
    val nextLaunch: Long = 0,
    val nextBeat: Long = 0,
    val fired: Int = 0,
    val dropsMade: Int = 0,
    val tows: Int = 0,
    val score: Int = 0,
    val heard: List<Happened> = emptyList(),
) {
    /** Whether her ship is being towed away and back. */
    val towing: Boolean
        get() = towSince != null

    /** Whether she has the power-up [kind] now. */
    fun has(kind: PowerKind): Boolean = tick < powers.until(kind)

    /** Where her sidekicks fly: beside her, out to each side in turn, inside the screen. */
    val sidekicks: List<Float>
        get() = powers.sidekicks.filter { it > tick }.indices.map { Arms.sidekickX(this, it) }

    /** [h] heard this tick. */
    fun hear(h: Happened): Game = copy(heard = heard + h)

    /** The game a tick on, with [c]. */
    fun step(c: Controls): Game {
        val g = copy(heard = emptyList())
        val armed = if (g.towing) Tow.step(g) else Arms.fire(Arms.steer(g, c), c)
        val flown = Attacks.step(Flight.fly(Arms.move(armed)))
        return Progress.step(Hits.step(flown)).copy(tick = tick + 1)
    }

    companion object {
        /** Hits she takes before a tow. */
        const val SHIELD: Int = 3

        /** How long a power-up lasts. */
        val POWER_TICKS: Long = Hits.POWER_TICKS

        /** Wave [wave] (the first, but for the emulator scenarios) setting off. */
        fun start(seed: Long, wave: Int = 1): Game =
            Progress.begin(Game(seed), wave.coerceAtLeast(1))
    }
}
