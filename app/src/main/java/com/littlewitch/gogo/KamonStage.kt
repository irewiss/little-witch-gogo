package com.littlewitch.gogo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** The camera and the light of the Kamon chapter: everything here only draws, from the time it is given. */

/** The paintings of this chapter (by the start of their names). They are small enough to keep a few decoded. */
internal val KAMON_ART = listOf("cave_", "kamon_", "fight_", "fx_")

private fun ease(f: Float, move: Move): Float = when (move) {
    Move.SOFT -> f * f * (3 - 2 * f)
    Move.OUT -> 1 - (1 - f).pow(3)
    Move.IN -> f * f * f
    Move.LINEAR -> f
}

/** A value on its way from [from] to [to]. */
internal class Ramp(private val from: Float, private val to: Float, private val t0: Long, private val ms: Int) {
    fun at(now: Long): Float = if (ms <= 0) to else from + (to - from) * ((now - t0) / ms.toFloat()).coerceIn(0f, 1f)
    /** The same value turning toward a new goal, from where it is now. */
    fun to(goal: Float, now: Long, over: Int) = Ramp(at(now), goal, now, over)
    companion object { fun still(v: Float) = Ramp(v, v, 0, 0) }
}

/** A camera move over a painting. */
internal class CamMove(private val from: Cam, private val to: Cam, private val t0: Long, private val ms: Int, private val move: Move) {
    fun at(now: Long): Cam {
        val e = ease(if (ms <= 0) 1f else ((now - t0) / ms.toFloat()).coerceIn(0f, 1f), move)
        return Cam(from.x + (to.x - from.x) * e, from.y + (to.y - from.y) * e, from.z * (to.z / from.z).pow(e))
    }
    /** The same, with a slow drift on top, so a still picture never looks frozen. */
    fun alive(now: Long): Cam {
        val c = at(now)
        return Cam(c.x + 0.004f * sin(now / 4700f), c.y + 0.005f * sin(now / 6100f + 1f), c.z * (1.014f + 0.012f * sin(now / 5300f)))
    }
}

/** A burst of light over the whole screen. */
internal class Light(val color: Color, val alpha: Float, val t0: Long, val ms: Int)

/** Where the painting lies on the screen: its top left corner, and pixels per painting pixel. The edges stay outside. */
private fun place(c: Cam, iw: Float, ih: Float, w: Float, h: Float): Pair<Offset, Float> {
    val k = max(w / iw, h / ih) * max(1f, c.z)
    return Offset((w / 2f - c.x * iw * k).coerceIn(w - iw * k, 0f), (h / 2f - c.y * ih * k).coerceIn(h - ih * k, 0f)) to k
}

/** Where the point ([x], [y]) of the painting (0..1) is on the screen. */
internal fun camPoint(c: Cam, iw: Float, ih: Float, w: Float, h: Float, x: Float, y: Float): Offset {
    val (o, k) = place(c, iw, ih, w, h)
    return Offset(o.x + x * iw * k, o.y + y * ih * k)
}

private fun DrawScope.inPainting(img: ImageBitmap, c: Cam, block: DrawScope.() -> Unit) {
    val (o, k) = place(c, img.width.toFloat(), img.height.toFloat(), size.width, size.height)
    withTransform({ translate(o.x, o.y); scale(k, k, Offset.Zero) }) { block() }
}

private fun DrawScope.whole(img: ImageBitmap, alpha: Float = 1f, filter: ColorFilter? = null, blend: BlendMode = BlendMode.SrcOver) = drawImage(img, IntOffset.Zero, IntSize(img.width, img.height),
    IntOffset.Zero, IntSize(img.width, img.height), alpha = alpha.coerceIn(0f, 1f), colorFilter = filter, blendMode = blend, filterQuality = FilterQuality.Medium)

internal fun DrawScope.drawCam(imgs: List<ImageBitmap>, c: Cam, alpha: Float, filter: ColorFilter?) {
    val img = imgs.firstOrNull() ?: return
    if (alpha <= 0f) return
    if (imgs.size == 1) { inPainting(img, c) { whole(img, alpha, filter) }; return }
    // A wide painting in tiles (the Atelier): the camera sees all of them side by side, as one painting.
    val tw = imgs.sumOf { it.width }.toFloat()
    val (o, k) = place(c, tw, img.height.toFloat(), size.width, size.height)
    withTransform({ translate(o.x, o.y); scale(k, k, Offset.Zero) }) {
        var x = 0
        // Each tile reaches 1 px under the next one: between two soft edges, a dark hairline would run down the painting.
        imgs.forEachIndexed { i, t ->
            val under = if (i < imgs.lastIndex) 1 else 0
            drawImage(t, IntOffset.Zero, IntSize(t.width, t.height), IntOffset(x, 0), IntSize(t.width + under, t.height), alpha = alpha.coerceIn(0f, 1f), colorFilter = filter, filterQuality = FilterQuality.Medium)
            x += t.width
        }
    }
}

