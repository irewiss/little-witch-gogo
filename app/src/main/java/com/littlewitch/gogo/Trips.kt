package com.littlewitch.gogo

import kotlin.random.Random

/** Where Gogo goes, and what she says on the way. */
object Trips {
    private var last: Place? = null

    private fun <T> List<T>.pick(): T = this[Random.nextInt(size)]

    /** An outdoor place, not the same as last time. */
    fun pickOutdoor(): Place {
        val options = Places.OUTDOOR.filter { it != last }
        return options.pick().also { last = it }
    }

    /** Coming home from a walk: usually the Atelier, sometimes another research spot. */
    fun pickIndoor(): Place =
        if (Random.nextFloat() < 0.5f) Places.ATELIER else Places.INDOOR.filter { it != Places.ATELIER }.pick()

    /** A different indoor place for a research trip while the phone stays still. */
    fun pickOtherIndoor(current: Place): Place = Places.INDOOR.filter { it != current }.pick()

    fun departure(p: Place): String = when (p) {
        Places.TEMPLE -> listOf(
            "Oh, let's go to the temple, it's been a while!",
            "The temple! The vines must have grown again.",
            "To the old temple! Maybe the bell is still there.",
        )
        Places.SKY -> listOf(
            "Sky garden! I want to see the floating islands.",
            "Let's go up to the sky garden, the tea tastes better there.",
            "Up, up to the sky garden! Hold on to your hat.",
        )
        Places.GROVE -> listOf(
            "To the lantern grove! The trees keep the lamps lit for me.",
            "The grove! I left a teacup on a root somewhere.",
        )
        Places.RED_RUINS -> listOf(
            "The red ivy ruins! Watch out for puddles. Please.",
            "Let's check on the old statues in the red ruins.",
        )
        Places.SEASIDE -> listOf(
            "The seaside... It's a lot of water. A LOT. Let's go anyway.",
            "The pavilion by the sea. I'll stay on the dry tiles. All of them.",
        )
        else -> listOf("Let's go somewhere new!")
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
        Places.SKY -> listOf(
            "Up here the clouds are close enough to pet. They're damp. I don't pet them.",
            "Tea tastes better at this altitude. That's science.",
            "Look at the islands! Don't look down. I said don't.",
        )
        Places.GROVE -> listOf("The lanterns are still glowing. Good trees.", "Smells like moss and candle wax. Perfect.")
        Places.RED_RUINS -> listOf("Red ivy everywhere. And puddles. Everywhere.", "The statues here were people once. I'll find a way.")
        Places.SEASIDE -> listOf("The sea is RIGHT THERE. I'm fine. I'm totally fine.", "Pretty sunset. Terrifying water.")
        Places.CARAVAN -> listOf("Home on wheels! The stove is still warm.", "The caravan smells like lavender and old maps.")
        Places.OBSERVATORY -> listOf("The stars are out. Time to read them.", "The big telescope! Let's look for crystal comets.")
        Places.GALAXY_DOME -> listOf("The galaxy dome... it makes my eye tingle.", "Under all these stars, the curse feels smaller.")
        Places.UNNAMED_TEMPLE -> listOf(
            "Nobody remembers this temple's name. The lanterns still light themselves.",
            "Flowers everywhere, and not a single puddle. I love it here.",
        )
        Places.GRAND_LIBRARY -> listOf(
            "The grand library. Lovely books. Horrible fountain.",
            "So many books! I'll stay far from the pool, thank you.",
        )
        else -> listOf("Here we are!")
    }.pick()

    fun wandering(p: Place): String = when (p) {
        Places.TEMPLE -> listOf("Ooh, something shiny under that root!", "The statues here don't move. I checked twice.", "Is that a bell I hear?")
        Places.CAVE -> listOf("Careful, careful, puddle on the left...", "Drip. Drip. DRIP. I'm fine.", "That rock looks like a teapot!")
        Places.SKY -> listOf("The wind keeps stealing my hat.", "I can see the Atelier from here! No, wait, that's a cloud.", "Flowers! Pressing some for the Grimoire.")
        Places.GROVE -> listOf("A lantern hanging from a root? Who does that? Me. I did that.", "Shh, the trees are sleeping.")
        Places.RED_RUINS -> listOf("Puddle. Puddle. Avoid the puddle.", "This statue has the kindest face.")
        Places.SEASIDE -> listOf("A wave! It moved! Waves shouldn't move!", "I'm collecting shells. From very far away.")
        Places.UNNAMED_TEMPLE -> listOf("The circle here hums like mine at home.", "Someone carved a name on this step. Then someone scratched it out.")
        else -> listOf("Hmm, interesting...")
    }.pick()

