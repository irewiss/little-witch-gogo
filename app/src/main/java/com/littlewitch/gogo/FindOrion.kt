package com.littlewitch.gogo

import android.content.Context
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.sin

/**
 * The night the player finds Orion (navigators, Raphael 2026-12-28 and 29). Played once, when the Observatory's circle is
 * ready and the player opens it: Gogo gives it her magic, then searches for the constellation the Ley Line is following,
 * and the player sees it before she does. After that the player draws it (StarCircle).
 *
 * RAPHAEL's rule: the mage gives the Ley energy first; then the navigator sees which constellation resonates between the
 * magic circle and the Ley Line under it. The gift shows in FINDING the figure, never in drawing it well: some players need
 * several tries at the puzzle.
 *
 * Gogo FEELS the Ley Line, the player SEES the figure: once the circle has its magic, the hero slowly appears around his
 * stars, faint, and nothing else in the sky does. The rest is the real sky around Orion in winter
 * (assets/stars/winter_sky.txt). His lines light up in gold only when she has felt for the Ley Line and says that it's him. Her lines: find_orion_1 to 3 in gogo.txt.
 */
object FindOrion {
    private const val SEEN = "g_find_orion"

    fun due(save: Save, place: Place) = place.id == Places.OBSERVATORY.id && !save.circleDone(place.id) && !save.p.getBoolean(SEEN, false)
    fun done(save: Save) = save.p.edit().putBoolean(SEEN, true).apply()

    class Star(val x: Float, val y: Float, val mag: Float)
    class WinterSky(val orion: List<Star>, val lines: List<Pair<Int, Int>>, val others: List<Star>)

    fun load(ctx: Context): WinterSky {
        val orion = ArrayList<Star>(); val lines = ArrayList<Pair<Int, Int>>(); val others = ArrayList<Star>()
        ctx.assets.open("stars/winter_sky.txt").bufferedReader().useLines { all ->
            all.forEach { l ->
                val p = l.split(' ')
                when (p[0]) {
                    "O" -> orion += Star(p[1].toFloat(), p[2].toFloat(), p[3].toFloat())
                    "S" -> others += Star(p[1].toFloat(), p[2].toFloat(), p[3].toFloat())
                    "L" -> lines += p[1].toInt() to p[2].toInt()
                }
            }
        }
        return WinterSky(orion, lines, others)
    }

    /** Where Orion's belt stands on screen: right of Gogo's portrait and above the answers, so the player always sees all of him. One degree of sky is 1/[DEGREES] of the height. */
    const val DEGREES = 80f
    fun at(s: Star, size: Size) = Offset(size.width * 0.66f + s.x * size.height / DEGREES, size.height * 0.3f + s.y * size.height / DEGREES)
}

private val StarCream = Color(0xFFFFF4DC)
private val Magic = Color(0xFF3FD8C4)
private val HeroBlue = Color(0xFFBFD8FF)
private val StarGold = Color(0xFFFFC65C)

/** The two stars whose colour the eye can see: Betelgeuse on his shoulder, Rigel at his foot (their order in winter_sky.txt). */
private val TINTS = mapOf(9 to Color(0xFFFFB98A), 11 to Color(0xFFBFD8FF))

private enum class Find { TALK, TAP, SEE, FEEL, YES }

@Composable
fun FindOrionScene(onDone: () -> Unit) = StoryScale { FindOrionPlay(onDone) }

