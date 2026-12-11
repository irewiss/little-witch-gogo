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
import androidx.compose.foundation.layout.size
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
        Seen.given(ctx, kit)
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
        else Hint("steps", "Your steps earned chests! The first chests come every 500 steps, then further apart. Each chest holds red crystals!",
            "Open Steps and tap each chest.", ok = "Open Steps", side = true, first = CHEST_HINT, modal = true)

    // ---- Focus on a Trail sends Gogo home (Raphael, 2026-12-11): said once, when she has arrived.
    const val FOCUS_HOME_HINT = "focusHome"
    fun focusHomeHint(ctx: Context, due: Boolean, home: Place?): Hint? =
        if (!due || !done(ctx) || seenFirst(ctx, FOCUS_HOME_HINT)) null
        else Hint(null, "Focus brings Gogo home!\nOn a Trail, pressing Focus teleports her back to " +
            (home?.let { "her home Scene, ${it.name.replaceFirst("The ", "the ")}." } ?: "a quiet Scene to study.") +
            "\nPick her home Scene with the emerald on the map.",
            ok = "Got it", first = FOCUS_HOME_HINT, bold = listOf("home Scene", "Gogo"))

    // ---- "Search here" found nothing left (Raphael, 2026-12-11): once, a window says where more red crystals are.
    const val AREA_EMPTY_HINT = "areaEmpty"
    fun areaEmptyHint(ctx: Context, loc: Location?): Hint? =
        if (loc == null || !done(ctx) || seenFirst(ctx, AREA_EMPTY_HINT)) null
        else Hint("map", "No red crystals left in ${loc.name}! Gogo goes on a Trail to find more. To choose where she walks, tap a Location on the map.",
            "Open the map and tap a Location.", ok = "Got it", first = AREA_EMPTY_HINT)

    // ---- After the chest lesson: the Turquoise Infusion lesson (Raphael, 2026-12-11). In Mouhtsue, Gogo spots a
    // recipe lying on the ground. The player brews it in Craft (ready at once, ingredients given), uses it, and its
    // 10 minutes of Focus purify one red crystal on the spot: the Lantern Grove is healed. It teaches that Craft can
    // speed up Focus, and it gives Mouhtsue a clean first Scene before the real loop starts.
    const val INFUSION = "turqInfusion"
    const val INFUSION_HINT = "infusion"
    /** Gogo's line when she spots the recipe. */
    const val INFUSION_LINE = "Oh, what's that lying there?"
    private val GROVE: Place get() = Atlas.FOREST.scenes.first()

    /** The lesson can start: tutorial over, chests opened (or none waiting), Gogo in Mouhtsue, the Grove still wilted. */
    fun infusionDue(ctx: Context, place: Place, chestsWaiting: Int): Boolean =
        done(ctx) && !flag(ctx, "infFound") && (chestLessonDone(ctx) || chestsWaiting <= 0) &&
            Atlas.locationOf(place)?.id == Atlas.FOREST.id && Atlas.isOpen(ctx, Atlas.FOREST) && !Mend.full(ctx, GROVE)
    /** Found and not yet used: the lesson is running. */
    fun infusionOn(ctx: Context) = flag(ctx, "infFound") && !flag(ctx, "infUsed")
    fun infusionMade(ctx: Context) = flag(ctx, "infMade")

    /** The pop-up after Gogo's line: the recipe is found. Locks the game until "Open Craft". */
    fun infusionHint(ctx: Context, place: Place, chestsWaiting: Int): Hint? =
        if (!infusionDue(ctx, place, chestsWaiting) || !flag(ctx, "infSaid")) null
        else Hint("craft", "Gogo found a new Craft recipe: the Turquoise Infusion! It gives Gogo 10 minutes of Focus at once. That is enough to purify one red crystal!",
            "Open Craft and brew the Turquoise Infusion.", ok = "Open Craft", side = true, first = INFUSION_HINT, modal = true)

    /** The recipe is found: Gogo knows it, and the ingredients for one are in the bag. */
    fun findInfusion(ctx: Context) {
        if (flag(ctx, "infFound")) return
        val r = com.littlewitch.gogo.Craft.byId(INFUSION) ?: return
        val kit = r.ingredients.flatMap { (id, n) -> List(n) { Loot.byId(id) } }.filterNotNull()
        Loot.add(ctx, kit, announce = false)
        Seen.given(ctx, kit)
        setFlag(ctx, "infFound")
        GogoLog.log(ctx, LogEntry(GameClock.now(), Kind.CRAFT, "A recipe in the grass",
            "Gogo found a page lying in the grass of the Lantern Grove: a recipe for a Turquoise Infusion, with its leaves tucked in beside it."))
    }

    /** The lesson's brew: ready at once, not counted in the day. */
    fun brewInfusion(ctx: Context): Boolean {
        val r = com.littlewitch.gogo.Craft.byId(INFUSION) ?: return false
        if (com.littlewitch.gogo.Craft.missing(ctx, r).isNotEmpty()) return false
        Loot.take(ctx, r.ingredients)
        com.littlewitch.gogo.Craft.addToShelf(ctx, r)
        setFlag(ctx, "infMade")
        return true
    }

    /** Gogo drinks the lesson's infusion. Makes sure there is a red crystal to purify. False when there was none. */
    fun drinkInfusion(ctx: Context): Boolean {
        val r = com.littlewitch.gogo.Craft.byId(INFUSION) ?: return false
        if (!com.littlewitch.gogo.Craft.takeFromShelf(ctx, r)) return false
        if (GogoLog.redCrystals(ctx) <= 0) GogoLog.addRed(ctx, 1)
        setFlag(ctx, "infUsed")
        return true
    }

    /** The infusion's purification is over: one red crystal purified, and its magic heals the Lantern Grove. */
    fun healGrove(ctx: Context) {
        if (GogoLog.purifyNow(ctx, 1) > 0) GogoLog.spendTurquoise(ctx, 1)
        Mend.setStage(ctx, GROVE, Mend.STAGES)
        setFlag(ctx, "infDone")
        GogoLog.log(ctx, LogEntry(GameClock.now(), Kind.CHEST, "The Lantern Grove is healed",
            "Gogo drank the Turquoise Infusion and purified a red crystal on the spot. As it turned turquoise, its magic flowed back into the roots, and the Lantern Grove was green again."))
    }

    // ---- Back to the Tea Garden (Raphael, 2026-12-11: completionists will want to finish it, so show them how to
    // teleport home). Once, the first time Gogo has enough turquoise for the garden's next stage while she is away from
    // Kamouhnarimon. Map (opened on Kamouhnarimon's card), then the Tea Garden tile, then the Mending Circle card.
    const val TEA_LESSON = "teaBack"
    private val TEA: Place get() = Places.TEA_GARDEN

    /** The lesson is running (started, and the Mending Circle card not tapped yet). */
    fun teaLessonOn(ctx: Context) = flag(ctx, "teaGo") && !seenFirst(ctx, TEA_LESSON)

    private fun teaReady(ctx: Context): Boolean {
        val cost = Mend.cost(ctx, TEA) ?: return false
        return Mend.blocker(ctx, TEA) == null && GogoLog.turquoiseCrystals(ctx) >= cost
    }

    fun teaHint(ctx: Context, place: Place, mapOpen: Boolean): Hint? {
        if (!done(ctx) || seenFirst(ctx, TEA_LESSON)) return null
        if (!flag(ctx, "teaGo")) {
            // Not before the Mouhtsue lessons are over, not on a Trail, not at home already.
            val lessonsOver = !infusionOn(ctx) && (flag(ctx, "infDone") || Mend.full(ctx, GROVE)) && chestLessonDone(ctx)
            if (!lessonsOver || place == Places.TRAIL || Atlas.locationOf(place)?.id == Atlas.HOME_ID || !teaReady(ctx)) return null
            setFlag(ctx, "teaGo")
        }
        // The crystals went elsewhere (a brew): the lesson ends quietly; the Quest still shows the goal.
        if (!teaReady(ctx)) { seeFirst(ctx, TEA_LESSON); return null }
        val cost = Mend.cost(ctx, TEA) ?: 0
        val stress = listOf("Gogo", "teleport", "for free")
        return when {
            place == TEA -> if (mapOpen) null else Hint("mend", "Gogo is back in the Tea Garden!\nThe tea bushes are still under the ash.",
                "Tap Sweep away the ash!", bold = stress)
            mapOpen -> Hint("scene:${TEA.id}", "This is Kamouhnarimon, Gogo's home!\nGogo can teleport to any open place, for free!",
                "Tap the Tea Garden!", side = true, bold = stress)
            else -> Hint("map", "Gogo has $cost turquoise crystals!\nThe Tea Garden in Kamouhnarimon still needs help.\nLet's teleport back home!",
                "Open the map!", bold = stress)
        }
    }

    /** The Tea Garden's last stage waits for the story (Raphael's text, 2026-12-11). Shown once, the first time. */
    const val TEA_LOCKED = "teaLocked"
    fun teaLockedHint(ctx: Context, place: Place): Hint? =
        if (!done(ctx) || place != TEA || seenFirst(ctx, TEA_LOCKED) || Mend.stage(ctx, TEA) != Mend.STAGES - 1 ||
            Mend.storyBlocker(ctx, TEA) == null) null
        else Hint(null, "The Tea Garden still needs help!\nMake sure to come back later to remove the ash of the volcano.\nMore secrets are still sleeping beneath...",
            ok = "Got it", first = TEA_LOCKED, modal = true, spot = "mend", bold = listOf("More secrets are still sleeping beneath"))

    // ---- What goes on with the game closed (Raphael, 2026-12-11): told once in the tutorial, right after the snacks,
    // before the last stretch asks the player to walk.
    const val AWAY_HINT = "awayRules"
    private fun awayHint(ctx: Context): Hint = Hint(null,
        "Gogo keeps going when the game is closed!\nYour real steps always count, even with the game closed.\n" +
            (if (Signals.hasUsageAccess(ctx)) "Your phone time counts as study time for Focus." else "Share your screen time in Settings, and your phone time counts as study time too.") +
            // True to the code: idle steps are counted by the game's own clock, which runs only while the game is on
            // screen (in the background or with the screen off, nothing is added).
            "\n\nWhen you're not walking, Gogo only explores while the game is open on your screen.\nSo walk with your phone, and come back to see what she found!",
        ok = "Got it", first = AWAY_HINT, modal = true, right = true,
        bold = listOf("real steps", "phone time", "study time", "only explores while the game is open on your screen"))

    /** The line at the top of the Craft window during the infusion lesson. */
    fun infusionNote(ctx: Context): String? = when {
        !infusionOn(ctx) -> null
        !infusionMade(ctx) -> "Tap Brew on the Turquoise Infusion. It is ready at once!"
        else -> "Now tap Use on the Turquoise Infusion. Gogo purifies a red crystal right away!"
    }

    /** How long a tutorial search takes: 5 seconds in the Atelier (long enough to watch the bar fill), half a minute in the other Scenes. */
    fun searchMs(p: Place): Long = ((if (p == Places.ATELIER) 5_000L else 30_000L) / SPEED).toLong()
    /** How long the tutorial's purification takes, with its bar on screen. */
    val PURIFY_MS = (12_000L / SPEED).toLong()
    /** Every timed bar in the tutorial runs 35% faster (Raphael, 2026-12-11, build 232): 5 s -> 3.7 s in the Atelier,
     *  30 s -> 22 s in the other Scenes, purifications 12 s -> 8.9 s. The purify animation's last frames still fit. */
    const val SPEED = 1.35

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
                    val diagram: Boolean = false,
                    /** Sit near the middle right, beside the menu, instead of top left (Raphael, 2026-12-11: the snack
                     *  windows talk about Craft, and nothing happens mid-screen then, so they may cover Gogo). */
                    val right: Boolean = false,
                    /** Grey the whole screen even with no target to tap: nothing works but the window (Raphael, 2026-12-11:
                     *  "spotlights and lock everything"). */
                    val lock: Boolean = false,
                    /** Something to look at, lit in the veil but not tappable (the progress bar above the switch). */
                    val spot: String? = null,
                    /** Extra words this window stresses, on top of the usual key words. */
                    val bold: List<String> = emptyList(),
                    /** The instruction gets a page of its own, after Next ("Try to press Explore!"). */
                    val actionPage: Boolean = false)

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
        fun h(target: String, id: String, words: String) = Hint(target, words, "Tap it to have a look.", ok = "Got it", side = true, first = id)
        val kind = kinds.firstOrNull { !seenFirst(ctx, "d_${it.name}") }
        return when {
            Companions.newIds(ctx).isNotEmpty() && Companions.pending(ctx) == null && !seenFirst(ctx, "comp") -> h("inv", "comp",
                "A new companion joined Gogo! You can find her in the Inventory, under the crystals.")
            inv && !seenFirst(ctx, "inv") -> h("inv", "inv", "Gogo found something new! Her finds are in the Inventory. A red dot shows what you haven't seen yet.")
            story && !seenFirst(ctx, "story") -> h("grim", "story", "A new story page is written! Read it in the Grimoire, under Story.")
            kind != null -> h("grim", "d_${kind.name}", "Gogo has her first ${kind.label.lowercase()}! ${kind.plural} are kept in the Grimoire.")
            craft && !seenFirst(ctx, "craft") -> h("craft", "craft", "Something is ready in Craft! Finished brews wait on the shelf until you use them.")
            steps && !seenFirst(ctx, "steps") -> h("steps", "steps", "Your steps today and the chests they earn are in Steps!")
            log && !seenFirst(ctx, "log") -> h("log", "log", "The Log keeps everything Gogo does: walks, finds, chests and research!")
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
    private const val FOCUS_DOES = "In Focus, Gogo studies and purifies the red crystals Explore found!\nTime with the game open in Focus is her study time."
    const val CORE = "Explore finds. Focus purifies. Switch between the two to play!"
    private fun you(p: Place) = if (p == Places.ATELIER) "This is the Atelier, Gogo's home!" else "You're in ${short(p)}."
    // What a mode does is said once, the first time it is used (Explore in the Atelier, Focus in the Cave); after that
    // only the short core line comes back (Raphael, 2026-12-11: don't repeat explanations already given).
    private fun firstTime(p: Place, m: Mode) = when {
        m == Mode.FOCUS && p == Places.CAVE -> FOCUS_DOES
        else -> ""
    }
    private fun around(p: Place) = if (p == Places.TEA_GARDEN) "the garden" else "the room"

    private fun short(p: Place) = p.name.replaceFirst("The ", "the ")

    fun hint(ctx: Context, place: Place, mode: Mode, outing: Boolean, mapOpen: Boolean, searching: Boolean,
             purifying: Boolean = false): Hint? {
        if (!Chapter.done(ctx, "1")) return null
        val st = step(ctx) ?: return null
        // Raphael's style (2026-12-11): short lines, one fact each, then the action. Every window that asks for a tap
        // greys the screen and lights only that control, which works from the last page on; windows that ask the
        // player to wait grey everything and light the bar to watch.
        val stress = listOf("Gogo's", "Gogo")
        fun goTo(p: Place, why: String): Hint =
            if (mapOpen) Hint("scene:${p.id}",
                if (p == Places.CAVE) "This is the map!\nGogo can teleport to any open place." else "",
                "Tap ${short(p)}!", side = true, bold = stress)
            else Hint("map", why, "Open the map!", bold = stress)
        return when (st) {
            is Step.Search -> {
                val p = st.at
                if (place != p) return goTo(p, when {
                    p == MOUHTSUE_FIRST -> "Gogo reached Mouhtsue!\nIts first place is ${short(p)}.\nTeleport her there!"
                    // Raphael's text (2026-12-11): the Atelier's find, then the way to the cave, on two pages.
                    p == Places.CAVE && place == Places.ATELIER ->
                        "Hmm, I think Gogo found a red crystal!\nThis might be useful later...\n\nGogo found the way to ${short(p)}!\nLet's follow her!"
                    else -> "The way to ${short(p)} is open!\nLet's follow Gogo there!"
                })
                if (mapOpen) return null
                if (mode != Mode.EXPLORE) return when {
                    // The very first window (Raphael, 2026-12-11): everything is locked; after Next, only Explore works.
                    p == Places.ATELIER -> Hint("explore",
                        "This is the Atelier, Gogo's home!\nIf you press Explore, Gogo will search for the path to the next area.",
                        "Try to press Explore!", actionPage = true, bold = stress)
                    p == MOUHTSUE_FIRST -> Hint("explore", "${you(p)}\nA red crystal blocks the way to the next place.", "Press Explore!", bold = stress)
                    else -> Hint("explore", "${you(p)}\nA red crystal is hidden here!", "Press Explore!", bold = stress)
                }
                // Never ask for a mode that is already on (Raphael, 2026-12-10): Explore is on, so she searches by herself.
                return Hint(null, if (p == Places.ATELIER) "Wait for the progress bar to fill up!"
                    else "Gogo is searching ${short(p)}!\nWait for the progress bar to fill up!", lock = true, spot = "bar", bold = stress)
            }
            is Step.Purify -> {
                val p = st.at
                if (place != p) return goTo(p, "The red crystal from ${short(p)} is still in Gogo's bag!\nGo back there to purify it!")
                if (mapOpen) return null
                if (mode != Mode.FOCUS) return Hint("focus", when (p) {
                    Places.CAVE -> "Gogo found the cave's red crystal!\nRed crystals steal magic from the places they grow in.\nPurify it here to give the magic back!"
                    MOUHTSUE_FIRST -> "Gogo found the red crystal blocking the way!\nPurify it here to open the next place!"
                    else -> "Gogo found the red crystal of ${short(p)}!\nPurify it here to clean ${short(p)}!"
                }, "Press Focus!", mode = if (p == Places.CAVE) Mode.FOCUS else null, explain = firstTime(p, Mode.FOCUS), bold = stress)
                return Hint(null, if (p == MOUHTSUE_FIRST) "Gogo is purifying the red crystal!\nWait for the bar to fill up!"
                    else "Gogo is purifying the red crystal!\nWatch ${around(p)} around the Magic Circle!", lock = true, spot = "bar", bold = stress)
            }
            // The road to Mouhtsue: the Craft window has its own note while it is open (CraftPanel's tutorial line).
            Step.Craft -> if (mapOpen) null else Hint("craft", "Next stop: Mouhtsue, two valleys away!\nGogo needs food for the road.\nShe has everything for 3 trail snacks!",
                "Open Craft and make 3 trail snacks!", right = true, bold = listOf("Gogo"),
                explain = "Craft turns what Explore finds into teas, potions and snacks!\nBrews usually take Focus time.\nThese snacks are ready at once!")
            Step.LastLeg -> if (mapOpen || legRead(ctx)) null else if (!seenFirst(ctx, AWAY_HINT)) awayHint(ctx) else Hint(null,
                "The snacks carried Gogo 1,500 steps along the ley line! Only $LEG steps left to Mouhtsue.",
                "Walk with your phone, or shake it!",
                ok = "Let's go!", modal = true, diagram = true, right = true,
                explain = "Every step you take with your phone moves Gogo on! Each shake gives a few steps. In Explore, she also walks slowly by herself.")
            Step.Eat -> if (mapOpen) null else Hint("craft", "Each snack gives Gogo 500 steps right away!\nEvery step brings her closer to Mouhtsue!",
                "Open Craft and tap Use on each snack!", right = true, bold = listOf("Gogo"))
        }
    }

    /** The line at the top of the Craft window during the crafting lesson, or null. */
    fun craftNote(ctx: Context): String? = when (step(ctx)) {
        Step.Craft -> "Tap Brew on the trail snack 3 times (${snacksMade(ctx)} of $SNACKS made)."
        Step.Eat -> "Now tap Use on each snack (${snacksEaten(ctx)} of $SNACKS eaten). Each one gives Gogo 500 steps!"
        Step.LastLeg -> "Only $LEG steps left to Mouhtsue! Close Craft to see how to get there."
        is Step.Search -> if (!flag(ctx, "mArrived")) "Mouhtsue is open! Close Craft and open the map." else null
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
    if (hint.modal) androidx.activity.compose.BackHandler(enabled = true) {}
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenH = with(density) { maxHeight.toPx() }
        val screenW = with(density) { maxWidth.toPx() }
        // The veil (Raphael, 2026-12-11: the chest lesson's grey screen with only the window lit works well, do it
        // for the tutorial too). Every tutorial window that asks for a tap greys the screen; the control it asks for
        // stays lit in a hole and is the only thing that can be tapped. Windows that only wait (no target) and the
        // first-time hints after the tutorial stay unveiled, so the game goes on behind them.
        // The target only takes a tap on the last page (Raphael, 2026-12-11: "Try to press Explore!" comes after Next):
        // before that it is lit but locked, like everything else, and the finger waits too.
        val lastPage = page >= tutorialPages(hint).lastIndex
        val tapRect = if (hint.modal) null else hint.target?.let { TutorialTargets.rects[it] }
        val spotRect = hint.spot?.let { TutorialTargets.rects[it] }
        val veilTarget = tapRect ?: spotRect
        if (hint.modal || (hint.first == null && (veilTarget != null || hint.lock)))
            Veil(veilTarget, screenW, screenH, open = tapRect != null && lastPage)
        // Where the window goes (Raphael, 2026-12-10, his Tea Garden screenshot is the model): on the right, ending just
        // before the menu buttons, in every Scene and on the Trail. If Gogo stands too far right, it slides over the
        // menu (not needed during the tutorial) rather than over her. On the map it goes on the left, under the title,
        // clear of the Location card on the right.
        val dp = with(density) { 1.dp.toPx() }
        val menuLeft = TutorialTargets.rects["menu"]?.left ?: (screenW - 96 * dp)
        // A first-time hint points at a menu button from its left: the window keeps clear of the finger.
        val gap = if (hint.first != null) 60 * dp else 16 * dp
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
        else if (hint.right) {
            // Beside the menu, centred on the screen's height, over Gogo if need be; clear of the finger when it points
            // at a menu button from the left.
            val gapR = if (hint.target != null && hint.side) 60 * dp else 16 * dp
            val ww = 320 * dp
            val x = (menuLeft - gapR - ww).coerceAtLeast(8 * dp)
            val y = ((screenH - winH) / 2f).coerceAtLeast(64 * dp)
            Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }.width(with(density) { ww.toDp() })
                .onGloballyPositioned { winH = it.size.height }
        } else if (hint.first == null) {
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
            // Never over the menu (Raphael, 2026-12-11: at the Small size it covered the very button it asked for).
            // If Gogo stands far right, the window goes over her instead.
            val right = menuLeft - gap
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
                if (pg.text.isNotEmpty()) Text(keyWords(pg.text, hint.bold), color = if (pg.core) Parch.Title else Parch.Ink, fontFamily = Cormorant,
                    fontWeight = if (pg.core) FontWeight.SemiBold else FontWeight.Normal,
                    fontStyle = if (pg.core) androidx.compose.ui.text.font.FontStyle.Italic else null,
                    fontSize = fs, lineHeight = lh,
                    textAlign = if (pg.core) androidx.compose.ui.text.style.TextAlign.Center else null,
                    modifier = Modifier.fillMaxWidth())
                if (last && hint.action.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text("→ " + hint.action, color = CallInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = fs,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
        val r = if (lastPage) hint.target?.let { TutorialTargets.rects[it] } else null
        if (r != null && hint.side) {
            // From the side, at the middle of the target: it covers neither its picture nor its name. From the left
            // by default; a target in the right half with room beside it is pointed at from the right, so in the
            // map's two columns of Scene tiles the finger never sits on the left-hand tile (Raphael's screenshot,
            // 2026-12-11: "Tap the Tea Garden" with the finger on the Observatory).
            val bob = with(density) { 6.dp.toPx() } * sin(t * 2f * PI.toFloat())
            val size = with(density) { 40.dp.toPx() }
            val fromRight = r.center.x > screenW / 2 && screenW - r.right >= size * 0.6f
            PointerHand(if (fromRight) 270f else 90f, 40.dp, Modifier.offset {
                IntOffset((if (fromRight) minOf(r.right + 2f + bob, screenW - size) else r.left - size - 2f - bob).roundToInt(),
                    (r.center.y - size / 2).roundToInt()) })
        } else if (r != null) {
            val below = r.center.y < screenH / 2
            val bob = with(density) { 6.dp.toPx() } * sin(t * 2f * PI.toFloat())
            val size = with(density) { 40.dp.toPx() }
            val x = r.left + r.width * hint.atX - size / 2
            val y = if (below) r.bottom + 2f + bob else r.top - size - 2f - bob
            PointerHand(if (below) 0f else 180f, 40.dp,
                modifier = Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) })
        }
    }
}

