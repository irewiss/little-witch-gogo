package com.littlewitch.gogo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val NightA = Color(0xFF213246)
private val NightB = Color(0xFF0E1620)
private val Glint = Color(0xFFE9FFF9)
private val RuneDim = Color(0xFF5E7A80)

/**
 * The magic circle chip (Raphael, 2026-12-16: "one of the cool things players look forward to").
 * A small night-blue medallion: a turquoise ring fills clockwise around a tiny magic circle whose 8 glyphs light one
 * by one (one per eighth, like the 8 glyphs on the floor), with a spark at the ring's tip and a few motes drifting up.
 * Calm while Gogo studies (phone-down): slow breathing only. A soft pulse at 25/50/75 %, the countdown number pops each
 * second in the last 10 s, and at 100 % the awake burst: flash, sparkles, chime, haptic. Awake, the glyphs turn slowly.
 * Game-feel note: anticipation needs steady visible progress (the ring), small rewards on the way (the milestones) and
 * one clear payoff (the burst). Keep the in-between gentle so the payoff stands out.
 */
@Composable
fun CircleChip(
    frac: Float,                     // 0..1, live
    awake: Boolean,                  // charged: waits for the rune drawing
    countdown: Int?,                 // seconds left when it fills during this Study, else null
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null,
    lines: @Composable (shownPct: Int) -> Unit,
) {
    val view = LocalView.current
    // The Study ticks once a second: glide between ticks so the ring never jumps.
    val shown by animateFloatAsState(if (awake) 1f else frac, tween(950, easing = LinearEasing), label = "circleFill")
    val loop = rememberInfiniteTransition(label = "circleLoop")
    val breath by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    val spin by loop.animateFloat(0f, 360f, infiniteRepeatable(tween(if (awake) 14_000 else 40_000, easing = LinearEasing)), label = "spin")
    val drift by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(3_200, easing = LinearEasing)), label = "drift")

    val pulse = remember { Animatable(0f) }   // 1 -> 0 after a milestone
    val burst = remember { Animatable(0f) }   // 0 -> 1: the awake burst
    val pop = remember { Animatable(1f) }     // chip scale
    val tick = remember { Animatable(1f) }    // countdown number scale
    var quarter by remember { mutableIntStateOf(-1) }
    var fired by remember { mutableStateOf(awake) }  // already awake on arrival: no burst, a gentle pop-in instead

    LaunchedEffect(Unit) { if (awake) { pop.snapTo(0.6f); pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 300f)) } }
    // Milestones at 25/50/75 %: a soft pulse, no sound (she is studying, the phone is down).
    val q = (frac * 4f).toInt().coerceIn(0, 4)
    LaunchedEffect(q) {
        if (quarter in 0 until q && q in 1..3) {
            launch { pop.snapTo(1.08f); pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 260f)) }
            pulse.snapTo(1f); pulse.animateTo(0f, tween(1100))
        }
        quarter = q
    }
    // 100 %: the payoff.
    // Fired when the drawn ring closes (it glides ~1 s behind the real value), so the ring completes, then bursts.
    val full = shown >= 0.999f || awake
    LaunchedEffect(full) {
        if (full && !fired) {
            fired = true
            Sfx.play(R.raw.sfx_found, 0.9f); Haptic.success(view)
            launch { pop.snapTo(1.22f); pop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 220f)) }
            burst.snapTo(0f); burst.animateTo(1f, tween(1300, easing = LinearEasing))
        }
    }
    LaunchedEffect(countdown) {
        if (countdown != null && countdown <= 10) { tick.snapTo(1.35f); tick.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 500f)) }
    }

    val b = burst.value
    val flash = if (b > 0f) (1f - b) else 0f
    val glowA = (if (awake) 0.35f + 0.25f * breath else 0.06f + 0.16f * shown * (0.6f + 0.4f * breath)) + 0.35f * pulse.value + 0.6f * flash
    val shape = RoundedCornerShape(26.dp)
    Box(modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }, contentAlignment = Alignment.CenterStart) {
        Row(Modifier
            .drawBehind {
                // Soft turquoise halo around the whole chip, stronger as it fills.
                val r = size.height * 1.25f
                drawCircle(Brush.radialGradient(listOf(Turquoise.copy(alpha = glowA.coerceAtMost(0.9f)), Color.Transparent),
                    center = Offset(size.height / 2f, size.height / 2f), radius = r), radius = r, center = Offset(size.height / 2f, size.height / 2f))
            }
            .clip(shape).background(HudParch.copy(alpha = 0.95f))
            .border(if (awake) 2.5.dp else 1.5.dp, if (awake || flash > 0f) Turquoise else HudGoldLine, shape)
            .then(if (onTap != null) Modifier.clickable(onClick = onTap) else Modifier)
            .padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(50.dp)) { medallion(shown, awake, breath, spin, pulse.value, flash) }
            Spacer(Modifier.width(9.dp))
            CompositionTick(tick.value) { lines((shown * 100f).toInt()) }
        }
        // Motes drifting up from the ring, and the burst sparkles: outside the clip so they can leave the chip.
        Canvas(Modifier.padding(start = 4.dp).size(50.dp)) {
            val c = Offset(size.width / 2, size.height / 2)
            val rr = size.minDimension * 0.42f
            if (shown > 0.02f) for (i in 0 until 3) {
                val ph = (drift + i / 3f) % 1f
                val a = (-90f + 360f * shown * (0.55f + 0.15f * i)) * PI.toFloat() / 180f
                val p = Offset(c.x + cos(a) * rr + sin(ph * 6f + i) * 3f, c.y + sin(a) * rr - ph * size.height * 0.55f)
                drawCircle(Turquoise.copy(alpha = (1f - ph) * (0.25f + 0.5f * shown)), radius = 1.6f + 1.2f * (1f - ph), center = p)
            }
            if (b > 0f && b < 1f) {
                drawCircle(Glint.copy(alpha = 0.7f * (1f - b)), radius = rr * (1f + 1.6f * b), center = c, style = Stroke(width = 3f * (1f - b) + 1f))
                for (i in 0 until 14) {
                    val a = i / 14f * 2f * PI.toFloat() + (i % 2) * 0.22f
                    val d = rr * (1.05f + (if (i % 2 == 0) 2.4f else 1.7f) * b)
                    val p = Offset(c.x + cos(a) * d, c.y + sin(a) * d)
                    val col = if (i % 3 == 0) Color(0xFFFFE08A) else Turquoise
                    val s = 5f * (1f - b) + 1.2f
                    drawCircle(col.copy(alpha = 1f - b), radius = s, center = p)
                    drawLine(col.copy(alpha = (1f - b) * 0.8f), Offset(p.x - s * 1.8f, p.y), Offset(p.x + s * 1.8f, p.y), strokeWidth = 1.6f)
                    drawLine(col.copy(alpha = (1f - b) * 0.8f), Offset(p.x, p.y - s * 1.8f), Offset(p.x, p.y + s * 1.8f), strokeWidth = 1.6f)
                }
            }
        }
    }
}

