package com.littlewitch.gogo

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.drawText
import kotlin.math.sin

/**
 * The first session (Raphael, 2026-12-09; design doc "Gogo: the scene-unlock loop").
 * Explore opens the Scenes of Kamouhnarimon one by one, Focus purifies the first crystal at once, then the
 * first Trail goes to Mouhtsue. Each step shows a pointing finger and a small window. Nothing is ever locked:
 * the rest of the screen keeps working.
 */
object Tutorial {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_tutorial", Context.MODE_PRIVATE)

    /** Saves from before the tutorial (the story already started) never see it. Call before the first story check. */
    fun migrate(ctx: Context) {
        val p = prefs(ctx)
        if (!p.contains("done")) p.edit().putBoolean("done", oldSave(ctx)).apply()
        Atlas.migrateScenes(ctx)
        Mend.migrate(ctx)
    }

    /**
     * A save from before the scene-unlock loop: the story has started, or (an update straight from a build before
     * Chapter 1) Gogo has already walked. A new game has neither when the screen first opens.
     */
    fun oldSave(ctx: Context): Boolean = Chapter.started(ctx) || GogoLog.lifetimeSteps(ctx) > 0

    // Over when its reward is collected, after the first Scene of Mouhtsue opens (Raphael, 2026-12-10). Saves that
    // already played the first Trail's beat ("t1", the old end of the tutorial) count as done too.
    fun done(ctx: Context): Boolean = prefs(ctx).getBoolean("done", false) || Chapter.done(ctx, "t1")

    /** Settings: skip it. Every Scene of Kamouhnarimon opens and is clean. */
    fun skip(ctx: Context) {
        if (done(ctx)) return
        Atlas.HOME.scenes.forEach { Atlas.openScene(ctx, it) }
        CLEANED.forEach { if (!clean(ctx, it)) Mend.setStage(ctx, it, if (it == Places.TEA_GARDEN) 1 else Mend.STAGES) }
        prefs(ctx).edit().putBoolean("done", true).apply()
        collectReward(ctx)
    }

    /** Developer tools: start again from zero. */
    fun reset(ctx: Context) = prefs(ctx).edit().clear().putBoolean("done", false).apply()

    fun homeOpen(ctx: Context) = Atlas.nextLocked(ctx, Atlas.HOME) == null

    // ---- The whole of Kamouhnarimon is the tutorial (Raphael, 2026-12-09, evening).
    // Each Scene holds one red crystal. Explore finds it (and the way to the next Scene opens), then Focus purifies it
    // right there, and that purification alone cleans the Scene. The Atelier's crystal only opens the way to the Cave.
    // Trails stay closed until every Scene of Kamouhnarimon is clean.

    /** The Scenes the tutorial cleans. The Tea Garden's cleaning is its first stage: the rest is Chapter 1's story. */
    val CLEANED = listOf(Places.CAVE, Places.OBSERVATORY, Places.TEA_GARDEN)

    /** The red crystal of [p] has been found. Older tutorial saves count it found once the next Scene is open. */
    fun found(ctx: Context, p: Place): Boolean {
        if (prefs(ctx).getBoolean("found_${p.id}", false)) return true
        // The old-save rule is for Kamouhnarimon only. For any other Scene, indexOf gave -1 and the check fell on the
        // Atelier, which is always open, so the Lantern Grove counted as searched (build 170).
        val i = Atlas.HOME.scenes.indexOf(p).takeIf { it >= 0 } ?: return false
        val next = Atlas.HOME.scenes.getOrNull(i + 1) ?: return false
        return Atlas.sceneOpen(ctx, next)
    }
    fun setFound(ctx: Context, p: Place) = prefs(ctx).edit().putBoolean("found_${p.id}", true).apply()

    fun clean(ctx: Context, p: Place): Boolean =
        if (p == Places.TEA_GARDEN) Mend.stage(ctx, p) >= 1 else Mend.full(ctx, p)

    fun homeClean(ctx: Context) = CLEANED.all { clean(ctx, it) }

    sealed class Step {
        /** Explore in [at] to find its red crystal. */
        data class Search(val at: Place) : Step()
        /** Focus in [at] to purify the crystal found there, which cleans it. */
        data class Purify(val at: Place) : Step()
        /** Kamouhnarimon is clean: make three trail snacks in Craft (the crafting lesson). */
        object Craft : Step()
        /** Give Gogo the three snacks: each carries her a stretch of the ley line, and the third almost reaches Mouhtsue. */
        object Eat : Step()
        /** The last [LEG] steps to Mouhtsue: walked, shaken, or idled in Explore, live. Reaching it ends the tutorial. */
        object LastLeg : Step()
    }

    /** Where the tutorial is now, or null when it is over. */
    fun step(ctx: Context): Step? {
        if (done(ctx)) return null
        for (p in Atlas.HOME.scenes) {
            if (!Atlas.sceneOpen(ctx, p)) continue
            if (!found(ctx, p)) return Step.Search(p)
            if (p in CLEANED && !clean(ctx, p)) return Step.Purify(p)
        }
        // The road to Mouhtsue (Raphael, 2026-12-10): crafting, then Mouhtsue's first Scene, guided up to its unlock.
        if (!flag(ctx, "road")) return null // the "Quest complete" scroll for Kamouhnarimon is up
        if (!flag(ctx, "walkRead")) return null // the lesson on steps and ley lines is on screen
        if (snacksMade(ctx) < SNACKS) return Step.Craft
        if (snacksEaten(ctx) < SNACKS) return Step.Eat
        if (!Atlas.isOpen(ctx, Atlas.FOREST)) return Step.LastLeg
        // Reaching Mouhtsue ends the tutorial (Raphael, 2026-12-11): no search or purification there. A save that
        // stopped in the old Mouhtsue steps ends here too, with the "Tutorial complete" scroll.
        if (!flag(ctx, "mDone")) setFlag(ctx, "mDone")
        return null
    }

