package com.littlewitch.gogo

import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private const val LAMP_AFTER_MS = 10 * 60_000L

class MainActivity : ComponentActivity() {
    /** Bumped on every resume, so the screen re-reads the counters. */
    private val resumes = mutableIntStateOf(0)
    private val resumed = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Crash.install(this)
        GameClock.init(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        SyncWorker.schedule(this)
        // Focus mode: while Gogo is open the screen stays awake, so research keeps counting.
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // Test hooks for the emulator screenshots: skip the welcome card, force a state, open settings.
        if (intent.getBooleanExtra("skipWelcome", false)) {
            getSharedPreferences("gogo_ui", MODE_PRIVATE).edit().putBoolean("welcomed", true).apply()
        }
        // Screenshots: start in Focus or Explore, optionally with today's idle steps used up.
        intent.getStringExtra("mode")?.let { m -> Mode.entries.firstOrNull { it.name == m }?.let { GogoLog.setMode(this, it) } }
        if (intent.getBooleanExtra("idleFull", false)) GogoLog.fillIdleForTest(this)
        // Screenshots at every size: interface size, and the search bar on show.
        if (intent.hasExtra("uiScale")) getSharedPreferences("gogo_ui", MODE_PRIVATE).edit()
            .putFloat("uiScale", intent.getFloatExtra("uiScale", 0.85f)).apply()
        TestHooks.searchDemo = intent.getBooleanExtra("searchDemo", false)
        if (intent.getBooleanExtra("craftKit", false) && Craft.shelf(this).isEmpty()) {
            Craft.testKit(this)
            Craft.startBrew(this, Craft.recipes.first())
        }
        val startForce = intent.getStringExtra("force")?.let { f -> Force.entries.firstOrNull { it.name == f } }
        val startSettings = intent.getBooleanExtra("settings", false)
        val startPanel = intent.getStringExtra("panel")
        // Sample finds and discoveries, so the screenshots show filled windows.
        if (intent.getBooleanExtra("demoData", false)) GogoLog.setPouic(this, true)
        if (intent.getBooleanExtra("mapDemo", false) && Atlas.opened(this).size < 2) Atlas.forceOpenNext(this)
        if (intent.getBooleanExtra("demoData", false) && Loot.collection(this).isEmpty()) {
            Loot.add(this, Loot.items.filterIndexed { i, _ -> i % 3 != 1 }, announce = false)
            repeat(9) { Discoveries.discover(this) }
        }
        val skipTitle = intent.getBooleanExtra("skipWelcome", false)
        setContent {
            // The game composes (and loads) under the title screen; START lifts the title away.
            var started by rememberSaveable { mutableStateOf(skipTitle) }
            // Night lamp: after 10 minutes without a touch the screen dims to save battery; research keeps counting.
            // The first tap only wakes the screen, so it can't press a button you didn't see.
            var lamp by remember { mutableStateOf(false) }
            LaunchedEffect(resumed.value) {
                while (resumed.value) {
                    delay(15_000)
                    val idle = Touch.idleMs() >= LAMP_AFTER_MS
                    if (idle != lamp) lamp = idle
                }
            }
            LaunchedEffect(lamp) {
                window.attributes = window.attributes.apply {
                    screenBrightness = if (lamp) 0.02f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                }
            }
            var crashAsk by remember { mutableStateOf(Crash.pending(this@MainActivity)) }
            Box(Modifier.fillMaxSize().pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) { awaitPointerEvent(PointerEventPass.Initial); Touch.last = SystemClock.uptimeMillis() }
                }
            }) {
                GogoScreen(resumes.intValue, resumed.value, !started, startForce ?: Force.AUTO, startSettings, startPanel)
                if (!started) TitleScreen(onStart = { started = true })
                if (started && crashAsk) {
                    ConfirmScroll("Gogo's app closed by itself last time",
                        "A short report says where it broke. It holds no personal data. Share it with the developer?",
                        yes = "Share report", no = "Not now",
                        onYes = { crashAsk = false; Crash.share(this@MainActivity) },
                        onNo = { crashAsk = false; Crash.discard(this@MainActivity) })
                }
                if (lamp) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            Touch.last = SystemClock.uptimeMillis(); lamp = false
                        }, contentAlignment = Alignment.Center) {
                        Text("Gogo is studying quietly. Tap to wake the screen.", color = Color.White.copy(alpha = 0.5f), fontSize = 16.sp)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumed.value = true
        resumes.intValue++
    }

    override fun onPause() {
        resumed.value = false
        super.onPause()
    }
}

/** The last touch anywhere on the game (uptime ms): the night lamp and the Undisturbed bonus both read it. */
object Touch {
    @Volatile var last: Long = SystemClock.uptimeMillis()
    fun idleMs(): Long = SystemClock.uptimeMillis() - last
    /** No touch for this long with the game on screen: research counts 25% more (Raphael, 2026-12-11). */
    const val UNDISTURBED_MS = 60_000L
}
