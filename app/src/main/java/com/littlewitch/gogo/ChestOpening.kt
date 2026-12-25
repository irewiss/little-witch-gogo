package com.littlewitch.gogo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The Critter Pen lives inside Gogo's magic chest (Raphael, 2026-12-19): a red lacquer box, two shoe boxes big,
 * that holds a whole tiny city. Every visit to the Pen opens the chest first.
 *
 * Beat sheet (first time ~1.25 s, afterwards ~0.65 s, a tap skips to the fade):
 *  1. anticipation: the closed chest pops in and knocks twice (two latch clicks, two light ticks), a gold seam pulses;
 *  2. half open: quick flash, a whoosh, light pours out of the seam;
 *  3. open: flash, sparkle burst, the city lights up (windows surge then settle into a flicker), stars twinkle,
 *     sfx_wake + a firm buzz (the payoff);
 *  4. dive: a fast zoom into the city (towards the red bridges: the Pen's spot in the city is still open),
 *     the Pen appears underneath and the chest fades away.
 *
 * Art: assets/chest/chest_{closed,half,open}.webp, keyed from Raphael's three magenta paintings and cropped to the
 * same box (1310x956), so they swap without moving. chest_glow.webp = the city's lit windows, blurred, drawn additive.
 * The lights are code on purpose: Raphael removed them from the paintings because image AIs draw light badly.
 */
private object ChestArt {
    /** Lit windows and lanterns in the open painting, as x,y fractions of the chest image (found from its warm pixels). */
    val LAMPS = floatArrayOf(0.822f, 0.256f, 0.623f, 0.645f, 0.559f, 0.570f, 0.632f, 0.649f, 0.619f, 0.638f, 0.412f, 0.730f,
        0.559f, 0.596f, 0.373f, 0.519f, 0.230f, 0.556f, 0.825f, 0.280f, 0.797f, 0.450f, 0.530f, 0.541f, 0.238f, 0.560f,
        0.740f, 0.597f, 0.457f, 0.424f, 0.267f, 0.597f, 0.510f, 0.601f, 0.806f, 0.525f, 0.570f, 0.525f, 0.703f, 0.590f,
        0.268f, 0.608f, 0.547f, 0.585f, 0.104f, 0.648f, 0.741f, 0.647f, 0.529f, 0.482f, 0.202f, 0.490f, 0.210f, 0.523f,
        0.645f, 0.691f, 0.785f, 0.485f, 0.286f, 0.583f)
    /** The brightest stars of the painted sky inside the lid. */
    val STARS = floatArrayOf(0.251f, 0.203f, 0.722f, 0.182f, 0.328f, 0.244f, 0.099f, 0.151f, 0.510f, 0.162f, 0.686f, 0.346f,
        0.608f, 0.218f, 0.364f, 0.179f, 0.573f, 0.333f, 0.109f, 0.115f, 0.678f, 0.292f, 0.139f, 0.130f, 0.644f, 0.362f,
        0.434f, 0.186f, 0.387f, 0.104f, 0.478f, 0.110f, 0.671f, 0.229f, 0.204f, 0.312f, 0.113f, 0.348f, 0.389f, 0.226f,
        0.370f, 0.287f, 0.339f, 0.353f)
    /** Where the zoom dives: the foot of the castle, where the Pen sits (Raphael, 2026-12-20). */
    val DIVE = Offset(0.68f, 0.37f)
    /** The seam between lid and box in the half-open painting (y), and its left/right ends (x). */
    const val SEAM_Y = 0.70f
    const val SEAM_L = 0.16f
    const val SEAM_R = 0.92f
}

/** The Pen, opened through the chest. The Pen itself is composed only once the dive starts, so its own moments wait. */
@Composable
fun PenThroughChest(save: Save, ver: Int, onChanged: () -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val first = remember { !save.p.getBoolean("g_chestopen", false) }
    // Once, its lock comes first: a crown of stars (the Northern Crown) to light. Saves that opened the chest before the lock
    // existed meet it once too (Raphael, 2026-12-24: "the chest is now opening thanks to a constellation game").
    val lockSky = remember { if (!save.p.getBoolean("g_chestlock", false)) Skies.chest(ctx) else null }
    var locked by remember { mutableStateOf(lockSky != null) }
    // I11 (review 2026-12-24): on the first visit Gogo says what the chest is before its lock, not after it.
    val preTalk = remember { if (first && lockSky != null) Dialogue.block(ctx, "chest_before_lock") else emptyList() }
    var preDone by remember { mutableStateOf(preTalk.isEmpty()) }
    var showPen by remember { mutableStateOf(false) }
    var opening by remember { mutableStateOf(true) }
    Box(Modifier.fillMaxSize()) {
        if (!preDone) DialogueScreen(preTalk, null, see = true, vnFaces = CHEST_FACES) { preDone = true }
        else if (locked && lockSky != null) StarCircle(lockSky, onClose = onClose,
            intro = listOf("The chest is shut by a **crown of stars**.", "→ Light every star to open it!")) {
            save.p.edit().putBoolean("g_chestlock", true).apply()
            locked = false
        } else {
            if (showPen) PenScreen(save, ver, onChanged, onClose)
            if (opening) ChestOpening(long = first, talkBlock = if (preTalk.isNotEmpty()) "chest_open_first" else "chest_intro", onReveal = { showPen = true }) {
                opening = false
                if (first) save.p.edit().putBoolean("g_chestopen", true).apply()
            }
        }
    }
}

@Composable
fun ChestOpening(long: Boolean, talkBlock: String = "chest_intro", onReveal: () -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var art by remember { mutableStateOf<List<ImageBitmap>?>(null) }
    // One clock in "long version" milliseconds; the short version plays it twice as fast.
    val k = if (long) 1f else 0.5f
    val total = 1250f
    val reveal = 820f
    val clock = remember { Animatable(0f) }
    var finished by remember { mutableStateOf(false) }
    fun finish() { if (!finished) { finished = true; onDone() } }

    // First visit: the chest stays open while Gogo introduces it, then the dive goes on.
    val talk = remember { if (long) Dialogue.block(ctx, talkBlock) else emptyList() }
    var talking by remember { mutableStateOf(false) }
    var talked by remember { mutableStateOf(talk.isEmpty()) }
    // While Gogo talks the clock stands still, but the lights keep flickering on this one.
    var idle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(talking) {
        if (talking) { val t0 = withFrameMillis { it }; while (true) withFrameMillis { idle = (it - t0).toFloat() } }
    }
    LaunchedEffect(Unit) {
        art = withContext(Dispatchers.IO) {
            runCatching { listOf("closed", "half", "open", "glow").map { loadAssetBitmap(ctx, "chest/chest_$it.webp") } }.getOrNull()
        }
        if (art == null) { onReveal(); finish(); return@LaunchedEffect }
        try {
            if (!talked) {
                clock.animateTo(HOLD, tween((HOLD * k).roundToInt(), easing = LinearEasing))
                talking = true
                snapshotFlow { talked }.first { it }
            }
            clock.animateTo(total, tween(((total - clock.value) * k).roundToInt(), easing = LinearEasing))
            finish()
        } catch (_: CancellationException) { }  // a tap took over the clock (or the Pen closed)
    }
    // Sound, touch and the Pen's reveal, fired once each as the clock passes them (anticipation ticks, then the payoff).
    LaunchedEffect(Unit) {
        val cues = listOf(60f to { Sfx.play(R.raw.sfx_creak, 0.6f) },  // lid creak, 6 dB under the Drive file and 0.6 gain (it was loud)
            170f to { Sfx.play(R.raw.sfx_click, 0.55f); Haptic.tick(view) },
            300f to { Sfx.play(R.raw.sfx_click, 0.65f); Haptic.tick(view) },
            400f to { Sfx.play(R.raw.sfx_whoosh, 0.55f) },
            580f to { Sfx.play(R.raw.sfx_wake, 0.8f); Haptic.success(view) },
            830f to { Sfx.play(R.raw.sfx_whoosh, 0.35f) })
        var next = 0; var revealed = false
        snapshotFlow { clock.value }.collect { now ->
            while (next < cues.size && now >= cues[next].first) {
                // A skip jumps past the anticipation: only the payoff plays, not the whole queue at once.
                if (now - cues[next].first < 160f || next == 4) cues[next].second()
                next++
            }
            if (!revealed && now >= reveal) { revealed = true; onReveal() }
        }
    }

    Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
        detectTapGestures {
            if (clock.value < reveal && art != null && talked) scope.launch {
                clock.snapTo(reveal)
                clock.animateTo(total, tween(((total - reveal) * k).roundToInt(), easing = LinearEasing))
                finish()
            }
        }
    }) {
        val a = art ?: run { drawRect(Color(0xFF120A1E)); return@Canvas }
        drawChestScene(a, clock.value, clock.value + idle, total, reveal)
    }
    if (talking && !talked) DialogueScreen(talk, null, see = true, vnFaces = CHEST_FACES) { talking = false; talked = true }
}

