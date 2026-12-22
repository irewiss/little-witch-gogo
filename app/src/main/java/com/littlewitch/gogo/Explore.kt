package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * PROTOTYPE (2026-12-22): a bare-bones 2.5D exploration scene, kept apart from the live game.
 * It has its own launcher icon ("Gogo Explore") and never reads or writes the game's save.
 *
 * How it fakes depth with one painting (the way hand-painted 2.5D games do it):
 *  - a walkable floor polygon drawn over the painting, with obstacles (the statue's base, a lantern post);
 *  - Gogo is drawn smaller the higher she stands on the screen (further away), and walks slower on screen;
 *  - occluders: parts of the painting (the statue, a lantern) are drawn again OVER Gogo when she is behind them;
 *  - a camera that follows her across a painting wider and taller than the screen;
 *  - light: a cool grade on the whole scene, warm lantern glows that flicker, drifting ash, a vignette.
 * Every coordinate below is in "map units": the painting scaled to 900 wide (450 tall), so a new place only needs
 * its numbers re-measured on a 900-wide copy of its painting.
 */
class ExploreActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        Sfx.init(this)
        // "demo": Gogo plays the scene by herself (used to film the GIF on the build machine).
        val demo = intent.getBooleanExtra("demo", false)
        setContent { ExploreScreen(demo) }
    }
}

/** One spot Gogo can use: where she stands to use it, where its glow sits, and what she says. */
private class Spot(val id: String, val stand: Offset, val glow: Offset, val action: String) {
    var lit = false
}

/** A part of the painting drawn over Gogo while her feet are above [baseY] (she is behind it). */
private class Occluder(val baseY: Float, val pts: List<Offset>)

/** An oval that Gogo cannot walk into (the foot of a statue, a lantern post). */
private class Block(val c: Offset, val rx: Float, val ry: Float) {
    fun has(p: Offset): Boolean { val dx = (p.x - c.x) / rx; val dy = (p.y - c.y) / ry; return dx * dx + dy * dy < 1f }
}

private object Kamon {
    const val IMAGE = "places/kamouhnarimon_view_ash.webp"
    /** The ground she can walk on: the square, the street to the gate, the stairs up to the Observatory. */
    val floor = listOf(
        Offset(0f, 450f), Offset(0f, 398f), Offset(100f, 392f), Offset(170f, 386f), Offset(215f, 372f), Offset(232f, 356f),
        Offset(300f, 352f), Offset(390f, 350f), Offset(404f, 326f), Offset(410f, 318f), Offset(445f, 318f), Offset(452f, 340f),
        Offset(470f, 360f), Offset(600f, 362f), Offset(640f, 374f), Offset(655f, 390f), Offset(690f, 345f), Offset(725f, 290f),
        Offset(748f, 240f), Offset(762f, 205f), Offset(780f, 194f), Offset(792f, 200f), Offset(800f, 260f), Offset(812f, 330f),
        Offset(828f, 395f), Offset(845f, 420f), Offset(900f, 428f), Offset(900f, 450f),
    )
    val blocks = listOf(Block(Offset(282f, 398f), 104f, 20f), Block(Offset(868f, 428f), 22f, 7f))
    val occluders = listOf(
        // The statue and its round base.
        Occluder(398f, listOf(
            Offset(178f, 408f), Offset(190f, 392f), Offset(228f, 384f), Offset(230f, 345f), Offset(222f, 335f), Offset(222f, 300f),
            Offset(232f, 275f), Offset(250f, 245f), Offset(222f, 222f), Offset(216f, 213f), Offset(226f, 211f), Offset(258f, 228f),
            Offset(268f, 212f), Offset(282f, 210f), Offset(290f, 225f), Offset(318f, 215f), Offset(337f, 216f), Offset(338f, 222f),
            Offset(300f, 240f), Offset(302f, 265f), Offset(308f, 300f), Offset(320f, 322f), Offset(326f, 345f), Offset(326f, 384f),
            Offset(370f, 390f), Offset(386f, 402f), Offset(370f, 414f), Offset(280f, 418f), Offset(190f, 416f),
        )),
        // The big lantern on the right, in front of the stairs.
        Occluder(428f, listOf(
            Offset(832f, 292f), Offset(895f, 292f), Offset(895f, 318f), Offset(880f, 330f), Offset(878f, 420f), Offset(888f, 434f),
            Offset(848f, 434f), Offset(856f, 420f), Offset(854f, 330f), Offset(838f, 318f),
        )),
    )
    fun spots() = listOf(
        Spot("lanternA", Offset(462f, 362f), Offset(470f, 316f), "Light"),
        Spot("lanternB", Offset(612f, 374f), Offset(624f, 303f), "Light"),
        Spot("lanternC", Offset(838f, 437f), Offset(866f, 312f), "Light"),
        Spot("statue", Offset(282f, 432f), Offset(293f, 365f), "Look"),
    )
    /** Gogo's height in map units where she stands: about 57 at the bottom edge, 30 at the gate. */
    fun height(y: Float) = (30f + (y - 320f) * (27f / 130f)).coerceIn(21f, 62f)
}

