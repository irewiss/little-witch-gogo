package com.littlewitch.gogo

import android.content.Context
import android.content.SharedPreferences

/**
 * Everything the new loop keeps between sessions, in its own preferences file: old saves are ignored (fresh start,
 * Raphael 2026-12-13). Small and flat on purpose.
 */
class Save(ctx: Context) {
    val p: SharedPreferences = ctx.applicationContext.getSharedPreferences("gogo_v3", Context.MODE_PRIVATE)

    /** The day of the first launch ("yyyy-MM-dd"): that day counts triple. */
    val firstDay: String get() = p.getString("firstDay", null) ?: dayKey().also { p.edit().putString("firstDay", it).apply() }
    fun isDayOne(day: String = dayKey()) = day == firstDay

    /** Ley energy from before the connection bar (Connection.kt). Nothing adds to it any more: it only says which towns an
     *  old save had already reached (Connection.sync). */
    var points: Long
        get() = p.getLong("points", 0)
        set(v) = p.edit().putLong("points", v).apply()

    /** Witchcraft XP, all time. */
    var xp: Long
        get() = p.getLong("xp", 0)
        set(v) = p.edit().putLong("xp", v).apply()
    val level: Int get() = World.level(xp)

    var tutorial: Int
        get() = p.getInt("tutorial", 0)
        set(v) = p.edit().putInt("tutorial", v).apply()

    /** The Scene Gogo is in. */
    var scene: String
        get() = p.getString("scene", "atelier") ?: "atelier"
        set(v) = p.edit().putString("scene", v).apply()

    /** Where the next Walk goes: a Location id, or 0 for "the next new Location". */
    var destination: Int
        get() = p.getInt("destination", 0)
        set(v) = p.edit().putInt("destination", v).apply()

    // ---- Scenes and red crystals.
    fun sceneOpen(id: String) = id in (p.getStringSet("scenesOpen", null) ?: setOf("atelier"))
    fun openScene(id: String) {
        val s = (p.getStringSet("scenesOpen", null) ?: setOf("atelier")).toMutableSet(); s += id
        p.edit().putStringSet("scenesOpen", s).apply()
    }
    /** What the To-Go List held when last opened: it glows while something new or ready is there. */
    var listSeen: String
        get() = p.getString("listSeen", "") ?: ""
        set(v) = p.edit().putString("listSeen", v).apply()
    fun listSig(goals: List<Goals.Goal>) =
        goals.joinToString(",") { "${it.kind}:${it.target}" } + "|" + (p.getStringSet("scenesOpen", null)?.size ?: 1) + "|" + World.open(this).size

    /** The crystals of this Scene are on its circle: its next Scene is open. */
    fun circleDone(id: String) = p.getBoolean("circle_$id", false)
    fun setCircleDone(id: String) = p.edit().putBoolean("circle_$id", true).apply()
    /** Which of this Scene's crystal spots were found, as bits (they wait in her bag until placed). */
    fun found(id: String) = p.getInt("found_$id", 0)
    fun setFound(id: String, mask: Int) = p.edit().putInt("found_$id", mask).apply()
    /** Ley energy gathered in this Scene toward waking its circle (World.charge). */
    fun charge(id: String) = p.getLong("charge_$id", 0L)
    fun addCharge(id: String, n: Long) = p.edit().putLong("charge_$id", charge(id) + n).apply()
    /** This Scene's circle still waits for energy gathered here. Never any more (Raphael, 2026-12-22: Study and Walk are
     *  optional bonuses that never block the story): a circle is awake as soon as its place opens. The charge saved by
     *  older builds is kept but no longer read. */
    @Suppress("UNUSED_PARAMETER")
    fun needsCharge(id: String) = false
    /** Old saves (global thresholds): a circle that was already awake stays awake. Runs once. */
    fun migrateCharge() {
        if (p.getBoolean("chargeMig", false)) return
        World.allScenes.forEach { sd ->
            if (sd.place.id != "atelier" && sceneOpen(sd.place.id) && !circleDone(sd.place.id) && points >= sd.senseAt)
                p.edit().putLong("charge_${sd.place.id}", World.charge(sd.place.id)).apply()
        }
        p.edit().putBoolean("chargeMig", true).apply()
    }
    /** Scenes whose crystals Gogo has already announced. */
    fun sensedSeen(id: String) = p.getBoolean("sensed_$id", false)
    fun setSensedSeen(id: String) = p.edit().putBoolean("sensed_$id", true).apply()

    // ---- Materials, furniture, stickers.
    fun count(id: String) = p.getInt("mat_$id", 0)
    fun add(id: String, n: Int = 1) {
        p.edit().putInt("mat_$id", count(id) + n).putBoolean("seen_$id", true).apply()
    }
    fun seen(id: String) = p.getBoolean("seen_$id", false)
    fun canPay(cost: Map<String, Int>) = cost.all { (k, v) -> count(k) >= v }
    fun pay(cost: Map<String, Int>) { val e = p.edit(); cost.forEach { (k, v) -> e.putInt("mat_$k", count(k) - v) }; e.apply() }

