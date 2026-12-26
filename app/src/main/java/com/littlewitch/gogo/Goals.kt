package com.littlewitch.gogo

import android.content.Context
import kotlin.random.Random

/**
 * Gogo's To-Go List (concept v3): 3 concrete goals at a time, each with a button that takes the player there.
 * Each goal gives Witchcraft XP and materials; all 3 in one day give a gift box (a sure sticker, a small chance of
 * a piece of furniture). The story never waits on these.
 */
object Goals {
    enum class Go { WALK, STUDY, CRAFT, DECORATE, MAP, SEARCH, QUESTS }
    // QUEST (review 2026-12-25): before Kamon is restored a story player only had Craft and "Fix a magic circle" to pick
    // from, so the list often held two goals. Town quests are there from the Glowing Cave on.
    enum class Kind(val go: Go) { STEPS(Go.WALK), STUDY(Go.STUDY), CRAFT(Go.CRAFT), PLACE(Go.DECORATE), TELEPORT(Go.MAP), SEARCH(Go.SEARCH), DESK(Go.CRAFT), QUEST(Go.QUESTS) }

    data class Goal(val kind: Kind, val target: Long, val base: Long) {
        val text: String get() = when (kind) {
            Kind.STEPS -> "Walk ${"%,d".format(target)} steps today"
            Kind.STUDY -> "Study for $target minutes"
            Kind.CRAFT -> "Craft something with me"
            Kind.PLACE -> "Place a decoration at home"
            // Counts a move to another town (Mouhtsue...), not another place in the same one (review 2026-12-16).
            Kind.TELEPORT -> "Teleport to another town"
            Kind.SEARCH -> "Fix a magic circle"
            Kind.DESK -> "Craft me a study desk"
            Kind.QUEST -> "Finish a town quest"
        }
        fun progress(ctx: Context, save: Save): Long = when (kind) {
            Kind.STEPS -> Steps.today(ctx)
            Kind.STUDY -> save.counter("studyMin") - base
            Kind.CRAFT -> save.counter("crafted") - base
            Kind.PLACE -> save.counter("placed") - base
            Kind.TELEPORT -> save.counter("teleported") - base
            Kind.SEARCH -> save.counter("searched") - base
            Kind.DESK -> if (save.made("study_desk")) 1L else 0L
            Kind.QUEST -> save.counter("quests") - base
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
        Kind.TELEPORT -> "teleported"; Kind.SEARCH -> "searched"; Kind.QUEST -> "quests"; Kind.STEPS -> ""; Kind.DESK -> ""
    }

    /** A new goal of a kind not in [avoid], or null when no such kind is possible yet (B8: the list showed "Craft
     *  something with me" twice, because the first days only have two kinds of goals). */
    private fun fresh(ctx: Context, save: Save, avoid: Set<Kind>): Goal? {
        // One of the first goals: the study desk, until she has one.
        // Study and Walk goals only once those are unlocked (Raphael, 2026-12-22: optional bonuses, taught later).
        if (save.studyOpen && Kind.DESK !in avoid && Kind.CRAFT !in avoid && !save.made("study_desk") && save.crafting != "study_desk") return Goal(Kind.DESK, 1L, 0L)
        val pool = Kind.entries.filter { it !in avoid }.filter {
            when (it) {
                Kind.SEARCH -> Game.sensable(save).isNotEmpty() || World.open(save).any { l -> SmallCircles.of(l).any { !save.circleDone(it.id) } }
                Kind.DESK -> false
                Kind.TELEPORT -> World.open(save).size > 1
                Kind.PLACE -> save.made("firefly_lantern") || Recipes.all.any { r -> save.furniture(r.id) > 0 }
                Kind.STEPS -> save.walkOpen && Steps.today(ctx) < 7_000
                Kind.STUDY -> save.studyOpen
                Kind.QUEST -> Quests.openAll(save).isNotEmpty()
                else -> true
            }
        }
        // Craft and the study desk both mean "craft something": never both on the list.
        .filter { !(it == Kind.CRAFT && Kind.DESK in avoid) }
        if (pool.isEmpty()) return null
        val k = pool[Random.nextInt(pool.size)]
        val target = when (k) {
            Kind.STEPS -> listOf(1_000L, 3_000L, 5_000L, 7_000L).first { it > Steps.today(ctx) }
            Kind.STUDY -> listOf(5L, 15L, 30L)[Random.nextInt(3)]
            else -> 1L
        }
        val base = if (k == Kind.STEPS) 0L else save.counter(counterOf(k))
        return Goal(k, target, base)
    }

    /** The 3 slots, filled in when missing. A slot stays empty while every possible kind is already on the list, and
     *  a list from an older save that holds the same kind twice drops the copy. */
    private fun slots(ctx: Context, save: Save): List<Goal?> {
        val out = mutableListOf<Goal?>()
        for (i in 0 until 3) {
            val kinds = out.mapNotNull { it?.kind }.toSet()
            val have = decode(save.p.getString("goal_$i", null))?.takeIf { it.kind !in kinds && !(it.kind == Kind.CRAFT && Kind.DESK in kinds) && !(it.kind == Kind.DESK && Kind.CRAFT in kinds) }
            val g = have ?: fresh(ctx, save, kinds)
            if (g != have) save.p.edit().putString("goal_$i", g?.encode() ?: "").apply()
            out += g
        }
        return out
    }

    /** The goals on the list now (up to 3). */
    fun list(ctx: Context, save: Save): List<Goal> = slots(ctx, save).filterNotNull()

    data class Reward(val goal: Goal, val finds: Map<String, Int>, val gift: Pair<Sticker?, Recipe?>?)

    /** Collect finished goal [i]: XP and 2 materials, a new goal in its place, and the gift box on the 3rd of the day. */
    fun collect(ctx: Context, save: Save, shown: Int): Reward? {
        val all = slots(ctx, save)
        // [shown] counts the goals on screen; empty slots are not drawn.
        val i = all.indices.filter { all[it] != null }.getOrNull(shown) ?: return null
        val g = all[i]!!
        if (!g.done(ctx, save)) return null
        save.xp = save.xp + XP
        val pool = Game.walkTarget(save).materials
        val finds = LinkedHashMap<String, Int>()
        repeat(2) { val m = pool[Random.nextInt(pool.size)]; finds[m] = (finds[m] ?: 0) + 1 }
        finds.forEach { (k, v) -> save.add(k, v) }
        val others = all.filterIndexed { j, _ -> j != i }.mapNotNull { it?.kind }.toSet() + g.kind
        save.p.edit().putString("goal_$i", fresh(ctx, save, others)?.encode() ?: "").apply()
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
