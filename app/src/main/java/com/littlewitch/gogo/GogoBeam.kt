package com.littlewitch.gogo

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Every number of Gogo's beam in one place, so it can be tuned after Raphael's play test or the cleaning research.
 *
 * Sizes are shares of the view's height in painting pixels (the painting fills the screen's height), so they hold on
 * any phone. Most values come from the ash scene (Kamon under the ash, assets/ash/js/game.js), which Raphael played and
 * liked; its camera shows 620 pixels of height, so an ash size of 80 is 80 / 620 = 0.129 here (walking distances there
 * are scaled by 620 / 860 first, so those are given as ash / 860). The cleaning research of 2026-12-25 (project files
 * cleaning-feel/sharp-cleaning-spec.md) set the rest: a bigger beam, the tip on the finger, light on the first frame,
 * patches that finish with light, a chime and a tap, the crystal loose at 85 %, haptic ticks with a rate cap.
 */
object BeamTune {
    // ---- The light
    /** Radius of the cleaning circle where the light lands (ash, first powers: 80 and 125 of 620; research: 0.13 to 0.20). */
    const val RADIUS = 0.15f
    /** Width of the beam itself (ash: 18 of 620). */
    const val WIDTH = 0.029f
    /** How much the tip trembles (ash: 5 of 620). */
    const val WOBBLE = 0.008f
    /** How fast the tip catches up with the finger, per second (research: the tip is the finger; 120 or more). */
    const val TIP_FOLLOW = 140f
    /** The light's strength the moment the finger lands (research: 60 % or more on the first frame), then seconds to full. */
    const val POWER_START = 0.6f
    const val POWER_UP = 0.08f
    /** Seconds for the light to fade when the finger is gone (ash: 0.09). */
    const val POWER_DOWN = 0.09f
    /** Seconds the light stays on its spot after the finger lifts (research 2026-12-24, ash: 0.45). */
    const val LINGER = 0.45f
    /** A new wipe only once the tip has moved this share of the radius (the wipes in between fill the gap). */
    const val MIN_STEP = 0.25f
    /** The wipe's edge: cut out fully to this share of the radius; a grid cell counts as clean within WIPE_COUNTS (see Clean.Wipe). */
    const val WIPE_SOLID = 0.72f
    const val WIPE_COUNTS = 0.82f
    /** A haptic tick each time the beam has cleaned this many cells of the place's 60 x 20 grid (ash: one every 170 ash cells, the same area). */
    const val BUZZ_CELLS = 3
    /** Research: ticks of 12 to 20 ms, at most 6 to 8 a second, half as strong after 10 in a row, never a continuous buzz. */
    const val BUZZ_MS = 14L
    const val BUZZ_GAP = 0.14f
    const val BUZZ_SOFT_AFTER = 10

    // ---- Patches (research 2026-12-25: a payoff every few seconds, the way each of the ash scene's 20 spots pays off)
    /** The place is cut into blocks of this many grid cells (the grid is 60 x 20): 5 x 2 patches, each about a fifth of a screen. */
    const val PATCH_COLS = 12
    const val PATCH_ROWS = 10
    /** A patch is done at this clean share; what is left of it then clears in a ripple from the light. */
    const val PATCH_DONE = 0.85f
    /** Seconds of the ripple, of the warm flash, of the band of light that crosses the patch, and of the glow after. */
    const val RIPPLE_S = 0.35f
    const val FLASH_S = 0.15f
    const val BAND_S = 0.5f
    const val GLOW_S = 0.9f
    /** The chime climbs one step of the scale for each patch done within CHIME_RESET seconds of the last (E flat, Raphael's bowl key). */
    const val CHIME = 0.5f
    const val CHIME_RESET = 6f
    /** The sparkle under the chime (the ash scene's c_shield_cast at 0.15). */
    const val SPARKLE = 0.15f

    // ---- Gogo follows the light (Raphael's TETHER rule, 2026-12-25)
    /** She starts walking when the spot is this far from her (ash: 290). */
    const val CHASE_AT = 0.337f
    /** She stops this far beside the spot, never on top of it (ash: 175). */
    const val STAND_OFF = 0.2f
    /** Walking speed in view heights per second: it grows with the distance (distance x SPEED_K), between MIN and MAX (ash: 430, 1900). */
    const val SPEED_MIN = 0.5f
    const val SPEED_MAX = 2.2f
    const val SPEED_K = 3.2f
    /** While the crystal is pulled she comes this close to it, and stops this far beside it (ash: 230, 170). */
    const val PULL_CHASE_AT = 0.27f
    const val PULL_STAND_OFF = 0.2f
    /** The walk animation speeds up with her speed, at most this much. */
    const val WALK_ANIM_MAX = 1.8f
    /** The camera holds still while the finger is down; near a side (this share of the screen) the view slides along. */
    const val EDGE = 0.13f
    /** View heights per second at the very edge. */
    const val EDGE_SPEED = 0.9f

    // ---- No hunting for the last bit (research 2026-12-24 and 2026-12-25)
    /** The crystal comes loose once this much of the view is clean (research: 85 %, with the glow and the pull below; the towns keep Clean.LOOSE_AT). */
    const val LOOSE_AT = 0.85f
    /** Once this much of the view is clean, the cover left glows and the beam leans toward it. */
    const val MAGNET_FROM = 0.45f
    /** How far the beam feels the nearest leftover, in radii, and how hard it leans (ash: 2.4, 0.45). */
    const val MAGNET_REACH = 2.4f
    const val MAGNET_K = 0.45f
    /** Glowing leftover spots at most (ash: 26), picked again every 0.4 s. */
    const val RESTS = 26

