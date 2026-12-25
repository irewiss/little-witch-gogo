package com.littlewitch.gogo

/**
 * The rules of the magic circle constellations (rework of 2026-12-24). Pure Kotlin with no Android in it: the game uses
 * it, and so does the level generator in tools/constellations (it compiles this folder on a computer), so puzzles, hints
 * and the game can never disagree.
 *
 * THE CORE (since 2026-12-20): source stars start lit. Drag from a lit star to a dark star to link them; the link lights
 * the star it reaches. Dots under a star = links it can still send. Light every star.
 *
 * TURNING THE SKY (2026-12-24, Raphael: "a basic mechanic"): in every puzzle, dragging the empty sky turns it in 3D
 * ([SkyCam]). Stars have real depth, and some hide right behind another star: turn the sky to find them. The prologue's
 * first circle teaches it.
 *
 * THE RULES, in the order players meet them (each one is taught alone first, then mixed with the others; SkyPlan.TEACH):
 *  RED CRYSTAL (takes no link; it breaks once every star tied to it is lit, then it shines and sends) · PLANETS (hide the
 *  star they sit on; they move one step after every link) · ALIGNMENTS (turn the sky until two marked stars meet: they
 *  share their light, for free) · BURST stars (they light every star they point at) · colours (gold, blue; white links to
 *  any) · TWINS (they light together) · COMETS (one stroke, only to stars inside the comet's ring) · NEBULAE (stars in a
 *  cloud show once a star beside them is lit) · EMERALD stars (need one gold AND one blue link, then send to any colour) ·
 *  BLINKING stars (take a link only while bright; they change after every link) · white bridges · double rings (need two
 *  links) · two sources · GIFT stars (a link to one gives the sender its dot back) · GREEK ORDER (Alpha, Beta, Gamma...
 *  must light in that order).
 */
object SkyCol { const val W = 0; const val G = 1; const val B = 2; const val E = 3 }

/** Every mechanic, in teaching order. [code] is its word in the level file. LINK, DOTS, DEAD and BEHIND are the basics
 * the prologue teaches; the others come one by one ([SkyPlan.TEACH]). */
enum class Mech(val code: String) {
    LINK("link"), DOTS("dots"), DEAD("dead"), BEHIND("behind"),
    CRYSTAL("crys"), PLANET("planet"), ALIGN("align"), BURST("burst"), COLOUR("col"), TWIN("twin"), COMET("comet"),
    NEBULA("neb"), EMERALD("emer"), BLINK("blink"), WHITE("white"), DOUBLE("dbl"), SOURCES("src2"), GIFT("gift"), ORDER("order");
    companion object { fun of(code: String): Mech? = entries.firstOrNull { it.code == code } }
}

/** What a puzzle is for: the prologue's, a place's circle (the main curve), a town's story, a hard optional one, the chest. */
enum class SkyKind(val code: String) {
    STORY("story"), MAIN("main"), SIDE("side"), CHALLENGE("hard"), CHEST("chest");
    companion object { fun of(code: String): SkyKind = entries.firstOrNull { it.code == code } ?: MAIN }
}

/** One star of a puzzle. x in [-1, 1], y in [-0.5, 0.5] (screen y down), z in [-0.8, 0.8] (negative = nearer). */
class SkyStar(
    val name: String, val greek: String, val x: Float, val y: Float, val z: Float, val mag: Float,
    val col: Int, val cap: Int, val need: Int, val src: Boolean,
)

/** A link from star [a] to star [b]; [align] = light that jumped between two aligned stars (no dot used). */
/** A star with no dots left tries to draw a line (Raphael 2026-12-25). */
const val NO_ENERGY = "No energy left."

data class SkyLink(val a: Int, val b: Int, val align: Boolean = false)

/**
 * The puzzle's camera, shared with the level generator (alignments and hidden stars are made for it). The player turns
 * the sky by [yaw] (left and right) and [pitch] (up and down). At rest (0, 0) every star sits exactly where the sky chart
 * puts it, whatever its depth. Positions use a weak perspective, so a turned sky stays on screen; sizes use a strong one,
 * so near stars look much bigger than far ones.
 */
object SkyCam {
    /** How far the sky turns, in radians. */
    const val YAW = 0.62f
    const val PITCH = 0.40f
    private const val D = 5f
    private const val DS = 2.2f

