package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import kotlin.random.Random

/**
 * Gogo's two levels, max 100 in the demo (Raphael, 2026-12-07): very fast at first, so a player can reach
 * level 10 on day one, then slower. Anchors, everything in between smoothed:
 * Research (minutes of Focus): L5 1 h, L10 3 h, L20 12 h, L50 45 h, L100 135 h.
 * Exploration (explorer points, about one per step): L5 3k, L10 10k, L20 50k, L50 200k, L100 600k.
 * Each table holds the total needed for levels 2..100.
 */
object Levels {
    const val MAX_LEVEL = 100
    private val RESEARCH = longArrayOf(
        7, 21, 39, 60, 81, 102, 124, 150, 180, 219,
        262, 310, 362, 419, 478, 537, 598, 658, 720, 782,
        843, 905, 966, 1028, 1089, 1151, 1212, 1274, 1335, 1397,
        1459, 1520, 1582, 1645, 1708, 1772, 1838, 1904, 1971, 2040,
        2109, 2179, 2251, 2323, 2397, 2471, 2546, 2623, 2700, 2782,
        2866, 2950, 3035, 3122, 3209, 3298, 3388, 3478, 3570, 3663,
        3757, 3851, 3947, 4044, 4142, 4241, 4342, 4443, 4545, 4648,
        4753, 4858, 4964, 5072, 5180, 5290, 5401, 5512, 5625, 5739,
        5854, 5969, 6086, 6204, 6323, 6443, 6565, 6687, 6810, 6934,
        7060, 7186, 7313, 7442, 7571, 7702, 7834, 7966, 8100,
    )
    private val EXPLORE = longArrayOf(
        335, 1004, 1921, 3000, 4079, 5223, 6499, 8092, 10000, 12689,
        15761, 19214, 23050, 27268, 31704, 36195, 40742, 45343, 50000, 54657,
        59313, 63970, 68627, 73284, 77940, 82597, 87254, 91910, 96567, 101224,
        105881, 110552, 115272, 120040, 124867, 129767, 134738, 139781, 144896, 150083,
        155342, 160673, 166075, 171550, 177096, 182714, 188404, 194166, 200000, 206162,
        212400, 218712, 225100, 231562, 238100, 244712, 251400, 258162, 265000, 271912,
        278900, 285962, 293100, 300312, 307600, 314962, 322400, 329912, 337500, 345162,
        352900, 360712, 368600, 376562, 384600, 392712, 400900, 409162, 417500, 425912,
        434400, 442962, 451600, 460312, 469100, 477962, 486900, 495912, 505000, 514162,
        523400, 532712, 542100, 551562, 561100, 570712, 580400, 590162, 600000,
    )

    /** The first Location after home opens at Exploration 5, then one every 3 levels (map doc). */
    private const val FIRST_LOCATION_LEVEL = 5
    private const val LEVELS_PER_LOCATION = 3

    /** Explorer points at which the [n]th Location opens (n = 2 is the first after home). */
    fun locationCost(n: Int): Long {
        if (n <= 1) return 0L
        val lv = (FIRST_LOCATION_LEVEL + (n - 2) * LEVELS_PER_LOCATION).coerceAtMost(MAX_LEVEL)
        return EXPLORE[lv - 2]
    }

    /** [level] starts at 1; [floor] and [next] are the totals where this level started and where the next one starts. */
    data class Lv(val level: Int, val value: Long, val floor: Long, val next: Long) {
        val max: Boolean get() = level >= MAX_LEVEL
        val frac: Float get() = if (max) 1f else ((value - floor).toFloat() / (next - floor)).coerceIn(0f, 1f)
        val intoLevel: Long get() = if (max) 0L else value - floor
        val span: Long get() = if (max) 0L else next - floor
    }

    private fun of(v: Long, t: LongArray): Lv {
        var floor = 0L
        for ((i, th) in t.withIndex()) {
            if (v < th) return Lv(i + 1, v, floor, th)
            floor = th
        }
        return Lv(MAX_LEVEL, v, t.last(), t.last())
    }

    fun exploration(points: Long) = of(points, EXPLORE)
    fun research(minutes: Long) = of(minutes, RESEARCH)
}

