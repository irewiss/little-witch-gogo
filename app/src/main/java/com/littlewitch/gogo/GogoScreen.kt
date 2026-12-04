package com.littlewitch.gogo

import android.Manifest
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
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
enum class Force(val label: String) { AUTO("Auto"), IDLE("Idle"), READING("Reading"), THINKING("Thinking"),
    SLEEPING("Sleeping"), STRETCHING("Stretching"), BREWING("Brewing"), EATING("Eating"), GREETING("Pouic"),
    TREASURE("Treasure"), EXPLORING("Out exploring") }

private const val STEP_GOAL = 5000L
private const val PHONE_GOAL_MIN = 120L

@Composable
fun GogoScreen(resumeCount: Int, isResumed: Boolean = true, startForce: Force = Force.AUTO, startSettings: Boolean = false) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var place by remember { mutableStateOf(Places.ATELIER) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var flip by remember { mutableStateOf(false) }
    val prefs = remember { ctx.getSharedPreferences("gogo_ui", Context.MODE_PRIVATE) }

    // ---- assets
    var bgs by remember { mutableStateOf<Map<Place, ImageBitmap>>(emptyMap()) }
    var loaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            Sound.init(ctx)
            bgs = (Places.INDOOR + Places.OUTDOOR).associateWith { loadAssetBitmap(ctx, it.asset) }
            SpriteBank.loadAll(ctx)
        }
        loaded = true
    }
    var muted by remember { mutableStateOf(Sound.muted) }
    // Ambience follows the place, and stops while the app is in the background.
    LaunchedEffect(place, isResumed, loaded) {
        if (!loaded) return@LaunchedEffect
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
    var liveCounter by remember { mutableLongStateOf(-1L) }
    var lastStepAt by remember { mutableLongStateOf(0L) }
    // Steps seen in the last 30 s, from the step counter and from the step detector (some phones only send one of them live).
    val counterSteps = remember { ArrayDeque<Pair<Long, Long>>() }
    val detectorSteps = remember { ArrayDeque<Long>() }
    var stepEvents by remember { mutableIntStateOf(0) }
    // Seconds in which the phone was shaken like a walking step (the step counter can lag far behind).
    val movingSeconds = remember { ArrayDeque<Long>() }
    var motionSecond by remember { mutableLongStateOf(0L) }
    var motionPeak by remember { mutableFloatStateOf(0f) }
    var motionInfo by remember { mutableStateOf("—") }
    var walking by remember { mutableStateOf(false) }

    // ---- presentation state
    var force by remember { mutableStateOf(startForce) }
    var forceTod by remember { mutableStateOf<TimeOfDay?>(null) }
    var clockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val tod = forceTod ?: timeOfDayNow()
    var anim by remember { mutableStateOf<Anim?>(null) }
    var frame by remember { mutableIntStateOf(0) }
    var bubble by remember { mutableStateOf<String?>(null) }
    var bubbleId by remember { mutableIntStateOf(0) }
    var stretchPending by remember { mutableStateOf(false) }
    var tapPending by remember { mutableStateOf(false) }
    var interrupt by remember { mutableIntStateOf(0) }
    var showLog by remember { mutableStateOf(false) }
    var showFinds by remember { mutableStateOf(false) }
    var appMin by remember { mutableLongStateOf(GogoLog.appMinutesToday(ctx)) }
    var showSettings by remember { mutableStateOf(startSettings) }
    var showWelcome by remember { mutableStateOf(!prefs.getBoolean("welcomed", false)) }
    var seconds by remember { mutableFloatStateOf(0f) }

    var bubbleMs by remember { mutableLongStateOf(4_500L) }
    var holdUntil by remember { mutableLongStateOf(0L) }
    fun say(text: String, ms: Long = 4_500L) {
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
            interrupt++
        }
    }
    fun onCounter(now: Long, v: Long) {
        if (liveCounter >= 0 && v > liveCounter) {
            lastStepAt = now
            counterSteps.addLast(now to (v - liveCounter))
        }
        if (v >= liveCounter) liveCounter = v
        checkWalking(now)
    }
    /** Phone moving like a walk for 6 of the last 8 seconds counts as walking, even before the step counter catches up. */
    fun onAccel(now: Long, x: Float, y: Float, z: Float) {
        val dev = kotlin.math.abs(kotlin.math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH)
        val sec = now / 1000
        if (sec != motionSecond) {
            if (motionPeak > 1.3f) movingSeconds.addLast(motionSecond)
            while (movingSeconds.isNotEmpty() && sec - movingSeconds.first() > 8) movingSeconds.removeFirst()
            motionInfo = "moving ${movingSeconds.size}/8 s"
            motionSecond = sec
            motionPeak = 0f
            if (movingSeconds.size >= 6) {
                lastStepAt = now
                if (!walking) { walking = true; interrupt++ }
            }
        }
        if (dev > motionPeak) motionPeak = dev
    }
    fun onDetectorStep(now: Long) {
        lastStepAt = now
        detectorSteps.addLast(now)
        checkWalking(now)
    }

    var pouic by remember { mutableStateOf(GogoLog.hasPouic(ctx)) }

    suspend fun refresh(counterHint: Long? = null, holdWalk: Boolean = false): Snapshot {
        stepPerm = Signals.hasStepPermission(ctx)
        usagePerm = Signals.hasUsageAccess(ctx)
        val counter = counterHint ?: withContext(Dispatchers.IO) { Signals.readStepCounter(ctx) }
        val s = withContext(Dispatchers.IO) { GogoLog.sync(ctx, counter, holdWalk = holdWalk) }
        snap = s
        charging = s.charging
        entries = withContext(Dispatchers.IO) { GogoLog.entries(ctx) }
        if (s.newEntries.any { it.kind == Kind.FRIEND }) {
            pouic = true
            sayCheckIn("An otter followed me home! I'm calling him Pouic. Can we keep him?")
            Sound.play(Sound.Sfx.FOUND)
        }
        if (s.walkedSinceLast > 0 && !walking) {
            val best = s.newEntries.filter { it.kind == Kind.WALK }.flatMap { it.items }
                .mapNotNull { id -> Loot.items.firstOrNull { it.id == id } }.maxByOrNull { it.rarity }
            if (best != null) {
                sayCheckIn("Look what I found: ${best.name}!")
                Sound.play(Sound.Sfx.FOUND)
            }
            tapPending = true // a little "thinking about my finds" moment
            interrupt++
        }
        return s
    }

    // On every resume: re-read the counters, maybe stretch.
    LaunchedEffect(resumeCount) {
        val s = refresh(holdWalk = Places.isOutdoor(place))
        val firstToday = GogoLog.takeMorningStretch(ctx)
        if (firstToday) {
            stretchPending = true
            interrupt++
        }
        if (!showWelcome) {
            val visit = CheckIn.Visit(
                charging = s.charging,
                walkedSinceLast = s.walkedSinceLast,
                firstVisitToday = firstToday,
                tod = forceTod ?: timeOfDayNow(),
                phoneMinutesToday = s.phoneMinutesToday,
            )
            withContext(Dispatchers.IO) { CheckIn.lineFor(ctx, visit) }?.let { sayCheckIn(it) }
        }
    }

    // While the screen is open: log every minute, charging every few seconds, clock.
    LaunchedEffect(isResumed) {
        if (!isResumed) return@LaunchedEffect
        var n = 0
        var tick = System.currentTimeMillis()
        while (isActive) {
            delay(5_000)
            val t = System.currentTimeMillis()
            // Gogo studies while you keep her company.
            withContext(Dispatchers.IO) { GogoLog.addAppTime(ctx, t - tick) }
            tick = t
            appMin = GogoLog.appMinutesToday(ctx)
            clockNow = t
            // Some phones hold step events back: ask the counter directly too.
            if (stepPerm) withContext(Dispatchers.IO) { Signals.readStepCounter(ctx, 2_000) }?.let { onCounter(System.currentTimeMillis(), it) }
            val c = Signals.isCharging(ctx)
            if (c != charging) { charging = c; interrupt++ }
            // Stopped for 20 seconds: the outing is over.
            if (walking && System.currentTimeMillis() - lastStepAt > 20_000) {
                walking = false
                interrupt++
            }
            if (++n % 12 == 0) refresh(liveCounter.takeIf { it >= 0 }, holdWalk = walking || Places.isOutdoor(place))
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
    /** Research activities she rotates through while the phone is still (weight, loops). Never twice in a row. */
    fun pickActivity(): Pair<Anim, Int> {
        val options = buildList {
            add(Triple(Anim.READING, 30, 8)); add(Triple(Anim.THINKING, 12, 1)); add(Triple(Anim.BREWING, 18, 8))
            add(Triple(Anim.EATING, 12, 6)); add(Triple(Anim.IDLE, 10, 3))
            if (pouic) add(Triple(Anim.GREETING, 14, 2))
        }.filter { it.first != lastActivity }
        var roll = (Math.random() * options.sumOf { it.second }).toInt()
        val pick = options.first { roll -= it.second; roll < 0 }
        lastActivity = pick.first
        return pick.first to pick.third
    }

    suspend fun playFrames(a: Anim, order: IntProgression) {
        anim = a
        for (f in order) {
            frame = f
            delay(a.frameMs)
        }
    }

    /** Think, announce, vanish, change place, appear. */
    suspend fun teleport(to: Place, line: String) {
        offsetX = 0f
        flip = false
        sayCheckIn(line)
        playFrames(Anim.THINKING, 0 until Anim.THINKING.frames)
        Sound.play(Sound.Sfx.WHOOSH)
        playFrames(Anim.TELEPORTING, 0 until Anim.TELEPORTING.frames)
        place = to
        Sound.play(Sound.Sfx.SPELL)
        playFrames(Anim.TELEPORTING, Anim.TELEPORTING.frames - 1 downTo 0)
    }

    /** Steps walked since she last came home, read live inside the director. */
    fun outingStepsNow(): Long {
        val sn = snap
        val live = if (sn != null && sn.lastCounter >= 0 && liveCounter > sn.lastCounter) liveCounter - sn.lastCounter else 0L
        return GogoLog.pendingSteps(ctx) + live
    }

    /** One find on screen: she spots a chest and lifts it, then holds the hug pose a moment. */
    suspend fun findTreasure() {
        Sound.play(Sound.Sfx.FOUND)
        say(Story.bubble(Anim.TREASURE, forceTod ?: timeOfDayNow()))
        playFrames(Anim.TREASURE, 0 until Anim.TREASURE.frames)
        delay(600)
    }

    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        var wanderLoops = 0
        // Finds shown during this outing (one per 400 steps, at most 5, as in the loot rules).
        var findBucket = outingStepsNow() / 400
        var findsShown = 0
        while (isActive) {
            val wantsOut = (walking && force == Force.AUTO) || force == Force.EXPLORING
            val outside = Places.isOutdoor(place)

            // Walking with the phone: go outdoors.
            if (wantsOut && !outside) {
                val to = Trips.pickOutdoor()
                teleport(to, Trips.departure(to))
                sayCheckIn(Trips.arrival(to))
                wanderLoops = 0
                findBucket = outingStepsNow() / 400
                findsShown = 0
                continue
            }
            // Phone still again: back indoors, then count the finds.
            if (!wantsOut && outside && force == Force.AUTO) {
                val to = Trips.pickIndoor()
                teleport(to, Trips.goingIn(to))
                if (to == Places.CAVE) Sound.play(Sound.Sfx.SIGH)
                refresh(liveCounter.takeIf { it >= 0 }, holdWalk = false)
                continue
            }

            if (outside) {
                // Every 400 steps she finds something (the loot itself is rolled when she gets home).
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
                // Wander back and forth across the circle; now and then stop to look around.
                if (wanderLoops >= 5 && force == Force.AUTO) {
                    wanderLoops = 0
                    if (System.currentTimeMillis() > holdUntil) say(Trips.wandering(place))
                    playFrames(if (Math.random() < 0.5) Anim.THINKING else Anim.IDLE, 0 until 7)
                    continue
                }
                // Separate left and right sheets, never mirrored, so the crystal stays on her left eye.
                val speed = 4.5f // image pixels per frame
                for (f in 0 until Anim.WALK_RIGHT.frames) {
                    anim = if (flip) Anim.WALK_LEFT else Anim.WALK_RIGHT
                    frame = f
                    val dir = if (flip) -1f else 1f
                    offsetX += dir * speed
                    if (offsetX > place.walkRange) flip = true
                    if (offsetX < -place.walkRange) flip = false
                    delay(anim!!.frameMs)
                }
                wanderLoops++
                continue
            }

            offsetX = 0f
            flip = false
            val next: Pair<Anim?, Int> = when {
                force != Force.AUTO && force != Force.EXPLORING -> Anim.valueOf(force.name) to 1
                charging -> Anim.SLEEPING to 2
                stretchPending -> { stretchPending = false; Anim.STRETCHING to 1 }
                tapPending -> { tapPending = false; Anim.THINKING to 1 }
                else -> pickActivity()
            }
            val (a, loops) = next
            if (a != anim) {
                val previous = anim
                anim = a
                when (a) {
                    Anim.READING -> Sound.play(if (Math.random() < 0.5) Sound.Sfx.PAGE1 else Sound.Sfx.PAGE2)
                    Anim.STRETCHING -> Sound.play(Sound.Sfx.YAWN)
                    else -> {}
                }
                // Speak on the important changes, sometimes on the others.
                val free = System.currentTimeMillis() > holdUntil
                if (free && (a == Anim.SLEEPING || a == Anim.STRETCHING || previous == null ||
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
            loop@ for (l in 0 until loops) {
                for (f in 0 until a.frames) {
                    frame = f
                    delay(a.frameMs)
                    if (interrupt != token) break@loop
                }
            }
        }
    }

    // ---- permission requests
    val stepPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        stepPerm = it
        scope.launch { refresh() }
    }
    fun askSteps() = stepPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
    fun openUsageAccess() {
        ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    // ---- derived numbers
    val s = snap
    val stepsToday = (s?.stepsToday ?: 0L) +
        if (s != null && s.lastCounter >= 0 && liveCounter > s.lastCounter) liveCounter - s.lastCounter else 0L
    val phoneMin = maxOf(s?.phoneMinutesToday ?: 0L, appMin)
    val progress = (stepsToday.toFloat() / STEP_GOAL + phoneMin.toFloat() / PHONE_GOAL_MIN).coerceIn(0f, 1f)
    val liveSinceSync = if (s != null && s.lastCounter >= 0 && liveCounter > s.lastCounter) liveCounter - s.lastCounter else 0L
    val outingSteps = GogoLog.pendingSteps(ctx) + liveSinceSync
    val studiedSince = GogoLog.studiedSinceLast(ctx, phoneMin)
    val outside = Places.isOutdoor(place)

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
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(a, scene, offsetX) {
                    detectTapGestures { p ->
                        if (a != null && a != Anim.TELEPORTING && scene.spriteRect(a, offsetX).contains(p)) {
                            Sound.play(Sound.Sfx.TAP)
                            say(Story.tapped())
                            tapPending = true
                            interrupt++
                        }
                    }
                }
        ) {
            val buddy = if (a == Anim.GREETING) SpriteBank.frames(ctx, Anim.POUIC).let { it[frame % it.size] } else null
            drawScene(scene, b, tod, sprite, a, seconds, offsetX, flip, buddy)
        }

        // Title
        Column(Modifier.align(Alignment.TopStart).padding(start = 24.dp, top = 16.dp)) {
            Text(place.name, color = Color.White, fontSize = 26.sp, fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold, style = shadowStyle)
            Text("Chapter 1 · ${tod.label} · ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clockNow))}",
                color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, style = shadowStyle)
        }

        // Menu buttons, right side
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 20.dp, top = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RoundButton("📜", "Log") { showLog = true; showSettings = false }
            RoundButton("🎒", "Finds") { showFinds = true; showLog = false; showSettings = false }
            RoundButton("⚗", "Craft", dim = true) { say("Crafting comes soon! I'm still sorting my jars.") }
            RoundButton("📖", "Grimoire", dim = true) { say("My grimoire is a mess right now. Soon!") }
            RoundButton("⚙", "Settings") { showSettings = true; showLog = false }
        }

        // Speech bubble above Gogo's hat
        val bubbleText = bubble
        if (bubbleText != null && a != null && a != Anim.TELEPORTING) {
            val cx = scene.feetX(offsetX)
            val top = scene.headTop(a)
            val maxW = with(density) { 240.dp.roundToPx() }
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
                Text(bubbleText, color = Ink, fontSize = 14.sp)
            }
        }

        // Three bars, bottom left: walking and research toward the next find, and today's goal.
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 16.dp)
                .width(230.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Plum.copy(alpha = 0.78f))
                .border(1.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val walkFrac = (outingSteps % 400) / 400f
            ProgressLine("👣", "Walking", "${outingSteps % 400} / 400", walkFrac, Mint, active = outside || walking,
                hint = if (walking && !outside) "heading out…" else if (!walking && outside && force == Force.AUTO) "stopping…" else null)
            ProgressLine("📖", "Research", "${studiedSince % 10} / 10 min", (studiedSince % 10) / 10f, Gold, active = !outside && !walking)
            ProgressLine("✨", "Today", "${(progress * 100).toInt()}%", progress, Lilac, active = false)
        }

        if (showLog) {
            SidePanel("Gogo's log", onClose = { showLog = false }) {
                LogList(entries)
            }
        }
        if (showFinds) {
            SidePanel("Gogo's finds", onClose = { showFinds = false }) {
                FindsList(remember(entries) { Loot.collection(ctx) })
            }
        }
        if (showSettings) {
            SidePanel("Settings", onClose = { showSettings = false }) {
                SettingsContent(
                    stepPerm = stepPerm, hasSensor = Signals.hasStepSensor(ctx), usagePerm = usagePerm,
                    onSteps = { askSteps() }, onUsage = { openUsageAccess() },
                    snap = snap, liveCounter = liveCounter, charging = charging,
                    liveInfo = "Live steps: ${stepEvents} events · last step ${if (lastStepAt == 0L) "never" else "${(clockNow - lastStepAt).coerceAtLeast(0) / 1000} s ago"} · $motionInfo · walking: ${if (walking) "yes" else "no"}",
                    force = force, onForce = { force = it; interrupt++ },
                    forceTod = forceTod, onForceTod = { forceTod = it },
                    muted = muted, onMuted = { muted = it; Sound.setMuted(it) },
                    pouic = pouic, onPouic = { pouic = it; GogoLog.setPouic(ctx, it) },
                    onSync = { scope.launch { refresh() } },
                    onClear = {
                        GogoLog.clearAll(ctx)
                        scope.launch { refresh() }
                    },
                )
            }
        }

        if (showWelcome) {
            Welcome(
                stepPerm = stepPerm, usagePerm = usagePerm,
                onSteps = { askSteps() }, onUsage = { openUsageAccess() },
                onDone = {
                    prefs.edit().putBoolean("welcomed", true).apply()
                    showWelcome = false
                    say("Hi! I can see you through my crystal eye.")
                }
            )
        }
    }
}