    // ---- The road to Mouhtsue
    const val SNACKS = 3
    val MOUHTSUE_FIRST: Place get() = Atlas.FOREST.scenes.first()
    fun snacksMade(ctx: Context) = prefs(ctx).getInt("snacksMade", 0)
    fun snacksEaten(ctx: Context) = prefs(ctx).getInt("snacksEaten", 0)
    /** Kamouhnarimon is clean and the road quest hasn't started: its "Quest complete" scroll is due. */
    fun kamonCardDue(ctx: Context) = !done(ctx) && homeClean(ctx) && !flag(ctx, "road")
    /** The road quest is on (after Kamouhnarimon, until the tutorial is over). */
    fun onRoad(ctx: Context) = !done(ctx) && flag(ctx, "road")

    /** The Kamouhnarimon scroll was closed: the road quest starts, with the ingredients for three trail snacks. */
    fun startRoad(ctx: Context) {
        if (flag(ctx, "road")) return
        val kit = listOf("acorn", "moss", "pebble").mapNotNull { Loot.byId(it) }
        Loot.add(ctx, List(SNACKS) { kit }.flatten(), announce = false)
        setFlag(ctx, "road")
    }

    /** One tutorial snack made: right away, and not counted in the day's three. False when it can't be made. */
    fun brewSnack(ctx: Context): Boolean {
        val r = com.littlewitch.gogo.Craft.byId("trailSnack") ?: return false
        if (com.littlewitch.gogo.Craft.missing(ctx, r).isNotEmpty()) return false
        Loot.take(ctx, r.ingredients)
        com.littlewitch.gogo.Craft.addToShelf(ctx, r)
        prefs(ctx).edit().putInt("snacksMade", snacksMade(ctx) + 1).apply()
        return true
    }

    /**
     * Gogo eats one tutorial snack and walks a stretch of the ley line: the steps are shared out so the third snack
     * leaves her [LEG] steps short of Mouhtsue (Raphael, 2026-12-11: snacks help, but Trails are mostly walked).
     * Returns the steps she walked, or 0 when there was no snack.
     */
    fun eatSnack(ctx: Context): Long {
        val r = com.littlewitch.gogo.Craft.byId("trailSnack") ?: return 0
        if (!com.littlewitch.gogo.Craft.takeFromShelf(ctx, r)) return 0
        // 500 real game steps each (Raphael, 2026-12-11): after the tutorial they show up as today's first chests.
        GogoLog.addSteps(ctx, SNACK_STEPS)
        prefs(ctx).edit().putInt("snacksEaten", snacksEaten(ctx) + 1).apply()
        return SNACK_STEPS
    }
    const val SNACK_STEPS = 500L

    /** The last stretch to Mouhtsue after the snacks: about 20 seconds of walking, or 8 shakes (Raphael, 2026-12-11). */
    const val LEG = 30L
    /** Steps one shake gives on the last stretch: 8 shakes reach Mouhtsue. */
    const val SHAKE_STEPS = 4L
    /** The window about the last stretch has been read: from now on steps, shakes and Explore count. */
    fun legRead(ctx: Context) = flag(ctx, "legRead")
    /** Steps the player gave to the last stretch, kept if the app is closed in the middle. */
    fun legSteps(ctx: Context) = prefs(ctx).getLong("leg", 0)
    fun setLeg(ctx: Context, n: Long) = prefs(ctx).edit().putLong("leg", n.coerceAtMost(LEG)).apply()
    /**
     * The last stretch is walked: its steps count as game steps, the ley line reaches Mouhtsue (topped up with ley
     * points, since 1,530 steps are fewer than the line needs), Mouhtsue opens, and the tutorial is over.
     */
    fun finishLeg(ctx: Context) {
        if (!flag(ctx, "legPaid")) { GogoLog.addSteps(ctx, LEG); setFlag(ctx, "legPaid") }
        setLeg(ctx, LEG)
        val toGo = Atlas.pointsToNext(ctx, GogoLog.explorerPoints(ctx)) ?: 0L
        if (toGo > 0) GogoLog.addLeyPoints(ctx, toGo)
        if (!Atlas.isOpen(ctx, Atlas.FOREST)) Atlas.forceOpenNext(ctx)
        setFlag(ctx, "mArrived"); setFlag(ctx, "mDone")
    }

    // ---- After the tutorial: the chest lesson (Raphael, 2026-12-11). The snack steps earned today's first chests;
    // a window by the Steps button sends the player there, and they open each chest by tapping it.
    fun chestLessonDone(ctx: Context) = flag(ctx, "chestsTaught")
    fun endChestLesson(ctx: Context) { setFlag(ctx, "chestsTaught"); seeFirst(ctx, "steps") }
    const val CHEST_HINT = "chests"
    fun chestHint(ctx: Context, waiting: Int): Hint? =
        if (!done(ctx) || chestLessonDone(ctx) || waiting <= 0) null
        else Hint("steps", "Your steps have earned chests! The 1,530 steps Gogo walked to Mouhtsue passed the 500, 1,000 and 1,500 marks, and each mark gives a chest. Chests hold red crystals.",
            "Open Steps and tap each chest to open it.", ok = "Open Steps", side = true, first = CHEST_HINT, modal = true)

    /** How long a tutorial search takes: 2 seconds in the Atelier, half a minute in the other Scenes. */
    fun searchMs(p: Place): Long = if (p == Places.ATELIER) 2_000L else 30_000L
    /** How long the tutorial's purification takes, with its bar on screen. */
    const val PURIFY_MS = 12_000L

