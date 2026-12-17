package com.littlewitch.gogo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable

/** UI style: Cormorant Garamond, cream and gold on dark brown; parchment windows with dark ink. */
val Cormorant = FontFamily(
    Font(R.font.cormorant_semibold, FontWeight.SemiBold),
    Font(R.font.cormorant_bold, FontWeight.Bold),
)
val HudBrown = Color(0xFF4A3024)
val HudCream = Color(0xFFFFEBD3)
val HudGoldLine = Color(0xFFC9973F)
/** Key words in explanation windows: bold amber (Raphael, 2026-12-11). */
val KeyAmber = Color(0xFFFFC46B)
/** The call-to-action line: turquoise with a leading arrow (Raphael's pick, 2026-12-11). */
val CallInk = Color(0xFF5EE6CF)
val Turquoise = Color(0xFF39D6C0)
val CrystalRed = Color(0xFFE0304A)
/** The beige parchment of HUD buttons and cards (Raphael prefers it, 2026-12-14). */
val HudParch = Color(0xFFF6E7C6)
private val GoldTop = Color(0xFFFBE3A0)
private val GoldMid = Color(0xFFC08A30)
private val TrackDark = Color(0xFF46302A)

enum class BarColor(val top: Color, val mid: Color, val bottom: Color) {
    TEAL(Color(0xFFA6EEEC), Color(0xFF6FD0D0), Color(0xFF3FA7AC)),
    AMBER(Color(0xFFFFE7A8), Color(0xFFF2B950), Color(0xFFC9852A)),
    LILAC(Color(0xFFE8D6FF), Color(0xFFBE9BF2), Color(0xFF8E68C8)),
}

/** Gold-rimmed bar: dark track, coloured fill with a soft highlight. */
@Composable
fun GoldBar(frac: Float, color: BarColor, modifier: Modifier = Modifier, height: Dp = 11.dp) {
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

/**
 * Window text with key words: **word** is drawn bold amber. A line starting with "→" is the call to action and is
 * drawn turquoise. Plain text otherwise.
 */
fun rich(line: String, base: Color = Parch.Ink, key: Color = KeyAmber): AnnotatedString = buildAnnotatedString {
    val call = line.startsWith("→")
    val parts = line.split("**")
    parts.forEachIndexed { i, part ->
        val isKey = i % 2 == 1
        withStyle(SpanStyle(
            color = when { call -> CallInk; isKey -> key; else -> base },
            fontWeight = if (isKey || call) FontWeight.Bold else null,
        )) { append(part) }
    }
}
