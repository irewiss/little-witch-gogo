package com.littlewitch.gogo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** What covers a place until it is cleaned (Raphael, 2026-12-24): ash near Kamon; far away vines, sand and salt, snow. */
enum class Cover(val word: String) { ASH("ash"), VINES("vines"), BLOSSOM("vines"), SAND("sand"), SNOW("snow") }

/**
 * Cleaning a place by hand, before its circle can wake (canon: clean the ash to find the connection point, pull out the
 * red crystal that blocks it, then the circle can be woken and the ley line flows again).
 *
 * The finger wipes the cover away (the damaged painting where there is one, else a cover drawn here: vines in forests,
 * sand and salt on the coast, snow in the north). Once most of the view is clean, the red crystal on the circle comes
 * loose; a tap pulls it out, and the rest blows away. No timer, nothing to lose.
 */
object Clean {
    /** A place still to clean: not the Atelier (the tutorial's circle cleans it), not woken yet, not cleaned yet. */
    fun needed(save: Save, id: String): Boolean =
        id != Places.ATELIER.id && World.scene(id) != null && !save.circleDone(id) && !done(save, id)
    /** Its red crystal is out (the cover went before it). */
    fun done(save: Save, id: String): Boolean = save.p.getBoolean("clean_$id", false)
    fun setDone(save: Save, id: String) = save.p.edit().putBoolean("clean_$id", true).apply()
    /** The cover is off and the crystal has come loose, but it still sits there: a player who leaves now finds it that way
     *  again, and the step stays on the town's bar (Connection). */
    fun ashDone(save: Save, id: String): Boolean = save.p.getBoolean("ash_$id", false)
    fun setAshDone(save: Save, id: String) = save.p.edit().putBoolean("ash_$id", true).apply()
    /** The first cleaning gets the moving pointer and the longer words (GUIDE RULE). */
    fun firstTime(save: Save) = !save.p.getBoolean("clean_any", false)
    fun setAny(save: Save) = save.p.edit().putBoolean("clean_any", true).apply()

    /**
     * Places cleaned with Gogo's beam instead of the finger (GogoBeam.kt; Raphael's rule: her power does the cleaning, the
     * finger only aims). Kamon's places first, the Glowing Cave, the Observatory and the Tea Garden (2026-12-25); the
     * towns keep the finger wipe until he has played these.
     */
    fun beam(place: Place): Boolean = place.id != Places.ATELIER.id && World.HOME.scenes.any { it.place.id == place.id }

    /** How much of the view must be clean before the crystal comes loose. */
    const val LOOSE_AT = 0.66f

    /** The cover's word in the player's text: indoor places near Kamon hold dust, not ash (Tutorial.damage says the same). */
    fun word(place: Place, cover: Cover = coverOf(place)): String =
        if (cover == Cover.ASH && Places.INDOOR.any { it.id == place.id }) "dust" else cover.word

    fun coverOf(place: Place): Cover {
        val town = World.locations.firstOrNull { l -> l.scenes.any { it.place.id == place.id } }?.id
        return when (town?.let { SkyPlan.town(it)?.region }) {
            SkyPlan.Region.FOREST -> Cover.VINES
            SkyPlan.Region.BLOSSOM -> Cover.BLOSSOM
            SkyPlan.Region.COAST -> Cover.SAND
            SkyPlan.Region.SNOW -> Cover.SNOW
            else -> Cover.ASH
        }
    }

    /** Where the red crystal sits: on the circle, beside Gogo's spot (she stands in its middle). */
    fun crystalAt(place: Place): Pt = Pt(place.circle.x + place.circleRx * 0.55f, place.circle.y - place.circleRy * 0.1f)

