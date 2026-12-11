package com.littlewitch.gogo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** The step dial is full at the last daily chest. */
const val DIAL_STEPS = 10_000L

private val Brass1 = Color(0xFFFBE3A0)
private val Brass2 = Color(0xFFD9A748)
private val Brass3 = Color(0xFF9A6A22)
private val DialInk = Color(0xFF3B2418)
private val Face1 = Color(0xFFFFF6E2)
private val Face2 = Color(0xFFEBD3A6)
private val StepTeal = Color(0xFF3FBFB8)
private val StepTealLight = Color(0xFFA6EEEC)
private val ChestRed = Color(0xFFE8455A)
private val ROMAN = listOf("XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI")

private fun angleFor(steps: Long): Float = 360f * (steps.coerceIn(0, DIAL_STEPS).toFloat() / DIAL_STEPS)

private fun DrawScope.polar(c: Offset, r: Float, deg: Float) =
    Offset(c.x + r * sin(deg * PI.toFloat() / 180f), c.y - r * cos(deg * PI.toFloat() / 180f))

/** Raphael's dial and hands (2026-12-05). */
class DialArt(val face: ImageBitmap, val long: ImageBitmap, val short: ImageBitmap)

@Composable
fun rememberDialArt(): DialArt {
    val face = ImageBitmap.imageResource(R.drawable.ui_dial_face)
    val long = ImageBitmap.imageResource(R.drawable.ui_hand_long)
    val short = ImageBitmap.imageResource(R.drawable.ui_hand_short)
    return remember(face, long, short) { DialArt(face, long, short) }
}

/** Gear-teeth radius over half the face image (the image is centred on the dial, crown included). */
private const val FACE_TEETH = 0.8106f
/** Centre of each hand's pivot ring, from the top, as a fraction of the hand image height. */
private const val LONG_PIVOT = 0.9354f
private const val SHORT_PIVOT = 0.909f

/** Draws a hand pointing at [deg] (clockwise from XII), turning around its pivot ring at [c]. */
private fun DrawScope.drawHand(img: ImageBitmap, pivotFrac: Float, c: Offset, length: Float, deg: Float) {
    val k = length / (img.height * pivotFrac)
    val w = img.width * k
    val h = img.height * k
    rotate(deg, c) {
        drawImage(
            img, IntOffset.Zero, IntSize(img.width, img.height),
            IntOffset((c.x - w / 2f).roundToInt(), (c.y - h * pivotFrac).roundToInt()),
            IntSize(w.roundToInt(), h.roundToInt()), filterQuality = FilterQuality.High,
        )
    }
}

/**
 * The step gauge on Raphael's Victorian dial: a teal arc that fills clockwise from the top (full at [DIAL_STEPS]),
 * a chest mark at every daily chest, the long hand on today's steps and, with [dayFrac], the short hand on the
 * progress of the day. With [gogo], she walks on top of the rim at the tip of the gauge.
 */