/** Where a point of a painting in tiles (0..1 across all tiles together) lands under [drawCam]. */
internal fun DrawScope.camPointOf(imgs: List<ImageBitmap>, c: Cam, x: Float, y: Float): Pair<Offset, Float> {
    val tw = imgs.sumOf { it.width }.toFloat(); val ih = imgs.first().height.toFloat()
    val (_, k) = place(c, tw, ih, size.width, size.height)
    return camPoint(c, tw, ih, size.width, size.height, x, y) to k
}

/** Red light over a picture ([k] 0..1); with no red, [plain] as it is. */
internal fun redden(plain: ColorFilter?, k: Float): ColorFilter? {
    if (k <= 0.001f) return plain
    // The colours lose a quarter of themselves, then green and blue sink.
    val m = ColorMatrix().apply { setToSaturation(1f - 0.25f * k) }
    m.timesAssign(ColorMatrix().apply { setToScale(1f + 0.3f * k, 1f - 0.4f * k, 1f - 0.35f * k, 1f) })
    return ColorFilter.colorMatrix(m)
}

/** A soft round light. */
private fun DrawScope.glow(c: Offset, r: Float, color: Color, a: Float, blend: BlendMode = BlendMode.Screen) {
    if (a <= 0.004f || r <= 0f) return
    drawCircle(Brush.radialGradient(0f to color.copy(alpha = a.coerceAtMost(1f)), 0.35f to color.copy(alpha = 0.45f * a.coerceAtMost(1f)), 1f to color.copy(alpha = 0f), center = c, radius = r),
        r, c, blendMode = blend)
}

private fun DrawScope.flatGlow(c: Offset, rx: Float, ry: Float, color: Color, a: Float) =
    withTransform({ scale(1f, ry / rx, c) }) { glow(c, rx, color, a) }

internal fun DrawScope.drawLight(l: Light, now: Long) {
    val f = ((now - l.t0) / l.ms.toFloat()).coerceIn(0f, 1f)
    if (f < 1f) drawRect(l.color, alpha = l.alpha * (1f - f) * (1f - f), blendMode = BlendMode.Screen)
}

/** The beam reaches the screen: white from the lower right corner, until there is nothing else. */
internal fun DrawScope.drawFlood(f: Float) {
    if (f <= 0f) return
    val c = Offset(size.width * 0.94f, size.height)
    val r = size.width * (0.25f + 2.1f * f * f)
    drawCircle(Brush.radialGradient(0f to Color.White, 0.3f to Color.White, 0.5f to Color(0xD0FFF0F0), 0.72f to Color(0x60FF98A0), 1f to Color(0x00FF4050), center = c, radius = r), r, c)
    drawRect(Color.White, alpha = ((f - 0.55f) / 0.45f).coerceIn(0f, 1f))
}

/** The Atelier's circle is awake: a slow breath of light on the painted circle. */
internal fun DrawScope.drawAtelierCircle(c: Offset, rx: Float, ry: Float, now: Long, a: Float) {
    val breath = 0.5f + 0.5f * sin(now / 900f)
    flatGlow(c, rx * 1.25f, ry * 1.5f, Color(0xFF7FE8D8), a * (0.2f + 0.14f * breath))
    drawOval(Color(0xFFA8FFF0), Offset(c.x - rx, c.y - ry), Size(rx * 2, ry * 2), alpha = a * (0.16f + 0.2f * breath), style = Stroke(size.height * 0.004f), blendMode = BlendMode.Screen)
}