    /** The purification is over: the crystal turns turquoise, gives its magic to the Scene, and the Scene is clean. */
    fun cleanWithCrystal(ctx: Context, p: Place) {
        if (GogoLog.purifyNow(ctx, 1) > 0) GogoLog.spendTurquoise(ctx, 1)
        else Chapter.onPurified(ctx, 1).forEach { GogoLog.log(ctx, it) }
        if (p == MOUHTSUE_FIRST) {
            // In Mouhtsue the crystal had grown over the way to the next Scene: purified, the way opens.
            val next = Atlas.nextLocked(ctx, Atlas.FOREST)
            next?.let { Atlas.openScene(ctx, it) }
            setFlag(ctx, "mDone")
            // A save that collected the old reward (build 108) has nothing held: the tutorial simply ends here.
            if (flag(ctx, "rewarded")) prefs(ctx).edit().putBoolean("done", true).apply()
            GogoLog.log(ctx, LogEntry(GameClock.now(), Kind.CHEST, "The way is open",
                "Gogo purified the red crystal that had grown over the way out of ${p.inText}." + (next?.let { " The way to ${it.inText} is open." } ?: "")))
            return
        }
        Mend.setStage(ctx, p, if (p == Places.TEA_GARDEN) 1 else Mend.STAGES)
        GogoLog.log(ctx, LogEntry(GameClock.now(), Kind.CHEST, "${p.name} is clean",
            "Gogo purified the red crystal she found in ${p.inText}. As it turned turquoise, the magic it had held flowed back into the place, and ${p.inText} was clean again."))
    }

    /** No Trail walks during the tutorial: she travels by the map, and the snacks carry her to Mouhtsue. */
    fun holdsTrail(ctx: Context) = !done(ctx)

    /** The player stays in Kamouhnarimon until every Scene there is clean (the map offers nothing else). */
    fun kamonLocked(ctx: Context) = !done(ctx) && !homeClean(ctx)

    /** While Kamouhnarimon still has locked Scenes, she waits for the player to take her there by the map. */
    fun holdsTeleport(ctx: Context) = !done(ctx) && !homeOpen(ctx)

    /** The quest card shows the tutorial's quests until it is over. */
    fun questActive(ctx: Context) = !done(ctx)

    /** The Map opens on Mouhtsue for the first Trail, once Kamouhnarimon is clean. */
    fun wantsMouhtsue(ctx: Context) = !done(ctx) && homeClean(ctx)

    /** Before that, it opens on Kamouhnarimon, where the tutorial's Scenes are. */
    fun wantsHome(ctx: Context) = !done(ctx) && !homeClean(ctx)

    /** Gogo's bubbles wait while the tutorial window is up, so the player can read it (Raphael, 2026-12-09). */
    // Lifted with the reward, like everything else the tutorial holds (the first Trail's guidance has its own window).
    fun quiet(ctx: Context) = paused(ctx)

    // ---- While the tutorial runs, the normal game is off (Raphael, 2026-12-11: "The tutorial is the tutorial"): steps,
    // Focus time, idle steps and the ley lines don't count, and nothing is saved up or paid out at the end. Finds,
    // chests, level-ups, research purifications, new Locations, Pouic, story beats, check-ins, the daily note and the
    // menus' red dots wait for the normal game. Only the tutorial's own crystals and trail snacks count.

    /** The normal game waits: the tutorial runs, and its reward hasn't been collected yet. */
    fun paused(ctx: Context) = !done(ctx) && !flag(ctx, "rewarded")

    /** Kamouhnarimon is clean: the "Quest complete" scroll and its reward are waiting. */
    fun rewardDue(ctx: Context) = paused(ctx) && flag(ctx, "mDone")

    /** The tutorial ends and the normal game starts. Nothing was saved up, so nothing is paid out. */
    @Synchronized
    fun collectReward(ctx: Context) {
        prefs(ctx).edit().remove("held").putBoolean("f_rewarded", true).putBoolean("done", true).apply()
        GogoLog.settleTutorial(ctx)
    }

    /** The quest scroll's label when every Scene of Kamouhnarimon is clean; the road quest starts from it. */
    const val QUEST_DONE = "Quest complete"
    /** The quest scroll's label at the end of the tutorial (Mouhtsue's first Scene opened): it holds the reward. */
    const val TUT_DONE = "Tutorial complete"

    /** One line of the tutorial quest. */
    data class Goal(val done: Boolean, val text: String)

    fun goals(ctx: Context): List<Goal> =
        listOf(Goal(found(ctx, Places.ATELIER), "Find the red crystal in the Atelier")) +
            CLEANED.flatMap { p -> listOf(Goal(found(ctx, p), "Find the red crystal in ${p.inText}"), Goal(clean(ctx, p), "Purify it to clean ${p.inText}")) }

    /** The step toast: "✓ Find the red crystal in the Atelier · 1 of 7". */
    fun roadGoals(ctx: Context): List<Goal> {
        val m = MOUHTSUE_FIRST
        return listOf(
            Goal(snacksMade(ctx) >= SNACKS, "Make 3 trail snacks in Craft (${snacksMade(ctx).coerceAtMost(SNACKS)} of $SNACKS)"),
            Goal(snacksEaten(ctx) >= SNACKS, "Give Gogo the 3 snacks (${snacksEaten(ctx).coerceAtMost(SNACKS)} of $SNACKS)"),
            Goal(flag(ctx, "mDone"), "Walk or shake the last steps to Mouhtsue"),
        )
    }

    fun stepToast(ctx: Context, g: Goal): String {
        val gs = if (flag(ctx, "road")) roadGoals(ctx) else goals(ctx)
        return "✓ ${g.text} · ${gs.count { it.done }} of ${gs.size}"
    }

    fun flag(ctx: Context, f: String) = prefs(ctx).getBoolean("f_$f", false)
    fun setFlag(ctx: Context, f: String) = prefs(ctx).edit().putBoolean("f_$f", true).apply()

