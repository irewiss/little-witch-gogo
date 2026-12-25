package com.littlewitch.gogo

/**
 * The game's fixed content: materials, recipes, stickers, Locations and their Scenes, and the numbers that pace them.
 * Concept v3 (Raphael, 2026-12-13). Numbers are starting values, to tune after his test week.
 */

/** A crafting material. [icon] is a drawable in res/drawable-nodpi. */
data class Material(val id: String, val name: String, val icon: Int)

object Materials {
    val all = listOf(
        Material("twig", "Twig", R.drawable.item_twig),
        Material("leaf", "Leaf", R.drawable.item_leaf),
        Material("moss", "Moss", R.drawable.item_moss),
        Material("pebble", "Pebble", R.drawable.item_pebble),
        Material("feather", "Feather", R.drawable.item_feather),
        Material("acorn", "Acorn", R.drawable.item_acorn),
        Material("moonmint", "Moonmint", R.drawable.item_moonmint),
        Material("star_anise", "Star anise", R.drawable.item_star_anise),
        Material("shard", "Crystal shard", R.drawable.item_dull_shard),
        Material("shell", "Snail shell", R.drawable.item_snail_shell),
        Material("sea_glass", "Sea glass", R.drawable.item_sea_glass),
        Material("cloud_wool", "Cloud wool", R.drawable.item_cloud_wool),
        Material("wick", "Wick", R.drawable.item_wick),
        Material("ink", "Ink", R.drawable.item_ink_blot),
        Material("notes", "Notes", R.drawable.item_notes),
        Material("spell_page", "Spell page", R.drawable.item_spell_page),
    )
    fun byId(id: String) = all.firstOrNull { it.id == id }

    /** What Gogo finds while you study (at home: books, purifying, spells). */
    val study = listOf("ink", "notes", "wick", "moonmint", "shard", "ink", "notes", "spell_page")
}

enum class RecipeKind { FURNITURE, SNACK }

/**
 * Something Gogo can make. Furniture is made during the next Walk or Study and revealed at the check-in;
 * snacks and potions are made on the spot. [level] is the Witchcraft level that teaches it.
 * Icons are placeholders until furniture art exists.
 */
data class Recipe(
    val id: String, val name: String, val kind: RecipeKind, val icon: Int,
    val cost: Map<String, Int>, val level: Int,
    /** Snacks: the effect, in the player's words. */
    val effect: String = "",
)

/** Where a piece of furniture can go: on the floor, on a shelf or ledge (small pieces), or hung on the wall. */
enum class FurnSpot { FLOOR, SMALL, WALL }

/** Furniture art (Raphael, 2026-12-16): where each piece goes and how tall it stands in painting pixels (Gogo is about 500). */
object Furn {
    private val spot = mapOf(
        "star_easel" to FurnSpot.FLOOR, "crystal_bell" to FurnSpot.FLOOR, "kettle_stove" to FurnSpot.FLOOR, "lens_stand" to FurnSpot.FLOOR,
        "pouic_basket" to FurnSpot.FLOOR, "cushion_pile" to FurnSpot.FLOOR,
        "moss_pot" to FurnSpot.SMALL, "moon_lamp" to FurnSpot.SMALL,
        "ribbon_garland" to FurnSpot.WALL, "herb_bundle" to FurnSpot.WALL, "shell_chime" to FurnSpot.WALL, "jar_shelf" to FurnSpot.WALL,
    )
    private val height = mapOf(
        "star_easel" to 430f, "crystal_bell" to 340f, "kettle_stove" to 440f, "lens_stand" to 400f, "pouic_basket" to 170f, "cushion_pile" to 210f,
        "moss_pot" to 200f, "moon_lamp" to 250f, "ribbon_garland" to 120f, "herb_bundle" to 230f, "shell_chime" to 280f, "jar_shelf" to 130f,
    )
    fun spot(id: String) = spot[id] ?: FurnSpot.FLOOR
    /** Painted height of a piece, or null (the spot's own height). */
    fun height(id: String): Float? = height[id]
    /** Can [id] go in a slot of this kind? Floor spots take floor and small pieces, shelves only small ones, wall spots only hanging ones. */
    fun fits(id: String, slot: SlotKind) = when (spot(id)) {
        FurnSpot.FLOOR -> slot == SlotKind.FLOOR
        FurnSpot.SMALL -> slot != SlotKind.WALL
        FurnSpot.WALL -> slot == SlotKind.WALL
    }
}

