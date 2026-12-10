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

/** Maps background-image pixels to screen pixels (the painting is cropped to fill the screen). */
class SceneLayout(screen: Size, val place: Place) {
    val scale: Float = max(screen.width / place.width, screen.height / place.height)
    val dx: Float = (screen.width - place.width * scale) / 2f
    val dy: Float = (screen.height - place.height * scale) / 2f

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
    bg: ImageBitmap,
    tod: TimeOfDay,
    sprite: ImageBitmap?,
    anim: Anim?,
    t: Float, // seconds, for flicker and pulse
    offsetX: Float = 0f,
    flip: Boolean = false,
    /** Pouic's frame, animation and position (image pixels from Gogo's spot), or null when he isn't here. */
    companion: ImageBitmap? = null,
    companionAnim: Anim? = null,
    companionX: Float = 0f,
    /** Ash over the painting until the Scene is mended (Mending Circle, 2026-12-09). */
    ash: AshLayer? = null,
) {
    val place = layout.place
    val s = layout.scale

    // 1. The painting, colour graded for the time of day.
    drawImage(
        image = bg,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bg.width, bg.height),
        dstOffset = IntOffset(layout.dx.roundToInt(), layout.dy.roundToInt()),
        dstSize = IntSize((place.width * s).roundToInt(), (place.height * s).roundToInt()),
        colorFilter = ColorFilter.colorMatrix(sceneMatrix(tod, place.paintedAtNight)),
        filterQuality = FilterQuality.High,
    )

    // 1b. Ash: Raphael's ash painting (or a grey placeholder), cleared outward from the Magic Circle.
    ash?.let { drawAsh(layout, bg, tod, it) }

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
        // Under the ash or the mess, lamps and candles are out (indoor) or dimmed (outdoor) until the ring reaches them.
        val lit = ash?.let { a -> a.unlit + (1f - a.unlit) * ashClear(layout, a, c) } ?: 1f
        if (lit <= 0.01f) return@forEachIndexed
        drawCircle(
            brush = Brush.radialGradient(
                listOf(col.copy(alpha = glowStrength * flicker * lit), Color.Transparent), c, radius
            ),
            radius = radius,
            center = c,
            blendMode = BlendMode.Screen,
        )
    }

    // 4. The magic circle breathes slowly.
    val pulse = 0.5f + 0.5f * sin(t * 1.3f)
    val cc = layout.pt(place.circle)
    val rx = place.circleRx * s
    withTransform({ scale(1f, place.circleRy / place.circleRx, pivot = cc) }) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(WARM.copy(alpha = 0.10f + 0.14f * pulse), Color.Transparent), cc, rx
            ),
            radius = rx,
            center = cc,
            blendMode = BlendMode.Screen,
        )
    }

    drawActors(layout, tod, sprite, anim, offsetX, flip, companion, companionAnim, companionX, t)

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

/** The dream cloud, above and to the right of sleeping Gogo's hat. [cloud] is a 256 x 256 frame. */
fun DrawScope.drawDreamCloud(layout: SceneLayout, cloud: ImageBitmap, offsetX: Float, tod: TimeOfDay) {
    val k = layout.spriteK
    val size = 230f * k
    val cx = layout.feetX(offsetX) + 150f * k
    val cy = layout.y(layout.place.gogoFeet.y) - Anim.SLEEPING.floorY * k
    drawImage(
        image = cloud,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(cloud.width, cloud.height),
        dstOffset = IntOffset((cx - size / 2f).roundToInt(), (cy - size / 2f).roundToInt()),
        dstSize = IntSize(size.roundToInt(), size.roundToInt()),
        colorFilter = ColorFilter.colorMatrix(spriteMatrix(if (layout.place.paintedAtNight) TimeOfDay.TWILIGHT else tod)),
        filterQuality = FilterQuality.High,
    )
}

/** Pouic behind Gogo, then Gogo, each with a soft contact shadow. */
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
    // 5. Pouic behind Gogo, with his own small shadow.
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


/** The ash over a Scene: [art] is the ash painting (null: the painting greyed out), [reach] how far it is cleared. */
class AshLayer(val art: ImageBitmap?, val reach: Float, val tint: Color = Color(0xFF5E5852), val unlit: Float = 0.5f)

/** How clean the ground is at [p]: 1 inside the cleared ring, 0 under the ash, soft at the edge (same shape as [drawAsh]'s hole). */
private fun ashClear(layout: SceneLayout, ash: AshLayer, p: Offset): Float {
    if (ash.reach <= 0f) return 0f
    val place = layout.place
    val c = layout.pt(place.circle)
    val rx = place.circleRx * ash.reach * layout.scale
    val ry = rx * ((place.circleRy / place.circleRx).coerceIn(0.25f, 1f) * 1.8f).coerceAtMost(1f)
    val dx = (p.x - c.x) / rx
    val dy = (p.y - c.y) / ry
    val d = kotlin.math.sqrt(dx * dx + dy * dy)
    return ((1f - d) / 0.28f).coerceIn(0f, 1f)
}

private fun DrawScope.drawAsh(layout: SceneLayout, bg: ImageBitmap, tod: TimeOfDay, ash: AshLayer) {
    val place = layout.place
    val s = layout.scale
    val dstOff = IntOffset(layout.dx.roundToInt(), layout.dy.roundToInt())
    val dstSize = IntSize((place.width * s).roundToInt(), (place.height * s).roundToInt())
    drawIntoCanvas { it.saveLayer(Rect(0f, 0f, size.width, size.height), Paint()) }
    val art = ash.art
    if (art != null) {
        drawImage(art, IntOffset.Zero, IntSize(art.width, art.height), dstOff, dstSize,
            colorFilter = ColorFilter.colorMatrix(sceneMatrix(tod, place.paintedAtNight)), filterQuality = FilterQuality.High)
    } else {
        val m = ColorMatrix().apply { setToSaturation(0.12f) }
        m.timesAssign(sceneMatrix(tod, place.paintedAtNight))
        drawImage(bg, IntOffset.Zero, IntSize(bg.width, bg.height), dstOff, dstSize,
            colorFilter = ColorFilter.colorMatrix(m), filterQuality = FilterQuality.Low)
        drawRect(ash.tint.copy(alpha = 0.42f), Offset(dstOff.x.toFloat(), dstOff.y.toFloat()),
            Size(dstSize.width.toFloat(), dstSize.height.toFloat()))
    }
    if (ash.reach > 0f) {
        // The cleared ground: an ellipse around the circle, flattened like the circle on the floor, soft at the edge.
        val c = layout.pt(place.circle)
        val rx = place.circleRx * ash.reach * s
        val flat = (place.circleRy / place.circleRx).coerceIn(0.25f, 1f) * 1.8f
        withTransform({ scale(1f, flat.coerceAtMost(1f), c) }) {
            drawCircle(Brush.radialGradient(0f to Color.Black, 0.72f to Color.Black, 1f to Color.Transparent, center = c, radius = rx),
                rx, c, blendMode = BlendMode.DstOut)
        }
    }
    drawIntoCanvas { it.restore() }
}
