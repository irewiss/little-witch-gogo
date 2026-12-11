package com.littlewitch.gogo

import android.content.Context

/**
 * One Location: a compass circle on the world map, with its Scenes (backgrounds).
 * Map doc 2026-12-05: 3 open Scenes plus 1 Hidden Scene that needs a Research level.
 */
data class Location(
    /** The circle's number on the numbered map (1..24). */
    val id: Int,
    val name: String,
    val scenes: List<Place> = emptyList(),
    val hidden: Place? = null,
    val hiddenResearch: Int = 0,
    /** Best item rarity in the open Scenes, and in the Hidden Scene. */
    val cap: Rarity = Rarity.UNCOMMON,
    val hiddenCap: Rarity = Rarity.RARE,
) {
    val pos: Pt get() = Atlas.pos(id)
}

/** The world map: which Locations are open, the ley lines, and where Gogo goes. */
object Atlas {
    const val HOME_ID = 9
    /** The demo stops at 4 Locations (3 decided 2026-12-05, plus the Unnamed Temple): then the ley lines hit a red crystal wall. */
    const val DEMO_CAP = 4
    const val MAP_W = 1672f
    const val MAP_H = 941f
    /** Circle centres 1..24 on Raphael's painted map (2026-12-08), in its own 1672 x 941 pixels. Same circles and numbers as before. */
    private val POS = listOf(
        403 to 202, 245 to 316, 382 to 439, 316 to 567, 201 to 649, 427 to 649, 235 to 790, 601 to 332,
        698 to 367, 504 to 475, 700 to 520, 1024 to 214, 903 to 298, 847 to 369, 1326 to 131, 1306 to 272,
        1465 to 256, 1199 to 327, 1184 to 445, 1037 to 466, 834 to 555, 945 to 622, 1419 to 597, 1303 to 706,
    )
    fun pos(id: Int): Pt = POS[id - 1].let { (x, y) -> Pt(x.toFloat(), y.toFloat()) }

    /**
     * Location names (Raphael, 2026-12-08): Japanese towns with a "mouh" in them, placed on the map like a loose Japan
     * (Kyushu in the south-west, Mouhjiyama on the snowy mountain, the far north in the north-east).
     * Spare names for later circles: Mouhshiro, Mouhtsu, Mouhkita, Kitakamouh.
     */
    private val NAMES = listOf(
        "Moutakyushu", "Mouhkuoka", "Yamouhguchi", "Kumouhmoto", "Amoukusa", "Mouhyazaki", "Mougoshima", "Mouhtsue",
        "Kamouhnarimon", "Matsuyamouh", "Fukuyamouh", "Mouhjiyama", "Mouhsaka", "Himouhji", "Mouhkkasho", "Aomouhri",
        "Mouhporo", "Mouhgata", "Fukushimouh", "Hamouhmouhtsu", "Okayamouh", "Wakayamouh", "Mouhrioka", "Mounhdai",
    )
    fun name(id: Int): String = NAMES[id - 1]

    /** Land roads between circles; the second flag marks a Sky Bridge. */
    val ROADS = listOf(
        9 to 8, 9 to 11, 9 to 14, 8 to 10, 10 to 11, 14 to 13, 13 to 12, 14 to 20, 11 to 21, 21 to 22, 20 to 22,
        20 to 19, 19 to 18, 10 to 3, 3 to 4, 4 to 5, 4 to 6, 5 to 7, 3 to 2, 2 to 1, 18 to 16, 16 to 15, 16 to 17,
        22 to 24, 24 to 23,
    )