/** Everything that moves or shines over a painting. [age]: ms since this picture came up. */
internal fun DrawScope.drawFx(fx: Set<Fx>, img: ImageBitmap, cam: Cam, now: Long, age: Long, a: Float, shine: Float,
                              towerDark: ImageBitmap?, rings: List<Long>, blaze: Float) {
    if (a <= 0f) return
    val iw = img.width.toFloat(); val ih = img.height.toFloat()
    val (_, k) = place(cam, iw, ih, size.width, size.height)
    fun p(x: Float, y: Float) = camPoint(cam, iw, ih, size.width, size.height, x, y)
    val s = size.height / 1080f
    if (Fx.TOWER in fx) drawTower(img, towerDark, cam, now, rings, blaze, a)
    if (Fx.DEBRIS in fx) drawDebris(age, a)
    if (Fx.CAVE_CIRCLE in fx) {
        val c = p(0.683f, 0.6f); val breath = 0.5f + 0.5f * sin(now / 850f)
        val v = shine.coerceAtLeast(0.12f)
        // Asleep until its puzzle is solved: the painting already shows the rings and a beam of light, so a dark layer drawn in
        // code covers them (the image file stays as Raphael made it) and lifts as [shine] rises.
        val asleep = (1f - shine.coerceIn(0f, 1f)) * a
        if (asleep > 0.01f) {
            val dark = Color(0xFF070B18)
            val rx = 0.30f * iw * k; val ry = 0.19f * ih * k
            withTransform({ scale(1f, ry / rx, c) }) {
                drawCircle(Brush.radialGradient(0f to dark.copy(alpha = 0.86f * asleep), 0.7f to dark.copy(alpha = 0.78f * asleep), 1f to Color.Transparent, center = c, radius = rx), rx, c)
            }
            val bw = 0.07f * iw * k
            drawRect(Brush.horizontalGradient(0f to Color.Transparent, 0.3f to dark.copy(alpha = 0.85f * asleep), 0.7f to dark.copy(alpha = 0.85f * asleep), 1f to Color.Transparent, startX = c.x - bw, endX = c.x + bw),
                Offset(c.x - bw, 0f), Size(bw * 2f, c.y))
        }
        flatGlow(c, 0.2f * iw * k, 0.12f * ih * k, Color(0xFF66B8FF), a * v * (0.34f + 0.18f * breath))
        for (i in 0 until 22) {  // motes rise from the runes
            val r = Random(i * 71 + 5); val life = 2600 + r.nextInt(2200); val t = ((now + r.nextInt(9000)) % life) / life.toFloat()
            val at = Offset(c.x + (r.nextFloat() - 0.5f) * 0.3f * iw * k, c.y + (r.nextFloat() - 0.5f) * 0.09f * ih * k - t * 0.2f * ih * k)
            glow(at, (7f + 9f * r.nextFloat()) * s * cam.z, Color(0xFFBFE6FF), a * v.coerceAtMost(1f) * 0.9f * sin(t * PI.toFloat()))
        }
    }
    if (Fx.GLINTS in fx) ROOF_GLINTS.forEachIndexed { i, (x, y) ->
        val on = max(0f, sin(now / (780f + 60f * (i % 5)) + i * 1.9f)).pow(5)
        val c = p(x, y)
        glow(c, 44f * s * cam.z, Color(0xFFFF2038), a * (0.4f + 0.6f * on))
        drawCircle(Color(0xFFFF8088), 4f * s * cam.z, c, alpha = a * (0.45f + 0.55f * on))
    }
    if (Fx.HORIZON in fx) flatGlow(p(0.51f, 0.27f), 0.24f * iw * k, 0.085f * ih * k, Color(0xFFFF3040), a * (0.24f + 0.16f * sin(now / 1500f)))
    if (Fx.PARENTS in fx) PARENTS_LIGHT.forEachIndexed { i, body ->
        val on = a * (1f - abs(shine - (i + 1))).coerceAtLeast(0f) * (0.88f + 0.12f * sin(now / 620f))
        // Overlay only brightens what is painted there, so the light seems to come from inside the crystal. The halo is faint.
        body.forEach { (x, y, r) -> repeat(2) { glow(p(x, y), r * iw * k, Color(0xFFFFE2C4), on, BlendMode.Overlay) } }
        body.forEach { (x, y, r) -> glow(p(x, y), 1.5f * r * iw * k, Color(0xFFFF8A5C), 0.3f * on) }
    }
    if (Fx.DUST in fx) for (i in 0 until 26) {
        val r = Random(i * 131 + 9)
        val x = r.nextFloat() + 0.02f * sin(now / (2600f + 90f * i) + i); val y = (r.nextFloat() + now / (52_000f + 1600f * i)) % 1f
        glow(p(0.35f + 0.65f * x, y * 0.9f), (4f + 5f * r.nextFloat()) * s * cam.z, Color(0xFFFFE9C8), a * (0.12f + 0.22f * (0.5f + 0.5f * sin(now / 1300f + i * 2.4f))))
    }
    drawGold(fx, cam, now, a, shine, iw, k, s, rings, ::p)
    if (Fx.WOUND in fx) drawWound(now, a, shine, iw * k, rings, ::p)
    if (Fx.EMBERS in fx) for (i in 0 until 34) {
        val r = Random(i * 97 + 3); val life = 4200 + r.nextInt(4200); val n = now + r.nextInt(20_000)
        val t = (n % life) / life.toFloat(); val r2 = Random(i * 97 + (n / life).toInt())
        val x = (r2.nextFloat() * 1.2f - 0.1f + 0.12f * t + 0.012f * sin(now / 420f + i)) * size.width
        val y = (1.05f - r2.nextFloat() * 0.5f - 0.75f * t) * size.height
        val c = Offset(x, y); val on = a * min(1f, 6f * t) * min(1f, 3f * (1f - t))
        val rr = (2.2f + 3.6f * r.nextFloat()) * s
        glow(c, rr * 4.5f, Color(0xFFFF3A30), on * 0.6f)
        drawCircle(Color(0xFFFFB090), rr * 0.7f, c, alpha = on * 0.85f)
    }
}

