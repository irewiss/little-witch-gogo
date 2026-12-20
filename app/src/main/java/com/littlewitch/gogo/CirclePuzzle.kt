package com.littlewitch.gogo

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * The Atelier's magic circle at the end of the prologue, as a star constellation (Raphael, 2026-12-20; bare-bones
 * version, a full pass is planned). Stars have real 3D positions seen through a perspective camera that sways and
 * drifts, so the rune's lines tilt and shorten with depth.
 * Two layers: a background of small dim blue stars that stream past with trails (they alone sell the camera motion),
 * and the puzzle stars: big, warm, haloed, steady, never trailing. The player drags from star to star to trace the
 * rune (faint guide lines show it). The finger snaps to a valid star nearby; each link gives a spark, a chime and a
 * tick. After 20 s idle the next missing line pulses. When the rune is complete the camera pulls back fast (long
 * streaks), the rune flashes gold, the circle wakes.
 */
private class V3(val x: Float, val y: Float, val z: Float)

// The rune: a six-point star around a centre star, with depth so it tilts with the camera. Units: world, ~1 = half screen.
private val RUNE = listOf(
    V3(0f, -0.62f, 0.55f), V3(0.56f, -0.26f, -0.75f), V3(0.42f, 0.50f, 0.85f),
    V3(-0.42f, 0.50f, -0.60f), V3(-0.56f, -0.26f, -0.15f), V3(0f, 0.02f, 0.30f),
)
private val EDGES = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 0, 0 to 5, 2 to 5, 3 to 5)

/** A Scene's rune as a constellation: its socket pattern from [Runes.pattern] (8 spots on a ring, 0 = top, clockwise),
 *  each used spot becomes a star with a depth seeded by the place id, so every place tilts differently. */
private fun runeFor(placeId: String): Pair<List<V3>, List<Pair<Int, Int>>> {
    val path = Runes.pattern(placeId)
    val used = path.distinct()
    val r = Random(placeId.hashCode())
    val stars = used.mapIndexed { j, k ->
        val th = (k * 45f - 90f) * Math.PI.toFloat() / 180f
        V3(cos(th) * 0.62f, sin(th) * 0.62f, (if (j % 2 == 0) 1f else -1f) * (0.35f + 0.5f * r.nextFloat()))
    }
    val edges = path.zipWithNext().map { (a, b) -> used.indexOf(a) to used.indexOf(b) }.distinct()
    return stars to edges
}

/**
 * Signal puzzles (Raphael, 2026-12-20, cheap first pass; inspired by how Transmission plays): star 0 is the source.
 * A lit star can send as many links as its pips (cap); a link lights the star it reaches. Light every star.
 * The first four circles the player meets use these; later circles keep the trace-the-rune puzzle.
 * Every level is solvable (solution in the comment).
 */
private class SignalLevel(val stars: List<V3>, val cap: IntArray)
private val SIGNAL = listOf(
    // 1 (prologue dream, Observatory): teaches linking. 0->1.
    SignalLevel(listOf(V3(-0.45f, 0.05f, 0.6f), V3(0.45f, -0.05f, -0.6f)), intArrayOf(1, 0)),
    // 2 (prologue end, Atelier circle): first branch. 0->1, 0->2.
    SignalLevel(listOf(V3(-0.5f, 0f, 0.5f), V3(0.45f, -0.4f, -0.7f), V3(0.4f, 0.45f, 0.3f)), intArrayOf(2, 0, 0)),
    // 3 (Atelier): the limit matters: the source has one link, only star 1 can branch. 0->1, 1->2, 1->3.
    SignalLevel(listOf(V3(-0.6f, 0.1f, -0.4f), V3(0f, -0.35f, 0.7f), V3(0.55f, -0.45f, -0.6f), V3(0.5f, 0.45f, 0.5f)), intArrayOf(1, 2, 0, 0)),
    // 4 (Glowing Cave): both. Caps 2,0,1,2,0,0 = exactly 5 links for 5 stars. 0->2, 0->3, 2->1, 3->4, 3->5.
    SignalLevel(listOf(V3(0f, 0.05f, 0.4f), V3(-0.6f, -0.45f, -0.5f), V3(-0.55f, 0.35f, 0.7f),
        V3(0.5f, -0.3f, -0.7f), V3(0.6f, 0.45f, 0.5f), V3(0.1f, -0.6f, 0.6f)), intArrayOf(2, 0, 1, 2, 0, 0)),
)