    /** One step on screen: where the finger points (a [target] id, or none), Gogo's words, and the instruction. */
    data class Hint(val target: String?, val words: String, val action: String = "", val ok: String? = null,
                    /** Point at this fraction of the target's width (the Focus and Explore halves of the switch). */
                    val atX: Float = 0.5f,
                    /** Point from the left, at the middle of the target (the map's Scene tiles sit one above another). */
                    val side: Boolean = false,
                    /** The mode this step teaches: a label on top, and the core line under the text. */
                    val mode: Mode? = null,
                    /** What the mode does, under the instruction. */
                    val explain: String = "",
                    /** A first-time hint: its id, marked seen by "Got it" or by opening its menu. */
                    val first: String? = null,
                    /** An explanation that locks the game behind it until its button is pressed (Raphael, 2026-12-11). */
                    val modal: Boolean = false,
                    /** Draw the two Locations joined by a ley line at the top of the window. */
                    val diagram: Boolean = false)

    // ---- First-time hints (Raphael, 2026-12-10): once each, after the tutorial, the first time something new waits
    // in a menu. The finger points at the menu, and the window says what is in it.
    fun seenFirst(ctx: Context, id: String) = prefs(ctx).getBoolean("fh_$id", false)
    fun seeFirst(ctx: Context, id: String) { if (!seenFirst(ctx, id)) prefs(ctx).edit().putBoolean("fh_$id", true).apply() }

    /** Ids of the first-time hints the Grimoire answers: chapter pages, and one per kind of discovery. */
    fun grimIds(story: Boolean, kinds: Collection<DKind>): List<String> = (if (story) listOf("story") else emptyList()) + kinds.map { "d_${it.name}" }

    /**
     * Every kind of content gets its hint once ever (Raphael, 2026-12-10): the first item, chapter page, spell, lore
     * page, postcard, recipe, brew, and so on. [target] is the menu the finger points at; its id is the hint's id.
     */
    fun firstHint(ctx: Context, inv: Boolean, story: Boolean, kinds: Collection<DKind>, craft: Boolean, steps: Boolean, log: Boolean): Hint? {
        if (!done(ctx)) return null
        fun h(target: String, id: String, words: String) = Hint(target, words, "Tap it to look.", ok = "Got it", side = true, first = id)
        val kind = kinds.firstOrNull { !seenFirst(ctx, "d_${it.name}") }
        return when {
            Companions.newIds(ctx).isNotEmpty() && Companions.pending(ctx) == null && !seenFirst(ctx, "comp") -> h("inv", "comp",
                "A companion has joined Gogo. Every companion you meet is kept in the Inventory, under the crystals.")
            inv && !seenFirst(ctx, "inv") -> h("inv", "inv", "Gogo found something new. Everything she finds goes in the Inventory, with a red dot until you look at it.")
            story && !seenFirst(ctx, "story") -> h("grim", "story", "A new page of the story is written. You can read the whole story again in the Grimoire, under Story.")
            kind != null -> h("grim", "d_${kind.name}", "Gogo has her first ${kind.label.lowercase()}. ${kind.plural} are kept in the Grimoire.")
            craft && !seenFirst(ctx, "craft") -> h("craft", "craft", "Something is ready in Craft. Finished brews wait on the shelf until you use them.")
            steps && !seenFirst(ctx, "steps") -> h("steps", "steps", "Your steps today, and the chests they earn, are in Steps.")
            log && !seenFirst(ctx, "log") -> h("log", "log", "Everything Gogo does is written in the Log: walks, finds, chests and research.")
            else -> null
        }
    }

    /**
     * The home pin (Raphael, 2026-12-11): the first time the map shows a Location card after the tutorial, a locking
     * window explains the emerald on the Scene tiles. The emerald is hidden during the tutorial, so this is the first
     * time the player sees it.
     */
    const val PIN_HINT = "pin"
    fun pinHint(ctx: Context): Hint? =
        if (!done(ctx) || seenFirst(ctx, PIN_HINT)) null
        else Hint(PIN_HINT, "Each Scene on the map has an emerald in its corner. Tap it to make that Scene Gogo's home base. " +
            "After every walk or Trail, Gogo teleports back to the Scene with the lit emerald. " +
            "With no emerald lit, she picks a quiet Scene to rest in by herself. Tap the lit emerald again to switch it off.",
            ok = "Got it", first = PIN_HINT, modal = true)

    // The Focus/Explore switch is the core of the game (Raphael, 2026-12-10): every step that uses it says what the
    // mode does, where you are, and the same core line, the way cozy games repeat their one main rule.
    private const val EXPLORE_DOES = "In Explore, Gogo searches the place she is in and finds things for you: red crystals, ingredients, and the ways to new places. Your steps count, and so does time with the app open in Explore."
    private const val FOCUS_DOES = "In Focus, Gogo studies and purifies the red crystals that Explore found. Time with the app open in Focus is her study time."
    const val CORE = "Explore finds. Focus purifies. Switching between the two is how you play."
    private fun you(p: Place) = if (p == Places.ATELIER) "You're in the Atelier, Gogo's home." else "You're in ${short(p)}."
    private fun around(p: Place) = if (p == Places.TEA_GARDEN) "the garden" else "the room"

    private fun short(p: Place) = p.name.replaceFirst("The ", "the ")

