package com.littlewitch.gogo

import android.content.Context
import org.json.JSONObject

/** What a brew does once Gogo drinks or uses it. */
enum class Effect { RESEARCH_BOOST, IDLE_CAP, IDLE_SPEED, PURIFY, DISCOVERY }

data class Recipe(
    val id: String,
    val name: String,
    val kind: String,
    /** Discovery that teaches it (Grimoire: Teas and Potions), or null when Gogo knows it from the start. */
    val unlock: String?,
    val ingredients: List<Pair<String, Int>>,
    val turquoise: Int,
    /** Minutes of research (Focus) the cauldron needs. */
    val brewMin: Int,
    val effect: Effect,
    val amount: Int,
    val minutes: Int = 0,
    val note: String,
) {
    val effectText: String get() = when (effect) {
        Effect.RESEARCH_BOOST -> "Research +$amount% for the next ${Story.duration(minutes.toLong())} of Focus"
        Effect.IDLE_CAP -> "Explore: +${amount} idle steps today"
        Effect.IDLE_SPEED -> "Explore: idle steps ×$amount for ${minutes} min"
        Effect.PURIFY -> "Purifies $amount red crystals at once"
        Effect.DISCOVERY -> "Gogo dreams up a new discovery"
    }
}

/**
 * Crafting (2026-12-07). The loop between the two modes:
 * Explore finds ingredients outside and chests of red crystals; Focus purifies the red crystals into turquoise
 * and teaches recipes (Research discoveries). Gogo brews at home while she researches: the cauldron only
 * bubbles with Focus minutes. The brews feed back: teas speed up Research, potions let Explore go further.
 */
object Craft {
    val recipes: List<Recipe> = listOf(
        Recipe("rainyTea", "Rainy-day tea", "Tea", null, listOf("moonmint" to 1, "leaf" to 2), 1, 10,
            Effect.RESEARCH_BOOST, 25, 60, "Best drunk with the window shut."),
        Recipe("trailSnack", "Pebble-and-moss trail snack", "Snack", null, listOf("acorn" to 1, "moss" to 1, "pebble" to 1), 0, 5,
            Effect.IDLE_CAP, 500, note = "The pebble is for flavour. Gogo spits it out. Usually."),
        Recipe("teaMoonmint", "Moonmint and honey", "Tea", "teaMoonmint", listOf("moonmint" to 2, "starAnise" to 1), 2, 15,
            Effect.RESEARCH_BOOST, 25, 120, "Cool like a summer night, sweet like a good excuse to sit down."),
        Recipe("teaStorm", "Storm-day black", "Tea", "teaStorm", listOf("leaf" to 3, "acorn" to 1), 2, 15,
            Effect.RESEARCH_BOOST, 50, 45, "Strong enough to make thunder sound cozy."),
        Recipe("teaCloud", "Sky garden white", "Tea", "teaCloud", listOf("cloudWool" to 1, "moonmint" to 1), 3, 20,
            Effect.RESEARCH_BOOST, 50, 120, "Tastes a little of altitude. The cloud wool is wrung out first. Thoroughly."),
        Recipe("teaEmber", "Lantern ember", "Tea", "teaEmber", listOf("fireflyJar" to 1, "twig" to 2), 2, 15,
            Effect.IDLE_CAP, 1_000, note = "Smoky and warm. One cup and her boots feel two sizes braver."),
        Recipe("potGlow", "Glow draught", "Potion", "potGlow", listOf("fireflyJar" to 1, "gigglecap" to 1), 2, 20,
            Effect.IDLE_SPEED, 2, 30, "Her fingertips glow and her feet hurry. The giggling is a side effect."),
        Recipe("potCourage", "Puddle courage", "Potion", "potCourage", listOf("snailShell" to 1, "feather" to 1, "moss" to 2), 2, 20,
            Effect.IDLE_CAP, 2_000, note = "One sip and puddles look slightly less evil. Slightly."),
        Recipe("potPurify", "Clearwater tonic", "Potion", "potPurify", listOf("dullShard" to 1, "moonmint" to 1), 1, 10,
            Effect.PURIFY, 4, note = "Smells of mint and old pennies. The red crystals hate it."),
        Recipe("potSleep", "Featherbed philtre", "Potion", "potSleep", listOf("feather" to 2, "cloudWool" to 1), 3, 30,
            Effect.DISCOVERY, 1, note = "Three drops and she sleeps like a cat in the sun, and wakes up knowing something new."),
    )
    private val byId = recipes.associateBy { it.id }
    fun byId(id: String?) = id?.let { byId[it] }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_craft", Context.MODE_PRIVATE)

