package com.littlewitch.gogo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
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
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Circle positions and names on Raphael's painted map (2026-12-08), and its land roads. */
object Atlas {
    const val MAP_W = 1672f
    const val MAP_H = 941f
    private val POS = listOf(
        403 to 202, 245 to 316, 382 to 439, 316 to 567, 201 to 649, 427 to 649, 235 to 790, 601 to 332,
        698 to 367, 504 to 475, 700 to 520, 1024 to 214, 903 to 298, 847 to 369, 1326 to 131, 1306 to 272,
        1465 to 256, 1199 to 327, 1184 to 445, 1037 to 466, 834 to 555, 945 to 622, 1419 to 597, 1303 to 706,
    )
    fun pos(id: Int): Pt = POS[id - 1].let { (x, y) -> Pt(x.toFloat(), y.toFloat()) }

    /** Japanese towns with a "mouh" (Raphael, 2026-12-08). The home circle is spelled Kamouhnarimon (2026-12-09). */
    private val NAMES = listOf(
        "Moutakyushu", "Mouhkuoka", "Yamouhguchi", "Kumouhmoto", "Amoukusa", "Mouhyazaki", "Mougoshima", "Mouhtsue",
        "Kamouhnarimon", "Matsuyamouh", "Fukuyamouh", "Mouhjiyama", "Mouhsaka", "Himouhji", "Mouhkkasho", "Aomouhri",
        "Mouhporo", "Mouhgata", "Fukushimouh", "Hamouhmouhtsu", "Okayamouh", "Wakayamouh", "Mouhrioka", "Mounhdai",
    )
    fun name(id: Int): String = NAMES[id - 1]

    val ROADS = listOf(
        9 to 8, 9 to 11, 9 to 14, 8 to 10, 10 to 11, 14 to 13, 13 to 12, 14 to 20, 11 to 21, 21 to 22, 20 to 22,
        20 to 19, 19 to 18, 10 to 3, 3 to 4, 4 to 5, 4 to 6, 5 to 7, 3 to 2, 2 to 1, 18 to 16, 16 to 15, 16 to 17,
        22 to 24, 24 to 23,
    )
}

private val Ley = Color(0xFF39FF6A)
private val LeyCore = Color(0xFFE2FFEE)
private val FireflyGlow = Color(0xFFD8FF6A)
private val FireflyCore = Color(0xFFFFFFE0)
private val RingGold = Color(0xFFFFD45A)
private const val MAX_ZOOM = 4f  // was 3 (Raphael 2026-12-18: zoom in more)

private class MapLayout(screen: Size) {
    val scale = max(screen.width / Atlas.MAP_W, screen.height / Atlas.MAP_H)
    val dx = (screen.width - Atlas.MAP_W * scale) / 2f
    val dy = (screen.height - Atlas.MAP_H * scale) / 2f
    fun o(p: Pt) = Offset(dx + p.x * scale, dy + p.y * scale)
}

/** The ley line from [a] to [b] along the land (LeyRoutes), cut at [upTo] of its length. */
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

private fun pointAlong(pts: List<Offset>, s: Float): Offset {
    val seg = pts.zipWithNext { p, q -> hypot(q.x - p.x, q.y - p.y) }
    var left = seg.sum() * s.coerceIn(0f, 1f)
    for ((i, l) in seg.withIndex()) {
        if (left <= l) { val f = if (l > 0f) left / l else 0f; return Offset(pts[i].x + (pts[i + 1].x - pts[i].x) * f, pts[i].y + (pts[i + 1].y - pts[i].y) * f) }
        left -= l
    }
    return pts.last()
}

/** Four fireflies drifting along a ley line (Raphael, 2026-12-08), the same size on screen at any zoom. */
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
        val r = (14f + 5f * (i % 2)) * u
        val p = Offset(c.x + kotlin.math.cos(ang) * r, c.y + sin(ang) * r * 0.7f)
        drawCircle(Brush.radialGradient(0f to FireflyGlow.copy(alpha = 0.95f * alpha), 0.35f to FireflyGlow.copy(alpha = 0.45f * alpha),
            1f to Color.Transparent, center = p, radius = 16f * u), 16f * u, p)
        drawCircle(FireflyGlow.copy(alpha = 0.9f * alpha), 4.5f * u, p)
        drawCircle(FireflyCore.copy(alpha = alpha), 2.8f * u, p)
    }
}

/**
 * A very bright green line edged in black inside a soft green glow, the same width on screen at any zoom.
 * 2026-12-08: thin line, then 75% thicker. 2026-12-16 (Raphael): 1.8x thicker again, round bends (LeyRoutes smooths
 * the route) and a wider, stronger glow. The glow is stacked wide strokes, faintest outside, drawn under the edge.
 */
