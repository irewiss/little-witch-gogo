package com.littlewitch.gogo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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

/**
 * A Victorian clock face used as the step gauge: brass gear rim, roman numerals, a teal arc that fills
 * clockwise from XII (full at [DIAL_STEPS]), a chest mark at every daily chest, and an ornate hand.
 * With [gogo], she walks on top of the rim at the tip of the gauge.
 */
private fun DrawScope.drawStepDial(
    steps: Long, tm: TextMeasurer?, gogo: ImageBitmap?, sweep: Float, detailed: Boolean,
) {
    val c = Offset(size.width / 2, size.height / 2)
    val gogoRoom = if (gogo != null) 0.30f else 0f
    val R = min(size.width, size.height) / 2 * (1f - gogoRoom) // outer radius of the gear rim
    val u = R / 100f
    val angle = angleFor(steps)

    // Gear teeth around the rim.
    val teeth = if (detailed) 36 else 18
    val gear = Path()
    for (i in 0 until teeth * 2) {
        val a0 = i * 180f / teeth
        val rr = if (i % 2 == 0) R else R * 0.94f
        val p1 = polar(c, rr, a0); val p2 = polar(c, rr, a0 + 180f / teeth)
        if (i == 0) gear.moveTo(p1.x, p1.y) else gear.lineTo(p1.x, p1.y)
        gear.lineTo(p2.x, p2.y)
    }
    gear.close()
    drawPath(gear, Brush.sweepGradient(listOf(Brass2, Brass1, Brass3, Brass2, Brass1, Brass3, Brass2), c))
    drawPath(gear, DialInk, style = Stroke(1.6f * u))
    // Bezel and face.
    drawCircle(Brush.radialGradient(listOf(Brass1, Brass3), c, R * 0.92f), R * 0.90f, c)
    drawCircle(DialInk, R * 0.90f, c, style = Stroke(1.4f * u))
    drawCircle(Brush.radialGradient(listOf(Face1, Face2), c, R * 0.84f), R * 0.82f, c)
    drawCircle(DialInk.copy(alpha = 0.6f), R * 0.82f, c, style = Stroke(1f * u))

    // Gauge track and fill.
    val tr = R * 0.70f
    val tw = 9f * u
    val tl = Offset(c.x - tr, c.y - tr)
    drawArc(DialInk.copy(alpha = 0.18f), 0f, 360f, false, tl, Size(tr * 2, tr * 2), style = Stroke(tw))
    if (angle > 0f) {
        drawArc(
            Brush.sweepGradient(listOf(StepTealLight, StepTeal, StepTealLight), c), -90f, angle * sweep, false, tl,
            Size(tr * 2, tr * 2), style = Stroke(tw, cap = StrokeCap.Round)
        )
    }
    // Minute ticks and numerals.
    for (i in 0 until 60) {
        val a = i * 6f
        val major = i % 5 == 0
        drawLine(DialInk.copy(alpha = if (major) 0.8f else 0.35f), polar(c, R * 0.80f, a), polar(c, R * (if (major) 0.75f else 0.775f), a),
            strokeWidth = (if (major) 1.6f else 0.8f) * u)
    }
    if (tm != null) {
        val st = TextStyle(color = DialInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = (9f * u).toSp())
        ROMAN.forEachIndexed { i, n ->
            val l = tm.measure(n, st)
            val p = polar(c, R * 0.555f, i * 30f)
            drawText(l, topLeft = Offset(p.x - l.size.width / 2f, p.y - l.size.height / 2f))
        }
    }
    // A chest mark at every daily chest: red when reached.
    GogoLog.CHEST_STEPS.forEach { t ->
        val p = polar(c, tr, angleFor(t))
        val got = steps >= t
        val s = (if (detailed) 6.5f else 7.5f) * u
        rotate(angleFor(t), p) {
            drawRoundRect(if (got) ChestRed else Color(0xFF6B4A33), Offset(p.x - s, p.y - s * 0.75f), Size(s * 2, s * 1.5f), CornerRadius(s * 0.3f))
            drawRoundRect(Brass1, Offset(p.x - s, p.y - s * 0.75f), Size(s * 2, s * 1.5f), CornerRadius(s * 0.3f), style = Stroke(0.9f * u))
            drawLine(Brass1, Offset(p.x - s, p.y - s * 0.15f), Offset(p.x + s, p.y - s * 0.15f), strokeWidth = 0.9f * u)
        }
    }
    // The hand: a slim spear with a fleur-shaped counterweight.
    rotate(angle * sweep, c) {
        val tip = Offset(c.x, c.y - R * 0.62f)
        val hand = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(c.x + 3.2f * u, c.y - R * 0.48f)
            lineTo(c.x + 1.6f * u, c.y)
            lineTo(c.x - 1.6f * u, c.y)
            lineTo(c.x - 3.2f * u, c.y - R * 0.48f)
            close()
        }
        drawPath(hand, DialInk)
        drawCircle(DialInk, 5f * u, Offset(c.x, c.y + R * 0.16f))
        drawCircle(Brass1, 2.2f * u, Offset(c.x, c.y + R * 0.16f))
        drawCircle(DialInk, 4f * u, Offset(c.x, c.y - R * 0.40f), style = Stroke(1.4f * u))
    }
    drawCircle(Brush.radialGradient(listOf(Brass1, Brass3), c, 6f * u), 6f * u, c)
    drawCircle(DialInk, 6f * u, c, style = Stroke(1.2f * u))

    // Gogo on top of the rim, at the tip of the gauge.
    if (gogo != null) {
        val k = R * 0.62f / FRAME_SIZE
        withTransform({ rotate(angle * sweep, c) }) {
            drawImage(
                gogo, IntOffset.Zero, IntSize(gogo.width, gogo.height),
                IntOffset((c.x - FRAME_SIZE / 2f * k).roundToInt(), (c.y - R * 0.97f - Anim.WALK_RIGHT.floorY * k).roundToInt()),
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
            Canvas(Modifier.fillMaxSize()) { drawStepDial(steps, null, null, 1f, detailed = false) }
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
 * Research gauge: a glass alembic on a brass stand. The flask fills with amber as the Research level
 * progresses ([frac]), bubbles rise, and a drop falls into the small vial now and then.
 */
@Composable
fun Distillery(frac: Float, title: String, sub: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val t by rememberInfiniteTransition(label = "still").animateFloat(
        0f, 1f, infiniteRepeatable(tween(4_000, easing = LinearEasing), RepeatMode.Restart), label = "t"
    )
    Column(modifier.clickable(remember { MutableInteractionSource() }, null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(width = 112.dp, height = 96.dp)) { drawDistillery(frac.coerceIn(0f, 1f), t, active) }
        GaugeLabel(title, sub)
    }
}

private fun DrawScope.drawDistillery(frac: Float, t: Float, active: Boolean) {
    val u = size.height / 100f
    val fc = Offset(38f * u, 58f * u) // flask centre
    val fr = 27f * u
    val glass = Color.White
    // Stand: brass ring and legs under the flask, a little burner flame when active.
    drawLine(Brass3, Offset(fc.x - 20 * u, 97 * u), Offset(fc.x - 14 * u, 82 * u), strokeWidth = 3 * u)
    drawLine(Brass3, Offset(fc.x + 20 * u, 97 * u), Offset(fc.x + 14 * u, 82 * u), strokeWidth = 3 * u)
    if (active) {
        val fl = 4f * u * (1f + 0.25f * sin(t * 2 * PI.toFloat() * 6))
        drawOval(Brush.radialGradient(listOf(Color(0xFFFFF1B0), Color(0xFFFF9A2E), Color.Transparent), Offset(fc.x, 92 * u), fl * 1.6f),
            Offset(fc.x - fl, 92 * u - fl * 1.6f), Size(fl * 2, fl * 2.6f))
    }
    // Condenser tube from the neck down into the vial on the right.
    val tube = Path().apply {
        moveTo(fc.x + 4 * u, fc.y - fr - 14 * u)
        cubicTo(fc.x + 22 * u, fc.y - fr - 26 * u, 78 * u, 14 * u, 86 * u, 52 * u)
    }
    drawPath(tube, Brass3, style = Stroke(4.2f * u, cap = StrokeCap.Round))
    drawPath(tube, Brass1, style = Stroke(1.8f * u, cap = StrokeCap.Round))
    // Receiving vial.
    val vx = 86 * u; val vTop = 56 * u; val vBot = 92 * u
    drawRoundRect(glass.copy(alpha = 0.16f), Offset(vx - 8 * u, vTop), Size(16 * u, vBot - vTop), CornerRadius(7 * u))
    val vialLevel = vBot - (vBot - vTop) * (0.15f + 0.55f * frac)
    drawRoundRect(Color(0xFF6FD0D0).copy(alpha = 0.85f), Offset(vx - 7 * u, vialLevel), Size(14 * u, vBot - vialLevel - 1 * u), CornerRadius(6 * u))
    drawRoundRect(glass.copy(alpha = 0.85f), Offset(vx - 8 * u, vTop), Size(16 * u, vBot - vTop), CornerRadius(7 * u), style = Stroke(1.6f * u))
    // A drop falling from the tube into the vial.
    if (active) {
        val dt = (t * 2f) % 1f
        if (dt < 0.6f) drawCircle(Color(0xFF6FD0D0), 1.8f * u, Offset(vx, 54 * u + dt / 0.6f * (vialLevel - 54 * u)))
    }
    // Flask: round body and a neck.
    val body = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(fc, fr))
        addRect(androidx.compose.ui.geometry.Rect(fc.x - 6 * u, fc.y - fr - 16 * u, fc.x + 6 * u, fc.y - fr + 4 * u))
    }
    drawPath(body, glass.copy(alpha = 0.14f))
    // Liquid, clipped to the round body.
    val level = fc.y + fr - 2 * fr * (0.08f + 0.86f * frac)
    clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(fc, fr - 1.2f * u)) }) {
        val wave = Path().apply {
            moveTo(fc.x - fr, fc.y + fr)
            lineTo(fc.x - fr, level)
            var x = fc.x - fr
            while (x <= fc.x + fr) {
                lineTo(x, level + 1.6f * u * sin((x / u) * 0.22f + t * 2 * PI.toFloat() * 2))
                x += 2 * u
            }
            lineTo(fc.x + fr, fc.y + fr)
            close()
        }
        drawPath(wave, Brush.verticalGradient(listOf(Color(0xFFFFE7A8), Color(0xFFF2B950), Color(0xFFC9852A)), level, fc.y + fr))
        if (active) {
            for (i in 0 until 5) {
                val bt = (t * 1.5f + i * 0.21f) % 1f
                val bx = fc.x - fr * 0.5f + fr * (i * 0.23f)
                val by = fc.y + fr - bt * (fc.y + fr - level)
                drawCircle(Color.White.copy(alpha = 0.7f * (1f - bt)), (1.2f + i % 3) * u * 0.8f, Offset(bx, by))
            }
        }
    }
    // Glass outline and highlights.
    drawCircle(glass.copy(alpha = 0.9f), fr, fc, style = Stroke(1.8f * u))
    drawRect(glass.copy(alpha = 0.9f), Offset(fc.x - 6 * u, fc.y - fr - 16 * u), Size(12 * u, 18 * u), style = Stroke(1.6f * u))
    drawArc(glass.copy(alpha = 0.6f), 200f, 60f, false, Offset(fc.x - fr * 0.75f, fc.y - fr * 0.75f), Size(fr * 1.5f, fr * 1.5f),
        style = Stroke(2.4f * u, cap = StrokeCap.Round))
    // Cork.
    drawRoundRect(Color(0xFF9C6B45), Offset(fc.x - 5 * u, fc.y - fr - 21 * u), Size(10 * u, 6 * u), CornerRadius(1.5f * u))
    // Glow when nearly full.
    if (frac > 0.85f) drawCircle(Color(0xFFFFE7A8).copy(alpha = 0.18f + 0.12f * sin(t * 2 * PI.toFloat() * 2)), fr * 1.25f, fc)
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

