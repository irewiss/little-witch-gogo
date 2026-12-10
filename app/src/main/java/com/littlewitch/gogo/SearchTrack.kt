package com.littlewitch.gogo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * The search for a new Scene, at the bottom of the screen (Raphael, 2026-12-10): a plain track,
 * and Gogo's round head from the map sliding along it as she gets closer. Nothing else on purpose.
 */
@Composable
fun SearchTrack(label: String, frac: Float, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val head = remember { SpriteBank.frames(ctx, Anim.IDLE).firstOrNull() }
    val f by animateFloatAsState(frac.coerceIn(0f, 1f), tween(600), label = "search")
    Column(modifier) {
        Text(label, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 13.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
        Canvas(Modifier.fillMaxWidth().height(28.dp)) {
            val r = size.height / 2f
            val y = size.height / 2f
            val trackH = 6.dp.toPx()
            val left = r
            val right = size.width - r
            val x = left + (right - left) * f
            // The track: dark, with a thin gold edge; the part she has covered in teal.
            drawRoundRect(HudBrown.copy(alpha = 0.88f), Offset(left - trackH, y - trackH / 2 - 2.dp.toPx()),
                Size(right - left + 2 * trackH, trackH + 4.dp.toPx()), CornerRadius(trackH))
            drawRoundRect(TrackGold.copy(alpha = 0.8f), Offset(left - trackH, y - trackH / 2 - 2.dp.toPx()),
                Size(right - left + 2 * trackH, trackH + 4.dp.toPx()), CornerRadius(trackH), style = Stroke(1.2.dp.toPx()))
            if (x > left) drawRoundRect(Color(0xFF4FC3B4), Offset(left - trackH / 2, y - trackH / 2),
                Size(x - left + trackH / 2, trackH), CornerRadius(trackH / 2))
            // Her head, as on the map.
            val c = Offset(x, y)
            val hr = r - 2.dp.toPx()
            drawCircle(Color(0xFF2A1A2E), hr, c)
            if (head != null) clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, hr)) }) {
                drawImage(head, IntOffset(80, 10), IntSize(380, 380),
                    IntOffset((c.x - hr).roundToInt(), (c.y - hr).roundToInt()), IntSize((2 * hr).roundToInt(), (2 * hr).roundToInt()),
                    filterQuality = FilterQuality.High)
            }
            drawCircle(TrackGold, hr, c, style = Stroke(2.dp.toPx()))
        }
    }
}

private val TrackGold = Color(0xFFF2C46D)
