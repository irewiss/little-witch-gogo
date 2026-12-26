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
    /** The ash scene is on screen as part of the story (AshActivity): the game waits under it, like under the prologue. */
    private val ashUp = mutableStateOf(false)
    /** The game has gone under the ash scene since it was opened (so the next resume means the scene has closed). */
    private var ashLeft = false
    /** Developer menu (DevMenu.kt): the step the opening story starts at (-1: its save point), and the keys that start the
     *  story and the game screen afresh after a jump. */
    private val devFrom = mutableIntStateOf(-1)
    private val storyKey = mutableIntStateOf(0)
    private val gameKey = mutableIntStateOf(0)

    /**
     * Chapter 1 order (Raphael, 2026-12-22): prologue, then the ash scene, then the Atelier's constellation (Tutorial).
     * The walk to Kamon and the dragon fight play inside the prologue screen, before this (thread "Kamon sequence").
     * The prologue moves the tutorial on to RUNES, so the test is "Atelier circle not done yet", not "tutorial at INTRO".
     */
    private fun startAshIfNeeded() {
        if (ashNext() && !Prologue.up.value) startAsh()
    }

    /** Whether the ash scene comes right after the opening story. */
    private fun ashNext() = Save(this).let { it.tutorial < Tutorial.DONE && !it.circleDone(Places.ATELIER.id) && !it.ashDone }

    /** The ash scene, story version: it marks itself as played when it closes (see onResume). */
    private fun startAsh() {
        ashUp.value = true
        startActivity(android.content.Intent(this, AshActivity::class.java).putExtra(AshActivity.EXTRA_STORY, true))
    }

    /** A jump picked in the developer menu (Raphael, 2026-12-24). It works from the title, in the story and in the game. */
    private fun devJump(j: Dev.Jump) {
        TitleGate.shown = true
        title.value = false
        when (j) {
            // The opening story from that part, inside the game: when it ends, the ash scene plays (even if this save has seen it),
            // then the game goes on as after a normal play.
            is Dev.Jump.Part -> { devFrom.intValue = j.step; storyKey.intValue++; Prologue.up.value = true }
            // The game where it starts after the story (the Atelier's circle on a fresh save); a further save keeps its progress.
            Dev.Jump.Atelier -> {
                devFrom.intValue = -1; Prologue.up.value = false
                Prologue.finish(this)
                // The evening card and Gogo's lines play again (they come once per save).
                Save(this).apply { ashDone = true; scene = Places.ATELIER.id; p.edit().remove("g_bridge").apply() }
                gameKey.intValue++
            }
            Dev.Jump.Ash -> { devFrom.intValue = -1; Prologue.up.value = false; Prologue.finish(this); startAsh() }
            // Kamon and Mouhtsue restored (every circle awake and clean): the towns around them open when the game starts.
            Dev.Jump.Towns, Dev.Jump.AllTowns, Dev.Jump.Beam -> {
                devFrom.intValue = -1; Prologue.up.value = false
                Prologue.finish(this)
                Save(this).apply {
                    ashDone = true
                    if (tutorial < Tutorial.DONE) tutorial = Tutorial.DONE
                    studyOpen = true; walkOpen = true
                    // The beam jump is Kamon alone, with its bar still to fill.
                    val towns = if (j == Dev.Jump.Beam) listOf(World.HOME) else listOf(World.HOME, World.MOUHTSUE)
                    towns.flatMap { it.scenes }.forEach { sd -> openScene(sd.place.id); setCircleDone(sd.place.id); Clean.setDone(this, sd.place.id) }
                    Clean.setAny(this)
                    // These towns are connected, and the map has not played their roads yet.
                    p.edit().putBoolean("linkMig", true).remove("linkSeen").apply()
                    if (j != Dev.Jump.Beam) {
                        val opened = towns.flatMap { Connection.link(this, it) }.filter { !World.restored(this, it) }
                        p.edit().putString("pickNew", opened.joinToString(",") { it.id.toString() }).apply()
                    }
                    scene = Places.GROVE.id
                    if (j == Dev.Jump.AllTowns) World.locations.forEach { openScene(it.scenes.first().place.id) }
                    // Kamon's three places under dust again, Gogo in the Glowing Cave.
                    if (j == Dev.Jump.Beam) {
                        val e = p.edit().remove("pickNew").putStringSet("scenesOpen", World.HOME.scenes.map { it.place.id }.toSet())
                        World.locations.forEach { l -> e.remove("linked_${l.id}") }
                        World.HOME.scenes.map { it.place }.filter { Clean.beam(it) }.forEach { e.remove("circle_${it.id}").remove("clean_${it.id}").remove("ash_${it.id}") }
                        // The Tea Garden's find quest (the recipe card) can be found again.
                        Quests.all.filter { it.town == World.HOME.id && it.find != null }.forEach { e.remove("q_done_${it.id}").remove("q_found_${it.id}").remove("q_tap_${it.id}") }
                        e.apply()
                        scene = Places.CAVE.id
                    }
                }
                gameKey.intValue++
            }
            // Kamon but for its last circle: draw it, then the last constellation, then the map lights the roads (Connection.kt).
            Dev.Jump.LastLink -> {
                devFrom.intValue = -1; Prologue.up.value = false
                Prologue.finish(this)
                Save(this).apply {
                    ashDone = true
                    if (tutorial < Tutorial.DONE) tutorial = Tutorial.DONE
                    val e = p.edit().putBoolean("linkMig", true).remove("linkSeen").remove("pickNew").remove("linkSky_${World.HOME.id}")
                    World.locations.forEach { l -> e.remove("linked_${l.id}") }
                    // Only Kamon's places are open again; what was done in other towns stays, and opens with them.
                    e.putStringSet("scenesOpen", World.HOME.scenes.map { it.place.id }.toSet())
                    val last = World.HOME.scenes.last().place.id
                    World.HOME.scenes.forEach { sd -> e.putBoolean("clean_${sd.place.id}", true).putBoolean("circle_${sd.place.id}", sd.place.id != last) }
                    e.apply()
                    Skies.know(this)
                    Clean.setAny(this)
                    scene = last
                }
                gameKey.intValue++
            }
            // A small town with its big circle fixed: its small circles, then its last constellation.
            is Dev.Jump.Small -> {
                devFrom.intValue = -1; Prologue.up.value = false
                Prologue.finish(this)
                Save(this).apply {
                    ashDone = true
                    if (tutorial < Tutorial.DONE) tutorial = Tutorial.DONE
                    studyOpen = true; walkOpen = true
                    val town = World.loc(j.town)!!
                    val e = p.edit().putBoolean("linkMig", true).remove("linkSeen").remove("pickNew").remove("g_small")
                    World.locations.forEach { l -> e.remove("linked_${l.id}") }
                    val kamon = World.HOME.scenes.map { it.place.id }; val big = town.scenes.first().place.id
                    (kamon + big).forEach { e.putBoolean("clean_$it", true).putBoolean("circle_$it", true) }
                    SmallCircles.of(town).forEach { c -> listOf("ash_", "clean_", "circle_", "smallSky_").forEach { k -> e.remove(k + c.id) } }
                    e.remove("linkSky_${town.id}").putBoolean("linked_${World.HOME.id}", true)
                    e.putStringSet("scenesOpen", (kamon + World.neighbours(World.HOME).map { it.scenes.first().place.id } + big).toSet())
                    e.apply()
                    Skies.know(this)
                    Clean.setAny(this)
                    scene = big
                }
                gameKey.intValue++
            }
            // If the story was on screen, it picks up at its save point once the title is gone.
            Dev.Jump.Title -> { devFrom.intValue = -1; title.value = true }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title.value = !TitleGate.shown
        // The visual-novel prologue plays after the title on a fresh save, before the first-gameplay tutorial.
        Prologue.up.value = Prologue.needed(this)
        Crash.install(this)
        Save(this).migrateBonus()
        // Back after the game was closed during the ash scene (or the title is skipped): it plays again.
        if (!title.value) startAshIfNeeded()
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
                val ash = ashUp.value
                androidx.compose.runtime.key(gameKey.intValue) {
                    GameScreen(resumes.intValue, resumed.value && !title.value && !prologue && !ash, titleUp = title.value || prologue || ash)
                }
                // Under the title's fade-out the prologue starts from black: the game screen never shows first (Raphael).
                // The same black waits under the story's last picture when the ash scene comes next, which opens from black too.
                val toAsh = androidx.compose.runtime.remember(prologue, storyKey.intValue) { devFrom.intValue >= 0 || ashNext() }
                if (prologue && (title.value || toAsh)) androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black))
                if (prologue && !title.value) androidx.compose.runtime.key(storyKey.intValue) {
                    PrologueScreen(foreground = resumed.value, from = devFrom.intValue) {
                        val jumped = devFrom.intValue >= 0
                        devFrom.intValue = -1; Prologue.up.value = false
                        if (jumped) startAsh() else startAshIfNeeded()
                    }
                }
                // Under the ash scene the game screen stays hidden (no Atelier flash before the scene opens or as it closes).
                if (ash && !prologue) androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black))
                if (title.value) TitleScreen(foreground = resumed.value) { TitleGate.shown = true; title.value = false; startAshIfNeeded() }
                // Over everything: the developer menu's button (DevMenu.kt; off when Dev.ENABLED is false).
                DevMenu { devJump(it) }
            }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Back from the ash scene: the tutorial starts (it waits for titleUp to drop). If the scene closed without its
        // Continue (Android closed its page), it counts as played, so nobody is stuck: the Gogo Ash icon replays it.
        if (ashUp.value && ashLeft) {
            ashUp.value = false; ashLeft = false
            Save(this).let { if (!it.ashDone) it.ashDone = true }
        }
        // Back within 10 s: the Study session never noticed. Longer: it waits, paused.
        Study.onReturn(this)
        // Coming back counts as a touch (no auto-Study the moment the game reopens), unless Gogo is still
        // studying by herself through a locked screen: then the first real touch ends it.
        if (Study.get(this).let { !(it.auto && it.state == Study.State.RUNNING) }) Touch.last = SystemClock.uptimeMillis()
        resumed.value = true
        resumes.intValue++
    }

    override fun onPause() {
        if (ashUp.value) ashLeft = true
        Study.onLeave(this)
        resumed.value = false
        Sfx.hush()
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
