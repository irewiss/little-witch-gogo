package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import kotlin.random.Random

/**
 * Gogo's two levels, from the milestones doc (2026-12-03).
 * Exploration grows with lifetime steps, Research with lifetime research minutes.
 */
object Levels {
    private val EXPLORE = longArrayOf(100, 250, 500, 1_000, 2_000, 3_000, 5_000, 7_500, 10_000, 15_000, 25_000, 40_000, 60_000, 100_000, 150_000)
    private const val EXPLORE_STEP = 50_000L
    private val RESEARCH = longArrayOf(2, 5, 10, 20, 30, 45, 60, 90, 120, 180, 300, 480, 720, 1_200, 2_400)
    private const val RESEARCH_STEP = 1_200L

    /** [level] starts at 1; [floor] and [next] are the totals where this level started and where the next one starts. */
    data class Lv(val level: Int, val value: Long, val floor: Long, val next: Long) {
        val frac: Float get() = ((value - floor).toFloat() / (next - floor)).coerceIn(0f, 1f)
        val intoLevel: Long get() = value - floor
        val span: Long get() = next - floor
    }

    private fun of(v: Long, t: LongArray, step: Long): Lv {
        var floor = 0L
        for ((i, th) in t.withIndex()) {
            if (v < th) return Lv(i + 1, v, floor, th)
            floor = th
        }
        val extra = (v - t.last()) / step
        val f = t.last() + extra * step
        return Lv(t.size + 1 + extra.toInt(), v, f, f + step)
    }

    fun exploration(steps: Long) = of(steps, EXPLORE, EXPLORE_STEP)
    fun research(minutes: Long) = of(minutes, RESEARCH, RESEARCH_STEP)
}

enum class DKind(val label: String, val plural: String) {
    SPELL("Spell", "Spells"),
    LORE("Lore page", "Lore"),
    MEMORY("Freed memory", "Memories"),
    POSTCARD("Postcard", "Postcards"),
}

data class Discovery(val id: String, val kind: DKind, val title: String, val text: String, val place: Place? = null)

/**
 * What Gogo discovers each time her Research level goes up. They live in the Grimoire.
 * Lore pages come in order; the other kinds are random among those not found yet.
 * First draft of the texts (2026-12-04): Raphael may rewrite them.
 */