    /** Where a star at chart (x, y) and depth z shows from (yaw, pitch), in sky units: out[0], out[1]; out[2] = its size
     * scale (1 at mid depth, bigger when near). */
    fun project(x: Float, y: Float, z: Float, yaw: Float, pitch: Float, out: FloatArray) {
        val m = (z + D) / D
        val wx = x * m; val wy = y * m
        val cy = kotlin.math.cos(yaw); val sy = kotlin.math.sin(yaw); val cp = kotlin.math.cos(pitch); val sp = kotlin.math.sin(pitch)
        val x1 = wx * cy + z * sy; val z1 = -wx * sy + z * cy
        val y2 = wy * cp - z1 * sp; val z2 = wy * sp + z1 * cp
        val dd = z2 + D
        out[0] = x1 / dd * D; out[1] = y2 / dd * D
        out[2] = DS / (DS + z2.coerceIn(-0.95f, 1.4f))
    }
}

class Sky(
    /** "Ori.main.12": constellation, kind, stage. */ val id: String,
    /** The constellation's code ("Ori") or an asterism's ("BDr"). */ val con: String,
    val title: String,
    val about: String,
    val kind: SkyKind,
    /** Main puzzles solved before this one is met (its place in the curve). */ val stage: Int,
    val stars: List<SkyStar>,
    /** The figure's own lines, drawn when the puzzle is solved. */ val lines: List<Pair<Int, Int>>,
    /** twin[i] = the star that lights with i, or -1. */ val twin: IntArray,
    /** seal[i] = the stars a red crystal is tied to (it breaks once they are all lit), or null. */ val seal: Array<IntArray?>,
    /** burst[i] = the stars a burst star lights when it lights, or null. */ val burst: Array<IntArray?>,
    /** blink[i] = -1, or its phase: the star is bright (it takes a link) when (links made + phase) is even. */ val blink: IntArray,
    /** The planet's track (stars): it sits on track[links made % size]. Empty = no planet. */ val planet: IntArray,
    /** order[i] = 0, or the star's rank in Greek order (1 = lit first). */ val order: IntArray,
    /** gift[i]: a link to this star gives the sender its dot back. */ val gift: BooleanArray,
    /** fog[i] = the stars that reveal hidden star i once one of them is lit, or null. */ val fog: Array<IntArray?>,
    /** Pairs of stars that share their light when they line up on screen. */ val aligns: List<Pair<Int, Int>>,
    /** behind[i] = the star that star i hides right behind when the sky faces front (turn the sky to see it), or -1. */ val behind: IntArray,
    /** Comet: > 0 = one stroke, every link starts from the star the last one reached and goes at most this far. */ val reach: Float,
    /** The mechanic this puzzle teaches (its first appearance), or null. */ val teach: Mech?,
    /** Mechanics in play. */ val mechs: Set<Mech>,
    /** One known solution, in order (hints follow it first). */ val solution: List<SkyLink>,
) {
    val n get() = stars.size
    val comet get() = reach > 0f
    val srcMask: Int = stars.indices.fold(0) { m, i -> if (stars[i].src) m or (1 shl i) else m }
    val all: Int = (1 shl stars.size) - 1
    /** burstBy[i] = mask of the burst stars that light i. */
    val burstBy: IntArray = IntArray(stars.size).also { a -> burst.forEachIndexed { u, t -> t?.forEach { v -> a[v] = a[v] or (1 shl u) } } }
    val sealMask: IntArray = IntArray(stars.size) { i -> seal[i]?.fold(0) { m, j -> m or (1 shl j) } ?: 0 }
    val fogMask: IntArray = IntArray(stars.size) { i -> fog[i]?.fold(0) { m, j -> m or (1 shl j) } ?: 0 }
    val crystalMask: Int = stars.indices.fold(0) { m, i -> if (seal[i] != null) m or (1 shl i) else m }

    fun isCrystal(i: Int) = seal[i] != null
    fun has(m: Mech) = m in mechs
    fun dist(a: Int, b: Int): Float { val dx = stars[a].x - stars[b].x; val dy = stars[a].y - stars[b].y; return kotlin.math.sqrt(dx * dx + dy * dy) }
    fun alignIndex(a: Int, b: Int): Int = aligns.indexOfFirst { (p, q) -> (p == a && q == b) || (p == b && q == a) }

    companion object {
        /** Random 64-bit keys for each possible link, so a position hashes fast (Zobrist). */
        internal val ZOB: LongArray = run {
            var s = 0x9E3779B97F4A7C15uL.toLong()
            LongArray(16 * 16 * 2 + 17) { s = s xor (s shl 13); s = s xor (s ushr 7); s = s xor (s shl 17); s }
        }
    }
}

