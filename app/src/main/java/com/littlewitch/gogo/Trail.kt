package com.littlewitch.gogo

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The side-scrolling walk between Locations (map doc, "Trails"). Placeholder layers until
 * Raphael's art arrives: replace assets/trail/{far,mid,ground,front}.webp with same-size images
 * (1672 x 941, transparent above their silhouettes, tileable left to right). The sky is drawn in code.
 */
class TrailArt(val far: ImageBitmap, val mid: ImageBitmap, val ground: ImageBitmap, val front: ImageBitmap)

fun loadTrailArt(ctx: Context) = TrailArt(
    loadAssetBitmap(ctx, "trail/far.webp"), loadAssetBitmap(ctx, "trail/mid.webp"),
    loadAssetBitmap(ctx, "trail/ground.webp"), loadAssetBitmap(ctx, "trail/front.webp"),
)

/** How fast each layer slides compared with the ground under Gogo's feet. */
private const val FAR = 0.12f
private const val MID = 0.35f
private const val FRONT = 1.7f

private fun DrawScope.tile(img: ImageBitmap, layout: SceneLayout, scroll: Float, tod: TimeOfDay) {
    val w = img.width * layout.scale
    val h = img.height * layout.scale
    // Scroll is in image pixels; wrap so the layer repeats forever.
    var x = layout.dx - ((scroll * layout.scale) % w + w) % w
    val m = ColorFilter.colorMatrix(sceneMatrix(tod, false))
    while (x < size.width) {
        drawImage(
            image = img, srcOffset = IntOffset.Zero, srcSize = IntSize(img.width, img.height),
            dstOffset = IntOffset(floor(x).toInt(), layout.dy.roundToInt()),
            dstSize = IntSize(w.roundToInt() + 1, h.roundToInt()),
            colorFilter = m, filterQuality = FilterQuality.Low,
        )
        x += w
    }
}

fun DrawScope.drawTrail(
    layout: SceneLayout,
    art: TrailArt,
    tod: TimeOfDay,
    t: Float,
    /** Image pixels walked so far (negative when walking left). */
    scroll: Float,
    sprite: ImageBitmap?,
    anim: Anim?,
    companion: ImageBitmap?,
    companionAnim: Anim?,
    companionX: Float,
) {
    // Sky.
    val (top, bottom) = when (tod) {
        TimeOfDay.DAY -> Color(0xFF8FC2EE) to Color(0xFFEAF2F2)
        TimeOfDay.TWILIGHT -> Color(0xFF5E4F92) to Color(0xFFF2B286)
        TimeOfDay.NIGHT -> Color(0xFF0F1533) to Color(0xFF353A66)
    }
    drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, size.height * 0.8f))
    if (tod == TimeOfDay.NIGHT) {
        for (i in 0 until 40) {
            val sx = ((i * 211.7f + 37f) % 1000f) / 1000f * size.width
            val sy = ((i * 97.3f + 11f) % 400f) / 1000f * size.height
            val tw = 0.5f + 0.5f * sin(t * (1.3f + i % 5 * 0.4f) + i)
            drawCircle(Color.White.copy(alpha = 0.25f + 0.5f * tw), 1.4f + (i % 3), Offset(sx, sy))
        }
    }

    tile(art.far, layout, scroll * FAR, tod)
    tile(art.mid, layout, scroll * MID, tod)
    tile(art.ground, layout, scroll, tod)

    drawActors(layout, tod, sprite, anim, 0f, false, companion, companionAnim, companionX)

    // Motes drifting past: pollen by day, fireflies after dusk.
    val glow = tod != TimeOfDay.DAY
    for (i in 0 until 26) {
        val speed = 0.6f + (i % 7) * 0.15f
        val baseX = (i * 157.3f) % layout.place.width
        val ix = ((baseX - scroll * speed) % layout.place.width + layout.place.width) % layout.place.width
        val iy = 380f + (i * 83.1f) % 480f + 18f * sin(t * 0.7f + i)
        val c = Offset(layout.x(ix), layout.y(iy))
        val a = 0.35f + 0.35f * sin(t * (1.1f + i % 4 * 0.3f) + i * 1.7f)
        val col = if (glow) Color(0xFFCFFF9A) else Color(0xFFFFF3C9)
        val r = (if (glow) 9f else 5f) * layout.scale
        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = a), Color.Transparent), c, r * 2.2f), r * 2.2f, c,
            blendMode = if (glow) BlendMode.Screen else BlendMode.SrcOver)
    }

    tile(art.front, layout, scroll * FRONT, tod)

    val vig = when (tod) { TimeOfDay.DAY -> 0.16f; TimeOfDay.TWILIGHT -> 0.28f; TimeOfDay.NIGHT -> 0.42f }
    drawRect(
        brush = Brush.radialGradient(
            0.55f to Color.Transparent, 1.0f to Color.Black.copy(alpha = vig),
            center = Offset(size.width / 2f, size.height / 2f), radius = max(size.width, size.height) * 0.62f,
        )
    )
}
