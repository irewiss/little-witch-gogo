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

    /** The tutorial's first Study: a 15-second charging demo (Raphael, 2026-12-15). */
    const val STUDY_S = 15
    /** Mouhtsue is reached at the end of the tutorial. */
    val ARRIVAL: Loc get() = World.MOUHTSUE

    /** The second tutorial Study: one minute. */
    const val STUDY2_S = 60

    fun text(step: Int): List<String>? = when (step) {
        STUDY -> listOf(
            // Raphael's lines (2026-12-15: guide every step). No taps: each next line comes once the phone lies still.
            "→ Put your phone down and don't touch it.",
            "Wait a second, you will see Gogo switch to **studying** by herself!",
            "While she studies magic, her **Ley energy** goes up!",
        )
        RUNES -> listOf(
            "The **magic circle** woke up!",
            "**Red crystals** sleep in its **runes**.",
            "→ Tap the glowing circle.",
        )
        STUDY2 -> listOf(
            "The **Glowing Cave** is open!",
            "More **Ley energy** grows the **ley line**.",
            "→ Put your phone down for 1 minute.",
        )
        else -> null
    }

    /** The tutorial Study steps whose last line is an instruction, not a button: the game starts Study by itself
     *  once the phone is down (Raphael, 2026-12-15: "stop touching" must not end with a button to tap). */
    fun handsOff(step: Int) = step == STUDY || step == STUDY2

    /** Played by themselves during the first Study (no taps), over the magnified Ley bar. */
    val CHARGE_LINES = listOf(
        "Look what happens when you put your phone down!",
        "Gogo is charging up **Ley energy** and reviving the **ley lines**!",
        "→ Wait until the **Ley bar** fills up.",
    )
    /** The first Study's lesson plays its lines by themselves: the first one already says not to touch the phone. */
    fun autoMs(step: Int): Long? = if (step == STUDY) 1_200L else null

    /** The next line of that lesson waits until the phone has stayed still and untouched for 0.8 s. A phone held in
     *  a hand (tremor, never perfectly still) moves on after 4 s untouched, unless it was really moved meanwhile. */
    fun stillGate(): Boolean {
        val idle = Touch.idleMs()
        return (idle >= STILL_LINE_MS && Stillness.stillMs() >= STILL_LINE_MS) || (idle >= 4_000L && Stillness.sinceJoltMs() >= 2_000L)
    }
    const val STILL_LINE_MS = 800L

    /** Shown in the lesson while the phone is being moved (after line 1 asked to put it down). */
    const val MOVED_WARNING = "Oops, your phone moved! Put it down again."

    /** Gentle reminders during the second Study, top left, one at a time (each stays [REMINDER_MS]). */
    val REMINDERS = listOf(
        "→ Keep your phone down. Gogo is studying!",
        "→ Don't touch the screen. The **ley line** is growing!",
        "→ Leave your phone alone until the **Ley bar** is full.",
    )
    const val REMINDER_MS = 12_000L
    /** Gogo's study bubbles (second Study): one every [BUBBLE_EVERY_MS], each on screen [BUBBLE_MS]. */
    const val BUBBLE_EVERY_MS = 7_000L
    const val BUBBLE_MS = 5_000L

    /** Time between two of those lines. */
    const val CHARGE_LINE_MS = 4_500L

    /** Damage by kind of Scene (Raphael, 2026-12-09): indoor = dust and rubble, the Grove = wilted, outdoor = ash. */
    fun damage(p: Place): String = when (p.id) {
        "cave", "observatory", "caravan", "grand_library", "galaxy" -> "It is full of **dust** and **rubble**."
        "grove" -> "Its plants have **wilted**."
        else -> "It is covered in **ash**."
    }

    /** The Scene lesson, the first time Gogo stands in a Scene whose circle sleeps. One fact per line. */
    fun sceneLines(p: Place, min: Long, steps: Long) = listOf(
        "This is the **${p.name.removePrefix("The ")}**, a **Scene**.",
        damage(p),
        "Wake its **magic circle** to **restore** it!",
        "**Study** here **$min min**, or **walk ${"%,d".format(steps)} steps**.",
        "A restored Scene opens the **next Scene**.",
        "→ Put your phone down: Gogo studies here.",
    )

    /** The big walking lesson (Raphael, 2026-12-15), over Gogo and Pouic walking on a Trail. */
    fun walkLines(hasPouic: Boolean) = listOfNotNull(
        "Gogo loves to **walk** with you!",
        "Your **steps** count, even when the app is closed.",
        "Walking gives **twice** the **Ley energy** of Study!",
        if (!hasPouic) "Your first walk brings **Pouic** the otter home!" else null,
        "Come back after: Gogo shows you her **walk** and her **finds**.",
        "→ Tap your steps to walk with Gogo.",
    )
}
