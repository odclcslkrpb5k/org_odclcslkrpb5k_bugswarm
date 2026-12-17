package org.odclcslkrpb5k.bugswarm.core

/**
 * A picture as rows of characters, one per pixel, each looked up in a palette ('.' is clear). The
 * game's models are built from these grids: original by construction, tiny, and checked by a test
 * (every row the same width, every character a color).
 */
class Sprite(val name: String, val rows: List<String>) {
    val width: Int = rows.firstOrNull()?.length ?: 0
    val height: Int = rows.size

    /** ARGB per pixel, row by row, with [palette]. */
    fun pixels(palette: Map<Char, Int> = Sprites.PALETTE): IntArray =
        IntArray(width * height) { i -> palette.getValue(rows[i / width][i % width]) }
}

/** The pictures the models are built from, and the colors of every cube. */
object Sprites {
    val PALETTE: Map<Char, Int> =
        mapOf(
            '.' to 0x00000000,
            'W' to 0xFFFFFFFF.toInt(),
            'K' to 0xFF1A1A2E.toInt(), // dark
            'B' to 0xFF42A5F5.toInt(), // blue
            'b' to 0xFF1565C0.toInt(), // deep blue
            'C' to 0xFFB2EBF2.toInt(), // pale cyan (wings)
            'Y' to 0xFFFFD54F.toInt(), // yellow
            'O' to 0xFFFF8F00.toInt(), // orange
            'R' to 0xFFE53935.toInt(), // red
            'd' to 0xFF8E1B1B.toInt(), // dark red
            'G' to 0xFF66BB6A.toInt(), // green
            'g' to 0xFF2E7D32.toInt(), // dark green
            'L' to 0xFFC6FF00.toInt(), // glowing lime
            'P' to 0xFFF48FB1.toInt(), // pink
            'M' to 0xFFD81B60.toInt(), // magenta
            'V' to 0xFF9575CD.toInt(), // violet
            'v' to 0xFF5E35B1.toInt(), // dark violet
            'T' to 0xFF26A69A.toInt(), // teal
            't' to 0xFF00695C.toInt(), // dark teal
            'A' to 0xFFBCAAA4.toInt(), // tan
            'a' to 0xFF6D4C41.toInt(), // brown
            'S' to 0xFFB0BEC5.toInt(), // silver
            's' to 0xFF607D8B.toInt(), // grey
            'E' to 0xFF101010.toInt(), // eye
        )

    /** Her ship, seen from above: a white and blue arrow with orange engines. */
    val SHIP: Sprite =
        Sprite(
            "ship",
            listOf(
                ".......WW.......",
                "......WBBW......",
                "......WBBW......",
                ".....WBCCBW.....",
                "....WBBCCBBW....",
                "...WBBBBBBBBW...",
                "..WBBWBBBBWBBW..",
                ".WBBW.WBBW.WBBW.",
                "WBBW..WOOW..WBBW",
                ".OO...OOOO...OO.",
            ),
        )

    val ALL: List<Sprite> = listOf(SHIP) + BugModels.PICTURES
}