private fun DrawScope.leyLine(pts: List<Offset>, k: Float, pulse: Float, zoom: Float = 1f) {
    if (pts.size < 2) return
    val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
    val u = k / zoom
    fun stroke(w: Float) = Stroke(w * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val g = 0.8f + 0.2f * pulse
    listOf(64f to 0.07f, 50f to 0.10f, 38f to 0.15f, 29f to 0.22f).forEach { (w, a) -> drawPath(path, Ley.copy(alpha = a * g), style = stroke(w)) }
    drawPath(path, Color.Black.copy(alpha = 0.85f), style = stroke(15.6f))  // black edge 2.45 per side (halved, Raphael 2026-12-16)
    drawPath(path, Ley.copy(alpha = 0.85f + 0.15f * pulse), style = stroke(10.7f))
    drawPath(path, LeyCore, style = stroke(3.8f))
}

/**
 * On-screen radius of a town medallion. It grows with the map as you zoom in, so the picture gets readable
 * (Raphael, 2026-12-16), with a floor so it never shrinks below a tappable marker and a cap at 22% of the
 * screen's short side so it never swallows the view. Past zoom ~2 it covers the painted star's ring (17 map px).
 * Ley lines end at the town's centre and are drawn first, so the medallion always covers the line's end: the line
 * looks plugged into its gold ring at any zoom.
 */
// Town medallions +20 % (Raphael 2026-12-18); Mouhtsue and Kamouhnarimon, the closest pair (103 map px), still clear each other.
private fun DrawScope.townR(k: Float, zoom: Float) = min(max(46f * k, 20.5f * k * zoom), 0.26f * size.minDimension)

private val GreyTown = androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0.15f) })

/** A town medallion of radius [r] centred on [c]; [dim] = not reached yet (greyed). */
private fun DrawScope.townIcon(img: ImageBitmap, c: Offset, r: Float, dim: Boolean = false) {
    drawCircle(Color.Black.copy(alpha = 0.35f), r * 1.04f, c + Offset(0f, r * 0.06f))  // soft drop shadow
    drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset((c.x - r).roundToInt(), (c.y - r).roundToInt()),
        IntSize((2 * r).roundToInt(), (2 * r).roundToInt()), alpha = if (dim) 0.75f else 1f,
        colorFilter = if (dim) GreyTown else null, filterQuality = FilterQuality.Low)
}

/** "Send my Walks here" on the town cards, set aside on 2026-12-25 (review): true brings it back. */
private const val SHOW_WALK_DESTINATION = false

