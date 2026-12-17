package org.odclcslkrpb5k.bugswarm.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The bugs as models of cubes, nose forward (+z): each body a top-down picture a few cubes thick
 * and domed (a cube more on top wherever the picture is filled all round), with wings that flap for
 * real (turned up and down about their hinge beside the body). A beetle's shell cracks after its
 * first hit; a firefly's tail blinks; a jelly's tentacles sway; a queen in armour wears her plates
 * until they are shot off.
 */
object BugModels {
    /**
     * A pair of wings: the right one's picture (mirrored for the left; its rows from the front),
     * hinged [hinge] cubes out from the middle with its first row [z] along the body, beating every
     * [beat] ticks through [swing] radians up and down.
     */
    private class Wing(
        val sprite: Sprite,
        val hinge: Float,
        val z: Float,
        val beat: Long,
        val swing: Float,
    )

    /**
     * A bug's look: its body pictures (more than one: they take turns, [frameTicks] each), how many
     * cubes thick, and its [wing]s.
     */
    private class Shape(
        val bodies: List<Sprite>,
        val layers: Int,
        val wing: Wing? = null,
        val frameTicks: Long = 1L,
    )

    private val BEETLE_BODY =
        Sprite(
            "beetle",
            listOf(
                "....K...K....",
                ".....K.K.....",
                "....KAAAK....",
                "...KAYAYAK...",
                "..K.AAAAA.K..",
                "...TTTaTTT...",
                "..TTTTaTTTT..",
                "K.TTtTaTtTT.K",
                ".KTTTTaTTTTK.",
                "..TTtTaTtTT..",
                "K.TTTTaTTTT.K",
                "...TTTaTTT...",
                "....TTaTT....",
            ),
        )

    /** A beetle's shell after its first hit: split open, darker. */
    private val CRACKED = mapOf('T' to 't', 'a' to 'Y')

    private val JELLY_BODIES =
        listOf(
            Sprite(
                "jelly",
                listOf(
                    "....PPPPP....",
                    "..PPWPPPWPP..",
                    ".PPPPPPPPPPP.",
                    "PPMPPPPPPPMPP",
                    "PPPPPWPWPPPPP",
                    ".PPMPPPPPMPP.",
                    "..PPPPPPPPP..",
                    "..M.M.M.M.M..",
                    ".M.M.M.M.M...",
                    "..M.M.M.M.M..",
                    ".M.M.M.M.M...",
                ),
            ),
            Sprite(
                "jelly2",
                listOf(
                    "....PPPPP....",
                    "..PPWPPPWPP..",
                    ".PPPPPPPPPPP.",
                    "PPMPPPPPPPMPP",
                    "PPPPPWPWPPPPP",
                    ".PPMPPPPPMPP.",
                    "..PPPPPPPPP..",
                    "..M.M.M.M.M..",
                    "...M.M.M.M.M.",
                    "..M.M.M.M.M..",
                    "...M.M.M.M.M.",
                ),
            ),
        )

    private val JELLYLET_BODIES =
        listOf(
            Sprite(
                "jellylet",
                listOf("..PPP..", ".PWPWP.", "PPPMPPP", ".PPPPP.", ".M.M.M.", "M.M.M..", ".M.M.M."),
            ),
            Sprite(
                "jellylet2",
                listOf("..PPP..", ".PWPWP.", "PPPMPPP", ".PPPPP.", ".M.M.M.", "..M.M.M", ".M.M.M."),
            ),
        )

    private val MOTH_BODY =
        Sprite(
            "moth",
            listOf(
                "K...K",
                ".K.K.",
                ".vvv.",
                "vYvYv",
                ".vvv.",
                ".VvV.",
                ".vVv.",
                ".VvV.",
                ".vVv.",
                "..v..",
            ),
        )

    private val MOTH_WING =
        Sprite(
            "moth wing",
            listOf(
                "VVVV...",
                "VVVVVV.",
                "VVvYYVV",
                "VvYKKYV",
                "VVvYYVV",
                "vVVVVV.",
                "VvVVv..",
                ".vVV...",
                "..v....",
            ),
        )

    private val FIREFLY_BODY =
        Sprite(
            "firefly",
            listOf("..K..", ".KKK.", "KYKYK", ".RRR.", ".KKK.", ".KdK.", ".LLL.", "LLLLL", ".LLL."),
        )

    /** A firefly's tail between blinks. */
    private val DIM = mapOf('L' to 'g')

    private val SMALL_WING = Sprite("small wing", listOf("CCC.", "CCCC", "CWCC", ".CC."))

