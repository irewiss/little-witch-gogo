package com.littlewitch.gogo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The green of a finished quest step. Dark enough to read on parchment. */
val DoneGreen = Color(0xFF2E8B3E)

/**
 * A quest step's mark (Raphael, 2026-12-11: done vs not done must read at a glance): a filled green disc with a white
 * tick when done, an empty ink ring when not. Drawn, so it looks the same on every phone font.
 */
@Composable
fun DoneMark(done: Boolean, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2
        val c = Offset(this.size.width / 2, this.size.height / 2)
        if (done) {
            drawCircle(DoneGreen, r, c)
            val w = this.size.width
            val tick = Path().apply {
                moveTo(w * 0.27f, w * 0.52f)
                lineTo(w * 0.44f, w * 0.68f)
                lineTo(w * 0.74f, w * 0.34f)
            }
            drawPath(tick, Color.White, style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        } else {
            drawCircle(Parch.Ink.copy(alpha = 0.45f), r - 1.dp.toPx(), c, style = Stroke(1.6.dp.toPx()))
        }
    }
}

/** One quest step: its mark, then its text. Done steps are dimmed, so what is left stands out. Wraps, never overflows. */
@Composable
fun QuestStep(done: Boolean, text: String, fontSize: Float = 14f) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        DoneMark(done)
        Spacer(Modifier.width(8.dp))
        Text(text, color = Parch.Ink.copy(alpha = if (done) 0.55f else 1f), fontFamily = Cormorant,
            fontWeight = FontWeight.SemiBold, fontSize = fontSize.sp, lineHeight = (fontSize + 3).sp, modifier = Modifier.weight(1f))
    }
}
