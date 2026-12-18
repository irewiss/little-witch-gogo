package com.littlewitch.gogo

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Socket centres on the slab art (2118 x 708 px), clockwise from the top; see [Runes]. */
private val SOCKETS = listOf(
    Offset(1061f, 59f), Offset(1508f, 116f), Offset(1786f, 270f), Offset(1589f, 451f),
    Offset(1059f, 584f), Offset(529f, 451f), Offset(332f, 270f), Offset(610f, 116f),
)
private const val TRAIL_MS = 1100L  // Raphael 2026-12-18: linger twice as long
private val GOLD = Color(0xFFFFC857)
private val TRAIL = Color(0xFF7FF5E0)

private class TrailPt(val p: Offset, val t: Long, val w: Float)
private class Spark(val p: Offset, val v: Offset, val born: Long, val life: Long, val size: Float, val col: Color)

/**
 * The magic-circle mini-game (Raphael, 2026-12-15): starry sky, one stone slab with 8 sockets. The Scene's pattern lights
 * some sockets; the player draws a line through them in order. The finger leaves a smooth, pen-like luminous stroke that
 * thickens when slow and fades behind it; joined sockets stay lit as solid ley lines. Tapping the sockets in order works too.
 * When the line closes the slab fades from dormant to lit, bursts, and the screen fades back to the Scene ([onComplete]).
 */
