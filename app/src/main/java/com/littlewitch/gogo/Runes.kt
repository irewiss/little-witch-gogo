package com.littlewitch.gogo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import kotlin.math.sin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.random.Random

/**
 * Waking a magic circle (Raphael, 2026-12-15): once Study has charged it, the player taps the circle and a full-screen
 * mini-game opens ([RuneGame]): one stone slab with 8 sockets, the same for every Scene. Each Scene lights only the sockets
 * of its own pattern, and the player draws one line through them in order.
 */
object Runes {
    /** Sockets on the slab, clockwise from the top: 0 top, 1 upper right, 2 right, 3 lower right, 4 bottom, 5 lower left, 6 left, 7 upper left. */
    private val TRIANGLE = listOf(0, 3, 5, 0)
    private val SQUARE = listOf(0, 2, 4, 6, 0)
    private val STAR = listOf(0, 3, 6, 2, 5, 0)
    private val HEXAGON = listOf(0, 1, 3, 4, 5, 7, 0)
    private val WOVEN = listOf(0, 4, 1, 5, 3, 7, 0)
    private val OCTAGRAM = listOf(0, 3, 6, 1, 4, 7, 2, 5, 0)
    private val LIBRARY = listOf(0, 2, 4, 6, 1, 3, 5, 7, 0)

    /** The order to join sockets in; it ends where it began. Easy to hard: triangle, square, star, hexagon, woven, {8/3}, the Library's own. */
    fun pattern(placeId: String): List<Int> = when (placeId) {
        "atelier" -> TRIANGLE
        "cave" -> SQUARE
        "observatory" -> STAR
        "tea_garden" -> HEXAGON
        "grove" -> WOVEN
        "red_ruins" -> OCTAGRAM
        "grand_library" -> LIBRARY
        else -> SQUARE
    }

    /** Placeholder dust over a Scene that has not been woken yet, until Raphael's dusty paintings arrive.
     *  [amount] 1 = dusty, 0 = clean; in between the motes fly away from the circle. */
    fun DrawScope.drawDust(layout: SceneLayout, place: Place, amount: Float, t: Float) {
        if (amount <= 0.001f || place.dustyTiles.isNotEmpty()) return
        drawRect(Color(0xFF5E5448).copy(alpha = 0.38f * amount), blendMode = BlendMode.Multiply)
        drawRect(Color(0xFFD9CDB8).copy(alpha = 0.16f * amount))
        val c = layout.pt(place.circle)
        val rnd = Random(7)
        val blow = 1f - amount
        repeat(60) { i ->
            val x0 = rnd.nextFloat() * size.width; val y0 = rnd.nextFloat() * size.height
            val dx = x0 - c.x; val dy = y0 - c.y
            val x = x0 + dx * blow * 1.5f + 12f * sin(t * 0.3f + i)
            val y = y0 + dy * blow * 1.5f - 8f * sin(t * 0.21f + i * 1.7f)
            drawCircle(Color(0xFFEFE6D4).copy(alpha = (0.10f + 0.12f * rnd.nextFloat()) * amount), 2f + rnd.nextFloat() * 4f, Offset(x, y))
        }
    }
}