object Recipes {
    val all = listOf(
        // Gogo's study desk: tap it to choose a timed Study (Raphael, 2026-12-15). Art by Raphael (2026-12-15).
        Recipe("study_desk", "Study desk", RecipeKind.FURNITURE, R.drawable.furn_study_desk, mapOf("twig" to 2), 1),
        Recipe("firefly_lantern", "Firefly lantern", RecipeKind.FURNITURE, R.drawable.item_firefly_jar, mapOf("twig" to 2, "wick" to 1), 1),
        Recipe("moss_pot", "Potted moss", RecipeKind.FURNITURE, R.drawable.furn_moss_pot, mapOf("moss" to 3, "pebble" to 1), 2),
        Recipe("shell_chime", "Shell chime", RecipeKind.FURNITURE, R.drawable.furn_shell_chime, mapOf("shell" to 3, "twig" to 1), 3),
        Recipe("lens_stand", "Reading lens", RecipeKind.FURNITURE, R.drawable.furn_lens_stand, mapOf("sea_glass" to 2, "twig" to 2), 4),
        Recipe("ribbon_garland", "Ribbon garland", RecipeKind.FURNITURE, R.drawable.furn_ribbon_garland, mapOf("cloud_wool" to 2, "feather" to 2), 5),
        Recipe("crystal_bell", "Crystal bell", RecipeKind.FURNITURE, R.drawable.furn_crystal_bell, mapOf("shard" to 2, "pebble" to 2), 6),
        // Levels 8-20 (2026-12-15, loop fix 1). Placeholder icons until the furniture art (batch 2 of the art list).
        Recipe("pouic_basket", "Pouic's basket", RecipeKind.FURNITURE, R.drawable.furn_pouic_basket, mapOf("twig" to 3, "moss" to 2), 8),
        Recipe("kettle_stove", "Kettle stove", RecipeKind.FURNITURE, R.drawable.furn_kettle_stove, mapOf("pebble" to 3, "twig" to 2), 10),
        Recipe("herb_bundle", "Hanging herbs", RecipeKind.FURNITURE, R.drawable.furn_herb_bundle, mapOf("leaf" to 3, "moonmint" to 2), 12),
        Recipe("star_easel", "Star chart easel", RecipeKind.FURNITURE, R.drawable.furn_star_easel, mapOf("twig" to 2, "notes" to 2, "ink" to 1), 14),
        Recipe("cushion_pile", "Cushion pile", RecipeKind.FURNITURE, R.drawable.furn_cushion_pile, mapOf("cloud_wool" to 3, "feather" to 2), 16),
        Recipe("jar_shelf", "Crystal jar shelf", RecipeKind.FURNITURE, R.drawable.furn_jar_shelf, mapOf("shard" to 3, "sea_glass" to 2), 18),
        Recipe("moon_lamp", "Moon lamp", RecipeKind.FURNITURE, R.drawable.furn_moon_lamp, mapOf("shard" to 2, "spell_page" to 2, "wick" to 1), 20),
        // Snacks are kept, then given (loop fix 5): to Gogo for +20% on the next session, to Pouic for a heart,
        // or left in the Critter Pen to lure a new critter.
        Recipe("moonmint_tea", "Moonmint tea", RecipeKind.SNACK, R.drawable.item_moonmint, mapOf("moonmint" to 2), 1,
            effect = "Give it to me, Pouic, or the critters."),
        Recipe("acorn_cookie", "Acorn cookie", RecipeKind.SNACK, R.drawable.item_acorn, mapOf("acorn" to 2, "leaf" to 1), 2,
            effect = "Give it to me, Pouic, or the critters."),
    )
    fun byId(id: String?) = all.firstOrNull { it.id == id }
}

/** A sticker for the album. Icons are placeholders. */
data class Sticker(val id: String, val name: String, val icon: Int)