private val CHEST_FACES = mapOf("happy" to "gogo_12", "thinking" to "gogo_11")

/** The first visit holds here (chest open, lights settled) while Gogo talks. */
private const val HOLD = 740f

private fun smooth(x: Float): Float { val c = x.coerceIn(0f, 1f); return c * c * (3 - 2 * c) }
private fun ramp(t: Float, from: Float, to: Float) = ((t - from) / (to - from)).coerceIn(0f, 1f)

private fun DrawScope.drawChestScene(a: List<ImageBitmap>, t: Float, live: Float, total: Float, reveal: Float) {
    val (closed, half, open, glow) = a
    val W = size.width; val H = size.height
    // Overlay fades out over the last 400 ms while the Pen shows underneath.
    val out = 1f - smooth(ramp(t, total - 400f, total))
    drawRect(Color(0xFF120A1E).copy(alpha = 0.92f * out))
    if (out <= 0.001f) return

    val ch = min(H * 0.78f, W * 0.62f * closed.height / closed.width)
    val cw = ch * closed.width / closed.height
    val c0 = Offset(W / 2, H * 0.53f)
    val left = c0.x - cw / 2; val top = c0.y - ch / 2
    fun at(fx: Float, fy: Float) = Offset(left + fx * cw, top + fy * ch)

    // Pop in (0-160), knock twice (170, 300), lid up at 400 (half) and 560 (open), dive from 760.
    val pop = smooth(ramp(t, 0f, 160f))
    val knock = { t0: Float -> val x = ramp(t, t0, t0 + 110f); if (x <= 0f || x >= 1f) 0f else sin(x * PI.toFloat()) }
    val rot = 2.2f * knock(170f) - 2.8f * knock(300f)
    val squash = 1f - 0.035f * (knock(170f) + knock(300f))
    val dive = ramp(t, 760f, total - 120f)
    val z = dive * dive * dive   // eases in: slow start, rushing at the end
    val zs = (0.88f + 0.12f * pop) * (1f + 5.5f * z)
    val target = at(ChestArt.DIVE.x, ChestArt.DIVE.y)
    val shift = Offset((W / 2 - target.x) * smooth(dive), (H / 2 - target.y) * smooth(dive))

    val wHalf = smooth(ramp(t, 390f, 470f)) * (1f - smooth(ramp(t, 550f, 630f)))
    val wOpen = smooth(ramp(t, 550f, 630f))
    val wClosed = 1f - smooth(ramp(t, 390f, 470f))
    val alphaIn = pop * out

    withTransform({
        translate(shift.x, shift.y)
        scale(zs, zs * squash, pivot = target.takeIf { dive > 0f } ?: Offset(c0.x, top + ch))
        rotate(rot, Offset(c0.x, top + ch))
    }) {
        // A warm pool on the floor under the chest, brighter once it opens.
        drawOval(Brush.radialGradient(listOf(Color(0xFFFFC96B).copy(alpha = 0.18f + 0.22f * wOpen), Color.Transparent)),
            topLeft = Offset(left - cw * 0.1f, top + ch * 0.82f), size = Size(cw * 1.2f, ch * 0.3f), alpha = alphaIn)

        fun img(b: ImageBitmap, al: Float) {
            if (al <= 0.001f) return
            drawImage(b, IntOffset.Zero, IntSize(b.width, b.height), IntOffset(left.roundToInt(), top.roundToInt()),
                IntSize(cw.roundToInt(), ch.roundToInt()), alpha = al, filterQuality = FilterQuality.Medium)
        }
        img(closed, wClosed * alphaIn)
        img(half, wHalf * alphaIn)
        img(open, wOpen * alphaIn)

        // The closed chest: a thin gold line breathing at the seam (something sleeps inside).
        if (wClosed > 0f) {
            val p = 0.5f + 0.5f * sin(t / 90f)
            val y = top + ch * (ChestArt.SEAM_Y - 0.04f)
            drawLine(Color(0xFFFFE6A0).copy(alpha = (0.25f + 0.35f * p) * wClosed * alphaIn),
                Offset(left + cw * (ChestArt.SEAM_L + 0.05f), y), Offset(left + cw * (ChestArt.SEAM_R - 0.06f), y), strokeWidth = ch * 0.006f)
        }
        // Half open: light pours out of the seam in a wide fan.
        if (wHalf > 0f) {
            val y = top + ch * ChestArt.SEAM_Y
            val cx = left + cw * (ChestArt.SEAM_L + ChestArt.SEAM_R) / 2
            for (i in 0 until 7) {
                val fx = (i - 3) / 3f
                val sx = cx + fx * cw * 0.3f
                val tip = Offset(sx + fx * cw * 0.12f, y - ch * (0.45f + 0.08f * ((i * 37) % 5)))
                drawLine(Brush.linearGradient(listOf(Color(0xFFFFE9A8).copy(alpha = 0.55f * wHalf * out), Color.Transparent),
                    Offset(sx, y), tip), Offset(sx, y), tip, strokeWidth = cw * 0.035f, blendMode = BlendMode.Plus)
            }
            withTransform({ scale(1f, 0.22f, Offset(cx, y)) }) {
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C8).copy(alpha = 0.8f * wHalf * out), Color.Transparent),
                    center = Offset(cx, y), radius = cw * 0.5f), radius = cw * 0.5f, center = Offset(cx, y), blendMode = BlendMode.Plus)
            }
        }
        // Open: the city lights up. Windows surge then settle, each lamp flickers on its own, stars twinkle, motes rise.
        if (wOpen > 0f) {
            val since = t - 560f
            val surge = 1f + 0.9f * (1f - smooth(ramp(since, 40f, 420f))) * smooth(ramp(since, 0f, 60f))
            val breathe = 0.85f + 0.15f * sin(live / 140f)
            drawImage(glow, IntOffset.Zero, IntSize(glow.width, glow.height), IntOffset(left.roundToInt(), top.roundToInt()),
                IntSize(cw.roundToInt(), ch.roundToInt()), alpha = (0.75f * surge * breathe * wOpen * out).coerceAtMost(1f),
                blendMode = BlendMode.Plus, filterQuality = FilterQuality.Low)
            val L = ChestArt.LAMPS
            for (i in 0 until L.size / 2) {
                val p = at(L[2 * i], L[2 * i + 1])
                val on = smooth(ramp(since, 20f + (i % 9) * 22f, 120f + (i % 9) * 22f))   // lights come on in a quick ripple
                val fl = 0.7f + 0.3f * sin(live / (55f + (i % 5) * 13f) + i * 1.7f)
                val r = cw * 0.014f
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD27A).copy(alpha = 0.7f * on * fl * wOpen * out), Color.Transparent),
                    center = p, radius = r), radius = r, center = p, blendMode = BlendMode.Plus)
            }
            val S = ChestArt.STARS
            // Small and soft: the painting already has its stars, this only makes a few of them twinkle (Raphael, 2026-12-20).
            for (i in 0 until minOf(14, S.size / 2)) {
                val p = at(S[2 * i], S[2 * i + 1])
                val tw = 0.5f + 0.5f * sin(live / (70f + (i % 4) * 25f) + i * 2.3f)
                val r = cw * (0.0012f + 0.0018f * tw)
                val col = Color(0xFFF4F0FF).copy(alpha = (0.15f + 0.45f * tw) * wOpen * out)
                // Soft round glow only: no drawn cross sparkles anywhere (Raphael 2026-12-20).
                drawCircle(Brush.radialGradient(listOf(col, Color.Transparent), center = p, radius = r * 2.6f), radius = r * 2.6f, center = p, blendMode = BlendMode.Plus)
                drawCircle(col, radius = r * 0.55f, center = p, blendMode = BlendMode.Plus)
            }
            // Golden motes drifting up out of the city.
            for (i in 0 until 14) {
                val life = (((live - 560f) / 700f) + i * 0.137f) % 1f
                val x0 = 0.2f + 0.6f * ((i * 0.618f) % 1f)
                val p = at(x0 + 0.02f * sin(life * 6f + i), 0.66f - 0.42f * life)
                val al = sin(life * PI.toFloat()) * wOpen * out
                drawCircle(Color(0xFFFFE3A0).copy(alpha = 0.8f * al), radius = cw * 0.004f, center = p, blendMode = BlendMode.Plus)
            }
        }
    }
    // Flashes on each swap hide the small mismatches between the three paintings.
    val flash = maxOf(sin(PI.toFloat() * ramp(t, 380f, 480f)), 1.3f * sin(PI.toFloat() * ramp(t, 545f, 665f))).coerceIn(0f, 1f)
    if (flash > 0f) {
        val fc = Offset(c0.x, top + ch * ChestArt.SEAM_Y)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF4D2).copy(alpha = 0.75f * flash * out), Color.Transparent), center = fc,
            radius = cw * 0.7f), radius = cw * 0.7f, center = fc, blendMode = BlendMode.Plus)
    }
    // Sparkle burst out of the box as it opens.
    val b = ramp(t, 560f, 1000f)
    if (b > 0f && b < 1f) {
        val bc = Offset(c0.x + shift.x, top + ch * 0.5f + shift.y)
        for (i in 0 until 20) {
            val ang = (i / 20f) * 2 * PI.toFloat() + (i % 2) * 0.2f
            val d = cw * (0.1f + 0.55f * b * (if (i % 2 == 0) 1f else 0.7f))
            val p = Offset(bc.x + cos(ang) * d, bc.y + sin(ang) * d * 0.7f)
            val col = if (i % 3 == 0) Color(0xFF7FE8D6) else Color(0xFFFFE08A)
            val rr = cw * 0.006f * (1f - b) + 1.5f
            drawCircle(col.copy(alpha = (1f - b) * out), radius = rr, center = p)
            drawCircle(Brush.radialGradient(listOf(col.copy(alpha = (1f - b) * 0.5f * out), Color.Transparent), p, rr * 2.6f), rr * 2.6f, p)
        }
    }
    // The dive: the screen floods with bright gold as it plunges in (Raphael, 2026-12-20), then the Pen fades in under it.
    val dv = ramp(t, 760f, total - 300f)
    val wash = dv * dv * out
    if (wash > 0f) {
        drawRect(Brush.radialGradient(listOf(Color(0xFFFFF2C4).copy(alpha = wash), Color(0xFFFFC94D).copy(alpha = 0.85f * wash)),
            center = Offset(W / 2, H / 2), radius = maxOf(W, H) * 0.75f))
    }
}

