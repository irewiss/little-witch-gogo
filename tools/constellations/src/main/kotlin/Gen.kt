package gen

import com.littlewitch.gogo.Mech
import com.littlewitch.gogo.Mech.*
import com.littlewitch.gogo.Sky
import com.littlewitch.gogo.SkyBoard
import com.littlewitch.gogo.SkyBook
import com.littlewitch.gogo.SkyCam
import com.littlewitch.gogo.SkyCol
import com.littlewitch.gogo.SkyGreek
import com.littlewitch.gogo.SkyKind
import com.littlewitch.gogo.SkyLink
import com.littlewitch.gogo.SkyPlan
import com.littlewitch.gogo.SkySolver
import org.json.JSONObject
import java.io.File
import java.util.Random
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

// ------------------------------------------------------------------------------------------------ star data

class LStar(val name: String, val greek: String, val x: Float, val y: Float, val z: Float, val mag: Float, val fig: Boolean)

class Lay(val code: String, val title: String, val about: String, val stars: List<LStar>, val lines: List<Pair<Int, Int>>) {
    val conText: String by lazy {
        buildString {
            append("C $code|$title|$about\n")
            stars.forEach { s -> append("S $code|${s.name}|${s.greek}|${f3(s.x)}|${f3(s.y)}|${f2(s.z)}|${f2(s.mag)}\n") }
            append("L $code|" + lines.joinToString(" ") { "${it.first}.${it.second}" } + "\n")
        }
    }
}

fun f3(v: Float) = String.format(java.util.Locale.ROOT, "%.3f", v)
fun f2(v: Float) = String.format(java.util.Locale.ROOT, "%.2f", v)

fun loadLays(path: String, codes: Set<String>): Map<String, Lay> {
    val o = JSONObject(File(path).readText())
    val out = LinkedHashMap<String, Lay>()
    for (k in o.keys()) {
        val v = o.getJSONObject(k)
        val code = v.getString("id")
        if (code !in codes) continue
        if (k.startsWith("ast:") && code != "BDr") continue
        val st = v.getJSONArray("stars")
        val stars = (0 until st.length()).map { i ->
            val s = st.getJSONObject(i)
            LStar(s.getString("name").replace("|", " "), s.optString("bayer", ""), s.getDouble("x").toFloat(), s.getDouble("y").toFloat(),
                s.getDouble("z").toFloat(), s.getDouble("mag").toFloat(), !s.getBoolean("field"))
        }
        val ln = v.getJSONArray("lines")
        val lines = (0 until ln.length()).map { i -> val p = ln.getJSONArray(i); p.getInt(0) to p.getInt(1) }.filter { it.first != it.second }
        val (title, about) = TEXTS[code] ?: (v.getString("native") to v.getString("english"))
        out[code] = Lay(code, title, about, stars, lines)
    }
    return out
}

// ------------------------------------------------------------------------------------------------ specs

class Spec(
    val kind: SkyKind, val stage: Int, val teach: Mech?, val mechs: Set<Mech>, val n: Int, val sources: Int,
    val target: Double, val decoys: Int,
    /** Stars hidden right behind another one (turn the sky to find them), on top of [n]. */ val hidden: Int = 0,
) {
    override fun toString() = "${kind.code}.$stage n=$n+$hidden src=$sources teach=${teach?.code} [${mechs.joinToString(",") { it.code }}] p=${"%.3f".format(target)}"
}

val TEACH_N = mapOf(DEAD to 5, CRYSTAL to 7, PLANET to 7, ALIGN to 8, BURST to 8, COLOUR to 7, TWIN to 8, COMET to 9,
    NEBULA to 9, EMERALD to 8, BLINK to 8, WHITE to 7, DOUBLE to 7, SOURCES to 8, GIFT to 8, ORDER to 9)

/** The mix right after each lesson brings the new rule back with two older ones. (Stage 5 teaches the burst star since
 * 2026-12-25, so its mix of crystal, burst and colours is gone.) */
val MIXES = mapOf(
    7 to listOf(TWIN, PLANET, COLOUR), 9 to listOf(COMET, CRYSTAL, TWIN),
    11 to listOf(NEBULA, ALIGN, TWIN), 13 to listOf(EMERALD, BURST, PLANET), 15 to listOf(BLINK, COMET, TWIN),
    17 to listOf(WHITE, NEBULA, CRYSTAL), 19 to listOf(DOUBLE, TWIN, ALIGN), 21 to listOf(SOURCES, BURST, EMERALD),
    23 to listOf(GIFT, CRYSTAL, COLOUR), 25 to listOf(ORDER, PLANET, GIFT),
)
val MIX_N = mapOf(7 to 9, 9 to 10, 11 to 10, 13 to 10, 15 to 10, 17 to 11, 19 to 11, 21 to 11, 23 to 11, 25 to 11)

/** Lessons that keep every star in view: their own rule already hides or moves stars. */
val NO_HIDDEN_LESSON = setOf(ALIGN, COMET, NEBULA, PLANET)

/** Mechanics that can't share a puzzle with a comet (one stroke never comes back to a star). */
val NOT_WITH_COMET = setOf(DOUBLE, EMERALD, GIFT)
/** Rules a random mix can pick (white bridges come with colours, see [support]). */
val SPECIAL = listOf(CRYSTAL, PLANET, ALIGN, BURST, COLOUR, TWIN, COMET, NEBULA, EMERALD, BLINK, DOUBLE, SOURCES, GIFT, ORDER)

fun support(ms: Set<Mech>, known: Set<Mech>): Set<Mech> {
    var m = ms + setOf(LINK, DOTS, DEAD)
    if (EMERALD in m) m = m + COLOUR
    if (COLOUR in m && WHITE in known) m = m + WHITE
    if (WHITE in m) m = m + COLOUR
    return m
}

