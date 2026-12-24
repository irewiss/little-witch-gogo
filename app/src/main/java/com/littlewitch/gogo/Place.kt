package com.littlewitch.gogo

/** A point in background-image pixels. */
data class Pt(val x: Float, val y: Float)

/** A light source that keeps glowing when the scene gets darker. */
data class Glow(val at: Pt, val radius: Float, val warm: Boolean = true)

data class Place(
    val name: String,
    val asset: String,
    val width: Int,
    val height: Int,
    /** Where Gogo's feet go. */
    val gogoFeet: Pt,
    /** Gogo's height on screen, as image pixels per frame pixel. */
    val gogoScale: Float,
    /** Centre and radii of the magic circle on the floor. */
    val circle: Pt,
    val circleRx: Float,
    val circleRy: Float,
    val glows: List<Glow>,
    /** Window area that gets daylight during the day (left, top, right, bottom). */
    val window: FloatArray? = null,
    /** How far Gogo may walk left and right of [gogoFeet], in image pixels. */
    val walkRange: Float = 260f,
    /** The painting is already a night scene: daytime grades stay gentle. */
    val paintedAtNight: Boolean = false,
    val ambience: Int = 0,
    val id: String = name,
    /** The painting in side-by-side strips (each under 4096 px wide, the GPU's texture limit). Default: one image. */
    val tiles: List<String> = listOf(asset),
    /** Where the red crystals hide when Gogo senses them here (painting pixels). */
    val crystalSpots: List<Pt> = emptyList(),
    /** A companion's favourite spot here (Pouic by the fire in the Atelier), or null: she sits near Gogo. */
    val homeSpot: Pt? = null,
    /** Fixed decoration spots (Home Ground only). */
    val slots: List<Slot> = emptyList(),
    /** The same painting before its circle wakes (dust, mess), same framing; empty = placeholder dust. */
    val dustyTiles: List<String> = emptyList(),
    /** Rune spots painted on the circle, in path order of [Runes.path]; empty = spread on the ring. */
    val runes: List<Pt> = emptyList(),
    /** The order to join [runes] in, when this circle has its own shape; null = the default for their number. */
    val runePath: List<Int>? = null,
    /** Rune points in the clean painting when its circle sits a little differently from the dusty one ([runes] = dusty); null = same. */
    val runesClean: List<Pt>? = null,
)

/** A fixed spot for one piece of decoration: [at] is where its bottom centre stands, [h] its height in painting pixels. */
data class Slot(val id: String, val name: String, val at: Pt, val h: Float, val kind: SlotKind = SlotKind.FLOOR)

/** FLOOR spots take big and small pieces, SHELF (ledges, mantel) only small ones, WALL spots hold hanging pieces ([Slot.at] is the bottom centre of what hangs there). */
enum class SlotKind { FLOOR, SHELF, WALL }

