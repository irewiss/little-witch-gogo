package com.littlewitch.gogo

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Magic circle puzzles. Every circle is a real constellation (Raphael, 2026-12-20; rework 2026-12-24: 18 mechanics,
 * a difficulty curve over the whole game, every one of the 88 constellations).
 *
 * The rules live in stars/Sky.kt (shared with the level generator, so hints and levels always agree). The levels are in
 * assets/stars/skies.txt, made by tools/constellations: star positions come from the real sky (J2000, gnomonic
 * projection, rotated to fit a landscape screen), depth from each star's real distance; every puzzle was checked by a
 * solver, and its difficulty measured by how often random play solves it.
 *
 * This file draws the sky and handles touch. In every puzzle, dragging the empty sky turns it in 3D (SkyCam, Raphael
 * 2026-12-24: "a basic mechanic"): near stars swing one way, far ones the other, and a star hidden right behind another
 * comes into view. At rest each constellation looks like the sky chart. Background: small dim blue stars streaming past.
 * Never draw 4-point white cross sparkles here (Raphael, 2026-12-20): soft round glows and dots only.
 */

/** The prologue's final circle (the Atelier, in the dream's last beat). */
@Composable
fun CirclePuzzle(onSolved: () -> Unit) = StoryCircle(1, null, null, onSolved)

/** A story circle (the prologue's and the Kamon chapter's). [signal] picks the story level (0 Pointers, 1 Summer
 * Triangle); without one, the place's story level (the cave = the Little Bear). Kept as it was for the story scripts. */
@Composable
fun CirclePuzzle(placeId: String, onClose: () -> Unit, signal: Int? = null, sinkTo: SinkTarget? = null, onSolved: () -> Unit) =
    StoryCircle(signal ?: if (placeId == "atelier") 1 else 3, onClose, sinkTo, onSolved)

/** Where the finished constellation lands on a painted floor circle: given the screen size in px, its centre and half-width. */
typealias SinkTarget = (Float, Float) -> Pair<Offset, Float>

/** A constellation puzzle from the level file: a place's circle, a town's story, a hard sky, the chest's lock. */
@Composable
fun StarCircle(sky: Sky, onClose: (() -> Unit)?, sinkTo: SinkTarget? = null, intro: List<String>? = null, demo: Boolean = false,
               keep: Boolean = true, onSolved: () -> Unit) =
    StarPuzzle(sky, onClose, sinkTo, intro, onSolved, demo, keep)

@Composable
private fun StoryCircle(level: Int, onClose: (() -> Unit)?, sinkTo: SinkTarget?, onSolved: () -> Unit) {
    val ctx = LocalContext.current
    val sky = remember(level) { Skies.story(ctx, level) }
    if (sky == null) { LaunchedEffect(Unit) { onSolved() }; return }
    StarPuzzle(sky, onClose, sinkTo, storyIntro(level), onSolved)
}

/** The story circles' own lessons (the first two teach the link and the dots). */
private fun storyIntro(level: Int): List<String> = when (level) {
    0 -> listOf("Drag from the **bright** star to the **dark** star.")
    1 -> emptyList()   // Raphael 2026-12-25: only the goal; the finger and the dots show the rest
    2 -> listOf("Start from the stars **with dots**.")
    else -> emptyList()
}

/** What each mechanic says, the first time and on its chip. Short lines, key words in bold (UI text style). */
object SkyRules {
    fun name(m: Mech): String = when (m) {
        Mech.DEAD -> "No dots"; Mech.COLOUR, Mech.WHITE -> "Colours"; Mech.DOUBLE -> "Double ring"; Mech.SOURCES -> "Two sources"
        Mech.TWIN -> "Twins"; Mech.CRYSTAL -> "Red crystal"; Mech.BURST -> "Burst star"; Mech.EMERALD -> "Emerald"
        Mech.GIFT -> "Gift star"; Mech.BLINK -> "Blinking"; Mech.PLANET -> "Planet"; Mech.ORDER -> "Greek order"
        Mech.NEBULA -> "Nebula"; Mech.COMET -> "Comet"; Mech.ALIGN -> "Alignment"; Mech.BEHIND -> "Hidden star"; else -> ""
    }

    fun lines(m: Mech): List<String> = when (m) {
        Mech.DEAD -> listOf("Start from the stars **with dots**.")
        Mech.COLOUR -> listOf("Join stars of the **same colour**. **White** joins any.")
        Mech.WHITE -> listOf("**Gold** and **blue** meet through **white**.")
        Mech.DOUBLE -> listOf("A **double ring** needs **two lines**.")
        Mech.SOURCES -> listOf("**Two** stars shine. Use both.")
        Mech.TWIN -> listOf("**Twins** light up **together**.")
        Mech.CRYSTAL -> listOf("Light the stars around the **red crystal** to break it.")
        Mech.BURST -> listOf("A **burst star** lights every star it **points at**.")
        Mech.EMERALD -> listOf("An **emerald** needs **gold** and **blue**.")
        Mech.GIFT -> listOf("A line to a **gift star** is **free**.")
        Mech.BLINK -> listOf("**Blinking** stars take a line only when **bright**.")
        Mech.PLANET -> listOf("The **planet** hides a star and moves after **every line**.")
        Mech.ORDER -> listOf("Light **α**, then **β**, then **γ**...")
        Mech.NEBULA -> listOf("Light a star **next to the cloud** to find what it hides.")
        Mech.COMET -> listOf("Each line starts from the **comet**, inside its **ring**.")
        Mech.ALIGN -> listOf("**Rotate the camera** until the **marked stars** meet.")
        Mech.BEHIND -> listOf("Stars are sometimes **hidden**.", "**Swipe** the screen to rotate the camera.")
        else -> emptyList()
    }

    /** Chips shown on a puzzle: its special rules (the basics need none). */
    fun chips(sky: Sky): List<Mech> = Mech.entries.filter {
        it in sky.mechs && it != Mech.LINK && it != Mech.DOTS && it != Mech.DEAD && it != Mech.WHITE
    }
}

private val CREAM = Color(0xFFFFF4DC)
private val GOLD = Color(0xFFFFC65C)
private val BLUE = Color(0xFF7DB6FF)
private val EMERALD = Color(0xFF45E6A4)
private val TURQ = Color(0xFF7FF5E0)
private val RUBY = Color(0xFFFF4B5C)
private val LILAC = Color(0xFFC8A8FF)
private val EMBER = Color(0xFFFFA866)
private val PLANET_A = Color(0xFFE8B070)
private val PLANET_B = Color(0xFF9A6A48)
private fun colourOf(c: Int) = when (c) { SkyCol.G -> GOLD; SkyCol.B -> BLUE; SkyCol.E -> EMERALD; else -> CREAM }
/** Pentatonic steps, so the chime climbs as stars light up. */
/** How long the light takes to run along a new link, in ms. */
private const val TRAVEL = 420L   // a dot leaves the star and runs along the new line: slow enough to follow
private val SCALE = intArrayOf(0, 2, 4, 7, 9, 12, 14, 16, 19, 21, 24, 26, 28, 31, 33, 36)

/** A short flash of light running between two stars (twins, bursts, an alignment, a gift's dot coming back). */
private class Beam(val from: Int, val to: Int, val t0: Long, val col: Color, val bead: Boolean = false)

// ------------------------------------------------------------------------------------------------ Screen

/**
 * The puzzle, then its page in the old star book (StarBook.kt): it opens over the drawn sky, and [onSolved] runs once it is
 * closed. The first time only, except in the DEV list (nothing is saved there, so it always opens). If the app was closed
 * on the page, the circle opens on it again: a solved puzzle is never asked twice.
 */
@Composable
private fun StarPuzzle(sky: Sky, onClose: (() -> Unit)?, sinkTo: SinkTarget?, story: List<String>?, onSolved: () -> Unit, demo: Boolean = false,
                       keep: Boolean = true) {
    val ctx = LocalContext.current
    var book by remember { mutableStateOf(if (keep && StarBook.leftOpen(Save(ctx), sky.con)) StarBook.page(ctx, sky.con) else null) }
    var covered by remember { mutableStateOf(book != null) }   // the page hides the puzzle, which can go
    Box(Modifier.fillMaxSize()) {
        if (!covered) StarBoard(sky, onClose, sinkTo, story, {
            val page = if (keep) StarBook.due(ctx, Save(ctx), sky.con) else StarBook.page(ctx, sky.con)
            if (page == null) onSolved() else { if (keep) StarBook.opened(Save(ctx), page.code); book = page }
        }, demo, keep)
        book?.let { page ->
            StarBookPage(page, onShown = { covered = true }) { if (keep) StarBook.read(Save(ctx), page.code); onSolved() }
        }
    }
}

