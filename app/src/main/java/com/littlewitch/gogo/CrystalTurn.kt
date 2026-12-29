package com.littlewitch.gogo

import android.content.Context
import androidx.compose.runtime.getValue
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
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin

/** Every number of the circling gesture in one place. The values come from Kamon's cleaning (assets/ash/js/game.js, turn). */
object TurnTune {
    const val ROOTS = 3
    /** Full turns of the finger for one root to snap. */
    const val TURNS = 0.8f
    /** The gold path's middle, as a share of the view's height; never closer to the crystal than PATH_S times its size. */
    const val PATH_R = 0.18f
    const val PATH_S = 1.39f
    /** The path's inner and outer edge, as shares of its middle. */
    const val INNER = 0.72f
    const val OUTER = 1.28f
    /** A finger that goes down this close to the crystal (share of the path's middle) holds it at once... */
    const val GRAB = 0.62f
    /** ...and one that starts farther out, up to here, holds it after this much of a turn around it. */
    const val REACH = 1.55f
    const val ORBIT = 0.25f
    /** Not before the crystal has been in sight this long: rubbing the last cover off must not start it before the hint is read. */
    const val ARM_S = 1.1f
    /** The fastest turning that counts (radians a second), and the slowest that is a turn at all. */
    const val FASTEST = 13f
    const val SLOWEST = 0.7f
    /** A finger that only stays on the path still gets there: turns a second. */
    const val STAY = 0.11f
    /** After this long without turning, the pointer shows the way again. */
    const val STILL_S = 1.2f
}

/** Where the finger goes around a crystal: the middle of the gold path, in painting pixels. [squash]: 1 round, less = an oval. */
class TurnPath(val c: Pt, val r: Float, val squash: Float) {
    companion object {
        /** Around a crystal whose middle is [c] and whose size (middle to tip) is [s]. [zoom]: how much closer the view is. Near
         *  the bottom of the screen it flattens into an oval, so the finger never has to leave the screen. */
        fun around(l: SceneLayout, c: Pt, s: Float, zoom: Float = 1f): TurnPath {
            val h = l.screen.height / l.scale
            val r = max(TurnTune.PATH_R * h / zoom, s * TurnTune.PATH_S)
            if (zoom != 1f) return TurnPath(c, r, 1f)   // a small circle comes to the middle of the screen: room on every side
            val out = r * TurnTune.OUTER
            val low = l.iy(l.screen.height) - 0.015f * h
            val y = min(c.y, max(c.y - 0.25f * r, low - out))
            return TurnPath(Pt(c.x, y), r, ((low - y) / out).coerceIn(0.45f, 1f))
        }
    }
}

/**
 * EVERY red crystal comes out of the ground by drawing circles around it (Raphael, 2026-12-29: "I wanna make the screwed crystal
 * mechanic the base mechanic of every crystal you have to remove from the ground"). One class for the whole app: Kamon's places
 * (GogoBeam.kt), the towns (Clean.kt) and their small circles (SmallCircle.kt). Kamon's first cleaning has its own copy in
 * assets/ash/js/game.js. Either way round works, letting go keeps what is done, and a finger that only stays on the path still
 * gets there, slowly.
 */
class CrystalTurn(private val turns: Float = TurnTune.TURNS) {
    enum class Ev { GRAB, CLICK, ROOT, OUT }

    /** The finger holds it. */
    var held by mutableStateOf(false)
        private set
    /** What the hint says: look (nobody touches it), start (held, not turning yet), go (it turns), again (let go too early). */
    var say by mutableStateOf("look")
        private set
    var out = false
        private set
    /** Turns done so far, whichever way round, and the crystal's own angle (radians). */
    private var done = 0f
    var ang = 0f
        private set
    /** Which way it turns (1 or -1), how fast (radians a second) and for how long it hasn't moved. */
    var dir = 1f
        private set
    var speed = 0f
        private set
    var still = 0f
        private set
    /** The finger: its angle on the path, its distance (1 = on the path's middle), and where it is in painting pixels. */
    var at = 0f
        private set
    var v = 0f
        private set
    var finger: Pt? = null
        private set
    /** Seconds the finger has held it, for the path's fade-in. */
    var heldT = 0f
        private set
    /** It rattles when a root snaps (1, then fades). */
    var wob = 0f
    private var sum = 0f
    private var acc = 0f
    private var moved = 0f
    private var fresh = true
    private var click = 0f
    private var armed = 0f
    private var tried = false
    private var sayT = 9f

