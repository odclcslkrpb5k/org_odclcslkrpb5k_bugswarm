package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.PI
import kotlin.math.sin

/** A game sound, as 16-bit mono samples at [Tones.RATE]. */
class Tone(val name: String, val samples: ShortArray)

/** What a note sounds like. */
enum class Wave {
    /** A pure tone. */
    SINE,

    /** A buzz: odd harmonics, square-ish but soft-edged, so it never clicks. */
    BUZZ,

    /** A hiss or a crunch: noise smoothed below the note's pitch (higher pitch, brighter). */
    NOISE,

    /** An engine's roar: a buzz with rumbling noise under it. */
    ROAR,
}

/**
 * The game's sounds, made from waves when the game starts: no recordings, so they are original,
 * tiny, and the same on every device. Each note fades in and out over a few milliseconds and stays
 * well below full scale. A note can slide from one pitch to another and wobble around it.
 */
object Tones {
    const val RATE: Int = 22_050

    /** Loudest sample, as a share of full scale. */
    const val PEAK: Double = 0.35

    /** Her cannon: a quick pew. */
    val FIRE: Tone = Tone("fire", notes(listOf(Note(1400.0, 0.07, to = 700.0))))

    /** A robot craft pops: a sharp pok and a squeak up. */
    val POP: Tone =
        Tone("pop", notes(listOf(Note(1100.0, 0.03, to = 350.0), Note(700.0, 0.07, to = 1300.0))))

    /** Her ship is hit: a short wobbling buzz, a bump not a punishment. */
    val HURT: Tone =
        Tone("hurt", notes(listOf(Note(260.0, 0.25, to = 180.0, wave = Wave.BUZZ, wobble = 30.0))))

    /** A friend picked up: two bright notes. */
    val PICK: Tone = Tone("pick", notes(listOf(Note(1047.0, 0.07), Note(1319.0, 0.12))))

    /** Docked: a short happy run up. */
    val DOCK: Tone =
        Tone("dock", notes(listOf(Note(523.0, 0.08), Note(659.0, 0.08), Note(784.0, 0.16))))

    /** A fight or a mission won: a little tune up. */
    val WON: Tone =
        Tone(
            "won",
            notes(listOf(Note(523.0, 0.1), Note(659.0, 0.1), Note(784.0, 0.1), Note(1047.0, 0.25))),
        )

    /** The carrier sends out a minion: a clunk, then a hiss of air. */
    val LAUNCH: Tone =
        Tone(
            "launch",
            notes(
                listOf(
                    Note(140.0, 0.08, to = 90.0, wave = Wave.BUZZ),
                    Note(1200.0, 0.3, to = 300.0, wave = Wave.NOISE),
                )
            ),
        )

    /** Her bolt hits a craft without popping it: a metal clank. */
    val CLANK: Tone =
        Tone("clank", notes(listOf(Note(1800.0, 0.05), Note(1350.0, 0.14, wobble = 40.0))))

    /** The carrier blows up: a long, deep boom. */
    val BOOM: Tone = Tone("boom", notes(listOf(Note(120.0, 1.6, to = 25.0, wave = Wave.ROAR))))

    /** A craft or a raider fires at her: a low pew. */
    val ENEMY_FIRE: Tone =
        Tone("enemy fire", notes(listOf(Note(520.0, 0.09, to = 260.0, wave = Wave.BUZZ))))

    /** Her ship wrecked: a crunch and a power-down. */
    val WRECK: Tone =
        Tone(
            "wreck",
            notes(
                listOf(
                    Note(900.0, 0.5, to = 200.0, wave = Wave.NOISE),
                    Note(200.0, 0.7, to = 50.0, wave = Wave.BUZZ),
                )
            ),
        )

    /** The tow truck: a two-honk horn, then its beeper. */
    val TRUCK: Tone =
        Tone(
            "truck",
            notes(
                listOf(
                    Note(330.0, 0.25, wave = Wave.BUZZ),
                    Note(0.0, 0.08),
                    Note(330.0, 0.25, wave = Wave.BUZZ),
                    Note(0.0, 0.15),
                    Note(1000.0, 0.08),
                    Note(0.0, 0.12),
                    Note(1000.0, 0.08),
                    Note(0.0, 0.12),
                    Note(1000.0, 0.08),
                )
            ),
        )

    /** Through a gate: a shimmering run up. */
    val GATE: Tone =
        Tone(
            "gate",
            notes(
                listOf(
                    Note(659.0, 0.08, wobble = 8.0),
                    Note(880.0, 0.08, wobble = 8.0),
                    Note(1175.0, 0.08, wobble = 8.0),
                    Note(1568.0, 0.3, wobble = 8.0),
                )
            ),
        )

    /** The swarm's beat: a soft low thump. */
    val BEAT: Tone = Tone("beat", notes(listOf(Note(90.0, 0.09, to = 60.0))))

    /** A jelly splits: a bubbly blip down and up. */
    val SPLIT: Tone =
        Tone("split", notes(listOf(Note(600.0, 0.05, to = 400.0), Note(500.0, 0.07, to = 900.0))))

    /** Her bubble takes a hit: a bright shimmer. */
    val BLOCKED: Tone =
        Tone("blocked", notes(listOf(Note(1568.0, 0.15, to = 2093.0, wobble = 40.0))))