object Places {
    /**
     * Raphael's wide Atelier (2026-12-14): 4344 x 1448 (the clean painting upscaled x2), in two strips.
     * Swipe to pan. A wider final version is coming: only the numbers below change.
     */
    val ATELIER = Place(
        name = "The Atelier",
        asset = "places/atelier_wide_0.webp",
        tiles = listOf("places/atelier_wide_0.webp", "places/atelier_wide_1.webp"),
        // Raphael's dusty Atelier (2026-12-14), upscaled the same way as the clean one, aligned to it within 1 px.
        // It replaces the dust drawn by code (Runes.drawDust skips places that have dusty paintings).
        dustyTiles = listOf("places/atelier_wide_dusty_0.webp", "places/atelier_wide_dusty_1.webp"),
        width = 4344,
        height = 1448,
        gogoFeet = Pt(2330f, 1240f),
        gogoScale = 1.15f,
        circle = Pt(2330f, 1185f),
        circleRx = 690f,
        circleRy = 140f,
        glows = listOf(
            Glow(Pt(1135f, 140f), 90f),
            Glow(Pt(4260f, 280f), 90f),
            Glow(Pt(3210f, 450f), 70f),
            Glow(Pt(2320f, 60f), 170f, warm = false),
            Glow(Pt(3300f, 820f), 170f, warm = false),
            Glow(Pt(3060f, 780f), 60f, warm = false),
            Glow(Pt(4080f, 410f), 80f, warm = false),
        ),
        // No daylight overlay: the old one drew a pale disc over the arched window (Raphael, 2026-12-15).
        window = null,
        walkRange = 900f,
        ambience = R.raw.amb_atelier,
        id = "atelier",
        crystalSpots = listOf(Pt(1560f, 610f), Pt(2880f, 1000f), Pt(4170f, 1010f)),
        // By the cauldron fire: Raphael's study desk now covers the fireplace (2026-12-15).
        homeSpot = Pt(3250f, 1240f),
        slots = listOf(
            Slot("mantel", "Mantelpiece", Pt(870f, 560f), 170f, SlotKind.SHELF),
            Slot("window", "Window ledge", Pt(2200f, 830f), 150f, SlotKind.SHELF),
            Slot("floor_left", "Floor by the shelves", Pt(1500f, 1190f), 260f),
            // Raphael's study desk, painted onto the floor left of the circle (shown at 80%: 865 x 430 px, left foot at x 758, base at y 1297); only the study desk can go here.
            Slot("desk", "Study desk", Pt(930f, 1297f), 430f),
            Slot("floor_right", "Floor by the rug", Pt(3020f, 1260f), 240f),
            Slot("floor_far_left", "Floor by the door", Pt(380f, 1320f), 300f),
            Slot("floor_far_right", "Floor by the scrolls", Pt(4050f, 1390f), 300f),
            // Hanging spots: [at] is the bottom of the piece, so a 230 px bundle hung from y 300 has at.y 530.
            Slot("wall_a", "Wall by the shelves", Pt(1280f, 560f), 230f, SlotKind.WALL),
            Slot("wall_b", "Wall by the window", Pt(2900f, 600f), 230f, SlotKind.WALL),
            Slot("wall_c", "Wall by the lamp", Pt(600f, 640f), 230f, SlotKind.WALL),
        ),
    )

    val TEMPLE = Place(
        name = "The Overgrown Temple",
        asset = "places/temple.webp",
        width = 1670, height = 941,
        gogoFeet = Pt(840f, 735f),
        gogoScale = 0.88f,
        circle = Pt(840f, 673f), circleRx = 420f, circleRy = 113f,
        glows = listOf(
            Glow(Pt(390f, 153f), 60f), Glow(Pt(340f, 367f), 60f), Glow(Pt(1513f, 433f), 60f),
            Glow(Pt(1360f, 400f), 45f), Glow(Pt(187f, 613f), 50f), Glow(Pt(1527f, 647f), 55f),
            Glow(Pt(1440f, 493f), 45f),
        ),
        walkRange = 330f,
        ambience = R.raw.amb_temple,
        id = "temple",
    )

    // Raphael's wide repaint (2026-12-15), AI-upscaled 2x to 4344x1448 in two strips like the Atelier, clean + dusty with the same framing. Circle measured on the
    // painting; Gogo sized from the circle like the Atelier (scale ≈ rx x 0.00167); runes on the painted glyphs.
    val CAVE = Place(
        name = "The Glowing Cave",
        asset = "places/cave_wide_0.webp",
        width = 4344, height = 1448,
        gogoFeet = Pt(2172f, 1168f),
        gogoScale = 1.32f,
        circle = Pt(2172f, 1090f), circleRx = 792f, circleRy = 200f,
        glows = emptyList(),
        walkRange = 1040f,
        paintedAtNight = true,
        ambience = R.raw.amb_cave,
        id = "cave",
        tiles = listOf("places/cave_wide_0.webp", "places/cave_wide_1.webp"),
        dustyTiles = listOf("places/cave_wide_dusty_0.webp", "places/cave_wide_dusty_1.webp"),
        runes = listOf(Pt(2176f, 900f), Pt(2820f, 1036f), Pt(2176f, 1230f), Pt(1530f, 1036f)),
    )

