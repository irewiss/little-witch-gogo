package com.littlewitch.gogo

import android.content.Context
import kotlin.random.Random

/** One check-in: everything that happened since the last one, already added to the save. */
data class Recap(
    val walkSteps: Long,
    val studyMin: Int,
    /** A Study session finished with no pause. */
    val unbroken: Boolean,
    /** The Study session ran to its end (not stopped early). */
    val studyFull: Boolean,
    val points: Long,
    val dayOne: Boolean,
    val boosted: Boolean,
    val finds: Map<String, Int>,
    val milestones: List<Long>,
    val sticker: Sticker?,
    val made: Recipe?,
    val levelBefore: Int,
    val levelAfter: Int,
    val newLocations: List<Loc>,
    val sensed: List<SceneDef>,
    /** The Location whose Trail the walk recap shows. */
    val trailLoc: Int,
    val beats: List<Dialogue.Beat>,
    /** Pouic came along on this Walk (or joined Gogo on it). */
    val pouic: Boolean = false,
    /** Witchcraft XP from this check-in. */
    val xp: Long = 0L,
    /** A critter that joined the Critter Pen. */
    val critter: Critter? = null,
    /** What the Witchcraft levels reached gave (one line each). */
    val gifts: List<String> = emptyList(),
    /** A small walk with no news: a short toast instead of the full recap (loop fix 3). */
    val quick: Boolean = false,
    /** Seconds of Study, for a session under a minute (the tutorial's 15 s, a circle filled in 40 s). */
    val studySec: Int = 0,
) {
    val isWalk get() = walkSteps > 0
}

/** The rules of the new loop, apart from the screens. */
object Game {
    /** Steps that make a Walk worth a check-in. */
    const val WALK_MIN = 100L
    /** Under this many steps, with no news, the check-in is a short toast (loop fix 3). */
    const val QUICK_MAX = 1_000L
    /** Chances that a critter comes home with a Walk of 1,000+ steps, or out of an unbroken 15-minute Study. */
    const val CRITTER_WALK_PCT = 35
    const val CRITTER_STUDY_PCT = 50

    /** "a" or "an" before [s] (review 2026-12-25: the found card read "a twig, a acorn and a leaf"). */
    fun aOrAn(s: String): String = (if (s.firstOrNull()?.lowercaseChar()?.let { it in "aeiou" } == true) "an " else "a ") + s
    /** Materials counted as a heap, not one by one: "some moss", "3 moss". */
    private val MASS = setOf("moss", "sea_glass", "cloud_wool", "ink", "notes", "moonmint")

    fun findsText(finds: Map<String, Int>): String {
        val parts = finds.entries.sortedByDescending { it.value }.map { (id, n) ->
            val name = Materials.byId(id)?.name?.lowercase() ?: id
            when {
                id in MASS -> if (n == 1) "some $name" else "$n $name"
                n == 1 -> aOrAn(name)
                id == "leaf" -> "$n leaves"
                id == "star_anise" -> "$n $name"
                else -> "$n ${name}s"
            }
        }
        return when (parts.size) {
            0 -> "nothing this time"
            1 -> parts[0]
            else -> parts.dropLast(1).joinToString(", ") + " and " + parts.last()
        }
    }

    /**
     * Where a Walk finds things: the town Gogo is in (review 2026-12-25). "Send my Walks here" on the map is hidden, since
     * finds now come from the places we clean; an older save's choice (save.destination) is kept but no longer read. To
     * bring the choice back: show the button in MapScreen.LocationCard and read save.destination here first.
     */
    fun walkTarget(save: Save): Loc {
        val reached = World.open(save)
        return World.locOf(Places.byId(save.scene) ?: Places.ATELIER)?.takeIf { it in reached } ?: reached.last()
    }

    /** Steps are counted once a day, at the player's hour (Steps.due). */
    fun walkWaiting(ctx: Context, save: Save): Boolean = Steps.due(ctx, save) && Steps.pending(ctx) >= WALK_MIN