    val HOME = Location(HOME_ID, name(HOME_ID), listOf(Places.ATELIER, Places.CAVE, Places.OBSERVATORY, Places.TEA_GARDEN))
    val FOREST = Location(8, name(8), listOf(Places.GROVE, Places.RED_RUINS, Places.TEMPLE),
        hidden = Places.GRAND_LIBRARY, hiddenResearch = 5)
    val SOUTH = Location(11, name(11), listOf(Places.CARAVAN, Places.SEASIDE, Places.SKY),
        hidden = Places.GALAXY_DOME, hiddenResearch = 5)
    /** Only one Scene so far (Raphael, 2026-12-05); its other 3 come later. */
    val MOUNTAIN = Location(14, name(14), listOf(Places.UNNAMED_TEMPLE))
    /** Locations that have Scenes today. The others stay in the fog. */
    val playable = listOf(HOME, FOREST, SOUTH, MOUNTAIN)
    fun byId(id: Int): Location? = playable.firstOrNull { it.id == id }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_atlas", Context.MODE_PRIVATE)

    fun opened(ctx: Context): List<Location> =
        (prefs(ctx).getString("open", "$HOME_ID") ?: "$HOME_ID").split(',').mapNotNull { it.toIntOrNull()?.let(::byId) }

    fun isOpen(ctx: Context, loc: Location) = opened(ctx).any { it.id == loc.id }

    /** Closed Locations a ley line can grow toward (none once the demo cap is reached). */
    fun frontier(ctx: Context): List<Location> = visibleFrontier(opened(ctx))

    /**
     * The Location the ley line grows toward: the player's pick if it's in the fog, or the only one there is. With two
     * or more to choose from and none picked, null (Raphael, 2026-12-11): nothing is chosen for the player. The steps
     * still count, so they are saved for the line and paid in the moment a Location is picked.
     */
    fun nextLocation(ctx: Context): Location? {
        val f = frontier(ctx)
        return f.firstOrNull { it.id == target(ctx) } ?: f.singleOrNull()
    }

    /** The next ley line waits for the player to pick where it goes. */
    fun lineChoiceDue(ctx: Context): Boolean = frontier(ctx).size > 1 && nextLocation(ctx) == null

    /** Steps put toward the next ley line so far (saved while no Location is picked), capped at the line's length. */
    fun stepsSaved(ctx: Context, points: Long): Long {
        val n = opened(ctx).size
        if (n >= DEMO_CAP) return 0
        return (points - Levels.locationCost(n)).coerceIn(0, Levels.locationCost(n + 1) - Levels.locationCost(n))
    }

    /** Opens every Location the explorer points pay for. Returns the new ones. */
    @Synchronized
    fun unlock(ctx: Context, points: Long): List<Location> {
        val o = opened(ctx).toMutableList()
        val added = ArrayList<Location>()
        while (o.size < DEMO_CAP && points >= Levels.locationCost(o.size + 1)) {
            val next = nextLocation(ctx) ?: break
            o += next; added += next
            prefs(ctx).edit().putString("open", o.joinToString(",") { it.id.toString() }).apply()
            if (target(ctx) == next.id) setTarget(ctx, 0)
        }
        return added
    }

    /** How far the growing ley line has got, 0..1 (1 when the curse wall stops it). */
    fun leyFrac(ctx: Context, points: Long): Float {
        val n = opened(ctx).size
        if (n >= DEMO_CAP) return 1f
        val from = Levels.locationCost(n); val to = Levels.locationCost(n + 1)
        return ((points - from).toFloat() / (to - from)).coerceIn(0f, 1f)
    }

    fun pointsToNext(ctx: Context, points: Long): Long? {
        val n = opened(ctx).size
        return if (n >= DEMO_CAP) null else (Levels.locationCost(n + 1) - points).coerceAtLeast(0)
    }

    /** Points the whole current ley line needs, from the last Location opened to the next one. */
    fun leySpan(ctx: Context): Long? {
        val n = opened(ctx).size
        return if (n >= DEMO_CAP) null else Levels.locationCost(n + 1) - Levels.locationCost(n)
    }

