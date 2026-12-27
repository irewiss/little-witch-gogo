package com.littlewitch.gogo

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Gogo dozes off ([PStep.Drowse]) and the player wakes her up ([PStep.Wake]). Raphael's four sleepy portraits (1 awake, 2 half-closed
 * eyes, 3 eyes closed, 4 head dropped) and his sheet of Gogo-shaped soap bubbles (2026-12-27). 1, 2 and 3 share one body, so they swap
 * without a fade. The bubbles are a function of the picture's clock alone: nothing to save, and they stop when the game is paused.
 */
internal object Doze {
    const val AWAKE = "gogo_sleepy_1"; const val HEAVY = "gogo_sleepy_2"; const val CLOSED = "gogo_sleepy_3"; const val ASLEEP = "gogo_sleepy_4"
    val FACES = listOf(AWAKE, HEAVY, CLOSED, ASLEEP)
    val BUBBLES = listOf("round", "hat", "head", "body", "squash", "pop")

    /** The small bubbles, one after the other, and their size (part of the screen's height). */
    private val KINDS = listOf("round" to 0.064f, "hat" to 0.128f, "round" to 0.047f, "head" to 0.164f, "round" to 0.058f, "body" to 0.208f)
    private const val EVERY = 950L
    private const val LIFE = 5200L
    /** The big one, her own head: it squashes on every tap and pops on the last. */
    private const val BIG_AT = 900L
    private const val BIG_GROW = 2400L
    private const val BIG = 0.4f
    const val POP_MS = 420L

    private fun out(t: Float) = 1f - (1f - t.coerceIn(0f, 1f)).pow(3)
    private fun spring(t: Float): Float { val u = t.coerceIn(0f, 1f) - 1f; return 1f + 2.7f * u * u * u + 1.7f * u * u }

    /** Where the bubbles are born: the right side of her hat, for a portrait in the left slot (see slot() in Prologue.kt). */
    private fun DrawScope.birth() = Offset(size.width * 0.25f + size.height * 0.24f, size.height * 0.17f)

    /** [since] = when her head dropped, [popAt] = when they all burst (-1: not yet), [tapAt] = the last tap, [taps] = how many so far. */
    fun DrawScope.drawBubbles(img: Map<String, ImageBitmap>, now: Long, since: Long, popAt: Long, tapAt: Long, taps: Int) {
        if (since < 0 || img.size < BUBBLES.size) return
        val h = size.height; val b0 = birth(); val end = if (popAt >= 0) popAt else now
        fun pop(at: Offset, s: Float, t: Long) {
            val u = (now - t) / POP_MS.toFloat(); if (u < 0f || u >= 1f) return
            one(img.getValue("pop"), at + Offset(0f, u * u * h * 0.02f), s * (0.75f + 0.6f * out(u)), 0f, 1f, 1f, 1f - u * u)
        }
        val n = ((end - since) / EVERY).toInt()
        for (k in max(0, n - ((LIFE + POP_MS) / EVERY).toInt() - 1)..n) {
            val t0 = since + k * EVERY; val (name, z) = KINDS[k % KINDS.size]
            val dies = t0 + LIFE; val stop = if (popAt >= 0) popAt + (n - k) * 45L else Long.MAX_VALUE  // they burst one after the other
            val t = minOf(now, dies, stop); if (t < t0) continue
            val u = (t - t0) / LIFE.toFloat(); val s = h * z * (0.12f + 0.88f * out(u * 2.2f)); val ph = k * 2.4f; val side = k % 3 - 1
            val at = b0 + Offset(
                h * (0.03f + 0.24f * out(u * 1.1f) + 0.11f * u * u + 0.1f * side * u + 0.02f * sin(t / 590f + ph) * (u * 4f).coerceAtMost(1f)),
                h * (0.05f - 0.35f * u + 0.083f * sin(u * 3.1f) + 0.007f * cos(t / 770f + ph)))
            if (t < now) pop(at, s, t) else { val w = 0.035f * sin(now / 192f + ph); one(img.getValue(name), at, s, 4f * sin(now / 667f + ph), 1f + w, 1f - w, 1f) }
        }
        val t1 = since + BIG_AT; if (end < t1) return
        val g = (end - t1) / BIG_GROW.toFloat(); val s = h * BIG * (0.08f + 0.92f * spring(g)) * (1f + 0.07f * taps)
        val x1 = minOf(b0.x + h * 0.5f, size.width - h * 0.24f)
        val at = Offset(b0.x + h * 0.04f + (x1 - b0.x - h * 0.04f) * out(g) + h * 0.014f * sin(end / 1110f), h * (0.21f + 0.08f * out(g)) + h * 0.016f * sin(end / 800f))
        if (popAt >= 0) { pop(at, s, popAt); return }
        val d = (now - tapAt) / 1000f; val soft = taps > 0 && d < 0.7f
        val q = if (soft) sin(d * 22f) * 0.16f * exp(-d * 5f) + 0.06f * exp(-d * 4f) else 0f; val w = 0.03f * sin(now / 192f)
        one(img.getValue(if (soft) "squash" else "head"), at, s, 4f * sin(now / 667f), 1f + w + q, 1f - w - 0.9f * q, 1f)
    }

