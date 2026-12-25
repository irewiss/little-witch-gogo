package com.littlewitch.gogo

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Haptics in one place. Light tick for taps, a firmer "it worked" for results (game juice: touch, sound, motion together). */
private val Gold = Color(0xFFFFD27A)

object Haptic {
    fun tap(v: View) { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) }
    /** The lightest tick: a counter step, a small "it landed". */
    fun tick(v: View) { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    fun success(v: View) {
        v.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS)
    }
    /** A buzz of [ms] milliseconds, or a pattern (on, off, on...), like the ash scene's buzz (GogoHaptic in AshActivity). */
    fun buzz(ctx: android.content.Context, vararg ms: Long) {
        val m = ms.map { it.coerceIn(0L, 600L) }.take(12)
        if (m.isEmpty()) return
        runCatching {
            val vib = if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(android.os.VibratorManager::class.java).defaultVibrator
                else ctx.getSystemService(android.os.Vibrator::class.java)
            vib.vibrate(android.os.VibrationEffect.createWaveform(longArrayOf(0L) + m.toLongArray(), -1))
        }
    }
    /** One short tick of [ms] milliseconds at [strength] (0..1) where the phone can set it; elsewhere a weaker tick is shorter. */
    fun tick(ctx: android.content.Context, ms: Long, strength: Float = 1f) {
        runCatching {
            val vib = if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(android.os.VibratorManager::class.java).defaultVibrator
                else ctx.getSystemService(android.os.Vibrator::class.java)
            val s = strength.coerceIn(0.05f, 1f)
            val e = if (vib.hasAmplitudeControl()) android.os.VibrationEffect.createOneShot(ms.coerceIn(1L, 600L), (255 * s).toInt().coerceIn(1, 255))
                else android.os.VibrationEffect.createOneShot((ms * (0.4f + 0.6f * s)).toLong().coerceIn(1L, 600L), android.os.VibrationEffect.DEFAULT_AMPLITUDE)
            vib.vibrate(e)
        }
    }
}

/**
 * The "Make" moment. The ingredients swirl into the middle and get used up, a flash and a burst of sparkles,
 * then the result pops in with a bounce and one line says where it went. Tap (or wait) to go on.
 * Timing: 0.55 s gather, then the pop. Anything longer than ~2 s before the result shows starts to feel slow.
 */
// [later]: furniture is built during the next Study or walk (false until those are unlocked: it is made at once).
@Composable
fun MakeReveal(r: Recipe, pouic: Boolean = true, later: Boolean = true, onDone: () -> Unit) {
    val view = LocalView.current
    val done by rememberUpdatedState(onDone)
    val gather = remember { Animatable(0f) }   // 0 -> 1: ingredients fly in
    val burst = remember { Animatable(0f) }    // 0 -> 1: sparkles fly out and fade
    val pop = remember { Animatable(0f) }      // 0 -> 1 with overshoot: the result
    var canClose by remember { mutableStateOf(false) }
    LaunchedEffect(r.id) {
        Sfx.play(R.raw.sfx_whoosh, 0.5f)
        gather.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        Sfx.play(R.raw.sfx_make, 0.8f)
        Haptic.success(view)
        launch { burst.animateTo(1f, tween(900, easing = LinearEasing)) }
        pop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 380f))
        canClose = true
        delay(2_600)
        done()
    }
    // Each ingredient once per unit it costs (at most 8 icons), spread on a circle.
    val icons = remember(r.id) {
        r.cost.flatMap { (k, n) -> List(n.coerceAtMost(3)) { Materials.byId(k)?.icon } }.filterNotNull().take(8)
    }
    val furniture = r.kind == RecipeKind.FURNITURE
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { if (canClose) done() },
        contentAlignment = Alignment.Center) {
        Box(Modifier.offset(y = (-34).dp).size(260.dp), contentAlignment = Alignment.Center) {
            // Soft golden glow that grows as the ingredients gather, then flashes.
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2, size.height / 2)
                val g = gather.value
                val flash = if (burst.value > 0f) (1f - burst.value) else 0f
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE9A8).copy(alpha = 0.25f + 0.35f * g + 0.4f * flash), Color.Transparent),
                    center = c, radius = size.minDimension * (0.25f + 0.2f * g + 0.25f * flash)), center = c,
                    radius = size.minDimension * (0.25f + 0.2f * g + 0.25f * flash))
                // Burst: 16 sparkles, gold and turquoise, flying out and fading.
                val b = burst.value
                if (b > 0f && b < 1f) for (i in 0 until 16) {
                    val a = (i / 16f) * 2 * PI.toFloat() + (i % 2) * 0.2f
                    val d = size.minDimension * (0.12f + 0.42f * b * (if (i % 2 == 0) 1f else 0.75f))
                    val p = Offset(c.x + cos(a) * d, c.y + sin(a) * d)
                    val col = if (i % 3 == 0) Color(0xFF7FE8D6) else Color(0xFFFFE08A)
                    val rr = 7f * (1f - b) + 1.5f
                    drawCircle(col.copy(alpha = 1f - b), radius = rr, center = p)
                    drawCircle(Brush.radialGradient(listOf(col.copy(alpha = (1f - b) * 0.5f), Color.Transparent), p, rr * 2.6f), rr * 2.6f, p)
                }
            }
            // The ingredients: from a ring into the centre, shrinking and spinning, gone at the flash.
            if (gather.value < 1f) icons.forEachIndexed { i, ic ->
                val g = gather.value
                val a = (i.toFloat() / icons.size) * 2 * PI.toFloat() - PI.toFloat() / 2 + g * 2.2f
                val d = 100f * (1f - g)
                Image(painterResource(ic), null, Modifier.size(44.dp)
                    .offset(x = (cos(a) * d).dp, y = (sin(a) * d).dp)
                    .graphicsLayer { val s = 1f - 0.7f * g; scaleX = s; scaleY = s; alpha = 1f - g * 0.6f; rotationZ = g * 200f })
            }
            // The result, with a springy overshoot.
            Image(painterResource(r.icon), r.name, Modifier.size(110.dp).graphicsLayer {
                val s = pop.value; scaleX = s; scaleY = s; alpha = s.coerceIn(0f, 1f)
            })
        }
        Column(Modifier.offset(y = 110.dp).graphicsLayer { alpha = ((pop.value - 0.5f) * 2f).coerceIn(0f, 1f) },
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(rich(if (furniture && later) "I will make the **${r.name}**!" else "**${r.name}** made!", HudCream, Gold),
                fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 24.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(rich(if (furniture && !later) "→ Place it: **Menu → Decorate**."
                else if (furniture) "I build it during your next **Walk** or **Study**.\n→ **Study 1 min**, or wait for your steps to count." else (if (pouic) "Tap me or Pouic to give it, or leave it in the **Pen**." else "Tap me to give it, or leave it in the **Pen**."), HudCream, Gold),
                fontSize = 16.sp, textAlign = TextAlign.Center, modifier = Modifier.width(420.dp))
        }
    }
}