/** A random mix of [k] known mechanics, the most recent ones more likely. */
fun randomMix(known: Set<Mech>, k: Int, rnd: Random): List<Mech> {
    val pool = SPECIAL.filter { it in known }.toMutableList()
    val out = ArrayList<Mech>()
    while (out.size < k && pool.isNotEmpty()) {
        val ws = pool.map { m -> (SkyPlan.TEACH[m] ?: 0) + 4.0 }
        var r = rnd.nextDouble() * ws.sum(); var i = 0
        while (i < pool.size - 1 && r > ws[i]) { r -= ws[i]; i++ }
        val m = pool.removeAt(i)
        if (m == COMET && out.any { it in NOT_WITH_COMET }) continue
        if (m in NOT_WITH_COMET && COMET in out) continue
        // One stroke through gold and blue stars needs white bridges to pass between the colours.
        if (WHITE !in known && ((m == COMET && COLOUR in out) || (m == COLOUR && COMET in out))) continue
        out += m
    }
    return out
}

fun specFor(kind: SkyKind, s: Int, rnd: Random): Spec {
    val known = SkyPlan.known(s)
    return when (kind) {
        SkyKind.MAIN -> {
            val teach = SkyPlan.TEACH.entries.firstOrNull { it.value == s }?.key
            if (teach != null) {
                val ms = support(setOf(teach), known + teach)
                // Kamon's lessons (stages 1 to 3) keep every star in view; later lessons hide one star behind another.
                val hid = if (s >= 4 && teach !in NO_HIDDEN_LESSON) 1 else 0
                Spec(kind, s, teach, ms, TEACH_N[teach] ?: 8, if (teach == SOURCES) 2 else 1, 0.40 * 0.955.pow(s), if (s < 4) 1 else 0, hid)
            } else {
                val mix = MIXES[s] ?: randomMix(known, 3 + rnd.nextInt(2), rnd)
                val ms = support(mix.toSet(), known)
                val hid = 1 + (if (s >= 14 && rnd.nextFloat() < 0.4f) 1 else 0)
                Spec(kind, s, null, ms, MIX_N[s] ?: (11 + rnd.nextInt(2)), if (SOURCES in ms) 2 else 1, 0.20 * 0.90.pow(s - 6), 0, hid)
            }
        }
        SkyKind.SIDE -> {
            val mix = randomMix(known, 1 + rnd.nextInt(2), rnd)
            val ms = support(mix.toSet(), known)
            Spec(kind, s, null, ms, 7 + min(3, s / 8), if (SOURCES in ms) 2 else 1, 0.32 * 0.95.pow(s), 1, if (rnd.nextFloat() < 0.75f) 1 else 0)
        }
        SkyKind.CHALLENGE -> {
            val mix = randomMix(known, min(4, 2 + s / 8), rnd)
            val ms = support(mix.toSet(), known)
            Spec(kind, s, null, ms, 12 + (if (s > 16) 1 else 0), if (SOURCES in ms) 2 else 1, 0.035 * 0.93.pow(s - 4), 0, 1 + (if (rnd.nextFloat() < 0.5f) 1 else 0))
        }
        SkyKind.CHEST -> Spec(kind, s, null, support(emptySet(), setOf(DEAD)), 7, 1, 0.35, 0, 1)
        SkyKind.STORY -> Spec(kind, s, null, emptySet(), 5, 1, 0.5, 0)
    }
}

// ------------------------------------------------------------------------------------------------ building

const val LINKED = 0; const val TWIN_LIT = 1; const val BURST_T = 2; const val R_CRYSTAL = 3; const val ALIGN_LIT = 4

class Cand(val line: String, val sky: Sky, val plan: List<SkyLink>)

class Builder(val lay: Lay, val spec: Spec, val rnd: Random, val id: String) {
    lateinit var sel: List<Int>
    lateinit var px: FloatArray; lateinit var py: FloatArray; lateinit var pz: FloatArray
    var n = 0
    var rot = 0
    var lines: List<Pair<Int, Int>> = emptyList()   // local indices
    lateinit var figEdge: Array<BooleanArray>

    fun has(m: Mech) = m in spec.mechs
    fun d(a: Int, b: Int) = hypot(px[a] - px[b], py[a] - py[b])

    /** Pick the stars: the figure (its faintest stars left out when the puzzle should be smaller), then field stars, then
     * the field stars that will hide right behind another star. */
    fun choose(): Boolean {
        val fig = lay.stars.indices.filter { lay.stars[it].fig }.toMutableList()
        var edges = lay.lines.filter { it.first in fig && it.second in fig }.toMutableList()
        val nFig = min(fig.size, spec.n).coerceAtLeast(min(fig.size, 3))
        while (fig.size > nFig) {
            val deg = fig.associateWith { v -> edges.count { it.first == v || it.second == v } }
            val cand = fig.filter { deg[it]!! <= 2 }.ifEmpty { fig }
            val v = cand.maxByOrNull { lay.stars[it].mag + rnd.nextFloat() * 0.3f }!!
            val nb = edges.filter { it.first == v || it.second == v }.map { if (it.first == v) it.second else it.first }
            edges = edges.filter { it.first != v && it.second != v }.toMutableList()
            if (nb.size == 2 && edges.none { (it.first == nb[0] && it.second == nb[1]) || (it.first == nb[1] && it.second == nb[0]) }) edges += nb[0] to nb[1]
            fig.remove(v)
        }
        val field = lay.stars.indices.filter { !lay.stars[it].fig }.toMutableList()
        val need = (spec.n - fig.size).coerceAtLeast(0)
        if (field.size < need && fig.size + field.size < 4) return false
        val cx = fig.map { lay.stars[it].x }.average().toFloat(); val cy = fig.map { lay.stars[it].y }.average().toFloat()
        field.sortBy { hypot(lay.stars[it].x - cx, lay.stars[it].y - cy) + rnd.nextFloat() * 0.5f }
        val hid = min(spec.hidden, (field.size - need).coerceAtLeast(0))
        sel = fig + field.take(need) + field.drop(need).take(hid)
        n = sel.size
        if (n < 3 || n > 15) return false
        val nv = n - hid   // stars in view when the sky faces front; each hidden one sits right behind one of them
        // Turn the chosen stars so they fill a wide screen best (north kept up when it costs little).
        var bestScore = -1f
        for (deg in -90..90 step 3) {
            val a = Math.toRadians(deg.toDouble()); val ca = cos(a).toFloat(); val sa = sin(a).toFloat()
            val qx = sel.take(nv).map { lay.stars[it].x * ca - lay.stars[it].y * sa }; val qy = sel.take(nv).map { lay.stars[it].x * sa + lay.stars[it].y * ca }
            val w0 = (qx.max() - qx.min()).coerceAtLeast(1e-3f); val h0 = (qy.max() - qy.min()).coerceAtLeast(1e-3f)
            val score = min(3.2f / w0, 1f / h0) * (1f - 0.22f * abs(deg) / 90f)
            if (score > bestScore) { bestScore = score; rot = deg }
        }
        val ra = Math.toRadians(rot.toDouble()); val rca = cos(ra).toFloat(); val rsa = sin(ra).toFloat()
        // Positions as the game will show them (the same fit as SkyBook).
        val xs = sel.take(nv).map { lay.stars[it].x * rca - lay.stars[it].y * rsa }; val ys = sel.take(nv).map { lay.stars[it].x * rsa + lay.stars[it].y * rca }
        val w = (xs.max() - xs.min()).coerceAtLeast(1e-3f); val h = (ys.max() - ys.min()).coerceAtLeast(1e-3f)
        val sc = min(3f / w, 1f / h); val mx = (xs.max() + xs.min()) / 2f; val my = (ys.max() + ys.min()) / 2f
        px = FloatArray(n) { if (it < nv) (xs[it] - mx) * sc else 0f }
        py = FloatArray(n) { if (it < nv) (ys[it] - my) * sc else 0f }
        pz = FloatArray(n) { lay.stars[sel[it]].z }
        reserved = BooleanArray(n)
        for (hh in nv until n) if (!hideBehind(hh, nv)) return false
        val loc = sel.withIndex().associate { it.value to it.index }
        lines = edges.mapNotNull { (a, b) -> val p = loc[a]; val q = loc[b]; if (p != null && q != null) p to q else null }
        figEdge = Array(n) { BooleanArray(n) }
        lines.forEach { (a, b) -> figEdge[a][b] = true; figEdge[b][a] = true }
        return true
    }