private fun inside(poly: List<Offset>, p: Offset): Boolean {
    var c = false
    var j = poly.size - 1
    for (i in poly.indices) {
        val a = poly[i]; val b = poly[j]
        if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) c = !c
        j = i
    }
    return c
}

private fun walkable(p: Offset) = inside(Kamon.floor, p) && Kamon.blocks.none { it.has(p) }

private fun loadFrames(ctx: Context, folder: String, n: Int): List<ImageBitmap> = (1..n).map {
    ctx.assets.open("gogo/$folder/%02d.webp".format(it)).use { s -> BitmapFactory.decodeStream(s).asImageBitmap() }
}

/** One step of the self-playing demo: walk to a point, then maybe use a spot or say a line. */
private class DemoStep(val to: Offset, val use: String? = null, val wait: Float = 0f)

@Composable
fun ExploreScreen(demo: Boolean) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val bg = remember { ctx.assets.open(Kamon.IMAGE).use { BitmapFactory.decodeStream(it).asImageBitmap() } }
    val walkR = remember { loadFrames(ctx, "walk_right", 8) }
    val walkL = remember { loadFrames(ctx, "walk_left", 8) }
    val idle = remember { loadFrames(ctx, "idle", 8) }
    val cheer = remember { loadFrames(ctx, "cheer", 7) }
    val spots = remember { Kamon.spots() }
    val unit = bg.width / 900f

    // Gogo, in map units (her feet).
    var pos by remember { mutableStateOf(Offset(150f, 430f)) }
    var target by remember { mutableStateOf<Offset?>(null) }
    var useOnArrival by remember { mutableStateOf<Spot?>(null) }
    var faceRight by remember { mutableStateOf(true) }
    var walkT by remember { mutableStateOf(0f) }
    var moving by remember { mutableStateOf(false) }
    var cheerT by remember { mutableStateOf(-1f) }
    var line by remember { mutableStateOf<String?>("Three old lanterns stand around the square. Let's light all three.") }
    var solvedT by remember { mutableStateOf(-1f) }
    var time by remember { mutableStateOf(0f) }
    var frame by remember { mutableIntStateOf(0) }
    // Joystick: where the thumb went down and where it is now (screen px).
    var stickFrom by remember { mutableStateOf<Offset?>(null) }
    var stickAt by remember { mutableStateOf(Offset.Zero) }
    var screen by remember { mutableStateOf(IntSize(1, 1)) }
    var cam by remember { mutableStateOf(Offset(150f, 380f)) }
    val ash = remember { List(70) { floatArrayOf((it * 97 % 900).toFloat(), (it * 53 % 450).toFloat(), 0.4f + (it % 7) / 7f, (it % 5).toFloat()) } }

    // Screen scale: the view shows 48 % of the painting's height (a closer camera than the map's full view).
    fun scale() = screen.height / (450f * 0.48f)
    fun toMap(s: Offset): Offset { val k = scale(); return Offset((s.x - screen.width / 2f) / k + cam.x, (s.y - screen.height / 2f) / k + cam.y) }
    fun near(s: Spot) = hypot(pos.x - s.stand.x, (pos.y - s.stand.y) * 2f) < 26f
    val allLit = { spots.filter { it.id.startsWith("lantern") }.all { it.lit } }
    fun use(s: Spot) {
        when {
            s.id.startsWith("lantern") && !s.lit -> {
                s.lit = true
                Sfx.play(R.raw.sfx_found, 0.6f)
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                if (allLit()) { solvedT = 0f; cheerT = 0f; Sfx.play(R.raw.sfx_wake, 0.7f); line = "All three are lit! Look, the wheel on the statue is glowing." }
            }
            s.id.startsWith("lantern") -> line = "This one is already lit."
            s.id == "statue" -> line = if (allLit()) "The wheel is warm, and the circle under it is awake." else "The wheel on the statue is cold. Maybe the lanterns have something to do with it."
        }
        frame++
    }

    // The self-playing demo for the GIF: behind the statue (it covers her), the three lanterns, then the statue.
    val script = remember {
        listOf(
            DemoStep(Offset(150f, 430f), wait = 2.2f),
            DemoStep(Offset(140f, 392f)), DemoStep(Offset(240f, 366f)), DemoStep(Offset(330f, 362f)), DemoStep(Offset(420f, 362f)),
            DemoStep(spots[0].stand, use = "lanternA", wait = 0.6f),
            DemoStep(spots[1].stand, use = "lanternB", wait = 0.6f),
            DemoStep(Offset(650f, 405f)), DemoStep(Offset(720f, 345f)), DemoStep(Offset(760f, 255f), wait = 0.4f),
            DemoStep(Offset(720f, 345f)), DemoStep(Offset(700f, 410f)),
            DemoStep(spots[2].stand, use = "lanternC", wait = 3.2f),
            DemoStep(Offset(560f, 440f)), DemoStep(spots[3].stand, use = "statue", wait = 4f),
        )
    }
    var demoI by remember { mutableIntStateOf(0) }
    var demoWait by remember { mutableStateOf(-1f) }

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                // The filmed demo steps a fixed 1/15 s per drawn frame, so a slow build machine still gives an even GIF.
                val dt = if (demo) 1f / 15f else if (last == 0L) 0f else min(0.05f, (now - last) / 1e9f)
                last = now
                time += dt
                if (solvedT >= 0f) solvedT += dt
                if (cheerT >= 0f) { cheerT += dt; if (cheerT > 1.4f) cheerT = -1f }

                if (demo) {
                    if (line != null && demoWait < 0f) demoWait = 2.2f
                    if (demoWait >= 0f) { demoWait -= dt; if (demoWait < 0f) line = null }
                    if (line == null && target == null && demoWait < 0f && demoI < script.size) {
                        val st = script[demoI]
                        if (hypot(pos.x - st.to.x, pos.y - st.to.y) > 3f) target = st.to
                        else {
                            st.use?.let { u -> spots.first { it.id == u }.let { use(it) } }
                            demoWait = st.wait.takeIf { it > 0f } ?: -1f
                            if (demoWait < 0f && line != null) demoWait = 2.2f
                            demoI++
                        }
                    }
                }

                // Direction: the joystick first, else walking to a tapped point.
                var dir = Offset.Zero
                val sf = stickFrom
                if (line == null && sf != null) {
                    val d = stickAt - sf
                    val len = d.getDistance()
                    if (len > 12f) dir = d / len * min(1f, len / (60f * view.resources.displayMetrics.density))
                } else if (line == null) target?.let { t ->
                    val d = t - pos
                    val len = d.getDistance()
                    // Arrived once the next step would pass the point (steps are long in the filmed demo).
                    if (len < max(1.5f, 62f * Kamon.height(pos.y) / 57f * dt * 1.2f)) {
                        if (walkable(t)) pos = t
                        target = null
                        useOnArrival?.let { if (near(it)) use(it) }
                        useOnArrival = null
                    } else dir = d / len
                }
                // Speed in map units per second, scaled with her size: further away, slower on screen.
                val speed = 62f * Kamon.height(pos.y) / 57f
                moving = dir != Offset.Zero && cheerT < 0f
                if (moving) {
                    // Depth moves look slower than side moves (the floor is foreshortened): vertical speed x 0.6.
                    val step = Offset(dir.x * speed * dt, dir.y * speed * dt * 0.6f)
                    val next = listOf(pos + step, Offset(pos.x + step.x, pos.y), Offset(pos.x, pos.y + step.y)).firstOrNull { walkable(it) }
                    if (next != null) pos = next else target = null
                    if (abs(dir.x) > 0.25f) faceRight = dir.x > 0
                    walkT += dt * (0.6f + 0.4f * dir.getDistance())
                }
                // Camera: follows her softly, kept inside the painting.
                val k = scale()
                val halfW = screen.width / 2f / k; val halfH = screen.height / 2f / k
                val want = Offset(pos.x.coerceIn(halfW, 900f - halfW), (pos.y - 40f).coerceIn(halfH, 450f - halfH))
                cam = cam + (want - cam) * min(1f, dt * 3f)
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                if (line != null) { line = null; Sfx.play(R.raw.sfx_page1, 0.4f); return@awaitEachGesture }
                stickFrom = null
                stickAt = down.position
                var dragged = false
                while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) break
                    stickAt = ch.position
                    if (!dragged && (ch.position - down.position).getDistance() > 14f * density) { dragged = true; stickFrom = down.position; target = null }
                }
                stickFrom = null
                if (!dragged) {
                    // A tap: walk there. A tap on (or near) a lantern or the statue walks to it and uses it.
                    val m = toMap(down.position)
                    val hit = spots.minByOrNull { hypot(it.glow.x - m.x, it.glow.y - m.y) }?.takeIf { hypot(it.glow.x - m.x, it.glow.y - m.y) < 40f }
                    if (hit != null) {
                        if (near(hit)) use(hit) else { target = hit.stand; useOnArrival = hit }
                    } else {
                        target = m; useOnArrival = null
                    }
                }
            }
        }) {
            screen = IntSize(size.width.toInt(), size.height.toInt())
            val k = scale()
            val next = spots.firstOrNull { it.id.startsWith("lantern") && !it.lit } ?: spots.last()
            withTransform({
                translate(size.width / 2f - cam.x * k, size.height / 2f - cam.y * k)
                scale(k, k, Offset.Zero)
            }) {
                // 1. The painting.
                drawImage(bg, dstSize = IntSize(900, 450), filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium)
                // 2. A cool, dim grade: the square at dusk under the ash.
                drawRect(Color(0xFF3A4A6A).copy(alpha = 0.35f), size = Size(900f, 450f), blendMode = BlendMode.Multiply)
                // 3. The awake circle in front of the statue, drawn on the ground (squashed: the floor is seen at an angle).
                if (solvedT >= 0f) drawGroundCircle(Offset(282f, 408f), 130f, solvedT, time)
                // 4. Soft guide: a pulsing ring on the floor under what to do next (Raphael's GUIDE RULE).
                if (solvedT < 0f || next.id == "statue") drawGuide(next.stand, time)
                // 5. Gogo, her shadow, then whatever stands in front of her.
                val h = Kamon.height(pos.y)
                drawOval(Color.Black.copy(alpha = 0.32f), topLeft = Offset(pos.x - h * 0.32f, pos.y - h * 0.07f), size = Size(h * 0.64f, h * 0.14f))
                val img = when {
                    cheerT >= 0f -> cheer[min(6, (cheerT / 0.2f).toInt())]
                    moving -> (if (faceRight) walkR else walkL)[((walkT / 0.11f).toInt()) % 8]
                    else -> idle[((time / 0.5f).toInt()) % 8]
                }
                val px = h / 445f            // map units per sprite pixel (her body is ~445 px tall in a 512 frame)
                val dstW = 512f * px
                withTransform({ translate(pos.x - dstW / 2f, pos.y - 484f * px); scale(px, px, Offset.Zero) }) {
                    drawImage(img, dstSize = IntSize(img.width, img.height), filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium)
                }
                for (o in Kamon.occluders) if (pos.y < o.baseY) {
                    val path = Path().apply { moveTo(o.pts[0].x, o.pts[0].y); o.pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
                    clipPath(path) {
                        drawImage(bg, dstSize = IntSize(900, 450), filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium)
                        drawRect(Color(0xFF3A4A6A).copy(alpha = 0.35f), size = Size(900f, 450f), blendMode = BlendMode.Multiply)
                    }
                }
                // 6. Light: lantern glows (warm, flickering), and the statue's wheel once the puzzle is solved.
                for (s in spots) if (s.lit) drawLight(s.glow, 70f, Color(0xFFFFB45A), 0.55f + 0.08f * sin(time * 9f + s.glow.x) + 0.05f * sin(time * 23f))
                    else if (s.id.startsWith("lantern")) drawLight(s.glow, 10f, Color(0xFFFFD9A0), 0.12f)
                if (solvedT >= 0f) drawLight(spots[3].glow, 34f + 6f * sin(time * 3f), Color(0xFF63F2E2), min(1f, solvedT) * 0.8f)
                // 7. Drifting ash.
                for (a in ash) {
                    val x = (a[0] + time * (6f + a[3] * 2f) + 14f * sin(time * 0.7f + a[1])) % 900f
                    val y = (a[1] + time * (10f * a[2])) % 450f
                    drawCircle(Color(0xFFE8E2DA).copy(alpha = 0.35f * a[2]), radius = 0.5f + a[2] * 0.7f, center = Offset(x, y))
                }
            }
            // 8. Vignette.
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)), center = center, radius = size.maxDimension * 0.62f))
            // 9. The joystick, where the thumb went down.
            stickFrom?.let { f ->
                val r = 60f * density
                drawCircle(Color.White.copy(alpha = 0.14f), r, f)
                drawCircle(Color.White.copy(alpha = 0.35f), r, f, style = Stroke(2f * density))
                val d = stickAt - f
                val knob = if (d.getDistance() > r) f + d / d.getDistance() * r else stickAt
                drawCircle(Color(0xFFF3D48A).copy(alpha = 0.8f), 22f * density, knob)
            }
        }

        // The action button, when she stands next to something she can use (as in most exploration games).
        @Suppress("UNUSED_VARIABLE") val litTick = frame  // re-read after a lantern is lit
        val here = if (line != null) null else spots.firstOrNull { near(it) && (it.id == "statue" || !it.lit) }
        if (here != null && !demo) {
            KitButton(here.action, Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 26.dp).width(150.dp), glow = true) { use(here) }
        }
        Text("PROTOTYPE · drag to walk · tap to go there", Modifier.align(Alignment.TopStart).padding(16.dp),
            color = Kit.Cream.copy(alpha = 0.55f), fontSize = 12.sp)

        line?.let { l ->
            Column(Modifier.align(Alignment.BottomCenter).padding(start = 18.dp, end = 18.dp, bottom = 10.dp).widthIn(max = 640.dp).fillMaxWidth()) {
                KitNamePlate("Gogo", Modifier.padding(start = 6.dp).offset(y = 10.dp))
                Column(Modifier.fillMaxWidth().heightIn(min = 110.dp).kitDialogBox(fill = 0.8f).padding(start = 40.dp, end = 40.dp, top = 24.dp, bottom = 18.dp)) {
                    Text(l, color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Normal, fontSize = 22.sp, lineHeight = 27.sp)
                }
            }
        }
    }
}

