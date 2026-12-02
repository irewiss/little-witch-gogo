package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Kind(val icon: String) {
    HELLO("👁"), WALK("👣"), PHONE("📖"), CHARGE("💤"), WAKE("☀"), DAY("📔")
}

data class LogEntry(val time: Long, val kind: Kind, val signal: String, val story: String)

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
    private const val PHONE_MIN_MINUTES = 15
    private const val CHARGE_MIN_MS = 10 * 60_000L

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
                LogEntry(o.getLong("t"), Kind.valueOf(o.getString("k")), o.getString("sig"), o.getString("txt"))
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
            arr.put(JSONObject().put("t", it.time).put("k", it.kind.name).put("sig", it.signal).put("txt", it.story))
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
    fun sync(ctx: Context, counter: Long?, now: Long = System.currentTimeMillis()): Snapshot {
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

        // New day: write yesterday's summary, then reset the daily counters.
        val savedDay = p.getString("day", today)
        if (savedDay != today) {
            val todayStart = startOfDay(now)
            val yStart = startOfDay(todayStart - 1)
            val yPhone = Signals.screenDay(ctx, yStart, todayStart)?.onMillis?.div(60_000) ?: lastPhoneMin
            if (pending >= WALK_MIN_STEPS) {
                out += LogEntry(todayStart - 120_000, Kind.WALK, Story.steps(pending), Story.walk(pending))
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
            }
            lastCounter = counter
            if (pending >= WALK_MIN_STEPS) {
                out += LogEntry(now, Kind.WALK, Story.steps(pending), Story.walk(pending))
                walked = pending
                pending = 0
            }
        }

        // Phone use and first unlock.
        val screen = Signals.screenDay(ctx, startOfDay(now), now)
        var phoneMin = lastPhoneMin
        if (screen != null) {
            phoneMin = screen.onMillis / 60_000
            val d = phoneMin - lastPhoneMin
            if (d >= PHONE_MIN_MINUTES) {
                out += LogEntry(now, Kind.PHONE, Story.duration(d) + " on your phone", Story.phone(d))
                lastPhoneMin = phoneMin
            }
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

        e.putLong("stepsToday", stepsToday)
            .putLong("pending", pending)
            .putLong("lastPhoneMin", lastPhoneMin)
            .putLong("lastCounter", lastCounter)
            .apply()
        append(ctx, out)

        return Snapshot(stepsToday, phoneMin, screen?.unlocks ?: 0, walked, lastCounter, charging, out)
    }

    fun clock(t: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(t))
}