/** A pale dotted road to a town that this one will open: where the bar leads (Connection.kt). */
private fun DrawScope.roadAhead(pts: List<Offset>, k: Float, zoom: Float, t: Float) {
    if (pts.size < 2) return
    val u = k / zoom
    val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
    val dash = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(1f * u, 17f * u), -t * 9f * u)
    drawPath(path, Color.Black.copy(alpha = 0.55f), style = Stroke(9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
    drawPath(path, LeyCore.copy(alpha = 0.75f), style = Stroke(5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
}

/**
 * The world map: open Locations, the lit roads between them, the dotted roads of the town Gogo is in, the fog. Tap a
 * Location for its card: its Scenes (teleport is free) and how far its bar is.
 */
@Composable
fun MapScreen(save: Save, here: Place, onTeleport: (Place) -> Unit, onDestination: (Int) -> Unit,
              /** Open on this Location's card, with [glowScene]'s Teleport button glowing (the Stay-here lesson). */
              focus: Loc? = null, glowScene: String? = null,
              /** Towns connected since the last visit (Connection.link): all the roads out of each one light up at once, as a short
               *  cinematic on the starry sky (Raphael, 2026-12-16 and 2026-12-26). */
              cinematic: List<Loc> = emptyList(), onCinematicDone: () -> Unit = {},
              /** The last constellation of the town Gogo is in, from the panel that says it waits. */
              onLast: (Loc) -> Unit = {},
              /** A window sits in the top left corner: the view switch makes room for it (windows never overlap). */
              lesson: Boolean = false, onPick: () -> Unit = {}, onClose: () -> Unit) {
    /** Two views (Raphael, 2026-12-14): the painted map, or only the ley lines on a starry sky. */
    var starry by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var art by remember { mutableStateOf<Pair<ImageBitmap, ImageBitmap>?>(null) }
    LaunchedEffect(Unit) {
        art = withContext(Dispatchers.IO) { loadAssetBitmap(ctx, "map/map.webp") to loadAssetBitmap(ctx, "map/map_fog.webp") }
    }
    // Town medallions (Raphael, 2026-12-16): assets/map/towns/<Location id>.webp replace the painted star where they exist.
    var towns by remember { mutableStateOf<Map<Int, ImageBitmap>>(emptyMap()) }
    LaunchedEffect(Unit) {
        towns = withContext(Dispatchers.IO) {
            val have = ctx.assets.list("map/towns")?.toSet() ?: emptySet()
            (1..24).mapNotNull { id -> "$id.webp".takeIf { it in have }?.let { id to loadAssetBitmap(ctx, "map/towns/$it") } }.toMap()
        }
    }
    // Cinematic state: which town's roads are growing (-1 = none / finished) and how far (0..1), how many of the towns at
    // their ends have popped in, plus the fade back to the painted map.
    var cineIdx by remember { mutableStateOf(if (cinematic.isEmpty()) -1 else 0) }
    val cineGrow = remember { androidx.compose.animation.core.Animatable(0f) }
    val cinePops = remember { List(8) { androidx.compose.animation.core.Animatable(0f) } }
    val cineFade = remember { androidx.compose.animation.core.Animatable(1f) }
    var cineSkip by remember { mutableStateOf(false) }
    val view = androidx.compose.ui.platform.LocalView.current
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val s0 = System.nanoTime(); while (true) withFrameNanos { t = (it - s0) / 1e9f } }
    val reached = World.open(save)
    val roads = remember { Connection.roads(save) }
    // The cinematic: what was lit before it, then each newly connected town with the roads it lights.
    val cineRoads = remember {
        val lit = Connection.roads(save, skip = cinematic.map { it.id }.toSet()).toMutableList()
        val before = lit.toList()
        fun same(p: Pair<Loc, Loc>, q: Pair<Loc, Loc>) = (p.first == q.first && p.second == q.second) || (p.first == q.second && p.second == q.first)
        val groups = cinematic.map { l -> l to World.neighbours(l).map { l to it }.filter { r -> lit.none { same(it, r) } }.also { lit += it } }.filter { it.second.isNotEmpty() }
        before to groups
    }
    // Towns that show up only when their road arrives: nothing led to them before.
    val fresh = remember {
        val (before, groups) = cineRoads
        val old = before.flatMap { listOf(it.first, it.second) } + groups.map { it.first } + World.HOME
        groups.flatMap { g -> g.second.map { it.second } }.distinct().filter { it !in old }
    }
    val hereLoc = World.locOf(here) ?: World.HOME
    /** The towns this town's bar will open: greyed on the map, with a dotted road. */
    val ahead = if (save.tutorial >= Tutorial.DONE) Connection.ahead(save, hereLoc) else emptyList()
    var selected by remember { mutableStateOf<Loc?>(focus) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val measurer = rememberTextMeasurer()
    val gogoHead = remember { SpriteBank.frames(ctx, Anim.IDLE).firstOrNull() }
    BackHandler(enabled = selected != null) { selected = null }
    BackHandler(enabled = selected == null) { onClose() }

    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF1B1410)).pointerInput(Unit) { detectTapGestures { } }) {
        val screen = with(LocalDensity.current) { Size(maxWidth.toPx(), maxHeight.toPx()) }
        val ml = remember(screen) { MapLayout(screen) }
        val k = ml.scale
        val a = art
        if (a == null) {
            Text("Unrolling the map…", color = HudCream, fontFamily = Cormorant, fontSize = 20.sp, modifier = Modifier.align(Alignment.Center))
        } else {
            val (map, fog) = a
            fun clampOff(o: Offset, s: Float) = Offset(o.x.coerceIn(screen.width * (1 - s), 0f), o.y.coerceIn(screen.height * (1 - s), 0f))
            // The window that says which towns opened sits in the top left corner: their roads are framed to its right, so none
            // of the towns to pick from hides under it (emulator, 2026-12-26: Mouhtsue did).
            val free = if (cinematic.isEmpty()) 0f else with(LocalDensity.current) { 262.dp.toPx() }
            val mid = Offset((free + screen.width) / 2f, screen.height / 2f)
            LaunchedEffect(screen) {
                // Open on the town she is in and the towns its bar will open.
                val pts = (listOf(hereLoc) + ahead).map { ml.o(it.pos) }
                val minX = pts.minOf { it.x }; val maxX = pts.maxOf { it.x }; val minY = pts.minOf { it.y }; val maxY = pts.maxOf { it.y }
                val z = min((screen.width - free) * 0.62f / (maxX - minX).coerceAtLeast(1f), screen.height * 0.5f / (maxY - minY).coerceAtLeast(1f)).coerceIn(1.3f, 2.2f)
                pan = clampOff(mid - Offset((minX + maxX) / 2f, (minY + maxY) / 2f) * z, z)
                zoom = z
            }
            // The cinematic: for each newly connected town, frame all its new roads, grow them together, then pop the towns at
            // their ends one by one, each with a higher chime and a light buzz; then fade to the painted map.
            LaunchedEffect(art, screen, cineSkip) {
                if (cinematic.isEmpty()) return@LaunchedEffect
                if (cineSkip) { cineIdx = -1; cineFade.animateTo(0f, androidx.compose.animation.core.tween(500)); onCinematicDone(); return@LaunchedEffect }
                val groups = cineRoads.second
                if (groups.isEmpty()) { cineIdx = -1; cineFade.snapTo(0f); onCinematicDone(); return@LaunchedEffect }
                val fast = groups.size > 1
                kotlinx.coroutines.delay(150)
                for ((i, g) in groups.withIndex()) {
                    cineIdx = i; cineGrow.snapTo(0f); cinePops.forEach { it.snapTo(0f) }
                    val full = g.second.flatMap { (a, b) -> route(ml, a.id, b.id, 1f) }
                    val minX = full.minOf { it.x }; val maxX = full.maxOf { it.x }
                    val minY = full.minOf { it.y }; val maxY = full.maxOf { it.y }
                    val z = min((screen.width - free) / (maxX - minX).coerceAtLeast(40f * k), screen.height / (maxY - minY).coerceAtLeast(40f * k)).times(0.6f).coerceIn(1.3f, 6f)
                    pan = clampOff(mid - Offset((minX + maxX) / 2f, (minY + maxY) / 2f) * z, z)
                    zoom = z
                    if (!fast) kotlinx.coroutines.delay(350)
                    Sfx.play(R.raw.sfx_whoosh, 0.45f); Haptic.buzz(ctx, 25, 90, 25, 90, 40)
                    cineGrow.animateTo(1f, androidx.compose.animation.core.tween(if (fast) 1_200 else 2_600, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                    g.second.forEachIndexed { n, _ ->
                        Sfx.play(R.raw.sfx_found, 0.7f, 1f + 0.14f * n); Haptic.tap(view)
                        cinePops.getOrNull(n)?.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.45f, stiffness = 520f))
                    }
                    kotlinx.coroutines.delay(if (fast) 250 else 700)
                }
                cineIdx = -1
                cineFade.animateTo(0f, androidx.compose.animation.core.tween(900))
                onCinematicDone()
            }
            Box(Modifier.fillMaxSize().pointerInput(screen) {
                detectTransformGestures { centroid, p, z, _ ->
                    val ns = (zoom * z).coerceIn(1f, MAX_ZOOM)
                    pan = clampOff(centroid - (centroid - pan) * (ns / zoom) + p, ns)
                    zoom = ns
                }
            }) {
                Box(Modifier.fillMaxSize().graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = zoom; scaleY = zoom
                    translationX = pan.x; translationY = pan.y
                }) {
                    Canvas(Modifier.fillMaxSize().pointerInput(reached, ahead) {
                        detectTapGestures { p ->
                            val cands = reached + ahead
                            val hit = cands.minByOrNull { hypot(ml.o(it.pos).x - p.x, ml.o(it.pos).y - p.y) }
                            selected = hit?.takeIf { hypot(ml.o(it.pos).x - p.x, ml.o(it.pos).y - p.y) < 60f * k + 30f }
                            if (selected != null) onPick()
                        }
                    }) {
                        if (starry) {
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1030), Color(0xFF1E1846))))
                            for (i in 0 until 160) {
                                val sx = ((i * 211.7f + 37f) % 1000f) / 1000f * size.width
                                val sy = ((i * 97.3f + 11f) % 1000f) / 1000f * size.height
                                drawCircle(Color.White.copy(alpha = 0.25f + 0.5f * (0.5f + 0.5f * sin(t * (1f + i % 5 * 0.3f) + i))), 1f + (i % 3), Offset(sx, sy))
                            }
                        } else drawImage(map, IntOffset.Zero, IntSize(map.width, map.height), IntOffset(ml.dx.roundToInt(), ml.dy.roundToInt()),
                            IntSize((Atlas.MAP_W * k).roundToInt(), (Atlas.MAP_H * k).roundToInt()), filterQuality = FilterQuality.High)
                    }
                    // Fog, with holes around open Locations and along the lit roads.
                    if (!starry) Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                        drawImage(fog, IntOffset.Zero, IntSize(fog.width, fog.height), IntOffset(ml.dx.roundToInt(), ml.dy.roundToInt()),
                            IntSize((Atlas.MAP_W * k).roundToInt(), (Atlas.MAP_H * k).roundToInt()), filterQuality = FilterQuality.Low)
                        fun clear(c: Offset, r: Float, strength: Float = 1f) = drawCircle(
                            Brush.radialGradient(0.45f to Color.Black.copy(alpha = strength), 1f to Color.Transparent, center = c, radius = r),
                            r, c, blendMode = BlendMode.DstOut)
                        reached.forEach { clear(ml.o(it.pos), 210f * k) }
                        roads.forEach { (a, b) -> route(ml, a.id, b.id, 1f).forEach { clear(it, 90f * k, 0.8f) } }
                        ahead.forEach { b -> route(ml, hereLoc.id, b.id, 1f).forEach { clear(it, 60f * k, 0.4f) } }
                        // A Location still in the fog stays fogged, even next to an open one.
                        World.locations.filter { it !in reached }.forEach { l ->
                            val c = ml.o(l.pos)
                            listOf(120f to 0.35f, 95f to 0.6f, 70f to 1f).forEach { (r, al) ->
                                clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r * k)) }) {
                                    drawImage(fog, IntOffset.Zero, IntSize(fog.width, fog.height), IntOffset(ml.dx.roundToInt(), ml.dy.roundToInt()),
                                        IntSize((Atlas.MAP_W * k).roundToInt(), (Atlas.MAP_H * k).roundToInt()), alpha = al, filterQuality = FilterQuality.Low)
                                }
                            }
                        }
                    }
                    Canvas(Modifier.fillMaxSize()) {
                        val pulse = 0.5f + 0.5f * sin(t * 2.2f)
                        roads.forEach { (a, b) ->
                            val pts = route(ml, a.id, b.id, 1f)
                            leyLine(pts, k, pulse, zoom); fireflies(pts, t, a.id * 31 + b.id, k, zoom)
                        }
                        // The towns this town's bar will open: a dotted road, and the town greyed with a "?".
                        ahead.forEach { b ->
                            roadAhead(route(ml, hereLoc.id, b.id, 1f), k, zoom, t)
                            val c = ml.o(b.pos)
                            scale(1f / zoom, c) {
                                towns[b.id]?.let { townIcon(it, c, townR(k, zoom), dim = true) }
                                drawCircle(Color(0xFF6E5A46).copy(alpha = 0.8f), 26f * k, c, style = Stroke(4f * k))
                                val q = measurer.measure("?", TextStyle(color = Color(0xFF6E5A46), fontSize = 22.sp, fontWeight = FontWeight.Bold))
                                drawText(q, topLeft = Offset(c.x - q.size.width / 2f, c.y - q.size.height / 2f))
                            }
                        }
                        reached.forEach { l ->
                            val c = ml.o(l.pos)
                            scale(1f / zoom, c) {
                                drawCircle(Brush.radialGradient(listOf(RingGold.copy(alpha = 0.35f), Color.Transparent), c, 60f * k), 60f * k, c, blendMode = BlendMode.Screen)
                                val icon = towns[l.id]
                                val ir = if (icon != null) townR(k, zoom) else 27f * k
                                if (icon != null) townIcon(icon, c, ir) else drawCircle(RingGold, 27f * k, c, style = Stroke(6f * k))
                                if (SHOW_WALK_DESTINATION && save.destination == l.id) drawCircle(RingGold.copy(alpha = 0.4f + 0.6f * pulse), ir + 11f * k, c, style = Stroke(3f * k))
                                val label = measurer.measure(l.name, TextStyle(color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp))
                                val lx = c.x - label.size.width / 2f
                                val ly = if (l.id == World.HOME.id) c.y + ir + 5f * k else c.y - ir - 5f * k - label.size.height - 4f
                                drawRoundRect(HudBrown.copy(alpha = 0.8f), Offset(lx - 8f, ly - 2f), Size(label.size.width + 16f, label.size.height + 4f),
                                    androidx.compose.ui.geometry.CornerRadius(10f, 10f))
                                drawText(label, topLeft = Offset(lx, ly))
                            }
                        }
                        // Gogo's head on the Location she is in.
                        if (gogoHead != null) {
                            val c0 = ml.o(hereLoc.pos)
                            val badge = hereLoc.id in towns  // on a medallion her head sits on its upper right, so the town stays readable
                            val r = if (badge) 17f * k else 24f * k
                            val off = if (badge) townR(k, zoom) * 0.72f / zoom else 0f
                            val center = Offset(c0.x + off, c0.y - off + 3f * k * sin(t * 2f) / zoom)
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
                    if (cinematic.isNotEmpty() && (cineIdx >= 0 || cineFade.value > 0f)) Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
                        // Tap to skip: jump to the end, the map fades back in.
                        detectTapGestures { cineSkip = true }
                    }) {
                        val a = if (cineIdx < 0) cineFade.value else 1f
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1030), Color(0xFF1E1846))), alpha = a)
                        for (i in 0 until 160) {
                            val sx = ((i * 211.7f + 37f) % 1000f) / 1000f * size.width
                            val sy = ((i * 97.3f + 11f) % 1000f) / 1000f * size.height
                            drawCircle(Color.White.copy(alpha = a * (0.25f + 0.5f * (0.5f + 0.5f * sin(t * (1f + i % 5 * 0.3f) + i)))), (1f + (i % 3)) / zoom, Offset(sx, sy))
                        }
                        val (before, groups) = cineRoads
                        val cur = groups.getOrNull(cineIdx)
                        val pulse = 0.5f + 0.5f * sin(t * 2.2f)
                        // Roads and towns that were there already.
                        val lit = before + (if (cineIdx < 0) groups else groups.take(cineIdx)).flatMap { it.second }
                        lit.forEach { (a, b) ->
                            val pts = route(ml, a.id, b.id, 1f)
                            leyLine(pts, k, pulse, zoom); fireflies(pts, t, a.id * 31 + b.id, k, zoom)
                        }
                        // Every road out of the town, growing together.
                        cur?.second?.forEach { (a, b) ->
                            val pts = route(ml, a.id, b.id, cineGrow.value.coerceAtLeast(0.02f))
                            leyLine(pts, k, pulse, zoom)
                            val tip = pts.last(); val tr = (19f + 6f * pulse) * k / zoom
                            if (cineGrow.value < 1f) drawCircle(Brush.radialGradient(listOf(LeyCore, Ley, Ley.copy(alpha = 0f)), tip, tr), tr, tip)
                            else fireflies(pts, t, a.id * 31 + b.id, k, zoom)
                        }
                        // The town they leave from glows.
                        if (cur != null && cineGrow.value < 1f) {
                            val c = ml.o(cur.first.pos); val r = (70f + 26f * pulse) * k
                            scale(1f / zoom, c) { drawCircle(Brush.radialGradient(listOf(LeyCore.copy(alpha = 0.7f), Ley.copy(alpha = 0.35f), Color.Transparent), c, r * 1.6f), r * 1.6f, c) }
                        }
                        val laterFresh = fresh.filter { f -> cineIdx >= 0 && groups.drop(cineIdx + 1).any { g -> g.second.any { it.second == f } } && lit.none { it.second == f || it.first == f } }
                        reached.filter { it !in laterFresh }.forEach { l ->
                            val n = cur?.second?.indexOfFirst { it.second == l } ?: -1
                            val s = if (n < 0) 1f else if (l in fresh && lit.none { it.second == l || it.first == l }) cinePops.getOrNull(n)?.value?.coerceAtLeast(0f) ?: 1f
                                else 1f + 0.18f * sin((cinePops.getOrNull(n)?.value ?: 0f).coerceIn(0f, 1f) * Math.PI.toFloat())
                            if (s <= 0.01f) return@forEach
                            val c = ml.o(l.pos)
                            scale(s / zoom, c) {
                                drawCircle(Brush.radialGradient(listOf(RingGold.copy(alpha = 0.35f), Color.Transparent), c, 60f * k), 60f * k, c, blendMode = BlendMode.Screen)
                                val icon = towns[l.id]
                                val ir = if (icon != null) townR(k, zoom) else 27f * k
                                if (icon != null) townIcon(icon, c, ir) else drawCircle(RingGold, 27f * k, c, style = Stroke(6f * k))
                                val label = measurer.measure(l.name, TextStyle(color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp))
                                val lx = c.x - label.size.width / 2f; val ly = c.y - ir - 5f * k - label.size.height - 4f
                                drawRoundRect(HudBrown.copy(alpha = 0.8f), Offset(lx - 8f, ly - 2f), Size(label.size.width + 16f, label.size.height + 4f),
                                    androidx.compose.ui.geometry.CornerRadius(10f, 10f))
                                drawText(label, topLeft = Offset(lx, ly))
                            }
                        }
                    }
                }
            }
        }
        if (cineIdx >= 0) return@BoxWithConstraints
        Text(if (starry) "Ley Lines" else "World Map", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopStart).safe().padding(14.dp).clip(RoundedCornerShape(12.dp))
                .background(HudBrown.copy(alpha = 0.88f)).padding(horizontal = 14.dp, vertical = 4.dp))
        Text("✕", color = HudCream, fontSize = 24.sp, modifier = Modifier.align(Alignment.TopEnd).safe().padding(top = 12.dp, end = 14.dp)
            .clip(RoundedCornerShape(20.dp)).background(HudBrown.copy(alpha = 0.85f)).clickable(onClick = onClose)
            .padding(horizontal = 12.dp, vertical = 4.dp))
        // The two views.
        if (!lesson) Text(if (starry) "Show the map" else "Show only the Ley Lines", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
            fontSize = 16.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp).clip(RoundedCornerShape(16.dp))
                .background(HudParch).border(2.dp, HudGoldLine, RoundedCornerShape(16.dp)).clickable(onClick = debounced({ starry = !starry }, 250L))
                .padding(horizontal = 14.dp, vertical = 4.dp))
        // The bar of the town she is in, bottom left (Connection.kt); once it is connected, what to do next.
        Column(Modifier.align(Alignment.BottomStart).safe().padding(14.dp).widthIn(max = 260.dp).clip(RoundedCornerShape(12.dp))
            .background(HudBrown.copy(alpha = 0.88f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
            @Composable fun line(text: String) = Text(rich(text, HudCream), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 18.sp)
            when {
                !Connection.linked(save, hereLoc) && !Connection.ready(save, hereLoc) -> {
                    val n = Connection.done(save, hereLoc); val m = Connection.total(hereLoc)
                    line((if (ahead.isEmpty()) "**${hereLoc.name}**: circles to fix" else "**${hereLoc.name}** to the next towns") + "  $n/$m")
                    Spacer(Modifier.height(4.dp))
                    StepBar(n.toFloat(), m, Modifier.width(220.dp))
                    Spacer(Modifier.height(4.dp))
                    line("Clean each place, pull out its crystal and fix its circle.")
                }
                Connection.ready(save, hereLoc) -> {
                    line("**${hereLoc.name}** is ready!")
                    Text("→ Draw the last constellation", color = CallInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp).clip(RoundedCornerShape(10.dp)).background(Kit.Ink)
                            .border(1.5.dp, CallInk, RoundedCornerShape(10.dp)).clickable(onClick = debounced({ onLast(hereLoc) })).padding(horizontal = 10.dp, vertical = 5.dp))
                }
                World.townsWaiting(save) -> line("**New towns are open!**\nFill their bars to reach more towns.")
                reached.any { Connection.ready(save, it) } -> line("One last constellation to draw in **${reached.first { Connection.ready(save, it) }.name}**!")
                else -> line("Every town on the map is restored. More towns are coming soon!")
            }
        }
        // The town card stays right of that panel and under the ✕ and the view switch: it covered the ✕ on a 360 dp tall
        // phone and the Ley panel on a 640 dp wide one (review 2026-12-16).
        selected?.let { l -> LocationCard(save, l, l in reached, here, onTeleport, onDestination, glowScene,
            Modifier.align(Alignment.BottomEnd).safe().padding(10.dp).width(400.dp.coerceAtMost(maxWidth - 300.dp).coerceAtLeast(320.dp))
                .heightIn(max = (maxHeight - 66.dp).coerceIn(200.dp, 330.dp))) }
    }
}