    /** The wiped strokes of one place, in painting pixels, and a coarse grid of what is clean. */
    /**
     * [solid]: share of a wipe's radius cut out fully (it fades out to the edge). [counts]: a grid cell counts as clean when its
     * middle is this share of the radius from a wipe. Gogo's beam uses a firmer edge and a stricter count, so what counts as
     * clean also looks clean (BeamTune.WIPE_SOLID, WIPE_COUNTS); the finger wipe of the towns keeps 0.55 and 0.95.
     */
    class Wipe(val place: Place, val solid: Float = 0.55f, val counts: Float = 0.95f) {
        val cols = 60; val rows = 20
        val clean = BooleanArray(cols * rows)
        /** Nothing wiped yet (the first cleaning's moving pointer shows until the first wipe). */
        var empty = true
            private set
        /**
         * What has been wiped, as one picture over the whole painting at MASK of its size: each wipe adds a soft round
         * stamp, and the scene cuts the cover with it in one draw (research 2026-12-25: the old list of wipes was drawn
         * again every frame and stopped growing at 2,400, so later wipes counted but did not show).
         */
        private var mask: android.graphics.Bitmap? = null
        private var maskCanvas: android.graphics.Canvas? = null
        private var maskImg: androidx.compose.ui.graphics.ImageBitmap? = null
        private val maskPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        /** Bumped on every change, so the scene redraws. */
        val ver = mutableIntStateOf(0)
        var loose = false
        private var lx = Float.NaN; private var ly = Float.NaN

        fun lift() { lx = Float.NaN; ly = Float.NaN }

        /** A wipe at painting point (x, y) with radius r: fills the gap since the last one. Returns how many grid cells it cleaned. */
        fun at(x: Float, y: Float, r: Float): Int {
            var fresh = 0
            val steps = if (lx.isNaN()) 1 else (hypot(x - lx, y - ly) / (r * 0.4f)).toInt().coerceIn(1, 40)
            for (k in 1..steps) {
                val px = if (lx.isNaN()) x else lx + (x - lx) * k / steps
                val py = if (ly.isNaN()) y else ly + (y - ly) * k / steps
                stamp(px, py, r)
                val cw = place.width / cols.toFloat(); val ch = place.height / rows.toFloat()
                val c0 = ((px - r) / cw).toInt().coerceAtLeast(0); val c1 = ((px + r) / cw).toInt().coerceAtMost(cols - 1)
                val r0 = ((py - r) / ch).toInt().coerceAtLeast(0); val r1 = ((py + r) / ch).toInt().coerceAtMost(rows - 1)
                for (j in r0..r1) for (i in c0..c1) {
                    if (hypot((i + 0.5f) * cw - px, (j + 0.5f) * ch - py) < r * counts && !clean[j * cols + i]) { clean[j * cols + i] = true; fresh++ }
                }
            }
            lx = x; ly = y
            ver.intValue++
            return fresh
        }

        /**
         * Clears grid cell [k] (row * cols + column) with one wipe over it, not joined to the last one (a patch's ripple,
         * GogoBeam). Returns 1 if the cell was still dirty.
         */
        fun cell(k: Int): Int {
            val cw = place.width / cols.toFloat(); val ch = place.height / rows.toFloat()
            val i = k % cols; val j = k / cols
            stamp((i + 0.5f) * cw, (j + 0.5f) * ch, max(cw, ch) * 1.1f)
            ver.intValue++
            if (clean[k]) return 0
            clean[k] = true
            return 1
        }

        private fun maskOn(): android.graphics.Canvas = maskCanvas ?: run {
            val b = android.graphics.Bitmap.createBitmap(max(1, (place.width * MASK).toInt()), max(1, (place.height * MASK).toInt()), android.graphics.Bitmap.Config.ARGB_8888)
            mask = b; maskImg = b.asImageBitmap()
            android.graphics.Canvas(b).also { maskCanvas = it }
        }

        /** One soft round stamp into the mask (painting pixels): solid to [solid] of the radius, then fading out. */
        private fun stamp(x: Float, y: Float, r: Float) {
            val c = maskOn()
            val mx = x * MASK; val my = y * MASK; val mr = max(1f, r * MASK)
            maskPaint.shader = android.graphics.RadialGradient(mx, my, mr, intArrayOf(android.graphics.Color.BLACK, android.graphics.Color.BLACK, android.graphics.Color.TRANSPARENT),
                floatArrayOf(0f, solid, 1f), android.graphics.Shader.TileMode.CLAMP)
            c.drawCircle(mx, my, mr, maskPaint)
            empty = false
        }