@Composable
private fun ChestSlot(threshold: Long, reached: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(38.dp)) {
        Canvas(Modifier.size(30.dp, 24.dp)) {
            val w = size.width; val h = size.height
            val base = if (reached) ChestRed else Color(0xFF5A4030)
            drawRoundRect(base.copy(alpha = if (reached) 1f else 0.55f), Offset(0f, h * 0.3f), Size(w, h * 0.7f), CornerRadius(3f))
            drawRoundRect(base.copy(alpha = if (reached) 0.85f else 0.45f), Offset(0f, 0f), Size(w, h * 0.38f), CornerRadius(5f))
            drawRoundRect(Brass1.copy(alpha = if (reached) 1f else 0.4f), Offset(0f, 0f), Size(w, h), CornerRadius(4f), style = Stroke(2f))
            drawLine(Brass1.copy(alpha = if (reached) 1f else 0.4f), Offset(0f, h * 0.38f), Offset(w, h * 0.38f), strokeWidth = 2f)
            drawRect(Brass1.copy(alpha = if (reached) 1f else 0.4f), Offset(w * 0.42f, h * 0.3f), Size(w * 0.16f, h * 0.22f))
        }
        Text(if (threshold % 1000 == 0L) "${threshold / 1000}k" else if (threshold > 1000) "${threshold / 1000}.${threshold % 1000 / 100}k" else "$threshold",
            color = Color.White.copy(alpha = if (reached) 0.9f else 0.5f), fontSize = 11.sp, style = TextStyle(fontFeatureSettings = "lnum"))
    }
}

