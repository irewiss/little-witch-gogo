package com.littlewitch.gogo

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * What has to be done at a small circle. Each one asks for other gestures than the town's big circle (wipe the whole
 * place, tap the crystal), so a town never gives the same job twice.
 */
enum class SmallJob {
    /** Under a heap of whatever covers this town: rub it off, then draw circles around the crystal to unscrew it. */
    BURIED,
    /** Little red crystals all around it: tap them from the smallest to the biggest, then drag the big one out. */
    OVERGROWN,
}

/** One of the small magic circles of a town: its key in the save, where it lies on the painting, and its job. */
class SmallCircle(val id: String, val at: Pt, val rx: Float, val ry: Float, val job: SmallJob)

/**
 * The small magic circles (Raphael, 2026-12-26: every town has several circles). The towns with one painted place get one
 * or two of them beside the big one, inside the same painting. Each gives the town's bar three steps (Connection.kt), like
 * the big one, and each has its own constellation, smaller than the big circle's and with no new rule, so the puzzle curve
 * (SkyPlan) still counts the big circles only.
 *
 * Save keys, as for any circle: ash_<id>, clean_<id>, circle_<id>; smallSky_<id>, its constellation, chosen once.
 */
object SmallCircles {
    /** Towns with one small circle: the first ring around Kamon, and the towns at the end of a road. The others have two. */
    private val ONE = setOf(14, 1, 6, 7, 10, 12, 15, 17, 21, 23)
    /** The lone small circle of those that is overgrown; the others are buried. */
    private val ONE_OVERGROWN = setOf(6, 10, 12, 17, 23)

    private const val RX = 105f
    private const val RY = 26f
    /**
     * Left and right spots on the placeholder paintings (tools/placeholders paints a stone slab there). High enough that
     * the Pen's chest, bottom left on the screen, covers none of them on a 16:9 to 20:9 phone.
     */
    private val DEFAULT = Pt(268f, 580f) to Pt(1404f, 580f)
    /** Towns with real art: where their floor has room. The temple's only one goes right: the chest covers its left side. */
    private val AT = mapOf(14 to (Pt(1392f, 690f) to Pt(352f, 690f)))

    private val cache = HashMap<Int, List<SmallCircle>>()

    fun of(loc: Loc): List<SmallCircle> = if (loc.scenes.size > 1) emptyList() else cache.getOrPut(loc.id) {
        val place = loc.scenes.first().place
        val (left, right) = AT[loc.id] ?: DEFAULT
        val even = loc.id % 2 == 0
        fun make(n: Int, at: Pt, job: SmallJob) = SmallCircle("${place.id}_c$n", at, RX, RY, job)
        if (loc.id in ONE) listOf(make(2, if (even) left else right, if (loc.id in ONE_OVERGROWN) SmallJob.OVERGROWN else SmallJob.BURIED))
        else listOf(make(2, if (even) left else right, SmallJob.BURIED), make(3, if (even) right else left, SmallJob.OVERGROWN))
    }

    fun here(place: Place): List<SmallCircle> = World.locOf(place)?.let { of(it) } ?: emptyList()

    /** What hides a buried one, in the player's text. */
    fun word(cover: Cover): String = if (cover == Cover.BLOSSOM) "petals" else cover.word

    /**
     * Its constellation: a small sky with only rules the player knows, chosen the first time and kept. It avoids the
     * constellations of this town and of the towns around, and those other small circles and last constellations used.
     */
    fun sky(ctx: Context, save: Save, c: SmallCircle, loc: Loc): Sky? {
        val book = Skies.book(ctx)
        val key = "smallSky_${c.id}"
        save.p.getString(key, null)?.let { id -> book.byId(id)?.let { return it } }
        val pick = fresh(save, book, loc, StarBonus.pool(ctx, save, if (c.job == SmallJob.BURIED) 5..8 else 8..11))
            .ifEmpty { StarBonus.pool(ctx, save, 3..14) }
        if (pick.isEmpty()) return null
        val e = pick[Math.floorMod(c.id.hashCode(), pick.size)]
        save.p.edit().putString(key, e.id).apply()
        return book.build(e)
    }