        /** The whole cover is off already (the player left after cleaning, with the crystal still in). */
        fun clearAll() {
            maskOn().drawColor(android.graphics.Color.BLACK)
            clean.fill(true); empty = false; loose = true
            ver.intValue++
        }

        /** The mask picture, or null before the first wipe. */
        fun maskImage(): androidx.compose.ui.graphics.ImageBitmap? = maskImg

        /** Is the grid cell under painting point (x, y) clean? (Outside the painting counts as clean.) */
        fun cleanAt(x: Float, y: Float): Boolean {
            val i = (x / (place.width / cols.toFloat())).toInt(); val j = (y / (place.height / rows.toFloat())).toInt()
            return i !in 0 until cols || j !in 0 until rows || clean[j * cols + i]
        }

        /** The clean share of what the screen shows (painting pixels x0..x1, y0..y1). */
        fun cleanIn(x0: Float, x1: Float, y0: Float, y1: Float): Float {
            val cw = place.width / cols.toFloat(); val ch = place.height / rows.toFloat()
            var n = 0; var c = 0
            for (j in 0 until rows) for (i in 0 until cols) {
                val cx = (i + 0.5f) * cw; val cy = (j + 0.5f) * ch
                if (cx < x0 || cx > x1 || cy < y0 || cy > y1) continue
                n++; if (clean[j * cols + i]) c++
            }
            return if (n == 0) 1f else c / n.toFloat()
        }
    }

    // ---------------------------------------------------------------------------------------------- the covers

    private class Vine(val path: Path, val width: Float, val leaves: List<FloatArray>, val flowers: List<FloatArray>)
    private class CoverArt(val vines: List<Vine>, val blobs: List<FloatArray>, val grains: List<FloatArray>, val crusts: List<Path>)
    private val arts = HashMap<String, CoverArt>()

