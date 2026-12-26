package com.littlewitch.gogo

/**
 * The first session (Raphael, 2026-12-22: the game is active first; Study and Walk are optional bonuses taught much
 * later). Order: prologue, the ash scene (AshActivity, story mode), then here: Gogo waves and explains the crystal eye,
 * the Atelier's magic circle is awake, the player solves its constellation, the dust blows away and the Glowing Cave
 * opens. The rest of Kamon follows by playing. Study is taught at the Tea Garden's tea break, Walk after the first Study.
 *
 * PLACEHOLDER (Raphael writes them): the walk to Kamon and the dragon fight go between the prologue and the ash scene.
 *
 * STUDY and STUDY2 are the old phone-down tutorial steps: no save enters them any more; old saves are moved on.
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

    /** The second tutorial Study: 30 s (Raphael 2026-12-18: a minute was boring). */
    const val STUDY2_S = 30

    fun text(step: Int): List<String>? = when (step) {
        STUDY -> listOf(
            // Raphael's lines (2026-12-15: guide every step). No taps: each next line comes once the phone lies still.
            "→ Please put your phone down and leave it alone.",
            "Wait a moment! You'll see me start **studying** on my own!",
            "While I study magic, my **Ley energy** goes up!",
        )
        // After Gogo's evening lines at the Atelier (tutorial_bridge in gogo.txt, 2026-12-24): the circle has drifted, and here
        // is how to fix it. Drifting Ley Lines (Raphael, 2026-12-26): the constellation is the one closest to the line now.
        RUNES -> listOf(
            "I can feel which **constellation** is closest to the **Ley Line** right now.",
            "When we draw it, the **magic circle** works again and the **Atelier** is restored!",
            "→ Tap the glowing circle.",
        )
        STUDY2 -> listOf(
            "The **Glowing Cave** is open!",
            // The ley line is taught here, the first time it matters: this Study grows it, and the small map top right
            // shows it growing (Raphael, 2026-12-16: not in the first Study's result). One fact per line.
            // Raphael's wording (2026-12-18); "towns" is the game's word for his "cities".
            "A **Ley Line** is a path made of magic.",
            "When you **Study** with your phone untouched, you help me find a path to nearby towns!",
            "→ Put your phone down for 30 seconds.",
        )
        else -> null
    }

    /** The tutorial Study steps whose last line is an instruction, not a button: the game starts Study by itself
     *  once the phone is down (Raphael, 2026-12-15: "stop touching" must not end with a button to tap). */
    fun handsOff(step: Int) = step == STUDY || step == STUDY2

    /** Played by themselves during the first Study (no taps), over the magnified Ley bar. */
    val CHARGE_LINES = listOf(
        "Look! When you put your phone down, I can study!",
        // Raphael's line, lightly fixed (review 2026-12-16): this Study fills the circle's bar, not the ley lines.
        "I'm building **Ley energy** to fix the **magic circle**!",
        "→ Wait for the **Ley bar** to fill up.",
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
    const val MOVED_WARNING = "Oops, my ink spilled! Your phone moved. Please put it down again."

    /** Gentle reminders during the second Study, top left, one at a time (each stays [REMINDER_MS]). */
    val REMINDERS = listOf(
        "→ Please leave your phone down. I'm studying!",
        "→ Please don't touch the screen. I can feel the **Ley Line**!",
        "→ Leave your phone alone until the **Ley bar** is full.",
    )
    const val REMINDER_MS = 12_000L
    /** Gogo's study bubbles (second Study): one every [BUBBLE_EVERY_MS], each on screen [BUBBLE_MS]. */
    const val BUBBLE_EVERY_MS = 7_000L
    const val BUBBLE_MS = 5_000L

    /** Time between two of those lines. */
    const val CHARGE_LINE_MS = 4_500L

    /**
     * The Study lesson (2026-12-22). Since 2026-12-24 (transitions review I4) it waits for the first new town after Kamon,
     * or the next time the game opens: right after Kamon is restored, the player picks a town first. Lines in Gogo's voice,
     * one fact per line; Raphael may rewrite them. The objective names the lit Study button. The ley line is no longer
     * named: once Kamon is restored, towns open with constellations, not with Study.
     */
    val STUDY_LINES = listOf(
        // Review 2026-12-25: it shows in the first new town, after its first place is restored ("before we explore" read odd).
        "Let's stop for a cup of tea before we go on!",
        "When you rest, I can **Study**! It's a **bonus**: our story never waits for it.",
        // Furniture is made at once now (review 2026-12-25), and a timed Study only needs the game left open.
        "Leave the game open while you rest, and I find **materials** for our **crafts**.",
        "→ Tap **Study**.",
    )

    /** A place's name with its key word in bold: "The **Lantern Grove**". */
    fun bold(p: Place): String = if (p.name.startsWith("The ")) "The **${p.name.removePrefix("The ")}**" else "**${p.name}**"

    /** Damage by kind of Scene (Raphael, 2026-12-09): indoor = dust and rubble, the Grove = wilted, outdoor = ash. */
    fun damage(p: Place): String = when (p.id) {
        "cave", "observatory", "caravan", "grand_library", "galaxy" -> "Oh no, ${bold(p)} is full of **dust** and **rubble**."
        "grove" -> "Oh no, ${bold(p)} has **wilted**."
        else -> "Oh no, ${bold(p)} is covered in **ash**."
    }

    /**
     * The Scene lesson, the first time Gogo stands in a place whose circle sleeps. One fact per line, 4 lines (review
     * 2026-12-16: it had 6). Players see "places" (the map's word), so "Scene" stays out of the text. The name card
     * already showed where we are; the next place it opens is announced when it opens.
     */
    // Shown only while a circle waits for Study, which no longer happens (2026-12-22); kept for a possible bonus version.
    fun sceneLines(p: Place, min: Long, steps: Long) = listOf(
        damage(p),
        "Let's fix its **magic circle** and restore it!",
        // Walking is not named before its own lesson (the walk lesson comes after the first real Study).
        "I need **$min min** of **Study** here. Tea breaks don't count!",
        "→ Put your phone down so I can study here.",
    )

    /** The big walking lesson (Raphael, 2026-12-15), over Gogo and Pouic walking on a Trail. The objective names the
     *  control that is lit (the step counter); it opens the walk window, where step counting is switched on. */
    fun walkLines(hasPouic: Boolean, leyLine: Boolean, hour: String) = listOfNotNull(
        "I love going for a **walk** with you! Your **steps** still count when the game is closed.",
        // Steps count once a day (Raphael, 2026-12-22); the hour is in Settings.
        "Every day at **$hour**, I come back from my walk and show you what I found.",
        // Only while Ley energy can still open a town (World.leyMatters), and not with "Study pays the same as walking" on.
        if (leyLine) "A **walk** gives me **twice** as much **Ley energy** as Study." else null,
        if (!hasPouic) "Our first walk will bring **Pouic** the otter home!" else null,
        "→ Tap your step counter.",
    )
}