    /** [from] without the constellations of [loc] and its neighbours, and without those already used by other small skies. */
    fun fresh(save: Save, book: SkyBook, loc: Loc, from: List<SkyBook.Entry>): List<SkyBook.Entry> {
        fun codes(l: Loc) = SkyPlan.town(l.id)?.let { it.mains + it.sides + it.hard } ?: emptyList()
        val near = (World.neighbours(loc) + loc).flatMap { codes(it) }.toSet() + SkyPlan.BONUS
        val used = save.p.all.filterKeys { it.startsWith("smallSky_") || it.startsWith("linkSky_") }.values
            .mapNotNull { v -> (v as? String)?.let { book.byId(it)?.con } }.toSet()
        val far = from.filter { it.con !in near }
        return far.filter { it.con !in used }.ifEmpty { far }.ifEmpty { from }
    }
}

/**
 * A small circle while the player works on it: what is still in the way, and the gestures. Positions are painting pixels
 * from the circle's middle; times are the game screen's seconds. The screen saves the steps and plays the sounds ([Ev]).
 */
class SmallWork(val c: SmallCircle, val cover: Cover, covered: Boolean, crystalIn: Boolean, fixed: Boolean) {
    enum class Step { COVER, CRYSTAL, CIRCLE, DONE }
    enum class Ev { LUMP, CLEARED, TURN, SNAP, BREAK, WRONG, POP, FIX }

    var step by mutableStateOf(when { fixed -> Step.DONE; !crystalIn -> Step.CIRCLE; !covered -> Step.CRYSTAL; else -> Step.COVER })
        private set
    /** How far this step is, 0..1 (the card's little bar). */
    var frac by mutableFloatStateOf(0f)
        private set
    /** When a crystal was tapped too early (the card says which one to look for). */
    var wrongAt by mutableFloatStateOf(-99f)
        private set
    /** The last touch that did something, and when the crystal came out or the circle was fixed. */
    var lastT = 0f
        private set
    var popT = -1f
        private set
    var litT = -1f

    // ---- Buried: the heap, then the screw.
    class Lump(val x: Float, val y: Float, val r: Float, val seed: Int) { var hp = 1f; var gone = -1f; var vx = 0f; var vy = 0f }
    val lumps: List<Lump> = if (c.job != SmallJob.BURIED) emptyList() else Random(c.id.hashCode()).let { rnd ->
        val out = ArrayList<Lump>()
        // From the back to the front, so the front ones are drawn last; the top of the heap is in the middle rows.
        for ((y, half, n) in listOf(Triple(-52f, 24f, 2), Triple(-32f, 56f, 4), Triple(-12f, 84f, 5), Triple(10f, 88f, 5)))
            repeat(n) { i ->
                val u = if (n == 1) 0f else -1f + 2f * i / (n - 1)
                out += Lump(u * half + rnd.nextFloat() * 10f - 5f, y + rnd.nextFloat() * 8f - 4f, 27f + rnd.nextFloat() * 8f, rnd.nextInt(1000))
            }
        out
    }
    /** The finger's turns around the crystal, in radians; the furthest it got counts, whichever way round. */
    var turn = 0f
        private set
    private var turned = 0f

    // ---- Overgrown: six crystals in a mixed order, then the big one.
    class Shard(val rank: Int, val x: Float, val y: Float) { var gone = -1f; var back = -9f; var shake = -9f; val size = 9f + rank * 4.2f }
    val shards: List<Shard> = if (c.job != SmallJob.OVERGROWN) emptyList() else {
        val order = (0 until SHARDS).shuffled(Random(c.id.hashCode()))
        order.mapIndexed { i, rank -> val a = (i + 0.5f) * 2f * PI.toFloat() / SHARDS; Shard(rank, cos(a) * c.rx * 0.98f, sin(a) * c.ry * 1.05f) }.sortedBy { it.y }
    }
    /** How far the big crystal is out of the ground (0..1), and where the finger holds it now. */
    var pulled = 0f
        private set
    var tug = Offset.Zero
        private set
    private var grab: Offset? = null
    private var held = 0f

    /** Bits thrown up by the finger: x, y, vx, vy, size, tint, start. */
    val bits = ArrayList<FloatArray>()
    private var last: Offset? = null

    init { if (step != Step.COVER) { lumps.forEach { it.gone = -99f }; shards.forEach { it.gone = -99f } } }

