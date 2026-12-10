package com.littlewitch.gogo

import android.os.Bundle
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

class MainActivity : ComponentActivity() {
    /** Bumped on every resume, so the screen re-reads the counters. */
    private val resumes = mutableIntStateOf(0)
    private val resumed = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            Box(Modifier.fillMaxSize()) {
                GogoScreen(resumes.intValue, resumed.value, !started, startForce ?: Force.AUTO, startSettings, startPanel)
                if (!started) TitleScreen(onStart = { started = true })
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