    /** The cover's shapes for one place, made once (painting pixels, seeded by the place). */
    private fun art(place: Place, kind: Cover): CoverArt = arts.getOrPut(place.id + kind.name) {
        val rnd = Random(place.id.hashCode() * 31 + kind.ordinal)
        val w = place.width.toFloat(); val h = place.height.toFloat()
        val vines = ArrayList<Vine>(); val blobs = ArrayList<FloatArray>(); val grains = ArrayList<FloatArray>(); val crusts = ArrayList<Path>()
        when (kind) {
            Cover.VINES, Cover.BLOSSOM -> {
                val n = (w / h * 26).toInt()
                repeat(n) { k ->
                    // From the ground, or down from the top edge, or in from a side.
                    val from = rnd.nextFloat()
                    var x = rnd.nextFloat() * w; var y: Float; var ang: Float
                    when {
                        from < 0.62f -> { y = h * (1.0f + rnd.nextFloat() * 0.04f); ang = (-PI / 2).toFloat() + (rnd.nextFloat() - 0.5f) * 1.1f }
                        from < 0.85f -> { y = -h * 0.02f; ang = (PI / 2).toFloat() + (rnd.nextFloat() - 0.5f) * 1.0f }
                        else -> { val left = rnd.nextBoolean(); x = if (left) -w * 0.01f else w * 1.01f; y = h * (0.25f + rnd.nextFloat() * 0.65f); ang = if (left) (rnd.nextFloat() - 0.5f) * 1.2f else PI.toFloat() + (rnd.nextFloat() - 0.5f) * 1.2f }
                    }
                    val p = Path().apply { moveTo(x, y) }
                    val leaves = ArrayList<FloatArray>(); val flowers = ArrayList<FloatArray>()
                    val segs = 4 + rnd.nextInt(4)
                    val len = h * (0.07f + rnd.nextFloat() * 0.07f)
                    var side = 1f
                    for (s in 0 until segs) {
                        ang += (rnd.nextFloat() - 0.5f) * 1.3f
                        val nx = x + cos(ang) * len; val ny = y + sin(ang) * len
                        val mx = (x + nx) / 2 + cos(ang + 1.57f) * len * 0.35f * (rnd.nextFloat() - 0.5f) * 2
                        val my = (y + ny) / 2 + sin(ang + 1.57f) * len * 0.35f * (rnd.nextFloat() - 0.5f) * 2
                        p.quadraticBezierTo(mx, my, nx, ny)
                        // Leaves along the way, alternating sides.
                        repeat(2) { q ->
                            val u = (q + 0.5f) / 2f
                            val lx = x + (nx - x) * u; val ly = y + (ny - y) * u
                            val la = ang + side * (0.9f + rnd.nextFloat() * 0.5f)
                            leaves += floatArrayOf(lx, ly, la, h * (0.016f + rnd.nextFloat() * 0.014f), rnd.nextFloat())
                            side = -side
                        }
                        if (kind == Cover.BLOSSOM && rnd.nextFloat() < 0.45f) flowers += floatArrayOf(nx, ny, h * (0.010f + rnd.nextFloat() * 0.008f), rnd.nextFloat())
                        x = nx; y = ny
                    }
                    vines += Vine(p, h * (0.006f + rnd.nextFloat() * 0.008f) * (if (k % 5 == 0) 1.7f else 1f), leaves, flowers)
                }
            }
            Cover.SAND -> {
                // Dunes along the ground, salt crusts higher up, and grains everywhere.
                var x = -w * 0.05f
                while (x < w * 1.05f) {
                    val bw = h * (0.5f + rnd.nextFloat() * 0.6f)
                    blobs += floatArrayOf(x + bw / 2, h * (0.88f + rnd.nextFloat() * 0.1f), bw, h * (0.18f + rnd.nextFloat() * 0.16f), rnd.nextFloat())
                    x += bw * 0.55f
                }
                repeat((w / h * 9).toInt()) {
                    val cx = rnd.nextFloat() * w; val cy = h * (0.3f + rnd.nextFloat() * 0.62f); val r = h * (0.025f + rnd.nextFloat() * 0.045f)
                    crusts += Path().apply {
                        val m = 7 + rnd.nextInt(4)
                        for (i in 0 until m) {
                            val a = i * 2 * PI.toFloat() / m; val rr = r * (0.6f + rnd.nextFloat() * 0.5f)
                            if (i == 0) moveTo(cx + cos(a) * rr, cy + sin(a) * rr * 0.6f) else lineTo(cx + cos(a) * rr, cy + sin(a) * rr * 0.6f)
                        }
                        close()
                    }
                }
                repeat((w / h * 260).toInt()) { grains += floatArrayOf(rnd.nextFloat() * w, h * (0.2f + rnd.nextFloat() * 0.8f), h * (0.0015f + rnd.nextFloat() * 0.003f), rnd.nextFloat()) }
            }
            Cover.SNOW -> {
                var x = -w * 0.05f
                while (x < w * 1.05f) {
                    val bw = h * (0.45f + rnd.nextFloat() * 0.5f)
                    blobs += floatArrayOf(x + bw / 2, h * (0.9f + rnd.nextFloat() * 0.08f), bw, h * (0.2f + rnd.nextFloat() * 0.18f), rnd.nextFloat())
                    x += bw * 0.5f
                }
                // Snow lying on things: soft patches higher up.
                repeat((w / h * 14).toInt()) { blobs += floatArrayOf(rnd.nextFloat() * w, h * (0.25f + rnd.nextFloat() * 0.6f), h * (0.08f + rnd.nextFloat() * 0.12f), h * (0.03f + rnd.nextFloat() * 0.04f), -1f) }
                repeat((w / h * 120).toInt()) { grains += floatArrayOf(rnd.nextFloat() * w, rnd.nextFloat() * h, h * (0.002f + rnd.nextFloat() * 0.004f), rnd.nextFloat()) }
            }
            Cover.ASH -> {
                var x = -w * 0.05f
                while (x < w * 1.05f) {
                    val bw = h * (0.3f + rnd.nextFloat() * 0.4f)
                    blobs += floatArrayOf(x + bw / 2, h * (0.92f + rnd.nextFloat() * 0.07f), bw, h * (0.1f + rnd.nextFloat() * 0.1f), rnd.nextFloat())
                    x += bw * 0.6f
                }
                repeat((w / h * 200).toInt()) { grains += floatArrayOf(rnd.nextFloat() * w, rnd.nextFloat() * h, h * (0.0015f + rnd.nextFloat() * 0.003f), rnd.nextFloat()) }
            }
        }
        CoverArt(vines, blobs, grains, crusts)
    }