@Composable
fun RuneGame(place: Place, onClose: () -> Unit, onComplete: () -> Unit) {
    val view = LocalView.current
    val density = LocalDensity.current
    val dormant = ImageBitmap.imageResource(R.drawable.rune_slab_dormant)
    val lit = ImageBitmap.imageResource(R.drawable.rune_slab_lit)
    val sky = ImageBitmap.imageResource(R.drawable.rune_sky)
    val path = remember(place.id) { Runes.pattern(place.id) }
    val active = remember(path) { path.toSet() }
    val trail = remember { ArrayList<TrailPt>() }
    val sparks = remember { ArrayList<Spark>() }
    val rnd = remember { Random(11) }
    var progress by remember { mutableIntStateOf(0) }  // path nodes joined so far
    var now by remember { mutableLongStateOf(0L) }
    var doneAt by remember { mutableLongStateOf(-1L) }
    var lastAction by remember { mutableLongStateOf(0L) }
    var finger by remember { mutableStateOf<Offset?>(null) }
    var wSmooth = remember { floatArrayOf(10f) }
    val reachPx = with(density) { 54.dp.toPx() }
    val total = path.size

    LaunchedEffect(Unit) {
        var t0 = -1L
        while (true) {
            androidx.compose.runtime.withFrameMillis {
                if (t0 < 0) t0 = it
                now = it - t0
                trail.removeAll { now - it.t > TRAIL_MS }
                sparks.removeAll { now - it.born > it.life }
            }
        }
    }
    LaunchedEffect(doneAt) { if (doneAt >= 0) { delay(2200); onComplete() } }
    BackHandler { onClose() }

    /** Where the art sits: scale and the screen position of each socket. */
    fun geometry(sz: Size, enter: Float = 1f): Pair<Float, List<Offset>> {
        val k = min(sz.width * 0.97f / dormant.width, sz.height * 0.9f / dormant.height) * enter
        val c = Offset(sz.width / 2f, sz.height / 2f)
        return k to SOCKETS.map { Offset(c.x + (it.x - dormant.width / 2f) * k, c.y + (it.y - dormant.height / 2f) * k) }
    }

    fun burst(c: Offset, n: Int, speed: Float, col: Color) {
        repeat(n) {
            val a = rnd.nextFloat() * 2f * PI.toFloat(); val s = speed * (0.3f + rnd.nextFloat())
            sparks.add(Spark(c, Offset(cos(a) * s, sin(a) * s * 0.6f), now, 700L + rnd.nextLong(700), 2f + rnd.nextFloat() * 4f, col))
        }
    }

    fun join(sockets: List<Offset>, i: Int) {
        progress = i + 1; lastAction = now
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        Sfx.play(R.raw.sfx_found, 0.5f)
        burst(sockets[path[i]], 14, 260f, TRAIL)
        if (i + 1 >= total) {
            doneAt = now
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            Sfx.play(R.raw.sfx_spell)
        }
    }

    fun segDist(a: Offset, b: Offset, p: Offset): Float {
        val dx = b.x - a.x; val dy = b.y - a.y
        val l2 = dx * dx + dy * dy
        val t = if (l2 < 1f) 0f else (((p.x - a.x) * dx + (p.y - a.y) * dy) / l2).coerceIn(0f, 1f)
        return hypot(p.x - (a.x + t * dx), p.y - (a.y + t * dy))
    }

    /** The finger went from [a] to [b]: a touch of the next socket joins it (a tap counts: a == b). */
    fun touch(sz: Size, a: Offset, b: Offset) {
        if (doneAt >= 0 || now < 450) return
        val (_, sock) = geometry(sz)
        var guard = 0
        while (progress < total && guard++ < 3) {
            val target = sock[path[progress]]
            if (segDist(a, b, target) < reachPx) join(sock, progress) else break
        }
    }

    // Fades in on entry and out after the burst, over the Scene.
    val layerAlpha = (now / 350f).coerceIn(0f, 1f) * (if (doneAt >= 0) 1f - ((now - doneAt - 1700) / 450f).coerceIn(0f, 1f) else 1f)
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = layerAlpha }.background(Color.Black)) {
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
            val sz = Size(size.width.toFloat(), size.height.toFloat())
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var prev = down.position
                finger = prev
                lastAction = now
                touch(sz, prev, prev)
                while (true) {
                    val ev = awaitPointerEvent()
                    val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                    if (!c.pressed) break
                    val p = c.position
                    val dt = max(1L, now - (trail.lastOrNull()?.t ?: (now - 16)))
                    val speed = hypot(p.x - prev.x, p.y - prev.y) / dt * 1000f   // px per second
                    // Slow = thick, fast = thin, smoothed like a pen.
                    val wt = 16f - 11f * (speed / 2400f).coerceIn(0f, 1f)
                    wSmooth[0] = wSmooth[0] * 0.8f + wt * 0.2f
                    trail.add(TrailPt(p, now, wSmooth[0] * (density.density / 2.6f)))
                    if (rnd.nextFloat() < 0.6f) sparks.add(Spark(p, Offset((rnd.nextFloat() - 0.5f) * 90f, (rnd.nextFloat() - 0.2f) * 70f), now, 500L + rnd.nextLong(500), 1.5f + rnd.nextFloat() * 2.5f, if (rnd.nextBoolean()) TRAIL else Color.White))
                    touch(sz, prev, p)
                    prev = p; finger = p; lastAction = now
                    c.consume()
                }
                finger = null
            }
        }) {
            val enter = (now / 450f).coerceIn(0f, 1f)
            val ease = 1f - (1f - enter) * (1f - enter)
            val out = 1f  // the whole screen fades through the layer's alpha
            val litMix = if (doneAt >= 0) ((now - doneAt) / 900f).coerceIn(0f, 1f) else 0f
            val (k, sock) = geometry(size, 0.9f + 0.1f * ease)
            val tSec = now / 1000f
            // Sky, covering the screen, drifting very slowly.
            val sk = max(size.width / sky.width, size.height / sky.height) * 1.05f
            val sw = sky.width * sk; val sh = sky.height * sk
            drawImage(sky, IntOffset.Zero, IntSize(sky.width, sky.height),
                IntOffset(((size.width - sw) / 2f + 14f * sin(tSec * 0.17f)).toInt(), ((size.height - sh) / 2f + 6f * cos(tSec * 0.13f)).toInt()),
                IntSize(sw.toInt(), sh.toInt()), filterQuality = FilterQuality.Medium)
            // Slab: dormant, crossfading to lit when the line closes.
            val dst = IntSize((dormant.width * k).toInt(), (dormant.height * k).toInt())
            val off = IntOffset(((size.width - dst.width) / 2f).toInt(), ((size.height - dst.height) / 2f).toInt())
            drawImage(dormant, IntOffset.Zero, IntSize(dormant.width, dormant.height), off, dst, filterQuality = FilterQuality.High)
            // Sockets outside this Scene's pattern stay dark.
            SOCKETS.indices.filter { it !in active }.forEach { i ->
                val c = sock[i]; val rx = 52f * k; val ry = 21f * k
                drawOval(Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.8f * out), Color.Black.copy(alpha = 0.55f * out), Color.Transparent), c, rx * 1.1f),
                    Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f))
            }
            if (litMix > 0f) drawImage(lit, IntOffset.Zero, IntSize(lit.width, lit.height), off, dst, alpha = litMix * out, filterQuality = FilterQuality.High)

            val lw = 10f * k * 1.6f
            // Joined sockets: solid ley lines.
            val lineA = (1f - 0.5f * litMix) * out
            for (j in 0 until (progress - 1).coerceAtLeast(0)) {
                if (j + 1 >= total) break
                val a = sock[path[j]]; val b = sock[path[j + 1]]
                drawLine(TRAIL.copy(alpha = 0.35f * lineA), a, b, lw * 2.2f, StrokeCap.Round, blendMode = BlendMode.Screen)
                drawLine(Color(0xFFD9FFF8).copy(alpha = lineA), a, b, lw * 0.5f, StrokeCap.Round)
            }
            // Idle hint: the next socket breathes, with a faint line toward it.
            val nextI = path.getOrNull(progress)
            val idle = now - lastAction
            if (nextI != null && doneAt < 0 && idle > 4000L && finger == null) {
                val ha = (((idle - 4000L) / 800f).coerceIn(0f, 1f)) * (0.35f + 0.25f * sin(tSec * 4f))
                if (progress >= 1 && progress < total) drawLine(Color.White.copy(alpha = ha * 0.8f), sock[path[progress - 1]], sock[nextI], lw * 0.35f, StrokeCap.Round)
                val c = sock[nextI]
                drawCircle(Color.White.copy(alpha = ha), 60f * k * (0.9f + 0.2f * sin(tSec * 4f)), c, style = Stroke(3f))
            }
            // Active sockets glow (squashed: the slab is seen at a slant).
            active.forEach { i ->
                val c = sock[i]
                val joined = path.take(progress).contains(i) || litMix > 0f
                val isNext = i == nextI && doneAt < 0
                val pulse = 0.5f + 0.5f * sin(tSec * 4f + i)
                val col = if (joined) TRAIL else GOLD
                val r = (if (isNext) 96f + 18f * pulse else if (joined) 82f else 72f) * k
                val a = (if (isNext) 0.9f else if (joined) 0.85f else 0.5f + 0.2f * pulse) * out * ease
                withTransform({ scale(1f, 0.42f, pivot = c) }) {
                    drawCircle(Brush.radialGradient(listOf(col.copy(alpha = a), col.copy(alpha = a * 0.3f), Color.Transparent), c, r), r, c, blendMode = BlendMode.Screen)
                }
                withTransform({ scale(1f, 0.42f, pivot = c) }) {
                    drawCircle(Color.White.copy(alpha = (if (joined) 0.9f else 0.35f + 0.3f * pulse) * out), 26f * k, c, blendMode = BlendMode.Screen)
                }
            }
            // The finger's luminous stroke.
            drawTrail(trail, now)
            finger?.let { f ->
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), TRAIL.copy(alpha = 0.4f), Color.Transparent), f, 34f), 34f, f, blendMode = BlendMode.Screen)
            }
            // Sparks.
            sparks.forEach { s ->
                val age = (now - s.born) / 1000f; val f = 1f - (now - s.born).toFloat() / s.life
                val p = Offset(s.p.x + s.v.x * age, s.p.y + s.v.y * age + 30f * age * age)
                drawCircle(s.col.copy(alpha = (f * f).coerceIn(0f, 1f) * out), s.size * (0.5f + f), p, blendMode = BlendMode.Screen)
            }
            // The burst when the circle wakes: rings run out over the slab.
            if (doneAt >= 0) {
                val c = Offset(size.width / 2f, size.height / 2f)
                for (ring in 0..1) {
                    val rt = ((now - doneAt - 250L - ring * 250L) / 1100f)
                    if (rt in 0f..1f) withTransform({ scale(1f, 0.33f, pivot = c) }) {
                        drawCircle(GOLD.copy(alpha = (1f - rt) * 0.8f * out), size.width * 0.5f * rt, c, style = Stroke(10f * (1f - rt) + 2f), blendMode = BlendMode.Screen)
                    }
                }
                if (now - doneAt in 0..40) burst(c, 80, 520f, GOLD)
            }
        }

        // Prompt, fading once the player starts.
        val promptA = if (progress == 0 && doneAt < 0) 1f else 0f
        Text("Draw a line between the glowing runes and connect them!\nStart at the rune that pulses.", color = HudCream.copy(alpha = promptA * (0.6f + 0.2f * sin(now / 400f))), fontFamily = Cormorant,
            fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
        // Close button.
        if (doneAt < 0) Box(Modifier.align(Alignment.TopStart).safe().padding(12.dp).size(48.dp).clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
            Text("✕", color = HudCream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** A pen-like stroke through the recent finger points: Catmull-Rom smoothed, width follows speed, tapering and fading with age. */
private fun DrawScope.drawTrail(trail: List<TrailPt>, now: Long) {
    val n = trail.size
    if (n < 2) return
    fun life(t: Long) = (1f - (now - t).toFloat() / TRAIL_MS).coerceIn(0f, 1f)
    for (i in 0 until n - 1) {
        val p0 = trail[max(i - 1, 0)].p; val p1 = trail[i].p; val p2 = trail[i + 1].p; val p3 = trail[min(i + 2, n - 1)].p
        val l1 = life(trail[i].t); val l2 = life(trail[i + 1].t)
        var prev = p1
        for (s in 1..4) {
            val u = s / 4f; val u2 = u * u; val u3 = u2 * u
            val x = 0.5f * ((2f * p1.x) + (-p0.x + p2.x) * u + (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * u2 + (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * u3)
            val y = 0.5f * ((2f * p1.y) + (-p0.y + p2.y) * u + (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * u2 + (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * u3)
            val q = Offset(x, y)
            val l = l1 + (l2 - l1) * u
            val w = (trail[i].w + (trail[i + 1].w - trail[i].w) * u) * (0.2f + 0.8f * l)
            val al = l * l
            drawLine(TRAIL.copy(alpha = 0.3f * al), prev, q, w * 3.2f, StrokeCap.Round, blendMode = BlendMode.Screen)
            drawLine(Color.White.copy(alpha = 0.95f * al), prev, q, w, StrokeCap.Round)
            prev = q
        }
    }
}