    /** The big crystal's middle, from the circle's middle. */
    val crystal: Offset get() = Offset(0f, -(if (c.job == SmallJob.BURIED) 26f else 38f))

    private fun local(p: Pt) = Offset(p.x - c.at.x, p.y - c.at.y)

    /** A touch that starts here means this circle (before the view has moved in on it). */
    fun near(p: Pt): Boolean = local(p).let { abs(it.x) < c.rx * 1.3f && it.y > -86f && it.y < c.ry * 1.9f }

    fun down(p: Pt, t: Float, ev: (Ev, Float) -> Unit) {
        val o = local(p)
        last = o
        when {
            step == Step.COVER && c.job == SmallJob.OVERGROWN -> tapShard(o, t, ev)
            step == Step.CRYSTAL && c.job == SmallJob.OVERGROWN -> if ((o - crystal).getDistance() < 85f) { grab = o; held = pulled; lastT = t }
            step == Step.CIRCLE && popT < t - 0.9f -> if (abs(o.x) < c.rx * 1.35f && abs(o.y) < c.ry * 2.6f) { lastT = t; ev(Ev.FIX, 0f) }
        }
    }

    fun move(p: Pt, t: Float, ev: (Ev, Float) -> Unit) {
        val o = local(p); val a = last ?: o
        last = o
        val d = o - a; val len = d.getDistance()
        if (len < 0.01f) return
        when {
            step == Step.COVER && c.job == SmallJob.BURIED -> rub(a, o, d / len, len, t, ev)
            step == Step.CRYSTAL && c.job == SmallJob.BURIED -> screw(a - crystal, o - crystal, t, ev)
            step == Step.CRYSTAL && c.job == SmallJob.OVERGROWN -> pull(o, t, ev)
        }
    }

    fun up() { last = null; grab = null; tug = Offset.Zero }

    private fun rub(a: Offset, b: Offset, dir: Offset, len: Float, t: Float, ev: (Ev, Float) -> Unit) {
        var hit = false
        for (l in lumps) {
            if (l.gone >= 0f) continue
            // The lump's distance to the stroke.
            val c0 = Offset(l.x, l.y); val k = ((c0 - a).let { it.x * dir.x + it.y * dir.y }).coerceIn(0f, len)
            if ((a + dir * k - c0).getDistance() > l.r + 22f) continue
            hit = true
            l.hp -= len / 150f
            if (l.hp <= 0f) throwOff(l, dir, t, ev)
        }
        if (hit) {
            lastT = t
            if (bits.size < 70) repeat(if (len > 12f) 2 else 1) {
                bits += floatArrayOf(b.x, b.y, dir.x * (60f + Random.nextFloat() * 120f), -40f - Random.nextFloat() * 120f, 2.5f + Random.nextFloat() * 3.5f, Random.nextFloat(), t)
            }
        }
        val left = lumps.count { it.gone < 0f }
        frac = 1f - left / lumps.size.toFloat()
        // The last two slide off by themselves: nobody hunts for a leftover.
        if (left <= 2) {
            lumps.filter { it.gone < 0f }.forEach { throwOff(it, dir, t, null) }
            step = Step.CRYSTAL; frac = 0f
            ev(Ev.CLEARED, 0f)
        }
    }

    private fun throwOff(l: Lump, dir: Offset, t: Float, ev: ((Ev, Float) -> Unit)?) {
        l.gone = t; l.vx = dir.x * 230f + (Random.nextFloat() - 0.5f) * 90f; l.vy = -110f - Random.nextFloat() * 90f
        ev?.invoke(Ev.LUMP, 1f - lumps.count { it.gone < 0f } / lumps.size.toFloat())
    }

    private fun screw(a: Offset, b: Offset, t: Float, ev: (Ev, Float) -> Unit) {
        if (a.getDistance() < 9f || b.getDistance() < 9f) return   // too close to the middle to tell which way it turns
        var d = atan2(b.y, b.x) - atan2(a.y, a.x)
        if (d > PI) d -= 2f * PI.toFloat() else if (d < -PI) d += 2f * PI.toFloat()
        if (abs(d) > 1.6f) return   // a jump across the middle is no turn
        turn += d; lastT = t
        val before = (turned / PI.toFloat()).toInt()
        turned = max(turned, abs(turn))
        val half = (turned / PI.toFloat()).toInt()
        frac = (turned / (TURNS * 2f * PI.toFloat())).coerceAtMost(1f)
        if (frac >= 1f) pop(t, ev) else if (half > before) ev(Ev.TURN, frac)
    }

