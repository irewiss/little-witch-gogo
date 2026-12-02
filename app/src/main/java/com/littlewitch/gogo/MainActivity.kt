package com.littlewitch.gogo

import android.os.Bundle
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
        setContent { GogoScreen(resumes.intValue, resumed.value) }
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