    val roots get() = TurnTune.ROOTS - snapped
    private var snapped = 0
    val progress get() = (done / (turns * TurnTune.ROOTS)).coerceIn(0f, 1f)

    /** Is this touch meant for the crystal? */
    fun near(p: Pt, path: TurnPath) = dist(p, path) < TurnTune.REACH
    private fun dist(p: Pt, path: TurnPath) = hypot(p.x - path.c.x, (p.y - path.c.y) / path.squash) / path.r

    /** The finger goes down. True when it holds the crystal at once. */
    fun down(p: Pt, path: TurnPath): Boolean {
        if (out) return false
        fresh = true; acc = 0f; moved = 0f; sum = 0f; still = 0f; heldT = 0f
        if (dist(p, path) < TurnTune.GRAB) held = true
        move(p, path)
        return held
    }

    /** The finger moves: called for every touch point. Around a crystal nobody holds yet, a quarter turn is enough to hold it. */
    fun move(p: Pt, path: TurnPath) {
        if (out) return
        finger = p
        v = dist(p, path)
        val a = atan2((p.y - path.c.y) / path.squash, p.x - path.c.x)
        // Too close to the middle to tell which way it turns.
        val d = if (fresh || v < 0.22f) 0f else atan2(sin(a - at), cos(a - at))
        fresh = false; at = a
        if (held) { moved += d; return }
        if (v > TurnTune.REACH || armed < TurnTune.ARM_S) { acc = 0f; return }
        acc += d
        if (abs(acc) > TurnTune.ORBIT * TAU) { held = true; sum = abs(acc); dir = sign(acc); acc = 0f; still = 0f; heldT = 0f }
    }

    /** The finger is gone. */
    fun up() {
        if (held && (sum > 1f || done > 0f)) tried = true
        held = false; finger = null; fresh = true; acc = 0f; moved = 0f; sum = 0f; still = 0f; speed = 0f
    }

    /** One frame. [loose]: the crystal is in sight and can be taken. */
    fun step(dt: Float, loose: Boolean, ev: (Ev) -> Unit) {
        if (dt <= 0f || out) return
        wob *= exp(-6f * dt)
        if (!loose) { armed = 0f; return }
        armed += dt
        if (held) {
            if (heldT == 0f) ev(Ev.GRAB)
            heldT += dt
            speed += (moved / dt - speed) * (1f - exp(-11f * dt))
            sum += abs(moved); moved = 0f
            val sp = min(abs(speed), TurnTune.FASTEST)
            val on = sp > TurnTune.SLOWEST
            if (on) { dir = sign(speed); still = 0f; ang += dir * sp * dt } else still += dt
            done += if (on) sp * dt / TAU else if (v > 0.5f && v < TurnTune.REACH) TurnTune.STAY * dt else 0f
            if (on) { click += sp * dt; if (click > TAU / 12f) { click %= TAU / 12f; ev(Ev.CLICK) } }
            if (done >= turns * (snapped + 1)) {
                snapped++; wob = 1f
                ev(Ev.ROOT)
                if (snapped >= TurnTune.ROOTS) { out = true; held = false; finger = null; speed = 0f; ev(Ev.OUT); return }
            }
        } else acc *= exp(-0.5f * dt)
        // The words follow the finger; they change at most every 0.22 s.
        val s = when {
            !held -> if (tried) "again" else "look"
            sum > 1f && still < 0.8f -> "go"
            else -> "start"
        }
        sayT += dt
        if (s != say && sayT > 0.22f) { say = s; sayT = 0f }
    }

    /** How the crystal of size [s] leans while it turns and how far it is out already. */
    fun lean(s: Float) = Offset(cos(ang) * 0.06f * s * (if (heldT > 0f) 1f else 0f), sin(ang) * 0.03f * s - 0.55f * s * progress)
    /** Its width as it turns around itself. */
    val squeeze get() = 0.72f + 0.28f * abs(cos(ang))
    /** The pointer shows the way when nobody turns it. */
    val guide get() = !out && (!held || still > TurnTune.STILL_S)