private fun DrawScope.drawStepDial(
    steps: Long, tm: TextMeasurer?, gogo: ImageBitmap?, sweep: Float, detailed: Boolean, art: DialArt, dayFrac: Float? = null,
) {
    val c = Offset(size.width / 2, size.height / 2)
    // Room for Gogo above the rim, or at least for the crown.
    val room = if (gogo != null) 0.30f else 0.16f
    val R = min(size.width, size.height) / 2 * (1f - room) // radius of the gear teeth
    val u = R / 100f
    val angle = angleFor(steps)

    val half = R / FACE_TEETH
    drawImage(
        art.face, IntOffset.Zero, IntSize(art.face.width, art.face.height),
        IntOffset((c.x - half).roundToInt(), (c.y - half).roundToInt()),
        IntSize((half * 2).roundToInt(), (half * 2).roundToInt()), filterQuality = FilterQuality.High,
    )

    // Gauge track and fill, just inside the painted filigree.
    val tr = R * 0.64f
    val tw = (if (detailed) 6f else 9f) * u
    val tl = Offset(c.x - tr, c.y - tr)
    drawArc(DialInk.copy(alpha = 0.14f), 0f, 360f, false, tl, Size(tr * 2, tr * 2), style = Stroke(tw))
    if (angle > 0f) {
        drawArc(
            Brush.sweepGradient(listOf(StepTealLight, StepTeal, StepTealLight), c), -90f, angle * sweep, false, tl,
            Size(tr * 2, tr * 2), style = Stroke(tw, cap = StrokeCap.Round)
        )
    }
    if (detailed) {
        for (i in 0 until 60) {
            val a = i * 6f
            val major = i % 5 == 0
            drawLine(DialInk.copy(alpha = if (major) 0.7f else 0.3f), polar(c, tr - tw * 0.9f, a), polar(c, tr - tw * (if (major) 1.9f else 1.5f), a),
                strokeWidth = (if (major) 1.4f else 0.7f) * u)
        }
    }
    if (tm != null) {
        val st = TextStyle(color = DialInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = (8f * u).toSp())
        ROMAN.forEachIndexed { i, n ->
            val l = tm.measure(n, st)
            val p = polar(c, R * 0.44f, i * 30f)
            drawText(l, topLeft = Offset(p.x - l.size.width / 2f, p.y - l.size.height / 2f))
        }
    }
    // A chest mark at every daily chest: red when reached.
    GogoLog.CHEST_STEPS.forEach { t ->
        val p = polar(c, tr, angleFor(t))
        val got = steps >= t
        val s = (if (detailed) 6f else 7.5f) * u
        rotate(angleFor(t), p) {
            drawRoundRect(if (got) ChestRed else Color(0xFF6B4A33), Offset(p.x - s, p.y - s * 0.75f), Size(s * 2, s * 1.5f), CornerRadius(s * 0.3f))
            drawRoundRect(Brass1, Offset(p.x - s, p.y - s * 0.75f), Size(s * 2, s * 1.5f), CornerRadius(s * 0.3f), style = Stroke(0.9f * u))
            drawLine(Brass1, Offset(p.x - s, p.y - s * 0.15f), Offset(p.x + s, p.y - s * 0.15f), strokeWidth = 0.9f * u)
        }
    }
    // Short hand: progress of the day (a full turn is 100%). Long hand: today's steps.
    if (dayFrac != null) drawHand(art.short, SHORT_PIVOT, c, R * 0.40f, 360f * dayFrac.coerceIn(0f, 1f) * sweep)
    drawHand(art.long, LONG_PIVOT, c, R * 0.60f, angle * sweep)
    drawCircle(Brush.radialGradient(listOf(Brass1, Brass3), c, 4.5f * u), 4.5f * u, c)
    drawCircle(DialInk, 4.5f * u, c, style = Stroke(1f * u))

    // Gogo on top of the rim, at the tip of the gauge.
    if (gogo != null) {
        val k = R * 0.62f / FRAME_SIZE
        withTransform({ rotate(angle * sweep, c) }) {
            drawImage(
                gogo, IntOffset.Zero, IntSize(gogo.width, gogo.height),
                IntOffset((c.x - FRAME_SIZE / 2f * k).roundToInt(), (c.y - R * 0.99f - Anim.WALK_RIGHT.floorY * k).roundToInt()),
                IntSize((FRAME_SIZE * k).roundToInt(), (FRAME_SIZE * k).roundToInt()),
                filterQuality = FilterQuality.High,
            )
        }
    }
}

/** Small step dial for the main screen, bottom left. */
@Composable
fun MiniStepDial(steps: Long, hint: String?, badge: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val nf = remember { NumberFormat.getIntegerInstance() }
    Column(modifier.clickable(remember { MutableInteractionSource() }, null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            NewGlow(badge, Modifier.fillMaxSize())
            val art = rememberDialArt()
            Canvas(Modifier.fillMaxSize()) { drawStepDial(steps, null, null, 1f, detailed = false, art = art) }
            if (badge) NewDot(Modifier.align(Alignment.TopEnd))
        }
        GaugeLabel(nf.format(steps) + " steps", hint ?: GogoLog.nextChestAt(steps)?.let { "chest at ${nf.format(it)}" } ?: "all chests found")
    }
}

@Composable
private fun GaugeLabel(title: String, sub: String) {
    Column(
        Modifier.clip(RoundedCornerShape(10.dp)).background(HudCream.copy(alpha = 0.92f)).padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 15.sp))
        Text(sub, color = HudBrown.copy(alpha = 0.75f), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 11.sp,
            style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 12.sp))
    }
}

