package com.littlewitch.gogo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.scale
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text

/** UI style guide (ui-style-guide/clean): Cormorant Garamond, cream and gold on dark brown. */
val Cormorant = FontFamily(
    Font(R.font.cormorant_semibold, FontWeight.SemiBold),
    Font(R.font.cormorant_bold, FontWeight.Bold),
)
val HudBrown = Color(0xFF4A3024)
val HudCream = Color(0xFFFFEBD3)
val HudGoldLine = Color(0xFFC9973F)
private val GoldTop = Color(0xFFFBE3A0)
private val GoldMid = Color(0xFFC08A30)
private val TrackDark = Color(0xFF46302A)

enum class BarColor(val top: Color, val mid: Color, val bottom: Color) {
    TEAL(Color(0xFFA6EEEC), Color(0xFF6FD0D0), Color(0xFF3FA7AC)),
    AMBER(Color(0xFFFFE7A8), Color(0xFFF2B950), Color(0xFFC9852A)),
    LILAC(Color(0xFFE8D6FF), Color(0xFFBE9BF2), Color(0xFF8E68C8)),
}

/** Title plaque, top left: book icon, place name, chapter line. With [onMap], a small "Open map" tab hangs below it. */
@Composable
fun TitlePlaque(title: String, subtitle: String, modifier: Modifier = Modifier, onMap: (() -> Unit)? = null,
                onQuest: (() -> Unit)? = null, questNew: Boolean = false) {
    val src = remember { MutableInteractionSource() }
    Column(if (onMap != null) modifier.clickable(interactionSource = src, indication = null, onClick = onMap) else modifier) {
    Box(Modifier.width(300.dp).aspectRatio(720f / 200f)) {
        Image(painterResource(R.drawable.ui_plaque), null, Modifier.fillMaxSize())
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = maxWidth; val h = maxHeight
            Image(
                painterResource(R.drawable.ui_ic_book_open), null,
                Modifier.offset(x = w * 0.075f, y = h * 0.17f).size(h * 0.66f)
            )
            // Text area sits over the divider drawn in the plaque (x 41%..86%, line at 56%).
            val titleSize = when {
                title.length <= 12 -> 22.sp
                title.length <= 16 -> 19.sp
                else -> 16.sp
            }
            Box(Modifier.offset(x = w * 0.36f).width(w * 0.56f).height(h * 0.54f), contentAlignment = Alignment.BottomCenter) {
                Text(title, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = titleSize,
                    maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, textAlign = TextAlign.Center,
                    style = TextStyle(fontFeatureSettings = "lnum", lineHeight = titleSize), modifier = Modifier.padding(bottom = 2.dp))
            }
            Box(Modifier.offset(x = w * 0.36f, y = h * 0.57f).width(w * 0.56f).height(h * 0.3f), contentAlignment = Alignment.TopCenter) {
                Text(subtitle, color = HudCream.copy(alpha = 0.85f), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp, maxLines = 1, softWrap = false, style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 14.sp))
            }
        }
    }
    if (onMap != null) {
        val tabShape = androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
        // A little bigger (Raphael, 2026-12-10): easier to read and to tap.
        Row(Modifier.offset(x = 100.dp, y = (-7).dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.tutorialTarget("map").clip(tabShape).background(HudBrown.copy(alpha = 0.92f))
                    .border(1.5.dp, TabGold, tabShape)
                    .padding(start = 11.dp, end = 13.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Compass(Modifier.size(19.dp))
                Spacer(Modifier.width(5.dp))
                Text("Open map", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic,
                    fontSize = 15.sp, style = TextStyle(lineHeight = 16.sp))
            }
            // The quest, always one tap away (Raphael, 2026-12-09): a small scroll beside the map tab.
            if (onQuest != null) Row(
                Modifier.tutorialTarget("quest").clip(tabShape).background(HudBrown.copy(alpha = 0.92f))
                    .border(1.5.dp, TabGold, tabShape)
                    .clickable(onClick = onQuest).padding(start = 11.dp, end = 13.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuestScrollIcon(Modifier.size(19.dp))
                Spacer(Modifier.width(5.dp))
                Text("Quest", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic,
                    fontSize = 15.sp, style = TextStyle(lineHeight = 16.sp))
                if (questNew) {
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.size(9.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFFE5483B)))
                }
            }
        }
    }
    }
}

/** A tiny rolled parchment for the "Quest" tab. */
@Composable
fun QuestScrollIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val paper = Color(0xFFF1E2BF)
        drawRect(paper, Offset(w * 0.2f, h * 0.18f), androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.64f))
        drawRoundRect(GoldMid, Offset(w * 0.1f, h * 0.08f), androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.16f),
            androidx.compose.ui.geometry.CornerRadius(h * 0.08f))
        drawRoundRect(GoldMid, Offset(w * 0.1f, h * 0.76f), androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.16f),
            androidx.compose.ui.geometry.CornerRadius(h * 0.08f))
        for (i in 0..2) drawLine(Color(0xFF8A7558), Offset(w * 0.3f, h * (0.36f + i * 0.13f)), Offset(w * 0.7f, h * (0.36f + i * 0.13f)), h * 0.05f)
    }
}