    val SKY = Place(
        name = "The Sky Garden",
        asset = "places/sky.webp",
        width = 1670, height = 942,
        gogoFeet = Pt(860f, 700f),
        gogoScale = 0.88f,
        circle = Pt(860f, 627f), circleRx = 427f, circleRy = 127f,
        glows = listOf(
            Glow(Pt(213f, 260f), 60f), Glow(Pt(1513f, 180f), 60f), Glow(Pt(1240f, 487f), 50f),
            Glow(Pt(493f, 513f), 45f), Glow(Pt(373f, 720f), 50f, warm = false),
        ),
        walkRange = 340f,
        ambience = R.raw.amb_sky,
        id = "sky",
    )

    // ---- Added in the "more places" patch. Feet sit just in front of each painting's magic circle.
    val GROVE = Place(
        name = "The Lantern Grove", asset = "places/grove_wide_0.webp", width = 4344, height = 1448,
        // Raphael's wide repaint (2026-12-15), clean + wilted, AI-upscaled 2x.
        gogoFeet = Pt(2170f, 1108f), gogoScale = 1.35f,
        circle = Pt(2170f, 1030f), circleRx = 990f, circleRy = 200f,
        glows = emptyList(),
        walkRange = 1200f, ambience = R.raw.amb_temple, id = "grove",
        tiles = listOf("places/grove_wide_0.webp", "places/grove_wide_1.webp"),
        dustyTiles = listOf("places/grove_wide_wilted_0.webp", "places/grove_wide_wilted_1.webp"),
        // The six glowing spots around the ring; its own shape: a woven line that crosses the circle.
        runes = listOf(Pt(1630f, 908f), Pt(2710f, 908f), Pt(2976f, 1016f), Pt(2750f, 1164f), Pt(1600f, 1164f), Pt(1356f, 1016f)),
        runePath = listOf(0, 3, 1, 4, 2, 5, 0),
    )
    val RED_RUINS = Place(
        name = "The Red Ivy Ruins", asset = "places/red_ruins_wide_0.webp", width = 4344, height = 1448,
        // Raphael's wide repaint (2026-12-15), clean + ash, AI-upscaled 2x. Circle measured on the painting (outer ring).
        gogoFeet = Pt(2162f, 1136f), gogoScale = 1.35f,
        circle = Pt(2162f, 1060f), circleRx = 998f, circleRy = 182f,
        glows = emptyList(),
        walkRange = 1200f, ambience = R.raw.amb_temple, id = "red_ruins",
        tiles = listOf("places/red_ruins_wide_0.webp", "places/red_ruins_wide_1.webp"),
        dustyTiles = listOf("places/red_ruins_wide_ash_0.webp", "places/red_ruins_wide_ash_1.webp"),
        // The eight painted glyph medallions, clockwise from the top; its own shape: the {8/3} star (every third medallion).
        // Ash painting: the eight glyph medallions, clockwise from the top; its own shape: the {8/3} star (every third medallion).
        runes = listOf(Pt(2190f, 888f), Pt(2764f, 926f), Pt(3096f, 1046f), Pt(2760f, 1176f),
            Pt(2188f, 1232f), Pt(1412f, 1126f), Pt(1454f, 946f), Pt(1620f, 920f)),
        // The restored painting has a slightly flatter ring: same glyphs, y fitted to it.
        runesClean = listOf(Pt(2190f, 880f), Pt(2764f, 914f), Pt(3096f, 1022f), Pt(2760f, 1140f),
            Pt(2188f, 1190f), Pt(1412f, 1096f), Pt(1454f, 932f), Pt(1620f, 908f)),
        runePath = listOf(0, 3, 6, 1, 4, 7, 2, 5, 0),
    )
    val SEASIDE = Place(
        name = "The Seaside Pavilion", asset = "places/seaside_pavilion.webp", width = 1670, height = 942,
        gogoFeet = Pt(928f, 727f), gogoScale = 0.88f,
        circle = Pt(928f, 675f), circleRx = 380f, circleRy = 88f,
        glows = listOf(Glow(Pt(430f, 680f), 45f), Glow(Pt(1630f, 460f), 70f), Glow(Pt(1070f, 560f), 40f)),
        walkRange = 300f, ambience = R.raw.amb_sky, id = "seaside",
    )
    val CARAVAN = Place(
        name = "The Caravan", asset = "places/caravan.webp", width = 1670, height = 941,
        gogoFeet = Pt(1018f, 778f), gogoScale = 0.9f,
        circle = Pt(1018f, 725f), circleRx = 313f, circleRy = 92f,
        glows = listOf(Glow(Pt(180f, 650f), 50f), Glow(Pt(1500f, 720f), 80f), Glow(Pt(760f, 500f), 40f)),
        ambience = R.raw.amb_atelier, id = "caravan",
    )
    val OBSERVATORY = Place(
        name = "The Observatory", asset = "places/observatory_wide_0.webp", width = 4344, height = 1448,
        gogoFeet = Pt(2038f, 1234f), gogoScale = 1.3f,
        circle = Pt(2038f, 1168f), circleRx = 778f, circleRy = 168f,
        glows = emptyList(), walkRange = 1040f,
        paintedAtNight = true, ambience = R.raw.amb_atelier, id = "observatory",
        tiles = listOf("places/observatory_wide_0.webp", "places/observatory_wide_1.webp"),
        dustyTiles = listOf("places/observatory_wide_dusty_0.webp", "places/observatory_wide_dusty_1.webp"),
        // Five of the ten painted glyphs, for the star.
        runes = listOf(Pt(2030f, 1010f), Pt(2676f, 1116f), Pt(2534f, 1234f), Pt(1550f, 1234f), Pt(1400f, 1116f)),
    )
    val GALAXY_DOME = Place(
        name = "The Galaxy Dome", asset = "places/galaxy_dome.webp", width = 1671, height = 941,
        gogoFeet = Pt(1081f, 740f), gogoScale = 0.88f,
        circle = Pt(1081f, 689f), circleRx = 376f, circleRy = 83f,
        glows = listOf(Glow(Pt(370f, 540f), 50f), Glow(Pt(1580f, 600f), 60f)),
        paintedAtNight = true, ambience = R.raw.amb_atelier, id = "galaxy",
    )
    val GRAND_LIBRARY = Place(
        name = "The Grand Library", asset = "places/grand_library_wide_0.webp", width = 4344, height = 1448,
        // Raphael's wide repaint (2026-12-15), clean + dusty, AI-upscaled 2x. Circle measured on the painting.
        gogoFeet = Pt(2170f, 1245f), gogoScale = 1.3f,
        circle = Pt(2170f, 1170f), circleRx = 840f, circleRy = 166f,
        glows = emptyList(), walkRange = 1000f,
        paintedAtNight = true, ambience = R.raw.amb_cave, id = "grand_library",
        tiles = listOf("places/grand_library_wide_0.webp", "places/grand_library_wide_1.webp"),
        dustyTiles = listOf("places/grand_library_wide_dusty_0.webp", "places/grand_library_wide_dusty_1.webp"),
        // The ten painted glyph medallions, clockwise from the top; its own shape: the {10/3} star (every third medallion).
        runes = listOf(Pt(2175f, 1024f), Pt(2538f, 1048f), Pt(2756f, 1085f), Pt(2835f, 1132f), Pt(2678f, 1227f),
            Pt(2175f, 1267f), Pt(1667f, 1227f), Pt(1505f, 1132f), Pt(1578f, 1085f), Pt(1800f, 1048f)),
        runePath = listOf(0, 3, 6, 9, 2, 5, 8, 1, 4, 7, 0),
    )

