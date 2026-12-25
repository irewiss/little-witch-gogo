package com.littlewitch.gogo

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Maps painting pixels to screen pixels. The painting fills the screen height (or width, if it is narrower than the
 * screen); a painting wider than the screen pans sideways: [panX] is the painting x at the screen's left edge
 * (null = centred). Wide Home Ground Scenes are about 2x the screen (concept v3).
 */
class SceneLayout(val screen: Size, val place: Place, panX: Float? = null) {
    /** The same view with Gogo standing elsewhere. */
    fun withFeet(p: Pt) = SceneLayout(screen, place.copy(gogoFeet = p), pan)
    val scale: Float = max(screen.width / place.width, screen.height / place.height)
    /** How far the painting can pan, in painting pixels. */
    val maxPan: Float = (place.width - screen.width / scale).coerceAtLeast(0f)
    val pan: Float = (panX ?: (maxPan / 2f)).coerceIn(0f, maxPan)
    val dx: Float = if (maxPan > 0f) -pan * scale else (screen.width - place.width * scale) / 2f
    val dy: Float = (screen.height - place.height * scale) / 2f

    /** Screen to painting pixels. */
    fun ix(sx: Float) = (sx - dx) / scale
    fun iy(sy: Float) = (sy - dy) / scale
    fun x(ix: Float) = dx + ix * scale
    fun y(iy: Float) = dy + iy * scale
    fun pt(p: Pt) = Offset(x(p.x), y(p.y))

    /** Screen pixels per frame pixel for Gogo. */
    val spriteK: Float get() = scale * place.gogoScale * GOGO_SIZE

    fun spriteRect(anim: Anim, offsetX: Float = 0f): Rect {
        val k = spriteK
        val left = x(place.gogoFeet.x + offsetX) - anim.frameW / 2f * k
        val top = y(place.gogoFeet.y) - anim.floorY * k
        return Rect(left, top, left + anim.frameW * k, top + anim.frameH * k)
    }

    /** Top of Gogo's hat on screen, for the speech bubble. */
    fun feetX(offsetX: Float) = x(place.gogoFeet.x + offsetX)

    fun headTop(anim: Anim): Float = y(place.gogoFeet.y) - (anim.floorY - 40) * spriteK
}

private val WARM = Color(0xFFFFC36B)
private val COOL = Color(0xFF8FB8FF)