    fun dueCheckIn(ctx: Context, save: Save): Boolean =
        Study.get(ctx).state == Study.State.DONE || (walkWaiting(ctx, save) && Study.get(ctx).state != Study.State.RUNNING)

    /** Scenes whose crystals Gogo can sense now (open, circle not done, threshold reached). */
    /**
     * I6 (review 2026-12-24): after "welcome back", one line from Gogo that says where the story stands: Kamon's circles,
     * a town begun, or the choice of the next town (gogo.txt welcome_where_*).
     */
    fun whereWeWere(ctx: Context, save: Save): List<Dialogue.Beat> {
        val home = World.HOME
        if (!World.restored(save, home)) {
            val n = home.scenes.count { save.circleDone(it.place.id) }
            return if (n == 0) Dialogue.block(ctx, "welcome_where_town", mapOf("town" to "Kamon"))
                else Dialogue.block(ctx, "welcome_where_kamon", mapOf("n" to n.toString(), "m" to home.scenes.size.toString()))
        }
        World.open(save).firstOrNull { l -> l.id != home.id && !World.restored(save, l) && l.scenes.any { save.circleDone(it.place.id) } }
            ?.let { return Dialogue.block(ctx, "welcome_where_town", mapOf("town" to it.name)) }
        return if (World.townsWaiting(save)) Dialogue.block(ctx, "welcome_where_pick") else emptyList()
    }

    fun sensable(save: Save): List<SceneDef> = World.open(save).flatMap { it.scenes }
        // Every open circle is awake (Raphael, 2026-12-22: no Study minutes needed). The Atelier's waits for the tutorial.
        .filter { save.sceneOpen(it.place.id) && !save.circleDone(it.place.id) && (it.place.id != "atelier" || save.tutorial >= Tutorial.RUNES) }

    /**
     * Where a session's Ley energy wakes a circle: Study charges the Scene Gogo studies in. A Walk charges the Scene she
     * set out from or, when that one has nothing left to wake, the first sleeping circle in story order, so a walk is
     * never worth less than a Study (Raphael's rule).
     */
    fun chargeTarget(save: Save, walk: Boolean): String? {
        val here = save.scene
        if (save.needsCharge(here)) return here
        return if (walk) World.allScenes.firstOrNull { save.needsCharge(it.place.id) }?.place?.id else null
    }

    private fun roll(pool: List<String>, n: Int, out: MutableMap<String, Int>) {
        repeat(n) { val m = pool[Random.nextInt(pool.size)]; out[m] = (out[m] ?: 0) + 1 }
    }