    /** One bubble, [s] px on its longer side, around [at]. */
    private fun DrawScope.one(im: ImageBitmap, at: Offset, s: Float, turn: Float, sx: Float, sy: Float, a: Float) {
        val k = s / max(im.width, im.height); val w = (im.width * k).roundToInt().coerceAtLeast(1); val h = (im.height * k).roundToInt().coerceAtLeast(1)
        withTransform({ translate(at.x, at.y); rotate(turn, Offset.Zero); scale(sx, sy, Offset.Zero) }) {
            drawImage(im, IntOffset.Zero, IntSize(im.width, im.height), IntOffset(-w / 2, -h / 2), IntSize(w, h), alpha = a.coerceIn(0f, 1f), filterQuality = FilterQuality.Medium)
        }
    }

    /** How far her portrait moves, in parts of the screen's height: her head drops ([since]), a tap nudges it, and she jumps awake ([popAt]). */
    fun nudge(now: Long, since: Long, popAt: Long, tapAt: Long): Offset {
        var x = 0f; var y = 0f
        if (popAt >= 0) { val d = (now - popAt) / 1000f; if (d < 1f) { y -= 0.06f * sin((d / 0.32f).coerceAtMost(1f) * Math.PI.toFloat()); x += 0.009f * sin(d * 40f) * exp(-d * 6f) } }
        else {
            if (since >= 0) { val d = (now - since) / 1000f; y -= 0.035f * exp(-d * 9f) * cos(d * 16f) }
            if (tapAt >= 0) { val d = (now - tapAt) / 1000f; if (d < 0.3f) x += 0.012f * sin(d * 46f) * (1f - d / 0.3f) }
        }
        return Offset(x, y)
    }
}

/**
 * She falls asleep in a conversation when the player stops tapping (Raphael, 2026-12-27: "we need to be very careful where we allow
 * this"). Off by default: only a line followed by a "~" line in gogo.txt allows it, and only DialogueScreen, where her portrait is on
 * screen, reads those. The story scenes of the prologue and Kamon never do it: there she dozes off where the script says so.
 * It needs [WAIT_MS] without a touch while the line is on screen, a player who was there when the talk opened, and [AGAIN_MS] since the
 * last time; the same waking line never plays twice in a row. The first tap only wakes her, she says her waking line, then the line she
 * fell asleep on comes back.
 */
internal class Nap {
    /** NODDING: her eyes close. ASLEEP: bubbles, until a tap. WAKING: they burst. SAID: her waking line is in the box. */
    enum class Phase { NONE, NODDING, ASLEEP, WAKING, SAID }

