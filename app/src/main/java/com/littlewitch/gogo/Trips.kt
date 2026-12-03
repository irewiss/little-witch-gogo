package com.littlewitch.gogo

import kotlin.random.Random

/** Where Gogo goes when you walk, and what she says on the way. */
object Trips {
    private var last: Place? = null

    /** An outdoor place, not the same as last time. */
    fun pickOutdoor(): Place {
        val options = Places.OUTDOOR.filter { it != last }
        return options[Random.nextInt(options.size)].also { last = it }
    }

    /** Usually the Atelier, sometimes the cave. */
    fun pickIndoor(): Place = if (Random.nextFloat() < 0.7f) Places.ATELIER else Places.CAVE

    private fun <T> List<T>.pick(): T = this[Random.nextInt(size)]

    fun departure(p: Place): String = when (p) {
        Places.TEMPLE -> listOf(
            "Oh, let's go to the temple, it's been a while!",
            "The temple! The vines must have grown again.",
            "To the old temple! Maybe the bell is still there.",
        )
        Places.CAVE -> listOf(
            "Hmm... the glowing cave? Fine. FINE. Let's go.",
            "Let's visit the cave! I'll keep my boots dry. Probably.",
            "The mushrooms in the cave miss me. I can feel it.",
        )
        else -> listOf(
            "Sky garden! I want to see the floating islands.",
            "Let's go up to the sky garden, the tea tastes better there.",
            "Up, up to the sky garden! Hold on to your hat.",
        )
    }.pick()

    fun arrival(p: Place): String = when (p) {
        Places.TEMPLE -> listOf(
            "Here we are! Hello, vines. Hello, moss.",
            "Someone built this for their gods. Now it's for moss and me.",
            "The vines are taking over. Fair, they were here first.",
        )
        Places.CAVE -> listOf(
            "I like this place... If only it wasn't so... wet.",
            "The mushrooms glow when I talk to them. Or I'm very tired.",
            "If you hear a splash, I wasn't here.",
        )
        else -> listOf(
            "Up here the clouds are close enough to pet. They're damp. I don't pet them.",
            "Tea tastes better at this altitude. That's science.",
            "Look at the islands! Don't look down. I said don't.",
        )
    }.pick()

    fun wandering(p: Place): String = when (p) {
        Places.TEMPLE -> listOf("Ooh, something shiny under that root!", "The statues here don't move. I checked twice.", "Is that a bell I hear?")
        Places.CAVE -> listOf("Careful, careful, puddle on the left...", "Drip. Drip. DRIP. I'm fine.", "That rock looks like a teapot!")
        else -> listOf("The wind keeps stealing my hat.", "I can see the Atelier from here! No, wait, that's a cloud.", "Flowers! Pressing some for the Grimoire.")
    }.pick()

    fun goingIn(p: Place): String = if (p == Places.CAVE) listOf(
        "You stopped! Let's do some research in the cave. Quietly. Dryly.",
        "Cave time! The mushrooms make a good reading lamp.",
    ).pick() else goingHome()

    fun goingHome(): String = listOf(
        "You stopped! Time to go home, my pockets are full.",
        "Back to the Atelier! The kettle is waiting.",
        "Home time! Let me show you what I found.",
    ).pick()
}