    fun goingIn(p: Place): String = when (p) {
        Places.ATELIER -> goingHome()
        Places.CAVE -> listOf(
            "You stopped! Let's do some research in the cave. Quietly. Dryly.",
            "Cave time! The mushrooms make a good reading lamp.",
        ).pick()
        else -> researchTrip(p)
    }

    /** Moving to another indoor spot to research. */
    fun researchTrip(p: Place): String = when (p) {
        Places.ATELIER -> listOf("Back to the Atelier, I need my own books.", "The Atelier! My notes are all there.")
        Places.CAVE -> listOf("The glowing cave, for some quiet reading. Dry reading.", "Off to the cave, the mushrooms know things.")
        Places.CARAVAN -> listOf("Let's research in the caravan, it's cozy.", "To the caravan! I left a map there.")
        Places.OBSERVATORY -> listOf("I need the stars for this one. Observatory!", "To the observatory, the sky has answers.")
        Places.GALAXY_DOME -> listOf("The galaxy dome! Crystals hum louder under the stars.", "Let's think under the galaxy dome.")
        Places.GRAND_LIBRARY -> listOf(
            "The grand library has the book I need... next to the pool. Ugh.",
            "Grand library. I'll sit far, FAR from the fountain.",
        )
        else -> listOf("Let's research somewhere else.")
    }.pick()

    /** Setting off on a Trail. [exploring]: walking into the fog, toward a Location not open yet. */
    fun trailStart(exploring: Boolean): String = if (exploring) listOf(
        "Into the fog! Let's see how far the ley line goes today.",
        "The ley line hums this way. Follow the green!",
        "New paths! Stay close, the fog is thick here.",
        "Every step pushes the curse back a little. Let's go!",
    ).pick() else listOf(
        "Off we go! I know this road.",
        "A walk! Let me grab my hat. Got it. Let's go.",
        "The trail's dry today. Perfect.",
        "Walking time! Pouic, keep up.",
    ).pick()

    fun trailRemark(exploring: Boolean): String = (if (exploring) listOf(
        "The fog is thinner here. Keep going!",
        "I can feel the ley line under my boots. It tickles.",
        "Is that a red crystal over there? Let's not touch it.",
        "Pouic, don't sniff the fog. Pouic.",
    ) else listOf(
        "Nice day for a walk. No puddles so far. So far.",
        "I counted 40 steps, then I lost count. Your fault.",
        "Pouic found a stick. It's a very good stick.",
        "Almost there, I think. Maybe. Probably.",
    )).pick()

    fun puddle(): String = listOf(
        "A puddle! Nope, nope, nope... HOP!",
        "Water. On the path. Who put water on the path?!",
        "Don't splash, don't splash, don't splash...",
        "Pouic, you can walk through it. I can't. I won't.",
    ).pick()

    /** Still for a few minutes on a Trail: she gives up and goes back. */
    fun trailStop(): String = listOf(
        "OK, we're standing still. I'm going back home!",
        "You stopped? Then I'm taking the short way back. Magic circle!",
        "No more walking? My boots agree. Back we go.",
    ).pick()

    /** Explore in a Location with a locked Scene: she goes to the Scene she must search (scene-unlock loop). */
    fun goSearch(p: Place): String = listOf(
        "There's a red crystal near ${p.inText}. I can feel it from here. Let's go and dig it out.",
        "Something is blocking the way past ${p.inText}. I'm going to look.",
    ).pick()

    /** She dug out the red crystal that had grown over the link to [opened]. */
    fun searchFound(opened: Place): String = listOf(
        "Found it! It had grown right over the circle. The way to ${opened.inText} is open, and I'm keeping the crystal.",
        "Got it! One red crystal for my bag, and the way to ${opened.inText} is clear.",
    ).pick()

    /** A Scene picked on the Map. */
    fun mapTeleport(p: Place): String = listOf(
        "${p.name}? Good idea. Hold on to your hat!",
        "Off to ${p.name}! Circle, do your thing.",
    ).pick()

    /** Picked on the Map: walk to [name] now. */
    /** You started walking while she was in Focus: Explore switches on by itself (Raphael, 2026-12-08). */
    fun feltSteps(dest: String?): String = if (dest == null) listOf(
        "Felt your steps! Off to the edge of the fog.",
        "You're walking? Then so am I. Into the fog!",
    ).pick() else listOf(
        "Felt your steps! Off to $dest.",
        "You're walking? Then so am I. To $dest!",
        "Books down, boots on. $dest, here we come.",
    ).pick()

    /** Explore picked by hand while something brews. */
    fun brewWaits(): String = listOf(
        "Off exploring! The brew will wait for me.",
        "The cauldron can simmer down. It'll wait till I'm back in Focus.",
    ).pick()

    /** The walk that switched Explore on is over: back to Focus. */
    fun backToFocus(brewing: Boolean): String = if (brewing) listOf(
        "Good walk! Back to my books, and my brew is bubbling again.",
        "Home. The cauldron missed me. Back to Focus.",
    ).pick() else listOf(
        "Good walk! Back to my books.",
        "Home again. Quill out, Focus on.",
    ).pick()

