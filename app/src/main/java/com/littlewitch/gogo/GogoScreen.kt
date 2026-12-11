package com.littlewitch.gogo

import kotlin.math.roundToInt
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.mutableStateListOf
import android.Manifest
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Density
import android.net.Uri
import androidx.health.connect.client.PermissionController
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Plum = Color(0xFF2A1B3D)
private val Gold = Color(0xFFF2C46D)
private val Mint = Color(0xFF7FE0B5)
private val Ink = Color(0xFF2B2233)
private val Paper = Color(0xFFFFF8EC)
private val Lilac = Color(0xFFC9A7FF)

private val shadowStyle = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(0f, 2f), 6f))

/** What the debug menu can force. */
enum class Force(val label: String) { AUTO("Auto"), IDLE("Idle"), WRITE("Writing"), READING("Writing (old)"), RESEARCH_THINK("Research idea (old)"),
    PURIFY("Purify"), SLEEPING("Sleeping"), STRETCHING("Stretching"),
    BREW("Brewing a potion"), BREW_OK("Potion OK"), BREW_FAIL("Potion fails"),
    CRAFT("Crafting"), CRAFT_OK("Craft OK"), CRAFT_FAIL("Craft fails"), BOOK_SPELL("Book spell"), CIRCLE_SPELL("Spell circle"),
    CAST_SPELL("Casting a spell"), CHEER("Cheer"), SWEEP("Sweeping"), TRIP("Trip and fall"), RUN("Run (unused)"), HOP_RUN("Hop-run (puddle jump)"),
    FLOAT("Float"), EATING("Tea"), TEA2("Tea (second)"), SLEEP_LIE("Sleeping, lying"), DIG("Digging"),
    TREASURE("Treasure"), DISCOVERY("Discovery"), CELEBRATE("Level up"), CHEST("Chest"), JUMP_RIGHT("Puddle jump (old)"), EXPLORING("Out exploring") }

/** Either of her two sleeping sheets. */
private val Anim?.asleep: Boolean get() = this == Anim.SLEEPING || this == Anim.SLEEP_LIE

/** She sleeps curled up or lying on her arms, switching every 20 minutes (Raphael's sheet 6, 2026-12-09). */
private fun sleepAnim(): Anim = if ((System.currentTimeMillis() / 1_200_000L) % 2L == 0L) Anim.SLEEPING else Anim.SLEEP_LIE

private val BREW_RESULTS = setOf(Anim.BREW_OK, Anim.BREW_FAIL, Anim.CRAFT_OK, Anim.CRAFT_FAIL)

private const val STEP_GOAL = 5000L
/** Teleport frames up to her vanishing; the rest is her arrival. */
private const val TELEPORT_GONE = 18
/** Away this long, she waves hello when you open the game (Raphael, 2026-12-11). */
private const val GREET_AWAY_MS = 10 * 60_000L
private const val POUIC_LAG = 55
/** Indoors Pouic stays this far to Gogo's left (image pixels), facing her. */
private const val POUIC_HOME_DX = -250f
private const val PHONE_GOAL_MIN = 120L
/** Steps on a Trail before she reaches an open Location (map doc). */
private const val TRAIL_STEPS = 300L

