package com.littlewitch.gogo

import android.content.Context

/**
 * Where to go next, in plain words (Raphael, 2026-12-09: players need guiding after the tutorial: the Tea Garden
 * goal, where the stories are, and where the next step is). Read from the story state; nothing here changes it.
 * The Quest scroll shows the steps, and the Map marks their Locations.
 */
object Guide {
    /** One thing to do: what, and the Location it happens in (null when it isn't tied to a place). */
    data class Step(val text: String, val loc: Int? = null, val how: List<String> = emptyList())

    private fun d(ctx: Context, id: String) = Chapter.done(ctx, id)
    private fun open(ctx: Context, loc: Location) = Atlas.isOpen(ctx, loc)

    /** How to reach [loc], as instruction lines: walk or teleport if it is open, or grow the ley line toward it. */
    private fun reach(ctx: Context, loc: Location): List<String> =
        if (open(ctx, loc)) listOf("Open the map, tap ${loc.name}, then walk or teleport there.")
        else listOf("${loc.name} is still in the fog. Open the map and tap it.",
            "Switch to Explore, or walk with your phone: steps grow the ley line toward it.")

    /** The steps of Chapter 1 still to do, the most useful first. Each says the exact action, the place and what it needs
     *  (Raphael, 2026-12-11: "We're in a video game, we need to indicate every step correctly"). */
    fun chapterSteps(ctx: Context, researchLv: Int): List<Step> {
        if (!Chapter.started(ctx) || Chapter.complete(ctx)) return emptyList()
        val out = ArrayList<Step>()
        if (!d(ctx, "2")) {
            out += Step("Purify your first red crystal", null, listOf("Switch to Focus with a red crystal in the bag."))
            return out
        }
        // Mouhtsue first (Raphael, 2026-12-11): open its places with Explore while Focus builds Research for the seed.
        Atlas.FOREST.let { f ->
            val next = if (open(ctx, f)) Atlas.nextLocked(ctx, f) else null
            val at = Atlas.searchScene(ctx, f)
            if (next != null && at != null) out += Step("Open ${next.name.replaceFirst("The ", "the ")} in Mouhtsue", f.id, listOf(
                "Teleport to ${at.name.replaceFirst("The ", "the ")} and switch to Explore.",
                "Gogo searches for the red crystal that blocks the way: about ${Atlas.searchNeed(ctx, at) / GogoLog.IDLE_STEPS_PER_MIN} minutes, faster when you walk."))
        }
        // The three Tea Seeds: Gogo picks each one up by herself when she is in the right place.
        // Format (Raphael, 2026-12-11): a short goal, then one "↳" line per instruction ("go there, do this").
        if (!d(ctx, "6")) {
            val f = Atlas.FOREST
            out += when {
                !open(ctx, f) || !d(ctx, "5") -> Step("Find the Grove Tea Seed", f.id, reach(ctx, f) + "Gogo finds it in the Lantern Grove.")
                researchLv < 5 -> Step("Find the Grove Tea Seed", f.id, listOf(
                    "Reach Research level 5 (you are level $researchLv): Research grows while Gogo is in Focus.",
                    "Then teleport to the Lantern Grove in Mouhtsue. Gogo finds the seed there."))
                else -> Step("Find the Grove Tea Seed", f.id, listOf("Teleport to the Lantern Grove in Mouhtsue. Gogo finds the seed there."))
            }
        }
        if (!d(ctx, "9s")) {
            val s = Atlas.SOUTH
            out += when {
                !open(ctx, s) || !d(ctx, "8") -> Step("Find the Sky Tea Seed", s.id, reach(ctx, s) + "Gogo finds it in the Sky Garden.")
                !Atlas.sceneOpen(ctx, Places.SKY) -> Step("Find the Sky Tea Seed", s.id, listOf(
                    "Teleport to Fukuyamouh and switch to Explore.",
                    "Gogo searches each Scene there and opens the next one, up to the Sky Garden.",
                    "Gogo finds the seed in the Sky Garden."))
                else -> Step("Find the Sky Tea Seed", s.id, listOf("Teleport to the Sky Garden in Fukuyamouh. Gogo finds the seed there."))
            }
        }
        if (!d(ctx, "10")) {
            val m = Atlas.MOUNTAIN
            out += Step("Find the Temple Tea Seed", m.id, reach(ctx, m) + "Gogo finds the seed as soon as she reaches Himouhji.")
        }
        // The two people.
        val frags = Chapter.fragments(ctx)
        if (frags < Chapter.FRAGMENTS) {
            out += Step("Remember two people ($frags / ${Chapter.FRAGMENTS} memories)", null, listOf(
                "Purify red crystals in Focus. Every second crystal frees one memory, at most 2 a day."))
        }
        // The garden's Magic Circle.
        val tea = Places.TEA_GARDEN
        val stage = Mend.stage(ctx, tea)
        if (stage < Mend.STAGES) {
            val cost = Mend.cost(ctx, tea) ?: 0
            val last = stage == Mend.STAGES - 1
            out += Step("Finish the Tea Garden (stage ${stage + 1} of ${Mend.STAGES})", Atlas.HOME_ID, listOfNotNull(
                "Get $cost turquoise crystals: purify red crystals in Focus.",
                if (last) "Bring the three Tea Seeds and remember the two people." else null,
                "Teleport to the Tea Garden in Kamouhnarimon and tap its card at the top left."))
        }
        if (Chapter.goalsDone(ctx)) out.add(0, Step("Brew the first pot of tea", Atlas.HOME_ID, listOf("Everything is ready. Go home to Kamouhnarimon: Gogo brews it as soon as she is there.")))
        return out
    }

