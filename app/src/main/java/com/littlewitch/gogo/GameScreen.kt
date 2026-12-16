package com.littlewitch.gogo

import android.Manifest
import android.os.Build
import android.app.Activity
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import kotlin.math.sin

/** The HUD fades after this long without a touch (concept v3: minimal HUD). */
private const val HUD_FADE_MS = 5_000L
/** During a Study session the phone's brightness is lowered (never a dark overlay) after this long without a touch. */
private const val STUDY_DIM_MS = 60_000L
/** During a Study session the phone may turn the screen off after this long without a touch (Raphael, 2026-12-14). */
private const val STUDY_SLEEP_MS = 5 * 60_000L
/** After a Study ends the full Ley bar stays on screen this long before the check-in opens (it needs to read). */
private const val STUDY_END_HOLD_MS = 800L
/** A crystal that isn't found after this long starts to glow (concept v3: ~10 s). */
private const val GLOW_AFTER_S = 10f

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

@Composable
fun GameScreen(resumes: Int, resumed: Boolean) {
    val ctx = LocalContext.current
    val activity = ctx as Activity
    val scope = rememberCoroutineScope()
    val save = remember { Save(ctx).also { it.migrateLoopFixes(); it.migrateCharge() } }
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
    /** The tutorial step whose guided lesson window the player has already dismissed (its spotlight may stay). */
    var guideDone by remember { mutableIntStateOf(-1) }
    /** First-use lessons after the tutorial (Guide.kt): targets register their bounds; a lesson is seen once its target is pressed. */
    val guideSpots = remember { androidx.compose.runtime.mutableStateMapOf<String, Rect>() }
    var guideVer by remember { mutableIntStateOf(0) }
    fun Modifier.spot(k: String): Modifier = this.onGloballyPositioned { guideSpots[k] = it.boundsInRoot() }
    fun gSeen(id: String) = save.p.getBoolean("g_$id", false)
    fun pad2(r: Rect?) = r?.let { Rect(it.left - 8f, it.top - 6f, it.right + 8f, it.bottom + 6f) }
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
    /** The Scene lesson's lines are still being read: Gogo must not start studying in the middle of them. */
    var sceneLessonReading by remember { mutableStateOf(false) }
    /** The first-use lesson on screen now, if any: it stays up if a Study starts under it. */
    var lessonOn by remember { mutableStateOf<String?>(null) }
    /** Gogo is teleporting: nothing else may start (no auto-Study) until she has arrived (Raphael, 2026-12-15). */
    var teleporting by remember { mutableStateOf(false) }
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
        vn = Dialogue.block(ctx, id, tokens); vnThen = then
    }
    // Reading time (Raphael, 2026-12-15: "I couldn't read it"): 1 s per 15 characters, 4 s at least; a tap closes it.
    LaunchedEffect(toast) { toast?.let { delay(readMs(it)); toast = null } }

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
    fun play(a: Anim, then: (() -> Unit)? = null) { anim = a; animT0 = t; after = then }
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
        while (true) withFrameNanos { now ->
            t = (now - s0) / 1e9f
            val a = anim
            if (frameAt(otterAnim, ((t - otterT0) * 1000).toLong()) == null) {
                otterAnim = if (Math.random() < 0.7) Anim.POUIC_IDLE
                    else listOf(Anim.POUIC_EAT, Anim.POUIC_DANCE, Anim.POUIC_SWAY, Anim.POUIC_POUNCE, Anim.POUIC_SNIFF, Anim.POUIC_GLANCE).random()
                otterT0 = t
            }
            if (frameAt(a, ((t - animT0) * 1000).toLong()) == null) {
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
        if (recap != null || vn != null || searching || decorate || (panel.isNotEmpty() && panel != "walk" && panel != "study")) return
        val tut = save.tutorial
        val s = Study.get(ctx)
        val due = if (tut < Tutorial.DONE) (tut == Tutorial.STUDY || tut == Tutorial.STUDY2) && s.state == Study.State.DONE else Game.dueCheckIn(ctx)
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
            tryCheckIn()
            if (welcomePending && recap == null && quickRecap == null && vn == null && save.tutorial >= Tutorial.DONE) {
                welcomePending = false; play(Anim.WAVE); say("welcome_back")
            }
        }
    }
    LaunchedEffect(resumes, resumed, refreshTick) {
        if (!resumed) return@LaunchedEffect
        refresh(checkIn = true)
        while (true) { delay(60_000); refresh(checkIn = false) }
    }

    // ---- The Study session ticks while the game is on screen.
    val studying = study.state == Study.State.RUNNING
    // She sits down at her desk the moment a Study starts.
    LaunchedEffect(studying) { if (studying && deskStand() != null) play(Anim.STUDY_WRITE) }
    // The tutorial's Studies never wait for a Resume button (there is none in the tutorial): coming back after more than
    // 10 s away used to leave the session paused, with no window and no auto-start, so the game looked frozen.
    LaunchedEffect(study.state, resumed, save.tutorial) {
        if (resumed && study.state == Study.State.PAUSED && (save.tutorial == Tutorial.STUDY || save.tutorial == Tutorial.STUDY2)) {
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
            // Gogo's own Study ends at the first touch (the minutes done still count).
            if (study.auto && study.state == Study.State.RUNNING && Touch.idleMs() < 1_500L) {
                Study.endAuto(ctx); study = Study.get(ctx); play(Anim.WAVE)
                if (study.state == Study.State.DONE) tryCheckIn()  // a touch ended it: no hold
                break
            }
            if (study.state == Study.State.DONE) {
                // Short hold so the Ley bar's last fill reads, then the check-in. A separate coroutine: this one is
                // cancelled the moment the state turns DONE (studying becomes false).
                play(Anim.CHEER); scope.launch { delay(STUDY_END_HOLD_MS); tryCheckIn() }; break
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

    fun finishTutorial() {
        save.tutorial = Tutorial.END
        say("tutorial_end") {
            // The tutorial ends with the ley line reaching Mouhtsue (150 Ley energy).
            if (save.points < Tutorial.ARRIVAL.reachAt) save.points = Tutorial.ARRIVAL.reachAt
            save.openScene(Tutorial.ARRIVAL.scenes.first().place.id)
            save.setArrived(Tutorial.ARRIVAL.id)
            save.add("twig", 2)  // enough for her study desk, the first To-Go goal
            save.tutorial = Tutorial.DONE
            changed()
            // One next action only (Raphael, 2026-12-14: no stack of explanations). Mouhtsue, the map and
            // teleporting are taught when the player first meets them.
            val cave = World.scene("atelier")?.opens?.let { World.scene(it) }?.place
            if (cave != null && save.sceneOpen(cave.id) && place.id != cave.id) goTo = cave
        }
    }

    // The Scene lesson ends when Gogo starts studying in a sleeping Scene.
    LaunchedEffect(study.state, place.id) { if (study.state == Study.State.RUNNING && save.tutorial >= Tutorial.DONE && save.needsCharge(place.id)) gMark("scene") }

    // ---- Tutorial start (or its last step again, if the game was closed during it).
    LaunchedEffect(Unit) {
        if (save.tutorial in 3..4) { save.tutorial = Tutorial.RUNES; changed() }  // old search steps
        if (save.tutorial == Tutorial.END) { delay(500); finishTutorial() }
        if (save.tutorial == Tutorial.INTRO) {
            delay(700)
            play(Anim.WAVE)
            say("intro") { save.tutorial = Tutorial.STUDY; changed() }
        }
    }

    // ---- Crystals in this Scene.
    val sensedHere = sceneDef != null && Game.sensable(save).any { it.place.id == place.id }
    val spots = crystalSpots(place)
    val allMask = (1 shl spots.size) - 1
    val foundMask = save.found(place.id)
    // A charged circle: its runes glow and wait for the player's line (Raphael, 2026-12-15).
    val placing = sensedHere
    var chipId by remember { mutableIntStateOf(World.next(save.points)?.id ?: -1) }  // Location the Ley chip shows
    var chipFresh by remember { mutableStateOf(false) }
    var runeGame by remember { mutableStateOf(false) }  // the rune mini-game (RuneGame.kt) is open
    val view = LocalView.current
    val density = LocalDensity.current
    /** Scenes stay dusty until their circle wakes; then the dust blows away (placeholder until the dusty paintings). */
    val dustTarget = if (sceneDef != null && !save.circleDone(place.id)) 1f else 0f
    val dustAnim = remember(place.id) { Animatable(dustTarget) }  // a new place starts as it is, no fade in
    LaunchedEffect(place.id, dustTarget) { dustAnim.animateTo(dustTarget, tween(2400)) }
    val dustA = dustAnim.value
    /** This Scene's sleeping circle: how far the Ley energy gathered here has charged it (0..1), live during a Study. */
    val circleNeed = World.charge(place.id)
    val circleWaits = save.tutorial >= Tutorial.DONE && save.needsCharge(place.id)
    val circleLive = if (circleWaits && study.state != Study.State.NONE) study.elapsedMs *
        (if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN) * (if (save.isDayOne()) World.DAY_ONE_MULT else 1L) / 60_000L else 0L
    val circleFrac = if (circleWaits && circleNeed > 0) ((save.charge(place.id) + circleLive).toFloat() / circleNeed).coerceIn(0f, 1f) else 0f

    // ---- Gogo studies by herself once the phone is put down (Raphael, 2026-12-15): lying still with no touch for
    // 2.5 s (accelerometer, no permission needed), or 15 s with no touch for a phone held in a hand.
    // Never while something else is going on: a window, the map, the menu, decorating, drawing runes, a Study.
    val autoOk = resumed && recap == null && vn == null && panel.isEmpty() && notice == null && goTo == null && !decorate && !sceneLessonReading && !teleporting &&
        !menuOpen && !runeGame && study.state == Study.State.NONE &&
        (((save.tutorial == Tutorial.STUDY || save.tutorial == Tutorial.STUDY2) && guideDone == save.tutorial) || save.tutorial >= Tutorial.DONE)
    val autoOkNow by rememberUpdatedState(autoOk)
    // The accelerometer listens only while a Study could start.
    // Also during the first Study lesson, whose lines move on when the phone lies still.
    val tutStudying = (save.tutorial == Tutorial.STUDY || save.tutorial == Tutorial.STUDY2) && studying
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
    // ---- Gogo's bubble during the tutorial Studies (Raphael, 2026-12-15). The second Study: a fun line every 7 s.
    // Both: when the phone moves (a real jolt, seen within ~20 ms), one of her "don't move" lines at once (4 s apart
    // at most), shown 3.5 s. Lines live in the dialogue file (study_chatter, study_shaky).
    var bubble by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(tutStudying, save.tutorial, resumed) {
        bubble = null
        if (!tutStudying || !resumed) return@LaunchedEffect
        val pool = if (save.tutorial == Tutorial.STUDY2) Dialogue.lines(ctx, "study_chatter").shuffled() else emptyList()
        val shaky = Dialogue.lines(ctx, "study_shaky")
        var i = 0
        var until = 0L; var shakyLast = -10_000L; var lastShaky: String? = null
        var nextAt = SystemClock.uptimeMillis() + 2_000L
        while (true) {
            delay(20)
            val now = SystemClock.uptimeMillis()
            if (shaky.isNotEmpty() && Stillness.sinceJoltMs() < 200L && now - shakyLast > 4_000L) {
                val s = shaky.filter { it != lastShaky }.ifEmpty { shaky }.random()
                bubble = s; lastShaky = s; shakyLast = now; until = now + 3_500L
                nextAt = maxOf(nextAt, until + 1_500L)
                continue
            }
            if (bubble != null && now >= until) bubble = null
            if (bubble == null && pool.isNotEmpty() && now >= nextAt) {
                bubble = pool[i % pool.size]; i++
                until = now + Tutorial.BUBBLE_MS; nextAt = now + Tutorial.BUBBLE_EVERY_MS
            }
        }
    }
    // The second Study grows the ley line to Mouhtsue: bar and map reach it exactly when the Study ends.
    val tutFrac by animateFloatAsState(if (save.tutorial == Tutorial.STUDY2 && study.state != Study.State.NONE) study.frac else 0f,
        tween(1_000, easing = LinearEasing), label = "tutLey")
    val tutLeyPts = save.points + ((Tutorial.ARRIVAL.reachAt - save.points).coerceAtLeast(0L) * tutFrac).toLong()
    LaunchedEffect(Unit) {
        while (true) {
            delay(20)
            if (!autoOkNow) continue
            val idle = Touch.idleMs()
            val still = Stillness.stillMs()
            val go = if (save.tutorial == Tutorial.STUDY || save.tutorial == Tutorial.STUDY2)
                // Tutorial: as soon as possible. 1 s still and untouched; or, for a phone held in a hand that never
                // reads as still, 6 s with no touch, so nobody gets stuck.
                (idle >= Study.TUT_STILL_MS && still >= Study.TUT_STILL_MS) || idle >= Study.TUT_NO_TOUCH_MS
            else (idle >= Study.STILL_AFTER_MS && still >= Study.STILL_AFTER_MS) || idle >= Study.AUTO_AFTER_MS
            if (!go) continue
            when (save.tutorial) {
                // The tutorial's Studies are short fixed sessions.
                Tutorial.STUDY -> Study.start(ctx, Tutorial.STUDY_S)
                Tutorial.STUDY2 -> Study.start(ctx, Tutorial.STUDY2_S)
                else -> Study.startAuto(ctx)
            }
            study = Study.get(ctx); play(Anim.READING)
        }
    }
    var searchT0 by remember { mutableFloatStateOf(0f) }
    /** Where Gogo stands when not on her usual spot: at a crystal she picks up (Raphael, 2026-12-14). */
    var stand by remember { mutableStateOf<Pt?>(null) }
    val crystalImg = ImageBitmap.imageResource(R.drawable.item_first_crystal)
    val furnIcons = Recipes.all.associate { it.id to ImageBitmap.imageResource(it.icon) }

    /** Gogo casts on the circle after the rune game (she is hidden while the circle is explained before it). */
    var casting by remember { mutableStateOf(false) }

    /** Every move between places plays the teleport: she casts and vanishes (frames 1-18),
     *  the place changes, then she arrives (frames 19-24). */
    fun teleport(p: Place) {
        if (p.id == save.p.getString("stayTo", null)) gMark("stay")
        if (teleporting) return
        if (p.id == place.id) { panel = ""; return }
        val fromLoc = World.locOf(place)?.id
        searching = false; decorate = false; panel = ""; stand = null
        teleporting = true
        Sfx.play(R.raw.sfx_whoosh)
        // Teleport wins over everything: auto-Study waits, and the still/untouched timer restarts on arrival.
        play(Anim.TELEPORTING) { teleporting = false; Touch.last = SystemClock.uptimeMillis() }
        val vanish = (0 until 18).sumOf { Anim.TELEPORTING.ms(it) }
        scope.launch {
            delay(vanish)
            save.scene = p.id
            if (World.locOf(p)?.id != fromLoc) save.bump("teleported")
            changed()
        }
    }

    fun placeCrystals() {
        val sd = sceneDef ?: return
        Sfx.play(R.raw.sfx_spell)
        casting = true
        play(Anim.CIRCLE_SPELL) {
            casting = false
            save.setCircleDone(sd.place.id)
            save.setFound(sd.place.id, 0)
            save.xp = save.xp + Xp.CIRCLE
            save.bump("searched")
            val opened = sd.opens?.let { World.scene(it) }
            opened?.let { save.openScene(it.place.id) }
            changed()
            if (save.tutorial == Tutorial.RUNES) {
                vn = Dialogue.block(ctx, "tutorial_circle")
                vnThen = { save.tutorial = Tutorial.STUDY2; changed() }
            } else {
                if (opened != null) goTo = opened.place else toast = "The crystals are on the circle."
            }
        }
    }

    fun tapScene(layout: SceneLayout, o: Offset) {
        val ix = layout.ix(o.x); val iy = layout.iy(o.y)
        // Gogo's study desk: a timed Study (the commitment mode).
        if (!decorate && study.state == Study.State.NONE) place.slots.firstOrNull { save.placed(it.id) == "study_desk" }?.let { s ->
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
        // Pouic: she does a little trick, and a bubble offers the snacks (loop fix 5).
        if (save.pouic && study.state == Study.State.NONE) {
            val ox = (place.homeSpot?.x ?: (place.gogoFeet.x - 330f)) - place.gogoFeet.x
            val pr = layout.spriteRect(otterAnim, ox)
            if (pr.contains(o)) {
                Sfx.play(R.raw.sfx_tap); otterAnim = listOf(Anim.POUIC_DANCE, Anim.POUIC_SNIFF, Anim.POUIC_POUNCE).random(); otterT0 = t
                giftLine = null; gift = "pouic" to Offset(pr.center.x, pr.top); return
            }
        }
        // Gogo herself: a reaction, one of her short lines, and the snacks to give.
        val a = shown?.first ?: anim
        val gr = (deskStand()?.let { layout.withFeet(it) } ?: layout).spriteRect(a)
        if (gr.contains(o) && a.pokeable) {
            Sfx.play(R.raw.sfx_tap); play(if (Math.random() < 0.3) Anim.WAVE else Anim.TAP)
            if (save.tutorial >= Tutorial.DONE && study.state == Study.State.NONE) {
                giftLine = (Dialogue.block(ctx, "tap").firstOrNull() as? Dialogue.Beat.Line)?.text
                gift = "gogo" to Offset(gr.center.x, gr.top + gr.height * 0.12f)
            }
        }
    }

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
        val standAt = stand ?: deskStand()
        // The same view, with Gogo's feet moved: the painting lines up, only she (and Pouic's offset) changes place.
        val gogoLayout = if (standAt != null) SceneLayout(screen, place.copy(gogoFeet = standAt), panX) else layout
        val layoutNow by rememberUpdatedState(layout)
        val tapNow by rememberUpdatedState<(Offset) -> Unit>({ o -> tapScene(layoutNow, o) })
        val tod = remember(resumes) { timeOfDayNow() }

        // ---- The Scene.
        val b = bg
        if (b != null) Canvas(Modifier.fillMaxSize()
            .pointerInput(place.id, screen) {
                detectDragGestures { _, amount -> panX = (panX - amount.x / layoutNow.scale).coerceIn(0f, layoutNow.maxPan) }
            }
            .pointerInput(place.id, screen) { detectTapGestures(onTap = { tapNow(it) }) }) {
            val sh = shown
            val frame = sh?.let { (a, f) -> frameAt(a, ((t - animT0) * 1000).toLong())?.let { f.getOrNull(it) } ?: f.lastOrNull() }
            val os = otterShown
            val otterFrame = os?.let { (a, f) -> frameAt(a, ((t - otterT0) * 1000).toLong())?.let { f.getOrNull(it) } ?: f.lastOrNull() }
            val otterX = (place.homeSpot?.x ?: (place.gogoFeet.x - 330f)) - place.gogoFeet.x
            // Big furniture (the study desk) is graded like the painting, with a soft contact shadow, and drawn over Gogo when her feet are above its base.
            val feetY = standAt?.y ?: place.gogoFeet.y
            fun DrawScope.bigFurniture(s: Slot, shadow: Boolean, body: Boolean) {
                val furn = save.placed(s.id)?.let { furnIcons[it] } ?: return
                val h = s.h * layout.scale; val w = h * furn.width / furn.height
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
            // Hidden while the tutorial explains the circle: the spotlight cut her in half (Raphael, 2026-12-15).
            // She comes back to cast the spell once the runes are drawn.
            // Gogo (and Pouic) step out of view while a magic circle is spotlit: the veil's oval would cut through them
            // (Raphael, 2026-12-16, Lantern Grove). Every circle spotlight: the tutorial's runes lesson and the Scene lesson.
            val hideGogo = (save.tutorial == Tutorial.RUNES && placing && !runeGame && !casting) || lessonOn == "scene"
            drawScene(gogoLayout, b, tod, if (hideGogo) null else frame, sh?.first, t, companion = if (save.pouic && !hideGogo) otterFrame else null,
                companionAnim = os?.first, companionX = otterX - (gogoLayout.place.gogoFeet.x - place.gogoFeet.x), circleLit = if (placing) 0.5f + 0.5f * sin(t * 3f) else circleFrac * (0.3f + 0.1f * sin(t * 2f)), dusty = bgDusty, dustyA = dustA,
                foreground = {
                    // Gogo and Pouic stand on the floor line: with their feet above the desk's base they are behind it.
                    if (deskSlot != null && feetY < deskSlot.at.y) bigFurniture(deskSlot, shadow = false, body = true)
                    if (deskSlot != null && decorate && Game.slotOpen(save, deskSlot) && save.tutorial >= Tutorial.DONE) {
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
                    val furn = save.placed(s.id)?.let { furnIcons[it] }
                    if (furn != null) {
                        val h = s.h * layout.scale; val w = h * furn.width / furn.height
                        val c = layout.pt(s.at)
                        drawImage(furn, IntOffset.Zero, IntSize(furn.width, furn.height), IntOffset((c.x - w / 2).roundToInt(), (c.y - h).roundToInt()),
                            IntSize(w.roundToInt(), h.roundToInt()), filterQuality = FilterQuality.High)
                    }
                    if (decorate && Game.slotOpen(save, s) && (save.tutorial >= Tutorial.DONE || s.id == "mantel")) {
                        val c = layout.pt(Pt(s.at.x, s.at.y - s.h / 2))
                        val r = (28f + 4f * sin(t * 4f)) * layout.scale * place.height / 941f
                        drawCircle(Brush.radialGradient(listOf(Turquoise.copy(alpha = 0.7f), Color.Transparent), c, r * 2.2f), r * 2.2f, c, blendMode = BlendMode.Screen)
                        drawCircle(Color.White, r, c, style = Stroke(3f))
                        drawLine(Color.White, Offset(c.x - r * 0.5f, c.y), Offset(c.x + r * 0.5f, c.y), 4f)
                        drawLine(Color.White, Offset(c.x, c.y - r * 0.5f), Offset(c.x, c.y + r * 0.5f), 4f)
                    }
                }
                with(Runes) {
                    drawDust(layout, place, dustA, t)
                }
            })
        }

        // ---- Faint arrows at the edges of a wide Scene: it can be swiped (Raphael, 2026-12-15).
        if (bg != null && layout.maxPan > 1f && recap == null && vn == null && panel.isEmpty() && !runeGame) {
            val a = 0.12f + 0.22f * (0.5f + 0.5f * sin(t * 1.6f))
            if (panX > 4f) Text("‹", color = HudCream.copy(alpha = a), fontSize = 64.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp))
            if (panX < layout.maxPan - 4f) Text("›", color = HudCream.copy(alpha = a), fontSize = 64.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))
        }

        // ---- HUD (fades; hidden while searching).
        val tut = save.tutorial
        val free = recap == null && vn == null && panel.isEmpty() && notice == null && goTo == null
        val chargeDemo = tut == Tutorial.STUDY && free && (study.state == Study.State.RUNNING || study.state == Study.State.DONE)
        if (free && !searching) Box(Modifier.fillMaxSize().alpha(if ((tut < Tutorial.DONE && !studying) || lessonOn != null) 1f else if (studying) maxOf(hudAlpha, 0.0f) else maxOf(hudAlpha, 0.25f))) {
            // The place plaque with the Witchcraft level, centred between the big To-Go List button and the menu roll
            // (the earlier version's dark plaque). After the tutorial, a tap opens the map.
            if (tut > Tutorial.STUDY) Box(Modifier.align(Alignment.TopCenter).padding(start = 250.dp, end = 50.dp, top = 6.dp).spot("plaque")) {
                val lv = save.level
                PlacePlaque(place.name, lv, (save.xp - World.xpFor(lv)).toFloat() / (World.xpFor(lv + 1) - World.xpFor(lv)),
                    next = if (tut >= Tutorial.DONE && lv < Levels.MAX) Levels.text(lv + 1).takeIf { it.isNotEmpty() } else null,
                    onClick = if (tut >= Tutorial.DONE) ({ menuOpen = false; gMark("map"); panel = "map" }) else null)
            }
            if (tut >= Tutorial.DONE) {
                // Top left: Gogo's To-Go List. Right edge: the menu roll (the beige UI Raphael prefers).
                val goals = Goals.list(ctx, save)
                HudButton("Gogo's To-Go List!", Modifier.align(Alignment.TopStart).padding(10.dp).spot("list"), big = true, dot = goals.any { it.done(ctx, save) },
                    glow = goals.any { it.done(ctx, save) } || save.listSig(goals) != save.listSeen, icon = { ListScrollIcon(it) }) { gMark("list"); panel = "list" }
                // The menu hides in a parchment roll at the right edge; a tap unrolls the sheet out of it, to the left
                // (Raphael, 2026-12-15). The roll stays put and grows to the sheet's height; the medallions pop in one by one.
                // It glows until it has been opened once (first-press rule).
                if (menuOpen) Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { menuOpen = false })
                Row(Modifier.align(Alignment.TopEnd).padding(top = 6.dp), verticalAlignment = Alignment.Top) {
                    AnimatedVisibility(menuOpen, enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
                        exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut()) {
                        MenuSheet {
                            val items = listOf<Triple<String, Int, () -> Unit>>(
                                Triple("Map", 0) { menuOpen = false; gMark("map"); panel = "map" },
                                Triple("Make", R.drawable.ui_ic_craft) { menuOpen = false; panel = "craft" },
                                Triple("Decorate", R.drawable.furn_study_desk) { menuOpen = false; gMark("decorate"); decorate = true },
                                Triple("Album", R.drawable.ui_ic_grimoire) { menuOpen = false; panel = "album" },
                                Triple("Journal", R.drawable.ui_ic_quill) { menuOpen = false; panel = "journal" },
                                Triple("Settings", R.drawable.ui_ic_settings) { menuOpen = false; panel = "settings" },
                                Triple("Pen", R.drawable.item_snail_shell) { menuOpen = false; panel = "pen" },
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items.chunked(3).forEachIndexed { r, row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        row.forEachIndexed { c, (label, icon, go) ->
                                            // The lesson spotlight reads the medallion's place outside the pop-in scale.
                                            PopIn(r * 3 + c, when (label) { "Map" -> Modifier.spot("map"); "Decorate" -> Modifier.spot("decorate"); else -> Modifier }) {
                                                Medallion(icon, label, size = 62.dp, compass = label == "Map", onClick = go)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    MenuRollTab(menuOpen, Modifier.spot("menutab"), glow = !save.p.getBoolean("menuSeen", false)) {
                        if (menuOpen) menuOpen = false
                        else { menuOpen = true; Sfx.play(R.raw.sfx_page2, 0.4f); gMark("menu"); save.p.edit().putBoolean("menuSeen", true).apply() }
                    }
                }
            }
            // Walk / Study, bottom right.
            if (study.state == Study.State.NONE) Row(Modifier.align(Alignment.BottomEnd).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // No Walk button: steps always count. A small step counter glows when a walk is waiting;
                // tapping it shows the walk (Raphael, 2026-12-14).
                if (tut >= Tutorial.DONE) {
                    val waiting = Steps.pending(ctx) >= Game.WALK_MIN
                    // Short labels: this row must end left of the Ley bar (layout rule, 2026-12-15).
                    HudButton("${"%,d".format(Steps.today(ctx))}" + (if (waiting) " ›" else ""),
                        Modifier.align(Alignment.CenterVertically).spot("steps"), glow = waiting,
                        icon = { Image(painterResource(R.drawable.ui_ic_steps), "Steps", it) }) { gMark("steps"); panel = "walk" }
                }
            }
            if (study.state == Study.State.DONE) HudButton("See her finds ›", Modifier.align(Alignment.BottomEnd).padding(12.dp), big = true, glow = true) {
                decorate = false; searching = false; tryCheckIn()
            }
            // Crystals Gogo senses: here (search), or elsewhere (go there).
            if (!placing && tut >= Tutorial.DONE) {
                Game.sensable(save).firstOrNull { it.place.id != place.id }?.let { other ->
                    HudButton("A magic circle is awake in ${other.place.name} ›", Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 66.dp)) { teleport(other.place) }
                }
            }
            // The sleeping circle's need, in plain numbers (Raphael, 2026-12-15: show the requirement clearly).
            if (circleWaits && !decorate && !placing) {
                val left = (circleNeed - save.charge(place.id) - circleLive).coerceAtLeast(0L)
                val mult = if (save.isDayOne()) World.DAY_ONE_MULT else 1L
                val rate = if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN
                val min = ((left + rate * mult - 1) / (rate * mult)).coerceAtLeast(if (left > 0) 1 else 0)
                val stepsLeft = (left + mult - 1) / mult
                Column(Modifier.align(Alignment.TopCenter).padding(start = 250.dp, end = 50.dp, top = 62.dp).clip(RoundedCornerShape(10.dp))
                    .background(HudParch.copy(alpha = 0.94f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(rich("**Magic circle** ${(circleFrac * 100).toInt()}%", HudBrown), fontSize = 15.sp)
                    if (study.state == Study.State.NONE) Text(rich("Study **$min min** or walk **${"%,d".format(stepsLeft)} steps**", HudBrown), fontSize = 14.sp)
                }
            }
            if (decorate && tut >= Tutorial.DONE) HudButton("Done decorating", Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)) { decorate = false }
        }

        // Ley energy, bottom left: always in view (never fades), and it fills live while Gogo studies (Raphael, 2026-12-14).
        if (tut >= Tutorial.STUDY && recap == null && vn == null && !searching && !decorate && !runeGame && !(tut == Tutorial.RUNES && placing) && !panel.startsWith("map")) {
            val rate = if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN
            val live = (if (study.state != Study.State.NONE) study.elapsedMs * rate * (if (save.isDayOne()) World.DAY_ONE_MULT else 1L) / 60_000L else 0L) +
                (if (tut >= Tutorial.DONE) Steps.pending(ctx) else 0L)
            // The chip stays on the Location it was filling until the opening moment has been shown (Study done window,
            // map intro), then switches to the next Location's bar, which animates in from empty (Raphael, 2026-12-15).
            val want = World.next(save.points)?.id ?: -1
            LaunchedEffect(want) { if (want != chipId) { delay(700); chipId = want; chipFresh = true } }
            // The first tutorial Study charges the magic circle: its bar fills from empty to full in 15 s,
            // magnified under the spotlight (Raphael, 2026-12-15).
            val charging = tut == Tutorial.STUDY
            val nx = World.loc(chipId)
            val growing = tut == Tutorial.STUDY2 && study.state != Study.State.NONE
            val rawFrac = if (charging) (if (study.state == Study.State.NONE) 0f else study.frac)
                else if (growing) (tutLeyPts.toFloat() / Tutorial.ARRIVAL.reachAt).coerceIn(0f, 1f)  // full = Mouhtsue reached
                else if (chipId == want) World.leyFrac(save.points + live) else 1f
            val chipAnim = remember(chipId, charging) { Animatable(if (chipFresh || charging) 0f else rawFrac) }
            LaunchedEffect(chipId, rawFrac) { if (growing) chipAnim.snapTo(rawFrac) else chipAnim.animateTo(rawFrac, tween(if (charging) 1_000 else 700, easing = LinearEasing)); chipFresh = false }
            val zoom by animateFloatAsState(if (chargeDemo) 1.6f else 1f, tween(700), label = "leyZoom")
            // Slim corner chip: it must never cover the magic circle's runes (Raphael, 2026-12-15).
            Column(Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 8.dp)
                .graphicsLayer { scaleX = zoom; scaleY = zoom; transformOrigin = TransformOrigin(0f, 1f) }.spot("ley")
                .width(190.dp).clip(RoundedCornerShape(10.dp))
                .background(HudParch.copy(alpha = 0.96f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(10.dp))
                .clickable(enabled = tut >= Tutorial.DONE || tut == Tutorial.STUDY && !studying, onClick = debounced({ panel = "map" }))
                .padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(if (charging) "Ley energy → Magic circle" else if (nx != null) "Ley energy → ${nx.name}" else "Ley lines complete", color = HudBrown, maxLines = 1,
                    fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                GoldBar(chipAnim.value, BarColor.TEAL, height = 6.dp)
            }
        }

        // ---- Tutorial window (left, never over the control it points to).
        // During the tutorial Study, the explanation sits inside the Study panel (no window on top of it).
        val tutText = if ((tut == Tutorial.STUDY || tut == Tutorial.STUDY2) && studying) null else Tutorial.text(tut)
        val tutShow = tutText != null && free && !searching && !((tut == Tutorial.STUDY || tut == Tutorial.STUDY2) && study.state != Study.State.NONE && !studying) &&
            !(tut == Tutorial.RUNES && !placing) && !runeGame && !casting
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
        // The first Study: the game takes over. The spotlight stays on the magnified Ley bar and Gogo's lines come by
        // themselves, no taps (the player was just told to stop touching the phone).
        if (chargeDemo) androidx.compose.runtime.key("charge") {
            GuideLesson(Tutorial.CHARGE_LINES, pad2(guideSpots["ley"]), Alignment.TopStart, oval = false, autoMs = Tutorial.CHARGE_LINE_MS) {}
        }

        // ---- The second Study (Raphael, 2026-12-15): the map top right shows the ley line growing to Mouhtsue with the
        // bar; a gentle reminder top left (its own corner, never over the map); Gogo's bubble over her head.
        if (tut == Tutorial.STUDY2 && study.state != Study.State.NONE && free) {
            Column(Modifier.align(Alignment.TopEnd).padding(10.dp).width(250.dp).clip(RoundedCornerShape(14.dp))
                .background(HudParch).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp))) {
                Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))) {
                    MapScreen(save, place, onTeleport = {}, onDestination = {}, live = tutLeyPts) {}
                }
                Text("Ley line → ${Tutorial.ARRIVAL.name}", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 2.dp))
            }
            if (studying) {
                var ri by remember { mutableIntStateOf(0) }
                LaunchedEffect(Unit) { while (true) { delay(Tutorial.REMINDER_MS); ri++ } }
                androidx.compose.runtime.key("reminder$ri") {
                    GuideLesson(listOf(Tutorial.REMINDERS[ri % Tutorial.REMINDERS.size]), null, Alignment.TopStart, autoMs = 60_000L) {}
                }
            }
        }
        bubble?.let { line ->
            if (free) {
                val a = shown?.first ?: anim
                val gr = (deskStand()?.let { layout.withFeet(it) } ?: layout).spriteRect(a)
                StudyBubble(line, Offset(gr.center.x, gr.top + gr.height * 0.1f))
            }
        }

        // ---- First-use lessons after the tutorial: one at a time, each with its target lit (Raphael, 2026-12-15).
        // RULE (Raphael, 2026-12-16): the automatic Study never closes or hides a lesson. A lesson already on screen
        // stays while Gogo studies underneath (a phone left on the table keeps earning); no NEW lesson opens during a
        // Study, and the hands-off Scene lesson ends when its Study starts (that was its goal).
        if (guideVer >= 0 && tut >= Tutorial.DONE && free && !searching && !runeGame && !teleporting) {
            val waitingWalk = Steps.pending(ctx) >= Game.WALK_MIN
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
            val needSteps = (circleNeed + mult - 1) / mult
            val showScene = circleWaits && save.charge(place.id) == 0L && !gSeen("scene") && !decorate && !menuOpen
            val stayTo = save.p.getString("stayTo", null)?.let { Places.byId(it) }
            // The big walking lesson: after the first real Study, or as soon as steps wait (Raphael, 2026-12-15).
            val walkLesson = (save.p.getBoolean("walkReady", false) || waitingWalk) && !gSeen("steps") && !decorate && !menuOpen
            val studyAt = World.allScenes.firstOrNull { save.needsCharge(it.place.id) }?.place ?: place
            val lessons = listOf(
                GL("scene", Tutorial.sceneLines(place, needMin, needSteps), if (showScene) circleHole else null, Alignment.TopStart, oval = true, handsOff = true),
                GL("stay", listOf("The **${stayTo?.name?.removePrefix("The ")}** is waiting for you!", "Every open **Scene** is on the **Map**.", "Tap its **Teleport** button to go there.", "→ Tap the **${place.name.removePrefix("The ")}** sign above to open the Map."),
                    if (stayTo != null && stayTo.id != place.id && !gSeen("stay") && !decorate && !menuOpen) pad(guideSpots["plaque"]) else null, Alignment.TopStart),
                GL("walk", Tutorial.walkLines(save.pouic), if (walkLesson) pad(guideSpots["steps"]) else null, Alignment.TopCenter,
                    width = (LocalConfiguration.current.screenWidthDp * 0.6f).dp.coerceAtMost(560.dp),
                    footer = { all ->
                        TrailStrip(Modifier.fillMaxWidth().height(96.dp), pouic = true)
                        if (all) {
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(rich(if (studyAt.id == place.id) "Can't go for a walk right now? **Study** here to wake the **magic circle**."
                                    else "Can't go for a walk right now? **Study** in the **${studyAt.name.removePrefix("The ")}** to wake its **magic circle**.", HudBrown),
                                    fontSize = 14.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                ScrollButton(if (studyAt.id == place.id) "Study here" else "Go there", main = false) {
                                    gMark("steps"); if (studyAt.id != place.id) teleport(studyAt)
                                }
                            }
                        }
                    }),
                GL("deskgo", listOf("Gogo made the **study desk**!", "→ Open the menu to place it."),
                    if (deskReady && !gSeen("deskplace") && !menuOpen && !decorate) pad(guideSpots["menutab"]) else null, Alignment.CenterStart),
                GL("deskgo2", listOf("→ Tap Decorate."),
                    if (deskReady && !gSeen("deskplace") && menuOpen && !decorate) pad(guideSpots["decorate"]) else null, Alignment.CenterStart),
                GL("deskplace", listOf("Put the **study desk** on its spot.", "→ Tap the glowing spot."),
                    if (deskReady && !gSeen("deskplace") && decorate) deskSlotHole else null, Alignment.TopStart, oval = true),
                GL("list", listOf("**Gogo's To-Go List** has three goals a day.", "Finish them all for a **gift box**!", "→ Open the list."),
                    if (!decorate && !gSeen("list")) pad(guideSpots["list"]) else null, Alignment.CenterStart),
                GL("menu", listOf("The **menu** is hidden in this roll.", "→ Tap it to open."),
                    if (!decorate && gSeen("list") && !gSeen("menu") && !menuOpen) pad(guideSpots["menutab"]) else null, Alignment.CenterStart),
                GL("map", listOf("The **Map** shows your **ley lines**.", "→ Open the Map."),
                    if (!decorate && menuOpen && gSeen("menu") && !gSeen("map")) pad(guideSpots["map"]) else null, Alignment.CenterStart),
                GL("decorate", listOf("**Decorate** puts furniture in Gogo's home.", "→ Tap Decorate."),
                    if (!decorate && menuOpen && gSeen("map") && !gSeen("decorate")) pad(guideSpots["decorate"]) else null, Alignment.CenterStart),
                GL("desk", listOf("Her **study desk** starts a timed **Study**.", "→ Tap the desk."),
                    if (!decorate && !gSeen("desk") && !menuOpen) deskHole else null, Alignment.TopStart, oval = true),
            )
            lessons.firstOrNull { it.hole != null && (study.state == Study.State.NONE || (it.id == lessonOn && !it.handsOff)) }?.let { l ->
                androidx.compose.runtime.key(l.id + place.id) {
                    // Any lesson on screen holds the automatic Study (Raphael, 2026-12-16: the Stay-here lesson vanished when
                    // the phone lay still and Gogo started studying). A hands-off lesson lets it start once its lines are read.
                    DisposableEffect(Unit) { lessonOn = l.id; if (l.handsOff) sceneLessonReading = true; onDispose { lessonOn = null; sceneLessonReading = false } }
                    GuideLesson(l.lines, l.hole, l.align, oval = l.oval, handsOff = l.handsOff, width = l.width, footer = l.footer) {
                        if (l.handsOff) sceneLessonReading = false
                    }
                }
            }
        }

        // ---- Panels.
        when {
            panel == "menu" -> MenuPanel({ id -> panel = ""; if (id == "decorate") decorate = true else panel = id }) { panel = "" }
            panel.startsWith("mapIntro:") -> MapScreen(save, place, onTeleport = {}, onDestination = {},
                intro = "Your Study gathered **Ley energy**!\nIt grows the **ley line** toward **Mouhtsue**.\n→ Walk or study to open new places!",
                introFrom = panel.removePrefix("mapIntro:").toLongOrNull() ?: 0L) {
                    panel = ""; save.p.edit().putBoolean("mapHelp", true).apply()
                    // The tutorial already showed this line growing: no cinematic for it later.
                    save.p.edit().putInt("leySeen", World.reached(maxOf(save.points, Tutorial.ARRIVAL.reachAt)).size).apply(); finishTutorial() }
            panel == "map" -> {
                // Ley lines connected since the last visit play first, one after the other; the lessons wait until it ends.
                val cine = remember {
                    val all = World.reached(save.points)
                    val seen = save.p.getInt("leySeen", -1).let { if (it < 0) all.size else it }
                    if (save.tutorial >= Tutorial.DONE) all.drop(seen) else emptyList()
                }
                var cineDone by remember { mutableStateOf(cine.isEmpty()) }
                LaunchedEffect(Unit) { save.p.edit().putInt("leySeen", World.reached(save.points).size).apply() }
                LaunchedEffect(cineDone) {
                    if (!cineDone) return@LaunchedEffect
                    if (!save.p.getBoolean("mapHelp", false)) {
                        save.p.edit().putBoolean("mapHelp", true).apply()
                        notice = listOf(
                            "The green **ley line** grows from home toward the next place.",
                            "Walking and studying give **Ley energy**. It makes the line grow!",
                            "→ Walk or study to open the place.",
                        )
                    } else if (save.tutorial >= Tutorial.DONE && !save.p.getBoolean("locHelp", false)) {
                        // Taught the first time the map opens after the tutorial: one window.
                        save.p.edit().putBoolean("locHelp", true).apply()
                        notice = listOf(
                            "The ley line reached **${Tutorial.ARRIVAL.name}**!",
                            "→ Tap it to see its places and **Teleport** there.",
                        )
                    }
                }
                // Stay-here path: the Map opens on that Scene's Location, its Teleport button glowing.
                val stayId = save.p.getString("stayTo", null)?.takeIf { !gSeen("stay") && it != place.id }
                MapScreen(save, place, onTeleport = { teleport(it) }, focus = stayId?.let { Places.byId(it) }?.let { World.locOf(it) }, glowScene = stayId,
                cinematic = cine, onCinematicDone = { cineDone = true },
                onDestination = { id -> save.destination = id; changed(); toast = "Walks now go to ${World.loc(id)?.name}." }) { panel = "" }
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
                // Furniture keeps the window open (it is built during the next Walk or Study; the reveal said so).
                if (r.kind == RecipeKind.SNACK) { panel = ""; play(Anim.CRAFT) { play(Anim.CRAFT_OK) } }
            }) { panel = "" }
            panel == "album" -> AlbumPanel(save) { panel = "" }
            panel == "pen" -> PenScreen(save, ver, onLure = { id -> Game.give(save, id, "pen")?.let { toast = it }; changed() }) { panel = "" }
            panel == "journal" -> JournalPanel(save) { panel = "" }
            panel == "settings" -> SettingsPanel(save, onChanged = { changed() },
                onNotify = {
                    if (save.notify == 1) { save.notify = 2; Notify.cancel(ctx) }
                    else if (Build.VERSION.SDK_INT >= 33 && !Notify.allowed(ctx)) notifyLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else { save.notify = 1; Notify.schedule(ctx) }
                    changed()
                },
                onTestSteps = { Steps.addTest(ctx, save, 1_000); changed(); toast = "+1,000 test steps" },
                onFinishStudy = { Study.finishNow(ctx); study = Study.get(ctx); panel = ""; tryCheckIn() },
                onNewGame = { save.wipe(); Steps.reset(ctx); Study.clear(ctx); study = Study.get(ctx); panel = ""; decorate = false; searching = false
                    changed(); play(Anim.WAVE); say("intro") { save.tutorial = Tutorial.STUDY; changed() } }) { panel = "" }
            panel == "list" -> {
                val goals = Goals.list(ctx, save)
                val sig = save.listSig(goals)
                LaunchedEffect(sig) { save.listSeen = sig }
                ListPanel(goals, goals.map { it.done(ctx, save) }, goals.map { it.progress(ctx, save) }, Goals.doneToday(save),
                    onCollect = { i ->
                        Goals.collect(ctx, save, i)?.let { r ->
                            changed()
                            toast = "+${Goals.XP} Witchcraft · ${Game.findsText(r.finds)}" + (r.gift?.let { (s, f) ->
                                " · Gift box: " + listOfNotNull(s?.name, f?.name).joinToString(" and ") } ?: "")
                            play(Anim.CHEER)
                        }
                    },
                    onGo = { go -> panel = when (go) {
                        Goals.Go.WALK -> "walk"; Goals.Go.STUDY -> if (place.slots.any { save.placed(it.id) == "study_desk" }) "study" else { toast = "Put your phone down: Gogo starts studying."; "" }; Goals.Go.CRAFT -> "craft"; Goals.Go.MAP -> "map"
                        Goals.Go.DECORATE -> { decorate = true; "" }
                        Goals.Go.SEARCH -> { Game.sensable(save).firstOrNull()?.let { if (it.place.id != place.id) teleport(it.place) }; "" }
                    } }) { panel = "" }
            }
            panel == "study" -> StudyPick(when (tut) { Tutorial.STUDY -> Tutorial.STUDY_S; Tutorial.STUDY2 -> Tutorial.STUDY2_S; else -> null }, onPick = { m ->
                Study.start(ctx, m); study = Study.get(ctx); panel = ""; Touch.last = SystemClock.uptimeMillis(); play(Anim.READING)
            }) { panel = "" }
            panel == "walk" -> WalkPanel(save, Steps.today(ctx), Steps.pending(ctx), stepSource,
                onSeeWalk = if (Steps.pending(ctx) >= Game.WALK_MIN) ({ panel = ""; tryCheckIn() }) else null,
                onConnectHealth = if (hcAsk) ({ hcLauncher.launch(Health.permissions) }) else null,
                onAllowSensor = if (sensorAsk) ({ sensorLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }) else null,
                onMap = { panel = "map" }) { panel = "" }
            panel.startsWith("slot:") -> place.slots.firstOrNull { it.id == panel.removePrefix("slot:") }?.let { s ->
                FurniturePick(save, s, onPick = { r ->
                    save.place(s.id, r.id); save.bump("placed")
                    if (!save.placedOnce(r.id)) { save.markPlacedOnce(r.id); save.xp = save.xp + Xp.PLACE_NEW }
                    panel = ""; changed(); play(Anim.CHEER); Sfx.play(R.raw.sfx_found)
                }) { panel = "" }
            }
        }

        // ---- Desk lesson in the craft panel: the desk's Make button lit (first time, desk not built yet).
        if (panel == "craft" && !gSeen("deskmake") && !save.made("study_desk") && save.crafting != "study_desk" && guideSpots["deskMake"] != null) {
            androidx.compose.runtime.key("deskmake") {
                GuideLesson(listOf("Gogo needs a **study desk**.", "→ Tap Make."), pad2(guideSpots["deskMake"]), Alignment.TopStart, oval = false) {}
            }
        }

        // ---- Notice window.
        notice?.let { lines ->
            GuideLesson(lines, null, Alignment.TopStart) { notice = null }
        }

        // ---- A place just opened: tap to go there.
        goTo?.let { p ->
            // Sized to its text, at the top so Gogo stays in view; the buttons are the only call to action.
            fun stay() { goTo = null; if (!gSeen("stay")) save.p.edit().putString("stayTo", p.id).apply(); changed() }
            Modal({ stay() }, width = 420.dp, height = null, align = Alignment.TopCenter) {
                Body("The **${p.name.removePrefix("The ")}** is open!", center = true, size = 18, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ScrollButton("Stay here", main = false) { stay() }
                    ScrollButton("Go there", main = true, glow = true) { goTo = null; teleport(p) }
                }
            }
        }

        // ---- Check-in, then dialogue.
        recap?.let { r ->
            CheckInScreen(r, bg, save) {
                recap = null
                changed()
                if (save.tutorial == Tutorial.STUDY) {
                    // The first Study woke the Atelier's circle.
                    save.tutorial = Tutorial.RUNES; changed()
                    say("tutorial_sense")
                } else if (save.tutorial == Tutorial.STUDY2) {
                    // The second one grew the ley line: show it reaching Mouhtsue, then the tutorial ends.
                    // The line already grew during the Study (map top right): here it shows as reached.
                    panel = "mapIntro:${save.points}"
                } else {
                    shownLevel = save.level
                    // After the first Walk: may Gogo send one note a day? (Asked once.)
                    if (r.isWalk && save.notify == 0) notifyAsk = true
                    // Study comes first; once one real Study is done, walking gets its own big lesson.
                    if (!r.isWalk) save.p.edit().putBoolean("walkReady", true).apply()
                }
            }
        }
        vn?.let { beats ->
            DialogueScreen(beats, bg) {
                vn = null
                val then = vnThen
                vnThen = null
                then?.invoke()
                scope.launch { tryCheckIn() }
            }
        }

        // ---- A Witchcraft level reached outside a check-in (a goal, a craft, a circle, a gift): its gifts, a cheer, a toast.
        LaunchedEffect(ver, recap, vn) {
            if (recap != null || vn != null) return@LaunchedEffect
            val lv = save.level
            if (lv > shownLevel && save.tutorial >= Tutorial.DONE) {
                val gifts = Game.payLevels(save)
                shownLevel = lv
                play(Anim.CELEBRATE); Sfx.play(R.raw.sfx_spell, 0.6f)
                toast = "**Witchcraft level $lv!** " + (listOf(Levels.text(lv)).filter { it.isNotEmpty() } + gifts).joinToString(" · ")
            }
        }

        // ---- A small walk: a short card, the finds pop in, no full check-in (loop fix 3).
        quickRecap?.let { q ->
            Row(Modifier.align(Alignment.TopEnd).padding(top = 64.dp, end = 64.dp).clip(RoundedCornerShape(14.dp))
                .background(HudParch.copy(alpha = 0.97f)).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("A little walk: ${"%,d".format(q.walkSteps)} steps", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(rich("**+${"%,d".format(q.points)} Ley energy** · +${q.xp} Witchcraft", HudBrown), fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                q.finds.entries.take(5).forEachIndexed { i, (id, n) ->
                    Materials.byId(id)?.let { m ->
                        PopIn(i) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Image(painterResource(m.icon), m.name, Modifier.size(36.dp))
                                if (n > 1) Text("×$n", color = HudBrown, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // ---- Gogo's or Pouic's bubble: her line, and the snacks to give.
        gift?.let { (who, at) ->
            val snacks = Recipes.all.filter { it.kind == RecipeKind.SNACK && save.snacks(it.id) > 0 }
            val line = if (who == "gogo") giftLine else null
            if (line != null || snacks.isNotEmpty()) {
                val d = LocalDensity.current
                Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { gift = null })
                Column(Modifier.offset { IntOffset((at.x - with(d) { 130.dp.toPx() }).toInt().coerceAtLeast(8), (at.y - with(d) { (if (snacks.isEmpty()) 64.dp else 110.dp).toPx() }).toInt().coerceAtLeast(8)) }
                    .widthIn(max = 260.dp).clip(RoundedCornerShape(16.dp)).background(HudParch.copy(alpha = 0.97f))
                    .border(2.dp, HudGoldLine, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    line?.let { Text(rich(it, HudBrown), fontSize = 15.sp, textAlign = TextAlign.Center) }
                    if (snacks.isNotEmpty()) {
                        Text(if (who == "gogo") "Give Gogo a snack:" else "Give Pouic a snack:", color = HudBrown.copy(alpha = 0.75f), fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            snacks.forEach { r ->
                                HudButton("×${save.snacks(r.id)}", icon = { Image(painterResource(r.icon), r.name, it) }) {
                                    Game.give(save, r.id, who)?.let { toast = it }
                                    if (who == "pouic") { otterAnim = Anim.POUIC_EAT; otterT0 = t } else play(Anim.CHEER)
                                    Sfx.play(R.raw.sfx_found, 0.6f); gift = null; changed()
                                }
                            }
                        }
                    }
                }
            } else gift = null
        }

        // ---- After the first Walk, once: Gogo's daily note.
        if (notifyAsk && recap == null && vn == null) ConfirmScroll("Can Gogo send you a note when she's back from a walk?",
            "One short note a day at most. You can turn it off in Settings.", yes = "Yes please", no = "No thanks",
            onYes = {
                notifyAsk = false
                if (Build.VERSION.SDK_INT >= 33 && !Notify.allowed(ctx)) notifyLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else { save.notify = 1; Notify.schedule(ctx) }
            }, onNo = { notifyAsk = false; save.notify = 2 })

        toast?.let {
            Text(rich(it, HudBrown), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 64.dp, end = 72.dp).widthIn(max = 340.dp).clip(RoundedCornerShape(14.dp))
                    .clickable { toast = null }
                    .background(HudParch.copy(alpha = 0.97f)).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 6.dp))
        }

        // ---- The rune mini-game covers everything (HUD included) while it is open; when the line closes, the circle wakes.
        if (runeGame) RuneGame(place, onClose = { runeGame = false }, onComplete = { runeGame = false; placeCrystals() })
    }
    }
}

/** How long a short hint stays: 1 s per 15 characters of text (bold marks not counted), 4 s at least. */
fun readMs(text: String): Long = maxOf(4_000L, text.replace("**", "").length * 1_000L / 15)
