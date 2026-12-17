package org.odclcslkrpb5k.bugswarm

import android.content.Context
import android.graphics.Canvas
import android.view.Choreographer
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.core.graphics.withTranslation
import org.odclcslkrpb5k.bugswarm.adapters.Speaker
import org.odclcslkrpb5k.bugswarm.adapters.TiltSensor
import org.odclcslkrpb5k.bugswarm.core.Controls
import org.odclcslkrpb5k.bugswarm.core.Field
import org.odclcslkrpb5k.bugswarm.core.Game
import org.odclcslkrpb5k.bugswarm.core.Happened
import org.odclcslkrpb5k.bugswarm.core.Mode
import org.odclcslkrpb5k.bugswarm.core.Sensitivity
import org.odclcslkrpb5k.bugswarm.core.Session
import org.odclcslkrpb5k.bugswarm.core.Tilt
import org.odclcslkrpb5k.bugswarm.core.Tones

/**
 * The game's screen. Each display frame (Choreographer) runs as many fixed ticks as the time since
 * the last frame holds, then draws once. The game is a core [Session]: it lives there, never in a
 * copy here.
 *
 * On the start screen a tap on play begins; a tap on the sensitivity button changes it, and holding
 * it [RESET_MILLIS] (a parent, for a new player) forgets the hints learned. In play, tilt steers
 * (level is however she holds the tablet when play begins; a tap in the top-left corner sets level
 * again) and a finger held anywhere fires.
 */