object Stickers {
    val all = listOf(
        Sticker("doodle", "Gogo's doodle", R.drawable.item_doodle),
        Sticker("bookmark", "Ribbon bookmark", R.drawable.item_bookmark),
        Sticker("letter", "Little letter", R.drawable.item_letter),
        Sticker("map_corner", "Map corner", R.drawable.item_map_corner),
        Sticker("name_stone", "Name stone", R.drawable.item_name_stone),
        Sticker("gigglecap", "Gigglecap", R.drawable.item_gigglecap),
        Sticker("spectacles", "Spectacles", R.drawable.item_spectacles),
        Sticker("tea_recipe", "Tea recipe", R.drawable.item_tea_recipe),
        Sticker("crystal_moods", "Crystal moods", R.drawable.item_crystal_moods),
        Sticker("firefly", "Firefly jar", R.drawable.item_firefly_jar),
        Sticker("dragon_scale", "Dragon scale", R.drawable.item_dragon_scale),
        Sticker("singing_shard", "Singing shard", R.drawable.item_singing_shard),
        Sticker("lost_spell", "Lost spell", R.drawable.item_lost_spell),
        Sticker("sky_sprout", "Sky sprout", R.drawable.item_cutting_sky),
        Sticker("temple_sprout", "Temple sprout", R.drawable.item_cutting_temple),
        // Found under the covers by the find quests (Quests.Find, 2026-12-25), from art that had no use yet.
        Sticker("ribbon", "Pony's ribbon", R.drawable.item_ribbon),
        Sticker("temple_bell", "Breakfast bell", R.drawable.item_temple_bell),
        Sticker("ledger", "Market ledger", R.drawable.item_trade_ledger),
        Sticker("reading_lens", "Reading lens", R.drawable.item_reading_lens),
    )
    fun byId(id: String) = all.firstOrNull { it.id == id }
}

/**
 * A Scene of a Location. Its magic circle wakes once Gogo has gathered [World.charge] Ley energy IN this Scene
 * (Raphael, 2026-12-15: "study 2, 4, 6, 8, 10 min in the previous scene"); its runes then restore the Scene and
 * open Scene [opens]. [senseAt] is the old global threshold, kept only to move old saves over (Save.migrateCharge).
 */
data class SceneDef(val place: Place, val senseAt: Long, val opens: String?)

/** A Location on the map: reached when the points reach [reachAt]. Its first Scene opens on arrival. */
data class Loc(val id: Int, val reachAt: Long, val scenes: List<SceneDef>, val materials: List<String>) {
    val name: String get() = Atlas.name(id)
    val pos: Pt get() = Atlas.pos(id)
}

object World {
    /** Points: 1 per step, 50 per Study minute (100 with "Study pays the same as walking"). */
    const val POINTS_PER_STEP = 1L
    const val POINTS_PER_STUDY_MIN = 50L
    const val POINTS_PER_STUDY_MIN_EQUAL = 100L
    /** Day 1 counts triple ("beginner's luck"). */
    const val DAY_ONE_MULT = 3L
    /** A snack or potion: the next session gives 20% more (Raphael). */
    const val BOOST_PCT = 20

    val HOME = Loc(9, 0, listOf(
        SceneDef(Places.ATELIER, 0, "cave"),
        SceneDef(Places.CAVE, 300, "observatory"),
        SceneDef(Places.OBSERVATORY, 900, "tea_garden"),
        SceneDef(Places.TEA_GARDEN, 2_000, null),
    ), listOf("twig", "leaf", "pebble", "moonmint", "wick"))
    val MOUHTSUE = Loc(8, 150, listOf(
        SceneDef(Places.GROVE, 1_200, "red_ruins"),
        SceneDef(Places.RED_RUINS, 2_600, "temple"),
        SceneDef(Places.TEMPLE, 3_600, "grand_library"),
        SceneDef(Places.GRAND_LIBRARY, 5_000, null),
    ), listOf("twig", "moss", "acorn", "feather", "leaf", "moonmint"))
    val FUKUYAMOUH = Loc(11, 4_150, listOf(
        SceneDef(Places.CARAVAN, 6_000, "seaside"),
        SceneDef(Places.SEASIDE, 9_000, "sky"),
        SceneDef(Places.SKY, 12_000, "galaxy"),
        SceneDef(Places.GALAXY_DOME, 15_000, null),
    ), listOf("shell", "sea_glass", "feather", "pebble", "star_anise"))
    val HIMOUHJI = Loc(14, 16_150, listOf(
        SceneDef(Places.UNNAMED_TEMPLE, 22_000, null),
    ), listOf("cloud_wool", "shard", "star_anise", "pebble"))