    /** The fog Locations that show a "?" on the map: only the first Trail's goal (Mouhtsue) until she has been there. */
    fun visibleFrontier(opened: List<Location>): List<Location> {
        if (opened.size >= DEMO_CAP) return emptyList()
        val fog = playable.filter { p -> opened.none { it.id == p.id } }
        return if (opened.size <= 1) fog.filter { it.id == FOREST.id } else fog
    }

    fun locationOf(p: Place): Location? = playable.firstOrNull { p in it.scenes || p == it.hidden }

    /** Open Scenes of a Location: the ones found so far, plus the Hidden one once Research is high enough. */
    fun scenes(ctx: Context, loc: Location, researchLv: Int): List<Place> =
        loc.scenes.filter { sceneOpen(ctx, it) } + listOfNotNull(loc.hidden?.takeIf { researchLv >= loc.hiddenResearch })

    // ---- Scene locks (scene-unlock loop, Raphael 2026-12-09)
    // Arriving in a Location opens its first Scene. Explore in the last open Scene searches for the red crystal
    // that has grown over the link to the next one; digging it out opens that Scene, and Gogo keeps the crystal.

    private fun openSet(ctx: Context): Set<String> {
        val p = prefs(ctx)
        if (!p.contains("scenesOpen")) {
            // Saves from before the scene locks keep every Scene they could already reach.
            val all = if (Tutorial.oldSave(ctx)) playable.flatMap { it.scenes }.map { it.id }.toSet() else emptySet()
            p.edit().putStringSet("scenesOpen", all).apply()
            return all
        }
        return p.getStringSet("scenesOpen", emptySet()) ?: emptySet()
    }

    /** The first Scene of a Location is open whenever the Location is; the others once found. */
    fun sceneOpen(ctx: Context, p: Place): Boolean {
        val loc = locationOf(p) ?: return true
        if (p == loc.hidden || p == loc.scenes.firstOrNull()) return true
        return p.id in openSet(ctx)
    }

    fun openScene(ctx: Context, p: Place) {
        val s = openSet(ctx) + p.id
        prefs(ctx).edit().putStringSet("scenesOpen", s).apply()
    }

    /** Runs the save migration now (before the first story beat can fire). */
    fun migrateScenes(ctx: Context) { openSet(ctx) }

    /** A new game: only the first Scene of each Location is open. */
    fun resetScenes(ctx: Context) = prefs(ctx).edit().putStringSet("scenesOpen", emptySet()).remove("searchAt").apply()

    /** The first locked Scene of [loc], or null when all are open. */
    fun nextLocked(ctx: Context, loc: Location): Place? = loc.scenes.firstOrNull { !sceneOpen(ctx, it) }

    /** Where Explore searches in [loc]: the Scene just before its first locked one. Null when every Scene is open. */
    fun searchScene(ctx: Context, loc: Location): Place? {
        val i = loc.scenes.indexOfFirst { !sceneOpen(ctx, it) }
        return if (i <= 0) null else loc.scenes[i - 1]
    }

    /**
     * Explorer points a search needs (idle Explore gives 67 a minute; real steps count one each):
     * 5 minutes in the second Location (Mouhtsue, halved by Raphael 2026-12-11), then 15, 20 in the third and fourth.
     * Home is the tutorial and runs on time instead ([searchMinMs]), so it works even when her idle steps are used up.
     */
    fun searchNeed(ctx: Context, at: Place): Long {
        val loc = locationOf(at) ?: return 0
        if (loc.id == HOME_ID || tutorialSearch(ctx, at)) return 0
        val i = opened(ctx).indexOfFirst { it.id == loc.id }.coerceAtLeast(1)
        return (if (i == 1) 5 else 5 + 5 * i) * GogoLog.IDLE_STEPS_PER_MIN
    }
    /** The tutorial searches in Kamouhnarimon run on time ([Tutorial.searchMs]). */
    fun searchMinMs(at: Place): Long = if (locationOf(at)?.id == HOME_ID) Tutorial.searchMs(at) else 0L
    /** The tutorial's search in Mouhtsue's first Scene runs on time too (half a minute). */
    fun tutorialSearch(ctx: Context, at: Place) = at == Tutorial.MOUHTSUE_FIRST && !Tutorial.done(ctx)
    /** A search that ends without opening anything (the tutorial's, in Mouhtsue: the purification opens the way). */
    fun clearSearch(ctx: Context) = prefs(ctx).edit().remove("searchAt").apply()