/**
 * Focus / Explore switch, bottom left (Raphael, 2026-12-07). A brass knob slides between the two halves;
 * tap a half or swipe the knob. [sub] sits under it (idle steps left, or what she does now).
 */
@Composable
fun ModeSwitch(mode: Mode, sub: String, boost: Boolean, modifier: Modifier = Modifier,
               progress: Pair<String, Float>? = null, search: Pair<String, Float>? = null,
               /** Research +25% for an untouched phone (Raphael, 2026-12-11): a tag beside the walk boost's. */
               undisturbed: Boolean = false,
               /** In Explore: what she does ("Search here" or "Go on a Trail"), as a tag that asks again when tapped. */
               roam: String? = null, onRoam: () -> Unit = {},
               /** On a Trail: Focus sends her home, so its half reads "Focus ⌂" (Raphael, 2026-12-11). */
               focusHome: Boolean = false,
               /** A small floating hint above the search bar, and a soft gold glow around it (Raphael, 2026-12-11). */
               searchPrompt: String? = null, onMode: (Mode) -> Unit) {
    val pos by animateFloatAsState(if (mode == Mode.EXPLORE) 1f else 0f, tween(280), label = "mode")
    Column(modifier.padding(bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (boost || (undisturbed && progress == null) || roam != null) Row(Modifier.padding(bottom = 3.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            @Composable fun tag(text: String, bg: Color, onClick: (() -> Unit)? = null) = Text(text, color = HudBrown, fontFamily = Cormorant,
                fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(bg)
                    .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                    .padding(horizontal = 8.dp, vertical = if (onClick != null) 3.dp else 1.dp))
            if (boost) tag("Walk boost +25%", StepTealLight.copy(alpha = 0.95f))
            // With a purification bar on show, the bonus sits on the bar itself (below).
            if (undisturbed && progress == null) tag("Undisturbed +25%", StepTealLight.copy(alpha = 0.95f))
            // The remembered Explore choice, with a swap mark: tap to change it (Raphael, 2026-12-11).
            if (roam != null) tag("$roam  ⇄", HudCream.copy(alpha = 0.95f), onRoam)
        }
        // A purification under way: what it is, and a bar.
        if (progress != null) {
            // Undisturbed +25% (Raphael, 2026-12-11): the bonus speeds up this very bar (research minutes purify),
            // so a slow gold glow runs round it and a small tag sits on its corner.
            val shine = if (undisturbed) rememberInfiniteTransition(label = "undist")
                .animateFloat(0.2f, 0.75f, infiniteRepeatable(tween(2400), RepeatMode.Reverse), label = "undistA").value else 0f
            Box(Modifier.padding(top = if (undisturbed) 8.dp else 0.dp)) {
                Column(Modifier.padding(bottom = 4.dp).width(212.dp).tutorialTarget("bar")
                    .then(if (undisturbed) Modifier.border(2.dp, Brass1.copy(alpha = shine), RoundedCornerShape(10.dp)) else Modifier)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HudBrown.copy(alpha = 0.9f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text(progress.first, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        maxLines = 1, style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 14.sp))
                    Spacer(Modifier.height(3.dp))
                    GoldBar(progress.second, BarColor.TEAL, height = 8.dp)
                }
                if (undisturbed) Text("Undisturbed +25%", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    fontSize = 12.sp, maxLines = 1,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-10).dp).clip(RoundedCornerShape(8.dp))
                        .background(StepTealLight.copy(alpha = 0.97f)).padding(horizontal = 6.dp, vertical = 1.dp))
            }
        } else if (search != null) {
            // A prompt: white, small, with a dark shadow so it reads on any painting. It points the player at the bar.
            if (searchPrompt != null) {
                Text(searchPrompt, color = Color.White, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    style = TextStyle(lineHeight = 14.sp, shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.85f),
                        Offset(0f, 1.5f), 5f)),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.width(230.dp).padding(bottom = 3.dp))
            }
            val glow = if (searchPrompt != null) rememberInfiniteTransition(label = "legGlow")
                .animateFloat(0.25f, 0.9f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "legGlowA").value else 0f
            // A Scene search, in the same place and frame: Gogo's head moves along the path.
            SearchTrack(search.first, search.second, Modifier.padding(bottom = 4.dp).width(212.dp).tutorialTarget("bar")
                .then(if (glow > 0f) Modifier.border(2.dp, Brass1.copy(alpha = glow), RoundedCornerShape(10.dp)) else Modifier)
                .clip(RoundedCornerShape(10.dp))
                .background(HudBrown.copy(alpha = 0.9f)).padding(start = 6.dp, end = 6.dp, top = 3.dp))
        }
        BoxWithConstraints(
            Modifier.width(212.dp).height(48.dp).tutorialTarget("mode")
                .clip(RoundedCornerShape(24.dp)).background(HudBrown.copy(alpha = 0.93f))
                .border(2.dp, Brush.verticalGradient(listOf(Brass1, Brass3)), RoundedCornerShape(24.dp))
                .pointerInput(mode) {
                    detectTapGestures { o -> onMode(if (o.x < size.width / 2) Mode.FOCUS else Mode.EXPLORE) }
                }
                .pointerInput(mode) {
                    var dx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dx = 0f },
                        onDragEnd = { if (dx > 24f) onMode(Mode.EXPLORE) else if (dx < -24f) onMode(Mode.FOCUS) },
                    ) { _, d -> dx += d }
                }
        ) {
            val half = maxWidth / 2
            // The knob.
            Box(
                Modifier.offset(x = (half - 2.dp) * pos).padding(4.dp).width(half - 6.dp).fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(listOf(Brass1, Brass2, Brass3)))
            )
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                // Each half is a tutorial target of its own, so a spotlight can light (and let through) only one.
                ModeHalf(if (focusHome) "Focus ⌂" else "Focus", R.drawable.ui_ic_quill, 1f - pos, Modifier.weight(1f).tutorialTarget("focus"))
                ModeHalf("Explore", R.drawable.ui_ic_steps, pos, Modifier.weight(1f).tutorialTarget("explore"))
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(sub, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic, fontSize = 12.sp,
            style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 13.sp), maxLines = 1,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(HudCream.copy(alpha = 0.92f)).padding(horizontal = 8.dp, vertical = 1.dp))
    }
}