    /**
     * Gathers what happened since the last check-in (a Walk, a Study session, or both), adds it to the save and
     * returns the recap, or null when there is nothing to show.
     */
    fun checkIn(ctx: Context, save: Save, tutorial: Boolean = false, welcomeBack: Boolean = false): Recap? {
        val study = Study.get(ctx)
        val studyDone = study.state == Study.State.DONE
        // Steps count once a day, at the player's hour: before it, a Study check-in leaves them waiting.
        val walkNow = !tutorial && Steps.due(ctx, save)
        val steps = if (!walkNow) 0L else Steps.pending(ctx).let { if (it >= WALK_MIN) it else 0L }
        if (!studyDone && steps == 0L) return null
        val stepsDayOne = if (steps > 0) Steps.pendingDayOne(ctx) else 0L
        val levelBefore = save.level
        val reachedBefore = World.reached(save.points)

        // Points: steps 1 each, Study 50 a minute (100 with the accessibility option); day one x3; a snack +20%.
        val studyMin = if (studyDone) study.minutesDone else 0
        val studyRate = if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN
        val dayOne = save.isDayOne()
        // Study counts to the second, so even the 30-second tutorial session moves the bar.
        val studyMs = if (studyDone) study.elapsedMs else 0L
        val base = steps * World.POINTS_PER_STEP + stepsDayOne * World.POINTS_PER_STEP * (World.DAY_ONE_MULT - 1) +
            studyMs * studyRate * (if (dayOne) World.DAY_ONE_MULT else 1L) / 60_000L
        val boosted = save.boost && base > 0
        val points = if (boosted) base * (100 + World.BOOST_PCT) / 100 else base
        if (boosted) save.boost = false
        save.points = save.points + points
        // The same energy wakes a sleeping magic circle (Scene unlock, 2026-12-15).
        if (!tutorial && points > 0) {
            val walkBase = steps + stepsDayOne * (World.DAY_ONE_MULT - 1)
            val ws = if (steps > 0 && base > 0) points * walkBase / base else 0L  // the walk's share
            if (points - ws > 0) chargeTarget(save, walk = false)?.let { id -> save.addCharge(id, points - ws) }
            if (ws > 0) chargeTarget(save, walk = true)?.let { id -> save.addCharge(id, ws) }
        }
        // Witchcraft XP comes from doing things, not from the amount (loop fix 6).
        var xp = 0L
        if (steps > 0) {
            xp += Xp.WALK + (steps / 100).coerceAtMost(100)
            if (save.firstOfDay("walk")) { xp += Xp.FIRST_OF_DAY; save.markFirstOfDay("walk") }
        }
        if (studyDone) {
            xp += Xp.STUDY + (studyMin * 5L).coerceAtMost(150)
            if (!tutorial && save.firstOfDay("study")) { xp += Xp.FIRST_OF_DAY; save.markFirstOfDay("study") }
        }

        // Finds: a Walk finds things of the Location it heads to; a Study session finds things at home.
        val finds = LinkedHashMap<String, Int>()
        val target = walkTarget(save)
        if (steps > 0) roll(target.materials, (1 + steps / 300).toInt().coerceAtMost(12), finds)
        // Study finds: half Gogo's study things, half the materials of the place she studies in, so Study alone can
        // make every recipe (loop fix 2). Studying in another Location is worth a teleport.
        if (studyMin > 0) {
            val n = (1 + studyMin / 5).coerceAtMost(12)
            val here = World.locOf(Places.byId(save.scene) ?: Places.ATELIER) ?: World.HOME
            roll(Materials.study, (n + 1) / 2, finds)
            roll(here.materials, n / 2, finds)
        }
        if (tutorial) { finds["twig"] = (finds["twig"] ?: 0) + 2; finds["wick"] = (finds["wick"] ?: 0) + 1 }
        // A snack given to Gogo (review 2026-12-25): its bonus is now finds, because Ley energy no longer opens anything.
        if (boosted) roll(if (steps > 0) target.materials else (World.locOf(Places.byId(save.scene) ?: Places.ATELIER) ?: World.HOME).materials, SNACK_FINDS, finds)

        // Step milestones of the day.
        val day = dayKey()
        val given = save.milestonesGiven(day)
        val ms = if (!walkNow) emptyList() else World.MILESTONES.filter { it <= Steps.today(ctx) && it !in given }
        ms.forEach { m ->
            save.giveMilestone(day, m)
            roll(target.materials, World.milestoneFinds(m), finds)
            xp += World.milestoneXp(m)
        }
        // Step goals of days the game was not opened (or not checked in) are still paid (loop fix 4).
        val missed = mutableListOf<Long>()
        if (walkNow) {
            Steps.pastDays(ctx).filterKeys { it != day }.forEach { (d, total) ->
                val got = save.milestonesGiven(d)
                World.MILESTONES.filter { it <= total && it !in got }.forEach { m ->
                    save.giveMilestone(d, m); missed += m
                    roll(target.materials, World.milestoneFinds(m), finds)
                    xp += World.milestoneXp(m)
                }
            }
            Steps.takePast(ctx)
        }
        finds.forEach { (k, v) -> save.add(k, v) }

        // A sticker for an unbroken Study session (even 5 minutes), and for the "healthy day".
        var sticker: Sticker? = null
        if ((studyDone && study.unbroken && studyMin >= (if (study.auto) Study.AUTO_MILESTONES.first() else 1) && !tutorial) || 7_000L in ms || 7_000L in missed) {
            sticker = save.nextSticker()?.also { save.addSticker(it.id) }
        }

        // The furniture she was making.
        val made = Recipes.byId(save.crafting)?.also { save.addFurniture(it.id); save.crafting = null }

        if (studyMin > 0) save.bump("studyMin", studyMin.toLong())
        if (steps > 0) { Steps.take(ctx); Steps.markPaid(ctx) }
        if (studyDone) Study.clear(ctx)

        val newLocs = World.reached(save.points).filter { it !in reachedBefore }
        newLocs.forEach { l -> save.openScene(l.scenes.first().place.id) }
        val sensed = sensable(save).filter { !save.sensedSeen(it.place.id) }
        // Pouic follows Gogo home from her first Walk, and comes along on every Walk after that.
        // Pouic joins on the first Walk; a player who can't walk meets her at the first Study after the walking lesson.
        val pouicNew = !save.pouic && (steps > 0 || (studyDone && !tutorial && save.p.getBoolean("g_steps", false)))
        if (pouicNew) { save.pouic = true; finds["shell"] = (finds["shell"] ?: 0) + 1; save.add("shell") }

        // A critter for the Critter Pen: one at most per check-in, so each stays a small event.
        // A snack left in the pen always brings its critter; then the healthy day, a long walk, a long unbroken Study.
        var critter: Critter? = null
        var rushSnacks = false
        if (!tutorial) {
            fun missing(list: List<Critter>) = list.filter { !save.hasCritter(it.id) }
            critter = save.penLure?.let { lure -> missing(Critters.all.filter { it.lure == lure }).firstOrNull() ?: missing(Critters.all).randomOrNull() }
                ?: (if (7_000L in ms || 7_000L in missed) missing(listOf(Critters.healthy)).firstOrNull() else null)
                ?: (if (steps >= QUICK_MAX && !pouicNew && Random.nextInt(100) < CRITTER_WALK_PCT) missing(Critters.all.filter { it.loc == target.id }).randomOrNull() else null)
                ?: (if (studyDone && study.unbroken && studyMin >= 15 && Random.nextInt(100) < CRITTER_STUDY_PCT) missing(Critters.study).randomOrNull() else null)
            // The starter rush: until the Pen holds Rush.RUSH critters, every real Study or short walk brings one.
            val rush = save.critterCount() < Rush.RUSH && ((studyDone && studyMs >= Rush.STUDY_MS) || steps >= Rush.STEPS)
            if (critter == null && rush) critter = Critters.next(save)
            if (rush) { save.addSnack("moonmint_tea", 1); save.addSnack("acorn_cookie", Rush.SNACKS - 1); rushSnacks = true }
            if (save.penLure != null) save.penLure = null
            critter?.let { save.addCritter(it.id); xp += Xp.NEW_CRITTER }
        }
        if (!tutorial) Away.addActive(save, studyMin, steps)
        save.xp = save.xp + xp
        val gifts = (if (rushSnacks) listOf("**${Rush.SNACKS} snacks** for your critters") else emptyList()) + payLevels(save)
        val levelAfter = save.level
        // The dialogue: the walk or study block, then news.
        val tokens = mapOf("steps" to "%,d".format(steps), "minutes" to studyMin.toString(), "place" to target.name,
            "finds" to findsText(finds))
        val beats = mutableListOf<Dialogue.Beat>()
        if (welcomeBack) beats += Dialogue.block(ctx, "welcome_back", tokens) + whereWeWere(ctx, save)
        when {
            tutorial -> beats += Dialogue.block(ctx, "tutorial_study_back", tokens)
            steps > 0 -> beats += Dialogue.block(ctx, "walk_back", tokens)
            studyDone && !study.unbroken && study.elapsedMs < study.totalMs -> beats += Dialogue.block(ctx, "study_short", tokens)
            else -> beats += Dialogue.block(ctx, "study_back", tokens)
        }
        if (pouicNew) beats += Dialogue.block(ctx, if (steps > 0) "pouic_joins" else "pouic_joins_home", tokens)
        if (made != null) beats += Dialogue.block(ctx, "made_furniture", tokens + ("item" to made.name))
        if (levelAfter > levelBefore) beats += Dialogue.block(ctx, "levelup", tokens)
        critter?.let { beats += Dialogue.block(ctx, "critter_joins", tokens + ("critter" to it.name)) }
        if (!tutorial) {
            newLocs.forEach { l -> beats += Dialogue.block(ctx, "arrive", tokens + ("location" to l.name)); save.setArrived(l.id) }
            // No "The magic circle in X just woke up!" any more (review 2026-12-25): places open by cleaning and by drawing
            // constellations, and each opening is announced when it happens. The first Study after Kamon read that line
            // once for every new town (the Grove, the Caravan, the temple...), about circles that had not woken at all.
            sensed.forEach { s -> save.setSensedSeen(s.place.id) }
        }

        val title = buildString {
            if (steps > 0) append("Walk: ${"%,d".format(steps)} steps toward ${target.name}")
            if (steps > 0 && studyDone) append(" · ")
            if (studyMin > 0) append("Study: $studyMin min")
            else if (studyDone) append("Study: ${studyMs / 1_000L} s")
        }
        save.addLog(title, (if (World.leyMatters(save)) "+${"%,d".format(points)} Ley energy · " else "+$xp XP · ") + "found ${findsText(finds)}" + (made?.let { " · made ${aOrAn(it.name)}" } ?: ""))

        val allMs = ms + missed
        val quick = !tutorial && !welcomeBack && steps in WALK_MIN until QUICK_MAX && !studyDone && levelAfter == levelBefore &&
            newLocs.isEmpty() && sensed.isEmpty() && made == null && !pouicNew && sticker == null && allMs.isEmpty() && critter == null && gifts.isEmpty()
        return Recap(steps, studyMin, studyDone && study.unbroken, studyDone && study.elapsedMs >= study.totalMs, points, dayOne, boosted,
            finds, allMs, sticker, made, levelBefore, levelAfter, if (tutorial) emptyList() else newLocs, if (tutorial) emptyList() else sensed,
            target.id, beats, pouic = steps > 0 && save.pouic, xp = xp, critter = critter, gifts = gifts, quick = quick,
            studySec = (studyMs / 1_000L).toInt())
    }