    /**
     * The cover drawn by code over a place with no damaged painting (in the scene's dust layer, so wipes cut it).
     * With a damaged painting only a few motes are added.
     */
    fun DrawScope.drawCover(layout: SceneLayout, kind: Cover, painted: Boolean, t: Float) {
        val place = layout.place
        val a = art(place, kind)
        val h = place.height.toFloat()
        if (painted) {
            // Motes drifting over a painted cover.
            withTransform({ translate(layout.dx, layout.dy); scale(layout.scale, layout.scale, Offset.Zero) }) {
                a.grains.forEachIndexed { i, g -> if (i % 3 == 0) drawCircle(Color(0xFFE8DFD0).copy(alpha = 0.25f), g[2] * 1.4f, Offset(g[0] + 18f * sin(t * 0.3f + i), g[1] - 10f * sin(t * 0.2f + i * 1.7f))) }
            }
            return
        }
        when (kind) {
            Cover.VINES, Cover.BLOSSOM -> drawRect(Color(0xFF14270F).copy(alpha = 0.42f))
            Cover.SAND -> drawRect(Color(0xFFCDB585).copy(alpha = 0.34f))
            Cover.SNOW -> drawRect(Color(0xFFE6EEF8).copy(alpha = 0.40f))
            Cover.ASH -> drawRect(Color(0xFF4A4540).copy(alpha = 0.5f))
        }
        withTransform({ translate(layout.dx, layout.dy); scale(layout.scale, layout.scale, Offset.Zero) }) {
            when (kind) {
                Cover.VINES, Cover.BLOSSOM -> {
                    a.vines.forEach { v ->
                        drawPath(v.path, Color(0xFF1C3A17), style = Stroke(v.width * 1.5f, cap = StrokeCap.Round))
                        drawPath(v.path, Color(0xFF3E6B2C), style = Stroke(v.width, cap = StrokeCap.Round))
                        drawPath(v.path, Color(0xFF7DA55A).copy(alpha = 0.5f), style = Stroke(v.width * 0.3f, cap = StrokeCap.Round))
                    }
                    a.vines.forEach { v ->
                        v.leaves.forEach { l ->
                            val sway = 0.08f * sin(t * 1.1f + l[0] * 0.01f)
                            rotate((l[2] + sway) * 180f / PI.toFloat(), Offset(l[0], l[1])) {
                                val s = l[3]
                                val col = if (l[4] < 0.5f) Color(0xFF2F5E25) else Color(0xFF4C8236)
                                drawOval(col, Offset(l[0], l[1] - s * 0.4f), Size(s * 2.0f, s * 0.8f))
                                drawLine(Color(0xFF1C3A17).copy(alpha = 0.6f), Offset(l[0], l[1]), Offset(l[0] + s * 1.8f, l[1]), s * 0.08f)
                            }
                        }
                        v.flowers.forEach { f ->
                            val r = f[2]
                            for (q in 0 until 5) {
                                val ang = q * 1.2566f + f[3] * 6f
                                drawCircle(Color(0xFFF6B3CF), r * 0.62f, Offset(f[0] + cos(ang) * r * 0.7f, f[1] + sin(ang) * r * 0.7f))
                            }
                            drawCircle(Color(0xFFFFE08A), r * 0.35f, Offset(f[0], f[1]))
                        }
                    }
                }
                Cover.SAND -> {
                    a.crusts.forEach { p -> drawPath(p, Color(0xFFF5F1E8).copy(alpha = 0.78f)); drawPath(p, Color(0xFFB8A98A).copy(alpha = 0.6f), style = Stroke(h * 0.002f)) }
                    a.blobs.forEach { b ->
                        val r = Rect(b[0] - b[2] / 2, b[1] - b[3] / 2, b[0] + b[2] / 2, b[1] + b[3] / 2)
                        drawOval(Brush.verticalGradient(listOf(Color(0xFFE9D3A0), Color(0xFFC9A96B), Color(0xFFB08F55)), r.top, r.bottom), r.topLeft, r.size)
                        drawArc(Color(0xFFF7E7C2).copy(alpha = 0.6f), 200f, 140f, false, Offset(r.left + r.width * 0.12f, r.top + r.height * 0.12f), Size(r.width * 0.76f, r.height * 0.6f), style = Stroke(h * 0.003f))
                    }
                    a.grains.forEach { g -> drawCircle(if (g[3] < 0.5f) Color(0xFF9E8452) else Color(0xFFF4E8CC), g[2], Offset(g[0], g[1])) }
                }
                Cover.SNOW -> {
                    a.blobs.forEach { b ->
                        val r = Rect(b[0] - b[2] / 2, b[1] - b[3] / 2, b[0] + b[2] / 2, b[1] + b[3] / 2)
                        drawOval(Color(0xFF9FB4D6).copy(alpha = 0.55f), Offset(r.left, r.top + r.height * 0.12f), r.size)
                        drawOval(Brush.verticalGradient(listOf(Color.White, Color(0xFFEAF2FC), Color(0xFFCBDAF0)), r.top, r.bottom), r.topLeft, r.size)
                    }
                    a.grains.forEachIndexed { i, g ->
                        val y = (g[1] + t * h * (0.03f + 0.03f * g[3])) % h
                        drawCircle(Color.White.copy(alpha = 0.85f), g[2], Offset(g[0] + 14f * sin(t * 0.7f + i), y))
                    }
                }
                Cover.ASH -> {
                    a.blobs.forEach { b ->
                        val r = Rect(b[0] - b[2] / 2, b[1] - b[3] / 2, b[0] + b[2] / 2, b[1] + b[3] / 2)
                        drawOval(Brush.verticalGradient(listOf(Color(0xFF8A847C), Color(0xFF5C5650)), r.top, r.bottom), r.topLeft, r.size)
                    }
                    a.grains.forEachIndexed { i, g -> drawCircle(Color(0xFFD8D2C8).copy(alpha = 0.5f), g[2], Offset(g[0] + 18f * sin(t * 0.3f + i), g[1] - 10f * sin(t * 0.2f + i * 1.7f))) }
                }
            }
        }
    }

