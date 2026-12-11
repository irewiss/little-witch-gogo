package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.StrokeJoin

import androidx.compose.ui.graphics.TransformOrigin

import androidx.compose.foundation.gestures.detectTransformGestures

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private val Ley = Color(0xFF39FF6A)
private val FireflyGlow = Color(0xFFD8FF6A)
private val FireflyCore = Color(0xFFFFFFE0)
private val LeyCore = Color(0xFFE2FFEE)
private val RingGold = Color(0xFFFFD45A)
private val CurseRed = Color(0xFFE0304A)

/** Map-image pixels to screen pixels; the map fills the screen like the Scenes do. */
/** Beyond about 2x the map art (1672 px wide) starts to look soft on a phone. */
private const val MAX_ZOOM = 3f

private class MapLayout(screen: Size) {
    val scale = max(screen.width / Atlas.MAP_W, screen.height / Atlas.MAP_H)
    val dx = (screen.width - Atlas.MAP_W * scale) / 2f
    val dy = (screen.height - Atlas.MAP_H * scale) / 2f
    fun o(p: Pt) = Offset(dx + p.x * scale, dy + p.y * scale)
}

class MapState(
    val opened: List<Location>,
    val here: Location?,
    val target: Int,
    val next: Location?,
    val leyFrac: Float,
    val toNext: Long?,
    val explorerLv: Int,
    val researchLv: Int,
    val stay: Boolean,
    val stayScene: Place?,
    val currentScene: Place?,
    val outing: Boolean,
    val mode: Mode = Mode.FOCUS,
    /** Explore's idle steps are used up for today: she only walks when the phone does. */
    val legsTired: Boolean = false,
    /** Where she is walking to, or will on her next walk: the blinking Pouic marker. */
    val heading: Location? = null,
    /** She is out on a Trail: her head travels along it on the map (Raphael, 2026-12-09). */
    val onTrail: Boolean = false,
    val trailFrom: Location? = null,
    val trailTo: Location? = null,
    /** How far along a Trail between two open Locations, 0..1. */
    val trailFrac: Float = 0f,
    /** The Trail grows the ley line into the fog: her head sits on its growing end. */
    val trailExploring: Boolean = false,
    /** The tutorial keeps her in Kamouhnarimon until the Tea Garden's first ash is cleared: no walks offered. */
    val homeLocked: Boolean = false,
    /** The tutorial: no walking from the map (she travels by teleport; the snacks carry her to Mouhtsue). */
    val noWalk: Boolean = false,
    /** What the quest or a story waits for in each Location (Guide): a gold "!" on the map, and lines on its card. */
    val quest: Map<Int, List<String>> = emptyMap(),
    /** Points the whole current ley line needs (for "1,240 / 3,000 steps"). */
    val leySpan: Long? = null,
)

/** Where a ley line toward [to] starts: an open Location joined to it by a road, else home. */
private fun leyOrigin(to: Location, opened: List<Location>): Location =
    opened.firstOrNull { o -> Atlas.ROADS.any { (a, b) -> (a == o.id && b == to.id) || (b == o.id && a == to.id) } } ?: Atlas.HOME

/**
 * The ley line from Location [a] to [b] along the land (LeyRoutes), cut at [upTo] of its length.
 * Falls back to a straight line when the two have no road.
 */
private fun route(ml: MapLayout, a: Int, b: Int, upTo: Float): List<Offset> {
    val full = (LeyRoutes.between(a, b) ?: listOf(Atlas.pos(a), Atlas.pos(b))).map { ml.o(it) }
    if (upTo >= 1f) return full
    val seg = full.zipWithNext { p, q -> hypot(q.x - p.x, q.y - p.y) }
    var left = seg.sum() * upTo.coerceAtLeast(0f)
    val out = mutableListOf(full[0])
    for ((i, l) in seg.withIndex()) {
        if (left >= l) { out += full[i + 1]; left -= l; continue }
        val f = if (l > 0f) left / l else 0f
        out += Offset(full[i].x + (full[i + 1].x - full[i].x) * f, full[i].y + (full[i + 1].y - full[i].y) * f)
        break
    }
    return out
}

/** The point at [s] (0..1) of the way along [pts]. */
private fun pointAlong(pts: List<Offset>, s: Float): Offset {
    val seg = pts.zipWithNext { p, q -> hypot(q.x - p.x, q.y - p.y) }
    var left = seg.sum() * s.coerceIn(0f, 1f)
    for ((i, l) in seg.withIndex()) {
        if (left <= l) { val f = if (l > 0f) left / l else 0f; return Offset(pts[i].x + (pts[i + 1].x - pts[i].x) * f, pts[i].y + (pts[i + 1].y - pts[i].y) * f) }
        left -= l
    }
    return pts.last()
}

