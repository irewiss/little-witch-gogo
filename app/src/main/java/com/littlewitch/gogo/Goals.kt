package com.littlewitch.gogo

import android.content.Context
import kotlin.random.Random

/**
 * Gogo's To-Go List (concept v3): 3 concrete goals at a time, each with a button that takes the player there.
 * Each goal gives Witchcraft XP and materials; all 3 in one day give a gift box (a sure sticker, a small chance of
 * a piece of furniture). The story never waits on these.
 */
object Goals {
    enum class Go { WALK, STUDY, CRAFT, DECORATE, MAP, SEARCH }
    enum class Kind(val go: Go) { STEPS(Go.WALK), STUDY(Go.STUDY), CRAFT(Go.CRAFT), PLACE(Go.DECORATE), TELEPORT(Go.MAP), SEARCH(Go.SEARCH), DESK(Go.CRAFT) }

    data class Goal(val kind: Kind, val target: Long, val base: Long) {
        val text: String get() = when (kind) {
            Kind.STEPS -> "Walk ${"%,d".format(target)} steps today"
            Kind.STUDY -> "Study for $target minutes"
            Kind.CRAFT -> "Craft something with me"
            Kind.PLACE -> "Place a decoration at home"
            // Counts a move to another town (Mouhtsue...), not another place in the same one (review 2026-12-16).
            Kind.TELEPORT -> "Teleport to another town"
            Kind.SEARCH -> "Wake a magic circle"
            Kind.DESK -> "Craft me a study desk"
        }
        fun progress(ctx: Context, save: Save): Long = when (kind) {
            Kind.STEPS -> Steps.today(ctx)
            Kind.STUDY -> save.counter("studyMin") - base
            Kind.CRAFT -> save.counter("crafted") - base
            Kind.PLACE -> save.counter("placed") - base
            Kind.TELEPORT -> save.counter("teleported") - base
            Kind.SEARCH -> save.counter("searched") - base
            Kind.DESK -> if (save.made("study_desk")) 1L else 0L
        }
        fun done(ctx: Context, save: Save) = progress(ctx, save) >= target
        fun encode() = "${kind.name}:$target:$base"
    }

    const val XP = 150L

    private fun decode(s: String?): Goal? = s?.split(':')?.takeIf { it.size == 3 }?.let {
        val k = Kind.entries.firstOrNull { e -> e.name == it[0] } ?: return null
        Goal(k, it[1].toLongOrNull() ?: return null, it[2].toLongOrNull() ?: return null)
    }

    private fun counterOf(k: Kind) = when (k) {
        Kind.STUDY -> "studyMin"; Kind.CRAFT -> "crafted"; Kind.PLACE -> "placed"
        Kind.TELEPORT -> "teleported"; Kind.SEARCH -> "searched"; Kind.STEPS -> ""; Kind.DESK -> ""
    }

    private fun fresh(ctx: Context, save: Save, avoid: Set<Kind>): Goal {
        // One of the first goals: the study desk, until she has one.
        // Study and Walk goals only once those are unlocked (Raphael, 2026-12-22: optional bonuses, taught later).
        if (save.studyOpen && Kind.DESK !in avoid && !save.made("study_desk") && save.crafting != "study_desk") return Goal(Kind.DESK, 1L, 0L)
        val pool = Kind.entries.filter { it !in avoid }.filter {
            when (it) {
                Kind.SEARCH -> Game.sensable(save).isNotEmpty()
                Kind.DESK -> false
                Kind.TELEPORT -> World.reached(save.points).size > 1
                Kind.PLACE -> save.made("firefly_lantern") || Recipes.all.any { r -> save.furniture(r.id) > 0 }
                Kind.STEPS -> save.walkOpen && Steps.today(ctx) < 7_000
                Kind.STUDY -> save.studyOpen
                else -> true
            }
        }.ifEmpty { listOf(Kind.CRAFT) }
        val k = pool[Random.nextInt(pool.size)]
        val target = when (k) {
            Kind.STEPS -> listOf(1_000L, 3_000L, 5_000L, 7_000L).first { it > Steps.today(ctx) }
            Kind.STUDY -> listOf(5L, 15L, 30L)[Random.nextInt(3)]
            else -> 1L
        }
        val base = if (k == Kind.STEPS) 0L else save.counter(counterOf(k))
        return Goal(k, target, base)
    }

    /** The 3 goals now, filled in when missing. */
    fun list(ctx: Context, save: Save): List<Goal> {
        val out = mutableListOf<Goal>()
        for (i in 0 until 3) {
            val g = decode(save.p.getString("goal_$i", null)) ?: fresh(ctx, save, out.map { it.kind }.toSet()).also {
                save.p.edit().putString("goal_$i", it.encode()).apply()
            }
            out += g
        }
        return out
    }

    data class Reward(val goal: Goal, val finds: Map<String, Int>, val gift: Pair<Sticker?, Recipe?>?)

    /** Collect finished goal [i]: XP and 2 materials, a new goal in its place, and the gift box on the 3rd of the day. */
    fun collect(ctx: Context, save: Save, i: Int): Reward? {
        val g = list(ctx, save)[i]
        if (!g.done(ctx, save)) return null
        save.xp = save.xp + XP
        val pool = Game.walkTarget(save).materials
        val finds = LinkedHashMap<String, Int>()
        repeat(2) { val m = pool[Random.nextInt(pool.size)]; finds[m] = (finds[m] ?: 0) + 1 }
        finds.forEach { (k, v) -> save.add(k, v) }
        val others = list(ctx, save).filterIndexed { j, _ -> j != i }.map { it.kind }.toSet() + g.kind
        save.p.edit().putString("goal_$i", fresh(ctx, save, others).encode()).apply()
        val day = dayKey()
        val n = if (save.p.getString("goalsDay", null) == day) save.p.getInt("goalsDone", 0) + 1 else 1
        save.p.edit().putString("goalsDay", day).putInt("goalsDone", n).apply()
        var gift: Pair<Sticker?, Recipe?>? = null
        if (n == 3) {
            val st = save.nextSticker()?.also { save.addSticker(it.id) }
            val furn = if (Random.nextInt(100) < 15) Recipes.all.filter { it.kind == RecipeKind.FURNITURE }.random().also { save.addFurniture(it.id) } else null
            gift = st to furn
        }
        save.addLog("To-Go List: ${g.text}", "+$XP XP · ${Game.findsText(finds)}" + (if (gift != null) " · gift box" else ""))
        return Reward(g, finds, gift)
    }

    fun doneToday(save: Save) = if (save.p.getString("goalsDay", null) == dayKey()) save.p.getInt("goalsDone", 0) else 0
}