    // ---- The red crystal on the circle (pulled the ash scene's way: finger on it, slide to the gold circle, stay)
    const val ROOTS = 3
    /** Seconds in the gold circle for each root to snap (ash, connection points: 0.5). */
    const val ROOT_S = 0.5f
    /** A finger that goes down this close to the crystal grabs it. */
    const val GRAB = 0.12f
    /** Inner radius of the gold circle (ash: 118 of 800). */
    const val GOLD_R = 0.1475f
    /** The finger's distance as a share of GOLD_R / BAND_IN: the gold band, and where it breaks (ash: 0.74, 1.32, 1.95). */
    const val BAND_IN = 0.74f
    const val BAND_OUT = 1.32f
    const val TOO_HARD = 1.95f
    /** The camera moves in this much as the roots snap (ash: 0.12). */
    const val PUSH_IN = 0.12f
    /** The world stops for a moment when it comes out (ash: 0.28 s), and for each root (0.05 s). */
    const val POP_FREEZE = 0.28f
    const val ROOT_FREEZE = 0.05f
    /** After "Too hard! It broke." she trips and the light is out for this long. */
    const val SPUTTER_S = 0.9f

    // ---- Sound (Raphael's BEAM SOUND RULE, 2026-12-25: the E flat bowl for small things; ash, dust and this crystal are small)
    const val BOWL = 0.6f
    /** The bowl's wobble, from calm to just before a break (ash: 2 to 10 a second). */
    const val WOB_MIN = 2f
    const val WOB_MAX = 10f
    const val ICE = 0.3f
    const val SHATTER = 0.35f
    const val DISSIPATE = 0.5f
}

/**
 * Gogo's beam while one of Kamon's places is cleaned (2026-12-25: the Glowing Cave, the Observatory and the Tea Garden;
 * the towns keep the finger wipe until Raphael has played these). His rules: the finger only aims, Gogo walks there by
 * herself and her green beam cleans; she stays close to the light like a tether; the light lingers a moment after the
 * finger lifts; the last bits glow and pull the beam; the red crystal is pulled out into the gold circle, the way the
 * ash scene teaches it. Positions are painting pixels; the finger is kept in screen pixels so an edge slide moves the aim.
 */
class GogoBeam(val place: Place) {
    enum class Ev { CLEANED, ROOT, POP, BROKE }

    // ---- Gogo
    /** Her feet's x (painting pixels). */
    var x by mutableFloatStateOf(place.gogoFeet.x)
    /** -1 walking left, 1 right, 0 standing. */
    var walk by mutableIntStateOf(0)
    /** Milliseconds into her walk cycle (it runs faster when she hurries). */
    var walkMs = 0f
    /** After the crystal: she walks back to the middle of the circle. */
    var home = false
    /** Seconds left of her trip after a pull that went too far (no light meanwhile). */
    var sput = 0f
    private var chase = false
    private var goal: Float? = null

    // ---- The finger and the light
    /** The finger is down on the scene, aiming (the cleaning card fades so the light can be seen under it). */
    var busy by mutableStateOf(false)
    private var aimS: Offset? = null
    private var last: Pt? = null
    private var linger = 0f
    private var lift = false
    private var lastDab: Pt? = null
    var tip: Pt? = null
    var power = 0f
    var r = 0f
    private var clock = 0f
    private var eaten = 0
    private var tickT = 9f
    private var streak = 0
    /** Every touch point since the last frame (screen pixels), so a fast stroke leaves no gaps. */
    private val trail = ArrayList<Offset>()
    /** Leftover cover that glows once the view is mostly clean. */
    var rests: List<Pt> = emptyList()
    private var restT = 0f
    /** Soft dots: x, y, vx, vy, life, kind (0 cover flake, 1 gold, 2 green, 3 white, 4 red shard), size, first life. */
    val bits = ArrayList<FloatArray>()
    /** Painting pixels the view should slide this frame (the finger rests near a side). */
    var panBy = 0f

    // ---- The red crystal
    var pulling = false
    var finger: Pt? = null
    var roots = BeamTune.ROOTS
    var hold = 0f
    /** The finger's distance, as a share of the gold circle's middle (see BeamTune.BAND_IN). */
    var v = 0f
    var tried = false
    var popped = false
    var tugX = 0f
    var tugY = 0f
    var wob = 0f
    /** The pull lesson's step: "" (still cleaning), hold, again, drag, stay, far. */
    var teach by mutableStateOf("")
    private var teachT = 0f

    // ---- Patches (BeamTune.PATCH_COLS)
    private var patchDone: BooleanArray? = null
    private class Ripple(val cells: IntArray, val at: FloatArray) { var t = 0f; var next = 0 }
    private val ripples = ArrayList<Ripple>()
    /** Patches just finished, for their light: x0, y0, x1, y1 (painting pixels), age in seconds. */
    val glows = ArrayList<FloatArray>()
    private var chimeN = 0
    private var chimeT = 99f
    /** How many patches are done (GameScreen can show it). */
    var patches by mutableIntStateOf(0)

    // ---- Screen juice
    /** Shake in ash-scene pixels (GameScreen scales it to the screen). */
    var shake = 0f
    var freeze = 0f
    var flash = 0f
    var push = 0f

    // ---- The bowl
    private var gain = 0f
    private var urg = 0f
    private var wobPh = 0f

    val moved get() = abs(x - place.gogoFeet.x) > 2f
    val fingerDown get() = aimS != null || pulling
    val lit get() = power > 0.02f || pulling
    val progress get() = ((BeamTune.ROOTS - roots) + min(1f, hold / BeamTune.ROOT_S)) / BeamTune.ROOTS

    /** The crystal's middle (painting pixels): drawn at Clean.crystalAt, lifted by its size. */
    fun crystal(): Pt { val a = Clean.crystalAt(place); return Pt(a.x, a.y - place.height * 0.045f * 0.6f) }
    fun goldR(viewH: Float) = max(BeamTune.GOLD_R * viewH, place.height * 0.045f * 0.95f)

    // ---------------------------------------------------------------------------------------------- the finger