/**
 * The grey veil behind a tutorial window, with a lit hole around [target] (in root pixels) when there is one. It fades
 * in quickly (200 ms). Taps outside the hole are swallowed; inside it they reach the control underneath, because the
 * veil is four blocking strips around the hole rather than one sheet.
 */
@Composable
private fun Veil(target: Rect?, screenW: Float, screenH: Float, open: Boolean = true) {
    val density = LocalDensity.current
    var shown by remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val a by androidx.compose.animation.core.animateFloatAsState(if (shown) 1f else 0f,
        androidx.compose.animation.core.tween(200), label = "veil")
    val pad = with(density) { 8.dp.toPx() }
    val hole = target?.let { Rect(it.left - pad, it.top - pad, it.right + pad, it.bottom + pad) }
    val radius = with(density) { 14.dp.toPx() }
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        val path = androidx.compose.ui.graphics.Path().apply {
            fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
            addRect(Rect(0f, 0f, size.width, size.height))
            hole?.let { addRoundRect(androidx.compose.ui.geometry.RoundRect(it, androidx.compose.ui.geometry.CornerRadius(radius))) }
        }
        drawPath(path, androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.45f * a))
        // A soft gold ring around the hole, so the eye goes straight to it.
        hole?.let {
            drawRoundRect(androidx.compose.ui.graphics.Color(0xFFF2C46D).copy(alpha = 0.8f * a), it.topLeft, it.size,
                androidx.compose.ui.geometry.CornerRadius(radius), style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
        }
    }
    @Composable fun block(l: Float, t: Float, w: Float, h: Float) {
        if (w <= 0f || h <= 0f) return
        Box(Modifier.offset { androidx.compose.ui.unit.IntOffset(l.roundToInt(), t.roundToInt()) }
            .size(with(density) { w.toDp() }, with(density) { h.toDp() })
            .clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {})
    }
    if (hole == null || !open) block(0f, 0f, screenW, screenH)
    else {
        val top = hole.top.coerceIn(0f, screenH); val bottom = hole.bottom.coerceIn(0f, screenH)
        val left = hole.left.coerceIn(0f, screenW); val right = hole.right.coerceIn(0f, screenW)
        block(0f, 0f, screenW, top)
        block(0f, bottom, screenW, screenH - bottom)
        block(0f, top, left, bottom - top)
        block(right, top, screenW - right, bottom - top)
    }
}

