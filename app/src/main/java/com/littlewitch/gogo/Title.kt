package com.littlewitch.gogo

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The title screen (Raphael's float and circle sheets, 2026-12-16): Gogo floats in the middle of the starry sky of the
 * ley line view, a spell circle turns at each side of her and a ground circle pulses under her feet.
 * Shown on a cold start only (not when the game comes back from the background). One tap anywhere starts the game,
 * at any moment; the game loads underneath meanwhile, and its first-launch tutorial waits until the title is gone.
 */
private class TitleArt(val gogo: List<ImageBitmap>, val flip: List<ImageBitmap>, val ground: List<ImageBitmap>,
                       val flipGlow: List<ImageBitmap>, val groundGlow: List<ImageBitmap>)

private fun loadTitleArt(ctx: Context): TitleArt {
    fun folder(name: String) = (1..8).map { loadAssetBitmap(ctx, "title/$name/%02d.webp".format(it)) }
    return TitleArt(folder("gogo"), folder("flip"), folder("ground"), folder("flip_glow"), folder("ground_glow"))
}

/** Gogo's float: long hold on the first pose, a quick blink (frames 4-5), and a rest on the last pose. */
private const val FLOAT_MS = 180L
private val FLOAT_HOLDS = doubleArrayOf(8.0, 1.5, 1.5, 0.7, 0.7, 1.5, 1.5, 6.0)
/** The side circles rest face-on, then turn edge-on and back in quick frames. */
private const val FLIP_MS = 110L
private val FLIP_HOLDS = doubleArrayOf(12.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0)
/** Layout, as fractions of the screen height (the screen is landscape, so the width always has room). */
private const val GOGO_H = 0.60f
private const val GOGO_Y = 0.46f
private const val GROUND_H = 0.16f
private const val GROUND_Y = 0.83f
private const val SIDE_H = 0.30f
private const val SIDE_X = 0.44f
private const val SIDE_Y = 0.47f

/** The ground circle pulses evenly, like a heartbeat of light. */
private const val PULSE_MS = 170L

private fun frameAt(t: Long, base: Long, holds: DoubleArray?, n: Int): Int {
    val ms = LongArray(n) { if (holds == null) base else (base * holds[it]).toLong() }
    var m = t % ms.sum()
    for (i in 0 until n) { if (m < ms[i]) return i; m -= ms[i] }
    return 0
}

/**
 * The circles are keyed clean (no glow, Raphael 2026-12-16) and get their glow here: a blurred copy of the same frame,
 * drawn added on top. The glow frames carry a margin of 1/6 of the circle's height on each side, so they are 4/3 as tall.
 */
private const val GLOW_SCALE = 4f / 3f

/** Draws [img] with its centre at [c], [h] pixels tall, optionally squeezed sideways by [sx]. */
private fun DrawScope.drawCentered(img: ImageBitmap, c: Offset, h: Float, alpha: Float = 1f, sx: Float = 1f, rotDeg: Float = 0f,
                                   blend: BlendMode = BlendMode.SrcOver) {
    val w = h * img.width / img.height
    withTransform({ rotate(rotDeg, c) }) {
        drawImage(img, IntOffset.Zero, IntSize(img.width, img.height),
            IntOffset((c.x - w * sx / 2).roundToInt(), (c.y - h / 2).roundToInt()), IntSize((w * sx).roundToInt(), h.roundToInt()),
            alpha = alpha, blendMode = blend, filterQuality = FilterQuality.High)
    }
}

@Composable
fun TitleScreen(onStart: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var art by remember { mutableStateOf<TitleArt?>(null) }
    LaunchedEffect(Unit) { art = withContext(Dispatchers.IO) { runCatching { loadTitleArt(ctx) }.getOrNull() } }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val t0 = withFrameMillis { it }; while (true) withFrameMillis { t = (it - t0) / 1000f } }
    val appear = remember { Animatable(0f) }
    val leave = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }
    LaunchedEffect(art) { if (art != null) appear.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    fun start() {
        if (leaving) return
        leaving = true
        Sfx.play(R.raw.sfx_whoosh, 0.6f)
        scope.launch { leave.animateTo(1f, tween(550, easing = LinearEasing)); onStart() }
    }

    BoxWithConstraints(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - leave.value }
        .pointerInput(Unit) { detectTapGestures { start() } }) {
        val a = art
        Canvas(Modifier.fillMaxSize()) {
            // The starry sky of the ley line view (MapScreen), with a soft violet glow behind Gogo.
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1030), Color(0xFF1E1846))))
            for (i in 0 until 160) {
                val sx = ((i * 211.7f + 37f) % 1000f) / 1000f * size.width
                val sy = ((i * 97.3f + 11f) % 1000f) / 1000f * size.height
                drawCircle(Color.White.copy(alpha = 0.25f + 0.5f * (0.5f + 0.5f * sin(t * (1f + i % 5 * 0.3f) + i))), 1f + (i % 3), Offset(sx, sy))
            }
            val H = size.height
            val cx = size.width / 2
            drawCircle(Brush.radialGradient(listOf(Color(0x557A5CFF), Color(0x00000000)), Offset(cx, H * 0.55f), H * 0.55f),
                H * 0.55f, Offset(cx, H * 0.55f))
            if (a == null) return@Canvas
            val ap = appear.value
            val ms = (t * 1000).toLong()
            // Motes of light rising slowly from the ground circle.
            for (i in 0 until 18) {
                val life = ((t * 0.12f + i * 0.137f) % 1f)
                val x = cx + (((i * 0.618f) % 1f) - 0.5f) * H * 0.7f + sin(t * 0.8f + i) * H * 0.02f
                val y = H * GROUND_Y - life * H * 0.7f
                drawCircle(Color(0xFFBFF6EE).copy(alpha = ap * 0.7f * sin(life * PI.toFloat())), 1.5f + (i % 3), Offset(x, y))
            }
            // Gogo bobs gently (a 3.2 s breath); the ground circle stays put and brightens as she comes down.
            val bob = sin(t * 2f * PI.toFloat() / 3.2f)
            val gogoH = H * GOGO_H
            val gogoC = Offset(cx, H * GOGO_Y + bob * H * 0.018f + (1f - ap) * H * 0.04f - leave.value * H * 0.06f)
            // Ground circle under her feet, a flat ellipse already drawn in perspective.
            val gi = frameAt(ms, PULSE_MS, null, 8)
            val gc = Offset(cx, H * GROUND_Y)
            drawCentered(a.ground[gi], gc, H * GROUND_H, alpha = ap * (0.85f - bob * 0.1f))
            drawCentered(a.groundGlow[gi], gc, H * GROUND_H * GLOW_SCALE, alpha = ap * (0.55f - bob * 0.15f), blend = BlendMode.Plus)
            // Side circles: turned on their side so they spin like doors facing her, half a cycle apart.
            val sideH = H * SIDE_H
            val flipCycle = FLIP_MS * FLIP_HOLDS.sum().toLong()
            for ((k, side) in listOf(-1f, 1f).withIndex()) {
                val fi = frameAt(ms + k * flipCycle / 2, FLIP_MS, FLIP_HOLDS, 8)
                val c = Offset(cx + side * H * SIDE_X, H * SIDE_Y + sin(t * 1.3f + k * 1.7f) * H * 0.012f)
                val glowA = 0.45f + 0.2f * sin(t * 2.1f + k * 2f)
                drawCentered(a.flip[fi], c, sideH, alpha = ap * 0.95f, rotDeg = 90f)
                drawCentered(a.flipGlow[fi], c, sideH * GLOW_SCALE, alpha = ap * glowA, rotDeg = 90f, blend = BlendMode.Plus)
            }
            drawCentered(a.gogo[frameAt(ms, FLOAT_MS, FLOAT_HOLDS, 8)], gogoC, gogoH, alpha = ap)
        }
        if (a != null) {
            val ap = appear.value
            Text("Little Witch Gogo", Modifier.fillMaxWidth().align(Alignment.TopCenter).offset(y = maxHeight * 0.03f)
                .graphicsLayer { alpha = ap; translationY = (1f - ap) * -20f },
                style = TextStyle(color = Color(0xFFFBE3A0), fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    fontSize = (maxHeight.value * 0.11f).sp, textAlign = TextAlign.Center,
                    shadow = Shadow(Color(0xCC3A1C5C), Offset(0f, 4f), 12f)))
            // "Tap to start" appears once she has floated in, and breathes slowly.
            val tapA = ((t - 1.2f) / 0.6f).coerceIn(0f, 1f) * (0.55f + 0.45f * sin(t * 2.4f))
            Text("Tap to start", Modifier.fillMaxWidth().align(Alignment.BottomCenter).offset(y = -maxHeight * 0.035f)
                .graphicsLayer { alpha = tapA },
                style = TextStyle(color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp, textAlign = TextAlign.Center, shadow = Shadow(Color.Black, Offset(0f, 2f), 6f)))
        }
    }
}
