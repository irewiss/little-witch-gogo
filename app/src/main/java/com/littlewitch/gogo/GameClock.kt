package com.littlewitch.gogo

import android.content.Context
import android.content.SharedPreferences

/**
 * The game's "now" for daily resets and saved times. It never goes backward: setting the phone's clock back holds the
 * game at the latest time it has seen, so going back a day and forward again can't hand out the same day's rewards twice.
 * A jump back of more than 3 days is taken as a wrong clock that was fixed, and the game follows it.
 * Animations and timers on screen keep using the real clock; time spent with the app open uses the uptime clock.
 */
object GameClock {
    private const val TRUST_BACK_MS = 3 * 86_400_000L
    @Volatile private var high = 0L
    @Volatile private var savedAt = 0L
    @Volatile private var prefs: SharedPreferences? = null

    fun init(ctx: Context) {
        if (prefs != null) return
        val p = ctx.applicationContext.getSharedPreferences("gogo_clock", Context.MODE_PRIVATE)
        high = maxOf(high, p.getLong("high", 0L))
        prefs = p
    }

    fun now(): Long {
        val wall = System.currentTimeMillis()
        val h = high
        if (wall >= h || h - wall > TRUST_BACK_MS) {
            high = wall
            if (kotlin.math.abs(wall - savedAt) > 60_000L) {
                savedAt = wall
                prefs?.edit()?.putLong("high", wall)?.apply()
            }
            return wall
        }
        return h
    }
}
