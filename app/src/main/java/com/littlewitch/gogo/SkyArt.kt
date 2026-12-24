package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.exp
import kotlin.math.pow
import kotlin.random.Random

/**
 * The deep sky behind a star puzzle: painted pictures at two depths, with a dust of tiny code-drawn stars between them.
 *
 * Raphael (2026-12-24) found the code-made nebula clouds ugly ("yellow horrible blob"), so the clouds are paintings now:
 * - [FAR]: a wide painted sky (3:1 is best, any landscape works). Drawn dark, so the puzzle stars stand out.
 * - [NEAR]: gas wisps painted on pure black, added as light in front of it, sliding at another depth when the sky turns.
 * Until those two files exist in assets/stars/, the title screen's own pictures stand in: his galaxy (galaxy_1) far, and
 * his nebula border (nebula_1, with a clear middle) near. Drop the new files in and they are used, no code change.
 *
 * Only soft glows and round dots (Raphael, 2026-12-20: no 4-point cross sparkles).
 */
object SkyArt {
    const val FAR = "stars/sky_far.webp"
    const val NEAR = "stars/sky_wisps.webp"
    private const val FAR_STANDIN = "title/vn/galaxy_1.webp"
    private const val NEAR_STANDIN = "title/vn/nebula_1.webp"

    /** [nearAdd]: the near picture is painted on black and is added as light; otherwise it has its own transparency. */
    class Layers(
        val far: ImageBitmap, val near: ImageBitmap?, val nearAdd: Boolean,
        val stars: List<List<Offset>>, val starCols: List<Color>, val starSize: List<Float>,
        val bright: List<FloatArray>,   // x, y, size, colour index
    )

    @Volatile private var pics: Triple<ImageBitmap, ImageBitmap?, Boolean>? = null
    @Volatile private var last: Pair<String, Layers>? = null

    private fun load(ctx: Context, path: String): ImageBitmap? = try {
        ctx.assets.open(path).use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
    } catch (e: Exception) { null }

    /** Off the main thread: the pictures are decoded once, the star dust is made per constellation. */
    fun make(ctx: Context, key: String): Layers {
        last?.let { (k, l) -> if (k == key) return l }
        val (far, near, add) = pics ?: run {
            val f = load(ctx, FAR) ?: load(ctx, FAR_STANDIN)!!
            val own = load(ctx, NEAR)
            Triple(f, own ?: load(ctx, NEAR_STANDIN), own != null).also { pics = it }
        }
        // Tiny stars, denser along a slanted band: one draw call per colour and size.
        val r = Random(key.hashCode())
        val bandY = 0.3f + 0.4f * r.nextFloat(); val bandTilt = (r.nextFloat() - 0.5f) * 0.9f
        val cols = listOf(Color(0xFFBFD8FF), Color(0xFFFFFFFF), Color(0xFFFFF0D0), Color(0xFFFFC9A0))
        val sizes = listOf(1.0f, 1.7f)
        val groups = List(cols.size * sizes.size) { ArrayList<Offset>() }
        var placed = 0
        while (placed < 1400) {
            val x = r.nextFloat(); val y = r.nextFloat()
            val band = exp(-((y - (bandY + bandTilt * (x - 0.5f))) / 0.16f).pow(2))
            if (r.nextFloat() > 0.25f + 0.75f * band) continue
            val ci = r.nextInt(10).let { if (it < 4) 0 else if (it < 7) 1 else if (it < 9) 2 else 3 }
            val si = if (r.nextFloat() < 0.16f) 1 else 0
            groups[si * cols.size + ci] += Offset(x, y)
            placed++
        }
        val bright = List(20) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.6f + r.nextFloat(), r.nextInt(cols.size).toFloat()) }
        val layers = Layers(far, near, add, groups, List(groups.size) { cols[it % cols.size] }, List(groups.size) { sizes[it / cols.size] }, bright)
        last = key to layers
        return layers
    }
}