@Composable
fun GogoScreen(resumeCount: Int, isResumed: Boolean = true, titleUp: Boolean = false, startForce: Force = Force.AUTO, startSettings: Boolean = false, startPanel: String? = null) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var place by remember { mutableStateOf(Atlas.lastScene(ctx) ?: Places.ATELIER) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var flip by remember { mutableStateOf(false) }
    val prefs = remember { ctx.getSharedPreferences("gogo_ui", Context.MODE_PRIVATE) }

    // ---- assets
    var bgs by remember { mutableStateOf<Map<Place, ImageBitmap>>(emptyMap()) }
    /** The Tea Garden painting is a blend that follows Chapter 1; this is the stage it was drawn at. */
    var gardenShown by remember { mutableIntStateOf(-1) }
    fun loadBg(c: Context, p: Place): ImageBitmap =
        if (p == Places.TEA_GARDEN) gardenStage(c).let { st -> gardenShown = st; loadGardenBitmap(c, st / 20f) }
        else loadAssetBitmap(c, p.asset)
    var loaded by remember { mutableStateOf(false) }
    var trailArt by remember { mutableStateOf<TrailArt?>(null) }
    var trailSpec by remember { mutableStateOf(Trails.MOUHTSUE) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            Sound.init(ctx)
            // Only the current place is kept in memory; the next one loads during the teleport.
            bgs = mapOf(place to loadBg(ctx, place))
            SpriteBank.loadAll(ctx)
        }
        loaded = true
    }
    suspend fun ensureBg(p: Place) {
        if (p == Places.TRAIL && trailArt?.name != trailSpec.name) {
            val spec = trailSpec
            trailArt = null
            trailArt = withContext(Dispatchers.IO) { loadTrailArt(ctx, spec) }
        }
        if (p in bgs && !(p == Places.TEA_GARDEN && gardenShown != gardenStage(ctx))) return
        val bmp = withContext(Dispatchers.IO) { loadBg(ctx, p) }
        bgs = (bgs.filterKeys { it == place } + (p to bmp))
    }
    LaunchedEffect(place) { withContext(Dispatchers.IO) { Atlas.setScene(ctx, place) } }
    var muted by remember { mutableStateOf(Sound.muted) }
    var onSilent by remember { mutableStateOf(prefs.getBoolean("playOnSilent", false)) }
    /** "Interface size" setting: Small 0.72, Medium 0.85 (default), Large 1.0. */
    var uiScale by remember { mutableFloatStateOf(prefs.getFloat("uiScale", 0.85f)) }
    // Backgrounded (home button, screen off, another app on top): Gogo's scenes, finds and lines wait for you instead
    // of playing to an empty room, and the phone isn't kept busy. Each loop below waits here until you're back.
    val resumedNow by rememberUpdatedState(isResumed)
    suspend fun awaitForeground() { if (!resumedNow) snapshotFlow { resumedNow }.first { it } }
    // Ambience follows the place, and stops while the app is in the background.
    LaunchedEffect(place, isResumed, loaded) {
        Sound.foreground = isResumed
        if (!loaded) return@LaunchedEffect
        ensureBg(place)
        muted = Sound.muted
        if (isResumed) {
            Sound.ambience(place.ambience)
            Sound.resumeAmbience()
        } else {
            Sound.pauseAmbience()
        }
    }

    // ---- signals
    var snap by remember { mutableStateOf<Snapshot?>(null) }
    var entries by remember { mutableStateOf(GogoLog.entries(ctx)) }
    var charging by remember { mutableStateOf(Signals.isCharging(ctx)) }
    var stepPerm by remember { mutableStateOf(Signals.hasStepPermission(ctx)) }
    var usagePerm by remember { mutableStateOf(Signals.hasUsageAccess(ctx)) }
    var healthStatus by remember { mutableStateOf(Health.Status.NOT_GRANTED) }
    var liveCounter by remember { mutableLongStateOf(-1L) }
    var lastStepAt by remember { mutableLongStateOf(0L) }
    // Steps seen in the last 30 s, from the step counter and from the step detector (some phones only send one of them live).
    val counterSteps = remember { ArrayDeque<Pair<Long, Long>>() }
    val detectorSteps = remember { ArrayDeque<Long>() }
    var stepEvents by remember { mutableIntStateOf(0) }
    // Strong jolts in the last second: three of them make a shake (Explore, once her legs are tired).
    val shakePeaks = remember { ArrayDeque<Long>() }
    var lastShakeAt by remember { mutableLongStateOf(0L) }
    var shakeCount by remember { mutableIntStateOf(0) }
    var shakePending by remember { mutableStateOf(false) }
    // The tutorial's last stretch to Mouhtsue (Raphael, 2026-12-11): only steps, shakes and Explore time from the moment
    // it starts count, live. Counted here, since the normal step counting is off during the tutorial.
    var legOn by remember { mutableStateOf(false) }
    var legSteps by remember { mutableLongStateOf(0L) }
    val legCount = remember { longArrayOf(0, 0, 0, 0) } // counter steps, detector steps, shakes, last shake time
    // The still map of the last stretch, over everything; Back hides it until the next shake.
    var journeyOn by remember { mutableStateOf(false) }
    var journeyClosed by remember { mutableStateOf(false) }
    var journeyArrived by remember { mutableStateOf(false) }
    var walking by remember { mutableStateOf(false) }

    // ---- Focus / Explore switch (Raphael, 2026-12-07)
    var mode by remember { mutableStateOf(GogoLog.mode(ctx)) }
    var idleToday by remember { mutableLongStateOf(GogoLog.idleStepsToday(ctx)) }
    var idleCap by remember { mutableLongStateOf(GogoLog.idleCapToday(ctx)) }
    // A delegated state, not a plain val: the director, the 5 s loop and the sensor listener are long-lived lambdas,
    // and a plain val would keep the value it had when they started (build 89: shake did nothing, she never went home).
    val idleCapped by remember { derivedStateOf { idleToday >= idleCap } }
    /**
     * Real walking switched Explore on by itself (Raphael, 2026-12-08: no prompt, in every app state).
     * When that walk is over she goes back to Focus, and the brew bubbles again.
     */
    var autoExplore by remember { mutableStateOf(prefs.getBoolean("autoExplore", false)) }
    fun setAutoExplore(on: Boolean) { autoExplore = on; prefs.edit().putBoolean("autoExplore", on).apply() }
    /**
     * A short note at the top of the screen, over any open window (her bubble is hidden behind windows).
     * [second] true: show it even with no window open (the "press Back again" hint).
     */
    var banner by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var bannerId by remember { mutableIntStateOf(0) }
    fun showBanner(text: String, always: Boolean = false) { banner = text to always; bannerId++ }
    // Once per launch, say why the game is quiet: a silent game with no reason given looks broken (Raphael, 2026-12-10,
    // build 125: "we do not have any audio anymore").
    var quietTold by remember { mutableStateOf(false) }
    LaunchedEffect(loaded, isResumed, titleUp) {
        if (!loaded || !isResumed || titleUp || quietTold) return@LaunchedEffect
        delay(1_500)
        quietTold = true
        when {
            Sound.muted -> showBanner("Sound is off. Turn it on in Settings.", always = true)
            Sound.silenced() -> showBanner("Your phone is on silent or vibrate, so Gogo is quiet. Settings: When the phone is on silent, Play.", always = true)
        }
    }

    /** The "felt your steps" line waits until the Trail's destination is known. */
    var autoLinePending by remember { mutableStateOf(false) }
    fun autoSwitchToExplore() {
        // Not during the tutorial: the player picks the mode each step asks for.
        if (mode != Mode.FOCUS || Tutorial.paused(ctx)) return
        mode = Mode.EXPLORE
        GogoLog.setMode(ctx, Mode.EXPLORE)
        setAutoExplore(true)
        autoLinePending = true
        showBanner("Felt your steps: Explore is on")
    }
    /** She uses a brew from the shelf: a sip or a bite, even if it wakes her from a nap. */
    var drinkPending by remember { mutableStateOf(false) }
    /** Which tea she drinks: each recipe always plays the same one of the two tea sheets. */
    var drinkAnim by remember { mutableStateOf(Anim.EATING) }
    /** Tapped while napping: she stirs, mumbles, and sleeps on. */
    var stirPending by remember { mutableStateOf(false) }
    /** When the current nap on the charger began (0 when not napping). */
    var napSince by remember { mutableLongStateOf(0L) }
    /** A new Location (or Hidden Scene) just opened: a card offers to show it on the map. */
    var newPlace by remember { mutableStateOf<Pair<Location, String>?>(null) }
    var mapFocus by remember { mutableStateOf<Location?>(null) }
    /** First time Explore is picked without the step permission: ask once. */
    var askStepsForExplore by remember { mutableStateOf(false) }
    /** Back pressed once on the main screen: a second press within 2.5 s leaves. */
    var backArmedAt by remember { mutableLongStateOf(0L) }
    /** Brew tapped: she leaves her nap (or whatever she does) and tends it for a few loops. */
    var brewWake by remember { mutableStateOf(false) }

    // ---- walks on the world map (map doc, 2026-12-05)
    /** Out on a walk: on a Trail, or in a Scene she walked to. Ends when she goes back after you stop. */
    var outing by remember { mutableStateOf(false) }
    /** Where the Trail leads, and whether that Location is still in the fog. */
    var trailTo by remember { mutableStateOf<Location?>(null) }
    var trailExploring by remember { mutableStateOf(false) }
    var trailDir by remember { mutableFloatStateOf(1f) }
    /** She already tripped on this Trail (once per Trail at most). */
    var tripped by remember { mutableStateOf(false) }
    var trailScroll by remember { mutableFloatStateOf(0f) }
    var trailStartSteps by remember { mutableLongStateOf(0L) }
    /** A puddle on the Trail, in ground coordinates (it scrolls with the path), or null. */
    var puddleAt by remember { mutableStateOf<Float?>(null) }
    /** The Location she is in (or set off from). */
    var here by remember { mutableStateOf(Atlas.locationOf(place) ?: Atlas.HOME) }
    // The first session (scene-unlock loop, 2026-12-09): old saves skip it; Scenes lock for new games.
    remember { Tutorial.migrate(ctx); 0 }
    /** Explore searching this Scene for the red crystal that blocks the next one, and how far it has got. */
    var searchAt by remember { mutableStateOf<Place?>(null) }
    var searchFrac by remember { mutableFloatStateOf(0f) }
    /** "Explore the area" found nothing left in this Location: the hint about Trails is due (Raphael, 2026-12-11). */
    var areaEmpty by remember { mutableStateOf<Location?>(null) }
    /** The question "Explore the area, or go on a Trail?" is on screen. */
    var roamAsk by remember { mutableStateOf(false) }
    /** "Choose Gogo's next Ley Line" is on screen; and whether it was already offered since the app came up. */
    var lineAsk by remember { mutableStateOf(false) }
    var lineOffered by remember { mutableStateOf(false) }
    /** Focus was pressed on a Trail: once she is home, a one-time window says Focus brings her home. */
    var focusHomeDue by remember { mutableStateOf(false) }
    /** No touch for a minute with the game on screen: research counts 25% more (Raphael, 2026-12-11). */
    var undisturbed by remember { mutableStateOf(false) }
    /** The tutorial's first Focus: one red crystal purified at once. */
    var purifyPending by remember { mutableStateOf(false) }
    /** The Turquoise Infusion was drunk (the lesson after the tutorial): its purification plays, and the Grove heals. */
    var infusePending by remember { mutableStateOf(false) }
    /** The tutorial's purification on screen: how far it has got, or null. */
    var tutPurify by remember { mutableStateOf<Float?>(null) }
    var tutTick by remember { mutableIntStateOf(0) }
    /** When she set off on the Trail she is on (for the first Trail's story beat). */
    var trailSince by remember { mutableLongStateOf(0L) }
    // The Mending Circle (2026-12-09): the ash on this Scene, its painting, and how far it is cleared.
    var mendTick by remember { mutableIntStateOf(0) }
    var mendOpen by remember { mutableStateOf(false) }
    var mendPending by remember { mutableStateOf(false) }
    var ashArt by remember { mutableStateOf<Pair<Place, ImageBitmap?>?>(null) }
    val ashReach = remember(place) { Animatable(Mend.clearReach(Mend.stage(ctx, place)) ?: 8f) }
    LaunchedEffect(place) { ashArt = place to withContext(Dispatchers.IO) { Mend.loadAshArt(ctx, place) } }
    LaunchedEffect(place, mendTick) { ashReach.animateTo(Mend.clearReach(Mend.stage(ctx, place)) ?: 8f, tween(2_600)) }
    var showMap by remember { mutableStateOf(startPanel == "map") }
    /** A Scene picked on the Map, waiting for the director. */
    var mapTeleport by remember { mutableStateOf<Place?>(null) }
    /** A Scene tapped on the Map while she walks a Trail: the player confirms before the walk stops (Raphael, 2026-12-11). */
    var trailTeleAsk by remember { mutableStateOf<Place?>(null) }
    /** Confirmed: the director ends the walk now and teleports her to [mapTeleport]. */
    var trailStop by remember { mutableStateOf(false) }
    /** Teleported off a Trail: she stays in that Scene until your next walk, or until you touch the switch. */
    var stayPut by remember { mutableStateOf(false) }
    /** The app opened after a walk: show her on the Trail before she heads back. */
    var returnAfterWalk by remember { mutableStateOf(false) }
    var atlasTick by remember { mutableIntStateOf(0) }

    // ---- presentation state
    var force by remember { mutableStateOf(startForce) }
    var forceTod by remember { mutableStateOf<TimeOfDay?>(null) }
    var clockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val tod = forceTod ?: timeOfDayNow()
    var anim by remember { mutableStateOf<Anim?>(null) }
    var frame by remember { mutableIntStateOf(0) }
    var bubble by remember { mutableStateOf<String?>(null) }
    var bubbleId by remember { mutableIntStateOf(0) }
    // ---- Chapter 1 (2026-12-09): story beats play as narration screens, then Gogo's bubbles one after another.
    /** Bumped when the story moves, so the Grimoire, the garden and the talk player look again. */
    var storyTick by remember { mutableIntStateOf(0) }
    /** The narration screen on show, or the story bubble on show (they take the place of her usual bubble). */
    var narrText by remember { mutableStateOf<String?>(null) }
    var talkLine by remember { mutableStateOf<String?>(null) }
    /** Taps that move the story on. */
    var talkTap by remember { mutableIntStateOf(0) }
    /** Skip in the story window: ends the beat on show (its Journal entry keeps every line). */
    var talkSkip by remember { mutableIntStateOf(0) }
    /** The quest card, and the label it was opened from ("New quest", "Quest updated"), if any. */
    var chapterCard by remember { mutableStateOf(false) }
    var cardLabel by remember { mutableStateOf<String?>(null) }
    /** The quest tag waiting on the main screen; it opens the quest card. */
    var questTag by remember { mutableStateOf(Chapter.questNote(ctx)) }
    /** A tutorial step was done since the player last opened the quest: a dot on the Quest tab. */
    var questDot by remember { mutableStateOf(false) }
    /** The ley line bar was tapped: its window, with the steps left. */
    var leyInfo by remember { mutableStateOf(false) }
    /** The lesson on steps and ley lines: the page on screen, or null. Nothing else moves while it is up. */
    var walkPage by remember { mutableStateOf<Int?>(null) }
    /** The tutorial holds the normal game (finds, chests, level-ups, story, dots) until its reward is collected. */
    var tutPaused by remember { mutableStateOf(Tutorial.paused(ctx)) }
    /** A tutorial window waits for the player: Gogo stands still in her slow front idle. */
    var tutHold by remember { mutableStateOf(false) }
    // A tutorial window holds the game until it is read (Raphael, 2026-12-11): the step window last put up, and the
    // page it is on. It stays "unread" while another window briefly hides it, so a search or purification that
    // finishes meanwhile still waits for the player to reach the last page (Next, or Skip).
    var tutShown by remember { mutableStateOf<Tutorial.Hint?>(null) }
    var tutPage by remember { mutableStateOf<Pair<Tutorial.Hint, Int>?>(null) }
    fun tutReading(): Boolean = tutShown?.let { h ->
        (tutPage?.takeIf { it.first == h }?.second ?: 0) < tutorialPages(h).lastIndex } == true
    // A teleport on screen: no input but a tap that skips to her arrival, no tutorial finger (Raphael, 2026-12-10).
    var teleActive by remember { mutableStateOf(false) }
    var teleSkip by remember { mutableStateOf(false) }
    /** The story window: lines shown so far (text, narration?), its beat, and whether the next tap closes it. */
    var storyShown by remember { mutableStateOf<List<Pair<String, Boolean>>?>(null) }
    var storyBeat by remember { mutableStateOf<String?>(null) }
    var storyLast by remember { mutableStateOf(false) }
    /** Lines from the finished groups of the beat on the page; the quest tag already chimed for. */
    var storyDone by remember { mutableStateOf(emptyList<Pair<String, Boolean>>()) }
    var questChimed by remember { mutableStateOf<String?>(null) }
    /** Something with water happened since the last story check (a puddle jump). */
    var storyWater by remember { mutableStateOf(false) }
    // Story pages got their own "page:" keys (2026-12-09): a page already read under its beat counts as seen.
    var seenStory by remember { mutableStateOf(Seen.ids(prefs, "seenStory").let { s ->
        s + Chapter.PAGE_BEATS.filter { it.value in s }.keys.map { "page:$it" } }) }
    /** A page of the Grimoire's Story to open on (place page, journal...). */
    var storyOn by remember { mutableStateOf<String?>(null) }
    var stretchPending by remember { mutableStateOf(false) }
    var tapPending by remember { mutableStateOf(false) }
    /** Tapped: she plays her tap reaction next ([Anim.TAP]). Taps within [pokeQuietUntil] only make the tap sound. */
    var pokePending by remember { mutableStateOf(false) }
    /** Which tap reaction plays: the cape check or the wave (Raphael, 2026-12-11). */
    var pokeAnim by remember { mutableStateOf(Anim.TAP) }
    /**
     * A wave hello waits until no window is open (Raphael, 2026-12-11): the line she says while waving, then maybe a
     * check-in line after it. [greeting] is true while she waves: the tutorial window waits for her.
     */
    var greetPending by remember { mutableStateOf<List<String>?>(null) }
    /** She just teleported into a Scene: she stands and takes it in before any work starts (Raphael, 2026-12-11). */
    var arrivePending by remember { mutableStateOf(false) }
    var greeting by remember { mutableStateOf(false) }
    var greetAfter by remember { mutableStateOf<String?>(null) }
    /** No window, story, pop-up or teleport on screen: a wave can play. Set from the UI. */
    var screenCalm by remember { mutableStateOf(false) }
    var pokeQuietUntil by remember { mutableLongStateOf(0L) }
    var interrupt by remember { mutableIntStateOf(0) }
    var showLog by remember { mutableStateOf(startPanel == "log") }
    var showInventory by remember { mutableStateOf(startPanel == "inventory") }
    var showGrimoire by remember { mutableStateOf(startPanel == "grimoire") }
    var showSteps by remember { mutableStateOf(startPanel == "steps") }
    var showCraft by remember { mutableStateOf(startPanel == "craft") }
    /** The "?" beside the switch: the game manual (Manual.kt). */
    var showModes by remember { mutableStateOf(false) }
    // The manual (the "?" beside the switch): the page it opens at, and a tick when pages are read.
    var manualAt by remember { mutableStateOf<String?>(null) }
    var manualTick by remember { mutableIntStateOf(0) }
    /** Bumped when the cauldron or the shelf changes, so the Craft window redraws. */
    var craftTick by remember { mutableIntStateOf(0) }
    // What each menu held the last time it was opened, for the "new" markers.
    var seenLog by remember { mutableLongStateOf(prefs.getLong("seenLog", 0L)) }
    /** Log lines tapped while the log is open: their dots go at once, the rest when it closes. */
    var logTapped by remember { mutableStateOf(emptySet<Pair<Long, String>>()) }
    var seenItems by remember { mutableStateOf(Seen.counts(prefs, "seenItems")) }
    var seenDisc by remember { mutableStateOf(Seen.ids(prefs, "seenDisc")) }
    var seenSteps by remember { mutableStateOf(prefs.getString("seenStepsMenu", "") ?: "") }
    /** The latest discovery: shown as a card for a few seconds, and opened in the Grimoire on tap. */
    var newDiscovery by remember { mutableStateOf<Discovery?>(null) }
    var discoveryPending by remember { mutableStateOf<Discovery?>(null) }
    /** A brew just finished: which station (cauldron or table) and whether it worked, played next. */
    var brewResultPending by remember { mutableStateOf<Pair<Boolean, Boolean>?>(null) }
    /** She came back with new finds: they go into her library, next time she is free at home. */
    var libraryPending by remember { mutableStateOf(false) }
    /** Items gained and not shown yet (each with "first one ever"), and the ones in the open "Found!" pop-up. */
    var findsWaiting by remember { mutableStateOf<List<Pair<Item, Boolean>>>(emptyList()) }
    var findsShown by remember { mutableStateOf<List<Pair<Item, Boolean>>?>(null) }
    /** The "Companion unlocked!" window on show; it comes after the companion's story page. */
    var compShown by remember { mutableStateOf<Companions.Companion?>(null) }
    /** A recipe picked while exploring, waiting for "Stop exploring and craft in Focus mode?". */
    var brewAsk by remember { mutableStateOf<Recipe?>(null) }
    /** "Erase log" tapped in Settings, waiting for a yes. */
    var eraseAsk by remember { mutableStateOf(false) }
    /** A shelf brew that needs a yes before use (its effect is already running, or nothing to purify), with the question. */
    var useAsk by remember { mutableStateOf<Pair<Recipe, String>?>(null) }
    /** The item, or recipe, a link asked the Inventory or the Craft window to open on. */
    var invOn by remember { mutableStateOf<Item?>(null) }
    var craftOn by remember { mutableStateOf<Recipe?>(null) }
    /** Windows opened from another window: closing one reopens the one before (Back works the same way). */
    val prevWindows = remember { mutableStateListOf<() -> Unit>() }
    /** A brew that just finished well: a small card offers to use it. */
    var brewReady by remember { mutableStateOf<Recipe?>(null) }
    /** Settings' test tools, hidden until the Settings title is tapped 5 times. */
    var devTools by remember { mutableStateOf(prefs.getBoolean("devTools", false)) }
    var devTaps by remember { mutableIntStateOf(0) }
    /** The discovery a log line asked the Grimoire to open on. */
    var grimoireOn by remember { mutableStateOf<Discovery?>(null) }
    /** The log line being replayed in the small window. */
    var replay by remember { mutableStateOf<LogEntry?>(null) }
    /** When the level-up sparkles started, in [seconds]; negative when none. */
    var sparkleAt by remember { mutableFloatStateOf(-100f) }
    var celebratePending by remember { mutableStateOf(false) }
    var chestsPending by remember { mutableIntStateOf(GogoLog.pendingChests(ctx)) }
    // Chests opened in the Steps menu (Raphael, 2026-12-11): the red crystals of the last one (its pop-up), and
    // the red crystals of this visit (Gogo cheers with them when the menu closes).
    var chestPopup by remember { mutableStateOf<Int?>(null) }
    var chestRedsNow by remember { mutableIntStateOf(0) }
    var chestCheerReds by remember { mutableIntStateOf(0) }
    var crystals by remember { mutableStateOf(GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)) }
    var away by remember {
        mutableStateOf(
            if (startPanel != "away") null else AwaySummary( // screenshot sample
                3 * 3_600_000L + 20 * 60_000L, 2_431, 75, 1,
                listOf(Loot.items[17] to 1, Loot.items[10] to 2, Loot.items[5] to 1, Loot.items[0] to 3),
                Discoveries.all.filter { it.id == "lanternCall" || it.id == "teaMoonmint" },
                listOf("Exploration level 6", "Research level 9"), "I kept everything for you. The good stuff is on top.",
            )
        )
    }
    var appMin by remember { mutableLongStateOf(GogoLog.appMinutesToday(ctx)) }
    var showSettings by remember { mutableStateOf(startSettings) }
    var showWelcome by remember { mutableStateOf(!prefs.getBoolean("welcomed", false)) }
    var seconds by remember { mutableFloatStateOf(0f) }
    // Level-up (Raphael, 2026-12-11): the sparkles burst when the circle's light peaks (frame 5) and fade out after.
    LaunchedEffect(anim, frame) {
        if (anim == Anim.CELEBRATE && frame == 4) sparkleAt = seconds
    }

    var bubbleMs by remember { mutableLongStateOf(4_500L) }
    var holdUntil by remember { mutableLongStateOf(0L) }
    fun say(text: String, ms: Long = 4_500L, force: Boolean = false) {
        // No bubbles during the tutorial: its window covers them, and the player should read the tutorial first.
        // A wave hello is said anyway: the tutorial window waits for it.
        if (Tutorial.quiet(ctx) && !force) return
        bubble = text
        bubbleMs = ms
        bubbleId++
    }
    /** A check-in line stays up longer and is not talked over by small remarks. */
    fun sayCheckIn(text: String) {
        say(text, 8_000L)
        holdUntil = System.currentTimeMillis() + 8_000L
    }

    /** About 8 seconds of walking (10 steps in the last 30 s) sends Gogo out. */
    fun checkWalking(now: Long) {
        while (counterSteps.isNotEmpty() && now - counterSteps.first().first > 30_000) counterSteps.removeFirst()
        while (detectorSteps.isNotEmpty() && now - detectorSteps.first() > 30_000) detectorSteps.removeFirst()
        val fromCounter = counterSteps.sumOf { it.second }
        val gained = maxOf(fromCounter, detectorSteps.size.toLong())
        if (!walking && gained >= 10 && now - lastStepAt < 10_000) {
            walking = true
            stayPut = false
            autoSwitchToExplore()
            interrupt++
        }
    }
    fun onCounter(now: Long, v: Long) {
        if (legOn && liveCounter >= 0 && v > liveCounter) legCount[0] += v - liveCounter
        if (liveCounter >= 0 && v > liveCounter) {
            lastStepAt = now
            counterSteps.addLast(now to (v - liveCounter))
        }
        if (v >= liveCounter) liveCounter = v
        checkWalking(now)
    }
    /**
     * Shake: three strong jolts within 1.2 s. Walking is read from the step detector only;
     * the accelerometer is just for this. A shake teleports her once her Explore legs are tired.
     */
    fun onAccel(now: Long, x: Float, y: Float, z: Float) {
        val dev = kotlin.math.abs(kotlin.math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH)
        if (dev < 13f) return
        if (shakePeaks.isEmpty() || now - shakePeaks.last() > 120) shakePeaks.addLast(now)
        while (shakePeaks.isNotEmpty() && now - shakePeaks.first() > 1_200) shakePeaks.removeFirst()
        // The last stretch: a generous shake, two jolts, about one a second, each worth a few steps.
        if (legOn) {
            if (shakePeaks.size >= 2 && now - legCount[3] > 700) {
                legCount[3] = now; legCount[2]++; shakePeaks.clear()
                Sound.play(Sound.Sfx.CLICK)
            }
            return
        }
        if (shakePeaks.size >= 3 && now - lastShakeAt > 4_000) {
            lastShakeAt = now
            shakePeaks.clear()
            shakeCount++
            if (mode == Mode.EXPLORE && idleCapped && !outing && !walking) { shakePending = true; interrupt++ }
        }
    }
    fun onDetectorStep(now: Long) {
        if (legOn) legCount[1]++
        lastStepAt = now
        detectorSteps.addLast(now)
        checkWalking(now)
    }

    var pouic by remember { mutableStateOf(GogoLog.hasPouic(ctx)) }
    // Pouic follows Gogo's path outdoors, POUIC_LAG walk frames behind her (far enough to clear her cape).
    var pouicX by remember { mutableFloatStateOf(0f) }
    var pouicFrame by remember { mutableIntStateOf(0) }
    var pouicRight by remember { mutableStateOf(true) }
    val pouicTrail = remember { ArrayDeque<Float>() }
    var pouicHomeFrame by remember { mutableIntStateOf(0) }
    /** What Pouic does at home when he isn't asleep: sits, or now and then eats a fish or pounces. */
    var pouicHomeAnim by remember { mutableStateOf(Anim.POUIC_IDLE) }
    /** Pouic's last look around, so the next one is a different one. */
    var lastPouicLook by remember { mutableStateOf<Anim?>(null) }
    /** Pouic's last dance, so the two dances take turns. */
    var lastPouicDance by remember { mutableStateOf<Anim?>(null) }
    /** Frame of the dream cloud over sleeping Gogo, or -1 when there is none. */
    var cloudFrame by remember { mutableIntStateOf(-1) }
    fun pouicStart(fromX: Float) {
        pouicTrail.clear()
        pouicX = fromX - 250f
        pouicRight = true
        for (i in 0 until POUIC_LAG) pouicTrail.addLast(pouicX + (fromX - pouicX) * i / POUIC_LAG)
    }

    suspend fun refresh(counterHint: Long? = null, holdWalk: Boolean = false): Snapshot {
        stepPerm = Signals.hasStepPermission(ctx)
        usagePerm = Signals.hasUsageAccess(ctx)
        val counter = counterHint ?: withContext(Dispatchers.IO) { Signals.readStepCounter(ctx) }
        healthStatus = withContext(Dispatchers.IO) { Health.status(ctx) }
        val hc = if (healthStatus == Health.Status.CONNECTED) withContext(Dispatchers.IO) { Health.dailySteps(ctx) } else null
        val s = withContext(Dispatchers.IO) { GogoLog.sync(ctx, counter, holdWalk = holdWalk, hcDays = hc) }
        snap = s
        charging = s.charging
        chestsPending = GogoLog.pendingChests(ctx)
        crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
        entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
        // New items wait for the "Found!" pop-up (the queue is kept on the phone, so finds made in the
        // background or with the app closed show up on return). The library moment follows the pop-up.
        withContext(Dispatchers.IO) { Loot.takeAnnounced(ctx) }.let { got ->
            if (got.isNotEmpty()) {
                // Never a second pop-up on top: new finds join the open one, or wait for the next.
                val open = findsShown
                if (open != null) findsShown = open + got else findsWaiting = findsWaiting + got
            }
        }
        s.newEntries.firstOrNull { it.kind == Kind.CRAFT }?.let { e ->
            val r = Craft.byId(e.items.firstOrNull())
            val ok = e.items.getOrNull(1) != "fail"
            brewResultPending = (r?.cauldron ?: true) to ok
            if (ok && r != null) brewReady = r
            interrupt++
        }
        // A Location opened (ley line complete) or a Hidden Scene became reachable: a card offers the map.
        s.newEntries.lastOrNull { it.kind == Kind.LEVEL && it.signal.startsWith("New Location: ") }?.let { e ->
            Atlas.playable.firstOrNull { it.name == e.signal.removePrefix("New Location: ") }?.let { newPlace = it to "New Location" }
        }
        // Not during the tutorial: a Hidden Scene found then is announced with its reward.
        if (!Tutorial.paused(ctx)) run {
            val lv = Levels.research(GogoLog.researchMinutes(ctx, maxOf(s.phoneMinutesToday, appMin))).level
            val reachable = Atlas.opened(ctx).filter { it.hidden != null && lv >= it.hiddenResearch }.map { it.id }.toSet()
            val known = prefs.getStringSet("hiddenSeen", null)
            if (known == null) prefs.edit().putStringSet("hiddenSeen", reachable.map { it.toString() }.toSet()).apply()
            else {
                val fresh = reachable.filter { it.toString() !in known }
                if (fresh.isNotEmpty()) {
                    Atlas.byId(fresh.first())?.let { newPlace = it to "Hidden Scene found: ${it.hidden?.name}" }
                    prefs.edit().putStringSet("hiddenSeen", reachable.map { it.toString() }.toSet()).apply()
                }
            }
        }
        if (s.newEntries.any { it.kind == Kind.FRIEND }) {
            pouic = true
            // A story page, then the "Companion unlocked!" window (Raphael, 2026-12-10).
            Companions.announce(ctx, Companions.POUIC)
            storyTick++
        }
        if (s.newEntries.any { it.kind == Kind.LEVEL || it.kind == Kind.DISCOVERY }) {
            // A level-up bursts its sparkles at the peak of its animation instead (see below).
            if (s.newEntries.none { it.kind == Kind.LEVEL }) sparkleAt = seconds
            Sound.play(Sound.Sfx.SPELL)
            sayCheckIn(Story.levelUpLine(ctx))
            celebratePending = true
            interrupt++
        }
        s.newEntries.lastOrNull { it.kind == Kind.DISCOVERY }?.items?.firstOrNull()?.let { Discoveries.byId(it) }?.let { d ->
            newDiscovery = d
            discoveryPending = d
            interrupt++
        }
        if (s.walkedSinceLast > 0 && !walking) {
            // Her finds now come in the "Found!" pop-up, and she talks about them once it's closed.
            tapPending = true // a little "thinking about my finds" moment
            interrupt++
        }
        return s
    }

    /**
     * Chapter 1: fires the next story beat whose time has come (on open, on arriving somewhere, every minute).
     * Returns true when one fired; its narration and bubbles are then waiting in the talk queue.
     */
    suspend fun storyCheck(opened: Boolean = false): Boolean {
        if (showWelcome || Chapter.talking(ctx)) return false
        val lv = Levels.research(GogoLog.researchMinutes(ctx, maxOf(snap?.phoneMinutesToday ?: 0L, appMin))).level
        val f = withContext(Dispatchers.IO) {
            Chapter.check(ctx, Chapter.Now(place, forceTod ?: timeOfDayNow(), lv, pouic && !charging, charging, storyWater, opened,
                trailSecs = if (place == Places.TRAIL && trailSince > 0) (System.currentTimeMillis() - trailSince) / 1000 else 0))
        }
        storyWater = false
        if (f == null) return false
        entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
        crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
        f.page?.let { newDiscovery = it }
        questTag = Chapter.questNote(ctx)
        if (f.brew) { brewResultPending = true to true; interrupt++ }
        storyTick++
        return true
    }

    /**
     * Closes the quest scroll. On "Quest complete" this collects the tutorial's reward: the held finds (one "Found!"
     * pop-up), the level-ups and chests, then the story goes on with "Mending" and Tea for Two.
     */
    fun closeCard() {
        chapterCard = false
        // Kamouhnarimon's "Quest complete": the road quest starts, with the snack ingredients in her bag.
        if (cardLabel == Tutorial.QUEST_DONE && Tutorial.kamonCardDue(ctx)) {
            Tutorial.startRoad(ctx)
            craftTick++; tutTick++
            walkPage = 0
        }
        if (cardLabel == Tutorial.TUT_DONE && Tutorial.rewardDue(ctx)) {
            Tutorial.collectReward(ctx)
            tutPaused = false
            tutTick++
            scope.launch {
                refresh(liveCounter.takeIf { it >= 0 })
                storyCheck()
            }
        }
    }
    // Kamouhnarimon is clean but the reward wasn't collected (the app closed): the scroll opens again.
    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        if (Tutorial.rewardDue(ctx)) { delay(1_500); cardLabel = Tutorial.TUT_DONE; chapterCard = true }
        else if (Tutorial.kamonCardDue(ctx)) { delay(1_500); cardLabel = Tutorial.QUEST_DONE; chapterCard = true }
        else if (Tutorial.onRoad(ctx) && !Tutorial.flag(ctx, "walkRead")) walkPage = 0
    }

    // On a Trail the story looks again every 30 seconds (the first Trail's beat comes 30 seconds in).
    LaunchedEffect(place) {
        if (place != Places.TRAIL) return@LaunchedEffect
        while (true) { delay(31_000); if (storyCheck()) tutTick++ }
    }
    // Arriving somewhere can start a story beat; the Tea Garden repaints as the chapter moves on.
    LaunchedEffect(place, storyTick) {
        if (place == Places.TEA_GARDEN && loaded && gardenShown != gardenStage(ctx)) ensureBg(place)
        delay(2_500)
        storyCheck()
    }

    // On every resume: re-read the counters, maybe stretch.
    LaunchedEffect(resumeCount) {
        val seenAt = prefs.getLong("lastSeen", 0L)
        val seenSteps = prefs.getLong("seenSteps", -1L)
        val seenResearch = prefs.getLong("seenResearch", -1L)
        // Finds from a walk wait until she is back from the Trail.
        var s = refresh(holdWalk = true)
        val walkedAway = if (seenSteps >= 0) (GogoLog.lifetimeSteps(ctx) - seenSteps).coerceAtLeast(0) else 0L
        if (walkedAway >= 150 && !outing && !s.charging && !showWelcome && startForce == Force.AUTO) {
            // Back from a walk with the app closed: she is still on the Trail, and heads back 2 to 3 minutes later.
            returnAfterWalk = true
            autoSwitchToExplore()
            interrupt++
        } else if (!outing) {
            s = refresh(holdWalk = false)
        }
        if (seenAt > 0 && System.currentTimeMillis() - seenAt >= AWAY_MIN_MS && !showWelcome && !Tutorial.paused(ctx)) {
            away = AwaySummary.build(ctx, seenAt, entries, seenSteps, seenResearch, s.phoneMinutesToday)
        }
        val firstToday = GogoLog.takeMorningStretch(ctx)
        if (firstToday) {
            stretchPending = true
            interrupt++
        }
        // A story beat waiting to happen comes first; the usual hello waits for the next visit.
        if (!showWelcome && !storyCheck(opened = true) && !Chapter.talking(ctx)) {
            val visit = CheckIn.Visit(
                charging = s.charging,
                walkedSinceLast = maxOf(s.walkedSinceLast, if (returnAfterWalk) walkedAway else 0L),
                firstVisitToday = firstToday,
                tod = forceTod ?: timeOfDayNow(),
                phoneMinutesToday = s.phoneMinutesToday,
            )
            val g = if (!Tutorial.quiet(ctx)) withContext(Dispatchers.IO) { CheckIn.lineFor(ctx, visit) } else null
            // Opening the game after a while away: she waves hello once the windows are closed, and says her
            // check-in line after the wave (Raphael, 2026-12-11). Not asleep on the charger, not out on a walk.
            val greet = seenAt > 0 && System.currentTimeMillis() - seenAt >= GREET_AWAY_MS && !s.charging && !returnAfterWalk && !outing
            when {
                // Longer check-ins (Chapter 1) are several bubbles, played one after another.
                g != null && g.size > 1 -> { Chapter.enqueue(ctx, emptyList(), listOf(g)); storyTick++ }
                greet -> greetPending = listOfNotNull(Story.welcomeBack(visit.tod), g?.firstOrNull())
                g != null -> sayCheckIn(g[0])
            }
        }
    }

    // While the screen is open: log every minute, charging every few seconds, clock.
    fun markSeen() {
        prefs.edit().putLong("lastSeen", System.currentTimeMillis())
            .putLong("seenSteps", GogoLog.lifetimeSteps(ctx))
            .putLong("seenResearch", GogoLog.researchMinutes(ctx, maxOf(snap?.phoneMinutesToday ?: 0L, appMin)))
            .apply()
    }
    LaunchedEffect(isResumed) {
        if (!isResumed) {
            if (snap != null) markSeen()
            return@LaunchedEffect
        }
        var n = 0
        // Time with the app open is measured on the phone's uptime clock, which the player can't move: changing the
        // date or time in Settings must not hand out hours of research or a day of idle steps. One tick is 5 s;
        // a longer gap (the phone stalled) counts as at most 10 s.
        var tickUp = android.os.SystemClock.elapsedRealtime()
        while (isActive) {
            delay(5_000)
            val t = System.currentTimeMillis()
            val up = android.os.SystemClock.elapsedRealtime()
            // Focus: she studies while you keep her company. Explore: she walks on her own (idle steps).
            val use = when {
                walking -> if (mode == Mode.FOCUS) AppUse.RESEARCH else AppUse.WALKING
                mode == Mode.EXPLORE && !idleCapped && !autoExplore && force == Force.AUTO -> AppUse.IDLE_STEPS
                else -> AppUse.RESEARCH
            }
            val dt = (up - tickUp).coerceIn(0L, 10_000L)
            withContext(Dispatchers.IO) { GogoLog.addAppTime(ctx, dt, use) }
            // Undisturbed (Raphael, 2026-12-11): the game on screen and no touch for a minute, so research counts 25%
            // more. Only study time counts (not walks, not idle steps), only before the day's 6 hours are done, and
            // not during the tutorial. The night lamp dims the screen but the game is still on it, so it counts too.
            val calm = use == AppUse.RESEARCH && !walking && !Tutorial.paused(ctx) &&
                maxOf(snap?.phoneMinutesToday ?: 0L, appMin) < GogoLog.RESEARCH_MAX_MIN && Touch.idleMs() >= Touch.UNDISTURBED_MS
            if (calm) withContext(Dispatchers.IO) { GogoLog.addUndisturbed(ctx, dt) }
            if (calm != undisturbed) undisturbed = calm
            tickUp = up
            appMin = GogoLog.appMinutesToday(ctx)
            val idleBefore = idleToday
            idleToday = GogoLog.idleStepsToday(ctx)
            val capBefore = idleCap
            idleCap = GogoLog.idleCapToday(ctx)
            if ((idleBefore < capBefore) != (idleToday < idleCap)) interrupt++
            clockNow = t
            // Some phones hold step events back: ask the counter directly too.
            if (stepPerm) withContext(Dispatchers.IO) { Signals.readStepCounter(ctx, 2_000) }?.let { onCounter(System.currentTimeMillis(), it) }
            val c = Signals.isCharging(ctx)
            if (c != charging) {
                // Unplugged after a nap of 10 minutes or more: she wakes with a stretch.
                if (!c && napSince > 0 && t - napSince >= 10 * 60_000L) { stretchPending = true; say(Story.wokeUp()) }
                napSince = if (c) t else 0L
                charging = c
                interrupt++
            }
            // Stopped for 20 seconds: the outing is over.
            if (walking && System.currentTimeMillis() - lastStepAt > 20_000) {
                walking = false
                interrupt++
            }
            if (++n % 12 == 0) {
                refresh(liveCounter.takeIf { it >= 0 }, holdWalk = walking || outing || returnAfterWalk)
                markSeen()
                storyCheck()
            }
        }
    }

    // Live steps: Gogo heads out as soon as you start walking.
    DisposableEffect(stepPerm) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val counter = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val detector = sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val now = System.currentTimeMillis()
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> onAccel(now, event.values[0], event.values[1], event.values[2])
                    Sensor.TYPE_STEP_DETECTOR -> { stepEvents++; onDetectorStep(now) }
                    else -> { stepEvents++; onCounter(now, event.values[0].toLong()) }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        // Latency 0: deliver each step now instead of in batches.
        if (stepPerm && counter != null) sm.registerListener(listener, counter, SensorManager.SENSOR_DELAY_UI, 0)
        if (stepPerm && detector != null) sm.registerListener(listener, detector, SensorManager.SENSOR_DELAY_UI, 0)
        sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sm.unregisterListener(listener) }
    }

    // Time for flicker and pulse.
    LaunchedEffect(Unit) {
        val start = System.nanoTime()
        while (isActive) {
            withFrameNanos { seconds = (it - start) / 1_000_000_000f }
        }
    }

    // Bubbles fade after a few seconds.
    LaunchedEffect(bubbleId) {
        if (bubble != null) {
            delay(bubbleMs)
            bubble = null
        }
    }

    // ---- the director: picks what Gogo does next
    var lastActivity by remember { mutableStateOf<Anim?>(null) }
    /**
     * Research activities she rotates through while the phone is still (anim to weight).
     * Each one lasts 20 to 30 seconds; never the same twice in a row.
     */
    fun pickActivity(): Pair<Anim, Long> {
        // Purifying only when she has red crystals to work on.
        val purify = if (crystals.first > 0) 16 else 0
        // The research desk stays indoors (Scene tag); outdoors she reads nothing at a desk.
        val desk = if (Places.isOutdoor(place)) 0 else 30
        // Something on the go: she tends it more often, at the cauldron (potions) or her little table (teas, snacks).
        val making = Craft.brewing(ctx)
        val brew = if (making != null) 45 else 18
        val oldLook = Craft.oldBrewLook(ctx)
        val station = if (making != null && !making.cauldron) Anim.CRAFT else Anim.BREW
        val desk2 = if (oldLook) Anim.READING else Anim.WRITE
        // New activities (Raphael's sheets, 2026-12-09): spell practice at home, sweeping in the Tea Garden.
        val practice = if (!oldLook && !Places.isOutdoor(place)) 8 else 0
        val sweep = if (place == Places.TEA_GARDEN) 45 else 0
        val options = listOf(desk2 to desk, Anim.PURIFY to purify, station to brew,
            Anim.EATING to 10, Anim.TEA2 to 10, Anim.IDLE to 16, Anim.CAST_SPELL to practice, Anim.SWEEP to sweep)
            .filter { it.first != lastActivity && it.second > 0 }
        var roll = (Math.random() * options.sumOf { it.second }).toInt()
        val pick = options.first { roll -= it.second; roll < 0 }.first
        lastActivity = pick
        // The crafting loop plays 3 or 4 times (Raphael, 2026-12-08); the cauldron's shorter stir 5 to 7 times.
        if (pick == Anim.CRAFT) return pick to pick.loopMs * (3 + (Math.random() * 2).toInt())
        if (pick == Anim.BREW) return pick to pick.loopMs * (5 + (Math.random() * 3).toInt())
        // Idle: both idles once (about 45 s), so neither is cut off.
        if (pick == Anim.IDLE) return pick to Anim.IDLE.loopMs + Anim.IDLE2.loopMs - 1_000
        return pick to (20_000L + (Math.random() * 10_000).toLong())
    }

    suspend fun playFrames(a: Anim, order: IntProgression) {
        withContext(Dispatchers.IO) { SpriteBank.frames(ctx, a) }
        anim = a
        for (f in order) {
            awaitForeground()
            frame = f
            delay(a.ms(f))
        }
    }

    /**
     * One pose of the magnifying-glass search: shows the next frame for its long hold, checking every half second
     * how far the search has got, and stops as soon as it is done (the Atelier search takes 2 s).
     */
    val magnifyAt = remember { intArrayOf(0) }
    suspend fun magnifyPose(progress: () -> Float) {
        withContext(Dispatchers.IO) { SpriteBank.frames(ctx, Anim.MAGNIFY) }
        anim = Anim.MAGNIFY
        val f = magnifyAt[0] % Anim.MAGNIFY.frames
        magnifyAt[0]++
        frame = f
        var left = Anim.MAGNIFY.ms(f)
        while (left > 0) {
            if (progress() >= 1f) return
            val d = minOf(500L, left)
            delay(d)
            left -= d
        }
    }

    /** Announce, vanish, change place, appear. The cast starts at once (Raphael, 2026-12-11: no look-around first). */
    suspend fun teleport(to: Place, line: String) {
        teleActive = true
        // Frames that stop as soon as the player taps to skip.
        suspend fun frames(a: Anim, order: IntRange) {
            if (teleSkip) return
            withContext(Dispatchers.IO) { SpriteBank.frames(ctx, a) }
            anim = a
            for (f in order) {
                awaitForeground()
                if (teleSkip) return
                frame = f
                delay(a.ms(f))
            }
        }
        try {
            ensureBg(to)
            withContext(Dispatchers.IO) { SpriteBank.frames(ctx, Anim.IDLE); SpriteBank.frames(ctx, Anim.IDLE2) }
            offsetX = 0f
            flip = false
            sayCheckIn(line)
            Sound.play(Sound.Sfx.WHOOSH)
            // The 24-frame sheet: 1-18 she casts and vanishes, 19-24 she arrives.
            frames(Anim.TELEPORTING, 0 until TELEPORT_GONE)
            place = to
            Sound.play(Sound.Sfx.SPELL)
            frames(Anim.TELEPORTING, TELEPORT_GONE until Anim.TELEPORTING.frames)
            // The first time she arrives in a Scene, she waves hello (Raphael, 2026-12-11).
            if (to != Places.TRAIL) {
                val seen = prefs.getStringSet("greetedScenes", emptySet())!!
                if (to.asset !in seen) {
                    prefs.edit().putStringSet("greetedScenes", seen + to.asset).apply()
                    greetPending = listOf(Story.sceneHello(to))
                }
            }
        } finally {
            place = to
            // Never carry a work pose (purify, research...) into the new Scene, even when the teleport was skipped:
            // she arrives standing, then the director plays her idle before anything else.
            if (to != Places.TRAIL) {
                anim = Anim.IDLE; frame = 0
                arrivePending = true
            }
            teleActive = false
            teleSkip = false
        }
    }

    /** Steps walked since she last came home, read live inside the director. */
    fun outingStepsNow(): Long {
        val sn = snap
        val live = if (sn != null && sn.lastCounter >= 0 && liveCounter > sn.lastCounter) liveCounter - sn.lastCounter else 0L
        return GogoLog.pendingSteps(ctx) + live
    }

    /** Explorer points read live inside the director (searches count them). */
    fun pointsNow(): Long {
        val sn = snap
        val live = if (Tutorial.paused(ctx)) 0L // steps during the tutorial don't count
            else if (sn != null && sn.lastCounter >= 0 && liveCounter > sn.lastCounter) liveCounter - sn.lastCounter else 0L
        return GogoLog.explorerPoints(ctx) + live
    }

    /** A daily step chest: dig, open, count the red crystals. */
    /**
     * Chests are opened by the player in the Steps menu (Raphael, 2026-12-11). When it closes, Gogo plays her chest
     * animation once, holding up the red crystals.
     */
    suspend fun chestCheer(reds: Int) {
        playFrames(Anim.CHEST, 0 until Anim.CHEST.frames)
        if (reds > 0) sayCheckIn(Story.chestBubble(reds))
        delay(1_500) // admire them
    }

    /** One find on screen: she spots a chest and lifts it, then holds the hug pose a moment. */
    suspend fun findTreasure() {
        Sound.play(Sound.Sfx.FOUND)
        // Soft look: she digs it up (Raphael's sheet 6); the chibi look keeps its old find.
        val find = if (Craft.oldBrewLook(ctx)) Anim.TREASURE else Anim.DIG
        say(Story.bubble(find, forceTod ?: timeOfDayNow()))
        playFrames(find, 0 until find.frames)
        delay(1_000) // hold the hug
    }

    fun researchLvNow(): Int =
        Levels.research(GogoLog.researchMinutes(ctx, maxOf(snap?.phoneMinutesToday ?: 0L, appMin))).level

    /** Where she rests in [loc]: often the Atelier at home, else an indoor Scene, else she stays where she is. */
    fun restScene(loc: Location): Place {
        if (loc == Atlas.HOME && Math.random() < 0.5) return Places.ATELIER
        val sc = Atlas.scenes(ctx, loc, researchLvNow())
        val indoor = sc.filter { !Places.isOutdoor(it) }
        return indoor.randomOrNull() ?: place.takeIf { it in sc } ?: sc.random()
    }

    /** Onto a Trail from [here]: toward the Location picked on the Map, a random open one, or into the fog. */
    suspend fun startTrail(teleportIn: Boolean) {
        val opened = Atlas.opened(ctx)
        val tgt = Atlas.byId(Atlas.target(ctx))
        val others = opened.filter { it.id != here.id }
        // Raphael's rule (2026-12-11): a Trail walks an open ley line to another open Location. Once every Scene of
        // the Location she is in is open, she walks a new ley line instead, toward the Location picked for it. With
        // none picked yet she walks the edge of the fog: her steps are saved for that line, and her finds and red
        // crystals come as on any Trail.
        val newLine = Atlas.nextLocked(ctx, here) == null && Atlas.frontier(ctx).isNotEmpty()
        val dest: Location? = when {
            tgt != null && tgt.id != here.id -> tgt
            newLine -> Atlas.nextLocation(ctx)
            others.isNotEmpty() -> others.random()
            else -> Atlas.nextLocation(ctx)
        }
        trailTo = dest
        trailSpec = Trails.forWalk(dest?.id, here.id)
        trailExploring = dest == null || !Atlas.isOpen(ctx, dest)
        dest?.let { Atlas.setTrailCap(ctx, it) }
        // Explore switched on by your steps: say so, and write it in the log.
        val felt = if (autoLinePending) {
            autoLinePending = false
            Trips.feltSteps(dest?.name).also { line ->
                withContext(Dispatchers.IO) { GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.WALK, "Explore mode on", line)) }
                entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
            }
        } else null
        if (teleportIn) teleport(Places.TRAIL, felt ?: Trips.trailStart(trailExploring))
        else { ensureBg(Places.TRAIL); place = Places.TRAIL; felt?.let { sayCheckIn(it) } }
        offsetX = 0f
        trailDir = if (Math.random() < 0.5) 1f else -1f
        tripped = false
        puddleAt = null
        trailStartSteps = outingStepsNow()
        trailSince = System.currentTimeMillis()
        outing = true
        pouicX = -260f * TRAIL_ZOOM * trailDir
        pouicRight = trailDir > 0
    }

    /** The walk is over: back to the Scene picked on the Map (Stay), or a resting Scene (Roam). Then the finds. */
    suspend fun goBack() {
        val picked = mapTeleport
        mapTeleport = null
        val stayAt = if (Atlas.stay(ctx)) Atlas.stayScene(ctx) else null
        val dest = trailTo
        val to: Place = when {
            picked != null -> picked
            stayAt != null -> stayAt
            place == Places.TRAIL && dest != null && !trailExploring -> restScene(dest)
            else -> restScene(here)
        }
        if (to != place) {
            teleport(to, if (place == Places.TRAIL) Trips.trailStop() else Trips.goingIn(to))
            if (to in Places.WATERY) Sound.play(Sound.Sfx.SIGH)
        }
        here = Atlas.locationOf(to) ?: here
        outing = false
        trailTo = null
        // The walk switched Explore on: back to Focus, and the brew goes on.
        if (autoExplore) {
            setAutoExplore(false)
            if (mode == Mode.EXPLORE) { mode = Mode.FOCUS; GogoLog.setMode(ctx, Mode.FOCUS) }
            sayCheckIn(Trips.backToFocus(Craft.brewing(ctx) != null))
            showBanner("Walk over: back to Focus")
        }
        refresh(liveCounter.takeIf { it >= 0 }, holdWalk = false)
    }

    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        var wanderLoops = 0
        // On a Trail she stops now and then for something else: tea, a look around, a small spell (Raphael, 2026-12-09).
        var trailWalks = 0
        var trailRestAt = 8
        // Finds shown during this outing (one per 400 steps, at most 5, as in the loot rules).
        var findBucket = outingStepsNow() / 400
        // Red crystals on the Trails (Raphael, 2026-12-11): one every 10 minutes of walking, like a search at home,
        // but with no end. This is what makes a Trail worth taking once a Location's own crystals are dug up.
        var redBucket = outingStepsNow() / Atlas.CRYSTAL_NEED
        var findsShown = 0
        // Indoors and still: after a minute she may move to another research spot.
        var indoorSince = System.currentTimeMillis()
        // When the walking stopped during an outing, and how long she keeps going before she heads back.
        var stoppedAt = 0L
        var backAfter = 150_000L
        // Outing steps when she arrived in the Scene she walked to.
        var sceneSteps = 0L
        // You put her in this Scene from the Map: she doesn't roam away from it until her next walk.
        var placed = false
        // Your steps switched Explore on, but she never left on a Trail (a search, or the tutorial held her): when the
        // walking stopped. She goes back to Focus 2 to 3 minutes later, as after a Trail.
        var autoStopAt = 0L
        while (isActive) {
            awaitForeground()
            val now = System.currentTimeMillis()
            // Out on the Trails: while you walk, in Explore until her idle steps run out (even on the charger:
            // Explore is the player's choice, and the daily cap stops a phone left on all night), or forced.
            // A walk that switched Explore on ends with the walking (plus her 2 to 3 minutes).
            val exploring = mode == Mode.EXPLORE && !idleCapped && !autoExplore
            val wantsOut = (((walking || exploring) && force == Force.AUTO) || force == Force.EXPLORING) && !stayPut

            // Explore, legs tired: a shake sends her to another Scene of an open Location.
            if (shakePending) {
                shakePending = false
                if (!outing && mode == Mode.EXPLORE && idleCapped && force == Force.AUTO && !Tutorial.holdsTeleport(ctx)) {
                    val lv = researchLvNow()
                    val to = Atlas.opened(ctx).flatMap { Atlas.scenes(ctx, it, lv) }.filter { it != place && it != Places.TRAIL }.randomOrNull()
                    if (to != null) {
                        teleport(to, Trips.shaken())
                        if (to in Places.WATERY) Sound.play(Sound.Sfx.SIGH)
                        here = Atlas.locationOf(to) ?: here
                        sayCheckIn(Trips.arrival(to))
                        indoorSince = System.currentTimeMillis()
                    }
                    continue
                }
            }

            // A Scene picked on the Map (during a walk it waits until she heads back).
            val mt = mapTeleport
            if (mt != null && !outing) {
                mapTeleport = null
                if (mt != place) {
                    teleport(mt, Trips.mapTeleport(mt))
                    if (mt in Places.WATERY) Sound.play(Sound.Sfx.SIGH)
                    sayCheckIn(Trips.arrival(mt))
                }
                here = Atlas.locationOf(mt) ?: here
                indoorSince = System.currentTimeMillis()
                placed = true
                continue
            }
            // A tutorial window waits for the player: she stands facing you, blinking slowly, and does nothing else.
            if ((tutHold || walkPage != null) && force == Force.AUTO && !outing && !walking && place != Places.TRAIL) {
                if (pokePending) {
                    pokePending = false
                    playFrames(pokeAnim, 0 until pokeAnim.frames)
                    anim = null
                }
                // The two idles take turns, each played through once (Raphael, 2026-12-11).
                if (anim != Anim.IDLE && anim != Anim.IDLE2) {
                    withContext(Dispatchers.IO) { SpriteBank.frames(ctx, Anim.IDLE2) }
                    anim = Anim.IDLE; frame = 0
                } else if (frame + 1 < anim!!.frames) frame++
                else { anim = if (anim == Anim.IDLE) Anim.IDLE2 else Anim.IDLE; frame = 0 }
                delay(anim!!.ms(frame))
                continue
            }
            // The app opened after a walk: she's on the Trail, still walking.
            if (returnAfterWalk) {
                returnAfterWalk = false
                // In the tutorial she stays in Kamouhnarimon until the first purification, even after a walk.
                if (!outing && !Tutorial.holdsTrail(ctx)) {
                    startTrail(teleportIn = false)
                    placed = false
                    stoppedAt = now
                    backAfter = 120_000L + (Math.random() * 60_000).toLong()
                    wanderLoops = 0
                    continue
                }
            }
            // Crystals set into the Magic Circle: she works the spell, and the ash pulls back.
            if (mendPending && !outing) {
                mendPending = false
                Sound.play(Sound.Sfx.SPELL)
                mendTick++
                val ma = Mend.damage(place).anim
                playFrames(ma, 0 until ma.frames)
                sayCheckIn(Mend.line(place, Mend.stage(ctx, place)))
                if (place == Places.TEA_GARDEN) { storyTick++; ensureBg(place) }
                tutTick++
                delay(1_500)
                continue
            }
            if (purifyPending && !outing) {
                purifyPending = false
                playFrames(Anim.PURIFY, 0 until Anim.PURIFY.frames)
                withContext(Dispatchers.IO) { GogoLog.purifyNow(ctx, 1) }
                Sound.play(Sound.Sfx.SPELL)
                crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
                storyCheck()
                tutTick++
                continue
            }
            // The tutorial is the whole of Kamouhnarimon (Raphael, 2026-12-09): in each Scene, Explore finds its red
            // crystal, then Focus purifies it right there, and that cleans the Scene.
            // Kamouhnarimon, then the first Scene of Mouhtsue (the road quest, 2026-12-10).
            if (here.id == Atlas.FOREST.id && !Tutorial.done(ctx) && !Tutorial.flag(ctx, "mArrived")) { Tutorial.setFlag(ctx, "mArrived"); tutTick++ }
            val tstep = if (!outing && (here.id == Atlas.HOME_ID || here.id == Atlas.FOREST.id) && force == Force.AUTO) Tutorial.step(ctx) else null
            // The Turquoise Infusion plays the same purification, in any mode, wherever she is (Raphael, 2026-12-11).
            val infuse = infusePending && !outing
            if (infuse || (tstep is Tutorial.Step.Purify && mode == Mode.FOCUS && place == tstep.at)) {
                val p = if (infuse) place else (tstep as Tutorial.Step.Purify).at
                Sound.play(Sound.Sfx.SPELL)
                withContext(Dispatchers.IO) { SpriteBank.frames(ctx, Anim.PURIFY) }
                // One purification = one play of the animation, exactly as long as the bar (Raphael, 2026-12-11):
                // she lifts the crystal and closes her eyes (frames 1-2), the spell swirls round it (3-4, looped)
                // for as long as it takes, then it turns turquoise and she smiles (5-8), the last frame ending as
                // the bar fills. Before, the whole 8 frames looped, so the crystal went turquoise and red again.
                // A tutorial window still being read holds the swirl (and the bar) until its last page.
                val total = Tutorial.PURIFY_MS
                val releaseMs = (4 until Anim.PURIFY.frames).sumOf { Anim.PURIFY.ms(it) }
                val releaseAt = total - releaseMs
                val start = System.currentTimeMillis()
                fun el() = System.currentTimeMillis() - start
                tutPurify = 0f
                tutTick++
                anim = Anim.PURIFY
                var fi = 0
                var finished = false
                var broke = false
                // Lift and swirl, up to the moment the change must start.
                loop@ while (isActive) {
                    val f = if (fi < 2) fi else 2 + (fi - 2) % 2
                    anim = Anim.PURIFY
                    frame = f
                    val end = el() + Anim.PURIFY.ms(f)
                    while (el() < end) {
                        if (!infuse && (mode != Mode.FOCUS || place != p)) { broke = true; break@loop }
                        if (fi >= 2 && el() >= releaseAt && !tutReading()) break@loop
                        tutPurify = (minOf(el(), releaseAt).toFloat() / total).coerceIn(0f, 1f)
                        delay(minOf(80L, end - el(), if (fi >= 2 && el() < releaseAt) releaseAt - el() else 80L).coerceAtLeast(1L))
                    }
                    fi++
                }
                // The change: frames 5-8, the bar running on from where it stopped to full.
                if (!broke && isActive) {
                    val rel = el()
                    for (f in 4 until Anim.PURIFY.frames) {
                        anim = Anim.PURIFY
                        frame = f
                        val end = el() + Anim.PURIFY.ms(f)
                        while (el() < end) {
                            tutPurify = ((releaseAt + el() - rel).toFloat() / total).coerceIn(0f, 1f)
                            delay(minOf(80L, end - el()).coerceAtLeast(1L))
                        }
                    }
                    tutPurify = 1f
                    finished = true
                }
                tutPurify = null
                if (infuse) {
                    infusePending = false
                    withContext(Dispatchers.IO) { Tutorial.healGrove(ctx) }
                    Sound.play(Sound.Sfx.FOUND)
                    crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                    entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
                    mendTick++; atlasTick++; tutTick++
                    showBanner("✓ The Lantern Grove is healed!", always = true)
                    delay(2_600) // the green ring spreads out from the circle
                    sayCheckIn(Mend.line(Atlas.FOREST.scenes.first(), Mend.STAGES))
                    questDot = true
                    continue
                }
                if (finished) {
                    withContext(Dispatchers.IO) { Tutorial.cleanWithCrystal(ctx, p) }
                    Sound.play(Sound.Sfx.FOUND)
                    crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                    entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
                    mendTick++
                    if (p == Places.TEA_GARDEN) { storyTick++; ensureBg(p) }
                    // A small toast, not the quest scroll (Raphael, 2026-12-10): the scroll comes back when it's all done.
                    showBanner(Tutorial.stepToast(ctx, Tutorial.Goal(true,
                        if (p == Tutorial.MOUHTSUE_FIRST) "Purify it to open the way" else "Purify it to clean ${p.inText}")), always = true)
                    questDot = true
                    atlasTick++
                    delay(2_600) // the clean ring spreads out from the circle
                    when {
                        Tutorial.rewardDue(ctx) -> { questDot = false; cardLabel = Tutorial.TUT_DONE; chapterCard = true }
                        Tutorial.kamonCardDue(ctx) -> { questDot = false; cardLabel = Tutorial.QUEST_DONE; chapterCard = true }
                    }
                    storyCheck()
                }
                tutTick++
                continue
            }
            if (tstep is Tutorial.Step.Search && mode == Mode.EXPLORE && place == tstep.at) {
                val at = tstep.at
                val f = Atlas.searchProgress(ctx, at, pointsNow())
                searchAt = at
                searchFrac = f
                if (f >= 1f && tutReading()) {
                    // Found, but the player is still reading the window: the bar waits full while she keeps looking,
                    // and the find plays the moment the last page is reached.
                    magnifyPose { if (tutReading()) 0f else 1f }
                } else if (f >= 1f) {
                    Sound.play(Sound.Sfx.FOUND)
                    // Found the red crystal in this Scene: she picks it up (Raphael's GIF, 2026-12-10).
                    playFrames(Anim.FIND_RED, 0 until Anim.FIND_RED.frames)
                    val opened = withContext(Dispatchers.IO) {
                        GogoLog.addRed(ctx, 1)
                        Tutorial.setFound(ctx, at)
                        // In Mouhtsue the way opens when the crystal is purified, not when it is found.
                        (if (at == Tutorial.MOUHTSUE_FIRST) { Atlas.clearSearch(ctx); null } else Atlas.finishSearch(ctx, at)).also { nx ->
                            GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.CHEST, "1 red crystal",
                                "Gogo dug a red crystal out of the ground in ${at.inText}." +
                                    (nx?.let { " It had grown over the way to ${it.inText}. The way is open." } ?: "")))
                        }
                    }
                    searchAt = null; searchFrac = 0f
                    crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                    entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
                    atlasTick++
                    tutTick++
                    showBanner(Tutorial.stepToast(ctx, Tutorial.Goal(true, "Find the red crystal in ${at.inText}")), always = true)
                    questDot = true
                    delay(1_200)
                } else {
                    // Searching: her magnifying glass (Raphael, 2026-12-10), one long pose per pass, cut short when found.
                    magnifyPose { Atlas.searchProgress(ctx, searchAt ?: place, pointsNow()).also { searchFrac = it } }
                }
                continue
            }
            // Explore searches this Location first: the red crystal grown over the link to its next Scene
            // (scene-unlock loop, 2026-12-09). A destination elsewhere on the map goes first. Not in the tutorial,
            // which has its own searches above.
            val tgtId = Atlas.target(ctx)
            // "Go on a Trail" picked when Explore was turned on (Raphael, 2026-12-11): no search here, she sets out.
            val roam = Atlas.roam(ctx)
            // A real walk with no map target searches here while this Location still has a closed Scene, whatever was
            // picked (Raphael, 2026-12-11): the walk speeds up the local search instead of wandering off somewhere random.
            // "Explore local area" wins over a map target (build 237 bug: a Ley Line picked in the fog set the target,
            // and Explore then walked off on a Trail although the player had just picked local). Only "Walk there" on
            // the map sends her away, and that also switches the choice to Trail.
            val targetFree = tgtId == 0 || tgtId == here.id || roam == Atlas.Roam.AREA
            val key = if (wantsOut && !outing && tstep == null && (roam != Atlas.Roam.TRAIL || walking) && targetFree)
                Atlas.searchScene(ctx, here) else null
            // "Explore the area": every Scene here is open, so she digs for the Location's red crystals where she
            // stands, one every 10 minutes of Explore, until none are left. Real walking still takes the Trail.
            val crystalHunt = key == null && roam == Atlas.Roam.AREA && exploring && !walking && !outing && tstep == null &&
                Tutorial.done(ctx) && targetFree && place != Places.TRAIL && Atlas.locationOf(place)?.id == here.id
            if (crystalHunt && Atlas.poolLeft(ctx, here) <= 0) {
                // Nothing left to find here: she sets out on a Trail, and the player is told where more are.
                Atlas.setRoam(ctx, Atlas.Roam.TRAIL)
                areaEmpty = here
                continue
            }
            if (crystalHunt) {
                val f = Atlas.crystalProgress(ctx, place, pointsNow())
                searchAt = place
                searchFrac = f
                if (f >= 1f) {
                    Sound.play(Sound.Sfx.FOUND)
                    playFrames(Anim.FIND_RED, 0 until Anim.FIND_RED.frames)
                    val got = withContext(Dispatchers.IO) {
                        Atlas.clearCrystalSearch(ctx)
                        Atlas.takeFromPool(ctx, here).also { ok ->
                            if (ok) {
                                GogoLog.addRed(ctx, 1)
                                GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.CHEST, "1 red crystal",
                                    "Gogo searched ${place.inText} and dug a red crystal out of the ground. " +
                                        Atlas.poolLeft(ctx, here).let { n -> if (n > 0) "$n more are hidden in ${here.name}." else "It was the last one in ${here.name}." }))
                            }
                        }
                    }
                    searchAt = null; searchFrac = 0f
                    crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                    entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
                    atlasTick++
                    tutTick++
                    if (got) {
                        val left = Atlas.poolLeft(ctx, here)
                        showBanner(if (left > 0) "Found a red crystal! $left left in ${here.name}" else "Found the last red crystal in ${here.name}!")
                    }
                    delay(1_200)
                } else {
                    magnifyPose { Atlas.crystalProgress(ctx, place, pointsNow()).also { searchFrac = it } }
                }
                continue
            }
            if ((key == null && !crystalHunt) || (key != null && key != place)) { if (searchAt != null) { searchAt = null; searchFrac = 0f } }
            if (key != null && key != place && !Tutorial.holdsTeleport(ctx)) {
                teleport(key, Trips.goSearch(key))
                here = Atlas.locationOf(key) ?: here
                indoorSince = System.currentTimeMillis()
                continue
            }
            if (key != null && key == place) {
                val f = Atlas.searchProgress(ctx, key, pointsNow())
                searchAt = key
                searchFrac = f
                if (f >= 1f) {
                    Sound.play(Sound.Sfx.FOUND)
                    // Found the red crystal in this Scene: she picks it up (Raphael's GIF, 2026-12-10).
                    playFrames(Anim.FIND_RED, 0 until Anim.FIND_RED.frames)
                    val opened = withContext(Dispatchers.IO) {
                        // The crystal comes out of the Location's own store (Raphael, 2026-12-11). The way always opens,
                        // even in the (unreachable today) case where the store is empty.
                        val kept = Atlas.locationOf(key)?.let { Atlas.takeFromPool(ctx, it) } ?: false
                        if (kept) GogoLog.addRed(ctx, 1)
                        Atlas.finishSearch(ctx, key)?.also { nx ->
                            GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.CHEST, if (kept) "1 red crystal" else "The way is open",
                                "Gogo dug a red crystal out of the Magic Circle in ${key.inText}. It had grown over the way to ${nx.inText}. The way is open" +
                                    (if (kept) ", and she kept the crystal." else ", but the crystal crumbled to dust.")))
                        }
                    }
                    searchAt = null; searchFrac = 0f
                    crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                    entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
                    atlasTick++
                    tutTick++
                    if (opened != null) {
                        sayCheckIn(Trips.searchFound(opened))
                        showBanner("The way to ${opened.inText} is open.")
                    }
                    delay(1_200)
                } else {
                    // Searching: her magnifying glass (Raphael, 2026-12-10), one long pose per pass, cut short when found.
                    magnifyPose { Atlas.searchProgress(ctx, searchAt ?: place, pointsNow()).also { searchFrac = it } }
                }
                continue
            }
            // Tutorial: no Trail before the first purification; she waits in Kamouhnarimon.
            val held = wantsOut && !outing && Tutorial.holdsTrail(ctx)
            // Walking with the phone: set off on a Trail.
            if (wantsOut && !outing && !held) {
                // "Explore local area" is on, but you walk: say why she sets out, so it doesn't look like a wrong turn.
                if (Atlas.roam(ctx) == Atlas.Roam.AREA && walking && Tutorial.done(ctx))
                    showBanner("You're walking, so Gogo walks a Trail with you. She explores here again after the walk.", always = true)
                startTrail(teleportIn = true)
                placed = false
                wanderLoops = 0
                findBucket = outingStepsNow() / 400
                redBucket = outingStepsNow() / Atlas.CRYSTAL_NEED
                findsShown = 0
                stoppedAt = 0L
                continue
            }
            // Teleport confirmed on the Map during a Trail: the walk ends now. Steps, ley lines and finds all come
            // from the step count, so nothing is lost; she stays in that Scene until the next walk.
            if (outing && trailStop) {
                trailStop = false
                stayPut = true
                goBack()
                placed = true
                stoppedAt = 0L
                indoorSince = System.currentTimeMillis()
                continue
            }
            if (trailStop && !outing) trailStop = false
            // A test pose picked in Settings ends the walk at once.
            if (outing && force != Force.AUTO && force != Force.EXPLORING) {
                goBack()
                continue
            }
            // Real walking stopped: she keeps walking 2 to 3 minutes, then heads back. Explore over (switched
            // to Focus, or her idle steps ran out): she heads back now.
            if (outing && force == Force.AUTO) {
                if (wantsOut) stoppedAt = 0L
                else {
                    if (stoppedAt == 0L) {
                        stoppedAt = now
                        backAfter = if (now - lastStepAt < 60_000) 120_000L + (Math.random() * 60_000).toLong() else 0L
                    }
                    if (now - stoppedAt >= backAfter) {
                        val tired = mode == Mode.EXPLORE && idleCapped && !autoExplore
                        goBack()
                        if (tired) sayCheckIn(Trips.legsTired())
                        stoppedAt = 0L
                        indoorSince = System.currentTimeMillis()
                        continue
                    }
                }
            }
            // Your steps switched Explore on and she stayed in this Location (searching, or held by the tutorial):
            // once the walking stops she carries on 2 to 3 minutes, then goes back to Focus.
            if (autoExplore && !outing && !walking && !returnAfterWalk && force == Force.AUTO) {
                if (autoStopAt == 0L) autoStopAt = now
                if (now - autoStopAt >= 120_000L) {
                    autoStopAt = 0L
                    autoLinePending = false
                    setAutoExplore(false)
                    if (mode == Mode.EXPLORE) { mode = Mode.FOCUS; GogoLog.setMode(ctx, Mode.FOCUS) }
                    sayCheckIn(Trips.backToFocus(Craft.brewing(ctx) != null))
                    showBanner("Walk over: back to Focus")
                    tutTick++
                    continue
                }
            } else autoStopAt = 0L
            // Roam: still for over a minute, she sometimes moves to another indoor Scene of this Location. Not in the
            // tutorial, and not away from a Scene you picked on the Map.
            if (!outing && !wantsOut && force == Force.AUTO && !Atlas.stay(ctx) && !placed && Tutorial.done(ctx) &&
                !charging && !stretchPending && !tapPending &&
                now - indoorSince > 60_000 && anim != null && Math.random() < 0.4
            ) {
                indoorSince = now
                val to = Atlas.scenes(ctx, here, researchLvNow()).filter { it != place && !Places.isOutdoor(it) }.randomOrNull()
                if (to != null) {
                    teleport(to, Trips.researchTrip(to))
                    if (to in Places.WATERY) Sound.play(Sound.Sfx.SIGH)
                    sayCheckIn(Trips.arrival(to))
                    indoorSince = System.currentTimeMillis()
                }
                continue
            }

            if (chestCheerReds > 0 && force == Force.AUTO && !celebratePending && !charging && (!outing || !walking)) {
                // Chests were opened in the Steps menu: she shows off the red crystals where she stands.
                val r = chestCheerReds
                chestCheerReds = 0
                chestCheer(r)
                wanderLoops = 0
                continue
            }
            if (outing && celebratePending) {
                // Level up on the way: jump for joy, then keep walking.
                celebratePending = false
                playFrames(Anim.CELEBRATE, 0 until Anim.CELEBRATE.frames)
                wanderLoops = 0
                continue
            }
            if (outing && Tutorial.done(ctx) && outingStepsNow() / Atlas.CRYSTAL_NEED > redBucket) {
                redBucket = outingStepsNow() / Atlas.CRYSTAL_NEED
                withContext(Dispatchers.IO) {
                    GogoLog.addRed(ctx, 1)
                    GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.CHEST, "1 red crystal",
                        "On the Trail, Gogo spotted a red crystal growing by the path and dug it out."))
                }
                crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
                Sound.play(Sound.Sfx.FOUND)
                showBanner("Gogo found a red crystal on the Trail!")
            }
            if (outing) {
                // Every 400 steps she finds something (the loot itself is rolled when she gets back).
                val bucket = outingStepsNow() / 400
                if (bucket > findBucket) {
                    findBucket = bucket
                    if (findsShown < 5) {
                        findsShown++
                        findTreasure()
                        wanderLoops = 0
                        continue
                    }
                }
                if (place == Places.TRAIL) {
                    // The ley line reached the Location she was walking toward through the fog: she arrives now.
                    trailTo?.let { d -> if (trailExploring && Atlas.isOpen(ctx, d)) {
                        trailExploring = false
                        trailStartSteps = outingStepsNow() - TRAIL_STEPS
                    } }
                    // About 300 steps after setting off she reaches an open Location.
                    val dest = trailTo
                    if (dest != null && !trailExploring && wantsOut && force == Force.AUTO &&
                        outingStepsNow() - trailStartSteps >= TRAIL_STEPS
                    ) {
                        val sc = Atlas.scenes(ctx, dest, researchLvNow())
                        val to = sc.filter { Places.isOutdoor(it) }.ifEmpty { sc }.random()
                        teleport(to, "We made it! ${dest.name}!")
                        if (to in Places.WATERY) Sound.play(Sound.Sfx.SIGH)
                        here = dest
                        if (Atlas.target(ctx) == dest.id) Atlas.setTarget(ctx, 0)
                        sayCheckIn(Trips.arrival(to))
                        sceneSteps = outingStepsNow()
                        pouicStart(offsetX)
                        wanderLoops = 0
                        continue
                    }
                    // Now and then a puddle on the path: she hops over it (she is terrified of water).
                    val pa = puddleAt
                    if (pa == null) {
                        if (Math.random() < 0.035) puddleAt = trailScroll + 836f + trailDir * 1100f
                    } else {
                        val ahead = (pa - trailScroll - 836f) * trailDir
                        if (ahead < -700f) puddleAt = null
                        else if (ahead in 0f..140f * TRAIL_ZOOM) {
                            // Going right she hop-runs over it (Raphael's sheet 4, 2026-12-09); going left keeps the old
                            // jump until a left hop exists (she is never mirrored).
                            val jump = if (trailDir > 0) Anim.HOP_RUN else Anim.JUMP_LEFT
                            withContext(Dispatchers.IO) { SpriteBank.frames(ctx, jump) }
                            if (System.currentTimeMillis() > holdUntil) say(Trips.puddle())
                            if (pouic) storyWater = true // Pouic went in first (Chapter 1, beat 7)
                            val push = if (jump == Anim.HOP_RUN) floatArrayOf(10f, 4f, 30f, 80f, 80f, 40f, 12f)
                                else floatArrayOf(4f, 0f, 0f, 45f, 80f, 75f, 40f, 8f)
                            for (f in 0 until jump.frames) {
                                anim = jump
                                frame = f
                                trailScroll += trailDir * push[f] * TRAIL_ZOOM
                                if (push[f] > 0f) pouicFrame++
                                delay(if (f == 1) jump.frameMs * 3 else jump.frameMs)
                            }
                            Sound.play(Sound.Sfx.SIGH)
                            continue
                        }
                    }
                    // Now and then she trips (once per Trail at most; the sheet faces right): she falls flat,
                    // lies there a moment, then gets up (the fall played backwards, quickly).
                    if (!tripped && trailDir > 0 && force == Force.AUTO && Math.random() < 0.02) {
                        tripped = true
                        playFrames(Anim.TRIP, 0 until Anim.TRIP.frames)
                        Sound.play(Sound.Sfx.SIGH)
                        if (System.currentTimeMillis() > holdUntil) say(Trips.tripped())
                        delay(1_600)
                        for (f in Anim.TRIP.frames - 3 downTo 0) {
                            frame = f
                            delay(Anim.TRIP.frameMs / 2)
                        }
                        continue
                    }
                    // A short rest on the Trail, every 8 to 13 walk cycles.
                    if (force == Force.AUTO && ++trailWalks >= trailRestAt) {
                        trailWalks = 0
                        trailRestAt = 8 + (Math.random() * 6).toInt()
                        val rests = listOf(Anim.IDLE2 to 20, Anim.STRETCHING to 20, Anim.EATING to 15, Anim.TEA2 to 15, Anim.CAST_SPELL to 15, Anim.FLOAT to 15)
                        var roll = (Math.random() * rests.sumOf { it.second }).toInt()
                        val rest = rests.first { roll -= it.second; roll < 0 }.first
                        if (System.currentTimeMillis() > holdUntil && Math.random() < 0.6) say(Trips.trailRest(rest))
                        playFrames(rest, 0 until rest.frames)
                        continue
                    }
                    // She walks in place while the layers slide past; Pouic trots behind her.
                    // Faster when you walk with her for real.
                    val walk = if (trailDir > 0) Anim.WALK_RIGHT else Anim.WALK_LEFT
                    val fast = walking
                    for (f in 0 until walk.frames) {
                        anim = walk
                        frame = f
                        // Speeds were set for the 110 ms frames of the first walk sheet.
                        trailScroll += trailDir * (if (fast) 10.5f else 7f) * TRAIL_ZOOM * walk.baseMs / 110f
                        pouicFrame++
                        delay(if (fast) walk.frameMs * 3 / 4 else walk.frameMs)
                    }
                    if (++wanderLoops >= 10) {
                        wanderLoops = 0
                        if (System.currentTimeMillis() > holdUntil && Math.random() < 0.5) say(Trips.trailRemark(trailExploring))
                    }
                    continue
                }
                // Arrived in a Location with a Scene still locked: the search there comes before the next Trail
                // (scene-unlock loop). The walk ends here, without a teleport home, and the search takes over.
                val tgtNow = Atlas.target(ctx)
                if (wantsOut && force == Force.AUTO && (tgtNow == 0 || tgtNow == here.id) && Atlas.searchScene(ctx, here) != null) {
                    outing = false
                    trailTo = null
                    refresh(liveCounter.takeIf { it >= 0 }, holdWalk = false)
                    continue
                }
                // In a Scene she walked to: after another 600 steps, on to the next Trail.
                if (wantsOut && force == Force.AUTO && outingStepsNow() - sceneSteps >= 2 * TRAIL_STEPS) {
                    startTrail(teleportIn = true)
                    wanderLoops = 0
                    continue
                }
                // Wander back and forth across the circle; now and then stop to look around.
                if (wanderLoops >= 5 && force == Force.AUTO) {
                    wanderLoops = 0
                    if (System.currentTimeMillis() > holdUntil) say(Trips.wandering(place))
                    pouicFrame = 0
                    if (place == Places.TEA_GARDEN && Math.random() < 0.6) {
                        // Her chore in the Tea Garden: a few strokes of the broom.
                        repeat(2) { playFrames(Anim.SWEEP, 0 until Anim.SWEEP.frames) }
                    } else when {
                        // The long idle would stop her walk for half a minute: its first poses are enough.
                        Math.random() < 0.5 -> playFrames(Anim.IDLE, 0 until 4)
                        else -> playFrames(Anim.IDLE2, 0 until Anim.IDLE2.frames)
                    }
                    continue
                }
                // Separate left and right sheets, never mirrored, so the crystal stays on her left eye.
                val fast = walking
                val speed = if (fast) 6.5f else 4.5f // image pixels per frame
                for (f in 0 until Anim.WALK_RIGHT.frames) {
                    val w = if (flip) Anim.WALK_LEFT else Anim.WALK_RIGHT
                    anim = w
                    // Keeps the frame in range if the two walk sheets ever differ in length.
                    frame = f % w.frames
                    val dir = if (flip) -1f else 1f
                    offsetX += dir * speed * w.baseMs / 110f
                    if (offsetX > place.walkRange) flip = true
                    if (offsetX < -place.walkRange) flip = false
                    if (pouicTrail.isEmpty()) pouicStart(offsetX)
                    pouicTrail.addLast(offsetX)
                    if (pouicTrail.size > POUIC_LAG) {
                        val nx = pouicTrail.removeFirst()
                        if (nx != pouicX) pouicRight = nx > pouicX
                        pouicX = nx
                        pouicFrame++
                    }
                    delay(if (fast) anim!!.frameMs * 3 / 4 else anim!!.frameMs)
                }
                wanderLoops++
                continue
            }

            offsetX = 0f
            flip = false
            fun cycles(a: Anim, n: Int) = a to a.loopMs * n
            val next: Pair<Anim?, Long> = when {
                force != Force.AUTO && force != Force.EXPLORING -> cycles(Anim.valueOf(force.name), 1)
                celebratePending -> { celebratePending = false; cycles(Anim.CELEBRATE, 1) }
                discoveryPending != null -> {
                    // Stand-in until Raphael's "discovery" animation exists.
                    val d = discoveryPending!!
                    discoveryPending = null
                    Sound.play(Sound.Sfx.FOUND)
                    sayCheckIn(Story.discoveryBubble(d))
                    cycles(when {
                        Craft.oldBrewLook(ctx) -> Anim.DISCOVERY
                        d.kind == DKind.SPELL -> Anim.CIRCLE_SPELL
                        else -> Anim.BOOK_SPELL
                    }, 1)
                }
                libraryPending -> {
                    // After the "Found!" pop-up: new finds go into her library (Raphael, 2026-12-08 and 12-09).
                    // Her line was said when the pop-up closed.
                    libraryPending = false
                    cycles(if (Craft.oldBrewLook(ctx)) Anim.TREASURE else Anim.CHEER, 1)
                }
                brewResultPending != null -> {
                    // One more stir, then the result: a bottle or crystal (success), or smoke and a sulk (failure).
                    val (cauldron, ok) = brewResultPending!!
                    brewResultPending = null
                    val loop = if (cauldron) Anim.BREW else Anim.CRAFT
                    playFrames(loop, 0 until loop.frames)
                    if (ok) { Sound.play(Sound.Sfx.FOUND); sayCheckIn(Trips.brewDone()) } else sayCheckIn(Trips.brewFail(cauldron))
                    cycles(when {
                        !cauldron -> if (ok) Anim.CRAFT_OK else Anim.CRAFT_FAIL
                        else -> if (ok) Anim.BREW_OK else Anim.BREW_FAIL
                    }, 1)
                }
                brewWake -> {
                    // Brew tapped: she gets up (even from a nap on the charger) and tends it, then carries on.
                    brewWake = false
                    val r = Craft.brewing(ctx)
                    val loop = if (r != null && !r.cauldron) Anim.CRAFT else Anim.BREW
                    cycles(loop, if (loop == Anim.BREW) 5 else 3)
                }
                drinkPending -> { drinkPending = false; cycles(drinkAnim, 1) }
                stirPending && charging -> {
                    // Tapped while asleep: she wakes for a moment (yawn, rubs her eye, opens it and looks at you),
                    // then dozes off again (Raphael, 2026-12-09).
                    stirPending = false
                    playFrames(Anim.STRETCHING, 0 until 3)
                    delay(1_500)
                    playFrames(Anim.STRETCHING, 1 downTo 0)
                    delay(Anim.STRETCHING.frameMs)
                    cycles(sleepAnim(), 2)
                }
                charging -> cycles(sleepAnim(), 2)
                stretchPending -> { stretchPending = false; cycles(Anim.STRETCHING, 1) }
                greetPending != null && screenCalm && !charging -> {
                    val lines = greetPending!!
                    greetPending = null
                    greeting = true
                    say(lines[0], 6_000L, force = true)
                    holdUntil = System.currentTimeMillis() + 6_000L
                    greetAfter = lines.getOrNull(1)
                    cycles(Anim.WAVE, 1)
                }
                arrivePending -> { arrivePending = false; cycles(Anim.IDLE, 1) }
                pokePending -> { pokePending = false; cycles(pokeAnim, 1) }
                tapPending -> { tapPending = false; cycles(Anim.IDLE2, 1) }
                else -> pickActivity()
            }
            val (a, durationMs) = next
            // Decode the frames off the UI thread before the switch.
            if (a != null) withContext(Dispatchers.IO) {
                SpriteBank.frames(ctx, a)
                if (a == Anim.READING) SpriteBank.frames(ctx, Anim.RESEARCH_THINK)
                if (a == Anim.IDLE) SpriteBank.frames(ctx, Anim.IDLE2)
            }
            if (a != anim) {
                val previous = anim
                anim = a
                when (a) {
                    Anim.READING, Anim.WRITE -> Sound.play(if (Math.random() < 0.5) Sound.Sfx.PAGE1 else Sound.Sfx.PAGE2)
                    Anim.STRETCHING -> Sound.play(Sound.Sfx.YAWN)
                    else -> {}
                }
                // Speak on the important changes, sometimes on the others.
                val free = System.currentTimeMillis() > holdUntil
                if (free && (a.asleep || a == Anim.STRETCHING || previous == null ||
                    (a != null && bubble == null && Math.random() < 0.35))
                ) {
                    if (a != null) say(Story.bubble(a, forceTod ?: timeOfDayNow()))
                }
            }
            val token = interrupt
            if (a == null) {
                delay(1_000)
                continue
            }
            // Loop the animation for its duration (whole cycles, so it never stops mid-gesture).
            // Research alternates two sheets: she writes for two cycles, then looks up and thinks for one.
            val until = System.currentTimeMillis() + durationMs
            var cycle = 0
            val idleStart = (Math.random() * 2).toInt()
            loop@ while (true) {
                // Idle: her two idles take turns, starting with either one.
                val cur = when {
                    a == Anim.READING && cycle % 3 == 2 -> Anim.RESEARCH_THINK
                    a == Anim.IDLE && (cycle + idleStart) % 2 == 1 -> Anim.IDLE2
                    else -> a
                }
                anim = cur
                for (f in 0 until cur.frames) {
                    frame = f
                    delay(cur.ms(f))
                    if (interrupt != token) break@loop
                }
                // Purify ends on her smile, a brew on its result: hold it a moment.
                if (cur == Anim.PURIFY || cur in BREW_RESULTS) {
                    delay(1_800)
                    if (interrupt != token) break@loop
                }
                cycle++
                if (System.currentTimeMillis() >= until) break
            }
            anim = a
            if (greeting) {
                // The wave is over: the tutorial window may show, and a check-in line kept for after it is said now.
                greeting = false
                greetAfter?.let { sayCheckIn(it) }
                greetAfter = null
            }
        }
    }

    // Screenshot hook: level-up sparkles every few seconds.
    LaunchedEffect(loaded) {
        if (!loaded || startPanel != "levelup") return@LaunchedEffect
        while (isActive) {
            sparkleAt = seconds
            Sound.play(Sound.Sfx.SPELL)
            sayCheckIn(Story.levelUpLine(ctx))
            celebratePending = true
            interrupt++
            delay(4_000)
        }
    }

    // Pouic at home: asleep while Gogo sleeps; otherwise he sits and squeaks now and then,
    // and sometimes eats a fish or pounces instead (Raphael's Pouic sheet, 2026-12-09).
    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        while (isActive) {
            awaitForeground()
            if (anim.asleep) {
                pouicHomeFrame = (pouicHomeFrame + 1) % Anim.POUIC_SLEEP.frames
                delay(Anim.POUIC_SLEEP.frameMs)
            } else {
                pouicHomeFrame = 0
                pouicHomeAnim = Anim.POUIC_IDLE
                delay(2_000L + (Math.random() * 3_000).toLong())
                val roll = Math.random()
                // In Focus with the phone still, in a Scene, she sometimes dances (Raphael, 2026-12-10).
                val danceOk = mode == Mode.FOCUS && !walking && place != Places.TRAIL && !outing
                // While Gogo explores a Scene, Pouic keeps watch: one of her four looks around, never the same one
                // twice in a row, so each still feels new (Raphael, 2026-12-10).
                val lookOk = mode == Mode.EXPLORE && place != Places.TRAIL && !outing
                val move = when {
                    roll < 0.15 -> Anim.POUIC_EAT
                    roll < 0.25 -> Anim.POUIC_POUNCE
                    // Two dances now (Raphael, 2026-12-11): they take turns, so neither plays twice in a row.
                    danceOk && roll < 0.45 -> (if (lastPouicDance == Anim.POUIC_DANCE) Anim.POUIC_SWAY else Anim.POUIC_DANCE)
                        .also { lastPouicDance = it }
                    lookOk && roll < 0.75 -> POUIC_LOOKS.filter { it != lastPouicLook }.random().also { lastPouicLook = it }
                    else -> Anim.POUIC_IDLE
                }
                withContext(Dispatchers.IO) { SpriteBank.frames(ctx, move) }
                pouicHomeAnim = move
                // The sway is a short loop: it plays 3 times in a row to read as a dance.
                val loops = if (move == Anim.POUIC_SWAY) 3 else 1
                loop@ for (l in 0 until loops) for (f in 0 until move.frames) {
                    if (anim.asleep) break@loop
                    pouicHomeFrame = f
                    delay(move.ms(f))
                }
                pouicHomeFrame = 0
                pouicHomeAnim = Anim.POUIC_IDLE
            }
        }
    }

    // A dream cloud over sleeping Gogo: it grows slowly, pops quickly, then a pause before the next one.
    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        while (isActive) {
            awaitForeground()
            if (anim != Anim.SLEEPING) { cloudFrame = -1; delay(500); continue }
            delay(1_500L + (Math.random() * 1_500).toLong())
            for (f in 0 until CLOUD_FRAMES) {
                if (anim != Anim.SLEEPING) break
                cloudFrame = f
                delay(if (f < 5) 525L else 163L) // 25% slower with the animations (2026-12-08)
            }
            cloudFrame = -1
        }
    }

    // ---- permission requests
    val stepPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        stepPerm = it
        scope.launch { refresh() }
    }
    fun askSteps() = stepPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
    var noteOn by remember { mutableStateOf(DailyNote.enabled(ctx) && DailyNote.permitted(ctx)) }
    val notePermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        noteOn = it && DailyNote.enabled(ctx)
    }
    // Her one note a day needs the notification permission: asked once, after the welcome. Gogo explains first, on her
    // own scroll, and Android's prompt only comes if you say yes (a cold system prompt is usually refused, and Android
    // stops showing it after two refusals).
    var noteAsk by remember { mutableStateOf(false) }
    LaunchedEffect(showWelcome, tutPaused) {
        if (!showWelcome && !tutPaused && DailyNote.shouldAsk(ctx) && startPanel == null && startForce == Force.AUTO) {
            DailyNote.markAsked(ctx)
            noteAsk = true
        }
    }
    val healthLauncher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        scope.launch { refresh() }
    }
    fun askHealth() {
        when (healthStatus) {
            Health.Status.NOT_GRANTED -> try { healthLauncher.launch(Health.permissions) } catch (e: Exception) {}
            Health.Status.NEEDS_UPDATE -> try {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(
                    "market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"
                )).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) {}
            else -> {}
        }
    }
    fun openUsageAccess() {
        ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    // ---- derived numbers
    val s = snap
    // Nothing of the normal game moves during the tutorial (Raphael, 2026-12-11), live steps included.
    val liveSinceSync = if (tutPaused) 0L
        else if (s != null && s.lastCounter >= 0 && liveCounter > s.lastCounter) liveCounter - s.lastCounter else 0L
    // Steps today = real steps (synced + live) + Explore's idle steps; both count for everything.
    val realToday = GogoLog.realStepsToday(ctx) + liveSinceSync
    val stepsToday = realToday + idleToday
    val phoneMin = maxOf(s?.phoneMinutesToday ?: 0L, appMin)
    val researchToday = phoneMin.coerceAtMost(GogoLog.RESEARCH_MAX_MIN)
    val progress = (stepsToday.toFloat() / STEP_GOAL + phoneMin.toFloat() / PHONE_GOAL_MIN).coerceIn(0f, 1f)
    val outingSteps = GogoLog.pendingSteps(ctx) + liveSinceSync
    val outside = outing
    val exploreLv = Levels.exploration(GogoLog.explorerPoints(ctx) + liveSinceSync)
    val researchLv = Levels.research(GogoLog.researchMinutes(ctx, phoneMin))
    val nf = remember { java.text.NumberFormat.getIntegerInstance() }

    // ---- "new" markers: a menu glows until it's opened after something new arrived.
    val collection = remember(entries, crystals, craftTick) { Loot.collection(ctx) }
    // Everything ever found: the collection keeps used-up ingredients, and new finds get a dot.
    val ever = remember(entries, crystals, craftTick) { Loot.everFound(ctx) }
    val foundDisc = remember(entries) { Discoveries.found(ctx) }
    fun logIsNew(e: LogEntry) = e.time > seenLog && (e.time to e.signal) !in logTapped
    val logNew = entries.any { logIsNew(it) }
    // Gacha-style dots (Raphael, 2026-12-07): an item or discovery keeps its dot until it is looked at;
    // the menu keeps its dot while anything inside still has one.
    // An item at 0 never has a dot (nothing to look at), and what a lesson handed over counts as seen (Raphael, 2026-12-11).
    val givenItems = remember(entries, crystals, craftTick) { Seen.counts(prefs, "givenItems") }
    val newItemIds = ever.filter { (i, n) -> (collection[i] ?: 0) > 0 && n > maxOf(seenItems[i.id] ?: 0, givenItems[i.id] ?: 0) }
        .keys.map { it.id }.toSet()
    val newDiscIds = foundDisc.filter { it !in seenDisc }.toSet()
    val storyNew = remember(storyTick, entries, seenStory) { Chapter.storyKeys(ctx) - seenStory }
    val invNew = newItemIds.isNotEmpty() || (compShown == null && Companions.newIds(ctx).isNotEmpty()) || crystals.first + crystals.second > (seenItems[Seen.CRYSTALS] ?: 0)
    val grimNew = newDiscIds.isNotEmpty() || storyNew.isNotEmpty()
    val stepsKey = "${dayKey()}:"
    val stepsNew = stepsToday > 0 && stepsToday > (seenSteps.removePrefix(stepsKey).takeIf { seenSteps.startsWith(stepsKey) }?.toLongOrNull() ?: 0L)
    // Gacha-style dots (Raphael, 2026-12-08): what is new keeps its dot while its window is open,
    // and counts as seen once the window closes. Every window works the same way.
    fun seeInventory() {
        seenItems = seenItems + ever.entries.associate { (i, n) -> i.id to n } + (Seen.CRYSTALS to crystals.first + crystals.second)
        Seen.saveCounts(prefs, "seenItems", seenItems)
    }
    fun seeGrimoire() {
        seenDisc = seenDisc + foundDisc; Seen.saveIds(prefs, "seenDisc", seenDisc)
        seenStory = Chapter.storyKeys(ctx); Seen.saveIds(prefs, "seenStory", seenStory)
        storyOn = null
    }
    fun seeLog() { seenLog = entries.firstOrNull()?.time ?: seenLog; logTapped = emptySet(); prefs.edit().putLong("seenLog", seenLog).apply() }
    // An entry's dot clears as soon as it is tapped or opened (Raphael, 2026-12-09); a tab's or a menu's dot
    // clears once none of its entries has one left, since they are all worked out from the same sets.
    fun seeItem(id: String) {
        val n = ever.entries.firstOrNull { it.key.id == id }?.value ?: return
        seenItems = seenItems + (id to n); Seen.saveCounts(prefs, "seenItems", seenItems)
    }
    fun seeDisc(id: String) { seenDisc = seenDisc + id; Seen.saveIds(prefs, "seenDisc", seenDisc) }
    fun seeStoryKeys(keys: Set<String>) { seenStory = seenStory + keys; Seen.saveIds(prefs, "seenStory", seenStory) }
    fun seeSteps() { seenSteps = stepsKey + stepsToday; prefs.edit().putString("seenStepsMenu", seenSteps).apply() }
    fun closeLog() { showLog = false; seeLog() }
    fun closeSteps() {
        showSteps = false; seeSteps()
        if (chestRedsNow > 0) { chestCheerReds = chestRedsNow; interrupt++ }
        chestRedsNow = 0; chestPopup = null
    }
    /** "Found!" closed: one line from Gogo, then the library moment (Raphael, 2026-12-09). */
    fun closeFinds() {
        val f = findsShown ?: return
        findsShown = null
        sayCheckIn(Story.afterFind(f))
        libraryPending = true
        interrupt++
    }

    fun closeAll() {
        if (showLog) seeLog()
        if (showInventory) seeInventory()
        if (showGrimoire) seeGrimoire()
        if (showSteps) seeSteps()
        if (showCraft) Craft.markSeen(ctx)
        showLog = false; showSettings = false; showInventory = false; showGrimoire = false; showSteps = false; showMap = false; showCraft = false
        invOn = null; craftOn = null; grimoireOn = null
        prevWindows.clear()
    }

    // The last stretch to Mouhtsue (Raphael, 2026-12-11): once its window is read, steps, shakes and Explore time count,
    // from then on only. Each shake is 4 steps (8 reach Mouhtsue); Explore walks her on at the idle pace (about 67 a
    // minute). The first step or shake opens the still map, where the ley line grows with each one; reaching Mouhtsue
    // ends the tutorial.
    val legNow = remember(tutTick, atlasTick, craftTick) { Tutorial.step(ctx) == Tutorial.Step.LastLeg && Tutorial.legRead(ctx) }
    LaunchedEffect(legNow) {
        legOn = legNow
        if (!legNow) return@LaunchedEffect
        val base = Tutorial.legSteps(ctx)
        legCount.fill(0)
        var idle = 0.0
        legSteps = base
        var shakes = 0L
        while (isActive) {
            delay(200)
            if (mode == Mode.EXPLORE) idle += 0.2 * GogoLog.IDLE_STEPS_PER_MIN / 60.0
            val total = (base + maxOf(legCount[0], legCount[1]) + legCount[2] * Tutorial.SHAKE_STEPS + idle.toLong()).coerceAtMost(Tutorial.LEG)
            // A new shake brings the map back if the player closed it.
            if (legCount[2] > shakes) { shakes = legCount[2]; journeyClosed = false }
            if (total > legSteps) {
                legSteps = total
                withContext(Dispatchers.IO) { Tutorial.setLeg(ctx, total) }
                if (!journeyClosed && !journeyOn) { closeAll(); journeyOn = true }
            }
            if (total >= Tutorial.LEG) {
                withContext(Dispatchers.IO) { Tutorial.finishLeg(ctx) }
                journeyOn = true; journeyArrived = true
                Sound.play(Sound.Sfx.FOUND)
                delay(2_400) // the line reaches Mouhtsue and the fog lifts
                journeyOn = false; journeyArrived = false
                // The rest runs in the screen's scope: the ticks below end the last stretch, which restarts this
                // effect and would cancel it during the teleport, so the "Tutorial complete" scroll (and with it the
                // end of the tutorial and the chest lesson) never came (build 184).
                scope.launch {
                    // She teleports to Mouhtsue's first Scene (Raphael, 2026-12-11), with the usual input lock, and waves
                    // there the first time; the scroll waits until all of that is over.
                    val dest = Tutorial.MOUHTSUE_FIRST
                    if (place != dest) {
                        mapTeleport = dest; interrupt++
                        withTimeoutOrNull(20_000) { while (place != dest || teleActive || mapTeleport != null) delay(100) }
                    }
                    delay(400)
                    withTimeoutOrNull(12_000) { while (greetPending != null || greeting) delay(100) }
                    delay(500)
                    // Arriving ends the tutorial: its scroll, then the chest lesson.
                    if (Tutorial.rewardDue(ctx)) { questDot = false; cardLabel = Tutorial.TUT_DONE; chapterCard = true }
                }
                atlasTick++; tutTick++
                break
            }
        }
    }

    val craftNew = remember(entries, craftTick) { Craft.fresh(ctx) }
    fun openCraft() { Sound.play(Sound.Sfx.CLICK); closeAll(); showCraft = true }
    fun openLog() {
        Sound.play(Sound.Sfx.CLICK); closeAll(); showLog = true
    }
    fun openInventory() {
        Sound.play(Sound.Sfx.CLICK); closeAll(); showInventory = true
    }
    fun startBrew(r: Recipe) {
        if (Craft.startBrew(ctx, r)) {
            Sound.play(Sound.Sfx.SPELL)
            say(Trips.brewStart(r))
            brewWake = true
            crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
            craftTick++
            interrupt++
        }
    }
    fun openGrimoire() {
        Sound.play(Sound.Sfx.CLICK); closeAll(); showGrimoire = true
    }
    fun openSteps() {
        Sound.play(Sound.Sfx.CLICK); closeAll(); showSteps = true
    }
    fun reopenPrevious() { prevWindows.removeLastOrNull()?.invoke() }
    fun closeInventory() { showInventory = false; invOn = null; seeInventory(); reopenPrevious() }
    fun closeCraft() { showCraft = false; craftOn = null; Craft.markSeen(ctx); reopenPrevious() }
    fun closeGrimoire() { showGrimoire = false; newDiscovery = null; grimoireOn = null; seeGrimoire(); reopenPrevious() }
    /** Grimoire tea or potion page → its recipe in the Craft window; closing Craft comes back to the page. */
    fun grimoireToCraft(r: Recipe) {
        val page = r.unlock?.let { Discoveries.byId(it) }
        Sound.play(Sound.Sfx.CLICK)
        showGrimoire = false; grimoireOn = null; newDiscovery = null; seeGrimoire()
        prevWindows.add { grimoireOn = page; showGrimoire = true }
        craftOn = r; showCraft = true
    }
    /** Craft ingredient → that item in the Inventory; closing it comes back to Craft. */
    fun craftToItem(id: String) {
        val item = Loot.items.firstOrNull { it.id == id } ?: return
        val back = craftOn
        Sound.play(Sound.Sfx.CLICK)
        showCraft = false; craftOn = null; Craft.markSeen(ctx)
        prevWindows.add { craftOn = back; showCraft = true }
        invOn = item; showInventory = true
    }
    fun useBrew(r: Recipe) {
        Craft.use(ctx, r)?.let { line ->
            Sound.play(Sound.Sfx.FOUND)
            sayCheckIn(line)
            crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
            idleCap = GogoLog.idleCapToday(ctx)
            entries = GogoLog.entries(ctx)
            if (r.effect == Effect.DISCOVERY) {
                Discoveries.found(ctx).lastOrNull()?.let { Discoveries.byId(it) }?.let { d -> newDiscovery = d; discoveryPending = d }
            }
            if (brewReady == r) brewReady = null
            drinkAnim = if (Math.floorMod(r.id.hashCode(), 2) == 0) Anim.EATING else Anim.TEA2
            drinkPending = true
            craftTick++
            interrupt++
        }
    }

    // Android Back closes the window on top (Map and Inventory close their own small windows first); on the main screen it leaves.
    // The screen stays awake while she researches or explores with you watching, and may sleep while you walk:
    // a phone in a pocket must not press buttons (Raphael, 2026-12-08).
    LaunchedEffect(walking) {
        (ctx as? android.app.Activity)?.window?.let { w ->
            val flag = android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            if (walking) w.clearFlags(flag) else w.addFlags(flag)
        }
    }

    // The Turquoise Infusion lesson starts with Gogo spotting the recipe (Raphael, 2026-12-11): her line, then the pop-up.
    val infusionReady = remember(place, chestsPending, tutTick, outing) { !outing && Tutorial.infusionDue(ctx, place, chestsPending) && !Tutorial.flag(ctx, "infSaid") }
    LaunchedEffect(infusionReady, storyShown == null, chapterCard) {
        if (!infusionReady || storyShown != null || chapterCard) return@LaunchedEffect
        delay(1_500)
        say(Tutorial.INFUSION_LINE, force = true)
        delay(2_500)
        Tutorial.setFlag(ctx, "infSaid")
        tutTick++
    }
    // Arriving in a Scene with mending left: Gogo says what to do, once per visit (Raphael, 2026-12-10).
    val nudged = remember { mutableSetOf<String>() }
    LaunchedEffect(place) {
        if (place == Places.TRAIL || !Tutorial.done(ctx) || !Mend.mendable(place) || Mend.full(ctx, place) || place.id in nudged) return@LaunchedEffect
        if (Tutorial.infusionDue(ctx, place, chestsPending) || Tutorial.infusionOn(ctx)) return@LaunchedEffect
        delay(4_000)
        nudged += place.id
        say("This place needs mending. Turquoise crystals in its Magic Circle will do it. Tap the card at the top left to see what it needs.")
    }
    // During a teleport nothing responds, Back included (input lock, Raphael 2026-12-10).
    val teleLock = teleActive || (mapTeleport != null && !outing)
    LaunchedEffect(teleLock) { if (!teleLock) teleSkip = false }
    BackHandler(enabled = !showWelcome && walkPage == null && !teleLock) {
        when {
            askStepsForExplore -> askStepsForExplore = false
            brewAsk != null -> brewAsk = null
            useAsk != null -> useAsk = null
            mendOpen -> mendOpen = false
            noteAsk -> noteAsk = false
            eraseAsk -> eraseAsk = false
            leyInfo -> leyInfo = false
            showModes -> showModes = false
            replay != null -> replay = null
            away != null -> away = null
            compShown != null -> { Companions.shown(ctx); compShown = null; tutTick++ }
            findsShown != null -> closeFinds()
            chapterCard -> closeCard()
            storyShown != null -> talkSkip++
            narrText != null -> talkTap++
            showGrimoire -> closeGrimoire()
            showCraft -> closeCraft()
            showInventory -> closeInventory()
            showSteps -> closeSteps()
            showSettings -> showSettings = false
            showMap -> { showMap = false; mapFocus = null }
            showLog -> closeLog()
            // Main screen: leaving stops research, so it takes a second press (Raphael, 2026-12-08).
            System.currentTimeMillis() - backArmedAt < 2_500 -> { backArmedAt = 0L; (ctx as? android.app.Activity)?.moveTaskToBack(true) }
            else -> { backArmedAt = System.currentTimeMillis(); showBanner("Press Back again to leave Gogo", always = true) }
        }
    }

    // The top centre has one bar at a time (the Trail's ley line; the Scene search sits at the bottom), and the cards and notes that pop up
    // there go under it, never on it (Raphael, 2026-12-10: a discovery card covered the ley line bar).
    val topBarUp = place == Places.TRAIL && !(showGrimoire || showCraft || showInventory || showSteps || showSettings || showLog || showMap)
    val belowBar = if (topBarUp) 58.dp else 0.dp
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val density = LocalDensity.current
        val screen = with(density) { Size(maxWidth.toPx(), maxHeight.toPx()) }
        val scene = remember(screen, place) { SceneLayout(screen, place) }

        val b = bgs[place]
        if (!loaded || b == null) {
            Text("Gogo is putting the kettle on…", color = Color.White, modifier = Modifier.align(Alignment.Center))
            return@BoxWithConstraints
        }

        val a = anim
        val sprite = if (a != null) SpriteBank.frames(ctx, a).let { it[frame % it.size] } else null
        val pouicAnim = when {
            outside -> if (pouicRight) Anim.POUIC_WALK_RIGHT else Anim.POUIC_WALK_LEFT
            a.asleep -> Anim.POUIC_SLEEP
            else -> pouicHomeAnim
        }
        val pouicSprite = if (pouic && a != null && a != Anim.TELEPORTING) {
            SpriteBank.frames(ctx, pouicAnim).let { it[(if (outside) pouicFrame else pouicHomeFrame) % it.size] }
        } else null
        val pouicDrawX = if (outside) pouicX else POUIC_HOME_DX
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(a, scene, offsetX) {
                    detectTapGestures { p ->
                        // While she tells the story, a tap anywhere on the scene moves it on.
                        if (talkLine != null) { talkTap++; return@detectTapGestures }
                        if (a != null && a != Anim.TELEPORTING && scene.spriteRect(a, offsetX).contains(p)) {
                            Sound.play(Sound.Sfx.TAP)
                            if (a.asleep) { say(Story.sleepyTap()); stirPending = charging; interrupt++ }
                            else if (a.pokeable && !outing && !walking && System.currentTimeMillis() > pokeQuietUntil) {
                                // Her tap reaction, then a few quiet seconds so tapping again doesn't restart it.
                                // Two reactions, taking turns at random: the cape check or a wave hello.
                                val r = if (Math.random() < 0.5) Anim.TAP else Anim.WAVE
                                pokeAnim = r
                                pokeQuietUntil = System.currentTimeMillis() + r.loopMs + 4_000
                                say(if (r == Anim.WAVE) Story.tapHello() else Story.poked())
                                pokePending = true
                                interrupt++
                            }
                            // During a story beat (a find, a level-up, a spell...) or on a walk: just the tap sound.
                        }
                    }
                }
        ) {
            val ta = trailArt
            if (place == Places.TRAIL && ta != null) {
                drawTrail(scene, ta, tod, seconds, trailScroll, sprite, a, pouicSprite, pouicAnim, pouicDrawX,
                    puddleAt?.let { it - trailScroll })
            } else {
                val ashOn = Mend.mendable(place) && place != Places.TEA_GARDEN && ashReach.value < 7.9f
                drawScene(scene, b, tod, sprite, a, seconds, offsetX, flip, pouicSprite, pouicAnim, pouicDrawX,
                    ash = if (ashOn) AshLayer(ashArt?.takeIf { it.first == place }?.second, ashReach.value, Color(Mend.damage(place).tint),
                        unlit = if (Mend.damage(place) == Mend.Damage.ASH) 0.5f else 0f) else null)
            }
            if (a == Anim.SLEEPING && cloudFrame >= 0) {
                drawDreamCloud(scene, SpriteBank.cloud(ctx)[cloudFrame], offsetX, tod)
            }
            val since = seconds - sparkleAt
            if (since in 0f..SPARKLE_S && a != null) drawSparkles(scene.spriteRect(a, offsetX), since)
        }

        // Plaque, buttons and bars follow the "Interface size" setting.
        val hudDensity = Density(density.density * uiScale, density.fontScale)
        CompositionLocalProvider(LocalDensity provides hudDensity) {
        // Title
        val dest = trailTo
        TitlePlaque(
            if (place != Places.TRAIL) place.name else if (dest == null || trailExploring) "Into the Fog" else "On the Trail",
            "Chapter 1 · ${tod.label} · ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clockNow))}",
            Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 10.dp),
            onMap = {
                Sound.play(Sound.Sfx.CLICK); closeAll()
                if (Tutorial.wantsMouhtsue(ctx)) mapFocus = Atlas.FOREST
                else if (Tutorial.wantsHome(ctx) || Tutorial.teaLessonOn(ctx)) mapFocus = Atlas.HOME
                showMap = true
            },
            // The quest scroll: what the current quest asks, and the goals reached so far.
            onQuest = if (!Chapter.started(ctx)) null else ({
                Sound.play(Sound.Sfx.CLICK); closeAll()
                Chapter.setQuestNote(ctx, null)
                cardLabel = when {
                    Tutorial.rewardDue(ctx) -> Tutorial.TUT_DONE
                    Tutorial.kamonCardDue(ctx) -> Tutorial.QUEST_DONE
                    else -> questTag
                }
                questTag = null
                questDot = false
                chapterCard = true
            }),
            questNew = questTag != null || questDot,
        )
        // The top centre has one bar at a time (the Trail's ley line or a search), and the cards and notes that pop up
        // there go under it, never on it (Raphael, 2026-12-10: a discovery card covered the ley line bar).
        val panelOpen = showGrimoire || showCraft || showInventory || showSteps || showSettings || showLog || showMap
        // The Mending Circle: a small button under the title while this Scene still has ash.
        if (place != Places.TRAIL && !outing && Mend.mendable(place) &&
            !(Tutorial.kamonLocked(ctx) && Atlas.locationOf(place)?.id == Atlas.HOME_ID)) {
            val ms = remember(place, mendTick, storyTick, crystals) { Mend.stage(ctx, place) }
            if (ms < Mend.STAGES) {
                // After the tutorial, a Scene with work left says so clearly (Raphael, 2026-12-10): a card with the
                // job, a stage bar and what the next stage needs; its gold edge pulses until the Scene is done.
                val need = remember(place, mendTick, storyTick, crystals) { Mend.blocker(ctx, place) ?: "Ready: tap to set ${Mend.cost(ctx, place)} turquoise crystals." }
                val glow by rememberInfiniteTransition(label = "mendCard").animateFloat(0.35f, 1f,
                    infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "mendGlow")
                Column(Modifier.align(Alignment.TopStart).padding(start = 22.dp, top = 128.dp).width(236.dp)
                    .tutorialTarget("mend").clip(RoundedCornerShape(12.dp)).background(HudBrown.copy(alpha = 0.92f))
                    .border(2.dp, Gold.copy(alpha = glow), RoundedCornerShape(12.dp))
                    .clickable {
                        Sound.play(Sound.Sfx.CLICK)
                        // The teleport-home lesson ends here: the Mending Circle's own window takes over.
                        if (Tutorial.teaLessonOn(ctx)) { Tutorial.seeFirst(ctx, Tutorial.TEA_LESSON); tutTick++ }
                        mendOpen = true
                    }.padding(horizontal = 12.dp, vertical = 7.dp)) {
                    Text("✦ ${Mend.damage(place).action}", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.height(3.dp))
                    GoldBar(ms / Mend.STAGES.toFloat(), BarColor.TEAL, height = 8.dp)
                    Spacer(Modifier.height(3.dp))
                    Text("Stage ${ms + 1} of ${Mend.STAGES} · $need", color = HudCream.copy(alpha = 0.85f), fontSize = 12.sp, lineHeight = 14.sp)
                }
            }
        }
        // What to do in this Scene (Raphael, 2026-12-11: after the tutorial, players arrived in the Lantern Grove and
        // didn't know what to do). Game-craft rule: always show the next concrete action. A hint at the top centre, the
        // freest spot on every Scene; it never takes a tap, and steps aside while the player is already doing it.
        val researchDone = researchToday >= GogoLog.RESEARCH_MAX_MIN
        val hereJob = remember(place, mendTick, storyTick, crystals, mode, chestsPending, researchDone, outing, tutTick, craftTick, atlasTick) {
            if (outing) null else Guide.here(ctx, place, mode, chestsPending, researchDone)
        }
        val tutOver = remember(tutTick, storyTick) { Tutorial.done(ctx) }
        if (hereJob != null && !hereJob.doing && !panelOpen && tutPurify == null && !infusePending) {
            val glow by rememberInfiniteTransition(label = "hereHint").animateFloat(0.45f, 1f,
                infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "hereGlow")
            Column(Modifier.align(Alignment.TopCenter).padding(top = 12.dp).widthIn(max = 330.dp)
                .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.55f))
                .border(1.5.dp, Color(0xFF6FD0D0).copy(alpha = glow), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✦ ${hereJob.title.uppercase()}", color = Color(0xFF8FE3DF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text(hereJob.action, color = Color.White, fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center)
            }
        }
        // The crystals in the bag, always on show after the tutorial (Raphael, 2026-12-11), left of the menu column.
        if (tutOver && !panelOpen) Column(Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 96.dp),
            horizontalAlignment = Alignment.End) {
            Row(Modifier.clip(RoundedCornerShape(14.dp))
                .background(HudBrown.copy(alpha = 0.88f)).border(1.5.dp, Gold.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                .clickable { Sound.play(Sound.Sfx.CLICK); openInventory() }.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ui_ic_crystal), "Red crystals", Modifier.size(22.dp), colorFilter = RedCrystal)
                Text(" ${crystals.first}", color = HudCream, fontWeight = FontWeight.Bold, fontSize = 15.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                Spacer(Modifier.width(12.dp))
                Image(painterResource(R.drawable.ui_ic_crystal), "Turquoise crystals", Modifier.size(22.dp))
                Text(" ${crystals.second}", color = HudCream, fontWeight = FontWeight.Bold, fontSize = 15.sp, style = TextStyle(fontFeatureSettings = "lnum"))
            }
            // How many red crystals this Location still hides (Raphael, 2026-12-11). Not on a Trail, where there's no end.
            val hereLoc = Atlas.locationOf(place)
            if (hereLoc != null && place != Places.TRAIL) {
                val left = remember(atlasTick, hereLoc, crystals) { Atlas.poolLeft(ctx, hereLoc) }
                Text(if (left > 0) "Red crystals left here: $left" else "No red crystals left here",
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "lnum"),
                    modifier = Modifier.padding(top = 3.dp).clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
        // On a Trail: where she's going, and how far. Hidden behind open windows (it peeked over the Crafting scroll).
        if (place == Places.TRAIL && !panelOpen) {
            val frac = if (dest != null && !trailExploring) ((outingSteps - trailStartSteps).toFloat() / TRAIL_STEPS).coerceIn(0f, 1f)
                else Atlas.leyFrac(ctx, GogoLog.explorerPoints(ctx) + liveSinceSync)
            val label = when {
                dest == null && Atlas.lineChoiceDue(ctx) ->
                    "${nf.format(Atlas.stepsSaved(ctx, GogoLog.explorerPoints(ctx) + liveSinceSync))} steps saved · pick your next Ley Line"
                dest == null -> "The curse blocks the way… she walks the edge of the fog"
                trailExploring -> "Ley line toward ${dest.name}"
                else -> "${here.name}  →  ${dest.name}"
            }
            // Tap: how many steps are left, and what makes the line grow (Raphael, 2026-12-10).
            Column(Modifier.align(Alignment.TopCenter).padding(top = 14.dp).width(260.dp)
                .clip(RoundedCornerShape(12.dp)).background(HudBrown.copy(alpha = 0.85f))
                .clickable { Sound.play(Sound.Sfx.CLICK); if (Atlas.lineChoiceDue(ctx)) lineAsk = true else leyInfo = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                GoldBar(frac, BarColor.TEAL, height = 9.dp)
            }
        }

        // Menu buttons, right side
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).tutorialTarget("menu")
                .alpha(if (teleLock) 0.55f else 1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // No red dots during the tutorial: they come back with its reward.
            // Each menu marks its first-time hint as seen when it opens.
            Box(Modifier.tutorialTarget("steps")) { Medallion(R.drawable.ui_ic_steps, "Steps", badge = (stepsNew || chestsPending > 0) && !tutPaused) { Tutorial.seeFirst(ctx, "steps"); tutTick++; openSteps() } }
            Box(Modifier.tutorialTarget("log")) { Medallion(R.drawable.ui_ic_quill, "Log", badge = logNew && !tutPaused) { Tutorial.seeFirst(ctx, "log"); tutTick++; openLog() } }
            Box(Modifier.tutorialTarget("inv")) { Medallion(R.drawable.ui_ic_bag, "Inventory", badge = invNew && !tutPaused) { Tutorial.seeFirst(ctx, "inv"); tutTick++; openInventory() } }
            // From the menu the Grimoire opens on its Story tab, even right after a discovery (its tab keeps the dot).
            Box(Modifier.tutorialTarget("grim")) { Medallion(R.drawable.ui_ic_grimoire, "Grimoire", badge = grimNew && !tutPaused) {
                Tutorial.grimIds(storyNew.isNotEmpty(), newDiscIds.mapNotNull { Discoveries.byId(it)?.kind }).forEach { Tutorial.seeFirst(ctx, it) }
                tutTick++; newDiscovery = null; openGrimoire()
            } }
            Box(Modifier.tutorialTarget("craft")) { Medallion(R.drawable.ui_ic_craft, "Craft", badge = craftNew && !tutPaused) { Tutorial.seeFirst(ctx, "craft"); tutTick++; openCraft() } }
            Medallion(R.drawable.ui_ic_settings, "Settings") { Sound.play(Sound.Sfx.CLICK); closeAll(); showSettings = true }
        }
        }

        // Speech bubble above Gogo's hat
        val storyLine = talkLine
        val bubbleText = storyLine ?: bubble
        if (bubbleText != null && a != null && a != Anim.TELEPORTING) {
            val cx = scene.feetX(offsetX)
            val top = scene.headTop(a)
            // Story lines are longer: a wider bubble, with a small arrow to say "tap for more".
            val maxW = with(density) { (if (storyLine != null) 340.dp else 240.dp).roundToPx() }
            Box(
                Modifier
                    .layout { m, c ->
                        val p = m.measure(c.copy(minWidth = 0, minHeight = 0, maxWidth = maxW))
                        layout(c.maxWidth, c.maxHeight) {
                            p.place((cx - p.width / 2f).toInt(), (top - p.height - 10).toInt().coerceAtLeast(8))
                        }
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(Paper)
                    .border(1.5.dp, Gold, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Column {
                    Text(bubbleText, color = HudBrown, fontSize = 17.sp, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                        lineHeight = 19.sp, style = TextStyle(fontFeatureSettings = "lnum"))
                    if (storyLine != null) Text("▸", color = Gold, fontSize = 14.sp, modifier = Modifier.align(Alignment.End))
                }
            }
        }

        /** The switch moves to [m]: what she says, the first-time asks, and the manual's first opening. */
        fun switchMode(m: Mode) {
            stayPut = false
            setAutoExplore(false)
            mode = m
            GogoLog.setMode(ctx, m)
            tutTick++
            Sound.play(Sound.Sfx.CLICK)
            val brewing = Craft.brewing(ctx) != null
            if (System.currentTimeMillis() > holdUntil) say(when {
                m == Mode.FOCUS -> Trips.modeFocus()
                brewing -> Trips.brewWaits()
                !idleCapped && Tutorial.done(ctx) && Atlas.roam(ctx) == Atlas.Roam.AREA -> Trips.searchArea()
                else -> Trips.modeExplore(idleCapped)
            })
            // First Explore without step permission: ask once, with the reason.
            if (m == Mode.EXPLORE && !stepPerm && Signals.hasStepSensor(ctx) && !prefs.getBoolean("askedStepsExplore", false)) {
                prefs.edit().putBoolean("askedStepsExplore", true).apply()
                askStepsForExplore = true
            }
            // The first mode change after the tutorial opens the explanation once.
            if (Tutorial.done(ctx) && !prefs.getBoolean("modesHelpSeen", false)) {
                prefs.edit().putBoolean("modesHelpSeen", true).apply()
                manualAt = "core"
                showModes = true
            }
            interrupt++
        }

        // Bottom left: the research still and the step dial.
        CompositionLocalProvider(LocalDensity provides hudDensity) {
        Row(Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 8.dp), verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            // The Undisturbed bonus also speeds up Research: its gauge says so while it is on.
            Distillery(researchLv.frac, "Research Lv ${researchLv.level}" + if (undisturbed && mode == Mode.FOCUS && !walking && !outside) " · +25%" else "",
                if (researchLv.max) "Max level" else "${nf.format(researchLv.intoLevel)} / ${nf.format(researchLv.span)} min",
                active = !outside && !walking && mode == Mode.FOCUS, onClick = { openSteps() })
            val modeSub = when {
                walking -> "Walking with you · ${nf.format(stepsToday)} steps"
                autoExplore -> "Finishing the walk, then back to Focus"
                mode == Mode.FOCUS && charging -> "Napping while the phone charges"
                // Purifying has no daily cap (Raphael, 2026-12-11): only Research levels stop at 6 h.
                mode == Mode.FOCUS && researchToday >= GogoLog.RESEARCH_MAX_MIN ->
                    if (crystals.first > 0) "Research done for today · still purifying" else "Research done for today (6 h)"
                mode == Mode.FOCUS -> if (outside) "Heading home to research…" else "Researching · ${Story.duration(researchToday)} today"
                searchAt != null && !outing -> "Searching ${place.inText}"
                !idleCapped -> "Exploring · ${nf.format(idleToday)} / ${nf.format(idleCap)} idle steps" +
                    if (clockNow < GogoLog.idleFastUntil(ctx)) " · ×2" else ""
                // The shake only works once she is back from the Trail (build 89 showed it while she still walked).
                outing -> "Legs tired · heading back"
                else -> "Legs tired · shake to teleport"
            }
            // Purification on show (Raphael, 2026-12-09: "a clear progress bar"): the tutorial's, or Focus turning
            // research minutes into the next turquoise crystal.
            val tp = tutPurify
            val purifyMin = remember(clockNow, crystals) { GogoLog.purifyMinutes(ctx).coerceIn(0, GogoLog.PURIFY_MIN) }
            val purifyBar = when {
                tp != null -> (if (tp >= 1f) "The crystal is pure!" else "Purifying the red crystal") to tp
                mode == Mode.FOCUS && crystals.first > 0 && !Tutorial.paused(ctx) ->
                    "Purifying a red crystal · $purifyMin / ${GogoLog.PURIFY_MIN} min" to purifyMin / GogoLog.PURIFY_MIN.toFloat()
                else -> null
            }
            // Searching a Scene sits in the same place above the switch (Raphael, 2026-12-11). Search only runs in
            // Explore and purifying only in Focus, so the two never meet; if they ever did, purifying wins.
            val sa = searchAt
            val searchBar = if (TestHooks.searchDemo) "Path to the Tea Garden" to 0.4f
                else if (legOn) "Ley line to Mouhtsue · ${Tutorial.LEG - legSteps} steps left" to legSteps / Tutorial.LEG.toFloat()
                else if (sa != null && sa == place && !outing && mode == Mode.EXPLORE) {
                    val nx = Atlas.locationOf(sa)?.let { Atlas.nextLocked(ctx, it) }
                    (if (searchFrac >= 1f) "Found it!" else if (nx != null) "Path to ${nx.inText}"
                        else "Red crystal · ${Atlas.locationOf(sa)?.let { Atlas.poolLeft(ctx, it) } ?: 0} left here") to searchFrac
                } else null
            ModeSwitch(mode, modeSub, realToday >= GogoLog.WALK_BOOST_STEPS, progress = purifyBar, search = searchBar,
                undisturbed = undisturbed && mode == Mode.FOCUS && !walking && !outside,
                focusHome = outing && mode == Mode.EXPLORE && Tutorial.done(ctx),
                roam = if (mode == Mode.EXPLORE && Tutorial.done(ctx) && !autoExplore) when (Atlas.roam(ctx)) {
                    Atlas.Roam.AREA -> "Local area"
                    Atlas.Roam.TRAIL -> "Trail"
                    null -> null
                } else null,
                onRoam = { Sound.play(Sound.Sfx.CLICK); roamAsk = true },
                searchPrompt = if (legOn && !journeyOn) "Shake your phone or walk with it to reach Mouhtsue" else null) { m ->
                if (m == mode && autoExplore) {
                    // Explore tapped during a walk that switched it on: stay in Explore afterwards.
                    setAutoExplore(false)
                    Sound.play(Sound.Sfx.CLICK)
                    say("Then I'll keep exploring after this walk!")
                    interrupt++
                } else if (m == Mode.EXPLORE && Tutorial.done(ctx) && !walking && !outing && place != Places.TRAIL &&
                    (m == mode || Atlas.roam(ctx) == null || (Atlas.roam(ctx) == Atlas.Roam.AREA && !Atlas.areaWork(ctx, here)))) {
                    // Search here, or go on a Trail (Raphael, 2026-12-11)? Asked the first time, then remembered; a tap
                    // on Explore while it is on (or on the choice tag above the switch) asks again. With nothing left
                    // to search here, she sets out and the player is told why.
                    Sound.play(Sound.Sfx.CLICK)
                    if (Atlas.areaWork(ctx, here)) roamAsk = true
                    else {
                        Atlas.setRoam(ctx, Atlas.Roam.TRAIL)
                        if (m != mode) switchMode(m)
                        areaEmpty = here
                    }
                } else if (m == mode) {
                    // Already on: nothing changes, but the tutorial looks again at what it should say.
                    tutTick++
                } else {
                    if (m == Mode.FOCUS && outing && Tutorial.done(ctx) && !Tutorial.seenFirst(ctx, Tutorial.FOCUS_HOME_HINT)) focusHomeDue = true
                    switchMode(m)
                }
            }
            val helpGlow = remember(tutTick, atlasTick, storyTick) { !Tutorial.done(ctx) }
            // A dot and a pulse while a page of the manual has opened and hasn't been read (Raphael, 2026-12-10).
            val manualNew = remember(tutTick, atlasTick, storyTick, entries, researchLv.level, manualTick) {
                Manual.unread(ctx, researchLv.level).isNotEmpty()
            }
            ModesHelpButton(Modifier.padding(bottom = 18.dp), highlight = helpGlow, unread = manualNew) {
                Sound.play(Sound.Sfx.CLICK)
                prefs.edit().putBoolean("modesHelpSeen", true).apply()
                manualAt = null
                showModes = true
            }
        }
        }

        if (roamAsk) RoamAsk(here, Atlas.nextLocked(ctx, here), Atlas.poolLeft(ctx, here), Atlas.roam(ctx),
            onPick = { r ->
                roamAsk = false
                Atlas.setRoam(ctx, r)
                stayPut = false
                if (mode != Mode.EXPLORE) switchMode(Mode.EXPLORE)
                else {
                    Sound.play(Sound.Sfx.CLICK)
                    if (System.currentTimeMillis() > holdUntil) say(if (r == Atlas.Roam.AREA) Trips.searchArea() else Trips.modeExplore(idleCapped))
                    interrupt++
                }
            },
            onCancel = { roamAsk = false })
        // The next ley line waits for a pick (Raphael, 2026-12-11): asked once each time the app comes up, when no
        // lesson or window is in the way; the Trail bar and the map ask too.
        val lineDue = remember(atlasTick, entries, tutTick, isResumed) {
            Tutorial.done(ctx) && Tutorial.chestLessonDone(ctx) && (Tutorial.flag(ctx, "infDone") || Mend.full(ctx, Places.GROVE)) &&
                Atlas.lineChoiceDue(ctx)
        }
        LaunchedEffect(isResumed) { if (!isResumed) lineOffered = false }
        if (lineDue && !lineOffered && isResumed && !titleUp && !(showGrimoire || showCraft || showInventory || showSteps || showSettings || showLog) && !roamAsk && !showMap && !chapterCard && storyShown == null) {
            LaunchedEffect(Unit) { delay(1_200); lineOffered = true; lineAsk = true }
        }
        if (lineAsk && lineDue) {
            val pts = GogoLog.explorerPoints(ctx) + liveSinceSync
            LineAsk(Atlas.frontier(ctx), Atlas.stepsSaved(ctx, pts), Atlas.leySpan(ctx) ?: 0L,
                onPick = { loc ->
                    lineAsk = false
                    Sound.play(Sound.Sfx.CLICK)
                    Atlas.setTarget(ctx, loc.id)
                    atlasTick++
                    showBanner("The Ley Line grows toward ${loc.name}!", always = true)
                    // The saved steps count at once: if they are enough, the Location opens now.
                    scope.launch { refresh(liveCounter.takeIf { it >= 0 }, holdWalk = walking || outing); atlasTick++ }
                },
                onLater = { lineAsk = false })
        }
        // Nothing left to dig here: once a window that says where more red crystals are, then a short note each time.
        val empty = areaEmpty
        if (empty != null) LaunchedEffect(empty) {
            if (Tutorial.seenFirst(ctx, Tutorial.AREA_EMPTY_HINT)) {
                showBanner("No red crystals left in ${empty.name} · Gogo goes on a Trail to find more", always = true)
                areaEmpty = null
            }
            tutTick++
        }

        if (showModes) ManualBook(manualAt, researchLv.level, mode, onClose = { showModes = false; manualTick++ },
            onRead = { manualTick++ })

        if (showMap) {
            val points = GogoLog.explorerPoints(ctx) + liveSinceSync
            val trailFrac = if (trailTo != null && !trailExploring) ((outingSteps - trailStartSteps).toFloat() / TRAIL_STEPS).coerceIn(0f, 1f) else 0f
            val st = remember(atlasTick, entries, here, place, outing, researchLv.level, mode, trailTo, (trailFrac * 50).toInt(), (points / 25)) {
                MapState(
                    opened = Atlas.opened(ctx), here = here, target = Atlas.target(ctx), next = Atlas.nextLocation(ctx),
                    leyFrac = Atlas.leyFrac(ctx, points), toNext = Atlas.pointsToNext(ctx, points),
                    explorerLv = exploreLv.level, researchLv = researchLv.level,
                    stay = Atlas.stay(ctx), stayScene = Atlas.stayScene(ctx),
                    currentScene = place.takeIf { it != Places.TRAIL }, outing = outing,
                    mode = mode, legsTired = mode == Mode.EXPLORE && idleCapped,
                    heading = trailTo?.takeIf { outing && !trailExploring } ?: Atlas.byId(Atlas.target(ctx))?.takeIf { it.id != here.id },
                    onTrail = place == Places.TRAIL, trailFrom = here, trailTo = trailTo, trailFrac = trailFrac,
                    trailExploring = trailExploring, leySpan = Atlas.leySpan(ctx), homeLocked = Tutorial.kamonLocked(ctx), noWalk = !Tutorial.done(ctx),
                    quest = if (Tutorial.questActive(ctx)) emptyMap() else Guide.locations(ctx, researchLv.level)
                        .associateWith { Guide.at(ctx, it, researchLv.level) },
                )
            }
            MapPanel(
                st, focus = mapFocus,
                onTarget = {
                    Atlas.setTarget(ctx, it)
                    atlasTick++
                    // A ley line picked in the fog: the steps saved for it count now, and may open it at once.
                    scope.launch { refresh(liveCounter.takeIf { c -> c >= 0 }, holdWalk = walking || outing); atlasTick++ }
                },
                onWalkThere = { id ->
                    Sound.play(Sound.Sfx.CLICK)
                    Atlas.setTarget(ctx, id)
                    // Walking somewhere is a Trail: Explore sets out, it doesn't stay to search here.
                    Atlas.setRoam(ctx, Atlas.Roam.TRAIL)
                    stayPut = false
                    atlasTick++
                    // Picked on the Map: Explore stays on after this walk, even if your steps switched it on.
                    setAutoExplore(false)
                    if (mode != Mode.EXPLORE) {
                        mode = Mode.EXPLORE
                        GogoLog.setMode(ctx, Mode.EXPLORE)
                    }
                    Atlas.byId(id)?.let { if (System.currentTimeMillis() > holdUntil) say(Trips.walkThere(it.name, idleCapped)) }
                    interrupt++
                    showMap = false
                },
                onTeleport = { p ->
                    Sound.play(Sound.Sfx.CLICK)
                    if (outing) trailTeleAsk = p
                    else {
                        mapTeleport = p
                        interrupt++
                    }
                    showMap = false
                },
                onPin = { p ->
                    Sound.play(Sound.Sfx.CLICK)
                    Atlas.setStay(ctx, p != null)
                    if (p != null) Atlas.setStayScene(ctx, p)
                    atlasTick++
                },
                onClose = { showMap = false; mapFocus = null },
            )
        }

        if (showLog) {
            SidePanel("Gogo's log", onClose = { closeLog() }) {
                var logTab by remember { mutableStateOf(LogTab.ALL) }
                FileTabs(LogTab.entries.map { t -> FileTab(t.name, t.label, dot = entries.any { logIsNew(it) && t.has(it) }) },
                    logTab.name, onSelect = { logTab = LogTab.valueOf(it) })
                Spacer(Modifier.height(6.dp))
                LogList(remember(entries, logTab) { entries.filter { logTab.has(it) } }, logTab, ::logIsNew) { e ->
                    Sound.play(Sound.Sfx.CLICK)
                    logTapped = logTapped + (e.time to e.signal)
                    // A line opens what it is about, over the log; closing it comes back to the log (Raphael, 2026-12-08).
                    // Discovery → its Grimoire page, finds → the best one in the Inventory, a brew → Craft, a chest → the crystals.
                    // Walks without finds, naps, research and the rest replay their animation.
                    val d = if (e.kind == Kind.DISCOVERY) e.items.firstOrNull()?.let { Discoveries.byId(it) } else null
                    val finds = if (e.kind == Kind.WALK || e.kind == Kind.PHONE || e.kind == Kind.DAY)
                        e.items.mapNotNull { id -> Loot.items.firstOrNull { it.id == id } } else emptyList()
                    when {
                        d != null -> { grimoireOn = d; showGrimoire = true }
                        finds.isNotEmpty() -> { invOn = finds.maxByOrNull { it.rarity }; showInventory = true }
                        e.kind == Kind.CRAFT -> { craftOn = Craft.byId(e.items.firstOrNull()); showCraft = true }
                        e.kind == Kind.CHEST && !e.signal.contains("research") -> { invOn = null; showInventory = true }
                        e.kind == Kind.LEVEL && e.signal.startsWith("New Location: ") -> {
                            mapFocus = Atlas.playable.firstOrNull { it.name == e.signal.removePrefix("New Location: ") }
                            closeAll(); showMap = true
                        }
                        else -> replay = e
                    }
                }
            }
        }
        replay?.let { e -> LogReplay(e) { replay = null } }
        if (showInventory) {
            InventoryPanel(collection, ever.keys, exploreLv, researchLv, crystals.first, crystals.second, newItemIds,
                onClose = { closeInventory() }, startOn = invOn,
                crystalsNew = crystals.first + crystals.second > (seenItems[Seen.CRYSTALS] ?: 0), onSeen = { seeItem(it) })
        }
        if (showSteps) {
            StepsPanel(stepsToday, exploreLv, progress, researchToday, chestsPending, realToday, idleToday, realToday >= GogoLog.WALK_BOOST_STEPS,
                onClose = { closeSteps() }, research = researchLv,
                lesson = !Tutorial.chestLessonDone(ctx),
                onOpenChest = {
                    if (chestPopup == null) {
                        val reds = GogoLog.openChest(ctx)
                        if (reds > 0) {
                            Sound.play(Sound.Sfx.FOUND)
                            chestsPending = GogoLog.pendingChests(ctx)
                            crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                            entries = GogoLog.entries(ctx)
                            chestRedsNow += reds
                            chestPopup = reds
                        }
                    }
                })
            chestPopup?.let { reds ->
                val last = chestsPending == 0
                val lesson = !Tutorial.chestLessonDone(ctx)
                ChestPopup(reds, last, lesson) {
                    Sound.play(Sound.Sfx.CLICK)
                    chestPopup = null
                    if (last && lesson) { Tutorial.endChestLesson(ctx); tutTick++ }
                }
            }
        }
        if (showCraft) {
            val tutCraft = remember(craftTick, tutTick) { Tutorial.step(ctx) }
            // The Turquoise Infusion lesson (Raphael, 2026-12-11): Brew is ready at once, then Use purifies a crystal.
            val infLesson = remember(craftTick, tutTick) { Tutorial.infusionOn(ctx) }
            CraftPanel(craftTick, crystals.second, onBrew = { r ->
                if (infLesson && r.id == Tutorial.INFUSION && !Tutorial.infusionMade(ctx)) {
                    if (Tutorial.brewInfusion(ctx)) {
                        Sound.play(Sound.Sfx.FOUND)
                        showBanner("✓ Turquoise Infusion brewed! It's on the shelf.", always = true)
                        craftTick++; tutTick++
                    }
                    return@CraftPanel
                }
                if (tutCraft == Tutorial.Step.Craft && r.id == "trailSnack") {
                    // The crafting lesson: each snack is ready at once, and doesn't count in the day's three.
                    if (Tutorial.brewSnack(ctx)) {
                        Sound.play(Sound.Sfx.FOUND)
                        val n = Tutorial.snacksMade(ctx)
                        showBanner(if (n >= Tutorial.SNACKS) Tutorial.stepToast(ctx, Tutorial.Goal(true, "Make 3 trail snacks in Craft ($n of ${Tutorial.SNACKS})"))
                            else "✓ Trail snack made · $n of ${Tutorial.SNACKS}", always = true)
                        if (n >= Tutorial.SNACKS) questDot = true
                        craftTick++; tutTick++
                    }
                    return@CraftPanel
                }
                // Brews only bubble in Focus: in Explore, ask first (Raphael, 2026-12-08).
                if (mode == Mode.EXPLORE) { Sound.play(Sound.Sfx.CLICK); brewAsk = r } else startBrew(r)
            }, tutorialNote = remember(craftTick, tutTick, atlasTick) { Tutorial.craftNote(ctx) ?: Tutorial.infusionNote(ctx) },
            tutorialFocus = if (tutCraft == Tutorial.Step.Craft || tutCraft == Tutorial.Step.Eat) Craft.byId("trailSnack")
                else if (infLesson) Craft.byId(Tutorial.INFUSION) else null,
            tutorialUse = tutCraft == Tutorial.Step.Eat || (infLesson && Tutorial.infusionMade(ctx)),
            // All snacks eaten ("Only 30 steps left to Mouhtsue!"): the finger points at ✕ (Raphael, 2026-12-11).
            tutorialClose = tutCraft == Tutorial.Step.LastLeg,
            onUse = { r ->
                if (infLesson && r.id == Tutorial.INFUSION) {
                    if (Tutorial.drinkInfusion(ctx)) {
                        Sound.play(Sound.Sfx.CLICK)
                        closeCraft()
                        crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                        infusePending = true
                        craftTick++; tutTick++; interrupt++
                    }
                    return@CraftPanel
                }
                if (tutCraft == Tutorial.Step.Eat && r.id == "trailSnack") {
                    val walked = Tutorial.eatSnack(ctx)
                    if (walked > 0) {
                        Sound.play(Sound.Sfx.FOUND)
                        drinkAnim = Anim.EATING; drinkPending = true; interrupt++
                        val n = Tutorial.snacksEaten(ctx)
                        showBanner(if (n >= Tutorial.SNACKS) "✓ Gogo ate the last snack · ${Tutorial.LEG} steps left to Mouhtsue"
                            else "✓ Gogo ate a snack and walked ${java.text.NumberFormat.getIntegerInstance().format(walked)} steps toward Mouhtsue · $n of ${Tutorial.SNACKS}", always = true)
                        questDot = true
                        craftTick++; tutTick++; atlasTick++
                        scope.launch { refresh(liveCounter.takeIf { it >= 0 }) }
                    }
                    return@CraftPanel
                }
                // Ask first when the brew would be wasted: same effect still running, or nothing to purify.
                val boost = GogoLog.brewBoost(ctx)
                val q = when {
                    r.effect == Effect.RESEARCH_BOOST && boost != null ->
                        "Research +${boost.first}% is still running (${Story.duration(boost.second)} left). Use ${r.name} and replace it?"
                    r.effect == Effect.IDLE_SPEED && GogoLog.idleFastUntil(ctx) > System.currentTimeMillis() ->
                        "Idle steps ×2 is still running. Use ${r.name} and restart the timer?"
                    (r.effect == Effect.PURIFY || r.effect == Effect.FOCUS) && crystals.first == 0 -> "There are no red crystals to purify. Use ${r.name} anyway?"
                    else -> null
                }
                if (q != null) { Sound.play(Sound.Sfx.CLICK); useAsk = r to q } else useBrew(r)
            }, onClose = { closeCraft() }, focus = craftOn, onItem = { craftToItem(it) })
        }
        if (showGrimoire) {
            GrimoirePanel(foundDisc, exploreLv, researchLv, newDiscIds,
                onClose = { closeGrimoire() }, startOn = grimoireOn ?: newDiscovery, onBrew = { grimoireToCraft(it) },
                storyNew = storyNew, storyTick = storyTick, startStory = storyOn,
                onReplay = { id -> closeGrimoire(); Chapter.replay(ctx, id); storyTick++ },
                onGive = {}, onSeen = { seeDisc(it) }, onSeenStory = { seeStoryKeys(it) })
        }
        val toast = newDiscovery
        if (toast != null && !showGrimoire && !showInventory && !showSettings && !showLog && !showSteps && !showMap && away == null) {
            LaunchedEffect(toast) { delay(12_000); if (newDiscovery == toast) newDiscovery = null }
            CompositionLocalProvider(LocalDensity provides hudDensity) {
                DiscoveryToast(toast, onOpen = { openGrimoire() },
                    Modifier.align(Alignment.TopCenter).padding(top = 12.dp + belowBar / uiScale))
            }
        }
        // A new Location or Hidden Scene (after any discovery card): tap to see it on the map.
        val np = newPlace
        if (np != null && toast == null && !showGrimoire && !showInventory && !showSettings && !showLog && !showSteps && !showMap && !showCraft && away == null) {
            LaunchedEffect(np) { delay(12_000); if (newPlace == np) newPlace = null }
            CompositionLocalProvider(LocalDensity provides hudDensity) {
                PlaceToast(np.first, np.second, onOpen = { newPlace = null; Sound.play(Sound.Sfx.CLICK); closeAll(); mapFocus = np.first; showMap = true },
                    Modifier.align(Alignment.TopCenter).padding(top = 12.dp + belowBar / uiScale))
            }
        }
        // A brew is ready (after any discovery or place card): tap to open Craft and use it.
        val ready = brewReady
        if (ready != null && !tutPaused && toast == null && np == null && !showGrimoire && !showInventory && !showSettings && !showLog && !showSteps && !showMap && !showCraft && away == null) {
            LaunchedEffect(ready) { delay(12_000); if (brewReady == ready) brewReady = null }
            CompositionLocalProvider(LocalDensity provides hudDensity) {
                BrewReadyToast(ready, onOpen = { brewReady = null; openCraft() },
                    Modifier.align(Alignment.TopCenter).padding(top = 12.dp + belowBar / uiScale))
            }
        }
        if (showSettings) {
            SidePanel("Settings", onClose = { showSettings = false }, onTitleTap = {
                // Five taps on the title show or hide the test tools.
                if (++devTaps >= 5) {
                    devTaps = 0
                    devTools = !devTools
                    prefs.edit().putBoolean("devTools", devTools).apply()
                    Sound.play(Sound.Sfx.SPELL)
                }
            }) {
                SettingsContent(
                    stepPerm = stepPerm, hasSensor = Signals.hasStepSensor(ctx), usagePerm = usagePerm,
                    onSteps = { askSteps() }, onUsage = { openUsageAccess() },
                    health = healthStatus, onHealth = { askHealth() },
                    snap = snap, liveCounter = liveCounter, charging = charging,
                    liveInfo = "Live steps: ${stepEvents} events · last step ${if (lastStepAt == 0L) "never" else "${(clockNow - lastStepAt).coerceAtLeast(0) / 1000} s ago"} · shakes: $shakeCount · walking: ${if (walking) "yes" else "no"} · idle today: $idleToday",
                    force = force, onForce = { force = it; interrupt++ },
                    forceTod = forceTod, onForceTod = { forceTod = it },
                    muted = muted, onMuted = { muted = it; Sound.setMuted(it) },
                    onSilent = onSilent, onOnSilent = { onSilent = it; Sound.setPlayOnSilent(it) },
                    uiScale = uiScale, onUiScale = { uiScale = it; prefs.edit().putFloat("uiScale", it).apply() },
                    noteOn = noteOn,
                    onNote = { on ->
                        DailyNote.setEnabled(ctx, on)
                        if (on && !DailyNote.permitted(ctx)) notePermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        noteOn = on && DailyNote.permitted(ctx)
                    },
                    onTestNote = { DailyNote.send(ctx, DailyNote.line(ctx)) },
                    onOpenNext = { Atlas.forceOpenNext(ctx); atlasTick++ },
                    onFillIdle = { GogoLog.fillIdleForTest(ctx); idleToday = GogoLog.idleStepsToday(ctx); interrupt++ },
                    onStoryNext = {
                        // Test: the next beat now, whatever its condition; it plays once Settings is closed.
                        val f = Chapter.forceNext(ctx)
                        crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx); entries = GogoLog.entries(ctx)
                        findsWaiting = findsWaiting + Loot.takeAnnounced(ctx)
                        f?.page?.let { newDiscovery = it }
                        questTag = Chapter.questNote(ctx)
                        if (f?.brew == true) { brewResultPending = true to true; interrupt++ }
                        storyTick++
                    },
                    onStoryReset = { Chapter.reset(ctx); questTag = null; storyShown = null; storyTick++ },
                    onTestFind = { n ->
                        // Test: n items found now; the pop-up shows once Settings is closed.
                        Loot.add(ctx, List(n) { Loot.forWalk(0).first() })
                        findsWaiting = findsWaiting + Loot.takeAnnounced(ctx)
                    },
                    onCraftKit = { Craft.testKit(ctx); crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx); entries = GogoLog.entries(ctx); craftTick++ },
                    onSync = { scope.launch { refresh() } },
                    onSkipTutorial = if (Tutorial.done(ctx)) null else ({
                        Tutorial.skip(ctx)
                        tutPaused = false
                        questDot = false
                        scope.launch { refresh(liveCounter.takeIf { it >= 0 }); storyCheck() }
                        crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                        atlasTick++; tutTick++; interrupt++
                    }),
                    onClear = { eraseAsk = true },
                    devTools = devTools,
                )
            }
        }

        // Questions go on top of every window.
        trailTeleAsk?.let { p ->
            ConfirmScroll("Stop the walk and teleport to ${p.name.replaceFirst("The ", "the ")}?",
                "Your steps are kept. Gogo stays there until your next walk.",
                yes = "Teleport", no = "Keep walking",
                onYes = {
                    trailTeleAsk = null
                    if (outing) { mapTeleport = p; trailStop = true; interrupt++ }
                    else { mapTeleport = p; interrupt++ }
                },
                onNo = { trailTeleAsk = null })
        }
        brewAsk?.let { r ->
            ConfirmScroll("Stop exploring and craft in Focus mode?",
                "The ${if (r.cauldron) "cauldron" else "kettle"} only bubbles while Gogo researches at home.",
                yes = "Craft in Focus", no = "Keep exploring",
                onYes = {
                    brewAsk = null
                    mode = Mode.FOCUS
                    GogoLog.setMode(ctx, Mode.FOCUS)
                    startBrew(r)
                },
                onNo = { brewAsk = null })
        }
        if (askStepsForExplore) {
            ConfirmScroll("Let Gogo feel your steps?",
                "Explore works without it, but then only idle steps count. With it, your real steps count 25% more and send her out as soon as you walk.",
                yes = "Allow", no = "Not now",
                onYes = { askStepsForExplore = false; askSteps() }, onNo = { askStepsForExplore = false })
        }
        useAsk?.let { (r, q) ->
            ConfirmScroll(q, null, yes = "Use it", no = "Keep it",
                onYes = { useAsk = null; useBrew(r) }, onNo = { useAsk = null })
        }
        if (eraseAsk) {
            // "Erase log" wipes everything (GogoLog.clearAll), so it says so.
            ConfirmScroll("Start over from the beginning?", "Gogo's log, levels, items, crystals, recipes and map are all erased. This can't be undone.",
                yes = "Erase everything", no = "Cancel",
                onYes = {
                    eraseAsk = false
                    GogoLog.clearAll(ctx)
                    // What the screen remembers about the old game goes too (settings like sound and size stay).
                    prefs.edit().remove("autoExplore").remove("hiddenSeen").remove("seenLog").remove("seenItems").remove("givenItems")
                        .remove("seenDisc").remove("seenStory").remove("seenStepsMenu").remove("lastSeen").remove("seenSteps")
                        .remove("seenResearch").remove("askedStepsExplore").apply()
                    // Start the screen again, so nothing from the old game is still on it (her Scene, the Trail, the mode).
                    val act = ctx as? android.app.Activity
                    if (act != null) act.recreate() else scope.launch { refresh() }
                },
                onNo = { eraseAsk = false })
        }

        val windowOpen = showGrimoire || showCraft || showInventory || showSteps || showSettings || showLog || showMap || away != null || showModes

        val aw = away
        if (aw != null && !showWelcome) {
            AwayScroll(aw, onClose = { away = null },
                onDiscovery = { d -> away = null; closeAll(); grimoireOn = d; showGrimoire = true },
                onItem = { i -> away = null; closeAll(); invOn = i; showInventory = true })
        }

        // The "Found!" pop-up: only when the screen is free (no window, question, summary, replay or title),
        // never two at once. Closing it gives one line and one animation for everything in it.
        val screenFree = !showWelcome && !titleUp && isResumed && away == null && replay == null && !windowOpen && walkPage == null &&
            brewAsk == null && useAsk == null && !eraseAsk && !askStepsForExplore
        val storyBusy = narrText != null || talkLine != null || storyShown != null || chapterCard || compShown != null
        // A wave hello waits for a clear screen; it is dropped if the screen stays clear and she can't play it.
        val calmNow = screenFree && !storyBusy && findsShown == null && !teleLock && anim != Anim.TELEPORTING
        LaunchedEffect(calmNow, greetPending) {
            screenCalm = calmNow
            if (calmNow && greetPending != null) {
                interrupt++
                delay(15_000)
                greetPending = null
            }
        }
        // The tutorial comes first: finds made during it wait until it is over.
        val tutQuiet = remember(tutTick, storyTick, atlasTick, mendTick) { Tutorial.quiet(ctx) }
        LaunchedEffect(screenFree, findsWaiting, findsShown, storyBusy, tutQuiet) {
            if (screenFree && !storyBusy && !tutQuiet && findsShown == null && findsWaiting.isNotEmpty()) {
                delay(600) // let the screen settle after a window closes
                if (findsShown == null && findsWaiting.isNotEmpty()) {
                    findsShown = findsWaiting
                    findsWaiting = emptyList()
                }
            }
        }
        // The note question waits for a free screen, like the finds, and never covers them.
        if (noteAsk && screenFree && !storyBusy && findsShown == null && !teleLock) {
            ConfirmScroll("Can I send you a note now and then?",
                "At most one a day, only after you've been away for a few hours, and never at night. You can turn it off in Settings.",
                yes = "Yes, send notes", no = "No notes",
                onYes = { noteAsk = false; notePermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                onNo = { noteAsk = false; DailyNote.setEnabled(ctx, false); noteOn = false })
        }
        findsShown?.let { f ->
            FindScroll(f, onClose = { closeFinds() }, onItem = { i -> closeFinds(); closeAll(); invOn = i; showInventory = true })
        }

        // Chapter 1: the story player. Narration screens first, then Gogo's bubbles, each on a tap or after a
        // reading pause. It waits while a window, a question or a pop-up is open, and picks up where it stopped
        // (even after the app was closed).
        val talkFree = screenFree && findsShown == null && !chapterCard && compShown == null
        // A companion's window: once its story page is read and the screen is free.
        LaunchedEffect(talkFree, storyTick, storyShown) {
            if (talkFree && storyShown == null && compShown == null) {
                delay(700)
                if (Chapter.currentTalk(ctx) == null) Companions.pending(ctx)?.let { compShown = it }
            }
        }
        compShown?.let { c -> CompanionScroll(c) { Companions.shown(ctx); compShown = null; tutTick++ } }
        LaunchedEffect(talkFree, storyTick) {
            if (!talkFree) { narrText = null; talkLine = null; storyShown = null; return@LaunchedEffect }
            while (true) {
                val (t, start) = withContext(Dispatchers.IO) { Chapter.currentTalk(ctx) } ?: break
                val steps = t.narration.map { it to true } + t.lines.map { it to false }
                if (t.story) {
                    // A story beat: the scroll window. It waits for the player (no timer), and the groups of
                    // one beat share the same page.
                    if (storyBeat != t.beat) storyDone = emptyList()
                    storyBeat = t.beat
                    storyShown = storyDone + steps.take(start)
                    var i = start
                    var skipped = false
                    while (i < steps.size) {
                        storyShown = storyShown.orEmpty() + steps[i]
                        val next = withContext(Dispatchers.IO) { Chapter.nextTalk(ctx) }
                        storyLast = i == steps.lastIndex && !(next?.story == true && next.beat == t.beat)
                        holdUntil = System.currentTimeMillis() + 60_000L
                        val tap0 = talkTap
                        val skip0 = talkSkip
                        snapshotFlow { talkTap != tap0 || talkSkip != skip0 }.first { it }
                        if (talkSkip != skip0) { skipped = true; break }
                        i++
                        Chapter.setTalkIndex(ctx, i)
                    }
                    if (skipped) {
                        withContext(Dispatchers.IO) { Chapter.skipBeat(ctx, t.beat) }
                        storyShown = null; storyBeat = null; storyDone = emptyList(); holdUntil = 0L
                        delay(700)
                        continue
                    }
                    Chapter.finishTalk(ctx)
                    storyDone = storyDone + steps
                    val next = withContext(Dispatchers.IO) { Chapter.currentTalk(ctx) }?.first
                    if (!(next?.story == true && next.beat == t.beat)) {
                        storyShown = null; storyBeat = null; storyDone = emptyList(); holdUntil = 0L
                        delay(700)
                    }
                    continue
                }
                var i = start
                while (i < steps.size) {
                    val (text, isNarr) = steps[i]
                    if (isNarr) { talkLine = null; narrText = text } else { narrText = null; talkLine = text }
                    holdUntil = System.currentTimeMillis() + 20_000L
                    val tap0 = talkTap
                    val wait = if (isNarr) 14_000L else (2_500L + text.length * 55L).coerceIn(4_000L, 11_000L)
                    withTimeoutOrNull(wait) { snapshotFlow { talkTap }.first { it != tap0 } }
                    i++
                    Chapter.setTalkIndex(ctx, i)
                }
                narrText = null; talkLine = null
                Chapter.finishTalk(ctx)
                holdUntil = 0L
                delay(700)
            }
        }
        narrText?.let { t ->
            Box(
                Modifier.fillMaxSize().background(Color(0xEE05070B))
                    .clickable(remember { MutableInteractionSource() }, null) { talkTap++ },
                contentAlignment = Alignment.Center,
            ) {
                Text(t, color = Color(0xFFEFE3C8), fontFamily = Cormorant, fontStyle = FontStyle.Italic, fontSize = 24.sp,
                    lineHeight = 33.sp, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 640.dp).padding(32.dp))
                Text("Tap to go on", color = Color(0x99EFE3C8), fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp))
            }
        }
        storyShown?.let { shown ->
            StoryScroll(storyBeat?.let { StoryText.beat(ctx, if (it == "9s") "9" else if (it == "7b") "7" else if (it == "14t") "14" else it)?.title },
                (place.takeIf { it != Places.TRAIL } ?: Places.ATELIER).asset,
                shown, storyLast, onNext = { talkTap++ }, onSkip = { talkSkip++ })
        }
        // The quest tag: as soon as the story on screen is over, until the player opens it.
        val qt = questTag
        if (qt != null && talkFree && narrText == null && talkLine == null && storyShown == null) {
            LaunchedEffect(qt) { if (questChimed != qt) { questChimed = qt; Sound.play(Sound.Sfx.FOUND) } }
            // Under the title plaque, beside the Quest tab it belongs to: the top centre is kept for the search bar
            // and the tutorial window (Raphael, 2026-12-10: the tag covered the search bar).
            CompositionLocalProvider(LocalDensity provides hudDensity) {
                // Lower left, just above the distillery (Raphael, 2026-12-10): away from the Open map and Quest tabs, so
                // reaching for the map never hits it. Anchored to the bottom so it stays above the distillery on any screen.
                QuestTag(qt, Modifier.align(Alignment.BottomStart).padding(start = 22.dp, bottom = 178.dp),
                    sub = (if (Tutorial.onRoad(ctx)) "The road to Mouhtsue" else if (Tutorial.questActive(ctx)) "Clean up Kamouhnarimon" else Chapter.TITLE.substringAfter(": ")) + " · tap to read") {
                    Sound.play(Sound.Sfx.CLICK)
                    Chapter.setQuestNote(ctx, null)
                    questTag = null
                    cardLabel = qt
                    chapterCard = true
                }
            }
        }
        if (chapterCard) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
                    .clickable(remember { MutableInteractionSource() }, null) { closeCard() },
                contentAlignment = Alignment.Center,
            ) {
                ScrollWindow(Modifier.widthIn(max = 560.dp).fillMaxWidth(0.7f).fillMaxHeight(0.88f)
                    .clickable(remember { MutableInteractionSource() }, null) {}, padH = 18.dp, padV = 16.dp) {
                    // The label has its own line, clear of the text under it (Raphael, 2026-12-10: it covered the first line).
                    cardLabel?.let {
                        Text(it.uppercase(), color = Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp, letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                        Spacer(Modifier.height(6.dp))
                    }
                    val done = cardLabel == Tutorial.TUT_DONE
                    val kamonDone = cardLabel == Tutorial.QUEST_DONE
                    BarScrollColumn(Modifier.weight(1f).fillMaxWidth()) {
                        if (done) TutorialQuestDone(ctx)
                        else if (kamonDone) TutorialKamonDone(ctx)
                        else if (Tutorial.onRoad(ctx)) TutorialRoad(ctx)
                        else if (Tutorial.questActive(ctx)) TutorialQuest(ctx)
                        else ChapterGoals(storyTick, onGive = {}, here = if (outing) null else Guide.here(ctx, place, mode, chestsPending, researchToday >= GogoLog.RESEARCH_MAX_MIN))
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ScrollButton(when {
                            done -> "Continue" // nothing is collected here: the chest lesson in Steps comes next (PR 26)
                            cardLabel == Chapter.NEW_QUEST || kamonDone -> "Let's begin"
                            else -> "Close"
                        }, main = true) { closeCard() }
                    }
                }
            }
        }

        if (leyInfo) {
            val nf = remember { java.text.NumberFormat.getIntegerInstance() }
            val d = trailTo
            val ley = d == null || trailExploring
            val left = if (ley) Atlas.pointsToNext(ctx, GogoLog.explorerPoints(ctx) + liveSinceSync)
                else (TRAIL_STEPS - (outingSteps - trailStartSteps)).coerceAtLeast(0)
            ConfirmScroll(
                when {
                    d == null || left == null -> "The ley line can't grow further for now"
                    ley -> "${nf.format(left)} steps to ${d.name}"
                    else -> "${nf.format(left)} steps to ${d.name}"
                },
                if (ley) "What grows the ley line: your real steps (each one counts, and a little extra); Explore, about 67 steps a minute while the app is open, up to 6,000 a day; trail snacks from Craft, which give Explore 500 more steps for the day; and Focus, 15 steps for every minute of research, up to 2 hours a day."
                else "She's walking to ${d?.name ?: "the next place"}. Walk with your phone and she walks faster.",
                yes = "OK", no = "Close", onYes = { leyInfo = false }, onNo = { leyInfo = false }, height = if (ley) 270.dp else null)
        }
        if (mendOpen) {
            val blocked = Mend.blocker(ctx, place)
            val cost = Mend.cost(ctx, place)
            val st = Mend.stage(ctx, place)
            val dmg = Mend.damage(place)
            val reward = if (place == Places.TEA_GARDEN) "The tea bushes are under this ash." else "Fully ${dmg.done}, finds here are one rarity better."
            ConfirmScroll("${dmg.action}: ${place.name.replaceFirst("The ", "the ")}?",
                (if (cost != null) "Stage ${st + 1} of ${Mend.STAGES}: $cost turquoise crystals set into the Magic Circle. " else "") +
                    (blocked ?: "You have ${GogoLog.turquoiseCrystals(ctx)}.") + " " + reward,
                yes = if (blocked == null && cost != null) "Use $cost turquoise" else "OK", no = "Not now",
                onYes = {
                    mendOpen = false
                    if (blocked == null && Mend.mend(ctx, place) != null) {
                        crystals = GogoLog.redCrystals(ctx) to GogoLog.turquoiseCrystals(ctx)
                        entries = GogoLog.entries(ctx)
                        mendPending = true
                        interrupt++
                    }
                },
                onNo = { mendOpen = false })
        }

        // The tutorial's finger and window (scene-unlock loop, 2026-12-09): over the map too, never over another window.
        val otherWindow = showGrimoire || showCraft || showInventory || showSteps || showSettings || showLog || away != null || mendOpen || showModes || noteAsk ||
            journeyOn
        val tutFree = !showWelcome && !titleUp && isResumed && replay == null && !otherWindow && walkPage == null && brewAsk == null && useAsk == null &&
            !eraseAsk && !askStepsForExplore && narrText == null && talkLine == null && storyShown == null && !chapterCard &&
            findsShown == null && greetPending == null && !greeting && !roamAsk && !lineAsk
        if (tutFree) {
            // While she teleports to the Scene picked on the map, the window waits (it would say "Open the map" again).
            val moving = teleLock || anim == Anim.TELEPORTING
            // The home pin's window waits until a Location card shows its first emerald.
            val pinUp = showMap && TutorialTargets.rects.containsKey(Tutorial.PIN_HINT)
            val h = remember(tutTick, pinUp, place, mode, outing, showMap, searchAt != null, storyTick, atlasTick, crystals, tutPurify != null, moving,
                    invNew, grimNew, craftNew, stepsNew, logNew, tutPaused, chestsPending, legOn, areaEmpty, mendPending, mendTick, focusHomeDue) {
                if (moving) null
                else Tutorial.hint(ctx, place, mode, outing, showMap, searchAt != null, tutPurify != null)
                    // After the tutorial: the first time something new waits in a menu, the finger shows where (Raphael, 2026-12-10).
                    // Then the chest lesson (Raphael, 2026-12-11), then the first-time hints.
                    ?: if (showMap) (Tutorial.teaHint(ctx, place, true) ?: if (pinUp) Tutorial.pinHint(ctx) else null)
                    else if (tutPaused || mendPending) null else Tutorial.chestHint(ctx, chestsPending) ?: Tutorial.infusionHint(ctx, place, chestsPending) ?:
                        Tutorial.teaLockedHint(ctx, place) ?: Tutorial.teaHint(ctx, place, false) ?: Tutorial.areaEmptyHint(ctx, areaEmpty)
                        ?: Tutorial.focusHomeHint(ctx, focusHomeDue && !outing && place != Places.TRAIL, Atlas.stayScene(ctx)?.takeIf { Atlas.stay(ctx) })
                        ?: Tutorial.firstHint(ctx, inv = invNew, story = storyNew.isNotEmpty(),
                        kinds = newDiscIds.mapNotNull { Discoveries.byId(it)?.kind }.toSet(), craft = craftNew, steps = stepsNew, log = logNew)
            }
            // A window that waits for the player holds her in her slow front idle (Raphael, 2026-12-10).
            val hold = h?.target != null && h.first == null
            LaunchedEffect(hold) { tutHold = hold }
            LaunchedEffect(h) { tutShown = h?.takeIf { it.first == null } }
            if (h != null) TutorialOverlay(h, gogoX = if (place == Places.TRAIL) null else scene.feetX(offsetX), onMap = showMap,
                page = tutPage?.takeIf { it.first == h }?.second ?: 0, onPage = { tutPage = h to it },
                onOk = {
                    when {
                        h.diagram -> Tutorial.setFlag(ctx, "legRead") // the last stretch starts counting now
                        h.first == Tutorial.CHEST_HINT -> openSteps()
                        h.first == Tutorial.INFUSION_HINT -> { Tutorial.findInfusion(ctx); craftTick++; openCraft() }
                        h.first == Tutorial.FOCUS_HOME_HINT -> { Tutorial.seeFirst(ctx, Tutorial.FOCUS_HOME_HINT); focusHomeDue = false }
                        h.first == Tutorial.AREA_EMPTY_HINT -> { Tutorial.seeFirst(ctx, Tutorial.AREA_EMPTY_HINT); areaEmpty = null }
                        else -> h.first?.let { Tutorial.seeFirst(ctx, it) }
                    }
                    tutTick++
                })
        } else {
            LaunchedEffect(Unit) { tutHold = false }
        }

        // The note at the top: over windows (her bubble is hidden there), or always for the Back hint. Drawn after the
        // tutorial window, so the tutorial's grey veil never dims it (Raphael, 2026-12-11).
        val bn = banner
        if (bn != null && (bn.second || windowOpen)) {
            LaunchedEffect(bannerId) { delay(3_500); banner = null }
            // Under the top bar, and under a card if one is up. While a tutorial window is on the right, the note sits
            // between the title plaque and that window.
            val cardUp = newDiscovery != null || newPlace != null || brewReady != null
            val tw = TutorialTargets.rects["tutwin"]
            val bnTop = 10.dp + belowBar + (if (cardUp) 64.dp else 0.dp)
            val dens = LocalDensity.current
            val screenWdp = maxWidth
            val bnMod = if (tw != null && with(dens) { tw.center.x.toDp() } < screenWdp / 2) {
                // The window is on the left (small windows, and on the map): the note goes in the top right corner,
                // right of the window, so it covers neither (Raphael, 2026-12-11: with the Small interface the window
                // sits higher and hid the note). It keeps clear of the menu buttons and, on the map, of the close button.
                val menu = TutorialTargets.rects["menu"]
                val menuHigh = !showMap && menu != null && with(dens) { menu.top.toDp() } < bnTop + 52.dp
                val endPad = when {
                    showMap -> 64.dp
                    menuHigh -> screenWdp - with(dens) { menu!!.left.toDp() } + 8.dp
                    else -> 12.dp
                }
                val room = screenWdp - endPad - with(dens) { tw.right.toDp() } - 12.dp
                Modifier.align(Alignment.TopEnd).padding(end = endPad, top = bnTop).widthIn(max = room.coerceAtLeast(160.dp))
            } else if (tw != null) {
                val leftEdge = 262.dp
                val room = with(LocalDensity.current) { tw.left.toDp() } - leftEdge - 8.dp
                Modifier.align(Alignment.TopStart).padding(start = leftEdge, top = maxOf(bnTop, 64.dp)).widthIn(max = room.coerceAtLeast(160.dp))
            } else Modifier.align(Alignment.TopCenter).padding(top = bnTop)
            Text(bn.first, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = bnMod.clip(RoundedCornerShape(20.dp))
                    .background(HudBrown.copy(alpha = 0.94f)).border(1.5.dp, Gold, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp))
        }

        // The last stretch's still map (Raphael, 2026-12-11): over everything, the ley line grows from Kamouhnarimon
        // with each step or shake. The snacks' half shows at once (a quick sweep), the last stretch fills the rest.
        if (journeyOn) {
            BackHandler(enabled = true) { if (!journeyArrived) { journeyOn = false; journeyClosed = true } }
            val jLine = remember { Animatable(0f) }
            val jTarget = if (journeyArrived) 1f else 0.5f + 0.5f * legSteps / Tutorial.LEG.toFloat()
            LaunchedEffect(jTarget) { jLine.animateTo(jTarget, tween(if (jLine.value == 0f) 1_200 else 450)) }
            val arrived = journeyArrived && jLine.value >= 0.999f
            val jst = MapState(
                opened = if (arrived) listOf(Atlas.HOME, Atlas.FOREST) else listOf(Atlas.HOME), here = if (arrived) Atlas.FOREST else Atlas.HOME, target = 0,
                next = if (arrived) null else Atlas.FOREST, leyFrac = jLine.value, toNext = null,
                explorerLv = exploreLv.level, researchLv = researchLv.level, stay = false, stayScene = null,
                currentScene = null, outing = false, onTrail = !arrived, trailExploring = true, noWalk = true,
            )
            MapPanel(jst, onTarget = {}, onTeleport = {}, onWalkThere = {}, onPin = {}, onClose = {},
                journey = if (journeyArrived) "Gogo reached Mouhtsue!"
                    else "Shake your phone or walk with it · ${Tutorial.LEG - legSteps} steps left")
        }

        // The teleport lock: a clear layer over everything takes every tap, and a tap skips to her arrival.
        // Only once the teleport has started: a tap while she finishes what she was doing (a purification) used to
        // skip the whole teleport, so she arrived still in that pose (Raphael, 2026-12-11).
        if (teleLock) {
            BackHandler(enabled = true) { if (teleActive) teleSkip = true }
            Box(Modifier.fillMaxSize().clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {
                if (teleActive) teleSkip = true
            })
        }

        walkPage?.let { pg ->
            WalkLesson(pg) {
                Sound.play(Sound.Sfx.CLICK)
                if (pg + 1 < WALK_LESSON.size) walkPage = pg + 1
                else { Tutorial.setFlag(ctx, "walkRead"); walkPage = null; tutTick++ }
            }
        }
        if (showWelcome) {
            Welcome(
                stepPerm = stepPerm, usagePerm = usagePerm,
                onSteps = { askSteps() }, onUsage = { openUsageAccess() },
                health = healthStatus, onHealth = { askHealth() },
                onDone = {
                    prefs.edit().putBoolean("welcomed", true).apply()
                    showWelcome = false
                    // New players: she waves and says hello first (Raphael, 2026-12-11), then Chapter 1's first beat.
                    prefs.edit().putStringSet("greetedScenes", prefs.getStringSet("greetedScenes", emptySet())!! + place.asset).apply()
                    greetPending = listOf(Story.FIRST_HELLO)
                    interrupt++
                    scope.launch {
                        snapshotFlow { greetPending == null && !greeting }.first { it }
                        delay(600)
                        storyCheck(opened = true)
                    }
                }
            )
        }
    }
}

