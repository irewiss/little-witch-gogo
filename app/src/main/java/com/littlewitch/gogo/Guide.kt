package com.littlewitch.gogo

import android.content.Context

/**
 * Where to go next, in plain words (Raphael, 2026-12-09: players need guiding after the tutorial: the Tea Garden
 * goal, where the stories are, and where the next step is). Read from the story state; nothing here changes it.
 * The Quest scroll shows the steps, and the Map marks their Locations.
 */
object Guide {
    /** One thing to do: what, and the Location it happens in (null when it isn't tied to a place). */
    data class Step(val text: String, val loc: Int? = null)

    private fun d(ctx: Context, id: String) = Chapter.done(ctx, id)
    private fun open(ctx: Context, loc: Location) = Atlas.isOpen(ctx, loc)

    /** How to reach [loc]: walk there if it is open, or grow the ley line toward it if it is in the fog. */
    private fun reach(ctx: Context, loc: Location): String =
        if (open(ctx, loc)) "Open the map, tap ${loc.name}, and walk or teleport there."
        else "${loc.name} is still in the fog. Open the map, tap it, and walk toward it. Explore and real steps grow the ley line, and Focus helps a little."

    /** The steps of Chapter 1 still to do, the most useful first. */
    fun chapterSteps(ctx: Context, researchLv: Int): List<Step> {
        if (!Chapter.started(ctx) || Chapter.complete(ctx)) return emptyList()
        val out = ArrayList<Step>()
        if (!d(ctx, "2")) {
            out += Step("Purify your first red crystal: stay in Focus with a red crystal in the bag.")
            return out
        }
        // The three tea cuttings.
        if (!d(ctx, "6")) {
            val f = Atlas.FOREST
            out += when {
                !open(ctx, f) || !d(ctx, "5") -> Step("Grove tea cutting: go to Mouhtsue. ${reach(ctx, f)}", f.id)
                researchLv < 5 -> Step("Grove tea cutting: reach Research level 5 in Focus (now $researchLv), then go to the Lantern Grove in Mouhtsue.", f.id)
                else -> Step("Grove tea cutting: go to the Lantern Grove in Mouhtsue.", f.id)
            }
        }
        if (!d(ctx, "9s")) {
            val s = Atlas.SOUTH
            out += when {
                !open(ctx, s) || !d(ctx, "8") -> Step("Sky tea cutting: go to Fukuyamouh. ${reach(ctx, s)}", s.id)
                !Atlas.sceneOpen(ctx, Places.SKY) -> Step("Sky tea cutting: open the Sky Garden in Fukuyamouh. In Explore, Gogo searches each place there for the red crystal that blocks the next one.", s.id)
                else -> Step("Sky tea cutting: go to the Sky Garden in Fukuyamouh.", s.id)
            }
        }
        if (!d(ctx, "10")) {
            val m = Atlas.MOUNTAIN
            out += Step("Temple tea cutting: go to the Unnamed Temple in Himouhji. ${reach(ctx, m)}", m.id)
        }
        // The two people.
        val frags = Chapter.fragments(ctx)
        if (frags < Chapter.FRAGMENTS) {
            out += Step("Remember two people ($frags of ${Chapter.FRAGMENTS} memories): every second red crystal purified in Focus frees one memory, at most 2 a day. Red crystals come from Explore: chests, searches and Trails.")
        }
        // The garden's Magic Circle.
        val tea = Places.TEA_GARDEN
        val stage = Mend.stage(ctx, tea)
        if (stage < Mend.STAGES) {
            val cost = Mend.cost(ctx, tea) ?: 0
            val last = stage == Mend.STAGES - 1
            out += Step(
                "Mend the Tea Garden: stage ${stage + 1} of ${Mend.STAGES} needs $cost turquoise crystals at its Magic Circle in Kamouhnarimon." +
                    (if (last) " The last stage also needs the three cuttings and the two people." else "") +
                    " Focus turns red crystals into turquoise, one every 10 minutes.",
                Atlas.HOME_ID)
        }
        if (Chapter.goalsDone(ctx)) out.add(0, Step("Everything is ready. Go home to Kamouhnarimon: Gogo will brew the first pot of tea.", Atlas.HOME_ID))
        return out
    }

    /** After Chapter 1's tea: the last pages of the chapter, then what comes next. */
    fun afterChapter(ctx: Context): List<Step> {
        if (!Chapter.complete(ctx)) return emptyList()
        val out = ArrayList<Step>()
        if (!d(ctx, "14")) out += Step("Let Gogo sleep: leave the phone on its charger, or open the app at night or tomorrow.")
        else if (!d(ctx, "14t")) out += Step("Open the app again in a little while. Gogo has something to tell you.")
        if (!d(ctx, "9b")) out += Step("A story waits in the Grand Library in Mouhtsue (it opens at Research level 5).", Atlas.FOREST.id)
        if (d(ctx, "14t")) out += Step("Chapter 1 is complete. Chapter 2, The Unnamed, is coming soon.")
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
        (chapterSteps(ctx, researchLv) + afterChapter(ctx)).filter { it.loc == loc }.map { it.text.substringBefore(":") } +
            stories(ctx, researchLv).filter { it.loc == loc }.map { "A story: " + it.text.removeSuffix(".") }
}