    fun walkThere(name: String, tired: Boolean): String = if (tired) listOf(
        "$name? Yes. My legs say tomorrow, unless you walk with me.",
        "Boots on. If you take a few steps, I'll take mine.",
    ).pick() else listOf(
        "To $name, then! Books can wait.",
        "Closing the book. $name, here I come.",
        "Walking to $name. Pouic, keep up.",
    ).pick()

    fun goingHome(): String = listOf(
        "You stopped! Time to go home, my pockets are full.",
        "Back to the Atelier! The kettle is waiting.",
        "Home time! Let me show you what I found.",
    ).pick()

    // ---- Focus / Explore switch (2026-12-07)
    fun modeFocus(): String = listOf(
        "Back to my books! The curse won't study itself.",
        "Focus it is. Kettle on, quill out.",
        "Research time! I'll be at my desk.",
    ).pick()

    /** "Explore the area" picked: she stays and searches this Location. */
    fun searchArea(): String = listOf(
        "I'll search every corner here. Red crystals like to hide under things.",
        "Staying close to home, then. Let me get my magnifying glass!",
        "Right here? Fine. If there's a red crystal around, I'll dig it up.",
    ).pick()

    fun modeExplore(tired: Boolean): String = if (tired) listOf(
        "My legs are done for today... Shake the phone and I'll teleport somewhere!",
        "I've walked all I can today. A good shake will send me places, though.",
    ).pick() else listOf(
        "Adventure! I'll walk the Trails, even if you sit still.",
        "Exploring! Keep me company and I'll keep walking.",
        "Boots on. Let's see what the fog is hiding.",
    ).pick()

    /** Her idle steps for the day are used up: she heads home. */
    /** A short rest on a Trail: what she says for each kind of rest. */
    fun trailRest(a: Anim): String = when (a) {
        Anim.TEA2 -> listOf("Second flask. Different tea.", "Tea on a rock with a view. Perfect.").pick()
        Anim.EATING -> listOf("Tea break. I brought a flask.", "Warm tea, cold wind. That's a good walk.").pick()
        Anim.STRETCHING -> listOf("A big stretch, then onwards.", "Mmh. My legs needed that.").pick()
        Anim.IDLE2 -> listOf("Did you hear that?", "Which way now? This way, I think.", "Hm. Something moved in the grass.").pick()
        Anim.CAST_SPELL -> listOf("A little light for the road.", "Let me practise while we walk.").pick()
        Anim.FLOAT -> listOf("Look, I'm floating! Only for a moment.", "My feet need a rest. So I float.").pick()
        else -> ""
    }

    /** She tripped on the Trail and fell flat. */
    fun tripped(): String = listOf(
        "Ow! I'm fine. I tripped on a root.",
        "I'm okay! Nothing broken. Let's keep going.",
        "Ouch. Don't laugh. Okay, you can laugh a little.",
    ).pick()

    fun legsTired(): String = listOf(
        "Phew. That's all my legs can do today. Shake the phone if you want me somewhere else!",
        "Six thousand steps! My boots are smoking. Shake me to another place if you like.",
        "Home, sweet chair. Walk with me for real if you want more Trails today!",
    ).pick()

    /** A shake teleported her. */
    fun shaken(): String = listOf(
        "Whoa! All right, all right, I'm going!",
        "Teleport by earthquake. Very modern.",
        "You shook me! Off we go!",
        "My tea! ...Fine. Somewhere new, then.",
    ).pick()

    // ---- crafting (2026-12-07)
    fun brewStart(r: Recipe): String = listOf(
        "Into the cauldron! It'll bubble while I research.",
        "${r.name}, coming up. Keep me company and it brews faster.",
        "Stir, stir, read a page, stir. That's the recipe for every recipe.",
    ).pick()

    fun brewFail(cauldron: Boolean): String = (if (cauldron) listOf(
        "*cough* That was... a learning experience. Everything's back in the bag.",
        "It was supposed to be green. It was supposed to stay IN the cauldron.",
        "The smoke spelled something rude. I'll try again later.",
    ) else listOf(
        "Crack. ...I meant to do that. No I didn't.",
        "The crystal didn't like that. Neither did I. Try again later.",
        "Pieces everywhere. At least I got my ingredients back.",
    )).pick()

    fun toLibrary(): String = listOf(
        "Into the library you go! ...Library, catch!",
        "Filed under: shiny things I found. Poof!",
        "One more for the shelves. The library ate it. Politely.",
    ).pick()

    fun brewDone(): String = listOf(
        "Something's ready in the cauldron! Come and see!",
        "Ding! Well, bloop. The brew is done!",
        "It didn't explode! That means it's ready.",
    ).pick()
}