/** A position: the links made so far, in order. Everything else follows from them. Immutable: [plus] makes the next one. */
class SkyBoard private constructor(
    val sky: Sky,
    val links: List<SkyLink>,
    private val inc: IntArray,
    private val sent: IntArray,
    private val goldIn: Int,
    private val blueIn: Int,
    private val pairs: LongArray,
    private val alignsDone: Int,
    /** Lit stars, as a bit mask. */ val lit: Int,
    /** A fast key of the position (link set + comet head). */ val hash: Long,
) {
    val n = sky.n
    /** Links made so far: the clock of planets and blinking stars. */
    val t get() = links.size

    companion object {
        fun start(sky: Sky): SkyBoard {
            val inc = IntArray(sky.n); val sent = IntArray(sky.n)
            return SkyBoard(sky, emptyList(), inc, sent, 0, 0, LongArray(4), 0, closure(sky, sky.srcMask, inc, 0, 0), 0L)
        }
        /** Replays [links] (any that are not legal any more are dropped). */
        fun of(sky: Sky, links: List<SkyLink>): SkyBoard {
            var b = start(sky)
            for (l in links) if (if (l.align) b.alignLegal(l.a, l.b) else b.legal(l.a, l.b)) b = b.plus(l)
            return b
        }

        private fun closure(sky: Sky, from: Int, inc: IntArray, goldIn: Int, blueIn: Int): Int {
            var m = from
            val n = sky.n
            while (true) {
                var nm = m
                for (i in 0 until n) {
                    val bit = 1 shl i
                    if (nm and bit != 0) continue
                    val s = sky.stars[i]
                    val seal = sky.sealMask[i]
                    var on = when {
                        seal != 0 -> (nm and seal) == seal
                        s.col == SkyCol.E -> (goldIn and bit) != 0 && (blueIn and bit) != 0
                        else -> inc[i] >= s.need
                    }
                    if (!on && sky.twin[i] >= 0 && (nm and (1 shl sky.twin[i])) != 0) on = true
                    if (!on && (nm and sky.burstBy[i]) != 0) on = true
                    if (on) nm = nm or bit
                }
                if (nm == m) return m
                m = nm
            }
        }
    }

    fun plus(l: SkyLink): SkyBoard {
        val inc2 = inc.copyOf(); val sent2 = sent.copyOf()
        var g = goldIn; var bl = blueIn
        val pairs2 = pairs.copyOf(); var al = alignsDone
        inc2[l.b]++
        if (l.align) {
            val k = sky.alignIndex(l.a, l.b); if (k >= 0) al = al or (1 shl k)
        } else {
            when (sky.stars[l.a].col) { SkyCol.G -> g = g or (1 shl l.b); SkyCol.B -> bl = bl or (1 shl l.b) }
            if (!sky.gift[l.b]) sent2[l.a]++
            val lo = minOf(l.a, l.b); val hi = maxOf(l.a, l.b); val k = lo * 16 + hi
            pairs2[k ushr 6] = pairs2[k ushr 6] or (1L shl (k and 63))
        }
        val z = Sky.ZOB[(l.a * 16 + l.b) * 2 + (if (l.align) 1 else 0)]
        val links2 = ArrayList<SkyLink>(links.size + 1).apply { addAll(links); add(l) }
        val lit2 = closure(sky, lit, inc2, g, bl)
        return SkyBoard(sky, links2, inc2, sent2, g, bl, pairs2, al, lit2, hash xor z)
    }

    /** Hash of the position, with the comet head folded in (two positions with the same links but different heads differ). */
    fun key(): Long = if (sky.comet) hash xor Sky.ZOB[512 + (head() + 1).coerceIn(0, 16)] else hash

    fun lit(i: Int) = lit and (1 shl i) != 0
    fun solved() = lit == sky.all
    fun litCount() = Integer.bitCount(lit)
    fun incoming(i: Int) = inc[i]
    fun hasGold(i: Int) = goldIn and (1 shl i) != 0
    fun hasBlue(i: Int) = blueIn and (1 shl i) != 0
    /** Dots spent by star [i] (a link to a gift star gives its dot back). */
    fun used(i: Int) = sent[i]
    fun left(i: Int) = (sky.stars[i].cap - sent[i]).coerceAtLeast(0)
    /** The star the planet sits on at [time] (default: now), or -1. */
    fun planetAt(time: Int = t) = if (sky.planet.isEmpty()) -1 else sky.planet[time % sky.planet.size]
    fun eclipsed(i: Int) = sky.planet.isNotEmpty() && planetAt() == i
    /** A blinking star is bright (it takes a link) on this turn. */
    fun awake(i: Int) = sky.blink[i] < 0 || (t + sky.blink[i]) % 2 == 0
    /** A star still hidden in its nebula. */
    fun hidden(i: Int) = sky.fog[i] != null && !lit(i) && (lit and sky.fogMask[i]) == 0
    fun linked(a: Int, b: Int): Boolean { val k = minOf(a, b) * 16 + maxOf(a, b); return pairs[k ushr 6] and (1L shl (k and 63)) != 0L }
    fun aligned(a: Int, b: Int): Boolean { val k = sky.alignIndex(a, b); return k >= 0 && alignsDone and (1 shl k) != 0 }
    /** The comet's head: the star the last link reached (every link must start there), or -1 when any lit star may start. */
    fun head(): Int = if (sky.comet && links.isNotEmpty()) links.last().b else -1
    /** The rank of the next star in Greek order that is still dark, or 0. */
    fun nextOrder(): Int {
        var best = 0
        for (i in 0 until n) { val r = sky.order[i]; if (r > 0 && !lit(i) && (best == 0 || r < best)) best = r }
        return best
    }

    fun colourOk(a: Int, b: Int): Boolean {
        val p = sky.stars[a].col; val q = sky.stars[b].col
        if (q == SkyCol.E) return (p == SkyCol.G && !hasGold(b)) || (p == SkyCol.B && !hasBlue(b))
        return p == SkyCol.W || p == SkyCol.E || q == SkyCol.W || p == q
    }

    fun orderOk(b: Int): Boolean { val r = sky.order[b]; return r == 0 || r == nextOrder() }

    fun legal(a: Int, b: Int): Boolean {
        if (a == b || a !in 0 until n || b !in 0 until n) return false
        if (!lit(a) || lit(b) || sent[a] >= sky.stars[a].cap || sky.isCrystal(b) || hidden(b)) return false
        if (eclipsed(a) || eclipsed(b) || linked(a, b) || !colourOk(a, b) || !awake(b) || !orderOk(b)) return false
        if (sky.comet) { val h = head(); if (h >= 0 && h != a) return false; if (sky.dist(a, b) > sky.reach) return false }
        return true
    }

    /** Aligned stars share their light: the lit one lights the dark one, for free (no dot, any colour, any distance). */
    fun alignLegal(a: Int, b: Int): Boolean {
        if (a !in 0 until n || b !in 0 until n || sky.alignIndex(a, b) < 0 || aligned(a, b)) return false
        if (!lit(a) || lit(b) || sky.isCrystal(b) || hidden(b) || eclipsed(a) || eclipsed(b) || !awake(b) || !orderOk(b)) return false
        val h = head(); return h < 0 || h == a
    }

    fun moves(): List<SkyLink> {
        val out = ArrayList<SkyLink>()
        val h = head()
        for (a in 0 until n) {
            if (!lit(a) || (h >= 0 && a != h) || sent[a] >= sky.stars[a].cap || eclipsed(a)) continue
            for (b in 0 until n) if (legal(a, b)) out += SkyLink(a, b)
        }
        for ((p, q) in sky.aligns) {
            if (alignLegal(p, q)) out += SkyLink(p, q, true)
            if (alignLegal(q, p)) out += SkyLink(q, p, true)
        }
        return out
    }

    /** Why a link from [a] to [b] isn't allowed, in the player's words. Empty when it is allowed. */
    // NO_ENERGY means the fault is the sending star (it has no dots left): the screen shakes that one.
    fun reason(a: Int, b: Int): String {
        if (b !in 0 until n) return ""
        val sb = sky.stars[b]
        if (a !in 0 until n || !lit(a)) return when {
            sky.isCrystal(b) -> "You can't draw a line to the **red crystal**. Light the stars on its **red dashed lines** to break it."
            else -> "Start from a **lit** star."
        }
        val sa = sky.stars[a]
        val h = head()
        return when {
            h >= 0 && a != h -> "Keep going from the **comet**."
            eclipsed(a) -> "The **planet** hides this star. It moves after every line."
            sa.cap == 0 -> NO_ENERGY
            sent[a] >= sa.cap -> NO_ENERGY
            lit(b) -> "That star is **already lit**."
            sky.isCrystal(b) -> "You can't draw a line to the **red crystal**. Light the stars on its **red dashed lines** to break it."
            hidden(b) -> "Light a star **next to the cloud** first."
            eclipsed(b) -> "The **planet** is in front of that star. It moves after every line."
            linked(a, b) -> "These two stars are **already joined**."
            sb.col == SkyCol.E && sa.col != SkyCol.G && sa.col != SkyCol.B -> "An **emerald** needs one line from **gold** and one from **blue**."
            sb.col == SkyCol.E -> "This **emerald** already has its line from ${if (sa.col == SkyCol.G) "**gold**" else "**blue**"}."
            !colourOk(a, b) -> "**Gold** and **blue** can't be joined. Go through a **white** star."
            sky.comet && sky.dist(a, b) > sky.reach -> "Too far: the comet reaches only stars **inside its ring**."
            !awake(b) -> "That star is **dim** right now. It brightens after the next line."
            !orderOk(b) -> "Greek order: light **${nextGreek()}** first."
            else -> ""
        }
    }

    /** The name of the next Greek letter to light ("Beta"), for the order rule. */
    fun nextGreek(): String {
        val r = nextOrder()
        val i = (0 until n).firstOrNull { sky.order[it] == r } ?: return "the earlier letters"
        return SkyGreek.word(sky.stars[i].greek).ifEmpty { "the earlier letters" }
    }
}