    var phase by mutableStateOf(Phase.NONE)
    var face by mutableStateOf<String?>(null); private set
    var fadeAt by mutableLongStateOf(0L); private set
    var sleptAt by mutableLongStateOf(-1L); private set
    var popAt by mutableLongStateOf(-1L); private set
    val faces = mutableStateMapOf<String, ImageBitmap>()
    val bubbles = mutableStateMapOf<String, ImageBitmap>()
    /** She has already dozed off, or nearly, on this line. */
    var over = false; private set
    val napping get() = phase == Phase.NODDING || phase == Phase.ASLEEP || phase == Phase.WAKING
    private val opened = SystemClock.uptimeMillis()

    /** Another line: she is awake, and may doze off again if that line allows it. */
    fun reset() { phase = Phase.NONE; over = false; face = null; sleptAt = -1L; popAt = -1L }

    /** Waits for the player to stop tapping, then she falls asleep. Cancelled when anything on the screen changes. */
    suspend fun watch(ctx: Context, wake: String) {
        val p = ctx.getSharedPreferences("nap", Context.MODE_PRIVATE)
        if (over || Touch.last < opened - HERE_MS || p.getString("last", null) == wake) return
        // Only time spent in front of the line counts: no frame comes while the game is in the background.
        var seen = 0L; var before = SystemClock.uptimeMillis()
        while (seen < WAIT_MS) {
            delay(250); withFrameMillis { }
            val t = SystemClock.uptimeMillis(); seen = if (Touch.idleMs() < 400) 0L else seen + (t - before).coerceAtMost(500L); before = t
        }
        if (lastAt != 0L && SystemClock.elapsedRealtime() - lastAt < AGAIN_MS) return
        withContext(Dispatchers.IO) {
            Doze.FACES.associateWith { vnPortrait(ctx, it) } to Doze.BUBBLES.associateWith { vnPortrait(ctx, "bubble_$it") }
        }.let { (f, b) -> f.forEach { (n, im) -> im?.let { faces[n] = it } }; b.forEach { (n, im) -> im?.let { bubbles[n] = it } } }
        if (faces.size < Doze.FACES.size) return
        over = true
        look(Doze.HEAVY, fade = true); phase = Phase.NODDING
        delay(700); look(Doze.AWAKE); delay(420); look(Doze.HEAVY); delay(520); look(Doze.CLOSED); delay(600)
        if (phase != Phase.NODDING) return
        look(Doze.ASLEEP); sleptAt = withFrameMillis { it }; phase = Phase.ASLEEP
        lastAt = SystemClock.elapsedRealtime(); p.edit().putString("last", wake).apply()
        Sfx.play(R.raw.kds_cloth, 0.2f, 0.9f)
    }

    /** A tap anywhere. While her eyes are closing it only keeps her awake. */
    fun tap() { when (phase) { Phase.NODDING -> done(); Phase.ASLEEP -> phase = Phase.WAKING; else -> {} } }

    private var saidAt = 0L
    /** Leftover taps from waking her must not eat the line she says. */
    val justSaid get() = phase == Phase.SAID && clock() - saidAt < 700L

    /** Her usual portrait again. */
    fun done() { fadeAt = clock(); phase = Phase.NONE }

    suspend fun wakeUp() {
        Sfx.play(R.raw.kds_cloth, 0.3f, 1.15f); delay(120)
        look(Doze.AWAKE); popAt = withFrameMillis { it }
        Sfx.play(R.raw.kds_bubble_pop, 0.55f); delay(110); Sfx.play(R.raw.kds_bubble_pop, 0.3f, 1.35f); delay(120); Sfx.play(R.raw.kds_bubble_pop, 0.22f, 1.6f)
        delay(620); sleptAt = -1L; popAt = -1L; saidAt = clock(); phase = Phase.SAID
    }

    private fun look(name: String, fade: Boolean = false) { face = name; if (fade) fadeAt = clock() }
    /** The frame clock's time (withFrameMillis) runs on the same base as this one. */
    private fun clock() = System.nanoTime() / 1_000_000L

    companion object {
        const val WAIT_MS = 45_000L
        /** The phone was in the player's hands at most this long before the talk opened: after a Study it may still lie on the table. */
        const val HERE_MS = 15_000L
        const val AGAIN_MS = 10 * 60_000L
        private var lastAt = 0L
    }
}
