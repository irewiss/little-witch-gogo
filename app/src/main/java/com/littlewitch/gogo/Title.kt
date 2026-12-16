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
import androidx.compose.ui.graphics.asImageBitmap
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
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * The title screen (Raphael's float and circle sheets, 2026-12-16): Gogo floats in the middle of the starry sky of the
 * magic-circle mini-game, a still spell circle glows at each side of her and another under her feet.
 * Shown once per process start (not when the game comes back from the background). One tap anywhere starts the game,
 * at any moment; the game loads underneath meanwhile, and its first-launch tutorial waits until the title is gone.
 */
private class TitleArt(val sky: ImageBitmap, val gogo: List<ImageBitmap>, val side: ImageBitmap, val sideGlow: ImageBitmap,
                       val ground: ImageBitmap, val groundGlow: ImageBitmap)

private fun loadTitleArt(ctx: Context): TitleArt {
    fun img(name: String) = loadAssetBitmap(ctx, "title/$name.webp")
    val sky = ctx.resources.openRawResource(R.drawable.rune_sky).use { android.graphics.BitmapFactory.decodeStream(it).asImageBitmap() }
    return TitleArt(sky, (1..8).map { img("gogo/%02d".format(it)) }, img("side"), img("side_glow"), img("ground"), img("ground_glow"))
}

/** Gogo's float: long hold on the first pose, a quick blink (frames 4-5), and a rest on the last pose. */
private const val FLOAT_MS = 180L
private val FLOAT_HOLDS = doubleArrayOf(8.0, 1.5, 1.5, 0.7, 0.7, 1.5, 1.5, 6.0)
/** Layout, as fractions of the screen height (the screen is landscape, so the width always has room). */
private const val GOGO_H = 0.51f
private const val GOGO_Y = 0.47f
private const val GROUND_H = 0.15f
private const val GROUND_Y = 0.78f
private const val SIDE_H = 0.28f
private const val SIDE_X = 0.40f
private const val SIDE_Y = 0.47f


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
            // Raphael's starry sky, the one under the magic-circle mini-game, drifting very slowly as it does there.
            val sky = a?.sky
            if (sky != null) {
                val sk = max(size.width / sky.width, size.height / sky.height) * 1.05f
                val sw = sky.width * sk; val sh = sky.height * sk
                drawImage(sky, IntOffset.Zero, IntSize(sky.width, sky.height),
                    IntOffset(((size.width - sw) / 2f + 14f * sin(t * 0.17f)).toInt(), ((size.height - sh) / 2f + 6f * cos(t * 0.13f)).toInt()),
                    IntSize(sw.toInt(), sh.toInt()), filterQuality = FilterQuality.Medium)
            } else drawRect(Color(0xFF0B1030))
            if (a == null) return@Canvas
            val H = size.height
            val cx = size.width / 2
            val ap = appear.value
            val ms = (t * 1000).toLong()
            // The circles stay still with a steady glow (Raphael, 2026-12-16: no turning, no pulsing).
            val gc = Offset(cx, H * GROUND_Y)
            drawCentered(a.ground, gc, H * GROUND_H, alpha = ap * 0.9f)
            drawCentered(a.groundGlow, gc, H * GROUND_H * GLOW_SCALE, alpha = ap * 0.5f, blend = BlendMode.Plus)
            for (side in listOf(-1f, 1f)) {
                val c = Offset(cx + side * H * SIDE_X, H * SIDE_Y)
                drawCentered(a.side, c, H * SIDE_H, alpha = ap * 0.95f)
                drawCentered(a.sideGlow, c, H * SIDE_H * GLOW_SCALE, alpha = ap * 0.5f, blend = BlendMode.Plus)
            }
            // Gogo floats with a gentle bob (a 3.2 s breath).
            val bob = sin(t * 2f * PI.toFloat() / 3.2f)
            val gogoC = Offset(cx, H * GOGO_Y + bob * H * 0.018f + (1f - ap) * H * 0.04f - leave.value * H * 0.06f)
            drawCentered(a.gogo[frameAt(ms, FLOAT_MS, FLOAT_HOLDS, 8)], gogoC, H * GOGO_H, alpha = ap)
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