/** Gives the countdown pop to the text lines (scale of the whole text block is too much; this only nudges it). */
@Composable
private fun CompositionTick(scale: Float, content: @Composable () -> Unit) {
    Box(Modifier.graphicsLayer { val s = 1f + (scale - 1f) * 0.25f; scaleX = s; scaleY = s; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) }) { Column { content() } }
}

private fun DrawScope.medallion(f: Float, awake: Boolean, breath: Float, spin: Float, pulse: Float, flash: Float) {
    val c = Offset(size.width / 2, size.height / 2)
    val r = size.minDimension / 2f
    // Night disc with a gold rim.
    drawCircle(Brush.radialGradient(listOf(NightA, NightB), center = c, radius = r), radius = r * 0.98f, center = c)
    drawCircle(HudGoldLine, radius = r * 0.98f, center = c, style = Stroke(width = r * 0.07f))
    // Ring track, then the fill: a wide faint glow under a crisp line, from 12 o'clock clockwise.
    val rr = r * 0.80f
    val tl = Offset(c.x - rr, c.y - rr)
    val box = Size(rr * 2, rr * 2)
    drawCircle(Turquoise.copy(alpha = 0.16f), radius = rr, center = c, style = Stroke(width = r * 0.14f))
    val sweep = 360f * f
    if (sweep > 0.5f) {
        drawArc(Turquoise.copy(alpha = 0.28f + 0.2f * breath + 0.4f * pulse), -90f, sweep, false, tl, box, style = Stroke(width = r * 0.30f, cap = StrokeCap.Round))
        drawArc(Turquoise, -90f, sweep, false, tl, box, style = Stroke(width = r * 0.13f, cap = StrokeCap.Round))
        if (!awake && f < 0.999f) {
            // The spark at the tip.
            val a = (-90f + sweep) * PI.toFloat() / 180f
            val p = Offset(c.x + cos(a) * rr, c.y + sin(a) * rr)
            drawCircle(Glint.copy(alpha = 0.55f + 0.45f * breath), radius = r * 0.10f, center = p)
            drawCircle(Glint.copy(alpha = 0.25f), radius = r * 0.20f, center = p)
        }
    }
    // The tiny magic circle inside: a thin ring and 8 glyphs, each lit once its eighth is filled. Turns slowly.
    val ir = r * 0.45f
    drawCircle((if (awake) Turquoise else RuneDim).copy(alpha = 0.7f), radius = ir, center = c, style = Stroke(width = r * 0.035f))
    val lit = if (awake) 8 else (f * 8f + 0.001f).toInt()
    val pts = (0 until 8).map { i ->
        val a = (spin + i * 45f - 90f) * PI.toFloat() / 180f
        Offset(c.x + cos(a) * ir, c.y + sin(a) * ir)
    }
    if (lit >= 2) for (i in 0 until lit) {
        // Star lines between lit glyphs ({8/3}), the circle drawing itself as it charges.
        drawLine(Turquoise.copy(alpha = 0.35f + 0.25f * breath), pts[i], pts[(i + 3) % 8], strokeWidth = r * 0.03f)
    }
    pts.forEachIndexed { i, p ->
        if (i < lit) {
            drawCircle(Turquoise.copy(alpha = 0.35f), radius = r * 0.11f, center = p)
            drawCircle(Glint, radius = r * 0.05f, center = p)
        } else drawCircle(RuneDim, radius = r * 0.04f, center = p)
    }
    // Centre crystal: brightens with the charge.
    val k = r * 0.12f
    val cr = if (awake) 1f else f
    val col = Color(
        red = 0.35f + 0.55f * cr, green = 0.45f + 0.5f * cr, blue = 0.5f + 0.45f * cr, alpha = 1f)
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(c.x, c.y - k * 1.5f); lineTo(c.x + k, c.y); lineTo(c.x, c.y + k * 1.5f); lineTo(c.x - k, c.y); close()
    }
    drawPath(path, col)
    if (flash > 0f) drawCircle(Glint.copy(alpha = 0.8f * flash), radius = r, center = c)
}