object Discoveries {
    val all: List<Discovery> = listOf(
        // Spells
        Discovery("rainCharm", DKind.SPELL, "Rain-repellent charm",
            "Keeps the rain off her hat, her books and her tea. Puddles are not covered. Puddles are never covered."),
        Discovery("kettleHex", DKind.SPELL, "Warm-kettle hex",
            "Boils the kettle in three seconds. The first try boiled the whole pond. Gogo was very far away, luckily."),
        Discovery("lanternCall", DKind.SPELL, "Lantern call",
            "Whistle twice and the grove lanterns light up. Whistle badly and her hat lights up instead."),
        Discovery("featherfall", DKind.SPELL, "Featherfall",
            "Fall slowly, land softly. Tested from a chair, then from a table. The roof test is postponed forever."),
        Discovery("mossWhisper", DKind.SPELL, "Whisper to moss",
            "Moss remembers where the wind came from. Moss takes about a week to answer."),
        Discovery("crystalHush", DKind.SPELL, "Crystal hush",
            "Quiets a humming crystal for an hour. It sulks afterwards. Crystals are petty."),
        Discovery("mapInk", DKind.SPELL, "Wandering ink",
            "Draws the path she walked today on any page. Walking in circles gives it a headache."),

        // Lore, in order
        Discovery("lore1", DKind.LORE, "Page 1: Pretty stones",
            "At first the crystals were only pretty. People wore them, sold them, swapped them for bread. The merchants said they brought luck. They hummed at night, softly, and nobody minded."),
        Discovery("lore2", DKind.LORE, "Page 2: The trade",
            "Everyone wanted more. The ledgers say the price doubled every week. Nobody asked where the crystals came from, or why they kept growing in the shop windows."),
        Discovery("lore3", DKind.LORE, "Page 3: Forgetting",
            "First people forgot small things: a name, a song, where the kettle was. Then they forgot why they cared. The crystals were drinking memories, and everyone was too tired to notice."),
        Discovery("lore4", DKind.LORE, "Page 4: The statues",
            "Then people stood still in the market and never moved again. Their faces stayed kind. Gogo tells herself they are only sleeping."),
        Discovery("lore5", DKind.LORE, "Page 5: Step two",
            "She was casting a protection spell. She got step two wrong. She always gets step two wrong. There was a flash, and the crystal went into her eye instead of her heart."),
        Discovery("lore6", DKind.LORE, "Page 6: The quiet town",
            "When she woke up, the birds were singing and the cats were fine. Every person was crystal. She made tea, because she didn't know what else to do."),
        Discovery("lore7", DKind.LORE, "Page 7: The eye",
            "The crystal eye sees things: old glows in stones, hidden paths, and you. She can see you and hear you. She doesn't know how. She's glad."),
        Discovery("lore8", DKind.LORE, "Page 8: One note",
            "Every crystal hums the same note, and the note points somewhere far away. The old maps call it the Endless Crystal. If the curse has a heart, it's there."),

        // Memories freed from purified crystals
        Discovery("memBaker", DKind.MEMORY, "A baker's morning",
            "Flour on the counter, the oven ticking, a child stealing the end of a loaf. The baker pretends not to see."),
        Discovery("memLighthouse", DKind.MEMORY, "The lighthouse keeper",
            "Counting boats at dusk. Twelve went out, twelve came back. A good day. Gogo gives this one back to the sea, from a safe distance."),
        Discovery("memDance", DKind.MEMORY, "First dance",
            "Two people stepping on each other's feet in a crowded square, laughing too hard to stop."),
        Discovery("memBench", DKind.MEMORY, "A promise",
            "\"Same bench, next spring.\" The bench is still there. Gogo sits on it sometimes, in case."),
        Discovery("memTrader", DKind.MEMORY, "The trader's doubt",
            "A trader holds a shard up to the light and thinks: this one hums like it's hungry. He sells it anyway."),
        Discovery("memLullaby", DKind.MEMORY, "A lullaby",
            "Someone humming to a baby. It's the same tune the singing crystals hum. Gogo writes it down before it fades."),

        // Postcards of the places
        Discovery("pcAtelier", DKind.POSTCARD, "The Atelier", "Home. Books on every wall, the kettle never cold.", Places.ATELIER),
        Discovery("pcTemple", DKind.POSTCARD, "The Overgrown Temple", "The vines win a little more every year. The moss is winning too.", Places.TEMPLE),
        Discovery("pcCave", DKind.POSTCARD, "The Glowing Cave", "Glowing mushrooms, dripping water. Gogo loves one of those.", Places.CAVE),
        Discovery("pcSky", DKind.POSTCARD, "The Sky Garden", "Floating islands and the best tea view in the world.", Places.SKY),
        Discovery("pcGrove", DKind.POSTCARD, "The Lantern Grove", "Trees that keep the lamps lit, all night, for nobody. Now for Gogo.", Places.GROVE),
        Discovery("pcRuins", DKind.POSTCARD, "The Red Ivy Ruins", "Red ivy, old statues, and too many puddles.", Places.RED_RUINS),
        Discovery("pcSeaside", DKind.POSTCARD, "The Seaside Pavilion", "A lovely view of a terrifying amount of water.", Places.SEASIDE),
        Discovery("pcCaravan", DKind.POSTCARD, "The Caravan", "A home on wheels that smells of lavender and old maps.", Places.CARAVAN),
        Discovery("pcObservatory", DKind.POSTCARD, "The Observatory", "Where the stars get read like books.", Places.OBSERVATORY),
        Discovery("pcGalaxy", DKind.POSTCARD, "The Galaxy Dome", "Under this many stars, the curse feels small.", Places.GALAXY_DOME),
        Discovery("pcLibrary", DKind.POSTCARD, "The Grand Library", "Every book she needs, right next to a pool. Typical.", Places.GRAND_LIBRARY),
    )
    private val byId = all.associateBy { it.id }
    fun byId(id: String) = byId[id]

    private val weights = mapOf(DKind.SPELL to 3, DKind.LORE to 3, DKind.MEMORY to 2, DKind.POSTCARD to 2)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_discoveries", Context.MODE_PRIVATE)

    /** Ids in the order they were found. */
    fun found(ctx: Context): List<String> {
        val arr = JSONArray(prefs(ctx).getString("found", "[]")!!)
        return (0 until arr.length()).map { arr.getString(it) }
    }

    /** Picks and records the next discovery, or null when everything has been found. */
    @Synchronized
    fun discover(ctx: Context): Discovery? {
        val have = found(ctx).toSet()
        val left = all.filter { it.id !in have }
        if (left.isEmpty()) return null
        val byKind = left.groupBy { it.kind }
        val kinds = weights.filterKeys { it in byKind }
        var roll = Random.nextInt(kinds.values.sum())
        val kind = kinds.entries.first { roll -= it.value; roll < 0 }.key
        val pool = byKind.getValue(kind)
        val d = if (kind == DKind.LORE) pool.first() else pool[Random.nextInt(pool.size)]
        val arr = JSONArray(prefs(ctx).getString("found", "[]")!!).put(d.id)
        prefs(ctx).edit().putString("found", arr.toString()).apply()
        return d
    }

    fun clear(ctx: Context) = prefs(ctx).edit().clear().apply()
}
