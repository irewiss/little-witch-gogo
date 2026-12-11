package com.littlewitch.gogo

import java.text.NumberFormat
import kotlin.random.Random

/** Fun lines for the activity log and Gogo's speech bubbles. Every log line names the real signal. */
object Story {
    private fun <T> List<T>.pick(): T = this[Random.nextInt(size)]

    fun steps(n: Long): String = NumberFormat.getIntegerInstance().format(n) + " steps"

    fun duration(minutes: Long): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0L -> "$m min"
            m == 0L -> "$h h"
            else -> "$h h $m min"
        }
    }

    // Outdoor spots only, and no ponds: Gogo is terrified of water.
    val outdoorPlaces = listOf(
        "the Sky Garden", "the overgrown temple", "the mossy stone path", "the bramble meadow",
        "the old orchard", "the hill behind the Atelier", "the windy ridge", "the lantern grove",
    )
    private val finds = listOf(
        "a sprig of moonmint for tea", "three acorns of suspicious size", "a feather that hums when nobody looks",
        "a pebble shaped like a teapot", "the corner of an old map", "a jar of firefly light",
        "a very polite snail (released afterwards)", "a star-anise flower to dry", "a dull crystal shard to purify",
        "a ribbon caught in a bush", "a mushroom that giggles", "a page torn from someone's diary",
    )

    fun walk(n: Long, found: List<Item> = emptyList()): String {
        val s = steps(n)
        val what = if (found.isEmpty()) finds.pick() else Loot.describe(found)
        val line = listOf(
            "You walked $s. Gogo went out to ${outdoorPlaces.pick()} and came back with $what.",
            "$s! Gogo explored ${outdoorPlaces.pick()} and found $what.",
            "Thanks to your $s, Gogo reached ${outdoorPlaces.pick()}. She brought home $what.",
        ).pick() + rarityShout(found)
        return when {
            n >= 5000 -> "$line She is exhausted and very, very proud."
            n >= 2000 -> "$line Her boots are muddy, the floor is not happy."
            else -> line
        }
    }

    private val books = listOf(
        "Crystals and Their Moods", "Tea Leaves for Beginners", "Spells That Probably Won't Explode",
        "A Field Guide to Grumpy Mushrooms", "The Endless Crystal, Volume II", "Hats: A History",
        "Purification for the Clumsy", "Brooms and Their Feelings",
    )

    fun phone(minutes: Long, found: List<Item> = emptyList()): String {
        val b = books.pick()
        val pages = (minutes / 2).coerceAtLeast(1)
        val base = listOf(
            "Gogo read $pages pages of \"$b\".",
            "Gogo researched \"$b\" and filled ${(minutes / 10).coerceAtLeast(1)} pages of notes.",
            "Gogo puzzled over \"$b\" and figured out one tiny thing. Progress!",
        ).pick()
        return if (found.isEmpty()) base else "$base Tucked between the pages: ${Loot.describe(found)}." + rarityShout(found)
    }

    /** What Gogo says once the "Found!" pop-up is closed: one line for everything in it. */
    fun afterFind(finds: List<Pair<Item, Boolean>>): String {
        val best = finds.maxByOrNull { it.first.rarity }?.first ?: return ""
        val anyNew = finds.any { it.second }
        return when {
            best.rarity == Rarity.LEGENDARY -> listOf(
                "I can't believe we found this. I'm putting it somewhere very safe.",
                "My hands are shaking. Look at it! Thank you for walking with me.",
            )
            best.rarity == Rarity.EPIC -> listOf(
                "This one is special. I'll give it its own shelf.",
                "I did a little dance. Don't tell anyone.",
            )
            best.rarity == Rarity.RARE -> listOf(
                "A rare one! I'll write down where we found it.",
                "Oh, this one is good. Careful, careful... on the shelf it goes.",
            )
            anyNew -> listOf(
                "I've never found one of these before! I'll read about it tonight.",
                "Something new for the collection! I'm making a label for it.",
            )
            finds.size >= 3 -> listOf(
                "My pockets were full! Everything goes on the shelves now.",
                "So many things! I'll sort them after tea.",
            )
            best.source == Source.STUDY -> listOf(
                "It was tucked between the pages. I'll keep it with my notes.",
                "Someone left this in the book for a reason. I'm keeping it.",
            )
            else -> listOf(
                "Another one for the shelves. Thank you!",
                "Into the library you go!",
                "I'll find a good spot for it.",
            )
        }.pick()
    }

    private fun rarityShout(found: List<Item>): String = when (found.maxOfOrNull { it.rarity }) {
        Rarity.LEGENDARY -> " LEGENDARY! Gogo dropped her tea."
        Rarity.EPIC -> " Epic find! She did a little dance."
        Rarity.RARE -> " A rare one!"
        else -> ""
    }

    private val dreams = listOf(
        "a teapot the size of a house", "a world with no puddles at all", "the stars rearranging into a recipe",
        "a broom made of cinnamon sticks", "a library that reads itself", "a cake that was also a spell",
    )

    fun nap(minutes: Long): String = "Gogo napped for ${duration(minutes)} and dreamt of ${dreams.pick()}."

    fun wake(t: Long): String = listOf(
        "Gogo woke up with a big stretch.",
        "Gogo yawned, stretched and put the kettle on.",
        "Gogo stretched so hard her hat fell off.",
    ).pick()

    fun hello(): String = "Gogo found you through her crystal eye. \"I can see you and hear you!\""

    fun daySummary(steps: Long, phoneMin: Long): String =
        "${steps(steps)} and ${duration(phoneMin)} of phone time. Gogo wrote it all in her diary."

    // Speech bubbles.
    fun bubble(anim: Anim?, tod: TimeOfDay): String = when (anim) {
        null -> ""
        Anim.JUMP_RIGHT, Anim.JUMP_LEFT -> Trips.puddle()
        Anim.SLEEPING, Anim.SLEEP_LIE -> listOf("Zzz… five more minutes…", "(snore) …more tea…", "Zzz… no puddles… Zzz").pick()
        Anim.READING, Anim.WRITE -> listOf(
            "Shh, this chapter is getting good.", "Page 112… crystals can hum?!",
            "I do my research while you're on your phone!", "This book smells like old tea.",
        ).pick()
        Anim.RESEARCH_THINK -> listOf(
            "Wait… if crystals hum, can they hear?", "Hmm. That footnote is lying.",
            "So THAT's how the Observatory telescope was built…", "Note to self: never trust page 40.",
        ).pick()
        Anim.PURIFY -> listOf(
            "Shh… I'm calming this one down.", "Red means angry. Let's fix that.",
            "There, there. Nobody's trading you anymore.", "One more crystal set free!",
        ).pick()
        Anim.FIND_RED -> listOf("Got you!", "A red crystal. Right here all along.", "Found it!").pick()
        Anim.MAGNIFY -> listOf("Where are you, little crystal?", "There is something here. I can feel it.", "Closer… closer…").pick()
        Anim.THINKING -> listOf("Hmm… what if I add more cinnamon?", "Oh! I have an idea!", "Wait, wait, I almost got it…").pick()
        Anim.SWEEP -> listOf("All this ash has to go somewhere.", "A clean garden grows better. My teacher said that.",
            "Sweep, sweep. One more corner.").pick()
        Anim.CAST_SPELL -> listOf("Practice time. Step one, step two… careful with step two.", "Little spells first. Then the big ones.").pick()
        Anim.MIX_POTION -> listOf("Two drops of moonleaf. No, three.", "Grind it fine, then stir slowly.",
            "If it turns green, that's good. I think.").pick()
        Anim.STRETCHING -> listOf("Mmmh… good morning!", "Morning! Did you sleep well?").pick()
        Anim.TAP -> poked()
        Anim.WAVE -> tapHello()
        Anim.IDLE, Anim.IDLE2 -> if (tod == TimeOfDay.NIGHT) {
            listOf("It's late… shouldn't we sleep?", "The candles are getting short.").pick()
        } else {
            listOf("Hi! I can see you through my crystal eye.", "What are we doing today?",
                "Let's go for a walk! I'll come along.").pick()
        }
        Anim.WALK_LEFT, Anim.WALK_RIGHT -> listOf("Left foot, right foot...", "Hop, hop, no puddles.").pick()
        Anim.BREWING -> listOf("Moonleaf, two spoons. Science.", "Tea first. The curse can wait five minutes.",
            "Stir clockwise... or was it the other way?").pick()
        Anim.TEA2 -> listOf("This one is the good tea.", "Ahh. Warm all the way down.", "Tea with you is my favourite tea.").pick()
        Anim.DIG -> listOf("Something's buried here! Let me dig.", "A chest! Who hides a chest on a path?",
            "Dig, dig... found it!").pick()
        Anim.EATING -> listOf("Research goes better with tea.", "Mmh! Still warm.", "Hot tea. The only water I trust.").pick()
        Anim.BREW_V2 -> listOf("Moonleaf, two spoons. Science.", "Stir clockwise... or was it the other way?",
            "Bubble, bubble... please don't explode.").pick()
        Anim.CRAFT -> listOf("Steady hands, steady hands...", "Just a tiny bit more polish.",
            "Shh. The crystal is listening.").pick()
        Anim.TREASURE -> listOf("Ooh! Something shiny!", "A chest! I'll open it at home.",
            "Treasure! Thank you for walking with me!").pick()
        Anim.BREW_V2_OK, Anim.BREW_V2_FAIL, Anim.CRAFT_OK, Anim.CRAFT_FAIL, Anim.BOOK_SPELL, Anim.CIRCLE_SPELL, Anim.CHEER,
        Anim.TRIP, Anim.RUN, Anim.HOP_RUN, Anim.FLOAT, Anim.MIX_POTION_OK, Anim.MIX_POTION_FAIL,
        Anim.TELEPORTING, Anim.POUIC_WALK_LEFT, Anim.POUIC_WALK_RIGHT, Anim.POUIC_IDLE, Anim.POUIC_SLEEP, Anim.POUIC_EAT, Anim.POUIC_POUNCE, Anim.POUIC_DANCE, Anim.POUIC_SWAY, Anim.POUIC_LOOK_LEFT, Anim.POUIC_LOOK_UP, Anim.POUIC_SNIFF, Anim.POUIC_GLANCE, Anim.DISCOVERY, Anim.CELEBRATE, Anim.CHEST -> ""
    }

    fun chest(reds: Int): String = listOf(
        "Gogo dug up a chest: $reds red crystals inside. They hum angrily. She'll purify them while she does her research.",
        "A chest under the moss! $reds red crystals. Gogo wrapped them in a scarf, just in case.",
        "Gogo found a buried chest with $reds red crystals. Research time will calm them down.",
    ).pick()

    fun chestBubble(reds: Int): String = listOf(
        "A chest! $reds red crystals... I'll purify them, don't worry.",
        "Dig, dig... got it! $reds red crystals!",
        "Your steps found me a chest! $reds red crystals inside.",
    ).pick()

    fun purified(n: Int): String = if (n == 1) "Gogo purified a red crystal. It's turquoise now, and much calmer."
        else "Gogo purified $n red crystals. They're turquoise now, and much calmer."

    /** Her very first hello, when the welcome window closes (Raphael, 2026-12-11). */
    const val FIRST_HELLO = "Hey welcome! It's nice to meet you!"

    /** She waves when you open the game after a while away. */
    fun welcomeBack(tod: TimeOfDay): String = if (tod == TimeOfDay.NIGHT)
        listOf("You came back! It's late, but I'm glad to see you.", "Hello! I was hoping you'd visit before bed.").pick()
    else listOf("You're back! I'm happy to see you.", "Hello again! I missed you.", "There you are! Hello!").pick()

    /** She waves the first time she arrives in a Scene. */
    fun sceneHello(place: Place): String {
        val n = place.name.replaceFirst("The ", "the ")
        return listOf("Hello! This is $n. I'm glad you came here with me.", "We made it to $n! Let's look around together.").pick()
    }

    /** She waves back when you tap her. */
    fun tapHello(): String = listOf("Hello! I can see you too!", "Hi! Are you saying hello?", "Hello, friend! I'm right here.").pick()

    /** Her tap reaction: she looks down at herself (Raphael's line, 2026-12-11, said most often). */
    fun poked(): String = if (Math.random() < 0.6) "What is it? Do I have something on my cape?"
        else listOf("Did I spill tea on my cape again?", "Is there a spot on my cape? Where?").pick()

    fun tapped(): String = listOf("Hey! That tickles.", "Yes? I'm listening!", "Boop. Hi!", "Careful, my hat!").pick()

    /** Tapped while she naps on the charger: she stirs and sleeps on. */
    fun sleepyTap(): String = listOf("Mmh… five more minutes…", "Zzz… not the kettle… zzz", "Mm? Still charging… so am I.").pick()

    /** Unplugged after a long nap. */
    fun wokeUp(): String = listOf("*yawn* That was a proper nap. Where were we?", "Unplugged! Fully charged, both of us.",
        "Awake! I dreamt the kettle boiled itself.").pick()

    fun back(steps: Long): String = "I'm back! ${steps(steps)} of exploring. Look in the log!"

    fun exploreLevel(lv: Int): String = listOf(
        "Gogo reached Exploration level $lv. Her boots are proud of her.",
        "Exploration level $lv! She marked it on the map with a tiny star.",
        "Exploration level $lv. She knows a few more shortcuts now, and a few more puddles to avoid.",
    ).pick()

    fun locationOpened(loc: Location): String = listOf(
        "The ley line reached ${loc.name}. The fog rolled back and Gogo could see new roofs, new trees, new puddles.",
        "A new place on the map: ${loc.name}! Gogo drew a little star next to it, then a bigger one.",
    ).pick()

    fun researchLevel(lv: Int): String =
        "Research level $lv. Gogo has read every page she owns. Twice."

    fun discovery(d: Discovery): String = when (d.kind) {
        DKind.SPELL -> "Research paid off: Gogo worked out a new spell, \"${d.title}\". It's in the Grimoire."
        DKind.LORE -> "Gogo pieced together a page of the story: \"${d.title}\". It's in the Grimoire."
        DKind.MEMORY -> "Gogo purified a crystal and a memory came out: \"${d.title}\". She kept it in the Grimoire."
        DKind.POSTCARD -> "Gogo painted a postcard of ${d.title}. It's in the Grimoire."
        DKind.POTION -> "Gogo worked out a potion recipe: \"${d.title}\". It's in the Grimoire."
        DKind.ARCANA -> "Gogo found an ancient rune: \"${d.title}\". It's in the Grimoire."
        DKind.SKILL -> "Gogo learned a new skill: \"${d.title}\". It's in the Grimoire."
        DKind.TEA -> "Gogo invented a tea blend: \"${d.title}\". It's in the Grimoire."
        DKind.CREATURE -> "Gogo wrote a creature note: \"${d.title}\". It's in the Grimoire."
        DKind.CONSTELLATION -> "Gogo mapped a constellation: \"${d.title}\". It's in the Grimoire."
        DKind.STORY -> "Gogo wrote a new page of her story: \"${d.title}\". It's in the Grimoire."
    }

    /** What she says on screen when a discovery happens. */
    fun discoveryBubble(d: Discovery): String = when (d.kind) {
        DKind.SPELL -> "A new spell! ${d.title}! Let me write it down before I forget step two."
        DKind.LORE -> "I found another page of the story. Come read it with me!"
        DKind.MEMORY -> "This crystal had a memory inside. I set it free!"
        DKind.POSTCARD -> "I painted a postcard for you!"
        DKind.POTION -> "A new potion recipe! I'll brew it far from any sink."
        DKind.ARCANA -> "An old rune! It's part of something bigger, I can feel it."
        DKind.SKILL -> "I think I just got better at something. ${d.title}!"
        DKind.TEA -> "New tea blend! This is the best discovery. Don't argue."
        DKind.CREATURE -> "I met someone new! Well, an animal. Still counts."
        DKind.CONSTELLATION -> "I mapped a new constellation. Look up tonight!"
        DKind.STORY -> "I wrote it all down. It's in the Grimoire, if you want to read it."
    }

    /** Level-up lines: a shuffled bag, so the same line never comes back until all of them have been used. */
    private val levelLines = listOf(
        "I feel like I've gotten taller? Right?",
        "Did you hear that? I think my brain just grew.",
        "Level up! I'd do a happy dance, but there's a puddle over there.",
        "My hat feels a little tighter. Is that wisdom?",
        "I'm stronger now. Strong enough to open the jam jar, maybe.",
        "Something clicked in my head. I hope it wasn't my hat.",
        "My crystal eye is tingling. That's a good sign. Probably.",
        "I'm getting better at this! Don't tell the books.",
        "One more level! That calls for tea.",
        "I could take on a whole puddle now. A small one. From far away.",
        "My old notes make more sense now. Some of them.",
        "I think I just learned how to learn better. Is that allowed?",
        "Look at me, one level higher! Same height, though. Sadly.",
        "Achievement unlocked: slightly less clumsy.",
        "The crystals are humming. I think they're impressed.",
        "We did it! Well, you walked and I read. Teamwork!",
        "If I keep this up, the curse should start worrying.",
        "I feel sparkly. Is it the level or the tea?",
    )

    fun levelUpLine(ctx: android.content.Context): String {
        val p = ctx.getSharedPreferences("gogo_lines", android.content.Context.MODE_PRIVATE)
        var bag = p.getString("levelBag", "")!!.split(',').mapNotNull { it.toIntOrNull() }.filter { it in levelLines.indices }
        if (bag.isEmpty()) bag = levelLines.indices.shuffled()
        p.edit().putString("levelBag", bag.drop(1).joinToString(",")).apply()
        return levelLines[bag.first()]
    }

    /** Log line when a brew finishes. */
    fun brewed(r: Recipe): String = (if (r.cauldron) "Gogo brewed ${r.name}. " else "Gogo made ${r.name}. ") + listOf(
        "The kitchen smells wonderful and only slightly singed.",
        "She tasted a drop to check. Then another, to be sure.",
        "It's on the shelf, labelled in her best handwriting.",
    ).random()

    /** Log line when a brew goes wrong. Nothing is lost but the time: the ingredients go back in the bag. */
    fun botched(r: Recipe): String = if (r.cauldron) {
        "The ${r.name} went black, then purple, then out the window as smoke. " + listOf(
            "Gogo put the ingredients back in the bag and opened every window. She'll try again.",
            "Everything she put in came back out, a little sooty. The cauldron is sulking.",
            "She blames the cauldron. The cauldron blames the moon. The ingredients are back in the bag.",
        ).random()
    } else {
        "The crystal cracked right as she finished the ${r.name}. " + listOf(
            "Gogo swept the pieces into a jar, labelled it \"art\", and put the ingredients back in the bag.",
            "She sulked on the table for one full minute, then put everything back in the bag.",
            "Nothing is wasted, she says. The ingredients are back in the bag and she has learnt what not to do.",
        ).random()
    }
}