/** Greek letters of Bayer names ("Alp" = Alpha, α). */
object SkyGreek {
    private val CODES = listOf("Alp", "Bet", "Gam", "Del", "Eps", "Zet", "Eta", "The", "Iot", "Kap", "Lam", "Mu", "Nu", "Xi",
        "Omi", "Pi", "Rho", "Sig", "Tau", "Ups", "Phi", "Chi", "Psi", "Ome")
    private val WORDS = listOf("Alpha", "Beta", "Gamma", "Delta", "Epsilon", "Zeta", "Eta", "Theta", "Iota", "Kappa", "Lambda",
        "Mu", "Nu", "Xi", "Omicron", "Pi", "Rho", "Sigma", "Tau", "Upsilon", "Phi", "Chi", "Psi", "Omega")
    private const val LETTERS = "αβγδεζηθικλμνξοπρστυφχψω"
    /** Position in the alphabet (0 = Alpha), or -1. */
    fun rank(code: String): Int = if (code.isEmpty()) -1 else CODES.indexOfFirst { code.startsWith(it) }
    fun word(code: String): String = rank(code).let { if (it >= 0) WORDS[it] else "" }
    fun letter(code: String): String = rank(code).let { if (it >= 0) LETTERS[it].toString() else "" }
}

/** Searching a puzzle: hints in the game, checks in the generator. */
object SkySolver {
    sealed class Hint { class Link(val link: SkyLink) : Hint(); object Undo : Hint(); object Unknown : Hint() }