/** Sparkles flying out from the centre of [modifier] once, gold and turquoise. [count] 10 for small news, 20 for big ones. */
@Composable
fun SparkBurst(modifier: Modifier, count: Int = 14, durationMs: Int = 900, onEnd: () -> Unit = {}) {
    val b = remember { Animatable(0f) }
    val end by rememberUpdatedState(onEnd)
    LaunchedEffect(Unit) { b.animateTo(1f, tween(durationMs, easing = LinearEasing)); end() }
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val v = b.value
        if (v <= 0f || v >= 1f) return@Canvas
        // A soft flash first, then the sparkles.
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF1C0).copy(alpha = 0.6f * (1f - v)), Color.Transparent), center = c,
            radius = size.minDimension * (0.2f + 0.3f * v)), radius = size.minDimension * (0.2f + 0.3f * v), center = c)
        for (i in 0 until count) {
            val a = (i.toFloat() / count) * 2 * PI.toFloat() + (i % 2) * 0.2f
            val d = size.minDimension * (0.08f + 0.42f * v * (if (i % 2 == 0) 1f else 0.72f))
            val p = Offset(c.x + cos(a) * d, c.y + sin(a) * d)
            val col = if (i % 3 == 0) Color(0xFF7FE8D6) else Color(0xFFFFE08A)
            val rr = 6f * (1f - v) + 1.5f
            drawCircle(col.copy(alpha = 1f - v), radius = rr, center = p)
            drawCircle(Brush.radialGradient(listOf(col.copy(alpha = (1f - v) * 0.5f), Color.Transparent), p, rr * 2.6f), rr * 2.6f, p)
        }
    }
}

/**
 * The big moment for rare rewards (a Witchcraft level, the daily gift box). Rare things get the loudest feedback:
 * the screen dims, a glow swells, the title lands with a bounce and a burst, sound and a firm buzz together.
 * Tap closes it after a short lock (so the tap that caused it does not skip it); it closes by itself after 3.5 s.
 */
