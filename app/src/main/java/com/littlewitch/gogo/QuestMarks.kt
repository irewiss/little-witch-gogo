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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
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
        // Key words only on what is left to do: a bright word inside a dimmed, finished line would pull the eye back to it.
        Text(if (done) androidx.compose.ui.text.AnnotatedString(text) else keyWords(text), color = Parch.Ink.copy(alpha = if (done) 0.55f else 1f), fontFamily = Cormorant,
            fontWeight = FontWeight.SemiBold, fontSize = fontSize.sp, lineHeight = (fontSize + 3).sp, modifier = Modifier.weight(1f))
    }
}

/**
 * The game's key words, in bold amber, so the eye finds them (Raphael, 2026-12-10/11): modes, menus, crystals, steps
 * (with their number), and every Location and Scene name. Used in tutorial and quest windows, not in story prose, so
 * the highlights stay rare enough to stand out.
 */
private val KEY_WORDS: Regex by lazy {
    // Raphael, 2026-12-11: "snacks" alone was missed. Every game term a player has to learn is here, in all its forms.
    val fixed = listOf("Explore", "Focus", "red crystals?", "turquoise(?: crystals?)?", "crystals?", "Magic Circle", "ley lines?",
        "(?:trail )?snacks?", "Trails?", "chests?", "Inventory", "Grimoire", "Craft", "Steps", "Log", "Open map", "the map", "Quest",
        "(?:\\d[\\d,]*\\s)?steps", "purif(?:y|ies|ied|ying)", "Locations?", "Scenes?", "ingredients", "teas", "potions",
        "brews?", "shelf", "Brew", "Use", "Teleport", "shake", "(?:Grove |Sky |Temple )?Tea Seeds?", "Research level \\d+",
        "Research", "Heal the grove", "Sweep away the ash", "Tidy and repair", "memor(?:y|ies)", "Physical activity", "Health Connect", "levels", "companions?")
    val places = (1..24).map { Atlas.name(it) } +
        (Atlas.playable.flatMap { it.scenes + listOfNotNull(it.hidden) } + listOf(Places.ATELIER, Places.TEA_GARDEN))
            .map { it.name.removePrefix("The ") }
    val names = places.distinct().sortedByDescending { it.length }.map { Regex.escape(it) }
    Regex("\\b(" + (names + fixed).joinToString("|") + ")\\b")
}

val KeyAmber = Color(0xFF9A5B12)

/**
 * The line that says what to do next (Raphael, 2026-12-11: it must pop). A deep turquoise, the colour of a purified
 * crystal: cool against the warm parchment and the amber key words, so it stands apart from both, and dark enough to
 * read (4.9:1). Other options shown to him: vermilion 0xFFC4321A, royal blue 0xFF1E5FB0.
 */
val CallInk = Color(0xFF0A6E5F)

fun keyWords(text: String, extra: List<String> = emptyList()): androidx.compose.ui.text.AnnotatedString = androidx.compose.ui.text.buildAnnotatedString {
    var i = 0
    // Words one window stresses on top of the usual ones (Raphael, 2026-12-11: "Emphasize Atelier, Gogo, Explore").
    val rx = if (extra.isEmpty()) KEY_WORDS else Regex("\\b(" + extra.joinToString("|") { Regex.escape(it) } + ")\\b|" + KEY_WORDS.pattern)
    for (m in rx.findAll(text)) {
        append(text.substring(i, m.range.first))
        withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold, color = KeyAmber)) { append(m.value) }
        i = m.range.last + 1
    }
    append(text.substring(i))
}

/**
 * The tutorial's pointing hand (Raphael, 2026-12-11: the yellow emoji didn't fit the UI). Drawn, so it has the game's
 * colours on every phone: a parchment hand with a dark brown outline (visible on dark and light backgrounds) and a
 * turquoise cuff. [degrees]: 0 points up, 90 right, 180 down, 270 left.
 */
@Composable
fun PointerHand(degrees: Float, size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val k = this.size.minDimension / 112f
        fun rr(x: Float, y: Float, w: Float, h: Float, r: Float) =
            androidx.compose.ui.geometry.RoundRect(androidx.compose.ui.geometry.Rect((x + 6) * k, (y + 6) * k, (x + 6 + w) * k, (y + 6 + h) * k),
                androidx.compose.ui.geometry.CornerRadius(r * k))
        val finger = rr(38f, 4f, 20f, 58f, 10f)
        val palm = rr(30f, 42f, 50f, 44f, 14f)
        val thumb = rr(17f, 52f, 26f, 17f, 8.5f)
        val cuff = rr(35f, 84f, 40f, 14f, 3f)
        val outline = Color(0xFF4A3024)
        val fill = Color(0xFFF6EAD0)
        val c = Offset(this.size.width / 2, this.size.height / 2)
        rotate(degrees, c) {
            fun path(r: androidx.compose.ui.geometry.RoundRect) = Path().apply { addRoundRect(r) }
            val edge = Stroke(width = 9f * k, join = StrokeJoin.Round)
            val pivot = Offset(36f * k, 66f * k)
            // Two passes: every part's thick outline first, then the fills, so the parts merge into one outlined hand.
            for (pass in 0..1) {
                fun part(r: androidx.compose.ui.geometry.RoundRect, color: Color) {
                    val pth = path(r)
                    if (pass == 0) { drawPath(pth, outline); drawPath(pth, outline, style = edge) } else drawPath(pth, color)
                }
                part(finger, fill); part(palm, fill)
                rotate(-25f, pivot) { part(thumb, fill) }
                part(cuff, CallInk)
            }
            val line = outline.copy(alpha = 0.55f)
            listOf(61f, 72f, 82f).forEach { y ->
                drawLine(line, Offset(66f * k, y * k), Offset(83f * k, y * k), strokeWidth = 2.5f * k, cap = StrokeCap.Round)
            }
        }
    }
}
