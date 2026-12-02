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
    val spriteK: Float get() = scale * place.gogoScale

    fun spriteRect(anim: Anim): Rect {
        val k = spriteK
        val left = x(place.gogoFeet.x) - FRAME_SIZE / 2f * k
        val top = y(place.gogoFeet.y) - anim.floorY * k
        return Rect(left, top, left + FRAME_SIZE * k, top + FRAME_SIZE * k)
    }

    /** Top of Gogo's hat on screen, for the speech bubble. */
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
        colorFilter = ColorFilter.colorMatrix(sceneMatrix(tod)),
        filterQuality = FilterQuality.High,
    )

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
        drawCircle(
            brush = Brush.radialGradient(
                listOf(col.copy(alpha = glowStrength * flicker), Color.Transparent), c, radius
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

    // 5. Gogo, with a soft contact shadow.
    if (sprite != null && anim != null) {
        val r = layout.spriteRect(anim)
        val feet = layout.pt(place.gogoFeet)
        val shadowW = FRAME_SIZE * layout.spriteK * 0.56f
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent),
                feet, shadowW / 2f
            ),
            topLeft = Offset(feet.x - shadowW / 2f, feet.y - shadowW * 0.09f),
            size = Size(shadowW, shadowW * 0.18f),
        )
        drawImage(
            image = sprite,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(sprite.width, sprite.height),
            dstOffset = IntOffset(r.left.roundToInt(), r.top.roundToInt()),
            dstSize = IntSize(r.width.roundToInt(), r.height.roundToInt()),
            colorFilter = ColorFilter.colorMatrix(spriteMatrix(tod)),
            filterQuality = FilterQuality.High,
        )
    }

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
