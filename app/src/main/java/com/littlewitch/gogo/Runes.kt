package com.littlewitch.gogo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Activating a magic circle (Raphael, 2026-12-15; replaces the red-crystal search). Red crystals sleep in the runes
 * around the circle; once Study has charged it, the player draws one line through the runes in order. Each circle
 * has its own shape: 3 runes (triangle), 4 (square), 5 (star), 6 (hexagon), then again, turned a little.
 * Forgiving: lifting the finger keeps the progress, and a tap on the next rune counts too.
 */
object Runes {
    /** How many runes this Scene's circle has. */
    fun count(placeId: String): Int {
        Places.byId(placeId)?.runes?.takeIf { it.isNotEmpty() }?.let { return it.size }
        val i = World.locations.flatMap { it.scenes }.indexOfFirst { it.place.id == placeId }.coerceAtLeast(0)
        return 3 + i % 4
    }

    /** The order the runes are joined in; the line ends where it began. Five runes make a star. */
    fun path(n: Int): List<Int> {
        val step = if (n == 5) 2 else 1
        return (0..n).map { (it * step) % n }
    }

    /** Rune positions in painting pixels, on the circle's ring (the circle is an ellipse on the floor). */
    fun points(place: Place, dust: Float = 1f): List<Pt> {
        val n = count(place.id)
        val clean = place.runesClean
        if (clean != null && clean.size == place.runes.size && place.runes.size == n) {
            val d = dust.coerceIn(0f, 1f)
            return place.runes.indices.map { Pt(clean[it].x + (place.runes[it].x - clean[it].x) * d, clean[it].y + (place.runes[it].y - clean[it].y) * d) }
        }
        if (place.runes.size == n) return place.runes
        val turn = (World.locations.flatMap { it.scenes }.indexOfFirst { it.place.id == place.id } / 4) * 0.4
        return (0 until n).map { k ->
            val a = -PI / 2 + turn + 2 * PI * k / n
            Pt(place.circle.x + (place.circleRx * 0.78f * cos(a)).toFloat(), place.circle.y + (place.circleRy * 0.78f * sin(a)).toFloat())
        }
    }

    /** The rune the player must reach next, or null when the circle is complete. */
    fun pathOf(place: Place): List<Int> = place.runePath ?: path(count(place.id))

    fun next(place: Place, progress: Int): Int? = pathOf(place).getOrNull(progress)

    fun done(place: Place, progress: Int) = progress >= pathOf(place).size

    /** Whether a touch at [o] (screen px) is on rune [i]. Generous on purpose. */
    fun hits(layout: SceneLayout, place: Place, i: Int, o: Offset, snapPx: Float, dust: Float = 1f): Boolean {
        val c = layout.pt(points(place, dust)[i])
        return hypot(o.x - c.x, o.y - c.y) < snapPx
    }

    private val TRAIL = Color(0xFF7FF5E0)

    /** Runes, the line drawn so far and the line following the finger. */
    fun DrawScope.drawRunes(layout: SceneLayout, place: Place, progress: Int, finger: Offset?, t: Float, dust: Float = 1f) {
        val pts = points(place, dust).map { layout.pt(it) }
        val path = pathOf(place)
        val r = place.height * 0.022f * layout.scale
        // The line so far: a wide soft glow under a bright core.
        for (j in 0 until (progress - 1).coerceAtLeast(0)) {
            val a = pts[path[j]]; val b = pts[path[j + 1]]
            drawLine(TRAIL.copy(alpha = 0.35f), a, b, r * 1.2f, StrokeCap.Round, blendMode = BlendMode.Screen)
            drawLine(Color.White, a, b, r * 0.3f, StrokeCap.Round)
        }
        if (finger != null && progress in 1 until path.size) {
            val a = pts[path[progress - 1]]
            drawLine(TRAIL.copy(alpha = 0.3f), a, finger, r * 1.0f, StrokeCap.Round, blendMode = BlendMode.Screen)
            drawLine(Color.White.copy(alpha = 0.85f), a, finger, r * 0.25f, StrokeCap.Round)
        }
        val reached = path.take(progress).toSet()
        val nextI = path.getOrNull(progress)
        pts.forEachIndexed { i, c ->
            val isNext = i == nextI
            val pulse = 0.5f + 0.5f * sin(t * 4f + i)
            val glowCol = if (i in reached) TRAIL else CrystalRed
            val gr = r * (if (isNext) 2.6f + 0.6f * pulse else 1.8f)
            drawCircle(Brush.radialGradient(listOf(glowCol.copy(alpha = if (isNext) 0.85f else 0.5f), Color.Transparent), c, gr), gr, c,
                blendMode = BlendMode.Screen)
            drawCircle(if (i in reached) TRAIL else CrystalRed, r * 0.45f, c)
            drawCircle(Color.White.copy(alpha = if (isNext) 0.6f + 0.4f * pulse else 0.5f), r, c, style = Stroke(r * 0.18f))
        }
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