    /** Furniture owned and not placed. */
    fun furniture(id: String) = p.getInt("furn_$id", 0)
    fun addFurniture(id: String, n: Int = 1) = p.edit().putInt("furn_$id", furniture(id) + n).putBoolean("made_$id", true).apply()
    fun made(id: String) = p.getBoolean("made_$id", false)
    fun placed(slot: String): String? = p.getString("slot_$slot", null)
    fun place(slot: String, furn: String) {
        val old = placed(slot)
        val e = p.edit().putString("slot_$slot", furn).putInt("furn_$furn", furniture(furn) - 1)
        if (old != null) e.putInt("furn_$old", furniture(old) + 1)
        e.apply()
    }

    /** The furniture Gogo will make during the next Walk or Study. */
    var crafting: String?
        get() = p.getString("crafting", null)
        set(v) = p.edit().putString("crafting", v).apply()

    /** A snack's boost waits for the next session. */
    var boost: Boolean
        get() = p.getBoolean("boost", false)
        set(v) = p.edit().putBoolean("boost", v).apply()

    fun hasSticker(id: String) = p.getBoolean("sticker_$id", false)
    fun addSticker(id: String) = p.edit().putBoolean("sticker_$id", true).apply()
    /** A sticker not owned yet, or null when the album is full. */
    fun nextSticker(): Sticker? = Stickers.all.firstOrNull { !hasSticker(it.id) }

    /** Pouic the otter (she/her) lives at home and joins the Walks. */
    var pouic: Boolean
        get() = p.getBoolean("pouic", false)
        set(v) = p.edit().putBoolean("pouic", v).apply()

    // ---- Settings.
    var studyEqual: Boolean
        get() = p.getBoolean("studyEqual", false)
        set(v) = p.edit().putBoolean("studyEqual", v).apply()
    var largeText: Boolean
        get() = p.getBoolean("largeText", false)
        set(v) = p.edit().putBoolean("largeText", v).apply()

    // ---- Daily step milestones already given (per day).
    fun milestonesGiven(day: String): Set<Long> =
        (p.getStringSet("ms_$day", null) ?: emptySet()).mapNotNull { it.toLongOrNull() }.toSet()
    fun giveMilestone(day: String, m: Long) {
        val s = (p.getStringSet("ms_$day", null) ?: emptySet()).toMutableSet(); s += m.toString()
        p.edit().putStringSet("ms_$day", s).apply()
    }

    // ---- Counters the goals read.
    fun counter(k: String) = p.getLong("cnt_$k", 0)
    fun bump(k: String, n: Long = 1) = p.edit().putLong("cnt_$k", counter(k) + n).apply()

    /** The archive of check-ins: newest first, one line each ("time|title|detail"). */
    fun log(): List<Triple<Long, String, String>> = (p.getString("log", "") ?: "").split('\n').filter { it.isNotBlank() }.mapNotNull {
        val a = it.split('|', limit = 3); if (a.size < 3) null else Triple(a[0].toLongOrNull() ?: 0L, a[1], a[2])
    }
    fun addLog(title: String, detail: String) {
        val line = "${GameClock.now()}|${title.replace('|', '/').replace('\n', ' ')}|${detail.replace('|', '/').replace('\n', ' ')}"
        val all = listOf(line) + (p.getString("log", "") ?: "").split('\n').filter { it.isNotBlank() }.take(199)
        p.edit().putString("log", all.joinToString("\n")).apply()
    }

