package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Kind(val icon: String) {
    HELLO("👁"), WALK("👣"), PHONE("📖"), CHARGE("💤"), WAKE("☀"), DAY("📔"), FRIEND("🦦")
}

data class LogEntry(val time: Long, val kind: Kind, val signal: String, val story: String, val items: List<String> = emptyList())

data class Snapshot(
    val stepsToday: Long,
    val phoneMinutesToday: Long,
    val unlocksToday: Int,
    /** Steps walked since the previous sync, when they were enough to send Gogo out. */
    val walkedSinceLast: Long,
    val lastCounter: Long,
    val charging: Boolean,
    val newEntries: List<LogEntry>,
)

/**
 * Turns the raw counters into Gogo's activity log. Called when the app opens
 * and every ~15 minutes by [SyncWorker]. All data stays on the phone.
 */
object GogoLog {
    private const val MAX_ENTRIES = 600
    private const val WALK_MIN_STEPS = 50
    private const val PHONE_MIN_MINUTES = 10
    private const val CHARGE_MIN_MS = 10 * 60_000L
    private const val APP_MAX_MS = 6 * 3_600_000L
    const val POUIC_STEPS = 3_000L

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo", Context.MODE_PRIVATE)
    private fun file(ctx: Context) = File(ctx.filesDir, "log.json")