/** Hizan's magic. [s]: pixels per dp-like unit, as in [drawFx]; [cracks]: when each crack of the dome started. */
private fun DrawScope.drawGold(fx: Set<Fx>, cam: Cam, now: Long, a: Float, shine: Float, iw: Float, k: Float, s: Float, cracks: List<Long>, p: (Float, Float) -> Offset) {
    val breath = 0.5f + 0.5f * sin(now / 520f)
    if (Fx.HAND in fx) HAND_RINGS.forEachIndexed { i, r ->
        val c = p(r[0], r[1]); val rx = r[2] * iw * k; val ry = r[3] * iw * k
        flatGlow(c, rx * 1.7f, ry * 2.6f, HIZAN, a * shine * (0.3f + 0.12f * breath))
        for (j in 0 until 9) {  // small lights run around each ring, so it turns
            val t = now / (if (i == 0) 520f else -430f) + j * 2f * PI.toFloat() / 9f
            glow(Offset(c.x + rx * cos(t), c.y + ry * sin(t)), 15f * s * cam.z, Color(0xFFFFE9A8), a * shine.coerceAtMost(1f) * (0.45f + 0.35f * sin(t)))
        }
    }
    if (Fx.PALM in fx) {
        val c = p(0.455f, 0.93f)
        flatGlow(c, (0.22f + 0.1f * shine) * iw * k, (0.055f + 0.03f * shine) * iw * k, HIZAN, a * (0.3f + 0.25f * shine) * (0.85f + 0.15f * breath))
        glow(c, 0.07f * iw * k, Color(0xFFFFF2C8), a * 0.3f * shine)
    }
    if (Fx.DOME in fx) {
        glow(p(0.689f, 0.6f), (0.125f + 0.03f * shine) * iw * k, HIZAN, a * shine * (0.2f + 0.08f * breath))
        cracks.indices.forEach { drawCrack(it, cracks, now, a, iw, k, p) }
    }
    val arm = if (Fx.ARM_FRONT in fx) ARM_FRONT else if (Fx.ARM_BACK in fx) ARM_BACK else null
    arm?.forEachIndexed { i, (x, y) ->
        val beat = 0.55f + 0.45f * sin(now / 260f + i * 1.3f)
        glow(p(x, y), (0.03f + 0.022f * shine) * iw * k, HIZAN, a * shine * (0.24f + 0.22f * beat))
    }
    if (Fx.GOLD in fx) for (i in 0 until 26) {
        val r = Random(i * 89 + 17); val life = 5200 + r.nextInt(5200); val n = now + r.nextInt(20_000)
        val t = (n % life) / life.toFloat(); val r2 = Random(i * 89 + (n / life).toInt())
        val c = Offset((r2.nextFloat() + 0.05f * sin(now / 900f + i)) * size.width, (1.02f - r2.nextFloat() * 0.75f - 0.35f * t) * size.height)
        val on = a * min(1f, 5f * t) * min(1f, 2.5f * (1f - t)); val rr = (1.8f + 2.6f * r.nextFloat()) * s
        glow(c, rr * 4.5f, HIZAN, on * 0.5f)
        drawCircle(Color(0xFFFFF0C4), rr * 0.7f, c, alpha = on * 0.8f)
    }
}

/** Gogo is dead, and a finger is on her wound (fight_19). The light starts there, reaches the cracks on her cheek, then her green eye,
 *  as [shine] goes from 0 to 1; above 1 her eye floods the picture. It jumps with each of her heartbeats ([beats]). */
private fun DrawScope.drawWound(now: Long, a: Float, shine: Float, u: Float, beats: List<Long>, p: (Float, Float) -> Offset) {
    val beat = beats.lastOrNull()?.let { (1f - (now - it) / 480f).coerceIn(0f, 1f).pow(2) } ?: 0f
    val s = shine.coerceIn(0f, 1f); val over = (shine - 1f).coerceAtLeast(0f)
    glow(p(0.43f, 0.86f), (0.055f + 0.10f * s + 0.03f * beat) * u, HIZAN, a * (0.22f + 0.12f * (0.5f + 0.5f * sin(now / 520f)) + 0.35f * s + 0.3f * beat))
    SLEEVE.forEachIndexed { i, (x, y) -> glow(p(x, y), 0.03f * u, HIZAN, a * (s * 7f - 0.5f * i).coerceIn(0f, 1f) * (0.4f + 0.45f * beat)) }
    CHEEK.forEachIndexed { i, (x, y) -> glow(p(x, y), 0.022f * u, HIZAN, a * (s * 5f - 1.6f - 0.35f * i).coerceIn(0f, 1f) * (0.35f + 0.55f * beat)) }
    val e = ((s - 0.4f) / 0.6f).coerceIn(0f, 1f); val eye = p(0.374f, 0.40f)
    glow(eye, (0.03f + 0.07f * e * e + 0.02f * beat + 0.28f * over) * u, LIFE, a * e * (0.45f + 0.4f * beat + over))
    glow(eye, (0.012f + 0.09f * over) * u, Color(0xFFE6FFF4), a * (e * e * (0.35f + 0.5f * beat) + over))
}

/** The light of her green eye. */
private val LIFE = Color(0xFF4DF0A8)
/** In fight_19: the gold cracks painted on the torn sleeve, and those on her cheek, from the wound outwards. */
private val SLEEVE = listOf(0.43f to 0.90f, 0.46f to 0.86f, 0.40f to 0.95f, 0.48f to 0.93f, 0.36f to 0.92f, 0.47f to 0.81f)
private val CHEEK = listOf(0.415f to 0.665f, 0.39f to 0.655f, 0.365f to 0.64f, 0.345f to 0.60f, 0.342f to 0.555f, 0.325f to 0.655f)