/** A warm (or turquoise) light: a soft round glow added on top of the painting. */
private fun DrawScope.drawLight(c: Offset, r: Float, color: Color, a: Float) {
    drawCircle(Brush.radialGradient(listOf(color.copy(alpha = a.coerceIn(0f, 1f)), color.copy(alpha = a * 0.35f), Color.Transparent), center = c, radius = r), r, c, blendMode = BlendMode.Plus)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = (a * 0.9f).coerceIn(0f, 1f)), Color.Transparent), center = c, radius = r * 0.12f), r * 0.12f, c)
}

/** The pulsing ring on the floor that shows where to go next. */
private fun DrawScope.drawGuide(at: Offset, t: Float) {
    val p = (t % 1.4f) / 1.4f
    val w = 14f + 16f * p
    drawOval(Color(0xFF63F2E2).copy(alpha = 0.7f * (1f - p)), topLeft = Offset(at.x - w, at.y - w * 0.28f), size = Size(w * 2f, w * 0.56f), style = Stroke(1.4f))
    val bob = 3f * sin(t * 4f)
    drawCircle(Color(0xFF63F2E2).copy(alpha = 0.85f), 1.8f, Offset(at.x, at.y - 34f + bob))
    drawCircle(Brush.radialGradient(listOf(Color(0xFF63F2E2).copy(alpha = 0.5f), Color.Transparent), center = Offset(at.x, at.y - 34f + bob), radius = 7f), 7f, Offset(at.x, at.y - 34f + bob))
}