    private val STINGER_BODY =
        Sprite(
            "stinger",
            listOf(
                "..K..",
                ".KYK.",
                "YRYRY",
                ".YYY.",
                "..K..",
                ".YYY.",
                "YKKKY",
                "YYYYY",
                "KKKKK",
                ".YYY.",
                ".KKK.",
                "..R..",
            ),
        )

    private val MITE_BODY =
        Sprite("mite", listOf(".K.K.", "..M..", ".MRM.", "MMMMM", ".MdM.", "..M.."))

    private val ARMORED_BODY =
        Sprite(
            "armored queen",
            listOf(
                ".......Y...Y.Y...Y.......",
                "........YYYYYYYYY........",
                ".........KvvvvvK.........",
                "........vvYvvvYvv........",
                "........vvvvvvvvv........",
                ".........vvvvvvv.........",
                ".......VVVVVVVVVVV.......",
                "......VVVVVVVVVVVVV......",
                ".....VVVVVvVVVvVVVVV.....",
                ".....VVVVVVVVVVVVVVV.....",
                "......VVVVVvVvVVVVV......",
                ".......VVVVVVVVVVV.......",
                "........VVVvVvVVV........",
                ".........VVVVVVV.........",
                "..........VVVVV..........",
                "...........VVV...........",
            ),
        )

    private val SWARM_BODY =
        Sprite(
            "swarm queen",
            listOf(
                "........Y..Y..Y........",
                ".........YYYYY.........",
                "........KTTTTTK........",
                ".......TTRTTTRTT.......",
                "........TTTTTTT........",
                ".......tTTTTTTTt.......",
                "......TTTTTTTTTTT......",
                ".....tTTTtTTTtTTTt.....",
                ".....LLLLLLLLLLLLL.....",
                "....LLLLgLLLLLgLLLL....",
                "....LLLLLLLLLLLLLLL....",
                "....LLgLLLLLgLLLLgL....",
                ".....LLLLLLLLLLLLL.....",
                "......LLLLgLLLLLL......",
                "........LLLLLLL........",
            ),
        )

    private val QUEEN_WING =
        Sprite(
            "queen wing",
            listOf(
                "CCCCCC....",
                "CCWCCCCC..",
                "CCCCWCCCCC",
                ".CCCCCWCCC",
                "..CCCCCCC.",
                "....CCCC..",
            ),
        )

    /** A plate of a queen's armour, and where the six sit (across, along the body). */
    private val PLATE = Sprite("plate", listOf("sSSs", "SSSS", "SSSS", "sSSs"))
    /** Where a queen's armour plates sit on her (across, along her body), in cubes. */
    val PLATE_AT: List<Pair<Float, Float>> =
        listOf(-6f to 2f, 6f to 2f, -7f to -2f, 7f to -2f, -4f to -5f, 4f to -5f)

    private val SHAPES: Map<BugKind, Shape> =
        mapOf(
            BugKind.BEETLE to Shape(listOf(BEETLE_BODY), 2),
            BugKind.JELLY to Shape(JELLY_BODIES, 2, frameTicks = JELLY_SWAY),
            BugKind.JELLYLET to Shape(JELLYLET_BODIES, 2, frameTicks = JELLY_SWAY),
            BugKind.MOTH to
                Shape(listOf(MOTH_BODY), 2, Wing(MOTH_WING, 2f, 3.5f, MOTH_BEAT, BIG_SWING)),
            BugKind.FIREFLY to
                Shape(listOf(FIREFLY_BODY), 2, Wing(SMALL_WING, 1.5f, 1f, QUICK_BEAT, SMALL_SWING)),
            BugKind.STINGER to
                Shape(listOf(STINGER_BODY), 2, Wing(SMALL_WING, 1.5f, 2f, BUZZ_BEAT, SMALL_SWING)),
            BugKind.MITE to
                Shape(listOf(MITE_BODY), 1, Wing(SMALL_WING, 1.5f, 1.5f, BUZZ_BEAT, SMALL_SWING)),
            BugKind.ARMORED_QUEEN to
                Shape(listOf(ARMORED_BODY), 3, Wing(QUEEN_WING, 6f, 1f, QUEEN_BEAT, BIG_SWING)),
            BugKind.SWARM_QUEEN to
                Shape(listOf(SWARM_BODY), 3, Wing(QUEEN_WING, 6f, 2f, QUEEN_BEAT, BIG_SWING)),
        )

    /** Every picture a model is built from, for the test that checks pictures. */
    val PICTURES: List<Sprite> =
        listOf(BEETLE_BODY, MOTH_BODY, MOTH_WING, FIREFLY_BODY, SMALL_WING, STINGER_BODY) +
            JELLY_BODIES +
            JELLYLET_BODIES +
            listOf(MITE_BODY, ARMORED_BODY, SWARM_BODY, QUEEN_WING, PLATE)