private val HIZAN = Color(0xFFFFB637)
/** The rings around her hand in fight_11: centre x, centre y (0..1), half width, half height (in painting widths). */
private val HAND_RINGS = listOf(floatArrayOf(0.442f, 0.079f, 0.082f, 0.028f), floatArrayOf(0.439f, 0.2f, 0.075f, 0.024f))
/** Where Hizan's magic burns in her bare arm, from the shoulder to the hand. */
private val ARM_FRONT = listOf(0.445f to 0.55f, 0.435f to 0.66f, 0.425f to 0.77f, 0.40f to 0.90f)
private val ARM_BACK = listOf(0.48f to 0.58f, 0.46f to 0.68f, 0.435f to 0.80f, 0.40f to 0.88f, 0.41f to 0.94f)

/** Where the light sits inside her parents' crystals in kamon_09, from the top down (x, y, radius): the smaller one, then the taller one
 *  ([Fx.PARENTS]). The fallen lantern stands in front of the smaller one, so its light stays above and beside it. */
private val PARENTS_LIGHT = listOf(
    listOf(Triple(0.709f, 0.33f, 0.032f), Triple(0.708f, 0.44f, 0.05f), Triple(0.69f, 0.54f, 0.05f)),
    listOf(Triple(0.554f, 0.24f, 0.038f), Triple(0.552f, 0.39f, 0.06f), Triple(0.555f, 0.55f, 0.08f)))
private val ROOF_GLINTS = listOf(0.06f to 0.42f, 0.14f to 0.5f, 0.21f to 0.55f, 0.385f to 0.61f, 0.42f to 0.64f, 0.47f to 0.44f,
    0.585f to 0.36f, 0.62f to 0.56f, 0.7f to 0.53f, 0.78f to 0.49f, 0.84f to 0.36f, 0.92f to 0.3f)

// ------------------------------------------------------------------------------------------------ The dome breaks (fight_14)

/** The front of the painted dome: its middle, half width, and half heights above and below the middle (all but the middle's y in painting widths). */
private const val DOME_X = 0.6893f
private const val DOME_Y = 0.61f
private const val DOME_RX = 0.0905f
private const val DOME_UP = 0.0815f
private const val DOME_DOWN = 0.0515f

/** One line of a crack. [at]: x, y pairs on the dome (-1..1); [far]: how far each point is from the blow, along the crack; [wide]: 1 for a main line. */
private class Strand(val at: FloatArray, val far: FloatArray, val wide: Float)
/** A piece of glass between the lines of a crack: it catches the light a little differently from its neighbours. */
private class Facet(val at: FloatArray, val far: Float, val light: Float)
private class Crack(val x: Float, val y: Float, val reach: Float, val strands: List<Strand>, val facets: List<Facet>)

/** The cracks are walked on a ball, not on the flat picture: they bend with the dome, get tighter toward its edge and cannot leave it.
 *  A line stops where it meets another one, as in real glass. */
private class CrackMaker {
    /** Every piece of line laid so far: x0, y0, x1, y1. */
    private val laid = ArrayList<FloatArray>()

    /** How far along a..b the first line already laid is met (0..1), or null. */
    private fun meets(ax: Float, ay: Float, bx: Float, by: Float): Float? {
        var first: Float? = null
        for (l in laid) {
            val dx = bx - ax; val dy = by - ay; val ex = l[2] - l[0]; val ey = l[3] - l[1]
            val den = dx * ey - dy * ex
            if (abs(den) < 1e-9f) continue
            val t = ((l[0] - ax) * ey - (l[1] - ay) * ex) / den; val u = ((l[0] - ax) * dy - (l[1] - ay) * dx) / den
            if (t > 0.002f && t <= 1f && u >= 0f && u <= 1f && (first == null || t < first)) first = t
        }
        return first
    }

    private fun lay(at: List<Float>) { for (i in 0 until at.size / 2 - 1) laid.add(floatArrayOf(at[2 * i], at[2 * i + 1], at[2 * i + 2], at[2 * i + 3])) }