    /** How far the search in [at] has got, 0..1. The first call for a Scene starts its search. */
    fun searchProgress(ctx: Context, at: Place, points: Long, now: Long = GameClock.now()): Float {
        val p = prefs(ctx)
        if (p.getString("searchAt", null) != at.id) {
            p.edit().putString("searchAt", at.id).putLong("searchBase", points).putLong("searchStart", now).apply()
        }
        val need = searchNeed(ctx, at)
        val minMs = if (tutorialSearch(ctx, at)) Tutorial.searchMs(at) else searchMinMs(at)
        val byPts = if (need <= 0) 1f else (points - p.getLong("searchBase", points)).toFloat() / need
        val byTime = if (minMs <= 0) 1f else (now - p.getLong("searchStart", now)).toFloat() / minMs
        return minOf(byPts, byTime).coerceIn(0f, 1f)
    }

    /** The search in [at] is over: the next Scene opens. Returns it. */
    fun finishSearch(ctx: Context, at: Place): Place? {
        prefs(ctx).edit().remove("searchAt").apply()
        val loc = locationOf(at) ?: return null
        val next = nextLocked(ctx, loc) ?: return null
        openScene(ctx, next)
        prefs(ctx).edit().remove("searchAt").apply()
        return next
    }

    // ---- Red crystals in each Location (Raphael, 2026-12-11). "Explore the area" digs them up one by one, but each
    // Location holds only so many: enough to restore three of every four of its damaged Scenes. The rest comes from
    // the Trails (new Locations, and the chests that steps earn), so the player has a reason to set out.

    /** Share of a Location's restoring cost that its own red crystals cover. */
    private const val POOL_SHARE = 0.75
    /**
     * How many red crystals [loc] holds in all: 75% of the turquoise its damaged Scenes need to be fully restored.
     * Scenes the tutorial restores for free (the Glowing Cave, the Observatory, the Lantern Grove) and the Tea
     * Garden's first stage don't count. Kamouhnarimon 6, Mouhtsue 27, Fukuyamouh 40, Himouhji 13.
     * The crystals that open its Scenes come out of this too.
     */
    fun poolSize(loc: Location): Int {
        val need = loc.scenes.filter { Mend.mendable(it) && it !in FREE_RESTORE }.sumOf { Mend.fullCost(it) }
        return (need * POOL_SHARE).toInt()
    }
    private val FREE_RESTORE get() = setOf(Places.CAVE, Places.OBSERVATORY, Places.GROVE)
    fun poolFound(ctx: Context, loc: Location): Int = prefs(ctx).getInt("pool_${loc.id}", 0)
    fun poolLeft(ctx: Context, loc: Location): Int = (poolSize(loc) - poolFound(ctx, loc)).coerceAtLeast(0)
    /** One red crystal taken out of [loc]: false (and nothing taken) when none are left there. */
    @Synchronized
    fun takeFromPool(ctx: Context, loc: Location): Boolean {
        if (poolLeft(ctx, loc) <= 0) return false
        prefs(ctx).edit().putInt("pool_${loc.id}", poolFound(ctx, loc) + 1).apply()
        return true
    }

    /** Explorer points one red crystal takes to find in "Explore the area": 10 minutes of Explore, as purifying it takes 10 of Focus. */
    val CRYSTAL_NEED: Long get() = GogoLog.PURIFY_MIN * GogoLog.IDLE_STEPS_PER_MIN

