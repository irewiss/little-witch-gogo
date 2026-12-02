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
)

object Places {
    val ATELIER = Place(
        name = "The Atelier",
        asset = "places/library.webp",
        width = 1672,
        height = 941,
        gogoFeet = Pt(985f, 712f),
        gogoScale = 0.78f,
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
    )
}