    /** Not a painting: the side-scrolling walk between Locations, drawn from layers in assets/trail. */
    val TRAIL = Place(
        name = "The Trail", asset = "trail/mouhtsue/far.webp", width = 1672, height = 941,
        gogoFeet = Pt(836f, 760f), gogoScale = 0.9f * TRAIL_ZOOM,
        circle = Pt(836f, 760f), circleRx = 1f, circleRy = 1f,
        glows = emptyList(), walkRange = 0f, ambience = R.raw.amb_temple, id = "trail",
    )

    val UNNAMED_TEMPLE = Place(
        name = "The Unnamed Temple", asset = "places/unnamed_temple.webp", width = 1672, height = 941,
        gogoFeet = Pt(858f, 748f), gogoScale = 0.88f,
        circle = Pt(858f, 690f), circleRx = 390f, circleRy = 88f,
        glows = listOf(
            Glow(Pt(893f, 190f), 80f), Glow(Pt(595f, 440f), 35f), Glow(Pt(640f, 450f), 35f), Glow(Pt(1095f, 440f), 35f),
            Glow(Pt(1150f, 440f), 35f), Glow(Pt(1375f, 445f), 35f), Glow(Pt(560f, 560f), 40f), Glow(Pt(1165f, 545f), 40f),
            Glow(Pt(185f, 385f), 45f), Glow(Pt(1535f, 365f), 50f), Glow(Pt(1310f, 590f), 55f),
            Glow(Pt(258f, 548f), 45f, warm = false), Glow(Pt(1280f, 560f), 30f, warm = false),
        ),
        walkRange = 330f, ambience = R.raw.amb_sky, id = "unnamed_temple",
    )