    /** How far the search for the next red crystal in [at] has got, 0..1. Its own record, apart from the Scene searches. */
    fun crystalProgress(ctx: Context, at: Place, points: Long): Float {
        val p = prefs(ctx)
        if (p.getString("crystalAt", null) != at.id) p.edit().putString("crystalAt", at.id).putLong("crystalBase", points).apply()
        return ((points - p.getLong("crystalBase", points)).toFloat() / CRYSTAL_NEED).coerceIn(0f, 1f)
    }
    fun clearCrystalSearch(ctx: Context) = prefs(ctx).edit().remove("crystalAt").apply()

    /** What Explore does when the switch is turned to it (Raphael, 2026-12-11): search this Location, or set out. */
    enum class Roam { AREA, TRAIL }
    /** The player's last answer, or null before the first one (then Explore opens locked Scenes first, as it always did). */
    fun roam(ctx: Context): Roam? = prefs(ctx).getString("roam", null)?.let { r -> Roam.entries.firstOrNull { it.name == r } }
    fun setRoam(ctx: Context, r: Roam) = prefs(ctx).edit().putString("roam", r.name).apply()
    /** "Explore the area" has something to do in [loc]: a locked Scene to open, or red crystals left. */
    fun areaWork(ctx: Context, loc: Location): Boolean = nextLocked(ctx, loc) != null || poolLeft(ctx, loc) > 0

    // ---- player choices
    /** A Location tapped on the Map: walks head there (or the ley line grows there). 0 = none, she wanders. */
    fun target(ctx: Context): Int = prefs(ctx).getInt("target", 0)
    fun setTarget(ctx: Context, id: Int) = prefs(ctx).edit().putInt("target", id).apply()

    /** Stay (true): after walks she goes back to the Scene picked on the Map. Roam: she moves around. */
    fun stay(ctx: Context): Boolean = prefs(ctx).getBoolean("stay", false)
    fun setStay(ctx: Context, on: Boolean) = prefs(ctx).edit().putBoolean("stay", on).apply()
    fun stayScene(ctx: Context): Place? = Places.byId(prefs(ctx).getString("stayScene", null))
    fun setStayScene(ctx: Context, p: Place) = prefs(ctx).edit().putString("stayScene", p.id).apply()

    /** The Scene she was last in, so she's still there next time the app opens. */
    fun lastScene(ctx: Context): Place? = Places.byId(prefs(ctx).getString("scene", null))
    fun setScene(ctx: Context, p: Place) {
        if (p == Places.TRAIL) return
        val loc = locationOf(p) ?: return
        // A fully mended Scene gives finds one rarity better (Mending Circle, 2026-12-09).
        val base = (if (p == loc.hidden) loc.hiddenCap else loc.cap).ordinal
        val cap = if (Mend.mendable(p) && Mend.full(ctx, p)) (base + 1).coerceAtMost(Rarity.entries.size - 1) else base
        prefs(ctx).edit().putString("scene", p.id).putInt("lootLoc", loc.id).putInt("lootCap", cap).apply()
    }

    /** On a Trail, finds use the caps of the Location she walks toward. */
    fun setTrailCap(ctx: Context, toward: Location) =
        prefs(ctx).edit().putInt("lootCap", toward.cap.ordinal).putInt("lootLoc", toward.id).apply()

    /** The Location whose finds she gets now (where she is, or where her Trail leads): signature items (Chapter 1). */
    fun lootLocation(ctx: Context): Int = prefs(ctx).getInt("lootLoc", HOME_ID)

    fun lootCap(ctx: Context): Rarity = Rarity.entries[prefs(ctx).getInt("lootCap", Rarity.UNCOMMON.ordinal)]

    /** Test tool: open the next Location without the steps. */
    fun forceOpenNext(ctx: Context) {
        val next = nextLocation(ctx) ?: return
        val o = opened(ctx) + next
        prefs(ctx).edit().putString("open", o.joinToString(",") { it.id.toString() }).apply()
    }

    fun clear(ctx: Context) = prefs(ctx).edit().clear().apply()
}
