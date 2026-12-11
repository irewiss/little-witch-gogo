package com.littlewitch.gogo

import android.content.Context
import org.json.JSONObject

/** What a brew does once Gogo drinks or uses it. */
enum class Effect { RESEARCH_BOOST, IDLE_CAP, IDLE_SPEED, PURIFY, DISCOVERY, FOCUS }

/** How a finished brew turned out. A failed one goes back into the bag: Gogo only loses the time. */
data class BrewResult(val recipe: Recipe, val ok: Boolean)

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
    /** How many can be made a day (0: no limit). */
    val perDay: Int = 0,
) {
    /** Potions bubble in the cauldron; teas and snacks are put together at her little table. */
    val cauldron: Boolean get() = kind == "Potion"

    val effectText: String get() = when (effect) {
        Effect.RESEARCH_BOOST -> "Research +$amount% for the next ${Story.duration(minutes.toLong())} of Focus"
        Effect.IDLE_CAP -> "Explore: +${amount} idle steps today"
        Effect.IDLE_SPEED -> "Explore: idle steps ×$amount for ${minutes} min"
        Effect.PURIFY -> "Purifies $amount red crystals at once"
        Effect.DISCOVERY -> "Gogo dreams up a new discovery"
        Effect.FOCUS -> "+$amount min of Focus at once: purifies 1 red crystal"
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
            Effect.IDLE_CAP, 500, note = "The pebble is for flavour. Gogo spits it out. Usually.",
            perDay = 3), // more would let Explore's idle steps run all day (Raphael, 2026-12-08)
        // Found in Mouhtsue after the tutorial (Raphael, 2026-12-11): Gogo knows it once the lesson gives it to her.
        // Its Focus minutes go to purifying only (not Research levels), so it works past the daily Research cap too.
        Recipe(Tutorial.INFUSION, "Turquoise Infusion", "Tea", Tutorial.INFUSION, listOf("leaf" to 1, "moonmint" to 1, "starAnise" to 1), 0, 5,
            Effect.FOCUS, 10, note = "Mint, star anise and one crunchy leaf. It turns turquoise in the cup, and so does the next red crystal she touches.",
            perDay = 3),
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
        r.unlock == null || r.unlock in found || prefs(ctx).getBoolean("allKnown", false) ||
            (r.id == Tutorial.INFUSION && Tutorial.flag(ctx, "infFound"))

    /** Ingredients still missing for [r], as item id to how many more. */
    fun missing(ctx: Context, r: Recipe): List<Pair<String, Int>> {
        val have = Loot.counts(ctx)
        return r.ingredients.mapNotNull { (id, n) -> (n - (have[id] ?: 0)).takeIf { it > 0 }?.let { id to it } }
    }

    fun brewing(ctx: Context): Recipe? = byId(prefs(ctx).getString("brewing", null))
    fun brewLeft(ctx: Context): Long = prefs(ctx).getLong("brewLeft", 0)

    private fun today() = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())

    /** How many more of [r] can be started today, or null when it has no daily limit. */
    fun leftToday(ctx: Context, r: Recipe): Int? {
        if (r.perDay <= 0) return null
        val p = prefs(ctx)
        val made = if (p.getString("dayOf_${r.id}", null) == today()) p.getInt("madeToday_${r.id}", 0) else 0
        return (r.perDay - made).coerceAtLeast(0)
    }

    private fun countToday(ctx: Context, r: Recipe, delta: Int) {
        if (r.perDay <= 0) return
        val p = prefs(ctx)
        val made = if (p.getString("dayOf_${r.id}", null) == today()) p.getInt("madeToday_${r.id}", 0) else 0
        p.edit().putString("dayOf_${r.id}", today()).putInt("madeToday_${r.id}", (made + delta).coerceAtLeast(0)).apply()
    }

    /** Puts [r] in the cauldron: the ingredients and crystals are used now. False when something is missing. */
    @Synchronized
    fun startBrew(ctx: Context, r: Recipe): Boolean {
        if (brewing(ctx) != null || missing(ctx, r).isNotEmpty() || !known(ctx, r)) return false
        if (leftToday(ctx, r) == 0) return false
        if (GogoLog.turquoiseCrystals(ctx) < r.turquoise) return false
        // Saves are written in order, the brew first: if the app is killed halfway, the player keeps the ingredients
        // and gets the brew too, never the reverse.
        prefs(ctx).edit().putString("brewing", r.id).putLong("brewLeft", r.brewMin.toLong()).apply()
        countToday(ctx, r, 1)
        GogoLog.spendTurquoise(ctx, r.turquoise)
        Loot.take(ctx, r.ingredients)
        return true
    }

    /**
     * Chance (percent) that a brew goes wrong (2026-12-08): 12% at first, one point less every 10 Research levels,
     * never under 4%. Raphael's rule: spells go wrong only for fun, so a failure gives everything back.
     */
    fun failChance(researchLv: Int): Int = (12 - researchLv / 10).coerceAtLeast(4)

    /**
     * Research minutes stir the cauldron. Returns the brew that just finished, if any.
     * A failed brew puts its ingredients back in the bag; the caller refunds the turquoise crystals.
     */
    @Synchronized
    fun stir(ctx: Context, minutes: Long, researchLv: Int = 1): BrewResult? {
        val r = brewing(ctx) ?: return null
        if (minutes <= 0) return null
        val left = brewLeft(ctx) - minutes
        if (left > 0) { prefs(ctx).edit().putLong("brewLeft", left).apply(); return null }
        val forced = prefs(ctx).getString("forceResult", null)
        val ok = when (forced) { "ok" -> true; "fail" -> false; else -> Math.random() * 100 >= failChance(researchLv) }
        val e = prefs(ctx).edit().remove("brewing").putLong("brewLeft", 0).putBoolean("fresh", true).remove("forceResult")
        if (ok) {
            e.putString("shelf", shelfJson(ctx).apply { put(r.id, optInt(r.id, 0) + 1) }.toString())
        } else {
            Loot.giveBack(ctx, r.ingredients)
            countToday(ctx, r, -1) // a failed one doesn't count toward the daily limit either
        }
        e.apply()
        return BrewResult(r, ok)
    }

    /** Test tool: the next brew to finish succeeds ("ok") or fails ("fail"). */
    fun forceNext(ctx: Context, result: String) = prefs(ctx).edit().putString("forceResult", result).apply()

    /** Style comparison for research and discoveries: the new soft illustration (default) or the old chibi sets. Brewing has one look now. */
    fun oldBrewLook(ctx: Context): Boolean = prefs(ctx).getBoolean("oldBrewLook", false)
    fun setOldBrewLook(ctx: Context, old: Boolean) = prefs(ctx).edit().putBoolean("oldBrewLook", old).apply()

    private fun shelfJson(ctx: Context) = JSONObject(prefs(ctx).getString("shelf", "{}")!!)
    fun shelf(ctx: Context): Map<Recipe, Int> {
        val o = shelfJson(ctx)
        return recipes.mapNotNull { r -> o.optInt(r.id, 0).takeIf { it > 0 }?.let { r to it } }.toMap()
    }

    /** A brew finished since the Craft window was last opened (for its red dot). */
    fun fresh(ctx: Context): Boolean = prefs(ctx).getBoolean("fresh", false)
    fun markSeen(ctx: Context) = prefs(ctx).edit().putBoolean("fresh", false).apply()

    /** Puts one [r] straight on the shelf (the tutorial's snacks). */
    @Synchronized
    fun addToShelf(ctx: Context, r: Recipe) {
        prefs(ctx).edit().putString("shelf", shelfJson(ctx).apply { put(r.id, optInt(r.id, 0) + 1) }.toString()).putBoolean("fresh", true).apply()
    }

    /** Takes one [r] off the shelf without its usual effect. False when there was none. */
    @Synchronized
    fun takeFromShelf(ctx: Context, r: Recipe): Boolean {
        val o = shelfJson(ctx)
        val n = o.optInt(r.id, 0)
        if (n <= 0) return false
        o.put(r.id, n - 1)
        prefs(ctx).edit().putString("shelf", o.toString()).apply()
        return true
    }

    /** Gogo drinks or uses one [r] from the shelf. Returns what she says, or null when there was none. */
    @Synchronized
    fun use(ctx: Context, r: Recipe): String? {
        val o = shelfJson(ctx)
        val n = o.optInt(r.id, 0)
        if (n <= 0) return null
        // The effect is saved before the shelf: if the app is killed halfway, the player keeps the brew, never loses it.
        val line = when (r.effect) {
            Effect.RESEARCH_BOOST -> { GogoLog.setBrewBoost(ctx, r.amount, r.minutes.toLong()); "Mmm. My brain feels like a freshly sharpened quill." }
            Effect.IDLE_CAP -> { GogoLog.addIdleCap(ctx, r.amount.toLong()); "My legs feel brand new! I can walk a lot more today." }
            Effect.IDLE_SPEED -> { GogoLog.setIdleFast(ctx, r.minutes * 60_000L); "Whee! My feet are in a hurry!" }
            Effect.FOCUS -> { val k = GogoLog.addPurifyMinutes(ctx, r.amount.toLong()); if (k > 0) "Ahh. Warm and minty. And look, the red crystal turned turquoise!" else "Ahh. Warm and minty. I'll purify faster now." }
            Effect.PURIFY -> { val k = GogoLog.purifyNow(ctx, r.amount); if (k > 0) "Fizz! $k red crystals, clean as rain. Well. Clean as tea." else "No red crystals to clean... I'll keep it for later. Oh. Too late, I drank it." }
            Effect.DISCOVERY -> {
                val d = Discoveries.discover(ctx)
                if (d != null) {
                    GogoLog.log(ctx, LogEntry(GameClock.now(), Kind.DISCOVERY, "Featherbed philtre", Story.discovery(d), listOf(d.id)))
                    "Zzz... I dreamt of ${d.title}! Writing it down before it fades."
                } else "Zzz... I dreamt of nothing new. Very restful, though."
            }
        }
        o.put(r.id, n - 1)
        prefs(ctx).edit().putString("shelf", o.toString()).apply()
        return line
    }

    /** Test tool: three of each outdoor ingredient, ten turquoise crystals, every recipe known. */
    fun testKit(ctx: Context) {
        Loot.add(ctx, Loot.items.filter { it.source == Source.WALK && !it.quest && it.tier == 0 }.flatMap { listOf(it, it, it) }, announce = false)
        GogoLog.addTurquoise(ctx, 10)
        prefs(ctx).edit().putBoolean("allKnown", true).apply()
    }

    fun clear(ctx: Context) {
        val old = oldBrewLook(ctx)
        prefs(ctx).edit().clear().putBoolean("oldBrewLook", old).apply()
    }
}
