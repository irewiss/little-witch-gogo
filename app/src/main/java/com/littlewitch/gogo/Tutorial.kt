package com.littlewitch.gogo

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.roundToInt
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

    // Also over once Kamouhnarimon is clean and the ley line opened a second Location before the first Trail
    // (research grows ley lines too): the "t1" beat only fires while Mouhtsue is still in the fog.
    fun done(ctx: Context): Boolean = prefs(ctx).getBoolean("done", false) || Chapter.done(ctx, "t1") ||
        (Atlas.opened(ctx).size > 1 && homeClean(ctx))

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
        val i = Atlas.HOME.scenes.indexOf(p)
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
        /** Kamouhnarimon is clean: the first Trail. */
        object Trail : Step()
    }

    /** Where the tutorial is now, or null when it is over. */
    fun step(ctx: Context): Step? {
        if (done(ctx)) return null
        for (p in Atlas.HOME.scenes) {
            if (!Atlas.sceneOpen(ctx, p)) continue
            if (!found(ctx, p)) return Step.Search(p)
            if (p in CLEANED && !clean(ctx, p)) return Step.Purify(p)
        }
        return Step.Trail
    }

    /** How long a tutorial search takes: 2 seconds in the Atelier, half a minute in the other Scenes. */
    fun searchMs(p: Place): Long = if (p == Places.ATELIER) 2_000L else 30_000L
    /** How long the tutorial's purification takes, with its bar on screen. */
    const val PURIFY_MS = 12_000L

    /** The purification is over: the crystal turns turquoise, gives its magic to the Scene, and the Scene is clean. */
    fun cleanWithCrystal(ctx: Context, p: Place) {
        if (GogoLog.purifyNow(ctx, 1) > 0) GogoLog.spendTurquoise(ctx, 1)
        else Chapter.onPurified(ctx, 1).forEach { GogoLog.log(ctx, it) }
        Mend.setStage(ctx, p, if (p == Places.TEA_GARDEN) 1 else Mend.STAGES)
        GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.CHEST, "${p.name} is clean",
            "Gogo purified the red crystal she found in ${p.inText}. As it turned turquoise, the magic it had held flowed back into the place, and ${p.inText} was clean again."))
    }

    /** While the tutorial runs, the player stays in Kamouhnarimon until every Scene there is clean: no Trail, no walk. */
    fun holdsTrail(ctx: Context) = !done(ctx) && !homeClean(ctx)

    /** While Kamouhnarimon still has locked Scenes, she waits for the player to take her there by the map. */
    fun holdsTeleport(ctx: Context) = !done(ctx) && !homeOpen(ctx)

    /** The quest card shows the tutorial quest until Kamouhnarimon is clean. */
    fun questActive(ctx: Context) = !done(ctx) && !homeClean(ctx)

    /** The Map opens on Mouhtsue for the first Trail, once Kamouhnarimon is clean. */
    fun wantsMouhtsue(ctx: Context) = !done(ctx) && homeClean(ctx)

    /** Before that, it opens on Kamouhnarimon, where the tutorial's Scenes are. */
    fun wantsHome(ctx: Context) = !done(ctx) && !homeClean(ctx)

    /** Gogo's bubbles wait while the tutorial window is up, so the player can read it (Raphael, 2026-12-09). */
    // Lifted with the reward, like everything else the tutorial holds (the first Trail's guidance has its own window).
    fun quiet(ctx: Context) = paused(ctx)

    // ---- While the tutorial runs, the normal game waits (Raphael, 2026-12-10): steps and Focus time still count, but
    // finds, chests, level-ups, research purifications, new Locations, Pouic, story beats, check-ins, the daily note
    // and the menus' red dots all wait. The player gets everything at once, as the tutorial's reward.

    /** The normal game waits: the tutorial runs, and its reward hasn't been collected yet. */
    fun paused(ctx: Context) = !done(ctx) && !flag(ctx, "rewarded")

    /** Kamouhnarimon is clean: the "Quest complete" scroll and its reward are waiting. */
    fun rewardDue(ctx: Context) = paused(ctx) && homeClean(ctx)

    /** Finds made during the tutorial, kept for its reward. */
    @Synchronized
    fun holdFinds(ctx: Context, found: List<Item>) {
        if (found.isEmpty()) return
        val old = prefs(ctx).getString("held", "").orEmpty()
        prefs(ctx).edit().putString("held", (listOf(old).filter { it.isNotEmpty() } + found.map { it.id }).joinToString(",")).apply()
    }
    fun heldFinds(ctx: Context): List<Item> =
        prefs(ctx).getString("held", "").orEmpty().split(',').mapNotNull { Loot.byId(it.takeIf { s -> s.isNotEmpty() }) }

    /** The reward is collected: the held finds go to the bag (and into one "Found!" pop-up), and the game goes on. */
    @Synchronized
    fun collectReward(ctx: Context) {
        val finds = heldFinds(ctx)
        prefs(ctx).edit().remove("held").putBoolean("f_rewarded", true).apply()
        Loot.add(ctx, finds)
    }

    /** The quest scroll's label when every Scene of Kamouhnarimon is clean: it holds the reward. */
    const val QUEST_DONE = "Quest complete"

    /** One line of the tutorial quest. */
    data class Goal(val done: Boolean, val text: String)

    fun goals(ctx: Context): List<Goal> =
        listOf(Goal(found(ctx, Places.ATELIER), "Find the red crystal in the Atelier")) +
            CLEANED.flatMap { p -> listOf(Goal(found(ctx, p), "Find the red crystal in ${p.inText}"), Goal(clean(ctx, p), "Purify it to clean ${p.inText}")) }

    /** The step toast: "✓ Find the red crystal in the Atelier · 1 of 7". */
    fun stepToast(ctx: Context, g: Goal): String {
        val gs = goals(ctx)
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
                    val explain: String = "")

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
                if (place != p) return goTo(p, "The way to ${short(p)} is open. Let's go and look.")
                if (mapOpen) return null
                if (mode != Mode.EXPLORE) return Hint("mode",
                    "${you(p)} A red crystal is hidden somewhere ${if (p == Places.ATELIER) "in this room" else "here"}.",
                    "Press Explore.", atX = 0.75f, mode = Mode.EXPLORE, explain = EXPLORE_DOES)
                // Never ask for a mode that is already on (Raphael, 2026-12-10): Explore is still on from the last
                // search, so she starts this one by herself, and the window says so.
                return Hint(null, "${you(p)} Explore is on, so Gogo is already searching for its red crystal. The bar at the top shows how close she is.",
                    mode = Mode.EXPLORE, explain = EXPLORE_DOES)
            }
            is Step.Purify -> {
                val p = st.at
                if (place != p) return goTo(p, "The red crystal from ${short(p)} is still in my bag. Let's go back there and purify it.")
                if (mapOpen) return null
                if (mode != Mode.FOCUS) return Hint("mode",
                    if (p == Places.CAVE) "Gogo found the red crystal of the Glowing Cave. A red crystal holds magic it took from the place where it grew. When Gogo purifies it, it turns turquoise and the magic flows back out. Purify this one here, and it will clean the cave."
                    else "Gogo found the red crystal of ${short(p)}. Purify it here, and ${short(p)} will be clean again.",
                    "Press Focus.", atX = 0.25f, mode = Mode.FOCUS, explain = FOCUS_DOES)
                return Hint(null, "${you(p)} Focus is on, so Gogo is purifying its red crystal. Watch the bar above the switch, and ${around(p)} around the Magic Circle.",
                    mode = Mode.FOCUS, explain = FOCUS_DOES)
            }
            Step.Trail -> {
                if (place != Places.TRAIL) {
                    return if (mapOpen) Hint("walk", "Every place in Kamouhnarimon is clean again. Mouhtsue is still in the fog. Walking there grows the ley line, and red crystal grows thick along it.",
                        "Tap Mouhtsue, then Walk toward it.")
                    else Hint("map", "Every place in Kamouhnarimon is clean again. There are more red crystals out there, and maybe answers too. Let's go to Mouhtsue.", "Open the map.")
                }
                if (mapOpen) return null
                return Hint(null, "You're on the Trail to Mouhtsue. Walk with your phone and Gogo walks with you. Leave her in Explore and she walks on her own, more slowly.",
                    mode = Mode.EXPLORE)
            }
        }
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
fun TutorialOverlay(hint: Tutorial.Hint, gogoX: Float? = null, onOk: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val s0 = System.nanoTime(); while (true) withFrameNanos { t = (it - s0) / 1e9f } }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenH = with(density) { maxHeight.toPx() }
        val screenW = with(density) { maxWidth.toPx() }
        // The window sits beside Gogo, never over her (Raphael, 2026-12-10: it covered her head): on her right, between
        // her and the menu buttons, or on her left, clear of the title plaque. Over the map it stays at the top.
        val dp = with(density) { 1.dp.toPx() }
        val menuLeft = TutorialTargets.rects["menu"]?.left ?: (screenW - 96 * dp)
        val spot: Pair<Float, Float>? = gogoX?.let { gx ->
            val clear = 70 * dp // half her width, hair and hat included, and a little air
            val rightRoom = menuLeft - 8 * dp - (gx + clear)
            val leftRoom = gx - clear - 270 * dp // the title plaque is about 260 dp wide
            when {
                rightRoom >= 240 * dp -> (gx + clear) to minOf(330 * dp, rightRoom)
                leftRoom >= 240 * dp -> (gx - clear - minOf(330 * dp, leftRoom)) to minOf(330 * dp, leftRoom)
                else -> null
            }
        }
        val winMod = if (spot != null) Modifier.offset { IntOffset(spot.first.roundToInt(), (64 * dp).roundToInt()) }
            .width(with(density) { spot.second.toDp() })
        else Modifier.align(Alignment.TopCenter).padding(top = 64.dp, start = 120.dp).width(340.dp)
        Box(winMod) {
            Image(painterResource(R.drawable.ui_scroll_sheet), null, Modifier.matchParentSize(), contentScale = ContentScale.FillBounds)
            Column(Modifier.padding(horizontal = 22.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                hint.mode?.let { m ->
                    Text((if (m == Mode.EXPLORE) "EXPLORE" else "FOCUS") + " · THE CORE OF THE GAME", color = Parch.Ink.copy(alpha = 0.6f),
                        fontSize = 11.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                }
                Text(hint.words, color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp)
                if (hint.action.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(hint.action, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
                if (hint.explain.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(hint.explain, color = Parch.Ink, fontFamily = Cormorant, fontSize = 15.sp, lineHeight = 18.sp)
                }
                if (hint.mode != null) {
                    Spacer(Modifier.height(5.dp))
                    Text(Tutorial.CORE, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 15.sp, lineHeight = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                hint.ok?.let { label ->
                    Spacer(Modifier.height(6.dp))
                    Text(label, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(HudBrown).clickable(onClick = onOk)
                            .padding(horizontal = 16.dp, vertical = 5.dp))
                }
            }
        }
        // The finger: above a target in the lower half of the screen (pointing down), below one in the upper half.
        val r = hint.target?.let { TutorialTargets.rects[it] }
        if (r != null && hint.side) {
            // From the left, pointing right, at the middle of the target: it covers neither its picture nor its name.
            val bob = with(density) { 6.dp.toPx() } * sin(t * 2f * PI.toFloat())
            val size = with(density) { 40.dp.toPx() }
            Text("👉", fontSize = 32.sp, modifier = Modifier.offset {
                IntOffset((r.left - size - 2f - bob).roundToInt(), (r.center.y - size / 2).roundToInt()) })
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
    Text("Each place here hides one red crystal. Explore finds it and opens the way to the next place. Focus purifies it, and that cleans the place. The Trails open once every place is clean.",
        color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp)
    Spacer(Modifier.height(6.dp))
    QuestGoals(ctx)
}

/** The goals, one line per place: the find, then the purification. Short enough to fit without scrolling. */
@Composable
private fun QuestGoals(ctx: Context) {
    @Composable fun mark(done: Boolean, text: String) =
        Text((if (done) "✓ " else "○ ") + text, color = Parch.Ink.copy(alpha = if (done) 0.6f else 1f),
            fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    @Composable fun line(p: Place, purify: Boolean) =
        androidx.compose.foundation.layout.Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(p.name.removePrefix("The "), color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                fontSize = 16.sp, modifier = Modifier.width(118.dp))
            mark(Tutorial.found(ctx, p), "Find the crystal")
            if (purify) { Spacer(Modifier.width(14.dp)); mark(Tutorial.clean(ctx, p), "Purify it") }
        }
    line(Places.ATELIER, false)
    Tutorial.CLEANED.forEach { line(it, true) }
}

/** "Quest complete": the goals, all done, and the reward for the tutorial (the normal game waited until now). */
@Composable
fun TutorialQuestDone(ctx: Context) {
    val nf = remember { java.text.NumberFormat.getIntegerInstance() }
    val steps = remember { GogoLog.lifetimeSteps(ctx) }
    val minutes = remember { GogoLog.lifetimeResearch(ctx) }
    val finds = remember { Tutorial.heldFinds(ctx).size }
    val chests = remember { GogoLog.chestsHeld(ctx) }
    val rLv = remember { Levels.research(minutes).level }
    val eLv = remember { Levels.exploration(GogoLog.explorerPoints(ctx)).level }
    Text("Kamouhnarimon is clean", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    Spacer(Modifier.height(4.dp))
    QuestGoals(ctx)
    Spacer(Modifier.height(8.dp))
    Text("Your reward", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    val parts = buildList {
        add("Gogo counted everything while you learned: ${nf.format(steps)} steps and ${nf.format(minutes)} minutes of Focus.")
        add("Research level $rLv and Exploration level $eLv, with the discoveries that come with them.")
        if (finds > 0) add("$finds ${if (finds == 1) "thing" else "things"} she found and kept for you.")
        if (chests > 0) add("$chests step ${if (chests == 1) "chest" else "chests"} to dig up.")
        add("The Trails are open. Mouhtsue is next.")
    }
    parts.forEach { Text("· $it", color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp) }
}
