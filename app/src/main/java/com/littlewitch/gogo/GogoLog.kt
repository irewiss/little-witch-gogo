package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Kind(val icon: String) {
    HELLO("👁"), WALK("👣"), PHONE("📖"), CHARGE("💤"), WAKE("☀"), DAY("📔"), FRIEND("🦦"), LEVEL("⭐"), DISCOVERY("✨"), CHEST("🧰"), CRAFT("⚗")
}

/** The switch on the main screen (Raphael, 2026-12-07): Focus = she researches at home, Explore = she walks the Trails. */
enum class Mode { FOCUS, EXPLORE }

/** What a minute with the app open is worth: research (Focus), idle steps (Explore), or nothing because real steps count instead. */
enum class AppUse { RESEARCH, IDLE_STEPS, WALKING }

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
    /** Research counts at most 6 hours a day, whatever its source (a workday of Focus, not a phone left on all night). */
    const val RESEARCH_MAX_MIN = 360L
    /** Explore with the phone still: she walks on her own, about 67 steps a minute, at most 6,000 a day (90 minutes). */
    const val IDLE_STEPS_PER_MIN = 67L
    const val IDLE_STEPS_PER_DAY = 6_000L
    /** Walk boost: real steps give +25% exploration, and after this many real steps in a day research gets +25% too. */
    const val WALK_BOOST_STEPS = 1_000L
    const val POUIC_STEPS = 3_000L
    /** Daily step chests (milestones doc): one chest each time today's steps pass one of these. */
    val CHEST_STEPS = longArrayOf(500, 1_000, 1_500, 2_000, 3_000, 4_000, 5_000, 7_500, 10_000)
    private const val MAX_PENDING_CHESTS = 20
    /** Research minutes to purify one red crystal into a turquoise one. */
    const val PURIFY_MIN = 10L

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
        Craft.clear(ctx)
        Chapter.reset(ctx)
        Atlas.resetScenes(ctx)
        Tutorial.reset(ctx)
        Mend.reset(ctx)
        Manual.reset(ctx)
    }

    @Synchronized
    fun log(ctx: Context, entry: LogEntry) = append(ctx, listOf(entry))

    // ---- crafting effects (Craft.use)
    @Synchronized
    fun spendTurquoise(ctx: Context, n: Int): Boolean {
        val p = prefs(ctx)
        val have = p.getInt("turquoise", 0)
        if (have < n) return false
        p.edit().putInt("turquoise", have - n).apply()
        return true
    }
    @Synchronized
    fun addTurquoise(ctx: Context, n: Int) = prefs(ctx).let { it.edit().putInt("turquoise", it.getInt("turquoise", 0) + n).apply() }
    /** The next [minutes] of research count [pct]% more (a new tea replaces the one before). */
    @Synchronized
    fun setBrewBoost(ctx: Context, pct: Int, minutes: Long) =
        prefs(ctx).edit().putInt("brewPct", pct).putLong("brewMin", minutes).apply()
    fun brewBoost(ctx: Context): Pair<Int, Long>? = prefs(ctx).let { p ->
        p.getLong("brewMin", 0).takeIf { it > 0 }?.let { p.getInt("brewPct", 0) to it }
    }
    /** More idle steps allowed today. */
    @Synchronized
    fun addIdleCap(ctx: Context, steps: Long) {
        val p = prefs(ctx); val today = dayKey()
        val cur = if (p.getString("idleExtraDay", null) == today) p.getLong("idleExtra", 0) else 0L
        p.edit().putString("idleExtraDay", today).putLong("idleExtra", cur + steps).apply()
    }
    fun idleCapToday(ctx: Context): Long = idleCap(prefs(ctx), dayKey())
    private fun idleCap(p: android.content.SharedPreferences, day: String): Long =
        IDLE_STEPS_PER_DAY + if (p.getString("idleExtraDay", null) == day) p.getLong("idleExtra", 0) else 0L
    @Synchronized
    fun setIdleFast(ctx: Context, ms: Long) = prefs(ctx).edit().putLong("idleFastUntil", GameClock.now() + ms).apply()
    fun idleFastUntil(ctx: Context): Long = prefs(ctx).getLong("idleFastUntil", 0)
    /** Purifies up to [n] red crystals now. Returns how many. */
    @Synchronized
    fun purifyNow(ctx: Context, n: Int): Int {
        val p = prefs(ctx)
        val k = minOf(n, p.getInt("redCrystals", 0))
        if (k > 0) {
            p.edit().putInt("redCrystals", p.getInt("redCrystals", 0) - k).putInt("turquoise", p.getInt("turquoise", 0) + k).apply()
            Chapter.onPurified(ctx, k).forEach { log(ctx, it) }
        }
        return k
    }
    /**
     * Focus minutes given by a brew (the Turquoise Infusion): they go to purifying, like research minutes, but not to
     * Research levels or the daily cap. Returns how many red crystals were purified.
     */
    @Synchronized
    fun addPurifyMinutes(ctx: Context, min: Long): Int {
        val p = prefs(ctx)
        var reds = p.getInt("redCrystals", 0)
        var m = p.getLong("purifyMin", 0) + min
        var k = 0
        while (reds > 0 && m >= PURIFY_MIN) { reds--; k++; m -= PURIFY_MIN }
        if (reds == 0) m = 0
        p.edit().putInt("redCrystals", reds).putInt("turquoise", p.getInt("turquoise", 0) + k).putLong("purifyMin", m).apply()
        if (k > 0) Chapter.onPurified(ctx, k).forEach { log(ctx, it) }
        return k
    }
    /** Red crystals given by the story (Chapter 1, beat 1). */
    @Synchronized
    fun addRed(ctx: Context, n: Int) = prefs(ctx).let { it.edit().putInt("redCrystals", it.getInt("redCrystals", 0) + n).apply() }

    fun mode(ctx: Context): Mode = if (prefs(ctx).getString("mode", null) == Mode.EXPLORE.name) Mode.EXPLORE else Mode.FOCUS
    fun setMode(ctx: Context, m: Mode) = prefs(ctx).edit().putString("mode", m.name).apply()

    /**
     * Time with Gogo's app open. In Focus it is research (up to 6 hours a day, even without screen-time access).
     * In Explore it becomes idle steps instead, and that time is taken out of the screen time so it isn't counted twice.
     * Returns the idle steps added.
     */
    @Synchronized
    fun addAppTime(ctx: Context, ms: Long, use: AppUse = AppUse.RESEARCH, now: Long = GameClock.now()): Long {
        if (ms <= 0) return 0L
        val p = prefs(ctx)
        val e = p.edit()
        val today = dayKey(now)
        if (use == AppUse.RESEARCH) {
            val base = if (p.getString("appDay", null) == today) p.getLong("appMs", 0) else 0L
            e.putString("appDay", today).putLong("appMs", minOf(base + ms, APP_MAX_MS)).apply()
            return 0L
        }
        val exploreBase = if (p.getString("exploreDay", null) == today) p.getLong("exploreMs", 0) else 0L
        e.putString("exploreDay", today).putLong("exploreMs", exploreBase + ms)
        var added = 0L
        // No idle steps during the tutorial (Raphael, 2026-12-11).
        if (use == AppUse.IDLE_STEPS && !Tutorial.paused(ctx)) {
            val sameDay = p.getString("idleDay", null) == today
            var idle = if (sameDay) p.getLong("idleToday", 0) else 0L
            val speed = if (now < p.getLong("idleFastUntil", 0)) 2 else 1
            var acc = (if (sameDay) p.getLong("idleAcc", 0) else 0L) + ms * IDLE_STEPS_PER_MIN * speed
            added = (acc / 60_000).coerceAtMost(idleCap(p, today) - idle).coerceAtLeast(0)
            acc %= 60_000
            idle += added
            // Idle steps are steps for everything: chests, Pouic, Trails, ley lines.
            e.putString("idleDay", today).putLong("idleToday", idle).putLong("idleAcc", acc)
                .putLong("lifetimeSteps", p.getLong("lifetimeSteps", 0) + added)
                .putLong("pending", p.getLong("pending", 0) + added)
        }
        e.apply()
        return added
    }

    /** Undisturbed research (Raphael, 2026-12-11): every 4 minutes of it add 1 research minute (+25%), paid at the next sync. */
    const val UNDISTURBED_MS_PER_BONUS_MIN = 240_000L
    @Synchronized
    fun addUndisturbed(ctx: Context, ms: Long) {
        if (ms <= 0 || Tutorial.paused(ctx)) return
        val p = prefs(ctx)
        p.edit().putLong("undistMs", p.getLong("undistMs", 0) + ms).apply()
    }

    /** Minutes of Focus with the app open today (research). */
    fun appMinutesToday(ctx: Context, now: Long = GameClock.now()): Long {
        val p = prefs(ctx)
        return if (p.getString("appDay", null) == dayKey(now)) p.getLong("appMs", 0) / 60_000 else 0L
    }

    /** Minutes with the app open in Explore today: not research. */
    private fun exploreMinutesToday(p: android.content.SharedPreferences, now: Long): Long =
        if (p.getString("exploreDay", null) == dayKey(now)) p.getLong("exploreMs", 0) / 60_000 else 0L

    private fun idleOn(p: android.content.SharedPreferences, day: String): Long =
        if (p.getString("idleDay", null) == day) p.getLong("idleToday", 0) else 0L

    /** Test tool: today's idle steps all at once, as if she had explored for 90 minutes. */
    @Synchronized
    fun fillIdleForTest(ctx: Context) {
        val p = prefs(ctx)
        val today = dayKey()
        val cap = idleCap(p, today)
        val add = cap - idleOn(p, today)
        if (add <= 0) return
        p.edit().putString("idleDay", today).putLong("idleToday", cap)
            .putLong("lifetimeSteps", p.getLong("lifetimeSteps", 0) + add)
            .putLong("pending", p.getLong("pending", 0) + add).apply()
    }

    /** Idle steps earned today in Explore, out of [IDLE_STEPS_PER_DAY]. */
    fun idleStepsToday(ctx: Context): Long = idleOn(prefs(ctx), dayKey())
    /** Real steps today (sensor or Health Connect, synced). */
    fun realStepsToday(ctx: Context): Long = prefs(ctx).let {
        if (it.getString("day", null) == dayKey()) (it.getLong("stepsToday", 0) - it.getLong("tutSteps", 0)).coerceAtLeast(0) else 0L }
    fun walkBoost(ctx: Context): Boolean = realStepsToday(ctx) >= WALK_BOOST_STEPS

    private fun walkEntry(ctx: Context, t: Long, steps: Long): LogEntry {
        val found = Loot.forWalk(steps, Atlas.lootCap(ctx), ctx, Atlas.lootLocation(ctx))
        // No finds during the tutorial, and none saved for later (Raphael, 2026-12-11).
        if (Tutorial.paused(ctx)) {
            return LogEntry(t, Kind.WALK, Story.steps(steps), Story.walk(steps, emptyList()))
        }
        Loot.add(ctx, found)
        return LogEntry(t, Kind.WALK, Story.steps(steps), Story.walk(steps, found), found.map { it.id })
    }

    private fun studyEntry(ctx: Context, t: Long, minutes: Long, signal: String): LogEntry {
        val found = Loot.forStudy(Atlas.lootCap(ctx), ctx, Atlas.lootLocation(ctx))
        if (Tutorial.paused(ctx)) {
            return LogEntry(t, Kind.PHONE, signal, Story.phone(minutes, emptyList()))
        }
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
        ctx: Context, counter: Long?, now: Long = GameClock.now(), holdWalk: Boolean = false,
        /** Steps per day from Health Connect ([Health.dailySteps]), or null to use the phone sensor only. */
        hcDays: Map<String, Long>? = null,
    ): Snapshot {
        val p = prefs(ctx)
        val e = p.edit()
        val out = ArrayList<LogEntry>()
        val today = dayKey(now)
        // The tutorial runs: nothing of the normal game moves (Raphael, 2026-12-11: "it doesn't pay anything at the
        // end"). Steps walked and Focus time during it are not counted at all: the counters move on past them, so they
        // are never credited later either. Only the tutorial's own scripted gains (its crystals, the trail snacks) count.
        val held = Tutorial.paused(ctx)

        if (!p.getBoolean("hello", false)) {
            out += LogEntry(now, Kind.HELLO, "First visit", Story.hello())
            e.putBoolean("hello", true).putString("day", today)
        }

        var stepsToday = p.getLong("stepsToday", 0)
        // Of today's steps, those walked during the tutorial: in stepsToday (so they are never credited twice), and
        // taken out of everything else.
        var tutSteps = p.getLong("tutSteps", 0)
        fun visible() = (stepsToday - tutSteps).coerceAtLeast(0)
        var pending = p.getLong("pending", 0)
        var lastPhoneMin = p.getLong("lastPhoneMin", 0)
        var lastCounter = p.getLong("lastCounter", -1)
        // A save restored from a backup onto another phone: that phone's step counter has its own count, so start
        // from it fresh instead of crediting the difference.
        val device = android.provider.Settings.Secure.getString(ctx.contentResolver, android.provider.Settings.Secure.ANDROID_ID) ?: ""
        val savedDevice = p.getString("device", null)
        if (savedDevice != null && savedDevice != device) lastCounter = -1
        if (savedDevice != device) e.putString("device", device)
        var lifetime = p.getLong("lifetimeSteps", 0)
        // Real steps (no idle ones): each gives a quarter point more exploration (walk boost).
        var realLifetime = if (p.contains("realLifetime")) p.getLong("realLifetime", 0) else lifetime
        var leyMin = p.getLong("leyMin", 0)
        var leyToday = p.getLong("leyToday", 0)
        fun ley(minutes: Long) {
            val add = minutes.coerceAtMost(LEY_MIN_PER_DAY - leyToday).coerceAtLeast(0)
            leyMin += add; leyToday += add
        }
        val scriptPts = p.getLong("scriptPts", 0)
        fun points() = lifetime + realLifetime / 4 + leyMin * LEY_STEPS_PER_MIN + scriptPts
        val exploreLvBefore = if (p.contains("exploreLv")) p.getInt("exploreLv", 1) else Levels.exploration(points()).level
        // Research minutes: lifetime total, and how many of today's minutes are already in it.
        var research = p.getLong("lifetimeResearch", 0)
        var researchToday = p.getLong("researchToday", -1)
        // Research credited today (capped at RESEARCH_MAX_MIN), and quarter minutes of walk boost not paid yet.
        var resDay = p.getLong("researchDayMin", 0)
        var resQ = p.getLong("researchBoostQ", 0)
        // A tea from the cauldron: the next brewMin minutes of research count brewPct% more.
        var brewMin = p.getLong("brewMin", 0)
        val brewPct = p.getInt("brewPct", 0)
        var brewAcc = p.getLong("brewAcc", 0)
        // Focus minutes past the daily Research cap: they still purify (Raphael, 2026-12-11: purifying runs on Focus
        // time with no cap, for now; the cap is for Research levels only).
        var purifyOver = 0L
        fun addResearch(minutes: Long, boosted: Boolean) {
            val a = minutes.coerceAtMost(RESEARCH_MAX_MIN - resDay).coerceAtLeast(0)
            purifyOver += (minutes - a).coerceAtLeast(0)
            if (a == 0L) return
            resDay += a; research += a; ley(a)
            if (boosted) { resQ += a; research += resQ / 4; resQ %= 4 }
            if (brewMin > 0) {
                val b = minOf(a, brewMin)
                brewMin -= b; brewAcc += b * brewPct; research += brewAcc / 100; brewAcc %= 100
            }
        }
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
                    if (held) tutSteps += late else { pending += late; lifetime += late; realLifetime += late }
                    stepsToday = hc
                }
            }
            val savedIdle = idleOn(p, savedDay)
            val yScreen = Signals.screenDay(ctx, savedStart, savedEnd)?.onMillis?.div(60_000)
            val yPhone = if (yScreen != null) (yScreen - (if (p.getString("exploreDay", null) == savedDay) p.getLong("exploreMs", 0) / 60_000 else 0L))
                .coerceAtLeast(lastPhoneMin) else lastPhoneMin
            if (researchToday >= 0 && yPhone > researchToday && !held) addResearch(yPhone - researchToday, visible() >= WALK_BOOST_STEPS)
            leyToday = 0
            resDay = 0
            // Chests the saved day earned late (Health Connect catching up).
            if (p.getString("chestDay", null) == savedDay) {
                if (!held) chestsPending += (chestsFor(visible() + savedIdle) - p.getInt("chestsToday", 0)).coerceAtLeast(0)
            }
            if (pending >= WALK_MIN_STEPS) out += walkEntry(ctx, savedEnd - 120_000, pending)
            if (visible() + savedIdle > 0 || yPhone > 0) {
                out += LogEntry(savedEnd - 1_000, Kind.DAY, "${Story.steps(visible() + savedIdle)} · ${Story.duration(yPhone)}",
                    Story.daySummary(visible() + savedIdle, yPhone))
            }
            // Days in between, when the app wasn't opened at all.
            if (hcDays != null) {
                var d = savedEnd
                while (d < startOfDay(now)) {
                    val next = startOfDay(d + 26 * 3_600_000L)
                    val steps = hcDays[dayKey(d)] ?: 0L
                    if (steps > 0 && !held) {
                        lifetime += steps; realLifetime += steps
                        val phone = Signals.screenDay(ctx, d, next)?.onMillis?.div(60_000) ?: 0L
                        leyToday = 0; resDay = 0
                        addResearch(phone, steps >= WALK_BOOST_STEPS)
                        leyToday = 0; resDay = 0
                        chestsPending += chestsFor(steps)
                        if (steps >= WALK_MIN_STEPS) out += walkEntry(ctx, next - 120_000, steps)
                        out += LogEntry(next - 1_000, Kind.DAY, "${Story.steps(steps)} · ${Story.duration(phone)}",
                            Story.daySummary(steps, phone))
                    }
                    d = next
                }
            }
            stepsToday = 0; tutSteps = 0; pending = 0; lastPhoneMin = 0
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
        stepsToday += credit
        if (held) tutSteps += credit else { pending += credit; lifetime += credit; realLifetime += credit }
        val idleToday = idleOn(p, today)
        if (lifetime >= POUIC_STEPS && !p.getBoolean("pouic", false) && !held) {
            e.putBoolean("pouic", true)
            out += LogEntry(now, Kind.FRIEND, "${Story.steps(POUIC_STEPS)} walked in total",
                "An otter followed Gogo home. She named her Pouic. She's staying.")
        }
        if ((counter != null || hcToday != null) && pending >= WALK_MIN_STEPS && !holdWalk) {
            out += walkEntry(ctx, now, pending)
            walked = pending
            pending = 0
        }

        // Phone use and first unlock.
        val screen = Signals.screenDay(ctx, startOfDay(now), now)
        val appMin = appMinutesToday(ctx, now)
        // Study time = screen-on time (needs screen-time access) minus the time in Explore, or at least the Focus time in Gogo's app.
        val phoneMin = maxOf((screen?.onMillis?.div(60_000) ?: 0L) - exploreMinutesToday(p, now), appMin)
        val d = phoneMin - lastPhoneMin
        if (held) lastPhoneMin = maxOf(lastPhoneMin, phoneMin)
        else if (d >= PHONE_MIN_MINUTES) {
            val sig = if (screen != null) Story.duration(d) + " of screen time" else Story.duration(d) + " with Gogo's app open"
            out += studyEntry(ctx, now, d, sig)
            lastPhoneMin = phoneMin
        }
        // Chests earned today.
        if (chestsToday < 0) chestsToday = 0
        val earned = chestsFor(visible() + idleToday)
        if (earned > chestsToday && !held) {
            chestsPending += earned - chestsToday
            chestsToday = earned
        }
        chestsPending = chestsPending.coerceAtMost(MAX_PENDING_CHESTS)

        // Research starts counting when Gogo arrives: screen time from before the first visit doesn't count.
        if (researchToday < 0) researchToday = phoneMin
        if (phoneMin > researchToday) {
            if (!held) addResearch(phoneMin - researchToday, visible() >= WALK_BOOST_STEPS)
            researchToday = phoneMin
        }
        // Undisturbed time: a quarter more research, on top of the base minutes (and of the walk boost). It was only
        // gathered below the daily cap, so it is paid in full; like the walk boost, it is a bonus past the 6 hours.
        val undist = p.getLong("undistMs", 0)
        if (undist >= UNDISTURBED_MS_PER_BONUS_MIN) {
            if (!held) research += undist / UNDISTURBED_MS_PER_BONUS_MIN
            e.putLong("undistMs", undist % UNDISTURBED_MS_PER_BONUS_MIN)
        }
        // Research purifies red crystals, one every PURIFY_MIN minutes.
        var reds = p.getInt("redCrystals", 0)
        var purifyMin = p.getLong("purifyMin", 0) + (if (held) 0 else research - researchBefore + purifyOver)
        var purified = 0
        while (!held && reds > 0 && purifyMin >= PURIFY_MIN) { reds--; purified++; purifyMin -= PURIFY_MIN }
        if (reds == 0) purifyMin = 0
        if (purified > 0) {
            e.putInt("redCrystals", reds).putInt("turquoise", p.getInt("turquoise", 0) + purified)
            out += LogEntry(now, Kind.CHEST, "${Story.duration(PURIFY_MIN * purified)} of research", Story.purified(purified))
            // Chapter 1: every second purified crystal frees a memory fragment.
            out += Chapter.onPurified(ctx, purified, now)
        }
        e.putLong("purifyMin", purifyMin)
        // The cauldron bubbles while she researches.
        // Paused while she explores: brewing only goes on in Focus (Raphael, 2026-12-08).
        (if (mode(ctx) == Mode.FOCUS) Craft.stir(ctx, research - researchBefore, Levels.research(research).level) else null)?.let { b ->
            val r = b.recipe
            if (b.ok) {
                out += LogEntry(now, Kind.CRAFT, if (r.cauldron) "Brewed in the cauldron" else "Made at the table", Story.brewed(r), listOf(r.id, "ok"))
            } else {
                // Everything goes back: the ingredients (in Craft.stir) and the turquoise crystals (here, in this edit).
                if (r.turquoise > 0) e.putInt("turquoise", p.getInt("turquoise", 0) + purified + r.turquoise)
                out += LogEntry(now, Kind.CRAFT, if (r.cauldron) "The cauldron went bloop" else "The crystal went crack", Story.botched(r), listOf(r.id, "fail"))
            }
        }

        // Level ups. Each Research level gives a discovery for the Grimoire.
        // While the tutorial runs, the levels stay as they were. Its scripted walk to Mouhtsue (the trail snacks) does
        // move the Explorer points; [settleTutorial] takes those levels in silently at its end, with no level-ups.
        val exploreLv = if (held) exploreLvBefore else Levels.exploration(points()).level
        for (lv in exploreLvBefore + 1..exploreLv) {
            out += LogEntry(now, Kind.LEVEL, "Exploration level $lv", Story.exploreLevel(lv))
        }
        // The ley line reaches a new Location.
        // On the tutorial's road to Mouhtsue the ley line may open it: that is the lesson.
        if (!held || Tutorial.onRoad(ctx)) Atlas.unlock(ctx, points()).forEach { loc ->
            out += LogEntry(now, Kind.LEVEL, "New Location: ${loc.name}", Story.locationOpened(loc))
        }
        val heldResearchLv = p.getInt("heldResearchLv", -1)
        val researchFrom = if (heldResearchLv >= 0) minOf(heldResearchLv, researchLvBefore) else researchLvBefore
        val researchLv = if (held) researchFrom else Levels.research(research).level
        if (held) { if (heldResearchLv < 0) e.putInt("heldResearchLv", researchLvBefore) } else e.remove("heldResearchLv")
        for (lv in researchFrom + 1..researchLv) {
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

        e.putLong("stepsToday", stepsToday).putLong("tutSteps", tutSteps).putLong("lifetimeSteps", lifetime).putLong("realLifetime", realLifetime)
            .putLong("researchDayMin", resDay).putLong("researchBoostQ", resQ)
            .putLong("brewMin", brewMin).putLong("brewAcc", brewAcc)
            .putInt("exploreLv", exploreLv)
            .putLong("leyMin", leyMin).putLong("leyToday", leyToday)
            .putLong("lifetimeResearch", research).putLong("researchToday", researchToday)
            .putInt("chestsPending", chestsPending).putInt("chestsToday", chestsToday).putString("chestDay", today)
            .putLong("pending", pending)
            .putLong("lastPhoneMin", lastPhoneMin)
            .putLong("lastCounter", lastCounter)
            .apply()
        append(ctx, out)

        return Snapshot(visible() + idleToday, phoneMin, screen?.unlocks ?: 0, walked, lastCounter, charging, out)
    }

    fun lifetimeSteps(ctx: Context): Long = prefs(ctx).getLong("lifetimeSteps", 0)

    /** The tutorial ends: the levels catch up with its scripted walk, silently (no payout, Raphael 2026-12-11). */
    @Synchronized
    fun settleTutorial(ctx: Context) {
        prefs(ctx).edit().putInt("exploreLv", Levels.exploration(explorerPoints(ctx)).level)
            .remove("heldResearchLv").apply()
    }
    /**
     * Steps the tutorial gives (its trail snacks, 500 each, and the last stretch to Mouhtsue): real game steps
     * (Raphael, 2026-12-11), counted like idle steps on top of the day's idle allowance, so they earn today's chests
     * once the tutorial is over. No walk entry (no finds).
     */
    @Synchronized
    fun addSteps(ctx: Context, n: Long) {
        if (n <= 0) return
        val p = prefs(ctx); val today = dayKey()
        val idle = idleOn(p, today)
        val extra = if (p.getString("idleExtraDay", null) == today) p.getLong("idleExtra", 0) else 0L
        p.edit().putString("idleDay", today).putLong("idleToday", idle + n)
            .putString("idleExtraDay", today).putLong("idleExtra", extra + n)
            .putLong("lifetimeSteps", p.getLong("lifetimeSteps", 0) + n).apply()
    }
    /** Ley line points given outright: the tutorial's ley line reaches Mouhtsue even though 1,530 steps are fewer than it needs. */
    @Synchronized
    fun addLeyPoints(ctx: Context, n: Long) {
        if (n <= 0) return
        val p = prefs(ctx)
        p.edit().putLong("scriptPts", p.getLong("scriptPts", 0) + n).apply()
    }
    fun lifetimeResearch(ctx: Context): Long = prefs(ctx).getLong("lifetimeResearch", 0)
    /** Chests waiting, with those the tutorial held back (today's steps passed them, the chest isn't given yet). */
    fun chestsHeld(ctx: Context): Int {
        val p = prefs(ctx)
        val today = dayKey()
        val got = if (p.getString("chestDay", null) == today) p.getInt("chestsToday", 0).coerceAtLeast(0) else 0
        return pendingChests(ctx) + (chestsFor(realStepsToday(ctx) + idleStepsToday(ctx)) - got).coerceAtLeast(0)
    }
    /** Explorer points: lifetime steps plus the research minutes counted for the ley lines. */
    fun explorerPoints(ctx: Context): Long = prefs(ctx).let { p ->
        val life = p.getLong("lifetimeSteps", 0)
        life + (if (p.contains("realLifetime")) p.getLong("realLifetime", 0) else life) / 4 + p.getLong("leyMin", 0) * LEY_STEPS_PER_MIN +
            p.getLong("scriptPts", 0)
    }

    /** Research minutes already put toward the next red crystal (one purifies every [PURIFY_MIN]). */
    fun purifyMinutes(ctx: Context): Long = prefs(ctx).getLong("purifyMin", 0)

    fun pendingChests(ctx: Context): Int = prefs(ctx).getInt("chestsPending", 0)
    /** Today's daily chests already given (opened or waiting), out of [CHEST_STEPS]; 0 on a new day until the first sync. */
    fun chestsCreditedToday(ctx: Context): Int = prefs(ctx).let { p ->
        if (p.getString("chestDay", null) == dayKey()) p.getInt("chestsToday", 0).coerceIn(0, CHEST_STEPS.size) else 0
    }
    fun redCrystals(ctx: Context): Int = prefs(ctx).getInt("redCrystals", 0)
    fun turquoiseCrystals(ctx: Context): Int = prefs(ctx).getInt("turquoise", 0)

    /** Gogo opens one waiting chest: 2 to 5 red crystals. Returns how many, or 0 when none was waiting. */
    @Synchronized
    fun openChest(ctx: Context, now: Long = GameClock.now()): Int {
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
        val room = (RESEARCH_MAX_MIN - p.getLong("researchDayMin", 0)).coerceAtLeast(0)
        if (Tutorial.paused(ctx)) return base // Focus time during the tutorial doesn't count
        return base + if (counted >= 0 && p.getString("day", null) == dayKey()) (phoneMinToday - counted).coerceIn(0, room) else 0L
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