    /** Towns that only a restored neighbour opens (never the old walking line). */
    const val FAR = Long.MAX_VALUE
    private val FAR_MATS = mapOf(
        SkyPlan.Region.FOREST to listOf("twig", "moss", "acorn", "leaf", "feather"),
        SkyPlan.Region.BLOSSOM to listOf("leaf", "feather", "moonmint", "star_anise"),
        SkyPlan.Region.COAST to listOf("shell", "sea_glass", "pebble", "feather"),
        SkyPlan.Region.SNOW to listOf("cloud_wool", "shard", "pebble", "wick"),
    )
    /** The twenty towns past the first four (2026-12-24): one place each, its circle drawn with its constellation. */
    val FAR_TOWNS: List<Loc> = Places.TOWN_PLACES.entries.sortedBy { it.key }.map { (id, place) ->
        Loc(id, FAR, listOf(SceneDef(place, 0, null)), FAR_MATS[SkyPlan.town(id)?.region] ?: listOf("twig", "leaf", "pebble"))
    }

    /** The first four in story order (the old walking line grows toward the next of them), then the far towns. */
    val locations = listOf(HOME, MOUHTSUE, FUKUYAMOUH, HIMOUHJI) + FAR_TOWNS
    fun loc(id: Int) = locations.firstOrNull { it.id == id }
    fun locOf(place: Place) = locations.firstOrNull { l -> l.scenes.any { it.place.id == place.id } }
    fun scene(id: String) = locations.flatMap { it.scenes }.firstOrNull { it.place.id == id }

    /** Every Scene in story order. */
    val allScenes: List<SceneDef> get() = locations.flatMap { it.scenes }

    /**
     * Minutes of Study a Scene's circle needs, gathered in that Scene: 2, 4, 6, 8, 10... rising by 2 per Scene in
     * story order (hidden Scenes included, when they are added to [locations]), 30 at most. The Atelier's circle is
     * the tutorial's. Walking fills it too: the same Ley energy, 1 per step (so 2 min = 100 steps).
     */
    fun chargeMin(id: String): Int {
        val i = allScenes.indexOfFirst { it.place.id == id }
        return if (i <= 0) 0 else (i * 2).coerceAtMost(30)
    }
    /** That need in Ley energy (the Study rate without the accessibility option). */
    fun charge(id: String): Long = chargeMin(id) * POINTS_PER_STUDY_MIN

    /** Locations reached by the old walking line with [points] (the far towns never are). */
    fun reached(points: Long) = locations.filter { points >= it.reachAt }
    /** The next Location the walking line grows toward, or null once the first four are reached. */
    fun next(points: Long) = locations.firstOrNull { it.reachAt != FAR && points < it.reachAt }

    /**
     * Every town Gogo can go to now (2026-12-24): home, the towns the walking line reached, and every town a restored
     * neighbour opened (its first place is open). Walking stays a bonus; restoring towns opens the map.
     */
    fun open(save: Save): List<Loc> =
        locations.filter { it.id == HOME.id || save.points >= it.reachAt || save.sceneOpen(it.scenes.first().place.id) }
    /** Every circle of the town is awake. */
    fun restored(save: Save, loc: Loc) = loc.scenes.all { save.circleDone(it.place.id) }
    /** An open town still has circles to wake: its constellations will open more ley lines, so the map is not at its end. */
    fun townsWaiting(save: Save) = open(save).any { !restored(save, it) }
    /** Towns joined to [loc] by a road (Atlas.ROADS). */
    fun neighbours(loc: Loc): List<Loc> = locations.filter { n -> Atlas.ROADS.any { (a, b) -> (a == loc.id && b == n.id) || (b == loc.id && a == n.id) } }

    /**
     * Whether Ley energy can still do anything (whole-game review 2026-12-25). It only grows the old walking line toward
     * the first four towns; since 2026-12-24 restoring Kamon opens all three of them, so for a new save there is never a
     * town left on that line. Before Kamon is restored nothing fills it either (Study and Walk are closed). Where this is
     * false, the screens show finds and XP and leave the Ley energy number out (it still adds up in the save).
     */
    fun leyMatters(save: Save) = (save.studyOpen || save.walkOpen) && next(save.points) != null

