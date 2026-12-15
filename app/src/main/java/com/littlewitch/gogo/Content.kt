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

object Recipes {
    val all = listOf(
        // Gogo's study desk: tap it to choose a timed Study (Raphael, 2026-12-15). Placeholder icon until his art.
        Recipe("study_desk", "Study desk", RecipeKind.FURNITURE, R.drawable.ui_ic_book_open, mapOf("twig" to 2), 1),
        Recipe("firefly_lantern", "Firefly lantern", RecipeKind.FURNITURE, R.drawable.item_firefly_jar, mapOf("twig" to 2, "wick" to 1), 1),
        Recipe("moss_pot", "Potted moss", RecipeKind.FURNITURE, R.drawable.item_moss, mapOf("moss" to 3, "pebble" to 1), 2),
        Recipe("shell_chime", "Shell chime", RecipeKind.FURNITURE, R.drawable.item_snail_shell, mapOf("shell" to 3, "twig" to 1), 3),
        Recipe("lens_stand", "Reading lens", RecipeKind.FURNITURE, R.drawable.item_reading_lens, mapOf("sea_glass" to 2, "twig" to 2), 4),
        Recipe("ribbon_garland", "Ribbon garland", RecipeKind.FURNITURE, R.drawable.item_ribbon, mapOf("cloud_wool" to 2, "feather" to 2), 5),
        Recipe("crystal_bell", "Crystal bell", RecipeKind.FURNITURE, R.drawable.item_temple_bell, mapOf("shard" to 2, "pebble" to 2), 6),
        Recipe("moonmint_tea", "Moonmint tea", RecipeKind.SNACK, R.drawable.item_moonmint, mapOf("moonmint" to 2), 1,
            effect = "Your next Walk or Study gives 20% more."),
        Recipe("acorn_cookie", "Acorn cookie", RecipeKind.SNACK, R.drawable.item_acorn, mapOf("acorn" to 2, "leaf" to 1), 2,
            effect = "Your next Walk or Study gives 20% more."),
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
    )
    fun byId(id: String) = all.firstOrNull { it.id == id }
}

/**
 * A Scene of a Location. Its red crystals can be sensed once the ley line points reach [senseAt]; placing them on
 * its magic circle opens Scene [opens].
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

    /** In story order: the ley line always grows toward the next one. */
    val locations = listOf(HOME, MOUHTSUE, FUKUYAMOUH, HIMOUHJI)
    fun loc(id: Int) = locations.firstOrNull { it.id == id }
    fun locOf(place: Place) = locations.firstOrNull { l -> l.scenes.any { it.place.id == place.id } }
    fun scene(id: String) = locations.flatMap { it.scenes }.firstOrNull { it.place.id == id }

    /** Locations reached with [points]. */
    fun reached(points: Long) = locations.filter { points >= it.reachAt }
    /** The next Location the ley line grows toward, or null at the end of the demo. */
    fun next(points: Long) = locations.firstOrNull { points < it.reachAt }

    /** How far along the current ley line, 0..1. */
    fun leyFrac(points: Long): Float {
        val nx = next(points) ?: return 1f
        val prev = locations.lastOrNull { it.reachAt <= points }?.reachAt ?: 0L
        return ((points - prev).toFloat() / (nx.reachAt - prev)).coerceIn(0f, 1f)
    }

    /** Witchcraft level from XP: level n needs 100 x n x (n-1) (L2 200, L3 600, L5 2,000, L10 9,000). */
    fun level(xp: Long): Int {
        var n = 1
        while (xpFor(n + 1) <= xp) n++
        return n
    }
    fun xpFor(level: Int): Long = 100L * level * (level - 1)

    /** Decoration spots open with the Witchcraft level. */
    val slotLevel = mapOf("mantel" to 1, "window" to 2, "floor_left" to 3, "desk" to 4, "floor_right" to 5)

    /** Daily step milestones (concept v3): 1,000 "you went out!", 7,000 the "healthy day". */
    val MILESTONES = listOf(1_000L, 3_000L, 5_000L, 7_000L, 10_000L)
    /** Extra finds and XP for each milestone. */
    fun milestoneFinds(m: Long) = when (m) { 1_000L -> 3; 7_000L -> 5; 10_000L -> 1; else -> 2 }
    fun milestoneXp(m: Long) = when (m) { 1_000L -> 100L; 7_000L -> 300L; else -> 50L }
}
