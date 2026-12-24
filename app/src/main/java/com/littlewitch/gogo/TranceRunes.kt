package com.littlewitch.gogo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

/**
 * Ley Language, which Gogo speaks in her trance (Raphael, 2026-12-24). The player can't read it, and the game never writes its
 * name or a translation.
 *
 * PLACEHOLDER until Raphael creates the real language. Two things to change then, nothing else:
 * 1. the signs: res/font/gogo_runes.ttf, one sign per letter a-z, drawn after the runes on her shield (its script is in the
 *    project files, gogo-demo/vn-fonts/gogo-runes/make_font.py);
 * 2. the words: the lines made by ley() and leySpell() in [KamonScript]. Each one has its meaning beside it; the syllables
 *    mean nothing yet.
 */
object TranceRunes {
    val Signs = FontFamily(Font(R.font.gogo_runes))
    /** The light of her green eye. */
    val Ink = Color(0xFFB8FFE0)
    val Glow = Shadow(Color(0xFF2FE39A), Offset.Zero, 16f)
}