@Composable
fun StepsPanel(
    steps: Long, explore: Levels.Lv, dayProgress: Float, phoneMin: Long, chestsWaiting: Int, onClose: () -> Unit,
) {
    val ctx = LocalContext.current
    val nf = remember { NumberFormat.getIntegerInstance() }
    val tm = rememberTextMeasurer()
    val frames = remember { SpriteBank.frames(ctx, Anim.WALK_RIGHT) }
    val anim = rememberInfiniteTransition(label = "dial")
    val f by anim.animateFloat(0f, 8f, infiniteRepeatable(tween(8 * 110, easing = LinearEasing)), label = "f")
    // The gauge sweeps up to today's steps when the screen opens.
    val sweep by androidx.compose.animation.core.animateFloatAsState(1f, tween(1_200), label = "sweep")
    BigPanel("Steps", onClose) {
        Row(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxHeight().aspectRatio(1f), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawStepDial(steps, tm, frames[f.toInt().coerceIn(0, 7)], sweep, detailed = true)
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(nf.format(steps), color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 40.sp,
                    style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 40.sp))
                Text("steps today", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text("Daily chests", color = Brass1, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    GogoLog.CHEST_STEPS.forEach { ChestSlot(it, steps >= it) }
                }
                val next = GogoLog.nextChestAt(steps)
                Text(
                    (if (next != null) "Next chest at ${nf.format(next)} steps, ${nf.format(next - steps)} to go." else "All nine chests found today!") +
                        if (chestsWaiting > 0) " Gogo has $chestsWaiting to dig up." else "",
                    color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, style = TextStyle(fontFeatureSettings = "lnum")
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("Exploration", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text("Lv ${explore.level}", color = Brass1, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                        style = TextStyle(fontFeatureSettings = "lnum"))
                }
                GoldBar(explore.frac, BarColor.TEAL, height = 10.dp)
                Text("${nf.format(explore.intoLevel)} / ${nf.format(explore.span)} steps to level ${explore.level + 1}",
                    color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("Progress of the day", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text("${(dayProgress * 100).toInt()}%", color = Brass1, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                        style = TextStyle(fontFeatureSettings = "lnum"))
                }
                GoldBar(dayProgress, BarColor.LILAC, height = 10.dp)
                Text("Steps and research both fill it: ${nf.format(steps)} steps and ${Story.duration(phoneMin)} of research so far.",
                    color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, style = TextStyle(fontFeatureSettings = "lnum"))
            }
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
}