enum class DKind(val label: String, val plural: String) {
    SPELL("Spell", "Spells"),
    LORE("Lore page", "Lore"),
    MEMORY("Freed memory", "Memories"),
    POSTCARD("Postcard", "Postcards"),
    POTION("Potion recipe", "Potions"),
    ARCANA("Ancient arcana", "Arcana"),
    SKILL("Skill", "Skills"),
    TEA("Tea blend", "Teas"),
    CREATURE("Creature note", "Creatures"),
    CONSTELLATION("Constellation", "Stars"),
    /** Chapter pages (Chapter 1: Tea for Two). Written by the story, never found at random; shown in the Story tab. */
    STORY("Chapter page", "Chapter pages"),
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
            "Less than ten years ago, red crystals began to appear everywhere at once: in fields, riverbanks, cellars and cliffs. Nobody had ever seen one before. At first they were only pretty. People dug them up, wore them, sold them, swapped them for bread. The merchants said they brought luck. They hummed at night, softly, and nobody minded."),
        Discovery("lore2", DKind.LORE, "Page 2: The trade",
            "Everyone wanted more, and there was always more to dig. The price doubled every week anyway. The elders and the mages agreed on only one thing: the crystal was new. Not one old book mentioned it. Nobody could explain why a stone would start growing everywhere at once, and after a while, nobody wanted to ask."),
        Discovery("lore3", DKind.LORE, "Page 3: Forgetting",
            "First people forgot small things: a name, a song, where the kettle was. Then they forgot why they cared. The crystals were drinking memories, and everyone was too tired to notice."),
        Discovery("lore4", DKind.LORE, "Page 4: The statues",
            "Then, in a single week, people stood still in the market and never moved again. Their faces stayed kind. Gogo tells herself they are only sleeping."),
        Discovery("lore5", DKind.LORE, "Page 5: Step two",
            "Her teacher was casting the great protection spell, and she was helping. She got step two wrong. She always gets step two wrong. There was a flash, and a green crystal went into her eye instead of her heart."),
        Discovery("lore6", DKind.LORE, "Page 6: The quiet town",
            "When she woke up, the birds were singing and the cats were fine. Every person was crystal. She made tea, because she didn't know what else to do."),
        Discovery("lore7", DKind.LORE, "Page 7: The eye",
            "The green crystal in her eye is an emerald. It sees things: old glows in stones, hidden paths, and you. She can see you and hear you. She doesn't know how. She's glad."),
        Discovery("lore8", DKind.LORE, "Page 8: The empty stone",
            "Every crystal holds a little magic, and under a lens you can see it: fine lines of light gathered around the flaws inside. Red crystal has none. It gives off more light and heat than anything, and there is nothing inside it to show where its power comes from. Gogo doesn't know where it comes from either. She is going to find out."),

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
        Discovery("pcObservatory", DKind.POSTCARD, "The Observatory", "Half of it fell. She put the half with the telescope back together.", Places.OBSERVATORY),
        Discovery("pcGalaxy", DKind.POSTCARD, "The Galaxy Dome", "Under this many stars, the curse feels small.", Places.GALAXY_DOME),
        Discovery("pcLibrary", DKind.POSTCARD, "The Grand Library", "Every book she needs, right next to a pool. Typical.", Places.GRAND_LIBRARY),

        // Potion recipes (for Craft, later)
        Discovery("potGlow", DKind.POTION, "Glow draught",
            "Drink it and your fingertips glow for an hour. Useful for reading in bed. Less useful for hiding."),
        Discovery("potCourage", DKind.POTION, "Puddle courage",
            "One sip and puddles look slightly less evil. Gogo has brewed six bottles and drunk none."),
        Discovery("potPurify", DKind.POTION, "Clearwater tonic",
            "Rinses a red crystal until it turns turquoise. Smells like mint and old pennies."),
        Discovery("potSleep", DKind.POTION, "Featherbed philtre",
            "Three drops and you sleep like a cat in the sun. Four drops and you wake up next week."),

        // Ancient arcana: five runes that make one inscription, found in order
        Discovery("arc1", DKind.ARCANA, "Rune of the Root (1 of 5)",
            "Carved under the temple steps. It means \"what holds\". Gogo traced it in her notebook three times to be sure."),
        Discovery("arc2", DKind.ARCANA, "Rune of the Lantern (2 of 5)",
            "Found on a grove lantern, under the wax. It means \"what guides\"."),
        Discovery("arc3", DKind.ARCANA, "Rune of the Tide (3 of 5)",
            "Painted on the seaside pavilion, very close to the water. She copied it with her eyes shut. It means \"what returns\"."),
        Discovery("arc4", DKind.ARCANA, "Rune of the Eye (4 of 5)",
            "Her crystal eye showed it glowing on the observatory dome. It means \"what sees\"."),
        Discovery("arc5", DKind.ARCANA, "Rune of the Heart (5 of 5)",
            "The last rune. Read together: \"What holds, what guides, what returns, what sees: the heart remembers.\" Gogo has read it forty times. She thinks it's about the Endless Crystal."),

        // Skills (their bonuses come later)
        Discovery("skLightStep", DKind.SKILL, "Light step",
            "Gogo learned to walk around puddles without looking. Chests feel a little closer now."),
        Discovery("skSpeedRead", DKind.SKILL, "Speed reading",
            "She reads a page in the time it takes the kettle to sigh."),
        Discovery("skSteadyHand", DKind.SKILL, "Steady hand",
            "Her spells wobble less. Step two still wobbles."),
        Discovery("skCrystalSense", DKind.SKILL, "Crystal sense",
            "Her eye tingles near hidden crystals, like a cat noticing a mouse behind the wall."),

        // Tea blends
        Discovery("teaMoonmint", DKind.TEA, "Moonmint and honey",
            "Cool like a summer night, sweet like a good excuse to sit down."),
        Discovery("teaStorm", DKind.TEA, "Storm-day black",
            "Strong enough to make thunder sound cozy. Drunk far, far from the window."),
        Discovery("teaCloud", DKind.TEA, "Sky garden white",
            "Picked on the floating islands. Tastes a little of altitude."),
        Discovery("teaEmber", DKind.TEA, "Lantern ember",
            "Smoky and warm, brewed over a grove lantern. The tree didn't mind."),

        // Creature notes: animals the curse spared
        Discovery("crFox", DKind.CREATURE, "The moss fox",
            "Green-tipped tail, very polite. Steals exactly one biscuit per visit."),
        Discovery("crOwl", DKind.CREATURE, "The library owl",
            "Lives above the grand library pool. Judges Gogo's reading choices in silence."),
        Discovery("crCrab", DKind.CREATURE, "The pavilion crab",
            "Walks sideways out of the sea to say hello. Gogo says hello back from a bench, standing on it."),
        Discovery("crDragon", DKind.CREATURE, "Something very large",
            "The ground under the sky garden hummed, low and slow, like something very large breathing in its sleep. The birds didn't mind. Gogo minded a little. She wants to hear it again."),

        // Constellations, mapped at the observatory
        Discovery("stTeapot", DKind.CONSTELLATION, "The Teapot",
            "Seven stars and a spout. Gogo named it herself and refuses to discuss it."),
        Discovery("stOtter", DKind.CONSTELLATION, "The Swimming Otter",
            "An otter on its back, floating on nothing. The only kind of swimming she approves of."),
        Discovery("stEye", DKind.CONSTELLATION, "The Open Eye",
            "One bright star that blinks when she looks at it with her crystal eye."),
        Discovery("stWanderer", DKind.CONSTELLATION, "The Wanderer",
            "A traveller with a hat, pointing toward the far north-east. Gogo doesn't know what is out there. She would like to."),
    )
    private val byId = all.associateBy { it.id }
    /** Kept for players who found them, never rolled again: "The trader's doubt" is now Kaede's memory (Chapter 1). */
    private val retired = setOf("memTrader")
    fun byId(id: String) = byId[id]

    private val weights = mapOf(
        DKind.SPELL to 3, DKind.LORE to 3, DKind.MEMORY to 2, DKind.POSTCARD to 2, DKind.POTION to 2,
        DKind.ARCANA to 2, DKind.SKILL to 2, DKind.TEA to 2, DKind.CREATURE to 2, DKind.CONSTELLATION to 2,
    )
    /** These kinds are found in order. */
    private val ordered = setOf(DKind.LORE, DKind.ARCANA)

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
        val left = all.filter { it.id !in have && it.id !in retired }
        if (left.isEmpty()) return null
        val byKind = left.groupBy { it.kind }
        val kinds = weights.filterKeys { it in byKind }
        var roll = Random.nextInt(kinds.values.sum())
        val kind = kinds.entries.first { roll -= it.value; roll < 0 }.key
        val pool = byKind.getValue(kind)
        val d = if (kind in ordered) pool.first() else pool[Random.nextInt(pool.size)]
        val arr = JSONArray(prefs(ctx).getString("found", "[]")!!).put(d.id)
        prefs(ctx).edit().putString("found", arr.toString()).apply()
        return d
    }

    /** Records [id] as found (the story teaches it), if it isn't already. */
    @Synchronized
    fun learn(ctx: Context, id: String): Discovery? {
        val d = byId[id] ?: return null
        if (id in found(ctx)) return null
        val arr = JSONArray(prefs(ctx).getString("found", "[]")!!).put(id)
        prefs(ctx).edit().putString("found", arr.toString()).apply()
        return d
    }

    fun clear(ctx: Context) = prefs(ctx).edit().clear().apply()
}
