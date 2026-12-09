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
)

object Places {
    val ATELIER = Place(
        name = "The Atelier",
        asset = "places/library.webp",
        width = 1672,
        height = 941,
        gogoFeet = Pt(985f, 742f),
        gogoScale = 0.9f,
        circle = Pt(985f, 688f),
        circleRx = 385f,
        circleRy = 85f,
        glows = listOf(
            Glow(Pt(120f, 262f), 95f),
            Glow(Pt(750f, 140f), 60f),
            Glow(Pt(1243f, 125f), 60f),
            Glow(Pt(1617f, 268f), 95f),
            Glow(Pt(800f, 505f), 55f),
            Glow(Pt(1235f, 428f), 55f),
            Glow(Pt(330f, 560f), 150f),
            Glow(Pt(205f, 778f), 90f),
            Glow(Pt(1622f, 700f), 110f),
            Glow(Pt(600f, 800f), 55f),
            Glow(Pt(985f, 110f), 120f, warm = false),
            Glow(Pt(1590f, 455f), 60f, warm = false),
        ),
        window = floatArrayOf(872f, 212f, 1138f, 492f),
        ambience = R.raw.amb_atelier,
        id = "atelier",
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

    val CAVE = Place(
        name = "The Glowing Cave",
        asset = "places/cave.webp",
        width = 1672, height = 941,
        gogoFeet = Pt(853f, 690f),
        gogoScale = 0.82f,
        circle = Pt(853f, 627f), circleRx = 380f, circleRy = 80f,
        glows = listOf(
            Glow(Pt(247f, 240f), 70f), Glow(Pt(1607f, 420f), 70f), Glow(Pt(227f, 673f), 45f),
            Glow(Pt(1200f, 240f), 110f, warm = false), Glow(Pt(1300f, 400f), 90f, warm = false),
            Glow(Pt(1100f, 400f), 80f, warm = false), Glow(Pt(1493f, 733f), 70f, warm = false),
        ),
        walkRange = 300f,
        paintedAtNight = true,
        ambience = R.raw.amb_cave,
        id = "cave",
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
        name = "The Lantern Grove", asset = "places/tree_grove.webp", width = 1670, height = 942,
        gogoFeet = Pt(863f, 735f), gogoScale = 0.88f,
        circle = Pt(863f, 683f), circleRx = 362f, circleRy = 85f,
        glows = listOf(Glow(Pt(560f, 480f), 50f), Glow(Pt(1330f, 470f), 50f), Glow(Pt(300f, 440f), 60f), Glow(Pt(1480f, 430f), 55f)),
        walkRange = 300f, ambience = R.raw.amb_temple, id = "grove",
    )
    val RED_RUINS = Place(
        name = "The Red Ivy Ruins", asset = "places/ruins_red_ivy.webp", width = 1672, height = 941,
        gogoFeet = Pt(1037f, 755f), gogoScale = 0.88f,
        circle = Pt(1037f, 708f), circleRx = 447f, circleRy = 72f,
        glows = listOf(Glow(Pt(373f, 690f), 45f), Glow(Pt(1565f, 820f), 55f), Glow(Pt(1525f, 620f), 35f)),
        walkRange = 340f, ambience = R.raw.amb_temple, id = "red_ruins",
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
        name = "The Observatory", asset = "places/observatory.webp", width = 1671, height = 941,
        gogoFeet = Pt(853f, 755f), gogoScale = 0.88f,
        circle = Pt(853f, 703f), circleRx = 427f, circleRy = 88f,
        glows = listOf(Glow(Pt(200f, 580f), 60f), Glow(Pt(1500f, 730f), 70f), Glow(Pt(1620f, 590f), 50f)),
        paintedAtNight = true, ambience = R.raw.amb_atelier, id = "observatory",
    )
    val GALAXY_DOME = Place(
        name = "The Galaxy Dome", asset = "places/galaxy_dome.webp", width = 1671, height = 941,
        gogoFeet = Pt(1081f, 740f), gogoScale = 0.88f,
        circle = Pt(1081f, 689f), circleRx = 376f, circleRy = 83f,
        glows = listOf(Glow(Pt(370f, 540f), 50f), Glow(Pt(1580f, 600f), 60f)),
        paintedAtNight = true, ambience = R.raw.amb_atelier, id = "galaxy",
    )
    val GRAND_LIBRARY = Place(
        name = "The Grand Library", asset = "places/grand_library_pool.webp", width = 1671, height = 941,
        gogoFeet = Pt(1130f, 792f), gogoScale = 0.92f,
        circle = Pt(1130f, 738f), circleRx = 438f, circleRy = 97f,
        glows = listOf(Glow(Pt(170f, 760f), 80f), Glow(Pt(560f, 590f), 40f), Glow(Pt(1650f, 520f), 50f)),
        paintedAtNight = true, ambience = R.raw.amb_cave, id = "grand_library",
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
     * Chapter 1 (2026-12-09): the old tea garden behind the Observatory. Three paintings (ash, halfway, restored)
     * are blended by the chapter's progress ([Chapter.gardenProgress], see [loadGardenBitmap]).
     */
    val TEA_GARDEN = Place(
        name = "The Tea Garden", asset = "places/tea_garden_ash.webp", width = 1672, height = 941,
        gogoFeet = Pt(860f, 775f), gogoScale = 0.9f,
        circle = Pt(860f, 728f), circleRx = 380f, circleRy = 80f,
        glows = listOf(Glow(Pt(460f, 367f), 45f, warm = false), Glow(Pt(920f, 420f), 40f, warm = false), Glow(Pt(1500f, 320f), 55f, warm = false)),
        walkRange = 320f, ambience = R.raw.amb_sky, id = "tea_garden",
    )

    /** Where Gogo goes while you walk. */
    val OUTDOOR = listOf(TEMPLE, SKY, GROVE, RED_RUINS, SEASIDE, UNNAMED_TEMPLE, TEA_GARDEN)
    /** Where she does her research while the phone stays still. */
    val INDOOR = listOf(ATELIER, CAVE, CARAVAN, OBSERVATORY, GALAXY_DOME, GRAND_LIBRARY)
    /** Places with water: she still goes, but she isn't happy about it. */
    val WATERY = setOf(CAVE, SEASIDE, GRAND_LIBRARY)

    /** Outdoor tag: only picks what she does there (the research desk stays indoors). It never locks a Scene. */
    fun isOutdoor(p: Place) = p in OUTDOOR || p == TRAIL

    val ALL = OUTDOOR + INDOOR
    fun byId(id: String?): Place? = ALL.firstOrNull { it.id == id }
}

/** The name inside a sentence: "the Glowing Cave", not "The Glowing Cave". */
val Place.inText: String get() = name.replaceFirst("The ", "the ")