    private fun tapShard(o: Offset, t: Float, ev: (Ev, Float) -> Unit) {
        val s = shards.filter { it.gone < 0f }.minByOrNull { (Offset(it.x, it.y - it.size) - o).getDistance() } ?: return
        if ((Offset(s.x, s.y - s.size) - o).getDistance() > max(30f, s.size * 1.4f)) return
        lastT = t
        if (shards.any { it.gone < 0f && it.rank < s.rank }) {
            // Too big: it rattles, and the last one that broke grows back.
            s.shake = t; wrongAt = t
            shards.filter { it.gone >= 0f }.maxByOrNull { it.gone }?.let { it.gone = -1f; it.back = t }
            frac = shards.count { it.gone >= 0f } / shards.size.toFloat()
            ev(Ev.WRONG, 0f)
            return
        }
        s.gone = t; wrongAt = -99f
        repeat(9) { bits += floatArrayOf(s.x, s.y - s.size, (Random.nextFloat() - 0.5f) * 240f, -60f - Random.nextFloat() * 150f, 2f + Random.nextFloat() * s.size * 0.16f, -1f, t) }
        frac = shards.count { it.gone >= 0f } / shards.size.toFloat()
        ev(Ev.BREAK, frac)
        if (shards.all { it.gone >= 0f }) { step = Step.CRYSTAL; frac = 0f; ev(Ev.CLEARED, 0f) }
    }

    private fun pull(o: Offset, t: Float, ev: (Ev, Float) -> Unit) {
        val g = grab ?: return
        val up = (g.y - o.y).coerceAtLeast(0f)
        lastT = t
        val before = (pulled * ROOTS).toInt()
        pulled = max(pulled, (held + up / PULL_PX).coerceAtMost(1f))
        // It follows the finger a little and strains sideways.
        tug = Offset((o.x - g.x).coerceIn(-60f, 60f) * 0.18f, -min(up, 90f) * 0.16f)
        frac = pulled
        if (pulled >= 1f) pop(t, ev) else if ((pulled * ROOTS).toInt() > before) ev(Ev.SNAP, pulled)
    }

    private fun pop(t: Float, ev: (Ev, Float) -> Unit) {
        popT = t; step = Step.CIRCLE; frac = 0f; grab = null
        ev(Ev.POP, 0f)
    }

    fun fixed(t: Float) { step = Step.DONE; litT = t }

    companion object {
        const val SHARDS = 6
        const val TURNS = 3
        /** The big crystal's roots: one snaps at each third of the way. */
        const val ROOTS = 3
        /** The way the finger drags the crystal up, in painting pixels, in one pull or several. */
        const val PULL_PX = 170f
    }
}

// ------------------------------------------------------------------------------------------------ drawing

private val RingGold = Color(0xFFFFD98A)
private val RingTeal = Color(0xFF39D6C0)

/** [k] of the way from [a] to [b] at time [t] since [t0] over [dur] seconds, eased out. */
private fun ease(t: Float, t0: Float, dur: Float): Float = ((t - t0) / dur).coerceIn(0f, 1f).let { 1f - (1f - it) * (1f - it) }

/**
 * One small circle: its rings on the ground, what still covers it, its crystals, and the pointer that shows the gesture.
 * [dark]: 0..1, how dark the scene is. [inviting]: it waits for the player, who stands somewhere else. [active]: the view
 * is on it.
 */
