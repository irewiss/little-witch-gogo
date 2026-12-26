package com.littlewitch.gogo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/*
 * Menu polish (2026-12-15, Raphael: "the little tab sidebar that hides the menu icons looks a bit clunky").
 * Everything here is drawn in code, in the colours of the beige parchment UI, so no new art is needed:
 * the menu roll at the right edge, its unrolled sheet, the place plaque, case-file tabs, the close seal,
 * the title flourish, switches and cost chips.
 */

private val PaperLight = Color(0xFFFBF1DA)
private val PaperMid = Color(0xFFF1DFB6)
private val PaperShade = Color(0xFFC9A46A)
private val PaperEdge = Color(0xFF9C7A45)
private val WoodDark = Color(0xFF5A361E)
private val WoodLight = Color(0xFFB27C45)
private val GoldHi = Color(0xFFFBE3A0)
private val GoldLo = Color(0xFF9A6A22)
private val RibbonTeal = Color(0xFF2B7A68)

/** The menu roll's height while closed; it grows to the sheet's height when the menu unrolls. */
private val ROLL_CLOSED = 132.dp
/** The unrolled sheet: 3 rows of medallions. */
val MENU_SHEET_H = 256.dp

/**
 * The rolled-up menu parchment at the right edge of the screen: a paper roll between two wooden knobs, tied with a
 * turquoise ribbon and a gold seal. A small arrow on the seal says it opens. It stays in place when the menu is
 * open: the sheet unrolls out of it to the left, and the roll grows to the sheet's height.
 * While something waits behind it (first time, or a red dot), it nudges out a little every few seconds.
 */
@Composable
fun MenuRollTab(open: Boolean, modifier: Modifier = Modifier, glow: Boolean = false, dot: Boolean = false, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.93f else 1f, label = "rollPress")
    val h by animateDpAsState(if (open) MENU_SHEET_H else ROLL_CLOSED, spring(dampingRatio = 0.75f, stiffness = 380f), label = "rollH")
    val calling = (glow || dot) && !open
    // A 4.2 s cycle: still most of the time, then a small damped wobble out to the left and back.
    val cycle by rememberInfiniteTransition(label = "rollNudge").animateFloat(0f, 1f,
        infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "rollNudgeP")
    val nudge = if (cycle < 0.78f) 0f else ((cycle - 0.78f) / 0.22f).let { q -> -8f * sin(q * 2f * PI.toFloat()).let { kotlin.math.abs(it) } * (1f - q) }
    Box(modifier.width(44.dp).height(h).offset(x = if (calling) nudge.dp else 0.dp).scale(press)
        .clickable(interactionSource = src, indication = null, onClick = debounced(onClick))) {
        if (glow && !open) Glow()
        Canvas(Modifier.fillMaxSize()) { drawMenuRoll(open) }
        if (dot && !open) NewDot(Modifier.align(Alignment.TopStart).offset(x = 2.dp, y = 16.dp))
    }
}

