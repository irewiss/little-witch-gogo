package com.littlewitch.gogo

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.random.Random

/**
 * The deep sky behind a star puzzle (visual pass, 2026-12-24): three nebula layers and a dust of tiny stars, all made in
 * code once per constellation, so every circle has its own sky. The puzzle draws them at different parallax depths under
 * the camera sway: far coloured clouds, a starfield with a faint galactic band, dark dust lanes, then bright wisps nearest.
 *
 * Only soft glows and round dots (Raphael, 2026-12-20: no 4-point cross sparkles).
 */
object SkyArt {
    /** A sky's colours: [a] the clouds' heart, [b] their edges, [c] the bright wisps. */
    class Palette(val a: Color, val b: Color, val c: Color)

    private val PALETTES = listOf(
        Palette(Color(0xFF2BB3C0), Color(0xFF6B3FD1), Color(0xFFE6B8FF)),   // teal and violet
        Palette(Color(0xFFD0508F), Color(0xFF3A3AB8), Color(0xFFFFC0D6)),   // rose and indigo
        Palette(Color(0xFFE0964A), Color(0xFF2A55C0), Color(0xFFFFE2A8)),   // amber and deep blue
        Palette(Color(0xFF2FC98A), Color(0xFF1E4FA8), Color(0xFFB0FFE4)),   // emerald and navy
        Palette(Color(0xFFB040D0), Color(0xFF20A0D0), Color(0xFFF2C8FF)),   // magenta and cyan
    )

    /** The finished layers. [stars]: positions in 0..1 of the layer, in groups of [starCols] colour and size. */
    class Layers(
        val palette: Palette,
        val far: ImageBitmap, val lanes: ImageBitmap, val wisps: ImageBitmap,
        val stars: List<List<Offset>>, val starCols: List<Color>, val starSize: List<Float>,
        val bright: List<FloatArray>,   // x, y, size, colour index
    )

    @Volatile private var last: Pair<String, Layers>? = null

    fun paletteOf(key: String): Palette = PALETTES[(key.hashCode() and 0x7fffffff) % PALETTES.size]