    /**
     * The job in the Scene Gogo is in (Raphael, 2026-12-11: after the tutorial, players didn't know what to do in the
     * Lantern Grove). Null when the Scene has nothing to mend, or the story blocks it (the Tea Garden early on).
     * [doing] is true when the player is already doing the right thing, so the on-screen hint can step aside.
     */
    data class Here(val title: String, val why: List<String>, val action: String, val doing: Boolean,
                    /** Mending only: the stage and the crystals counted out. cost 0 = no counters. */
                    val stage: Int = 0, val cost: Int = 0, val turq: Int = 0, val red: Int = 0)

    fun here(ctx: Context, place: Place, mode: Mode, chests: Int, researchDone: Boolean): Here? {
        if (place == Places.TRAIL || !Tutorial.done(ctx)) return null
        // The Turquoise Infusion lesson has its own windows: the hint only points back to Craft.
        if (Tutorial.infusionDue(ctx, place, chests)) return null
        if (Tutorial.infusionOn(ctx)) return Here("Heal the grove", listOf("Gogo found a recipe for a Turquoise Infusion."),
            if (Tutorial.infusionMade(ctx)) "Open Craft and tap Use on the Turquoise Infusion!" else "Open Craft and brew the Turquoise Infusion!", doing = false)
        return mendHere(ctx, place, mode, chests, researchDone) ?: openHere(ctx, place, mode)
    }

    private fun mendHere(ctx: Context, place: Place, mode: Mode, chests: Int, researchDone: Boolean): Here? {
        if (!Mend.mendable(place)) return null
        val cost = Mend.cost(ctx, place) ?: return null
        // The Tea Garden's last stage waits for the story: say so instead of showing nothing (Raphael, 2026-12-11).
        if (place == Places.TEA_GARDEN && Mend.stage(ctx, place) == Mend.STAGES - 1 && Mend.storyBlocker(ctx, place) != null)
            return Here("Come back later", listOf("The last of the ash covers something old.", "More secrets are still sleeping beneath..."),
                "The last stage needs the three Tea Seeds and the two people Gogo remembers. See the Quest.", doing = false)
        if (Mend.storyBlocker(ctx, place) != null) return null
        val dmg = Mend.damage(place)
        val turq = GogoLog.turquoiseCrystals(ctx)
        val red = GogoLog.redCrystals(ctx)
        val why = when (dmg) {
            Mend.Damage.LIVING -> "This grove is wilting. Turquoise crystals heal it!"
            Mend.Damage.ASH -> "This place is under ash. Turquoise crystals clear it!"
            Mend.Damage.MESS -> "This place is a mess. Turquoise crystals repair it!"
        }
        var doing = false
        val action = when {
            turq >= cost -> "Tap \"${dmg.action}\" at the top left to use $cost turquoise crystals!"
            red > 0 && mode != Mode.FOCUS -> "Switch to Focus to purify a red crystal into turquoise!"
            red > 0 -> { doing = true; "Stay in Focus: Gogo purifies 1 red crystal every ${GogoLog.PURIFY_MIN} minutes." }
            chests > 0 -> "Open your chest in Steps to get red crystals!"
            // Each Location holds only so many red crystals; the Trails have more (Raphael, 2026-12-11).
            mode != Mode.EXPLORE -> Atlas.locationOf(place)?.let { Atlas.poolLeft(ctx, it) }?.takeIf { it > 0 }
                ?.let { "Switch to Explore and pick Explore local area: $it red crystals are hidden in this Location!" }
                ?: "Switch to Explore and pick Explore a Trail: Gogo finds red crystals on the way!"
            else -> { doing = true; "Gogo is exploring. She finds red crystals, and her steps earn chests!" }
        }
        return Here(dmg.action, listOf(why, "In Focus, Gogo purifies 1 red crystal into 1 turquoise crystal every ${GogoLog.PURIFY_MIN} minutes."),
            action, doing, Mend.stage(ctx, place), cost, turq, red)
    }