/** The tutorial quest, in the quest card until every Scene of Kamouhnarimon is clean. */
@Composable
fun TutorialQuest(ctx: Context) {
    Text("Clean up Kamouhnarimon", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    Spacer(Modifier.height(4.dp))
    Text(keyWords("Each place here hides a red crystal. Explore finds it and opens the next place. Focus purifies it and cleans the place. Clean every place to open the Trails!"),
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
            // The Atelier was never purified, but it starts clean: once its crystal is found, its row is all green
            // like the others (Raphael, 2026-12-11).
            cell(if (purify) Tutorial.clean(ctx, p) else found)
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
        add("From now on, your steps and Focus time raise Gogo's levels, grow the ley lines and fill her bag!")
        add("Your 1,530 tutorial steps count for today, and they earned your first chests! The next window shows how to open them.")
        add("Use Focus and Explore as you like. The Trails are open, and Mouhtsue has more places to open!")
        add("Forgot how something works? Tap the \"?\" button beside the Focus and Explore switch.")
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
private const val ROAD_TEXT = "Mouhtsue is a forest town two valleys away, hidden in the fog. Make 3 trail snacks in Craft and give them to Gogo. Each snack gives her 500 steps along the ley line! Then walk with your phone, or shake it, for the rest of the way. When she reaches Mouhtsue, the tutorial is over."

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
        "Places on the map are joined by ley lines. Steps make a ley line grow! When it reaches a new place, Gogo can go there. On a Trail, the bar at the top shows how far the line has grown. Tap it to see how many steps are left.",
    "Walking with your phone" to
        "Walking is the fastest way! Every step you take with your phone counts for Gogo, plus a quarter more. When you walk, the game switches to Explore and Gogo walks with you. When you stop, she walks 2 or 3 more minutes, then goes back to Focus.",
    "Where your steps come from" to
        "The game uses your phone's step counter. It needs the Physical activity permission for that. Allow Health Connect too, and Gogo also gets the steps you walked while the game was closed! The game reads your step count and nothing else. Without the permission, walking doesn't count, but everything else works.",
    "When you aren't walking" to
        "In Explore, Gogo keeps walking while your phone is still: about 67 steps a minute, up to 6,000 a day. Focus grows the ley line too, more slowly: 15 steps a minute, up to 2 hours a day. Trail snacks give 500 more steps! Now, let's make Gogo some snacks for the road.",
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
    // A blank line in the text forces a new page (Raphael's windows, 2026-12-11, are written page by page).
    fun chunk(t: String): List<String> {
        val sentences = t.trim().split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        val out = mutableListOf<String>()
        for (sn in sentences) {
            val cur = out.lastOrNull()
            // Short sentences, one per line, up to three on a page (Raphael's style, 2026-12-11).
            if (cur != null && cur.length + sn.length < 170 && cur.count { it == '\n' } < 2) out[out.lastIndex] = "$cur\n$sn" else out += sn
        }
        return out
    }
    fun chunks(t: String): List<String> = t.split("\n\n").flatMap { chunk(it) }
    val pages = chunks(h.words).map { TutPage(it) } + chunks(h.explain).map { TutPage(it) } +
        (if (h.actionPage) listOf(TutPage("")) else emptyList())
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