    // ---- Witchcraft levels (loop fix 1): every level up to 20 gives something; the gifts are handed out once.
    /** Hands out the gifts of the levels reached since the last call. Returns one line per gift. */
    fun payLevels(save: Save): List<String> {
        val out = mutableListOf<String>()
        while (save.levelPaid < save.level) {
            val n = save.levelPaid + 1
            when (Levels.gifts[n]) {
                Levels.Gift.STICKER -> save.nextSticker()?.let { save.addSticker(it.id); out += "Sticker: **${it.name}**" }
                Levels.Gift.CRITTER -> (Critters.levelGifts.firstOrNull { !save.hasCritter(it.id) } ?: Critters.all.firstOrNull { !save.hasCritter(it.id) })
                    ?.let { save.addCritter(it.id); out += "**${it.name}** joined my Critter Pen!" }
                Levels.Gift.BUNDLE -> {
                    val b = LinkedHashMap<String, Int>(); roll(walkTarget(save).materials, 5, b)
                    b.forEach { (k, v) -> save.add(k, v) }; out += "A bag of materials: ${findsText(b)}"
                }
                Levels.Gift.SNACKS -> { save.addSnack("moonmint_tea", 2); out += "**2 Moonmint teas**" }
                null -> {}
            }
            save.levelPaid = n
        }
        return out
    }