private fun DrawScope.drawMenuRoll(open: Boolean) {
    val w = size.width; val h = size.height
    val d = density
    val left = 9f * d
    val knob = 11f * d
    // A soft shadow on the scene, left of the roll.
    drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)), 0f, left + 4f * d),
        Offset(0f, knob), Size(left + 4f * d, h - knob * 2))
    // The paper roll.
    val body = Brush.horizontalGradient(listOf(PaperShade, PaperMid, PaperLight, PaperMid, PaperShade, PaperEdge), left, w)
    drawRoundRect(body, Offset(left, knob * 0.7f), Size(w - left, h - knob * 1.4f), CornerRadius(5f * d))
    // Rolled layers: faint lines along the roll.
    for (i in 1..3) {
        val x = left + (w - left) * (0.18f + 0.2f * i)
        drawLine(PaperEdge.copy(alpha = 0.18f), Offset(x, knob * 1.2f), Offset(x, h - knob * 1.2f), 1f * d)
    }
    drawRoundRect(PaperEdge, Offset(left, knob * 0.7f), Size(w - left, h - knob * 1.4f), CornerRadius(5f * d), style = Stroke(1.2f * d))
    // The spiral of the rolled paper at both ends.
    for (top in listOf(true, false)) {
        val y = if (top) knob * 0.7f else h - knob * 0.7f - 7f * d
        drawOval(PaperMid, Offset(left, y), Size(w - left, 7f * d))
        drawOval(PaperEdge, Offset(left, y), Size(w - left, 7f * d), style = Stroke(1f * d))
        drawOval(PaperEdge.copy(alpha = 0.7f), Offset(left + (w - left) * 0.3f, y + 1.8f * d), Size((w - left) * 0.4f, 3.4f * d), style = Stroke(0.9f * d))
    }
    // Wooden knobs.
    val wood = Brush.horizontalGradient(listOf(WoodDark, WoodLight, WoodDark), left + 5f * d, w)
    drawRoundRect(wood, Offset(left + 5f * d, 0f), Size(w - left - 5f * d, knob), CornerRadius(4f * d))
    drawRoundRect(wood, Offset(left + 5f * d, h - knob), Size(w - left - 5f * d, knob), CornerRadius(4f * d))
    drawCircle(GoldHi, 2.2f * d, Offset(left + 5f * d + (w - left - 5f * d) * 0.35f, knob * 0.45f))
    drawCircle(GoldHi, 2.2f * d, Offset(left + 5f * d + (w - left - 5f * d) * 0.35f, h - knob * 0.55f))
    // The ribbon and its seal.
    val cy = h / 2f
    drawRect(RibbonTeal, Offset(left, cy - 4.5f * d), Size(w - left, 9f * d))
    drawRect(Color.White.copy(alpha = 0.22f), Offset(left, cy - 4.5f * d), Size(w - left, 2f * d))
    val cx = left + (w - left) * 0.48f
    val r = 12.5f * d
    drawCircle(Color.Black.copy(alpha = 0.25f), r, Offset(cx + 1f * d, cy + 1.5f * d))
    drawCircle(Brush.radialGradient(listOf(GoldHi, Color(0xFFC08A30), GoldLo), Offset(cx - r * 0.3f, cy - r * 0.3f), r * 1.4f), r, Offset(cx, cy))
    drawCircle(Color(0xFF6E4A1A), r, Offset(cx, cy), style = Stroke(1.2f * d))
    drawCircle(Color(0xFF6E4A1A).copy(alpha = 0.5f), r * 0.72f, Offset(cx, cy), style = Stroke(0.8f * d))
    // An arrow on the seal: out to the left when closed, back to the right when open.
    val a = r * 0.36f
    val s = if (open) 1f else -1f
    val chevron = Path().apply {
        moveTo(cx - s * a * 0.45f, cy - a)
        lineTo(cx + s * a * 0.55f, cy)
        lineTo(cx - s * a * 0.45f, cy + a)
    }
    drawPath(chevron, Color(0xFF4A3024), style = Stroke(2.2f * d, cap = StrokeCap.Round))
}

/** The menu sheet unrolled out of the roll: parchment with the medallions on it. */
@Composable
fun MenuSheet(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.height(MENU_SHEET_H).padding(top = 9.dp, bottom = 9.dp)) {
        val panel = androidx.compose.ui.graphics.ImageBitmap.imageResource(R.drawable.kit_panel)
        Box(Modifier.matchParentSize().drawBehind {
            drawSliced(panel, intArrayOf(44, 528), 1, intArrayOf(44, 209), 1, (40.dp.toPx() / 44f).coerceAtMost(1f))
        })
        Box(Modifier.padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)) { content() }
    }
}

