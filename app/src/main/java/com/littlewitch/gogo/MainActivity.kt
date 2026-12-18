package com.littlewitch.gogo

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    /** Bumped on every resume, so the screen re-reads the step counters. */
    private val resumes = mutableIntStateOf(0)
    private val resumed = mutableStateOf(false)
    /**
     * The title screen: once per process start, never when the game comes back from the background.
     * Not tied to savedInstanceState: after an update or when Android has closed the game in the background,
     * reopening it restores the old activity WITH a saved state, and the title was skipped (build 359).
     */
    private val title = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title.value = !TitleGate.shown
        // The visual-novel prologue plays after the title on a fresh save, before the first-gameplay tutorial.
        Prologue.up.value = Prologue.needed(this)
        Crash.install(this)
        GameClock.init(this)
        Music.init(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        // The screen stays awake while the game is open (Raphael, 2026-12-14: it went to sleep far too quickly).
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            // The phone's own text size is followed up to 1.15x. Above that the HUD buttons, plaque and chips (laid out
            // for a 360 dp tall landscape screen) cover each other; Settings → Large text enlarges every window's text
            // instead (common game practice: the game offers its own text size, review 2026-12-16).
            val dens = androidx.compose.ui.platform.LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                androidx.compose.ui.unit.Density(dens.density, dens.fontScale.coerceAtMost(1.15f))) {
            Box(Modifier.fillMaxSize().pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) { awaitPointerEvent(PointerEventPass.Initial); Touch.last = SystemClock.uptimeMillis() }
                }
            }) {
                // The game loads under the title but counts as not resumed until it is gone (no check-in,
                // Study or tutorial start hidden behind it).
                val prologue = Prologue.up.value
                // Background music (Music.kt): the title track, louder on the title, softer in the game, silent under the
                // prologue, while Gogo studies and in the background. After a Study it waits 2 s so its end chime plays alone.
                val ctx = androidx.compose.ui.platform.LocalContext.current
                val quiet = Music.quiet.value
                androidx.compose.runtime.LaunchedEffect(title.value, prologue, resumed.value, quiet) {
                    when {
                        !resumed.value -> Music.to(ctx, 0f, 0)
                        title.value -> Music.to(ctx, Music.TITLE, 2500)
                        prologue -> Music.to(ctx, 0f, 1200)
                        quiet -> Music.to(ctx, 0f, 2000)
                        else -> Music.to(ctx, Music.GAME, 3000, delayMs = 2000)
                    }
                }
                GameScreen(resumes.intValue, resumed.value && !title.value && !prologue, titleUp = title.value || prologue)
                // Under the title's fade-out the prologue starts from black: the game screen never shows first (Raphael).
                if (prologue && title.value) androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black))
                if (prologue && !title.value) PrologueScreen(foreground = resumed.value) { Prologue.up.value = false }
                if (title.value) TitleScreen(foreground = resumed.value) { TitleGate.shown = true; title.value = false }
            }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Back within 10 s: the Study session never noticed. Longer: it waits, paused.
        Study.onReturn(this)
        // Coming back counts as a touch (no auto-Study the moment the game reopens), unless Gogo is still
        // studying by herself through a locked screen: then the first real touch ends it.
        if (Study.get(this).let { !(it.auto && it.state == Study.State.RUNNING) }) Touch.last = SystemClock.uptimeMillis()
        resumed.value = true
        resumes.intValue++
    }

    override fun onPause() {
        Study.onLeave(this)
        resumed.value = false
        super.onPause()
    }
}

/** The last touch anywhere (uptime ms): the HUD fades and the Study screen dims after a while without one. */
object Touch {
    @Volatile var last: Long = SystemClock.uptimeMillis()
    fun idleMs(): Long = SystemClock.uptimeMillis() - last
}

/** Lives as long as the process: a fresh process (first launch, after an update, after Android closed the game) shows the title once. */
object TitleGate {
    @Volatile var shown = false
}