    // ---- Snacks (loop fix 5): kept, then given.
    /** Gives a snack to "gogo" (+20% on the next session), "pouic" (a heart; 5 hearts = her present) or "pen" (a lure).
     *  Returns what happened, in the player's words, or null when there is no such snack. */
    fun give(save: Save, snack: String, to: String): String? {
        val r = Recipes.byId(snack) ?: return null
        if (save.snacks(snack) <= 0) return null
        if (to == "pen" && save.penLure != null) return null
        save.addSnack(snack, -1)
        if (save.giftsToday() < Xp.GIFTS_A_DAY) save.xp = save.xp + Xp.GIFT
        save.bumpGifts()
        return when (to) {
            "gogo" -> { save.boost = true; "I loved the ${r.name}! On our next **Walk** or **Study**, I'll bring back **$SNACK_FINDS more finds**." }
            "pouic" -> {
                save.pouicHearts = save.pouicHearts + 1
                if (save.pouicHearts % 5 == 0) {
                    val st = save.nextSticker()
                    if (st != null) { save.addSticker(st.id); "Pouic loves you! She brought you a sticker: **${st.name}**!" }
                    else { save.add("shell", 2); save.add("sea_glass", 1); "Pouic loves you! She brought you **2 snail shells** and **a sea glass**!" }
                } else "Pouic loved the ${r.name}! ♥ ${save.pouicHearts % 5}/5"
            }
            else -> { save.penLure = snack; "The ${r.name} is in the Pen. A critter will come for it by your next Walk or Study!" }
        }
    }