class GameView(context: Context) :
    SurfaceView(context), SurfaceHolder.Callback, Choreographer.FrameCallback {
    private val art = Art()
    private val icons = Icons()
    private val cubes = VoxelPainter(art)
    private val ship = ShipPainter(cubes)
    private val bugs = BugPainter(art, cubes)
    private val shots = ShotPainter(art)
    private val sky = SkyPainter(art)
    private val tow = TowPainter(art, cubes, ship)
    private val blast = BlastPainter(art, cubes)
    private val hud = Hud(art, icons)
    private val start = StartPainter(art, bugs, icons)
    private val hints = HintPainter(art, icons)
    private val speaker = Speaker()
    private var surface = false
    private var running = false
    private var lastNanos = 0L
    private var owed = 0L
    private var level = 0f to 0f
    private val fingers = mutableSetOf<Int>()

    /** The tablet's tilt; set before the view is resumed (without it, steering stays level). */
    var tilt: TiltSensor? = null

    /**
     * How much tilt steers fully; the start screen's button changes it, and [onSensitivity] hears.
     */
    var sensitivity: Sensitivity = Sensitivity.NORMAL
    var onSensitivity: (Sensitivity) -> Unit = {}

    /** The game being played; set before the view is resumed. */
    var session: Session? = null

    /**
     * The best score so far, raised as she passes it; [bestBefore] is the best before this game.
     */
    var best: Int = 0
    var bestBefore: Int = 0

    init {
        holder.addCallback(this)
    }

    fun resume() {
        running = true
        lastNanos = 0L
        if (surface) schedule()
    }

    fun pause() {
        running = false
        fingers.clear()
        Choreographer.getInstance().removeFrameCallback(this)
    }

    private fun schedule() {
        Choreographer.getInstance().removeFrameCallback(this)
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surface = true
        if (running) schedule()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surface = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    /** Gravity in the screen's axes, for the way the screen is turned now. */
    private fun gravity() = Tilt.screen(tilt?.gx ?: 0f, tilt?.gy ?: 0f, display?.rotation ?: 0)

    override fun doFrame(frameTimeNanos: Long) {
        val s = session
        if (!running || !surface || s == null) return
        val elapsed = if (lastNanos == 0L) 0L else frameTimeNanos - lastNanos
        lastNanos = frameTimeNanos
        owed = (owed + elapsed).coerceAtMost(MAX_OWED_NANOS)
        while (owed >= TICK_NANOS) {
            owed -= TICK_NANOS
            s.step(Controls(Tilt.steer(gravity(), level, sensitivity), fingers.isNotEmpty())) {
                sound(it)
            }
        }
        if (s.game.score > best) best = s.game.score
        val canvas = holder.lockHardwareCanvas()
        if (canvas != null) {
            paint(canvas, s)
            holder.unlockCanvasAndPost(canvas)
        }
        schedule()
    }

    private fun paint(canvas: Canvas, s: Session) {
        sky.draw(canvas, s.tick)
        if (s.mode == Mode.START) {
            start.draw(canvas, s.tick, best, sensitivity)
            return
        }
        val g = s.game
        val sc = Screen(canvas.width.toFloat(), canvas.height.toFloat())
        val (dx, dy) = blast.shake(sc, g)
        canvas.withTranslation(dx, dy) { field(this, sc, s) }
        blast.flash(canvas, g)
    }

    /** Everything on the field (shaken together by a queen's blast). */
    private fun field(canvas: Canvas, sc: Screen, s: Session) {
        val g = s.game
        bugs.bugs(canvas, sc, g)
        shots.drops(canvas, sc, g)
        shots.shots(canvas, sc, g)
        bugs.seeds(canvas, sc, g)
        if (g.towing) tow.draw(canvas, sc, g) else her(canvas, sc, g)
        bugs.pops(canvas, sc, g)
        blast.draw(canvas, sc, g)
        hud.draw(canvas, sc, g, Best(best, beaten = g.score > bestBefore))
        hints.draw(canvas, s)
    }

    /** Her ship (flickering in its guard after a hit), her sidekicks, her power-ups' rings. */
    private fun her(canvas: Canvas, sc: Screen, g: Game) {
        val at = shipAt(sc, g)
        val guarded = g.tick < g.guardUntil && (g.tick / FLICKER) % 2 == 0L
        if (!guarded) ship.draw(canvas, at, sc.u * SHIP, g.bank, g.tick)
        for (x in g.sidekicks) {
            val at2 = sc.x(x) to sc.y(Field.SHIP_Y - SIDEKICK_BACK)
            ship.draw(canvas, at2, sc.u * SHIP * SIDEKICK, g.bank, g.tick)
        }
        shots.power(canvas, sc, g, at)
    }

    private fun sound(h: Happened) {
        val tone =
            when (h) {
                Happened.FIRED -> Tones.FIRE
                Happened.POPPED -> Tones.POP
                Happened.CLANK -> Tones.CLANK
                Happened.SPLIT -> Tones.SPLIT
                Happened.HURT -> Tones.HURT
                Happened.BLOCKED -> Tones.BLOCKED
                Happened.WRECKED -> Tones.WRECK
                Happened.TOWED -> Tones.TRUCK
                Happened.BACK -> Tones.DOCK
                Happened.PICKED -> Tones.GATE
                Happened.SEED -> Tones.ENEMY_FIRE
                Happened.LAUNCHED -> Tones.LAUNCH
                Happened.WAVE -> Tones.WAVE
                Happened.BOSS -> Tones.BOSS
                Happened.BOSS_DOWN -> Tones.BOOM
                Happened.CLEARED -> Tones.WON
                Happened.BEAT -> Tones.BEAT
            }
        speaker.play(tone)
        if (h == Happened.BOSS_DOWN) speaker.play(Tones.BLAST)
    }

    /** The view is gone for good: its sounds are let go. */
    fun release() = speaker.release()

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val s = session ?: return true
        val i = event.actionIndex
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN -> down(s, event, i)
            MotionEvent.ACTION_POINTER_UP -> fingers.remove(event.getPointerId(i))
            MotionEvent.ACTION_UP -> {
                fingers.clear()
                performClick()
                if (s.mode == Mode.START) startTap(s, event, i)
            }
            MotionEvent.ACTION_CANCEL -> fingers.clear()
            else -> Unit
        }
        return true
    }

    /** A finger down in play: in the top-left corner it sets level; anywhere else it fires. */
    private fun down(s: Session, event: MotionEvent, i: Int) {
        if (s.mode != Mode.PLAYING) return
        val corner = event.getX(i) < width * CORNER && event.getY(i) < height * CORNER
        if (corner) level = gravity() else fingers += event.getPointerId(i)
    }

    override fun performClick(): Boolean = super.performClick()

    private fun startTap(s: Session, event: MotionEvent, i: Int) {
        val x = event.getX(i)
        val y = event.getY(i)
        val w = width.toFloat()
        val h = height.toFloat()
        when {
            start.onPlay(x, y, w, h) -> {
                level = gravity()
                s.play()
                speaker.play(Tones.WAVE)
            }
            !start.onSensitivity(x, y, w, h) -> Unit
            event.eventTime - event.downTime >= RESET_MILLIS -> {
                s.hints.reset()
                speaker.play(Tones.GATE)
                onSensitivity(sensitivity)
            }
            else -> {
                sensitivity = sensitivity.next()
                speaker.play(Tones.PICK)
                onSensitivity(sensitivity)
            }
        }
    }

    companion object {
        /** The share of each side of the top-left corner where a tap sets level again. */
        const val CORNER: Float = 0.12f

        /** How long a parent holds the sensitivity button to reset the hints. */
        const val RESET_MILLIS: Long = 3_000L
        private const val SHIP = 1.15f
        private const val SIDEKICK = 0.5f
        private const val SIDEKICK_BACK = 0.3f
        private const val FLICKER = 4L
        private const val NANOS_PER_SECOND = 1e9
        private const val TICK_NANOS = (NANOS_PER_SECOND / 60).toLong()
        private const val MAX_OWED_NANOS = TICK_NANOS * 6
    }
}