@Composable
private fun StarBoard(sky: Sky, onClose: (() -> Unit)?, sinkTo: SinkTarget?, story: List<String>?, onSolved: () -> Unit, demo: Boolean = false,
                       /** Solving it counts its rules as known (Skies.markSeen); off for the DEV list. */ keep: Boolean = true) {
    val n = sky.n
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val tm = rememberTextMeasurer()
    var board by remember { mutableStateOf(SkyBoard.start(sky)) }
    var cur by remember { mutableIntStateOf(-1) }           // star the finger is drawing from
    var finger by remember { mutableStateOf<Offset?>(null) }
    var press by remember { mutableIntStateOf(-1) }         // dark star the finger last touched without linking
    var turning by remember { mutableStateOf(false) }       // the finger turns the sky (a drag that starts on empty sky)
    var turnYaw by remember { mutableStateOf(0f) }          // how far the player turned the sky (SkyCam)
    var turnPitch by remember { mutableStateOf(0f) }
    var turnV by remember { mutableStateOf(Offset.Zero) }   // its spin once the finger lets go, rad/s (x = yaw, y = pitch)
    var turnNs by remember { mutableLongStateOf(0L) }       // when the finger last moved the sky
    var turnedAt by remember { mutableLongStateOf(-100_000L) } // when the player last turned the sky
    var edgeTick by remember { mutableStateOf(false) }      // the turn reached its end (one soft tick per drag)
    var openedAt by remember { mutableLongStateOf(0L) }      // the first frame: the opening swing runs from there
    var swingOff by remember { mutableStateOf(false) }      // the finger caught the opening swing
    val firstHint = remember { BooleanArray(1) }            // the first lesson's pointer was shown
    val swingSide = remember { if (Random.nextBoolean()) 1f else -1f }
    var solved by remember { mutableStateOf(false) }
    var solvedAt by remember { mutableLongStateOf(0L) }
    var hurry by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(0L) }
    var lastAct by remember { mutableLongStateOf(0L) }
    var toast by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var hint by remember { mutableStateOf<SkyLink?>(null) }
    var hintUndo by remember { mutableStateOf(false) }      // the board can't be solved any more: point at Undo
    var hintBusy by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var moveAt by remember { mutableLongStateOf(-100_000L) } // the last link: planets move, blinking stars change
    val appear = remember { Animatable(0f) }
    val pullBack = remember { Animatable(0f) }
    val flash = remember { Animatable(0f) }
    val nameIn = remember { Animatable(0f) }
    val sink = remember { Animatable(0f) }   // 0..1: the finished constellation sinks onto the painted floor circle ([sinkTo])
    val litAt = remember { LongArray(n) { -100_000L } }     // when each star lit (bloom)
    val denyAt = remember { LongArray(n) { -100_000L } }    // when each star refused a link (shake)
    val showAt = remember { LongArray(n) { -100_000L } }    // when a star hidden in the nebula appeared
    val beams = remember { ArrayList<Beam>() }
    val linkAt = remember { ArrayList<Long>() }              // when each link of the board was made (light runs along it)
    val ctxA = LocalContext.current
    var art by remember { mutableStateOf<SkyArt.Layers?>(null) }   // the deep sky: nebula layers and star dust
    val artIn = remember { Animatable(0f) }
    val starPx = remember { arrayOfNulls<Any>(2) }          // star dust in px for the last canvas size
    val proj = remember { Array(n) { Offset.Zero } }
    val depth = remember { FloatArray(n) { 1f } }           // perspective scale per star: >1 near the camera, <1 far
    val cover = remember { FloatArray(n) }                  // how much a nearer star covers each star on screen (1 = hidden)
    val order = remember { IntArray(n) { it } }             // stars from far to near: a near star is drawn over the one behind
    val coveredOnce = remember { BooleanArray(n) }          // a hidden star has been out of sight since the opening swing
    val foundAt = remember { LongArray(n) { -100_000L } }   // when a star hidden behind another came into view
    val spot = remember { arrayOfNulls<Offset>(1) }         // where the turning pointer shows: an empty part of the sky
    val pj = remember { FloatArray(3) }
    var kPx by remember { mutableStateOf(1f) }              // screen px per sky unit at rest
    var cardBottom by remember { mutableStateOf(0f) }       // where the rule card ends: the sky is fitted below it
    val bg = remember {
        val r = Random(7)
        List(320) { floatArrayOf((r.nextFloat() * 2 - 1) * 3f, (r.nextFloat() * 2 - 1) * 2f, 0.3f + r.nextFloat() * 6f, r.nextFloat()) }
    }
    var camZ by remember { mutableStateOf(0f) }
    var camT by remember { mutableStateOf(0f) }             // camera sway clock: slows while the finger is down
    val litCount = board.litCount()
    val progress = litCount / n.toFloat()
    val ctx = LocalContext.current
    // The lesson: the rule this puzzle was made to teach, or a rule this player hasn't had yet (saves from before the
    // 2026-12-24 curve meet the rules that moved one at a time, see SkyBook.pickFor).
    val teach = remember { if (story != null) null else sky.teach ?: (sky.mechs - Skies.seen(Save(ctx)) - SkyPlan.BASICS).firstOrNull() }
    val intro = story ?: teach?.let { SkyRules.lines(it) } ?: emptyList()
    val chips = if (story == null) SkyRules.chips(sky) else emptyList()
    // The opening swing, 1 to 0: the sky opens turned and swings round to the front, so its depth shows at once.
    fun swingNow(): Float = if (swingOff) 0f else if (openedAt == 0L) 1f else
        1f - FastOutSlowInEasing.transform(((now - openedAt - 200) / 1700f).coerceIn(0f, 1f))
    // The prologue's first circle teaches turning the sky, step by step.
    val turnLesson = story != null && sky.teach == Mech.BEHIND
    val moves = remember(board) { board.moves() }
    // Every link the player can see is made and a dark star still hides behind another: show how to turn the sky.
    val hiddenDark = !solved && (0 until n).any { sky.behind[it] >= 0 && !board.lit(it) && cover[it] > 0.5f }
    val turnPrompt = hiddenDark && swingNow() == 0f && moves.none { !it.align && cover[it.a] < 0.5f && cover[it.b] < 0.5f }
    val card = when {
        // Raphael 2026-12-25: just say it, nothing more.
        turnPrompt -> listOf("Stars are sometimes **hidden**.", "→ Swipe the screen to rotate the camera.")
        turnLesson && board.links.isNotEmpty() && !solved && (0 until n).any { sky.behind[it] >= 0 && !board.lit(it) } -> listOf("Now light the star you found.")
        else -> intro
    }
    // Where the stars sit at rest (the sky chart), to fit them into the room left by the card and the buttons.
    val bounds = remember(sky) {
        floatArrayOf(sky.stars.minOf { it.x }, sky.stars.maxOf { it.x }, sky.stars.minOf { it.y }, sky.stars.maxOf { it.y })
    }
    val showGoal = sky.kind == SkyKind.STORY || (sky.kind == SkyKind.MAIN && sky.stage < 4)
    val density = view.resources.displayMetrics.density
    // In a lesson, the stars that carry the new rule pulse for a while, so nobody has to guess where to look.
    val focus = remember { lessonStars(sky, teach) }

    LaunchedEffect(Unit) { appear.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    LaunchedEffect(sky.con) {
        art = withContext(Dispatchers.Default) { SkyArt.make(ctxA, sky.con) }
        artIn.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }

    fun say(text: String) { toast = text to now }

    fun link(l: SkyLink) {
        val before = board
        if (solved || !(if (l.align) before.alignLegal(l.a, l.b) else before.legal(l.a, l.b))) return
        val after = before.plus(l)
        board = after
        moveAt = now; lastAct = now
        val newly = (0 until n).filter { !before.lit(it) && after.lit(it) }
        // The light runs along the new link first; the star it reaches lights when it arrives.
        while (linkAt.size >= after.links.size) linkAt.removeAt(linkAt.lastIndex)
        while (linkAt.size < after.links.size) linkAt += now
        newly.forEach { litAt[it] = now + TRAVEL }
        for (i in 0 until n) if (before.hidden(i) && !after.hidden(i)) showAt[i] = now
        // What the link set off: twins, bursts, a crystal breaking, a gift's dot coming home, light jumping across.
        var special = false
        for (i in newly) {
            val tw = sky.twin[i]
            if (tw >= 0 && tw != l.b && after.lit(tw) && i != l.b) { beams += Beam(tw, i, now, LILAC); special = true }
            for (b in 0 until n) if (sky.burst[b]?.contains(i) == true && after.lit(b)) { beams += Beam(b, i, now, EMBER); special = true }
            if (sky.isCrystal(i)) { special = true; Sfx.play(R.raw.sfx_found, 0.6f, 0.8f); view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
        }
        if (!l.align && sky.gift[l.b]) { beams += Beam(l.b, l.a, now + 250, TURQ, bead = true); Sfx.play(R.raw.sfx_found, 0.35f, 1.4f) }
        if (l.align) { beams += Beam(l.a, l.b, now, LILAC); Sfx.play(R.raw.sfx_spell, 0.35f, 1.2f); view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
        if (special) Sfx.play(R.raw.sfx_whoosh, 0.25f, 1.3f)
        val k = after.litCount() - 1
        // A rising chime for each star lit; a soft tick for half of a double ring.
        if (newly.isNotEmpty()) Sfx.play(R.raw.sfx_make, 0.45f, 2f.pow((SCALE[k.coerceIn(0, SCALE.lastIndex)] - 7) / 12f))
        else Sfx.play(R.raw.sfx_tap, 0.5f)
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        hint = null; hintUndo = false
        if (after.solved()) {
            solved = true; cur = -1; finger = null; solvedAt = now; toast = null
            if (keep) { Skies.markSeen(ctx, sky); StarBonus.record(Save(ctx), sky) }
            // The sky turns back to the front, so the figure shows as the chart draws it.
            turnV = Offset.Zero
            scope.launch {
                val y0 = turnYaw; val p0 = turnPitch
                Animatable(0f).animateTo(1f, tween(800, easing = FastOutSlowInEasing)) { turnYaw = y0 * (1f - value); turnPitch = p0 * (1f - value) }
            }
            scope.launch {
                delay(700)         // links flash gold in a wave, the constellation's real lines start to draw in
                Sfx.play(R.raw.sfx_spell, 0.35f, 0.8f)   // ...and the magic circle draws itself around them
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                delay(550)
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                Sfx.play(R.raw.sfx_wake, 0.75f)
                launch { flash.snapTo(1f); flash.animateTo(0f, tween(1400)) }
                nameIn.animateTo(1f, tween(600))
                var waited = 0
                while (waited < 1800 && !hurry) { delay(50); waited += 50 }
                launch { nameIn.animateTo(0f, tween(500)) }
                if (sinkTo != null) {
                    // Everything shrinks, flattens and slides down onto the floor circle, fading out at the end.
                    sink.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                } else {
                    pullBack.animateTo(1f, tween(500)); pullBack.animateTo(0f, tween(1000))
                    delay(250)
                }
                onSolved()
            }
        } else if (after.moves().isEmpty()) {
            scope.launch {
                delay(500)
                if (board === after && !solved) { hintUndo = true; say("No energy left. Tap **Undo**.") }
            }
        }
    }

    fun askHint() {
        if (hintBusy || solved) return
        hintBusy = true
        val snapshot = board.links
        scope.launch {
            val h = withContext(Dispatchers.Default) { SkySolver.hint(sky, snapshot) }
            hintBusy = false
            if (board.links != snapshot) return@launch
            when (h) {
                is SkySolver.Hint.Link -> {
                    hint = h.link; hintUndo = false
                    say(when {
                        h.link.align -> "**Rotate the camera** until the two **pulsing** stars meet."
                        cover[h.link.a] > 0.5f || cover[h.link.b] > 0.5f -> "A star is **hidden**. **Swipe** the screen to rotate the camera."
                        else -> "Drag from the **pulsing** star to the one it points at."
                    })
                }
                SkySolver.Hint.Undo -> { hint = null; hintUndo = true; say("This way can't light every star. Tap **Undo**.") }
                SkySolver.Hint.Unknown -> { hint = null; hintUndo = board.links.isNotEmpty(); say(if (board.links.isEmpty()) "Start from a **lit** star." else "Try **Undo** and another way.") }
            }
        }
    }

    // DEV: the puzzle plays its own solution, to watch the links and the payoff.
    if (demo) LaunchedEffect(Unit) {
        delay(1800)
        for (l in sky.solution) { if (solved) break; link(l); delay(750) }
    }

    // Idle for a while: show the next link (the hint is always free).
    LaunchedEffect(lastAct, board) {
        delay(18_000)
        if (!solved && hint == null && !hintUndo) askHint()
    }

    val stone = remember { StoneLine(ctx) }   // stone under the finger while it draws a line
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { stone.stop() } }
    LaunchedEffect(Unit) {
        var last = 0L
        var was: Offset? = null
        val alignPx = 16f * density
        while (true) withFrameMillis {
            if (last == 0L) { last = it; lastAct = it; openedAt = it }
            val dt = (it - last) / 1000f; last = it; now = it
            val f = if (dragging && !turning && cur >= 0 && !solved) finger else null
            val f0 = was; was = f
            stone.step(dt, if (f != null && f0 != null && dt > 0f) (f - f0).getDistance() / density / dt else 0f)
            camT += dt * (if (dragging) 0.25f else 1f)
            camZ += dt * (0.35f + 0.3f * progress - 9f * pullBack.value)   // the starfield speeds up as stars light
            if (!turning && !solved && dt > 0f) {
                // Let go: the sky glides on and slows down; past the end of the turn it springs back.
                var v = turnV
                if (abs(v.x) > 0.01f || abs(v.y) > 0.01f) {
                    turnYaw += v.x * dt; turnPitch += v.y * dt
                    v *= kotlin.math.exp(-4f * dt)
                } else v = Offset.Zero
                val back = 1f - kotlin.math.exp(-14f * dt)
                if (abs(turnYaw) > SkyCam.YAW) { val lim = if (turnYaw > 0f) SkyCam.YAW else -SkyCam.YAW; turnYaw += (lim - turnYaw) * back; if (v.x * turnYaw > 0f) v = Offset(0f, v.y) }
                if (abs(turnPitch) > SkyCam.PITCH) { val lim = if (turnPitch > 0f) SkyCam.PITCH else -SkyCam.PITCH; turnPitch += (lim - turnPitch) * back; if (v.y * turnPitch > 0f) v = Offset(v.x, 0f) }
                turnV = v
            }
            // A star hidden behind another comes into view: a soft chime, and in the first lesson the pointer moves to it.
            // The first circle of the game: once the sky faces front, a pointer from the bright star to the dark one.
            if ((turnLesson || (story != null && sky.stage == 1)) && !firstHint[0] && swingNow() == 0f && board.links.isEmpty()) {
                firstHint[0] = true
                (SkySolver.hint(sky, emptyList()) as? SkySolver.Hint.Link)?.let { h -> hint = h.link }
            }
            if (swingNow() == 0f && !solved) for (i in 0 until n) {
                if (sky.behind[i] < 0 || board.lit(i)) continue
                if (cover[i] > 0.6f) coveredOnce[i] = true
                else if (coveredOnce[i] && cover[i] < 0.3f && now - foundAt[i] > 4000) {
                    val first = foundAt[i] < 0
                    foundAt[i] = now
                    if (first) {
                        Sfx.play(R.raw.sfx_found, 0.4f, 1.5f); view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        if (turnLesson) (SkySolver.hint(sky, board.links) as? SkySolver.Hint.Link)?.let { h -> hint = h.link }
                    }
                }
            }
            // Alignments: when a lit marked star covers its dark partner on screen, the light jumps across.
            if (!solved && swingNow() == 0f) for ((p, q) in sky.aligns) {
                val d = hypot(proj[p].x - proj[q].x, proj[p].y - proj[q].y)
                if (d < alignPx) {
                    val b = board
                    if (b.alignLegal(p, q)) link(SkyLink(p, q, true)) else if (b.alignLegal(q, p)) link(SkyLink(q, p, true))
                }
            }
            beams.removeAll { b -> it - b.t0 > 1200 }
        }
    }

    if (onClose != null) BackHandler { if (!solved) onClose() }

    fun undo() {
        if (board.links.isEmpty() || solved) return
        board = SkyBoard.of(sky, board.links.dropLast(1))
        moveAt = now; hint = null; hintUndo = false
        Sfx.play(R.raw.sfx_click, 0.5f); lastAct = now
    }

    fun nearest(p: Offset, extra: Float): Int {
        var best = -1; var bd = Float.MAX_VALUE
        val b = board
        proj.forEachIndexed { i, s ->
            if (b.hidden(i) || cover[i] > 0.5f) return@forEachIndexed
            val r = 6f * density * depth[i]
            val d = hypot(p.x - s.x, p.y - s.y)
            if (d < extra + r * 1.5f && d < bd) { bd = d; best = i }
        }
        return best
    }

    /** Where a drag may start: any lit star, or only the comet's head once the stroke has begun. */
    fun canStart(s: Int): Boolean { val b = board; val h = b.head(); return s >= 0 && b.lit(s) && (h < 0 || h == s) }

    Box(Modifier.fillMaxSize().background(Color(0xFF040814).copy(alpha = appear.value * (1f - sink.value)))   // opaque: nothing of the scene shows through
        .pointerInput(Unit) {
            detectTapGestures { p ->
                if (solved) { hurry = true; return@detectTapGestures }
                // A tap on a star says what to do with it.
                val s = nearest(p, 36.dp.toPx())
                if (s < 0) { say("**Swipe** the screen to rotate the camera."); return@detectTapGestures }
                val b = board
                val h = b.head()
                when {
                    (0 until n).any { sky.behind[it] == s && !b.lit(it) && cover[it] > 0.5f } ->
                        say("A star is **hidden** behind this one. **Swipe** the screen to rotate the camera.")
                    sky.isCrystal(s) && !b.lit(s) -> say(SkyRules.lines(Mech.CRYSTAL).joinToString(" "))
                    b.lit(s) && h >= 0 && h != s -> say("Keep going from the **comet**.")
                    b.lit(s) -> if (b.left(s) > 0) say("**Drag** from this star to a dark star.") else { say(NO_ENERGY); denyAt[s] = now; Sfx.play(R.raw.sfx_tap, 0.35f, 0.7f) }
                    sky.blink[s] >= 0 && !b.awake(s) -> say("That star is **dim** right now. It brightens after the next line.")
                    else -> { say("Start from a **lit** star and drag to this one."); denyAt[s] = now }
                }
            }
        }
        .pointerInput(Unit) {
            // Generous where a drag starts and ends; tighter for the stars a drag only passes, so a long drag across the
            // sky doesn't pick up stars on its way by accident.
            val snap = 36.dp.toPx()
            val pass = 18.dp.toPx()
            detectDragGestures(
                onDragStart = { p ->
                    if (!solved) {
                        dragging = true; finger = p; lastAct = now
                        val s = nearest(p, snap)
                        cur = if (canStart(s)) s else -1
                        press = if (s >= 0 && cur < 0) s else -1
                        // A drag that starts on empty sky turns it, in every puzzle.
                        turning = s < 0
                        if (turning) {
                            turnV = Offset.Zero; turnNs = System.nanoTime(); edgeTick = false
                            // Caught during the opening swing: the sky stays where the finger took it.
                            val sv = swingNow()
                            if (sv > 0f) { turnYaw += sv * SWING_YAW * swingSide; turnPitch += sv * SWING_PITCH; swingOff = true }
                        }
                    }
                },
                onDragEnd = {
                    // Let go near a star it can link to: link it. Let go on a star that refused: say why, and shake it.
                    val b = board
                    if (!solved && !turning) {
                        val f = finger
                        val s = if (f != null) nearest(f, snap) else -1
                        val t = if (press >= 0) press else s
                        when {
                            cur >= 0 && s >= 0 && s != cur && b.legal(cur, s) -> link(SkyLink(cur, s))
                            t >= 0 && t != cur && !b.lit(t) -> {
                                val why = b.reason(cur, t)
                                if (why.isNotEmpty()) { say(why); denyAt[if (why == NO_ENERGY && cur >= 0) cur else t] = now; Sfx.play(R.raw.sfx_tap, 0.35f, 0.7f) }
                            }
                        }
                    }
                    // A finger that stopped before letting go leaves the sky still; a flick sends it gliding.
                    if (turning) { turnedAt = now; if (System.nanoTime() - turnNs > 70_000_000L) turnV = Offset.Zero }
                    cur = -1; finger = null; press = -1; dragging = false; turning = false
                },
                onDragCancel = { if (turning) turnV = Offset.Zero; cur = -1; finger = null; press = -1; dragging = false; turning = false },
            ) { ch, delta ->
                val p = ch.position; lastAct = now
                if (solved) return@detectDragGestures
                if (turning) {
                    // Turning the sky: the near stars follow the finger, the far ones go the other way. Past the end of
                    // the turn the sky resists, and springs back when let go.
                    val dy = -delta.x / kPx * 0.55f; val dp = delta.y / kPx * 0.55f
                    val y0 = turnYaw; val p0 = turnPitch
                    turnYaw = rubber(turnYaw, dy, SkyCam.YAW); turnPitch = rubber(turnPitch, dp, SkyCam.PITCH)
                    val ns = System.nanoTime(); val sec = ((ns - turnNs) / 1e9f).coerceIn(0.004f, 0.05f); turnNs = ns
                    val inst = Offset((turnYaw - y0) / sec, (turnPitch - p0) / sec)
                    turnV = (turnV * 0.6f + inst * 0.4f).let { v -> Offset(v.x.coerceIn(-3f, 3f), v.y.coerceIn(-3f, 3f)) }
                    turnedAt = now
                    val atEdge = abs(turnYaw) > SkyCam.YAW || abs(turnPitch) > SkyCam.PITCH
                    if (atEdge && !edgeTick) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    edgeTick = atEdge
                    return@detectDragGestures
                }
                finger = p
                val b = board
                val s = nearest(p, pass)
                if (s < 0 || s == cur) { if (s < 0) press = -1; return@detectDragGestures }
                when {
                    cur >= 0 && b.legal(cur, s) -> { link(SkyLink(cur, s)); press = -1; cur = if (canStart(s)) s else -1 }
                    canStart(s) -> { cur = s; press = -1 }   // any lit star the finger reaches becomes the new start
                    else -> press = s
                }
            }
        }) {
        Canvas(Modifier.fillMaxSize().graphicsLayer {
            val e = sink.value
            if (e > 0f && sinkTo != null) {
                val (to, rx) = sinkTo(size.width, size.height)
                val sx = 1f + (rx * 2f * 0.9f / size.width - 1f) * e
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.53f)
                translationX = (to.x - size.width / 2f) * e
                translationY = (to.y - size.height * 0.53f) * e
                scaleX = sx
                scaleY = 1f + (rx * 2f * 0.9f / size.width * 0.3f - 1f) * e
                alpha = 1f - ((e - 0.6f) / 0.4f).coerceIn(0f, 1f)
            }
        }) {
            val b = board
            val a = appear.value
            // The sky fills the room between the rule card and the buttons (rings and dots need a little more below).
            val top = (cardBottom + 22.dp.toPx()).coerceAtLeast(64.dp.toPx())
            val bottom = (size.height - 30.dp.toPx()).coerceAtLeast(top + 120.dp.toPx())
            val left = 118.dp.toPx(); val right = size.width - 118.dp.toPx()
            val c = Offset(size.width / 2f, (top + bottom) / 2f)
            // The chart fills the room (a turned sky pulls back to stay inside, see below); a small sky is not blown up
            // past a comfortable size.
            val bw = (bounds[1] - bounds[0]).coerceAtLeast(0.4f) + 0.10f
            val bh = (bounds[3] - bounds[2]).coerceAtLeast(0.3f) + 0.06f
            val k = min(min((right - left) / bw, (bottom - top) / bh), (bottom - top) * 1.1f)
            kPx = k
            val f = min(size.width, size.height) * 0.62f
            val t = now / 1000f
            val since = if (solved) now - solvedAt else 0L
            // The camera: the player's turn, plus the opening swing (used by the deep sky's parallax and by the stars below).
            val sw = swingNow()
            val yaw = turnYaw + sw * SWING_YAW * swingSide
            val pitch = turnPitch + sw * SWING_PITCH
            // The payoff lights the whole sky up: 0 before, 1 at the flash, then it settles at half.
            val payoff = if (!solved) 0f else ((since - 900) / 350f).coerceIn(0f, 1f) * (1f - 0.5f * ((since - 1250) / 1600f).coerceIn(0f, 1f))
            val skyFade = a * (1f - (sink.value * 1.6f).coerceAtMost(1f))

            // Deep sky: a painted sky far away, star dust, painted gas wisps nearer, each moving a little more as the sky turns.
            art?.let { L ->
                val ai = artIn.value * skyFade
                fun layer(img: androidx.compose.ui.graphics.ImageBitmap, par: Float, alpha: Float, mode: BlendMode = BlendMode.SrcOver) {
                    // Covers the screen with room to slide: up to 0.9 rad of turn at this layer's depth.
                    val aspect = img.width / img.height.toFloat()
                    val wPx = maxOf(size.width * (1f + 1.8f * par), size.height * (1f + 1.8f * par) * aspect)
                    val hPx = wPx / aspect
                    // Far layers move the way the far stars do when the sky turns; plus a slow idle drift, bounded.
                    val dx = (yaw - 0.25f * sin(camT * 0.04f)) * par * size.width
                    val dy = -pitch * par * size.height
                    drawImage(img, IntOffset.Zero, IntSize(img.width, img.height),
                        IntOffset((size.width / 2f - wPx / 2f + dx).toInt(), (size.height / 2f - hPx / 2f + dy).toInt()),
                        IntSize(wPx.toInt(), hPx.toInt()), alpha = alpha.coerceIn(0f, 1f), blendMode = mode, filterQuality = FilterQuality.Low)
                }
                // The far painting: taller than the screen, wider still (3:1); each constellation starts on its own part of it.
                // Kept a little dark so the puzzle's stars and lines stand out; it brightens with the payoff.
                run {
                    val img = L.far; val par = 0.05f
                    val aspect = img.width / img.height.toFloat()
                    val hPx = maxOf(size.height * 1.12f, size.width * (1f + 2f * par) / aspect)
                    val wPx = hPx * aspect
                    val margin = par * 0.9f * size.width
                    val slack = (wPx - size.width - 2f * margin).coerceAtLeast(0f)
                    val x0 = (size.width - wPx) / 2f + slack * (L.farAt - 0.5f) * 0.9f
                    val dx = (yaw - 0.25f * sin(camT * 0.04f)) * par * size.width
                    val dy = -pitch * par * size.height
                    drawImage(img, IntOffset.Zero, IntSize(img.width, img.height),
                        IntOffset((x0 + dx).toInt(), (size.height / 2f - hPx / 2f + dy).toInt()), IntSize(wPx.toInt(), hPx.toInt()),
                        alpha = (ai * (0.62f + 0.12f * progress + 0.26f * payoff)).coerceIn(0f, 1f), filterQuality = FilterQuality.Low)
                }
                // A calm, darker middle where the constellation sits.
                drawRect(Brush.radialGradient(listOf(Color(0xFF02030A).copy(alpha = 0.5f * ai * (1f - 0.6f * payoff)), Color.Transparent), c, min(size.width, size.height) * 0.75f))
                // Star dust: one draw call per colour and size; it twinkles group by group.
                val dw = size.width * 1.2f; val dh = size.height * 1.2f
                val cache = starPx[0] as? Pair<*, *>
                @Suppress("UNCHECKED_CAST")
                val pts = if (cache?.first == size) cache.second as List<List<Offset>> else
                    L.stars.map { g -> g.map { o -> Offset(o.x * dw, o.y * dh) } }.also { starPx[0] = size to it }
                translate(size.width / 2f - dw / 2f + (yaw - 0.25f * sin(camT * 0.04f)) * 0.08f * size.width, size.height / 2f - dh / 2f - pitch * 0.08f * size.height) {
                    pts.forEachIndexed { gi, g ->
                        val tw = 0.65f + 0.35f * sin(t * (0.9f + gi * 0.23f) + gi * 1.7f)
                        drawPoints(g, PointMode.Points, L.starCols[gi].copy(alpha = (0.45f * tw * ai).coerceIn(0f, 1f)),
                            strokeWidth = L.starSize[gi].dp.toPx(), cap = StrokeCap.Round)
                    }
                    L.bright.forEach { bs ->
                        val bp = Offset(bs[0] * dw, bs[1] * dh)
                        val tw = 0.6f + 0.4f * sin(t * 1.3f + bs[0] * 40f)
                        val rr = bs[2] * 6.dp.toPx()
                        val col = L.starCols[bs[3].toInt()]
                        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.35f * tw * ai), Color.Transparent), bp, rr), rr, bp, blendMode = BlendMode.Plus)
                        drawCircle(col.copy(alpha = 0.8f * tw * ai), bs[2] * 1.1.dp.toPx(), bp)
                    }
                }
                // Gas wisps in front, each piece at its own depth, added as light. They keep their place in the painting,
                // spread over a frame a little bigger than the screen (cut sides land off screen, and are faded too).
                if (L.wisps.isNotEmpty()) {
                    val fw = size.width * 1.3f; val fh = size.height * 1.12f
                    val sc = fw / 2172f
                    val wa = (ai * (0.62f + 0.15f * progress + 0.3f * payoff)).coerceIn(0f, 1f)
                    L.wisps.forEach { w ->
                        val dx = (yaw - 0.25f * sin(camT * 0.04f)) * w.par * size.width
                        val dy = -pitch * w.par * size.height
                        val pw = w.img.width * sc; val ph = w.img.height * sc
                        // Anchor: the piece's side nearest the frame's edge stays on that edge.
                        val ax = (size.width - fw) / 2f + (if (w.x + w.w / 2f < 0.5f) w.x * fw else (w.x + w.w) * fw - pw)
                        val ay = (size.height - fh) / 2f + (if (w.y + w.h / 2f < 0.5f) w.y * fh else (w.y + w.h) * fh - ph)
                        drawImage(w.img, IntOffset.Zero, IntSize(w.img.width, w.img.height), IntOffset((ax + dx).toInt(), (ay + dy).toInt()),
                            IntSize(pw.toInt(), ph.toInt()), alpha = wa, blendMode = BlendMode.Plus, filterQuality = FilterQuality.Low)
                    }
                }
                L.near?.let { nb -> layer(nb, 0.14f, ai * (0.55f + 0.15f * progress + 0.3f * payoff), if (L.nearAdd) BlendMode.Plus else BlendMode.SrcOver) }
            }
            // Edges sink into the dark, so the eye stays on the constellation.
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color(0xFF02030A).copy(alpha = 0.65f * skyFade)), c, size.width * 0.62f))

            // Background stars: wrap in depth around the camera; trail = where the star was a moment ago.
            val speed = 0.35f + 0.3f * progress - 9f * pullBack.value
            val bgf = f * 0.9f
            bg.forEach { s ->
                val span = 6f
                val z = ((s[2] - camZ) % span + span) % span + 0.25f
                val z2 = z + speed * (0.12f + 0.18f * pullBack.value)
                val p = Offset(c.x + s[0] / z * bgf, c.y + s[1] / z * bgf)
                val q = Offset(c.x + s[0] / z2.coerceAtLeast(0.2f) * bgf, c.y + s[1] / z2.coerceAtLeast(0.2f) * bgf)
                val near = (1f - z / 6.3f).coerceIn(0f, 1f)
                val col = Color(0xFF9CC8FF).copy(alpha = a * (0.12f + 0.45f * near) * (0.7f + 0.3f * sin(t * 2f + s[3] * 9f)))
                drawLine(col, q, p, (0.6f + 1.4f * near).dp.toPx(), StrokeCap.Round)
            }

            // Puzzle camera (SkyCam, shared with the level generator): at rest each star sits exactly where the sky chart
            // puts it; turning swings each star around its real depth.
            val cb = Offset((bounds[0] + bounds[1]) / 2f, (bounds[2] + bounds[3]) / 2f)
            var ex = 1f; var ey = 1f
            sky.stars.forEachIndexed { i, s ->
                SkyCam.project(s.x, s.y, s.z, yaw, pitch, pj)
                depth[i] = pj[2].pow(0.8f)
                val rel = Offset((pj[0] - cb.x) * k, (pj[1] - cb.y) * k)
                proj[i] = rel
                ex = maxOf(ex, abs(rel.x)); ey = maxOf(ey, abs(rel.y))
            }
            // A turned sky that would spill past the buttons or the card pulls back a little, so every star stays in reach.
            val fit = minOf(1f, ((right - left) / 2f + 8.dp.toPx()) / ex, ((bottom - top) / 2f + 6.dp.toPx()) / ey)
            for (i in 0 until n) {
                var p = c + proj[i] * fit
                val sk = (now - denyAt[i]) / 400f
                if (sk in 0f..1f) p += Offset(sin(sk * 40f) * 6.dp.toPx() * (1f - sk), 0f)
                proj[i] = p
            }
            SkyProbe.proj = proj
            fun rad(i: Int) = 6.dp.toPx() * depth[i]
            // A star right behind a nearer one is out of sight (and out of reach) until the sky turns.
            for (i in 0 until n) {
                var cv = 0f
                for (j in 0 until n) {
                    if (j == i || depth[j] <= depth[i] + 0.02f || b.hidden(j)) continue
                    val rj = rad(j)
                    val sep = hypot(proj[i].x - proj[j].x, proj[i].y - proj[j].y)
                    cv = maxOf(cv, 1f - ((sep - rj * 0.9f) / (rj * 1.6f)).coerceIn(0f, 1f))
                }
                cover[i] = cv
            }
            // Far stars first.
            for (q in 1 until n) { val v = order[q]; var w = q - 1; while (w >= 0 && depth[order[w]] > depth[v]) { order[w + 1] = order[w]; w-- }; order[w + 1] = v }
            fun seen(i: Int): Float = if (b.hidden(i)) 0f else ((now - showAt[i]) / 900f).coerceIn(0f, 1f).let { if (showAt[i] < 0) 1f else it }

            // A line whose width follows perspective (thick at its near end) and whose colour runs from one star's to the other's.
            fun taper(i: Int, j: Int, w: Float, c0: Color, c1: Color, alpha: Float, upTo: Float = 1f) {
                val p0 = proj[i]; val p1 = proj[j]; val s0 = depth[i]; val s1 = depth[j]
                val segs = 10
                for (q in 0 until segs) {
                    val u0 = q / segs.toFloat(); if (u0 >= upTo) break
                    val u1 = min((q + 1) / segs.toFloat(), upTo); val um = (u0 + u1) / 2f
                    val sc = s0 + (s1 - s0) * um
                    drawLine(lerp(c0, c1, um).copy(alpha = alpha), p0 + (p1 - p0) * u0, p0 + (p1 - p0) * u1, w * sc * sc, StrokeCap.Round)
                }
            }

            // Ties drawn under everything: crystal threads, twin threads, the planet's path, the comet's ring.
            if (!solved) {
                for (i in 0 until n) sky.seal[i]?.let { seal ->
                    if (b.lit(i)) return@let
                    seal.forEach { j ->
                        if (b.hidden(j)) return@forEach
                        val on = b.lit(j)
                        drawLine((if (on) GOLD else RUBY).copy(alpha = (if (on) 0.55f else 0.30f) * a), proj[i], proj[j], (if (on) 1.6f else 1.1f).dp.toPx(),
                            pathEffect = if (on) null else PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())))
                    }
                }
                for (i in 0 until n) { val j = sky.twin[i]; if (j > i && seen(i) > 0f && seen(j) > 0f) {
                    val on = b.lit(i) && b.lit(j)
                    drawLine(LILAC.copy(alpha = (if (on) 0.2f else 0.5f) * a), proj[i], proj[j], 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 6.dp.toPx()), -t * 20f))
                } }
                if (sky.planet.isNotEmpty()) {
                    val tr = sky.planet
                    for (q in tr.indices) {
                        val p0 = proj[tr[q]]; val p1 = proj[tr[(q + 1) % tr.size]]
                        if (p0 == p1) continue
                        drawLine(PLANET_A.copy(alpha = 0.22f * a), p0, p1, 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 7.dp.toPx())))
                    }
                }
                if (sky.comet) {
                    val h = b.head()
                    val heads = if (h >= 0) listOf(h) else (0 until n).filter { b.lit(it) && b.left(it) > 0 }
                    // The ring is true when the sky faces front; once turned it fades, and each star in reach gets a mark.
                    val front = (1f - maxOf(abs(yaw) / 0.18f, abs(pitch) / 0.14f)).coerceIn(0f, 1f)
                    heads.forEach { hh ->
                        val pulse = 0.5f + 0.5f * sin(t * 2.4f)
                        if (front > 0f) drawCircle(TURQ.copy(alpha = (0.16f + 0.1f * pulse) * a * front), sky.reach * k * fit, proj[hh],
                            style = Stroke(1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()), t * 12f)))
                        if (front < 1f) for (j in 0 until n) if (j != hh && !b.lit(j) && sky.dist(hh, j) <= sky.reach && cover[j] < 0.5f)
                            drawCircle(TURQ.copy(alpha = (0.35f + 0.2f * pulse) * a * (1f - front)), rad(j) * 3.1f, proj[j], style = Stroke(1.4.dp.toPx()))
                    }
                }
                for ((p, q) in sky.aligns) {
                    if (b.aligned(p, q) || seen(p) < 1f || seen(q) < 1f) continue
                    val dd = hypot(proj[p].x - proj[q].x, proj[p].y - proj[q].y)
                    val close = (1f - dd / (120.dp.toPx())).coerceIn(0f, 1f)
                    if (close > 0f) drawLine(LILAC.copy(alpha = 0.5f * close * a), proj[p], proj[q], 1.5.dp.toPx(), StrokeCap.Round)
                }
            }

            // The hint: a pulsing ghost line with a bright bead running from the star to start from to its target.
            hint?.let { h ->
                val i = h.a; val j = h.b
                val pulse = 0.5f + 0.5f * sin(t * 5f)
                if (!h.align) {
                    taper(i, j, 2.5.dp.toPx(), TURQ, TURQ, (0.25f + 0.35f * pulse) * a)
                    dragPointer(proj[i], proj[j], t, a)
                }
                listOf(i, j).forEach { s -> drawCircle(TURQ.copy(alpha = (0.4f + 0.5f * pulse) * a), rad(s) * (3.0f + 0.6f * pulse), proj[s], style = Stroke(2.5.dp.toPx())) }
            }

            // Links: glow, bright core, and beads of light flowing from sender to receiver.
            b.links.forEachIndexed { li, l ->
                if (l.align) return@forEachIndexed
                val p = l.a; val q = l.b
                val c0 = colourOf(sky.stars[p].col).let { if (sky.stars[p].col == SkyCol.E) CREAM else it }; val c1 = colourOf(sky.stars[q].col)
                // On the payoff, a gold wave runs through the links in the order they were made.
                val wave = if (solved) (1f - abs(since / 350f - li * 0.6f / b.links.size.coerceAtLeast(1)) * 1.5f).coerceIn(0f, 1f) else 0f
                val fade = if (solved) (1f - ((since - 900) / 700f).coerceIn(0f, 1f) * 0.6f) else 1f
                // A new link: a head of light runs from the sender to the receiver, drawing the line behind it.
                val age = now - (linkAt.getOrNull(li) ?: -100_000L)
                val grow = FastOutSlowInEasing.transform((age / TRAVEL.toFloat()).coerceIn(0f, 1f))
                val fresh = (1f - (age - TRAVEL) / 700f).coerceIn(0f, 1f)
                if (fresh > 0f && grow >= 1f) taper(p, q, 22.dp.toPx(), c0, c1, 0.22f * fresh * a)
                taper(p, q, 10.dp.toPx(), lerp(c0, GOLD, wave), lerp(c1, GOLD, wave), (0.30f + 0.4f * wave) * a * fade, grow)
                taper(p, q, 2.6.dp.toPx(), Color.White, Color.White, 0.9f * a * fade, grow)
                if (grow < 1f) {
                    // One dot leaves the sender (its slot turns hollow) and runs along the new line to light the next star.
                    val sp = sky.stars[p]
                    val sent = b.links.take(li + 1).count { !it.align && it.a == p }
                    val slot = (sp.cap - sent).coerceIn(0, (sp.cap - 1).coerceAtLeast(0))
                    val from = if (sp.cap > 0) Offset(proj[p].x + (slot - (sp.cap - 1) / 2f) * 9.dp.toPx(),
                        proj[p].y + rad(p) * 2.3f + 9.dp.toPx() + (if (sp.need > 1) 4.dp.toPx() else 0f)) else proj[p]
                    val hp = from + (proj[q] - from) * grow
                    val hr = 12.dp.toPx()
                    drawCircle(Brush.radialGradient(listOf(c0.copy(alpha = 0.8f * a), Color.Transparent), hp, hr), hr, hp, blendMode = BlendMode.Plus)
                    drawCircle(c0.copy(alpha = a), 3.dp.toPx() * (1f + 0.5f * grow), hp)
                    return@forEachIndexed
                }
                for (j in 0 until 3) {
                    val u = ((t * 0.7f + j / 3f) % 1f)
                    val sc = depth[p] + (depth[q] - depth[p]) * u
                    drawCircle(lerp(c0, c1, u).copy(alpha = a * fade), 2.6.dp.toPx() * sc, proj[p] + (proj[q] - proj[p]) * u)
                }
            }

            // Payoff: the constellation's real lines draw in, star to star.
            if (solved && since > 350) {
                val up = ((since - 350) / 900f).coerceIn(0f, 1f)
                sky.lines.forEachIndexed { li, (p, q) ->
                    val start = li / sky.lines.size.toFloat() * 0.5f
                    val u = ((up - start) / 0.5f).coerceIn(0f, 1f)
                    if (u > 0f) {
                        taper(p, q, 20.dp.toPx(), GOLD, GOLD, 0.12f * a, u)
                        taper(p, q, 8.dp.toPx(), GOLD, GOLD, 0.35f * a, u)
                        taper(p, q, 2.2.dp.toPx(), Color(0xFFFFF0C8), Color(0xFFFFF0C8), a, u)
                    }
                }
            }

            // Payoff: a magic circle draws itself around the constellation, a shock of light rolls out, gold motes rise.
            if (solved) {
                val mid = Offset(proj.sumOf { it.x.toDouble() }.toFloat() / n, proj.sumOf { it.y.toDouble() }.toFloat() / n)
                val far = proj.maxOf { hypot(it.x - mid.x, it.y - mid.y) }
                val R = min(far + 36.dp.toPx(), size.height * 0.47f)
                val ru = ((since - 700) / 900f).coerceIn(0f, 1f)
                if (ru > 0f) {
                    val e = FastOutSlowInEasing.transform(ru)
                    val ringA = a * (0.55f + 0.45f * payoff)
                    val spin = t * 6f
                    // Outer ring sweeps round; its glow under it.
                    drawArc(GOLD.copy(alpha = 0.22f * ringA), -90f, 360f * e, false, mid - Offset(R, R), Size(R * 2, R * 2), style = Stroke(10.dp.toPx()), blendMode = BlendMode.Plus)
                    drawArc(Color(0xFFFFF0C8).copy(alpha = 0.9f * ringA), -90f, 360f * e, false, mid - Offset(R, R), Size(R * 2, R * 2), style = Stroke(2.dp.toPx()))
                    val inner = ((ru - 0.25f) / 0.75f).coerceIn(0f, 1f)
                    if (inner > 0f) {
                        drawCircle(GOLD.copy(alpha = 0.6f * inner * ringA), R * 0.9f, mid, style = Stroke(1.dp.toPx()))
                        // A band of round glyph dots between the two rings, turning slowly.
                        for (q in 0 until 24) {
                            val ang = Math.toRadians((q * 15f + spin).toDouble()).toFloat()
                            val dp = mid + Offset(cos(ang), sin(ang)) * (R * 0.95f)
                            drawCircle(GOLD.copy(alpha = inner * ringA * (if (q % 3 == 0) 0.95f else 0.5f)), (if (q % 3 == 0) 2.6f else 1.6f).dp.toPx(), dp)
                        }
                        drawCircle(LILAC.copy(alpha = 0.45f * inner * ringA), R * 0.66f, mid,
                            style = Stroke(1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx()), -spin * 3f)))
                        drawCircle(Brush.radialGradient(listOf(GOLD.copy(alpha = 0.10f * inner * ringA), Color.Transparent), mid, R), R, mid, blendMode = BlendMode.Plus)
                    }
                }
                // The shockwave at the flash.
                val sw = ((since - 1250) / 1000f).coerceIn(0f, 1f)
                if (sw > 0f && sw < 1f) {
                    val e = FastOutSlowInEasing.transform(sw)
                    val rr = R * 0.4f + (size.width * 0.75f) * e
                    drawCircle(Color(0xFFFFF0C8).copy(alpha = (1f - sw) * 0.55f * a), rr, mid, style = Stroke(14.dp.toPx() * (1f - sw) + 1f), blendMode = BlendMode.Plus)
                }
                // Gold motes rising off the figure's lines.
                if (since > 1250 && sky.lines.isNotEmpty()) for (q in 0 until 70) {
                    val life = 2200f
                    val st = 1250 + (q * 37) % 900
                    val u = ((since - st) / life)
                    if (u !in 0f..1f) continue
                    val (lp, lq) = sky.lines[q % sky.lines.size]
                    val along = ((q * 0.618f) % 1f)
                    val base = proj[lp] + (proj[lq] - proj[lp]) * along
                    val mp = base + Offset(sin(u * 6f + q) * 6.dp.toPx(), -u * 70.dp.toPx())
                    val al = (if (u < 0.15f) u / 0.15f else 1f - (u - 0.15f) / 0.85f) * a
                    drawCircle(Brush.radialGradient(listOf(GOLD.copy(alpha = 0.6f * al), Color.Transparent), mp, 5.dp.toPx()), 5.dp.toPx(), mp, blendMode = BlendMode.Plus)
                    drawCircle(Color(0xFFFFF0C8).copy(alpha = al), 1.4.dp.toPx(), mp)
                }
            }

            // Beams: twins lighting together, bursts, a jump between aligned stars, a gift's dot flying home.
            beams.forEach { bm ->
                val u = ((now - bm.t0) / 450f).coerceIn(0f, 1f)
                if (now < bm.t0) return@forEach
                val p0 = proj[bm.from]; val p1 = proj[bm.to]
                val head = p0 + (p1 - p0) * FastOutSlowInEasing.transform(u)
                val fadeB = 1f - ((now - bm.t0 - 450) / 600f).coerceIn(0f, 1f)
                if (bm.bead) {
                    drawCircle(Brush.radialGradient(listOf(bm.col.copy(alpha = 0.9f * fadeB * a), Color.Transparent), head, 12.dp.toPx()), 12.dp.toPx(), head)
                    drawCircle(bm.col.copy(alpha = fadeB * a), 3.dp.toPx(), head)
                } else {
                    drawLine(bm.col.copy(alpha = 0.35f * fadeB * a), p0, head, 9.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.85f * fadeB * a), p0, head, 2.dp.toPx(), StrokeCap.Round)
                    drawCircle(Brush.radialGradient(listOf(bm.col.copy(alpha = 0.9f * fadeB * a), Color.Transparent), head, 16.dp.toPx()), 16.dp.toPx(), head)
                }
            }

            // Rubber band from the active star to the finger; it snaps onto a star the link can reach.
            val fp = finger
            if (cur >= 0 && fp != null && !solved) {
                val tgt = (0 until n).firstOrNull { it != cur && b.legal(cur, it) && hypot(proj[it].x - fp.x, proj[it].y - fp.y) < 36.dp.toPx() + rad(it) * 1.5f }
                drawLine(colourOf(sky.stars[cur].col).copy(alpha = 0.75f * a), proj[cur], if (tgt != null) proj[tgt] else fp, 2.5.dp.toPx(), StrokeCap.Round)
            }

            // Stars.
            val sinceMove = ((now - moveAt) / 450f).coerceIn(0f, 1f)
            order.forEach starLoop@{ i ->
                val s = sky.stars[i]
                val vis = seen(i) * (1f - cover[i])
                // Nebula: a slow cloud over the stars it hides; it thins out once they show.
                if (sky.fog[i] != null) {
                    val cloud = if (b.hidden(i)) 1f else 1f - vis
                    if (cloud > 0f) nebulaCloud(proj[i], rad(i) * 7f, cloud * a, t, i)
                }
                if (vis <= 0f) return@starLoop
                val p = proj[i]; val r = rad(i)
                // Just found behind another star: a ring of light opens around it.
                val fu = (now - foundAt[i]) / 700f
                if (fu in 0f..1f) drawCircle(TURQ.copy(alpha = (1f - fu) * 0.8f * a * vis), r * (2.5f + 5f * FastOutSlowInEasing.transform(fu)), p, style = Stroke(2.5.dp.toPx() * (1f - fu) + 0.5f))
                val on = b.lit(i) && now >= litAt[i]
                val crystal = sky.isCrystal(i)
                val col = if (crystal && !on) RUBY else colourOf(s.col)
                val av = a * vis
                val pulse = 0.5f + 0.5f * sin(t * 2.2f + i)
                val bloom = ((now - litAt[i]) / 600f).let { if (it in 0f..1f) 1f - it else 0f }
                // Blinking stars: bright (takes a link) or dim, fading over after every link.
                val dim = if (sky.blink[i] >= 0 && !on) {
                    val awakeNow = b.awake(i)
                    val wasAwake = (b.t - 1 + sky.blink[i]) % 2 == 0 || b.t == 0
                    val from = if (wasAwake) 0f else 1f; val to = if (awakeNow) 0f else 1f
                    if (b.t == 0) to else from + (to - from) * sinceMove
                } else 0f
                // Where the finger can link to right now: a soft breathing ring.
                if (cur >= 0 && !solved && b.legal(cur, i))
                    drawCircle(col.copy(alpha = (0.25f + 0.35f * pulse) * av), r * 3.4f, p, style = Stroke(1.6.dp.toPx()))
                // A new rule's stars pulse during its lesson.
                if (!solved && i in focus && now - lastAct < 12_000 && b.links.size < 2) {
                    val ping = (t * 0.7f + i * 0.21f) % 1f
                    drawCircle(TURQ.copy(alpha = (1f - ping) * 0.5f * av), r * (3.0f + 3f * ping), p, style = Stroke(2.dp.toPx()))
                }
                // A soft dark pool behind each star keeps it readable over the bright nebula.
                drawCircle(Brush.radialGradient(listOf(Color(0xFF02030A).copy(alpha = 0.55f * av), Color.Transparent), p, r * 6f), r * 6f, p)
                val flare = if (solved) (1f - abs((since - i * 25f) / 300f - 1f)).coerceIn(0f, 1f) else 0f
                val halo = r * (4.2f + 3f * bloom + 3f * flare)
                drawCircle(Brush.radialGradient(listOf(col.copy(alpha = ((if (on) 0.55f + 0.4f * bloom else 0.16f * (1f - 0.6f * dim)) + 0.5f * flare) * av), Color.Transparent), p, halo), halo, p,
                    blendMode = if (on) BlendMode.Plus else BlendMode.SrcOver)
                // The light arriving: a ring of round sparks flies out of the star.
                if (bloom > 0f) for (q in 0 until 10) {
                    val ang = q * 0.628f + i
                    val e = 1f - bloom
                    val sp = p + Offset(cos(ang), sin(ang)) * (r * 2f + 26.dp.toPx() * FastOutSlowInEasing.transform(e))
                    drawCircle(col.copy(alpha = bloom * av), 1.8.dp.toPx() * bloom + 0.5f, sp)
                }
                // Source stars send out a slow ping, so the player sees where the light starts.
                if (s.src && !solved) {
                    val ping = (t * 0.6f + i * 0.37f) % 1f
                    drawCircle(col.copy(alpha = (1f - ping) * 0.55f * av), r * (2.4f + 3.5f * ping), p, style = Stroke(2.dp.toPx() * (1f - ping) + 0.5f))
                }
                if (crystal && !on) {
                    redCrystal(p, r * 2.0f, av, t + i)
                } else {
                    // The ring of its colour (an emerald's ring is half gold, half blue until both links arrive).
                    val ringA = (if (on) 0.40f else 0.70f * (1f - 0.55f * dim)) * av
                    val ringW = (if (on) 1f else 1.4f).dp.toPx()
                    if (s.col == SkyCol.E && !on) {
                        drawArc(GOLD.copy(alpha = if (b.hasGold(i)) av else ringA * 0.7f), 90f, 180f, false, p - Offset(r * 2.3f, r * 2.3f), Size(r * 4.6f, r * 4.6f), style = Stroke(if (b.hasGold(i)) 2.6.dp.toPx() else ringW))
                        drawArc(BLUE.copy(alpha = if (b.hasBlue(i)) av else ringA * 0.7f), -90f, 180f, false, p - Offset(r * 2.3f, r * 2.3f), Size(r * 4.6f, r * 4.6f), style = Stroke(if (b.hasBlue(i)) 2.6.dp.toPx() else ringW))
                    } else if (dim > 0.5f) {
                        drawCircle(col.copy(alpha = ringA), r * 2.3f, p, style = Stroke(ringW, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()))))
                    } else {
                        drawCircle(col.copy(alpha = ringA), r * 2.3f, p, style = Stroke(ringW))
                    }
                    if (s.need > 1 && s.col != SkyCol.E) drawCircle(col.copy(alpha = ringA), r * 2.3f + 4.dp.toPx(), p, style = Stroke(ringW))
                    val core = if (on) Color.White else lerp(Color(0xFF1A2238), col, 0.45f * (1f - 0.7f * dim))
                    drawCircle(core.copy(alpha = av), r * (1f + 0.08f * pulse * (1f - dim) + 0.5f * bloom), p)
                    // A crystal that just broke: red shards fly off, and it shines white.
                    if (crystal) {
                        val br = ((now - litAt[i]) / 800f)
                        if (br in 0f..1f) for (q in 0 until 9) {
                            val ang = q * 0.698f + i
                            val dd = r * (2f + 9f * FastOutSlowInEasing.transform(br))
                            shard(p + Offset(cos(ang) * dd, sin(ang) * dd), r * 0.9f * (1f - br), ang + br * 6f, RUBY.copy(alpha = (1f - br) * av))
                        }
                    }
                }
                if (bloom > 0f) drawCircle(col.copy(alpha = bloom * av), r * (2.3f + 5f * (1f - bloom)), p, style = Stroke(3.dp.toPx() * bloom + 0.5f))
                if (i == cur && !solved) drawCircle(TURQ.copy(alpha = 0.85f * av), r * 2.9f, p, style = Stroke(2.dp.toPx()))
                // The comet's head: a bright tail streaming back along the last link.
                if (!solved && sky.comet && b.head() == i) {
                    val from = b.links.lastOrNull()?.a ?: i
                    val dir = (proj[from] - p).let { v -> val l = hypot(v.x, v.y); if (l < 1f) Offset(-1f, 0.4f) else v / l }
                    for (q in 0 until 6) {
                        val u = q / 6f
                        drawCircle(TURQ.copy(alpha = (0.45f * (1f - u)) * av), r * (2.2f - 1.4f * u), p + dir * (r * (2f + 14f * u)))
                    }
                    drawCircle(Brush.radialGradient(listOf(TURQ.copy(alpha = 0.7f * av), Color.Transparent), p, r * 5f), r * 5f, p)
                }
                if (!solved) {
                    // Dots under the star: links it can still send (full) and links it already sent (hollow).
                    val dotR = 3.dp.toPx(); val gap = 9.dp.toPx()
                    val y = p.y + r * 2.3f + 9.dp.toPx() + (if (s.need > 1) 4.dp.toPx() else 0f)
                    val used = b.used(i)
                    val dotCol = if (crystal) CREAM else col
                    for (q in 0 until s.cap) {
                        val dp = Offset(p.x + (q - (s.cap - 1) / 2f) * gap, y)
                        if (q < s.cap - used) drawCircle(dotCol.copy(alpha = av), dotR, dp)
                        else drawCircle(dotCol.copy(alpha = 0.55f * av), dotR, dp, style = Stroke(1.2.dp.toPx()))
                    }
                    // Double rings and emeralds: small marks above for the links they still need.
                    if (s.need > 1 && !on && s.col != SkyCol.E) {
                        val got = b.incoming(i)
                        val yy = p.y - r * 2.3f - 12.dp.toPx()
                        for (q in 0 until s.need) {
                            val dp = Offset(p.x + (q - (s.need - 1) / 2f) * gap, yy)
                            if (q < got) drawCircle(col.copy(alpha = av), dotR, dp)
                            else drawCircle(col.copy(alpha = 0.7f * av), dotR, dp, style = Stroke(1.2.dp.toPx()))
                        }
                    }
                    // Twins wear a small pair of rings.
                    if (sky.twin[i] >= 0) {
                        val tp = p + Offset(r * 2.6f, -r * 2.6f)
                        drawCircle(LILAC.copy(alpha = 0.8f * av), 3.2.dp.toPx(), tp - Offset(2.2.dp.toPx(), 0f), style = Stroke(1.2.dp.toPx()))
                        drawCircle(LILAC.copy(alpha = 0.8f * av), 3.2.dp.toPx(), tp + Offset(2.2.dp.toPx(), 0f), style = Stroke(1.2.dp.toPx()))
                    }
                    // Burst stars point at the stars they will light.
                    sky.burst[i]?.let { ts -> if (!on) ts.forEach { j ->
                        val v = proj[j] - p; val l = hypot(v.x, v.y); if (l < 1f) return@forEach
                        val u = v / l
                        val a0 = p + u * (r * 2.8f); val a1 = p + u * (r * 2.8f + 11.dp.toPx())
                        drawLine(EMBER.copy(alpha = 0.85f * av), a0, a1, 2.dp.toPx(), StrokeCap.Round)
                        val side = Offset(-u.y, u.x) * 3.5.dp.toPx()
                        drawLine(EMBER.copy(alpha = 0.85f * av), a1, a1 - u * 4.dp.toPx() + side, 2.dp.toPx(), StrokeCap.Round)
                        drawLine(EMBER.copy(alpha = 0.85f * av), a1, a1 - u * 4.dp.toPx() - side, 2.dp.toPx(), StrokeCap.Round)
                    } }
                    // Gift stars: a small dot circling them, ready to fly back to whoever links them.
                    if (sky.gift[i] && !on) {
                        val ang = t * 2.1f + i
                        val gp = p + Offset(cos(ang), sin(ang) * 0.7f) * (r * 3.1f)
                        drawCircle(Brush.radialGradient(listOf(TURQ.copy(alpha = 0.7f * av), Color.Transparent), gp, 7.dp.toPx()), 7.dp.toPx(), gp)
                        drawCircle(TURQ.copy(alpha = av), 2.6.dp.toPx(), gp)
                    }
                    // Alignment marks: a double ring around each of the pair.
                    if (sky.aligns.any { (pp, qq) -> (pp == i || qq == i) && !b.aligned(pp, qq) }) {
                        drawCircle(LILAC.copy(alpha = 0.6f * av), r * 3.2f, p, style = Stroke(1.dp.toPx()))
                        drawCircle(LILAC.copy(alpha = 0.35f * av), r * 3.9f, p, style = Stroke(1.dp.toPx()))
                    }
                    // Greek letters, for the order rule: the next one to light shines.
                    if (sky.order[i] > 0 && !on) {
                        val next = b.nextOrder() == sky.order[i]
                        val g = SkyGreek.letter(s.greek)
                        if (g.isNotEmpty()) {
                            val st = TextStyle(color = (if (next) GOLD else CREAM).copy(alpha = (if (next) 0.95f else 0.55f) * av), fontSize = (if (next) 17 else 14).sp, fontWeight = FontWeight.Bold)
                            val lay = tm.measure(g, st)
                            drawText(lay, topLeft = p + Offset(-r * 2.6f - lay.size.width, -r * 2.6f - lay.size.height / 2f))
                        }
                    }
                }
            }

            // The planet: it sits on one star and moves along its path after every link.
            if (sky.planet.isNotEmpty() && !solved) {
                val tr = sky.planet
                val at = tr[b.t % tr.size]
                val from = if (b.t > 0) tr[(b.t - 1) % tr.size] else at
                val u = FastOutSlowInEasing.transform(((now - moveAt) / 600f).coerceIn(0f, 1f))
                val pp = proj[from] + (proj[at] - proj[from]) * u + Offset(0f, -sin(u * PI.toFloat()) * 18.dp.toPx())
                planetBody(pp, 11.dp.toPx() * depth[at].pow(0.8f), a, t)
                // A faint mark where it goes next.
                val nx = proj[tr[(b.t + 1) % tr.size]]
                drawCircle(PLANET_A.copy(alpha = 0.35f * a), 4.dp.toPx(), nx, style = Stroke(1.2.dp.toPx()))
            }
            // How to turn the sky: a finger gliding over an empty part of it, under a curved double arrow (GUIDE RULE).
            val h0 = hint
            val showTurn = !solved && sw == 0f && (turnPrompt || (h0 != null && (h0.align || cover[h0.a] > 0.5f || cover[h0.b] > 0.5f)) ||
                (teach == Mech.ALIGN && b.links.none { it.align } && now - turnedAt > 8000))
            if (showTurn) {
                val at = spot[0] ?: emptiest(proj, left + 70.dp.toPx(), right - 70.dp.toPx(), top + 30.dp.toPx(), bottom - 20.dp.toPx()).also { spot[0] = it }
                turnPointer(at, t, a)
            } else spot[0] = null
            if (flash.value > 0f) drawRect(GOLD.copy(alpha = 0.22f * flash.value))
        }

        // Top: the rule for this circle, or the constellation's name once it is whole.
        if (!solved) Column(Modifier.align(Alignment.TopCenter).padding(top = 12.dp, start = 72.dp, end = 72.dp)
            .onGloballyPositioned { cardBottom = it.boundsInParent().bottom }
            .background(KitInk, RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            card.forEach { line ->
                Text(rich(line), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 18.sp, textAlign = TextAlign.Center)
            }
            if (showGoal && !turnPrompt) Text(rich("→ Light up all the stars!"), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 18.sp, textAlign = TextAlign.Center)
            if (chips.isNotEmpty() && teach == null) Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                chips.forEach { m -> RuleChip(m) { say(SkyRules.lines(m).joinToString(" ")); lastAct = now } }
            }
        }
        // The card's badge: a new rule, or a hard sky.
        val badge = if (teach != null) "New: " + SkyRules.name(teach) else if (sky.kind == SkyKind.CHALLENGE) "A hard sky" else null
        if (!solved && badge != null) Text(badge, Modifier.align(Alignment.TopCenter).padding(top = 3.dp)
            .background(if (teach != null) Color(0xFF0F3B39) else Color(0xFF3B2A0F), RoundedCornerShape(50))
            .border(1.dp, (if (teach != null) TURQ else GOLD).copy(alpha = 0.6f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 1.dp),
            color = if (teach != null) TURQ else GOLD, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        if (solved) Column(Modifier.align(Alignment.TopCenter).padding(top = 22.dp).graphicsLayer {
            alpha = nameIn.value; translationY = (1f - nameIn.value) * 12.dp.toPx()
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(sky.title, style = TextStyle(color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 36.sp, shadow = Kit.Shade))
            Text(sky.about, style = TextStyle(color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, shadow = Kit.Shade))
        }
        // Lit stars counter: pops a little each time one lights.
        if (!solved) {
            val pop = litAt.maxOrNull()?.let { ((now - it) / 350f).let { k -> if (k in 0f..1f) 1f + 0.25f * (1f - k) else 1f } } ?: 1f
            Text("★ $litCount / $n", Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 16.dp)
                .graphicsLayer { scaleX = pop; scaleY = pop }
                .background(KitInk, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        // Toast: why a link was refused, hints, the stuck note.
        toast?.let { (msg, t0) ->
            val age = now - t0
            if (age < 3600 && !solved) {
                val al = (if (age < 200) age / 200f else if (age > 3100) (3600 - age) / 500f else 1f).coerceIn(0f, 1f)
                Text(rich(msg), Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp, start = 120.dp, end = 120.dp)
                    .graphicsLayer { alpha = al; translationY = (1f - al) * 10.dp.toPx() }
                    .background(KitInk, RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
                    fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, textAlign = TextAlign.Center)
            }
        }
        // Corners, clear of the sky: Hint bottom left; Undo and Reset bottom right (Undo glows when the board can't be
        // solved any more).
        if (!solved) PillButton("Hint", Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp)) { lastAct = now; askHint() }
        if (!solved && board.links.isNotEmpty()) Column(Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.End) {
            PillButton("↺ Reset") {
                board = SkyBoard.start(sky); hint = null; hintUndo = false; moveAt = now
                Sfx.play(R.raw.sfx_click, 0.5f); lastAct = now
            }
            PillButton("↶ Undo", glow = hintUndo) { undo() }
        }
        if (onClose != null && !solved) Box(Modifier.align(Alignment.TopStart).padding(12.dp).size(48.dp).clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
            Text("✕", color = Color(0xFFF3E6C8), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** The opening swing: how far turned the sky starts (radians), before it swings round to the front. */
private const val SWING_YAW = 0.40f
private const val SWING_PITCH = 0.14f

/** One step of turning toward [lim]: past it the sky resists more and more, up to a little beyond. */
private fun rubber(v: Float, d: Float, lim: Float): Float {
    val outward = (v > lim && d > 0f) || (v < -lim && d < 0f)
    val over = (abs(v) - lim).coerceAtLeast(0f)
    val k = if (outward) (0.35f * (1f - over / 0.14f)).coerceAtLeast(0f) else 1f
    return (v + d * k).coerceIn(-lim - 0.14f, lim + 0.14f)
}

/** The point of the box farthest from every star: where the turning pointer can show without covering one. */
private fun emptiest(proj: Array<Offset>, l: Float, r: Float, t: Float, b: Float): Offset {
    var best = Offset((l + r) / 2f, b); var bd = -1f
    for (gx in 0 until 9) for (gy in 0 until 4) {
        val p = Offset(l + (r - l) * (gx + 0.5f) / 9f, t + (b - t) * (gy + 0.5f) / 4f)
        val d = proj.minOfOrNull { hypot(it.x - p.x, it.y - p.y) } ?: 1e6f
        if (d > bd) { bd = d; best = p }
    }
    return best
}

/** A finger of light gliding across the empty sky, under a curved arrow that points both ways: "drag here to turn". */
private fun DrawScope.turnPointer(at: Offset, t: Float, a: Float) {
    val half = 52.dp.toPx()
    val u = (t % 2.2f) / 2.2f
    val move = FastOutSlowInEasing.transform((u / 0.7f).coerceIn(0f, 1f))
    val fade = (if (u < 0.08f) u / 0.08f else if (u > 0.85f) (1f - u) / 0.15f else 1f) * a
    val start = Offset(at.x - half, at.y)
    val p = Offset(at.x - half + 2f * half * move, at.y)
    drawLine(TURQ.copy(alpha = 0.28f * fade), start, p, 7.dp.toPx(), StrokeCap.Round)
    drawCircle(Brush.radialGradient(listOf(TURQ.copy(alpha = 0.55f * fade), Color.Transparent), p, 22.dp.toPx()), 22.dp.toPx(), p)
    drawCircle(Color.White.copy(alpha = 0.9f * fade), 6.dp.toPx(), p)
    drawCircle(TURQ.copy(alpha = 0.9f * fade), 10.dp.toPx(), p, style = Stroke(2.dp.toPx()))
    // The arc bows upward over the path; an arrowhead at each end.
    val arcR = half * 1.3f
    val cen = Offset(at.x, at.y - 16.dp.toPx() + arcR * 0.62f)
    val w = 2.2.dp.toPx()
    drawArc(TURQ.copy(alpha = 0.65f * a), 232f, 76f, false, cen - Offset(arcR, arcR), Size(arcR * 2f, arcR * 2f), style = Stroke(w, cap = StrokeCap.Round))
    for ((ang, dirSign) in listOf(232f to -1f, 308f to 1f)) {
        val th = Math.toRadians(ang.toDouble()).toFloat()
        val tip = cen + Offset(cos(th), sin(th)) * arcR
        val tan = Offset(-sin(th), cos(th)) * dirSign   // along the arc, outward at this end
        val side = Offset(-tan.y, tan.x)
        val len = 9.dp.toPx()
        drawLine(TURQ.copy(alpha = 0.65f * a), tip, tip - tan * len + side * (len * 0.6f), w, StrokeCap.Round)
        drawLine(TURQ.copy(alpha = 0.65f * a), tip, tip - tan * len - side * (len * 0.6f), w, StrokeCap.Round)
    }
}

/** The hint's finger: presses on the star to start from, draws the line to the target, lets go (GUIDE RULE). */
private fun DrawScope.dragPointer(from: Offset, to: Offset, t: Float, a: Float) {
    val u = (t % 1.8f) / 1.8f
    val move = FastOutSlowInEasing.transform(((u - 0.15f) / 0.6f).coerceIn(0f, 1f))
    val fade = (if (u < 0.1f) u / 0.1f else if (u > 0.85f) (1f - u) / 0.15f else 1f) * a
    val p = from + (to - from) * move
    drawLine(TURQ.copy(alpha = 0.35f * fade), from, p, 6.dp.toPx(), StrokeCap.Round)
    drawCircle(Brush.radialGradient(listOf(TURQ.copy(alpha = 0.55f * fade), Color.Transparent), p, 22.dp.toPx()), 22.dp.toPx(), p)
    drawCircle(Color.White.copy(alpha = 0.9f * fade), 6.dp.toPx(), p)
    // The press: the ring tightens when the finger goes down, opens when it lets go.
    val press = if (u < 0.15f) 1f - u / 0.15f else if (u > 0.75f) ((u - 0.75f) / 0.1f).coerceAtMost(1f) else 0f
    drawCircle(TURQ.copy(alpha = 0.9f * fade), (10f + 6f * press).dp.toPx(), p, style = Stroke(2.dp.toPx()))
}

/** A small purple-and-gold button for the puzzle's corners (the kit's long bars would cover the sky). */
@Composable
private fun PillButton(text: String, modifier: Modifier = Modifier, glow: Boolean = false, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.92f else 1f, spring(dampingRatio = 0.45f, stiffness = 700f), label = "pillPress")
    val pulse = if (glow) rememberInfiniteTransition(label = "pill").animateFloat(0.35f, 1f,
        infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "pillGlow").value else 0f
    Box(modifier.scale(press).height(40.dp).widthIn(min = 86.dp)
        .background(Brush.verticalGradient(listOf(Color(0xFF41275F), Color(0xFF241538))), RoundedCornerShape(50))
        .border((1.3f + 1.4f * pulse).dp, Kit.Gold.copy(alpha = 0.65f + 0.35f * pulse), RoundedCornerShape(50))
        .clickable(interactionSource = src, indication = null, onClick = debounced(onClick, 250L))
        .padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
        Text(text, maxLines = 1, softWrap = false, style = TextStyle(color = if (pressed) Color.White else Kit.Gold,
            fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp, shadow = Kit.Shade))
    }
}

/** The stars a lesson is about (they pulse at the start). */
private fun lessonStars(sky: Sky, teach: Mech?): Set<Int> {
    val n = sky.n
    return when (teach) {
        Mech.TWIN -> (0 until n).filter { sky.twin[it] >= 0 }
        Mech.CRYSTAL -> (0 until n).filter { sky.isCrystal(it) }
        Mech.BURST -> (0 until n).filter { sky.burst[it] != null }
        Mech.EMERALD -> (0 until n).filter { sky.stars[it].col == SkyCol.E }
        Mech.GIFT -> (0 until n).filter { sky.gift[it] }
        Mech.BLINK -> (0 until n).filter { sky.blink[it] >= 0 }
        Mech.PLANET -> sky.planet.toList().take(1)
        Mech.ORDER -> (0 until n).filter { sky.order[it] == 1 }
        Mech.ALIGN -> sky.aligns.flatMap { listOf(it.first, it.second) }
        Mech.DOUBLE -> (0 until n).filter { sky.stars[it].need > 1 }
        Mech.SOURCES -> (0 until n).filter { sky.stars[it].src }
        Mech.WHITE -> (0 until n).filter { sky.stars[it].col == SkyCol.W && !sky.stars[it].src }
        else -> emptyList()
    }.toSet()
}

/** A rule's chip under the call to action: a small drawn sign and its name. Tap it to read the rule again. */
@Composable
private fun RuleChip(m: Mech, onTap: () -> Unit) {
    Row(Modifier.clip(RoundedCornerShape(50)).border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
        .background(Color.White.copy(alpha = 0.06f)).clickable { onTap() }.padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(14.dp)) { ruleIcon(m, center, size.minDimension / 2f) }
        Spacer(Modifier.width(4.dp))
        Text(SkyRules.name(m), color = CREAM, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

private fun DrawScope.ruleIcon(m: Mech, c: Offset, r: Float) {
    val w = r * 0.22f
    when (m) {
        Mech.COLOUR, Mech.WHITE -> { drawArc(GOLD, 90f, 180f, true, c - Offset(r, r), Size(r * 2, r * 2)); drawArc(BLUE, -90f, 180f, true, c - Offset(r, r), Size(r * 2, r * 2)) }
        Mech.DOUBLE -> { drawCircle(CREAM, r * 0.55f, c, style = Stroke(w)); drawCircle(CREAM, r * 0.95f, c, style = Stroke(w)) }
        Mech.SOURCES -> { drawCircle(CREAM, r * 0.4f, c - Offset(r * 0.5f, 0f)); drawCircle(CREAM, r * 0.4f, c + Offset(r * 0.5f, 0f)) }
        Mech.TWIN -> { drawCircle(LILAC, r * 0.45f, c - Offset(r * 0.42f, 0f), style = Stroke(w)); drawCircle(LILAC, r * 0.45f, c + Offset(r * 0.42f, 0f), style = Stroke(w)) }
        Mech.CRYSTAL -> redCrystal(c, r * 0.95f, 1f, 0f)
        Mech.BURST -> { drawCircle(EMBER, r * 0.3f, c); for (q in 0 until 3) { val ang = -PI.toFloat() / 2 + q * 2.094f; drawLine(EMBER, c + Offset(cos(ang), sin(ang)) * (r * 0.5f), c + Offset(cos(ang), sin(ang)) * r, w, StrokeCap.Round) } }
        Mech.EMERALD -> { drawCircle(EMERALD, r * 0.45f, c); drawArc(GOLD, 90f, 180f, false, c - Offset(r * 0.85f, r * 0.85f), Size(r * 1.7f, r * 1.7f), style = Stroke(w)); drawArc(BLUE, -90f, 180f, false, c - Offset(r * 0.85f, r * 0.85f), Size(r * 1.7f, r * 1.7f), style = Stroke(w)) }
        Mech.GIFT -> { drawCircle(CREAM, r * 0.35f, c); drawCircle(TURQ, r * 0.22f, c + Offset(r * 0.7f, -r * 0.45f)) }
        Mech.BLINK -> { drawCircle(CREAM, r * 0.4f, c - Offset(r * 0.45f, 0f)); drawCircle(CREAM.copy(alpha = 0.3f), r * 0.4f, c + Offset(r * 0.45f, 0f)) }
        Mech.PLANET -> planetBody(c, r * 0.7f, 1f, 0f)
        Mech.ORDER -> { drawCircle(GOLD, r * 0.25f, c - Offset(r * 0.6f, 0f)); drawCircle(GOLD.copy(alpha = 0.6f), r * 0.25f, c); drawCircle(GOLD.copy(alpha = 0.3f), r * 0.25f, c + Offset(r * 0.6f, 0f)) }
        Mech.NEBULA -> { drawCircle(LILAC.copy(alpha = 0.6f), r * 0.6f, c - Offset(r * 0.3f, 0f)); drawCircle(TURQ.copy(alpha = 0.45f), r * 0.55f, c + Offset(r * 0.3f, r * 0.1f)) }
        Mech.COMET -> { drawCircle(TURQ, r * 0.32f, c + Offset(r * 0.45f, -r * 0.3f)); for (q in 1..3) drawCircle(TURQ.copy(alpha = 0.6f - q * 0.15f), r * (0.32f - q * 0.06f), c + Offset(r * 0.45f - q * r * 0.35f, -r * 0.3f + q * r * 0.25f)) }
        Mech.ALIGN -> { drawCircle(LILAC, r * 0.5f, c, style = Stroke(w)); drawCircle(LILAC, r * 0.9f, c, style = Stroke(w * 0.7f)); drawCircle(CREAM, r * 0.2f, c) }
        Mech.BEHIND -> { drawCircle(CREAM.copy(alpha = 0.45f), r * 0.38f, c + Offset(r * 0.42f, -r * 0.3f)); drawCircle(CREAM, r * 0.55f, c - Offset(r * 0.2f, -r * 0.12f)) }
        else -> drawCircle(CREAM, r * 0.4f, c)
    }
}

/** A red crystal: a faceted gem with a slow inner glow. */
private fun DrawScope.redCrystal(c: Offset, r: Float, alpha: Float, t: Float) {
    if (alpha <= 0f) return
    val glow = 0.6f + 0.4f * sin(t * 2.3f)
    drawCircle(Brush.radialGradient(listOf(RUBY.copy(alpha = 0.45f * glow * alpha), Color.Transparent), c, r * 2.4f), r * 2.4f, c)
    val pts = listOf(Offset(0f, -1f), Offset(0.62f, -0.38f), Offset(0.5f, 0.55f), Offset(0f, 1f), Offset(-0.5f, 0.55f), Offset(-0.62f, -0.38f)).map { c + it * r }
    val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
    drawPath(path, Brush.linearGradient(listOf(Color(0xFFFF8A8F).copy(alpha = alpha), Color(0xFFB0102A).copy(alpha = alpha), Color(0xFF5A0414).copy(alpha = alpha)), pts[5], pts[2]))
    // Facets: lines from a point near the top to the corners.
    val core = c + Offset(-0.1f * r, -0.25f * r)
    pts.forEach { drawLine(Color(0xFFFFC7C9).copy(alpha = 0.35f * alpha), core, it, r * 0.06f) }
    drawPath(path, Color(0xFFFFD0D2).copy(alpha = 0.55f * alpha), style = Stroke(r * 0.08f))
}

/** A little ringed planet. */
private fun DrawScope.planetBody(c: Offset, r: Float, alpha: Float, t: Float) {
    if (alpha <= 0f) return
    drawCircle(Brush.radialGradient(listOf(PLANET_A.copy(alpha = 0.35f * alpha), Color.Transparent), c, r * 2.6f), r * 2.6f, c)
    rotate(-18f, c) {
        drawArc(Color(0xFFFFE2B8).copy(alpha = 0.55f * alpha), 180f, 180f, false, c - Offset(r * 1.9f, r * 0.55f), Size(r * 3.8f, r * 1.1f), style = Stroke(r * 0.16f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE3B3).copy(alpha = alpha), PLANET_A.copy(alpha = alpha), PLANET_B.copy(alpha = alpha)), c - Offset(r * 0.35f, r * 0.35f), r * 1.4f), r, c)
        // Bands.
        for (q in -1..1) drawLine(PLANET_B.copy(alpha = 0.35f * alpha), c + Offset(-r * 0.92f * cos(q * 0.45f), q * r * 0.38f), c + Offset(r * 0.92f * cos(q * 0.45f), q * r * 0.38f), r * 0.12f)
        drawArc(Color(0xFFFFE2B8).copy(alpha = 0.8f * alpha), 0f, 180f, false, c - Offset(r * 1.9f, r * 0.55f), Size(r * 3.8f, r * 1.1f), style = Stroke(r * 0.16f))
    }
}

/** A nebula's cloud over a hidden star: soft overlapping glows, drifting slowly. */
private fun DrawScope.nebulaCloud(c: Offset, r: Float, alpha: Float, t: Float, seed: Int) {
    if (alpha <= 0f) return
    for (q in 0 until 5) {
        val ang = seed * 1.7f + q * 1.26f + t * 0.12f * (if (q % 2 == 0) 1f else -1f)
        val off = Offset(cos(ang), sin(ang) * 0.6f) * (r * 0.32f)
        val col = if (q % 2 == 0) Color(0xFF8E6BFF) else Color(0xFF3FB8C9)
        val rr = r * (0.55f + 0.12f * q)
        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.30f * alpha), col.copy(alpha = 0.10f * alpha), Color.Transparent), c + off, rr), rr, c + off)
    }
}

/** A small red shard of a broken crystal. */
private fun DrawScope.shard(c: Offset, r: Float, ang: Float, col: Color) {
    if (r <= 0f) return
    val p = Path().apply {
        moveTo(c.x + cos(ang) * r, c.y + sin(ang) * r)
        lineTo(c.x + cos(ang + 2.4f) * r * 0.5f, c.y + sin(ang + 2.4f) * r * 0.5f)
        lineTo(c.x + cos(ang - 2.4f) * r * 0.5f, c.y + sin(ang - 2.4f) * r * 0.5f)
        close()
    }
    drawPath(p, col)
}

/** Where the stars were last drawn, for the desktop test harness (tools/constellations) to drag between them. */
object SkyProbe { @JvmField @Volatile var proj: Array<Offset>? = null }