    /** A jagged line from ([x], [y]) toward [dir], [long] radians of the ball at most. */
    private fun walk(x: Float, y: Float, dir: Float, start: Float, long: Float, wide: Float, r: Random): Strand {
        val at = arrayListOf(x, y); val far = arrayListOf(start)
        var px = x; var py = y; var pz = sqrt(max(0f, 1f - x * x - y * y)); var lean = dir; var s = 0f
        while (s < long) {
            val step = min(STEP, long - s) + 1e-4f
            lean += (r.nextFloat() - 0.5f) * 0.14f
            val d = lean + (r.nextFloat() - 0.5f) * 0.62f
            // The heading, laid flat against the ball where the line is now.
            var hx = cos(d); var hy = sin(d); val dot = hx * px + hy * py
            hx -= dot * px; hy -= dot * py; var hz = -dot * pz
            val n = sqrt(hx * hx + hy * hy + hz * hz).coerceAtLeast(1e-4f); hx /= n; hy /= n; hz /= n
            val nx = px * cos(step) + hx * sin(step); val ny = py * cos(step) + hy * sin(step); val nz = pz * cos(step) + hz * sin(step)
            s += step
            if (nz < 0.05f) break
            val hit = meets(px, py, nx, ny)
            if (hit != null) { at += px + (nx - px) * hit; at += py + (ny - py) * hit; far += start + s; break }
            at += nx; at += ny; far += start + s
            px = nx; py = ny; pz = nz
        }
        lay(at)
        return Strand(at.toFloatArray(), far.toFloatArray(), wide)
    }

    fun crack(x: Float, y: Float, rays: Int, reach: Float, seed: Int): Crack {
        val r = Random(seed); val strands = ArrayList<Strand>(); val facets = ArrayList<Facet>()
        val turn = r.nextFloat() * 6.28f
        val main = List(rays) { b -> walk(x, y, turn + (b + 0.55f * (r.nextFloat() - 0.5f)) * 6.2832f / rays, 0f, reach * (0.5f + 0.5f * r.nextFloat()), 0.7f + 0.3f * r.nextFloat(), r) }
        strands += main
        // Around the blow, short lines tie the main ones together, and cut the glass into pieces.
        for (b in 0 until rays) {
            val m = main[b]; val o = main[(b + 1) % rays]; var last = 0; var lastO = 0
            var ring = 1 + r.nextInt(2)
            while (ring < reach / STEP * 0.62f) {
                val other = (ring + r.nextInt(2)).coerceAtLeast(1)
                if (ring >= m.far.size - 1 || other >= o.far.size - 1) break
                val ax = m.at[2 * ring]; val ay = m.at[2 * ring + 1]; val bx = o.at[2 * other]; val by = o.at[2 * other + 1]
                val bend = (r.nextFloat() - 0.35f) * 0.22f
                val mx = (ax + bx) / 2f + (by - ay) * bend; val my = (ay + by) / 2f - (bx - ax) * bend
                val clear = mx * mx + my * my < 0.98f && (meets(ax, ay, mx, my) ?: 1f) > 0.98f && (meets(mx, my, bx, by) ?: 1f) > 0.97f
                if (clear) {
                    val at = listOf(ax, ay, mx, my, bx, by); val far = max(m.far[ring], o.far[other])
                    if (r.nextFloat() < 0.8f) { lay(at); strands += Strand(at.toFloatArray(), floatArrayOf(far, far + STEP, far + 2 * STEP), 0.5f) }
                    val piece = ArrayList<Float>()
                    for (i in last..ring) { piece += m.at[2 * i]; piece += m.at[2 * i + 1] }
                    piece += mx; piece += my
                    for (i in other downTo lastO) { piece += o.at[2 * i]; piece += o.at[2 * i + 1] }
                    facets += Facet(piece.toFloatArray(), far + STEP, r.nextFloat())
                    last = ring; lastO = other
                }
                ring += 2 + r.nextInt(3) + ring / 3
            }
        }
        // Thin branches leave the main lines at a sharp angle.
        for (m in main) {
            var i = 2 + r.nextInt(3)
            while (i < m.far.size - 2) {
                val dir = atan2(m.at[2 * i + 1] - m.at[2 * i - 1], m.at[2 * i] - m.at[2 * i - 2]) + (if (r.nextBoolean()) 1f else -1f) * (0.5f + 0.5f * r.nextFloat())
                strands += walk(m.at[2 * i], m.at[2 * i + 1], dir, m.far[i], reach * (0.12f + 0.3f * r.nextFloat()), 0.45f, r)
                i += 2 + r.nextInt(4)
            }
        }
        return Crack(x, y, strands.maxOf { it.far.last() }, strands, facets)
    }

    private companion object { const val STEP = 0.045f }
}

/** The three blows: a small one, a bigger one, and the one in front that breaks everything. */
private val CRACKS by lazy {
    val m = CrackMaker()
    listOf(m.crack(-0.40f, -0.42f, 6, 0.62f, 11), m.crack(0.40f, -0.36f, 8, 0.95f, 23), m.crack(-0.04f, 0.16f, 10, 1.5f, 37))
}