fun DrawScope.drawScene(
    layout: SceneLayout,
    /** The painting's strips, left to right. */
    bg: List<ImageBitmap>,
    tod: TimeOfDay,
    sprite: ImageBitmap?,
    anim: Anim?,
    t: Float, // seconds, for flicker and pulse
    offsetX: Float = 0f,
    flip: Boolean = false,
    /** A companion's frame, animation and position (painting pixels from Gogo's spot), or null. */
    companion: ImageBitmap? = null,
    companionAnim: Anim? = null,
    companionX: Float = 0f,
    /** The magic circle glows brighter (crystals placed, or waiting for them). */
    circleLit: Float = 0f,
    /** Drawn on the painting, under Gogo: decorations. */
    props: (DrawScope.() -> Unit)? = null,
    /** The dusty painting over the clean one: 1 = all dusty; below 1 a clean ring grows from the circle. */
    dusty: List<ImageBitmap>? = null,
    dustyA: Float = 0f,
    /** Drawn over Gogo and the companion: furniture she stands behind. */
    foreground: (DrawScope.() -> Unit)? = null,
    /** In the dust layer, over the dusty painting: a cover drawn by code (Clean.drawCover). */
    cover: (DrawScope.() -> Unit)? = null,
    /** Cut out of the dust layer: what the finger has cleaned (Clean.drawWipes). */
    wipes: (DrawScope.() -> Unit)? = null,
    /** On the painting, under the dust layer: what lies hidden under the cover (a find quest's thing, Quests.Find). */
    underDust: (DrawScope.() -> Unit)? = null,
) {
    val place = layout.place
    val s = layout.scale

    // 1. The painting, colour graded for the time of day, strip by strip.
    val grade = ColorFilter.colorMatrix(sceneMatrix(tod, place.paintedAtNight))
    var left = 0f
    for (img in bg) {
        val x0 = layout.x(left)
        val x1 = layout.x(left + img.width * place.height.toFloat() / img.height)
        drawImage(
            image = img,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(img.width, img.height),
            dstOffset = IntOffset(x0.roundToInt(), layout.dy.roundToInt()),
            dstSize = IntSize((x1.roundToInt() - x0.roundToInt()), (place.height * s).roundToInt()),
            colorFilter = grade,
            filterQuality = FilterQuality.High,
        )
        left += img.width * place.height.toFloat() / img.height
    }
    underDust?.invoke(this)
    if ((dusty != null || cover != null) && dustyA > 0.001f) {
        val cc0 = layout.pt(place.circle)
        drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
        var l2 = 0f
        if (dusty != null) for (img in dusty) {
            val x0 = layout.x(l2); val x1 = layout.x(l2 + img.width * place.height.toFloat() / img.height)
            drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset(x0.roundToInt(), layout.dy.roundToInt()),
                IntSize(x1.roundToInt() - x0.roundToInt(), (place.height * s).roundToInt()), colorFilter = grade, filterQuality = FilterQuality.High)
            l2 += img.width * place.height.toFloat() / img.height
        }
        cover?.invoke(this)
        wipes?.invoke(this)
        if (dustyA < 1f) {
            // The dust blows away from the circle: a soft-edged hole that grows until it covers the screen.
            val far = maxOf(size.width, size.height) * 1.5f
            val rr = (1f - dustyA) * far + 1f
            drawCircle(Brush.radialGradient(0.7f to Color.Black, 1f to Color.Transparent, center = cc0, radius = rr), rr, cc0, blendMode = BlendMode.DstOut)
        }
        drawContext.canvas.restore()
    }

    // 2. Daylight through the window.
    place.window?.let { w ->
        if (tod != TimeOfDay.NIGHT) {
            val r = Rect(layout.x(w[0]), layout.y(w[1]), layout.x(w[2]), layout.y(w[3]))
            val top = if (tod == TimeOfDay.DAY) Color(0xFFCFEAFF) else Color(0xFFFFB38A)
            val bottom = if (tod == TimeOfDay.DAY) Color(0xFFFFF4D8) else Color(0xFFB98AD8)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(top, bottom), r.top, r.bottom),
                topLeft = r.topLeft,
                size = r.size,
                cornerRadius = CornerRadius(r.width / 2f, r.width / 2f),
                alpha = if (tod == TimeOfDay.DAY) 0.62f else 0.4f,
                blendMode = BlendMode.Screen,
            )
        }
    }

    // 3. Lamps, candles and crystals keep glowing; stronger when it is dark.
    val glowStrength = when (tod) {
        TimeOfDay.DAY -> 0.10f
        TimeOfDay.TWILIGHT -> 0.28f
        TimeOfDay.NIGHT -> 0.48f
    }
    place.glows.forEachIndexed { i, g ->
        val flicker = 0.85f + 0.15f * sin(t * (2.1f + i * 0.37f) + i)
        val c = layout.pt(g.at)
        val radius = g.radius * s * 1.6f
        val col = if (g.warm) WARM else COOL
        val lit = 1f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(col.copy(alpha = glowStrength * flicker * lit), Color.Transparent), c, radius
            ),
            radius = radius,
            center = c,
            blendMode = BlendMode.Screen,
        )
    }

    // 4. The magic circle breathes slowly; when the game asks for a tap on it, it glows 50% brighter (Raphael, 2026-12-15).
    val pulse = 0.5f + 0.5f * sin(t * 1.3f)
    val cc = layout.pt(place.circle)
    val rx = place.circleRx * s
    withTransform({ scale(1f, place.circleRy / place.circleRx, pivot = cc) }) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf((if (circleLit > 0f) Color(0xFF39D6C0) else WARM).copy(alpha = ((0.10f + 0.14f * pulse + 0.3f * circleLit) * (if (circleLit > 0f) 1.5f else 1f)).coerceAtMost(1f)), Color.Transparent), cc, rx
            ),
            radius = rx,
            center = cc,
            blendMode = BlendMode.Screen,
        )
    }

    props?.invoke(this)

    drawActors(layout, tod, sprite, anim, offsetX, flip, companion, companionAnim, companionX, t)
    foreground?.invoke(this)

    // 6. Vignette.
    val vig = when (tod) {
        TimeOfDay.DAY -> 0.18f
        TimeOfDay.TWILIGHT -> 0.30f
        TimeOfDay.NIGHT -> 0.45f
    }
    drawRect(
        brush = Brush.radialGradient(
            0.55f to Color.Transparent,
            1.0f to Color.Black.copy(alpha = vig),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = max(size.width, size.height) * 0.62f,
        )
    )
}