/** What tapping a log line does, in one word under its chevron (the same choice as the Log's onTap). */
private fun logAction(e: LogEntry): String = when {
    e.kind == Kind.DISCOVERY && e.items.isNotEmpty() -> "Read"
    (e.kind == Kind.WALK || e.kind == Kind.PHONE || e.kind == Kind.DAY) && e.items.any { Loot.byId(it) != null } -> "See"
    e.kind == Kind.CRAFT -> "Open"
    e.kind == Kind.CHEST && !e.signal.contains("research") -> "See"
    e.kind == Kind.LEVEL && e.signal.startsWith("New Location: ") -> "Map"
    else -> "Replay"
}

/** The Log's tabs (Raphael, 2026-12-09). One line can sit in two tabs: a walk with finds is in Walks and in Loot. */
private enum class LogTab(val label: String, val empty: String) {
    ALL("All", "Nothing yet. Walk a little or use your phone, and Gogo will write it down."),
    LOOT("Loot", "No finds yet. Walking and Research both find things."),
    CHESTS("Chests", "No chests yet. Walking fills the daily step chest."),
    RESEARCH("Research", "No research yet. In Focus, Gogo studies at home."),
    WALKS("Walks", "No walks yet. Walking, or Explore mode, sends Gogo out on the Trails."),
    EVENTS("Events", "Nothing has happened yet.");

