package com.littlewitch.gogo

/**
 * The first session, about 3 minutes (concept v3): Gogo waves and explains the crystal eye; a 1-minute Study; the
 * first hidden-crystal search in the Atelier, which opens the Glowing Cave; one piece of furniture to place; then
 * "Go for a walk, or come study with me!" and the ley line reaches Mouhtsue. Everything else is taught the first
 * time it comes up.
 */
object Tutorial {
    // Raphael, 2026-12-15: the Atelier starts dusty. Study 30 s wakes its magic circle; the player draws through its
    // runes; the dust blows away and the Glowing Cave opens; Study 1 min opens the ley line to Mouhtsue.
    const val INTRO = 0
    const val STUDY = 1
    const val RUNES = 2
    const val STUDY2 = 5
    const val END = 6
    const val DONE = 7

    /** The tutorial's Study session lasts 30 seconds (Raphael, 2026-12-14: enough to get the idea). */
    const val STUDY_S = 30
    /** Mouhtsue is reached at the end of the tutorial. */
    val ARRIVAL: Loc get() = World.MOUHTSUE

    /** The second tutorial Study: one minute. */
    const val STUDY2_S = 60

    fun text(step: Int): List<String>? = when (step) {
        STUDY -> listOf(
            "Gogo **studies** while you put your phone down!",
            "Studying gathers **Ley energy**.",
            "→ Tap **Study** and start a 30-second session.",
        )
        RUNES -> listOf(
            "The **magic circle** woke up!",
            "**Red crystals** sleep in its **runes**.",
            "→ Draw one line through the glowing runes.",
        )
        STUDY2 -> listOf(
            "The **Glowing Cave** is open!",
            "More **Ley energy** opens the **ley line** to **Mouhtsue**.",
            "→ Tap **Study** for 1 minute.",
        )
        else -> null
    }
}
