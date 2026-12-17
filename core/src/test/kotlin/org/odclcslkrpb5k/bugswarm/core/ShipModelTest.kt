package org.odclcslkrpb5k.bugswarm.core

import io.kotest.core.spec.style.StringSpec
import kotlin.math.roundToInt

/** What shows: each screen cell's nearest cube's color (the cubes come farthest first). */
private fun shows(placed: List<Placed>): Map<Pair<Int, Int>, Char> {
    val seen = mutableMapOf<Pair<Int, Int>, Char>()
    for (p in placed) seen[p.x.roundToInt() to p.y.roundToInt()] = p.color
    return seen
}

class ShipModelTest :
    StringSpec({
        "seen on the field her ship shows its top, nose up the screen" {
            val placed =
                Voxels.place(ShipModel.VOXELS, Voxels.onField(Bug.DOWN + Math.PI.toFloat()))
            val seen = shows(placed).values
            check(seen.count { it == 'b' || it == 's' } < seen.size / 5) { "mostly belly" }
            val tip = placed.filter { it.color == 'W' }.maxOf { it.y }
            check(tip > placed.maxOf { it.y } - 1f) { "the nose is not at the top" }
        }

        "leaning into a turn dips that side" {
            val up = (Math.PI / 2).toFloat()
            val right = Voxels.place(ShipModel.VOXELS, Voxels.onField(up, 0.4f))
            val tipRight = right.maxBy { it.x }
            val tipLeft = right.minBy { it.x }
            check(tipRight.near < tipLeft.near) {
                "right wing ${tipRight.near}, left ${tipLeft.near}"
            }
        }
    })