    // ---- The Critter Pen (starter rush, 2026-12-18).
    /** A snack left in the trough: the critter is decided and added now; the Pen shows it hopping in a moment later. */
    fun lure(save: Save, snack: String): Critter? {
        if (save.snacks(snack) <= 0) return null
        val c = Critters.next(save, snack) ?: return null
        save.addSnack(snack, -1)
        save.addCritter(c.id)
        save.xp = save.xp + Xp.NEW_CRITTER
        save.addLog("A new critter", "${c.name} came for the ${Recipes.byId(snack)?.name ?: "snack"}")
        return c
    }

    /** What feeding a critter did: hearts now, hearts needed, and a gift line (with the toy, if it was one). */
    class Fed(val hearts: Int, val need: Int, val gift: String?, val toy: PenToy?)

    fun feed(save: Save, critter: String, snack: String): Fed? {
        if (save.snacks(snack) <= 0) return null
        save.addSnack(snack, -1)
        if (save.giftsToday() < Xp.GIFTS_A_DAY) save.xp = save.xp + Xp.GIFT
        save.bumpGifts()
        val gifts = save.critterGifts(critter)
        val need = Rush.heartsFor(gifts)
        val h = save.critterHearts(critter) + 1
        if (h < need) { save.setCritterHearts(critter, h, gifts); return Fed(h, need, null, null) }
        save.setCritterHearts(critter, 0, gifts + 1)
        val name = Critters.byId(critter)?.name ?: "Your critter"
        val toy = PenToys.all.filter { !save.hasToy(it.id) }.randomOrNull()
        if (toy != null) { save.addToy(toy.id); return Fed(need, need, "$name brought you a **${toy.name}** for the Pen!", toy) }
        val b = LinkedHashMap<String, Int>(); roll(walkTarget(save).materials, 3, b)
        b.forEach { (k, v) -> save.add(k, v) }
        return Fed(need, need, "$name brought you ${findsText(b)}!", null)
    }

    /** The Pen's first visit: one critter waiting, snacks and toys to start with, and Pouic's basket for home. */
    fun penStarter(save: Save): Critter? {
        if (save.penStarter) return null
        save.penStarter = true
        save.addSnack("moonmint_tea", 3); save.addSnack("acorn_cookie", 2)
        PenToys.starter.forEach { save.addToy(it) }
        if (!save.made("pouic_basket")) save.addFurniture("pouic_basket")
        return Critters.next(save)?.also { save.addCritter(it.id); save.xp = save.xp + Xp.NEW_CRITTER }
    }

    // ---- Crafting.
    fun known(save: Save) = Recipes.all.filter { it.level <= save.level }