    companion object {
        private const val TAU = 2f * PI.toFloat()

        /** The two hint lines (checked by the adversary thread, 2026-12-29). [magic]: it sits on a town's magic circle, so the words
         *  keep the two kinds of circles apart. */
        fun words(say: String, magic: Boolean): Pair<String, String> = when (say) {
            "start" -> "Good! Don't let go!" to "→ Draw **circles** around the crystal."
            "go" -> "It's **turning**!" to "→ Keep drawing **circles** until it comes out."
            "again" -> "It's not out yet!" to "→ Draw more **circles** around it."
            else -> if (magic) "A **red crystal** blocks the **magic circle**!" to "→ Draw **circles** around the crystal."
                else "A **red crystal** blocks the **Ley Line** here!" to "→ Draw **circles** around it."
        }
    }
}

/** Stone sliding on stone while a crystal turns: Raphael's loop, as loud as the finger is fast (StoneLine in Sfx.kt). */
class TurnSound(ctx: Context) {
    private val stone = StoneLine(ctx)
    fun step(dt: Float, turn: CrystalTurn?) = stone.step(dt, if (turn != null && turn.held) (abs(turn.speed) / 9f).coerceAtMost(1f) * StoneLine.FAST_DP else 0f)
    fun stop() = stone.stop()
}

// -------------------------------------------------------------------------------------------------- drawing

private val PATH_GOLD = Color(0xFFFFD45A)
private val PATH_GREEN = Color(0xFF5DFFB0)

/**
 * The gold path. Nobody holds the crystal: a clear line with a pointer that runs around it (GUIDE RULE). Held: the whole band,
 * chevrons ahead of the finger, a dot for each root, and green light that fills it as the roots snap. [zoom]: as in [TurnPath].
 */