    fun has(e: LogEntry): Boolean = when (this) {
        ALL -> true
        LOOT -> e.items.any { Loot.byId(it) != null }
        CHESTS -> e.kind == Kind.CHEST && e.signal.contains("chest", ignoreCase = true)
        RESEARCH -> !story(e) && (e.kind == Kind.PHONE || e.kind == Kind.DISCOVERY || e.kind == Kind.CRAFT ||
            (e.kind == Kind.CHEST && e.signal.contains("research")) || (e.kind == Kind.LEVEL && e.signal.startsWith("Research")))
        WALKS -> e.kind == Kind.WALK || e.kind == Kind.FRIEND ||
            (e.kind == Kind.LEVEL && !e.signal.startsWith("Research"))
        EVENTS -> story(e) || e.kind == Kind.HELLO || e.kind == Kind.CHARGE || e.kind == Kind.WAKE || e.kind == Kind.DAY
    }

    companion object {
        /** Chapter 1's own lines (the story, the memory fragments, the garden) go under Events. */
        private val STORY_SIGNALS = setOf("Something answered", "1 red crystal", "Lantern call", "The first pot", "A dream",
            "10 turquoise crystals")
        fun story(e: LogEntry) = e.signal in STORY_SIGNALS || e.signal.startsWith("Memory fragment")
    }
}

