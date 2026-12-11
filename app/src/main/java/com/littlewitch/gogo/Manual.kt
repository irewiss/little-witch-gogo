package com.littlewitch.gogo

import android.content.Context

/**
 * The game manual behind the "?" beside the Focus/Explore switch (Raphael, 2026-12-10): one page for every part of
 * the game, in the order a player meets them. A page opens when the player reaches that part of the game; until
 * then the manual shows it as "???". A page counts as read once it has been on screen, and the "?" button shows a
 * dot while an open page is unread.
 *
 * Writing rule (Raphael): plain, earnest and true. Say what things are and what to do, with the real numbers.
 * The wording follows the tutorial's (Tutorial.kt), so the two never disagree.
 */
object Manual {
    /** One block of a page. */
    sealed class Block {
        class P(val text: String) : Block()
        class Sub(val text: String) : Block()
        class Points(val items: List<String>) : Block()
        /** One of Gogo's lines, in her bubble. */
        class Says(val text: String) : Block()
        /** The two modes side by side, the one that is on now marked. */
        object Modes : Block()
    }

    class Page(val id: String, val title: String, val icon: Int, val lead: String, val blocks: List<Block>,
               val opens: (Context, Int) -> Boolean)

    private fun afterTutorial(ctx: Context) = Tutorial.done(ctx)

    // The Focus and Explore halves of the core page (also shown side by side, as the old "?" window did).
    val FOCUS_POINTS = listOf(
        "Gogo stays where she is and studies. Time with the app open in Focus is her study time, and it raises her Research level.",
        "If you allow screen time in Settings, time in your other apps counts as study time too. Research counts for at most 6 hours a day.",
        "Every 10 minutes of study, she purifies one red crystal from her bag. The bar above the switch shows how far she has got.",
        "Undisturbed: with the game on screen and no touch for a minute, study time counts 25% more. A tag above the switch shows it. The dimmed night screen counts too.",
        "Brews in Craft only move forward in Focus.",
        "When the phone is charging, she naps.",
    )
    val EXPLORE_POINTS = listOf(
        "The first time you turn on Explore, you choose: Explore local area, or Explore a Trail. Gogo remembers it. Tap the tag above the switch to change it.",
        "Explore local area: Gogo opens the locked Scenes of this Location, then digs up its red crystals, one every 10 minutes. Each Location holds only so many; the top right of the screen shows how many are left.",
        "Explore a Trail: she walks the ley lines to other Locations. She finds a red crystal every 670 steps on the way, with no limit. Her steps raise her Explorer level, grow the ley lines, find items and open the daily chests.",
        "With the phone still and the app open, she walks on her own: up to 6,000 steps a day (90 minutes). When those are used up, she goes home, and shaking the phone teleports her to another Scene.",
        "Your real steps always count, with no daily limit, and they count 25% more. When you walk with the phone, she switches to Explore by herself, and back to Focus after the walk.",
    )