fun DrawScope.drawTurnPath(l: SceneLayout, p: TurnPath, turn: CrystalTurn, t: Float, zoom: Float = 1f) {
    if (turn.out) return
    val k = l.screen.height / 620f / zoom
    val c = l.pt(p.c); val r = p.r * l.scale
    val inner = r * TurnTune.INNER; val outer = r * TurnTune.OUTER; val wd = outer - inner
    val tau = 2f * PI.toFloat()
    fun on(a: Float, rr: Float) = c + Offset(cos(a) * rr, sin(a) * rr)
    withTransform({ scale(1f, p.squash, pivot = c) }) {
        if (turn.held) {
            val show = min(1f, turn.heldT * 5f)
            drawCircle(Color.Black.copy(alpha = 0.3f * show), r, c, style = Stroke(wd))
            drawCircle(PATH_GOLD.copy(alpha = 0.16f * show), r, c, style = Stroke(wd), blendMode = BlendMode.Screen)
            for (q in floatArrayOf(inner, outer)) drawCircle(PATH_GOLD.copy(alpha = 0.9f * show), q, c, style = Stroke(3f * k))
            if (turn.progress > 0.01f) {
                val box = Offset(c.x - r, c.y - r); val size = Size(r * 2f, r * 2f); val sweep = 360f * turn.progress
                drawArc(PATH_GREEN.copy(alpha = 0.5f * show), -90f, sweep, false, box, size, style = Stroke(wd * 0.6f, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
                drawArc(Color.White.copy(alpha = 0.4f * show), -90f, sweep, false, box, size, style = Stroke(wd * 0.14f, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
            }
            for (i in 0 until TurnTune.ROOTS) {
                val o = on(-PI.toFloat() / 2f + i / TurnTune.ROOTS.toFloat() * tau, r)
                drawCircle(PATH_GOLD.copy(alpha = show), 5f * k, o)
            }
            // Which way it turns: small chevrons that run ahead of the finger.
            val from = if (turn.v > 0.3f) turn.at else -PI.toFloat() / 2f
            for (i in 0 until 4) {
                val a = from + turn.dir * (0.5f + i * 0.34f + (t * 0.5f % 0.34f))
                val w = 0.075f; val half = wd * 0.16f
                val path = Path()
                on(a - turn.dir * w, r - half).let { path.moveTo(it.x, it.y) }
                on(a, r).let { path.lineTo(it.x, it.y) }
                on(a - turn.dir * w, r + half).let { path.lineTo(it.x, it.y) }
                drawPath(path, PATH_GOLD.copy(alpha = show * (1f - i * 0.22f)), style = Stroke(5f * k, cap = StrokeCap.Round))
            }
        } else {
            drawCircle(Color.Black.copy(alpha = 0.35f), r, c, style = Stroke(16f * k))
            drawCircle(PATH_GOLD.copy(alpha = 0.85f), r, c, style = Stroke(4f * k))
        }
    }
    if (!turn.guide) return
    // The pointer: one round in 1.5 s, a short rest, and again.
    val u = (t % 2.1f) / 1.5f
    fun way(q: Float): Offset { val a = -PI.toFloat() / 2f + q.coerceIn(0f, 1f) * tau; return c + Offset(cos(a) * r, sin(a) * r * p.squash) }
    if (u <= 1f) for (i in 1 until 14) drawCircle(PATH_GOLD.copy(alpha = 0.5f * (1f - i / 14f)), 10f * k, way(u - i * 0.02f))
    val al = if (u <= 1f) 1f else (1f - (u - 1f) * 1.5f / 0.4f).coerceIn(0f, 1f)
    val s = 1f + 0.12f * sin(t * 9f)
    drawCircle(PATH_GOLD.copy(alpha = al), 33f * k * s, way(u), style = Stroke(4f * k))
    drawCircle(Color(0xFFFFF2CC).copy(alpha = 0.6f * al), 20f * k, way(u))
}

/** Gogo's magic while the crystal turns: a thread of light from her hands to the finger, and one from the finger to the crystal. */
fun DrawScope.drawTurnThreads(l: SceneLayout, crystal: Offset, hand: Offset, turn: CrystalTurn, t: Float, zoom: Float = 1f) {
    val f = turn.finger ?: return
    if (!turn.held) return
    val k = l.screen.height / 620f / zoom
    val v = min(1.3f, turn.v)
    drawThread(crystal, l.pt(f), v, turn.progress * 0.3f, 1f, 1f, t, k)
    drawThread(hand, l.pt(f), v, 0f, 0.55f, 0.7f, t, k)
}

/** A trembling thread of light: green while the finger is near the crystal, gold once it is on the path. */
private fun DrawScope.drawThread(a: Offset, w: Offset, v: Float, hold: Float, m: Float, al: Float, t: Float, k: Float) {
    val c = if (v < 0.72f) PATH_GREEN else PATH_GOLD
    val d = hypot(w.x - a.x, w.y - a.y).coerceAtLeast(1f); val nx = -(w.y - a.y) / d; val ny = (w.x - a.x) / d
    val path = Path()
    for (i in 0..18) {
        val q = i / 18f; val s = sin(q * PI.toFloat())
        val z = s * 5f * k * v * sin(t * 90f + q * 14f)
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

/** The red roots that hold a place's crystal in the floor: one goes with each snap. */
fun DrawScope.drawCrystalRoots(l: SceneLayout, roots: Int, t: Float) {
    if (roots <= 0) return
    val c = l.pt(Clean.crystalAt(l.place))
    val s = l.place.height * 0.045f * l.scale
    for (i in 0 until roots) {
        val a0 = 0.35f + i * 1.05f
        val path = Path(); path.moveTo(c.x, c.y - s * 0.2f)
        var px = c.x; var py = c.y - s * 0.2f
        for (j in 1..5) {
            val a = a0 + sin(j * 3.7f + i) * 0.5f
            px += cos(a) * s * 0.42f * (if (i % 2 == 0) 1f else -1f); py += abs(sin(a)) * s * 0.16f + s * 0.04f
            path.lineTo(px + sin(t * 3f + j + i) * s * 0.03f, py)
        }
        drawPath(path, Color(0xFFFF4B5C).copy(alpha = 0.35f), style = Stroke(s * 0.22f, cap = StrokeCap.Round))
        drawPath(path, Color(0xFFFFD6DC).copy(alpha = 0.85f), style = Stroke(s * 0.07f, cap = StrokeCap.Round))
    }
}