fun DrawScope.drawSmallCircle(layout: SceneLayout, w: SmallWork, t: Float, dark: Float, inviting: Boolean, active: Boolean) {
    val c = w.c; val u = layout.scale
    val at = layout.pt(c.at)
    fun p(x: Float, y: Float) = Offset(at.x + x * u, at.y + y * u)
    val shade = { col: Color -> lerp(col, Color(0xFF1A1830), 0.55f * dark) }

    // 1. The rings. Broken: faint pieces that flicker. Clean: they glow and wait. Fixed: whole, and they stay lit.
    val done = w.step == SmallWork.Step.DONE
    val waits = w.step == SmallWork.Step.CIRCLE
    val lit = if (done) (if (w.litT >= 0f) ease(t, w.litT, 0.8f) else 1f) else 0f
    val pulse = 0.5f + 0.5f * sin(t * 3f)
    val flicker = if (sin(t * 7.3f) + sin(t * 11.9f + c.at.x) > 1.25f) 0.75f else 0.32f
    withTransform({ scale(1f, c.ry / c.rx, pivot = at) }) {
        val r = c.rx * u
        if (waits || lit > 0f) {
            val col = lerp(RingTeal, RingGold, lit)
            val a = if (waits) 0.35f + 0.3f * pulse else 0.22f + 0.06f * sin(t * 1.3f)
            drawCircle(Brush.radialGradient(listOf(col.copy(alpha = a), Color.Transparent), at, r * 1.25f), r * 1.25f, at)
        }
        val col = lerp(if (waits) RingTeal else Color(0xFFFFECC8), RingGold, lit)
        for ((k, rr) in floatArrayOf(1f, 0.84f, 0.42f).withIndex()) {
            val stroke = Stroke((if (k == 0) 4.5f else 3f) * u, cap = StrokeCap.Round)
            val rad = r * rr
            if (lit > 0f) drawCircle(col.copy(alpha = 0.85f * lit), rad, at, style = stroke)
            if (lit < 1f) for (q in 0 until 7) drawArc(col.copy(alpha = (if (waits) 0.55f + 0.35f * pulse else flicker) * (1f - lit)),
                q * 51.4f + k * 23f + (if (waits) 0f else 4f * sin(t * 1.7f + q)), 30f, false, at - Offset(rad, rad), Size(rad * 2f, rad * 2f), style = stroke)
        }
        // Eight round runes between the two outer rings.
        for (q in 0 until 8) {
            val a = q * PI.toFloat() / 4f + 0.39f + (if (done) t * 0.05f else 0f)
            drawCircle(col.copy(alpha = if (done) 0.9f else if (waits) 0.7f else flicker), 5f * u, at + Offset(cos(a), sin(a)) * (r * 0.92f))
        }
        if (w.litT >= 0f && t - w.litT < 1.4f) {
            val k = ease(t, w.litT, 1.4f)
            drawCircle(RingGold.copy(alpha = 0.7f * (1f - k)), r * (1f + 1.6f * k), at, style = Stroke(10f * u * (1f - k) + 1f))
        }
    }
    if (done) {
        // A soft column of light when it comes back, and slow round lights after that.
        if (w.litT >= 0f && t - w.litT < 1.6f) {
            val k = (t - w.litT) / 1.6f
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.7f * (1f - k)), RingGold.copy(alpha = 0.35f * (1f - k)), Color.Transparent), at, c.rx * u * (0.6f + 1.4f * k)), c.rx * u * (0.6f + 1.4f * k), at)
        }
        for (q in 0 until 6) {
            val f = (t * 0.22f + q / 6f) % 1f
            drawCircle(RingGold.copy(alpha = 0.55f * sin(f * PI.toFloat())), 3.2f * u, p(cos(q * 1.9f) * c.rx * 0.75f, sin(q * 1.9f) * c.ry * 0.75f - 70f * f))
        }
        return
    }

    // 2. What is in the way.
    val cr = w.crystal
    val s = (if (c.job == SmallJob.BURIED) 26f else 38f) * u
    if (c.job == SmallJob.OVERGROWN) w.shards.filter { it.y < 0f }.forEach { drawShard(it, ::p, u, t, shade) }
    if (w.step == SmallWork.Step.COVER || w.step == SmallWork.Step.CRYSTAL || (w.popT >= 0f && t - w.popT < 1f)) {
        val pop = if (w.popT >= 0f) ((t - w.popT) / 1f).coerceIn(0f, 1f) else 0f
        val out = if (c.job == SmallJob.BURIED && w.step == SmallWork.Step.CRYSTAL) w.frac else w.pulled
        val base = p(cr.x + w.tug.x, cr.y + w.tug.y - 30f * (if (w.popT >= 0f) 1f else out) - 120f * pop * pop)
        // Each half turn and each root that gives makes it jump a little.
        val rattle = if (w.step == SmallWork.Step.CRYSTAL && t - w.lastT < 0.15f) sin(t * 80f) * 1.6f * u else 0f
        if (c.job == SmallJob.OVERGROWN && w.popT < 0f) for (q in 0 until SmallWork.ROOTS) {
            // Its roots: a snapped one hangs loose.
            val snapped = w.pulled * SmallWork.ROOTS >= q + 1
            val x = (q - 1) * 24f
            val path = Path().apply {
                val from = Offset(base.x + (q - 1) * 9f * u, base.y + s * 0.8f)
                moveTo(from.x, from.y)
                if (snapped) quadraticBezierTo(from.x + (q - 1) * 5f * u, from.y + 10f * u, from.x + (q - 0.5f) * 5f * u, from.y + 16f * u)
                else { val e = p(x * 1.6f, 8f); quadraticBezierTo(from.x + (e.x - from.x) * 0.2f, e.y, e.x, e.y) }
            }
            drawPath(path, shade(Color(0xFF7A0F22)), style = Stroke(6f * u, cap = StrokeCap.Round))
            drawPath(path, shade(Color(0xFFD8405A)), style = Stroke(2.4f * u, cap = StrokeCap.Round))
        }
        val spin = if (c.job == SmallJob.BURIED) cos(w.turn) else 1f
        with(Clean) { drawGem(Offset(base.x + rattle, base.y), s, pop, t, squeeze = 0.55f + 0.45f * abs(spin), glow = if (w.step == SmallWork.Step.CRYSTAL) 1f else 0.4f) }
    }
    if (c.job == SmallJob.OVERGROWN) w.shards.filter { it.y >= 0f }.forEach { drawShard(it, ::p, u, t, shade) }
    w.lumps.forEach { l ->
        if (l.gone < 0f && l.gone > -50f) {
            val wob = if (active && t - w.lastT < 0.2f) sin(t * 60f + l.seed) * (1f - l.hp) * 2.5f else 0f
            drawLump(p(l.x + wob, l.y), l.r * u * (0.82f + 0.18f * l.hp), w.cover, l.seed, 1f, 0f, shade)
        } else if (l.gone >= 0f && t - l.gone < 0.75f) {
            val d = t - l.gone
            drawLump(p(l.x + l.vx * d, l.y + l.vy * d + 260f * d * d), l.r * u * 0.8f, w.cover, l.seed, 1f - d / 0.75f, d * 260f, shade)
        }
    }
    val tint = coverTint(w.cover)
    w.bits.removeAll { t - it[6] > 0.8f || t < it[6] }
    w.bits.forEach { b ->
        val d = t - b[6]
        val col = if (b[5] < 0f) Color(0xFFFF7A8A) else shade(if (b[5] < 0.5f) tint.first else tint.second)
        drawCircle(col.copy(alpha = 1f - d / 0.8f), b[4] * u, p(b[0] + b[2] * d, b[1] + b[3] * d + 230f * d * d))
    }

    // 3. Where to press: a ring around it from afar, the gesture itself once the view is on it.
    if (inviting) {
        val k = 1.2f + 0.08f * pulse
        withTransform({ scale(1f, 0.34f, pivot = at) }) { drawCircle(Turquoise.copy(alpha = 0.45f + 0.45f * pulse), c.rx * k * u, at, style = Stroke(7f * u)) }
        val bob = p(0f, -104f - 9f * abs(sin(t * 3f)))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF2CC), Color(0xFFFFD45A).copy(alpha = 0.7f), Color.Transparent), bob, 20f * u), 20f * u, bob)
    }
    if (active && t - w.lastT > (if (w.step == SmallWork.Step.COVER && c.job == SmallJob.OVERGROWN) 7f else 1.6f)) drawHand(w, ::p, u, t)
}