    @Synchronized
    fun entries(ctx: Context): List<LogEntry> {
        val f = file(ctx)
        if (!f.exists()) return emptyList()
        return try {
            val arr = JSONArray(f.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val its = o.optJSONArray("it")
                LogEntry(o.getLong("t"), Kind.valueOf(o.getString("k")), o.getString("sig"), o.getString("txt"),
                    if (its == null) emptyList() else (0 until its.length()).map { its.getString(it) })
            }.sortedByDescending { it.time }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun append(ctx: Context, new: List<LogEntry>) {
        if (new.isEmpty()) return
        val all = (entries(ctx) + new).sortedByDescending { it.time }.take(MAX_ENTRIES)
        val arr = JSONArray()
        all.forEach {
            val o = JSONObject().put("t", it.time).put("k", it.kind.name).put("sig", it.signal).put("txt", it.story)
            if (it.items.isNotEmpty()) o.put("it", JSONArray(it.items))
            arr.put(o)
        }
        val f = file(ctx)
        val tmp = File(f.parentFile, "log.json.tmp")
        tmp.writeText(arr.toString())
        tmp.renameTo(f)
    }

    @Synchronized
    fun clearAll(ctx: Context) {
        file(ctx).delete()
        prefs(ctx).edit().clear().apply()
        Loot.clear(ctx)
    }

    /** Time spent with Gogo's app open counts as study even without screen-time access. */
    @Synchronized
    fun addAppTime(ctx: Context, ms: Long, now: Long = System.currentTimeMillis()) {
        if (ms <= 0) return
        val p = prefs(ctx)
        val today = dayKey(now)
        val base = if (p.getString("appDay", null) == today) p.getLong("appMs", 0) else 0L
        // Focus mode counts up to 6 hours a day.
        p.edit().putString("appDay", today).putLong("appMs", minOf(base + ms, APP_MAX_MS)).apply()
    }

    fun appMinutesToday(ctx: Context, now: Long = System.currentTimeMillis()): Long {
        val p = prefs(ctx)
        return if (p.getString("appDay", null) == dayKey(now)) p.getLong("appMs", 0) / 60_000 else 0L
    }

    private fun walkEntry(ctx: Context, t: Long, steps: Long): LogEntry {
        val found = Loot.forWalk(steps)
        Loot.add(ctx, found)
        return LogEntry(t, Kind.WALK, Story.steps(steps), Story.walk(steps, found), found.map { it.id })
    }

    private fun studyEntry(ctx: Context, t: Long, minutes: Long, signal: String): LogEntry {
        val found = Loot.forStudy()
        Loot.add(ctx, found)
        return LogEntry(t, Kind.PHONE, signal, Story.phone(minutes, found), found.map { it.id })
    }

    /** Stretch once per day, the first time the app is opened that day. */
    @Synchronized
    fun takeMorningStretch(ctx: Context): Boolean {
        val p = prefs(ctx)
        val today = dayKey()
        if (p.getString("stretchDay", null) == today) return false
        p.edit().putString("stretchDay", today).apply()
        return true
    }

    @Synchronized
    fun sync(ctx: Context, counter: Long?, now: Long = System.currentTimeMillis(), holdWalk: Boolean = false): Snapshot {
        val p = prefs(ctx)
        val e = p.edit()
        val out = ArrayList<LogEntry>()
        val today = dayKey(now)

        if (!p.getBoolean("hello", false)) {
            out += LogEntry(now, Kind.HELLO, "First visit", Story.hello())
            e.putBoolean("hello", true).putString("day", today)
        }

        var stepsToday = p.getLong("stepsToday", 0)
        var pending = p.getLong("pending", 0)
        var lastPhoneMin = p.getLong("lastPhoneMin", 0)
        var lastCounter = p.getLong("lastCounter", -1)
        var lifetime = p.getLong("lifetimeSteps", 0)

        // New day: write yesterday's summary, then reset the daily counters.
        val savedDay = p.getString("day", today)
        if (savedDay != today) {
            val todayStart = startOfDay(now)
            val yStart = startOfDay(todayStart - 1)
            val yPhone = Signals.screenDay(ctx, yStart, todayStart)?.onMillis?.div(60_000) ?: lastPhoneMin
            if (pending >= WALK_MIN_STEPS) {
                out += walkEntry(ctx, todayStart - 120_000, pending)
            }
            if (stepsToday > 0 || yPhone > 0) {
                out += LogEntry(todayStart - 1_000, Kind.DAY, "${Story.steps(stepsToday)} · ${Story.duration(yPhone)}",
                    Story.daySummary(stepsToday, yPhone))
            }
            stepsToday = 0; pending = 0; lastPhoneMin = 0
            e.putString("day", today)
        }

        // Steps.
        var walked = 0L
        if (counter != null) {
            if (lastCounter >= 0) {
                val delta = if (counter >= lastCounter) counter - lastCounter else counter // reboot resets the counter
                stepsToday += delta
                pending += delta
                lifetime += delta
                if (lifetime >= POUIC_STEPS && !p.getBoolean("pouic", false)) {
                    e.putBoolean("pouic", true)
                    out += LogEntry(now, Kind.FRIEND, "${Story.steps(POUIC_STEPS)} walked in total",
                        "An otter in a little cape followed Gogo home. She named him Pouic. He's staying.")
                }
            }
            lastCounter = counter
            if (pending >= WALK_MIN_STEPS && !holdWalk) {
                out += walkEntry(ctx, now, pending)
                walked = pending
                pending = 0
            }
        }

        // Phone use and first unlock.
        val screen = Signals.screenDay(ctx, startOfDay(now), now)
        val appMin = appMinutesToday(ctx, now)
        // Study time = screen-on time (needs screen-time access), or at least the time spent in Gogo's app.
        val phoneMin = maxOf(screen?.onMillis?.div(60_000) ?: 0L, appMin)
        val d = phoneMin - lastPhoneMin
        if (d >= PHONE_MIN_MINUTES) {
            val sig = if (screen != null) Story.duration(d) + " of screen time" else Story.duration(d) + " with Gogo's app open"
            out += studyEntry(ctx, now, d, sig)
            lastPhoneMin = phoneMin
        }
        if (screen != null) {
            val first = screen.firstUnlockAt
            if (first != null && p.getString("wakeLogged", null) != today) {
                out += LogEntry(first, Kind.WAKE, "First unlock at ${clock(first)}", Story.wake(first))
                e.putString("wakeLogged", today)
            }
        }

        // Charging = Gogo naps.
        val charging = Signals.isCharging(ctx)
        val since = p.getLong("chargingSince", 0)
        if (charging && since == 0L) {
            e.putLong("chargingSince", now)
        } else if (!charging && since > 0L) {
            val dur = now - since
            if (dur >= CHARGE_MIN_MS) {
                val mins = dur / 60_000
                out += LogEntry(now, Kind.CHARGE, "Charging for ${Story.duration(mins)}", Story.nap(mins))
            }
            e.putLong("chargingSince", 0)
        }

        e.putLong("stepsToday", stepsToday).putLong("lifetimeSteps", lifetime)
            .putLong("pending", pending)
            .putLong("lastPhoneMin", lastPhoneMin)
            .putLong("lastCounter", lastCounter)
            .apply()
        append(ctx, out)

        return Snapshot(stepsToday, phoneMin, screen?.unlocks ?: 0, walked, lastCounter, charging, out)
    }

    fun lifetimeSteps(ctx: Context): Long = prefs(ctx).getLong("lifetimeSteps", 0)
    fun hasPouic(ctx: Context): Boolean = prefs(ctx).getBoolean("pouic", false)
    fun setPouic(ctx: Context, on: Boolean) = prefs(ctx).edit().putBoolean("pouic", on).apply()

    /** Steps walked since the last walk entry (this outing so far). */
    fun pendingSteps(ctx: Context): Long = prefs(ctx).getLong("pending", 0)

    /** Study minutes since the last study entry. */
    fun studiedSinceLast(ctx: Context, phoneMinToday: Long): Long =
        (phoneMinToday - prefs(ctx).getLong("lastPhoneMin", 0)).coerceAtLeast(0)

    fun clock(t: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(t))
}