/** The [i]-th crack of the dome. [t0s]: when each blow came. A crack jumps out at its own blow, and runs further at each later one. */
private fun DrawScope.drawCrack(i: Int, t0s: List<Long>, now: Long, a: Float, iw: Float, k: Float, p: (Float, Float) -> Offset) {
    val crack = CRACKS.getOrNull(i) ?: return
    val u = iw * k; val mid = p(DOME_X, DOME_Y)
    fun on(x: Float, y: Float) = Offset(mid.x + x * DOME_RX * u, mid.y + y * (if (y < 0f) DOME_UP else DOME_DOWN) * u)
    val share = GROWTH[i]; var grown = 0f
    share.forEachIndexed { j, part -> t0s.getOrNull(i + j)?.let { t -> grown += part * ease(((now - t) / 320f).coerceIn(0f, 1f), Move.OUT) } }
    val age = now - t0s[i]; val reach = crack.reach * grown
    if (reach <= 0f) return
    for (f in crack.facets) {
        val v = ((reach - f.far) / 0.08f).coerceIn(0f, 1f)
        if (v <= 0f || f.light < 0.25f) continue
        val piece = Path()
        for (j in 0 until f.at.size / 2) on(f.at[2 * j], f.at[2 * j + 1]).let { if (j == 0) piece.moveTo(it.x, it.y) else piece.lineTo(it.x, it.y) }
        piece.close()
        drawPath(piece, Color(0xFFFFDC9A), alpha = 0.26f * f.light * f.light * v * a, blendMode = BlendMode.Screen)
    }
    /** All the lines as one shape, thick at the blow and thin as a hair at their ends, so no crossing shines twice. */
    fun lines(w: Float) = Path().apply {
        for (s in crack.strands) {
            if (s.far[0] >= reach) continue
            val pts = ArrayList<Offset>(); val ds = ArrayList<Float>()
            for (j in s.far.indices) {
                val here = on(s.at[2 * j], s.at[2 * j + 1])
                if (s.far[j] <= reach) { pts += here; ds += s.far[j]; continue }
                val f = (reach - s.far[j - 1]) / (s.far[j] - s.far[j - 1]); val b = pts.last()
                pts += Offset(b.x + (here.x - b.x) * f, b.y + (here.y - b.y) * f); ds += reach
                break
            }
            if (pts.size < 2) continue
            val end = ds.last(); val start = ds.first()
            val side = List(pts.size) { j ->
                val d = pts[min(j + 1, pts.size - 1)] - pts[max(j - 1, 0)]; val n = d.getDistance().coerceAtLeast(0.001f)
                val left = ((end - ds[j]) / (end - start).coerceAtLeast(0.001f)).coerceIn(0f, 1f)
                val half = w * s.wide * (0.16f + 0.84f * left.pow(0.8f)) * (1f - 0.45f * (ds[j] / crack.reach)) / 2f
                Offset(-d.y / n * half, d.x / n * half)
            }
            pts.forEachIndexed { j, q -> val e = q + side[j]; if (j == 0) moveTo(e.x, e.y) else lineTo(e.x, e.y) }
            for (j in pts.indices.reversed()) { val e = pts[j] - side[j]; lineTo(e.x, e.y) }
            close()
        }
    }
    // A fresh crack is white hot, then it settles into the gold of the dome.
    val fresh = (1f - (now - t0s.last()) / 700f).coerceIn(0f, 1f)
    val core = lines(0.0009f * u)
    translate(0.0005f * u, 0.0006f * u) { drawPath(core, Color(0xFF4A1C08), alpha = 0.55f * a) }  // the thickness of the glass
    drawPath(lines(0.0050f * u), HIZAN, alpha = (0.10f + 0.12f * fresh) * a, blendMode = BlendMode.Screen)
    drawPath(lines(0.0023f * u), HIZAN, alpha = (0.26f + 0.2f * fresh) * a, blendMode = BlendMode.Screen)
    drawPath(core, Color(0xFFFFE6A6), alpha = 0.95f * a)
    val blow = on(crack.x, crack.y)
    glow(blow, 0.03f * u, Color(0xFFFFE9A8), a * (0.12f + 0.75f * (1f - age / 600f).coerceIn(0f, 1f)))
}

/** How much of each crack opens at its own blow, then at the ones after it. */
private val GROWTH = listOf(floatArrayOf(0.5f, 0.25f, 0.25f), floatArrayOf(0.7f, 0.3f), floatArrayOf(1f))

// ------------------------------------------------------------------------------------------------ The torn roof

/** Raphael's fight: "his tail whips the roof out and tears it to shreds": the hole, the red light falling in, and (while [age] is
 *  short) the roof coming down. */
/** Beams, planks and tiles fly past for a couple of seconds. */
private fun DrawScope.drawDebris(age: Long, a: Float) {
    // Beams, planks and tiles come down for a couple of seconds.
    if (age < 3600) for (i in 0 until 46) {
        val r = Random(i * 53 + 11)
        val t = (age - r.nextInt(1300)) / 1000f
        if (t < 0f) continue
        val far = r.nextFloat(); val h = size.height
        val y = -0.1f * h + (0.12f + 0.5f * r.nextFloat()) * h * t + 1.05f * h * t * t * (0.6f + 0.5f * far)
        if (y > 1.2f * h) continue
        val x = (0.02f + 0.96f * r.nextFloat()) * size.width + (r.nextFloat() - 0.35f) * 0.25f * h * t
        val long = (0.03f + 0.13f * far * r.nextFloat()) * h * (0.6f + far); val thick = long * (0.14f + 0.3f * r.nextFloat())
        withTransform({ rotate((r.nextFloat() - 0.5f) * 620f * t + r.nextFloat() * 180f, Offset(x, y)) }) {
            drawRect(Color(0xFF190A0C), Offset(x - long / 2, y - thick / 2), Size(long, thick), alpha = a)
            drawRect(Color(0xFFB02A28), Offset(x - long / 2, y - thick / 2), Size(long, thick * 0.16f), alpha = 0.8f * a)
        }
    }
}

