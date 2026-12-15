package com.littlewitch.gogo

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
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
 * The side-scrolling walk between Locations (map doc, "Trails"), from Raphael's layers (2026-12-05),
 * magenta keyed out, each layer tiling without a seam.
 * [top] is where a layer starts in Trail pixels (the Trail is 1672 x 941 like a Scene),
 * [unit] how many Trail pixels one image pixel covers (some layers are stored at lower resolution).
 */
class TrailLayer(val img: ImageBitmap, val top: Float, val unit: Float)
class TrailArt(val name: String, val sky: TrailLayer, val far: TrailLayer, val mid: TrailLayer, val ground: TrailLayer, val front: TrailLayer,
    val puddle: ImageBitmap)

/**
 * Raphael (2026-12-05): Gogo 25% smaller on the Trail. The layers below are already sized for that:
 * each one is (top, unit) in Trail pixels, with Gogo's feet on 760.
 */
const val TRAIL_ZOOM = 0.75f

/**
 * One Trail per Location (Raphael's 5-layer art, 2026-12-08), keyed and made to tile in /home/user/trail3 and trail4.
 * The walk toward a Location uses its Trail (see [Trails.forWalk]).
 */
class TrailSpec(val name: String, val sky: Pair<Float, Float>, val far: Pair<Float, Float>, val mid: Pair<Float, Float>,
    val ground: Pair<Float, Float>, val front: Pair<Float, Float>)

object Trails {
    val MOUHTSUE = TrailSpec("mouhtsue", 0f to 2f, 93f to 1.2f, 367f to 0.6f, 472f to 1.1f, 0f to 2f)
    /** Raphael: the sea horizon sits about mid-screen so it shows above the path. */
    val FUKUYAMOUH = TrailSpec("fukuyamouh", 0f to 2f, 149f to 1.36f, 270f to 0.8f, 452f to 1.1f, 0f to 2f)
    /** Raphael asked whether the big crystal sat too low: its tip shows at about a quarter of the screen height. */
    val KAMOUNARIMON = TrailSpec("kamounarimon", 0f to 2f, 100f to 0.9f, 346.4f to 0.8f, 485f to 1.1f, 0f to 2f)
    /** The Trail drawn for a Location, or null where none exists yet. */
    fun of(id: Int?): TrailSpec? = when (id) {
        8 -> MOUHTSUE
        11 -> FUKUYAMOUH
        9 -> KAMOUNARIMON
        else -> null
    }
    /** The walk toward [dest] uses its Trail; without one, the Trail of the Location she leaves. */
    fun forWalk(dest: Int?, from: Int?): TrailSpec = of(dest) ?: of(from) ?: MOUHTSUE
}

fun loadTrailArt(ctx: Context, spec: TrailSpec = Trails.MOUHTSUE): TrailArt {
    fun l(n: String, tu: Pair<Float, Float>) = TrailLayer(loadAssetBitmap(ctx, "trail/${spec.name}/$n.webp"), tu.first, tu.second)
    return TrailArt(
        name = spec.name,
        sky = l("sky", spec.sky),
        far = l("far", spec.far),
        mid = l("mid", spec.mid),
        ground = l("ground", spec.ground),
        front = l("front", spec.front),
        puddle = loadAssetBitmap(ctx, "trail/puddle.webp"),
    )
}

/** How fast each layer slides compared with the ground under Gogo's feet. */
private const val SKY = 0.03f
private const val FAR = 0.12f
private const val MID = 0.4f
private const val FRONT = 1.7f

private fun DrawScope.tile(l: TrailLayer, layout: SceneLayout, scroll: Float, tod: TimeOfDay) {
    val img = l.img
    val w = img.width * l.unit * layout.scale
    val h = img.height * l.unit * layout.scale
    // Scroll is in Trail pixels; wrap so the layer repeats forever.
    var x = layout.dx - ((scroll * layout.scale) % w + w) % w
    val m = ColorFilter.colorMatrix(sceneMatrix(tod, false))
    while (x < size.width) {
        drawImage(
            image = img, srcOffset = IntOffset.Zero, srcSize = IntSize(img.width, img.height),
            dstOffset = IntOffset(floor(x).toInt(), layout.y(l.top).roundToInt()),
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
    /** Centre of a puddle on the path, in Trail pixels, or null. */
    puddleX: Float? = null,
) {
    // Sky.
    val (top, bottom) = when (tod) {
        TimeOfDay.DAY -> Color(0xFF8FC2EE) to Color(0xFFEAF2F2)
        TimeOfDay.TWILIGHT -> Color(0xFF5E4F92) to Color(0xFFF2B286)
        TimeOfDay.NIGHT -> Color(0xFF0F1533) to Color(0xFF353A66)
    }
    drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, size.height * 0.8f))
    tile(art.sky, layout, scroll * SKY, tod)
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
    if (puddleX != null) {
        val p = art.puddle
        val w = 420f * TRAIL_ZOOM; val h = w * p.height / p.width
        drawImage(
            image = p, srcOffset = IntOffset.Zero, srcSize = IntSize(p.width, p.height),
            dstOffset = IntOffset(layout.x(puddleX - w / 2f).roundToInt(), layout.y(layout.place.gogoFeet.y + 4f - h / 2f).roundToInt()),
            dstSize = IntSize((w * layout.scale).roundToInt(), (h * layout.scale).roundToInt()),
            colorFilter = ColorFilter.colorMatrix(sceneMatrix(tod, false)), filterQuality = FilterQuality.High,
        )
    }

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

/**
 * A band of the Trail with Gogo (and Pouic behind her) walking along it, for the walking lesson (Raphael,
 * 2026-12-15: "something big, and fun"). The Trail is drawn as wide as the band; the view is moved so that her feet
 * stand near its bottom edge.
 */
@androidx.compose.runtime.Composable
fun TrailStrip(modifier: androidx.compose.ui.Modifier, pouic: Boolean = true) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var art by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<TrailArt?>(null) }
    var walk by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var otter by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<List<ImageBitmap>>(emptyList()) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            walk = SpriteBank.frames(ctx, Anim.WALK_RIGHT)
            if (pouic) otter = SpriteBank.frames(ctx, Anim.POUIC_WALK_RIGHT)
            art = loadTrailArt(ctx, Trails.MOUHTSUE)
        }
    }
    var t by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(art) {
        if (art == null) return@LaunchedEffect
        val s0 = System.nanoTime()
        while (true) androidx.compose.runtime.withFrameNanos { t = (it - s0) / 1e9f }
    }
    val tod = androidx.compose.runtime.remember { timeOfDayNow() }
    androidx.compose.foundation.Canvas(modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))) {
        val a = art ?: return@Canvas
        // A virtual screen as wide as the band with the Trail's own proportions; then shift it up.
        val virt = androidx.compose.ui.geometry.Size(size.width, size.width * Places.TRAIL.height / Places.TRAIL.width)
        val layout = SceneLayout(virt, Places.TRAIL)
        val feetY = layout.y(Places.TRAIL.gogoFeet.y)
        val shift = size.height * 0.92f - feetY
        val frame = if (walk.isNotEmpty()) walk[((t * 1000 / Anim.WALK_RIGHT.frameMs).toInt()) % walk.size] else null
        val pf = if (otter.isNotEmpty()) otter[((t * 1000 / Anim.POUIC_WALK_RIGHT.frameMs).toInt()) % otter.size] else null
        clipRect {
            translate(top = shift) {
                drawTrail(layout, a, tod, t, t * 260f, frame, Anim.WALK_RIGHT, pf, if (pf != null) Anim.POUIC_WALK_RIGHT else null, -260f)
            }
        }
    }
}
