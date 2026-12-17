package org.odclcslkrpb5k.bugswarm.core

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Why a saved best score could not be read. */
enum class BestError {
    WRONG_SIZE,
    NOT_BEST,
    UNKNOWN_VERSION,
    OUT_OF_RANGE,
}

/**
 * What the game keeps between games: the best score, the tilt sensitivity she chose, and how far
 * she has learned each [Hint] (by position).
 */
data class Saved(
    val best: Int = 0,
    val sensitivity: Sensitivity = Sensitivity.NORMAL,
    val learned: List<Int> = List(Hint.entries.size) { 0 },
)

/**
 * The saved form of [Saved]. Little-endian:
 *
 *     magic "BGSW" | version u16 | best u32 | sensitivity u8 | learned u8 x hints
 *
 * Anything else read back is an error value, never an exception (BD-1): the game then starts afresh
 * rather than crash.
 */
object BestCodec {
    const val VERSION: Int = 1

    /** Hints kept in a version 1 file. */
    const val HINTS: Int = 2
    const val MAX: Int = 999_999
    private const val MAGIC = 0x57534742 // "BGSW" read little-endian
    private const val SIZE = 4 + 2 + 4 + 1 + HINTS
    private const val U16 = 0xFFFF
    private const val U8 = 0xFF

    fun encode(saved: Saved): ByteArray {
        require(saved.best in 0..MAX) { "best" }
        return ByteBuffer.allocate(SIZE)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(MAGIC)
            .putShort(VERSION.toShort())
            .putInt(saved.best)
            .put(saved.sensitivity.ordinal.toByte())
            .apply {
                for (i in 0 until HINTS) put(
                    (saved.learned.getOrElse(i) { 0 }).coerceIn(0, U8).toByte()
                )
            }
            .array()
    }

    fun decode(bytes: ByteArray): Outcome<Saved, BestError> {
        if (bytes.size < SIZE - HINTS - 1) return Outcome.Err(BestError.WRONG_SIZE)
        val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        if (b.int != MAGIC) return Outcome.Err(BestError.NOT_BEST)
        val version = b.short.toInt() and U16
        if (version != VERSION) return Outcome.Err(BestError.UNKNOWN_VERSION)
        if (bytes.size != SIZE) return Outcome.Err(BestError.WRONG_SIZE)
        val best = b.int
        val sensitivity = Sensitivity.entries.getOrNull(b.get().toInt() and U8)
        if (best !in 0..MAX || sensitivity == null) return Outcome.Err(BestError.OUT_OF_RANGE)
        val learned = List(HINTS) { b.get().toInt() and U8 }
        return Outcome.Ok(Saved(best, sensitivity, learned))
    }
}