@Composable
private fun ModeHalf(label: String, icon: Int, on: Float, modifier: Modifier) {
    Row(modifier.fillMaxHeight(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Image(painterResource(icon), null, Modifier.size(26.dp))
        Spacer(Modifier.width(4.dp))
        val col = androidx.compose.ui.graphics.lerp(HudCream.copy(alpha = 0.7f), DialInk, on)
        Text(label, color = col, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

/**
 * Research gauge: Raphael's distillery (2026-12-05). The turquoise liquid rises from the bottom as the
 * Research level progresses ([frac]); bubbles rise in the big flask while she researches.
 */
@Composable
fun Distillery(frac: Float, title: String, sub: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val t by rememberInfiniteTransition(label = "still").animateFloat(
        0f, 1f, infiniteRepeatable(tween(4_000, easing = LinearEasing), RepeatMode.Restart), label = "t"
    )
    val empty = ImageBitmap.imageResource(R.drawable.ui_still_empty)
    val liquid = ImageBitmap.imageResource(R.drawable.ui_still_liquid)
    // A proper sprite in the corner, about 8% of the screen (Raphael, 2026-12-05); the label sits on its base.
    Box(modifier.clickable(remember { MutableInteractionSource() }, null, onClick = onClick),
        contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.padding(bottom = 18.dp).size(150.dp)) { drawDistillery(frac.coerceIn(0f, 1f), t, active, empty, liquid) }
        GaugeLabel(title, sub)
    }
}

/** Top and bottom of the liquid in the art, as fractions of its height. */
private const val LIQ_TOP = 0.048f
private const val LIQ_BOT = 0.859f

private fun DrawScope.drawDistillery(frac: Float, t: Float, active: Boolean, empty: ImageBitmap, liquid: ImageBitmap) {
    val w = size.width
    val h = size.height
    val dst = IntSize(w.roundToInt(), h.roundToInt())
    drawImage(empty, IntOffset.Zero, IntSize(empty.width, empty.height), IntOffset.Zero, dst, filterQuality = FilterQuality.High)
    if (frac <= 0f) return
    val f = 0.04f + 0.96f * frac
    val level = h * (LIQ_BOT - (LIQ_BOT - LIQ_TOP) * f)
    clipRect(top = level) {
        drawImage(liquid, IntOffset.Zero, IntSize(liquid.width, liquid.height), IntOffset.Zero, dst, filterQuality = FilterQuality.High)
    }
    // Bubbles in the big flask, below the liquid's surface.
    if (active) {
        val fc = Offset(0.266f * w, 0.63f * h)
        val bottom = fc.y + 0.08f * h
        val top = maxOf(level, fc.y - 0.09f * h)
        if (top < bottom) for (i in 0 until 5) {
            val bt = (t * 1.5f + i * 0.21f) % 1f
            val bx = fc.x + (i - 2) * 0.045f * w
            val by = bottom - bt * (bottom - top)
            drawCircle(Color.White.copy(alpha = 0.75f * (1f - bt)), (0.6f + i % 3 * 0.35f) * h / 100f, Offset(bx, by))
        }
    }
}

// ---------------------------------------------------------------- "new" markers

/** Soft pulsing glow behind something that has news. */
@Composable
fun NewGlow(on: Boolean, modifier: Modifier = Modifier) {
    if (!on) return
    val p by rememberInfiniteTransition(label = "glow").animateFloat(
        0.35f, 0.85f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "p"
    )
    Canvas(modifier) {
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE9A8).copy(alpha = p), Color(0xFF7FF0E6).copy(alpha = p * 0.4f), Color.Transparent)),
            size.minDimension * 0.62f)
    }
}

