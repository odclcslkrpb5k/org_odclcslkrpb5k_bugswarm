package org.odclcslkrpb5k.bugswarm.core

/** Which screen is up. */
enum class Mode {
    /** The start screen: a play button, the tilt setting, the best score. */
    START,

    /** Playing: waves without end. */
    PLAYING,
}

/**
 * One game, as the screen runs it: the start screen, then the [game] from [seed], and what she has
 * learned ([hints]). Everything lives here and nowhere else (Crossing's looping-goal bug: a
 * screen's own copy was written back over this).
 */
class Session(val seed: Long, firstWave: Int = 1) {
    var mode: Mode = Mode.START
        private set

    var game: Game = Game.start(seed, firstWave)
        private set

    val hints: Hints = Hints()

    /** Ticks since the session began, on any screen (for what moves on the start screen). */
    var tick: Long = 0
        private set

    /** Play begins. */
    fun play() {
        mode = Mode.PLAYING
    }

    /** A tick with [c]; what it did goes to [heard]. */
    fun step(c: Controls, heard: (Happened) -> Unit = {}) {
        tick++
        if (mode != Mode.PLAYING) return
        val before = game
        game = game.step(c)
        hints.step(before, game, c)
        game.heard.forEach(heard)
    }
}