/** The circle that wakes up on the ground: rings and glyph dots, squashed to lie on the floor, opening as it wakes. */
private fun DrawScope.drawGroundCircle(c: Offset, r: Float, since: Float, t: Float) {
    val open = min(1f, since / 1.2f)
    val col = Color(0xFF63F2E2)
    val rr = r * (0.6f + 0.4f * open)
    fun ring(f: Float, a: Float, w: Float) = drawOval(col.copy(alpha = a * open), topLeft = Offset(c.x - rr * f, c.y - rr * f * 0.22f), size = Size(rr * f * 2f, rr * f * 0.44f), style = Stroke(w), blendMode = BlendMode.Plus)
    ring(1f, 0.8f, 1.3f); ring(0.86f, 0.5f, 0.8f); ring(0.55f, 0.35f, 0.8f)
    for (i in 0 until 12) {
        val ang = t * 0.4f + i * (Math.PI.toFloat() * 2f / 12f)
        val p = Offset(c.x + cos(ang) * rr * 0.93f, c.y + sin(ang) * rr * 0.93f * 0.22f)
        drawCircle(col.copy(alpha = 0.9f * open), 1.3f, p, blendMode = BlendMode.Plus)
    }
    drawOval(Brush.radialGradient(listOf(col.copy(alpha = 0.25f * open), Color.Transparent), center = c, radius = rr), topLeft = Offset(c.x - rr, c.y - rr * 0.22f), size = Size(rr * 2f, rr * 0.44f), blendMode = BlendMode.Plus)
}