/** The prologue's final circle. */
@Composable
fun CirclePuzzle(onSolved: () -> Unit) = StarPuzzle(SIGNAL[1].stars, emptyList(), null, onSolved, SIGNAL[1].cap)

/** A place's magic circle. [onClose] leaves without solving. [signal] picks a signal level (0-based), else by place. */
@Composable
fun CirclePuzzle(placeId: String, onClose: () -> Unit, signal: Int? = null, onSolved: () -> Unit) {
    val lv = signal ?: when (placeId) { "atelier" -> 2; "cave" -> 3; else -> null }
    if (lv != null) { StarPuzzle(SIGNAL[lv].stars, emptyList(), onClose, onSolved, SIGNAL[lv].cap); return }
    val (stars, edges) = remember(placeId) { runeFor(placeId) }
    StarPuzzle(stars, edges, onClose, onSolved)
}

@Composable
private fun StarPuzzle(RUNE: List<V3>, EDGES: List<Pair<Int, Int>>, onClose: (() -> Unit)?, onSolved: () -> Unit, cap: IntArray? = null) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val done = remember { mutableStateOf(setOf<Int>()) }   // indexes into EDGES
    val links = remember { mutableStateOf(listOf<Pair<Int, Int>>()) }   // signal mode: from -> to
    fun lit(i: Int) = i == 0 || links.value.any { it.second == i }
    fun used(i: Int) = links.value.count { it.first == i }
    var cur by remember { mutableIntStateOf(-1) }           // star the finger is drawing from
    var finger by remember { mutableStateOf<Offset?>(null) }
    var solved by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(0L) }
    var lastAct by remember { mutableLongStateOf(0L) }
    val appear = remember { Animatable(0f) }
    val pullBack = remember { Animatable(0f) }
    val flash = remember { Animatable(0f) }
    val sparks = remember { mutableStateOf(listOf<Pair<Int, Long>>()) } // star, time
    val proj = remember { Array(RUNE.size) { Offset.Zero } }
    val depth = remember { FloatArray(RUNE.size) { 1f } }   // perspective scale per star: >1 near the camera, <1 far
    val bg = remember {
        val r = Random(7)
        List(320) { floatArrayOf((r.nextFloat() * 2 - 1) * 3f, (r.nextFloat() * 2 - 1) * 2f, 0.3f + r.nextFloat() * 6f, r.nextFloat()) }
    }
    var camZ by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameMillis {
            if (last == 0L) { last = it; lastAct = it }
            val dt = (it - last) / 1000f; last = it; now = it
            camZ += dt * (0.35f - 9f * pullBack.value)   // slow dolly forward; fast pull back on the payoff
        }
    }

    if (onClose != null) BackHandler { if (!solved) onClose() }

    fun edgeIndex(a: Int, b: Int) = EDGES.indexOfFirst { (p, q) -> (p == a && q == b) || (p == b && q == a) }

    fun payoff() {
            solved = true; cur = -1; finger = null
            scope.launch {
                delay(250)
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                Sfx.play(R.raw.sfx_wake, 0.75f)
                launch { flash.snapTo(1f); flash.animateTo(0f, tween(1600)) }
                pullBack.animateTo(1f, tween(500)); pullBack.animateTo(0f, tween(1400))
                delay(500)
                onSolved()
            }
    }

    fun link(a: Int, b: Int) {
        if (cap != null) {
            if (!lit(a) || lit(b) || used(a) >= cap[a]) return
            links.value = links.value + (a to b)
        } else {
            val e = edgeIndex(a, b)
            if (e < 0 || e in done.value) return
            done.value = done.value + e
        }
        sparks.value = sparks.value + (b to now)
        Sfx.play(R.raw.sfx_make, 0.4f)
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        val complete = if (cap != null) RUNE.indices.all { lit(it) } else done.value.size == EDGES.size
        if (complete && !solved) {
            solved = true; cur = -1; finger = null
            payoff()
        }
    }

    fun nearest(p: Offset, radius: Float): Int {
        var best = -1; var bd = radius
        proj.forEachIndexed { i, s -> val d = hypot(p.x - s.x, p.y - s.y); if (d < bd) { bd = d; best = i } }
        return best
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF040814).copy(alpha = 0.92f * appear.value)).pointerInput(Unit) {
        val snap = 44.dp.toPx()
        detectDragGestures(
            onDragStart = { p -> if (!solved) { cur = nearest(p, snap); finger = p; lastAct = now } },
            onDragEnd = { cur = -1; finger = null },
            onDragCancel = { cur = -1; finger = null },
        ) { ch, _ ->
            val p = ch.position; finger = p; lastAct = now
            if (solved) return@detectDragGestures
            if (cur < 0) { cur = nearest(p, snap); return@detectDragGestures }
            val n = nearest(p, snap)
            if (n >= 0 && n != cur) {
                link(cur, n)
                cur = n   // any star the finger reaches becomes the new start, so a player can hop along freely
            }
        }
    }) {
        Canvas(Modifier.fillMaxSize()) {
            val a = appear.value
            val c = Offset(size.width / 2f, size.height * 0.53f)
            val f = min(size.width, size.height) * 0.62f
            val t = now / 1000f
            // Nebula wash.
            drawCircle(Brush.radialGradient(listOf(Color(0xFF123A4A).copy(alpha = 0.55f * a), Color.Transparent), c + Offset(-size.width * 0.2f, 0f), size.width * 0.5f), size.width * 0.5f, c + Offset(-size.width * 0.2f, 0f))
            drawCircle(Brush.radialGradient(listOf(Color(0xFF2A1545).copy(alpha = 0.5f * a), Color.Transparent), c + Offset(size.width * 0.25f, -size.height * 0.2f), size.width * 0.45f), size.width * 0.45f, c + Offset(size.width * 0.25f, -size.height * 0.2f))

            // Background stars: wrap in depth around the camera; trail = where the star was a moment ago.
            val speed = 0.35f - 9f * pullBack.value
            val bgf = f * 0.9f
            bg.forEach { s ->
                val span = 6f
                val z = ((s[2] - camZ) % span + span) % span + 0.25f
                val z2 = z + speed * (0.12f + 0.18f * pullBack.value)
                val p = Offset(c.x + s[0] / z * bgf, c.y + s[1] / z * bgf)
                val q = Offset(c.x + s[0] / z2.coerceAtLeast(0.2f) * bgf, c.y + s[1] / z2.coerceAtLeast(0.2f) * bgf)
                val near = (1f - z / 6.3f).coerceIn(0f, 1f)
                val col = Color(0xFF9CC8FF).copy(alpha = a * (0.15f + 0.55f * near) * (0.7f + 0.3f * sin(t * 2f + s[3] * 9f)))
                drawLine(col, q, p, (0.6f + 1.4f * near).dp.toPx(), StrokeCap.Round)
            }

            // Puzzle camera: gentle sway (yaw/pitch) and breathing distance. Puzzle stars never trail.
            val yaw = 0.32f * sin(t * 0.35f); val pitch = 0.16f * sin(t * 0.27f + 1f)
            val dist = 2.2f + 0.12f * sin(t * 0.2f) + 1.4f * pullBack.value
            RUNE.forEachIndexed { i, v ->
                val x1 = v.x * cos(yaw) + v.z * sin(yaw); val z1 = -v.x * sin(yaw) + v.z * cos(yaw)
                val y2 = v.y * cos(pitch) - z1 * sin(pitch); val z2 = v.y * sin(pitch) + z1 * cos(pitch)
                val d = z2 + dist
                depth[i] = 2.2f / d
                // 1.55 (not 2.2) keeps near stars on screen now that depths are spread wide.
                proj[i] = Offset(c.x + x1 / d * f * 1.55f, c.y + y2 / d * f * 1.55f)
            }
            val gold = Color(0xFFFFE3A0); val turq = Color(0xFF7FF5E0)
            // A line whose width follows perspective: thick at its near end, thin at its far end.
            fun taper(p0: Offset, p1: Offset, s0: Float, s1: Float, w: Float, col: Color) {
                val n = 8
                for (k in 0 until n) {
                    val u0 = k / n.toFloat(); val u1 = (k + 1) / n.toFloat(); val um = (u0 + u1) / 2f
                    val sc = s0 + (s1 - s0) * um
                    drawLine(col, p0 + (p1 - p0) * u0, p0 + (p1 - p0) * u1, w * sc * sc, StrokeCap.Butt)
                }
            }
            val idle = !solved && now - lastAct > 20_000
            val nextHint = EDGES.indices.firstOrNull { it !in done.value }
            // Signal mode: links with the signal flowing along them, from source to the star it lit.
            links.value.forEach { (p, q) ->
                taper(proj[p], proj[q], depth[p], depth[q], 9.dp.toPx(), (if (flash.value > 0f) gold else turq).copy(alpha = 0.35f * a))
                taper(proj[p], proj[q], depth[p], depth[q], 3.dp.toPx(), Color.White.copy(alpha = a))
                for (j in 0 until 3) {
                    val u = ((t * 0.7f + j / 3f) % 1f)
                    val sc = depth[p] + (depth[q] - depth[p]) * u
                    drawCircle(gold.copy(alpha = a), 3.dp.toPx() * sc, proj[p] + (proj[q] - proj[p]) * u)
                }
            }
            EDGES.forEachIndexed { k, (p, q) ->
                val on = k in done.value
                if (on) {
                    val col = if (flash.value > 0f) gold else turq
                    taper(proj[p], proj[q], depth[p], depth[q], 9.dp.toPx(), col.copy(alpha = 0.35f * a))
                    taper(proj[p], proj[q], depth[p], depth[q], 3.dp.toPx(), Color.White.copy(alpha = a))
                } else {
                    val hint = idle && k == nextHint
                    val al = if (hint) 0.25f + 0.45f * (0.5f + 0.5f * sin(t * 5f)) else 0.13f
                    taper(proj[p], proj[q], depth[p], depth[q], (if (hint) 3f else 1.5f).dp.toPx(), turq.copy(alpha = al * a))
                }
            }
            // Rubber band from the active star to the finger.
            val fp = finger
            if (cur >= 0 && fp != null) drawLine(turq.copy(alpha = 0.7f * a), proj[cur], fp, 2.5.dp.toPx(), StrokeCap.Round)

            proj.forEachIndexed { i, p ->
                val pulse = 0.5f + 0.5f * sin(t * 2.2f + i)
                // Near stars clearly bigger, far ones small: this is what sells the depth.
                val r = 7.dp.toPx() * (1f + 0.08f * pulse) * Math.pow(depth[i].toDouble(), 1.6).toFloat()
                // Signal mode: the source is turquoise, unlit stars dim and cold until the signal reaches them.
                val on = cap == null || lit(i)
                val glowC = if (cap != null && i == 0) turq else if (on) gold else Color(0xFF6C7FA8)
                val core = if (on) Color.White else Color(0xFF8FA0C0)
                drawCircle(Brush.radialGradient(listOf(glowC.copy(alpha = (if (on) 0.55f else 0.25f) * a), Color.Transparent), p, r * 4f), r * 4f, p)
                drawCircle(Color.White.copy(alpha = 0.35f * a), r * 2.4f, p, style = Stroke(1.dp.toPx()))
                drawCircle(core.copy(alpha = (if (on) 1f else 0.6f) * a), r, p)
                // Pips under the star: links it can still send.
                if (cap != null) {
                    val left = cap[i] - used(i)
                    for (k in 0 until left) drawCircle(turq.copy(alpha = a), 3.dp.toPx(),
                        Offset(p.x + (k - (left - 1) / 2f) * 9.dp.toPx(), p.y + r * 2.4f + 8.dp.toPx()))
                }
                if (i == cur) drawCircle(turq.copy(alpha = 0.8f * a), r * 2.8f, p, style = Stroke(2.dp.toPx()))
            }
            // Link sparks: a ring that grows and fades on the star just reached.
            sparks.value.forEach { (i, t0) ->
                val k = ((now - t0) / 450f)
                if (k in 0f..1f) drawCircle(gold.copy(alpha = 1f - k), 7.dp.toPx() * (1f + 4f * k), proj[i], style = Stroke(3.dp.toPx() * (1f - k) + 0.5f))
            }
            if (flash.value > 0f) drawRect(gold.copy(alpha = 0.25f * flash.value))
        }
        val fresh = if (cap != null) links.value.isEmpty() else done.value.isEmpty()
        if (!solved) Text(if (cap != null) "Drag from a lit star to a dark star.\nEach dot = one link that star can send.\n→ Light every star!"
            else if (fresh) "→ Drag from star to star to trace the rune!" else "Follow the faint lines until the rune is whole.",
            Modifier.align(Alignment.TopCenter).padding(top = 18.dp, start = 24.dp, end = 24.dp)
                .background(Color(0xF52A1638), androidx.compose.foundation.shape.RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
            color = if (fresh) Color(0xFF7FF5E0) else Color(0xFFF3E6C8), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        if (cap != null && !solved && links.value.isNotEmpty()) Box(Modifier.align(Alignment.BottomEnd).padding(16.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .background(Color(0xF52A1638)).clickable { links.value = emptyList(); Sfx.play(R.raw.sfx_click, 0.5f) }.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("↺ Reset", color = Color(0xFFF3E6C8), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        if (onClose != null && !solved) Box(Modifier.align(Alignment.TopStart).padding(12.dp).size(48.dp).clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
            Text("✕", color = Color(0xFFF3E6C8), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