    /**
     * The old tea garden behind the Observatory, still under ash. 
     */
    val TEA_GARDEN = Place(
        name = "The Tea Garden", asset = "places/tea_garden_wide_0.webp", width = 4344, height = 1448,
        // Raphael's wide repaint (2026-12-15), clean + ash, AI-upscaled 2x. Gogo a little smaller than the circle
        // rule would give: this circle is very large.
        gogoFeet = Pt(2160f, 1235f), gogoScale = 1.35f,
        circle = Pt(2160f, 1160f), circleRx = 1020f, circleRy = 192f,
        glows = emptyList(),
        walkRange = 1200f, ambience = R.raw.amb_sky, id = "tea_garden",
        tiles = listOf("places/tea_garden_wide_0.webp", "places/tea_garden_wide_1.webp"),
        dustyTiles = listOf("places/tea_garden_wide_ash_0.webp", "places/tea_garden_wide_ash_1.webp"),
        // The six glowing sockets, around the ring: a hexagon.
        runes = listOf(Pt(1640f, 1016f), Pt(2696f, 1016f), Pt(2956f, 1116f), Pt(2770f, 1252f), Pt(1554f, 1252f), Pt(1356f, 1116f)),
    )

    /**
     * The twenty towns past the first four (2026-12-24): one place each, with a placeholder painting made by code
     * (tools/placeholders) until Raphael's art. Same framing for all: Gogo on the plaza's circle.
     */
    private fun town(id: Int, name: String) = Place(
        name = name, asset = "places/town_$id.webp", width = 1672, height = 941,
        gogoFeet = Pt(836f, 745f), gogoScale = 0.88f,
        circle = Pt(836f, 690f), circleRx = 400f, circleRy = 100f,
        glows = emptyList(), walkRange = 330f, ambience = R.raw.amb_sky, id = "town_$id",
    )
    val TOWN_PLACES: Map<Int, Place> = listOf(
        1 to "The Camphor Woods", 2 to "The Willow Market", 3 to "The Lantern Bridge", 4 to "The Castle Orchard",
        5 to "The Petal Steps", 6 to "The Sun Gardens", 7 to "The Smoking Bay", 10 to "The Hot Spring Grove",
        12 to "The High Snowfield", 13 to "The Frozen Canal", 15 to "The Windy Ridge", 16 to "The Snowy Orchard",
        17 to "The Ice Lantern Square", 18 to "The Snowy Rice Terraces", 19 to "The Cedar Path", 20 to "The Bamboo Grove",
        21 to "The Peach Woods", 22 to "The Whale Cove", 23 to "The Cliff Harbour", 24 to "The Pine Islands",
    ).associate { (id, name) -> id to town(id, name) }

    val OUTDOOR = listOf(TEMPLE, SKY, GROVE, RED_RUINS, SEASIDE, UNNAMED_TEMPLE, TEA_GARDEN) + TOWN_PLACES.values
    val INDOOR = listOf(ATELIER, CAVE, CARAVAN, OBSERVATORY, GALAXY_DOME, GRAND_LIBRARY)
    /** Places with water: she still goes, but she isn't happy about it. */
    val WATERY = setOf(CAVE, SEASIDE, GRAND_LIBRARY)


    val ALL = OUTDOOR + INDOOR
    fun byId(id: String?): Place? = ALL.firstOrNull { it.id == id }
}

/** The name inside a sentence: "the Glowing Cave", not "The Glowing Cave". */
val Place.inText: String get() = name.replaceFirst("The ", "the ")