    /** Hidden stars (h to its front star): h sits exactly behind it when the sky faces front. */
    val hidden = ArrayList<Pair<Int, Int>>()
    lateinit var reserved: BooleanArray
    fun isHidden(i: Int) = hidden.any { it.first == i }

    /** Put star [h] right behind one of the first [nv] stars, one that stands clear of the others so the hidden star
     * shows plainly once the sky turns a little. */
    fun hideBehind(h: Int, nv: Int): Boolean {
        val out = FloatArray(3); val o2 = FloatArray(3)
        val fronts = (0 until nv).filter { f -> !reserved[f] }.sortedBy { (if (lay.stars[sel[it]].fig) 0f else 0.6f) + rnd.nextFloat() }
        for (f in fronts) {
            val clear = (0 until nv).filter { it != f }.minOfOrNull { hypot(px[it] - px[f], py[it] - py[f]) } ?: 9f
            if (clear < 0.18f) continue
            val zf = pz[f].coerceIn(-0.8f, -0.25f)
            val zh = (zf + 1.05f).coerceIn(0.55f, 0.8f)
            val oldZ = pz[f]
            px[h] = px[f]; py[h] = py[f]; pz[h] = zh; pz[f] = zf
            // A small turn (left, right, up or down) shows it clear of its front star and of every other star.
            val ok = listOf(0.30f to 0f, -0.30f to 0f, 0f to 0.24f, 0f to -0.24f).any { (yw, pt) ->
                SkyCam.project(px[h], py[h], pz[h], yw, pt, out)
                (0 until h).all { j ->
                    SkyCam.project(px[j], py[j], pz[j], yw, pt, o2)
                    hypot(out[0] - o2[0], out[1] - o2[1]) >= if (j == f) 0.14f else 0.11f
                }
            }
            if (!ok) { pz[f] = oldZ; continue }
            if (zf != oldZ) zOver[f] = zf
            zOver[h] = zh
            reserved[h] = true; reserved[f] = true
            hidden += h to f
            return true
        }
        return false
    }

    fun hiddenClear(): Boolean {
        val out = FloatArray(3); val o2 = FloatArray(3)
        return hidden.all { (h, f) ->
            listOf(0.30f to 0f, -0.30f to 0f, 0f to 0.24f, 0f to -0.24f).any { (yw, pt) ->
                SkyCam.project(px[h], py[h], pz[h], yw, pt, out)
                (0 until n).all { j ->
                    if (j == h) return@all true
                    SkyCam.project(px[j], py[j], pz[j], yw, pt, o2)
                    hypot(out[0] - o2[0], out[1] - o2[1]) >= if (j == f) 0.14f else 0.11f
                }
            }
        }
    }

    // Plan state
    val role by lazy { IntArray(n) }
    val partner by lazy { IntArray(n) { -1 } }
    val src by lazy { BooleanArray(n) }
    val need by lazy { IntArray(n) { 1 } }
    val emer by lazy { BooleanArray(n) }
    val gift by lazy { BooleanArray(n) }
    val seal by lazy { arrayOfNulls<IntArray>(n) }
    val burst by lazy { arrayOfNulls<IntArray>(n) }
    val col by lazy { IntArray(n) }
    val cap by lazy { IntArray(n) }
    val blink by lazy { IntArray(n) { -1 } }
    var planet = IntArray(0)
    val order by lazy { IntArray(n) }
    val fog by lazy { arrayOfNulls<IntArray>(n) }
    val aligns = ArrayList<Pair<Int, Int>>()
    var reach = 0f
    val zOver = HashMap<Int, Float>()
    val seq = ArrayList<SkyLink>()
    val litAt by lazy { IntArray(n) { -1 } }
    val inc by lazy { IntArray(n) }
    val sender by lazy { Array(n) { ArrayList<Int>() } }

    fun free(i: Int) = !src[i] && role[i] == LINKED && need[i] == 1 && !emer[i] && !reserved[i]

    fun pickFree(pred: (Int) -> Boolean = { true }): Int? = (0 until n).filter { free(it) && pred(it) }.let { if (it.isEmpty()) null else it[rnd.nextInt(it.size)] }