    /** How a bug looks at a moment: its kind, body frame, wing phase, tail lit, shell, plates. */
    private data class Look(
        val kind: BugKind,
        val frame: Int,
        val phase: Int,
        val glow: Boolean,
        val cracked: Boolean,
        val plates: Int,
    )

    private val cache = HashMap<Look, List<Voxel>>()

    /** Bug [b]'s model at [tick] (each bug a little out of step with the rest). */
    fun of(b: Bug, tick: Long): List<Voxel> {
        val t = tick + b.id * STAGGER
        val shape = SHAPES.getValue(b.kind)
        val frame = ((t / shape.frameTicks) % shape.bodies.size).toInt()
        val beat = shape.wing?.beat ?: 1L
        val phase = ((t % beat) * PHASES / beat).toInt()
        val glow = b.kind != BugKind.FIREFLY || (t / BLINK_TICKS) % 2 == 0L
        val cracked = b.kind == BugKind.BEETLE && b.hits < b.kind.hits
        val look = Look(b.kind, frame, phase, glow, cracked, b.plates)
        return synchronized(cache) { cache.getOrPut(look) { build(look) } }
    }

    /** The widest a bug of [kind] gets, in cubes (wings out): for sizing it on the screen. */
    fun width(kind: BugKind): Float =
        Voxels.width(of(Bug(0, kind, 0, 0, Flying.HOME, 0, 0f, 0f), 0))

    private fun build(look: Look): List<Voxel> {
        val shape = SHAPES.getValue(look.kind)
        val recolor =
            (if (look.glow) emptyMap() else DIM) + (if (look.cracked) CRACKED else emptyMap())
        val body =
            body(shape.bodies[look.frame], shape.layers).map {
                it.copy(color = recolor[it.color] ?: it.color)
            }
        val lift = sin(look.phase * 2 * PI.toFloat() / PHASES) * (shape.wing?.swing ?: 0f)
        val top = (shape.layers - 1) / 2f
        val wings = shape.wing?.let { wings(it, lift, top) }.orEmpty()
        return body + wings + armour(look.plates, top)
    }

    /**
     * A picture [layers] cubes thick, domed: a cube more on top wherever it is filled all round.
     */
    private fun body(s: Sprite, layers: Int): List<Voxel> {
        val flat = Voxels.fromTop(s.rows, emptyMap(), layers, towards = false)
        val top = (layers - 1) / 2f
        val dome =
            s.rows.indices.flatMap { r ->
                s.rows[r]
                    .indices
                    .filter { c -> filled(s, r, c) }
                    .map { c ->
                        Voxel(
                            c - (s.width - 1) / 2f,
                            top + 1,
                            (s.height - 1) / 2f - r,
                            s.rows[r][c],
                        )
                    }
            }
        return flat + dome
    }

    private fun filled(s: Sprite, r: Int, c: Int): Boolean =
        listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1).all { (i, j) ->
            (s.rows.getOrNull(i)?.getOrNull(j) ?: '.') != '.'
        }

    /** Both wings, raised [lift] radians about their hinges. */
    private fun wings(w: Wing, lift: Float, top: Float): List<Voxel> =
        listOf(-1f, 1f).flatMap { side ->
            w.sprite.rows.indices.flatMap { r ->
                w.sprite.rows[r]
                    .withIndex()
                    .filter { cell -> cell.value != '.' }
                    .map { (c, color) ->
                        val out = c + HALF
                        Voxel(
                            side * (w.hinge + out * cos(lift)),
                            top + out * sin(lift),
                            w.z - r,
                            color,
                        )
                    }
            }
        }

    /** The first [plates] of a queen's six armour plates, on top of her. */
    private fun armour(plates: Int, top: Float): List<Voxel> =
        PLATE_AT.take(plates).flatMap { (px, pz) ->
            PLATE.rows.indices.flatMap { r ->
                PLATE.rows[r].indices.map { c ->
                    Voxel(
                        px + c - (PLATE.width - 1) / 2f,
                        top + 2,
                        pz - r + (PLATE.height - 1) / 2f,
                        PLATE.rows[r][c],
                    )
                }
            }
        }

    private const val PHASES = 8
    private const val HALF = 0.5f
    private const val STAGGER = 7L
    private const val BLINK_TICKS = 20L
    private const val JELLY_SWAY = 15L
    private const val MOTH_BEAT = 24L
    private const val QUICK_BEAT = 6L
    private const val BUZZ_BEAT = 4L
    private const val QUEEN_BEAT = 40L
    private const val BIG_SWING = 0.6f
    private const val SMALL_SWING = 0.5f
}