    /** The next link of a solution from [links]; Undo when this position can't be solved any more. Tries the stored
     * solution's links first, so hints follow one consistent plan. */
    fun hint(sky: Sky, links: List<SkyLink>, budget: Int = 120_000): Hint {
        val start = SkyBoard.of(sky, links)
        if (start.solved()) return Hint.Unknown
        val pref = sky.solution.toHashSet()
        val dead = HashSet<Long>()
        var left = budget
        fun go(b: SkyBoard): Boolean {
            if (b.solved()) return true
            if (--left < 0) return false
            if (b.key() in dead) return false
            val ms = b.moves().sortedBy { if (it in pref) 0 else 1 }
            for (m in ms) if (go(b.plus(m))) return true
            if (left >= 0) dead += b.key()
            return false
        }
        val ms = start.moves().sortedBy { if (it in pref) 0 else 1 }
        for (m in ms) {
            if (go(start.plus(m))) return Hint.Link(m)
            if (left < 0) return Hint.Unknown
        }
        return if (left < 0) Hint.Unknown else Hint.Undo
    }

    /** One full solution from the start (or null if none within [budget]); prefers [prefer]'s links. */
    fun solve(sky: Sky, budget: Int = 2_000_000, prefer: Collection<SkyLink> = emptyList()): List<SkyLink>? {
        val pref = prefer.toHashSet()
        val dead = HashSet<Long>()
        var left = budget
        var found: List<SkyLink>? = null
        fun go(b: SkyBoard): Boolean {
            if (b.solved()) { found = b.links; return true }
            if (--left < 0) return false
            if (b.key() in dead) return false
            val ms = if (pref.isEmpty()) b.moves() else b.moves().sortedBy { if (it in pref) 0 else 1 }
            for (m in ms) if (go(b.plus(m))) return true
            if (left >= 0) dead += b.key()
            return false
        }
        go(SkyBoard.start(sky))
        return found
    }