    /** A new wave flies in: a bright two-note call. */
    val WAVE: Tone = Tone("wave", notes(listOf(Note(784.0, 0.1), Note(1175.0, 0.18))))

    /** A queen arrives: a low rumble swelling up. */
    val BOSS: Tone =
        Tone("boss", notes(listOf(Note(55.0, 1.4, to = 110.0, wave = Wave.ROAR, wobble = 4.0))))

    /** A queen's blast: a deep boom, crackling as it falls away. */
    val BLAST: Tone =
        Tone(
            "blast",
            notes(
                listOf(
                    Note(90.0, 0.5, to = 40.0, wave = Wave.ROAR, wobble = 10.0),
                    Note(900.0, 1.6, to = 120.0, wave = Wave.NOISE),
                )
            ),
        )

    val ALL: List<Tone> =
        listOf(
            FIRE,
            POP,
            HURT,
            PICK,
            DOCK,
            WON,
            LAUNCH,
            CLANK,
            BOOM,
            ENEMY_FIRE,
            WRECK,
            TRUCK,
            GATE,
            BEAT,
            SPLIT,
            BLOCKED,
            WAVE,
            BOSS,
            BLAST,
        )

    /**
     * How many of [tone] may sound at once. A sound is never cut short (stopping a wave mid-cycle
     * clicks); one asked for while all its copies sound is skipped. Shots and pops come close
     * together, so they have three; the rest two.
     */
    fun voices(tone: Tone): Int =
        when (tone) {
            POP,
            ENEMY_FIRE -> BUSY
            BLAST -> 1
            else -> 2
        }

    /**
     * A note of [seconds], sliding from [hertz] to [to], [wobble] hertz up and down around that
     * [WOBBLE_HERTZ] times a second; [hertz] 0 with a sine is a rest.
     */
    private class Note(
        val hertz: Double,
        val seconds: Double,
        val to: Double = hertz,
        val wave: Wave = Wave.SINE,
        val wobble: Double = 0.0,
    )

    private fun notes(notes: List<Note>): ShortArray {
        val out = ShortArray(notes.sumOf { (it.seconds * RATE).toInt() })
        var at = 0
        for (note in notes) {
            val n = (note.seconds * RATE).toInt()
            val fade = minOf((FADE_SECONDS * RATE).toInt(), n / 2)
            var phase = 0.0
            val noise = Noise(at.toLong())
            for (i in 0 until n) {
                val envelope = minOf(1.0, i.toDouble() / fade, (n - 1 - i).toDouble() / fade)
                val t = i.toDouble() / RATE
                val hertz =
                    note.hertz +
                        (note.to - note.hertz) * i / n +
                        note.wobble * sin(2 * PI * WOBBLE_HERTZ * t)
                phase += 2 * PI * hertz / RATE
                val value =
                    when (note.wave) {
                        Wave.SINE -> sin(phase)
                        Wave.BUZZ -> buzz(phase, hertz)
                        Wave.NOISE -> noise.next(hertz)
                        Wave.ROAR ->
                            buzz(phase, hertz) * ROAR_BUZZ + noise.next(hertz * RUMBLE) * ROAR_NOISE
                    }
                out[at + i] = (value * envelope * PEAK * Short.MAX_VALUE).toInt().toShort()
            }
            at += n
        }
        return out
    }

    /**
     * Odd harmonics to the seventh, each weaker, scaled to stay within -1..1; none above [BUZZ_TOP]
     * hertz, so a high buzz stays smooth.
     */
    private fun buzz(phase: Double, hertz: Double): Double {
        var sum = 0.0
        for (k in 1..BUZZ_LAST step 2) if (k == 1 || k * hertz < BUZZ_TOP) sum += sin(k * phase) / k
        return sum / BUZZ_SCALE
    }

    /**
     * Noise, the same every time from [seed], smoothed twice below a pitch (so it never clicks) and
     * scaled back up to about -1..1.
     */
    private class Noise(seed: Long) {
        private var state = seed * NOISE_MIX + 1
        private var once = 0.0
        private var twice = 0.0

        fun next(hertz: Double): Double {
            state = state * NOISE_A + NOISE_C
            val white = ((state ushr NOISE_SHIFT) and NOISE_MASK).toDouble() / NOISE_MASK * 2 - 1
            val k = 1 - kotlin.math.exp(-2 * PI * minOf(hertz, NOISE_TOP) / RATE)
            once += (white - once) * k
            twice += (once - twice) * k
            return (twice * NOISE_GAIN).coerceIn(-1.0, 1.0)
        }
    }

    private const val NOISE_MIX = 6_364_136_223_846_793_005L
    private const val NOISE_A = 2_862_933_555_777_941_757L
    private const val NOISE_C = 3_037_000_493L
    private const val NOISE_SHIFT = 33
    private const val NOISE_MASK = 0xFFFFFFL
    private const val NOISE_TOP = 1_500.0
    private const val NOISE_GAIN = 2.5
    private const val ROAR_BUZZ = 0.6
    private const val ROAR_NOISE = 0.5
    private const val RUMBLE = 4.0
    private const val FADE_SECONDS = 0.006
    private const val BUSY = 3
    private const val WOBBLE_HERTZ = 12.0
    private const val BUZZ_SCALE = 1.2
    private const val BUZZ_TOP = 2_000.0
    private const val BUZZ_LAST = 7
}
