package com.littlewitch.gogo

import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.scale
import android.Manifest
import android.os.Build
import android.app.Activity
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** The HUD fades after this long without a touch (concept v3: minimal HUD). */
private const val HUD_FADE_MS = 5_000L
/** During a Study session the phone's brightness is lowered (never a dark overlay) after this long without a touch. */
private const val STUDY_DIM_MS = 60_000L
/** During a Study session the phone may turn the screen off after this long without a touch (Raphael, 2026-12-14). */
private const val STUDY_SLEEP_MS = 5 * 60_000L
/** After a Study ends her cheer stays on screen this long before the check-in opens. */
private const val STUDY_END_HOLD_MS = 800L
private const val STUDY_WAKE_HOLD_MS = 2_400L
/** A crystal that isn't found after this long starts to glow (concept v3: ~10 s). */
private const val GLOW_AFTER_S = 10f
/** The quiet beat after Gogo lands somewhere (nothing pops up, no Study yet); longer when a place's name card shows. */
private const val ARRIVE_MS = 1_200L
private const val ARRIVE_CARD_MS = 2_400L
/** The quiet beat after the player picks the phone up and Gogo stops studying. */
private const val STUDY_STOP_QUIET_MS = 1_500L
/**
 * I2 (review 2026-12-24): one goal on screen, from the story, under the place plaque. Kamon's circles first, then the
 * town Gogo is in, then the choice of the next town. Amasu's notes are Raphael's to decide: they are not a goal yet.
 */
internal fun storyGoal(save: Save, place: Place): String? {
    fun circles(l: Loc, name: String): String {
        val all = Connection.circles(l); val n = all.count { save.circleDone(it) }; val m = all.size
        return if (m == 1) "Fix $name's magic circle" else "Fix $name's $m magic circles ($n/$m)"
    }
    val home = World.HOME
    val here = World.locOf(place)
    // The town's bar is full: the constellation that opens its roads comes before anything else (Connection.kt).
    if (here != null && Connection.ready(save, here)) return "Draw the **last constellation**"
    if (!World.restored(save, home)) return circles(home, "Kamon")
    if (here != null && here.id != home.id && World.open(save).any { it.id == here.id } && !World.restored(save, here)) return circles(here, here.name)
    World.open(save).firstOrNull { Connection.ready(save, it) }?.let { return "Draw the last constellation in **${it.spoken}**" }
    return if (World.townsWaiting(save)) "Pick the next town on the **map**" else null
}

/** How close the view gets to a small circle (SmallCircle.kt). */
private const val SMALL_ZOOM = 1.6f

/** The dust takes 2.4 s to blow away after the runes; the next window waits for it. */
private const val REVEAL_MS = 2_600L
/** After a place's restoration (the window or toast that announces it closed): a breath before anything else. */
private const val RESTORE_QUIET_MS = 1_500L

/** Where a Scene's red crystals hide: its own spots, or three spread over the painting. */
fun crystalSpots(p: Place): List<Pt> = p.crystalSpots.ifEmpty {
    listOf(Pt(p.width * 0.16f, p.height * 0.74f), Pt(p.width * 0.58f, p.height * 0.44f), Pt(p.width * 0.86f, p.height * 0.80f))
}

/** The time a frame of [anim] shows at [ms] into it, or null once it has played to the end. */
private fun frameAt(anim: Anim, ms: Long): Int? {
    var m = ms
    for (i in 0 until anim.frames) { val d = anim.ms(i); if (m < d) return i; m -= d }
    return null
}