    /**
     * Furniture and snacks are made at once. Until 2026-12-25 furniture waited for the next Study or for the day's steps
     * to count (21:00 by default) once Study and Walk were unlocked: the active game has no forced waiting (Raphael,
     * 2026-12-22), and the Atelier is where finds turn into furniture. Study and walks still bring the materials.
     */
    fun craft(save: Save, r: Recipe): Boolean {
        if (!save.canPay(r.cost)) return false
        save.pay(r.cost)
        if (r.kind == RecipeKind.FURNITURE) save.addFurniture(r.id) else save.addSnack(r.id)
        save.bump("crafted")
        return true
    }

    /** Furniture never waits any more (see [craft]). Kept so the screens that asked still compile and say "at once". */
    @Suppress("UNUSED_PARAMETER") fun buildsLater(save: Save) = false

    /** A piece an older save queued before furniture was made at once: it is finished now. Returns it, or null. */
    fun finishQueued(save: Save): Recipe? {
        val r = Recipes.byId(save.crafting) ?: return null
        save.addFurniture(r.id); save.crafting = null
        return r
    }

    /** Materials found when a place is cleaned (review 2026-12-25: cleaning is where things are found now). */
    const val CLEAN_FINDS = 3
    /** Extra finds on the next Walk or Study after a snack given to Gogo. */
    const val SNACK_FINDS = 2

    /**
     * A place is clean (its red crystal pulled out): Gogo finds a few of its town's materials under the cover. They go
     * in the bag at once and the day is written in the Journal. Returns what she found.
     */
    fun cleanFinds(save: Save, place: Place, word: String): Map<String, Int> {
        val pool = World.locOf(place)?.materials ?: World.HOME.materials
        val finds = LinkedHashMap<String, Int>()
        roll(pool, CLEAN_FINDS, finds)
        finds.forEach { (k, v) -> save.add(k, v) }
        save.addLog("${place.name} is clean", "Found under the $word: ${findsText(finds)}")
        return finds
    }

    /**
     * A place's circle is done: when it was the last place of its town, ley lines open to every town joined to it by a
     * road (2026-12-24: each town's constellations open the next ley lines, so the player picks among 2 or 3 towns).
     * Returns the towns that just opened.
     */
    fun townRestored(save: Save, place: String): List<Loc> {
        val loc = World.locations.firstOrNull { l -> l.scenes.any { it.place.id == place } } ?: return emptyList()
        if (!World.restored(save, loc)) return emptyList()
        return openAround(save, loc)
    }

    /** Opens the first place of every town joined to [loc] by a road. Returns the towns that just opened. */
    private fun openAround(save: Save, loc: Loc): List<Loc> {
        val open = World.open(save)
        val opened = World.neighbours(loc).filter { it !in open }
        opened.forEach { n ->
            save.openScene(n.scenes.first().place.id)
            // The first four keep their walking thresholds in step, so the old walking line never points at an open town.
            if (n.reachAt != World.FAR && save.points < n.reachAt) save.points = n.reachAt
        }
        return opened
    }

    /**
     * Saves from before the open map (2026-12-24), or a town restored while the game closed: every restored town has
     * the towns around it open. The map plays their lines the next time it opens.
     */
    fun syncTowns(save: Save) {
        if (save.tutorial < Tutorial.DONE) return
        World.locations.filter { World.restored(save, it) }.forEach { openAround(save, it) }
    }

    // ---- Decoration spots.
    fun slotOpen(save: Save, slot: Slot) = save.level >= (World.slotLevel[slot.id] ?: 1)
    /** Something in the bag can go into [s] (the study desk only on the desk spot). */
    fun fits(save: Save, s: Slot) = Recipes.all.any { it.kind == RecipeKind.FURNITURE && save.furniture(it.id) > 0 &&
        ((it.id == "study_desk") == (s.id == "desk")) && (s.id == "desk" || Furn.fits(it.id, s.kind)) }
    /** An open, empty spot of [p] that a piece in the bag fits: Decorate has something to show there. */
    fun placeable(save: Save, p: Place) = p.slots.any { slotOpen(save, it) && save.placed(it.id) == null && fits(save, it) }
}