    /** Is the position solvable? null = the search ran out of [budget]. */
    fun solvable(b: SkyBoard, budget: Int = 2_000_000, memo: HashMap<Long, Boolean> = HashMap()): Boolean? {
        var left = budget
        fun go(x: SkyBoard): Boolean {
            if (x.solved()) return true
            memo[x.key()]?.let { return it }
            if (--left < 0) return false
            var ok = false
            for (m in x.moves()) if (go(x.plus(m))) { ok = true; break }
            if (left >= 0) memo[x.key()] = ok
            return ok
        }
        val r = go(b)
        return if (!r && left < 0) null else r
    }

    /** Share of random plays (a uniformly random legal move each turn, until stuck) that light every star. */
    fun randomWins(sky: Sky, plays: Int, rnd: java.util.Random): Double {
        var wins = 0
        repeat(plays) {
            var b = SkyBoard.start(sky)
            while (true) {
                if (b.solved()) { wins++; break }
                val ms = b.moves()
                if (ms.isEmpty()) break
                b = b.plus(ms[rnd.nextInt(ms.size)])
            }
        }
        return wins.toDouble() / plays
    }
}

/**
 * I9 (review 2026-12-24): Gogo says "the Little Bear", so the big name on a solved puzzle is the English one and
 * the Latin name moves to the small line. "Ursa Minor" + "The Little Bear. Its brightest star..." becomes
 * "The Little Bear" + "Ursa Minor. Its brightest star...". Names already in English ("The Pointers") and lines
 * that don't start with an English name ("The strong hero...", "A traveller...") stay as they are.
 */
internal fun skyEnglishName(name: String, about: String): Pair<String, String> {
    if (name.startsWith("The ") || !about.startsWith("The ")) return name to about
    if (about.length < 5 || !about[4].isUpperCase()) return name to about
    val cut = listOf(". ", ", ", " and its ", " on her ", " with the ").mapNotNull { about.indexOf(it).takeIf { i -> i > 0 } }.minOrNull()
        ?: about.length - (if (about.endsWith(".")) 1 else 0)
    val title = about.substring(0, cut)
    val rest = about.substring(cut).trimEnd()
    return title to (name + (if (rest.isEmpty() || rest == ".") "" else rest))
}

/**
 * The level file (assets/stars/skies.txt), written by the generator:
 *  C code|title|about                        a constellation (or asterism)
 *  S code|name|greek|x|y|z|mag               its stars, in order (index = order of the S lines of that code)
 *  L code|a.b a.b ...                        its figure lines
 *  P id|code|kind|stage|teach|mechs|stars|extras|solution
 *     stars: "i.col.cap.need.src[@z]" per puzzle star (i = index in the constellation; col w g b e)
 *     extras: tw=a.b  cr=c:a.b.c  bu=b:x.y  bl=i:phase  pl=i.j.k  or=i.j.k  gi=i  fo=i:a.b  al=i.j  re=reach
 *             hb=h.f (star h hides right behind star f: same place on the chart, farther away)
 *             ln=a.b,c.d (the figure's lines when a puzzle leaves some faint stars of the figure out)
 *             ro=degrees (the stars are turned by this much, so the ones the puzzle uses fill the screen)
 *     solution: a>b (link) or a~b (alignment), puzzle-local indices
 * Positions are re-fitted to the box for the stars a puzzle uses.
 */
