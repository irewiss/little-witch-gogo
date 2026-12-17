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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.delay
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
 * The title screen (Raphael's art, 2026-12-17): a spiral galaxy turning slowly (3 painted frames, crossfaded), a
 * nebula border drifting over it (3 frames), and Gogo, anime style, floating asleep over a glowing spell circle.
 * Title and the Start button (his UI kit's long bar) sit on the right, in the room the landscape screen leaves.
 * Shown once per process start (not when the game comes back from the background). Start, or a tap anywhere, starts
 * the game at any moment; Gogo wakes up with a big smile first. The game loads underneath meanwhile, and its
 * first-launch tutorial waits until the title is gone.
 */
private class TitleArt(val galaxy: List<ImageBitmap>, val nebula: List<ImageBitmap>, val gogo: List<ImageBitmap>,
                       val ground: ImageBitmap, val groundGlow: ImageBitmap)

private fun loadTitleArt(ctx: Context): TitleArt {
    fun img(name: String) = loadAssetBitmap(ctx, "title/$name.webp")
    return TitleArt((1..3).map { img("vn/galaxy_$it") }, (1..3).map { img("vn/nebula_$it") },
        (1..3).map { img("vn/vn_gogo_$it") }, img("ground"), img("ground_glow"))
}

/** Gogo's faces in vn/vn_gogo_N: 0 = big open smile (she wakes when you press Start), 1 = asleep, 2 = soft smile. */
/** Title music volume (0..1 of the media volume): under the sound effects. */
private const val MUSIC_VOL = 0.75f
private const val FACE_WAKE = 0
private const val FACE_SLEEP = 1
private const val FACE_SMILE = 2

/** Layout, as fractions of the screen height (landscape: the width always has room). */
private const val GOGO_H = 0.82f
private const val GOGO_Y = 0.42f
private const val GOGO_X = 0.33f   // of the width
private const val GROUND_H = 0.2f
private const val GROUND_Y = 0.9f
private const val RIGHT_X = 0.71f  // of the width: centre of the title and the Start button

/**
 * Which of [n] frames shows at time [t] (seconds), each held [hold] s then crossfading [fade] s into the next.
 * Returns (frame, next frame, mix 0..1).
 */
private fun crossfade(t: Float, n: Int, hold: Float, fade: Float): Triple<Int, Int, Float> {
    val period = hold + fade
    val k = (t / period).toInt()
    val inP = t - k * period
    val mix = ((inP - hold) / fade).coerceIn(0f, 1f)
    val s = mix * mix * (3 - 2 * mix)  // smoothstep: no visible start or stop of the fade
    return Triple(k % n, (k + 1) % n, s)
}

/** Draws [img] with its centre at [c], [h] pixels tall. */
private fun DrawScope.drawCentered(img: ImageBitmap, c: Offset, h: Float, alpha: Float = 1f, rotDeg: Float = 0f,
                                   blend: BlendMode = BlendMode.SrcOver) {
    if (alpha <= 0.001f) return
    val w = h * img.width / img.height
    withTransform({ rotate(rotDeg, c) }) {
        drawImage(img, IntOffset.Zero, IntSize(img.width, img.height),
            IntOffset((c.x - w / 2).roundToInt(), (c.y - h / 2).roundToInt()), IntSize(w.roundToInt(), h.roundToInt()),
            alpha = alpha, blendMode = blend, filterQuality = FilterQuality.High)
    }
}

/** Draws [img] covering the whole screen, [zoom] times bigger than just covering, turned by [rotDeg]. */
private fun DrawScope.drawCover(img: ImageBitmap, zoom: Float, alpha: Float = 1f, rotDeg: Float = 0f, dx: Float = 0f, dy: Float = 0f) {
    if (alpha <= 0.001f) return
    val k = max(size.width / img.width, size.height / img.height) * zoom
    drawCentered(img, Offset(size.width / 2 + dx, size.height / 2 + dy), img.height * k, alpha, rotDeg)
}

@Composable
fun TitleScreen(foreground: Boolean = true, onStart: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var art by remember { mutableStateOf<TitleArt?>(null) }
    LaunchedEffect(Unit) { art = withContext(Dispatchers.IO) { runCatching { loadTitleArt(ctx) }.getOrNull() } }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val t0 = withFrameMillis { it }; while (true) withFrameMillis { t = (it - t0) / 1000f } }
    val appear = remember { Animatable(0f) }
    val leave = remember { Animatable(0f) }
    /** 0 → 1 when Start is pressed: Gogo's face turns to the big smile, the circle flares. */
    val wake = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }
    var burst by remember { mutableStateOf(false) }
    // Raphael's title music (2026-12-17): fades in over 2.5 s, loops, fades out when Start is pressed (1.2 s, the
    // length of the wake + fade). Follows the media volume like the other sounds; pauses while the app is in the background.
    val music = remember { runCatching { android.media.MediaPlayer.create(ctx, R.raw.music_title)?.apply { isLooping = true; setVolume(0f, 0f) } }.getOrNull() }
    val vol = remember { Animatable(0f) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { runCatching { music?.stop(); music?.release() } } }
    LaunchedEffect(foreground) {
        val m = music ?: return@LaunchedEffect
        if (foreground && !leaving) { runCatching { m.start() }; vol.animateTo(MUSIC_VOL, tween(2500, easing = LinearEasing)) }
        else if (!foreground) runCatching { if (m.isPlaying) m.pause() }
    }
    LaunchedEffect(Unit) { androidx.compose.runtime.snapshotFlow { vol.value }.collect { v -> runCatching { music?.setVolume(v, v) } } }
    LaunchedEffect(leaving) { if (leaving) vol.animateTo(0f, tween(1200, easing = LinearEasing)) }
    if (art == null) LaunchedEffect(Unit) { delay(6000); if (art == null) onStart() }  // art failed to load: never trap the player
    LaunchedEffect(art) { if (art != null) appear.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
    fun start() {
        if (leaving) return
        leaving = true
        // Payoff before the cut (title pacing): she wakes with a smile, a chime, a sparkle burst, then the fade.
        Sfx.play(R.raw.sfx_wake, 0.6f)
        Haptic.success(view)
        burst = true
        scope.launch {
            wake.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
            delay(520)
            Sfx.play(R.raw.sfx_whoosh, 0.45f)
            leave.animateTo(1f, tween(500, easing = LinearEasing)); onStart()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - leave.value }
        .pointerInput(Unit) { detectTapGestures { start() } }) {
        val a = art
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF07061A))
            if (a == null) return@Canvas
            val H = size.height
            val ap = appear.value
            // The galaxy: three painted frames of the same spiral, crossfaded slowly, turning a hair and breathing.
            val (g0, g1, gm) = crossfade(t, 3, 4.5f, 3f)
            val rot = 2.2f * sin(t * 0.07f)
            val zoom = 1.12f + 0.03f * sin(t * 0.11f) + leave.value * 0.08f
            drawCover(a.galaxy[g0], zoom, ap, rot)
            drawCover(a.galaxy[g1], zoom, ap * gm, rot)
            // The ground circle under her: a steady glow that flares when she wakes.
            val gx = size.width * GOGO_X
            val gc = Offset(gx, H * GROUND_Y)
            drawCentered(a.ground, gc, H * GROUND_H, alpha = ap * 0.9f)
            drawCentered(a.groundGlow, gc, H * GROUND_H * 4f / 3f, alpha = ap * (0.45f + 0.1f * sin(t * 1.9f) + 0.45f * wake.value),
                blend = BlendMode.Plus)
            // Gogo floats: a slow breath (3.6 s), a slight sway, rising a little as she wakes.
            val bob = sin(t * 2f * PI.toFloat() / 3.6f)
            val sway = 1.6f * sin(t * 2f * PI.toFloat() / 7.2f)
            val c = Offset(gx, H * GOGO_Y + bob * H * 0.016f + (1f - ap) * H * 0.05f - wake.value * H * 0.03f)
            // Asleep most of the time, a soft smile now and then (a dream); the big smile only when Start is pressed.
            val dream = ((sin(t * 2f * PI.toFloat() / 11f - 1.2f) - 0.55f) / 0.3f).coerceIn(0f, 1f)
            val h = H * GOGO_H
            drawCentered(a.gogo[FACE_SLEEP], c, h, ap, sway)
            drawCentered(a.gogo[FACE_SMILE], c, h, ap * dream * (1f - wake.value), sway)
            drawCentered(a.gogo[FACE_WAKE], c, h, ap * wake.value, sway)
            // A soft dark pool behind the title and Start: gold letters stay readable over the bright galaxy core.
            val tc = Offset(size.width * RIGHT_X, H * 0.42f)
            drawCircle(Brush.radialGradient(listOf(Color(0x8C0A0618), Color(0x000A0618)), tc, H * 0.62f), H * 0.62f, tc, alpha = ap)
            // The nebula border, over everything: three frames crossfaded faster, drifting a little.
            val (n0, n1, nm) = crossfade(t, 3, 1.4f, 1.6f)
            val nz = 1.03f + 0.015f * sin(t * 0.5f)
            drawCover(a.nebula[n0], nz, ap, dx = 6f * sin(t * 0.3f))
            drawCover(a.nebula[n1], nz, ap * nm, dx = 6f * sin(t * 0.3f))
        }
        if (a != null) {
            val ap = appear.value
            val gold = Color(0xFFFBE3A0)
            val mw = maxWidth; val mh = maxHeight  // the Column and Box scopes below can't reach BoxWithConstraints' own
            val titleShadow = Shadow(Color(0xF0200A35), Offset(0f, 4f), 14f)
            // Title block on the right, centred on RIGHT_X.
            Column(Modifier.align(Alignment.TopStart).offset(x = mw * RIGHT_X - mw * 0.25f, y = mh * 0.12f)
                .width(mw * 0.5f).graphicsLayer { alpha = ap; translationY = (1f - ap) * -24f },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Little Witch", style = TextStyle(color = gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    fontSize = (mh.value * 0.095f).sp, textAlign = TextAlign.Center, shadow = titleShadow))
                Text("Gogo", Modifier.offset(y = -mh * 0.04f), style = TextStyle(color = gold, fontFamily = Cormorant,
                    fontWeight = FontWeight.Bold, fontSize = (mh.value * 0.2f).sp, textAlign = TextAlign.Center, shadow = titleShadow))
                Image(painterResource(R.drawable.kit_divider_long), null, Modifier.width(mw * 0.36f).offset(y = -mh * 0.05f),
                    contentScale = ContentScale.FillWidth)
            }
            // Start appears once she has floated in (1.4 s), rising and fading in, then glows to be pressed.
            val btnA = ((t - 1.4f) / 0.5f).coerceIn(0f, 1f)
            Box(Modifier.align(Alignment.TopStart).offset(x = mw * RIGHT_X - mw * 0.2f, y = mh * 0.66f)
                .width(mw * 0.4f).graphicsLayer { alpha = btnA; translationY = (1f - btnA) * 18.dp.toPx() },
                contentAlignment = Alignment.Center) {
                KitButton("Start", height = 58.dp, fontSize = 26, glow = !leaving) { start() }
                if (burst) SparkBurst(Modifier.size(260.dp, 140.dp), count = 18)
            }
        }
    }
}
