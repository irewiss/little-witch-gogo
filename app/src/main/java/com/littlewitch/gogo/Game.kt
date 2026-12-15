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
) {
    val isWalk get() = walkSteps > 0
}

/** The rules of the new loop, apart from the screens. */
object Game {
    /** Steps that make a Walk worth a check-in. */
    const val WALK_MIN = 100L

    fun findsText(finds: Map<String, Int>): String {
        val parts = finds.entries.sortedByDescending { it.value }.map { (id, n) ->
            val name = Materials.byId(id)?.name?.lowercase() ?: id
            if (n == 1) "a $name" else "$n ${name}s"
        }
        return when (parts.size) {
            0 -> "nothing this time"
            1 -> parts[0]
            else -> parts.dropLast(1).joinToString(", ") + " and " + parts.last()
        }
    }

    /** Where the next Walk goes: the chosen Location, else the next new one, else home. */
    fun walkTarget(save: Save): Loc {
        val reached = World.reached(save.points)
        return World.loc(save.destination)?.takeIf { it in reached } ?: World.next(save.points) ?: reached.last()
    }

    fun dueCheckIn(ctx: Context): Boolean =
        Study.get(ctx).state == Study.State.DONE || (Steps.pending(ctx) >= WALK_MIN && Study.get(ctx).state != Study.State.RUNNING)

    /** Scenes whose crystals Gogo can sense now (open, circle not done, threshold reached). */
    fun sensable(save: Save): List<SceneDef> = World.locations.filter { it in World.reached(save.points) }.flatMap { it.scenes }
        .filter { save.sceneOpen(it.place.id) && !save.circleDone(it.place.id) && save.points >= it.senseAt && (it.place.id != "atelier" || save.tutorial >= Tutorial.RUNES) }

    private fun roll(pool: List<String>, n: Int, out: MutableMap<String, Int>) {
        repeat(n) { val m = pool[Random.nextInt(pool.size)]; out[m] = (out[m] ?: 0) + 1 }
    }

    /**
     * Gathers what happened since the last check-in (a Walk, a Study session, or both), adds it to the save and
     * returns the recap, or null when there is nothing to show.
     */
    fun checkIn(ctx: Context, save: Save, tutorial: Boolean = false): Recap? {
        val study = Study.get(ctx)
        val studyDone = study.state == Study.State.DONE
        val steps = if (tutorial) 0L else Steps.pending(ctx).let { if (it >= WALK_MIN) it else 0L }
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
        save.xp = save.xp + points

        // Finds: a Walk finds things of the Location it heads to; a Study session finds things at home.
        val finds = LinkedHashMap<String, Int>()
        val target = walkTarget(save)
        if (steps > 0) roll(target.materials, (1 + steps / 300).toInt().coerceAtMost(12), finds)
        if (studyMin > 0) roll(Materials.study, (1 + studyMin / 5).coerceAtMost(12), finds)
        if (tutorial) { finds["twig"] = (finds["twig"] ?: 0) + 2; finds["wick"] = (finds["wick"] ?: 0) + 1 }

        // Step milestones of the day.
        val day = dayKey()
        val given = save.milestonesGiven(day)
        val ms = World.MILESTONES.filter { it <= Steps.today(ctx) && it !in given }
        ms.forEach { m ->
            save.giveMilestone(day, m)
            roll(target.materials, World.milestoneFinds(m), finds)
            save.xp = save.xp + World.milestoneXp(m)
        }
        finds.forEach { (k, v) -> save.add(k, v) }

        // A sticker for an unbroken Study session (even 5 minutes), and for the "healthy day".
        var sticker: Sticker? = null
        if ((studyDone && study.unbroken && studyMin >= (if (study.auto) Study.AUTO_MILESTONES.first() else 1) && !tutorial) || 7_000L in ms) {
            sticker = save.nextSticker()?.also { save.addSticker(it.id) }
        }

        // The furniture she was making.
        val made = Recipes.byId(save.crafting)?.also { save.addFurniture(it.id); save.crafting = null }

        if (studyMin > 0) save.bump("studyMin", studyMin.toLong())
        if (steps > 0) Steps.take(ctx)
        if (studyDone) Study.clear(ctx)

        val newLocs = World.reached(save.points).filter { it !in reachedBefore }
        newLocs.forEach { l -> save.openScene(l.scenes.first().place.id) }
        val sensed = sensable(save).filter { !save.sensedSeen(it.place.id) }
        val levelAfter = save.level
        // Pouic follows Gogo home from her first Walk, and comes along on every Walk after that.
        val pouicNew = steps > 0 && !save.pouic
        if (pouicNew) { save.pouic = true; finds["shell"] = (finds["shell"] ?: 0) + 1; save.add("shell") }

        // The dialogue: the walk or study block, then news.
        val tokens = mapOf("steps" to "%,d".format(steps), "minutes" to studyMin.toString(), "place" to target.name,
            "finds" to findsText(finds))
        val beats = mutableListOf<Dialogue.Beat>()
        when {
            tutorial -> beats += Dialogue.block(ctx, "tutorial_study_back", tokens)
            steps > 0 -> beats += Dialogue.block(ctx, "walk_back", tokens)
            studyDone && !study.unbroken && study.elapsedMs < study.totalMs -> beats += Dialogue.block(ctx, "study_short", tokens)
            else -> beats += Dialogue.block(ctx, "study_back", tokens)
        }
        if (pouicNew) beats += Dialogue.block(ctx, "pouic_joins", tokens)
        if (made != null) beats += Dialogue.block(ctx, "made_furniture", tokens + ("item" to made.name))
        if (levelAfter > levelBefore) beats += Dialogue.block(ctx, "levelup", tokens)
        if (!tutorial) {
            newLocs.forEach { l -> beats += Dialogue.block(ctx, "arrive", tokens + ("location" to l.name)); save.setArrived(l.id) }
            sensed.forEach { s -> beats += Dialogue.block(ctx, "sense", tokens + ("scene" to s.place.name)); save.setSensedSeen(s.place.id) }
        }

        val title = buildString {
            if (steps > 0) append("Walk: ${"%,d".format(steps)} steps toward ${target.name}")
            if (steps > 0 && studyMin > 0) append(" · ")
            if (studyMin > 0) append("Study: $studyMin min")
        }
        save.addLog(title, "+${"%,d".format(points)} points · found ${findsText(finds)}" + (made?.let { " · made a ${it.name}" } ?: ""))

        return Recap(steps, studyMin, studyDone && study.unbroken, studyDone && study.elapsedMs >= study.totalMs, points, dayOne, boosted,
            finds, ms, sticker, made, levelBefore, levelAfter, if (tutorial) emptyList() else newLocs, if (tutorial) emptyList() else sensed,
            target.id, beats, pouic = steps > 0 && save.pouic)
    }

    // ---- Crafting.
    fun known(save: Save) = Recipes.all.filter { it.level <= save.level }

    /** Furniture: Gogo makes it during the next Walk or Study. Snacks: made now, the boost waits for the next session. */
    fun craft(save: Save, r: Recipe): Boolean {
        if (!save.canPay(r.cost)) return false
        if (r.kind == RecipeKind.FURNITURE && save.crafting != null) return false
        save.pay(r.cost)
        if (r.kind == RecipeKind.FURNITURE) save.crafting = r.id else save.boost = true
        save.bump("crafted")
        return true
    }

    // ---- Decoration spots.
    fun slotOpen(save: Save, slot: Slot) = save.level >= (World.slotLevel[slot.id] ?: 1)
}