@Composable
private fun FindOrionPlay(onDone: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    var phase by remember { mutableStateOf(Find.TALK) }
    var sky by remember { mutableStateOf<FindOrion.WinterSky?>(null) }
    var art by remember { mutableStateOf<SkyArt.Layers?>(null) }
    val open = remember { Animatable(0f) }    // the sky fades in
    val hero = remember { Animatable(0f) }    // 0..1: the figure only the player sees
    val lit = remember { Animatable(0f) }     // 0..1: Orion's lines light up, from the belt outwards
    var now by remember { mutableLongStateOf(0L) }
    var tapFrom by remember { mutableLongStateOf(0L) }          // when the player was asked to find him
    var misses by remember { mutableIntStateOf(0) }
    var missAt by remember { mutableStateOf<Pair<Offset, Long>?>(null) }
    LaunchedEffect(Unit) { while (true) withFrameMillis { now = it } }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { sky = FindOrion.load(ctx); art = SkyArt.make(ctx, "Ori") }
        open.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
        delay(900)
        hero.animateTo(1f, tween(2600, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(phase) {
        when (phase) {
            Find.TAP -> tapFrom = now
            // She feels for the Ley Line: nothing moves and nobody speaks.
            Find.FEEL -> { delay(2600); phase = Find.YES }
            Find.YES -> {
                Sfx.play(R.raw.sfx_wake, 0.6f)
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                lit.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
            }
            else -> {}
        }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF02030A)).pointerInput(Unit) {
        detectTapGestures { p ->
            val s = sky
            if (phase != Find.TAP || s == null) return@detectTapGestures
            val screen = Size(size.width.toFloat(), size.height.toFloat())
            if (s.orion.any { (FindOrion.at(it, screen) - p).getDistance() < 30.dp.toPx() } || inside(screen, p)) {
                Sfx.play(R.raw.sfx_found, 0.5f); view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                phase = Find.SEE
            } else {
                Sfx.play(R.raw.sfx_tap, 0.4f); misses++; missAt = p to now
            }
        }
    }) {
        Canvas(Modifier.fillMaxSize()) {
            val s = sky ?: return@Canvas
            val a = open.value
            art?.let { drawFar(it, a) }
            s.others.forEach { drawStar(FindOrion.at(it, size), it.mag, a * (1f - 0.35f * lit.value), now, it.x) }
            // The magic she has just given the circle: its light comes up from below, then settles.
            val glow = (0.16f + 0.3f * (4f * a * (1f - a))) * a
            drawRect(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Magic.copy(alpha = glow)), blendMode = BlendMode.Plus)
            // The hero as the player sees him: soft light along his body, his shield and his sword.
            if (hero.value > 0f) s.lines.forEach { (i, j) ->
                val p = FindOrion.at(s.orion[i], size); val q = FindOrion.at(s.orion[j], size)
                val h = hero.value * (0.85f + 0.15f * sin(now / 900f)) * (1f - lit.value)
                drawLine(HeroBlue.copy(alpha = 0.10f * h), p, q, 16.dp.toPx(), StrokeCap.Round, blendMode = BlendMode.Plus)
                drawLine(HeroBlue.copy(alpha = 0.14f * h), p, q, 7.dp.toPx(), StrokeCap.Round, blendMode = BlendMode.Plus)
                drawLine(HeroBlue.copy(alpha = 0.38f * h), p, q, 1.5.dp.toPx(), StrokeCap.Round)
            }
            // His lines, drawn from the belt outwards.
            if (lit.value > 0f) s.lines.forEach { (i, j) ->
                val p = FindOrion.at(s.orion[i], size); val q = FindOrion.at(s.orion[j], size)
                val belt = FindOrion.at(FindOrion.Star(0f, 0f, 0f), size)
                val (from, to) = if ((p - belt).getDistance() <= (q - belt).getDistance()) p to q else q to p
                val start = ((from - belt).getDistance() / (size.height * 0.45f)).coerceAtMost(1f) * 0.6f
                val k = ((lit.value - start) / 0.4f).coerceIn(0f, 1f)
                if (k > 0f) {
                    val end = from + (to - from) * k
                    drawLine(StarGold.copy(alpha = 0.22f * a), from, end, 9.dp.toPx(), StrokeCap.Round, blendMode = BlendMode.Plus)
                    drawLine(StarGold.copy(alpha = 0.9f * a), from, end, 2.dp.toPx(), StrokeCap.Round)
                }
            }
            s.orion.forEachIndexed { i, it -> drawStar(FindOrion.at(it, size), it.mag, a, now, it.x, lit.value, TINTS[i] ?: StarCream) }
            // The wrong star: it answers with a small ripple, nothing is lost.
            missAt?.let { (p, t0) ->
                val k = (now - t0) / 500f
                if (k < 1f) drawCircle(StarCream.copy(alpha = 0.5f * (1f - k)), (8f + 18f * k).dp.toPx(), p, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
            }
            // He is already there to see, so the pointer only comes after 5 seconds or two wrong taps.
            if (phase == Find.TAP && tapFrom > 0L && (now - tapFrom > 5_000 || misses >= 2))
                drawTouchRing(FindOrion.at(FindOrion.Star(0f, -2f, 0f), size), size.height * 0.2f, now)
        }
        when (phase) {
            Find.TALK -> if (open.value > 0.6f) Lines("find_orion_1") { phase = Find.TAP }
            Find.TAP -> Prompt("Tap the hero", Modifier.align(Alignment.TopStart))
            Find.SEE -> Lines("find_orion_2") { phase = Find.FEEL }
            Find.FEEL -> {}
            Find.YES -> Lines("find_orion_3", onDone)
        }
    }
}

/** Her lines over the sky, which stays in view behind them. */
@Composable
private fun Lines(id: String, then: () -> Unit) {
    val ctx = LocalContext.current
    val beats = remember(id) { Dialogue.block(ctx, id) }
    DialogueScreen(beats, null, see = true, onDone = then)
}

/** A tap on his body counts too, between the stars: shoulders to feet. */
private fun inside(size: Size, p: Offset): Boolean {
    val u = size.height / FindOrion.DEGREES
    val belt = FindOrion.at(FindOrion.Star(0f, 0f, 0f), size)
    return p.x in (belt.x - 7f * u)..(belt.x + 7f * u) && p.y in (belt.y - 11f * u)..(belt.y + 13f * u)
}

private fun DrawScope.drawFar(l: SkyArt.Layers, a: Float) {
    val img = l.far
    val h = maxOf(size.height * 1.12f, size.width * img.height / img.width)
    val w = h * img.width / img.height
    drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset(((size.width - w) / 2f).toInt(), ((size.height - h) / 2f).toInt()),
        IntSize(w.toInt(), h.toInt()), alpha = 0.45f * a)
}

private fun DrawScope.drawStar(c: Offset, mag: Float, a: Float, now: Long, seed: Float, lit: Float = 0f, tint: Color = StarCream) {
    val twinkle = 0.88f + 0.12f * sin(now / 620f + seed * 9f)
    val r = ((4f - 0.72f * mag.coerceAtLeast(0f)).coerceAtLeast(0.8f)).dp.toPx() * 0.62f * (1f + 0.35f * lit)
    val glow = r * (3.2f + 1.6f * lit)
    drawCircle(Brush.radialGradient(listOf((if (lit > 0f) StarGold else tint).copy(alpha = (0.3f + 0.25f * lit) * a * twinkle), Color.Transparent), c, glow), glow, c, blendMode = BlendMode.Plus)
    drawCircle(tint.copy(alpha = (0.95f * a * twinkle).coerceIn(0f, 1f)), r, c)
}
