package com.littlewitch.gogo

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * The Atelier's magic circle at the end of the prologue (Raphael, 2026-12-18): three rings, each carrying a piece of
 * the Ley Line. Tapping a ring turns it one eighth; the outer and middle rings drag the next ring inward along
 * (turned the other way), so it is a small puzzle and always solvable. When every piece points up at the Ley Line,
 * the line runs straight to the centre and the circle wakes.
 * Feel: each turn springs with a click and a tick; a ring that lines up flashes turquoise with a chime and a firmer
 * haptic; at the end the line surges in, a burst, the wake sound, and a short hold before the prologue moves on.
 */
@Composable
fun CirclePuzzle(onSolved: () -> Unit) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val n = 8
    // Turns away from "up" for each ring, outer to inner. A fixed start that needs about six taps.
    val pos = remember { intArrayOf(3, 6, 2) }
    val angle = remember { List(3) { i -> Animatable(pos[i] * 45f) } }
    val glow = remember { List(3) { Animatable(0f) } }
    var taps by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    val surge = remember { Animatable(0f) }
    val appear = remember { Animatable(0f) }
    var now by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
    LaunchedEffect(Unit) { while (true) withFrameMillis { now = it } }

    fun aligned(i: Int) = pos[i] % n == 0

    fun turn(i: Int) {
        if (solved) return
        taps++
        val moved = if (i < 2) listOf(i to 1, i + 1 to -1) else listOf(i to 1)
        moved.forEach { (r, d) ->
            val was = aligned(r)
            pos[r] = ((pos[r] - d) % n + n) % n   // turning "forward" brings the piece one step closer to up
            scope.launch { angle[r].animateTo(angle[r].value - d * 45f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)) }
            if (!was && aligned(r)) scope.launch {
                Sfx.play(R.raw.sfx_make, 0.45f)
                glow[r].snapTo(1f); glow[r].animateTo(0.35f, tween(700))
            } else if (was && !aligned(r)) scope.launch { glow[r].animateTo(0f, tween(200)) }
        }
        Sfx.play(R.raw.sfx_click, 0.6f)
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        if ((0 until 3).all { aligned(it) }) {
            solved = true
            scope.launch {
                delay(380)
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                Sfx.play(R.raw.sfx_wake, 0.75f)
                surge.animateTo(1f, tween(1400, easing = LinearEasing))
                delay(900)
                onSolved()
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF07040F).copy(alpha = 0.78f * appear.value)).pointerInput(Unit) {
        detectTapGestures { p ->
            val c = Offset(size.width / 2f, size.height * 0.54f)
            val r = min(size.width, size.height) * 0.40f
            val d = hypot(p.x - c.x, p.y - c.y) / r
            val ring = when { d > 1.08f -> -1; d > 0.68f -> 0; d > 0.40f -> 1; d > 0.10f -> 2; else -> -1 }
            if (ring >= 0) turn(ring)
        }
    }) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height * 0.54f)
            val r = min(size.width, size.height) * 0.40f * (0.9f + 0.1f * appear.value)
            val a = appear.value
            val bands = listOf(0.68f to 1f, 0.40f to 0.68f, 0.10f to 0.40f)
            val gold = Color(0xFFE8C77A); val turq = Color(0xFF7FF5E0)
            val t = now / 1000f
            // The Ley Line coming in from the top edge, bright green with a dark edge (the map's line).
            val top = Offset(c.x, 0f)
            val entry = Offset(c.x, c.y - r)
            drawLine(Color.Black.copy(alpha = 0.6f * a), top, entry, 9.dp.toPx(), StrokeCap.Round)
            drawLine(Color(0xFF7CFF8A).copy(alpha = a * (0.8f + 0.2f * sin(t * 3f))), top, entry, 5.dp.toPx(), StrokeCap.Round)
            bands.forEachIndexed { i, (inner, outer) ->
                val mid = r * (inner + outer) / 2f
                val w = r * (outer - inner)
                // The ring itself: a dark band with a gold rim on both edges.
                drawCircle(Color(0xFF1B1030).copy(alpha = 0.85f * a), mid, c, style = Stroke(w * 0.92f))
                drawCircle(gold.copy(alpha = 0.7f * a), r * outer, c, style = Stroke(1.5.dp.toPx()))
                if (glow[i].value > 0f) drawCircle(turq.copy(alpha = 0.5f * glow[i].value * a), mid, c, style = Stroke(w * 0.9f))
                rotate(angle[i].value, c) {
                    // Rune ticks so the turning reads.
                    for (k in 0 until n) {
                        val th = (k * 45f - 90f + 22.5f) * PI.toFloat() / 180f
                        drawCircle(gold.copy(alpha = 0.55f * a), 2.2.dp.toPx(), Offset(c.x + cos(th) * mid, c.y + sin(th) * mid))
                    }
                    // This ring's piece of the Ley Line, drawn pointing up when the ring is at rest at 0.
                    val p0 = Offset(c.x, c.y - r * inner); val p1 = Offset(c.x, c.y - r * outer)
                    val on = aligned(i)
                    drawLine(Color.Black.copy(alpha = 0.6f * a), p0, p1, 9.dp.toPx(), StrokeCap.Round)
                    drawLine((if (on) Color(0xFF7CFF8A) else gold).copy(alpha = a), p0, p1, 5.dp.toPx(), StrokeCap.Round)
                }
            }
            // The centre stone.
            drawCircle(Brush.radialGradient(listOf(turq.copy(alpha = 0.3f + 0.7f * surge.value), Color.Transparent), c, r * 0.16f), r * 0.16f, c)
            drawCircle(gold.copy(alpha = a), r * 0.10f, c, style = Stroke(2.dp.toPx()))
            // Payoff: the line surges down to the centre and the circle lights up.
            if (surge.value > 0f) {
                val s = surge.value
                drawLine(Color.White.copy(alpha = (1f - s) * 0.9f), top, Offset(c.x, c.y - r + (r * 0.9f) * min(1f, s * 2f)), 7.dp.toPx(), StrokeCap.Round)
                drawCircle(turq.copy(alpha = 0.6f * s * (1f - s * 0.5f)), r * (0.2f + 1.1f * s), c, style = Stroke(6.dp.toPx() * (1f - s) + 1f))
                drawCircle(Brush.radialGradient(listOf(turq.copy(alpha = 0.45f * s), Color.Transparent), c, r * 1.3f), r * 1.3f, c)
            }
            // Before the first tap, the outer ring breathes to show where to start.
            if (taps == 0) {
                val p = 0.5f + 0.5f * sin(t * 4f)
                drawCircle(turq.copy(alpha = 0.25f + 0.35f * p), r * 0.84f, c, style = Stroke(r * 0.3f * (0.9f + 0.1f * p)))
            }
        }
        if (!solved) Text(if (taps == 0) "→ Tap a ring to turn it. Line up the Ley Line with the centre!"
            else "The outer rings turn the next ring with them.",
            Modifier.align(Alignment.TopCenter).padding(top = 18.dp, start = 24.dp, end = 24.dp)
                .background(Color(0xF52A1638), androidx.compose.foundation.shape.RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
            color = if (taps == 0) Color(0xFF7FF5E0) else Color(0xFFF3E6C8), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}
