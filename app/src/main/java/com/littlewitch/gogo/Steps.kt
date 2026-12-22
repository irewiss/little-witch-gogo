package com.littlewitch.gogo

import android.content.Context

/**
 * The step ledger. Steps come from Health Connect (per day, even while the game is closed) and the phone's step
 * counter (live, as a fallback). The larger of the two counts for each day, so no step counts twice.
 * Steps not yet shown in a check-in wait in [pending]; those walked on day one also in [pendingDayOne] (they count x3).
 * Wheelchair pushes count: Health Connect stores them as steps on most phones.
 */
object Steps {
    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("gogo_v3_steps", Context.MODE_PRIVATE)

    fun today(ctx: Context): Long = prefs(ctx).let { if (it.getString("day", null) == dayKey()) it.getLong("today", 0) else 0L }
    fun pending(ctx: Context): Long = prefs(ctx).getLong("pending", 0)
    fun pendingDayOne(ctx: Context): Long = prefs(ctx).getLong("pendingDayOne", 0)

    /** The check-in showed these steps: clear them. */
    fun take(ctx: Context) = prefs(ctx).edit().putLong("pending", 0).putLong("pendingDayOne", 0).apply()

    /** New game: forget everything, so only steps walked from now on count. */
    fun reset(ctx: Context) = prefs(ctx).edit().clear().apply()

    /** Test tool: steps as if walked now. */
    fun addTest(ctx: Context, save: Save, n: Long) {
        val p = prefs(ctx)
        val day = dayKey()
        val e = p.edit()
        if (p.getString("day", null) != day) e.putString("day", day).putLong("today", 0)
        e.putLong("today", (if (p.getString("day", null) == day) p.getLong("today", 0) else 0L) + n)
        e.putLong("pending", p.getLong("pending", 0) + n)
        if (save.isDayOne(day)) e.putLong("pendingDayOne", p.getLong("pendingDayOne", 0) + n)
        e.apply()
    }

    /**
     * Brings the ledger up to date. [counter]: the step counter's reading (steps since boot), or null.
     * [hc]: Health Connect's steps per day, or null. The first sync ever sets the starting point and credits nothing.
     */
    @Synchronized
    fun sync(ctx: Context, save: Save, counter: Long?, hcRaw: Map<String, Long>?) {
        val p = prefs(ctx)
        val e = p.edit()
        val today = dayKey()
        val first = !p.contains("day")
        var savedDay = p.getString("day", today) ?: today
        var stepsToday = p.getLong("today", 0)
        var pending = p.getLong("pending", 0)
        var dayOne = p.getLong("pendingDayOne", 0)
        var lastCounter = p.getLong("lastCounter", -1)
        fun credit(n: Long, day: String) {
            if (n <= 0) return
            pending += n
            if (save.isDayOne(day)) dayOne += n
        }
        if (first) {
            // Steps walked before the game was installed are not credited: a fresh start.
            stepsToday = 0L
            savedDay = today
        }
        // Baseline: Health Connect's total for the first day at the moment the game started (existing saves: none).
        // Nothing before it counts. If Health Connect isn't readable yet, it is set at the first successful read.
        if (first) p.edit().putBoolean("baseDone", false).apply()
        if (!p.getBoolean("baseDone", true) && hcRaw != null) {
            p.edit().putBoolean("baseDone", true).putString("baseDay", today)
                .putLong("baseHc", ((hcRaw[today] ?: 0L) - stepsToday).coerceAtLeast(0)).apply()
        }
        val baseDay = p.getString("baseDay", null)
        val baseHc = p.getLong("baseHc", 0)
        val hc = hcRaw?.mapValues { (k, v) ->
            when {
                baseDay == null -> v
                k < baseDay -> 0L
                k == baseDay -> (v - baseHc).coerceAtLeast(0)
                else -> v
            }
        }
        val dayChanged = savedDay != today
        if (dayChanged) {
            // Health Connect often gets the last steps of a day late.
            hc?.get(savedDay)?.let { if (it > stepsToday) credit(it - stepsToday, savedDay) }
            // The day's full total, so its step goals can still be paid at the next check-in (loop fix 4).
            if (!first) e.putLong("past_$savedDay", maxOf(stepsToday, hc?.get(savedDay) ?: 0L))
            // Days the game wasn't opened at all.
            if (hc != null) {
                var d = startOfDay(startOfDay() - 1) // yesterday
                val stop = dayStartOf(savedDay)
                while (stop != null && d > stop) {
                    credit(hc[dayKey(d)] ?: 0L, dayKey(d))
                    (hc[dayKey(d)] ?: 0L).let { if (it > 0) e.putLong("past_${dayKey(d)}", it) }
                    d = startOfDay(d - 1)
                }
            }
            stepsToday = 0
        }
        val delta = if (counter != null && lastCounter >= 0) {
            if (counter >= lastCounter) counter - lastCounter else counter // a reboot resets the counter
        } else 0L
        if (counter != null) lastCounter = counter
        val hcToday = hc?.get(today)
        val credited = when {
            first -> stepsToday
            hcToday != null && dayChanged -> maxOf(hcToday, 0L)
            hcToday != null -> maxOf(hcToday, stepsToday + delta)
            else -> stepsToday + delta
        }
        if (!first) credit((credited - stepsToday).coerceAtLeast(0), today)
        stepsToday = maxOf(stepsToday, credited)
        e.putString("day", today).putLong("today", stepsToday).putLong("pending", pending).putLong("pendingDayOne", dayOne)
            .putLong("lastCounter", lastCounter).apply()
    }

