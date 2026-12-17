package org.odclcslkrpb5k.bugswarm.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

/** [g] run [ticks] ticks with [pilot]; [each] sees every tick. */
private fun run(g: Game, ticks: Long, pilot: (Game) -> Controls, each: (Game) -> Unit = {}): Game {
    var out = g
    repeat(ticks.toInt()) {
        out = out.step(pilot(out))
        each(out)
    }
    return out
}

private val SECOND = Field.RATE

class GameTest :
    StringSpec({
        "the first wave, two rows of six, flies in and settles into its places, high above her" {
            val g = run(Game.start(1), 5 * SECOND, { Controls() })
            g.bugs.size shouldBe 12
            g.bugs.all { it.flying == Flying.HOME || it.flying == Flying.DIVING } shouldBe true
            check(g.bugs.filter { it.flying == Flying.HOME }.all { it.y > Field.SHIP_Y + 5f })
        }

        "holding a finger fires steadily; a shot pops a bug; a beetle takes two" {
            var g = run(Game.start(2), 4 * SECOND, { Controls() })
            val beetle = g.bugs.first { it.kind == BugKind.BEETLE && it.flying == Flying.HOME }
            g =
                g.copy(
                    x = beetle.x,
                    bugs = g.bugs.filter { it.id == beetle.id },
                    nextDive = Long.MAX_VALUE,
                )
            var cracked = false
            g =
                // Not long enough for the next wave (it follows a cleared one after a pause).
                run(g, 3 * SECOND / 2, { Controls(steer = 0f, firing = true) }) { now ->
                    if (Happened.CLANK in now.heard && now.bugs.isNotEmpty()) cracked = true
                }
            check(g.fired in 7..9) { "fired ${g.fired} times in 1.5 s" }
            check(cracked) { "the shell never cracked" }
            g.score shouldBe BugKind.BEETLE.points
            g.bugs.size shouldBe 0
        }

        "a careful player clears the first six waves, a queen's among them, and scores well" {
            var queens = 0
            val g =
                run(Game.start(3), 6 * 60 * SECOND, Pilots::careful) { now ->
                    if (Happened.BOSS_DOWN in now.heard) queens++
                }
            check(g.wave >= 7) { "only reached wave ${g.wave}" }
            check(queens >= 1) { "no queen popped" }
            check(g.score > 1500) { "score ${g.score}" }
        }

        "an idle player is hit, towed away and brought back with a full shield: no game over" {
            var towed = 0
            var back = 0
            var lowest = Int.MAX_VALUE
            val g =
                run(Game.start(4), 4 * 60 * SECOND, { Pilots.IDLE }) { now ->
                    if (Happened.WRECKED in now.heard) towed++
                    if (Happened.BACK in now.heard) {
                        back++
                        now.shield shouldBe Game.SHIELD
                    }
                    lowest = minOf(lowest, now.score)
                }
            check(towed >= 1 && back >= 1 && back >= towed - 1) { "towed $towed, back $back" }
            check(lowest >= 0)
            check(g.bugs.isNotEmpty() || g.clearedAt != null)
        }

        "a hit costs one shield, with a moment's guard after; the third tows her, and calms the swarm" {
            val g = run(Game.start(5), 4 * SECOND, { Controls() })
            fun seedOn(game: Game) =
                game.copy(seeds = game.seeds + Seed(game.x, Field.SHIP_Y + 0.1f, 0f))
            var h = seedOn(g).step(Controls())
            h.shield shouldBe 2
            h = seedOn(h).step(Controls())
            h.shield shouldBe 2
            h =
                run(h, Hits.GUARD, { Controls() })
                    .let { seedOn(it.copy(seeds = emptyList())) }
                    .step(Controls())
            h.shield shouldBe 1
            h =
                run(h, Hits.GUARD, { Controls() })
                    .let { seedOn(it.copy(seeds = emptyList())) }
                    .step(Controls())
            h.towing shouldBe true
            check(Waves.calm(h) && Waves.pace(h) < Waves.pace(g)) { "not calmer after a tow" }
        }

        "her shield bubble takes hits for her while it lasts" {
            val g = run(Game.start(11), 4 * SECOND, { Controls() })
            val bubbled =
                g.copy(
                    powers = Powers(bubbleUntil = g.tick + 100),
                    seeds = listOf(Seed(g.x, Field.SHIP_Y + 0.1f, 0f)),
                )
            val h = bubbled.step(Controls())
            h.shield shouldBe Game.SHIELD
            (Happened.BLOCKED in h.heard) shouldBe true
        }

        "a jelly splits in two little jellies that fly back to its place" {
            var g = run(Game.start(6), 4 * SECOND, { Controls() })
            val jelly = g.bugs.first().copy(kind = BugKind.JELLY, hits = 1)
            g =
                g.copy(
                    bugs = listOf(jelly),
                    shots = listOf(Shot(jelly.x, jelly.y)),
                    nextDive = Long.MAX_VALUE,
                )
            g = g.step(Controls())
            g.bugs.map { it.kind } shouldBe listOf(BugKind.JELLYLET, BugKind.JELLYLET)
            g = run(g, 2 * SECOND, { Controls() })
            g.bugs.all { it.flying == Flying.HOME } shouldBe true
        }

        "a firefly drops a power-up; flying into it gives it to her, for a while" {
            var g = run(Game.start(7), 4 * SECOND, { Controls() })
            val fly = g.bugs.first().copy(kind = BugKind.FIREFLY, hits = 1)
            g =
                g.copy(
                    bugs = listOf(fly) + g.bugs.drop(1),
                    shots = listOf(Shot(fly.x, fly.y)),
                    nextDive = Long.MAX_VALUE,
                )
            g = g.step(Controls())
            val drop = g.drops.single()
            g = g.copy(x = drop.x)
            var n = 0
            while (!g.has(drop.kind) && n++ < 10 * SECOND) g = g.step(Controls())
            g.has(drop.kind) shouldBe true
            g = run(g, Hits.POWER_TICKS + 1, { Controls() })
            g.has(drop.kind) shouldBe false
        }

        "power-ups add up: a sidekick with rapid fire fires rapidly too; spread and rapid both" {
            val g = run(Game.start(8), 4 * SECOND, { Controls() })
            // Shots in one volley, and volleys in a second.
            fun volley(p: Powers): Int =
                g.copy(powers = p, shots = emptyList(), nextShot = 0)
                    .step(Controls(firing = true))
                    .shots
                    .size
            fun rate(p: Powers): Int =
                run(g.copy(powers = p), SECOND, { Controls(firing = true) }).fired - g.fired
            val sidekick = Powers().take(PowerKind.DRONE, g.tick)
            val rapid = sidekick.take(PowerKind.RAPID, g.tick)
            val all = rapid.take(PowerKind.SPREAD, g.tick)
            volley(Powers()) shouldBe 1
            volley(sidekick) shouldBe 2
            volley(all) shouldBe 6
            check(rate(rapid) >= 2 * rate(sidekick) - 1) {
                "rapid ${rate(rapid)}, plain ${rate(sidekick)}"
            }
            rate(all) shouldBe rate(rapid)
        }

        "each sidekick taken is another (up to four, each on its own time); a second bubble starts afresh" {
            val g = run(Game.start(8), 4 * SECOND, { Controls() })
            var p = Powers()
            repeat(3) { k -> p = p.take(PowerKind.DRONE, g.tick + k * SECOND) }
            val three = g.copy(powers = p)
            three.sidekicks.size shouldBe 3
            three.sidekicks.toSet().size shouldBe 3
            check(three.sidekicks.all { it in 0f..Field.WIDTH }) { "${three.sidekicks}" }
            repeat(3) { p = p.take(PowerKind.DRONE, g.tick) }
            g.copy(powers = p).sidekicks.size shouldBe Powers.MOST_SIDEKICKS
            val later =
                g.copy(
                    tick = g.tick + Game.POWER_TICKS + SECOND / 2,
                    powers =
                        Powers().let { q ->
                            q.take(PowerKind.DRONE, g.tick).take(PowerKind.DRONE, g.tick + SECOND)
                        },
                )
            later.sidekicks.size shouldBe 1
            val bubble = Powers().take(PowerKind.BUBBLE, 0).take(PowerKind.BUBBLE, 5 * SECOND)
            bubble.bubbleUntil shouldBe 5 * SECOND + Game.POWER_TICKS
            val edge = g.copy(x = Field.SHIP_EDGE, powers = Powers().take(PowerKind.DRONE, g.tick))
            check(edge.sidekicks.single() > edge.x) { "a sidekick off the left edge" }
        }

        "a queen flinches when hit, her plates fly off, and at half strength she grows angry" {
            var g = run(Progress.begin(Game(1), 4), 5 * SECOND, { Controls() })
            val q = g.bugs.first { it.kind.boss }
            g =
                g.copy(
                    bugs = listOf(q),
                    shots = listOf(Shot(q.x, q.y)),
                    nextLaunch = Long.MAX_VALUE,
                )
            g = g.step(Controls())
            g.bugs.single().hitAt shouldBe g.tick - 1
            g.pops.single().plate shouldBe q.plates - 1
            val calm = q.copy(plates = 0)
            val angry = calm.copy(hits = calm.kind.hits / 2)
            calm.angry shouldBe false
            angry.angry shouldBe true
            fun launchGap(b: Bug): Long {
                val h =
                    g.copy(bugs = listOf(b.copy(flying = Flying.HOME)), nextLaunch = g.tick)
                        .step(Controls())
                return h.nextLaunch - g.tick
            }
            check(launchGap(angry) < launchGap(calm)) { "an angry queen attacks no faster" }
        }

        "a queen's blast outlasts a pop, and the next wave waits for it" {
            val blast = Pop(BugKind.ARMORED_QUEEN, 8f, 8f, 0)
            check(blast.lasts > Pop(BugKind.MOTH, 8f, 8f, 0).lasts)
            var g = run(Progress.begin(Game(1), 4), 5 * SECOND, { Controls() })
            val q = g.bugs.first { it.kind.boss }.copy(plates = 0, hits = 1)
            g =
                g.copy(
                        bugs = listOf(q),
                        shots = listOf(Shot(q.x, q.y)),
                        nextLaunch = Long.MAX_VALUE,
                    )
                    .step(Controls())
            (Happened.BOSS_DOWN in g.heard) shouldBe true
            g = run(g, 3 * SECOND, { Controls() })
            g.wave shouldBe 4
            g = run(g, 2 * SECOND, { Controls() })
            g.wave shouldBe 5
        }

        "divers come back to their places; the swarm never steps down near her" {
            var lowestHome = Float.MAX_VALUE
            var returned = 0
            run(
                Game.start(9),
                3 * 60 * SECOND,
                { g -> Controls(steer = if ((g.tick / 90) % 2 == 0L) 1f else -1f) },
            ) { now ->
                now.bugs
                    .filter { it.flying == Flying.HOME }
                    .forEach { lowestHome = minOf(lowestHome, it.y) }
                if (now.bugs.any { it.flying == Flying.RETURNING }) returned++
            }
            check(returned > 0) { "no diver came back" }
            check(lowestHome > Field.SHIP_Y + 3f) { "the swarm came down to $lowestHome" }
        }

        "every fourth wave is a queen's: in armour, her plates come off before she takes a hit" {
            val bugs = Waves.make(1, 4, 0)
            val queen = bugs.first { it.kind.boss }
            queen.kind shouldBe BugKind.ARMORED_QUEEN
            Waves.make(1, 8, 0).count { it.kind == BugKind.SWARM_QUEEN } shouldBe 1
            var g = Progress.begin(Game(1), 4)
            g = run(g, 5 * SECOND, { Controls() })
            val q = g.bugs.first { it.kind.boss }
            g =
                g.copy(
                        bugs = listOf(q),
                        shots = listOf(Shot(q.x, q.y)),
                        nextLaunch = Long.MAX_VALUE,
                    )
                    .step(Controls())
            val hit = g.bugs.single()
            hit.plates shouldBe q.plates - 1
            hit.hits shouldBe q.hits
        }

        "the same game and the same moves play the same way" {
            run(Game.start(10), 60 * SECOND, Pilots::careful) shouldBe
                run(Game.start(10), 60 * SECOND, Pilots::careful)
        }
    })