/**
 * Four fireflies around a ley line (Raphael, 2026-12-08): each drifts in a small circle at a spot on the line,
 * glows up, fades out, and comes back somewhere else. Same size on screen at any zoom.
 */
private fun DrawScope.fireflies(pts: List<Offset>, t: Float, seed: Int, k: Float, zoom: Float) {
    if (pts.size < 2) return
    val u = k / zoom
    for (i in 0 until 4) {
        val period = 3.2f + (i * 0.7f)
        val ph = t / period + i * 0.37f + seed * 0.13f
        val cycle = kotlin.math.floor(ph).toInt()
        val life = ph - cycle
        val alpha = sin(life * Math.PI.toFloat()).coerceIn(0f, 1f)
        val h = ((cycle * 7919 + i * 104729 + seed * 1299709) and 0x7fffffff) % 1000 / 1000f
        val c = pointAlong(pts, 0.08f + 0.84f * h)
        val ang = t * (1.4f + i * 0.3f) + i * 1.7f
        val r = (9f + 4f * (i % 2)) * u
        val p = Offset(c.x + kotlin.math.cos(ang) * r, c.y + sin(ang) * r * 0.7f)
        drawCircle(Brush.radialGradient(0f to FireflyGlow.copy(alpha = 0.95f * alpha), 0.35f to FireflyGlow.copy(alpha = 0.45f * alpha),
            1f to Color.Transparent, center = p, radius = 16f * u), 16f * u, p)
        drawCircle(FireflyGlow.copy(alpha = 0.9f * alpha), 4.5f * u, p)
        drawCircle(FireflyCore.copy(alpha = alpha), 2.8f * u, p)
    }
}


/**
 * A thin, very bright green line edged in black so it reads on any part of the map (Raphael, 2026-12-08).
 * [zoom] keeps it the same width on screen however far the map is zoomed in.
 */
