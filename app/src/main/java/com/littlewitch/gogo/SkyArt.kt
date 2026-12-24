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
 * The near wisps are cut into separate pieces (assets/stars/wisps/, wisps.txt: file|x|y|w|h|depth, made by
 * project files gogo-demo/star-sky/split.py), each sliding at its own depth; the sides the painting cut are faded out.
 * Each constellation starts on its own part of the wide sky. Without these files, the title screen's galaxy and nebula
 * border stand in.
 *
 * Only soft glows and round dots (Raphael, 2026-12-20: no 4-point cross sparkles).
 */
object SkyArt {
    const val FAR = "stars/sky_far.webp"
    const val NEAR = "stars/sky_wisps.webp"
    private const val FAR_STANDIN = "title/vn/galaxy_1.webp"
    private const val NEAR_STANDIN = "title/vn/nebula_1.webp"

    /** [nearAdd]: the near picture is painted on black and is added as light; otherwise it has its own transparency. */
    /** One piece of the wisps painting: where it sat in it (0..1) and how much it moves when the sky turns. */
    class Wisp(val img: ImageBitmap, val x: Float, val y: Float, val w: Float, val h: Float, val par: Float)

    class Layers(
        val far: ImageBitmap, val near: ImageBitmap?, val nearAdd: Boolean, val wisps: List<Wisp>,
        /** 0..1: which part of the wide far sky this constellation starts on. */ val farAt: Float,
        val stars: List<List<Offset>>, val starCols: List<Color>, val starSize: List<Float>,
        val bright: List<FloatArray>,   // x, y, size, colour index
    )

    private class Pics(val far: ImageBitmap, val near: ImageBitmap?, val nearAdd: Boolean, val wisps: List<Wisp>)
    @Volatile private var pics: Pics? = null
    @Volatile private var last: Pair<String, Layers>? = null

    private fun load(ctx: Context, path: String): ImageBitmap? = try {
        ctx.assets.open(path).use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
    } catch (e: Exception) { null }

    /** Off the main thread: the pictures are decoded once, the star dust is made per constellation. */
    fun make(ctx: Context, key: String): Layers {
        last?.let { (k, l) -> if (k == key) return l }
        val pc = pics ?: run {
            val f = load(ctx, FAR) ?: load(ctx, FAR_STANDIN)!!
            val wisps = try {
                ctx.assets.open("stars/wisps/wisps.txt").bufferedReader().readLines().filter { it.isNotBlank() && !it.startsWith("#") }.mapNotNull { l ->
                    val p = l.split('|')
                    load(ctx, "stars/wisps/" + p[0])?.let { Wisp(it, p[1].toFloat(), p[2].toFloat(), p[3].toFloat(), p[4].toFloat(), p[5].toFloat()) }
                }
            } catch (e: Exception) { emptyList() }
            val own = if (wisps.isEmpty()) load(ctx, NEAR) else null
            Pics(f, if (wisps.isEmpty()) own ?: load(ctx, NEAR_STANDIN) else null, own != null, wisps).also { pics = it }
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
        val farAt = Random(key.hashCode() * 7 + 3).nextFloat()
        val layers = Layers(pc.far, pc.near, pc.nearAdd, pc.wisps, farAt, groups, List(groups.size) { cols[it % cols.size] }, List(groups.size) { sizes[it / cols.size] }, bright)
        last = key to layers
        return layers
    }
}