    fun down(o: Offset, l: SceneLayout, loose: Boolean) {
        if (popped) return
        val p = Pt(l.ix(o.x), l.iy(o.y))
        val h = l.screen.height / l.scale
        val c = crystal()
        if (loose && !pulling && sput <= 0f && hypot(p.x - c.x, p.y - c.y) < BeamTune.GRAB * h) {
            pulling = true; finger = p; hold = 0f; aimS = null; linger = 0f
            return
        }
        aimS = o; tip = null; linger = 0f; goal = null; lift = true; busy = true; trail.clear()
        // The light is there on the first frame (research 2026-12-25), then grows to full in BeamTune.POWER_UP.
        if (sput <= 0f) power = max(power, BeamTune.POWER_START)
    }

    fun move(o: Offset, l: SceneLayout) {
        if (pulling) finger = Pt(l.ix(o.x), l.iy(o.y))
        else if (aimS != null) { aimS = o; if (trail.size < 64) trail += o }
    }

    fun up(l: SceneLayout) {
        if (pulling) { pulling = false; finger = null; hold = 0f; tried = true; return }
        busy = false
        val a = aimS ?: return
        aimS = null
        val p = Pt(l.ix(a.x), l.iy(a.y))
        last = p; linger = BeamTune.LINGER
        // A short tap sends her there too (TETHER rule).
        if (chase || abs(p.x - x) > BeamTune.CHASE_AT * l.screen.height / l.scale) goal = p.x
    }

    // ---------------------------------------------------------------------------------------------- one frame

    /**
     * [active]: the place still needs cleaning and the crystal is not out yet. [frac]: how clean the view is.
     * [ev] hears what happened (GameScreen updates the card, plays Gogo's animations, finishes the place).
     */
    fun step(dt: Float, l: SceneLayout, wipe: Clean.Wipe, active: Boolean, frac: Float, ctx: Context, soundK: Float, ev: (Ev) -> Unit) {
        clock += dt
        val h = l.screen.height / l.scale
        r = BeamTune.RADIUS * h
        panBy = 0f
        shake *= exp(-7.5f * dt); if (shake < 0.15f) shake = 0f
        flash *= exp(-5.5f * dt)
        wob *= exp(-6f * dt)
        push += ((if (pulling) progress else 0f) - push) * (1f - exp(-6f * dt))
        tickT += dt; chimeT += dt
        // The world stops for a beat when a root snaps or the crystal comes out (hit stop); the sound goes on.
        if (freeze > 0f) { freeze -= dt; sound(dt, ctx, soundK, frac, wipe.loose); return }
        stepBits(dt, h)
        stepPatches(dt, wipe, ev)
        if (sput > 0f) sput -= dt
        if (linger > 0f) linger -= dt
        if (lift) { lift = false; wipe.lift(); lastDab = null }

        val aimP = aimS?.let { Pt(l.ix(it.x), l.iy(it.y)) }
        val target = when { pulling -> null; aimP != null -> aimP; linger > 0f -> last; else -> null }
        val on = active && target != null && sput <= 0f
        power = (power + if (on) dt / BeamTune.POWER_UP else -dt / BeamTune.POWER_DOWN).coerceIn(0f, 1f)
        if (!on && lastDab != null) { wipe.lift(); lastDab = null }
        if (power <= 0f) tip = null

        walkStep(dt, h, active, target?.x ?: goal)

        // The camera holds still while the finger is down; near a side the view slides along.
        val fs = aimS
        if (fs != null && active && !pulling) {
            val e = l.screen.width * BeamTune.EDGE
            if (fs.x < e) panBy = -(e - fs.x) / e * BeamTune.EDGE_SPEED * h * dt
            else if (fs.x > l.screen.width - e) panBy = (fs.x - (l.screen.width - e)) / e * BeamTune.EDGE_SPEED * h * dt
        }

        // The last of the cover glows and pulls the light, so nobody hunts for a missed corner.
        restT -= dt
        if (restT <= 0f) { restT = 0.4f; rests = if (active && !wipe.loose && frac >= BeamTune.MAGNET_FROM) findRests(l, wipe) else emptyList() }

        if (on && target != null) {
            val n1 = sin(clock * 9.3f) + sin(clock * 14.7f + 1f)
            val n2 = cos(clock * 11.1f) + sin(clock * 17.3f + 2f)
            val mg = magnet(target, wipe)
            val want = Pt(target.x + n1 * BeamTune.WOBBLE * h + mg.x, target.y + n2 * BeamTune.WOBBLE * h * 0.7f + mg.y)
            val t0 = tip
            tip = if (t0 == null) want else {
                val e = 1f - exp(-BeamTune.TIP_FOLLOW * dt)
                Pt(t0.x + (want.x - t0.x) * e, t0.y + (want.y - t0.y) * e)
            }
        }
        val tp = tip
        if (on && tp != null && power > 0.5f) {
            val contact = !wipe.cleanAt(tp.x, tp.y)
            val rad = r * (0.75f + 0.25f * power)
            var fresh = 0
            fun stampTo(p: Pt) {
                val ld = lastDab
                if (ld == null || hypot(p.x - ld.x, p.y - ld.y) > r * BeamTune.MIN_STEP) { fresh += wipe.at(p.x, p.y, rad); lastDab = p }
            }
            // Every touch point since the last frame (research: read them all, so a fast stroke leaves no gaps), then the light.
            for (s in trail) stampTo(Pt(l.ix(s.x), l.iy(s.y)))
            stampTo(tp)
            if (fresh > 0) {
                ticks(fresh, ctx)
                ev(Ev.CLEANED)
                checkPatches(l, wipe, tp, h, ctx)
            }
            if (contact) spray(tp, h)
        }
        trail.clear()

        if (pulling) tug(dt, h, ctx, ev)
        teachStep(dt, wipe.loose)
        sound(dt, ctx, soundK, frac, wipe.loose)
    }

