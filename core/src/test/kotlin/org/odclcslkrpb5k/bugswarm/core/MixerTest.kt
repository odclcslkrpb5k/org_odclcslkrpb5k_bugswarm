package org.odclcslkrpb5k.bugswarm.core

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.checkAll
import kotlin.math.abs

private const val N = 512

class MixerTest :
    StringSpec({
        "however many sounds pile up, nothing clips" {
            checkAll(Arb.list(Arb.int(-400_000, 400_000), 1..20)) { levels ->
                val m = Mixer()
                val out = ShortArray(N)
                for (level in levels) {
                    val sum = IntArray(N) { i -> if (i % 2 == 0) level else -level / 2 }
                    m.mix(sum, out, N)
                    check(out.all { abs(it.toInt()) <= Mixer.LIMIT }) { "clipped at $level" }
                }
            }
        }

        "a quiet mix passes unchanged" {
            val m = Mixer()
            val sum = IntArray(N) { i -> (i * 37 % 20_000) - 10_000 }
            val out = ShortArray(N)
            m.mix(sum, out, N)
            out.map { it.toInt() } shouldBe sum.toList()
        }

        "after a loud moment the level comes back gently, not at once" {
            val m = Mixer()
            val out = ShortArray(N)
            m.mix(IntArray(N) { 100_000 }, out, N)
            val low = m.gain
            check(low < 0.4f) { "not turned down: $low" }
            m.mix(IntArray(N) { 1_000 }, out, N)
            check(m.gain <= low + Mixer.RELEASE + 1e-4f && m.gain > low) { "${m.gain} after $low" }
            repeat(40) { m.mix(IntArray(N) { 1_000 }, out, N) }
            m.gain shouldBe 1f
        }
    })
