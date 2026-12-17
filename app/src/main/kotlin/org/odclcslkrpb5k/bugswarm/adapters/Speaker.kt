package org.odclcslkrpb5k.bugswarm.adapters

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import java.util.concurrent.ConcurrentLinkedQueue
import org.odclcslkrpb5k.bugswarm.core.Mixer
import org.odclcslkrpb5k.bugswarm.core.Tone
import org.odclcslkrpb5k.bugswarm.core.Tones

/**
 * Plays the game's [Tones] through one streaming track, mixing every sound that is sounding on a
 * thread of its own, so the game never waits for a sound. (A track per sound ran past the tracks an
 * app may hold once the game had two dozen sounds: some never loaded.) A sound is never cut short;
 * one asked for while [Tones.voices] copies of it sound, or [MOST_AT_ONCE] sounds in all, is
 * skipped. The sum goes through a [Mixer], which turns it down rather than clip it. If the track
 * cannot be set up it is logged and the game is silent: it never stops for its sounds. Made on the
 * main thread.
 */
class Speaker {
    /** A sound being played, and how far through it is. */
    private class Playing(val tone: Tone) {
        var at = 0
    }

    private val asked = ConcurrentLinkedQueue<Tone>()

    @Volatile private var running = true

    private val track: AudioTrack? = open()
    private val thread: Thread? = track?.let { Thread(::mix, "sounds").apply { start() } }

    /** Plays [tone] soon, on the sounds thread; returns at once. */
    fun play(tone: Tone) {
        if (thread != null) asked.add(tone)
    }

    /** The sounds thread: each chunk, the sounds asked for join, and all that sound are summed. */
    private fun mix() {
        val out = track ?: return
        val playing = mutableListOf<Playing>()
        val sum = IntArray(CHUNK)
        val chunk = ShortArray(CHUNK)
        val mixer = Mixer()
        try {
            out.play()
            while (running) {
                while (true) {
                    val t = asked.poll() ?: break
                    val room = playing.size < MOST_AT_ONCE
                    if (room && playing.count { it.tone == t } < Tones.voices(t))
                        playing += Playing(t)
                }
                sum.fill(0)
                for (p in playing) {
                    val n = minOf(CHUNK, p.tone.samples.size - p.at)
                    for (i in 0 until n) sum[i] += p.tone.samples[p.at + i]
                    p.at += n
                }
                playing.removeAll { it.at >= it.tone.samples.size }
                mixer.mix(sum, chunk, CHUNK)
                // Blocks until the track has room: that paces the loop.
                out.write(chunk, 0, CHUNK)
            }
            out.stop()
        } catch (e: IllegalStateException) {
            Log.w(TAG, "sounds stopped: ${e.javaClass.simpleName}")
        } finally {
            out.release()
        }
    }

    /** Ends the sounds thread, which lets the track go. */
    fun release() {
        running = false
    }

    private fun open(): AudioTrack? =
        try {
            val least =
                AudioTrack.getMinBufferSize(
                    Tones.RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(Tones.RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(least, CHUNK * 2 * 2))
                .build()
        } catch (e: IllegalStateException) {
            Log.w(TAG, "no sound: ${e.javaClass.simpleName}")
            null
        } catch (e: UnsupportedOperationException) {
            Log.w(TAG, "no sound: ${e.javaClass.simpleName}")
            null
        }

    private companion object {
        const val TAG = "Speaker"

        /** Samples mixed at a time: about 23 ms, short enough that a sound starts promptly. */
        const val CHUNK = 512

        /** Sounds at once, at most: more only muddied the mix. */
        const val MOST_AT_ONCE = 10
    }
}