    // ---- Loop fixes (2026-12-15).
    /** The highest Witchcraft level whose gift was handed out. */
    var levelPaid: Int
        get() = p.getInt("levelPaid", 1)
        set(v) = p.edit().putInt("levelPaid", v).apply()
    /** "First Walk / first Study of the day" XP bonus: the day it was last given. */
    fun firstOfDay(kind: String) = p.getString("first_$kind", null) != dayKey()
    fun markFirstOfDay(kind: String) = p.edit().putString("first_$kind", dayKey()).apply()
    /** XP for placing a piece only the first time that piece is placed. */
    fun placedOnce(id: String) = p.getBoolean("placedOnce_$id", false)
    fun markPlacedOnce(id: String) = p.edit().putBoolean("placedOnce_$id", true).apply()
    /** Snacks kept until given. */
    fun snacks(id: String) = p.getInt("snack_$id", 0)
    fun addSnack(id: String, n: Int = 1) = p.edit().putInt("snack_$id", snacks(id) + n).apply()
    fun snackTotal() = Recipes.all.filter { it.kind == RecipeKind.SNACK }.sumOf { snacks(it.id) }
    /** Gifts given today (only the first few give XP). */
    fun giftsToday() = if (p.getString("giftDay", null) == dayKey()) p.getInt("gifts", 0) else 0
    fun bumpGifts() = p.edit().putString("giftDay", dayKey()).putInt("gifts", giftsToday() + 1).apply()
    /** Pouic's hearts: every 5, she brings Gogo a present. */
    var pouicHearts: Int
        get() = p.getInt("pouicHearts", 0)
        set(v) = p.edit().putInt("pouicHearts", v).apply()
    // ---- The Critter Pen.
    fun hasCritter(id: String) = p.getBoolean("critter_$id", false)
    fun addCritter(id: String) = p.edit().putBoolean("critter_$id", true).apply()
    fun critterCount() = Critters.all.count { hasCritter(it.id) }
    /** A snack left in the pen: it lures its critter by the next check-in. */
    var penLure: String?
        get() = p.getString("penLure", null)
        set(v) = p.edit().putString("penLure", v).apply()
    /** A critter's hearts (snacks it was fed) and how many gifts it brought. */
    fun critterHearts(id: String) = p.getInt("chearts_$id", 0)
    fun critterGifts(id: String) = p.getInt("cgifts_$id", 0)
    fun setCritterHearts(id: String, h: Int, gifts: Int) = p.edit().putInt("chearts_$id", h).putInt("cgifts_$id", gifts).apply()
    /** Pen toys: owned (in the bag) and placed on their spot in the Pen. */
    fun hasToy(id: String) = p.getBoolean("toy_$id", false)
    fun addToy(id: String) = p.edit().putBoolean("toy_$id", true).apply()
    fun toyPlaced(id: String) = p.getBoolean("toyOn_$id", false)
    fun placeToy(id: String) = p.edit().putBoolean("toyOn_$id", true).apply()
    /** The Pen's starter pack was handed out (first visit). */
    var penStarter: Boolean
        get() = p.getBoolean("penStarter", false)
        set(v) = p.edit().putBoolean("penStarter", v).apply()
    /** The Pen's own lessons done so far (0 none, see PenScreen). */
    var penLesson: Int
        get() = p.getInt("penLesson", 0)
        set(v) = p.edit().putInt("penLesson", v).apply()
    // ---- Coming back.
    /** The last day the game was opened, for the welcome-back line after 2 days or more away. */
    var lastOpenDay: String?
        get() = p.getString("lastOpenDay", null)
        set(v) = p.edit().putString("lastOpenDay", v).apply()
    /** Gogo's daily note (one notification a day at most, opt-in after the first walk). 0 never asked, 1 on, 2 off. */
    var notify: Int
        get() = p.getInt("notify", 0)
        set(v) = p.edit().putInt("notify", v).apply()

    /** Saves from before the loop fixes: XP was counted from Ley energy, so their level jumps up with the new curve.
     *  Their level gifts are marked as given, so nobody gets ten gifts at once. Start over to see them one by one. */
    fun migrateLoopFixes() {
        if (p.getBoolean("loopFixes", false)) return
        val e = p.edit().putBoolean("loopFixes", true)
        if (xp > 0) e.putInt("levelPaid", level)
        e.apply()
    }

    /** The name the player typed in the prologue ("What's your name?"), for later lines. */
    var playerName: String
        get() = p.getString("playerName", "") ?: ""
        set(v) = p.edit().putString("playerName", v).apply()

    // ---- Study and Walk as optional bonuses (Raphael, 2026-12-22).
    /** Study is taught at the Tea Garden's tea break, once Kamon's places are restored; the Study button shows from then. */
    var studyOpen: Boolean
        get() = p.getBoolean("studyOpen", false)
        set(v) = p.edit().putBoolean("studyOpen", v).apply()
    /** Walk (the step counter, the walk lesson, step goals) opens at the same moment; its lesson waits for the first Study. */
    var walkOpen: Boolean
        get() = p.getBoolean("walkOpen", false)
        set(v) = p.edit().putBoolean("walkOpen", v).apply()
    /** The hour (0-23, local time) when the day's steps count, once a day. The player picks it in Settings. */
    var stepHour: Int
        get() = p.getInt("stepHour", 21)
        set(v) = p.edit().putInt("stepHour", v.coerceIn(0, 23)).apply()
    /** The ash scene ("Kamon under the ash") was played as part of the story, after the prologue. */
    var ashDone: Boolean
        get() = p.getBoolean("ashDone", false)
        set(v) = p.edit().putBoolean("ashDone", v).apply()

    /** Saves from before 2026-12-22: a player already past the tutorial keeps Study and Walk, and never gets the ash
     *  scene pushed on them. Runs once. */
    fun migrateBonus() {
        if (p.getBoolean("bonusMig", false)) return
        val e = p.edit().putBoolean("bonusMig", true)
        // Their Study lesson counts as seen: it speaks of the tea break after Kamon, which they may not be at.
        if (tutorial >= Tutorial.DONE) e.putBoolean("studyOpen", true).putBoolean("walkOpen", true).putBoolean("g_study", true)
        if (tutorial > Tutorial.INTRO) e.putBoolean("ashDone", true)
        e.apply()
    }

    /** Start over: this save only. */
    /** Start over. The new game never has walks to move over to the connection bar (Connection.sync). */
    fun wipe() = p.edit().clear().putBoolean("linkMig", true).apply()
}