    /** Size of the wipe mask as a share of the painting (a 4344-pixel-wide place gets a mask 724 pixels wide). */
    const val MASK = 1f / 6f

    /** The wiped strokes: soft holes cut out of the dust layer, in one draw of the wipe mask. */
    fun DrawScope.drawWipes(layout: SceneLayout, wipe: Wipe) {
        val img = wipe.maskImage() ?: return
        drawImage(img, srcOffset = androidx.compose.ui.unit.IntOffset.Zero, srcSize = androidx.compose.ui.unit.IntSize(img.width, img.height),
            dstOffset = androidx.compose.ui.unit.IntOffset(layout.dx.roundToInt(), layout.dy.roundToInt()),
            dstSize = androidx.compose.ui.unit.IntSize((layout.place.width * layout.scale).roundToInt(), (layout.place.height * layout.scale).roundToInt()),
            blendMode = BlendMode.DstOut, filterQuality = androidx.compose.ui.graphics.FilterQuality.Low)
    }

    /**
     * The red crystal stuck on the circle. [loose] once the view is clean: it pulses and asks to be tapped.
     * [pull] 0..1 while it is pulled out (it rises, shakes and bursts into soft light).
     */
    fun DrawScope.drawCrystal(layout: SceneLayout, loose: Boolean, pull: Float, t: Float, tug: Offset = Offset.Zero, ring: Boolean = true, wob: Float = 0f) {
        val place = layout.place
        val at = layout.pt(crystalAt(place))
        val s = place.height * 0.045f * layout.scale
        if (pull >= 1f) return
        val rise = if (pull > 0f) s * 3.2f * (pull * pull) else 0f
        val shake = if (pull in 0f..0.35f && pull > 0f) sin(pull * 90f) * s * 0.12f else 0f
        // [tug]: Gogo's beam pulls it toward the finger (GogoBeam.kt); [wob]: it rattles when a root snaps.
        val c = Offset(at.x + shake + tug.x + sin(t * 70f) * s * 0.12f * wob, at.y - s * 0.6f - rise + tug.y)
        val pulse = if (loose) 0.5f + 0.5f * sin(t * 5f) else 0.5f + 0.5f * sin(t * 1.6f)
        drawGem(c, s, pull, t, glow = pulse)
        if (loose && pull <= 0f && ring) {
            val rr = s * (1.9f + 0.25f * pulse)
            drawCircle(Color(0xFFFFD45A).copy(alpha = 0.8f), rr, c, style = Stroke(s * 0.12f))
        }
    }