/** The moving pointer: a soft round light that makes the gesture, with a trail. */
private fun DrawScope.drawHand(w: SmallWork, p: (Float, Float) -> Offset, u: Float, t: Float) {
    val cr = w.crystal
    val path: (Float) -> Offset = when {
        w.step == SmallWork.Step.COVER && w.c.job == SmallJob.BURIED -> { k -> p(sin(k * 4f * PI.toFloat()) * 90f, -46f + 58f * k) }
        // Stuck on the order: it shows the smallest one left.
        w.step == SmallWork.Step.COVER -> { _ -> (w.shards.filter { it.gone < 0f }.minByOrNull { it.rank })?.let { p(it.x, it.y - it.size) } ?: p(0f, 0f) }
        w.step == SmallWork.Step.CRYSTAL && w.c.job == SmallJob.BURIED -> { k -> val a = k * 2f * PI.toFloat(); p(cr.x + cos(a) * 62f, cr.y + sin(a) * 50f) }
        w.step == SmallWork.Step.CRYSTAL -> { k -> p(cr.x, cr.y - 130f * (k * 1.25f).coerceAtMost(1f)) }
        else -> { _ -> p(0f, 0f) }
    }
    val k = (t % 1.8f) / 1.8f
    for (q in 1..10) drawCircle(Color(0xFFFFD45A).copy(alpha = 0.35f * (1f - q / 10f)), 8f * u, path((k - q * 0.018f).coerceAtLeast(0f)))
    val r = 17f * u * (1f + 0.1f * sin(t * 9f))
    drawCircle(Color(0xFFFFD45A), r, path(k), style = Stroke(3f * u))
    drawCircle(Color(0xFFFFF2CC).copy(alpha = 0.7f), r * 0.6f, path(k))
}