    fun assignRoles(): Boolean {
        // Sources: a bright figure star, and for two sources the far end of the sky.
        val inView = (0 until n).filter { !isHidden(it) }
        val byMag = inView.sortedBy { lay.stars[sel[it]].mag }
        val s1 = if (rnd.nextFloat() < 0.6f) byMag[rnd.nextInt(min(3, byMag.size))] else inView[rnd.nextInt(inView.size)]
        src[s1] = true
        if (spec.sources >= 2) {
            val s2 = inView.filter { it != s1 }.sortedByDescending { d(it, s1) }.take(3).let { it[rnd.nextInt(it.size)] }
            src[s2] = true
        }
        val mix = spec.teach == null
        if (has(TWIN)) repeat(if (mix && rnd.nextFloat() < 0.4f) 2 else 1) {
            val v = pickFree() ?: return false
            val u = pickFree { it != v && d(it, v) > 0.55f } ?: return false
            role[v] = TWIN_LIT; partner[v] = u; partner[u] = v
        }
        if (has(BURST)) repeat(1) {
            val b = pickFree() ?: return false
            val k = if (spec.teach == BURST) 2 + rnd.nextInt(2) else 2
            val ts = (0 until n).filter { it != b && free(it) && partner[it] < 0 }.sortedBy { d(it, b) + rnd.nextFloat() * 0.15f }.take(k)
            if (ts.size < 2) return false
            ts.forEach { role[it] = BURST_T; partner[it] = b }
            burst[b] = ts.toIntArray()
            role[b] = LINKED; partner[b] = -2   // mark: a burst star (not free for other roles)
        }
        if (has(CRYSTAL)) repeat(if (mix && rnd.nextFloat() < 0.3f) 2 else 1) {
            val c = pickFree { partner[it] == -1 } ?: return false
            val k = 2 + (if (rnd.nextFloat() < 0.4f) 1 else 0)
            val ss = (0 until n).filter { it != c && !src[it] && role[it] != R_CRYSTAL && seal[it] == null && !isHidden(it) }.sortedBy { d(it, c) + rnd.nextFloat() * 0.1f }.take(k)
            if (ss.size < 2) return false
            role[c] = R_CRYSTAL; seal[c] = ss.toIntArray(); partner[c] = -3
        }
        if (has(ALIGN)) repeat(1) {
            val q = pickFree { partner[it] == -1 } ?: return false
            val ps = (0 until n).filter { it != q && role[it] == LINKED && !reserved[it] && d(it, q) in 0.28f..0.75f }
            if (ps.isEmpty()) return false
            val p = ps[rnd.nextInt(ps.size)]
            role[q] = ALIGN_LIT; partner[q] = p
            aligns += p to q
            val sgn = if (rnd.nextBoolean()) 1f else -1f
            zOver[p] = -0.72f * sgn; zOver[q] = 0.72f * sgn
            pz[p] = zOver[p]!!; pz[q] = zOver[q]!!
            if (alignAngles(p, q) == null) return false
        }
        if (has(DOUBLE)) repeat(if (spec.teach == DOUBLE) 1 + rnd.nextInt(2) else 1 + (if (rnd.nextFloat() < 0.3f) 1 else 0)) {
            val v = pickFree { partner[it] == -1 } ?: return false
            need[v] = 2
        }
        if (has(EMERALD)) repeat(1) {
            val v = pickFree { partner[it] == -1 } ?: return false
            emer[v] = true; need[v] = 2
        }
        return true
    }

    /** Light that follows from the lit stars by rule: twins, bursts, broken crystals. */
    fun closure(m0: Int): Int {
        var m = m0
        while (true) {
            var nm = m
            for (i in 0 until n) {
                if (nm and (1 shl i) != 0) continue
                val on = (role[i] == TWIN_LIT && nm and (1 shl partner[i]) != 0) ||
                    (partner[i] >= 0 && role[partner[i]] == TWIN_LIT && partner[partner[i]] == i && nm and (1 shl partner[i]) != 0) ||
                    (role[i] == BURST_T && nm and (1 shl partner[i]) != 0) ||
                    (role[i] == R_CRYSTAL && seal[i]!!.all { nm and (1 shl it) != 0 })
                if (on) nm = nm or (1 shl i)
            }
            if (nm == m) return m
            m = nm
        }
    }

    /** A comet: one stroke through every star that needs a link, each step inside the comet's ring (depth-first search). */
    fun growComet(): Boolean {
        val all = (1 shl n) - 1
        // The ring's size sits in a gap between star distances, so no star is ever on its edge.
        val ds = ArrayList<Float>(); for (i in 0 until n) for (j in i + 1 until n) ds += d(i, j)
        ds.sort()
        val pathStars = (0 until n).filter { role[it] == LINKED || src[it] }
        fun connected(r: Float): Boolean {
            val seen = HashSet<Int>(); val todo = ArrayDeque<Int>(); todo += pathStars[0]; seen += pathStars[0]
            while (todo.isNotEmpty()) { val u = todo.removeFirst(); for (v in pathStars) if (v !in seen && d(u, v) <= r) { seen += v; todo += v } }
            return seen.size == pathStars.size
        }
        val reaches = (0 until ds.size - 1).filter { ds[it + 1] - ds[it] >= 0.05f }.map { (ds[it] + ds[it + 1]) / 2 }
            .filter { it in 0.34f..1.6f && connected(it) }
        if (reaches.isEmpty()) return false
        reach = reaches[min(reaches.size - 1, rnd.nextInt(3))]
        val start = closure((0 until n).fold(0) { m, i -> if (src[i]) m or (1 shl i) else m })
        var budget = 6000
        val path = ArrayList<SkyLink>()
        fun go(lit: Int, head: Int): Boolean {
            if (lit == all) return true
            if (--budget < 0) return false
            val heads = if (head >= 0) listOf(head) else (0 until n).filter { lit and (1 shl it) != 0 }
            val opts = ArrayList<Pair<SkyLink, Double>>()
            for (h in heads) {
                for (b in 0 until n) {
                    if (lit and (1 shl b) != 0 || role[b] != LINKED || d(h, b) > reach) continue
                    opts += SkyLink(h, b) to exp(-d(h, b) / 0.25) * (if (figEdge[h][b]) 2.0 else 1.0) * (0.5 + rnd.nextDouble())
                }
                for ((p, q) in aligns) if (p == h && lit and (1 shl q) == 0) opts += SkyLink(p, q, true) to 3.0
            }
            // Warnsdorff: go first to the star with the fewest ways on, so the stroke doesn't strand one.
            fun onward(b: Int, lit2: Int) = (0 until n).count { lit2 and (1 shl it) == 0 && role[it] == LINKED && d(b, it) <= reach }
            for ((l, _) in opts.sortedWith(compareBy<Pair<SkyLink, Double>> { onward(it.first.b, lit or (1 shl it.first.b)) }.thenByDescending { it.second })) {
                path += l
                if (go(closure(lit or (1 shl l.b)), l.b)) return true
                path.removeAt(path.size - 1)
            }
            return false
        }
        if (!go(start, -1)) return false
        val out = IntArray(n)
        for (l in path) {
            seq += l
            if (!l.align) { out[l.a]++; sender[l.b] += l.a }
            inc[l.b]++
        }
        var lit = start
        seq.forEachIndexed { i, l -> val nl = closure(lit or (1 shl l.b)); for (k in 0 until n) if (lit and (1 shl k) == 0 && nl and (1 shl k) != 0) litAt[k] = i; lit = nl }
        for (i in 0 until n) cap[i] = out[i]
        return true
    }