/** Pops its content in after [index] × 45 ms, with a little overshoot: menu medallions appear one by one. */
@Composable
fun PopIn(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(60L + index * 45L); a.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 520f)) }
    Box(modifier.graphicsLayer {
        val v = a.value
        scaleX = 0.55f + 0.45f * v; scaleY = 0.55f + 0.45f * v; alpha = v.coerceIn(0f, 1f)
    }) { content() }
}

/** The red "something new" dot, with a cream ring so it reads on any background. */
@Composable
fun NewDot(modifier: Modifier = Modifier, size: Dp = 13.dp) {
    Box(modifier.size(size).shadow(2.dp, CircleShape).clip(CircleShape).background(HudCream).padding(2.dp)
        .clip(CircleShape).background(CrystalRed))
}

/** A small gold compass rose (the Map medallion and the place plaque). */
@Composable
fun CompassIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        drawCircle(Color(0xFFF6E7C6), r * 0.92f, c)
        drawCircle(Color(0xFFC08A30), r * 0.92f, c, style = Stroke(r * 0.12f))
        drawCircle(Color(0xFFC08A30).copy(alpha = 0.5f), r * 0.7f, c, style = Stroke(r * 0.04f))
        fun needle(dx: Float, dy: Float, col: Color, len: Float) {
            val p = Path().apply {
                moveTo(c.x + dx * r * len, c.y + dy * r * len)
                lineTo(c.x + dy * r * 0.18f, c.y - dx * r * 0.18f)
                lineTo(c.x - dx * r * 0.12f, c.y - dy * r * 0.12f)
                lineTo(c.x - dy * r * 0.18f, c.y + dx * r * 0.18f)
                close()
            }
            drawPath(p, col)
        }
        needle(1f, 0f, Color(0xFF9A6A22), 0.62f); needle(-1f, 0f, Color(0xFF9A6A22), 0.62f)
        needle(0f, 1f, Color(0xFF4A3024), 0.78f); needle(0f, -1f, Color(0xFFD0453A), 0.78f)
        drawCircle(GoldHi, r * 0.1f, c)
    }
}

/** A tiny rolled parchment with written lines (the To-Go List button). */
@Composable
fun ListScrollIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        drawRect(Color(0xFFFBF1DA), Offset(w * 0.2f, h * 0.16f), Size(w * 0.6f, h * 0.68f))
        drawRect(PaperEdge, Offset(w * 0.2f, h * 0.16f), Size(w * 0.6f, h * 0.68f), style = Stroke(w * 0.04f))
        drawRoundRect(Color(0xFFC08A30), Offset(w * 0.08f, h * 0.06f), Size(w * 0.84f, h * 0.16f), CornerRadius(h * 0.08f))
        drawRoundRect(Color(0xFFC08A30), Offset(w * 0.08f, h * 0.78f), Size(w * 0.84f, h * 0.16f), CornerRadius(h * 0.08f))
        for (i in 0..2) {
            val y = h * (0.36f + i * 0.13f)
            drawCircle(RibbonTeal, w * 0.04f, Offset(w * 0.3f, y))
            drawLine(Color(0xFF8A7558), Offset(w * 0.38f, y), Offset(w * 0.7f, y), h * 0.045f)
        }
    }
}

/**
 * The place plaque, top centre (the dark brown and gold plaque of the earlier version, which Raphael liked):
 * a compass on the left, the place's name, and the Witchcraft level. A thin lilac bar under it shows the level's
 * progress. Tapping it opens the map, when [onClick] is given.
 */