private fun DrawScope.drawShard(s: SmallWork.Shard, p: (Float, Float) -> Offset, u: Float, t: Float, shade: (Color) -> Color) {
    if (s.gone >= 0f || s.gone < -50f) return
    val grow = if (t - s.back < 0.5f) ease(t, s.back, 0.5f) else 1f
    val dx = if (t - s.shake in 0f..0.4f) sin((t - s.shake) * 60f) * 3.5f else 0f
    val h = s.size * grow
    val o = p(s.x + dx, s.y - h)
    drawOval(Color.Black.copy(alpha = 0.25f), p(s.x - h * 0.7f, s.y - h * 0.12f), Size(h * 1.4f * u, h * 0.3f * u))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF4B5C).copy(alpha = 0.3f + 0.12f * sin(t * 2f + s.rank)), Color.Transparent), o, h * 2f * u), h * 2f * u, o)
    val tilt = (s.x / 100f) * 14f
    rotate(tilt, p(s.x, s.y)) {
        val gem = Path().apply {
            moveTo(o.x, o.y - h * u); lineTo(o.x + h * 0.5f * u, o.y - h * 0.35f * u); lineTo(o.x + h * 0.4f * u, o.y + h * u)
            lineTo(o.x - h * 0.4f * u, o.y + h * u); lineTo(o.x - h * 0.5f * u, o.y - h * 0.35f * u); close()
        }
        drawPath(gem, Brush.linearGradient(listOf(shade(Color(0xFFFF9A9A)), shade(Color(0xFFD11F3A)), shade(Color(0xFF6E0A1E))), o - Offset(h * u, h * u), o + Offset(h * u, h * u)))
        drawPath(gem, Color(0xFFFFD0D0).copy(alpha = 0.65f), style = Stroke(1.6f * u))
        drawLine(Color.White.copy(alpha = 0.5f), o + Offset(-0.18f * h, -0.55f * h) * u, o + Offset(-0.1f * h, 0.5f * h) * u, 0.09f * h * u, StrokeCap.Round)
    }
}

/** A cover's two colours (bits, lumps). */
private fun coverTint(cover: Cover): Pair<Color, Color> = when (cover) {
    Cover.VINES -> Color(0xFF4C8236) to Color(0xFF2F5E25)
    Cover.BLOSSOM -> Color(0xFFF6B3CF) to Color(0xFFE48DB4)
    Cover.SAND -> Color(0xFFE9D3A0) to Color(0xFFC9A96B)
    Cover.SNOW -> Color(0xFFFFFFFF) to Color(0xFFCBDAF0)
    Cover.ASH -> Color(0xFF8A847C) to Color(0xFF5C5650)
}

