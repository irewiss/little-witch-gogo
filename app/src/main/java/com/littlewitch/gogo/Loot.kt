package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/** Item rarities, WoW-style colours. Weights are per roll and add up to 100. */
enum class Rarity(val label: String, val color: Long, val weight: Double) {
    BASIC("Basic", 0xFF9D9D9D, 40.0),
    COMMON("Common", 0xFFFFFFFF, 30.0),
    UNCOMMON("Uncommon", 0xFF1EFF00, 18.0),
    RARE("Rare", 0xFF0070DD, 8.0),
    EPIC("Epic", 0xFFA335EE, 3.5),
    LEGENDARY("Legendary", 0xFFFF8000, 0.5),
}

enum class Source { WALK, STUDY }

data class Item(val id: String, val name: String, val rarity: Rarity, val source: Source, val flavor: String) {
    /** The long text, shown when you hold the item (2026-12-07). */
    val lore: String get() = Lore.of(id) ?: flavor
}

/**
 * The loot table. Walking finds things outside; studying finds things in the books.
 * Mirrors the "Gogo loot table" doc; edit both together.
 */
object Loot {
    val items: List<Item> = listOf(
        // Walking: Basic
        Item("pebble", "Teapot-shaped pebble", Rarity.BASIC, Source.WALK, "Doesn't pour. She checked."),
        Item("acorn", "Suspiciously large acorn", Rarity.BASIC, Source.WALK, "Possibly a squirrel's life savings."),
        Item("twig", "Wand-shaped twig", Rarity.BASIC, Source.WALK, "Casts nothing. Looks great."),
        Item("leaf", "Crunchy autumn leaf", Rarity.BASIC, Source.WALK, "For the satisfying crunch."),
        Item("moss", "Clump of soft moss", Rarity.BASIC, Source.WALK, "A pillow for very small guests."),
        // Walking: Common
        Item("moonmint", "Sprig of moonmint", Rarity.COMMON, Source.WALK, "Makes tea taste like a cool night."),
        Item("ribbon", "Lost ribbon", Rarity.COMMON, Source.WALK, "Someone tied it here, long ago."),
        Item("feather", "Humming feather", Rarity.COMMON, Source.WALK, "Hums only when nobody listens."),
        Item("starAnise", "Star-anise flower", Rarity.COMMON, Source.WALK, "Dried, it's a tea. Fresh, it's a star."),
        Item("snailShell", "Empty spiral shell", Rarity.COMMON, Source.WALK, "The snail moved out. No hard feelings."),
        // Walking: Uncommon
        Item("fireflyJar", "Jar of firefly light", Rarity.UNCOMMON, Source.WALK, "The fireflies left a tip."),
        Item("gigglecap", "Giggling mushroom", Rarity.UNCOMMON, Source.WALK, "Do not tell it jokes."),
        Item("dullShard", "Dull crystal shard", Rarity.UNCOMMON, Source.WALK, "Asleep. Purify it before it wakes."),
        Item("mapCorner", "Corner of an old map", Rarity.UNCOMMON, Source.WALK, "Shows exactly one tree."),
        // Walking: Rare
        Item("statueTear", "Statue's tear", Rarity.RARE, Source.WALK, "Found under a crystal statue. Still warm."),
        Item("cloudWool", "Tuft of cloud wool", Rarity.RARE, Source.WALK, "Slightly damp. Gogo holds it at arm's length."),
        Item("templeBell", "Tiny temple bell", Rarity.RARE, Source.WALK, "Rings by itself near crystals."),
        // Walking: Epic
        Item("singingShard", "Singing crystal", Rarity.EPIC, Source.WALK, "It hums the song from Gogo's dream."),
        Item("dragonScale", "Glassy dragon scale", Rarity.EPIC, Source.WALK, "Too big for any dragon she knows."),
        // Walking: Legendary
        Item("firstCrystalSplinter", "Splinter of the First Crystal", Rarity.LEGENDARY, Source.WALK,
            "Her crystal eye burns when she looks at it. This is where it started."),

        // Studying: Basic
        Item("inkBlot", "Interesting ink blot", Rarity.BASIC, Source.STUDY, "Looks like a cat. Or a teapot."),
        Item("bookmark", "Pressed-flower bookmark", Rarity.BASIC, Source.STUDY, "Fell out of a very old book."),
        Item("doodle", "Margin doodle", Rarity.BASIC, Source.STUDY, "Someone drew a hat. Good hat."),
        // Studying: Common
        Item("teaRecipe", "Recipe: Rainy-day tea", Rarity.COMMON, Source.STUDY, "Best drunk far from the rain."),
        Item("notes", "Gogo's tidy notes", Rarity.COMMON, Source.STUDY, "Tidy for about one page."),
        // Studying: Uncommon
        Item("spellPage", "Page: Spell of soft light", Rarity.UNCOMMON, Source.STUDY, "Works 60% of the time. Every time."),
        Item("crystalMoods", "Chapter: Crystals and their moods", Rarity.UNCOMMON, Source.STUDY, "Crystals have moods. Mostly hungry."),
        // Studying: Rare
        Item("purifyRite", "Rite of purification", Rarity.RARE, Source.STUDY, "Three steps. Gogo usually skips step two."),
        Item("letter", "Letter from before the curse", Rarity.RARE, Source.STUDY, "\"See you at the market.\" Nobody went."),
        // Studying: Epic
        Item("tradeLedger", "Crystal traders' ledger", Rarity.EPIC, Source.STUDY, "Prices went up every day. So did the statues."),
        // Studying: Legendary
        Item("lostSpell", "Gogo's original spell, annotated", Rarity.LEGENDARY, Source.STUDY,
            "The spell that saved her. Someone wrote a correction in the margin. It isn't her handwriting."),
    )