    /** She walks by herself to stand beside the light, faster the farther it is; never past her walking range. */
    private fun walkStep(dt: Float, h: Float, active: Boolean, tx: Float?) {
        val lo = place.gogoFeet.x - place.walkRange; val hi = place.gogoFeet.x + place.walkRange
        var dest: Float? = null
        if (home) dest = place.gogoFeet.x
        else if (pulling) {
            val cx = crystal().x
            if (chase || abs(x - cx) > BeamTune.PULL_CHASE_AT * h) { chase = true; dest = cx + (if (cx > x) -1f else 1f) * BeamTune.PULL_STAND_OFF * h }
        } else if (tx != null && active) {
            if (chase || abs(tx - x) > BeamTune.CHASE_AT * h) { chase = true; dest = tx + (if (tx > x) -1f else 1f) * BeamTune.STAND_OFF * h }
        }
        walk = 0
        if (dest == null) { chase = false; return }
        val d = dest.coerceIn(lo, hi) - x
        if (abs(d) < 3f) { x += d; chase = false; goal = null; if (home) home = false; return }
        val sp = (abs(d) * BeamTune.SPEED_K).coerceIn(BeamTune.SPEED_MIN * h, BeamTune.SPEED_MAX * h)
        x += (if (d < 0f) -1f else 1f) * min(sp * dt, abs(d))
        walk = if (d < 0f) -1 else 1
        walkMs += dt * 1000f * sqrt(sp / (BeamTune.SPEED_MIN * h)).coerceIn(1f, BeamTune.WALK_ANIM_MAX)
    }

    /** A haptic tick for every few cells cleaned, at most BUZZ_GAP apart, softer after a long run (research 2026-12-25). */
    private fun ticks(n: Int, ctx: Context) {
        eaten += n
        if (eaten < BeamTune.BUZZ_CELLS || tickT < BeamTune.BUZZ_GAP) return
        eaten = 0
        streak = if (tickT < 0.5f) streak + 1 else 1
        tickT = 0f
        Haptic.tick(ctx, BeamTune.BUZZ_MS, if (streak > BeamTune.BUZZ_SOFT_AFTER) 0.5f else 1f)
    }

    /**
     * Each patch of the place that reaches PATCH_DONE finishes: what is left of it clears in a ripple from the light, the
     * patch flashes warm and a band of light crosses it, a chime one step higher than the last (E flat scale), a sparkle,
     * a click and two ticks. No shake (research 2026-12-25). Rows under the plaque are not counted, as in Clean.viewClean.
     */
    private fun checkPatches(l: SceneLayout, wipe: Clean.Wipe, from: Pt, h: Float, ctx: Context) {
        val pc = wipe.cols / BeamTune.PATCH_COLS; val pr = wipe.rows / BeamTune.PATCH_ROWS
        val done = patchDone ?: BooleanArray(pc * pr).also { patchDone = it }
        val cw = place.width / wipe.cols.toFloat(); val ch = place.height / wipe.rows.toFloat()
        val top = l.iy(l.screen.height * 0.12f)
        for (q in 0 until pc * pr) {
            if (done[q]) continue
            val i0 = (q % pc) * BeamTune.PATCH_COLS; val j0 = (q / pc) * BeamTune.PATCH_ROWS
            var n = 0; var c = 0
            for (j in j0 until j0 + BeamTune.PATCH_ROWS) {
                if ((j + 0.5f) * ch < top) continue
                for (i in i0 until i0 + BeamTune.PATCH_COLS) { n++; if (wipe.clean[j * wipe.cols + i]) c++ }
            }
            if (n == 0 || c < n * BeamTune.PATCH_DONE) continue
            done[q] = true
            patches++
            // The whole patch gets a last wipe, nearest the light first, so the faint edges of earlier wipes go too.
            val left = ArrayList<Int>()
            for (j in j0 until j0 + BeamTune.PATCH_ROWS) for (i in i0 until i0 + BeamTune.PATCH_COLS) left += j * wipe.cols + i
            if (left.isNotEmpty()) {
                val d = FloatArray(left.size) { hypot((left[it] % wipe.cols + 0.5f) * cw - from.x, (left[it] / wipe.cols + 0.5f) * ch - from.y) }
                val order = left.indices.sortedBy { d[it] }
                val mx = (d.maxOrNull() ?: 1f).coerceAtLeast(1f)
                ripples += Ripple(IntArray(order.size) { left[order[it]] }, FloatArray(order.size) { d[order[it]] / mx })
            }
            glows += floatArrayOf(i0 * cw, j0 * ch, (i0 + BeamTune.PATCH_COLS) * cw, (j0 + BeamTune.PATCH_ROWS) * ch, 0f)
            if (chimeT > BeamTune.CHIME_RESET) chimeN = 0
            // His glow tap rings near E: 0.9395 brings it to E flat; then 2, 4, 7, 9, 12 semitones up.
            val semis = intArrayOf(0, 2, 4, 7, 9, 12)
            Sfx.play(R.raw.pro_sfx_glow_tap, BeamTune.CHIME, 0.9395f * 2f.pow(semis[min(chimeN, semis.size - 1)] / 12f))
            Sfx.play(R.raw.kds_shield_cast, BeamTune.SPARKLE, rnd(0.95f, 1.05f))
            chimeN++; chimeT = 0f
            Haptic.buzz(ctx, 30, 60, 20, 60, 15)
            burst(from, 14, 0.45f * h, intArrayOf(1, 2, 3), h, -0.1f * h)
        }
    }

    private fun stepPatches(dt: Float, wipe: Clean.Wipe, ev: (Ev) -> Unit) {
        if (ripples.isNotEmpty()) {
            var fresh = 0
            val it = ripples.iterator()
            while (it.hasNext()) {
                val rp = it.next()
                rp.t += dt
                val u = rp.t / BeamTune.RIPPLE_S
                while (rp.next < rp.cells.size && rp.at[rp.next] <= u) { fresh += wipe.cell(rp.cells[rp.next]); rp.next++ }
                if (rp.next >= rp.cells.size) it.remove()
            }
            if (fresh > 0) ev(Ev.CLEANED)
        }
        if (glows.isNotEmpty()) { glows.forEach { it[4] += dt }; glows.removeAll { it[4] > BeamTune.GLOW_S } }
    }