/** A small copy of a place's painting for the map card (1/8 size, cached). */
private val thumbs = HashMap<String, ImageBitmap>()
private fun thumb(ctx: android.content.Context, p: Place): ImageBitmap? = thumbs[p.id] ?: runCatching {
    ctx.assets.open(p.tiles.first()).use { s ->
        android.graphics.BitmapFactory.decodeStream(s, null, android.graphics.BitmapFactory.Options().apply { inSampleSize = 8 })!!.asImageBitmap()
    }
}.getOrNull()?.also { thumbs[p.id] = it }

private fun viewImage(ctx: android.content.Context, name: String): ImageBitmap? = thumbs[name] ?: runCatching {
    ctx.assets.open("places/$name.webp").use { st ->
        android.graphics.BitmapFactory.decodeStream(st, null, android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 })!!.asImageBitmap()
    }
}.getOrNull()?.also { thumbs[name] = it }

@Composable
private fun LocationCard(save: Save, l: Loc, open: Boolean, here: Place, onTeleport: (Place) -> Unit, onDestination: (Int) -> Unit, glowScene: String?, modifier: Modifier) {
    val ctx = LocalContext.current
    // On a small phone the card is 340 dp wide: smaller pictures, or the names break in the middle of a word (emulator, 2026-12-26).
    val small = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 760
    // The card's text scrolls; its button stays on the frame (WINDOW RULE, Scroll.kt).
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xF52A1638))
        .border(2.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(12.dp)) {
    ScrollBody {
        Text(l.name, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        // I9 (review 2026-12-24): the story says Kamon, the map says Kamouhnarimon. Gogo says once that they are the same town.
        if (l.id == World.HOME.id) Text(rich("My village, **Kamon**. Kamouhnarimon is my nickname for it."), fontSize = 15.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
        // The home town's view (Raphael's painting, 2026-12-15: Kamouhnarimon with Amasu's observatory on the hill).
        if (l == World.locations.first()) {
            // Under ash until every Scene of the town is restored; then the clean view fades in once (Raphael, 2026-12-15).
            val restored = World.restored(save, l)
            val seen = remember { save.p.getBoolean("homeViewClean", false) }
            val clean = remember { viewImage(ctx, "kamouhnarimon_view") }
            val ash = remember { viewImage(ctx, "kamouhnarimon_view_ash") }
            val reveal = remember { androidx.compose.animation.core.Animatable(if (restored && seen) 1f else 0f) }
            LaunchedEffect(restored) {
                if (restored && !seen) { kotlinx.coroutines.delay(500); reveal.animateTo(1f, androidx.compose.animation.core.tween(1800)); save.p.edit().putBoolean("homeViewClean", true).apply() }
            }
            Box(Modifier.fillMaxWidth().height(160.dp).padding(vertical = 4.dp).clip(RoundedCornerShape(10.dp))) {
                if (ash != null && reveal.value < 1f) androidx.compose.foundation.Image(ash, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                if (clean != null && reveal.value > 0f) androidx.compose.foundation.Image(clean, null, Modifier.fillMaxSize().alpha(reveal.value), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            }
        }
        if (!open) {
            // Which town opens it: its neighbours, once their bar is full (Connection.kt).
            val by = World.neighbours(l).map { "**${it.name}**" }
            val lines = "Still in the fog. To get there, fill the **bar** in " + (if (by.size == 1) by[0] else by.dropLast(1).joinToString(", ") + " or " + by.last()) + "."
            Text(rich(lines), fontSize = 15.sp)
            return@ScrollBody
        }
        Text(rich("Places to visit here. Teleporting is **free**!"), fontSize = 15.sp)
        // How far this town's bar is, while it still leads somewhere.
        if (save.tutorial >= Tutorial.DONE && !Connection.linked(save, l)) Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            StepBar(Connection.done(save, l).toFloat(), Connection.total(l), Modifier.width(if (small) 116.dp else 150.dp))
            Spacer(Modifier.width(8.dp))
            Text(rich("**${Connection.done(save, l)}/${Connection.total(l)}**" + (if (Connection.ahead(save, l).isEmpty()) "" else " to the next towns")), fontSize = 15.sp)
        }
        Spacer(Modifier.height(6.dp))
        l.scenes.forEach { sd ->
            val isOpen = save.sceneOpen(sd.place.id)
            val isHere = sd.place.id == here.id
            val sensed = isOpen && !save.circleDone(sd.place.id) && Game.sensable(save).any { it.place.id == sd.place.id }
            val waits = save.tutorial >= Tutorial.DONE && save.needsCharge(sd.place.id)
            val opener = World.locations.flatMap { it.scenes }.firstOrNull { it.opens == sd.place.id }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                val img = remember(sd.place.id) { thumb(ctx, sd.place) }
                Box(Modifier.width(if (small) 54.dp else 96.dp).height(54.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF3B2A20)), contentAlignment = Alignment.Center) {
                    if (img != null) androidx.compose.foundation.Image(img, null, Modifier.fillMaxSize().alpha(if (isOpen) 1f else 0.25f),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                    if (!isOpen) Text("🔒", fontSize = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (isOpen) sd.place.name else "Locked place", color = Parch.Ink.copy(alpha = if (isOpen) 1f else 0.6f),
                        fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    when {
                        // "restored", the word the lessons use for a place whose runes are drawn (review 2026-12-16).
                        !isOpen && opener != null -> Text(rich("Opens when " + Tutorial.bold(opener.place).replaceFirst("The ", "the ") + " is restored."), fontSize = 15.sp, lineHeight = 18.sp)
                        // Still under its cover: it must be cleaned before its circle can wake (review 2026-12-25).
                        sensed && Clean.needed(save, sd.place.id) -> Text(rich("Covered in **${Clean.word(sd.place)}**. Let's clean it!"), fontSize = 15.sp, lineHeight = 18.sp)
                        sensed -> Text("Let's fix its magic circle!", color = CrystalRed, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        waits -> Text(rich("**Magic circle** ${100 * save.charge(sd.place.id) / World.charge(sd.place.id).coerceAtLeast(1)}%: " +
                            if (isHere) "**Study** or walk here to fix it." else "teleport there, then **Study** or walk."), fontSize = 15.sp, lineHeight = 18.sp)
                        // The big circle works, a small one does not yet (SmallCircle.kt).
                        isOpen && save.tutorial >= Tutorial.DONE && !World.restored(save, l) && l.scenes.size == 1 ->
                            Text("There's still a circle to fix!", color = CrystalRed, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        isHere -> Text("I'm here", color = CallInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
                if (isOpen && !isHere) ScrollButton("Teleport", main = true, glow = sd.place.id == glowScene) { onTeleport(sd.place) }
            }
        }
    }
        // Hidden (review 2026-12-25, set aside): walks find things in the town Gogo is in (Game.walkTarget).
        val isDest = Game.walkTarget(save).id == l.id
        if (SHOW_WALK_DESTINATION && open) WindowButtons(Modifier.padding(top = 0.dp)) {
            ScrollButton(if (isDest) "Your Walks go here ✓" else "Send my Walks here", main = !isDest) { onDestination(l.id) }
        }
    }
}