class SkyBook private constructor(
    private val cons: Map<String, Con>,
    private val puzzles: List<Entry>,
) {
    class Star0(val name: String, val greek: String, val x: Float, val y: Float, val z: Float, val mag: Float)
    class Con(val code: String, val title: String, val about: String, val stars: MutableList<Star0> = ArrayList(),
              val lines: MutableList<Pair<Int, Int>> = ArrayList())
    class Entry(val id: String, val con: String, val kind: SkyKind, val stage: Int, val line: String)

    val size get() = puzzles.size
    fun con(code: String): Con? = cons[code]
    fun entries(): List<Entry> = puzzles

    /** The puzzle of [con] and [kind] for [stage]: the one made for that stage, else the nearest one below, else above. */
    fun pick(con: String, kind: SkyKind, stage: Int): Sky? {
        val list = puzzles.filter { it.con == con && it.kind == kind }
        if (list.isEmpty()) return null
        val e = list.filter { it.stage <= stage }.maxByOrNull { it.stage } ?: list.minByOrNull { it.stage }!!
        return build(e)
    }

    /**
     * Like [pick], for a player who has had the lessons in [seen]: from the puzzle made for [stage] down, the first one
     * that brings at most one rule they haven't had (the puzzle screen teaches it). On the normal path that is the puzzle
     * made for [stage]; a save from before a new curve catches up one rule at a time.
     */
    fun pickFor(con: String, kind: SkyKind, stage: Int, seen: Set<Mech>): Sky? {
        val list = puzzles.filter { it.con == con && it.kind == kind }
        if (list.isEmpty()) return null
        val order = list.filter { it.stage <= stage }.sortedByDescending { it.stage }.ifEmpty { listOf(list.minByOrNull { it.stage }!!) }
        var first: Sky? = null
        for (e in order) {
            val sky = build(e) ?: continue
            if (first == null) first = sky
            if ((sky.mechs - seen - SkyPlan.BASICS).size <= 1) return sky
        }
        return first
    }

    fun byId(id: String): Sky? = puzzles.firstOrNull { it.id == id }?.let { build(it) }

    fun build(e: Entry): Sky? = try { parsePuzzle(e) } catch (x: Exception) { null }

    private fun parsePuzzle(e: Entry): Sky {
        val f = e.line.split('|')
        val con = cons[f[1]] ?: error("no constellation ${f[1]}")
        val teach = Mech.of(f[4])
        val mechs = f[5].split(',').mapNotNull { Mech.of(it) }.toSet()
        data class PS(val ci: Int, val col: Int, val cap: Int, val need: Int, val src: Boolean, val z: Float?)
        val ps = f[6].trim().split(' ').filter { it.isNotEmpty() }.map { tok ->
            val (body, z) = tok.split('@').let { it[0] to it.getOrNull(1)?.toFloat() }
            val p = body.split('.')
            PS(p[0].toInt(), when (p[1]) { "g" -> SkyCol.G; "b" -> SkyCol.B; "e" -> SkyCol.E; else -> SkyCol.W }, p[2].toInt(), p[3].toInt(), p[4] == "1", z)
        }
        // Turn the stars this puzzle uses (ro=degrees), then fit them to the box, keeping their shape.
        val ro = f[7].split(' ').firstOrNull { it.startsWith("ro=") }?.substringAfter('=')?.toFloatOrNull() ?: 0f
        val ca = kotlin.math.cos(Math.toRadians(ro.toDouble())).toFloat(); val sa = kotlin.math.sin(Math.toRadians(ro.toDouble())).toFloat()
        val rx = ps.map { con.stars[it.ci].x * ca - con.stars[it.ci].y * sa }.toMutableList()
        val ry = ps.map { con.stars[it.ci].x * sa + con.stars[it.ci].y * ca }.toMutableList()
        // A hidden star sits exactly behind its front star on the chart (hb=h.f): only its depth differs.
        val behind = IntArray(ps.size) { -1 }
        f[7].trim().split(' ').filter { it.startsWith("hb=") }.forEach { kv ->
            val h = kv.substringAfter('=').substringBefore('.').toInt(); val fr = kv.substringAfterLast('.').toInt()
            if (h in ps.indices && fr in ps.indices && h != fr) { behind[h] = fr; rx[h] = rx[fr]; ry[h] = ry[fr] }
        }
        val xs = rx; val ys = ry
        val w = (xs.max() - xs.min()).coerceAtLeast(1e-3f); val h = (ys.max() - ys.min()).coerceAtLeast(1e-3f)
        val sc = minOf(3f / w, 1f / h)
        val cx = (xs.max() + xs.min()) / 2f; val cy = (ys.max() + ys.min()) / 2f
        val stars = ps.mapIndexed { i, p ->
            val s = con.stars[p.ci]
            SkyStar(s.name, s.greek, (rx[i] - cx) * sc, (ry[i] - cy) * sc, p.z ?: s.z, s.mag, p.col, p.cap, p.need, p.src)
        }
        val n = stars.size
        val local = HashMap<Int, Int>().apply { ps.forEachIndexed { i, p -> put(p.ci, i) } }
        val lines = con.lines.mapNotNull { (a, b) -> val p = local[a]; val q = local[b]; if (p != null && q != null) p to q else null }
        val twin = IntArray(n) { -1 }
        val seal = arrayOfNulls<IntArray>(n)
        val burst = arrayOfNulls<IntArray>(n)
        val blink = IntArray(n) { -1 }
        var planet = IntArray(0)
        val order = IntArray(n)
        val gift = BooleanArray(n)
        val fog = arrayOfNulls<IntArray>(n)
        val aligns = ArrayList<Pair<Int, Int>>()
        var reach = 0f
        var lineOverride: List<Pair<Int, Int>>? = null
        fun ints(s: String) = s.split('.').filter { it.isNotEmpty() }.map { it.toInt() }.toIntArray()
        f[7].trim().split(' ').filter { it.contains('=') }.forEach { kv ->
            val k = kv.substringBefore('='); val v = kv.substringAfter('=')
            when (k) {
                "tw" -> { val p = ints(v); twin[p[0]] = p[1]; twin[p[1]] = p[0] }
                "cr" -> seal[v.substringBefore(':').toInt()] = ints(v.substringAfter(':'))
                "bu" -> burst[v.substringBefore(':').toInt()] = ints(v.substringAfter(':'))
                "bl" -> blink[v.substringBefore(':').toInt()] = v.substringAfter(':').toInt()
                "pl" -> planet = ints(v)
                "or" -> ints(v).forEachIndexed { r, i -> order[i] = r + 1 }
                "gi" -> gift[v.toInt()] = true
                "fo" -> fog[v.substringBefore(':').toInt()] = ints(v.substringAfter(':'))
                "al" -> { val p = ints(v); aligns += p[0] to p[1] }
                "re" -> reach = v.toFloat()
                "ln" -> lineOverride = v.split(',').filter { '.' in it }.map { it.substringBefore('.').toInt() to it.substringAfter('.').toInt() }
            }
        }
        val solution = f.getOrNull(8)?.trim()?.split(' ')?.filter { it.length >= 3 }?.map { tok ->
            if ('~' in tok) SkyLink(tok.substringBefore('~').toInt(), tok.substringAfter('~').toInt(), true)
            else SkyLink(tok.substringBefore('>').toInt(), tok.substringAfter('>').toInt())
        } ?: emptyList()
        return Sky(e.id, con.code, con.title, con.about, e.kind, e.stage, stars, lineOverride ?: lines, twin, seal, burst, blink, planet,
            order, gift, fog, aligns, behind, reach, teach, mechs, solution)
    }

    companion object {
        fun parse(text: String): SkyBook {
            val cons = LinkedHashMap<String, Con>()
            val puzzles = ArrayList<Entry>()
            text.lineSequence().forEach { raw ->
                val line = raw.trimEnd()
                if (line.length < 3 || line[1] != ' ') return@forEach
                val body = line.substring(2)
                try {
                    when (line[0]) {
                        'C' -> { val f = body.split('|'); val (t, a) = skyEnglishName(f[1], f.getOrElse(2) { "" }); cons[f[0]] = Con(f[0], t, a) }
                        'S' -> { val f = body.split('|'); cons[f[0]]?.stars?.add(Star0(f[1], f[2], f[3].toFloat(), f[4].toFloat(), f[5].toFloat(), f[6].toFloat())) }
                        'L' -> { val f = body.split('|'); cons[f[0]]?.lines?.addAll(f[1].trim().split(' ').filter { '.' in it }.map { it.substringBefore('.').toInt() to it.substringAfter('.').toInt() }) }
                        'P' -> { val f = body.split('|'); puzzles += Entry(f[0], f[1], SkyKind.of(f[2]), f[3].toInt(), body) }
                    }
                } catch (_: Exception) { }
            }
            return SkyBook(cons, puzzles)
        }
    }
}
