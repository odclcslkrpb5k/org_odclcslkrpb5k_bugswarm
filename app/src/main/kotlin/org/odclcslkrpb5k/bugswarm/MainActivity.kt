package org.odclcslkrpb5k.bugswarm

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.WindowInsets
import android.view.WindowInsetsController
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.random.Random
import org.odclcslkrpb5k.bugswarm.adapters.BestStore
import org.odclcslkrpb5k.bugswarm.adapters.TiltSensor
import org.odclcslkrpb5k.bugswarm.core.Outcome
import org.odclcslkrpb5k.bugswarm.core.Saved
import org.odclcslkrpb5k.bugswarm.core.Session

/**
 * The game, full screen. Each launch is a new game: the start screen, then waves from the first, a
 * score of 0. The best score and the tilt sensitivity are read on the disk thread before play
 * begins, and saved there when the game leaves the screen with a new best, or when the sensitivity
 * changes. Tilt is read only while the game is on screen.
 */
class MainActivity : Activity() {
    private val tilt by lazy { TiltSensor(this) }
    private val view by lazy { GameView(this).also { it.tilt = tilt } }
    private val store by lazy { BestStore(filesDir) }
    private var loaded = false
    private var saved = Saved()

    /**
     * The game. A fixed one only for a launch with the seed extra (adb: the emulator scenarios);
     * the launcher never sets it, so every game she starts is new.
     */
    private val session by lazy {
        Session(
            if (intent.hasExtra(SEED)) intent.getLongExtra(SEED, 0) else Random.nextLong(),
            intent.getIntExtra(WAVE, 1),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(view)
        view.session = session
        view.onSensitivity = { save() }
        disk.execute {
            val loadedSaved = store.load()
            main.post {
                if (!isDestroyed) {
                    saved = loadedSaved
                    view.best = maxOf(view.best, loadedSaved.best)
                    view.bestBefore = loadedSaved.best
                    view.sensitivity = loadedSaved.sensitivity
                    loadedSaved.learned.forEachIndexed { h, n ->
                        if (h < session.hints.learned.size) session.hints.learned[h] = n
                    }
                    loaded = true
                    if (hasWindowFocus()) view.resume()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        tilt.start()
        if (loaded) view.resume()
    }

    override fun onPause() {
        super.onPause()
        tilt.stop()
        view.pause()
        save()
    }

    override fun onDestroy() {
        super.onDestroy()
        view.release()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        window.insetsController?.let {
            it.hide(WindowInsets.Type.systemBars())
            it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        if (loaded) view.resume()
    }

    /** A higher best score, a changed sensitivity, or hints learned are written to the disk. */
    private fun save() {
        val now =
            Saved(maxOf(view.best, saved.best), view.sensitivity, session.hints.learned.toList())
        if (!loaded || now == saved) return
        saved = now
        disk.execute {
            val done = store.save(now)
            if (done is Outcome.Err) Log.w(TAG, "best not saved: ${done.error}")
        }
    }

    private companion object {
        const val TAG = "MainActivity"

        /** `adb shell am start -n org.odclcslkrpb5k.bugswarm/.MainActivity --el seed 7` */
        const val SEED = "seed"

        /** `--ei wave 4`: begin at that wave (the scenarios, to meet a queen). */
        const val WAVE = "wave"

        /** The one thread that reads and writes the best score, in the order asked. */
        val disk: ExecutorService = Executors.newSingleThreadExecutor()
        val main = Handler(Looper.getMainLooper())
    }
}