/** The frame of a looping animation (Gogo's walk after her beam) at [ms] into it. */
/** The touch points of one pointer event, oldest first: the ones the phone gathered between frames, then the newest. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
private fun touchPoints(c: androidx.compose.ui.input.pointer.PointerInputChange): List<Offset> =
    c.historical.map { it.position } + c.position

private fun loopFrame(anim: Anim, ms: Long): Int {
    val total = (0 until anim.frames).sumOf { anim.ms(it) }
    return frameAt(anim, if (total > 0) ms % total else 0L) ?: 0
}

@Composable
fun GameScreen(resumes: Int, resumed: Boolean, titleUp: Boolean = false) {
    val ctx = LocalContext.current
    val activity = ctx as Activity
    val scope = rememberCoroutineScope()
    val save = remember { Save(ctx).also { it.migrateLoopFixes(); it.migrateCharge(); Connection.sync(it) } }
    // Furniture is made at once now (review 2026-12-25): a piece an older save was still building is finished here.
    val finishedAtLaunch = remember { Game.finishQueued(save) }
    LaunchedEffect(Unit) { Sfx.init(ctx); if (save.notify == 1) Notify.schedule(ctx) }
    // Bumped after every change to the save, so everything that reads it redraws.
    var ver by remember { mutableIntStateOf(0) }
    fun changed() { ver++ }
    @Suppress("UNUSED_VARIABLE") val v = ver

    val place = Places.byId(save.scene) ?: Places.ATELIER
    val sceneDef = World.scene(place.id)
    var bg by remember { mutableStateOf<List<ImageBitmap>?>(null) }
    LaunchedEffect(place.id) {
        bg = null
        bg = withContext(Dispatchers.IO) { place.tiles.map { loadAssetBitmap(ctx, it) } }
    }
    var bgDusty by remember { mutableStateOf<List<ImageBitmap>?>(null) }
    LaunchedEffect(place.id) {
        bgDusty = null
        if (place.dustyTiles.isNotEmpty()) bgDusty = withContext(Dispatchers.IO) { place.dustyTiles.map { loadAssetBitmap(ctx, it) } }
    }

    // ---- Windows and overlays.
    var panel by remember { mutableStateOf("") }
    var recap by remember { mutableStateOf<Recap?>(null) }
    var vn by remember { mutableStateOf<List<Dialogue.Beat>?>(null) }
    var vnThen by remember { mutableStateOf<(() -> Unit)?>(null) }
    var notice by remember { mutableStateOf<List<String>?>(null) }
    // B5 (review 2026-12-24): a notice the map opened belongs to the map. It goes when the map closes (Back too).
    var noticeOnMap by remember { mutableStateOf(false) }
    val hv = LocalView.current
    /** A rare reward's big moment (level-up, gift box, Pouic's 5th heart): title, lines, icon; then [celebrateThen]. */
    var celebrate by remember { mutableStateOf<Triple<String, List<String>, Int?>?>(null) }
    var celebrateThen by remember { mutableStateOf<(() -> Unit)?>(null) }
    var celebrateSfx by remember { mutableStateOf<Int?>(null) }
    /** A small sparkle burst on screen (furniture placed, a snack given): where, how many sparkles, and a key to restart it. */
    var fx by remember { mutableStateOf<Triple<Offset, Int, Long>?>(null) }
    /** The tutorial step whose guided lesson window the player has already dismissed (its spotlight may stay). */
    var guideDone by remember { mutableIntStateOf(-1) }
    /** First-use lessons after the tutorial (Guide.kt): targets register their bounds; a lesson is seen once its target is pressed. */
    val guideSpots = remember { androidx.compose.runtime.mutableStateMapOf<String, Rect>() }
    var guideVer by remember { mutableIntStateOf(0) }
    fun Modifier.spot(k: String): Modifier = this.onGloballyPositioned { guideSpots[k] = it.boundsInRoot() }
    // Sparks that fly into the "Building" chip while a walk or a Study builds furniture (see FlyingSparks).
    var sparkFrom by remember { mutableStateOf<androidx.compose.ui.geometry.Offset?>(null) }
    var sparkTick by remember { mutableIntStateOf(0) }
    val chipPop = remember { androidx.compose.animation.core.Animatable(1f) }
    fun gSeen(id: String) = save.p.getBoolean("g_$id", false)
    fun pad2(r: Rect?) = r?.let { Rect(it.left - 8f, it.top - 6f, it.right + 8f, it.bottom + 6f) }
    /** Something waits in the Critter Pen: its first visit, a toy to place, or a snack and a critter still to meet. */
    fun penNews() = !save.penStarter || PenToys.all.any { save.hasToy(it.id) && !save.toyPlaced(it.id) }
    fun gMark(id: String) { if (!gSeen(id)) { save.p.edit().putBoolean("g_$id", true).apply(); guideVer++ } }
    var toast by remember { mutableStateOf<String?>(null) }
    /** A small walk with no news: a short card with the finds instead of the full check-in (loop fix 3). */
    var quickRecap by remember { mutableStateOf<Recap?>(null) }
    LaunchedEffect(quickRecap) { if (quickRecap != null) { delay(4_500); quickRecap = null } }
    /** Back after 2 days or more: Gogo says so first (loop fix 4). */
    var welcomePending by remember { mutableStateOf(false) }
    /** The Witchcraft level already announced: a higher one (from a goal, a craft, a circle...) gets its moment. */
    var shownLevel by remember { mutableIntStateOf(save.level) }
    /** Tapping Gogo or Pouic: a small bubble with a line and the snacks to give (loop fix 5). */
    var gift by remember { mutableStateOf<Pair<String, Offset>?>(null) }
    var giftLine by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(gift) { if (gift != null) { delay(6_000); gift = null } }
    /** Asked once, after the first Walk: may Gogo send one note a day? */
    var notifyAsk by remember { mutableStateOf(false) }
    val notifyLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        save.notify = if (ok) 1 else 2; if (ok) Notify.schedule(ctx)
    }
    /** A place that just opened: the window offers to go there (Raphael, 2026-12-14). */
    var goTo by remember { mutableStateOf<Place?>(null) }
    /** The lesson on screen still has lines to read: Gogo waits before she studies, so she does not flick between
     *  studying and waving at every tap (review 2026-12-16). Once its objective shows, she may study underneath. */
    var lessonReading by remember { mutableStateOf(false) }
    /** I1 (2026-12-24, transitions review): the card "That evening, at the Atelier" before Gogo's first lines in the game. */
    var bridgeCard by remember { mutableStateOf(false) }
    // I14 (review 2026-12-24): the chapter card at the first arrival in a town after Kamon.
    var chapterCard by remember { mutableStateOf<String?>(null) }
    /** I4: Study was already open when the game opened, so its lesson may come anywhere (otherwise it waits for a new town). */
    val studyOpenAtLaunch = remember { save.studyOpen }
    /** The first-use lesson on screen now, if any: it stays up if a Study starts under it. */
    var lessonOn by remember { mutableStateOf<String?>(null) }
    /** Gogo is teleporting: nothing else may start (no auto-Study) until she has arrived (Raphael, 2026-12-15). */
    var teleporting by remember { mutableStateOf(false) }
    /**
     * A quiet beat (Raphael, 2026-12-16: arriving in the Lantern Grove was "a total mess"): right after Gogo lands
     * somewhere, and right after she stops studying, nothing pops up and she does not start studying. Then at most one
     * window comes, the most important one.
     */
    var quietUntil by remember { mutableLongStateOf(0L) }
    var quiet by remember { mutableStateOf(false) }
    fun hush(ms: Long) { quietUntil = maxOf(quietUntil, SystemClock.uptimeMillis() + ms); quiet = true }
    /** A place seen for the first time: its name (and its town's, on the town's first visit) shows big as she arrives. */
    var nameCard by remember { mutableStateOf<Pair<String?, String>?>(null) }
    var cardOn by remember { mutableStateOf(false) }
    LaunchedEffect(quietUntil) {
        val d = quietUntil - SystemClock.uptimeMillis()
        if (d > 0) delay(d)
        if (SystemClock.uptimeMillis() >= quietUntil) { quiet = false; cardOn = false }
    }
    /** The dust is blowing away after the runes: the next window waits until the place is clean. */
    var revealing by remember { mutableStateOf(false) }
    /**
     * A place's restoration is one cinematic (Raphael, 2026-12-16: in the Glowing Cave the Study cut into the dust
     * blowing away): from the last rune, through Gogo's spell, the dust reveal and the "is open!" window (or the
     * "restored" toast), until it closes. Nothing else starts during it: no Study, no other animation for Gogo, no
     * snack bubble, lesson, level-up or check-in. Then a quiet beat; the stillness timer only counts from its end.
     */
    var restoring by remember { mutableStateOf(false) }
    fun endRestore() { if (restoring) { restoring = false; hush(RESTORE_QUIET_MS) } }
    /** Decorate was picked away from home: Gogo teleports to the Atelier (the only place with spots), then decorating starts. */
    var decorateOnArrival by remember { mutableStateOf(false) }
    /** The tutorial's last window offers the Glowing Cave a second time (its opening was announced a minute before). */
    var goToAgain by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    // On from the start when the game was closed during the tutorial's lantern step.
    var decorate by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var study by remember { mutableStateOf(Study.get(ctx)) }
    var stepSource by remember { mutableStateOf("checking…") }
    var hcAsk by remember { mutableStateOf(false) }
    var sensorAsk by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }
    fun say(id: String, tokens: Map<String, String> = emptyMap(), then: (() -> Unit)? = null) {
        val beats = Dialogue.block(ctx, id, tokens)
        // Nothing written yet (only [bracket] placeholders, 2026-12-24): no dialogue at all, the next step comes at once.
        if (beats.isEmpty()) { then?.invoke(); return }
        vn = beats; vnThen = then
    }
    // Reading time (Raphael, 2026-12-15: "I couldn't read it"): 1 s per 15 characters, 4 s at least; a tap closes it.
    LaunchedEffect(toast) { toast?.let { delay(readMs(it)); toast = null } }
    LaunchedEffect(finishedAtLaunch) { finishedAtLaunch?.let { delay(1_500); toast = "The **${it.name}** is ready! Place it with **Decorate**." } }
    /** What Gogo found under a place's cover when it was cleaned: a card with the items popping in (review 2026-12-25). */
    var foundCard by remember { mutableStateOf<Pair<String, Map<String, Int>>?>(null) }
    LaunchedEffect(foundCard) { if (foundCard != null) { delay(5_000); foundCard = null } }

    // ---- Gogo's animation: every animation plays once, then the next one is picked.
    var t by remember { mutableFloatStateOf(0f) }
    var anim by remember { mutableStateOf(Anim.IDLE) }
    var animT0 by remember { mutableFloatStateOf(0f) }
    var after by remember { mutableStateOf<(() -> Unit)?>(null) }
    var shown by remember { mutableStateOf<Pair<Anim, List<ImageBitmap>>?>(null) }
    LaunchedEffect(anim) {
        val a = anim
        val f = withContext(Dispatchers.IO) { SpriteBank.frames(ctx, a) }
        shown = a to f
    }
    /** Gogo's spell on the circle is never cut short: its ending restores the place (anything else waits for it). */
    var casting by remember { mutableStateOf(false) }
    fun play(a: Anim, then: (() -> Unit)? = null) { if (casting) return; anim = a; animT0 = t; after = then }
    /** Gogo's beam (GogoBeam.kt) holds her animation while she walks after the light or casts it: a walk that loops, or her
     *  casting pose held on its 4th frame. Null: the usual one-shot animations. */
    var heldAnim by remember { mutableStateOf<Anim?>(null) }
    // Pouic at home: sits, and now and then eats, dances or looks around. Each animation plays once.
    var otterAnim by remember { mutableStateOf(Anim.POUIC_IDLE) }
    var otterT0 by remember { mutableFloatStateOf(0f) }
    var otterShown by remember { mutableStateOf<Pair<Anim, List<ImageBitmap>>?>(null) }
    LaunchedEffect(otterAnim, save.pouic) {
        if (!save.pouic) return@LaunchedEffect
        val a = otterAnim
        otterShown = a to withContext(Dispatchers.IO) { SpriteBank.frames(ctx, a) }
    }
    /** Where Gogo stands to study at her desk: behind it, her feet above its base so the front hides her from the waist down. Null: no desk, she studies where she is. */
    fun deskStand(): Pt? {
        if (Study.get(ctx).state != Study.State.RUNNING) return null
        val s = place.slots.firstOrNull { it.id == "desk" && save.placed(it.id) == "study_desk" } ?: return null
        return Pt(s.at.x, s.at.y - s.h * 0.74f)
    }
    fun nextBase(): Anim = when {
        // Not WRITE (desk_write, the "!" idea): Raphael finds it too cartoonish next to the others (2026-12-14).
        Study.get(ctx).state == Study.State.RUNNING && deskStand() != null -> Anim.STUDY_WRITE
        Study.get(ctx).state == Study.State.RUNNING -> listOf(Anim.READING, Anim.READING, Anim.RESEARCH_THINK).random()
        searching -> Anim.MAGNIFY
        else -> if (Math.random() < 0.25) Anim.IDLE2 else Anim.IDLE
    }
    LaunchedEffect(Unit) {
        val s0 = System.nanoTime()
        var wasHeld = false
        while (true) withFrameNanos { now ->
            t = (now - s0) / 1e9f
            val a = anim
            if (frameAt(otterAnim, ((t - otterT0) * 1000).toLong()) == null) {
                otterAnim = if (Math.random() < 0.7) Anim.POUIC_IDLE
                    else listOf(Anim.POUIC_EAT, Anim.POUIC_DANCE, Anim.POUIC_SWAY, Anim.POUIC_POUNCE, Anim.POUIC_SNIFF, Anim.POUIC_GLANCE).random()
                otterT0 = t
            }
            val held = heldAnim
            if (held != null) { wasHeld = true; if (a != held) { anim = held; animT0 = t; after = null } }
            // The beam let her go: no rest of the cast or walk plays out, she goes straight back to her usual poses.
            else if (wasHeld) { wasHeld = false; if (a.walk || a == Anim.CAST_SPELL) play(nextBase()) }
            else if (frameAt(a, ((t - animT0) * 1000).toLong()) == null) {
                val cb = after
                after = null
                play(nextBase())
                cb?.invoke()
            }
        }
    }

    // ---- Steps: read on every return to the game and every minute while it is open.
    val hcLauncher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) { refreshTick++ }
    val sensorLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refreshTick++ }

    fun tryCheckIn() {
        if (restoring || recap != null || vn != null || searching || decorate || (panel.isNotEmpty() && panel != "walk" && panel != "study")) return
        val tut = save.tutorial
        val s = Study.get(ctx)
        // The tutorial has no Study any more (2026-12-22): nothing to check in during it.
        val due = tut >= Tutorial.DONE && Game.dueCheckIn(ctx, save)
        if (tut < Tutorial.DONE && s.state == Study.State.DONE) Study.clear(ctx)  // an old save's tutorial Study
        if (!due) return
        panel = ""
        searching = false
        val r = Game.checkIn(ctx, save, tutorial = tut < Tutorial.DONE, welcomeBack = welcomePending && tut >= Tutorial.DONE)
        if (tut >= Tutorial.DONE) welcomePending = false
        shownLevel = save.level
        if (r?.quick == true) { quickRecap = r; play(Anim.TAP); Sfx.play(R.raw.sfx_found, 0.5f) } else recap = r
        study = Study.get(ctx)
        changed()
    }

    /** [checkIn]: show what happened since the last visit (when coming back to the game, not in the middle of play). */
    suspend fun refresh(checkIn: Boolean) {
        val counter = withContext(Dispatchers.IO) { Sensors.readStepCounter(ctx) }
        val status = withContext(Dispatchers.IO) { Health.status(ctx) }
        val hc = if (status == Health.Status.CONNECTED) withContext(Dispatchers.IO) { Health.dailySteps(ctx) } else null
        withContext(Dispatchers.IO) { Steps.sync(ctx, save, counter, hc) }
        hcAsk = status == Health.Status.NOT_GRANTED
        sensorAsk = !Sensors.hasStepPermission(ctx) && Sensors.hasStepSensor(ctx)
        stepSource = when {
            status == Health.Status.CONNECTED -> "Health Connect" + if (counter != null) " and the step counter" else ""
            counter != null -> "the phone's step counter"
            else -> "nothing yet: connect Health Connect or allow the step counter"
        }
        study = Study.get(ctx)
        changed()
        if (checkIn) {
            // Away 2 days or more: a welcome-back line opens the next check-in (or plays on its own).
            val today = dayKey()
            save.lastOpenDay?.let { last ->
                val f = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                val days = runCatching { (f.parse(today)!!.time - f.parse(last)!!.time) / 86_400_000L }.getOrDefault(0L)
                if (days >= 2) welcomePending = true
            }
            save.lastOpenDay = today
            Away.accrue(save)
            tryCheckIn()
            if (welcomePending && recap == null && quickRecap == null && vn == null && save.tutorial >= Tutorial.DONE) {
                welcomePending = false; play(Anim.WAVE)
                val beats = Dialogue.block(ctx, "welcome_back") + Game.whereWeWere(ctx, save)
                if (beats.isNotEmpty()) { vn = beats; vnThen = null }
            }
        }
    }
    // The Away pot counts from the moment the game leaves the screen.
    LaunchedEffect(resumed) { if (!resumed && save.tutorial >= Tutorial.DONE) Away.leave(save) }
    var potOpen by remember { mutableStateOf(false) }
    LaunchedEffect(resumes, resumed, refreshTick) {
        if (!resumed) return@LaunchedEffect
        refresh(checkIn = true)
        while (true) { delay(60_000); refresh(checkIn = false) }
    }

    // ---- The Study session ticks while the game is on screen.
    val studying = study.state == Study.State.RUNNING
    /** Ley energy a Study of [ms] gives: the same sum as the check-in (day one x3, the accessibility rate when on). */
    fun studyEnergy(ms: Long): Long = ms * (if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN) *
        (if (save.isDayOne()) World.DAY_ONE_MULT else 1L) / 60_000L
    // She sits down at her desk the moment a Study starts.
    LaunchedEffect(studying) { if (studying && deskStand() != null) play(Anim.STUDY_WRITE) }
    // Study is a moment of stillness: the background music fades out while she studies (Music.kt).
    // Settings → "Music while studying" keeps it playing.
    val studyMusic = Music.whileStudying.value
    LaunchedEffect(studying, studyMusic) { Music.quiet.value = studying && !studyMusic }
    // The tutorial's Studies never wait for a Resume button (there is none in the tutorial): coming back after more than
    // 10 s away used to leave the session paused, with no window and no auto-start, so the game looked frozen.
    LaunchedEffect(study.state, resumed, save.tutorial) {
        if (resumed && study.state == Study.State.PAUSED && save.tutorial == Tutorial.STUDY) {
            Study.resume(ctx); study = Study.get(ctx)
        }
    }
    LaunchedEffect(resumed, studying) {
        if (!resumed || !studying) return@LaunchedEffect
        var last = SystemClock.elapsedRealtime()
        while (true) {
            delay(1_000)
            val now = SystemClock.elapsedRealtime()
            study = Study.tick(ctx, now - last)
            last = now
            // Her own Study ends by itself once it has filled this place's magic circle: that was its goal, and the bar
            // showed it full (review 2026-12-16: on day one the Cave fills in 40 s, and a touch before 1 minute lost it all).
            // Checked before the touch, so a touch in the same second cannot throw the full circle away.
            if (study.auto && study.state == Study.State.RUNNING && save.tutorial >= Tutorial.DONE && save.needsCharge(place.id) &&
                save.charge(place.id) + studyEnergy(study.elapsedMs) >= World.charge(place.id)) {
                Study.finishAuto(ctx); study = Study.get(ctx)
            }
            // Gogo's own Study ends at the first touch (the minutes done still count).
            if (study.auto && study.state == Study.State.RUNNING && Touch.idleMs() < 1_500L) {
                val was = study.elapsedMs
                Study.endAuto(ctx); study = Study.get(ctx); play(Anim.WAVE)
                hush(STUDY_STOP_QUIET_MS)
                if (study.state == Study.State.DONE) tryCheckIn()  // a touch ended it: no hold
                else if (was >= 10_000L && save.tutorial >= Tutorial.DONE && save.p.getInt("shortTip", 0) < 3) {
                    // Under a minute it counts for nothing, which nobody could guess: say so the first times (review 2026-12-16).
                    save.p.edit().putInt("shortTip", save.p.getInt("shortTip", 0) + 1).apply()
                    toast = "I stopped studying. A **Study** counts after **1 minute**."
                }
                break
            }
            if (study.state == Study.State.DONE) {
                // Short hold so the Ley bar's last fill reads, then the check-in. A separate coroutine: this one is
                // cancelled the moment the state turns DONE (studying becomes false).
                // A Study that woke this place's circle holds longer: the chip's ring closes, then its awake burst plays
                // (with its own sound and haptic, so no chime here). Otherwise a soft chime and the lightest tick: the
                // phone may be on the table, so calm, but it should be heard.
                val woke = save.tutorial >= Tutorial.DONE && save.needsCharge(place.id) &&
                    save.charge(place.id) + studyEnergy(study.elapsedMs) >= World.charge(place.id)
                play(Anim.CHEER)
                if (!woke) { Sfx.play(R.raw.sfx_found, 0.35f); Haptic.tick(hv) }
                scope.launch { delay(if (woke) STUDY_WAKE_HOLD_MS else STUDY_END_HOLD_MS); tryCheckIn() }; break
            }
        }
    }
    // Keep the screen awake during a session; dim it when nobody touches it.
    var dim by remember { mutableStateOf(false) }
    LaunchedEffect(studying, resumed) {
        dim = false
        while (studying && resumed) {
            delay(250)
            dim = Touch.idleMs() > STUDY_DIM_MS
            // After 5 minutes without a touch the phone may turn the screen off; the session keeps going.
            if (Touch.idleMs() > STUDY_SLEEP_MS) activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    LaunchedEffect(dim) {
        activity.window.attributes = activity.window.attributes.apply {
            screenBrightness = if (dim) 0.2f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
    }

    // ---- HUD fades when nobody touches the screen.
    var hudOn by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { while (true) { delay(500); hudOn = Touch.idleMs() < HUD_FADE_MS } }
    val hudAlpha by animateFloatAsState(if (hudOn) 1f else 0f, tween(600), label = "hud")

    fun tutorialEnded() {
        run {
            // The tutorial ends with the Glowing Cave open (2026-12-22): Mouhtsue now opens once Kamon is restored.
            save.add("twig", 2)  // a first craft
            save.tutorial = Tutorial.DONE
            changed()
            // One next action only (Raphael, 2026-12-14: no stack of explanations). Mouhtsue, the map and
            // teleporting are taught when the player first meets them.
            val cave = World.scene("atelier")?.opens?.let { World.scene(it) }?.place
            if (cave != null && save.sceneOpen(cave.id) && place.id != cave.id) { goToAgain = true; goTo = cave }
        }
    }

    fun finishTutorial() {
        save.tutorial = Tutorial.END
        // Pouic joins through the story (Raphael, 2026-12-25): the circle has just woken, an ash-grey otter drops in through
        // the hole in the roof. A save that already has her (an old walk) skips straight to the end.
        val afterPouic: () -> Unit = { say("tutorial_end") { tutorialEnded() } }
        if (save.pouic) { afterPouic(); return }
        play(Anim.THINKING)
        say("pouic_found") {
            save.pouic = true
            otterAnim = Anim.POUIC_SNIFF; otterT0 = t
            Sfx.play(R.raw.sfx_found, 0.6f); Haptic.success(hv)
            changed()
            scope.launch { delay(1_400); say("pouic_found2") { play(Anim.CHEER); afterPouic() } }
        }
    }

    // The Scene lesson ends when Gogo starts studying in a sleeping Scene. Its window closes because its goal is met:
    // say so, or it looks as if everything just vanished (Raphael, 2026-12-16, Lantern Grove).
    LaunchedEffect(study.state, place.id) {
        if (study.state == Study.State.RUNNING && save.tutorial >= Tutorial.DONE && save.needsCharge(place.id) && !gSeen("scene")) {
            gMark("scene")
            toast = "✓ I'm studying! The **magic circle** is filling up."
        }
    }

    // ---- Tutorial start (or its last step again, if the game was closed during it). Waits for the title screen.
    LaunchedEffect(titleUp) {
        if (titleUp) return@LaunchedEffect
        if (save.tutorial in 3..4) { save.tutorial = Tutorial.RUNES; changed() }  // old search steps
        // The phone-down tutorial steps are gone (2026-12-22): an old save on the first one goes to the runes, one on the
        // second (its circle already done) finishes the tutorial.
        if (save.tutorial == Tutorial.STUDY) { Study.clear(ctx); study = Study.get(ctx); save.tutorial = Tutorial.RUNES; changed() }
        // The game was closed (Android kills it in the background) after the Atelier's circle was restored but before
        // its dialogue ended: the circle is done, so the runes lesson never shows again and nothing was left to do
        // (Raphael, 2026-12-22: stuck with only the Ley bar and the plaque). RULE: every tutorial step whose lesson
        // depends on remembered screen state must be recoverable from the save at launch. Here: finish the tutorial.
        if (save.tutorial == Tutorial.RUNES && save.circleDone(Places.ATELIER.id)) save.tutorial = Tutorial.END
        if (save.tutorial == Tutorial.STUDY2) { Study.clear(ctx); study = Study.get(ctx); save.tutorial = Tutorial.END }
        if (save.tutorial == Tutorial.END) { delay(500); finishTutorial() }
        if (save.tutorial == Tutorial.INTRO) {
            delay(700)
            play(Anim.WAVE)
            say("intro") { save.tutorial = Tutorial.RUNES; changed() }
        }
        // I1: the first time the game opens after the story, Gogo is home for the evening and on screen, and she says why
        // the circle sleeps again before its lesson. Once per save (an old save on this step sees it once too).
        if (save.tutorial == Tutorial.RUNES && !save.circleDone(Places.ATELIER.id) && !gSeen("bridge")) bridgeCard = true
    }

    // ---- Crystals in this Scene.
    val sensedHere = sceneDef != null && Game.sensable(save).any { it.place.id == place.id }
    val spots = crystalSpots(place)
    val allMask = (1 shl spots.size) - 1
    val foundMask = save.found(place.id)
    // ---- Cleaning by hand (Clean.kt, 2026-12-24): a place's cover is wiped away and the red crystal on its circle
    // taken out before the circle can wake. Not the Atelier (the tutorial's circle cleans it).
    val cleaning = sceneDef != null && save.tutorial >= Tutorial.DONE && Clean.needed(save, place.id)
    val wipe = remember(place.id) {
        (if (Clean.beam(place)) Clean.Wipe(place, BeamTune.WIPE_SOLID, BeamTune.WIPE_COUNTS) else Clean.Wipe(place))
            // Cleaned before, but she left with the crystal still in: it waits loose, on a clean place.
            .also { if (Clean.needed(save, place.id) && Clean.ashDone(save, place.id)) it.clearAll() }
    }
    /** The cover is off and the crystal came loose: the first of the circle's three steps on the town's bar (Connection.kt). */
    fun ashStep() { if (!Clean.ashDone(save, place.id)) { Clean.setAshDone(save, place.id); changed() } }
    val cover = remember(place.id) { Clean.coverOf(place) }
    var pullT by remember(place.id) { mutableFloatStateOf(-1f) }   // when the crystal came out (seconds), -1 = not yet
    var wipeT by remember(place.id) { mutableFloatStateOf(0f) }    // the last wipe (seconds)
    var cleanFrac by remember(place.id) { mutableFloatStateOf(0f) }
    var cleanMark by remember(place.id) { mutableIntStateOf(0) }    // quarters reached, for the little chimes
    var wipeSnd by remember { mutableFloatStateOf(0f) }
    // Kamon's places clean with Gogo's beam (GogoBeam.kt, 2026-12-25): the finger aims, she walks there and her light cleans.
    val beamPlace = sceneDef != null && Clean.beam(place)
    val beam = remember(place.id) { GogoBeam(place) }
    // Every crystal comes out by drawing circles around it (CrystalTurn.kt): this place's, and the stone sound under the finger.
    val crystalTurn = if (beamPlace) beam.turn else remember(place.id) { CrystalTurn() }
    val turnSound = remember(place.id) { TurnSound(ctx) }
    DisposableEffect(place.id) { onDispose { turnSound.stop() } }
    val soundK = remember(resumes) { Prologue.sound(ctx) }
    DisposableEffect(place.id) { onDispose { BeamSound.stop() } }
    LaunchedEffect(resumed) { if (!resumed) BeamSound.set(ctx, 0f) }
    // The bowl is opened on arrival, so the first touch does not wait for it.
    LaunchedEffect(place.id, cleaning) { if (beamPlace && cleaning) BeamSound.prepare(ctx) }
    // A charged circle: its runes glow and wait for the player's line (Raphael, 2026-12-15).
    val placing = sensedHere && !cleaning
    // Town quests (2026-12-24): a light for each open quest of this place, once its circle is awake (Quests.kt).
    val rescueTick = Rescue.changes.intValue
    val questsHere = remember(place.id, ver, rescueTick) { if (sceneDef != null) Quests.here(save, place.id) else emptyList() }
    // Find quests (Quests.Find, 2026-12-25): what lies under this place's cover, and the thing just uncovered.
    val findsHere = remember(place.id, ver, cleaning) { if (cleaning) Quests.findsHere(save, place.id) else emptyList() }
    val findImgs = remember(findsHere) { findsHere.associate { q -> q.id to ImageBitmap.imageResource(ctx.resources, q.find!!.art) } }
    var foundQ by remember(place.id) { mutableStateOf<Quests.Quest?>(null) }
    var foundAt by remember(place.id) { mutableFloatStateOf(-1f) }    // when it was uncovered (seconds)
    var foundGone by remember(place.id) { mutableFloatStateOf(-1f) }  // when its picture starts to fade (seconds after foundAt)
    var foundReward by remember(place.id) { mutableStateOf<Quests.Reward?>(null) }
    val foundImg = remember(foundQ) { foundQ?.find?.let { ImageBitmap.imageResource(ctx.resources, it.art) } }
    val questNews = remember(ver, rescueTick) { Quests.news(save) }
    var questOn by remember { mutableStateOf<Quests.Quest?>(null) }   // the quest whose constellation is open
    /** The bar of the town Gogo is in (Connection.kt): how far it has filled on screen. Kept here, so a step made while the
     *  corner chip is hidden (a puzzle, a dialogue) plays when it comes back. */
    val townHere = World.locOf(place)
    val barSteps = townHere?.let { Connection.done(save, it) } ?: 0
    val barFill = remember(townHere?.id) { Animatable(barSteps.toFloat()) }
    var linkOn by remember { mutableStateOf<Loc?>(null) }   // the town whose last constellation is open
    // ---- The small circles of a small town (SmallCircle.kt): free to work on once the place itself is clean.
    val smalls = remember(place.id) {
        if (sceneDef == null) emptyList() else SmallCircles.here(place).map {
            SmallWork(it, cover, covered = !Clean.ashDone(save, it.id) && !Clean.done(save, it.id), crystalIn = !Clean.done(save, it.id), fixed = save.circleDone(it.id))
        }
    }
    var smallOn by remember(place.id) { mutableStateOf<SmallWork?>(null) }      // the one the view is on
    var smallSky by remember(place.id) { mutableStateOf<SmallWork?>(null) }     // the one whose constellation is open
    var smallAt by remember(place.id) { mutableStateOf<SmallWork?>(null) }      // the last one the view was on (it moves back out from there)
    val smallZoom = remember(place.id) { Animatable(0f) }                       // 0 the whole place, 1 on the small circle
    val smallWalk = remember(place.id) { Animatable(0f) }                       // 0 Gogo on her circle, 1 beside the small one
    var runeGame by remember { mutableStateOf(false) }  // the star circle puzzle (CirclePuzzle.kt) is open
    // The star bonuses (StarBonus.kt): tonight's sky, a star from the road, the Atlas's "Draw again".
    var bonusSky by remember { mutableStateOf<Sky?>(null) }
    var bonusKind by remember { mutableStateOf("") }
    /** A constellation is on screen: the circle's, a quest's or a bonus sky. */
    val puzzleOn = runeGame || questOn != null || bonusSky != null || linkOn != null || smallSky != null
    val view = LocalView.current
    val density = LocalDensity.current
    /** Scenes stay dusty until their circle wakes; then the dust blows away (placeholder until the dusty paintings). */
    val dustTarget = if (sceneDef != null && !save.circleDone(place.id) && (place.id == Places.ATELIER.id || Clean.needed(save, place.id))) 1f else 0f
    val dustAnim = remember(place.id) { Animatable(dustTarget) }  // a new place starts as it is, no fade in
    LaunchedEffect(place.id, dustTarget) { dustAnim.animateTo(dustTarget, tween(2400)) }
    val dustA = dustAnim.value
    /** This Scene's sleeping circle: how far the Ley energy gathered here has charged it (0..1), live during a Study. */
    val circleNeed = World.charge(place.id)
    val circleWaits = save.tutorial >= Tutorial.DONE && save.needsCharge(place.id)
    val circleLive = if (circleWaits && study.state != Study.State.NONE) study.elapsedMs *
        (if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN) * (if (save.isDayOne()) World.DAY_ONE_MULT else 1L) / 60_000L else 0L
    val circleFrac = if (circleWaits && circleNeed > 0) ((save.charge(place.id) + circleLive).toFloat() / circleNeed).coerceIn(0f, 1f) else 0f

    // ---- No auto-Study any more (Raphael, 2026-12-22): Study starts only when the player taps Study or the desk. The
    // accelerometer is no longer read. The tutorial's phone-down steps (STUDY, STUDY2) are gone too; the code below that
    // still names them stays inert, since no save enters them.
    val autoOk = false
    // The accelerometer listens only while a Study could start.
    // Also during the first Study lesson, whose lines move on when the phone lies still.
    val tutStudying = save.tutorial == Tutorial.STUDY && studying
    val listenStill = autoOk || (save.tutorial == Tutorial.STUDY && study.state == Study.State.NONE && resumed) || (tutStudying && resumed)
    DisposableEffect(listenStill) {
        if (listenStill) Stillness.start(ctx)
        onDispose { Stillness.stop(ctx) }
    }
    // The first Study lesson warns at once when the phone is picked up or bumped (checked every 20 ms; the sensor
    // reads ~50 times a second), and the warning goes once it has lain still for half a second.
    var moved by remember { mutableStateOf(false) }
    var guideShown by remember { mutableIntStateOf(0) }  // lines shown in the first Study lesson
    LaunchedEffect(listenStill) {
        moved = false
        while (listenStill && save.tutorial == Tutorial.STUDY) {
            delay(20)
            moved = guideShown >= 2 && Stillness.sinceJoltMs() < 500L
        }
    }
    /** A short line over her head (her beam broke the crystal: "Too hard! It broke."). */
    var bubble by remember { mutableStateOf<String?>(null) }
    var searchT0 by remember { mutableFloatStateOf(0f) }
    /** Where Gogo stands when not on her usual spot: at a crystal she picks up (Raphael, 2026-12-14). */
    var stand by remember { mutableStateOf<Pt?>(null) }
    val crystalImg = ImageBitmap.imageResource(R.drawable.item_first_crystal)
    val furnIcons = Recipes.all.associate { it.id to ImageBitmap.imageResource(it.icon) }
    // Pouic's basket: while Gogo studies, Pouic sleeps in it (8 frames, 0.5 s each) instead of sitting by Gogo.
    val basketPlaced = place.slots.any { save.placed(it.id) == "pouic_basket" }
    val basketNap = save.pouic && basketPlaced && study.state != Study.State.NONE
    val basketFrames = remember(basketPlaced) { if (basketPlaced) (1..8).map { loadAssetBitmap(ctx, "furn/pouic_basket/%02d.webp".format(it)) } else emptyList() }

    // casting (declared with play()): Gogo casts on the circle after the rune game (she is hidden while the circle is explained before it).
    // Gogo (and Pouic) step out of view while a magic circle is spotlit: the veil's oval would cut through them
    // (Raphael, 2026-12-16, Lantern Grove). Every circle spotlight: the tutorial's runes lesson and the Scene lesson.
    // She comes back to cast the spell once the runes are drawn. Hidden, she cannot be tapped either.
    val gogoHidden = (save.tutorial == Tutorial.RUNES && placing && !runeGame && !casting && gSeen("bridge") && !bridgeCard) || lessonOn == "scene"

    /** Places Gogo has been to (the Atelier always): the first visit shows the place's name card. */
    fun visited(id: String) = id == Places.ATELIER.id || save.p.getBoolean("visit_$id", false)

    /** Every move between places plays the teleport: she casts and vanishes (frames 1-18),
     *  the place changes, then she arrives (frames 19-24). */
    fun teleport(p: Place) {
        if (p.id == save.p.getString("stayTo", null)) gMark("stay")
        // Not during a place's restoration ("Go there" ends it first): the spell's animation would swallow the teleport.
        if (teleporting || restoring) return
        if (p.id == place.id) { panel = ""; if (decorateOnArrival) { decorateOnArrival = false; decorate = true }; return }
        val fromLoc = World.locOf(place)?.id
        searching = false; decorate = false; panel = ""; stand = null; gift = null
        teleporting = true
        Sfx.play(R.raw.sfx_whoosh)
        // Teleport wins over everything: auto-Study waits, and the still/untouched timer restarts on arrival.
        // Then the arrival (Raphael, 2026-12-16: "a total mess" in the Lantern Grove): a quiet beat in which nothing pops
        // up; on a first visit she waves under the place's name; then at most one window, the most important one.
        play(Anim.TELEPORTING) {
            teleporting = false; Touch.last = SystemClock.uptimeMillis()
            hush(if (cardOn) ARRIVE_CARD_MS else ARRIVE_MS)
            if (cardOn) play(Anim.WAVE)
            if (decorateOnArrival) { decorateOnArrival = false; decorate = true }
        }
        val vanish = (0 until 18).sumOf { Anim.TELEPORTING.ms(it) }
        scope.launch {
            delay(vanish)
            if (!visited(p.id)) {
                val loc = World.locOf(p)
                val newTown = loc != null && loc.id != fromLoc && loc.scenes.none { visited(it.place.id) }
                save.p.edit().putBoolean("visit_${p.id}", true).apply()
                nameCard = (if (newTown) loc?.name else null) to p.name
                cardOn = true
                if (newTown && loc!!.id != World.HOME.id && World.restored(save, World.HOME) && !save.p.getBoolean("chapter2", false)) {
                    save.p.edit().putBoolean("chapter2", true).apply()
                    chapterCard = CHAPTER_2
                }
            } else cardOn = false  // a card from the last arrival goes with it
            hush(1_600L)  // covers her arrival frames
            save.scene = p.id
            if (World.locOf(p)?.id != fromLoc) save.bump("teleported")
            changed()
        }
    }

    /** The first level-up after the tutorial: what a Witchcraft level is, once (Raphael, 2026-12-16). */
    fun levelHelp(lv: Int) {
        if (save.p.getBoolean("lvHelp", false)) return
        save.p.edit().putBoolean("lvHelp", true).apply()
        notice = listOf(
            "My **Witchcraft level $lv**! I'm getting better at magic!",
            "Everything we do together gives me **XP**: walks, **Study**, goals and making things.",
            "Every time I level up, I get a reward!",
        )
    }

    /** Decorate: the spots are in the Atelier for now, so from anywhere else Gogo goes home first (review 2026-12-16:
     *  Decorate away from home showed nothing at all, and the reward screen says "Place it from Menu → Decorate"). */
    fun startDecorate() {
        if (teleporting) return  // the flag would fire at the end of this other trip
        if (place.slots.isNotEmpty()) { decorate = true; return }
        decorateOnArrival = true; teleport(Places.ATELIER)
    }

    fun placeCrystals() {
        val sd = sceneDef ?: return
        Sfx.play(R.raw.sfx_spell)
        restoring = true
        casting = false  // play() refuses while casting: set it once the spell has started
        play(Anim.CIRCLE_SPELL) {
            casting = false
            save.setCircleDone(sd.place.id)
            save.setFound(sd.place.id, 0)
            save.xp = save.xp + Xp.CIRCLE
            // The Journal kept only walks and Study: a player who only follows the story saw "Nothing yet" (review 2026-12-25).
            save.addLog("${sd.place.name} is restored", "Its magic circle works again. +${Xp.CIRCLE} XP")
            save.bump("searched")
            val opened = sd.opens?.let { World.scene(it) }
            opened?.let { save.openScene(it.place.id) }
            changed()
            // The reward is the place coming back: the dust blows away (2.4 s) with nothing over it, Gogo cheering.
            // Only then the next window (review 2026-12-16: the dialogue or "is open!" window used to hide it).
            revealing = true
            play(Anim.CHEER)
            // The payoff lands with the dust: chime and a firm buzz at the moment the place comes back.
            Sfx.play(R.raw.sfx_found, 0.8f); Haptic.success(hv)
            scope.launch {
                delay(REVEAL_MS)
                revealing = false
                // Kamon restored: the tea break, where Study is taught; Walk opens with it (its lesson after the first Study).
                if (World.restored(save, World.HOME) && !save.studyOpen) { save.studyOpen = true; save.walkOpen = true }
                val town = World.locOf(sd.place)
                changed()
                if (save.tutorial == Tutorial.RUNES) {
                    say("tutorial_circle") { endRestore(); finishTutorial() }
                } else if (opened != null) goTo = opened.place  // closing it ends the restoration
                // The town's bar is full: one last constellation opens the roads out of it (Connection.kt).
                else if (town != null && Connection.ready(save, town)) say("last_link", mapOf("town" to town.spoken)) { endRestore(); linkOn = town }
                else {
                    // Every town around this one is open already: its roads light up without another constellation.
                    Connection.settle(save); changed()
                    val msg = "${sd.place.name} is restored!"
                    toast = msg
                    delay(readMs(msg)); endRestore()
                }
            }
        }
        casting = true
    }

    /** Opens the last constellation of the town Gogo is in (the bar, the goal line under the plaque, the map's panel). */
    fun drawLast(town: Loc) { Sfx.play(R.raw.sfx_spell, 0.5f); menuOpen = false; linkOn = town }

    /** A town's last constellation is drawn: its roads light up, and the map shows it and asks where to go first. */
    fun linkDone(loc: Loc) {
        linkOn = null
        val opened = Connection.link(save, loc)
        save.xp = save.xp + Xp.LINK
        save.addLog("${loc.name} is connected", (if (opened.isEmpty()) "Its Ley Line works again" else "Open now: " + opened.joinToString(", ") { it.name }) + ". +${Xp.LINK} XP")
        save.p.edit().putString("pickNew", opened.joinToString(",") { it.id.toString() }).apply()
        changed()
        Sfx.play(R.raw.sfx_spell); Haptic.success(hv)
        panel = "map"
    }

    // ---- A small circle (SmallCircle.kt)

    /** Where Gogo stands to work on [w]: beside it, on the side of the big circle. A little smaller, since it lies further back. */
    fun smallStand(w: SmallWork): Pt = Pt(w.c.at.x + (if (w.c.at.x < place.circle.x) 1f else -1f) * w.c.rx * 1.95f, w.c.at.y + w.c.ry * 0.7f)

    /** The view moves in on [w] and Gogo walks over to it. */
    fun openSmall(w: SmallWork) {
        if (smallOn != null || restoring || teleporting || casting) return
        smallOn = w; smallAt = w; menuOpen = false; gift = null
        gMark("small")
        Sfx.play(R.raw.sfx_whoosh, 0.35f, 1.25f); Haptic.tap(hv)
        scope.launch { smallZoom.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
        scope.launch {
            heldAnim = if (w.c.at.x < place.circle.x) Anim.WALK_LEFT else Anim.WALK_RIGHT
            smallWalk.animateTo(1f, tween(1150, easing = LinearEasing))
            heldAnim = null
        }
    }

    /** The view moves back out and she walks back to the middle. */
    fun closeSmall() {
        val w = smallOn ?: return
        w.up(); smallOn = null; hush(700L)
        scope.launch { smallZoom.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
        scope.launch {
            heldAnim = if (w.c.at.x < place.circle.x) Anim.WALK_RIGHT else Anim.WALK_LEFT
            smallWalk.animateTo(0f, tween(1150, easing = LinearEasing))
            heldAnim = null
        }
    }

    /** What the finger just did there. */
    fun smallEvent(w: SmallWork, e: SmallWork.Ev, f: Float) {
        when (e) {
            SmallWork.Ev.LUMP -> { Sfx.play(R.raw.kds_cloth, 0.35f, 0.85f + 0.5f * f); Haptic.tick(hv) }
            // One of its three steps on the town's bar (Connection.kt).
            SmallWork.Ev.CLEARED -> { Clean.setAshDone(save, w.c.id); changed(); Sfx.play(R.raw.sfx_wake, 0.45f); Haptic.success(hv) }
            SmallWork.Ev.CLICK -> Haptic.tick(ctx, 9L, 0.6f)
            SmallWork.Ev.ROOT -> { Sfx.play(R.raw.stone_short, 0.6f, 0.85f + 0.35f * f); Sfx.play(R.raw.kds_crackle, 0.4f, 0.9f + 0.35f * f); Haptic.buzz(ctx, 35) }
            // The little ones ring higher and higher.
            SmallWork.Ev.BREAK -> { Sfx.play(R.raw.pro_sfx_glow_tap, 0.6f, 0.9f + 0.9f * f); Haptic.tap(hv) }
            SmallWork.Ev.WRONG -> { Sfx.play(R.raw.sfx_tap, 0.6f, 0.6f); Haptic.buzz(ctx, 25, 50, 25) }
            SmallWork.Ev.POP -> {
                Sfx.play(R.raw.kds_crackle, 0.55f); Haptic.buzz(ctx, 30, 60, 60)
                Clean.setDone(save, w.c.id)
                save.xp = save.xp + Xp.SMALL_CLEAN
                val word = if (w.c.job == SmallJob.BURIED) SmallCircles.word(cover) else "red crystals"
                val finds = Game.cleanFinds(save, place, word, small = true)
                changed()
                scope.launch {
                    delay(650L)
                    Sfx.play(R.raw.sfx_found, 0.8f); Haptic.success(hv)
                    foundCard = "Found under the $word!" to finds
                    play(Anim.CHEER)
                }
            }
            SmallWork.Ev.FIX -> { Sfx.play(R.raw.sfx_spell, 0.5f); Haptic.tap(hv); smallSky = w }
        }
    }

    /** Its constellation is drawn: it lights up while the view is still on it, then the town's next step. */
    fun smallDone(w: SmallWork) {
        smallSky = null
        save.setCircleDone(w.c.id)
        save.xp = save.xp + Xp.SMALL_CIRCLE
        save.addLog("A small circle in ${place.inText} works again", "+${Xp.SMALL_CIRCLE} XP")
        save.bump("searched")
        changed()
        restoring = true
        scope.launch {
            delay(250L)
            w.fixed(t)
            play(Anim.CHEER)
            Sfx.play(R.raw.sfx_found, 0.8f); Haptic.success(hv)
            delay(1_900L)
            closeSmall()
            delay(700L)
            val town = World.locOf(place)
            if (town != null && Connection.ready(save, town)) say("last_link", mapOf("town" to town.spoken)) { endRestore(); linkOn = town }
            else {
                Connection.settle(save); changed()
                val left = town?.let { l -> Connection.circles(l).count { !save.circleDone(it) } } ?: 0
                toast = if (left == 0) "**${town?.spoken}** is restored!" else "It **works** again! **$left** more to go."
                endRestore()
            }
        }
    }

    /** A find quest's thing is out: it jumps up, the quest is done (saved at once), and its lines wait for the finger to stop. */
    fun findOut(q: Quests.Quest) {
        if (foundQ != null || Quests.done(save, q)) return
        Quests.tapped(save, q)
        foundReward = Quests.complete(ctx, save, q, byFind = true)
        foundQ = q; foundAt = t; foundGone = -1f
        Sfx.play(R.raw.sfx_found, 0.85f); Haptic.success(hv)
        changed()
    }

    /** After each wipe: is a find quest's thing uncovered? */
    fun checkFinds() {
        if (foundQ != null) return
        findsHere.firstOrNull { q -> !Quests.done(save, q) && Quests.uncovered(wipe, place, q.find!!) }?.let { findOut(it) }
    }

    /** The red crystal comes out: it rises, shakes and breaks into light; then the rest of the cover blows away. */
    fun pullCrystal() {
        if (pullT >= 0f) return
        val missed = findsHere.filter { !Quests.done(save, it) }
        pullT = t
        Sfx.play(R.raw.kds_crackle, 0.55f); Haptic.tap(hv)
        play(Anim.PURIFY)
        scope.launch {
            delay(950)
            Sfx.play(R.raw.sfx_found, 0.8f); Haptic.success(hv)
            Clean.setDone(save, place.id); Clean.setAny(save)
            save.xp = save.xp + Xp.CLEAN
            // The finds under the cover (review 2026-12-25): cleaning a place is where things are found now.
            val word = Clean.word(place)
            val finds = Game.cleanFinds(save, place, word)
            foundCard = "Found under the $word!" to finds
            changed()
            play(Anim.CHEER)
            missed.firstOrNull()?.let { delay(1_200L); findOut(it) }
        }
    }

    /** Under Gogo's beam the last root snapped (GogoBeam.kt): the crystal breaks into light after the hit stop, she
     *  cheers, the finds come, and she walks back to the middle of the circle. */
    fun popCrystal() {
        if (pullT >= 0f) return
        val missed = findsHere.filter { !Quests.done(save, it) }
        pullT = t + BeamTune.POP_FREEZE
        heldAnim = null; play(Anim.CHEER)
        scope.launch {
            delay((BeamTune.POP_FREEZE * 1000).toLong() + 500L)
            Sfx.play(R.raw.kds_dissipate, BeamTune.DISSIPATE)
            delay(450L)
            Sfx.play(R.raw.sfx_found, 0.8f); Haptic.success(hv)
            Clean.setDone(save, place.id); Clean.setAny(save)
            save.xp = save.xp + Xp.CLEAN
            val word = Clean.word(place)
            val finds = Game.cleanFinds(save, place, word)
            foundCard = "Found under the $word!" to finds
            changed()
            delay(900L)
            beam.home = true
            missed.firstOrNull()?.let { delay(300L); findOut(it) }
        }
    }

    // ---- Find quests during a cleaning (Quests.Find)

    /** Its lines, the first time this place's cleaning is on screen with nothing else going on. */
    LaunchedEffect(place.id, findsHere) {
        val q = findsHere.firstOrNull { Quests.fresh(save, it) } ?: return@LaunchedEffect
        snapshotFlow {
            cleaning && pullT < 0f && vn == null && panel.isEmpty() && notice == null && goTo == null && recap == null && !cardOn &&
                !casting && !revealing && !beam.busy && t - wipeT > 0.3f
        }.first { it }
        delay(500L)
        if (!Quests.fresh(save, q) || foundQ != null) return@LaunchedEffect
        Quests.tapped(save, q)
        val lines = Quests.findIntro(ctx, q)
        if (lines.isNotEmpty()) { vn = lines; vnThen = null }
    }

    /** Once the thing is out, and the finger has stopped: Gogo's lines, then the rewards and her cheer. */
    LaunchedEffect(foundQ) {
        val q = foundQ ?: return@LaunchedEffect
        delay(700L)
        snapshotFlow { t - wipeT > 0.4f && !beam.busy && vn == null && panel.isEmpty() && notice == null }.first { it }
        Sfx.play(R.raw.sfx_make, 0.7f); Haptic.success(hv)
        val pay: () -> Unit = { foundReward?.let { toast = Quests.rewardText(it) }; play(Anim.CHEER); foundGone = (t - foundAt).coerceAtLeast(0.8f)
            Sfx.play(R.raw.pro_sfx_glow_tap, 0.5f, 1.88f); Haptic.tap(hv) }
        val lines = Quests.findOutro(ctx, q)
        if (lines.isEmpty()) pay() else { vn = lines; vnThen = pay }
    }

    /** The quest lights show once the place's circle is awake and nothing else is going on there. */
    val questLights = questsHere.isNotEmpty() && smallOn == null && save.tutorial >= Tutorial.DONE && !cleaning && !placing && !runeGame && questOn == null &&
        !decorate && !revealing && !restoring && !casting

    /** A quest's constellation is drawn (or it had none): Gogo's last lines, then the rewards. */
    fun finishQuest(q: Quests.Quest) {
        val r = Quests.complete(ctx, save, q)
        changed()
        Sfx.play(R.raw.sfx_make, 0.7f); Haptic.success(hv)
        val pay: () -> Unit = { r?.let { toast = Quests.rewardText(it) }; play(Anim.CHEER) }
        val lines = Quests.outro(ctx, q)
        if (lines.isEmpty()) pay() else { vn = lines; vnThen = pay }
    }

    // I13 (review 2026-12-24): a town's rescue used to end in silence. When it is finished for the first time, Gogo's lines
    // play as soon as the game is back and nothing else is on screen.
    LaunchedEffect(rescueTick) {
        val town = save.p.getInt("rescueThanks", 0)
        if (town <= 0) return@LaunchedEffect
        snapshotFlow { vn == null && panel.isEmpty() && notice == null }.first { it }
        save.p.edit().remove("rescueThanks").apply()
        val lines = if (Dialogue.has(ctx, "q${town}r_done")) Dialogue.block(ctx, "q${town}r_done") else emptyList()
        if (lines.isNotEmpty()) { vn = lines; vnThen = { play(Anim.CHEER) } }
    }

    /** A tap on a quest light: Gogo tells the story, then the constellation (or the critter rescue) opens. */
    fun startQuest(q: Quests.Quest) {
        Quests.tapped(save, q); gMark("quest"); changed()
        Sfx.play(R.raw.sfx_found, 0.6f); Haptic.tap(hv)
        val go: () -> Unit = if (q.kind == Quests.Kind.RESCUE) ({ Rescue.start(ctx, q.town) }) else ({ questOn = q })
        // An intro with nothing written (2026-12-24: placeholders are left out) goes straight on, like the outro.
        val intro = Quests.intro(ctx, save, q)
        if (intro.isEmpty()) go() else { vn = intro; vnThen = go }
    }

    fun tapScene(layout: SceneLayout, o: Offset) {
        if (smallOn != null) return
        val ix = layout.ix(o.x); val iy = layout.iy(o.y)
        // A quest light: its story, then its constellation.
        if (questLights) questsHere.forEachIndexed { i, q -> if (Quests.onLight(layout, i, o)) { startQuest(q); return } }
        // Gogo's study desk: a timed Study (the commitment mode).
        // Only once Study is taught (Tea Garden): a desk crafted in Kamon opened Study before its lesson (review 2026-12-25).
        if (!decorate && study.state == Study.State.NONE && save.studyOpen) place.slots.firstOrNull { save.placed(it.id) == "study_desk" }?.let { s ->
            if (kotlin.math.abs(ix - s.at.x) < s.h * 1.0f && iy in (s.at.y - s.h)..(s.at.y + s.h * 0.1f)) { gMark("desk"); panel = "study"; return }
        }
        // A charged circle: a tap on it opens the rune mini-game.
        if (placing) {
            val c = place.circle
            val ex = (ix - c.x) / (place.circleRx * 1.15f); val ey = (iy - c.y) / (place.circleRy * 1.6f)
            if (ex * ex + ey * ey <= 1f) {
                // Tapping the lit circle also counts as the lesson's objective (its window may still be open).
                if (save.tutorial == Tutorial.RUNES) guideDone = Tutorial.RUNES
                Sfx.play(R.raw.sfx_spell, 0.5f); view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); runeGame = true; return }
        }
        if (decorate) {
            place.slots.filter { Game.slotOpen(save, it) && (save.tutorial >= Tutorial.DONE || it.id == "mantel") }.forEach { s ->
                if (kotlin.math.hypot(ix - s.at.x, iy - (s.at.y - s.h / 2)) < maxOf(s.h * 0.7f, place.height * 0.06f)) { if (s.id == "desk") gMark("deskplace"); panel = "slot:${s.id}"; return }
            }
        }
        // Gogo and Pouic are not drawn: nothing to poke (taps through the lit circle opened her snack bubble).
        if (gogoHidden) return
        // During the restoration Gogo is casting or cheering: a poke would cut that short (and lose the spell's ending).
        if (restoring) return
        // The snack bubbles wait while a lesson or the arrival beat is on: one window at a time (Raphael, 2026-12-16).
        val bubbleOk = save.tutorial >= Tutorial.DONE && study.state == Study.State.NONE && lessonOn == null && !quiet && !revealing && !restoring
        // Pouic: she does a little trick, and a bubble offers the snacks (loop fix 5).
        if (save.pouic && study.state == Study.State.NONE) {
            val ox = (place.homeSpot?.x ?: (place.gogoFeet.x - 330f)) - place.gogoFeet.x
            val pr = layout.spriteRect(otterAnim, ox)
            if (pr.contains(o)) {
                Sfx.play(R.raw.sfx_tap); otterAnim = listOf(Anim.POUIC_DANCE, Anim.POUIC_SNIFF, Anim.POUIC_POUNCE).random(); otterT0 = t
                if (bubbleOk) { giftLine = null; gift = "pouic" to Offset(pr.center.x, pr.top) }; return
            }
        }
        // Gogo herself: a reaction, one of her short lines, and the snacks to give.
        val a = shown?.first ?: anim
        val gr = (deskStand()?.let { layout.withFeet(it) } ?: layout).spriteRect(a)
        if (gr.contains(o) && a.pokeable) {
            Sfx.play(R.raw.sfx_tap); play(if (Math.random() < 0.3) Anim.WAVE else Anim.TAP)
            if (bubbleOk) {
                giftLine = (Dialogue.block(ctx, "tap").firstOrNull() as? Dialogue.Beat.Line)?.text
                gift = "gogo" to Offset(gr.center.x, gr.top + gr.height * 0.12f)
            }
        }
    }

    BackHandler(enabled = smallOn != null && !restoring && !puzzleOn && panel.isEmpty()) { closeSmall() }
    BackHandler(enabled = panel.isNotEmpty()) { panel = "" }

    CompositionLocalProvider(LocalTextScale provides if (save.largeText) 1.25f else 1f) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val screen = with(LocalDensity.current) { Size(maxWidth.toPx(), maxHeight.toPx()) }
        val start = remember(place.id, screen) {
            val l0 = SceneLayout(screen, place)
            place.gogoFeet.x - screen.width / l0.scale / 2f
        }
        var panX by remember(place.id, screen) { mutableFloatStateOf(start) }
        val layout = SceneLayout(screen, place, panX)
        // Gogo walks after her beam in Kamon's places (GogoBeam.kt), and back to the circle's middle after the crystal.
        val smallK = smallWalk.value
        val smallFeet = smallAt?.takeIf { smallK > 0f }?.let { w -> smallStand(w).let { s -> Pt(place.gogoFeet.x + (s.x - place.gogoFeet.x) * smallK, place.gogoFeet.y + (s.y - place.gogoFeet.y) * smallK) } }
        val standAt = smallFeet ?: stand ?: deskStand() ?: (if (beamPlace && beam.moved) Pt(beam.x, place.gogoFeet.y) else null)
        // The same view, with Gogo's feet moved: the painting lines up, only she (and Pouic's offset) changes place.
        val gogoLayout = if (standAt != null) SceneLayout(screen, place.copy(gogoFeet = standAt, gogoScale = place.gogoScale * (if (smallFeet != null) 1f - 0.22f * smallK else 1f)), panX) else layout
        // The small circles take a touch once the place is clean and nothing else is on screen.
        val smallNow by rememberUpdatedState(smalls.isNotEmpty() && save.tutorial >= Tutorial.DONE && !cleaning && !restoring && !teleporting &&
            !casting && !revealing && !decorate && !puzzleOn && recap == null && vn == null && panel.isEmpty() && notice == null && goTo == null)
        val layoutNow by rememberUpdatedState(layout)
        val tapNow by rememberUpdatedState<(Offset) -> Unit>({ o -> tapScene(layoutNow, o) })
        val cleanNow by rememberUpdatedState(cleaning && pullT < 0f && !beamPlace)
        val beamNow by rememberUpdatedState(cleaning && beamPlace && pullT < 0f)
        /** Once the crystal is loose, the view brings it in if it is near a side (finger up only: the camera holds still under it). */
        fun showCrystal(l: SceneLayout, dt: Float) {
            if (!cleaning || !wipe.loose || pullT >= 0f) return
            val cx = l.pt(Clean.crystal(place)).x
            if (cx < l.screen.width * 0.2f || cx > l.screen.width * 0.8f)
                panX = (panX + (cx - l.screen.width / 2f) / l.scale * min(1f, dt * 2.5f)).coerceIn(0f, l.maxPan)
        }
        /** One frame of Gogo's beam: the light, her walk, the crystal's turning, the bowl; then her animation and the view. */
        val beamStep by rememberUpdatedState<(Float) -> Unit>({ dt ->
            val l = layoutNow
            beam.step(dt, l, wipe, cleaning && pullT < 0f, cleanFrac, ctx, soundK) { e ->
                when (e) {
                    GogoBeam.Ev.CLEANED -> {
                        wipeT = t
                        val f = Clean.viewClean(l, wipe)
                        cleanFrac = f
                        if (!wipe.loose && f >= BeamTune.LOOSE_AT) { wipe.loose = true; ashStep(); Sfx.play(R.raw.sfx_wake, 0.45f); Haptic.success(hv) }
                        checkFinds()
                    }
                    GogoBeam.Ev.POP -> popCrystal()
                }
            }
            turnSound.step(dt, beam.turn)
            if (beam.panBy != 0f) panX = (panX + beam.panBy).coerceIn(0f, l.maxPan)
            if (!beam.fingerDown) showCrystal(l, dt)
            heldAnim = when {
                teleporting || casting || restoring -> null
                beam.walk < 0 -> Anim.WALK_LEFT
                beam.walk > 0 -> Anim.WALK_RIGHT
                beam.popped -> null
                beam.power > 0.05f || beam.turn.held -> Anim.CAST_SPELL
                else -> null
            }
        })
        if (beamPlace) LaunchedEffect(place.id) {
            try {
                var last = 0L
                while (true) withFrameNanos { now ->
                    val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceIn(0f, 0.05f)
                    last = now
                    beamStep(dt)
                }
            } finally { heldAnim = null; BeamSound.set(ctx, 0f) }
        }
        // The other places, and the small circles: Gogo's magic turns the crystal while the finger draws circles around it.
        var townFinger by remember(place.id) { mutableStateOf(false) }
        val turnNow by rememberUpdatedState(cleaning && !beamPlace && wipe.loose && pullT < 0f && smallOn == null)
        val turnStep by rememberUpdatedState<(Float) -> Unit>({ dt ->
            val w = smallOn
            if (w != null) w.frame(dt, t) { e, f -> smallEvent(w, e, f) }
            else crystalTurn.step(dt, turnNow) { e ->
                when (e) {
                    CrystalTurn.Ev.GRAB -> Haptic.tap(hv)
                    CrystalTurn.Ev.CLICK -> Haptic.tick(ctx, 9L, 0.6f)
                    CrystalTurn.Ev.ROOT -> {
                        Sfx.play(R.raw.kds_ice, BeamTune.ICE, 0.95f + 0.1f * crystalTurn.progress)
                        Sfx.play(R.raw.stone_short, 0.6f, 0.85f + 0.35f * crystalTurn.progress); Haptic.buzz(ctx, 22)
                    }
                    CrystalTurn.Ev.OUT -> pullCrystal()
                }
            }
            val turning = w?.turn ?: crystalTurn
            turnSound.step(dt, turning)
            if (turnNow && !townFinger) showCrystal(layoutNow, dt)
            // She casts while it turns; walking and the scene's own animations go first.
            if (turning.held && (w == null || smallWalk.value >= 1f)) { if (heldAnim == null) heldAnim = Anim.CAST_SPELL }
            else if (heldAnim == Anim.CAST_SPELL) heldAnim = null
        })
        if (!beamPlace && sceneDef != null) LaunchedEffect(place.id) {
            try {
                var last = 0L
                while (true) withFrameNanos { now ->
                    val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceIn(0f, 0.05f)
                    last = now
                    turnStep(dt)
                }
            } finally { if (heldAnim == Anim.CAST_SPELL) heldAnim = null }
        }
        /** A wipe under the finger; near a side of the screen the view slides along, so all of a wide place can be cleaned. */
        fun wipeAt(o: Offset) {
            val l = layoutNow
            wipe.at(l.ix(o.x), l.iy(o.y), Clean.brush(l))
            wipeT = t
            val edge = l.screen.width * 0.1f
            if (o.x < edge) panX = (panX - (edge - o.x) / edge * 16f / l.scale).coerceIn(0f, l.maxPan)
            else if (o.x > l.screen.width - edge) panX = (panX + (o.x - (l.screen.width - edge)) / edge * 16f / l.scale).coerceIn(0f, l.maxPan)
            // A soft brushing sound while the finger moves, and a chime at each quarter on the way.
            if (t - wipeSnd > 0.28f) { wipeSnd = t; Sfx.play(R.raw.kds_cloth, 0.22f, 0.9f + 0.25f * kotlin.random.Random.nextFloat()) }
            val f = Clean.viewClean(l, wipe)
            cleanFrac = f
            val q = (f / Clean.LOOSE_AT * 4f).toInt().coerceAtMost(4)
            if (q > cleanMark && !wipe.loose) { cleanMark = q; if (q < 4) { Sfx.play(R.raw.sfx_tap, 0.4f, 0.9f + 0.15f * q); Haptic.tick(hv) } }
            if (!wipe.loose && f >= Clean.LOOSE_AT) {
                wipe.loose = true; ashStep()
                Sfx.play(R.raw.sfx_wake, 0.45f); Haptic.success(hv)
            }
            checkFinds()
        }
        val tod = remember(resumes) { timeOfDayNow() }

        // ---- The Scene.
        val b = bg
        if (b != null) Canvas(Modifier.fillMaxSize()
            // The beam's hit (GogoBeam.kt): the camera moves in on the crystal as its roots snap, and shakes on the snaps.
            .graphicsLayer {
                @Suppress("UNUSED_VARIABLE") val frameTick = t
                val k = size.height / 620f   // the shake is in ash-scene pixels (its camera shows 620 of height)
                val shakePx = if (beamPlace) beam.shake * k else 0f
                val push = if (beamPlace) beam.push else 0f
                if (push > 0.001f || shakePx > 0f) {
                    val c = layoutNow.pt(beam.crystal())
                    val z = 1f / (1f - BeamTune.PUSH_IN * push) + shakePx * 2.2f / size.width
                    scaleX = z; scaleY = z
                    transformOrigin = TransformOrigin((c.x / size.width).coerceIn(0f, 1f), (c.y / size.height).coerceIn(0f, 1f))
                    translationX = (kotlin.random.Random.nextFloat() * 2f - 1f) * shakePx
                    translationY = (kotlin.random.Random.nextFloat() * 2f - 1f) * shakePx
                } else if (smallZoom.value > 0.001f && smallAt != null) {
                    // On a small circle: it comes to the middle, as far as the screen's own picture reaches (what lies beyond
                    // has no evening light on it: the emulator showed a darker band there).
                    val f = smallZoom.value; val l = layoutNow
                    val c = l.pt(smallAt!!.c.at); val z = 1f + (SMALL_ZOOM - 1f) * f
                    transformOrigin = TransformOrigin(0f, 0f); scaleX = z; scaleY = z
                    translationX = ((size.width * 0.5f - c.x * z) * f).coerceIn(size.width * (1f - z), 0f)
                    translationY = ((size.height * 0.62f - c.y * z) * f).coerceIn(size.height * (1f - z), 0f)
                } else { scaleX = 1f; scaleY = 1f; translationX = 0f; translationY = 0f }
            }
            // A small circle takes the touch first: from the whole view it moves in on it, then every gesture is for it.
            .pointerInput(place.id, screen) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (!smallNow) return@awaitEachGesture
                    fun at(o: Offset) = layoutNow.let { l -> Pt(l.ix(o.x), l.iy(o.y)) }
                    val w = smallOn ?: smalls.firstOrNull { it.step != SmallWork.Step.DONE && it.near(at(down.position)) } ?: return@awaitEachGesture
                    down.consume()
                    if (smallOn == null) openSmall(w)
                    val ev = { e: SmallWork.Ev, f: Float -> smallEvent(w, e, f) }
                    val path = w.path(layoutNow, SMALL_ZOOM)
                    w.down(at(down.position), path, t, ev)
                    try {
                        while (true) {
                            val e = awaitPointerEvent(PointerEventPass.Initial)
                            val c = e.changes.firstOrNull { it.id == down.id }
                            e.changes.forEach { it.consume() }
                            if (c == null || !c.pressed) break
                            touchPoints(c).forEach { w.move(at(it), path, t, ev) }
                        }
                    } finally { w.up() }
                }
            }
            // Kamon's places: a finger on the scene aims Gogo's beam (it goes first and takes the touch, so nothing pans or taps).
            .pointerInput(place.id, screen) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (!beamNow) return@awaitEachGesture
                    down.consume()
                    beam.down(down.position, layoutNow)
                    try {
                        while (true) {
                            val e = awaitPointerEvent(PointerEventPass.Initial)
                            val c = e.changes.firstOrNull { it.id == down.id }
                            e.changes.forEach { it.consume() }  // a second finger does nothing either
                            if (c == null || !c.pressed) break
                            // Every touch point since the last event too (research 2026-12-25: a fast stroke leaves no gaps).
                            touchPoints(c).forEach { beam.move(it, layoutNow) }
                        }
                    } finally { beam.up(layoutNow) }
                }
            }
            // The other places: once the cover is off, a finger on or around the red crystal draws circles around it (it takes the
            // touch); anywhere else it goes on wiping.
            .pointerInput(place.id, screen) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    fun at(o: Offset) = layoutNow.let { l -> Pt(l.ix(o.x), l.iy(o.y)) }
                    if (!turnNow || !crystalTurn.near(at(down.position), Clean.path(layoutNow))) return@awaitEachGesture
                    down.consume(); townFinger = true
                    crystalTurn.down(at(down.position), Clean.path(layoutNow))
                    try {
                        while (true) {
                            val e = awaitPointerEvent(PointerEventPass.Initial)
                            val c = e.changes.firstOrNull { it.id == down.id }
                            e.changes.forEach { it.consume() }
                            if (c == null || !c.pressed) break
                            touchPoints(c).forEach { crystalTurn.move(at(it), Clean.path(layoutNow)) }
                        }
                    } finally { crystalTurn.up(); townFinger = false }
                }
            }
            .pointerInput(place.id, screen) {
                var wiping = false
                fun end() { wipe.lift(); crystalTurn.up(); if (wiping) townFinger = false; wiping = false }
                detectDragGestures(onDragStart = { o -> wiping = cleanNow; if (wiping) { townFinger = true; wipeAt(o) } }, onDragEnd = { end() }, onDragCancel = { end() }) { ch, amount ->
                    if (wiping) { if (cleanNow) {
                        // The finger that wiped the last of the cover off can go straight on around the crystal.
                        if (turnNow) crystalTurn.move(layoutNow.let { l -> Pt(l.ix(ch.position.x), l.iy(ch.position.y)) }, Clean.path(layoutNow))
                        if (crystalTurn.held) wipe.lift() else wipeAt(ch.position)
                    } }
                    else panX = (panX - amount.x / layoutNow.scale).coerceIn(0f, layoutNow.maxPan)
                }
            }
            .pointerInput(place.id, screen) { detectTapGestures(onTap = { tapNow(it) }) }) {
            val sh = shown
            val held = heldAnim
            val frame = sh?.let { (a, f) ->
                when {
                    // Casting her beam: the pose with her hands joined, held (frame 4).
                    held != null && a == held && a == Anim.CAST_SPELL -> f.getOrNull(3) ?: f.lastOrNull()
                    // Walking after the light: a loop, faster when she hurries.
                    held != null && a == held && a.walk -> f.getOrNull(loopFrame(a, if (beamPlace) beam.walkMs.toLong() else (t * 1000f).toLong())) ?: f.firstOrNull()
                    else -> frameAt(a, ((t - animT0) * 1000).toLong())?.let { f.getOrNull(it) } ?: f.lastOrNull()
                }
            }
            val os = otterShown
            val otterFrame = os?.let { (a, f) -> frameAt(a, ((t - otterT0) * 1000).toLong())?.let { f.getOrNull(it) } ?: f.lastOrNull() }
            val otterX = (place.homeSpot?.x ?: (place.gogoFeet.x - 330f)) - place.gogoFeet.x
            // Big furniture (the study desk) is graded like the painting, with a soft contact shadow, and drawn over Gogo when her feet are above its base.
            val feetY = standAt?.y ?: place.gogoFeet.y
            // Only empty spots that something in the bag can go into are marked, so the + shows exactly where a piece belongs.
            fun slotFits(s: Slot) = Recipes.all.any { it.kind == RecipeKind.FURNITURE && save.furniture(it.id) > 0 && ((it.id == "study_desk") == (s.id == "desk")) && (s.id == "desk" || Furn.fits(it.id, s.kind)) }
            fun DrawScope.bigFurniture(s: Slot, shadow: Boolean, body: Boolean) {
                val furn = save.placed(s.id)?.let { furnIcons[it] } ?: return
                val h = (Furn.height(save.placed(s.id) ?: "") ?: s.h) * layout.scale; val w = h * furn.width / furn.height
                val c = layout.pt(s.at)
                if (shadow) {
                    val sw = w * 1.04f; val sh = h * 0.2f
                    drawOval(Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent), Offset(c.x, c.y - sh * 0.15f), sw / 2f),
                        Offset(c.x - sw / 2f, c.y - sh * 0.65f), Size(sw, sh))
                }
                if (body) drawImage(furn, IntOffset.Zero, IntSize(furn.width, furn.height), IntOffset((c.x - w / 2).roundToInt(), (c.y - h).roundToInt()),
                    IntSize(w.roundToInt(), h.roundToInt()), colorFilter = ColorFilter.colorMatrix(sceneMatrix(tod, place.paintedAtNight)), filterQuality = FilterQuality.High)
            }
            val deskSlot = place.slots.firstOrNull { it.id == "desk" }
            // Hidden while a circle is spotlit (gogoHidden): the spotlight cut her in half (Raphael, 2026-12-15 and 12-16).
            val hideGogo = gogoHidden
            drawScene(gogoLayout, b, tod, if (hideGogo) null else frame, sh?.first, t, companion = if (save.pouic && !hideGogo && !basketNap) otterFrame else null,
                companionAnim = os?.first, companionX = otterX - (gogoLayout.place.gogoFeet.x - place.gogoFeet.x), circleLit = if (placing) 0.5f + 0.5f * sin(t * 3f) else circleFrac * (0.3f + 0.1f * sin(t * 2f)), dusty = bgDusty, dustyA = dustA,
                cover = if (sceneDef != null && place.id != Places.ATELIER.id) ({ with(Clean) { drawCover(layout, cover, bgDusty != null, t) } }) else null,
                wipes = if (sceneDef != null && place.id != Places.ATELIER.id) ({ wipe.ver.intValue; with(Clean) { drawWipes(layout, wipe) } }) else null,
                underDust = if (smalls.isNotEmpty() && (cleaning || dustA > 0.001f)) ({
                    val dark = when (tod) { TimeOfDay.DAY -> 0f; TimeOfDay.TWILIGHT -> 0.45f; TimeOfDay.NIGHT -> 0.85f }
                    smalls.forEach { w -> drawSmallCircle(layout, w, t, dark, inviting = false, active = false) }
                    with(Quests) { findsHere.forEach { q -> if (q !== foundQ) findImgs[q.id]?.let { drawHiddenFind(layout, q.find!!, it) } } }
                }) else if (findsHere.isNotEmpty()) ({ with(Quests) { findsHere.forEach { q -> if (q !== foundQ) findImgs[q.id]?.let { drawHiddenFind(layout, q.find!!, it) } } } }) else null,
                foreground = {
                    // Gogo and Pouic stand on the floor line: with their feet above the desk's base they are behind it.
                    if (deskSlot != null && feetY < deskSlot.at.y) bigFurniture(deskSlot, shadow = false, body = true)
                    if (deskSlot != null && decorate && Game.slotOpen(save, deskSlot) && save.tutorial >= Tutorial.DONE && save.placed("desk") == null && slotFits(deskSlot)) {
                        val c = layout.pt(Pt(deskSlot.at.x, deskSlot.at.y - deskSlot.h / 2))
                        val r = (28f + 4f * sin(t * 4f)) * layout.scale * place.height / 941f
                        drawCircle(Brush.radialGradient(listOf(Turquoise.copy(alpha = 0.7f), Color.Transparent), c, r * 2.2f), r * 2.2f, c, blendMode = BlendMode.Screen)
                        drawCircle(Color.White, r, c, style = Stroke(3f))
                        drawLine(Color.White, Offset(c.x - r * 0.5f, c.y), Offset(c.x + r * 0.5f, c.y), 4f)
                        drawLine(Color.White, Offset(c.x, c.y - r * 0.5f), Offset(c.x, c.y + r * 0.5f), 4f)
                    }
                }, props = {
                // Decorations on their fixed spots.
                place.slots.forEach { s ->
                    if (s.id == "desk") { bigFurniture(s, shadow = true, body = feetY >= s.at.y); return@forEach }
                    val placedId = save.placed(s.id)
                    // Pouic naps in her basket while Gogo studies.
                    val furn = if (placedId == "pouic_basket" && basketNap && basketFrames.isNotEmpty()) basketFrames[((t * 2f).toInt()) % basketFrames.size] else placedId?.let { furnIcons[it] }
                    if (furn != null) {
                        val h = (Furn.height(placedId ?: "") ?: s.h) * layout.scale; val w = h * furn.width / furn.height
                        val c = layout.pt(s.at)
                        drawImage(furn, IntOffset.Zero, IntSize(furn.width, furn.height), IntOffset((c.x - w / 2).roundToInt(), (c.y - h).roundToInt()),
                            IntSize(w.roundToInt(), h.roundToInt()), filterQuality = FilterQuality.High)
                    }
                    if (decorate && Game.slotOpen(save, s) && (save.tutorial >= Tutorial.DONE || s.id == "mantel") && placedId == null && slotFits(s)) {
                        val c = layout.pt(Pt(s.at.x, s.at.y - s.h / 2))
                        val r = (28f + 4f * sin(t * 4f)) * layout.scale * place.height / 941f
                        drawCircle(Brush.radialGradient(listOf(Turquoise.copy(alpha = 0.7f), Color.Transparent), c, r * 2.2f), r * 2.2f, c, blendMode = BlendMode.Screen)
                        drawCircle(Color.White, r, c, style = Stroke(3f))
                        drawLine(Color.White, Offset(c.x - r * 0.5f, c.y), Offset(c.x + r * 0.5f, c.y), 4f)
                        drawLine(Color.White, Offset(c.x, c.y - r * 0.5f), Offset(c.x, c.y + r * 0.5f), 4f)
                    }
                }
                if (sceneDef == null) with(Runes) {
                    drawDust(layout, place, dustA, t)
                }
            })
            // Cleaning: the red crystal on the circle, and the moving pointer that shows the gesture.
            if (cleaning || (pullT >= 0f && t - pullT < 1.2f)) with(Clean) {
                drawCrystalRoots(layout, crystalTurn.roots, t)
                drawCrystal(layout, wipe.loose, if (pullT >= 0f) ((t - pullT) / 1.0f).coerceIn(0f, 1f) else 0f, t, crystalTurn)
                if (!beamPlace && wipe.loose && pullT < 0f) {
                    drawTurnPath(layout, Clean.path(layout), crystalTurn, t)
                    drawTurnThreads(layout, layout.pt(Clean.crystal(place)) + crystalTurn.lean(place.height * 0.045f) * layout.scale, beamHand(gogoLayout, sh?.first ?: anim), crystalTurn, t)
                }
                if (cleaning && !wipe.loose && pullT < 0f && ((Clean.firstTime(save) && wipe.empty) || t - wipeT > 7f))
                    drawGuide(layout, t, findsHere.firstOrNull { it !== foundQ }?.let { Quests.spot(place, it.find!!) })
            }
            // Find quests: a glint over the cover where the thing lies; once found, it jumps out, floats until its lines are said and flies to her hands.
            with(Quests) {
                if (cleaning && pullT < 0f) findsHere.forEach { q -> if (q !== foundQ) drawFindGlint(layout, q.find!!, t, cleanFrac * 2f) }
                val fq = foundQ; val fi = foundImg
                if (fq != null && fi != null && foundAt >= 0f) drawFoundFind(layout, fq.find!!, fi, t - foundAt, foundGone, beamHand(gogoLayout, sh?.first ?: anim))
            }
            // Gogo's beam over everything in the scene, from her hands; the path around the crystal; the white flash of the pop.
            if (beamPlace) {
                drawBeamLayer(layout, beam, beamHand(gogoLayout, sh?.first ?: anim), cover, wipe, t)
                if (beam.flash > 0.01f) drawRect(Color(1f, 0.85f, 0.8f).copy(alpha = beam.flash.coerceAtMost(1f)))
            }
            // The small circles, once nothing covers the place any more (before that they lie under the cover, see underDust).
            if (smalls.isNotEmpty() && !cleaning && dustA <= 0.001f) {
                val dark = when (tod) { TimeOfDay.DAY -> 0f; TimeOfDay.TWILIGHT -> 0.45f; TimeOfDay.NIGHT -> 0.85f }
                smalls.forEach { w -> drawSmallCircle(layout, w, t, dark, inviting = smallNow && smallOn == null && smallZoom.value < 0.05f && w.step != SmallWork.Step.DONE && !placing, active = smallOn === w && !puzzleOn, zoom = SMALL_ZOOM, hand = beamHand(gogoLayout, sh?.first ?: anim)) }
            }
            // The quest lights, floating beside the circle.
            if (questLights) with(Quests) { questsHere.forEachIndexed { i, q -> drawLight(layout, q, i, t, fresh(save, q)) } }
        }

        // ---- Faint arrows at the edges of a wide Scene: it can be swiped (Raphael, 2026-12-15).
        if (bg != null && layout.maxPan > 1f && recap == null && vn == null && panel.isEmpty() && !puzzleOn && smallOn == null) {
            val a = 0.12f + 0.22f * (0.5f + 0.5f * sin(t * 1.6f))
            if (panX > 4f) Text("‹", color = HudCream.copy(alpha = a), fontSize = 64.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterStart).safe().padding(start = 6.dp))
            if (panX < layout.maxPan - 4f) Text("›", color = HudCream.copy(alpha = a), fontSize = 64.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterEnd).safe().padding(end = 6.dp))
        }

        // ---- HUD (fades; hidden while searching).
        val tut = save.tutorial
        val free = recap == null && vn == null && panel.isEmpty() && notice == null && goTo == null && smallOn == null
        if (free && !searching) Box(Modifier.fillMaxSize().safe().alpha(if ((tut < Tutorial.DONE && !studying) || lessonOn != null) 1f else if (studying) maxOf(hudAlpha, 0.0f) else maxOf(hudAlpha, 0.25f))) {
            // The place plaque with the Witchcraft level, centred between the big To-Go List button and the menu roll
            // (the earlier version's dark plaque). After the tutorial, a tap opens the map.
            if (tut > Tutorial.STUDY) Box(Modifier.align(Alignment.TopCenter).padding(start = 250.dp, end = 50.dp, top = 6.dp).spot("plaque")) {
                val lv = save.level
                PlacePlaque(place.name, lv, (save.xp - World.xpFor(lv)).toFloat() / (World.xpFor(lv + 1) - World.xpFor(lv)),
                    next = if (tut >= Tutorial.DONE && lv < Levels.MAX) Levels.text(lv + 1).takeIf { it.isNotEmpty() } else null,
                    goal = if (tut >= Tutorial.DONE) storyGoal(save, place) else null,
                    // "Draw the last constellation": the line itself draws it (tapping what the text says does it).
                    onGoal = World.locOf(place)?.takeIf { tut >= Tutorial.DONE && !cleaning && !restoring && Connection.ready(save, it) }?.let { l -> { drawLast(l) } },
                    // Not while the place is still to clean: a wipe that began on the plaque opened the map in the middle of
                    // the cleaning (emulator, review 2026-12-25). With no click, the plaque lets the wipe through. The map
                    // stays in the menu.
                    onClick = if (tut >= Tutorial.DONE && !cleaning) ({ menuOpen = false; gMark("map"); panel = "map" }) else null)
            }
            if (tut >= Tutorial.DONE) {
                // Top left: Gogo's To-Go List. Right edge: the menu roll (the beige UI Raphael prefers).
                val goals = Goals.list(ctx, save)
                HudButton("My To-Go List!", Modifier.align(Alignment.TopStart).padding(10.dp).spot("list"), big = true, dot = goals.any { it.done(ctx, save) },
                    glow = goals.any { it.done(ctx, save) } || save.listSig(goals) != save.listSeen, icon = { ListScrollIcon(it) }) { gMark("list"); panel = "list" }
                // The menu hides in a parchment roll at the right edge; a tap unrolls the sheet out of it, to the left
                // (Raphael, 2026-12-15). The roll stays put and grows to the sheet's height; the medallions pop in one by one.
                // It glows until it has been opened once (first-press rule).
                if (menuOpen) Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { menuOpen = false })
                Row(Modifier.align(Alignment.TopEnd).padding(top = 6.dp), verticalAlignment = Alignment.Top) {
                    AnimatedVisibility(menuOpen, enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
                        exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut()) {
                        MenuSheet(Modifier.spot("menusheet")) {
                            val items = listOf<Triple<String, Int, () -> Unit>>(
                                Triple("Map", 0) { menuOpen = false; gMark("map"); panel = "map" },
                                Triple("Quests", R.drawable.kit_icon_scroll) { menuOpen = false; panel = "quests" },
                                Triple("Crafting", R.drawable.ui_ic_craft) { menuOpen = false; gMark("craft"); panel = "craft" },
                                Triple("Decorate", R.drawable.furn_study_desk) { menuOpen = false; gMark("decorate"); startDecorate() },
                                Triple("Album", R.drawable.ui_ic_grimoire) { menuOpen = false; panel = "album" },
                                Triple("Journal", R.drawable.ui_ic_quill) { menuOpen = false; panel = "journal" },
                                Triple("Settings", R.drawable.ui_ic_settings) { menuOpen = false; panel = "settings" },
                                Triple("Pen", R.drawable.ui_ic_pen) { menuOpen = false; gMark("pen"); panel = "pen" },
                                Triple("Star Atlas", R.drawable.ui_ic_book_open) { menuOpen = false; panel = "atlas" },
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items.chunked(3).forEachIndexed { r, row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        row.forEachIndexed { c, (label, icon, go) ->
                                            // The lesson spotlight reads the medallion's place outside the pop-in scale.
                                            PopIn(r * 3 + c, when (label) { "Map" -> Modifier.spot("map"); "Decorate" -> Modifier.spot("decorate"); "Pen" -> Modifier.spot("pen"); "Crafting" -> Modifier.spot("craftbtn"); else -> Modifier }) {
                                                Medallion(icon, label, size = 68.dp, compass = label == "Map", dot = (label == "Pen" && penNews()) || (label == "Quests" && questNews), onClick = go)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    MenuRollTab(menuOpen, Modifier.spot("menutab"), glow = !save.p.getBoolean("menuSeen", false), dot = questNews) {
                        if (menuOpen) menuOpen = false
                        else { menuOpen = true; Sfx.play(R.raw.sfx_page2, 0.4f); gMark("menu"); save.p.edit().putBoolean("menuSeen", true).apply() }
                    }
                }
            }
            // Walk / Study, bottom right.
            if (study.state == Study.State.NONE) Row(Modifier.align(Alignment.BottomEnd).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // No Walk button: steps always count. A small step counter glows when a walk is waiting;
                // tapping it shows the walk (Raphael, 2026-12-14).
                // Furniture Gogo is building: always in view until it is revealed, so a craft never "disappears"
                // (Raphael, build 387: "I don't see anything progressing"). Its ring fills with the walk; tap = what to do.
                if (tut >= Tutorial.DONE) Recipes.byId(save.crafting)?.let { b ->
                    val pend = Steps.pending(ctx)
                    // Steps finish it only when they count, once a day at the player's hour (2026-12-22).
                    val ready = Game.walkWaiting(ctx, save)
                    // Walking: a few sparks fly from the step counter into this chip each time the count grows (Raphael, 2026-12-18).
                    LaunchedEffect(pend / 15) { if (pend > 0 && !ready) { sparkFrom = guideSpots["steps"]?.center; sparkTick++ } }
                    HudButton(if (ready) "${b.name} ready! ›" else "Building · ${b.name}",
                        Modifier.align(Alignment.CenterVertically).spot("building").scale(chipPop.value), glow = ready,
                        icon = { BuildingIcon(b.icon, if (ready) 1f else pend.toFloat() / Game.WALK_MIN, it) }) {
                        gMark("craftwhen")
                        if (ready) { decorate = false; searching = false; tryCheckIn() }
                        else toast = "I'm building the **${b.name}**. **Study 1 min** with me, or it's ready when your steps count at **${Steps.hourText(save)}**!"
                    }
                }
                // Study, once taught at the Tea Garden (2026-12-22): only ever started by the player.
                if (tut >= Tutorial.DONE && save.studyOpen) {
                    HudButton("Study", Modifier.align(Alignment.CenterVertically).spot("studybtn"), glow = !gSeen("study"),
                        icon = { Image(painterResource(R.drawable.ui_ic_book_open), "Study", it) }) { gMark("study"); panel = "study" }
                }
                if (tut >= Tutorial.DONE && save.walkOpen) {
                    val waiting = Game.walkWaiting(ctx, save)
                    // Short labels: this row must end left of the Ley bar (layout rule, 2026-12-15).
                    HudButton("${"%,d".format(Steps.today(ctx))}" + (if (waiting) " ›" else ""),
                        Modifier.align(Alignment.CenterVertically).spot("steps"), glow = waiting,
                        icon = { Image(painterResource(R.drawable.ui_ic_steps), "Steps", it) }) { gMark("steps"); panel = "walk" }
                }
            }
            if (study.state == Study.State.DONE) HudButton("See her finds ›", Modifier.align(Alignment.BottomEnd).padding(12.dp), big = true, glow = true) {
                decorate = false; searching = false; tryCheckIn()
            }
            // A timed Study (the desk) left for more than 10 s is paused, and nothing could restart it: the step counter,
            // the lessons and Gogo's own Study all wait for it (review 2026-12-16; the picker promised "Resume any time!").
            if (study.state == Study.State.PAUSED && tut >= Tutorial.DONE) Row(Modifier.align(Alignment.BottomEnd).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                HudButton("Stop") { Study.stop(ctx); study = Study.get(ctx); tryCheckIn() }
                HudButton("Resume Study · ${(study.leftMs + 59_999L) / 60_000L} min left", big = true, glow = true) {
                    Study.resume(ctx); study = Study.get(ctx); play(Anim.READING)
                }
            }
            // A timed Study running: the time left, and a way to stop early (the minutes done count). Only once the HUD
            // shows again after a touch, so a tap on the dark screen cannot stop it by accident.
            if (studying && !study.auto && tut >= Tutorial.DONE && hudAlpha > 0.9f) Row(Modifier.align(Alignment.BottomEnd).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                HudButton("Stop") { Study.stop(ctx); study = Study.get(ctx); tryCheckIn() }
                Text("Studying · ${(study.leftMs + 59_999L) / 60_000L} min left", color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    fontSize = 17.sp, modifier = Modifier.clip(RoundedCornerShape(22.dp)).background(KitInk)
                        .border(2.dp, HudGoldLine, RoundedCornerShape(22.dp)).padding(horizontal = 14.dp, vertical = 5.dp))
            }
            // Crystals Gogo senses: here (search), or elsewhere (go there). Not while this place is still to clean: it
            // asked players to leave in the middle of a wipe (review 2026-12-25).
            // Nor while this town still has a circle to fix or its last constellation to draw.
            if (!placing && !cleaning && tut >= Tutorial.DONE && smalls.all { it.step == SmallWork.Step.DONE } &&
                World.locOf(place)?.let { Connection.ready(save, it) } != true) {
                Game.sensable(save).firstOrNull { it.place.id != place.id }?.let { other ->
                    // A place still under its cover has no awake circle yet: it waits to be cleaned (review 2026-12-25).
                    val label = if (Clean.needed(save, other.place.id)) "Let's clean ${other.place.inText} ›" else "Let's fix the circle in ${other.place.inText} ›"
                    HudButton(label, Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 66.dp)) { teleport(other.place) }
                }
            }
            if (decorate && tut >= Tutorial.DONE) Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // What to do in this mode, in one line (review 2026-12-16: it showed only the way out).
                // With nothing in the bag that fits, there is no + at all: say so, and offer Crafting (review 2026-12-25: the
                // Decorate lesson sent new players into an empty mode that asked them to tap a + that wasn't there).
                val any = Game.placeable(save, place)
                Text(rich(if (any) "Tap a glowing **+** to place furniture. Only spots that fit what you own are shown."
                    else "Nothing to place yet. **Craft** furniture first, then come back here.", Kit.Cream), fontSize = 15.sp,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(KitInk).padding(horizontal = 10.dp, vertical = 3.dp))
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!any) HudButton("Crafting", glow = true) { decorate = false; panel = "craft" }
                    HudButton("Done decorating") { decorate = false }
                }
            }
        }

        // ---- This place's magic circle, top centre: its charge in plain numbers (Raphael, 2026-12-15: show the
        // requirement clearly). Out of the fading HUD (review 2026-12-16): it fills live while Gogo studies, which is
        // the answer to "what is she doing?", and it says when the circle is awake and what to do then.
        // The top-centre band stacks: plaque, then the magic circle chip (or the name card), measured, so none overlaps.
        val belowPlaque = guideSpots["plaque"]?.takeIf { tut > Tutorial.STUDY }?.let { with(LocalDensity.current) { it.bottom.toDp() } + 4.dp } ?: 58.dp
        val chipOn = free && !searching && !puzzleOn && !decorate && tut >= Tutorial.DONE && !cardOn && !casting && !revealing && (circleWaits || placing)
        // While the finger aims Gogo's beam, the card steps back so the light under it shows (the words about the crystal stay clear).
        val cardA by animateFloatAsState(if (beamPlace && beam.busy && !wipe.loose) 0.3f else 1f, tween(250), label = "cleanCardA")
        if (cleaning && pullT < 0f && free && !puzzleOn && !decorate && !cardOn && !casting && !revealing)
            CleanCard(cover, cleanFrac, wipe.loose, Modifier.align(Alignment.TopCenter).safe().padding(start = 250.dp, end = 50.dp, top = belowPlaque)
                .graphicsLayer { alpha = cardA }, word = Clean.word(place, cover), beam = beamPlace, turn = crystalTurn.say,
                looseAt = if (beamPlace) BeamTune.LOOSE_AT else Clean.LOOSE_AT,
                find = (foundQ ?: findsHere.firstOrNull())?.find?.what, found = foundQ != null)
        if (chipOn) {
            val mult = if (save.isDayOne()) World.DAY_ONE_MULT else 1L
            val rate = if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN
            val left = (circleNeed - save.charge(place.id) - circleLive).coerceAtLeast(0L)
            val secs = (left * 60L + rate * mult - 1) / (rate * mult)
            // Only when it fills within this session (a timed Study may end first).
            val countdown = if (!placing && studying && left > 0 && secs * 1_000L <= study.leftMs) secs.toInt() else null
            androidx.compose.runtime.key(place.id) {
                CircleChip(circleFrac, placing, countdown,
                    // Under the place plaque, never over its level bar or "Next:" line (they overlapped by ~35 dp).
                    Modifier.align(Alignment.TopCenter).safe().padding(start = 250.dp, end = 50.dp, top = belowPlaque).spot("chip"),
                    onTap = if (placing) debounced({ Sfx.play(R.raw.sfx_spell, 0.5f); runeGame = true }) else null) { pct ->
                    if (placing) {
                        // Awake: the next action, pointing at the glowing circle (the chip itself works too).
                        Text(rich("Let's fix the **magic circle**!", Kit.Cream), fontSize = 15.sp)
                        Text(rich("→ Tap it to draw the constellation.", Kit.Cream), fontSize = 15.sp)
                    } else {
                        val min = ((left + rate * mult - 1) / (rate * mult)).coerceAtLeast(if (left > 0) 1 else 0)
                        // A walk under 100 steps does not count yet (it waits for more), so never ask for less.
                        val stepsLeft = ((left + mult - 1) / mult).coerceAtLeast(Game.WALK_MIN)
                        Text(rich("**Magic circle** $pct%", Kit.Cream), fontSize = 15.sp)
                        if (left == 0L) Text(rich("It **works**!", Kit.Cream), fontSize = 15.sp)
                        else if (study.state == Study.State.NONE) Text(rich("Study **$min min** or walk **${"%,d".format(stepsLeft)} steps**", Kit.Cream), fontSize = 15.sp)
                        else if (countdown != null) Text(rich("Ready in **" + (if (countdown >= 60) "${(countdown + 59) / 60} min" else "$countdown s") + "**", Kit.Cream), fontSize = 15.sp)
                    }
                }
            }
        }

        // ---- On a small circle: its card on the free side of the screen, and the way back.
        smallOn?.let { w ->
            val left = w.c.at.x < place.circle.x
            val popping by remember(w) { derivedStateOf { w.step == SmallWork.Step.CIRCLE && w.popT >= 0f && t - w.popT < 1.1f } }
            val wrong by remember(w) { derivedStateOf { t - w.wrongAt < 3f } }
            val talk = recap == null && vn == null && panel.isEmpty() && !puzzleOn && !popping
            AnimatedVisibility(talk, Modifier.align(if (left) Alignment.TopEnd else Alignment.TopStart).safe().padding(horizontal = 26.dp, vertical = 14.dp), enter = fadeIn(tween(300)), exit = fadeOut(tween(200))) {
                SmallCard(w, wrong)
            }
            if (talk && !restoring) HudButton("‹ Back", Modifier.align(Alignment.BottomEnd).safe().padding(12.dp)) { closeSmall() }
        }

        // ---- A place seen for the first time: its name, big, as Gogo arrives (the classic area title card), then it fades.
        AnimatedVisibility(cardOn && nameCard != null && recap == null && vn == null, Modifier.align(Alignment.TopCenter).padding(top = belowPlaque + 6.dp),
            enter = fadeIn(tween(500)), exit = fadeOut(tween(700))) {
            val card = nameCard
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val glow = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 3f), 12f))
                card?.first?.let { Text(it, color = HudCream.copy(alpha = 0.9f), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, style = glow) }
                Text(card?.second ?: "", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 40.sp, style = glow)
                Box(Modifier.width(220.dp).height(2.dp).background(HudGoldLine.copy(alpha = 0.9f)))
            }
        }

        // The bar to the next towns (Connection.kt), bottom left: always in view (never fades) while this town has steps left or
        // its last constellation waits. It replaced the Ley energy bar on 2026-12-26.
        if (tut >= Tutorial.DONE && recap == null && vn == null && !searching && !decorate && !puzzleOn && !panel.startsWith("map")) {
            val town = townHere?.takeIf { !Connection.linked(save, it) }
            val linkReady = town != null && !restoring && Connection.ready(save, town)
            // The Critter Pen, always one tap away (Raphael, 2026-12-18): above the bar, bottom left. It glows with a
            // red dot while something waits there (its first visit, a toy to place).
            // C3: tonight's sky at the Observatory, above the Pen, once a day.
            if (!cleaning && smallOn == null && StarBonus.tonightReady(save, place)) TonightButton(Modifier.align(Alignment.BottomStart).safe().padding(start = 30.dp, bottom = if (town != null) 114.dp else 70.dp)) {
                menuOpen = false; play(Anim.WAVE)
                say("tonight_sky") { StarBonus.tonight(ctx, save)?.let { bonusSky = it; bonusKind = "tonight" } }
            }
            if (smallOn == null) Box(Modifier.align(Alignment.BottomStart).safe().padding(start = 8.dp, bottom = if (town != null) 52.dp else 8.dp).spot("penbtn")) {
                ChestButton(penNews()) { menuOpen = false; gMark("pen"); panel = "pen" }
            }
            // Slim corner chip: it must never cover the magic circle's runes (Raphael, 2026-12-15).
            if (town != null) ConnectionChip(barFill, barSteps, Connection.total(town),
                // A town whose neighbours are all open already still has its circles to fix: the bar then says that.
                title = if (Connection.ahead(save, town).isEmpty()) "Circles to fix" else "To the next towns", ready = linkReady,
                modifier = Modifier.align(Alignment.BottomStart).safe().padding(start = 12.dp, bottom = 8.dp).spot("bar"),
                onTap = when {
                    cleaning || restoring || smallOn != null -> null
                    linkReady -> ({ drawLast(town) })
                    else -> ({ menuOpen = false; gMark("bar"); panel = "map" })
                })
        }

        // ---- Tutorial window (left, never over the control it points to).
        // During the tutorial Study, the explanation sits inside the Study panel (no window on top of it).
        val tutText = if (tut == Tutorial.STUDY && studying) null else Tutorial.text(tut)
        val tutShow = tutText != null && free && !searching && !(tut == Tutorial.STUDY && study.state != Study.State.NONE && !studying) &&
            !(tut == Tutorial.RUNES && !placing) && !puzzleOn && !casting && !(tut == Tutorial.RUNES && (bridgeCard || !gSeen("bridge")))
        if (tutShow && tutText != null) {
            // LAYOUT RULE (Raphael, 2026-12-15: windows must never overlap). Tutorial windows sit in a top corner,
            // sized to their text. The bottom of the screen (Search button, magic circle, Study panel, Ley bar,
            // Study button) and the right-hand menu stay clear. The lantern's spot is on the left: that one goes right.
            // The lesson is a guided spotlight (Guide.kt): Gogo's lines grow one at a time, the last one is the objective.
            val circleHole = if (tut == Tutorial.RUNES) {
                val c = layout.pt(place.circle)
                val rx = place.circleRx * layout.scale * 1.15f; val ry = place.circleRy * layout.scale * 1.6f
                Rect(c.x - rx, c.y - ry, c.x + rx, c.y + ry)
            } else null
            GuideLesson(tutText, circleHole, Alignment.TopStart, closed = guideDone == tut, handsOff = Tutorial.handsOff(tut), autoMs = Tutorial.autoMs(tut), gate = if (tut == Tutorial.STUDY) Tutorial::stillGate else null,
                warning = if (tut == Tutorial.STUDY && moved) Tutorial.MOVED_WARNING else null,
                onLine = { guideShown = it }, onClosed = { guideDone = tut })
        }
        bubble?.let { line ->
            if (free) {
                val a = shown?.first ?: anim
                val gr = gogoLayout.spriteRect(a)
                StudyBubble(line, Offset(gr.center.x, gr.top + gr.height * 0.1f))
            }
        }

        // ---- First-use lessons after the tutorial: one at a time, each with its target lit (Raphael, 2026-12-15).
        // RULE (Raphael, 2026-12-16): the automatic Study never closes or hides a lesson. A lesson already on screen
        // stays while Gogo studies underneath (a phone left on the table keeps earning); no NEW lesson opens during a
        // Study, and the hands-off Scene lesson ends when its Study starts (that was its goal).
        // ARRIVAL RULE (Raphael, 2026-12-16, Lantern Grove: "a total mess"): no new lesson during the quiet beat after a
        // teleport or after a Study, while the dust of a restored place blows away, while a magic circle here is awake
        // (its runes come first: the top chip says so), or while a snack bubble or the note question is open.
        // Nor while the place still has to be cleaned (2026-12-24, transitions review B4): on the first visit to the cave,
        // the To-Go List, menu, Map, Decorate and Pen lessons opened on top of the cleaning card, and Decorate even took
        // Gogo home in the middle of it. They wait until the place is clean.
        // Nor while the town's last constellation waits (emulator, 2026-12-26: the game closed right before it came back with the
        // Study lesson): it opens the next towns, and the goal and the bar already say so.
        val linkWaits = townHere != null && Connection.ready(save, townHere)
        if (guideVer >= 0 && tut >= Tutorial.DONE && free && !cleaning && !linkWaits && !searching && !puzzleOn && !teleporting && !revealing && !casting && !restoring && !placing && !notifyAsk) {
            val waitingWalk = Game.walkWaiting(ctx, save)
            val deskSlot2 = place.slots.firstOrNull { it.id == "desk" && save.placed(it.id) == "study_desk" }
            val deskHole = deskSlot2?.let { s ->
                val c = layout.pt(Pt(s.at.x, s.at.y - s.h / 2)); val r = s.h * layout.scale * 0.55f
                Rect(c.x - r * 1.3f, c.y - r, c.x + r * 1.3f, c.y + r)
            }
            class GL(val id: String, val lines: List<String>, val hole: Rect?, val align: Alignment, val oval: Boolean = false,
                val handsOff: Boolean = false, val width: androidx.compose.ui.unit.Dp? = null,
                val footer: (@Composable (Boolean) -> Unit)? = null)
            fun pad(r: Rect?) = r?.let { Rect(it.left - 8f, it.top - 6f, it.right + 8f, it.bottom + 6f) }
            val deskReady = place.slots.firstOrNull { it.id == "desk" }?.let { Game.slotOpen(save, it) && save.furniture("study_desk") > 0 && save.placed("desk") == null } == true
            /** A recipe she knows can be paid now (the Crafting lesson), and something in the bag has a free spot at home (Decorate). */
            val canCraft = Game.known(save).any { save.canPay(it.cost) }
            val placeHome = Game.placeable(save, Places.ATELIER)
            val deskAny = place.slots.firstOrNull { it.id == "desk" }
            val deskSlotHole = deskAny?.let { s ->
                val c = layout.pt(Pt(s.at.x, s.at.y - s.h / 2)); val r = s.h * layout.scale * 0.5f
                Rect(c.x - r, c.y - r, c.x + r, c.y + r)
            }
            // The Scene lesson (Raphael, 2026-12-15): what a Scene is, its damage, how to restore it, what that opens.
            val circleHole = layout.pt(place.circle).let { c ->
                val rx = place.circleRx * layout.scale * 1.15f; val ry = place.circleRy * layout.scale * 1.6f
                Rect(c.x - rx, c.y - ry, c.x + rx, c.y + ry)
            }
            val mult = if (save.isDayOne()) World.DAY_ONE_MULT else 1L
            val rate = if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN
            val needMin = ((circleNeed + rate * mult - 1) / (rate * mult)).coerceAtLeast(1)
            // A walk under 100 steps does not count yet (it waits for more), so the lesson never asks for less.
            val needSteps = ((circleNeed + mult - 1) / mult).coerceAtLeast(Game.WALK_MIN)
            val showScene = circleWaits && save.charge(place.id) == 0L && !gSeen("scene") && !decorate && !menuOpen
            val stayTo = save.p.getString("stayTo", null)?.let { Places.byId(it) }
            // The big walking lesson: after the first real Study, or as soon as steps wait (Raphael, 2026-12-15).
            // Walk is taught after the first Study (2026-12-22: both are optional bonuses, unlocked once Kamon is restored).
            val walkLesson = save.walkOpen && (save.p.getBoolean("walkReady", false) || waitingWalk) && !gSeen("steps") && !decorate && !menuOpen
            // Where a Study wakes a sleeping circle: here, else the first one in story order; none when all are awake.
            val studyAt = place.takeIf { save.needsCharge(it.id) } ?: World.allScenes.firstOrNull { save.needsCharge(it.place.id) }?.place
            val studyHere = studyAt == null || studyAt.id == place.id
            val inKamon = World.HOME.scenes.any { it.place.id == place.id }
            // I3: the place where the last tour lesson opened. A lesson already on screen stays (it is lessonOn).
            val tourAt = save.p.getString("lessonAt", null)
            val tourOk = { id: String -> tourAt != place.id || lessonOn == id }
            val lessons = listOf(
                GL("scene", Tutorial.sceneLines(place, needMin, needSteps), if (showScene) circleHole else null, Alignment.TopStart, oval = true, handsOff = true),
                // Three lines (review 2026-12-16). The objective names the lit sign; the Map then opens on that town's
                // card with the place's Teleport button glowing (PR 72).
                GL("stay", listOf("The **${stayTo?.name?.removePrefix("The ")}** is waiting for us!", "Open the **Map**, tap its glowing **Teleport** button, and I'll go there.",
                    "→ Tap the **${place.name.removePrefix("The ")}** sign to open the Map."),
                    if (stayTo != null && stayTo.id != place.id && !gSeen("stay") && !decorate && !menuOpen) pad(guideSpots["plaque"]) else null, Alignment.TopStart),
                // The bar to the next towns (Connection.kt), once the first free moment comes after the tutorial.
                GL("bar", listOf("This **bar** shows how close we are to the next towns!",
                    "It fills when we **clean** a place, take out its **red crystal** and fix its **magic circle**.",
                    "Once it's full, I can follow the **Ley Line** out of town!"),
                    if (!gSeen("bar") && !decorate && !menuOpen && townHere != null && !Connection.linked(save, townHere) && !Connection.ready(save, townHere)) pad(guideSpots["bar"]) else null, Alignment.CenterStart),
                // A small town's small circles, once its big one works (SmallCircle.kt).
                GL("small", smalls.count { it.step != SmallWork.Step.DONE }.let { n -> listOf(
                    if (n == 1) "There's **another magic circle** here! It's a small one." else "There are **two more magic circles** here! Small ones.",
                    "To reach the next towns, we have to fix **every circle** in this one.",
                    if (n == 1) "→ Tap it." else "→ Tap this one.") },
                    if (!gSeen("small") && !decorate && !menuOpen && save.circleDone(place.id)) smalls.firstOrNull { it.step != SmallWork.Step.DONE }?.let { w ->
                        val c = layout.pt(w.c.at); val rx = w.c.rx * layout.scale * 1.45f
                        Rect(c.x - rx, c.y - 105f * layout.scale, c.x + rx, c.y + w.c.ry * layout.scale * 2.2f)
                    } else null, if (smalls.firstOrNull { it.step != SmallWork.Step.DONE }?.let { it.c.at.x < place.circle.x } == true) Alignment.TopEnd else Alignment.TopStart, oval = true),
                // The Study lesson: the tea break once Kamon is restored. The Study button is lit; tapping it opens the picker.
                // I4: not in Kamon the moment it is restored (the player picks a town first); in the first new town, or anywhere
                // once the game has been reopened.
                GL("study", Tutorial.STUDY_LINES, if (save.studyOpen && !gSeen("study") && !decorate && !menuOpen && (studyOpenAtLaunch || !inKamon)) pad(guideSpots["studybtn"]) else null,
                    Alignment.CenterStart),
                GL("walk", Tutorial.walkLines(save.pouic, Steps.hourText(save)), if (walkLesson) pad(guideSpots["steps"]) else null, Alignment.TopCenter,
                    width = (LocalConfiguration.current.screenWidthDp * 0.6f).dp.coerceAtMost(560.dp),
                    footer = { all ->
                        TrailStrip(Modifier.fillMaxWidth().height(96.dp), pouic = true)
                        if (all) {
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                // The way out for players who cannot walk now; it says only what is true here.
                                Text(rich(when {
                                    studyAt == null -> "Can't go for a walk now? You can **Study** with me instead!"
                                    studyHere -> "Can't go for a walk now? **Study** here with me to fix the **magic circle**."
                                    else -> "Can't go for a walk now? **Study** with me in the **${studyAt.name.removePrefix("The ")}** to fix its **magic circle**."
                                }, Kit.Cream), fontSize = tsp(15), lineHeight = tsp(19), modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                ScrollButton(if (studyHere) "Study here" else "Go there", main = false) {
                                    gMark("steps")
                                    when {
                                        !studyHere && studyAt != null -> teleport(studyAt)
                                        else -> panel = "study"
                                    }
                                }
                            }
                        }
                    }),
                // First time something is queued: spotlight on the Building chip (Raphael, 2026-12-18).
                GL("craftwhen", listOf("Your **walks** and my **Study** build furniture!", "→ Tap **Study**, or go for a walk."),
                    if (save.crafting != null && Game.buildsLater(save) && tut >= Tutorial.DONE && !gSeen("craftwhen") && !decorate && !menuOpen && panel == "") pad(guideSpots["building"]) else null,
                    Alignment.CenterStart),
                GL("deskgo", listOf("I made my **study desk**! It only took three tries.", "→ Open the menu to place it."),
                    if (deskReady && !gSeen("deskplace") && !menuOpen && !decorate) pad(guideSpots["menutab"]) else null, Alignment.CenterStart),
                GL("deskgo2", listOf("→ Tap Decorate."),
                    if (deskReady && !gSeen("deskplace") && menuOpen && !decorate) pad(guideSpots["decorate"]) else null, Alignment.CenterStart),
                GL("deskplace", listOf("Let's put my **study desk** on its spot.", "→ Tap the glowing spot."),
                    if (deskReady && !gSeen("deskplace") && decorate) deskSlotHole else null, Alignment.TopStart, oval = true),
                // The list holds up to three goals, never the same kind twice (a new one replaces each one collected); the 3rd collected in a day
                // gives the gift box (Goals.collect).
                // I3 (2026-12-24, transitions review): the tour lessons (quest light, To-Go List, menu and Map, Decorate, Pen) come
                // one group per place, so Kamon's four places share them instead of the cave getting them all at once. The
                // quest light goes first where there is one. Map follows the menu at the same place; Decorate only at the
                // Atelier (it used to teleport Gogo home from wherever she was).
                // The first quest light (2026-12-24): what it is, then the tap.
                GL("quest", listOf("A **quest light**! Something here needs our help.", "Quests tell the **stories** of each town, with their own **constellations**.",
                    "→ Tap the light."), if (questLights && !gSeen("quest") && !decorate && !menuOpen && tourOk("quest")) Quests.lightRect(layout, 0) else null, Alignment.TopStart, oval = true),
                GL("list", listOf("There are always three goals on my **To-Go List**.", "Finish all three in one day, and I'll give you a **gift box**!", "→ Open my list."),
                    if (!decorate && !gSeen("list") && tourOk("list")) pad(guideSpots["list"]) else null, Alignment.CenterStart),
                GL("menu", listOf("I've rolled up my **menu** in here.", "→ Tap the roll to open it."),
                    if (!decorate && gSeen("list") && !gSeen("menu") && !menuOpen && tourOk("menu")) pad(guideSpots["menutab"]) else null, Alignment.CenterStart),
                GL("map", listOf("The **Map** shows our **Ley Lines**, and I can **teleport** from there!", "→ Tap the Map."),
                    if (!decorate && menuOpen && gSeen("menu") && !gSeen("map")) pad(guideSpots["map"]) else null, Alignment.CenterStart),
                // Crafting (review 2026-12-25): it was never taught. It comes once there is enough in the bag for a recipe, in two
                // steps like the desk's (the menu roll, then its medallion).
                GL("craft", listOf("I have enough to **craft** something!", "**Crafting** turns what we find into **furniture** for my **Atelier**.", "→ Open the menu."),
                    if (!decorate && !menuOpen && gSeen("map") && !gSeen("craft") && canCraft && tourOk("craft")) pad(guideSpots["menutab"]) else null, Alignment.CenterStart),
                GL("craft2", listOf("→ Tap **Crafting**."),
                    if (!decorate && menuOpen && gSeen("map") && !gSeen("craft") && canCraft) pad(guideSpots["craftbtn"]) else null, Alignment.CenterStart),
                // Decorate (review 2026-12-25): only once a piece in the bag has a free spot in the Atelier (before, it opened an
                // empty mode with no + to tap). From anywhere: Decorate takes Gogo home first, so the lesson says so.
                GL("decorate", listOf("Let's put our new furniture in my **Atelier**!", "**Decorate** takes me home and shows where it fits.", "→ Open the menu."),
                    if (!decorate && !menuOpen && !gSeen("decorate") && placeHome && tourOk("decorate")) pad(guideSpots["menutab"]) else null, Alignment.CenterStart),
                GL("decorate2", listOf("→ Tap **Decorate**."),
                    if (!decorate && menuOpen && !gSeen("decorate") && placeHome) pad(guideSpots["decorate"]) else null, Alignment.CenterStart),
                GL("desk", listOf("My **study desk** lets me start a **Study** for 5 to 60 minutes.", "→ Tap the desk."),
                    if (!decorate && !gSeen("desk") && !menuOpen && save.studyOpen) deskHole else null, Alignment.TopStart, oval = true),
                // The Critter Pen (starter rush, 2026-12-18): taught once the tour is done, or as soon as a critter waits there.
                // Its words follow the chest's (review 2026-12-25): the critters live inside the magic chest, not near the Atelier.
                GL("pen0", listOf("I have a surprise for you!", "I keep little creatures called **critters** safe inside my **magic chest**.",
                    "This button opens it, any time.", "→ Tap the chest."),
                    if (!decorate && !menuOpen && !gSeen("pen") && (gSeen("map") || save.critterCount() > 0) && tourOk("pen0")) pad(guideSpots["penbtn"]) else null, Alignment.TopStart),
            )
            // A NEW lesson waits for: no Study, the end of the quiet beat, no snack bubble. The one already on screen stays.
            lessons.firstOrNull { it.hole != null && ((study.state == Study.State.NONE && !quiet && gift == null) || (it.id == lessonOn && !it.handsOff)) }?.let { l ->
                androidx.compose.runtime.key(l.id + place.id) {
                    // While its lines are being read, Gogo does not start studying (Raphael, 2026-12-16: the Stay-here lesson
                    // vanished when the phone lay still). Once the objective shows, she may study underneath and the
                    // lesson stays. A hands-off lesson ("put your phone down") lets her start once its last line is read.
                    DisposableEffect(Unit) {
                        lessonOn = l.id; lessonReading = true
                        if (l.id in TOUR) save.p.edit().putString("lessonAt", place.id).apply()
                        onDispose { lessonOn = null; lessonReading = false }
                    }
                    GuideLesson(l.lines, l.hole, l.align, oval = l.oval, handsOff = l.handsOff, width = l.width, footer = l.footer,
                        // The Scene lesson's lit circle is something to look at, not to press: taps there are "next line".
                        holeTaps = !l.handsOff,
                        onLine = { n -> if (n >= l.lines.size && !l.handsOff) lessonReading = false }) {
                        if (l.handsOff) lessonReading = false
                        if (l.id == "craftwhen" || l.id == "bar") gMark(l.id)
                    }
                }
            }
        }

        // ---- Study: sparks keep flowing from Gogo into the Building chip while the clock runs.
        val dens = LocalDensity.current
        val studying = study.state == Study.State.RUNNING && save.crafting != null && tut >= Tutorial.DONE
        LaunchedEffect(studying) {
            while (studying) { // From her desk when it stands here (she studies at it), else from where she stands.
                val desk = place.slots.firstOrNull { it.id == "desk" && save.placed(it.id) == "study_desk" }
                sparkFrom = desk?.let { layout.pt(Pt(it.at.x, it.at.y - it.h / 2)) }
                    ?: layout.pt(place.gogoFeet).let { androidx.compose.ui.geometry.Offset(it.x, it.y - with(dens) { maxHeight.toPx() } * 0.14f) }; sparkTick++; delay(2600) }
        }
        guideSpots["building"]?.takeIf { save.crafting != null }?.let { chip ->
            FlyingSparks(sparkTick, sparkFrom, chip.center) { chipPop.snapTo(1.18f); chipPop.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.4f, stiffness = 600f)) }
        }

        // ---- Panels.
        when {
            panel == "menu" -> MenuPanel({ id -> panel = ""; if (id == "decorate") startDecorate() else panel = id }) { panel = "" }
            panel == "map" -> {
                // Roads lit since the last visit play first; the lessons wait until it ends.
                val cine = remember { if (save.tutorial >= Tutorial.DONE) Connection.unseen(save) else emptyList() }
                var cineDone by remember { mutableStateOf(cine.isEmpty()) }
                // Stay-here path: the Map opens on that Scene's Location, its Teleport button glowing.
                val stayId = save.p.getString("stayTo", null)?.takeIf { !gSeen("stay") && it != place.id }
                LaunchedEffect(Unit) { Connection.markSeen(save) }
                LaunchedEffect(cineDone) {
                    if (!cineDone) return@LaunchedEffect
                    val fresh = save.p.getString("pickNew", null)?.split(',')?.mapNotNull { id -> id.toIntOrNull()?.let { World.loc(it) } } ?: emptyList()
                    if (save.p.contains("pickNew")) save.p.edit().remove("pickNew").apply()
                    if (fresh.isNotEmpty()) {
                        // The roads just lit up. One window: what opened, once how towns work, then the choice.
                        val first = !save.p.getBoolean("townHelp", false)
                        save.p.edit().putBoolean("townHelp", true).putBoolean("mapHelp", true).apply()
                        val names = fresh.map { "**${it.name}**" }.let { n -> if (n.size == 1) n[0] else n.dropLast(1).joinToString(", ") + " and " + n.last() }
                        notice = listOfNotNull(
                            if (fresh.size == 1) "$names is open!" else "$names are open!",
                            if (first) "Every town has its own **bar**. Fill it, and we can go even further." else null,
                            if (fresh.size == 1) "Tap it on the map to go there." else "Which town first? Tap one on the map.",
                        ); noticeOnMap = true
                    } else if (!save.p.getBoolean("mapHelp", false)) {
                        save.p.edit().putBoolean("mapHelp", true).apply()
                        notice = listOf(
                            "Every town has **magic circles** to fix with **constellations**.",
                            "Fill a town's **bar**, and I can follow the **Ley Line** to the towns around it!",
                        ); noticeOnMap = true
                    } else if (save.tutorial >= Tutorial.DONE && stayId == null && !save.p.getBoolean("locHelp", false)) {
                        // Taught the first time the map opens after the tutorial: one window. Not on the Stay-here path:
                        // there the card is already open with the Cave's Teleport glowing, and this window sent players
                        // to Mouhtsue instead (Raphael ended up in the Lantern Grove, 2026-12-16). It comes the next time.
                        save.p.edit().putBoolean("locHelp", true).apply()
                        notice = listOf(
                            "Every **town** has several **places** for us to restore.",
                            "I can **teleport** to any open place for free!",
                            "Tap a town to see its places.",
                        ); noticeOnMap = true
                    }
                }
                MapScreen(save, place, onTeleport = { teleport(it) }, focus = stayId?.let { Places.byId(it) }?.let { World.locOf(it) }, glowScene = stayId,
                cinematic = cine, onCinematicDone = { cineDone = true }, onLast = { l -> panel = ""; drawLast(l) }, lesson = notice != null,
                // Tapping a town closes the window that asks to tap one.
                onPick = { if (noticeOnMap) { notice = null; noticeOnMap = false } },
                onDestination = { id -> save.destination = id; changed(); toast = "Our walks now head to ${World.loc(id)?.name}." }) { panel = "" }
            }
            panel == "craft" -> CraftPanel(save, ver, spot = { id -> if (id == "study_desk") Modifier.spot("deskMake") else Modifier }, onCraft = { r ->
                Game.craft(save, r).also { ok ->
                    if (ok) {
                        if (r.id == "study_desk") gMark("deskmake")
                        save.xp = save.xp + if (r.kind == RecipeKind.SNACK) Xp.CRAFT_SNACK else Xp.CRAFT_FURNITURE
                        changed()
                    }
                }
            }, onMade = { r ->
                // After the reveal: a snack closes the window so the player sees Gogo make it at her table.
                // Furniture keeps the window open, so more can be made; once it closes, the Decorate lesson can show (first time).
                if (r.kind == RecipeKind.SNACK) { panel = ""; play(Anim.CRAFT) { play(Anim.CRAFT_OK) } }
            }) { panel = "" }
            panel == "album" -> AlbumPanel(save) { panel = "" }
            panel == "atlas" -> AtlasPanel(save, onDraw = { sky -> panel = ""; bonusSky = sky; bonusKind = "again" }) { panel = "" }
            panel == "pen" -> PenThroughChest(save, ver, onChanged = { changed() }) { panel = "" }
            panel == "journal" -> JournalPanel(save) { panel = "" }
            panel == "quests" -> QuestPanel(save, place, ver, onGo = { q -> panel = ""; Places.byId(q.place)?.let { teleport(it) } }) { panel = ""; changed() }
            panel == "settings" -> SettingsPanel(save, onChanged = { changed() },
                onNotify = {
                    if (save.notify == 1) { save.notify = 2; Notify.cancel(ctx) }
                    else if (Build.VERSION.SDK_INT >= 33 && !Notify.allowed(ctx)) notifyLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else { save.notify = 1; Notify.schedule(ctx) }
                    changed()
                },
                // Like coming back from a real walk: close Settings and check in now (it only added pending steps, so nothing
                // seemed to happen; Raphael, build 387).
                // The test steps count at once, whatever the daily hour (it also unlocks Walk for testing).
                onTestSteps = { save.walkOpen = true; Steps.addTest(ctx, save, 1_000); Steps.forceDue(ctx); changed(); toast = "+1,000 test steps"; panel = ""; tryCheckIn() },
                onFinishStudy = { Study.finishNow(ctx); study = Study.get(ctx); panel = ""; tryCheckIn() },
                onNewGame = { save.wipe(); Steps.reset(ctx); Study.clear(ctx); study = Study.get(ctx); panel = ""; decorate = false; searching = false
                    // Start over plays the prologue again; the tutorial picks up after it (its first Study).
                    changed(); Prologue.reset(ctx); Prologue.up.value = true }) { panel = "" }
            panel == "list" -> {
                val goals = Goals.list(ctx, save)
                val sig = save.listSig(goals)
                LaunchedEffect(sig) { save.listSeen = sig }
                ListPanel(goals, goals.map { it.done(ctx, save) }, goals.map { it.progress(ctx, save) }, Goals.doneToday(save),
                    onCollect = { i ->
                        Goals.collect(ctx, save, i)?.let { r ->
                            changed()
                            toast = "✓ **+${Goals.XP} XP** · ${Game.findsText(r.finds)}"
                            play(Anim.CHEER); Sfx.play(R.raw.sfx_found, 0.6f); Haptic.success(hv)
                            // The third goal of the day is the daily gift box: a rare payoff, so the big moment.
                            r.gift?.let { (st, f) ->
                                celebrate = Triple("**Gift box!**", listOf("Three goals done today!") + listOfNotNull(st?.let { "New sticker: **${it.name}**" }, f?.let { "Furniture: **${it.name}**" }),
                                    st?.icon ?: f?.icon)
                            }
                        }
                    },
                    onGo = { go -> panel = when (go) {
                        Goals.Go.WALK -> "walk"; Goals.Go.STUDY -> "study"; Goals.Go.CRAFT -> "craft"; Goals.Go.MAP -> "map"
                        Goals.Go.DECORATE -> { startDecorate(); "" }
                        Goals.Go.SEARCH -> { Game.sensable(save).firstOrNull()?.let { if (it.place.id != place.id) teleport(it.place) }; "" }
                        Goals.Go.QUESTS -> "quests"
                    } }, deskPlaced = Places.ATELIER.slots.any { save.placed(it.id) == "study_desk" }, deskBuilding = save.crafting == "study_desk") { panel = "" }
            }
            panel == "study" -> StudyPick(null, onPick = { m ->
                Study.start(ctx, m); study = Study.get(ctx); panel = ""; Touch.last = SystemClock.uptimeMillis(); play(Anim.READING)
            }) { panel = "" }
            panel == "walk" -> WalkPanel(save, Steps.today(ctx), Steps.pending(ctx), stepSource,
                onSeeWalk = if (Game.walkWaiting(ctx, save)) ({ panel = ""; tryCheckIn() }) else null,
                onConnectHealth = if (hcAsk) ({ hcLauncher.launch(Health.permissions) }) else null,
                onAllowSensor = if (sensorAsk) ({ sensorLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }) else null,
                onMap = { panel = "map" }) { panel = "" }
            panel.startsWith("slot:") -> place.slots.firstOrNull { it.id == panel.removePrefix("slot:") }?.let { s ->
                FurniturePick(save, s, onPick = { r ->
                    save.place(s.id, r.id); save.bump("placed")
                    if (!save.placedOnce(r.id)) { save.markPlacedOnce(r.id); save.xp = save.xp + Xp.PLACE_NEW }
                    panel = ""; changed(); play(Anim.CHEER); Sfx.play(R.raw.sfx_found); Haptic.success(hv)
                    // Sparkles where it lands: the eye goes to the new piece, not to Gogo.
                    fx = Triple(layout.pt(Pt(s.at.x, s.at.y - s.h / 2)), 14, System.nanoTime())
                }) { panel = "" }
            }
        }

        // ---- Desk lesson in the craft panel: the desk's Craft button lit (first time, desk not built yet).
        if (panel == "craft" && save.studyOpen && !gSeen("deskmake") && !save.made("study_desk") && save.crafting != "study_desk" && guideSpots["deskMake"] != null) {
            androidx.compose.runtime.key("deskmake") {
                GuideLesson(listOf("I need a **study desk**. Writing on my knees hurts!", "→ Tap Craft."), pad2(guideSpots["deskMake"]), Alignment.TopStart, oval = false) {}
            }
        }

        // ---- Notice window.
        LaunchedEffect(panel) { if (panel != "map" && noticeOnMap) { notice = null; noticeOnMap = false } }
        BackHandler(enabled = notice != null) { notice = null; noticeOnMap = false }
        notice?.let { lines ->
            // Its last line is plain text: the window adds a "Got it!" button (a turquoise line read as an order, B5).
            GuideLesson(lines, null, Alignment.TopStart, through = noticeOnMap) { notice = null; noticeOnMap = false }
        }

        // ---- A place just opened: tap to go there.
        goTo?.let { p ->
            // Sized to its text, at the top so Gogo stays in view; the buttons are the only call to action.
            fun stay() { goTo = null; goToAgain = false; endRestore(); if (!gSeen("stay")) save.p.edit().putString("stayTo", p.id).apply(); changed() }
            Modal({ stay() }, width = 420.dp, height = null, align = Alignment.TopCenter, buttons = {
                ScrollButton("Stay here", main = false) { stay() }
                ScrollButton("Go there", main = true, glow = true) { goTo = null; goToAgain = false; restoring = false; teleport(p) }
            }) {
                // At the end of the tutorial the Cave's opening was announced a minute earlier: ask, don't announce again.
                Body(if (goToAgain) "Go to the **${p.name.removePrefix("The ")}** now?" else "The **${p.name.removePrefix("The ")}** is open!",
                    center = true, size = 18, modifier = Modifier.fillMaxWidth())
                if (questsHere.isNotEmpty()) Body("And a **quest** just appeared here!", center = true, size = 16, modifier = Modifier.fillMaxWidth())
            }
        }

        // ---- Check-in, then dialogue.
        recap?.let { r ->
            CheckInScreen(r, bg, save, onSky = { sky -> bonusSky = sky; bonusKind = "road" }) {
                recap = null
                changed()
                // The furniture she built: its own big moment once the recap closes (a craft started earlier pays off now).
                r.made?.let { m ->
                    celebrateSfx = R.raw.sfx_make
                    celebrate = Triple("**${m.name}** is ready!", listOf(if (r.isWalk) "I built it during your Walk!" else "I built it while you studied!", "→ Place it: **Menu → Decorate**."), m.icon)
                }
                if (save.tutorial == Tutorial.STUDY) {
                    // The first Study woke the Atelier's circle.
                    save.tutorial = Tutorial.RUNES; changed()
                    say("tutorial_sense")
                } else {
                    shownLevel = save.level
                    hush(800L)  // a breath before the next thing (a lesson, the awake circle's chip)
                    // After the first Walk: may Gogo send one note a day? (Asked once.)
                    if (r.isWalk && save.notify == 0) notifyAsk = true
                    // Study comes first; once one real Study is done, walking gets its own big lesson.
                    if (!r.isWalk) save.p.edit().putBoolean("walkReady", true).apply()
                    if (r.levelAfter > r.levelBefore) levelHelp(r.levelAfter)
                }
            }
        }
        chapterCard?.let { c -> ChapterCard(c) { chapterCard = null } }
        // I1: the evening card; then Gogo's lines (tutorial_bridge), then the circle lesson.
        if (bridgeCard) TimeCard("That evening, at the Atelier") {
            bridgeCard = false
            play(Anim.WAVE)
            say("tutorial_bridge") { gMark("bridge"); changed() }
        }
        vn?.let { beats ->
            // A place still to clean stays covered behind her lines, so they never show it clean before the player has cleaned it.
            DialogueScreen(beats, if (cleaning) bgDusty ?: bg else bg) {
                vn = null
                if (save.tutorial >= Tutorial.DONE) hush(800L)
                val then = vnThen
                vnThen = null
                then?.invoke()
                scope.launch { tryCheckIn() }
            }
        }

        // ---- A Witchcraft level reached outside a check-in (a goal, a craft, a circle, a gift): its gifts, a cheer, a toast.
        // It waits while a lesson, the arrival beat, a Study, the dust reveal or the "is open!" window is on: one thing
        // at a time (2026-12-16).
        LaunchedEffect(ver, recap, vn, lessonOn, quiet, studying, revealing, restoring, teleporting, goTo, foundQ, foundGone) {
            if (recap != null || vn != null || lessonOn != null || quiet || studying || revealing || restoring || teleporting || goTo != null) return@LaunchedEffect
            // A find has its own moment first: the thing, its lines, its reward; the level it brought comes 2.6 s after them.
            if (foundQ != null) {
                if (foundGone < 0f) return@LaunchedEffect
                val rest = foundAt + foundGone + 2.6f - t
                if (rest > 0f) delay((rest * 1000f).toLong())
            }
            val lv = save.level
            if (lv > shownLevel && save.tutorial >= Tutorial.DONE) {
                val gifts = Game.payLevels(save)
                shownLevel = lv
                play(Anim.CELEBRATE)
                // A level is rare and earned: the big moment (sound and buzz are in the overlay). The "what is a level"
                // window waits until it closes, so the two never stack.
                celebrate = Triple("**Witchcraft level $lv!**", (listOf(Levels.text(lv)).filter { it.isNotEmpty() } + gifts), null)
                celebrateThen = { levelHelp(lv) }
            }
        }

        // ---- Gogo's or Pouic's bubble: her line, and the snacks to give.
        gift?.let { (who, at) ->
            val snacks = Recipes.all.filter { it.kind == RecipeKind.SNACK && save.snacks(it.id) > 0 }
            val line = if (who == "gogo") giftLine else null
            if (line != null || snacks.isNotEmpty()) {
                val d = LocalDensity.current
                Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { gift = null })
                // Kept on screen and left of the menu column (it ran off the right edge when Gogo stood there).
                val maxX = with(d) { (maxWidth - 260.dp - 84.dp).toPx() }.toInt().coerceAtLeast(8)
                Column(Modifier.offset { IntOffset((at.x - with(d) { 130.dp.toPx() }).toInt().coerceIn(8, maxX), (at.y - with(d) { (if (snacks.isEmpty()) 64.dp else 110.dp).toPx() }).toInt().coerceAtLeast(8)) }
                    .widthIn(max = 260.dp).clip(RoundedCornerShape(16.dp)).background(KitInk)
                    .border(2.dp, HudGoldLine, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    line?.let { Text(rich(it, Kit.Cream), fontSize = tsp(15), lineHeight = tsp(19), textAlign = TextAlign.Center) }
                    if (snacks.isNotEmpty()) {
                        Text(if (who == "gogo") "Give me a snack:" else "Give Pouic a snack:", color = Kit.Cream.copy(alpha = 0.85f), fontSize = 15.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            snacks.forEach { r ->
                                HudButton("×${save.snacks(r.id)}", icon = { Image(painterResource(r.icon), r.name, it) }) {
                                    Game.give(save, r.id, who)?.let { msg ->
                                        // Pouic's 5th heart is a small milestone: it gets the big moment, not a toast.
                                        if (msg.startsWith("Pouic loves you!")) celebrate = Triple("**Pouic loves you!**", listOf(msg.removePrefix("Pouic loves you! ")), null)
                                        else toast = msg
                                    }
                                    if (who == "pouic") { otterAnim = Anim.POUIC_EAT; otterT0 = t } else play(Anim.CHEER)
                                    Sfx.play(R.raw.sfx_found, 0.6f); Haptic.tick(hv); gift = null; changed()
                                    fx = Triple(at, 10, System.nanoTime())
                                }
                            }
                        }
                    }
                }
            } else gift = null
        }

        // ---- After the first Walk, once: Gogo's daily note.
        if (notifyAsk && recap == null && vn == null) ConfirmScroll("Can I send you a note when I'm back from a walk?",
            "One short note a day at most. You can turn it off in Settings.", yes = "Yes please", no = "No thanks",
            onYes = {
                notifyAsk = false
                if (Build.VERSION.SDK_INT >= 33 && !Notify.allowed(ctx)) notifyLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else { save.notify = 1; Notify.schedule(ctx) }
            }, onNo = { notifyAsk = false; save.notify = 2 })

        // ---- Toasts, top right beside the menu roll. One column, so the walk card and a toast stack instead of drawing over
        // each other (they shared one spot), and it starts below the plaque and the magic circle chip, and below the open
        // menu sheet (UX rule: a notification never covers a control or another message).
        if (toast != null || quickRecap != null || foundCard != null) {
            val dd = LocalDensity.current
            fun bottomOf(k: String) = guideSpots[k]?.let { with(dd) { it.bottom.toDp() } } ?: 0.dp
            val top = maxOf(if (smallOn != null) 78.dp else 64.dp, if (tut > Tutorial.STUDY && free) bottomOf("plaque") + 8.dp else 0.dp, if (chipOn) bottomOf("chip") + 8.dp else 0.dp,
                if (menuOpen) bottomOf("menusheet") + 8.dp else 0.dp)
            Column(Modifier.align(Alignment.TopEnd).safe().padding(top = top, end = 72.dp).widthIn(max = 340.dp),
                horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // ---- A small walk: a short card, the finds pop in, no full check-in (loop fix 3).
            quickRecap?.let { q ->
                LaunchedEffect(q) { Haptic.tick(hv) }
                Row(Modifier.slideIn(q).clip(RoundedCornerShape(14.dp))
                    .background(KitInk).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("A little walk: ${"%,d".format(q.walkSteps)} steps", color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(rich("**+${q.xp} XP**", Kit.Cream), fontSize = 15.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    q.finds.entries.take(5).forEachIndexed { i, (id, n) ->
                        Materials.byId(id)?.let { m ->
                            PopIn(i) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Image(painterResource(m.icon), m.name, Modifier.size(36.dp))
                                    if (n > 1) Text("×$n", color = Kit.Cream, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

                // ---- Finds under a cleaned place's cover (review 2026-12-25): the items pop in one by one, a tick for each.
                foundCard?.let { (title, finds) ->
                    Row(Modifier.slideIn(title to finds).clip(RoundedCornerShape(14.dp)).clickable { foundCard = null }
                        .background(KitInk).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(title, color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(rich(Game.findsText(finds).replaceFirstChar { it.uppercase() }, Kit.Cream), fontSize = 15.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        val items = finds.entries.take(5).mapNotNull { (id, n) -> Materials.byId(id)?.let { it to n } }
                        var popped by remember(foundCard) { mutableIntStateOf(0) }
                        LaunchedEffect(foundCard) {
                            items.indices.forEach { i -> delay(if (i == 0) 260L else 170L); popped = i + 1; Sfx.play(R.raw.sfx_tap, 0.4f, 1f + 0.1f * i); Haptic.tick(hv) }
                        }
                        items.forEachIndexed { i, (m, n) ->
                            if (i < popped) PopIn(0) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Image(painterResource(m.icon), m.name, Modifier.size(36.dp))
                                    if (n > 1) Text("×$n", color = Kit.Cream, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            } else Spacer(Modifier.size(36.dp))
                        }
                    }
                }
                toast?.let {
                    Text(rich(it, Kit.Cream), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18), lineHeight = tsp(22),
                        modifier = Modifier.slideIn(it).clip(RoundedCornerShape(14.dp))
                            .clickable { toast = null }
                            .background(KitInk).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 6.dp))
                }
            }
        }

        // ---- The Away pot: after the check-in and anything else on screen, one card to open it.
        if (!potOpen && resumed && save.tutorial >= Tutorial.DONE && Away.pot(save) >= Away.MIN && recap == null && quickRecap == null &&
            vn == null && panel.isEmpty() && !restoring && !decorate && lessonOn == null) potOpen = true
        if (potOpen) AwayPotCard(save) { potOpen = false; changed() }

        // ---- Sparkles (furniture placed, a snack given), then the big moment of a rare reward, over everything but the runes.
        fx?.let { (at, n, k) ->
            val d = LocalDensity.current
            androidx.compose.runtime.key(k) {
                SparkBurst(Modifier.offset { IntOffset((at.x - with(d) { 90.dp.toPx() }).toInt(), (at.y - with(d) { 90.dp.toPx() }).toInt()) }.size(180.dp),
                    count = n) { if (fx?.third == k) fx = null }
            }
        }
        if (recap == null && vn == null) celebrate?.let { (title, lines, icon) ->
            androidx.compose.runtime.key(title, lines) {
                CelebrateOverlay(title, lines, icon, sound = celebrateSfx ?: R.raw.sfx_spell) { celebrate = null; celebrateSfx = null; val then = celebrateThen; celebrateThen = null; then?.invoke() }
            }
        }

        // ---- The rune mini-game covers everything (HUD included) while it is open; when the line closes, the circle wakes.
        // The place's own constellation, at the player's stage (Skies); the old shared puzzle only if it has none.
        if (runeGame) {
            val sky = remember(place.id) { Skies.forPlace(ctx, place.id, save) }
            // The Observatory, once: the player finds Orion before Gogo does (FindOrion.kt), then draws him.
            var finding by remember(place.id) { mutableStateOf(FindOrion.due(save, place)) }
            if (finding) FindOrionScene { FindOrion.done(save); finding = false }
            else if (sky != null) StarCircle(sky, onClose = { runeGame = false }, onSolved = { runeGame = false; placeCrystals() })
            else CirclePuzzle(place.id, onClose = { runeGame = false }, onSolved = { runeGame = false; placeCrystals() })
        }
        // A quest's constellation (Quests.kt): closing it keeps the quest open for later.
        questOn?.let { q ->
            val sky = remember(q.id) { Quests.sky(ctx, save, q) }
            if (sky != null) StarCircle(sky, onClose = { questOn = null }, onSolved = { questOn = null; finishQuest(q) })
            else LaunchedEffect(q.id) { questOn = null; finishQuest(q) }
        }
        // The town's last constellation (Connection.kt): closing it keeps the bar full, and the chip opens it again.
        linkOn?.let { town ->
            val sky = remember(town.id) { Connection.sky(ctx, save, town) }
            if (sky != null) StarCircle(sky, onClose = { linkOn = null }, onSolved = { linkDone(town) })
            else LaunchedEffect(town.id) { linkDone(town) }
        }
        // A small circle's constellation: closing it keeps the circle clean, a tap on it opens it again.
        smallSky?.let { w ->
            val sky = remember(w.c.id) { World.locOf(place)?.let { SmallCircles.sky(ctx, save, w.c, it) } }
            if (sky != null) StarCircle(sky, onClose = { smallSky = null }, onSolved = { smallDone(w) })
            else LaunchedEffect(w.c.id) { smallDone(w) }
        }
        // A bonus sky: never required, closing it costs nothing. Tonight's sky can be tried again until it is drawn.
        bonusSky?.let { sky ->
            androidx.compose.runtime.key(sky.id, bonusKind) {
                StarCircle(sky, onClose = { bonusSky = null }, onSolved = {
                    bonusSky = null
                    Sfx.play(R.raw.sfx_make, 0.6f); Haptic.success(hv)
                    when (bonusKind) {
                        "tonight" -> { toast = StarBonus.tonightDone(ctx, save); say("tonight_done") { play(Anim.CHEER) } }
                        "road" -> { toast = StarBonus.roadDone(save); play(Anim.CHEER) }
                        else -> play(Anim.CHEER)
                    }
                    changed()
                })
            }
        }
    }
    }
}

/** How long a short hint stays: 1 s per 15 characters of text (bold marks not counted), 4 s at least. */
fun readMs(text: String): Long = maxOf(4_000L, text.replace("**", "").length * 1_000L / 15)

/** Small news slides down into place and fades in (a calm entrance for things seen many times a day). */
@Composable
fun Modifier.slideIn(key: Any): Modifier {
    val a = remember(key) { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(key) { a.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.75f, stiffness = 500f)) }
    val dy = with(LocalDensity.current) { 14.dp.toPx() }
    return this.graphicsLayer { translationY = -dy * (1f - a.value); alpha = a.value.coerceIn(0f, 1f) }
}

/**
 * A time card over black (2026-12-24, transitions review I1): the words fade in, stay, fade out, then the black lifts on
 * the scene. It follows the black screen after the ash scene, so it starts black. Taps do nothing while it is up.
 */
@Composable
private fun TimeCard(text: String, onDone: () -> Unit) {
    val black = remember { Animatable(1f) }
    val words = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(300)
        Bowls(0.4f, -1).play()
        words.animateTo(1f, tween(700))
        delay(1700)
        words.animateTo(0f, tween(500))
        black.animateTo(0f, tween(800))
        onDone()
    }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = black.value))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, contentAlignment = Alignment.Center) {
        Text(text, color = Kit.Cream.copy(alpha = words.value), fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 30.sp)
    }
}

/** I14: the chapter names, Raphael's to change. Chapter 1 is in KamonScript. */
internal const val CHAPTER_2 = "Chapter 2: Beyond Kamon"

/** A chapter's name on a gold band over the scene, like the story's cards: in, held, out. Taps go through. */
@Composable
private fun ChapterCard(text: String, onDone: () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(900)
        Bowls(0.4f, -1).play()
        a.animateTo(1f, tween(700)); delay(2200); a.animateTo(0f, tween(700))
        onDone()
    }
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = a.value }, contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(110.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f), Color.Black.copy(alpha = 0.62f), Color.Transparent))))
        Text(text, style = androidx.compose.ui.text.TextStyle(color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 40.sp, shadow = Kit.Shade),
            modifier = Modifier.graphicsLayer { translationY = (1f - a.value) * 10.dp.toPx() })
    }
}

/** I3 (2026-12-24): the tour lessons that come one group per place (the Map lesson follows the menu's at the same place). */
private val TOUR = setOf("quest", "list", "menu", "craft", "decorate", "pen0")