    private fun findRests(l: SceneLayout, wipe: Clean.Wipe): List<Pt> {
        val x0 = l.ix(0f); val x1 = l.ix(l.screen.width); val y0 = l.iy(l.screen.height * 0.12f); val y1 = l.iy(l.screen.height)
        val cw = place.width / wipe.cols.toFloat(); val ch = place.height / wipe.rows.toFloat()
        val all = ArrayList<Pt>()
        for (j in 0 until wipe.rows) for (i in 0 until wipe.cols) {
            val cx = (i + 0.5f) * cw; val cy = (j + 0.5f) * ch
            if (cx < x0 || cx > x1 || cy < y0 || cy > y1 || wipe.clean[j * wipe.cols + i]) continue
            all += Pt(cx, cy)
        }
        if (all.size <= BeamTune.RESTS) return all
        val step = all.size / BeamTune.RESTS.toFloat()
        return List(BeamTune.RESTS) { all[(it * step).toInt()] }
    }

    private fun magnet(a: Pt, wipe: Clean.Wipe): Pt {
        var best: Pt? = null; var bd = Float.MAX_VALUE
        for (q in rests) {
            if (wipe.cleanAt(q.x, q.y)) continue
            val d = hypot(q.x - a.x, q.y - a.y)
            if (d < bd) { bd = d; best = q }
        }
        val lim = r * BeamTune.MAGNET_REACH
        val b = best ?: return Pt(0f, 0f)
        if (bd > lim || bd < r * 0.3f) return Pt(0f, 0f)
        val k = BeamTune.MAGNET_K * (1f - bd / lim)
        return Pt((b.x - a.x) * k, (b.y - a.y) * k)
    }

    /** Flakes of the cover and gold, green and white sparks where the light bites (round dots only: BANNED FX). */
    private fun spray(tp: Pt, h: Float) {
        val fx = tp.x - x; val fy = tp.y - (place.gogoFeet.y - 0.22f * h)
        val fl = hypot(fx, fy).coerceAtLeast(1f); val dx = fx / fl; val dy = fy / fl
        repeat(2) {
            bits += floatArrayOf(tp.x + rnd(-r, r) * 0.6f, tp.y + rnd(-r, r) * 0.5f,
                dx * rnd(0.07f, 0.35f) * h + rnd(-0.16f, 0.16f) * h, dy * 0.1f * h - rnd(0.02f, 0.28f) * h,
                rnd(0.4f, 0.9f), 0f, rnd(0.004f, 0.009f) * h, 0.9f)
        }
        if (Random.nextFloat() < 0.55f) bits += floatArrayOf(tp.x + rnd(-r, r) * 0.5f, tp.y + rnd(-r, r) * 0.5f,
            dx * rnd(0.07f, 0.35f) * h + rnd(-0.16f, 0.16f) * h, dy * 0.09f * h - rnd(0.02f, 0.28f) * h,
            rnd(0.25f, 0.6f), (1 + Random.nextInt(3)).toFloat(), rnd(0.0035f, 0.009f) * h, 0.6f)
    }

    private fun burst(c: Pt, n: Int, speed: Float, kinds: IntArray, h: Float, gy: Float = 0f) {
        repeat(n) {
            val a = Random.nextFloat() * 2f * PI.toFloat(); val sp = speed * rnd(0.3f, 1f)
            val kind = kinds[Random.nextInt(kinds.size)].toFloat()
            val life = if (kind == 4f) rnd(0.5f, 1.2f) else rnd(0.35f, 0.8f)
            bits += floatArrayOf(c.x, c.y, cos(a) * sp, sin(a) * sp + gy, life, kind,
                if (kind == 4f) rnd(0.008f, 0.023f) * h else rnd(0.004f, 0.012f) * h, life)
        }
    }

    private fun stepBits(dt: Float, h: Float) {
        val it = bits.iterator()
        while (it.hasNext()) {
            val b = it.next()
            val g = when (b[5]) { 0f -> 0.12f; 4f -> 1.16f; else -> 0.4f } * h
            b[0] += b[2] * dt; b[1] += b[3] * dt; b[3] += g * dt
            val drag = exp(-(if (b[5] == 4f) 0.6f else 1.5f) * dt); b[2] *= drag
            b[4] -= dt
            if (b[4] <= 0f) it.remove()
        }
        if (bits.size > 260) bits.subList(0, bits.size - 260).clear()
    }

    /** The crystal held by the finger: it leans toward it; in the gold band its roots snap one by one; too far, it breaks loose of the finger. */
    private fun tug(dt: Float, h: Float, ctx: Context, ev: (Ev) -> Unit) {
        val f = finger ?: return
        val c = crystal()
        val need = goldR(h) / BeamTune.BAND_IN
        v = hypot(f.x - c.x, f.y - c.y) / need
        if (v > 0.7f) shakeTo(2f + v * 2f)
        val z = h / 860f
        val k = min(v, 1.4f) * 13f * z
        val a = atan2(f.y - (c.y + tugY), f.x - (c.x + tugX))
        val e = 1f - exp(-18f * dt)
        tugX += (cos(a) * k * 0.7f - tugX) * e
        tugY += (min(0f, sin(a)) * k - (BeamTune.ROOTS - roots) * 9f * z - tugY) * e
        if (v > BeamTune.TOO_HARD) {
            repeat(18) { i ->
                val u = i / 17f
                bits += floatArrayOf(c.x + (f.x - c.x) * u, c.y + (f.y - c.y) * u, rnd(-0.21f, 0.21f) * h, rnd(-0.26f, 0.07f) * h,
                    rnd(0.3f, 0.7f), if (Random.nextBoolean()) 4f else 1f, 0.008f * h, 0.7f)
            }
            Sfx.play(R.raw.kds_crackle, 0.3f); Haptic.buzz(ctx, 25); shakeTo(8f)
            tugX = 0f; tugY = 0f; wob = 1f; pulling = false; finger = null; hold = 0f; tried = true; sput = BeamTune.SPUTTER_S
            ev(Ev.BROKE)
            return
        }
        if (v > BeamTune.BAND_IN) {
            hold += dt
            if (hold > BeamTune.ROOT_S) {
                hold = 0f; roots--
                Sfx.play(R.raw.kds_ice, BeamTune.ICE, rnd(0.94f, 1.08f))
                freeze = BeamTune.ROOT_FREEZE; shakeTo(12f); Haptic.buzz(ctx, 22); wob = 1f
                burst(Pt(c.x, c.y + place.height * 0.02f), 9, 0.23f * h, intArrayOf(0, 0, 4), h, -0.1f * h)
                ev(Ev.ROOT)
                if (roots <= 0) pop(h, ctx, ev)
            }
        } else hold = max(0f, hold - dt)
    }

