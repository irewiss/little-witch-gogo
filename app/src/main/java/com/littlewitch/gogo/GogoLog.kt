package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Kind(val icon: String) {
    HELLO("👁"), WALK("👣"), PHONE("📖"), CHARGE("💤"), WAKE("☀"), DAY("📔"), FRIEND("🦦"), LEVEL("⭐"), DISCOVERY("✨"), CHEST("🧰")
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
    /** Research also grows the ley lines: one minute counts as this many steps (Raphael, 2026-12-05). */
    const val LEY_STEPS_PER_MIN = 15L
    /** At most this many research minutes a day count for the ley lines, so phone time can't outrun walking. */
    const val LEY_MIN_PER_DAY = 120L
    private const val PHONE_MIN_MINUTES = 10
    private const val CHARGE_MIN_MS = 10 * 60_000L
    private const val APP_MAX_MS = 6 * 3_600_000L
    const val POUIC_STEPS = 3_000L
    /** Daily step chests (milestones doc): one chest each time today's steps pass one of these. */
    val CHEST_STEPS = longArrayOf(500, 1_000, 1_500, 2_000, 3_000, 4_000, 5_000, 7_500, 10_000)
    private const val MAX_PENDING_CHESTS = 20
    /** Research minutes to purify one red crystal into a turquoise one. */
    private const val PURIFY_MIN = 10L

    fun chestsFor(steps: Long): Int = CHEST_STEPS.count { steps >= it }
    /** Today's next chest threshold, or null when all nine are earned. */
    fun nextChestAt(stepsToday: Long): Long? = CHEST_STEPS.firstOrNull { stepsToday < it }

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
        Discoveries.clear(ctx)
        Atlas.clear(ctx)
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
        val found = Loot.forWalk(steps, Atlas.lootCap(ctx))
        Loot.add(ctx, found)
        return LogEntry(t, Kind.WALK, Story.steps(steps), Story.walk(steps, found), found.map { it.id })
    }

    private fun studyEntry(ctx: Context, t: Long, minutes: Long, signal: String): LogEntry {
        val found = Loot.forStudy(Atlas.lootCap(ctx))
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
    fun sync(
        ctx: Context, counter: Long?, now: Long = System.currentTimeMillis(), holdWalk: Boolean = false,
        /** Steps per day from Health Connect ([Health.dailySteps]), or null to use the phone sensor only. */
        hcDays: Map<String, Long>? = null,
    ): Snapshot {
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
        var leyMin = p.getLong("leyMin", 0)
        var leyToday = p.getLong("leyToday", 0)
        fun ley(minutes: Long) {
            val add = minutes.coerceAtMost(LEY_MIN_PER_DAY - leyToday).coerceAtLeast(0)
            leyMin += add; leyToday += add
        }
        val exploreLvBefore = if (p.contains("exploreLv")) p.getInt("exploreLv", 1) else Levels.exploration(lifetime + leyMin * LEY_STEPS_PER_MIN).level
        // Research minutes: lifetime total, and how many of today's minutes are already in it.
        var research = p.getLong("lifetimeResearch", 0)
        var researchToday = p.getLong("researchToday", -1)
        val researchLvBefore = Levels.research(research).level
        var chestsPending = p.getInt("chestsPending", 0)
        var chestsToday = if (p.getString("chestDay", null) == today) p.getInt("chestsToday", 0) else -1
        val researchBefore = research

        // New day: finish the saved day (with any steps Health Connect got late), fill in days
        // the app was closed (Health Connect only), then reset the daily counters.
        val savedDay = p.getString("day", today) ?: today
        val dayChanged = savedDay != today
        if (dayChanged) {
            val savedStart = dayStart(savedDay) ?: startOfDay(now - 86_400_000L)
            val savedEnd = minOf(startOfDay(savedStart + 26 * 3_600_000L), startOfDay(now))
            hcDays?.get(savedDay)?.let { hc ->
                if (hc > stepsToday) {
                    val late = hc - stepsToday
                    pending += late; lifetime += late; stepsToday = hc
                }
            }
            val yPhone = Signals.screenDay(ctx, savedStart, savedEnd)?.onMillis?.div(60_000) ?: lastPhoneMin
            if (researchToday >= 0 && yPhone > researchToday) { research += yPhone - researchToday; ley(yPhone - researchToday) }
            leyToday = 0
            // Chests the saved day earned late (Health Connect catching up).
            if (p.getString("chestDay", null) == savedDay) {
                chestsPending += (chestsFor(stepsToday) - p.getInt("chestsToday", 0)).coerceAtLeast(0)
            }
            if (pending >= WALK_MIN_STEPS) out += walkEntry(ctx, savedEnd - 120_000, pending)
            if (stepsToday > 0 || yPhone > 0) {
                out += LogEntry(savedEnd - 1_000, Kind.DAY, "${Story.steps(stepsToday)} · ${Story.duration(yPhone)}",
                    Story.daySummary(stepsToday, yPhone))
            }
            // Days in between, when the app wasn't opened at all.
            if (hcDays != null) {
                var d = savedEnd
                while (d < startOfDay(now)) {
                    val next = startOfDay(d + 26 * 3_600_000L)
                    val steps = hcDays[dayKey(d)] ?: 0L
                    if (steps > 0) {
                        lifetime += steps
                        val phone = Signals.screenDay(ctx, d, next)?.onMillis?.div(60_000) ?: 0L
                        research += phone
                        leyToday = 0; ley(phone); leyToday = 0
                        chestsPending += chestsFor(steps)
                        if (steps >= WALK_MIN_STEPS) out += walkEntry(ctx, next - 120_000, steps)
                        out += LogEntry(next - 1_000, Kind.DAY, "${Story.steps(steps)} · ${Story.duration(phone)}",
                            Story.daySummary(steps, phone))
                    }
                    d = next
                }
            }
            stepsToday = 0; pending = 0; lastPhoneMin = 0
            if (researchToday >= 0) researchToday = 0
            e.putString("day", today)
        }

        // Steps today. Credited = the larger of Health Connect's count and the phone sensor's,
        // so steps are never counted twice and the live sensor fills in while Health Connect lags.
        var walked = 0L
        val sensorDelta = if (counter != null && lastCounter >= 0) {
            if (counter >= lastCounter) counter - lastCounter else counter // reboot resets the counter
        } else 0L
        if (counter != null) lastCounter = counter
        val hcToday = hcDays?.get(today)
        val credited = when {
            hcToday != null && dayChanged -> maxOf(hcToday, stepsToday) // the sensor gap spans midnight: trust Health Connect's split
            hcToday != null -> maxOf(hcToday, stepsToday + sensorDelta)
            else -> stepsToday + sensorDelta
        }
        val credit = (credited - stepsToday).coerceAtLeast(0)
        stepsToday += credit; pending += credit; lifetime += credit
        if (lifetime >= POUIC_STEPS && !p.getBoolean("pouic", false)) {
            e.putBoolean("pouic", true)
            out += LogEntry(now, Kind.FRIEND, "${Story.steps(POUIC_STEPS)} walked in total",
                "An otter in a little cape followed Gogo home. She named him Pouic. He's staying.")
        }
        if ((counter != null || hcToday != null) && pending >= WALK_MIN_STEPS && !holdWalk) {
            out += walkEntry(ctx, now, pending)
            walked = pending
            pending = 0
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
        // Chests earned today.
        if (chestsToday < 0) chestsToday = 0
        val earned = chestsFor(stepsToday)
        if (earned > chestsToday) {
            chestsPending += earned - chestsToday
            chestsToday = earned
        }
        chestsPending = chestsPending.coerceAtMost(MAX_PENDING_CHESTS)

        // Research starts counting when Gogo arrives: screen time from before the first visit doesn't count.
        if (researchToday < 0) researchToday = phoneMin
        if (phoneMin > researchToday) {
            research += phoneMin - researchToday
            ley(phoneMin - researchToday)
            researchToday = phoneMin
        }
        // Research purifies red crystals, one every PURIFY_MIN minutes.
        var reds = p.getInt("redCrystals", 0)
        var purifyMin = p.getLong("purifyMin", 0) + (research - researchBefore)
        var purified = 0
        while (reds > 0 && purifyMin >= PURIFY_MIN) { reds--; purified++; purifyMin -= PURIFY_MIN }
        if (reds == 0) purifyMin = 0
        if (purified > 0) {
            e.putInt("redCrystals", reds).putInt("turquoise", p.getInt("turquoise", 0) + purified)
            out += LogEntry(now, Kind.CHEST, "${Story.duration(PURIFY_MIN * purified)} of research", Story.purified(purified))
        }
        e.putLong("purifyMin", purifyMin)

        // Level ups. Each Research level gives a discovery for the Grimoire.
        val exploreLv = Levels.exploration(lifetime + leyMin * LEY_STEPS_PER_MIN).level
        for (lv in exploreLvBefore + 1..exploreLv) {
            out += LogEntry(now, Kind.LEVEL, "Exploration level $lv", Story.exploreLevel(lv))
        }
        // The ley line reaches a new Location.
        Atlas.unlock(ctx, lifetime + leyMin * LEY_STEPS_PER_MIN).forEach { loc ->
            out += LogEntry(now, Kind.LEVEL, "New Location: ${loc.name}", Story.locationOpened(loc))
        }
        val researchLv = Levels.research(research).level
        for (lv in researchLvBefore + 1..researchLv) {
            val found = Discoveries.discover(ctx)
            out += if (found != null) {
                LogEntry(now, Kind.DISCOVERY, "Research level $lv", Story.discovery(found), listOf(found.id))
            } else {
                LogEntry(now, Kind.LEVEL, "Research level $lv", Story.researchLevel(lv))
            }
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
            .putInt("exploreLv", exploreLv)
            .putLong("leyMin", leyMin).putLong("leyToday", leyToday)
            .putLong("lifetimeResearch", research).putLong("researchToday", researchToday)
            .putInt("chestsPending", chestsPending).putInt("chestsToday", chestsToday).putString("chestDay", today)
            .putLong("pending", pending)
            .putLong("lastPhoneMin", lastPhoneMin)
            .putLong("lastCounter", lastCounter)
            .apply()
        append(ctx, out)

        return Snapshot(stepsToday, phoneMin, screen?.unlocks ?: 0, walked, lastCounter, charging, out)
    }

    fun lifetimeSteps(ctx: Context): Long = prefs(ctx).getLong("lifetimeSteps", 0)
    /** Explorer points: lifetime steps plus the research minutes counted for the ley lines. */
    fun explorerPoints(ctx: Context): Long = lifetimeSteps(ctx) + prefs(ctx).getLong("leyMin", 0) * LEY_STEPS_PER_MIN

    fun pendingChests(ctx: Context): Int = prefs(ctx).getInt("chestsPending", 0)
    fun redCrystals(ctx: Context): Int = prefs(ctx).getInt("redCrystals", 0)
    fun turquoiseCrystals(ctx: Context): Int = prefs(ctx).getInt("turquoise", 0)

    /** Gogo opens one waiting chest: 2 to 5 red crystals. Returns how many, or 0 when none was waiting. */
    @Synchronized
    fun openChest(ctx: Context, now: Long = System.currentTimeMillis()): Int {
        val p = prefs(ctx)
        val n = p.getInt("chestsPending", 0)
        if (n <= 0) return 0
        val reds = 2 + kotlin.random.Random.nextInt(4)
        p.edit().putInt("chestsPending", n - 1).putInt("redCrystals", p.getInt("redCrystals", 0) + reds).commit()
        append(ctx, listOf(LogEntry(now, Kind.CHEST, "Daily step chest", Story.chest(reds))))
        return reds
    }

    /** Lifetime research minutes, including minutes today not synced yet. */
    fun researchMinutes(ctx: Context, phoneMinToday: Long): Long {
        val p = prefs(ctx)
        val base = p.getLong("lifetimeResearch", 0)
        val counted = p.getLong("researchToday", -1)
        return base + if (counted >= 0 && p.getString("day", null) == dayKey()) (phoneMinToday - counted).coerceAtLeast(0) else 0L
    }
    fun hasPouic(ctx: Context): Boolean = prefs(ctx).getBoolean("pouic", false)
    fun setPouic(ctx: Context, on: Boolean) = prefs(ctx).edit().putBoolean("pouic", on).apply()

    /** Steps walked since the last walk entry (this outing so far). */
    fun pendingSteps(ctx: Context): Long = prefs(ctx).getLong("pending", 0)

    /** Study minutes since the last study entry. */
    fun studiedSinceLast(ctx: Context, phoneMinToday: Long): Long =
        (phoneMinToday - prefs(ctx).getLong("lastPhoneMin", 0)).coerceAtLeast(0)

    private fun dayStart(key: String): Long? = try {
        java.time.LocalDate.parse(key).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    } catch (e: Exception) { null }

    fun clock(t: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(t))
}