    fun grow(): Boolean {
        if (has(COMET)) return growComet()
        val all = (1 shl n) - 1
        var lit = closure((0 until n).fold(0) { m, i -> if (src[i]) m or (1 shl i) else m })
        (0 until n).forEach { if (lit and (1 shl it) != 0) litAt[it] = -1 }
        val out = IntArray(n)
        val linkedPair = HashSet<Int>()
        var guard = 0
        while (lit != all) {
            if (guard++ > 80) return false
            val cs = ArrayList<Triple<Int, Int, Double>>()
            val head = if (has(COMET) && seq.isNotEmpty()) seq.last().b else -1
            for (b in 0 until n) {
                if (lit and (1 shl b) != 0 || role[b] != LINKED) continue
                for (a in 0 until n) {
                    if (a == b || lit and (1 shl a) == 0) continue
                    if (linkedPair.contains(min(a, b) * 16 + max(a, b))) continue
                    if (head >= 0 && a != head) continue
                    if (has(COMET) && d(a, b) > reach) continue
                    if (emer[b] && sender[b].isNotEmpty() && (sender[b][0] == a)) continue
                    var w = exp(-d(a, b) / 0.30) * (if (figEdge[a][b]) 2.5 else 1.0) / (1.0 + out[a] * 0.9)
                    if (role[a] == R_CRYSTAL || emer[a]) w *= 3.0
                    if (src[a] && seq.size > 2) w *= 0.6
                    if (need[b] == 2 && inc[b] == 1) w *= 2.0   // finish a double ring soon
                    cs += Triple(a, b, w)
                }
            }
            for ((p, q) in aligns) if (lit and (1 shl p) != 0 && lit and (1 shl q) == 0 && (head < 0 || head == p)) cs += Triple(p, q, -3.0)
            if (cs.isEmpty()) return false
            val tot = cs.sumOf { abs(it.third) }
            var r = rnd.nextDouble() * tot
            var pick = cs.last()
            for (c in cs) { r -= abs(c.third); if (r <= 0) { pick = c; break } }
            val (a, b, w) = pick
            val align = w < 0
            seq += SkyLink(a, b, align)
            if (!align) { out[a]++; linkedPair += min(a, b) * 16 + max(a, b); sender[b] += a }
            inc[b]++
            var nl = lit
            if (align || inc[b] >= need[b]) nl = nl or (1 shl b)
            nl = closure(nl)
            for (i in 0 until n) if (lit and (1 shl i) == 0 && nl and (1 shl i) != 0) litAt[i] = seq.size - 1
            lit = nl
        }
        for (i in 0 until n) cap[i] = out[i]
        return true
    }

    fun gifts(): Boolean {
        if (!has(GIFT)) return true
        repeat(if (spec.teach == GIFT) 1 else 1 + (if (rnd.nextFloat() < 0.35f) 1 else 0)) {
            // A star whose sender sends at least one more link: that sender gets one dot fewer.
            val cands = seq.filter { !it.align && !gift[it.b] && role[it.b] == LINKED && need[it.b] == 1 && !emer[it.b] && cap[it.a] >= 2 && !reserved[it.b] }
            if (cands.isEmpty()) return false
            val l = cands[rnd.nextInt(cands.size)]
            gift[l.b] = true; cap[l.a]--
        }
        return true
    }

    fun decoys() {
        repeat(spec.decoys) {
            if (rnd.nextFloat() < 0.6f) {
                val i = rnd.nextInt(n)
                if (role[i] != BURST_T || cap[i] > 0) cap[i]++
            }
        }
    }