@Composable
private fun Chip(icon: String, text: String) {
    Row(
        Modifier.clip(RoundedCornerShape(20.dp)).background(Plum.copy(alpha = 0.78f))
            .border(1.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProgressLine(icon: String, label: String, value: String, frac: Float, color: Color, active: Boolean, hint: String? = null) {
    val dim = if (active) 1f else 0.6f
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 12.sp)
            Spacer(Modifier.width(5.dp))
            Text(label, color = color.copy(alpha = dim), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (hint != null) {
                Spacer(Modifier.width(6.dp))
                Text(hint, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(value, color = Color.White.copy(alpha = dim), fontSize = 11.sp)
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { frac.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(if (active) 6.dp else 4.dp).clip(RoundedCornerShape(3.dp)),
            color = color.copy(alpha = dim),
            trackColor = Color.White.copy(alpha = 0.15f),
        )
    }
}

@Composable
private fun RoundButton(icon: String, label: String, dim: Boolean = false, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            Modifier.size(52.dp).clip(CircleShape)
                .background(Plum.copy(alpha = if (dim) 0.55f else 0.85f))
                .border(1.5.dp, Gold.copy(alpha = if (dim) 0.4f else 0.9f), CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 22.sp) }
        Text(label, color = Color.White.copy(alpha = if (dim) 0.6f else 1f), fontSize = 11.sp, style = shadowStyle)
    }
}

@Composable
private fun SidePanel(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(onClick = onClose)) {
        Column(
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.52f)
                .background(Plum.copy(alpha = 0.96f))
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Gold, fontSize = 22.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Text("✕", color = Color.White, fontSize = 22.sp, modifier = Modifier.clickable(onClick = onClose).padding(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun LogList(entries: List<LogEntry>) {
    if (entries.isEmpty()) {
        Text("Nothing yet. Walk a little or use your phone, and Gogo will write it down.",
            color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
        return
    }
    val dayFmt = remember { SimpleDateFormat("EEEE d MMMM", Locale.getDefault()) }
    val grouped = remember(entries) { entries.groupBy { dayKey(it.time) } }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        grouped.forEach { (_, list) ->
            item {
                Text(dayFmt.format(Date(list.first().time)), color = Gold.copy(alpha = 0.9f), fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            }
            items(list) { e ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.07f))
                        .padding(10.dp)
                ) {
                    Text(e.kind.icon, fontSize = 20.sp, modifier = Modifier.padding(end = 10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(GogoLog.clock(e.time), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(e.signal, color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(itemText(e.story), color = Color.White, fontSize = 14.sp)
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
            Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        }
        if (granted) {
            Text("✓ On", color = Mint, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        } else {
            PillButton(action, onClick)
        }
    }
}

@Composable
private fun PillButton(text: String, onClick: () -> Unit, selected: Boolean = false) {
    Text(
        text,
        color = if (selected) Ink else Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) Gold else Color.White.copy(alpha = 0.12f))
            .border(1.dp, Gold, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun SettingsContent(
    stepPerm: Boolean, hasSensor: Boolean, usagePerm: Boolean,
    onSteps: () -> Unit, onUsage: () -> Unit,
    snap: Snapshot?, liveCounter: Long, charging: Boolean, liveInfo: String,
    force: Force, onForce: (Force) -> Unit,
    forceTod: TimeOfDay?, onForceTod: (TimeOfDay?) -> Unit,
    muted: Boolean, onMuted: (Boolean) -> Unit,
    pouic: Boolean, onPouic: (Boolean) -> Unit,
    onSync: () -> Unit, onClear: () -> Unit,
) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        PermissionRow("Steps", if (hasSensor) "Gogo explores when you walk." else "This phone has no step counter.",
            stepPerm, "Allow", onSteps)
        PermissionRow("Screen time", "Gogo does her research while your screen is on. Only on/off time and unlocks, never which apps.",
            usagePerm, "Open settings", onUsage)
        Text("Nothing leaves your phone. There is no server.", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Sound", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            PillButton(if (muted) "🔇 Off" else "🔊 On", { onMuted(!muted) }, selected = !muted)
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Pouic (test)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            PillButton(if (pouic) "🦦 With Gogo" else "Locked", { onPouic(!pouic) }, selected = pouic)
        }

        Spacer(Modifier.height(14.dp))
        Text("Test tools", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("Force what Gogo does:", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        FlowButtons(Force.entries.map { it.label }, Force.entries.indexOf(force)) { onForce(Force.entries[it]) }
        Text("Force the time of day:", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        val tods = listOf<TimeOfDay?>(null) + TimeOfDay.entries
        FlowButtons(tods.map { it?.label ?: "Auto" }, tods.indexOf(forceTod)) { onForceTod(tods[it]) }

        Spacer(Modifier.height(10.dp))
        Text(
            "Step counter: ${if (liveCounter >= 0) liveCounter else snap?.lastCounter ?: "—"} since boot\n" +
                "Steps today: ${snap?.stepsToday ?: "—"} · Screen on today: ${snap?.phoneMinutesToday ?: "—"} min · " +
                "Unlocks: ${snap?.unlocksToday ?: "—"} · Charging: ${if (charging) "yes" else "no"}\n$liveInfo",
            color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton("Update log now", onSync)
            PillButton("Erase log", onClear)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun FlowButtons(labels: List<String>, selected: Int, onPick: (Int) -> Unit) {
    // Two rows are enough for the handful of options.
    val half = (labels.size + 1) / 2
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        listOf(0 until half, half until labels.size).forEach { range ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in range) PillButton(labels[i], { onPick(i) }, selected = i == selected)
            }
        }
    }
}

@Composable
private fun Welcome(stepPerm: Boolean, usagePerm: Boolean, onSteps: () -> Unit, onUsage: () -> Unit, onDone: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = 520.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Paper)
                .border(2.dp, Gold, RoundedCornerShape(20.dp))
                .padding(22.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("\"Can you hear me? It's Gogo!\"", color = Ink, fontSize = 20.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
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
            withStyle(SpanStyle(color = Color(item.rarity.color), fontWeight = FontWeight.Bold)) { append("[${item.name}]") }
        } else {
            append(m.value)
        }
        i = m.range.last + 1
    }
    append(text.substring(i))
}

@Composable
private fun FindsList(found: Map<Item, Int>) {
    if (found.isEmpty()) {
        Text("Nothing on the shelf yet. Go for a walk, or keep Gogo company while she does her research.",
            color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
        return
    }
    val total = Loot.items.size
    Text("${found.size} of $total found", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(found.entries.sortedWith(compareByDescending<Map.Entry<Item, Int>> { it.key.rarity }.thenBy { it.key.name }).toList()) { (item, n) ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.07f))
                    .border(1.dp, Color(item.rarity.color).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.name, color = Color(item.rarity.color), fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    if (n > 1) Text("×$n", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                }
                Text(item.rarity.label + if (item.source == Source.WALK) " · found outside" else " · found in a book",
                    color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
                Text(item.flavor, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
        }
    }
}