    val pages: List<Page> = listOf(
        Page("gogo", "Gogo and you", R.drawable.ui_ic_star,
            "Gogo is a young witch who lives in her Atelier, in Kamouhnarimon. You are her friend.",
            listOf(
                Block.P("Red crystal grows all over Gogo's world. It takes people's memories and their will, and in the end it turns them into statues. Gogo is the only person left awake. Long ago one of her spells went wrong and left a green crystal in her eye. That eye protects her from the curse."),
                Block.P("Through her crystal eye, Gogo can see you and hear you. You can't tell her what to do step by step. She acts when you do things: when you walk, she goes out and explores, and when you spend time with your phone, she studies."),
                Block.P("Everything you do gives her something: a find, a step forward, a page of her story. Nothing makes her lose what she has. When one of her spells goes wrong, it is only for fun, and you get everything back."),
                Block.P("Gogo only knows how many steps you take, how long your screen is on, and whether the phone is charging. She never sees what you do in your apps. Nothing leaves your phone."),
                Block.Says("I can see you through my eye. Hello! Stay a while?"),
            ), opens = { _, _ -> true }),

        Page("scenes", "Opening the Scenes", R.drawable.ui_ic_crystal,
            "Each Location on the map has several Scenes: the places where Gogo spends her time. When Gogo first reaches a Location, only one of its Scenes is open.",
            listOf(
                Block.P("A red crystal has grown over the way from each Scene to the next. To open the next Scene, Gogo has to find that crystal."),
                Block.P("Put the switch on Explore, pick Explore local area, and go to the last open Scene. Gogo searches it, and the bar just above the switch shows how close she is: Gogo's head moves along it. When the bar is full, she finds the crystal, the way to the next Scene opens, and she keeps the crystal in her bag."),
                Block.P("Then open the map and tap the new Scene to go there."),
                Block.Points(listOf(
                    "In Kamouhnarimon, Gogo's home, a search takes between a few seconds and about 20 seconds.",
                    "In the other Locations, a search takes 10, 15 or 20 minutes of Explore: the further the Location, the longer. Your real steps count too, and they make it go faster.",
                )),
                Block.Says("Red crystal grows over everything. If I find it, the way opens."),
            ), opens = { _, _ -> true }),

        Page("core", "Explore and Focus", R.drawable.ui_ic_steps,
            Tutorial.CORE,
            listOf(
                Block.P("The switch at the bottom left tells Gogo what to do while the app is open. You can change it at any time, and nothing is lost when you do."),
                Block.Modes,
                Block.P("Explore brings things home: red crystals, ingredients, and the ways to new places. Focus turns them into something useful: turquoise crystals, Research levels and finished brews. Each mode needs what the other one makes."),
                Block.Says("You walk, I explore. You sit down, I study. That's how we work together."),
            ), opens = { _, _ -> true }),

        Page("quests", "Quests and the story", R.drawable.ui_ic_book_open,
            "Gogo's story is told in chapters, and each chapter has a quest.",
            listOf(
                Block.P("When a quest starts or moves forward, a glowing tag appears on the main screen. Tap it to read the quest. The Quest tab under the place name always shows the quest and its next step."),
                Block.P("On the map, a gold \"!\" marks the Locations where a quest step or a story is waiting."),
                Block.P("The important moments of the story open in a book. Tap the page or press Next to read on. Skip closes it. The Grimoire keeps every page under Story, so you can read them again."),
                Block.P("Chapter 1 is Tea for Two: bring the old Tea Garden of Kamouhnarimon back to life. It needs three Tea Seeds, one from each of three Locations, ten turquoise crystals, and the memories of two people. The Quest tab lists each step."),
                Block.P("The tutorial is only the tutorial: while it runs, your own steps, Focus time, idle steps and the ley lines don't count, and nothing is saved up for later. Only its three trail snacks (500 steps each) and the last 30 steps to Mouhtsue count, so the day starts with a few chests. The normal game starts when Gogo reaches Mouhtsue."),
            ), opens = { ctx, _ -> Chapter.done(ctx, "1") || afterTutorial(ctx) }),

        Page("purify", "Purifying red crystals", R.drawable.ui_ic_quill,
            "A red crystal holds magic it took from the place where it grew. When Gogo purifies it, it turns turquoise and the magic flows back out.",
            listOf(
                Block.P("In Focus, Gogo purifies one red crystal from her bag every 10 minutes of study. The bar above the switch shows how far she has got. In the tutorial, each purification takes a few seconds and cleans the Scene at once."),
                Block.P("Purifying has no daily limit: it goes on in Focus even after Research is done for the day (6 hours). Only Research levels stop at 6 hours."),
                Block.P("After the tutorial, the top right of the screen shows how many red and turquoise crystals Gogo has. Tap it to open the Inventory."),
                Block.P("Red crystals come from Explore: from Explore local area (each Location holds only enough to restore three of every four of its damaged Scenes), from the Trails (one every 670 steps), and from the daily step chests."),
                Block.P("Turquoise crystals mend damaged Scenes at their Magic Circle, and some recipes in Craft need them."),
                Block.P("Every second red crystal she purifies frees a memory of someone the curse took, at most 2 a day. These memories move the story forward."),
                Block.Says("Hot tea, a quiet room, and one crystal at a time."),
            ), opens = { ctx, _ -> Tutorial.found(ctx, Places.CAVE) || afterTutorial(ctx) }),

        Page("map", "The map and teleporting", R.drawable.ui_ic_progress,
            "The map shows every Location, the Scenes Gogo has opened, and the fog over the rest of the world.",
            listOf(
                Block.P("Tap \"Open map\" under the place name to open it. Gogo's head shows where she is. Tap a Location to see its Scenes."),
                Block.P("Teleporting is free and has no limit. Gogo is bound to the Magic Circle of every Scene she has opened, so when you tap one of them, she goes there at once."),
                Block.P("After the tutorial, a Location can also be reached on foot: tap it and choose to walk there. Gogo leaves Focus and walks the Trail toward it."),
                Block.P("After the tutorial, each open Scene on the map has an emerald in its corner. Tap it to make that Scene Gogo's home base: after every walk or Trail, she teleports back there. Tap the lit emerald again to switch it off. With no emerald lit, she picks a quiet Scene to rest in by herself."),
                Block.P("Pinch the map, or use the − and + buttons, to zoom in."),
                Block.Says("Every Magic Circle I open is a door back home."),
            ), opens = { ctx, _ -> Atlas.sceneOpen(ctx, Places.CAVE) || afterTutorial(ctx) }),

        Page("ley", "Ley lines and the fog", R.drawable.ui_ic_steps,
            "Most of the world is hidden in fog. A ley line, the thin green line on the map, grows from the Locations Gogo has opened toward the next one.",
            // The tutorial's lesson, word for word (Tutorial.WALK_LESSON), without its last line, which starts the snack step.
            WALK_LESSON.flatMap { (title, text) ->
                listOf(Block.Sub(title), Block.P(text.removeSuffix(" Now, let's make Gogo some snacks for the road.")))
            } + listOf(
                Block.Sub("New Locations"),
                Block.P("When the ley line reaches a Location, the fog there lifts and the Location opens. After Mouhtsue, the next Locations open at Explorer levels 8 and 11."),
                Block.P("Tap a Location in the fog on the map to choose which one the ley line grows toward."),
                Block.P("This demo has 4 Locations. Past them, the ley lines stop at a wall of red crystal."),
            ), opens = { ctx, _ -> Tutorial.flag(ctx, "walkRead") || afterTutorial(ctx) }),

        Page("craft", "Crafting", R.drawable.ui_ic_craft,
            "Craft turns what Explore finds into teas, potions and snacks.",
            listOf(
                Block.P("Each recipe needs ingredients, and some also need turquoise crystals. Tap Brew to start one. Potions go in the cauldron. Teas and snacks are made at the table."),
                Block.P("A brew only moves forward while Gogo is in Focus. When it is ready, it waits on the shelf. Tap Use on the shelf to give it to her."),
                Block.Points(listOf(
                    "Teas make Research faster for a while.",
                    "Snacks and some potions give Explore more idle steps today, or make them faster.",
                    "Other potions purify red crystals at once, or give Gogo a new discovery.",
                )),
                Block.P("Gogo knows two recipes from the start: Rainy-day tea and the trail snack. She learns eight more from her Research discoveries. She can make 3 trail snacks a day."),
                Block.P("In Mouhtsue, Gogo finds the Turquoise Infusion. It is brewed in 5 minutes of Focus, and drinking it gives her 10 minutes of Focus at once: enough to purify one red crystal. She can make 3 a day."),
                Block.P("Sometimes a brew goes wrong: 12 times in 100 at first, fewer as her Research level grows, and never fewer than 4. When it happens, you get back everything you put in. Only the time is lost."),
                Block.Says("The pebble in the trail snack is for flavour. I spit it out. Usually."),
            ), opens = { ctx, _ -> Tutorial.flag(ctx, "road") && Tutorial.flag(ctx, "walkRead") || afterTutorial(ctx) }),

        Page("trails", "Trails", R.drawable.ui_ic_steps,
            "Trails are the paths between Locations. Pick Explore a Trail when you turn on Explore, and Gogo sets out on one.",
            listOf(
                Block.P("She walks an open Ley Line toward the Location you picked on the map, or toward another open one. About 300 steps later she arrives. She explores a Scene there for a while, then sets off on the next Trail."),
                Block.P("While the Location she is in still has a closed Scene, and no Location is picked on the map, your walks keep her there: every step you walk speeds up her search for the way to the next Scene."),
                Block.P("When every Scene of the Location she is in is open, she walks a new Ley Line into the fog instead, until it reaches the next Location."),
                Block.P("You choose where each new Ley Line goes: tap a Location in the fog on the map. If you haven't chosen yet, your steps are saved for it, and they all count the moment you pick. Finds and red crystals from those walks are never lost."),
                Block.P("On the way she finds things, about once every 400 steps, and a red crystal every 670 steps."),
                Block.P("Press Focus during a Trail and Gogo teleports home: to her home Scene (the lit emerald on the map), or to a quiet Scene if none is lit. On a Trail the switch reads \"Focus ⌂\" to remind you."),
                Block.P("If she went out because you walked while the switch was on Focus, she keeps walking for 2 or 3 minutes after you stop, then goes home and studies again."),
                Block.P("Gogo is afraid of cold water, so she jumps over every puddle on the path."),
                Block.Says("Puddles are the worst part of every Trail. I jump. Every time."),
            ), opens = { ctx, _ -> afterTutorial(ctx) }),

        Page("mend", "The Mending Circle", R.drawable.ui_ic_crystal,
            "Many Scenes were damaged long ago. Turquoise crystals repair them.",
            listOf(
                Block.P("Outdoor Scenes are under volcanic ash. Indoor Scenes are dusty and broken. The Lantern Grove has wilted. The Atelier and the Hidden Scenes have no damage."),
                Block.P("When a Scene is damaged, a button under the place name says what to do: Sweep away the ash, Tidy and repair, or Heal the grove. Tap it to set turquoise crystals into the Scene's Magic Circle."),
                Block.P("While a Scene is damaged, a hint at the top of the screen says what to do next: switch to Focus, open a chest, or set the crystals. It goes away while you are already doing it. The Quest tab shows the same step, with your crystals counted."),
                Block.P("Each Scene mends in 3 stages. The stages cost 3, 6 and 9 turquoise crystals, and the Scene clears a little further from the circle each time."),
                Block.P("A fully mended Scene gives finds one rarity better. The Tea Garden follows Chapter 1's story: its last stage also needs the three Tea Seeds and the two people."),
            ), opens = { ctx, _ -> afterTutorial(ctx) }),

        Page("finds", "Finds and the Inventory", R.drawable.ui_ic_bag,
            "Gogo finds things while she walks and while she studies: ingredients, curiosities and rare treasures.",
            listOf(
                Block.P("New finds appear together in one \"Found!\" window, then go to the Inventory."),
                Block.P("From most common to rarest, finds are Basic, Common, Uncommon, Rare, Epic and Legendary. Each Location has finds of its own that appear nowhere else."),
                Block.P("Hold an item in the Inventory to read its story."),
                Block.P("A red dot marks anything new. It goes away once you have looked at it, and a menu's dot goes away when nothing inside it is new."),
            ), opens = { ctx, _ -> afterTutorial(ctx) }),

        Page("steps", "Steps and daily chests", R.drawable.ui_ic_steps,
            "Steps shows your steps today, Gogo's two levels, and the chests your steps earn.",
            listOf(
                Block.P("Each day, Gogo earns a chest when your steps that day pass 500, 1,000, 1,500, 2,000, 3,000, 4,000, 5,000, 7,500 and 10,000. Real and idle steps both count. Each chest holds 2 to 5 red crystals. Chests wait in Steps until you open them: tap each one."),
                Block.P("After 1,000 real steps in a day, research is 25% faster for the rest of that day."),
                Block.P("Gogo needs your permission to count real steps. Without it, Explore still works with idle steps only. You can give or take back permission in Settings."),
            ), opens = { ctx, _ -> afterTutorial(ctx) }),

        Page("levels", "Levels and Research", R.drawable.ui_ic_grimoire,
            "Gogo has two levels, up to 100: Research, which grows with study time in Focus, and Explorer, which grows with steps.",
            listOf(
                Block.P("The first levels come fast. Research level 5 takes about 1 hour of study, level 10 about 3 hours, and level 20 about 12 hours. Explorer level 5 takes 3,000 steps, level 10 takes 10,000, and level 20 takes 50,000."),
                Block.P("Each new Research level gives a discovery for the Grimoire: a spell, a lore page, a memory, a postcard, a recipe, a rune, a skill, a creature or a constellation. Tea and potion discoveries are new recipes in Craft."),
                Block.P("Explorer levels open new Locations through the ley lines."),
            ), opens = { ctx, _ -> afterTutorial(ctx) }),

        Page("hidden", "Hidden Scenes", R.drawable.ui_ic_book_open,
            "Some Locations have a Hidden Scene that only a witch with enough Research can find.",
            listOf(
                Block.P("At Research level 5, two Hidden Scenes open by themselves: the Grand Library in Mouhtsue and the Galaxy Dome in Fukuyamouh. You don't have to search for them. Once Gogo has reached their Location, they are on its list of Scenes on the map."),
                Block.P("Hidden Scenes have better finds than the other Scenes, and they were never damaged."),
            ), opens = { _, lv -> lv >= 5 }),

        Page("menus", "The menus", R.drawable.ui_ic_settings,
            "The buttons on the right of the screen open Gogo's menus.",
            listOf(
                Block.Points(listOf(
                    "Steps: your steps today, the daily chests, and Gogo's Research and Explorer levels.",
                    "Log: everything Gogo does, written down: walks, finds, chests and research. Tap an entry to see it again.",
                    "Inventory: everything she has found, and her crystals.",
                    "Grimoire: the story so far, and every discovery, sorted by kind.",
                    "Craft: recipes, the cauldron, and the shelf of finished brews.",
                    "Settings: permissions, sound, interface size, Gogo's daily note, and starting over.",
                )),
                Block.P("The first time something new arrives in a menu, a pointing finger shows you where it is."),
            ), opens = { ctx, _ -> afterTutorial(ctx) }),

        Page("pouic", "Companions", R.drawable.ui_ic_star,
            "Companions are animals that choose to travel with Gogo. Pouic the otter is the first, and many more will join along the way.",
            listOf(
                Block.P("Pouic joins her once she has walked 3,000 steps in all, idle or real. After that she follows Gogo on the Trails and around the Scenes."),
                Block.P("When a companion joins, a story page tells how they met, then a \"Companion unlocked!\" window shows them. Every companion you have met is kept in the Inventory, under the crystals."),
                Block.Says("Pouic, keep up. And don't sniff the fog."),
            ), opens = { ctx, _ -> GogoLog.hasPouic(ctx) }),

        Page("rest", "Resting, notes and visits", R.drawable.ui_ic_quill,
            "Gogo's life goes on while the app is closed.",
            listOf(
                Block.P("When the phone is charging, she naps. Your steps and screen time still count while the app is closed, and she catches up the next time you open it. Her own idle steps in Explore only count while the app is open."),
                Block.P("If you have been away for more than 30 minutes, a \"While you were away\" scroll tells you what she did."),
                Block.P("She sends you at most one note a day, between 11:00 and 20:00, and only when you haven't opened the app for 5 hours. You can turn the note off in Settings."),
                Block.Says("I don't like being ignored. One note a day is my limit, I promise."),
            ), opens = { ctx, _ -> afterTutorial(ctx) }),
    )

    fun byId(id: String?) = pages.firstOrNull { it.id == id }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_manual", Context.MODE_PRIVATE)

    fun open(ctx: Context, researchLv: Int): List<Page> = pages.filter { it.opens(ctx, researchLv) }

    fun read(ctx: Context): Set<String> = prefs(ctx).getStringSet("read", emptySet()).orEmpty()

    fun markRead(ctx: Context, ids: Collection<String>) {
        val old = read(ctx)
        if (old.containsAll(ids)) return
        prefs(ctx).edit().putStringSet("read", old + ids).apply()
    }

    /** Open pages the player hasn't read yet. */
    fun unread(ctx: Context, researchLv: Int): List<Page> = read(ctx).let { r -> open(ctx, researchLv).filter { it.id !in r } }

    /** Start over: every page is unread again. */
    fun reset(ctx: Context) = prefs(ctx).edit().clear().apply()
}
