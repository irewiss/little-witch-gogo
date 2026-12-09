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

    // Also over once the Tea Garden step is done and the ley line opened a second Location before the first Trail
    // (research grows ley lines too): the "t1" beat only fires while Mouhtsue is still in the fog.
    fun done(ctx: Context): Boolean = prefs(ctx).getBoolean("done", false) || Chapter.done(ctx, "t1") ||
        (Atlas.opened(ctx).size > 1 && teaCleared(ctx))

    /** Settings: skip it. Every Scene of Kamouhnarimon opens, with the red crystals the searches would have given. */
    fun skip(ctx: Context) {
        if (done(ctx)) return
        val left = Atlas.HOME.scenes.count { !Atlas.sceneOpen(ctx, it) }
        Atlas.HOME.scenes.forEach { Atlas.openScene(ctx, it) }
        if (left > 0) GogoLog.addRed(ctx, left)
        prefs(ctx).edit().putBoolean("done", true).apply()
    }

    /** Developer tools: start again from zero. */
    fun reset(ctx: Context) = prefs(ctx).edit().clear().putBoolean("done", false).apply()

    fun homeOpen(ctx: Context) = Atlas.nextLocked(ctx, Atlas.HOME) == null

    /** The tutorial's Tea Garden step is done: the first stage of its ash is cleared. */
    fun teaCleared(ctx: Context) = Mend.stage(ctx, Places.TEA_GARDEN) >= 1

    /**
     * While the tutorial runs, the player stays in Kamouhnarimon until the first stage of the Tea Garden is cleared
     * (Raphael, 2026-12-09): no Trail, and the Map offers no walk.
     */
    fun holdsTrail(ctx: Context) = !done(ctx) && !teaCleared(ctx)

    /** While Kamouhnarimon still has locked Scenes, she waits for the player to take her there by the map. */
    fun holdsTeleport(ctx: Context) = !done(ctx) && !homeOpen(ctx)

    /** The quest card shows the tutorial quest until the Tea Garden's first stage is cleared. */
    fun questActive(ctx: Context) = !done(ctx) && !(homeOpen(ctx) && teaCleared(ctx))

    /** The first Focus of the tutorial purifies one crystal at once. */
    fun instantPurify(ctx: Context) = !done(ctx) && homeOpen(ctx) && Chapter.purified(ctx) == 0 && GogoLog.redCrystals(ctx) > 0

    /** The Map opens on Mouhtsue for the first Trail, once the Tea Garden step is done. */
    fun wantsMouhtsue(ctx: Context) = !done(ctx) && teaCleared(ctx)

    /** Before that, it opens on Kamouhnarimon, where the tutorial's Scenes are. */
    fun wantsHome(ctx: Context) = !done(ctx) && !teaCleared(ctx)

    /** Gogo's bubbles wait while the tutorial window is up, so the player can read it (Raphael, 2026-12-09). */
    fun quiet(ctx: Context) = !done(ctx)

    fun flag(ctx: Context, f: String) = prefs(ctx).getBoolean("f_$f", false)
    fun setFlag(ctx: Context, f: String) = prefs(ctx).edit().putBoolean("f_$f", true).apply()

    /** One step on screen: where the finger points (a [target] id, or none), Gogo's words, and the instruction. */
    data class Hint(val target: String?, val words: String, val action: String = "", val ok: String? = null,
                    /** Point at this fraction of the target's width (the Focus and Explore halves of the switch). */
                    val atX: Float = 0.5f)

    private fun short(p: Place) = p.name.replaceFirst("The ", "the ")

    fun hint(ctx: Context, place: Place, mode: Mode, outing: Boolean, mapOpen: Boolean, searching: Boolean): Hint? {
        if (done(ctx) || !Chapter.done(ctx, "1")) return null
        if (!homeOpen(ctx)) {
            val key = Atlas.searchScene(ctx, Atlas.HOME) ?: return null
            if (place != key) {
                return if (mapOpen) Hint("scene:${key.id}", "The way to ${short(key)} is open.", "Tap ${short(key)} to go there.")
                else Hint("map", "The way to ${short(key)} is open. Let's go and look.", "Open the map.")
            }
            if (mapOpen) return null
            if (mode != Mode.EXPLORE) return Hint("mode",
                if (key == Places.ATELIER) "There's a red crystal somewhere in this room. I can feel it humming."
                else "Another red crystal is hiding in here. I can feel it.",
                "Press Explore. In Explore, Gogo searches and walks.", atX = 0.75f)
            if (searching && key != Places.ATELIER) return Hint(null,
                "I'm searching ${short(key)}. It takes about a minute. I keep searching while you do something else.")
            return null
        }
        if (!Chapter.done(ctx, "2")) {
            if (mapOpen) return null
            if (mode != Mode.FOCUS) return Hint("mode",
                "Every Scene in Kamouhnarimon is open. Now let me show you what my eye can do with these crystals.",
                "Press Focus. In Focus, Gogo studies and purifies red crystals.", atX = 0.25f)
            return null
        }
        if (!flag(ctx, "focusInfo")) {
            if (mapOpen) return null
            return Hint(null, "Focus is when I study. It raises my Research, and every 10 minutes of Focus purifies one red crystal.",
                ok = "I see")
        }
        // Mend the Tea Garden's first stage with the crystal just purified (design doc, step 8).
        val tea = Places.TEA_GARDEN
        if (!teaCleared(ctx) && GogoLog.turquoiseCrystals(ctx) < 1) {
            // Spent elsewhere, or not purified yet: Focus makes the next one.
            if (mapOpen) return null
            return if (mode != Mode.FOCUS) Hint("mode", "I need one turquoise crystal for the tea garden. I purify one every 10 minutes of Focus.",
                "Press Focus.", atX = 0.25f)
            else Hint(null, "I need one turquoise crystal for the tea garden. I'm purifying one now: it takes 10 minutes of Focus.")
        }
        if (!teaCleared(ctx) && place != Places.TRAIL) {
            if (place != tea) {
                return if (mapOpen) Hint("scene:${tea.id}", "Let's take the turquoise crystal to the old tea garden.", "Tap the Tea Garden to go there.")
                else Hint("map", "A turquoise crystal can clear some of the ash in the old tea garden. Let's take it there.", "Open the map.")
            }
            if (mapOpen) return null
            return Hint("mend", "This was the tea garden, before the Kettle erupted and buried it in ash. Set the turquoise crystal into the Magic Circle, and watch the ground around it.",
                "Tap Sweep away the ash.")
        }
        if (place != Places.TRAIL) {
            return if (mapOpen) Hint("walk", "Mouhtsue is still in the fog. Walking there grows the ley line, and red crystal grows thick along it.",
                "Tap Mouhtsue, then Walk toward it.")
            else Hint("map", "There are more red crystals out there, and maybe answers too. Let's go to Mouhtsue.", "Open the map.")
        }
        if (mapOpen) return null
        return Hint(null, "Walk with your phone and I walk with you. Leave me in Explore and I walk on my own, more slowly.")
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
fun TutorialOverlay(hint: Tutorial.Hint, onOk: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { val s0 = System.nanoTime(); while (true) withFrameNanos { t = (it - s0) / 1e9f } }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenH = with(density) { maxHeight.toPx() }
        // The window.
        Box(Modifier.align(Alignment.TopCenter).padding(top = 64.dp).width(340.dp)) {
            Image(painterResource(R.drawable.ui_scroll_sheet), null, Modifier.matchParentSize(), contentScale = ContentScale.FillBounds)
            Column(Modifier.padding(horizontal = 22.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(hint.words, color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp)
                if (hint.action.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(hint.action, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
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
        if (r != null) {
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

/** The tutorial quest, in the quest card until the Tea Garden's first stage is cleared. */
@Composable
fun TutorialQuest(ctx: Context) {
    Text("Explore Kamouhnarimon", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    Spacer(Modifier.height(4.dp))
    Text("A red crystal has grown over the link between each Magic Circle and the next. In Explore, Gogo searches for it and digs it out, and the way opens. She keeps every crystal she finds. Then she purifies one in Focus, and uses it to clear the ash in the old tea garden. Until then she stays in Kamouhnarimon.",
        color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp)
    Spacer(Modifier.height(8.dp))
    @Composable fun goal(done: Boolean, text: String) =
        Text((if (done) "✓  " else "○  ") + text, color = Parch.Ink.copy(alpha = if (done) 0.65f else 1f),
            fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, modifier = Modifier.padding(vertical = 2.dp))
    Atlas.HOME.scenes.drop(1).forEach { p -> goal(Atlas.sceneOpen(ctx, p), "Open ${p.inText}") }
    goal(Chapter.purified(ctx) > 0, "Purify a red crystal in Focus")
    goal(Tutorial.teaCleared(ctx), "Clear the first ash in the Tea Garden")
}