    private fun pop(h: Float, ctx: Context, ev: (Ev) -> Unit) {
        val c = crystal()
        pulling = false; finger = null; popped = true; teach = ""
        freeze = BeamTune.POP_FREEZE; flash = 0.42f
        Sfx.play(R.raw.kds_shatter, BeamTune.SHATTER)
        Haptic.buzz(ctx, 40, 30, 140)
        shakeTo(46f)
        burst(c, 46, 1.05f * h, intArrayOf(4), h, -0.19f * h)
        burst(c, 40, 0.88f * h, intArrayOf(1, 2, 3), h)
        ev(Ev.POP)
    }

    private fun shakeTo(a: Float) { shake = min(26f, max(shake, a * 0.55f)) }

    /** The pull lesson follows what the finger is doing (the ash scene's teachPull); it changes at most every 0.22 s. */
    private fun teachStep(dt: Float, loose: Boolean) {
        val s = when {
            !loose || popped -> ""
            !pulling -> if (tried) "again" else "hold"
            v < BeamTune.BAND_IN -> "drag"
            v < BeamTune.BAND_OUT -> "stay"
            else -> "far"
        }
        teachT += dt
        if (s == teach || (teach.isNotEmpty() && s.isNotEmpty() && teachT < 0.22f)) return
        teach = s; teachT = 0f
    }

    /**
     * Raphael's bowl under the beam: it fades in with the light and out after it; its wobble gets faster and deeper as the
     * crystal is about to come loose and while it is pulled (2 to 10 a second; the note never changes), with a light buzz on
     * each wobble once it speeds up. No coded notes under her magic (his rule).
     */
    private fun sound(dt: Float, ctx: Context, soundK: Float, frac: Float, loose: Boolean) {
        val live = (power > 0f || pulling) && !popped
        var u = 0f
        if (pulling) u = 0.55f + 0.45f * progress
        else if (live && !loose) u = ((frac / BeamTune.LOOSE_AT - 0.5f) / 0.5f).coerceIn(0f, 1f) * 0.5f
        urg = if (u > urg) u else urg + (u - urg) * min(1f, dt * 3f)
        gain += ((if (live) 1f else 0f) - gain) * (1f - exp(-dt / (if (live) 0.12f else 0.25f)))
        if (!live) wobPh = 0f
        val rate = BeamTune.WOB_MIN + (BeamTune.WOB_MAX - BeamTune.WOB_MIN) * urg.pow(1.5f)
        val depth = 0.15f + 0.55f * urg
        val before = wobPh
        wobPh += rate * dt
        val w = if (live) 1f - depth * (0.5f + 0.5f * sin(wobPh * 2f * PI.toFloat())) + 0.25f * urg else 1f
        if (live && urg > 0.2f && floor(wobPh) > floor(before)) Haptic.buzz(ctx, (8f + 22f * urg).toLong())
        BeamSound.set(ctx, BeamTune.BOWL * soundK * gain * w.coerceAtMost(1f))
    }

    private fun rnd(a: Float, b: Float) = a + (b - a) * Random.nextFloat()
}

// -------------------------------------------------------------------------------------------------- drawing

private val BEAM_GREEN = Color(0xFF5DFFB0)
private val BEAM_GOLD = Color(0xFFFFD45A)
private val BEAM_RED = Color(0xFFFF4B5C)

/** Where the light leaves her hands, measured on the frames (cast_spell frame 4: 0.637, 0.545; walking: the leading hand). */
fun beamHand(l: SceneLayout, a: Anim): Offset {
    val (fx, fy) = when (a) {
        Anim.CAST_SPELL -> 0.637f to 0.545f
        Anim.WALK_RIGHT -> 0.60f to 0.60f
        Anim.WALK_LEFT -> 0.40f to 0.60f
        else -> 0.55f to 0.58f
    }
    val rc = l.spriteRect(a)
    return Offset(rc.left + rc.width * fx, rc.top + rc.height * fy)
}

/** The red roots that hold the crystal in the floor: one goes with each snap. */
fun DrawScope.drawCrystalRoots(l: SceneLayout, b: GogoBeam, t: Float) {
    if (b.popped || b.roots <= 0) return
    val c = l.pt(Clean.crystalAt(b.place))
    val s = b.place.height * 0.045f * l.scale
    for (i in 0 until b.roots) {
        val a0 = 0.35f + i * 1.05f
        val path = Path(); path.moveTo(c.x, c.y - s * 0.2f)
        var px = c.x; var py = c.y - s * 0.2f
        for (j in 1..5) {
            val a = a0 + sin(j * 3.7f + i) * 0.5f
            px += cos(a) * s * 0.42f * (if (i % 2 == 0) 1f else -1f); py += abs(sin(a)) * s * 0.16f + s * 0.04f
            path.lineTo(px + sin(t * 3f + j + i) * s * 0.03f, py)
        }
        drawPath(path, BEAM_RED.copy(alpha = 0.35f), style = Stroke(s * 0.22f, cap = StrokeCap.Round))
        drawPath(path, Color(0xFFFFD6DC).copy(alpha = 0.85f), style = Stroke(s * 0.07f, cap = StrokeCap.Round))
    }
}

/**
 * Everything of the beam over the scene: the glowing leftovers, the flakes and sparks, the green beam from her hands to
 * where it lands, and during a pull the gold circle and the threads to the finger. Round glows only (BANNED FX).
 */