@Composable
fun PlacePlaque(title: String, level: Int, levelFrac: Float, modifier: Modifier = Modifier, next: String? = null, goal: String? = null,
                /** The goal line's own tap, when it can start right here (the town's last constellation). */
                onGoal: (() -> Unit)? = null, onClick: (() -> Unit)? = null) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.95f else 1f, label = "plaquePress")
    Column(modifier.scale(press).then(if (onClick != null) Modifier.clickable(interactionSource = src, indication = null, onClick = debounced(onClick)) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.width(236.dp).aspectRatio(864f / 240f)) {
            Image(painterResource(R.drawable.ui_plaque), null, Modifier.fillMaxSize())
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val w = maxWidth; val h = maxHeight
                CompassIcon(Modifier.offset(x = w * 0.09f, y = h * 0.18f).size(h * 0.64f))
                // The text sits over the divider drawn in the plaque (x 36%..92%, line at 56%).
                // The biggest size that fits the plaque (19 down to 14 sp), measured: by letter count, 17-letter names
                // dropped to 14 sp while "The Overgrown Temple" still fits at 15 (review 2026-12-16).
                val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                val dens = androidx.compose.ui.platform.LocalDensity.current
                val fitW = with(dens) { (w * 0.6f).roundToPx() }
                val ts = remember(title, fitW) {
                    (19 downTo 14).firstOrNull { n ->
                        measurer.measure(title, TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = n.sp), maxLines = 1, softWrap = false).size.width <= fitW
                    }?.sp ?: 14.sp
                }
                Box(Modifier.offset(x = w * 0.34f).width(w * 0.6f).height(h * 0.55f), contentAlignment = Alignment.BottomCenter) {
                    Text(title, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = ts, maxLines = 1,
                        softWrap = false, overflow = TextOverflow.Clip, textAlign = TextAlign.Center,
                        style = TextStyle(lineHeight = ts), modifier = Modifier.padding(bottom = 1.dp))
                }
                Box(Modifier.offset(x = w * 0.34f, y = h * 0.58f).width(w * 0.6f).height(h * 0.3f), contentAlignment = Alignment.TopCenter) {
                    Text("Witchcraft level $level", color = HudCream.copy(alpha = 0.85f), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp, maxLines = 1, softWrap = false, style = TextStyle(lineHeight = 15.sp))
                }
            }
        }
        GoldBar(levelFrac, BarColor.LILAC, Modifier.width(150.dp).offset(x = 22.dp, y = (-3).dp), height = 7.dp)
        // What the next level brings (loop fix 1): a reason to keep going, always in view.
        if (next != null) Text("Next: $next", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            // Two lines rather than "…": a reward the player can't read is no reason to keep going.
            maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp,
            modifier = Modifier.offset(x = 11.dp).width(214.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xCC4A3024))
                .padding(horizontal = 8.dp, vertical = 1.dp))
        // I2 (review 2026-12-24): the one goal of the moment, from the story (Kamon's circles, then the next town).
        if (goal != null) Text(rich("★ $goal", HudCream), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp).offset(x = 11.dp).width(214.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xCC0F3B39))
                .border(1.dp, Turquoise.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                .then(if (onGoal != null) Modifier.clickable(onClick = debounced(onGoal)) else Modifier).padding(horizontal = 8.dp, vertical = 1.dp))
    }
}

/** One index tab: [key] identifies it. */
data class FileTab(val key: String, val label: String, val dot: Boolean = false)

private val TabFront = Color(0xFF4A2D63)
private val TabBack = Color(0xFF26162F)
private val TabEdge = Color(0xFFC9A257)

/**
 * Index tabs like the ones on an old case file (the earlier version's windows, 2026-12-09): card tabs with sloped
 * sides that overlap a little. The open one is in front, paper-coloured and taller; the others are darker, behind.
 */
@Composable
fun FileTabs(tabs: List<FileTab>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth()) {
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(1.5.dp).background(TabEdge))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy((-5).dp), verticalAlignment = Alignment.Bottom) {
            tabs.forEachIndexed { i, t ->
                val on = t.key == selected
                val shape = CaseTabShape(9.dp)
                Row(Modifier.zIndex(if (on) 100f else (tabs.size - i).toFloat())
                    .padding(top = if (on) 0.dp else 5.dp, bottom = if (on) 0.dp else 1.5.dp)
                    .then(if (on) Modifier.shadow(3.dp, shape) else Modifier)
                    .clip(shape).background(if (on) TabFront else TabBack).border(1.dp, TabEdge, shape)
                    .clickable(onClick = debounced({ onSelect(t.key) }, 250L))
                    .padding(start = 18.dp, end = 18.dp, top = if (on) 6.dp else 4.dp, bottom = if (on) 6.dp else 3.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(t.label, color = if (on) Parch.Title else Parch.Ink.copy(alpha = 0.75f), fontFamily = Cormorant,
                        fontWeight = FontWeight.Bold, fontSize = if (on) tsp(17) else tsp(15), maxLines = 1, softWrap = false,
                        style = TextStyle(fontFeatureSettings = "lnum"))
                    if (t.dot) { Spacer(Modifier.width(4.dp)); NewDot(size = 11.dp) }
                }
            }
        }
    }
}