    /**
     * A big red crystal around [c], [s] from its middle to its tip. [pull] 0..1: it breaks into soft light at the end.
     * [squeeze]: its width, as it turns around itself. [glow] 0..1: how strongly it shines.
     */
    fun DrawScope.drawGem(c: Offset, s: Float, pull: Float, t: Float, squeeze: Float = 1f, glow: Float = 0.5f) {
        if (pull >= 1f) return
        val fade = if (pull > 0.7f) 1f - (pull - 0.7f) / 0.3f else 1f
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFF4B5C).copy(alpha = (0.35f + 0.35f * glow) * fade), Color.Transparent), c, s * 3f), s * 3f, c)
        val pts = listOf(Offset(0f, -1f), Offset(0.6f, -0.35f), Offset(0.48f, 0.6f), Offset(0f, 1f), Offset(-0.48f, 0.6f), Offset(-0.6f, -0.35f)).map { c + Offset(it.x * squeeze, it.y) * s }
        val gem = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
        drawPath(gem, Brush.linearGradient(listOf(Color(0xFFFF8A8A), Color(0xFFD11F3A), Color(0xFF6E0A1E)), c - Offset(s, s), c + Offset(s, s)), alpha = fade)
        drawPath(gem, Color(0xFFFFD0D0).copy(alpha = 0.7f * fade), style = Stroke(s * 0.08f))
        drawLine(Color.White.copy(alpha = 0.55f * fade), c + Offset(-0.25f * s * squeeze, -0.55f * s), c + Offset(-0.05f * s * squeeze, 0.2f * s), s * 0.1f, StrokeCap.Round)
        if (pull > 0.55f) {
            // Soft light where it breaks: round glows only (BANNED FX: no cross sparkles).
            val k = (pull - 0.55f) / 0.45f
            repeat(10) { q ->
                val ang = q * 0.628f + 0.3f
                val p = c + Offset(cos(ang), sin(ang)) * (s * (0.5f + 3.5f * k))
                drawCircle(Color(0xFFFFB0B8).copy(alpha = (1f - k) * 0.9f), s * 0.18f * (1f - k * 0.5f), p)
            }
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = (1f - k) * 0.8f), Color.Transparent), c, s * 4f * k + 1f), s * 4f * k + 1f, c)
        }
    }

    /** A moving soft pointer that shows the wiping gesture (first cleaning, or idle for a while), over the circle or over [at]
     *  (painting pixels: a find quest's thing that still lies there). */
    fun DrawScope.drawGuide(layout: SceneLayout, t: Float, at: Pt? = null) {
        val place = layout.place
        val c = if (at != null) layout.pt(at) + Offset(0f, size.height * 0.07f) else layout.pt(crystalAt(place))
        val span = min(size.width * 0.28f, place.circleRx * layout.scale * 1.2f) * (if (at != null) 0.4f else 1f)
        val u = (t % 2.4f) / 2.4f
        val x = c.x - span + 2 * span * u
        val y = c.y - size.height * 0.12f + size.height * 0.05f * sin(u * PI.toFloat() * 3f)
        for (k in 1..12) {
            val uu = (u - k * 0.02f).coerceAtLeast(0f)
            val px = c.x - span + 2 * span * uu
            val py = c.y - size.height * 0.12f + size.height * 0.05f * sin(uu * PI.toFloat() * 3f)
            drawCircle(Color(0xFFFFD45A).copy(alpha = 0.4f * (1f - k / 12f)), size.height * 0.018f, Offset(px, py))
        }
        val r = size.height * 0.05f * (1f + 0.1f * sin(t * 9f))
        drawCircle(Color(0xFFFFD45A), r, Offset(x, y), style = Stroke(size.height * 0.006f))
        drawCircle(Color(0xFFFFF2CC).copy(alpha = 0.7f), r * 0.6f, Offset(x, y))
    }

    /** Painting-pixel radius of one wipe on this screen. */
    fun brush(layout: SceneLayout): Float = max(layout.screen.height * 0.085f, 40f) / layout.scale

    /** The clean share of the view now. */
    fun viewClean(layout: SceneLayout, wipe: Wipe): Float =
        wipe.cleanIn(layout.ix(0f), layout.ix(layout.screen.width), layout.iy(layout.screen.height * 0.12f), layout.iy(layout.screen.height))

    /** Near the crystal (screen point), for the tap that pulls it out. */
    fun onCrystal(layout: SceneLayout, o: Offset): Boolean {
        val c = layout.pt(crystalAt(layout.place))
        val s = layout.place.height * 0.045f * layout.scale
        return abs(o.x - c.x) < s * 2.6f && abs(o.y - (c.y - s * 0.6f)) < s * 2.8f
    }
}

