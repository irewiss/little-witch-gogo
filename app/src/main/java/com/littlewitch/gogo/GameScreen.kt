package com.littlewitch.gogo

import android.Manifest
import android.app.Activity
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
/** During a Study session the screen dims after this long without a touch. */
private const val STUDY_DIM_MS = 20_000L
/** During a Study session the phone may turn the screen off after this long without a touch (Raphael, 2026-12-14). */
private const val STUDY_SLEEP_MS = 5 * 60_000L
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
    val save = remember { Save(ctx) }
    LaunchedEffect(Unit) { Sfx.init(ctx) }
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
    var toast by remember { mutableStateOf<String?>(null) }
    /** A place that just opened: the window offers to go there (Raphael, 2026-12-14). */
    var goTo by remember { mutableStateOf<Place?>(null) }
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
    LaunchedEffect(toast) { if (toast != null) { delay(3_500); toast = null } }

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
        recap = Game.checkIn(ctx, save, tutorial = tut < Tutorial.DONE)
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
        if (checkIn) tryCheckIn()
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
                if (study.state == Study.State.DONE) tryCheckIn()
                break
            }
            if (study.state == Study.State.DONE) { play(Anim.CHEER); tryCheckIn(); break }
        }
    }
    // Keep the screen awake during a session; dim it when nobody touches it.
    var dim by remember { mutableStateOf(false) }
    LaunchedEffect(studying, resumed) {
        dim = false
        while (studying && resumed) {
            delay(1_000)
            dim = Touch.idleMs() > STUDY_DIM_MS
            // After 5 minutes without a touch the phone may turn the screen off; the session keeps going.
            if (Touch.idleMs() > STUDY_SLEEP_MS) activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    LaunchedEffect(dim) {
        activity.window.attributes = activity.window.attributes.apply {
            screenBrightness = if (dim) 0.03f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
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
    var runeProg by remember(place.id) { mutableIntStateOf(0) }
    var finger by remember { mutableStateOf<Offset?>(null) }
    var tracing by remember { mutableStateOf(false) }
    val view = LocalView.current
    val density = LocalDensity.current
    /** Scenes stay dusty until their circle wakes; then the dust blows away (placeholder until the dusty paintings). */
    val dustTarget = if (sceneDef != null && !save.circleDone(place.id)) 1f else 0f
    val dustAnim = remember(place.id) { Animatable(dustTarget) }  // a new place starts as it is, no fade in
    LaunchedEffect(place.id, dustTarget) { dustAnim.animateTo(dustTarget, tween(2400)) }
    val dustA = dustAnim.value

    // ---- Gogo studies by herself after 15 s without a touch (Raphael, 2026-12-15), with a countdown from 10.
    // Never while something else is going on: a window, the map, the menu, decorating, drawing runes, a Study.
    val autoOk = resumed && recap == null && vn == null && panel.isEmpty() && notice == null && goTo == null && !decorate &&
        !menuOpen && !tracing && study.state == Study.State.NONE &&
        (save.tutorial == Tutorial.STUDY || save.tutorial == Tutorial.STUDY2 || save.tutorial >= Tutorial.DONE)
    val autoOkNow by rememberUpdatedState(autoOk)
    var countdown by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(250)
            val idle = Touch.idleMs()
            if (!autoOkNow || idle < 5_000L) { countdown = 0; continue }
            if (idle < Study.AUTO_AFTER_MS) { countdown = ((Study.AUTO_AFTER_MS - idle + 999) / 1000).toInt(); continue }
            countdown = 0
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

    /** Every move between places plays the teleport: she casts and vanishes (frames 1-18),
     *  the place changes, then she arrives (frames 19-24). */
    var teleporting by remember { mutableStateOf(false) }
    fun teleport(p: Place) {
        if (teleporting) return
        if (p.id == place.id) { panel = ""; return }
        val fromLoc = World.locOf(place)?.id
        searching = false; decorate = false; panel = ""; stand = null
        teleporting = true
        Sfx.play(R.raw.sfx_whoosh)
        play(Anim.TELEPORTING) { teleporting = false }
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
        play(Anim.CIRCLE_SPELL) {
            save.setCircleDone(sd.place.id)
            save.setFound(sd.place.id, 0)
            save.xp = save.xp + 100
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

    /** A touch at [o] on the next rune joins it; the last one wakes the circle. */
    fun runeAt(layout: SceneLayout, o: Offset): Boolean {
        val i = Runes.next(place, runeProg) ?: return false
        val snap = with(density) { 44.dp.toPx() }
        if (!Runes.hits(layout, place, i, o, snap, dustA)) return false
        runeProg++
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        Sfx.play(R.raw.sfx_found, 0.5f)
        if (Runes.done(place, runeProg)) { tracing = false; finger = null; view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); placeCrystals() }
        return true
    }

    fun tapScene(layout: SceneLayout, o: Offset) {
        val ix = layout.ix(o.x); val iy = layout.iy(o.y)
        // Gogo's study desk: a timed Study (the commitment mode).
        if (!decorate && study.state == Study.State.NONE) place.slots.firstOrNull { save.placed(it.id) == "study_desk" }?.let { s ->
            if (kotlin.math.abs(ix - s.at.x) < s.h * 1.0f && iy in (s.at.y - s.h)..(s.at.y + s.h * 0.1f)) { panel = "study"; return }
        }
        if (placing && runeAt(layout, o)) return
        if (decorate) {
            place.slots.filter { Game.slotOpen(save, it) && (save.tutorial >= Tutorial.DONE || it.id == "mantel") }.forEach { s ->
                if (kotlin.math.hypot(ix - s.at.x, iy - (s.at.y - s.h / 2)) < maxOf(s.h * 0.7f, place.height * 0.06f)) { panel = "slot:${s.id}"; return }
            }
        }
        // Gogo herself.
        val a = shown?.first ?: anim
        if ((deskStand()?.let { layout.withFeet(it) } ?: layout).spriteRect(a).contains(o) && a.pokeable) { Sfx.play(R.raw.sfx_tap); play(if (Math.random() < 0.3) Anim.WAVE else Anim.TAP) }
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
        val runeNow by rememberUpdatedState<(Offset) -> Boolean>({ o -> runeAt(layoutNow, o) })
        val placingNow by rememberUpdatedState(placing)
        val tod = remember(resumes) { timeOfDayNow() }

        // ---- The Scene.
        val b = bg
        if (b != null) Canvas(Modifier.fillMaxSize()
            .pointerInput(place.id, screen) {
                // A drag that starts on the next rune of a charged circle draws; any other drag pans the Scene.
                detectDragGestures(
                    onDragStart = { o -> tracing = placingNow && runeNow(o); if (tracing) finger = o },
                    onDragEnd = { tracing = false; finger = null },
                    onDragCancel = { tracing = false; finger = null },
                ) { change, amount ->
                    if (tracing) { finger = change.position; runeNow(change.position) }
                    else panX = (panX - amount.x / layoutNow.scale).coerceIn(0f, layoutNow.maxPan)
                }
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
            drawScene(gogoLayout, b, tod, frame, sh?.first, t, companion = if (save.pouic) otterFrame else null,
                companionAnim = os?.first, companionX = otterX - (gogoLayout.place.gogoFeet.x - place.gogoFeet.x), circleLit = if (placing) 0.5f + 0.5f * sin(t * 3f) else 0f, dusty = bgDusty, dustyA = dustA,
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
                    if (placing) drawRunes(layout, place, runeProg, finger, t, dustA)
                }
            })
        }

        // ---- Faint arrows at the edges of a wide Scene: it can be swiped (Raphael, 2026-12-15).
        if (bg != null && layout.maxPan > 1f && recap == null && vn == null && panel.isEmpty() && !dim && !tracing) {
            val a = 0.12f + 0.22f * (0.5f + 0.5f * sin(t * 1.6f))
            if (panX > 4f) Text("‹", color = HudCream.copy(alpha = a), fontSize = 64.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp))
            if (panX < layout.maxPan - 4f) Text("›", color = HudCream.copy(alpha = a), fontSize = 64.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))
        }

        // ---- HUD (fades; hidden while searching).
        val tut = save.tutorial
        val free = recap == null && vn == null && panel.isEmpty() && notice == null && goTo == null
        if (free && !searching && !dim) Box(Modifier.fillMaxSize().alpha(if (tut < Tutorial.DONE && !studying) 1f else if (studying) maxOf(hudAlpha, 0.0f) else maxOf(hudAlpha, 0.25f))) {
            if (tut >= Tutorial.DONE) {
                // The menu: a column of cream medallions on the right (the beige UI Raphael prefers).
                val goals = Goals.list(ctx, save)
                HudButton("Gogo's To-Go List!", Modifier.align(Alignment.TopStart).padding(10.dp), big = true, dot = goals.any { it.done(ctx, save) },
                    glow = goals.any { it.done(ctx, save) } || save.listSig(goals) != save.listSeen) { panel = "list" }
                // The menu hides in a parchment roll peeking from the right edge; a tap unrolls it (Raphael, 2026-12-15).
                // It glows until it has been opened once (first-press rule).
                if (!menuOpen) MenuTab(Modifier.align(Alignment.TopEnd).padding(top = 8.dp), glow = !save.p.getBoolean("menuSeen", false)) {
                    menuOpen = true; save.p.edit().putBoolean("menuSeen", true).apply()
                }
                if (menuOpen) Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { menuOpen = false })
                AnimatedVisibility(menuOpen, Modifier.align(Alignment.TopEnd).padding(top = 4.dp),
                    enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(), exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut()) {
                    MenuRoll {
                        Medallion(R.drawable.ui_ic_progress, "Map", size = 52.dp) { menuOpen = false; panel = "map" }
                        Medallion(R.drawable.ui_ic_craft, "Make", size = 52.dp) { menuOpen = false; panel = "craft" }
                        Medallion(R.drawable.ui_ic_book_open, "Decorate", size = 52.dp) { menuOpen = false; decorate = true }
                        Medallion(R.drawable.ui_ic_bag, "Album", size = 52.dp) { menuOpen = false; panel = "album" }
                        Medallion(R.drawable.ui_ic_grimoire, "Journal", size = 52.dp) { menuOpen = false; panel = "journal" }
                        Medallion(R.drawable.ui_ic_settings, "Settings", size = 52.dp) { menuOpen = false; panel = "settings" }
                    }
                }
            }
            // Witchcraft level, centred between the big To-Go List button and the menu column.
            if (tut > Tutorial.STUDY) Column(Modifier.align(Alignment.TopCenter).padding(start = 260.dp, end = 70.dp, top = 10.dp).width(200.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val lv = save.level
                Text("${place.name} · Witchcraft $lv", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(HudParch.copy(alpha = 0.95f))
                        .border(1.5.dp, HudGoldLine, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 2.dp))
                GoldBar((save.xp - World.xpFor(lv)).toFloat() / (World.xpFor(lv + 1) - World.xpFor(lv)), BarColor.LILAC, Modifier.padding(top = 3.dp), height = 7.dp)
            }
            // Walk / Study, bottom right.
            if (study.state == Study.State.NONE) Row(Modifier.align(Alignment.BottomEnd).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // No Walk button: steps always count. A small step counter glows when a walk is waiting;
                // tapping it shows the walk (Raphael, 2026-12-14).
                if (tut >= Tutorial.DONE) {
                    val waiting = Steps.pending(ctx) >= Game.WALK_MIN
                    // Short labels: this row must end left of the Ley bar (layout rule, 2026-12-15).
                    HudButton("👣 ${"%,d".format(Steps.today(ctx))}" + (if (waiting) " ›" else ""),
                        Modifier.align(Alignment.CenterVertically), glow = waiting) { panel = "walk" }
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
            if (decorate && tut >= Tutorial.DONE) HudButton("Done decorating", Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)) { decorate = false }
        }

        // Ley energy, bottom left: always in view (never fades), and it fills live while Gogo studies (Raphael, 2026-12-14).
        if (tut >= Tutorial.STUDY && recap == null && vn == null && !searching && !decorate && !dim && !panel.startsWith("map")) {
            val rate = if (save.studyEqual) World.POINTS_PER_STUDY_MIN_EQUAL else World.POINTS_PER_STUDY_MIN
            val live = (if (study.state != Study.State.NONE) study.elapsedMs * rate * (if (save.isDayOne()) World.DAY_ONE_MULT else 1L) / 60_000L else 0L) +
                (if (tut >= Tutorial.DONE) Steps.pending(ctx) else 0L)
            val nx = World.next(save.points)
            Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).width(320.dp).clip(RoundedCornerShape(12.dp))
                .background(HudParch.copy(alpha = 0.96f)).border(2.dp, HudGoldLine, RoundedCornerShape(12.dp))
                .clickable(enabled = tut >= Tutorial.DONE || tut == Tutorial.STUDY && !studying) { panel = "map" }
                .padding(horizontal = 10.dp, vertical = 5.dp)) {
                Text(if (nx != null) "Ley energy → ${nx.name}" else "Ley energy: the ley lines are complete", color = HudBrown,
                    fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                GoldBar(World.leyFrac(save.points + live), BarColor.TEAL, height = 10.dp)
                Text("Tap to see the ley lines ›", color = CallInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (live > 0) Text("+${"%,d".format(live)} waiting for Gogo's story", color = CallInk, fontFamily = Cormorant,
                    fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        // ---- The Study session.
        if (studying && recap == null && study.auto) {
            val m = study.elapsedMs / 60_000L; val sec = (study.elapsedMs / 1000) % 60
            val next = Study.AUTO_MILESTONES.firstOrNull { it > m }
            Text(rich("Reading · %d:%02d".format(m, sec) + (next?.let { " · **${it - m} min** to the next sticker" } ?: "")), fontFamily = Cormorant,
                fontWeight = FontWeight.Bold, fontSize = 18.sp, color = HudBrown,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp).clip(RoundedCornerShape(14.dp))
                    .background(HudParch.copy(alpha = 0.9f)).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 5.dp))
        }
        if (countdown > 0 && recap == null) {
            Text(rich("Starting Study in **$countdown**…"), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = HudBrown,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp).clip(RoundedCornerShape(14.dp))
                    .background(HudParch.copy(alpha = 0.9f)).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 5.dp))
        }
        if (studying && recap == null && !study.auto) {
            val firstStudy = save.tutorial == Tutorial.STUDY || save.tutorial == Tutorial.STUDY2
            Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 92.dp).width(if (firstStudy) 420.dp else 320.dp).clip(RoundedCornerShape(14.dp))
                .background(HudParch.copy(alpha = 0.95f)).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (firstStudy) {
                    // Raphael, 2026-12-15: the explanation window covered this panel; it now lives inside it.
                    Body("Gogo is gathering **Ley energy**!", center = true)
                    Body(if (save.tutorial == Tutorial.STUDY) "It wakes the **magic circle**." else "It grows the **ley line** to **Mouhtsue**.", center = true)
                    Body("→ Watch the **Ley energy** bar below fill!", center = true)
                    Spacer(Modifier.height(6.dp))
                }
                val left = study.leftMs / 1000
                Text("Studying · %d:%02d".format(left / 60, left % 60), color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                GoldBar(study.frac, BarColor.AMBER, height = 9.dp)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HudButton("Pause") { Study.pause(ctx); study = Study.get(ctx) }
                    HudButton("End Study") { Study.stop(ctx); study = Study.get(ctx); tryCheckIn() }
                }
            }
        }
        if (study.state == Study.State.PAUSED && recap == null && vn == null) {
            Modal({}, width = 460.dp, height = 220.dp) {
                Title("Study paused")
                val left = study.leftMs / 1000
                Body("**%d:%02d** left. Nothing is lost!".format(left / 60, left % 60), center = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
                    ScrollButton("End Study", main = false) { Study.stop(ctx); study = Study.get(ctx); tryCheckIn() }
                    ScrollButton("Resume", main = true) { Study.resume(ctx); study = Study.get(ctx); Touch.last = SystemClock.uptimeMillis() }
                }
            }
        }

        // ---- Tutorial window (left, never over the control it points to).
        // During the tutorial Study, the explanation sits inside the Study panel (no window on top of it).
        val tutText = if ((tut == Tutorial.STUDY || tut == Tutorial.STUDY2) && studying) null else Tutorial.text(tut)
        val tutShow = tutText != null && free && !searching && !((tut == Tutorial.STUDY || tut == Tutorial.STUDY2) && study.state != Study.State.NONE && !studying) &&
            !(tut == Tutorial.RUNES && !placing)
        if (tutShow && tutText != null) {
            // LAYOUT RULE (Raphael, 2026-12-15: windows must never overlap). Tutorial windows sit in a top corner,
            // sized to their text. The bottom of the screen (Search button, magic circle, Study panel, Ley bar,
            // Study button) and the right-hand menu stay clear. The lantern's spot is on the left: that one goes right.
            val side = Alignment.TopStart
            val rows = tutText.sumOf { (it.replace("**", "").length + 37) / 38 }
            ScrollWindow(Modifier.align(side).padding(horizontal = 8.dp, vertical = 6.dp).width(460.dp)
                .height((60 + rows * 23 + tutText.size * 4).dp), padV = 16.dp) {
                tutText.forEach { Body(it); Spacer(Modifier.height(4.dp)) }
            }
        }

        // ---- Panels.
        when {
            panel == "menu" -> MenuPanel({ id -> panel = ""; if (id == "decorate") decorate = true else panel = id }) { panel = "" }
            panel.startsWith("mapIntro:") -> MapScreen(save, place, onTeleport = {}, onDestination = {},
                intro = "Your Study gathered **Ley energy**!\nIt grows the **ley line** toward **Mouhtsue**.\n→ Walk or study to open new places!",
                introFrom = panel.removePrefix("mapIntro:").toLongOrNull() ?: 0L) { panel = ""; save.p.edit().putBoolean("mapHelp", true).apply(); finishTutorial() }
            panel == "map" -> {
                LaunchedEffect(Unit) {
                    if (!save.p.getBoolean("mapHelp", false)) {
                        save.p.edit().putBoolean("mapHelp", true).apply()
                        notice = listOf(
                            "The green **ley line** grows from home toward the next place.",
                            "Your **Ley energy** makes it grow.",
                            "Walk and study to fill it!",
                            "→ When the line arrives, the place opens.",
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
                MapScreen(save, place, onTeleport = { teleport(it) },
                onDestination = { id -> save.destination = id; changed(); toast = "Walks now go to ${World.loc(id)?.name}." }) { panel = "" }
            }
            panel == "craft" -> CraftPanel(save, ver, onCraft = { r ->
                if (Game.craft(save, r)) {
                    changed()
                    if (r.kind == RecipeKind.SNACK) { panel = ""; play(Anim.BREW) { play(Anim.BREW_OK) }; toast = "${r.name} ready! Your next session gives 20% more." }
                    else toast = "Gogo will make the ${r.name} during your next Walk or Study."
                }
            }) { panel = "" }
            panel == "album" -> AlbumPanel(save) { panel = "" }
            panel == "journal" -> JournalPanel(save) { panel = "" }
            panel == "settings" -> SettingsPanel(save, onChanged = { changed() },
                onTestSteps = { Steps.addTest(ctx, save, 1_000); changed(); toast = "+1,000 test steps" },
                onFinishStudy = { Study.finishNow(ctx); study = Study.get(ctx); panel = ""; tryCheckIn() },
                onNewGame = { save.wipe(); Steps.take(ctx); Study.clear(ctx); study = Study.get(ctx); panel = ""; decorate = false; searching = false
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
                        Goals.Go.WALK -> "walk"; Goals.Go.STUDY -> if (place.slots.any { save.placed(it.id) == "study_desk" }) "study" else { toast = "Put your phone down: Gogo studies after 15 seconds."; "" }; Goals.Go.CRAFT -> "craft"; Goals.Go.MAP -> "map"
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
                    save.place(s.id, r.id); save.bump("placed"); panel = ""; changed(); play(Anim.CHEER); Sfx.play(R.raw.sfx_found)
                }) { panel = "" }
            }
        }

        // ---- Notice window.
        notice?.let { lines ->
            Modal({ notice = null }, width = 480.dp, height = 240.dp) {
                lines.forEach { Body(it, center = true, modifier = Modifier.fillMaxWidth()); Spacer(Modifier.height(4.dp)) }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { ScrollButton("OK", main = true) { notice = null } }
            }
        }

        // ---- A place just opened: tap to go there.
        goTo?.let { p ->
            Modal({ goTo = null }, width = 460.dp, height = 220.dp) {
                Body("The **${p.name.removePrefix("The ")}** is open!", center = true, size = 18, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().clickable { goTo = null; teleport(p) }, contentAlignment = Alignment.Center) {
                    Body("→ Tap to go to the **${p.name.removePrefix("The ")}**", center = true, size = 18)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ScrollButton("Stay here", main = false) { goTo = null }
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
                    panel = "mapIntro:${save.points - r.points}"
                } else if (r.levelAfter > r.levelBefore) toast = "Witchcraft level ${r.levelAfter}: new recipes and decoration spots!"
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

        // ---- Dim screen during Study.
        if (dim && studying) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.88f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    Touch.last = SystemClock.uptimeMillis(); dim = false
                }, contentAlignment = Alignment.Center) {
                val left = study.leftMs / 1000
                Text("Gogo is studying · %d:%02d left · tap to wake the screen".format(left / 60, left % 60),
                    color = Color.White.copy(alpha = 0.4f), fontSize = 15.sp)
            }
        }

        toast?.let {
            Text(rich(it, HudBrown), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 64.dp, end = 72.dp).widthIn(max = 340.dp).clip(RoundedCornerShape(14.dp))
                    .background(HudParch.copy(alpha = 0.97f)).border(2.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 6.dp))
        }
    }
    }
}