    /** Colours: stars joined by links share a colour unless one of them is white. Neighbours of other colours make the
     * tempting wrong links. */
    fun colours(): Boolean {
        if (!has(COLOUR)) { for (i in 0 until n) col[i] = if (emer[i]) SkyCol.E else SkyCol.W; return true }
        val edges = seq.filter { !it.align }
        val emSenders = (0 until n).filter { emer[it] }.flatMap { e -> sender[e].take(2) }.toSet()
        var best: IntArray? = null; var bestScore = -1.0
        repeat(40) {
            val white = BooleanArray(n)
            if (has(WHITE)) {
                val k = if (spec.teach == WHITE) 1 else 1 + rnd.nextInt(2)
                val pool = (0 until n).filter { cap[it] > 0 && !emer[it] && it !in emSenders && role[it] != R_CRYSTAL }
                repeat(k) { if (pool.isNotEmpty()) white[pool[rnd.nextInt(pool.size)]] = true }
                if (spec.teach == WHITE) (0 until n).filter { src[it] }.forEach { white[it] = false }
            } else {
                // Colours alone: the source is the white star that starts both colours.
                (0 until n).filter { src[it] }.forEach { white[it] = true }
            }
            for (i in 0 until n) if (role[i] == R_CRYSTAL || emer[i]) white[i] = true   // they act as white senders
            // Regions: stars joined by links between two coloured stars.
            val root = IntArray(n) { it }
            fun f(x: Int): Int { var y = x; while (root[y] != y) y = root[y]; return y }
            for (l in edges) if (!white[l.a] && !white[l.b]) root[f(l.a)] = f(l.b)
            val regs = (0 until n).filter { !white[it] }.map { f(it) }.distinct()
            if (regs.size < 2 || regs.size > 10) return@repeat
            val emPairs = (0 until n).filter { emer[it] }.map { e -> sender[e][0] to sender[e][1] }
            for (mask in 0 until (1 shl regs.size)) {
                val c = IntArray(n) { i -> if (white[i]) SkyCol.W else if (mask and (1 shl regs.indexOf(f(i))) != 0) SkyCol.B else SkyCol.G }
                if (c.none { it == SkyCol.G } || c.none { it == SkyCol.B }) continue
                if (emPairs.any { (p, q) -> !((c[p] == SkyCol.G && c[q] == SkyCol.B) || (c[p] == SkyCol.B && c[q] == SkyCol.G)) }) continue
                var score = 0.0
                for (i in 0 until n) for (j in 0 until n) if (i != j && c[i] != SkyCol.W && c[j] != SkyCol.W && c[i] != c[j] && d(i, j) < 0.6f) score += 1.0
                if (spec.teach == WHITE) {
                    // The lesson needs a white star between a gold star and a blue one.
                    val bridge = (0 until n).any { w -> white[w] && !src[w] && role[w] != R_CRYSTAL && !emer[w] &&
                        edges.any { it.b == w && c[it.a] != SkyCol.W } && edges.any { it.a == w && c[it.b] != SkyCol.W && c[it.b] != c[edges.first { e -> e.b == w }.a] } }
                    if (!bridge) continue
                }
                score += rnd.nextDouble() * 2
                if (score > bestScore) { bestScore = score; best = c }
            }
        }
        val b = best ?: return false
        for (i in 0 until n) col[i] = if (emer[i]) SkyCol.E else b[i]
        // Emerald needs its gold link from the gold sender and its blue link from the blue one: already true by regions.
        return true
    }

    fun timing(): Boolean {
        if (has(BLINK)) {
            val k = if (spec.teach == BLINK) 2 else 1 + rnd.nextInt(2)
            val cands = seq.withIndex().filter { (i, l) -> i >= 1 && !l.align && role[l.b] == LINKED && need[l.b] == 1 && !emer[l.b] && blink[l.b] < 0 && !reserved[l.b] }
            if (cands.size < k) return false
            cands.shuffled(rnd).take(k).forEach { (i, l) -> blink[l.b] = i % 2 }
        }
        if (has(PLANET)) {
            var ok = false
            for (tries in 0 until 60) {
                val len = 3 + rnd.nextInt(2)
                val pool = (0 until n).filter { !reserved[it] }.sortedBy { abs(py[it]) + rnd.nextFloat() * 0.4f }.take(min(n, len + 3))
                if (pool.size < len) continue
                val pick = pool.shuffled(rnd).take(len).sortedBy { px[it] }.let { if (rnd.nextBoolean()) it.reversed() else it }
                val track = if (len == 3 && rnd.nextBoolean()) intArrayOf(pick[0], pick[1], pick[2], pick[1]) else pick.toIntArray()
                val valid = seq.withIndex().all { (i, l) -> track[i % track.size] != l.a && track[i % track.size] != l.b }
                // It must get in the way: some star it covers is used by the plan at another time.
                val bites = seq.withIndex().count { (i, l) -> val p = track[(i + 1) % track.size]; p == l.a || p == l.b }
                if (valid && bites >= 1) { planet = track; ok = true; break }
            }
            if (!ok) return false
        }
        if (has(ORDER)) {
            // Stars with Greek letters, in the order the plan lights them: keep the longest run in alphabetical order.
            val ls = (0 until n).filter { role[it] == LINKED && !src[it] && !reserved[it] && SkyGreek.rank(lay.stars[sel[it]].greek) >= 0 }.sortedBy { litAt[it] }
            val rk = ls.map { SkyGreek.rank(lay.stars[sel[it]].greek) }
            val best = IntArray(ls.size) { 1 }; val prev = IntArray(ls.size) { -1 }
            for (i in ls.indices) for (j in 0 until i) if (rk[j] < rk[i] && best[j] + 1 > best[i]) { best[i] = best[j] + 1; prev[i] = j }
            var end = best.indices.maxByOrNull { best[it] } ?: return false
            if (best[end] < 3) return false
            val chain = ArrayList<Int>()
            while (end >= 0) { chain += ls[end]; end = prev[end] }
            chain.reverse()
            val take = if (spec.teach == ORDER) min(chain.size, 4) else min(chain.size, 3 + rnd.nextInt(2))
            chain.take(take).forEachIndexed { r, i -> order[i] = r + 1 }
        }
        if (has(NEBULA)) {
            val k = if (spec.teach == NEBULA) 2 + rnd.nextInt(2) else 2
            val cands = (0 until n).filter { role[it] == LINKED && !src[it] && !reserved[it] && sender[it].isNotEmpty() && order[it] == 0 }.shuffled(rnd).take(k)
            if (cands.size < 2) return false
            for (h in cands) {
                val near = (0 until n).filter { it != h && it !in cands }.sortedBy { d(it, h) }.take(2)
                fog[h] = (listOf(sender[h][0]) + near).distinct().filter { it !in cands }.toIntArray()
            }
        }
        return true
    }