private fun DrawScope.leyLine(pts: List<Offset>, k: Float, pulse: Float, zoom: Float = 1f) {
    val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
    val u = k / zoom
    drawPath(path, Color.Black.copy(alpha = 0.85f), style = Stroke(11.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, Ley.copy(alpha = 0.85f + 0.15f * pulse), style = Stroke(5.95f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, LeyCore, style = Stroke(2.1f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** A small cluster of red crystal shards: the curse wall. */
private fun DrawScope.curseShards(c: Offset, k: Float, cracked: Boolean = false) {
    val shards = listOf(Triple(-14f, 0f, 30f), Triple(0f, -6f, 44f), Triple(13f, 2f, 26f), Triple(-4f, 6f, 20f))
    shards.forEach { (ox, oy, h) ->
        val base = Offset(c.x + ox * k, c.y + oy * k + 14f * k)
        val p = Path().apply {
            moveTo(base.x - 6f * k, base.y); lineTo(base.x, base.y - h * k); lineTo(base.x + 6f * k, base.y); close()
        }
        drawPath(p, CurseRed)
        drawPath(p, Color(0xFFFF9AA8), style = Stroke(1.2f * k))
    }
    drawCircle(Brush.radialGradient(listOf(CurseRed.copy(alpha = 0.45f), Color.Transparent), c, 48f * k), 48f * k, c, blendMode = BlendMode.Screen)
    if (cracked) {
        // Chapter 1, after the dream (beat 14): a crack runs down the wall, with a green light inside it.
        val crack = Path().apply {
            moveTo(c.x + 1f * k, c.y - 26f * k); lineTo(c.x - 3f * k, c.y - 15f * k); lineTo(c.x + 4f * k, c.y - 6f * k)
            lineTo(c.x - 2f * k, c.y + 4f * k); lineTo(c.x + 3f * k, c.y + 13f * k)
        }
        drawPath(crack, Color(0xFF1B0A0E), style = Stroke(3.2f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(crack, Color(0xFF7CFFC4), style = Stroke(1.1f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun MapPanel(
    st: MapState,
    onTarget: (Int) -> Unit,
    onTeleport: (Place) -> Unit,
    /** Walk to a Location now: Explore mode on, that Location as her destination. */
    onWalkThere: (Int) -> Unit,
    /** Pin a Scene she comes back to after walks; null = she roams. */
    onPin: (Place?) -> Unit,
    onClose: () -> Unit,
    /** Open with this Location's window (a new Location card or log line). */
    focus: Location? = null,
    /**
     * The tutorial's last stretch (Raphael, 2026-12-11): a still map centred between Kamouhnarimon and Mouhtsue, with
     * no buttons, cards or gestures; only the ley line growing as the player shakes or walks. The text under it.
     */
    journey: String? = null,
) {
    val ctx = LocalContext.current
    val cracked = remember { Chapter.done(ctx, "14t") }
    var art by remember { mutableStateOf<Pair<ImageBitmap, ImageBitmap>?>(null) }
    LaunchedEffect(Unit) {
        art = withContext(Dispatchers.IO) { loadAssetBitmap(ctx, "map/map.webp") to loadAssetBitmap(ctx, "map/map_fog.webp") }
    }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val s0 = System.nanoTime(); while (true) withFrameNanos { t = (it - s0) / 1e9f } }
    var selected by remember { mutableStateOf<Location?>(if (journey != null) null else focus ?: st.here) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val measurer = rememberTextMeasurer()
    val nf = remember { NumberFormat.getIntegerInstance() }
    val gogoHead = remember { SpriteBank.frames(ctx, Anim.IDLE).firstOrNull() }
    val pouicMark = remember { SpriteBank.frames(ctx, Anim.POUIC_IDLE).firstOrNull() }
    val capped = st.opened.size >= Atlas.DEMO_CAP
    val frontier = Atlas.visibleFrontier(st.opened)
    // Back closes the Location window first, then the map.
    BackHandler(enabled = selected != null) { selected = null }

    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF1B1410)).pointerInput(Unit) { detectTapGestures { } }) {
        val density = LocalDensity.current
        val screen = with(density) { Size(maxWidth.toPx(), maxHeight.toPx()) }
        val ml = remember(screen) { MapLayout(screen) }
        val k = ml.scale
        val a = art
        if (a == null) {
            Text("Unrolling the map…", color = HudCream, fontFamily = Cormorant, fontSize = 20.sp, modifier = Modifier.align(Alignment.Center))
        } else {
            val (map, fog) = a
            val home = ml.o(Atlas.HOME.pos)
            // Pinch to zoom (up to 3x) and drag to pan; the map always covers the screen.
            fun clampOff(o: Offset, s: Float) = Offset(o.x.coerceIn(screen.width * (1 - s), 0f), o.y.coerceIn(screen.height * (1 - s), 0f))
            fun zoomAt(c: Offset, z: Float) {
                val ns = (zoom * z).coerceIn(1f, MAX_ZOOM)
                val k2 = ns / zoom
                pan = clampOff(c - (c - pan) * k2, ns)
                zoom = ns
            }
            if (journey != null) LaunchedEffect(screen) {
                val z = 2.2f
                val mid = (ml.o(Atlas.HOME.pos) + ml.o(Atlas.FOREST.pos)) / 2f
                pan = clampOff(Offset(screen.width / 2, screen.height / 2) - mid * z, z)
                zoom = z
            }
            Box(Modifier.fillMaxSize().pointerInput(screen, journey) {
                if (journey != null) return@pointerInput
                detectTransformGestures { centroid, p, z, _ ->
                    zoomAt(centroid, z)
                    pan = clampOff(pan + p, zoom)
                }
            }) {
            Box(Modifier.fillMaxSize().graphicsLayer {
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = zoom; scaleY = zoom
                translationX = pan.x; translationY = pan.y
            }) {
            // The map itself.
            Canvas(Modifier.fillMaxSize().pointerInput(st) {
                detectTapGestures { p ->
                    if (journey != null) return@detectTapGestures
                    val hit = (st.opened + frontier).minByOrNull { hypot(ml.o(it.pos).x - p.x, ml.o(it.pos).y - p.y) }
                    selected = hit?.takeIf { hypot(ml.o(it.pos).x - p.x, ml.o(it.pos).y - p.y) < 60f * k + 30f }
                }
            }) {
                drawImage(map, IntOffset.Zero, IntSize(map.width, map.height),
                    IntOffset(ml.dx.roundToInt(), ml.dy.roundToInt()),
                    IntSize((Atlas.MAP_W * k).roundToInt(), (Atlas.MAP_H * k).roundToInt()), filterQuality = FilterQuality.High)
            }
            // Fog, with holes around open Locations and along the ley lines.
            Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                drawImage(fog, IntOffset.Zero, IntSize(fog.width, fog.height),
                    IntOffset(ml.dx.roundToInt(), ml.dy.roundToInt()),
                    IntSize((Atlas.MAP_W * k).roundToInt(), (Atlas.MAP_H * k).roundToInt()), filterQuality = FilterQuality.Low)
                fun clear(c: Offset, r: Float, strength: Float = 1f) = drawCircle(
                    Brush.radialGradient(0.45f to Color.Black.copy(alpha = strength), 1f to Color.Transparent, center = c, radius = r),
                    r, c, blendMode = BlendMode.DstOut)
                st.opened.forEach { clear(ml.o(it.pos), 210f * k) }
                st.opened.filter { it.id != Atlas.HOME_ID }.forEach { loc ->
                    route(ml, leyOrigin(loc, st.opened.filter { it.id != loc.id }).id, loc.id, 1f).forEach { clear(it, 90f * k, 0.8f) }
                }
                st.next?.let { nx ->
                    route(ml, leyOrigin(nx, st.opened).id, nx.id, st.leyFrac).forEach { clear(it, 75f * k, 0.55f) }
                }
                // A Location still in the fog stays fogged, even inside the clearing of an open neighbour (Raphael,
                // 2026-12-10: Mouhtsue sat on clear land next to Kamouhnarimon while the tutorial said it was in the fog).
                // The fog is painted back in three soft rings around it.
                Atlas.playable.filter { loc -> st.opened.none { it.id == loc.id } }.forEach { loc ->
                    val c = ml.o(loc.pos)
                    listOf(120f to 0.35f, 95f to 0.6f, 70f to 1f).forEach { (r, a) ->
                        val path = androidx.compose.ui.graphics.Path().apply {
                            addOval(androidx.compose.ui.geometry.Rect(c, r * k))
                        }
                        clipPath(path) {
                            drawImage(fog, IntOffset.Zero, IntSize(fog.width, fog.height),
                                IntOffset(ml.dx.roundToInt(), ml.dy.roundToInt()),
                                IntSize((Atlas.MAP_W * k).roundToInt(), (Atlas.MAP_H * k).roundToInt()),
                                alpha = a, filterQuality = FilterQuality.Low)
                        }
                    }
                }
            }
            // Ley lines, Location rings, Gogo's token and names.
            Canvas(Modifier.fillMaxSize()) {
                val pulse = 0.5f + 0.5f * sin(t * 2.2f)
                st.opened.filter { it.id != Atlas.HOME_ID }.forEach { loc ->
                    val pts = route(ml, leyOrigin(loc, st.opened.filter { it.id != loc.id }).id, loc.id, 1f)
                    leyLine(pts, k, pulse, zoom)
                    fireflies(pts, t, loc.id, k, zoom)
                }
                st.next?.let { nx ->
                    val pts = route(ml, leyOrigin(nx, st.opened).id, nx.id, st.leyFrac.coerceAtLeast(0.03f))
                    leyLine(pts, k, pulse, zoom)
                    fireflies(pts, t, nx.id + 50, k, zoom)
                    val tip = pts.last()
                    val tr = (9f + 4f * pulse) * k / zoom
                    drawCircle(Color.Black.copy(alpha = 0.85f), tr * 0.62f, tip)
                    drawCircle(Brush.radialGradient(listOf(LeyCore, Ley, Ley.copy(alpha = 0f)), tip, tr), tr, tip)
                }
                if (capped) {
                    // The curse wall: short stubs toward every road out of the open Locations, ending in red crystal.
                    st.opened.forEach { o ->
                        Atlas.ROADS.mapNotNull { (x, y) -> if (x == o.id) y else if (y == o.id) x else null }
                            .filter { id -> st.opened.none { it.id == id } }
                            .forEach { id ->
                                val pts = route(ml, o.id, id, 0.42f)
                                leyLine(pts, k, pulse, zoom)
                                scale(1f / zoom, pts.last()) { curseShards(pts.last(), k, cracked) }
                            }
                    }
                }
                // Locations in the fog: faint rings with a question mark.
                // Rings, names and Gogo's head keep the same size on screen at any zoom (Raphael, 2026-12-08).
                frontier.forEach { loc ->
                    val c = ml.o(loc.pos)
                    scale(1f / zoom, c) {
                    drawCircle(Color(0xFF6E5A46).copy(alpha = 0.8f), 26f * k, c, style = Stroke(4f * k))
                    val q = measurer.measure("?", TextStyle(color = Color(0xFF6E5A46), fontSize = 22.sp, fontWeight = FontWeight.Bold))
                    drawText(q, topLeft = Offset(c.x - q.size.width / 2f, c.y - q.size.height / 2f))
                    if (st.target == loc.id) drawCircle(RingGold.copy(alpha = 0.5f + 0.5f * pulse), 36f * k, c, style = Stroke(3f * k))
                    if (loc.id in st.quest) questMark(c, k)
                    }
                }
                st.opened.forEach { loc ->
                    val c = ml.o(loc.pos)
                    scale(1f / zoom, c) {
                    drawCircle(Brush.radialGradient(listOf(RingGold.copy(alpha = 0.35f), Color.Transparent), c, 60f * k), 60f * k, c, blendMode = BlendMode.Screen)
                    drawCircle(RingGold, 27f * k, c, style = Stroke(6f * k))
                    if (st.target == loc.id && loc.id != st.here?.id) drawCircle(RingGold.copy(alpha = 0.4f + 0.6f * pulse), 38f * k, c, style = Stroke(3f * k))
                    val label = measurer.measure(loc.name, TextStyle(color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp))
                    // Home's name below its ring, the others above, so close neighbours don't overlap.
                    val lx = c.x - label.size.width / 2f
                    val ly = if (loc.id == Atlas.HOME_ID) c.y + 32f * k else c.y - 32f * k - label.size.height - 4f
                    drawRoundRect(HudBrown.copy(alpha = 0.8f), Offset(lx - 8f, ly - 2f), Size(label.size.width + 16f, label.size.height + 4f),
                        androidx.compose.ui.geometry.CornerRadius(10f, 10f))
                    drawText(label, topLeft = Offset(lx, ly))
                    if (loc.id in st.quest) questMark(c, k)
                    }
                }
                // Destination locked in: a small Pouic blinks over it, with a label (Raphael, 2026-12-08).
                val hd = st.heading
                if (hd != null && pouicMark != null) {
                    val c = ml.o(hd.pos)
                    scale(1f / zoom, c) {
                        val blink = 0.35f + 0.65f * (0.5f + 0.5f * sin(t * 4f))
                        val w = 58f * k
                        val h = w * 144f / 208f
                        val top = c.y - 34f * k - h - (if (hd.id == Atlas.HOME_ID) 0f else 26f * k)
                        drawImage(pouicMark, IntOffset(168, 343), IntSize(208, 144),
                            IntOffset((c.x - w / 2).roundToInt(), top.roundToInt()), IntSize(w.roundToInt(), h.roundToInt()),
                            alpha = blink, filterQuality = FilterQuality.High)
                        val tag = measurer.measure("Destination", TextStyle(color = HudBrown, fontFamily = Cormorant,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp))
                        val tx = c.x - tag.size.width / 2f
                        val ty = top - tag.size.height - 4f
                        drawRoundRect(RingGold.copy(alpha = 0.9f), Offset(tx - 7f, ty - 2f), Size(tag.size.width + 14f, tag.size.height + 4f),
                            androidx.compose.ui.geometry.CornerRadius(9f, 9f))
                        drawText(tag, topLeft = Offset(tx, ty))
                    }
                }
                // Gogo's head: on the Location she is in, or travelling along the Trail she walks (Raphael, 2026-12-09).
                val nx = st.next
                val from = st.trailFrom
                val to = st.trailTo
                val headAt: Offset? = when {
                    st.onTrail && st.trailExploring && nx != null ->
                        route(ml, leyOrigin(nx, st.opened).id, nx.id, st.leyFrac.coerceAtLeast(0.03f)).last()
                    st.onTrail && !st.trailExploring && from != null && to != null && from.id != to.id ->
                        pointAlong(route(ml, from.id, to.id, 1f), st.trailFrac)
                    else -> st.here?.let { ml.o(it.pos) }
                }
                if (headAt != null && gogoHead != null) {
                    val c = headAt
                    val r = 24f * k
                    val bob = 3f * k * sin(t * 2f)
                    val center = Offset(c.x, c.y + bob / zoom)
                    scale(1f / zoom, center) {
                    drawCircle(Color(0xFF2A1A2E), r, center)
                    clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(center, r)) }) {
                        drawImage(gogoHead, IntOffset(80, 10), IntSize(380, 380),
                            IntOffset((center.x - r).roundToInt(), (center.y - r).roundToInt()), IntSize((2 * r).roundToInt(), (2 * r).roundToInt()),
                            filterQuality = FilterQuality.High)
                    }
                    }
                }
            }
            }
            }
            // Zoom buttons, bottom left above the ley line bar, clear of the Location card (pinching works too).
            if (journey == null) Row(Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 92.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MapPill("−", false) { zoomAt(Offset(screen.width / 2, screen.height / 2), 1f / 1.5f) }
                MapPill(if (zoom > 1.01f) "${(zoom * 10).roundToInt() / 10f}×" else "1×", zoom <= 1.01f) {
                    zoom = 1f; pan = Offset.Zero
                }
                MapPill("+", false) { zoomAt(Offset(screen.width / 2, screen.height / 2), 1.5f) }
                st.here?.let { h ->
                    // Centre the map on Gogo, zoomed in, and open her Location.
                    MapPill("Center map", false) {
                        val z = maxOf(zoom, 2f)
                        pan = clampOff(Offset(screen.width / 2, screen.height / 2) - ml.o(h.pos) * z, z)
                        zoom = z
                        selected = h
                    }
                }
            }
        }

        if (journey != null) {
            Text("The ley line to Mouhtsue", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp).clip(RoundedCornerShape(12.dp))
                    .background(HudBrown.copy(alpha = 0.88f)).padding(horizontal = 16.dp, vertical = 4.dp))
            Text(journey, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp).clip(RoundedCornerShape(12.dp))
                    .background(HudBrown.copy(alpha = 0.88f)).padding(horizontal = 16.dp, vertical = 6.dp))
            return@BoxWithConstraints
        }
        // Title and close.
        TitlePlaque("World Map", "Explorer Lv ${st.explorerLv}", Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 10.dp))
        Text("✕", color = HudCream, fontSize = 24.sp, modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 14.dp).tutorialTarget("mapclose")
            .clip(RoundedCornerShape(20.dp)).background(HudBrown.copy(alpha = 0.85f)).clickable(onClick = onClose)
            .padding(horizontal = 12.dp, vertical = 4.dp))

        // Ley line progress, bottom left: a slim bar (map review, 2026-12-09).
        val nx = st.next
        val span = st.leySpan
        val toNext = st.toNext
        Column(Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 12.dp).widthIn(max = 250.dp)
            .clip(RoundedCornerShape(12.dp)).background(HudBrown.copy(alpha = 0.85f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
            if (!capped && nx == null && span != null && toNext != null) {
                // No Location picked for the next ley line (Raphael, 2026-12-11): the steps wait for it.
                Text("Next Ley Line: not chosen yet", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("${nf.format((span - toNext).coerceIn(0, span))} steps saved · tap a Location in the fog", color = HudCream,
                    fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            } else if (capped || nx == null || span == null || toNext == null) {
                Text("The ley lines hit a wall of red crystal. The curse blocks the way for now.", color = HudCream,
                    fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            } else {
                Text("Ley line to ${nx.name}", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                GoldBar(st.leyFrac, BarColor.TEAL, Modifier.width(200.dp), height = 9.dp)
                Spacer(Modifier.height(2.dp))
                Text("${nf.format((span - toNext).coerceAtLeast(0))} / ${nf.format(span)} steps", color = HudCream,
                    fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }

        // The tapped Location.
        val sel = selected
        if (sel != null) {
            LocationCard(sel, st, onTarget, onTeleport, onWalkThere, onPin, { selected = null },
                Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 8.dp).tutorialTarget("loccard"))
        }
    }
}

@Composable
private fun MapPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(text, color = if (selected) HudBrown else HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp,
        modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(if (selected) RingGold else HudBrown.copy(alpha = 0.85f))
            .border(1.dp, HudGoldLine, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 4.dp))
}

/** A small picture of a Scene for the Location card (1/8 size). */
private fun loadThumb(ctx: Context, p: Place): ImageBitmap? = runCatching {
    ctx.assets.open(p.asset).use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 8 })!!.asImageBitmap()
    }
}.getOrNull()

private val thumbCache = HashMap<String, ImageBitmap>()

/**
 * The tapped Location (map review, 2026-12-09): its name and state, its Scenes as small pictures
 * (tap one to teleport, the pin marks where she comes back after walks), and one main button to walk there.
 * A Location in the fog shows how far the ley line has grown, and one button.
 */
@Composable
private fun LocationCard(loc: Location, st: MapState, onTarget: (Int) -> Unit, onTeleport: (Place) -> Unit,
    onWalkThere: (Int) -> Unit, onPin: (Place?) -> Unit, onDismiss: () -> Unit, modifier: Modifier) {
    val ctx = LocalContext.current
    val open = st.opened.any { it.id == loc.id }
    val nf = remember { NumberFormat.getIntegerInstance() }
    val ink = Parch.Ink
    @Composable fun note(text: String) = Text(text, color = ink, fontFamily = Cormorant, fontSize = 15.sp, lineHeight = 17.sp)
    val gogoHere = loc.id == st.here?.id && !st.onTrail
    val state = when {
        !open -> "In the fog"
        gogoHere -> "Gogo is here"
        loc.id == Atlas.HOME_ID -> "Home"
        else -> "Open"
    }
    val scenes = loc.scenes + listOfNotNull(loc.hidden)
    var thumbs by remember(loc.id) { mutableStateOf(scenes.associateWith { thumbCache[it.asset] }) }
    LaunchedEffect(loc.id) {
        if (open) thumbs = withContext(Dispatchers.IO) {
            scenes.associateWith { p -> thumbCache[p.asset] ?: loadThumb(ctx, p)?.also { thumbCache[p.asset] = it } }
        }
    }
    val heading = st.heading?.id == loc.id
    val rows = (scenes.size + 1) / 2
    val questLines = (st.quest[loc.id]?.size ?: 0) * 36
    val tall = when {
        !open -> 200 + questLines
        // The home-base note is one line now (24), and hidden while the tutorial holds her in Kamouhnarimon.
        else -> 104 + rows * 74 + (if (st.homeLocked || st.noWalk) 0 else 26) + (if (gogoHere || st.noWalk) 0 else 46) + (if (st.outing) 20 else 0) + (if (st.legsTired && !gogoHere) 20 else 0) + questLines
    }.coerceAtMost(360)
    ScrollWindow(modifier.width(if (open) 480.dp else 380.dp).height(tall.dp).pointerInput(Unit) { detectTapGestures { } },
        roller = 22.dp, padH = 14.dp, padV = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(loc.name, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("  ·  $state", color = ink.copy(alpha = 0.8f), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text("✕", color = ink, fontSize = 17.sp, modifier = Modifier.clickable(onClick = onDismiss).padding(6.dp))
        }
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!open) {
                val isNext = st.next?.id == loc.id
                val span = st.leySpan
                val toNext = st.toNext
                if (isNext && span != null && toNext != null) {
                    GoldBar(st.leyFrac, BarColor.TEAL, height = 10.dp)
                    note("Ley line: ${nf.format((span - toNext).coerceAtLeast(0))} / ${nf.format(span)} steps. Research counts too.")
                }
                st.quest[loc.id]?.forEach { note("❗ $it") }
                note("Nobody can teleport into a place they have never seen.")
                if (st.homeLocked) {
                    note("First, clear the ash in the Tea Garden. Gogo stays in Kamouhnarimon until then.")
                    return@Column
                }
                when {
                    heading -> CardButton("Destination ✓", enabled = false) {}
                    isNext -> CardButton("Walk toward it", modifier = Modifier.tutorialTarget("walk")) { onWalkThere(loc.id) }
                    // Nothing picked yet: this card is where the next ley line is chosen, and the saved steps count at once.
                    st.next == null && st.opened.size < Atlas.DEMO_CAP -> CardButton("Grow the Ley Line here") { onTarget(loc.id) }
                    else -> CardButton("Set as destination") { onTarget(loc.id) }
                }
                return@Column
            }
            if (st.homeLocked && loc.id != Atlas.HOME_ID) {
                note("First, clear the ash in the Tea Garden. Gogo stays in Kamouhnarimon until then.")
                return@Column
            }
            st.quest[loc.id]?.forEach { note("❗ $it") }
            if (st.outing) note("She's on a walk: she teleports when it ends.")
            // The first emerald in the card is where the finger points when the home pin is explained (Raphael, 2026-12-11).
            val pinTile = if (st.noWalk) null else scenes.firstOrNull { p ->
                Atlas.sceneOpen(ctx, p) && !(p == loc.hidden && st.researchLv < loc.hiddenResearch) }
            scenes.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { p ->
                        val hiddenLocked = p == loc.hidden && st.researchLv < loc.hiddenResearch
                        val unfound = !Atlas.sceneOpen(ctx, p)
                        val locked = hiddenLocked || unfound
                        val here = p == st.currentScene
                        val pinned = st.stay && p == st.stayScene
                        // No emerald while the tutorial runs: walks don't exist yet, so a home base means nothing, and
                        // the player first sees it when its explanation window opens.
                        SceneTile(p, thumbs[p], here, locked, pinned, showPin = !st.noWalk, pinTarget = p == pinTile,
                            sub = when {
                                hiddenLocked -> "Research ${loc.hiddenResearch}"
                                unfound -> Atlas.searchScene(ctx, loc)?.takeIf { Atlas.nextLocked(ctx, loc) == p }
                                    ?.let { "Search ${it.name.replaceFirst("The ", "the ")}" } ?: "Not found yet"
                                here -> "Gogo is here"
                                st.outing -> "After this walk"
                                Mend.mendable(p) && !Mend.full(ctx, p) -> "Teleport · restored ${Mend.stage(ctx, p)}/${Mend.STAGES}"
                                else -> "Teleport"
                            },
                            onTap = { onTeleport(p) }, onPin = { onPin(if (pinned) null else p) },
                            modifier = Modifier.weight(1f).tutorialTarget("scene:${p.id}"))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (!st.homeLocked && !st.noWalk) note("Tap a Scene's emerald to make it her home base.")
            if (!gogoHere && !st.homeLocked && !st.noWalk) {
                if (heading) note(if (st.outing) "Destination ✓ She's on her way." else "Destination ✓ She heads there on her next walk.")
                else CardButton(when {
                    st.mode == Mode.FOCUS -> "Leave Focus and walk here"
                    st.outing -> "Walk here next"
                    else -> "Walk here"
                }) { onWalkThere(loc.id) }
                if (st.legsTired) note("Her legs are tired today: she sets off when you walk with your phone.")
            }
        }
    }
}

@Composable
private fun SceneTile(p: Place, thumb: ImageBitmap?, here: Boolean, locked: Boolean, pinned: Boolean,
    showPin: Boolean, pinTarget: Boolean, sub: String, onTap: () -> Unit, onPin: () -> Unit, modifier: Modifier) {
    val ink = Parch.Ink
    val shape = RoundedCornerShape(8.dp)
    Row(modifier.clip(shape).background(ink.copy(alpha = if (here) 0.16f else 0.07f))
        .border(if (here) 2.dp else 1.dp, if (here) RingGold else ink.copy(alpha = 0.25f), shape)
        .clickable(enabled = !locked && !here, onClick = onTap).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(80.dp).height(45.dp).clip(RoundedCornerShape(6.dp)).background(ink.copy(alpha = 0.3f))) {
            if (thumb != null) Image(thumb, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                alpha = if (locked) 0.55f else 1f,
                colorFilter = if (locked) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null)
            if (locked) Text("🔒", fontSize = 18.sp, modifier = Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(p.name.removePrefix("The "), color = ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                lineHeight = 16.sp, maxLines = 2)
            Text(sub, color = ink.copy(alpha = 0.75f), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                lineHeight = 16.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        // Her home base (Raphael, 2026-12-09: a discreet emerald instead of a red pin): lit when chosen, faint otherwise.
        if (!locked && showPin) Box((if (pinTarget) Modifier.tutorialTarget(Tutorial.PIN_HINT) else Modifier).clip(RoundedCornerShape(12.dp)).clickable(onClick = onPin).padding(5.dp)) {
            EmeraldGem(pinned, Modifier.size(16.dp, 18.dp))
        }
    }
}

/** The gold "!" beside a Location where the quest or a story waits. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.questMark(c: Offset, k: Float) {
    val m = Offset(c.x + 26f * k, c.y - 24f * k)
    drawCircle(Color.Black.copy(alpha = 0.55f), 12.5f * k, m)
    drawCircle(RingGold, 11f * k, m)
    drawLine(HudBrown, Offset(m.x, m.y - 6f * k), Offset(m.x, m.y + 2f * k), 3.2f * k, androidx.compose.ui.graphics.StrokeCap.Round)
    drawCircle(HudBrown, 1.8f * k, Offset(m.x, m.y + 6f * k))
}

/** A small cut emerald: filled and glinting when [on], a faint outline when off. */
@Composable
private fun EmeraldGem(on: Boolean, modifier: Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width; val h = size.height
        val outline = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.3f, 0f); lineTo(w * 0.7f, 0f); lineTo(w, h * 0.3f); lineTo(w, h * 0.7f)
            lineTo(w * 0.7f, h); lineTo(w * 0.3f, h); lineTo(0f, h * 0.7f); lineTo(0f, h * 0.3f); close()
        }
        val dark = Color(0xFF0E6B45)
        if (on) {
            drawPath(outline, androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF7FE6B0), Color(0xFF1FA463), dark)))
            drawRect(Color.White.copy(alpha = 0.35f), Offset(w * 0.3f, h * 0.22f), androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.56f))
            drawPath(outline, dark, style = androidx.compose.ui.graphics.drawscope.Stroke(w * 0.08f))
        } else {
            drawPath(outline, dark.copy(alpha = 0.45f), style = androidx.compose.ui.graphics.drawscope.Stroke(w * 0.09f))
        }
    }
}

@Composable
private fun CardButton(text: String, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(text, color = if (enabled) HudCream else HudCream.copy(alpha = 0.75f), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp,
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(if (enabled) HudBrown else HudBrown.copy(alpha = 0.55f))
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 14.dp, vertical = 7.dp))
}