@Composable
private fun SidePanel(title: String, onClose: () -> Unit, onTitleTap: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(onClick = onClose)) {
        ScrollWindow(
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.56f).pointerInput(Unit) { detectTapGestures { } },
            roller = 26.dp, padH = 20.dp, padV = 16.dp,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Parch.Title, fontSize = 26.sp, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).let { m ->
                        if (onTitleTap != null) m.clickable(remember { MutableInteractionSource() }, null, onClick = onTitleTap) else m
                    })
                Text("✕", color = Parch.Ink, fontSize = 22.sp, modifier = Modifier.clickable(onClick = onClose).padding(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun LogList(entries: List<LogEntry>, tab: LogTab, isNew: (LogEntry) -> Boolean, onTap: (LogEntry) -> Unit) {
    if (entries.isEmpty()) {
        Text(tab.empty, color = Parch.Ink.copy(alpha = 0.8f), fontSize = 14.sp)
        return
    }
    val dayFmt = remember { SimpleDateFormat("EEEE d MMMM", Locale.getDefault()) }
    val grouped = remember(entries) { entries.groupBy { dayKey(it.time) } }
    // Each line is a button (Raphael, 2026-12-09): the hint says so, and every row ends in a "See more" chevron.
    Text("Tap an entry to see it: the find, the page, the brew, or Gogo doing it again.",
        color = Parch.Ink.copy(alpha = 0.6f), fontSize = 12.sp, fontStyle = FontStyle.Italic)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        grouped.forEach { (_, list) ->
            item {
                Text(dayFmt.format(Date(list.first().time)), color = Parch.Title, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            }
            items(list) { e ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Parch.Ink.copy(alpha = 0.07f))
                        .clickable { onTap(e) }.padding(10.dp)
                ) {
                    Text(e.kind.icon, fontSize = 20.sp, modifier = Modifier.padding(end = 10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(GogoLog.clock(e.time), color = Parch.Ink.copy(alpha = 0.6f), fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(e.signal, color = Parch.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(itemText(e.story), color = Parch.Ink, fontSize = 14.sp)
                    }
                    Column(Modifier.align(Alignment.CenterVertically).padding(start = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        // New since the log was last closed.
                        if (isNew(e)) NewDot(size = 12.dp)
                        Text(logAction(e), color = Parch.Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("›", color = Parch.Accent, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(label: String, detail: String, granted: Boolean, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = Parch.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Parch.Ink.copy(alpha = 0.7f), fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        if (granted) {
            Text("✓ On", color = Parch.Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        } else {
            PillButton(action, onClick)
        }
    }
}

@Composable
private fun PillButton(text: String, onClick: () -> Unit, selected: Boolean = false) {
    Text(
        text,
        color = Parch.Ink,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) Gold else Parch.Ink.copy(alpha = 0.07f))
            .border(1.dp, Parch.Gold, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun SettingsContent(
    stepPerm: Boolean, hasSensor: Boolean, usagePerm: Boolean,
    onSteps: () -> Unit, onUsage: () -> Unit,
    health: Health.Status, onHealth: () -> Unit,
    snap: Snapshot?, liveCounter: Long, charging: Boolean, liveInfo: String,
    force: Force, onForce: (Force) -> Unit,
    forceTod: TimeOfDay?, onForceTod: (TimeOfDay?) -> Unit,
    muted: Boolean, onMuted: (Boolean) -> Unit,
    onSilent: Boolean, onOnSilent: (Boolean) -> Unit,
    uiScale: Float, onUiScale: (Float) -> Unit,
    noteOn: Boolean, onNote: (Boolean) -> Unit, onTestNote: () -> Unit, onOpenNext: () -> Unit, onFillIdle: () -> Unit, onTestFind: (Int) -> Unit, onCraftKit: () -> Unit,
    onStoryNext: () -> Unit, onStoryReset: () -> Unit,
    onSync: () -> Unit, onClear: () -> Unit, devTools: Boolean,
    onSkipTutorial: (() -> Unit)? = null,
) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        PermissionRow("Steps", if (hasSensor) "Gogo explores when you walk." else "This phone has no step counter.",
            stepPerm, "Allow", onSteps)
        PermissionRow("Health Connect",
            when (health) {
                Health.Status.UNAVAILABLE -> "Not on this phone. Gogo counts steps while the app is open or comes back."
                Health.Status.NEEDS_UPDATE -> "Needs an update from the Play Store, then every step counts, even when Gogo is closed."
                else -> "Every step counts, even when Gogo is closed, on the right day. Samsung phones: Samsung Health writes the steps there."
            },
            health == Health.Status.CONNECTED, if (health == Health.Status.NEEDS_UPDATE) "Update" else "Connect",
            if (health == Health.Status.UNAVAILABLE) ({}) else onHealth)
        PermissionRow("Screen time", "Gogo does her research while your screen is on. Only on/off time and unlocks, never which apps.",
            usagePerm, "Open settings", onUsage)
        Text("Nothing leaves your phone. There is no server.", color = Parch.Ink.copy(alpha = 0.6f), fontSize = 12.sp)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Sound", color = Parch.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            PillButton(if (muted) "🔇 Off" else "🔊 On", { onMuted(!muted) }, selected = !muted)
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("When the phone is on silent", color = Parch.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Gogo keeps quiet on silent or vibrate, unless you let her play.", color = Parch.Ink.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PillButton("Quiet", { onOnSilent(false) }, selected = !onSilent)
                PillButton("Play", { onOnSilent(true) }, selected = onSilent)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Interface size", color = Parch.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            val sizes = listOf("Small" to 0.72f, "Medium" to 0.85f, "Large" to 1f)
            Row(Modifier.padding(start = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                sizes.forEach { (label, v) -> PillButton(label, { onUiScale(v) }, selected = kotlin.math.abs(uiScale - v) < 0.01f) }
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("A note from Gogo", color = Parch.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("At most one a day, when you haven't visited for a while.", color = Parch.Ink.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))
            PillButton(if (noteOn) "On" else "Off", { onNote(!noteOn) }, selected = noteOn)
        }

        ButtonFlow {
            onSkipTutorial?.let { PillButton("Skip the tutorial", it) }
            PillButton("Start over (erase everything)", onClear)
        }
        // Test tools: hidden for players; 5 taps on the Settings title show them.
        if (!devTools) { Spacer(Modifier.height(20.dp)); return@Column }
        Spacer(Modifier.height(14.dp))
        Text("Developer tools", color = Parch.Title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("Force what Gogo does:", color = Parch.Ink.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        FlowButtons(Force.entries.map { it.label }, Force.entries.indexOf(force)) { onForce(Force.entries[it]) }
        Text("Force the time of day:", color = Parch.Ink.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        val tods = listOf<TimeOfDay?>(null) + TimeOfDay.entries
        FlowButtons(tods.map { it?.label ?: "Auto" }, tods.indexOf(forceTod)) { onForceTod(tods[it]) }

        Spacer(Modifier.height(10.dp))
        Text(
            "Step counter: ${if (liveCounter >= 0) liveCounter else snap?.lastCounter ?: "—"} since boot\n" +
                "Steps today: ${snap?.stepsToday ?: "—"} · Screen on today: ${snap?.phoneMinutesToday ?: "—"} min · " +
                "Unlocks: ${snap?.unlocksToday ?: "—"} · Charging: ${if (charging) "yes" else "no"}\n$liveInfo",
            color = Parch.Ink.copy(alpha = 0.7f), fontSize = 12.sp
        )
        Spacer(Modifier.height(2.dp))
        ButtonFlow {
            PillButton("Update log now", onSync)
            PillButton("Send Gogo's note", onTestNote)
            PillButton("Open next Location", onOpenNext)
            PillButton("Use up today's idle steps", onFillIdle)
            PillButton("Crafting test kit", onCraftKit)
            PillButton("Story: next beat", onStoryNext)
            PillButton("Story: reset chapter", onStoryReset)
            PillButton("Find 1 item (pop-up test)", { onTestFind(1) })
            PillButton("Find 6 items (pop-up test)", { onTestFind(6) })
        }
        val ctx = LocalContext.current
        var oldLook by remember { mutableStateOf(Craft.oldBrewLook(ctx)) }
        Text("Look of the new animations (style test): research, discoveries", color = Parch.Ink.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        ButtonFlow {
            PillButton("Soft (new)", { oldLook = false; Craft.setOldBrewLook(ctx, false) }, selected = !oldLook)
            PillButton("Chibi (old)", { oldLook = true; Craft.setOldBrewLook(ctx, true) }, selected = oldLook)
        }
        ButtonFlow {
            PillButton("Next brew works", { Craft.forceNext(ctx, "ok") })
            PillButton("Next brew fails", { Craft.forceNext(ctx, "fail") })
        }
        Spacer(Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowButtons(labels: List<String>, selected: Int, onPick: (Int) -> Unit) {
    // Wraps to as many lines as the panel needs, so buttons keep their width.
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        labels.forEachIndexed { i, l -> PillButton(l, { onPick(i) }, selected = i == selected) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ButtonFlow(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { content() }
}

@Composable
private fun Welcome(
    stepPerm: Boolean, usagePerm: Boolean, onSteps: () -> Unit, onUsage: () -> Unit,
    health: Health.Status, onHealth: () -> Unit, onDone: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = 520.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Paper)
                .border(2.dp, Gold, RoundedCornerShape(20.dp))
                .padding(22.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("\"Can you hear me? It's Gogo!\"", color = Ink, fontSize = 24.sp, fontFamily = Cormorant, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "I found you through my crystal eye. When you walk, I go out exploring. When you use your phone, " +
                    "I research the curse in my books. When it charges, I nap.\n\nI only notice how much you walk, how long your " +
                    "screen is on and when it charges. Never what you do on it.",
                color = Ink, fontSize = 14.sp
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WelcomeButton(if (stepPerm) "✓ Steps shared" else "Share my steps", !stepPerm, onSteps)
                WelcomeButton(if (usagePerm) "✓ Screen time shared" else "Share screen time", !usagePerm, onUsage)
            }
            if (health != Health.Status.UNAVAILABLE) {
                Spacer(Modifier.height(8.dp))
                WelcomeButton(
                    if (health == Health.Status.CONNECTED) "✓ Health Connect linked" else "Link Health Connect (counts steps while I'm closed)",
                    health != Health.Status.CONNECTED, onHealth
                )
            }
            if (!usagePerm) {
                Text("Screen time opens Android settings: find Little Witch Gogo in the list and switch it on, then come back.",
                    color = Ink.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text("Let's go!", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.End).clip(RoundedCornerShape(22.dp)).background(Plum)
                    .clickable(onClick = onDone).padding(horizontal = 22.dp, vertical = 10.dp))
        }
    }
}

@Composable
private fun WelcomeButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Text(
        text, color = if (enabled) Color.White else Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(22.dp))
            .background(if (enabled) Plum else Mint)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}


private val byName = Loot.items.associateBy { it.name }

/** Colours every [Item name] by its rarity, WoW-style. */
fun itemText(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    val re = Regex("\\[([^\\]]+)]")
    for (m in re.findAll(text)) {
        append(text.substring(i, m.range.first))
        val item = byName[m.groupValues[1]]
        if (item != null) {
            withStyle(SpanStyle(color = item.rarity.ink, fontWeight = FontWeight.Bold)) { append("[${item.name}]") }
        } else {
            append(m.value)
        }
        i = m.range.last + 1
    }
    append(text.substring(i))
}

/** The Tea Garden's look in 20 steps, from ash (0) to restored (20). */
fun gardenStage(ctx: Context): Int = (Chapter.gardenProgress(ctx) * 20).roundToInt()