/**
 * The cleaning card under the place plaque: what to do, and how clean the view is (it fills as the finger wipes).
 * [find]: the thing a find quest hides under this cover ([found] once uncovered).
 * [beam]: a place cleaned with Gogo's beam (GogoBeam.kt); then [teach] is the step of the crystal pull, worded as in the ash scene.
 */
@androidx.compose.runtime.Composable
fun CleanCard(cover: Cover, frac: Float, loose: Boolean, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier, word: String = cover.word,
              beam: Boolean = false, teach: String = "", looseAt: Float = Clean.LOOSE_AT, find: String? = null, found: Boolean = false) {
    val shown by androidx.compose.animation.core.animateFloatAsState(frac.coerceIn(0f, 1f), label = "cleanFrac")
    androidx.compose.foundation.layout.Column(modifier
        .background(KitInk, androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
        .border(2.dp, HudGoldLine, androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
        .padding(horizontal = 14.dp, vertical = 6.dp)) {
        if (!loose) {
            androidx.compose.material3.Text(rich("**Clean** the $word away!", Kit.Cream), fontSize = 15.sp)
            // Review 2026-12-25: cleaning is where things are found, so the card says so before the first wipe. A find quest
            // names its thing (Quests.Find), then says it was found.
            androidx.compose.material3.Text(rich(when {
                find != null && found -> "**Found** $find!"
                find != null -> "Find **$find** under it!"
                else -> "Things are hidden under it."
            }, Kit.Cream), fontSize = 15.sp)
            androidx.compose.material3.Text(rich(if (beam) "→ **Hold** your finger where Gogo's **beam** should go." else "→ **Drag** over the place.", Kit.Cream), fontSize = 15.sp)
            // The bar fills toward the moment the crystal comes loose.
            androidx.compose.foundation.Canvas(androidx.compose.ui.Modifier.padding(top = 4.dp).width(180.dp).height(7.dp)) {
                val k = (shown / looseAt).coerceIn(0f, 1f)
                drawRoundRect(Color.Black.copy(alpha = 0.45f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
                drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF39D6C0), Color(0xFFFFD45A))), size = Size(size.width * k, size.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
            }
        } else if (beam) {
            // The ash scene's pull lesson, word for word (Raphael played it there): the words follow what the finger does.
            val (top, act) = when (teach) {
                "again" -> "You let go too soon!" to "→ Put your finger on the crystal and keep it there."
                "drag" -> "Good! Don't let go!" to "→ Slide your finger up to the **gold circle**."
                "stay" -> "That's it!" to "→ Stay on the **gold circle** until the crystal comes out."
                "far" -> "That's **too far**!" to "→ Slide back to the **gold circle**."
                else -> "A **red crystal** blocks the **Ley Line** here!" to "→ Put your finger on the crystal and keep it there."
            }
            androidx.compose.material3.Text(rich(top, Kit.Cream), fontSize = 15.sp)
            androidx.compose.material3.Text(rich(act, Kit.Cream), fontSize = 15.sp)
        } else {
            androidx.compose.material3.Text(rich("A **red crystal** blocks the circle!", Kit.Cream), fontSize = 15.sp)
            androidx.compose.material3.Text(rich("→ **Tap** it to pull it out.", Kit.Cream), fontSize = 15.sp)
        }
    }
}