/** A card index tab: sloped sides, softly rounded top corners, open at the bottom. */
private class CaseTabShape(private val slant: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { slant.toPx() }
        val r = s * 0.7f
        val w = size.width; val h = size.height
        return Outline.Generic(Path().apply {
            moveTo(0f, h)
            lineTo(s * 0.55f, r * 0.6f)
            quadraticBezierTo(s * 0.75f, 0f, s + r * 0.4f, 0f)
            lineTo(w - s - r * 0.4f, 0f)
            quadraticBezierTo(w - s * 0.75f, 0f, w - s * 0.55f, r * 0.6f)
            lineTo(w, h)
            close()
        })
    }
}

/** The close button of a window: a small gold-framed medallion with a cross, on the window's top-right corner. */
@Composable
fun CloseSeal(modifier: Modifier = Modifier, onClose: () -> Unit) {
    // The kit's close button (purple-and-gold windows, 2026-12-17), with a 44 dp touch area.
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.88f else 1f, label = "closePress")
    Box(modifier.size(44.dp).scale(press).clickable(interactionSource = src, indication = null, onClick = debounced(onClose)),
        contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.kit_btn_close), "Close", Modifier.size(38.dp))
    }
}

/** A thin gold line with a small diamond in its middle, under window titles. */
@Composable
fun Flourish(modifier: Modifier = Modifier) {
    // The kit's small divider (star between two gold lines), under window titles.
    Image(painterResource(R.drawable.kit_divider_small), null, modifier.width(180.dp).height(22.dp),
        contentScale = androidx.compose.ui.layout.ContentScale.Fit)
}

/** An on/off switch in the parchment colours. */
@Composable
fun ParchSwitch(on: Boolean) {
    val x by animateFloatAsState(if (on) 1f else 0f, tween(180), label = "switch")
    Box(Modifier.width(46.dp).height(26.dp).clip(RoundedCornerShape(13.dp))
        .background(if (on) CallInk else Parch.Ink.copy(alpha = 0.22f)).padding(3.dp)) {
        Box(Modifier.offset(x = (20 * x).dp).size(20.dp).shadow(2.dp, CircleShape).clip(CircleShape).background(HudCream))
    }
}

/** What a recipe costs, as small chips: the material's icon and "×need" when there is enough (turquoise), "have of need" when short (red). */
@Composable
fun CostChips(save: Save, cost: Map<String, Int>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 2.dp)) {
        cost.forEach { (k, need) ->
            val m = Materials.byId(k) ?: return@forEach
            val have = save.count(k)
            val ok = have >= need
            Row(Modifier.clip(RoundedCornerShape(10.dp)).background(if (ok) CallInk.copy(alpha = 0.1f) else Color(0x26FF8A7A))
                .padding(start = 3.dp, end = 8.dp, top = 1.dp, bottom = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(m.icon), m.name, Modifier.size(22.dp))
                Spacer(Modifier.width(3.dp))
                Text(if (ok) "×$need" else "$have of $need", color = if (ok) CallInk else Color(0xFFFF9A8A), fontWeight = FontWeight.Bold, fontSize = tsp(14),
                    style = TextStyle(fontFeatureSettings = "lnum"))
            }
        }
    }
}