    /** The yaw and pitch at which two stars cover each other on screen (the game's camera, [SkyCam]), or null if out of reach. */
    fun alignAngles(p: Int, q: Int): Pair<Float, Float>? {
        if (d(p, q) < 0.25f) return null
        var best = Float.MAX_VALUE; var at: Pair<Float, Float>? = null
        val a = FloatArray(3); val b = FloatArray(3)
        var yaw = -SkyCam.YAW
        while (yaw <= SkyCam.YAW) {
            var pitch = -SkyCam.PITCH
            while (pitch <= SkyCam.PITCH) {
                SkyCam.project(px[p], py[p], pz[p], yaw, pitch, a); SkyCam.project(px[q], py[q], pz[q], yaw, pitch, b)
                val dd = hypot(a[0] - b[0], a[1] - b[1])
                if (dd < best) { best = dd; at = yaw to pitch }
                pitch += 0.01f
            }
            yaw += 0.01f
        }
        // Not too close to the front view (it must take a real turn) nor at the very end of the turn.
        return if (best < 0.02f && at != null && (abs(at.first) > 0.12f || abs(at.second) > 0.08f) &&
            abs(at.first) < SkyCam.YAW - 0.05f && abs(at.second) < SkyCam.PITCH - 0.04f) at else null
    }

    fun encode(sol: List<SkyLink>?): String {
        val stars = (0 until n).joinToString(" ") { i ->
            val c = when (col[i]) { SkyCol.G -> "g"; SkyCol.B -> "b"; SkyCol.E -> "e"; else -> "w" }
            "${sel[i]}.$c.${cap[i]}.${need[i]}.${if (src[i]) 1 else 0}" + (zOver[i]?.let { "@" + f2(it) } ?: "")
        }
        val ex = ArrayList<String>()
        for (i in 0 until n) if (role[i] == TWIN_LIT) ex += "tw=$i.${partner[i]}"
        for (i in 0 until n) seal[i]?.let { ex += "cr=$i:" + it.joinToString(".") }
        for (i in 0 until n) burst[i]?.let { ex += "bu=$i:" + it.joinToString(".") }
        for (i in 0 until n) if (blink[i] >= 0) ex += "bl=$i:${blink[i]}"
        if (planet.isNotEmpty()) ex += "pl=" + planet.joinToString(".")
        if (order.any { it > 0 }) ex += "or=" + (0 until n).filter { order[it] > 0 }.sortedBy { order[it] }.joinToString(".")
        for (i in 0 until n) if (gift[i]) ex += "gi=$i"
        for (i in 0 until n) fog[i]?.let { ex += "fo=$i:" + it.joinToString(".") }
        for ((p, q) in aligns) ex += "al=$p.$q"
        for ((h, f) in hidden) ex += "hb=$h.$f"
        if (reach > 0f) ex += "re=" + f3(reach)
        ex += "ln=" + lines.joinToString(",") { "${it.first}.${it.second}" }
        if (rot != 0) ex += "ro=$rot"
        val mechs = (spec.mechs + BEHIND).filter { m -> used(m) }.joinToString(",") { it.code }
        val s = (sol ?: emptyList()).joinToString(" ") { if (it.align) "${it.a}~${it.b}" else "${it.a}>${it.b}" }
        return "P $id|${lay.code}|${spec.kind.code}|${spec.stage}|${spec.teach?.code ?: "-"}|$mechs|$stars|${ex.joinToString(" ")}|$s"
    }

    /** A mechanic is listed only if the puzzle really has it. */
    fun used(m: Mech): Boolean = when (m) {
        LINK, DOTS -> true
        DEAD -> (0 until n).any { cap[it] == 0 }
        COLOUR -> col.any { it == SkyCol.G || it == SkyCol.B }
        WHITE -> has(COLOUR) && (0 until n).any { col[it] == SkyCol.W && !src[it] && role[it] != R_CRYSTAL }
        DOUBLE -> (0 until n).any { need[it] == 2 && !emer[it] }
        SOURCES -> src.count { it } >= 2
        TWIN -> role.any { it == TWIN_LIT }
        CRYSTAL -> role.any { it == R_CRYSTAL }
        BURST -> burst.any { it != null }
        EMERALD -> emer.any { it }
        GIFT -> gift.any { it }
        BLINK -> blink.any { it >= 0 }
        PLANET -> planet.isNotEmpty()
        ORDER -> order.any { it > 0 }
        NEBULA -> fog.any { it != null }
        COMET -> reach > 0f
        ALIGN -> aligns.isNotEmpty()
        BEHIND -> hidden.isNotEmpty()
    }

    var why = ""
    fun build(): Cand? {
        if (!choose()) { why = "choose"; return null }
        if (!assignRoles()) { why = "roles"; return null }
        // Alignments move their two stars in depth: each hidden star must still show clear of every star once turned.
        if (!hiddenClear()) { why = "hidden"; return null }
        if (!grow()) { why = "grow"; return null }
        if (!gifts()) { why = "gifts"; return null }
        // A broken crystal or a lit emerald should send light on: that is the reward of the lesson.
        if (spec.teach == CRYSTAL && (0 until n).none { role[it] == R_CRYSTAL && cap[it] > 0 }) { why = "crys-send"; return null }
        if (spec.teach == EMERALD && (0 until n).none { emer[it] && cap[it] > 0 }) { why = "emer-send"; return null }
        decoys()
        if (!colours()) { why = "colours"; return null }
        if (!timing()) { why = "timing"; return null }
        why = "eval"
        val line = encode(null)
        val sky = parseOne(lay, line) ?: return null
        return Cand(line, sky, seq.toList())
    }
}

fun parseOne(lay: Lay, line: String): Sky? {
    val book = SkyBook.parse(lay.conText + line + "\n")
    return book.entries().firstOrNull()?.let { book.build(it) }
}

// ------------------------------------------------------------------------------------------------ checks

