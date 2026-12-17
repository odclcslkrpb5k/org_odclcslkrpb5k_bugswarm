package org.odclcslkrpb5k.bugswarm.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private fun bug(kind: BugKind) = Bug(0, kind, 0, 0, Flying.HOME, 0, 0f, 0f, plates = 0)

class ModelsTest :
    StringSpec({
        "every bug is a model the same on both sides (but a jelly's swaying tentacles), small enough" {
            for (k in BugKind.entries - setOf(BugKind.JELLY, BugKind.JELLYLET)) {
                val m = BugModels.of(bug(k), 0)
                check(m.size in 20..2500) { "$k: ${m.size} cubes" }
                m.map { Triple(-it.x + 0f, it.y, it.z) }.toSet() shouldBe
                    m.map { Triple(it.x + 0f, it.y, it.z) }.toSet()
            }
        }

        "winged bugs flap; a jelly's tentacles sway; a firefly blinks" {
            for (k in listOf(BugKind.MOTH, BugKind.FIREFLY, BugKind.STINGER, BugKind.SWARM_QUEEN)) {
                val shapes = (0L..60L).map { t -> BugModels.of(bug(k), t).toSet() }.toSet()
                check(shapes.size > 2) { "$k does not flap" }
            }
            BugModels.of(bug(BugKind.JELLY), 0) shouldNotBe BugModels.of(bug(BugKind.JELLY), 20)
            val lit =
                (0L..60L).map { t ->
                    BugModels.of(bug(BugKind.FIREFLY), t).count { it.color == 'L' }
                }
            check(lit.min() == 0 && lit.max() > 0) { "the firefly does not blink" }
        }

        "a beetle's shell cracks after a hit; a queen wears what plates she has left" {
            val whole = BugModels.of(bug(BugKind.BEETLE), 0)
            val cracked = BugModels.of(bug(BugKind.BEETLE).copy(hits = 1), 0)
            check(whole.count { it.color == 'T' } > 0 && cracked.count { it.color == 'T' } == 0)
            val plated =
                (0..6).map { n ->
                    BugModels.of(bug(BugKind.ARMORED_QUEEN).copy(plates = n), 0).size
                }
            plated.zipWithNext().forEach { (a, b) -> check(b > a) { "$plated" } }
        }

        "seen on the field, a bug heading down shows its nose at the bottom; one heading right, at the right" {
            val nose = listOf(Voxel(0f, 0f, 5f, 'K'))
            val down = Voxels.place(nose, Voxels.onField(Bug.DOWN)).single()
            check(down.y < -3f && kotlin.math.abs(down.x) < 0.01f) { "$down" }
            val right = Voxels.place(nose, Voxels.onField(0f)).single()
            check(right.x > 4.9f) { "$right" }
        }
    })