fun DrawScope.drawBeamLayer(l: SceneLayout, b: GogoBeam, hand: Offset, cover: Cover, wipe: Clean.Wipe, t: Float) {
    // Ash-scene pixels to screen pixels (its camera shows 620 pixels of height).
    val k = l.screen.height / 620f
    // Patches just finished: a warm flash, a band of light across, then a soft glow that fades.
    for (g in b.glows) drawPatchLight(l, g)
    // The leftovers glow softly.
    if (b.rests.isNotEmpty()) {
        val p = 0.5f + 0.5f * sin(t * 3.2f)
        for (q in b.rests) {
            if (wipe.cleanAt(q.x, q.y)) continue
            val c = l.pt(q); val rr = (34f + 10f * p) * k
            drawCircle(Brush.radialGradient(listOf(BEAM_GOLD.copy(alpha = 0.16f + 0.16f * p), Color.Transparent), c, rr), rr, c, blendMode = BlendMode.Screen)
        }
    }
    // Flakes and sparks.
    val flake = when (cover) { Cover.ASH -> Color(0xFF9A948E); Cover.VINES -> Color(0xFF6FBF4A); Cover.BLOSSOM -> Color(0xFFFFB3C8); Cover.SAND -> Color(0xFFE8C77A); Cover.SNOW -> Color(0xFFF4FAFF) }
    for (q in b.bits) {
        val c = l.pt(Pt(q[0], q[1])); val life = (q[4] / q[7]).coerceIn(0f, 1f); val rr = q[6] * l.scale
        when (q[5]) {
            0f -> drawCircle(flake.copy(alpha = 0.8f * life), rr * (0.6f + 0.4f * life), c)
            4f -> drawCircle(Color(0xFFE0304A).copy(alpha = life), rr * 0.6f, c)
            else -> {
                val col = when (q[5]) { 1f -> BEAM_GOLD; 2f -> BEAM_GREEN; else -> Color.White }
                drawCircle(Brush.radialGradient(listOf(col.copy(alpha = life), Color.Transparent), c, rr * 2f), rr * 2f, c, blendMode = BlendMode.Screen)
            }
        }
    }
    // The beam.
    val tp = b.tip
    if (tp != null && b.power > 0f) drawGreenBeam(hand, l.pt(tp), b.power, b.r * l.scale, BeamTune.WIDTH * l.screen.height, t)
    // The pull: the gold circle to reach, and the threads that hold the crystal.
    val f = b.finger
    if (b.pulling && f != null) {
        val c = l.pt(b.crystal()) + Offset(b.tugX * l.scale, b.tugY * l.scale)
        val h = l.screen.height / l.scale
        drawGoldCircle(l.pt(b.crystal()), b.goldR(h) * l.scale, b, t, k)
        drawThread(c, l.pt(f), b.v, b.hold, 1f, 1f, t, k)
        drawThread(hand, l.pt(f), b.v, 0f, 0.55f, 0.7f, t, k)
    }
}

private val PATCH_WARM = Color(0xFFFFF0D2)

/** One finished patch's light (GogoBeam.glows): soft round glows only, no hard edges (BANNED FX: no cross sparkles). */
private fun DrawScope.drawPatchLight(l: SceneLayout, g: FloatArray) {
    val a = g[4]
    val tl = l.pt(Pt(g[0], g[1])); val br = l.pt(Pt(g[2], g[3]))
    val cx = (tl.x + br.x) / 2f; val cy = (tl.y + br.y) / 2f
    val rx = (br.x - tl.x) * 0.62f; val ry = (br.y - tl.y) * 0.62f
    val flash = if (a < BeamTune.FLASH_S) 1f - a / BeamTune.FLASH_S else 0f
    val after = (1f - a / BeamTune.GLOW_S).coerceIn(0f, 1f)
    val al = 0.32f * flash + 0.14f * after * after
    if (al > 0.005f) withTransform({ scale(rx / ry, 1f, Offset(cx, cy)) }) {
        drawCircle(Brush.radialGradient(listOf(PATCH_WARM.copy(alpha = al), PATCH_WARM.copy(alpha = al * 0.5f), Color.Transparent), Offset(cx, cy), ry),
            ry, Offset(cx, cy), blendMode = BlendMode.Screen)
    }
    // The band: a slanted row of soft glows that crosses the patch from left to right.
    if (a < BeamTune.BAND_S) {
        val u = a / BeamTune.BAND_S
        val e = u * u * (3f - 2f * u)
        val bx = tl.x - rx * 0.3f + (br.x - tl.x + rx * 0.6f) * e
        val fade = sin(u * PI.toFloat())
        val rr = (br.y - tl.y) * 0.2f
        for (i in 0 until 7) {
            val q = (i - 3) / 3f
            val p = Offset(bx + q * rr * 1.4f, cy + q * (br.y - tl.y) * 0.42f)
            val w = 0.3f * fade * (1f - abs(q) * 0.6f)
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = w), Color.Transparent), p, rr), rr, p, blendMode = BlendMode.Screen)
        }
    }
}

/** The green beam from her hands to [tip], with a soft glow where it lands (from the parked town-beam work, 2026-12-24). */
fun DrawScope.drawGreenBeam(from: Offset, tip: Offset, power: Float, r: Float, width: Float, t: Float) {
    val w = width * (0.75f + 0.25f * power)
    val n = 18; val path = Path(); path.moveTo(from.x, from.y)
    val dx = tip.x - from.x; val dy = tip.y - from.y; val len = hypot(dx, dy).coerceAtLeast(1f); val nx = -dy / len; val ny = dx / len
    for (i in 1..n) {
        val u = i / n.toFloat(); val wob = sin(u * 9f - t * 14f) * w * 0.35f * sin(u * PI.toFloat())
        path.lineTo(from.x + dx * u + nx * wob, from.y + dy * u + ny * wob)
    }
    drawPath(path, BEAM_GREEN.copy(alpha = 0.22f * power), style = Stroke(w * 3.2f, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
    drawPath(path, BEAM_GREEN.copy(alpha = 0.65f * power), style = Stroke(w * 1.3f, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
    drawPath(path, Color(0xFFEFFFF4).copy(alpha = 0.95f * power), style = Stroke(w * 0.45f, cap = StrokeCap.Round))
    val p = 1f + 0.12f * sin(t * 11f)
    drawCircle(Brush.radialGradient(listOf(BEAM_GREEN.copy(alpha = 0.55f * power), Color.Transparent), tip, r * 1.3f * p), r * 1.3f * p, tip, blendMode = BlendMode.Screen)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f * power), Color.Transparent), tip, r * 0.38f * p), r * 0.38f * p, tip)
    drawCircle(Brush.radialGradient(listOf(BEAM_GREEN.copy(alpha = 0.7f * power), Color.Transparent), from, w * 3f), w * 3f, from, blendMode = BlendMode.Screen)
}