/** The companion behind Gogo, then Gogo, each with a soft contact shadow. */
fun DrawScope.drawActors(
    layout: SceneLayout,
    tod: TimeOfDay,
    sprite: ImageBitmap?,
    anim: Anim?,
    offsetX: Float = 0f,
    flip: Boolean = false,
    companion: ImageBitmap? = null,
    companionAnim: Anim? = null,
    companionX: Float = 0f,
    t: Float = 0f,
) {
    val place = layout.place
    // 5. The companion behind Gogo, with her own small shadow.
    if (companion != null && companionAnim != null) {
        val r = layout.spriteRect(companionAnim, companionX)
        val feet = layout.pt(Pt(place.gogoFeet.x + companionX, place.gogoFeet.y))
        val shadowW = FRAME_SIZE * layout.spriteK * 0.42f
        drawOval(
            brush = Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent), feet, shadowW / 2f),
            topLeft = Offset(feet.x - shadowW / 2f, feet.y - shadowW * 0.08f),
            size = Size(shadowW, shadowW * 0.16f),
        )
        drawImage(
            image = companion,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(companion.width, companion.height),
            dstOffset = IntOffset(r.left.roundToInt(), r.top.roundToInt()),
            dstSize = IntSize(r.width.roundToInt(), r.height.roundToInt()),
            colorFilter = ColorFilter.colorMatrix(spriteMatrix(if (place.paintedAtNight) TimeOfDay.TWILIGHT else tod)),
            filterQuality = FilterQuality.High,
        )
    }

    // Gogo, with a soft contact shadow.
    if (sprite != null && anim != null) {
        val r = layout.spriteRect(anim, offsetX)
        val feet = layout.pt(Pt(place.gogoFeet.x + offsetX, place.gogoFeet.y))
        val shadowW = FRAME_SIZE * layout.spriteK * 0.56f
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent),
                feet, shadowW / 2f
            ),
            topLeft = Offset(feet.x - shadowW / 2f, feet.y - shadowW * 0.09f),
            size = Size(shadowW, shadowW * 0.18f),
        )
        val mirrorGogo = flip && !anim.directional
        // Long holds (the magnifying-glass search) breathe a little, from the feet, so she never looks frozen.
        val breath = if (anim.breathes) 1f + 0.012f * sin(t * 2.2f) else 1f
        withTransform({
            if (mirrorGogo) scale(-1f, 1f, pivot = Offset(r.center.x, r.center.y))
            if (breath != 1f) scale(1f, breath, pivot = feet)
        }) {
            drawImage(
                image = sprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprite.width, sprite.height),
                dstOffset = IntOffset(r.left.roundToInt(), r.top.roundToInt()),
                dstSize = IntSize(r.width.roundToInt(), r.height.roundToInt()),
                colorFilter = ColorFilter.colorMatrix(spriteMatrix(if (place.paintedAtNight) TimeOfDay.TWILIGHT else tod)),
                filterQuality = FilterQuality.High,
            )
        }
    }

}


