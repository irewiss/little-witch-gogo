package com.littlewitch.gogo

/**
 * The first session, about 3 minutes (concept v3): Gogo waves and explains the crystal eye; a 1-minute Study; the
 * first hidden-crystal search in the Atelier, which opens the Glowing Cave; one piece of furniture to place; then
 * "Go for a walk, or come study with me!" and the ley line reaches Mouhtsue. Everything else is taught the first
 * time it comes up.
 */
object Tutorial {
    const val INTRO = 0
    const val STUDY = 1
    const val SENSE = 2
    const val SEARCH = 3
    const val CIRCLE = 4
    const val LANTERN = 5
    const val END = 6
    const val DONE = 7

    /** The tutorial's Study session lasts 30 seconds (Raphael, 2026-12-14: enough to get the idea). */
    const val STUDY_S = 30
    /** Mouhtsue is reached at the end of the tutorial. */
    val ARRIVAL: Loc get() = World.MOUHTSUE

    fun text(step: Int): List<String>? = when (step) {
        STUDY -> listOf(
            "Gogo **studies** while you put your phone down!",
            "Studying fills her **Ley energy** bar.",
            "→ Tap **Study** and start a 30-second session.",
        )
        SENSE -> listOf(
            "Gogo senses **red crystals** hidden in the Atelier!",
            "Swipe to look around the room.",
            "→ Tap **Search**, then tap the 3 crystals.",
        )
        CIRCLE -> listOf(
            "You found all 3 **red crystals**!",
            "→ Tap the **magic circle** to place them.",
        )
        LANTERN -> listOf(
            "Gogo made a **Firefly lantern**!",
            "Decorations go on fixed spots in her home.",
            "→ Tap the glowing **+** to place it.",
        )
        else -> null
    }
}