    fun hint(ctx: Context, place: Place, mode: Mode, outing: Boolean, mapOpen: Boolean, searching: Boolean,
             purifying: Boolean = false): Hint? {
        if (!Chapter.done(ctx, "1")) return null
        val st = step(ctx) ?: return null
        fun goTo(p: Place, why: String): Hint =
            if (mapOpen) Hint("scene:${p.id}", why, "Tap ${short(p)} to go there.", side = true)
            else Hint("map", why, "Open the map.")
        return when (st) {
            is Step.Search -> {
                val p = st.at
                if (place != p) return goTo(p, if (p == MOUHTSUE_FIRST) "Gogo reached Mouhtsue. Its first place is ${short(p)}. Teleport her there through its Magic Circle."
                    else "The way to ${short(p)} is open. Let's go and look.")
                if (mapOpen) return null
                if (mode != Mode.EXPLORE) return Hint("mode",
                    if (p == MOUHTSUE_FIRST) "${you(p)} Red crystal grows thick in Mouhtsue, and one has grown over the way to the next place."
                    else "${you(p)} A red crystal is hidden somewhere ${if (p == Places.ATELIER) "in this room" else "here"}.",
                    "Press Explore.", atX = 0.75f, mode = Mode.EXPLORE, explain = EXPLORE_DOES)
                // Never ask for a mode that is already on (Raphael, 2026-12-10): Explore is still on from the last
                // search, so she starts this one by herself, and the window says so.
                return Hint(null, "${you(p)} Explore is on, so Gogo is already searching for its red crystal. The bar above the switch shows how close she is.",
                    mode = Mode.EXPLORE, explain = EXPLORE_DOES)
            }
            is Step.Purify -> {
                val p = st.at
                if (place != p) return goTo(p, "The red crystal from ${short(p)} is still in my bag. Let's go back there and purify it.")
                if (mapOpen) return null
                if (mode != Mode.FOCUS) return Hint("mode",
                    if (p == Places.CAVE) "Gogo found the red crystal of the Glowing Cave. A red crystal holds magic it took from the place where it grew. When Gogo purifies it, it turns turquoise and the magic flows back out. Purify this one here, and it will clean the cave."
                    else if (p == MOUHTSUE_FIRST) "Gogo found the red crystal that had grown over the way out of ${short(p)}. Purify it here, and the way to the next place opens. That is how you open new places from now on."
                    else "Gogo found the red crystal of ${short(p)}. Purify it here, and ${short(p)} will be clean again.",
                    "Press Focus.", atX = 0.25f, mode = Mode.FOCUS, explain = FOCUS_DOES)
                return Hint(null, if (p == MOUHTSUE_FIRST) "${you(p)} Focus is on, so Gogo is purifying the red crystal. Watch the bar above the switch."
                    else "${you(p)} Focus is on, so Gogo is purifying its red crystal. Watch the bar above the switch, and ${around(p)} around the Magic Circle.",
                    mode = Mode.FOCUS, explain = FOCUS_DOES)
            }
            // The road to Mouhtsue: the Craft window has its own note while it is open (CraftPanel's tutorial line).
            Step.Craft -> if (mapOpen) null else Hint("craft", "Mouhtsue is two valleys away, and it is still in the fog. Gogo needs food for the road. There are ingredients for three trail snacks in her bag.",
                "Open Craft and make 3 trail snacks.",
                explain = "Crafting turns what Explore finds into teas, potions and snacks. Later, a brew bubbles while Gogo is in Focus. For this lesson, each snack is ready at once.")
            Step.LastLeg -> if (mapOpen || legRead(ctx)) null else Hint(null,
                "Gogo walks from one Location to the next along a ley line. The snacks carried her 1,500 steps toward Mouhtsue. She has $LEG steps left to go.",
                "Shake your phone or walk with it to bring her there.",
                ok = "Let's go!", modal = true, diagram = true,
                explain = "Snacks help on the way, but most of a ley line is walked. Every step you take with your phone moves her on. If you can't walk, shake the phone: each shake is a few steps. In Explore, she also walks on by herself, slowly.")
            Step.Eat -> if (mapOpen) null else Hint("craft", "The snacks are on the shelf. Each one carries Gogo a stretch of the ley line toward Mouhtsue.",
                "Open Craft and give her the snacks: tap Use on the shelf.")
        }
    }

    /** The line at the top of the Craft window during the crafting lesson, or null. */
    fun craftNote(ctx: Context): String? = when (step(ctx)) {
        Step.Craft -> "Tap Brew on the trail snack. Make three (${snacksMade(ctx)} of $SNACKS so far). For this lesson each one is ready at once."
        Step.Eat -> "Now give Gogo the snacks: tap Use on the shelf (${snacksEaten(ctx)} of $SNACKS eaten). Each one carries her a stretch of the ley line toward Mouhtsue."
        Step.LastLeg -> "Gogo has $LEG steps left to Mouhtsue. Close Craft to see how to finish the way."
        is Step.Search -> if (!flag(ctx, "mArrived")) "Mouhtsue is open! Close Craft and open the map to go there." else null
        else -> null
    }
}

/** Where each tutorial target is on screen, in root pixels. */
object TutorialTargets {
    val rects = mutableStateMapOf<String, Rect>()
}

/** Marks this element as a tutorial target: the finger can point at it while it is on screen. */
fun Modifier.tutorialTarget(id: String): Modifier = composed {
    DisposableEffect(id) { onDispose { TutorialTargets.rects.remove(id) } }
    onGloballyPositioned { TutorialTargets.rects[id] = it.boundsInRoot() }
}

/**
 * The finger and the context window. The finger bobs toward its target (6 px, about once a second, as in pixel RPGs)
 * and sits beside it, never on it. The window is a small worn scroll near the top of the screen.
 */