    /** Slow (about 100-300 ms): call off the main thread. Cached for the last constellation. */
    fun make(key: String): Layers {
        last?.let { (k, l) -> if (k == key) return l }
        val seed = key.hashCode()
        val pal = paletteOf(key)
        val w = 384; val h = 192
        val far = IntArray(w * h); val lanes = IntArray(w * h); val wisps = IntArray(w * h)
        val n = Noise(seed)
        // The galactic band crosses the sky at a slant that depends on the constellation.
        val r = Random(seed)
        val bandY = 0.3f + 0.4f * r.nextFloat(); val bandTilt = (r.nextFloat() - 0.5f) * 0.9f
        val ox = r.nextFloat() * 50f; val oy = r.nextFloat() * 50f
        for (y in 0 until h) for (x in 0 until w) {
            val u = x / h.toFloat(); val v = y / h.toFloat()   // square noise cells
            // Domain warp: the clouds curl instead of looking like blobs.
            val wx = n.fbm(u * 1.6f + ox, v * 1.6f + oy, 3) * 1.4f
            val wy = n.fbm(u * 1.6f + oy + 7f, v * 1.6f + ox + 3f, 3) * 1.4f
            val cloud = n.fbm(u * 1.3f + wx, v * 1.3f + wy, 5)
            val band = exp(-((v - (bandY + bandTilt * (u / 2f - 0.5f))) / 0.22f).pow(2))
            val d = smooth(0.40f, 0.60f, cloud * 0.85f + band * 0.12f + 0.06f)   // value-noise fbm sits in 0.33..0.56
            val hue = n.fbm(u * 0.9f + 11f, v * 0.9f + 5f, 3)
            far[y * w + x] = argb((d * 0.55f + band * 0.10f).coerceAtMost(0.7f), mix(pal.b, pal.a, smooth(0.35f, 0.75f, hue)))
            // Dark dust lanes along the band and through the clouds.
            val lane = smooth(0.47f, 0.60f, n.fbm(u * 2.6f + wx * 0.5f + 31f, v * 2.6f + wy * 0.5f + 17f, 4)) * (0.35f + 0.65f * band)
            lanes[y * w + x] = argb(lane * 0.6f, Color(0xFF02030A))
            // Bright thin wisps: ridged noise, only where there is cloud.
            val rid = 1f - abs(n.fbm(u * 2.2f + wy + 5f, v * 2.2f + wx + 9f, 4) * 2f - 1f)
            val wsp = rid.pow(10f) * smooth(0.42f, 0.56f, cloud)
            wisps[y * w + x] = argb((wsp * 0.9f).coerceAtMost(0.85f), mix(pal.c, pal.a, 0.3f))
        }
        fun bmp(px: IntArray) = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()

        // Tiny stars: denser along the band. Groups by colour and size, so each group is one draw call.
        val cols = listOf(Color(0xFFBFD8FF), Color(0xFFFFFFFF), Color(0xFFFFF0D0), Color(0xFFFFC9A0))
        val sizes = listOf(1.0f, 1.7f)
        val groups = List(cols.size * sizes.size) { ArrayList<Offset>() }
        var placed = 0
        while (placed < 1700) {
            val x = r.nextFloat(); val y = r.nextFloat()
            val band = exp(-((y - (bandY + bandTilt * (x - 0.5f))) / 0.16f).pow(2))
            if (r.nextFloat() > 0.25f + 0.75f * band) continue
            val ci = r.nextInt(10).let { if (it < 4) 0 else if (it < 7) 1 else if (it < 9) 2 else 3 }
            val si = if (r.nextFloat() < 0.16f) 1 else 0
            groups[si * cols.size + ci] += Offset(x, y)
            placed++
        }
        val bright = List(26) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.6f + r.nextFloat(), r.nextInt(cols.size).toFloat()) }
        val layers = Layers(pal, bmp(far), bmp(lanes), bmp(wisps), groups,
            List(groups.size) { cols[it % cols.size] }, List(groups.size) { sizes[it / cols.size] }, bright)
        last = key to layers
        return layers
    }

    private fun smooth(e0: Float, e1: Float, x: Float): Float { val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f); return t * t * (3 - 2 * t) }
    private fun mix(c0: Color, c1: Color, t: Float) = Color(c0.red + (c1.red - c0.red) * t, c0.green + (c1.green - c0.green) * t, c0.blue + (c1.blue - c0.blue) * t)
    private fun argb(alpha: Float, c: Color): Int {
        val a = (alpha.coerceIn(0f, 1f) * 255).toInt()
        return (a shl 24) or ((c.red * 255).toInt() shl 16) or ((c.green * 255).toInt() shl 8) or (c.blue * 255).toInt()
    }

    /** Value noise with smooth steps; fbm = octaves added at halving strength, result about 0..1. */
    private class Noise(seed: Int) {
        private val p = IntArray(512).also { a -> val r = Random(seed); val b = (0 until 256).shuffled(r); for (i in 0 until 512) a[i] = b[i and 255] }
        private val g = FloatArray(256).also { a -> val r = Random(seed * 31 + 7); for (i in 0 until 256) a[i] = r.nextFloat() }
        private fun at(x: Int, y: Int) = g[p[p[x and 255] + (y and 255)]]
        fun value(x: Float, y: Float): Float {
            val xi = floor(x).toInt(); val yi = floor(y).toInt()
            val fx = x - xi; val fy = y - yi
            val sx = fx * fx * (3 - 2 * fx); val sy = fy * fy * (3 - 2 * fy)
            val a = at(xi, yi); val b = at(xi + 1, yi); val c = at(xi, yi + 1); val d = at(xi + 1, yi + 1)
            return (a + (b - a) * sx) + ((c + (d - c) * sx) - (a + (b - a) * sx)) * sy
        }
        fun fbm(x: Float, y: Float, oct: Int): Float {
            var s = 0f; var amp = 0.5f; var f = 1f; var tot = 0f
            for (o in 0 until oct) { s += value(x * f, y * f) * amp; tot += amp; amp *= 0.5f; f *= 2.03f }
            return s / tot
        }
    }
}
