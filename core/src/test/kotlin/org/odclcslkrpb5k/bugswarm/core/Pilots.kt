package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.abs

/** Stand-in players for the tests. */
object Pilots {
    /**
     * A careful player: always firing; dodges a seed or a diver coming close; else takes a falling
     * power-up, or lines up under the nearest bug.
     */
    fun careful(g: Game): Controls {
        val threats =
            g.seeds.map { it.x to it.y } +
                g.bugs.filter { it.flying == Flying.DIVING }.map { it.x to it.y }
        val close = threats.filter { (x, y) ->
            y in Field.SHIP_Y - 0.5f..Field.SHIP_Y + 3f && abs(x - g.x) < 1.4f
        }
        if (close.isNotEmpty()) {
            val tx = close.minBy { it.second }.first
            val away = if (tx > g.x) -1f else 1f
            val blocked = g.x + away * 1.5f !in Field.SHIP_EDGE..Field.WIDTH - Field.SHIP_EDGE
            return Controls(steer = if (blocked) -away else away, firing = true)
        }
        val target =
            g.drops.minByOrNull { abs(it.x - g.x) }?.x
                ?: g.bugs
                    .filter { it.y < Field.HEIGHT }
                    .minByOrNull { it.y + abs(it.x - g.x) * 0.3f }
                    ?.x
                ?: g.x
        return Controls(steer = ((target - g.x) * 2f).coerceIn(-1f, 1f), firing = true)
    }

    /** A player who holds still and never fires. */
    val IDLE: Controls = Controls()
}