@Composable
fun TutorialOverlay(hint: Tutorial.Hint, gogoX: Float? = null, onMap: Boolean = false,
                    page: Int = 0, onPage: (Int) -> Unit = {}, onOk: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val s0 = System.nanoTime(); while (true) withFrameNanos { t = (it - s0) / 1e9f } }
    val density = LocalDensity.current
    // A locking explanation: a dark veil takes every tap, and Back does nothing, until its button is pressed.
    if (hint.modal) {
        androidx.activity.compose.BackHandler(enabled = true) {}
        Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.45f))
            .clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {})
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenH = with(density) { maxHeight.toPx() }
        val screenW = with(density) { maxWidth.toPx() }
        // Where the window goes (Raphael, 2026-12-10, his Tea Garden screenshot is the model): on the right, ending just
        // before the menu buttons, in every Scene and on the Trail. If Gogo stands too far right, it slides over the
        // menu (not needed during the tutorial) rather than over her. On the map it goes on the left, under the title,
        // clear of the Location card on the right.
        val dp = with(density) { 1.dp.toPx() }
        val menuLeft = TutorialTargets.rects["menu"]?.left ?: (screenW - 96 * dp)
        // A first-time hint points at a menu button from its left: the window keeps clear of the finger.
        val gap = if (hint.first != null) 52 * dp else 6 * dp
        val minLeft = (gogoX ?: 0f) + 60 * dp // clear of her hair and hat
        // Narrower (down to 250 dp) before it slides over the menu, for big interface or display sizes.
        val w = (menuLeft - gap - minLeft).coerceIn(240 * dp, 300 * dp)
        // On the map, with a Location card open: a compact window in the free space above the card, between its left
        // edge and the close button, so the map on the left stays clear (Raphael, 2026-12-11). It sits just above the
        // card, and never higher than the top of the screen.
        val card = TutorialTargets.rects["loccard"]
        var winH by remember { androidx.compose.runtime.mutableIntStateOf(0) }
        val compact = onMap && card != null
        val winMod = if (compact) {
            val closeLeft = TutorialTargets.rects["mapclose"]?.left ?: (screenW - 64 * dp)
            val ww = (closeLeft - 10 * dp - card!!.left).coerceIn(240 * dp, 440 * dp)
            val x = (closeLeft - 10 * dp - ww).coerceAtLeast(8 * dp)
            val y = (card.top - 8 * dp - winH).coerceAtLeast(8 * dp)
            Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }.width(with(density) { ww.toDp() })
                .onGloballyPositioned { winH = it.size.height }
        } else if (onMap) Modifier.offset { IntOffset((16 * dp).roundToInt(), (96 * dp).roundToInt()) }.width(300.dp)
        else if (hint.first == null) {
            // Small windows sit top left, under the Open map and Quest tabs and under the mending card when there is one
            // (Raphael, 2026-12-10). If the finger points at something up there, the window moves to its right instead.
            val tabs = TutorialTargets.rects["map"]?.bottom ?: (100 * dp)
            val under = maxOf(tabs, TutorialTargets.rects["mend"]?.bottom ?: 0f) + 10 * dp
            val tr = hint.target?.let { TutorialTargets.rects[it] }
            val upLeft = tr != null && tr.top < under + 40 * dp && tr.left < 16 * dp + 280 * dp
            val x = if (upLeft) tr!!.right + 56 * dp else 16 * dp
            val y = if (upLeft) 64 * dp else under
            Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }.width(280.dp)
        } else {
            val right = maxOf(menuLeft - gap, minLeft + w).coerceAtMost(screenW - 8 * dp)
            Modifier.offset { IntOffset((right - w).roundToInt(), (64 * dp).roundToInt()) }.width(with(density) { w.toDp() })
        }
        // A clean parchment card in a dark frame with a gold inner line, like the plaque and the HUD tabs
        // (Raphael, 2026-12-10: the torn pale edge didn't line up and had no contrast).
        Box(winMod.tutorialTarget("tutwin").clip(RoundedCornerShape(14.dp)).background(HudBrown)
            .padding(3.dp).clip(RoundedCornerShape(11.dp)).background(androidx.compose.ui.graphics.Color(0xFFF6EAD0))
            .border(1.5.dp, androidx.compose.ui.graphics.Color(0xFFC9963A), RoundedCornerShape(11.dp))) {
            // Small pages of one or two sentences, with Next; a tap on the window also turns the page, Back goes back
            // (Raphael, 2026-12-10: no big blocks of text, key words in bold). The page lives in the game screen: until
            // the last page is reached, the step's search or purification waits (Raphael, 2026-12-11).
            val pages = remember(hint) { tutorialPages(hint) }
            val last = page >= pages.lastIndex
            androidx.activity.compose.BackHandler(enabled = page > 0) { onPage(page - 1) }
            val fs = if (compact) 15.sp else 17.sp
            val lh = if (compact) 18.sp else 20.sp
            Column(Modifier.clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {
                    if (!last) onPage(page + 1)
                }.padding(horizontal = if (compact) 14.dp else 18.dp, vertical = if (compact) 7.dp else 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(hint.mode?.let { (if (it == Mode.EXPLORE) "EXPLORE" else "FOCUS") + " · THE CORE OF THE GAME" } ?: "",
                        color = Parch.Ink.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    if (pages.size > 1) Text("${page + 1} / ${pages.size}", color = Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                    // Skip to the last page (the instruction stays there), for players who know it already.
                    if (!last) Text("Skip", color = Parch.Title, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 10.dp).clip(RoundedCornerShape(6.dp))
                            .clickable { onPage(pages.lastIndex) }.padding(horizontal = 6.dp, vertical = 4.dp))
                }
                Spacer(Modifier.height(4.dp))
                if (hint.diagram) { LeyDiagram(); Spacer(Modifier.height(4.dp)) }
                val pg = pages[page]
                Text(keyWords(pg.text), color = if (pg.core) Parch.Title else Parch.Ink, fontFamily = Cormorant,
                    fontWeight = if (pg.core) FontWeight.SemiBold else FontWeight.Normal,
                    fontStyle = if (pg.core) androidx.compose.ui.text.font.FontStyle.Italic else null,
                    fontSize = fs, lineHeight = lh,
                    textAlign = if (pg.core) androidx.compose.ui.text.style.TextAlign.Center else null,
                    modifier = Modifier.fillMaxWidth())
                if (last && hint.action.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(hint.action, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = fs)
                }
                if (!last) {
                    Spacer(Modifier.height(6.dp))
                    ScrollButton("Next", main = true) { onPage(page + 1) }
                } else hint.ok?.let { label ->
                    Spacer(Modifier.height(6.dp))
                    ScrollButton(label, main = true, onClick = onOk)
                }
            }
        }
        // The finger: above a target in the lower half of the screen (pointing down), below one in the upper half.
        val r = hint.target?.let { TutorialTargets.rects[it] }
        if (r != null && hint.side) {
            // From the side, at the middle of the target: it covers neither its picture nor its name. From the left
            // by default; a target in the right half with room beside it is pointed at from the right, so in the
            // map's two columns of Scene tiles the finger never sits on the left-hand tile (Raphael's screenshot,
            // 2026-12-11: "Tap the Tea Garden" with the finger on the Observatory).
            val bob = with(density) { 6.dp.toPx() } * sin(t * 2f * PI.toFloat())
            val size = with(density) { 40.dp.toPx() }
            val fromRight = r.center.x > screenW / 2 && screenW - r.right >= size * 0.6f
            Text(if (fromRight) "👈" else "👉", fontSize = 32.sp, modifier = Modifier.offset {
                IntOffset((if (fromRight) minOf(r.right + 2f + bob, screenW - size) else r.left - size - 2f - bob).roundToInt(),
                    (r.center.y - size / 2).roundToInt()) })
        } else if (r != null) {
            val below = r.center.y < screenH / 2
            val bob = with(density) { 6.dp.toPx() } * sin(t * 2f * PI.toFloat())
            val size = with(density) { 40.dp.toPx() }
            val x = r.left + r.width * hint.atX - size / 2
            val y = if (below) r.bottom + 2f + bob else r.top - size - 2f - bob
            Text(if (below) "👆" else "👇", fontSize = 32.sp,
                modifier = Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) })
        }
    }
}