/** Small red dot with a gold rim, the usual "something new here" mark. */
@Composable
fun NewDot(modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFF7A7A), Color(0xFFD32F45))), this.size.minDimension / 2)
            drawCircle(Brass1, this.size.minDimension / 2, style = Stroke(this.size.minDimension * 0.12f))
        }
        Text("!", color = Color.White, fontSize = (size.value * 0.7f).sp, fontWeight = FontWeight.Bold,
            style = TextStyle(lineHeight = (size.value * 0.7f).sp))
    }
}

// ---------------------------------------------------------------- Steps screen

/** One chest of today's track: still to earn (dim, its step count), earned (closed, tap to open) or opened. */
private enum class Slot { LOCKED, COMING, WAITING, OPENED }

private fun stepLabel(t: Long) = if (t % 1000 == 0L) "${t / 1000}k" else if (t > 1000) "${t / 1000}.${t % 1000 / 100}k" else "$t"

@Composable
private fun ChestSlot(label: String?, state: Slot, bob: Float = 0f, pointer: Boolean = false, onTap: () -> Unit = {}) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(38.dp)) {
        when (state) {
            Slot.OPENED -> ChestIcon(open = true, modifier = Modifier.size(36.dp, 30.dp))
            Slot.WAITING -> ChestIcon(open = false, modifier = Modifier.size(36.dp, 30.dp).offset(y = (-3f * bob).dp)
                .clip(RoundedCornerShape(6.dp)).clickable(onClick = onTap))
            // Reached but not handed out yet (the next sync gives it): closed, not tappable.
            Slot.COMING -> ChestIcon(open = false, modifier = Modifier.size(36.dp, 30.dp).alpha(0.6f))
            Slot.LOCKED -> Box(Modifier.size(36.dp, 30.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(30.dp, 24.dp)) {
                    val w = size.width; val h = size.height
                    val base = Color(0xFF5A4030)
                    drawRoundRect(base.copy(alpha = 0.55f), Offset(0f, h * 0.3f), Size(w, h * 0.7f), CornerRadius(3f))
                    drawRoundRect(base.copy(alpha = 0.45f), Offset(0f, 0f), Size(w, h * 0.38f), CornerRadius(5f))
                    drawRoundRect(Brass1.copy(alpha = 0.4f), Offset(0f, 0f), Size(w, h), CornerRadius(4f), style = Stroke(2f))
                    drawLine(Brass1.copy(alpha = 0.4f), Offset(0f, h * 0.38f), Offset(w, h * 0.38f), strokeWidth = 2f)
                    drawRect(Brass1.copy(alpha = 0.4f), Offset(w * 0.42f, h * 0.3f), Size(w * 0.16f, h * 0.22f))
                }
            }
        }
        if (label != null) Text(label, color = Parch.Ink.copy(alpha = if (state == Slot.LOCKED) 0.5f else 0.9f), fontSize = 11.sp,
            style = TextStyle(fontFeatureSettings = "lnum"))
        if (pointer) PointerHand(0f, 32.dp, Modifier.offset(y = (4f * bob).dp))
    }
}