    /** [cap]: the best rarity the current Location gives (map doc: home up to Uncommon). */
    private fun roll(source: Source, cap: Rarity): Item {
        val allowed = Rarity.entries.filter { it <= cap }
        var r = Random.nextDouble(allowed.sumOf { it.weight })
        var rarity = Rarity.BASIC
        for (x in allowed) {
            if (r < x.weight) { rarity = x; break }
            r -= x.weight
        }
        val pool = items.filter { it.source == source && it.rarity == rarity }
            .ifEmpty { items.filter { it.source == source && it.rarity == Rarity.BASIC } }
        return pool[Random.nextInt(pool.size)]
    }

    /** One roll per 400 steps, at least one, at most five. */
    fun forWalk(steps: Long, cap: Rarity = Rarity.LEGENDARY): List<Item> {
        val rolls = (1 + steps / 400).coerceAtMost(5).toInt()
        return List(rolls) { roll(Source.WALK, cap) }
    }

    /** Studying finds something half the time. */
    fun forStudy(cap: Rarity = Rarity.LEGENDARY): List<Item> = if (Random.nextBoolean()) listOf(roll(Source.STUDY, cap)) else emptyList()

    // ---- collection, kept on the phone
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_items", Context.MODE_PRIVATE)

    /** How many of each item she has now (crafting uses them up) and how many she ever found (kept for the collection). */
    private fun totalsJson(p: android.content.SharedPreferences): JSONObject =
        JSONObject(p.getString("totals", null) ?: p.getString("counts", "{}")!!)

    /**
     * [announce]: the finds wait in a queue for the "Found!" pop-up (Raphael, 2026-12-09).
     * Test kits pass false. A queued "!id" is the first one ever found.
     */
    @Synchronized
    fun add(ctx: Context, found: List<Item>, announce: Boolean = true) {
        if (found.isEmpty()) return
        val p = prefs(ctx)
        val o = JSONObject(p.getString("counts", "{}")!!)
        val t = totalsJson(p)
        val q = JSONArray(p.getString("announce", "[]")!!)
        found.forEach {
            if (announce) q.put((if (t.optInt(it.id, 0) == 0) "!" else "") + it.id)
            o.put(it.id, o.optInt(it.id, 0) + 1); t.put(it.id, t.optInt(it.id, 0) + 1)
        }
        p.edit().putString("counts", o.toString()).putString("totals", t.toString()).putString("announce", q.toString()).apply()
    }

    /** Takes the finds waiting for the pop-up: each item, and whether it was the first one ever. */
    @Synchronized
    fun takeAnnounced(ctx: Context): List<Pair<Item, Boolean>> {
        val p = prefs(ctx)
        val q = JSONArray(p.getString("announce", "[]")!!)
        if (q.length() == 0) return emptyList()
        p.edit().remove("announce").apply()
        return (0 until q.length()).mapNotNull { i ->
            val s = q.optString(i)
            val id = s.removePrefix("!")
            items.firstOrNull { it.id == id }?.let { it to s.startsWith("!") }
        }
    }

    /** Puts ingredients back in the bag (a failed brew): usable counts only, the "ever found" totals stay. */
    @Synchronized
    fun giveBack(ctx: Context, what: List<Pair<String, Int>>) {
        val p = prefs(ctx)
        val o = JSONObject(p.getString("counts", "{}")!!)
        val t = totalsJson(p)
        what.forEach { (id, n) -> o.put(id, o.optInt(id, 0) + n) }
        p.edit().putString("counts", o.toString()).putString("totals", t.toString()).apply()
    }

    /** Uses up crafting ingredients (item id to how many). */
    @Synchronized
    fun take(ctx: Context, what: List<Pair<String, Int>>) {
        val p = prefs(ctx)
        val o = JSONObject(p.getString("counts", "{}")!!)
        val t = totalsJson(p)
        what.forEach { (id, n) -> o.put(id, (o.optInt(id, 0) - n).coerceAtLeast(0)) }
        p.edit().putString("counts", o.toString()).putString("totals", t.toString()).apply()
    }

    fun counts(ctx: Context): Map<String, Int> {
        val o = JSONObject(prefs(ctx).getString("counts", "{}")!!)
        return o.keys().asSequence().associateWith { o.optInt(it, 0) }
    }

    /** Every item ever found, with how many in total (the red dots count new finds from this). */
    fun everFound(ctx: Context): Map<Item, Int> {
        val o = totalsJson(prefs(ctx))
        return items.mapNotNull { i -> o.optInt(i.id, 0).takeIf { it > 0 }?.let { i to it } }.toMap()
    }

    /** Items she has right now. */
    fun collection(ctx: Context): Map<Item, Int> {
        val o = JSONObject(prefs(ctx).getString("counts", "{}")!!)
        return items.mapNotNull { i -> o.optInt(i.id, 0).takeIf { it > 0 }?.let { i to it } }.toMap()
    }

    fun clear(ctx: Context) = prefs(ctx).edit().clear().apply()

    /** "Moss (Basic), Humming feather (Common)" for the log. Rarity names are kept for colouring. */
    fun describe(found: List<Item>): String =
        found.groupBy { it }.entries.sortedByDescending { it.key.rarity }.joinToString(", ") { (i, l) ->
            (if (l.size > 1) "${l.size}× " else "") + "[${i.name}]"
        }
}