/** The tutorial quest, in the quest card until every Scene of Kamouhnarimon is clean. */
@Composable
fun TutorialQuest(ctx: Context) {
    Text("Clean up Kamouhnarimon", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    Spacer(Modifier.height(4.dp))
    Text(keyWords("Each place here hides one red crystal. Explore finds it and opens the way to the next place. Focus purifies it, and that cleans the place. The Trails open once every place is clean."),
        color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp)
    GoalsHeading("Steps")
    QuestGoals(ctx)
}

/**
 * The goals as a small table (Raphael, 2026-12-11: the old rows overflowed, one word per line): the place, then a
 * mark under "Crystal found" and one under "Purified". The step names are said once, in the header, so the rows stay
 * short at any screen width and font size; only a long place name can wrap.
 */
@Composable
private fun QuestGoals(ctx: Context) {
    val col = 72.dp
    @Composable fun head(text: String) = Text(text.uppercase(), color = Parch.Ink.copy(alpha = 0.6f), fontSize = 10.sp,
        letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold, lineHeight = 12.sp,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.width(col))
    @Composable fun cell(done: Boolean?) = Box(Modifier.width(col), contentAlignment = Alignment.Center) {
        if (done == null) Text("–", color = Parch.Ink.copy(alpha = 0.35f), fontSize = 14.sp) else DoneMark(done)
    }
    @Composable fun line(p: Place, purify: Boolean) {
        val found = Tutorial.found(ctx, p)
        val clean = !purify || Tutorial.clean(ctx, p)
        androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(p.name.removePrefix("The "), color = if (found && clean) Parch.Title.copy(alpha = 0.6f) else Parch.Title,
                fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
            cell(found)
            cell(if (purify) Tutorial.clean(ctx, p) else null)
        }
    }
    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.Bottom) {
        Spacer(Modifier.weight(1f))
        head("Crystal found")
        head("Purified")
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Parch.Ink.copy(alpha = 0.15f)))
    line(Places.ATELIER, false)
    Tutorial.CLEANED.forEach { line(it, true) }
}