    /** How far along the current ley line, 0..1. */
    fun leyFrac(points: Long): Float {
        val nx = next(points) ?: return 1f
        val prev = locations.lastOrNull { it.reachAt <= points }?.reachAt ?: 0L
        return ((points - prev).toFloat() / (nx.reachAt - prev)).coerceIn(0f, 1f)
    }

    /** Witchcraft level from XP: level n needs 50 x n x (n-1) (L2 100, L3 300, L5 1,000, L10 4,500, L20 19,000).
     *  XP comes from doing different things, not from steps or minutes (loop fix 6): see [Xp]. */
    fun level(xp: Long): Int {
        var n = 1
        while (xpFor(n + 1) <= xp) n++
        return n
    }
    fun xpFor(level: Int): Long = 50L * level * (level - 1)

    /** Decoration spots open with the Witchcraft level. */
    val slotLevel = mapOf("mantel" to 1, "window" to 2, "floor_left" to 3, "desk" to 1, "floor_right" to 5,
        "wall_a" to 3, "wall_b" to 5, "floor_far_left" to 6, "wall_c" to 9, "floor_far_right" to 12)

    /** Daily step milestones (concept v3): 1,000 "you went out!", 7,000 the "healthy day". */
    val MILESTONES = listOf(1_000L, 3_000L, 5_000L, 7_000L, 10_000L)
    /** Extra finds and XP for each milestone. */
    fun milestoneFinds(m: Long) = when (m) { 1_000L -> 3; 7_000L -> 5; 10_000L -> 1; else -> 2 }
    fun milestoneXp(m: Long) = when (m) { 1_000L -> 100L; 7_000L -> 200L; else -> 50L }
}

/**
 * Witchcraft XP (loop fix 6, Raphael 2026-12-15): Ley energy comes only from steps and Study and grows the ley line;
 * XP comes from doing different things, so the two bars mean two different things. Pacing aim: level 5-6 on day one,
 * level 10 around day 3, level 20 around day 14.
 */
object Xp {
    /** A Walk check-in: base + 1 per 100 steps (up to +100); the first Walk of the day adds [FIRST_OF_DAY]. */
    const val WALK = 50L
    /** A Study check-in: base + 5 per minute (up to +150); the first Study of the day adds [FIRST_OF_DAY]. */
    const val STUDY = 50L
    const val FIRST_OF_DAY = 100L
    const val CIRCLE = 100L
    /** A place cleaned by hand (its cover wiped, its red crystal pulled out). */
    const val CLEAN = 40L
    const val CRAFT_FURNITURE = 50L
    const val CRAFT_SNACK = 20L
    /** The first time each piece of furniture is placed. */
    const val PLACE_NEW = 40L
    /** A snack given to Gogo, Pouic or the critters: up to 3 a day count. */
    const val GIFT = 20L
    const val GIFTS_A_DAY = 3
    const val NEW_CRITTER = 60L
}

/**
 * What each Witchcraft level gives (loop fix 1): every level up to 20 brings something real. Recipes and
 * decoration spots open with the level (Recipe.level, World.slotLevel); the gifts below are handed out once.
 */
object Levels {
    enum class Gift { STICKER, CRITTER, BUNDLE, SNACKS }
    val gifts: Map<Int, Gift> = mapOf(
        4 to Gift.STICKER, 6 to Gift.CRITTER, 7 to Gift.BUNDLE, 9 to Gift.STICKER, 11 to Gift.CRITTER, 13 to Gift.SNACKS,
        15 to Gift.STICKER, 17 to Gift.CRITTER, 19 to Gift.BUNDLE, 3 to Gift.SNACKS,
    )
    const val MAX = 20

    /** What level [n] brings, in the player's words, for the "Next" line and the level-up window. */
    fun text(n: Int): String {
        val parts = mutableListOf<String>()
        Recipes.all.filter { it.level == n && n > 1 }.forEach { parts += "${it.name} recipe" }
        World.slotLevel.filter { it.value == n && n > 1 }.keys.forEach { id -> Places.ATELIER.slots.firstOrNull { it.id == id }?.let { parts += "new spot: ${it.name}" } }
        when (gifts[n]) {
            Gift.STICKER -> parts += "a sticker"
            Gift.CRITTER -> parts += "a new critter"
            Gift.BUNDLE -> parts += "a bag of materials"
            Gift.SNACKS -> parts += "2 snacks"
            null -> {}
        }
        return parts.joinToString(", ").replaceFirstChar { it.uppercase() }
    }
}