// ------------------------------------------------------------------------------------------------ The spell

/** The painted rings of fight_09, bottom to top: centre x, centre y, half width, half height, in pixels of the painting (1671 x 941). */
private val RINGS = listOf(floatArrayOf(1025f, 598f, 103f, 28f), floatArrayOf(1026f, 548f, 145f, 32f), floatArrayOf(1017f, 508f, 251f, 48f), floatArrayOf(1012f, 458f, 405f, 76f),
    floatArrayOf(1025f, 400f, 176f, 27f), floatArrayOf(1028f, 348f, 229f, 39f), floatArrayOf(1022f, 291f, 319f, 54f), floatArrayOf(1029f, 189f, 264f, 49f),
    floatArrayOf(1035f, 111f, 170f, 34f), floatArrayOf(1037f, 43f, 148f, 32f))

private fun ellipse(r: FloatArray, m: Float, pad: Float) = Path().apply { addOval(Rect(r[0] - r[2] * m - pad, r[1] - r[3] * m - pad, r[0] + r[2] * m + pad, r[1] + r[3] * m + pad)) }

/** The part of the painting that belongs to each ring: a band as wide as the ring and its glow. */
private val RING_AREAS: List<Path> by lazy { RINGS.map { Path.combine(PathOperation.Difference, ellipse(it, 1.03f, 9f), ellipse(it, 0.93f, -6f)) } }

/** The first n rings together (n = 1 to 10), for the ones that have settled: one cut instead of ten. */
private val RING_SETS: List<Path> by lazy { RING_AREAS.runningReduce { a, b -> Path.combine(PathOperation.Union, a, b) } }

/**
 * The spell builds ring by ring. The dark plate (Raphael's painting without its circles) covers the painting; each ring uncovers
 * its own part with a flare, a column of light climbs between them, and the last one uncovers everything.
 */
private fun DrawScope.drawTower(lit: ImageBitmap, dark: ImageBitmap?, cam: Cam, now: Long, rings: List<Long>, blaze: Float, a: Float) {
    if (dark == null || blaze >= 1f) return
    inPainting(lit, cam) {
        whole(dark, a * (1f - blaze))
        val n = rings.size.coerceAtMost(RINGS.size)
        var columnTop = 628f
        if (n > 0) {
            // The column: from the dragon up to the newest ring.
            val up = ((now - rings[n - 1]) / 350f).coerceIn(0f, 1f)
            val below = if (n > 1) RINGS[n - 2][1] else 625f
            val top = below + (RINGS[n - 1][1] - below) * up
            clipRect(1031f - 4f, top, 1031f + 4f, 628f) { whole(lit, a) }
            columnTop = top
        }
        val settled = (0 until n).takeWhile { now - rings[it] > 900 }.size
        if (settled > 0) clipPath(RING_SETS[settled - 1]) { whole(lit, a) }
        for (i in 0 until n) {
            val age = (now - rings[i]).toFloat(); val r = RINGS[i]
            val on = (age / 220f).coerceIn(0f, 1f); val flare = (1f - age / 900f).coerceIn(0f, 1f).pow(2) * on
            if (i >= settled) clipPath(RING_AREAS[i]) {
                whole(lit, a * on)
                if (flare > 0.01f) whole(lit, a * flare, blend = BlendMode.Plus)  // it burns brighter as it catches
            }
            withTransform({ scale(1f, r[3] / r[2], Offset(r[0], r[1])) }) {
                val c = Offset(r[0], r[1])
                glow(c, r[2] * 1.5f, Color(0xFFFF2A3A), a * (0.12f * on + 0.5f * flare))
            }
            // A thin wave leaves the ring and fades.
            val wave = 1f + 0.22f * ease((age / 700f).coerceIn(0f, 1f), Move.OUT)
            if (flare > 0.01f) drawOval(Color(0xFFFF4A48), Offset(r[0] - r[2] * wave, r[1] - r[3] * wave), Size(r[2] * 2 * wave, r[3] * 2 * wave), alpha = 0.55f * a * flare, style = Stroke(3f), blendMode = BlendMode.Screen)
        }
        // The column's glow goes over the rings: drawn under them, they would cut it into blocks.
        if (n > 0) drawRect(Brush.horizontalGradient(0f to Color(0x00FF2030), 0.5f to Color(0xFFFF6058).copy(alpha = 0.5f * a), 1f to Color(0x00FF2030), startX = 1031f - 26f, endX = 1031f + 26f),
            Offset(1031f - 26f, columnTop), Size(52f, 628f - columnTop), blendMode = BlendMode.Screen)
    }
}