/** A small heading over a list of goals. */
@Composable
private fun GoalsHeading(text: String) {
    Text(text, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
}

/** "Quest complete": the reward for the tutorial (the normal game waited until now), then the goals, all done. */
@Composable
fun TutorialQuestDone(ctx: Context) {
    Text("The way into Mouhtsue is open", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    Spacer(Modifier.height(4.dp))
    Text("The real journey starts now", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    val parts = buildList {
        add("From now on, your steps and your Focus time count: they raise Gogo's levels, grow the ley lines and fill her bag.")
        add("The 3 trail snacks and the last 30 steps add up to 1,530 steps, and they count as steps you walked today. They have earned today's first chests. The next window shows you how to open them.")
        add("From now on, Focus and Explore are yours to use as you like. The Trails are open, and Mouhtsue has more places to open.")
        add("If you forget how something works, the \"?\" button beside the Focus and Explore switch explains it.")
    }
    parts.forEach { Text(keyWords("· $it"), color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp) }
    GoalsHeading("What you did")
    RoadGoals(ctx)
}

/** The road quest's goals, one line each. */
@Composable
private fun RoadGoals(ctx: Context) {
    Tutorial.roadGoals(ctx).forEach { g -> QuestStep(g.done, g.text) }
}

/** The second tutorial quest, in the quest scroll: three trail snacks, then the last steps to Mouhtsue. */
@Composable
fun TutorialRoad(ctx: Context) {
    Text("The road to Mouhtsue", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    Spacer(Modifier.height(4.dp))
    Text(keyWords(ROAD_TEXT), color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp)
    GoalsHeading("Steps")
    RoadGoals(ctx)
}

// Matches the flow since 2026-12-11: snacks, then walk or shake the last stretch; arriving ends the tutorial.
private const val ROAD_TEXT = "Mouhtsue is a forest town two valleys away, and it is still hidden in the fog. Gogo needs food for the road. Make three trail snacks in Craft and give them to Gogo. Each snack carries her 500 steps along the ley line. Then walk with your phone, or shake it, to bring her the rest of the way. When she reaches Mouhtsue, the tutorial is over."

/** "Quest complete" for Kamouhnarimon: the next quest first, which starts when this closes, then the goals, all done. */
@Composable
fun TutorialKamonDone(ctx: Context) {
    Text("Kamouhnarimon is clean", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    Spacer(Modifier.height(6.dp))
    Text("Next quest: The road to Mouhtsue", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Text(keyWords(ROAD_TEXT), color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp)
    Text("At the end of this road, your first chests are waiting.", color = Parch.Ink.copy(alpha = 0.75f), fontFamily = Cormorant,
        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 15.sp)
    GoalsHeading("What you did in Kamouhnarimon")
    QuestGoals(ctx)
}

/**
 * How steps and ley lines work (Raphael, 2026-12-10): four pages, read in order, that can't be skipped. Shown when the
 * road to Mouhtsue starts; the game waits until the last page is read.
 */
val WALK_LESSON: List<Pair<String, String>> = listOf(
    "How Gogo travels" to
        "Places on the map are joined by ley lines. To reach a new place, Gogo has to grow the ley line all the way there, and steps are what make it grow. On a Trail, the bar at the top shows how far the line has got. Tap it to see how many steps are left.",
    "Walking with your phone" to
        "Your own steps are the fastest way. Every step you take with your phone counts for Gogo, and a quarter more on top. When the game feels you walking, it switches to Explore by itself, and Gogo walks with you. When you stop, she walks on for 2 or 3 minutes, then goes back to Focus.",
    "Where your steps come from" to
        "The game counts your steps with your phone's own step counter. For that it needs the Physical activity permission. If you also allow Health Connect (where Samsung Health and Google Fit keep your steps), Gogo also gets the steps you walked while the game was closed, each on the right day. The game reads your step count and nothing else. Without the step permission, real walking doesn't count, but everything else still works.",
    "When you aren't walking" to
        "Explore keeps Gogo moving while the phone is still: about 67 steps a minute while the game is open, up to 6,000 a day. Focus grows the ley line too, more slowly: each minute of research adds 15 steps, up to 2 hours a day. Trail snacks from Craft give Explore 500 more steps for the day. Now, let's make Gogo some snacks for the road.",
)

/** One page of the lesson, in the story window's style, with Next (and no way to close it before the end). */
@Composable
fun WalkLesson(page: Int, onNext: () -> Unit) {
    val (title, text) = WALK_LESSON[page]
    Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f))
        .clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {},
        contentAlignment = Alignment.Center) {
        ScrollWindow(Modifier.width(520.dp).height(300.dp), padH = 20.dp, padV = 18.dp) {
            Text("THE LEY LINES · ${page + 1} OF ${WALK_LESSON.size}", color = Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp,
                letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(4.dp))
            Text(title, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text(text, color = Parch.Ink, fontFamily = Cormorant, fontSize = 17.sp, lineHeight = 21.sp,
                modifier = Modifier.weight(1f))
            androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                ScrollButton(if (page + 1 < WALK_LESSON.size) "Next" else "I understand", main = true, onClick = onNext)
            }
        }
    }
}

/** One small page of a tutorial window. [core] is the italic core-of-the-game line. */
class TutPage(val text: String, val core: Boolean = false)

/** Splits a hint into pages of one or two short sentences: what to do, what the mode does, then the core line. */
fun tutorialPages(h: Tutorial.Hint): List<TutPage> {
    fun chunks(t: String): List<String> {
        val sentences = t.trim().split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        val out = mutableListOf<String>()
        for (sn in sentences) {
            val cur = out.lastOrNull()
            if (cur != null && cur.length + sn.length < 120 && !cur.contains(". ")) out[out.lastIndex] = "$cur $sn" else out += sn
        }
        return out
    }
    val pages = chunks(h.words).map { TutPage(it) } + chunks(h.explain).map { TutPage(it) }
    return (if (h.mode != null) pages + TutPage(Tutorial.CORE, core = true) else pages).ifEmpty { listOf(TutPage("")) }
}



/** Two Locations joined by a ley line, with Gogo's head on it: the last stretch to Mouhtsue (Raphael, 2026-12-11). */
@Composable
private fun LeyDiagram() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val head = remember { SpriteBank.frames(ctx, Anim.IDLE).firstOrNull() }
    val tm = androidx.compose.ui.text.rememberTextMeasurer()
    val ink = Parch.Ink
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(62.dp)) {
        val y = size.height * 0.38f
        val r = 13.dp.toPx()
        val a = androidx.compose.ui.geometry.Offset(r + 16.dp.toPx(), y)
        val b = androidx.compose.ui.geometry.Offset(size.width - r - 16.dp.toPx(), y)
        val gold = androidx.compose.ui.graphics.Color(0xFFE2B55A)
        val green = androidx.compose.ui.graphics.Color(0xFF7CF07A)
        // The line: thin bright green on a black edge, as on the map; dashed past Gogo, where she hasn't walked yet.
        val mid = androidx.compose.ui.geometry.Offset(a.x + (b.x - a.x) * 0.82f, y)
        drawLine(androidx.compose.ui.graphics.Color.Black, a, mid, strokeWidth = 6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(green, a, mid, strokeWidth = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(green.copy(alpha = 0.5f), mid, b, strokeWidth = 2.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())))
        listOf(a to "Kamouhnarimon", b to "Mouhtsue").forEach { (c, name) ->
            drawCircle(androidx.compose.ui.graphics.Color(0xFF3B2A20), r, c)
            drawCircle(gold, r, c, style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
            val t = tm.measure(name, androidx.compose.ui.text.TextStyle(color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold))
            drawText(t, topLeft = androidx.compose.ui.geometry.Offset((c.x - t.size.width / 2f).coerceIn(0f, size.width - t.size.width), c.y + r + 3.dp.toPx()))
        }
        val hr = 11.dp.toPx()
        drawCircle(androidx.compose.ui.graphics.Color(0xFF2A1A2E), hr, mid)
        if (head != null) clipPath(androidx.compose.ui.graphics.Path().apply { addOval(androidx.compose.ui.geometry.Rect(mid, hr)) }) {
            drawImage(head, IntOffset(80, 10), androidx.compose.ui.unit.IntSize(380, 380),
                IntOffset((mid.x - hr).roundToInt(), (mid.y - hr).roundToInt()), androidx.compose.ui.unit.IntSize((2 * hr).roundToInt(), (2 * hr).roundToInt()))
        }
        drawCircle(gold, hr, mid, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
    }
}