/** The gold band around the crystal: get the finger there and keep it there. Its ring fills green as the roots snap. */
private fun DrawScope.drawGoldCircle(c: Offset, inner: Float, b: GogoBeam, t: Float, k: Float) {
    val outer = inner * BeamTune.BAND_OUT / BeamTune.BAND_IN
    val far = b.v >= BeamTune.BAND_OUT; val ok = b.v >= BeamTune.BAND_IN && !far
    val col = if (far) BEAM_RED else BEAM_GOLD
    val pu = 0.5f + 0.5f * sin(t * 7f)
    val mid = (inner + outer) / 2f; val wd = outer - inner
    drawCircle(Color.Black.copy(alpha = 0.28f), mid, c, style = Stroke(wd))
    drawCircle(col.copy(alpha = if (ok) 0.22f + 0.12f * pu else 0.12f), mid, c, style = Stroke(wd), blendMode = BlendMode.Screen)
    drawCircle(col.copy(alpha = 0.9f), inner, c, style = Stroke(3f * k))
    drawCircle(col.copy(alpha = 0.9f), outer, c, style = Stroke(3f * k))
    val full = b.progress
    if (full > 0f) drawArc(BEAM_GREEN.copy(alpha = 0.85f), -90f, 360f * full, false, Offset(c.x - mid, c.y - mid), Size(mid * 2f, mid * 2f),
        style = Stroke(wd * 0.45f, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
    // One dot per root: lit once it has snapped.
    for (i in 0 until BeamTune.ROOTS) {
        val a = -PI.toFloat() / 2f + (i + 0.5f) / BeamTune.ROOTS * 2f * PI.toFloat()
        val p = c + Offset(cos(a), sin(a)) * (outer + 14f * k)
        val done = i < BeamTune.ROOTS - b.roots
        drawCircle(if (done) BEAM_GREEN else Color.Black.copy(alpha = 0.5f), 7f * k, p)
        drawCircle(col.copy(alpha = 0.9f), 7f * k, p, style = Stroke(2f * k))
    }
}

/** A trembling thread of light: green while slack, gold when taut, red when it is about to break. */
private fun DrawScope.drawThread(a: Offset, w: Offset, v: Float, hold: Float, m: Float, al: Float, t: Float, k: Float) {
    val c = if (v < 0.72f) BEAM_GREEN else if (v < 1.6f) BEAM_GOLD else BEAM_RED
    val d = hypot(w.x - a.x, w.y - a.y).coerceAtLeast(1f); val nx = -(w.y - a.y) / d; val ny = (w.x - a.x) / d
    val path = Path()
    for (i in 0..18) {
        val q = i / 18f; val s = sin(q * PI.toFloat())
        val z = s * 5f * k * min(1.4f, v) * sin(t * 90f + q * 14f)
        val sag = s * max(0f, 1f - v * 1.7f) * 40f * k
        val px = a.x + (w.x - a.x) * q + nx * z; val py = a.y + (w.y - a.y) * q + ny * z + sag
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, c.copy(alpha = 0.4f * al), style = Stroke(40f * k * m, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
    drawPath(path, c.copy(alpha = 0.9f * al), style = Stroke(18f * k * m, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
    drawPath(path, Color.White.copy(alpha = al), style = Stroke((9f - min(4f, v * 2f)) * k * m, cap = StrokeCap.Round))
    if (m >= 1f) {
        val ga = (50f + hold * 140f) * k
        drawCircle(Brush.radialGradient(listOf(c.copy(alpha = 0.9f), Color.Transparent), a, ga), ga, a, blendMode = BlendMode.Screen)
        drawCircle(Brush.radialGradient(listOf(c.copy(alpha = 0.9f), Color.Transparent), w, 64f * k), 64f * k, w, blendMode = BlendMode.Screen)
    }
}

/**
 * The pull lesson's pointer (GUIDE RULE): a pulsing ring on the crystal while the finger should go on it, then a ring that
 * slides up to the gold circle while the finger should slide there.
 */
fun DrawScope.drawPullGuide(l: SceneLayout, b: GogoBeam, t: Float) {
    val k = l.screen.height / 860f
    val c = l.pt(b.crystal())
    val h = l.screen.height / l.scale
    val big = b.goldR(h) * l.scale
    fun ring(at: Offset, a: Float) {
        val s = 1f + 0.12f * sin(t * 9f)
        drawCircle(BEAM_GOLD.copy(alpha = a), 46f * k * s, at, style = Stroke(5f * k))
        drawCircle(Color(0xFFFFF2CC).copy(alpha = 0.6f * a), 28f * k, at)
    }
    when (b.teach) {
        "hold", "again" -> ring(c, 1f)
        "drag" -> {
            val d = 1.1f; val u = (t % (d + 0.6f)) / d
            fun at(q: Float): Offset { val e = q * q * (3f - 2f * q); return Offset(c.x + 30f * k * e, c.y - big * 1.39f * e) }
            if (u <= 1f) {
                for (i in 1 until 14) { val q = at((u - i * 0.025f).coerceIn(0f, 1f)); drawCircle(BEAM_GOLD.copy(alpha = 0.5f * (1f - i / 14f)), 14f * k, q) }
                ring(at(u), 1f)
            } else ring(at(1f), (1f - (u - 1f) * d / 0.4f).coerceIn(0f, 1f))
        }
    }
}