/** The gold trim of the "Open map" and "Quest" tabs, so they read as buttons (Raphael, 2026-12-10). */
private val TabGold = Color(0xFFD9A441)

/** A tiny gold compass rose for the "Open map" tab. */
@Composable
fun Compass(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        drawCircle(GoldMid, r * 0.95f, c, style = Stroke(r * 0.16f))
        fun needle(dx: Float, dy: Float, col: Color) {
            val p = androidx.compose.ui.graphics.Path().apply {
                moveTo(c.x + dx * r * 0.8f, c.y + dy * r * 0.8f)
                lineTo(c.x + dy * r * 0.22f, c.y - dx * r * 0.22f)
                lineTo(c.x - dy * r * 0.22f, c.y + dx * r * 0.22f)
                close()
            }
            drawPath(p, col)
        }
        needle(0f, -1f, Color(0xFFE0604A)); needle(0f, 1f, HudCream); needle(1f, 0f, GoldTop); needle(-1f, 0f, GoldTop)
    }
}

/** Round cream medallion with a gold scalloped frame; icon above the label, as in the mock-up. */
@Composable
fun Medallion(@DrawableRes icon: Int, label: String, size: androidx.compose.ui.unit.Dp = 64.dp, dim: Boolean = false, badge: Boolean = false, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    // Pressed: the medallion sinks in a little, like a real button.
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.9f else 1f, label = "press")
    Box(
        Modifier.size(size).scale(press).alpha(if (dim) 0.72f else 1f)
            .clickable(interactionSource = src, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        NewGlow(badge, Modifier.fillMaxSize())
        Image(painterResource(R.drawable.ui_medallion), null, Modifier.fillMaxSize())
        if (badge) NewDot(Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(y = size * 0.02f)) {
            Image(painterResource(icon), null, Modifier.size(size * 0.40f))
            Text(label, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                fontSize = (size.value * if (label.length > 8) 0.165f else 0.19f).sp, style = TextStyle(fontFeatureSettings = "lnum", lineHeight = (size.value * 0.2f).sp),
                modifier = Modifier.offset(y = (-1).dp))
        }
    }
}

/** Gold-rimmed bar: dark track, coloured fill with a soft highlight. */
@Composable
fun GoldBar(frac: Float, color: BarColor, modifier: Modifier = Modifier, height: androidx.compose.ui.unit.Dp = 11.dp) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        val h = size.height; val r = h / 2
        drawRoundRect(Brush.verticalGradient(listOf(GoldTop, GoldMid, GoldTop)), cornerRadius = CornerRadius(r, r))
        drawRoundRect(Color(0xFF6E4A1A), cornerRadius = CornerRadius(r, r), style = Stroke(1f))
        val inset = h * 0.16f
        val iw = size.width - inset * 2; val ih = h - inset * 2; val ir = ih / 2
        drawRoundRect(TrackDark, Offset(inset, inset), Size(iw, ih), CornerRadius(ir, ir))
        val f = frac.coerceIn(0f, 1f)
        if (f > 0f) {
            val fw = maxOf(ih, iw * f)
            clipRect(inset, inset, inset + fw, inset + ih) {
                drawRoundRect(Brush.verticalGradient(listOf(color.top, color.mid, color.bottom), inset, inset + ih),
                    Offset(inset, inset), Size(fw, ih), CornerRadius(ir, ir))
                drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(inset + ir * 0.6f, inset + ih * 0.16f),
                    Size(maxOf(0f, fw - ir * 1.2f), ih * 0.26f), CornerRadius(ih * 0.13f, ih * 0.13f))
            }
        }
    }
}

data class BarRow(val label: String, val value: String, val frac: Float, val color: BarColor, val active: Boolean, val hint: String? = null)

/** Cream card, bottom left, with the three progress bars. */
@Composable
fun ProgressCard(rows: List<BarRow>, modifier: Modifier = Modifier) {
    Box(modifier.width(232.dp).aspectRatio(760f / 440f)) {
        Image(painterResource(R.drawable.ui_card), null, Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().padding(horizontal = 19.dp, vertical = 13.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
        ) {
            rows.forEach { row ->
                val a = if (row.active) 1f else 0.62f
                Column {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                        Text(row.label, color = HudBrown.copy(alpha = a), fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                            fontSize = 15.sp, style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 15.sp))
                        if (row.hint != null) {
                            Spacer(Modifier.width(6.dp))
                            Text(row.hint, color = HudBrown.copy(alpha = 0.7f), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                                fontStyle = FontStyle.Italic, fontSize = 13.sp, style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 14.sp))
                        }
                        Spacer(Modifier.weight(1f))
                        Text(row.value, color = HudBrown.copy(alpha = a), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp, style = TextStyle(fontFeatureSettings = "lnum", lineHeight = 14.sp))
                    }
                    Spacer(Modifier.height(3.dp))
                    GoldBar(row.frac, row.color, Modifier.alpha(if (row.active) 1f else 0.75f), height = if (row.active) 10.dp else 8.dp)
                }
            }
        }
    }
}