@Composable
fun CelebrateOverlay(title: String, lines: List<String>, icon: Int? = null, sound: Int = R.raw.sfx_spell, onDone: () -> Unit) {
    val view = LocalView.current
    val done by rememberUpdatedState(onDone)
    val swell = remember { Animatable(0f) }
    val pop = remember { Animatable(0f) }
    var burst by remember { mutableStateOf(false) }
    var canClose by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        Sfx.play(R.raw.sfx_whoosh, 0.4f)
        swell.animateTo(1f, tween(420, easing = FastOutSlowInEasing))   // anticipation: the light gathers
        Sfx.play(sound, 0.7f); Sfx.play(R.raw.sfx_found, 0.6f)
        Haptic.success(view)
        burst = true
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 360f))
        delay(300); canClose = true
        delay(3_200); done()
    }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f * swell.value))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { if (canClose) done() },
        contentAlignment = Alignment.Center) {
        Box(Modifier.offset(y = (-30).dp).size(280.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2, size.height / 2)
                val r = size.minDimension * (0.15f + 0.35f * swell.value)
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE9A8).copy(alpha = 0.55f * swell.value), Color.Transparent), center = c, radius = r),
                    radius = r, center = c)
            }
            if (burst) SparkBurst(Modifier.fillMaxSize(), count = 20, durationMs = 1_100)
            if (icon != null) Image(painterResource(icon), null, Modifier.size(110.dp).graphicsLayer {
                val s = pop.value; scaleX = s; scaleY = s; alpha = s.coerceIn(0f, 1f)
            })
        }
        Column(Modifier.offset(y = if (icon != null) 100.dp else 0.dp).graphicsLayer {
                val s = 0.6f + 0.4f * pop.value; scaleX = s; scaleY = s; alpha = pop.value.coerceIn(0f, 1f) },
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(rich(title, HudCream, Gold), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 36.sp, textAlign = TextAlign.Center)
            lines.forEach { Text(rich(it, HudCream, Gold), fontSize = 17.sp, textAlign = TextAlign.Center, modifier = Modifier.width(460.dp)) }
        }
    }
}


/**
 * The piece of furniture Gogo is building, for the HUD chip: its icon rocks gently (work in progress, never still, so
 * the eye reads "something is happening"), a gold ring fills with [frac] (anticipation), and at 1 it bobs and glows.
 */
@Composable
fun BuildingIcon(icon: Int, frac: Float, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "build")
    val rock by t.animateFloat(-7f, 7f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "rock")
    val ready = frac >= 1f
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.minDimension * 0.12f
            drawArc(Color(0x33000000), 0f, 360f, false, style = Stroke(w))
            drawArc(if (ready) Color(0xFF7FE8D6) else Color(0xFFE0A93A), -90f, 360f * frac.coerceIn(0f, 1f), false, style = Stroke(w, cap = StrokeCap.Round))
        }
        Image(painterResource(icon), null, Modifier.fillMaxSize(0.72f).graphicsLayer {
            rotationZ = if (ready) 0f else rock
            val k = if (ready) 1f + 0.08f * (rock + 7f) / 14f else 1f; scaleX = k; scaleY = k
        })
    }
}


/**
 * Small sparks that fly in an arc from [from] to [to] (both in window coordinates) each time [tick] grows, then
 * [onArrive] runs once (the chip pops). It shows that a walk or a Study is what builds the furniture.
 */
@Composable
fun FlyingSparks(tick: Int, from: Offset?, to: Offset, onArrive: suspend () -> Unit) {
    val p = remember { Animatable(1f) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    var src by remember { mutableStateOf(Offset.Zero) }
    val arrive by rememberUpdatedState(onArrive)
    LaunchedEffect(tick) {
        if (tick == 0 || from == null) return@LaunchedEffect
        src = from
        p.snapTo(0f); p.animateTo(1f, tween(900, easing = LinearEasing)); arrive()
    }
    Canvas(Modifier.fillMaxSize().androidx_onPos { origin = it }) {
        val v = p.value
        if (v <= 0f || v >= 1f) return@Canvas
        val a = src - origin; val b = to - origin
        val mid = Offset((a.x + b.x) / 2, minOf(a.y, b.y) - 90f)
        for (i in 0 until 6) {
            val t = ((v - i * 0.07f) / 0.58f).coerceIn(0f, 1f)
            if (t <= 0f || t >= 1f) continue
            val x = (1 - t) * (1 - t) * a.x + 2 * (1 - t) * t * mid.x + t * t * b.x
            val y = (1 - t) * (1 - t) * a.y + 2 * (1 - t) * t * mid.y + t * t * b.y
            val col = if (i % 2 == 0) Color(0xFFFFE08A) else Color(0xFF7FE8D6)
            drawCircle(col.copy(alpha = 0.35f), radius = 14f * (1f - t * 0.5f), center = Offset(x, y))
            drawCircle(col, radius = 6f * (1f - t * 0.4f), center = Offset(x, y))
        }
    }
}

private fun Modifier.androidx_onPos(f: (Offset) -> Unit) = this.onGloballyPositioned { f(it.positionInRoot()) }
