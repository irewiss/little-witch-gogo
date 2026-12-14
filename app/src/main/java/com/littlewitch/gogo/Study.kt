package com.littlewitch.gogo

import android.content.Context
import android.os.SystemClock

/**
 * A Study session (concept v3): the player picks 5, 15, 30, 45 or 60 minutes (1 in the tutorial) and puts the phone
 * down with the game open. Time counts only while the game is on screen. Leaving it pauses the session after a
 * 10-second grace; the player resumes any time, nothing expires, nothing is lost. A session finished with no pause
 * earns a sticker. Touching Gogo never breaks it.
 */
object Study {
    val CHOICES = listOf(5, 15, 30, 45, 60)
    const val GRACE_MS = 10_000L

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("gogo_v3_study", Context.MODE_PRIVATE)

    enum class State { NONE, RUNNING, PAUSED, DONE }

    data class Session(val minutes: Int, val elapsedMs: Long, val state: State, val unbroken: Boolean) {
        val totalMs: Long get() = minutes * 60_000L
        val leftMs: Long get() = (totalMs - elapsedMs).coerceAtLeast(0)
        val frac: Float get() = (elapsedMs.toFloat() / totalMs).coerceIn(0f, 1f)
        val minutesDone: Int get() = (elapsedMs / 60_000L).toInt()
    }

    fun get(ctx: Context): Session {
        val p = prefs(ctx)
        val st = State.entries.getOrNull(p.getInt("state", 0)) ?: State.NONE
        return Session(p.getInt("minutes", 0), p.getLong("elapsed", 0), st, p.getBoolean("unbroken", true))
    }

    private fun put(ctx: Context, s: Session) = prefs(ctx).edit().putInt("minutes", s.minutes).putLong("elapsed", s.elapsedMs)
        .putInt("state", s.state.ordinal).putBoolean("unbroken", s.unbroken).apply()

    fun start(ctx: Context, minutes: Int) = put(ctx, Session(minutes, 0, State.RUNNING, true))

    /** Adds time while the game is on screen. Returns the session (DONE when the time is up). */
    fun tick(ctx: Context, ms: Long): Session {
        val s = get(ctx)
        if (s.state != State.RUNNING) return s
        val e = s.elapsedMs + ms
        val n = if (e >= s.totalMs) s.copy(elapsedMs = s.totalMs, state = State.DONE) else s.copy(elapsedMs = e)
        put(ctx, n)
        return n
    }

    // ---- Leaving the game.
    @Volatile private var leftAt = 0L
    fun onLeave() { leftAt = SystemClock.elapsedRealtime() }

    /** Back on screen: up to 10 s away counts as study; longer pauses the session (no sticker). */
    fun onReturn(ctx: Context) {
        val s = get(ctx)
        if (s.state != State.RUNNING || leftAt == 0L) { leftAt = 0L; return }
        val away = SystemClock.elapsedRealtime() - leftAt
        leftAt = 0L
        if (away <= GRACE_MS) tick(ctx, away)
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