    fun known(ctx: Context, r: Recipe, found: Collection<String> = Discoveries.found(ctx)): Boolean =
        r.unlock == null || r.unlock in found || prefs(ctx).getBoolean("allKnown", false)

    /** Ingredients still missing for [r], as item id to how many more. */
    fun missing(ctx: Context, r: Recipe): List<Pair<String, Int>> {
        val have = Loot.counts(ctx)
        return r.ingredients.mapNotNull { (id, n) -> (n - (have[id] ?: 0)).takeIf { it > 0 }?.let { id to it } }
    }

    fun brewing(ctx: Context): Recipe? = byId(prefs(ctx).getString("brewing", null))
    fun brewLeft(ctx: Context): Long = prefs(ctx).getLong("brewLeft", 0)

    /** Puts [r] in the cauldron: the ingredients and crystals are used now. False when something is missing. */
    @Synchronized
    fun startBrew(ctx: Context, r: Recipe): Boolean {
        if (brewing(ctx) != null || missing(ctx, r).isNotEmpty() || !known(ctx, r)) return false
        if (!GogoLog.spendTurquoise(ctx, r.turquoise)) return false
        Loot.take(ctx, r.ingredients)
        prefs(ctx).edit().putString("brewing", r.id).putLong("brewLeft", r.brewMin.toLong()).apply()
        return true
    }

    /** Research minutes stir the cauldron. Returns the brew that just finished, if any. */
    @Synchronized
    fun stir(ctx: Context, minutes: Long): Recipe? {
        val r = brewing(ctx) ?: return null
        if (minutes <= 0) return null
        val left = brewLeft(ctx) - minutes
        if (left > 0) { prefs(ctx).edit().putLong("brewLeft", left).apply(); return null }
        val shelf = shelfJson(ctx).apply { put(r.id, optInt(r.id, 0) + 1) }
        prefs(ctx).edit().remove("brewing").putLong("brewLeft", 0).putString("shelf", shelf.toString())
            .putBoolean("fresh", true).apply()
        return r
    }

    private fun shelfJson(ctx: Context) = JSONObject(prefs(ctx).getString("shelf", "{}")!!)
    fun shelf(ctx: Context): Map<Recipe, Int> {
        val o = shelfJson(ctx)
        return recipes.mapNotNull { r -> o.optInt(r.id, 0).takeIf { it > 0 }?.let { r to it } }.toMap()
    }

    /** A brew finished since the Craft window was last opened (for its red dot). */
    fun fresh(ctx: Context): Boolean = prefs(ctx).getBoolean("fresh", false)
    fun markSeen(ctx: Context) = prefs(ctx).edit().putBoolean("fresh", false).apply()

    /** Gogo drinks or uses one [r] from the shelf. Returns what she says, or null when there was none. */
    @Synchronized
    fun use(ctx: Context, r: Recipe): String? {
        val o = shelfJson(ctx)
        val n = o.optInt(r.id, 0)
        if (n <= 0) return null
        o.put(r.id, n - 1)
        prefs(ctx).edit().putString("shelf", o.toString()).apply()
        return when (r.effect) {
            Effect.RESEARCH_BOOST -> { GogoLog.setBrewBoost(ctx, r.amount, r.minutes.toLong()); "Mmm. My brain feels like a freshly sharpened quill." }
            Effect.IDLE_CAP -> { GogoLog.addIdleCap(ctx, r.amount.toLong()); "My legs feel brand new! I can walk a lot more today." }
            Effect.IDLE_SPEED -> { GogoLog.setIdleFast(ctx, r.minutes * 60_000L); "Whee! My feet are in a hurry!" }
            Effect.PURIFY -> { val k = GogoLog.purifyNow(ctx, r.amount); if (k > 0) "Fizz! $k red crystals, clean as rain. Well. Clean as tea." else "No red crystals to clean... I'll keep it for later. Oh. Too late, I drank it." }
            Effect.DISCOVERY -> {
                val d = Discoveries.discover(ctx)
                if (d != null) {
                    GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.DISCOVERY, "Featherbed philtre", Story.discovery(d), listOf(d.id)))
                    "Zzz... I dreamt of ${d.title}! Writing it down before it fades."
                } else "Zzz... I dreamt of nothing new. Very restful, though."
            }
        }
    }

    /** Test tool: three of each outdoor ingredient, ten turquoise crystals, every recipe known. */
    fun testKit(ctx: Context) {
        Loot.add(ctx, Loot.items.filter { it.source == Source.WALK }.flatMap { listOf(it, it, it) })
        GogoLog.addTurquoise(ctx, 10)
        prefs(ctx).edit().putBoolean("allKnown", true).apply()
    }

    fun clear(ctx: Context) = prefs(ctx).edit().clear().apply()
}
