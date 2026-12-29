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
    /** While the crystal turns she comes this close to it, and stops this far beside it (ash: 230, 170). */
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

    // ---- The red crystal on the circle (it comes out by drawing circles around it: CrystalTurn.kt)
    /** The camera moves in this much as the roots snap (ash: 0.12). */
    const val PUSH_IN = 0.12f
    /** The world stops for a moment when it comes out (ash: 0.28 s), and for each root (0.05 s). */
    const val POP_FREEZE = 0.28f
    const val ROOT_FREEZE = 0.05f

    // ---- Sound (Raphael's BEAM SOUND RULE, 2026-12-25: the E flat bowl for small things; ash, dust and this crystal are small)
    const val BOWL = 0.6f
    /** The bowl's wobble, from calm to just before the crystal comes out (ash: 2 to 10 a second). */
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
 * finger lifts; the last bits glow and pull the beam; circles drawn around the red crystal
 * unscrew it, the way the ash scene teaches it (CrystalTurn.kt). Positions are painting pixels; the finger is kept in
 * screen pixels so an edge slide moves the aim.
 */
class GogoBeam(val place: Place) {
    enum class Ev { CLEANED, POP }

    // ---- Gogo
    /** Her feet's x (painting pixels). */
    var x by mutableFloatStateOf(place.gogoFeet.x)
    /** -1 walking left, 1 right, 0 standing. */
    var walk by mutableIntStateOf(0)
    /** Milliseconds into her walk cycle (it runs faster when she hurries). */
    var walkMs = 0f
    /** After the crystal: she walks back to the middle of the circle. */
    var home = false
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
    val turn = CrystalTurn()
    var popped = false
    private var loose = false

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
    val fingerDown get() = aimS != null || turn.held
    val lit get() = power > 0.02f || turn.held

    /** The crystal's middle (painting pixels). */
    fun crystal(): Pt = Clean.crystal(place)

    // ---------------------------------------------------------------------------------------------- the finger

    fun down(o: Offset, l: SceneLayout) {
        if (popped) return
        if (loose && turn.down(Pt(l.ix(o.x), l.iy(o.y)), Clean.path(l))) { aimS = null; linger = 0f; return }
        aimS = o; tip = null; linger = 0f; goal = null; lift = true; busy = true; trail.clear()
        // The light is there on the first frame (research 2026-12-25), then grows to full in BeamTune.POWER_UP.
        power = max(power, BeamTune.POWER_START)
    }

    fun move(o: Offset, l: SceneLayout) {
        if (popped) return
        // A finger that starts on the gold path fires the beam first; a quarter turn later it holds the crystal.
        if (loose) turn.move(Pt(l.ix(o.x), l.iy(o.y)), Clean.path(l))
        if (turn.held) { aimS = null; linger = 0f; lift = true; busy = false }
        else if (aimS != null) { aimS = o; if (trail.size < 64) trail += o }
    }