/** One lump of the heap: a tuft of vines, a pile of petals, sand or snow. */
private fun DrawScope.drawLump(o: Offset, r: Float, cover: Cover, seed: Int, alpha: Float, spin: Float, shade: (Color) -> Color) {
    val (light, deep) = coverTint(cover).let { shade(it.first) to shade(it.second) }
    rotate(spin, o) {
        when (cover) {
            Cover.VINES, Cover.BLOSSOM -> {
                drawOval(lerp(deep, Color.Black, 0.25f).copy(alpha = alpha), o - Offset(r, r * 0.62f), Size(r * 2f, r * 1.3f))
                for (q in 0 until 11) {
                    val a = q * 0.571f * 2f + seed; val d = r * (0.25f + 0.6f * ((seed + q * 37) % 100) / 100f)
                    val at = o + Offset(cos(a) * d, sin(a) * d * 0.62f)
                    val col = lerp(deep, light, ((seed + q * 53) % 100) / 100f)
                    if (cover == Cover.VINES) rotate(a * 57.3f + 20f * sin(q * 2.1f), at) { drawOval(col.copy(alpha = alpha), at - Offset(r * 0.36f, r * 0.15f), Size(r * 0.72f, r * 0.3f)) }
                    else drawCircle(col.copy(alpha = alpha), r * (0.2f + 0.1f * (q % 3)), at)
                }
            }
            else -> {
                drawOval(lerp(deep, Color(0xFF50607A), if (cover == Cover.SNOW) 0.35f else 0.2f).copy(alpha = alpha), o - Offset(r * 1.02f, r * 0.58f), Size(r * 2.04f, r * 1.36f))
                drawOval(Brush.verticalGradient(listOf(light.copy(alpha = alpha), deep.copy(alpha = alpha)), o.y - r * 0.72f, o.y + r * 0.66f), o - Offset(r, r * 0.72f), Size(r * 2f, r * 1.34f))
                for (q in 0 until 5) {
                    val a = q * 1.26f + seed
                    drawCircle(lerp(deep, light, if (q % 2 == 0) 1f else 0.2f).copy(alpha = 0.7f * alpha), r * 0.07f, o + Offset(cos(a) * r * 0.6f, sin(a) * r * 0.36f - r * 0.05f))
                }
            }
        }
    }
}

// ------------------------------------------------------------------------------------------------ the card

/** The words beside a small circle: what is in the way, then what the finger has to do, and how far it is. [wrong]: a
 *  crystal was just tapped too early. */
@Composable
fun SmallCard(w: SmallWork, wrong: Boolean, modifier: Modifier = Modifier) {
    val shown by animateFloatAsState(w.frac, label = "small")
    val word = SmallCircles.word(w.cover)
    val buried = w.c.job == SmallJob.BURIED
    val them = if (w.cover == Cover.VINES || w.cover == Cover.BLOSSOM) "them" else "it"
    val (say, act) = when (w.step) {
        SmallWork.Step.COVER -> if (buried) "There's a **magic circle** under the **$word**!" to "→ **Rub** $them away."
            else if (wrong) "That one was too big!" to "→ Look for the **smallest** one."
            else "**Red crystals** are growing all over this circle!" to "→ Tap them from the **smallest** to the **biggest**."
        SmallWork.Step.CRYSTAL -> if (buried) "This **red crystal** is stuck in the stone." to "→ **Draw circles** around it to unscrew it."
            else "Only the **big one** is left!" to "→ **Drag** it up and out."
        SmallWork.Step.CIRCLE -> "It's clean! Now let's fix it." to "→ Tap the **magic circle**."
        SmallWork.Step.DONE -> "It **works** again!" to ""
    }
    Column(modifier.background(KitInk, RoundedCornerShape(14.dp)).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 6.dp)) {
        Text(rich(say, Kit.Cream), fontSize = 15.sp)
        if (act.isNotEmpty()) Text(rich(act, Kit.Cream), fontSize = 15.sp)
        if (w.step == SmallWork.Step.COVER || w.step == SmallWork.Step.CRYSTAL) Canvas(Modifier.padding(top = 4.dp).width(220.dp).height(7.dp)) {
            val r = CornerRadius(size.height / 2f)
            drawRoundRect(Color(0xFF140A1E), Offset.Zero, size, r)
            if (shown > 0.01f) drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF9FF5E6), Color(0xFF39D6C0), Color(0xFF1C8C86))), Offset.Zero,
                Size((size.width * shown).coerceAtLeast(size.height), size.height), r)
        }
    }
}