/** The puzzle with one mechanic taken away, to prove the mechanic is needed. */
fun without(line: String, m: Mech): String {
    val f = line.split('|').toMutableList()
    val ex = f[7].split(' ').filter { it.isNotEmpty() }.toMutableList()
    when (m) {
        TWIN -> ex.removeAll { it.startsWith("tw=") }
        BURST -> ex.removeAll { it.startsWith("bu=") }
        GIFT -> ex.removeAll { it.startsWith("gi=") }
        ALIGN -> ex.removeAll { it.startsWith("al=") }
        CRYSTAL -> ex.removeAll { it.startsWith("cr=") }
        BLINK -> ex.removeAll { it.startsWith("bl=") }
        PLANET -> ex.removeAll { it.startsWith("pl=") }
        ORDER -> ex.removeAll { it.startsWith("or=") }
        NEBULA -> ex.removeAll { it.startsWith("fo=") }
        SOURCES -> {
            val st = f[6].split(' ').toMutableList()
            val srcs = st.withIndex().filter { it.value.split('@')[0].endsWith(".1") }
            if (srcs.size >= 2) { val (i, v) = srcs.last(); st[i] = v.replaceRange(v.split('@')[0].length - 1, v.split('@')[0].length, "0") }
            f[6] = st.joinToString(" ")
        }
        COLOUR, WHITE -> f[6] = f[6].split(' ').joinToString(" ") { t -> val p = t.split('.').toMutableList(); if (p[1] != "e") p[1] = "w"; p.joinToString(".") }
        else -> {}
    }
    f[7] = ex.joinToString(" ")
    return f.joinToString("|")
}

class Score(val cand: Cand, val sol: List<SkyLink>, val p: Double, val cost: Double)

/** The exact chance that random play (a uniformly random legal move each turn) lights every star, or null if the
 * position tree is too big to walk ([budget] positions). */
fun exactWins(sky: Sky, budget: Int = 250_000): Double? {
    val memo = HashMap<Long, Double>()
    var left = budget
    fun go(b: SkyBoard): Double {
        if (b.solved()) return 1.0
        memo[b.key()]?.let { return it }
        if (--left < 0) return 0.0
        val ms = b.moves()
        val v = if (ms.isEmpty()) 0.0 else ms.sumOf { go(b.plus(it)) } / ms.size
        memo[b.key()] = v
        return v
    }
    val r = go(SkyBoard.start(sky))
    return if (left < 0) null else r
}

/** Random-play success: exact when the tree is small, else sampled. */
fun winRate(sky: Sky, plays: Int, rnd: Random): Double = exactWins(sky) ?: SkySolver.randomWins(sky, plays, rnd)

var lastWhy = ThreadLocal<String>()
fun evaluate(lay: Lay, spec: Spec, c: Cand, rnd: Random): Score? {
    val sky = c.sky
    lastWhy.set("solve")
    val sol = SkySolver.solve(sky, 150_000, c.plan) ?: return null
    lastWhy.set("essential")
    // The mechanic a puzzle teaches must matter: without it, the puzzle can't be solved (or gets clearly easier).
    val t = spec.teach
    if (t != null) {
        val proof = setOf(TWIN, BURST, GIFT, ALIGN, CRYSTAL, SOURCES)
        if (t in proof) {
            val w = parseOne(lay, without(c.line, t)) ?: return null
            val r = SkySolver.solvable(SkyBoard.start(w), 150_000) ?: return null
            if (r) return null
        }
    }
    lastWhy.set("p0")
    val p = winRate(sky, 700, rnd)
    if (p <= 0.0) return null
    lastWhy.set("matters")
    if (t != null && t in setOf(BLINK, PLANET, ORDER, NEBULA, COLOUR)) {
        val w = parseOne(lay, without(c.line, t)) ?: return null
        val pw = winRate(w, 700, rnd)
        if (pw < p * 1.15) return null   // the new rule must make a difference
    }
    if (t == WHITE) {
        val ok = sky.stars.indices.any { wi -> sky.stars[wi].col == SkyCol.W && !sky.stars[wi].src &&
            sol.any { it.b == wi && sky.stars[it.a].col != SkyCol.W } && sol.any { it.a == wi && sky.stars[it.b].col != SkyCol.W } &&
            sol.filter { it.b == wi }.map { sky.stars[it.a].col }.toSet() != sol.filter { it.a == wi }.map { sky.stars[it.b].col }.toSet() }
        if (!ok) return null
    }
    // Looks: short links, along the figure's lines.
    val lenCost = sol.filter { !it.align }.map { sky.dist(it.a, it.b).toDouble() }.average()
    val figShare = sol.count { l -> sky.lines.any { (a, b) -> (a == l.a && b == l.b) || (a == l.b && b == l.a) } }.toDouble() / sol.size
    val cost = abs(ln(p) - ln(spec.target)) + 0.6 * lenCost + 0.4 * (1 - figShare)
    return Score(c, sol, p, cost)
}

fun makePuzzle(lay: Lay, kind: SkyKind, stage: Int, log: StringBuilder): String? {
    val seed = (lay.code + kind.code + stage).hashCode().toLong() * 7919L
    val rnd = Random(seed)
    val spec = specFor(kind, stage, rnd)
    val id = "${lay.code}.${kind.code}.$stage"
    var best: Score? = null
    var valid = 0; var tries = 0
    val whys = HashMap<String, Int>()
    while (tries < 400 && valid < 18) {
        tries++
        val b = Builder(lay, spec, Random(rnd.nextLong()), id)
        val c = try { b.build() } catch (e: Exception) { b.why = "exc ${e.javaClass.simpleName}"; null }
        if (c == null) { whys[b.why] = (whys[b.why] ?: 0) + 1; continue }
        val s = evaluate(lay, spec, c, rnd)
        if (s == null) { val w = "eval:" + lastWhy.get(); whys[w] = (whys[w] ?: 0) + 1; continue }
        valid++
        if (best == null || s.cost < best.cost) best = s
    }
    val b = best ?: run { log.append("FAIL $id $spec tries=$tries $whys\n"); return null }
    val p = winRate(b.cand.sky, 3000, rnd)
    val line = b.cand.line.substringBeforeLast('|') + "|" + b.sol.joinToString(" ") { if (it.align) "${it.a}~${it.b}" else "${it.a}>${it.b}" }
    log.append(String.format(java.util.Locale.ROOT, "OK %-14s n=%2d links=%2d p=%.4f target=%.4f valid=%d tries=%d [%s]\n",
        id, b.cand.sky.n, b.sol.size, p, spec.target, valid, tries, b.cand.sky.mechs.joinToString(",") { it.code }))
    return line
}
