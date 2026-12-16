package com.littlewitch.gogo

import android.content.Context

/**
 * A Study session (concept v3): the player picks 5, 15, 30, 45 or 60 minutes (30 seconds in the tutorial) and puts the phone
 * down with the game open. Time counts only while the game is on screen. Leaving it pauses the session after a
 * 10-second grace; the player resumes any time, nothing expires, nothing is lost. A session finished with no pause
 * earns a sticker. Touching Gogo never breaks it.
 */
object Study {
    val CHOICES = listOf(5, 15, 30, 45, 60)
    const val GRACE_MS = 10_000L

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("gogo_v3_study", Context.MODE_PRIVATE)

    enum class State { NONE, RUNNING, PAUSED, DONE }

    /** [auto]: Gogo started it herself after 15 s without a touch (Raphael, 2026-12-15). Open-ended up to
     *  [AUTO_CAP_S]; any touch ends it; it keeps counting while the phone is locked with the game open. */
    data class Session(val seconds: Int, val elapsedMs: Long, val state: State, val unbroken: Boolean, val auto: Boolean = false) {
        val totalMs: Long get() = seconds * 1_000L
        val leftMs: Long get() = (totalMs - elapsedMs).coerceAtLeast(0)
        val frac: Float get() = (elapsedMs.toFloat() / totalMs).coerceIn(0f, 1f)
        val minutesDone: Int get() = (elapsedMs / 60_000L).toInt()
    }

    fun get(ctx: Context): Session {
        val p = prefs(ctx)
        val st = State.entries.getOrNull(p.getInt("state", 0)) ?: State.NONE
        return Session(p.getInt("seconds", 0), p.getLong("elapsed", 0), st, p.getBoolean("unbroken", true), p.getBoolean("auto", false))
    }

    private fun put(ctx: Context, s: Session) = prefs(ctx).edit().putInt("seconds", s.seconds).putLong("elapsed", s.elapsedMs)
        .putInt("state", s.state.ordinal).putBoolean("unbroken", s.unbroken).putBoolean("auto", s.auto).apply()

    fun start(ctx: Context, seconds: Int) = put(ctx, Session(seconds, 0, State.RUNNING, true))

    /** No touch for this long starts Study even if the phone still moves (held in a hand). */
    const val AUTO_AFTER_MS = 15_000L
    /** Phone lying still and untouched for this long starts Study (Raphael, 2026-12-15: 2-3 s). */
    const val STILL_AFTER_MS = 2_500L
    /** The tutorial starts as soon as it can: 1 s still and untouched, or 6 s untouched. */
    const val TUT_STILL_MS = 800L
    const val TUT_NO_TOUCH_MS = 6_000L
    const val AUTO_CAP_S = 60 * 60
    /** Sticker milestones for an unbroken auto session, in minutes (the timed sessions' lengths). */
    val AUTO_MILESTONES = listOf(15, 30, 45, 60)

    fun startAuto(ctx: Context) = put(ctx, Session(AUTO_CAP_S, 0, State.RUNNING, true, auto = true))

    /** A touch (or leaving the game) ends an auto session: under a minute it counts for nothing. */
    fun endAuto(ctx: Context) {
        val s = get(ctx)
        if (!s.auto || s.state != State.RUNNING) return
        if (s.elapsedMs < 60_000L) clear(ctx) else put(ctx, s.copy(state = State.DONE))
    }

    /** Gogo's own Study has filled the magic circle of the place she studies in: it ends there, even under a minute,
     *  so the circle the bar showed as full really wakes (review 2026-12-16: a touch at 40 s used to lose it all). */
    fun finishAuto(ctx: Context) {
        val s = get(ctx)
        if (s.auto && s.state == State.RUNNING) put(ctx, s.copy(state = State.DONE))
    }

    /** Adds time while the game is on screen. Returns the session (DONE when the time is up). */
    fun tick(ctx: Context, ms: Long): Session {
        val s = get(ctx)
        if (s.state != State.RUNNING) return s
        val e = s.elapsedMs + ms
        val n = if (e >= s.totalMs) s.copy(elapsedMs = s.totalMs, state = State.DONE) else s.copy(elapsedMs = e)
        put(ctx, n)
        return n
    }

    // ---- Leaving the game. The time is saved, so a session also pauses when Android closes the game while away.
    fun onLeave(ctx: Context) {
        if (get(ctx).state != State.RUNNING) return
        // The screen turning off is not leaving: the session goes on (Raphael, 2026-12-14). Only switching away pauses it.
        val screenOn = (ctx.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager).isInteractive
        if (get(ctx).auto && screenOn) { endAuto(ctx); return }
        prefs(ctx).edit().putLong(if (screenOn) "leftAt" else "screenOffAt", System.currentTimeMillis()).apply()
    }

    /** Back on screen: up to 10 s away counts as study; longer pauses the session (no sticker). */
    fun onReturn(ctx: Context) {
        val p = prefs(ctx)
        val leftAt = p.getLong("leftAt", 0L)
        val offAt = p.getLong("screenOffAt", 0L)
        p.edit().remove("leftAt").remove("screenOffAt").apply()
        val s = get(ctx)
        if (s.state != State.RUNNING) return
        if (offAt > 0L) { tick(ctx, (System.currentTimeMillis() - offAt).coerceAtLeast(0)); return }
        // No saved time but still running: the game was closed without a pause (rare). Treat it as a long absence.
        val away = if (leftAt == 0L) Long.MAX_VALUE else System.currentTimeMillis() - leftAt
        if (away in 0..GRACE_MS) tick(ctx, away)
        else put(ctx, s.copy(state = State.PAUSED, unbroken = false))
    }

    fun pause(ctx: Context) { val s = get(ctx); if (s.state == State.RUNNING) put(ctx, s.copy(state = State.PAUSED, unbroken = false)) }
    fun resume(ctx: Context) { val s = get(ctx); if (s.state == State.PAUSED) put(ctx, s.copy(state = State.RUNNING)) }

    /** Stop early: the minutes done still count (no sticker). The session ends as DONE so the check-in shows it. */
    fun stop(ctx: Context) {
        val s = get(ctx)
        if (s.state == State.RUNNING || s.state == State.PAUSED) put(ctx, s.copy(state = State.DONE, unbroken = false))
    }

    /** The check-in showed it. */
    fun clear(ctx: Context) = prefs(ctx).edit().clear().apply()

    /** Test tool: the running session ends now. */
    fun finishNow(ctx: Context) { val s = get(ctx); if (s.state == State.RUNNING) put(ctx, s.copy(elapsedMs = s.totalMs, state = State.DONE)) }
}