    /** This Location still has a closed Scene, and Gogo is where Explore searches for the way to it. */
    private fun openHere(ctx: Context, place: Place, mode: Mode): Here? {
        val loc = Atlas.locationOf(place) ?: return null
        val next = Atlas.nextLocked(ctx, loc) ?: return null
        if (Atlas.searchScene(ctx, loc) != place) return null
        val mins = Atlas.searchNeed(ctx, place) / GogoLog.IDLE_STEPS_PER_MIN
        val name = next.name.replaceFirst("The ", "the ")
        return Here("Open the next place", listOf(
            "A red crystal blocks the way to $name.",
            "In Explore, Gogo searches for it: about $mins minutes, faster when you walk with your phone."),
            when {
                // Explore set to "Explore a Trail" doesn't search here (Raphael, 2026-12-11): say how to change it.
                Atlas.roam(ctx) == Atlas.Roam.TRAIL && mode == Mode.EXPLORE -> "Tap the \"Trail\" tag above the switch and pick Explore local area!"
                Atlas.roam(ctx) == Atlas.Roam.TRAIL -> "Switch to Explore, then tap the \"Trail\" tag above it and pick Explore local area!"
                mode == Mode.EXPLORE -> "Gogo is searching. Watch the bar above the switch!"
                else -> "Switch to Explore to search for the way to $name!"
            },
            doing = mode == Mode.EXPLORE && Atlas.roam(ctx) != Atlas.Roam.TRAIL)
    }

    /** After Chapter 1's tea: the last pages of the chapter, then what comes next. */
    fun afterChapter(ctx: Context): List<Step> {
        if (!Chapter.complete(ctx)) return emptyList()
        val out = ArrayList<Step>()
        if (!d(ctx, "14")) out += Step("Let Gogo sleep", null, listOf("Leave the phone on its charger, or open the app at night or tomorrow."))
        else if (!d(ctx, "14t")) out += Step("Hear what Gogo has to tell you", null, listOf("Open the app again in a little while."))
        if (!d(ctx, "9b")) out += Step("Read the story in the Grand Library", Atlas.FOREST.id, listOf(
            "The Grand Library in Mouhtsue opens at Research level 5. Then teleport there."))
        if (d(ctx, "14t")) out += Step("Chapter 1 is complete", null, listOf("Chapter 2, The Unnamed, is coming soon."))
        return out
    }

    /**
     * Stories waiting somewhere, without giving them away: what to look for, and where.
     * Only the ones whose turn has come (their earlier beats are written).
     */
    fun stories(ctx: Context, researchLv: Int): List<Step> {
        if (!Chapter.started(ctx)) return emptyList()
        val out = ArrayList<Step>()
        if (!d(ctx, "4")) out += Step("The Glowing Cave in Kamouhnarimon, after dark: something there changes at night.", Atlas.HOME_ID)
        if (!d(ctx, "5")) out += Step("The lanterns of Mouhtsue.", Atlas.FOREST.id)
        if (!d(ctx, "7") && d(ctx, "1")) out += Step(
            if (GogoLog.hasPouic(ctx)) "Pouic, out walking with Gogo." else "A friend who walks with Gogo: she comes once Gogo has walked 3,000 steps in all.")
        if (d(ctx, "7") && !d(ctx, "7b")) out += Step("Water: a puddle on a Trail, or the Seaside Pavilion in Fukuyamouh.", Atlas.SOUTH.id)
        if (!d(ctx, "8")) out += Step("The caravans of Fukuyamouh.", Atlas.SOUTH.id)
        if (d(ctx, "8") && !d(ctx, "9")) out += Step(
            "The Galaxy Dome in Fukuyamouh" + (if (researchLv < 5) " (it opens at Research level 5)." else "."), Atlas.SOUTH.id)
        if (!d(ctx, "10")) out += Step("The Unnamed Temple in Himouhji.", Atlas.MOUNTAIN.id)
        return out
    }

    /** The first thing to do now. */
    fun next(ctx: Context, researchLv: Int): Step? =
        chapterSteps(ctx, researchLv).firstOrNull() ?: afterChapter(ctx).firstOrNull()

    /** Locations the Map marks: where a chapter step or a story waits. */
    fun locations(ctx: Context, researchLv: Int): Set<Int> =
        (chapterSteps(ctx, researchLv) + afterChapter(ctx) + stories(ctx, researchLv)).mapNotNull { it.loc }.toSet()

    /** What waits in [loc], for its card on the Map. */
    fun at(ctx: Context, loc: Int, researchLv: Int): List<String> =
        (chapterSteps(ctx, researchLv) + afterChapter(ctx)).filter { it.loc == loc }.map { it.text } +
            stories(ctx, researchLv).filter { it.loc == loc }.map { "A story: " + it.text.removeSuffix(".") }
}