/**
 * A critter for the Critter Pen (Raphael, 2026-12-15): about 20 small odd creatures that jump around and look
 * silly. Names and looks are placeholders until Raphael draws them; [where] says how players find it.
 * Art hook: assets/critters/<id>/ (an idle strip and a silly strip, see the art list). Until then a drawn blob.
 */
data class Critter(val id: String, val name: String, val color: Long, val where: String, val loc: Int? = null, val lure: String? = null)

/** What a critter says when tapped (Raphael, 2026-12-20): its own word, sometimes stretched as if it were talking. */
object CritterVoice {
    private val lines = mapOf(
        "shiba_pup" to listOf("Boop", "Boop!", "Boop boop?", "Booooop"),
        "pink_bunny" to listOf("Stique", "Stique!", "Stiqu'stique stiiiique", "Stique stique?"),
        "black_bunny" to listOf("Stache", "Stache!", "Stachestache staaache", "Stache?"),
        "avocado" to listOf("Stitchy", "Stitchy!", "Stitchy stitchy", "Stiiitchy"),
        "lime_blob" to listOf("flap flap", "flap flap... flap!", "flap flap flap", "flaaap"),
    )
    fun say(id: String): String? = lines[id]?.random()
}

object Critters {
    val all = listOf(
        // Found at home, during an unbroken Study (rewards the phone-less moments).
        Critter("dust_bunny", "Dust bunny", 0xFFBFB3A3, "Comes out during a long **Study** with no pause."),
        Critter("ink_blob", "Ink blob", 0xFF3E4A7A, "Comes out during a long **Study** with no pause."),
        Critter("teacup_mole", "Teacup mole", 0xFF9C6B4E, "Comes out during a long **Study** with no pause."),
        Critter("candle_moth", "Candle moth", 0xFFF2D27A, "Comes out during a long **Study** with no pause."),
        // Follow Gogo home from Walks (one kind per Location).
        Critter("moss_puff", "Moss puff", 0xFF7DB86A, "Follows me home from **Walks** to **Mouhtsue**.", loc = 8),
        Critter("acorn_imp", "Acorn imp", 0xFFB07A3A, "Follows me home from **Walks** to **Mouhtsue**.", loc = 8),
        Critter("lantern_newt", "Lantern newt", 0xFFE8A33C, "Follows me home from **Walks** to **Mouhtsue**.", loc = 8),
        Critter("pebble_crab", "Pebble crab", 0xFFB8B0A0, "Follows me home from **Walks** to **Kamouhnarimon**.", loc = 9),
        Critter("twig_sprite", "Twig sprite", 0xFF8C6A42, "Follows me home from **Walks** to **Kamouhnarimon**.", loc = 9),
        Critter("shell_snail", "Shell snail", 0xFFE6B8A8, "Follows me home from **Walks** to **Fukuyamouh**.", loc = 11),
        Critter("foam_pup", "Foam pup", 0xFFDDEEF0, "Follows me home from **Walks** to **Fukuyamouh**.", loc = 11),
        Critter("kite_ray", "Kite ray", 0xFF6FA9D8, "Follows me home from **Walks** to **Fukuyamouh**.", loc = 11),
        Critter("cloud_lamb", "Cloud lamb", 0xFFF2F2F7, "Follows me home from **Walks** to **Himouhji**.", loc = 14),
        Critter("bell_beetle", "Bell crab", 0xFFC9A13A, "Follows me home from **Walks** to **Himouhji**.", loc = 14),
        // Lured with a snack left in the pen.
        Critter("mint_hopper", "Mint hopper", 0xFFA6E3C8, "Leave **Moonmint tea** in the pen.", lure = "moonmint_tea"),
        Critter("cookie_hog", "Cookie hog", 0xFFD9A066, "Leave an **Acorn cookie** in the pen.", lure = "acorn_cookie"),
        // Witchcraft level gifts, and the healthy day.
        Critter("star_mouse", "Star mouse", 0xFFB9A6E8, "A gift at a **Witchcraft level**."),
        Critter("button_owl", "Button owl", 0xFF8A7058, "A gift at a **Witchcraft level**."),
        Critter("puddle_frog", "Puddle frog", 0xFF5FB3A0, "A gift at a **Witchcraft level**."),
        // Raphael's second critter sheet (names and sounds his, 2026-12-20); the source text is a placeholder: each turns up on its own.
        Critter("shiba_pup", "Boop", 0xFFE8A33C, "Turns up on its own during a **Study** or a **Walk**."),
        Critter("pink_bunny", "Mouhstique", 0xFFF2B5B8, "Turns up on its own during a **Study** or a **Walk**."),
        Critter("black_bunny", "Mouhstache", 0xFF4A3A3A, "Turns up on its own during a **Study** or a **Walk**."),
        Critter("avocado", "Stitchy", 0xFF8DAA3C, "Turns up on its own during a **Study** or a **Walk**."),
        Critter("lime_blob", "Chien-vert", 0xFFBFE04A, "Turns up on its own during a **Study** or a **Walk**."),
        Critter("sun_chick", "Sun chick", 0xFFFFD45C, "Arrives on a **7,000-step** healthy day."),
    )
    fun byId(id: String?) = all.firstOrNull { it.id == id }
    val study get() = all.take(4)
    val levelGifts get() = all.filter { it.where.contains("Witchcraft") }
    val healthy get() = all.last()
    /** Critters with painted sprites (PR 70): the starter rush hands these out first, so the first five look finished. */
    val painted = listOf("foam_pup", "kite_ray", "cloud_lamb", "bell_beetle", "mint_hopper", "cookie_hog", "star_mouse", "button_owl", "puddle_frog", "sun_chick", "shiba_pup", "pink_bunny", "black_bunny", "avocado", "lime_blob")
    /** The next critter to arrive: the snack's own critter if still missing, else a painted one, else any missing one. */
    fun next(save: Save, snack: String? = null): Critter? {
        val missing = all.filter { !save.hasCritter(it.id) }
        return missing.firstOrNull { snack != null && it.lure == snack }
            ?: missing.filter { it.id in painted }.randomOrNull() ?: missing.randomOrNull()
    }
}