    // ---- The daily count (Raphael, 2026-12-22): steps count toward the game once a day, at the hour the player picks
    // (Save.stepHour). Until then they wait in [pending]. A day the game isn't opened loses nothing: they wait for the
    // next count. The ledger is emptied when the steps are paid, so changing the hour can never pay the same steps twice.

    /** Today's counting moment, in ms. */
    fun countAt(save: Save, now: Long = GameClock.now()): Long = java.util.Calendar.getInstance().apply {
        timeInMillis = now
        set(java.util.Calendar.HOUR_OF_DAY, save.stepHour); set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis

    /** The day's steps can be counted now: Walk is unlocked, today's hour has passed, and they weren't counted since. */
    fun due(ctx: Context, save: Save): Boolean {
        if (!save.walkOpen) return false
        val p = prefs(ctx)
        if (p.getBoolean("forceDue", false)) return true
        val now = GameClock.now()
        val at = countAt(save, now)
        return now >= at && p.getLong("paidAt", 0L) < at
    }

    /** The steps were counted (a check-in took them). */
    fun markPaid(ctx: Context) = prefs(ctx).edit().putLong("paidAt", GameClock.now()).putBoolean("forceDue", false).apply()

    /** Test tool: count the waiting steps now, whatever the hour. */
    fun forceDue(ctx: Context) = prefs(ctx).edit().putBoolean("forceDue", true).apply()

    /** "21:00" for the player. */
    fun hourText(save: Save) = "%02d:00".format(save.stepHour)

    /** Past days (not today) seen since the last check-in, with their full step totals. Cleared by [takePast]. */
    fun pastDays(ctx: Context): Map<String, Long> = prefs(ctx).all.filterKeys { it.startsWith("past_") }
        .mapNotNull { (k, v) -> (v as? Long)?.let { k.removePrefix("past_") to it } }.toMap()
    fun takePast(ctx: Context) { val e = prefs(ctx).edit(); pastDays(ctx).keys.forEach { e.remove("past_$it") }; e.apply() }

    private fun dayStartOf(key: String): Long? = runCatching {
        val (y, m, d) = key.split('-').map { it.toInt() }
        java.util.Calendar.getInstance().apply { clear(); set(y, m - 1, d) }.timeInMillis
    }.getOrNull()
}