@Composable
fun StepsPanel(
    steps: Long, explore: Levels.Lv, dayProgress: Float, phoneMin: Long, chestsWaiting: Int,
    realSteps: Long, idleSteps: Long, boost: Boolean, onClose: () -> Unit, research: Levels.Lv? = null,
    /** The chest lesson, and a tap on a waiting chest. */
    lesson: Boolean = false, onOpenChest: () -> Unit = {},
) {
    val ctx = LocalContext.current
    val nf = remember { NumberFormat.getIntegerInstance() }
    val tm = rememberTextMeasurer()
    val frames = remember { SpriteBank.frames(ctx, Anim.WALK_RIGHT) }
    val art = rememberDialArt()
    val anim = rememberInfiniteTransition(label = "dial")
    val f by anim.animateFloat(0f, 8f, infiniteRepeatable(tween(8 * 110, easing = LinearEasing)), label = "f")
    // The gauge sweeps up to today's steps when the screen opens.
    val sweep by androidx.compose.animation.core.animateFloatAsState(1f, tween(1_200), label = "sweep")
    BigPanel(if (research != null) "Steps and levels" else "Steps", onClose) {
        Row(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxHeight().aspectRatio(1f), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawStepDial(steps, tm, frames[f.toInt().coerceIn(0, 7)], sweep, detailed = true, art = art, dayFrac = dayProgress)
                }
            }
            Spacer(Modifier.width(18.dp))
            val scroll = rememberScrollState()
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(nf.format(steps), color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 40.sp,
                    style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 40.sp))
                Text("steps today: ${nf.format(realSteps)} walked with you, ${nf.format(idleSteps)} / ${nf.format(GogoLog.IDLE_STEPS_PER_DAY)} explored on her own",
                    color = Parch.Ink.copy(alpha = 0.7f), fontSize = 13.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                Text(
                    if (boost) "Walk boost on: +25% research today, and every real step counts +25% for exploration."
                    else "Walk ${nf.format(GogoLog.WALK_BOOST_STEPS - realSteps)} more real steps for the walk boost: +25% research today. Real steps always count +25% for exploration.",
                    color = if (boost) Parch.Accent else Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                Spacer(Modifier.height(4.dp))
                // Sections in cards like the Craft recipes; the chests on a darker one so they stand out (Raphael, 2026-12-10).
                Column(Modifier.panelCard(dark = true), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Today's chests as one track (Raphael, 2026-12-11): each milestone shows opened, waiting (tap it) or
                // still to earn with its step count, so the day's progress and the next reward read at a glance.
                // Chests left over from earlier days get their own row; they are opened first.
                val credited = remember(steps, chestsWaiting) { GogoLog.chestsCreditedToday(ctx) }
                val waitToday = minOf(chestsWaiting, credited)
                val openToday = credited - waitToday
                val carry = chestsWaiting - waitToday
                val total = GogoLog.CHEST_STEPS.size
                val bob = rememberInfiniteTransition(label = "chestBob")
                    .animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "chestBobA").value
                // The chest lesson: the pointing finger under the next chest to open.
                val guide = lesson && chestsWaiting > 0
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("Daily chests", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                        modifier = Modifier.weight(1f))
                    Text("$openToday / $total opened", color = Parch.Ink.copy(alpha = 0.8f), fontFamily = Cormorant,
                        fontWeight = FontWeight.Bold, fontSize = 15.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                }
                if (chestsWaiting > 0) Text(if (guide) "Tap the chests!" else "Tap to open chests!", color = Parch.Title,
                    fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    fontSize = (21f + 1.5f * bob).sp, style = TextStyle(lineHeight = 24.sp))
                if (carry > 0) {
                    Text("From earlier days", color = Parch.Ink.copy(alpha = 0.7f), fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Top) {
                        repeat(minOf(carry, total)) { i ->
                            ChestSlot(null, Slot.WAITING, bob = if (i == 0) bob else 0f, pointer = i == 0 && guide, onTap = onOpenChest)
                        }
                        if (carry > total) Text("+${carry - total}", color = Parch.Ink, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Top) {
                    GogoLog.CHEST_STEPS.forEachIndexed { i, t ->
                        val state = when {
                            i < openToday -> Slot.OPENED
                            i < credited -> Slot.WAITING
                            steps >= t -> Slot.COMING
                            else -> Slot.LOCKED
                        }
                        val first = carry == 0 && i == openToday && state == Slot.WAITING
                        ChestSlot(stepLabel(t), state, bob = if (first) bob else 0f, pointer = first && guide, onTap = onOpenChest)
                    }
                }
                val next = GogoLog.nextChestAt(steps)
                Text(
                    when {
                        next != null -> "Next chest at ${nf.format(next)} steps, ${nf.format(next - steps)} to go."
                        chestsWaiting > 0 -> "All $total chests found today!"
                        else -> "All $total chests found and opened today. New chests tomorrow!"
                    },
                    color = Parch.Ink.copy(alpha = 0.8f), fontSize = 13.sp, style = TextStyle(fontFeatureSettings = "lnum")
                )
                if (guide) Text("Each chest holds red crystals.", color = Parch.Ink.copy(alpha = 0.7f), fontSize = 12.sp)
                }
                Column(Modifier.panelCard(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("Exploration", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text("Lv ${explore.level}", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                        style = TextStyle(fontFeatureSettings = "lnum"))
                }
                GoldBar(explore.frac, BarColor.TEAL, height = 10.dp)
                Text(if (explore.max) "Max level for the demo!" else "${nf.format(explore.intoLevel)} / ${nf.format(explore.span)} points to level ${explore.level + 1}",
                    color = Parch.Ink.copy(alpha = 0.65f), fontSize = 11.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                }
                if (research != null) Column(Modifier.panelCard(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("Research", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                        Text("Lv ${research.level}", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                            style = TextStyle(fontFeatureSettings = "lnum"))
                    }
                    GoldBar(research.frac, BarColor.AMBER, height = 10.dp)
                    Text(if (research.max) "Max level for the demo!" else "${nf.format(research.intoLevel)} / ${nf.format(research.span)} min of research to level ${research.level + 1}. Each level brings a discovery.",
                        color = Parch.Ink.copy(alpha = 0.65f), fontSize = 11.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                }
                Column(Modifier.panelCard(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("Progress of the day", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text("${(dayProgress * 100).toInt()}%", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                        style = TextStyle(fontFeatureSettings = "lnum"))
                }
                GoldBar(dayProgress, BarColor.LILAC, height = 10.dp)
                Text("Shown by the short hand. Steps and research both fill it: ${nf.format(steps)} steps and ${Story.duration(phoneMin)} of research so far.",
                    color = Parch.Ink.copy(alpha = 0.65f), fontSize = 11.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                }
            }
            Spacer(Modifier.width(6.dp))
            ColumnScrollBar(scroll, Modifier.width(5.dp).fillMaxHeight().padding(vertical = 6.dp))
        }
    }
}

/** Remembers what each menu held when it was last opened. */
object Seen {
    const val CRYSTALS = "_crystals"
    fun counts(p: android.content.SharedPreferences, key: String): Map<String, Int> = try {
        val o = org.json.JSONObject(p.getString(key, "{}")!!)
        o.keys().asSequence().associateWith { o.getInt(it) }
    } catch (e: Exception) { emptyMap() }
    fun saveCounts(p: android.content.SharedPreferences, key: String, m: Map<String, Int>) =
        p.edit().putString(key, org.json.JSONObject(m).toString()).apply()
    fun ids(p: android.content.SharedPreferences, key: String): Set<String> = p.getStringSet(key, emptySet())!!.toSet()
    fun saveIds(p: android.content.SharedPreferences, key: String, s: Set<String>) = p.edit().putStringSet(key, s).apply()
    /** Items a scripted lesson handed over count as seen: the lesson already shows them, so they get no dot. */
    fun given(ctx: android.content.Context, items: List<Item>) {
        val p = ctx.getSharedPreferences("gogo_ui", android.content.Context.MODE_PRIVATE)
        val ever = Loot.everFound(ctx)
        saveCounts(p, "givenItems", counts(p, "givenItems") + items.distinct().associate { it.id to (ever[it] ?: 0) })
    }
}

/** A section card on parchment, as in the Craft window: soft ink fill, gold edge. [dark] for what should stand out. */
fun Modifier.panelCard(dark: Boolean = false): Modifier = this.fillMaxWidth().clip(RoundedCornerShape(12.dp))
    .background(Parch.Ink.copy(alpha = if (dark) 0.2f else 0.08f))
    .border(1.2.dp, Parch.Gold.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
    .padding(horizontal = 12.dp, vertical = 8.dp)

/** The Craft window's gold scroll bar, for a plain scrolling column. Hidden when everything fits. */
@Composable
fun ColumnScrollBar(state: androidx.compose.foundation.ScrollState, modifier: Modifier) {
    if (state.maxValue <= 0) return
    Canvas(modifier) {
        val track = size.height
        val view = track // the column is as tall as the bar
        val thumb = (track * view / (view + state.maxValue)).coerceAtLeast(24.dp.toPx())
        val top = (track - thumb) * state.value / state.maxValue.toFloat()
        drawRoundRect(Parch.Ink.copy(alpha = 0.12f), cornerRadius = CornerRadius(size.width / 2))
        drawRoundRect(Parch.Gold, topLeft = Offset(0f, top), size = Size(size.width, thumb), cornerRadius = CornerRadius(size.width / 2))
    }
}


/** A red step chest, closed or with its lid up and a glow inside. */
@Composable
fun ChestIcon(open: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.size(48.dp, 40.dp)) {
        val w = size.width; val h = size.height
        val body = Offset(w * 0.08f, h * 0.42f)
        val bodySize = Size(w * 0.84f, h * 0.52f)
        if (open) {
            // The glow of the red crystals, then the lid tipped back.
            drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFFFF8A8A), Color.Transparent),
                Offset(w / 2, h * 0.42f), w * 0.45f), w * 0.45f, Offset(w / 2, h * 0.42f))
            drawRoundRect(ChestRed.copy(alpha = 0.85f), Offset(w * 0.12f, h * 0.06f), Size(w * 0.76f, h * 0.26f), CornerRadius(6f))
            drawRoundRect(Brass1, Offset(w * 0.12f, h * 0.06f), Size(w * 0.76f, h * 0.26f), CornerRadius(6f), style = Stroke(2.5f))
            drawCircle(Color(0xFFE8455A), w * 0.07f, Offset(w * 0.42f, h * 0.44f))
            drawCircle(Color(0xFFFF6F7F), w * 0.06f, Offset(w * 0.58f, h * 0.42f))
        } else {
            drawRoundRect(ChestRed, Offset(w * 0.08f, h * 0.18f), Size(w * 0.84f, h * 0.3f), CornerRadius(8f))
            drawRoundRect(Brass1, Offset(w * 0.08f, h * 0.18f), Size(w * 0.84f, h * 0.3f), CornerRadius(8f), style = Stroke(2.5f))
        }
        drawRoundRect(ChestRed, body, bodySize, CornerRadius(5f))
        drawRoundRect(Brass1, body, bodySize, CornerRadius(5f), style = Stroke(2.5f))
        drawRect(Brass1, Offset(w * 0.44f, h * 0.42f), Size(w * 0.12f, h * 0.18f))
    }
}

/**
 * A chest opened in the Steps menu: a small scroll with the red crystal icon and what it held (Raphael, 2026-12-11).
 * During the chest lesson it also says what red crystals are for, and after the last chest, how to go back.
 */
@Composable
fun ChestPopup(reds: Int, last: Boolean, lesson: Boolean, onOk: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f))
        .clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {},
        contentAlignment = Alignment.Center) {
        Column(Modifier.width(320.dp).clip(RoundedCornerShape(14.dp)).background(HudBrown).padding(3.dp)
            .clip(RoundedCornerShape(11.dp)).background(Color(0xFFF6EAD0))
            .border(1.5.dp, Color(0xFFC9963A), RoundedCornerShape(11.dp)).padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(R.drawable.ui_ic_crystal), null, Modifier.size(56.dp), colorFilter = RedCrystal)
            Spacer(Modifier.height(6.dp))
            Text("You found $reds red crystals!", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            if (lesson) {
                Spacer(Modifier.height(4.dp))
                Text("In Focus, Gogo purifies red crystals into turquoise ones, and turquoise crystals mend the Scenes.",
                    color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                if (last) {
                    Spacer(Modifier.height(4.dp))
                    Text("Every chest is open. Close Steps to go back to Gogo.", color = Parch.Ink, fontFamily = Cormorant,
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            Spacer(Modifier.height(10.dp))
            ScrollButton("OK", main = true, onClick = onOk)
        }
    }
}