/**
 * The starter rush (Raphael, 2026-12-18): in the first ~15 minutes a player collects about 5 critters, gets snacks
 * and Pen toys, feeds critters and decorates the Pen. Front-loaded on purpose so they want to come back; after
 * [RUSH] critters the slower rules (chances on long Walks and Studies, level gifts, snack lures) take over.
 */
object Rush {
    /** Critters guaranteed by check-ins until the Pen holds this many. */
    const val RUSH = 5
    /** A Study this long (or a walk of [STEPS]) brings a critter during the rush. */
    const val STUDY_MS = 60_000L
    const val STEPS = 300L
    /** Snacks a rush check-in brings. */
    const val SNACKS = 2
    /** Seconds between leaving a snack in the trough and the critter hopping in (anticipation, short). */
    const val LURE_WAIT_MS = 3_500L
    /** Hearts that make a critter bring a gift: the first gift comes fast, then a little slower. */
    fun heartsFor(gifts: Int) = if (gifts == 0) 2 else 3
}

/**
 * Pen toys (Raphael, 2026-12-18): things for the critters, each with its own spot in the Pen. Critters use them
 * (nap on the hay bed, drink at the bowl, push the ball, hide in the log, hop on the stool, sniff the flowers).
 * Art hook: assets/pen/<id>.webp, bottom-centred on its spot; drawn in code until then. [x],[y] = spot (feet) as
 * fractions of the screen; [w] = width as a fraction of the screen's height.
 */
data class PenToy(val id: String, val name: String, val x: Float, val y: Float, val w: Float)

object PenToys {
    val all = listOf(
        PenToy("hay_bed", "Hay bed", 0.86f, 0.70f, 0.30f),
        PenToy("water_bowl", "Water bowl", 0.25f, 0.66f, 0.24f),
        PenToy("ball", "Ball", 0.50f, 0.82f, 0.12f),
        PenToy("log_tunnel", "Log tunnel", 0.68f, 0.62f, 0.30f),
        PenToy("flower_patch", "Flower patch", 0.40f, 0.60f, 0.26f),
        PenToy("mushroom_stool", "Mushroom stool", 0.13f, 0.86f, 0.22f),
    )
    fun byId(id: String?) = all.firstOrNull { it.id == id }
    /** The starter pack's toys. */
    val starter = listOf("hay_bed", "water_bowl")
}