/**
 * The HUD button for the Pen (Raphael, 2026-12-20): the closed chest itself, free-standing, no medallion.
 * Idle: a slow bob, a little lid jiggle every few seconds and a breathing gold seam (brighter while something waits).
 * Pressed: it squashes down. A tap opens the chest (the full opening plays in the Pen panel).
 */
@Composable
fun ChestButton(news: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.86f else 1f, label = "chestPress")
    var tm by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val t0 = withFrameMillis { it }; while (true) withFrameMillis { tm = (it - t0) / 1000f } }
    val img = androidx.compose.ui.res.painterResource(R.drawable.hud_chest)
    androidx.compose.foundation.layout.Column(modifier.clickable(interactionSource = src, indication = null, onClick = debounced(onClick)),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Box {
            Canvas(Modifier.size(118.dp, 51.dp).graphicsLayer {
                // Bob, and a jiggle every 4 s (two quick shakes) that says "something lives in here".
                val cyc = tm % 4f
                val jig = if (cyc > 3.4f) sin((cyc - 3.4f) / 0.6f * 4f * PI.toFloat()) * (1f - (cyc - 3.4f) / 0.6f) else 0f
                translationY = sin(tm * 1.6f) * 2.dp.toPx()
                rotationZ = jig * (if (news) 3f else 1.6f)
                scaleX = press * (1f + 0.02f * jig); scaleY = press * (1f - 0.03f * jig)
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            }) {
                // Shadow on the ground, the chest, then the light leaking from the seam.
                drawOval(Color.Black.copy(alpha = 0.35f), topLeft = Offset(size.width * 0.08f, size.height * 0.86f), size = Size(size.width * 0.84f, size.height * 0.16f))
                with(img) { draw(size) }
                val p = 0.5f + 0.5f * sin(tm * 2.4f)
                val y = size.height * 0.43f
                val a = (if (news) 0.45f + 0.45f * p else 0.2f + 0.25f * p)
                drawLine(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFFE6A0).copy(alpha = a), Color(0xFFFFE6A0).copy(alpha = a), Color.Transparent),
                    startX = size.width * 0.2f, endX = size.width * 0.9f), Offset(size.width * 0.2f, y), Offset(size.width * 0.9f, y),
                    strokeWidth = 2.dp.toPx(), blendMode = BlendMode.Plus)
                drawOval(Brush.radialGradient(listOf(Color(0xFFFFD98A).copy(alpha = a * 0.5f), Color.Transparent), center = Offset(size.width * 0.55f, y),
                    radius = size.width * 0.4f), topLeft = Offset(size.width * 0.15f, y - size.height * 0.25f), size = Size(size.width * 0.8f, size.height * 0.5f),
                    blendMode = BlendMode.Plus)
            }
            if (news) NewDot(Modifier.align(androidx.compose.ui.Alignment.TopEnd).offset(x = (-4).dp, y = (-2).dp))
        }
        androidx.compose.material3.Text("Pen", color = Kit.Cream, fontFamily = Cormorant, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            fontSize = 14.sp, modifier = Modifier.offset(y = (-3).dp))
    }
}
