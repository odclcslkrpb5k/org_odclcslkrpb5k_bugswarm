package org.odclcslkrpb5k.bugswarm.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class HintsTest :
    StringSpec({
        "nothing is shown on the start screen, nor in play's first moment" {
            val s = Session(1)
            repeat(3 * Field.RATE.toInt()) { s.step(Controls()) }
            s.hints.showing shouldBe null
            s.play()
            s.step(Controls())
            s.hints.showing shouldBe null
        }

        "a new player is shown how to tilt and how to fire; steering and firing teach her" {
            val s = Session(1)
            s.play()
            repeat(2 * Field.RATE.toInt()) { s.step(Controls()) }
            s.hints.showing shouldBe Hint.TILT
            repeat(6 * Field.RATE.toInt()) {
                s.step(Controls(steer = if (it % 120 < 60) 1f else -1f))
            }
            check(s.hints.learned[Hint.TILT.ordinal] >= Hint.TILT.learnedAfter) {
                "tilt not learned"
            }
            // A pause: the tilt hint, learned, stays away; the fire hint, not learned, shows.
            repeat(2 * Field.RATE.toInt()) { s.step(Controls()) }
            s.hints.showing shouldBe Hint.FIRE
            repeat(4 * Field.RATE.toInt()) { s.step(Controls(firing = true)) }
            check(s.hints.learned[Hint.FIRE.ordinal] >= Hint.FIRE.learnedAfter) {
                "fire not learned"
            }
            s.hints.showing shouldNotBe Hint.FIRE
        }

        "a learned hint comes back when she seems stuck, and a reset forgets it all" {
            val s = Session(1)
            Hint.entries.forEach { s.hints.learned[it.ordinal] = it.learnedAfter }
            s.play()
            repeat(5 * Field.RATE.toInt()) { s.step(Controls(steer = 1f, firing = true)) }
            s.hints.showing shouldBe null
            repeat(Hint.FIRE.stuckTicks.toInt()) { s.step(Controls(steer = 1f)) }
            s.hints.showing shouldBe Hint.FIRE
            s.hints.reset()
            s.hints.learned.all { it == 0 } shouldBe true
        }
    })