    fun up(l: SceneLayout) {
        val held = turn.held
        turn.up()
        if (held) return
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
        loose = wipe.loose
        push += ((if (turn.held) turn.progress else 0f) - push) * (1f - exp(-6f * dt))
        tickT += dt; chimeT += dt
        // The world stops for a beat when a root snaps or the crystal comes out (hit stop); the sound goes on.
        if (freeze > 0f) { freeze -= dt; sound(dt, ctx, soundK, frac); return }
        stepBits(dt, h)
        stepPatches(dt, wipe, ev)
        if (linger > 0f) linger -= dt
        if (lift) { lift = false; wipe.lift(); lastDab = null }

        val aimP = aimS?.let { Pt(l.ix(it.x), l.iy(it.y)) }
        val target = when { turn.held -> null; aimP != null -> aimP; linger > 0f -> last; else -> null }
        val on = active && target != null
        power = (power + if (on) dt / BeamTune.POWER_UP else -dt / BeamTune.POWER_DOWN).coerceIn(0f, 1f)
        if (!on && lastDab != null) { wipe.lift(); lastDab = null }
        if (power <= 0f) tip = null

        walkStep(dt, h, active, target?.x ?: goal)

        // The camera holds still while the finger is down; near a side the view slides along.
        val fs = aimS
        if (fs != null && active && !turn.held) {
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

        if (active) turnStep(dt, h, ctx, ev)
        sound(dt, ctx, soundK, frac)
    }

    /** She walks by herself to stand beside the light, faster the farther it is; never past her walking range. */
    private fun walkStep(dt: Float, h: Float, active: Boolean, tx: Float?) {
        val lo = place.gogoFeet.x - place.walkRange; val hi = place.gogoFeet.x + place.walkRange
        var dest: Float? = null
        if (home) dest = place.gogoFeet.x
        else if (turn.held) {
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

    /** The crystal turns under the finger: a tick for every 30 degrees, a snap, a shake and stone for each root, then it is out. */
    private fun turnStep(dt: Float, h: Float, ctx: Context, ev: (Ev) -> Unit) {
        turn.step(dt, loose) { e ->
            val c = crystal()
            when (e) {
                CrystalTurn.Ev.GRAB -> Haptic.buzz(ctx, 12)
                CrystalTurn.Ev.CLICK -> Haptic.tick(ctx, 9L, 0.6f)
                CrystalTurn.Ev.ROOT -> {
                    Sfx.play(R.raw.kds_ice, BeamTune.ICE, rnd(0.94f, 1.08f))
                    Sfx.play(R.raw.stone_short, 0.6f, 0.85f + 0.35f * turn.progress)
                    freeze = BeamTune.ROOT_FREEZE; shakeTo(12f); Haptic.buzz(ctx, 22)
                    burst(Pt(c.x, c.y + place.height * 0.02f), 9, 0.23f * h, intArrayOf(0, 0, 4), h, -0.1f * h)
                }
                CrystalTurn.Ev.OUT -> pop(h, ctx, ev)
            }
        }
        if (turn.held && turn.still <= 0f) shakeTo(2.5f)
    }

    private fun pop(h: Float, ctx: Context, ev: (Ev) -> Unit) {
        val c = crystal()
        popped = true; aimS = null; busy = false
        freeze = BeamTune.POP_FREEZE; flash = 0.42f
        Sfx.play(R.raw.kds_shatter, BeamTune.SHATTER)
        Haptic.buzz(ctx, 40, 30, 140)
        shakeTo(46f)
        burst(c, 46, 1.05f * h, intArrayOf(4), h, -0.19f * h)
        burst(c, 40, 0.88f * h, intArrayOf(1, 2, 3), h)
        ev(Ev.POP)
    }

    private fun shakeTo(a: Float) { shake = min(26f, max(shake, a * 0.55f)) }

    /**
     * Raphael's bowl under the beam: it fades in with the light and out after it; its wobble gets faster and deeper as the
     * crystal is about to come loose and while it turns (2 to 10 a second; the note never changes), with a light buzz on
     * each wobble once it speeds up. No coded notes under her magic (his rule).
     */
    private fun sound(dt: Float, ctx: Context, soundK: Float, frac: Float) {
        val live = (power > 0f || turn.held) && !popped
        var u = 0f
        if (turn.held) u = 0.55f + 0.45f * turn.progress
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

/**
 * Everything of the beam over the scene: the glowing leftovers, the flakes and sparks, the green beam from her hands to
 * where it lands, and around a loose crystal the gold path and the threads to the finger. Round glows only (BANNED FX).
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
    // The gold path around the crystal, its pointer, and her threads of light while it turns.
    if (wipe.loose && !b.popped) {
        drawTurnPath(l, Clean.path(l), b.turn, t)
        drawTurnThreads(l, l.pt(b.crystal()) + b.turn.lean(b.place.height * 0.045f) * l.scale, hand, b.turn, t)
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
