package com.littlewitch.gogo

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.res.imageResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.flow.first
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** A visual-novel story: its steps, and the name its save point goes by. */
class Story(val key: String, val steps: List<PStep>) {
    companion object {
        /** The start of the game: the prologue, then Kamon and the dragon. */
        val OPENING = Story("gogo_prologue", PrologueScript.steps + KamonScript.steps)
        /** Kamon alone (the "Gogo Dragon" icon): its own save point, so the game's save is never touched. */
        val KAMON = Story("gogo_kamon", KamonScript.steps)
    }
}

/** Where a story stands between launches: its save point, and whether the opening is over. */
object Prologue {
    private const val OPENING = "gogo_prologue"
    private fun prefs(ctx: Context, key: String = OPENING) = ctx.applicationContext.getSharedPreferences(key, Context.MODE_PRIVATE)

    /** It plays once, on a fresh save (first launch or Start over), before the first-gameplay tutorial. */
    fun needed(ctx: Context): Boolean = !prefs(ctx).getBoolean("done", false) && Save(ctx).tutorial == Tutorial.INTRO

    fun at(ctx: Context, key: String): Int = prefs(ctx, key).getInt("at", 0)
    fun saveAt(ctx: Context, key: String, i: Int) = prefs(ctx, key).edit().putInt("at", i).putLong("t", System.currentTimeMillis()).apply()
    /** When the save point was last written (0: never, or a save from before 2026-12-25). */
    fun savedTime(ctx: Context, key: String): Long = prefs(ctx, key).getLong("t", 0L)

    fun finish(ctx: Context) {
        prefs(ctx).edit().putBoolean("done", true).putInt("at", 0).apply()
        // The old "intro" talk is replaced by the prologue: the tutorial goes straight to the Atelier's constellation
        // (2026-12-22: no tutorial Study any more; the ash scene plays first, see MainActivity.startAshIfNeeded).
        val s = Save(ctx)
        if (s.tutorial == Tutorial.INTRO) s.tutorial = Tutorial.RUNES
    }

    /** The furthest line ever read, kept through Start over: Skip only skips lines already read (VN standard). */
    private fun readPrefs(ctx: Context, key: String = OPENING) = ctx.applicationContext.getSharedPreferences("${key}_read", Context.MODE_PRIVATE)
    fun maxRead(ctx: Context, key: String) = readPrefs(ctx, key).getInt("max", -1)
    fun markRead(ctx: Context, key: String, i: Int) { if (i > maxRead(ctx, key)) readPrefs(ctx, key).edit().putInt("max", i).apply() }

    /** The VN settings: text speed (0 slow, 1 normal, 2 fast), music and sound volume (0..1). */
    fun speed(ctx: Context) = readPrefs(ctx).getInt("speed", 1)
    fun music(ctx: Context) = readPrefs(ctx).getFloat("music", 1f)
    fun sound(ctx: Context) = readPrefs(ctx).getFloat("sound", 1f)
    fun setSpeed(ctx: Context, v: Int) = readPrefs(ctx).edit().putInt("speed", v).apply()
    fun setMusic(ctx: Context, v: Float) = readPrefs(ctx).edit().putFloat("music", v).apply()
    fun setSound(ctx: Context, v: Float) = readPrefs(ctx).edit().putFloat("sound", v).apply()

    /** On screen now (MainActivity shows it after the title; Start over raises it again). */
    val up = androidx.compose.runtime.mutableStateOf(false)

    /** Start over (Settings): the prologue plays again. */
    fun reset(ctx: Context) = prefs(ctx).edit().clear().apply()

    /** The player's answer at a choice (-1 = not picked yet). Cleared with the rest on Start over. */
    fun choice(ctx: Context, key: String, id: String) = prefs(ctx, key).getInt("choice_$id", -1)
    fun setChoice(ctx: Context, key: String, id: String, v: Int) = prefs(ctx, key).edit().putInt("choice_$id", v).apply()

    /** A replay (the developer menu, the parts list) from this step: the question menus after it are full again. They remember
     *  which questions were asked, so in a story already played they opened empty and closed at once. */
    fun freshAsks(ctx: Context, story: Story, from: Int) {
        val e = prefs(ctx, story.key).edit()
        for (i in from until story.steps.size) (story.steps[i] as? PStep.Ask)?.let { e.putInt("choice_ask_${it.id}", 0) }
        e.apply()
    }

    /** A step as it plays: an [PStep.If] becomes its line or nothing. */
    fun resolve(ctx: Context, key: String, s: PStep): PStep = if (s is PStep.If) { if (choice(ctx, key, s.id) == s.option) s.step else PStep.Wait(0) } else s
}

/** Baku's handwriting for the letter (Kalam, SIL Open Font License). */
private val Hand = FontFamily(Font(R.font.kalam_regular, FontWeight.Normal), Font(R.font.kalam_bold, FontWeight.Bold))

private val ProTurquoise = Color(0xFF7FF5E0)

/** The portraits that breathe (Raphael: "don't do it on all portraits"). */
private val LIVING = setOf("gogo_11", "gogo_12", "gogo_13", "gogo_27", "gogo_25", "gogo_01") + Doze.FACES

/**
 * Portraits that blink, with where the closed-eye picture goes: x, y, width, height in portrait pixels (blink_<name>.webp).
 * The picture is the whole eye area of Raphael's closed-eye painting with soft edges; everything else stays the open portrait.
 */
internal val BLINK_RECT = mapOf(
    "gogo_11" to intArrayOf(278, 212, 170, 63), "gogo_12" to intArrayOf(269, 214, 176, 65), "gogo_13" to intArrayOf(263, 229, 173, 70),
    "gogo_23" to intArrayOf(358, 248, 198, 92), "gogo_27" to intArrayOf(410, 219, 165, 59),
)

/**
 * True while the eyes are closed at [now] ms. A blink is quick (eyes closed for 120 ms) and comes at irregular intervals,
 * 0.4 to 2.4 s into every 3.2 s slot; about one in five is a double blink.
 */
internal fun blinkClosed(now: Long, seed: Int): Boolean {
    val slot = now / 3200L
    var h = (slot + seed * 7919L) * 2654435761L
    h = h xor (h ushr 15)
    val start = 400L + (h and 0xFFFFL) % 2000L
    val double = ((h ushr 20) and 0xFFL) % 5L == 0L
    val u = now % 3200L - start
    return u in 0L until 120L || (double && u - 340L in 0L until 120L)
}

// ------------------------------------------------------------------------------------------------ Audio

/**
 * Music and ambience for the prologue: one MediaPlayer per key, faded in and out; a new sound on a key crossfades.
 * Short effects go through a SoundPool.
 */
private class ProAudio(private val ctx: Context, private val scope: CoroutineScope) {
    /** [next]: the loop that takes over, sample for sample, when the song's opening [mp] ends ([MediaPlayer.setNextMediaPlayer]). */
    private class Track(val res: Int, var mp: MediaPlayer) {
        var vol = 0f; var pan = 0f; var job: Job? = null
        var next: MediaPlayer? = null
        var speed = 1f
    }

    /**
     * Songs that fade out at their end, so a plain loop would dip into silence and start over. Each one is cut in two files
     * (2026-12-26): its opening (R.raw.x, from the start of the song to the loop point) and its loop (R.raw.x_loop, which
     * ends by crossfading into its own start). The opening plays once, then the loop repeats for ever. The crossfade is
     * inside the file, exact to the sample, so the beat never slips (before, a second player was started by hand at the
     * seam, a little late on some devices, and the letter's song jumped back 19.25 s in music that repeats every 19.20 s:
     * Raphael heard it stutter). Made by tools/bake.py in the project files (gogo-demo/audio/raphael-2026-12-26c) from his
     * originals; his files are not changed. These songs only ever play looped.
     *   kds_mus_files     jump 42.0 s back 24.87 s   pro_music_letter  34.0 s back 19.202 s   pro_music_kamon  114.4 s back 113.5 s
     *   kds_mus_piano     153.4 s back 140.5 s       kds_mus_battle    225.4 s back 123.95 s (0.9 s crossfade, the others 1.2 s)
     *   pro_mus_lullaby   103.75 s back 64.443 s (2026-12-29, from music_witch_lullaby, which stays whole for the title screen and the game)
     */
    private val loopOf = mapOf(
        R.raw.kds_mus_files to R.raw.kds_mus_files_loop,
        R.raw.pro_music_letter to R.raw.pro_music_letter_loop,
        R.raw.pro_music_kamon to R.raw.pro_music_kamon_loop,
        R.raw.kds_mus_piano to R.raw.kds_mus_piano_loop,
        R.raw.kds_mus_battle to R.raw.kds_mus_battle_loop,
        R.raw.pro_mus_lullaby to R.raw.pro_mus_lullaby_loop,
    )
    private val tracks = HashMap<String, Track>()
    private val all = ArrayList<MediaPlayer>()
    private var paused = false
    private var n = 0
    private val pool = SoundPool.Builder().setMaxStreams(12).setAudioAttributes(AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val ids = HashMap<Int, Int>()
    /** Master volumes from the VN settings: the "music" key follows [musicK], everything else [soundK]. */
    var musicK = 1f
    var soundK = 1f
    private fun k(key: String) = if (key == "music") musicK * Music.dip else soundK
    private val onDip: () -> Unit = { tracks["music"]?.let { apply(it) } }
    private val keyOf = HashMap<Track, String>()

    /** Re-applies the master volumes to everything playing (a settings slider moved). */
    fun refresh() { tracks.values.forEach { apply(it) } }

    /** Puts a track's volume on its player, and on the loop waiting to take over. */
    private fun apply(t: Track) {
        val v = t.vol * k(keyOf[t] ?: "")
        val l = v * (1f - t.pan).coerceAtMost(1f); val r = v * (1f + t.pan).coerceAtMost(1f)
        runCatching { t.mp.setVolume(l, r) }
        t.next?.let { n -> runCatching { n.setVolume(l, r) } }
    }

    init {
        Music.onDip = onDip; Music.storyLevel = { (tracks["music"]?.vol ?: 0f) * musicK }
        listOf(R.raw.pro_sfx_stairs, R.raw.pro_sfx_door, R.raw.pro_sfx_shutter, R.raw.pro_sfx_slide, R.raw.pro_sfx_paper_grab,
            R.raw.pro_sfx_page, R.raw.pro_sfx_glass, R.raw.kds_ice, R.raw.kds_shatter, R.raw.kds_cast, R.raw.kds_clap, R.raw.kds_elem, R.raw.pro_sfx_glow_swell, R.raw.kds_beam_cast, R.raw.pro_sfx_breath, R.raw.pro_sfx_buzz_a, R.raw.pro_sfx_buzz_b, R.raw.pro_sfx_whoosh,
            R.raw.kds_teleport, R.raw.kds_land, R.raw.tmp_el_fall_teleport, R.raw.tmp_el_drawer, R.raw.tmp_el_gulp, R.raw.kds_mat, R.raw.kds_wing, R.raw.kds_scrape, R.raw.kds_roar, R.raw.kds_roof,
            R.raw.kds_whip, R.raw.kds_blow, R.raw.kds_roof_collapse, R.raw.kds_whoosh_hit, R.raw.kds_lightning, R.raw.kds_suck, R.raw.kds_suck_rise, R.raw.kds_ring, R.raw.kds_beam, R.raw.kds_heart, R.raw.kds_shield_cast, R.raw.kds_cloth, R.raw.kds_bubble_pop, R.raw.kds_tap_hat)
            .forEach { ids[it] = pool.load(ctx.applicationContext, it, 1) }
    }

    /** [rate] changes the pitch too (0.5 to 2). */
    fun sfx(res: Int, vol: Float = 0.8f, rate: Float = 1f) {
        val id = ids[res]
        if (id == null) { Sfx.play(res, vol * soundK, rate); return }
        pool.play(id, vol * soundK, vol * soundK, 1, 0, rate)
    }

    /** Sets [key] to [res] at [vol] over [fadeMs]; null fades it out. */
    fun set(key: String, res: Int?, vol: Float = 0.6f, fadeMs: Int = 1200, loop: Boolean = true, anyStart: Boolean = false, pan: Float = 0f) {
        val t = tracks[key]
        if (res == null) { if (t != null) { tracks.remove(key); ramp(t, 0f, fadeMs, release = true) }; return }
        if (t != null && t.res == res) { t.pan = pan; ramp(t, vol, fadeMs); return }
        if (t != null) ramp(t, 0f, fadeMs, release = true)
        val mp = runCatching { MediaPlayer.create(ctx, res) }.getOrNull() ?: return
        all += mp
        val loopRes = if (loop) loopOf[res] else null
        mp.isLooping = loop && loopRes == null
        mp.setVolume(0f, 0f)
        if (anyStart) runCatching { mp.seekTo((Math.random() * mp.duration).toInt()) }
        if (!paused) mp.start()
        val nt = Track(res, mp)
        nt.pan = pan
        tracks[key] = nt
        keyOf[nt] = key
        if (!loop) mp.setOnCompletionListener { if (tracks[key] === nt) tracks.remove(key); release(mp) }
        if (loopRes != null) chain(nt, loopRes)
        ramp(nt, vol, fadeMs)
    }

    /** The song's loop waits behind its opening and takes over the moment the opening ends, with no gap. */
    private fun chain(t: Track, loopRes: Int) {
        val nx = runCatching { MediaPlayer.create(ctx, loopRes) }.getOrNull() ?: run { t.mp.isLooping = true; return }
        all += nx
        nx.isLooping = true
        nx.setVolume(0f, 0f)
        t.next = nx
        if (runCatching { t.mp.setNextMediaPlayer(nx) }.isFailure) { t.next = null; release(nx); t.mp.isLooping = true; return }
        val head = t.mp
        head.setOnCompletionListener {
            if (t.next === nx) { t.mp = nx; t.next = null; apply(t) }
            release(head)
        }
    }

    /** Lets go of the loop that was waiting behind a song's opening. */
    private fun endNext(t: Track) {
        t.next?.let { release(it) }; t.next = null
    }

    /** A long one-shot sound on its own key. */
    fun once(res: Int, vol: Float) = set("once${n++}", res, vol, 60, loop = false)

    /** Every key that is playing now (rollback stops the loops the earlier line didn't have). */
    fun keys(): Set<String> = tracks.keys.toSet()

    /** Sets a key's volume at once, with no ramp (the eruption's crescendo drives it every frame). */
    fun now(key: String, vol: Float) {
        val t = tracks[key] ?: return
        t.job?.cancel(); t.vol = vol
        apply(t)
    }

    /** How fast a loop plays: 1 as recorded, 2 twice as fast. The pitch stays (Raphael, 2026-12-27: faster and sharper hurt). */
    fun speed(key: String, x: Float) {
        val t = tracks[key] ?: return
        val to = x.coerceIn(0.5f, 2f)
        if (t.speed == to) return
        t.speed = to
        if (!paused) applySpeed(t)
    }

    /** Only while it plays: giving a speed to a paused player starts it. */
    private fun applySpeed(t: Track) { runCatching { t.mp.playbackParams = PlaybackParams().setSpeed(t.speed).setPitch(1f) } }

    /** Turns a key down or back up for a moment, without restarting it (the grey flash). */
    fun level(key: String, vol: Float, ms: Int) { tracks[key]?.let { ramp(it, vol, ms) } }

    private fun ramp(t: Track, to: Float, ms: Int, release: Boolean = false) {
        t.job?.cancel()
        t.job = scope.launch {
            val from = t.vol
            val steps = max(1, ms / 30)
            for (i in 1..steps) {
                delay(30)
                t.vol = from + (to - from) * i / steps
                apply(t)
            }
            if (release) { endNext(t); release(t.mp); keyOf.remove(t) }
        }
    }

    private fun release(mp: MediaPlayer) { runCatching { mp.stop() }; runCatching { mp.release() }; all.remove(mp) }

    /** Everything stops at once (the cut to black). */
    fun silence() {
        tracks.values.forEach { it.job?.cancel() }
        keyOf.keys.toList().forEach { endNext(it) }
        tracks.clear()
        all.toList().forEach { release(it) }
        pool.autoPause()
    }

    fun pause() { paused = true; all.forEach { runCatching { if (it.isPlaying) it.pause() } }; pool.autoPause() }
    fun resume() { paused = false; tracks.values.forEach { t -> runCatching { t.mp.start() }; if (t.speed != 1f) applySpeed(t) }; pool.autoResume() }

    fun release() { if (Music.onDip === onDip) { Music.onDip = null; Music.storyLevel = null }; silence(); pool.release() }
}

/** A stronger buzz than a UI haptic, for the eruption ([amp] 1..255). Needs the VIBRATE permission (no prompt). */
private fun buzz(ctx: Context, ms: Long, amp: Int) {
    runCatching {
        val v = vibrator(ctx)
        v.vibrate(VibrationEffect.createOneShot(ms, if (v.hasAmplitudeControl()) amp.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE))
    }
}

private fun vibrator(ctx: Context): Vibrator = if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(VibratorManager::class.java).defaultVibrator
    else ctx.getSystemService(Vibrator::class.java)

/** One heartbeat in the hand, in time with kds_heart (the second beat comes 250 ms after the first). [low]: a rumble that fills the
 *  [rest] ms that follow, so that the phone never stops shaking (0 = nothing). A stronger beat is also a longer one: some phones can't
 *  change their strength. */
private fun buzzHeart(ctx: Context, amp: Int, low: Int = 0, rest: Long = 0) {
    runCatching {
        val v = vibrator(ctx); val a = amp.coerceIn(1, 255); val more = (a - 130).coerceAtLeast(0) / 3L
        val ms = longArrayOf(90 + more, 160 - more, 110 + more) + (if (low > 0 && rest > more) longArrayOf(rest - more) else longArrayOf())
        val amps = intArrayOf(a, low, a * 4 / 5) + (if (low > 0 && rest > more) intArrayOf(low) else intArrayOf())
        // A phone that can't change its strength keeps the rhythm: on, off, on.
        v.vibrate(if (v.hasAmplitudeControl()) VibrationEffect.createWaveform(ms, amps, -1) else VibrationEffect.createWaveform(longArrayOf(0) + ms.copyOf(3), -1))
    }
}

/** ms per letter of a locked line ([PStep.Say.lock]): the text speed chosen in the settings doesn't change it. */
private const val LOCKED_PACE = 60L
/** ms between the two lines of a shout. */
private const val SHOUT_BEAT = 450L

private fun stopBuzz(ctx: Context) { runCatching { vibrator(ctx).cancel() } }

// ------------------------------------------------------------------------------------------------ Images

private suspend fun loadBg(ctx: Context, name: String): List<ImageBitmap> = withContext(Dispatchers.IO) {
    runCatching {
        when (name) {
            "black", "white" -> emptyList()
            "observatory" -> Places.byId("observatory")!!.tiles.map { loadAssetBitmap(ctx, it) }
            "atelier" -> Places.ATELIER.dustyTiles.map { loadAssetBitmap(ctx, it) }
            else -> listOf(loadAssetBitmap(ctx, "prologue/$name.webp"))
        }
    }.getOrDefault(emptyList())
}

/** The strips side by side, covering the screen; [zoom] and [panY] (0 top, 1 bottom) for the eruption's slow pan. */
private fun DrawScope.drawCover(imgs: List<ImageBitmap>, alpha: Float = 1f, filter: ColorFilter? = null, zoom: Float = 1f, panY: Float = 0.5f) {
    if (imgs.isEmpty() || alpha <= 0f) return
    val h = imgs.first().height.toFloat()
    val totalW = imgs.sumOf { it.width }.toFloat()
    val k = max(size.height / h, size.width / totalW) * zoom
    var x = (size.width - totalW * k) / 2f
    val y = (size.height - h * k) * panY
    imgs.forEach { img ->
        drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset(x.roundToInt(), y.roundToInt()),
            IntSize((img.width * k).roundToInt() + 1, (h * k).roundToInt()), alpha = alpha, colorFilter = filter,
            filterQuality = FilterQuality.Medium)
        x += img.width * k
    }
}

/** Where an image point lands under [drawCover] (centre pan, no zoom). */
private fun coverPoint(imgW: Float, imgH: Float, sw: Float, sh: Float, px: Float, py: Float): Pair<Offset, Float> {
    val k = max(sh / imgH, sw / imgW)
    return Offset((sw - imgW * k) / 2f + px * k, (sh - imgH * k) / 2f + py * k) to k
}

/** [dusk]: the colours fade a little, then the light goes blue and low ([PStep.Dusk]). */
private fun filterFor(drain: Float, darken: Float, dusk: Float = 0f): ColorFilter? {
    if (drain <= 0.001f && darken <= 0.001f && dusk <= 0.001f) return null
    val s = 1f - darken
    val m = ColorMatrix().apply { setToScale(s * (1f - 0.52f * dusk), s * (1f - 0.48f * dusk), s * (1f - 0.22f * dusk), 1f) }
    m.timesAssign(ColorMatrix().apply { setToSaturation((1f - drain) * (1f - 0.2f * dusk)) })
    return ColorFilter.colorMatrix(m)
}

/** "Text *in italics*": the plain text and its italic ranges. */
/** A styled run of a line: *italic*, or _emphasis_ (italic in turquoise, the word a line leans on, Raphael 2026-12-18). */
internal class Span(val range: IntRange, val emph: Boolean)

internal fun parseItalics(s: String): Pair<String, List<Span>> {
    val sb = StringBuilder(); val spans = ArrayList<Span>(); var it = -1; var em = -1
    for (c in s) {
        when (c) {
            '*' -> if (it < 0) it = sb.length else { spans += Span(it until sb.length, false); it = -1 }
            '_' -> if (em < 0) em = sb.length else { spans += Span(em until sb.length, true); em = -1 }
            else -> sb.append(c)
        }
    }
    return sb.toString() to spans
}

/** A line for the Log with its styling kept: "\u0002" says it is marked up, "\u0001" italic all through (narration, thoughts),
 *  "\u0003" a thought's lavender, "\u0004" the signs of her trance. [DialogueLog] draws it with the same [typed] the dialogue box uses, so the two always match. */
internal fun logMarkup(s: PStep.Say, raw: String): String =
    "\u0002" + (if (s.who == null || s.thought) "\u0001" else "") + (if (s.thought) "\u0003" else "") + (if (s.rune) "\u0004" else "") + raw.replace('\n', ' ')

internal fun typed(plain: String, spans: List<Span>, shown: Int, glow: Boolean = false): AnnotatedString = buildAnnotatedString {
    append(plain)
    spans.forEach {
        addStyle(if (it.emph) SpanStyle(fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, color = ProTurquoise)
            else SpanStyle(fontStyle = FontStyle.Italic), it.range.first, it.range.last + 1)
    }
    if (shown < plain.length) addStyle(if (glow) SpanStyle(color = Color.Transparent, shadow = Shadow(Color.Transparent)) else SpanStyle(color = Color.Transparent), shown, plain.length)
}

// ------------------------------------------------------------------------------------------------ Screen

/**
 * The prologue, over the game, after the title screen. It walks [PrologueScript.steps]; the player taps through the
 * lines (Auto / Skip / Log on the box frame, long press hides the box) and acts at the rune circle, the grey-bakery
 * search, the letter hand-over and the name. [onDone] runs once the story has faded into the game.
 * [story]: what to play (the opening, unless told otherwise); [from]: the step to start at (-1: the save point).
 */
@Composable
fun PrologueScreen(foreground: Boolean, story: Story = Story.OPENING, from: Int = -1, onDone: () -> Unit) =
    StoryScale { ProloguePlay(foreground, story, from, onDone) }

@Composable
private fun ProloguePlay(foreground: Boolean, story: Story, from: Int, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val script = story.steps
    val audio = remember { ProAudio(ctx, scope) }
    DisposableEffect(Unit) { onDispose { audio.release() } }
    LaunchedEffect(foreground) { if (foreground) audio.resume() else audio.pause() }

    // ---- Picture state.
    var bg by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var bgName by remember { mutableStateOf("black") }
    var prevBg by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var prevName by remember { mutableStateOf("black") }
    val bgIn = remember { Animatable(1f) }
    var bgStyle by remember { mutableStateOf(PStep.Bg("black")) }
    val dim = remember { Animatable(0f) }
    val drain = remember { Animatable(0f) }
    val faces = remember { mutableStateMapOf<String, ImageBitmap>() }
    val lids = remember { mutableStateMapOf<String, ImageBitmap>() }
    var left by remember { mutableStateOf<String?>(null) }
    var right by remember { mutableStateOf<String?>(null) }
    val leftIn = remember { Animatable(0f) }
    val rightIn = remember { Animatable(0f) }
    val leftX = remember { Animatable(0f) }  // Gogo running off (screen widths)
    var fell by remember { mutableLongStateOf(-1L) }  // when Gogo tripped ([Cue.Fall]); -1: she stands
    // Gogo asleep on her feet (see [Doze]): when her head dropped, when the bubbles burst, and the player's taps. -1: not now.
    var dozeAt by remember { mutableLongStateOf(-1L) }
    var dozePop by remember { mutableLongStateOf(-1L) }
    var wakeTapAt by remember { mutableLongStateOf(-1L) }
    var wakeTaps by remember { mutableIntStateOf(0) }
    var wakeFrom by remember { mutableLongStateOf(0L) }
    val bubbles = remember { mutableStateMapOf<String, ImageBitmap>() }
    var speaker by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }
    var flashA by remember { mutableFloatStateOf(0f) }
    var flashing by remember { mutableStateOf(false) }    // the grey flash is playing: no tap or Auto moves on until it ends
    var tapWaits by remember { mutableStateOf(false) }    // the player tapped during it
    var glitch by remember { mutableIntStateOf(0) }       // > 0: the screen "goes wrong" this frame (the number seeds the tears)
    var glitchSoft by remember { mutableStateOf(false) }  // the opening cinematic: tears in the close-up itself, gentler
    var grey by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var glass by remember { mutableStateOf<ImageBitmap?>(null) }
    var black by remember { mutableFloatStateOf(0f) }
    val pan = remember { Animatable(0f) }
    var panning by remember { mutableStateOf(false) }
    var fadeOut by remember { mutableFloatStateOf(0f) }
    var now by remember { mutableLongStateOf(0L) }
    // The clock of every effect and camera move. It stands still while the game is in the background.
    LaunchedEffect(Unit) { var last = withFrameMillis { it }; while (true) withFrameMillis { now += (it - last).coerceIn(0, 100); last = it } }

    // ---- Kamon: camera, light, and the film clips ([PStep.Reel]). Everything is a function of [now], so nothing drifts.
    var camera by remember { mutableStateOf<CamMove?>(null) }
    var prevCamera by remember { mutableStateOf<CamMove?>(null) }
    var quake by remember { mutableStateOf(Ramp.still(0f)) }
    var red by remember { mutableStateOf(Ramp.still(0f)) }
    var dusk by remember { mutableStateOf(Ramp.still(0f)) }
    var shine by remember { mutableStateOf(Ramp.still(0f)) }
    var bars by remember { mutableStateOf(Ramp.still(0f)) }
    var blaze by remember { mutableStateOf(Ramp.still(0f)) }
    var flood by remember { mutableStateOf(Ramp.still(0f)) }
    var light by remember { mutableStateOf<Light?>(null) }
    val rings = remember { mutableStateListOf<Long>() }  // when each ring of the spell lit up
    var towerDark by remember { mutableStateOf<ImageBitmap?>(null) }
    var bgSince by remember { mutableLongStateOf(0L) }  // when this picture came up
    var blackJob by remember { mutableStateOf<Job?>(null) }
    val pictures = remember { LinkedHashMap<String, List<ImageBitmap>>() }  // decoded ahead, so a cut never waits
    var starsOpen by remember { mutableStateOf(false) }
    // ---- [PStep.Hold]: the finger on the wound, how much of her life is back (0..1), and the colour that comes back with it.
    var holding by remember { mutableStateOf(false) }
    var heldOnce by remember { mutableStateOf(false) }
    var held by remember { mutableFloatStateOf(0f) }
    var revived by remember { mutableFloatStateOf(0f) }
    var pressAt by remember { mutableLongStateOf(0L) }  // when this press was asked for
    var fading by remember { mutableStateOf<Job?>(null) }  // the light going down between two presses

    // ---- Script state.
    var stop by remember { mutableStateOf<PStep?>(null) }
    val go = remember { Channel<Unit>(Channel.CONFLATED) }
    var skipping by remember { mutableStateOf(false) }
    var auto by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    // I6 (review 2026-12-24): a player back after 8 hours or more sees the last lines again before the story goes on.
    var recap by remember { mutableStateOf(false) }
    var hidden by remember { mutableStateOf(false) }
    val log = remember { mutableStateListOf<Pair<Boolean, String>>() }
    var runeGame by remember { mutableStateOf(false) }
    var stepAt by remember { mutableIntStateOf(0) }
    var readMax by remember { mutableIntStateOf(Prologue.maxRead(ctx, story.key)) }
    /** Rollback: the runner restarts at [jumpTo] when [runKey] changes. */
    var runKey by remember { mutableIntStateOf(0) }
    var jumpTo by remember { mutableIntStateOf(-1) }
    var showSettings by remember { mutableStateOf(false) }
    var speed by remember { mutableIntStateOf(Prologue.speed(ctx)) }
    LaunchedEffect(Unit) { audio.musicK = Prologue.music(ctx); audio.soundK = Prologue.sound(ctx) }
    var card by remember { mutableStateOf<String?>(null) }
    val cardA = remember { Animatable(0f) }

    /** {name} = the name the player typed; with no name, ", {name}" simply drops out ("Welcome to Nohan!"). {NAME} = the same in capitals,
     *  for a shout; with no name, its whole line drops out. */
    fun withName(text: String): String {
        if (!text.contains("{name}", ignoreCase = true)) return text
        val n = Save(ctx).playerName.trim()
        if (text.contains("{NAME}")) return if (n.isEmpty()) text.replace("{NAME}!\n", "") else text.replace("{NAME}", n.uppercase())
        return if (n.isEmpty()) text.replace(", {name}", "").replace("{name}? ", "").replace("{name}", "") else text.replace("{name}", n)
    }
    fun loadFace(name: String?) {
        if (name == null || faces.containsKey(name)) return
        scope.launch { withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/$name.webp") }.getOrNull() }?.let { faces[name] = it } }
        if (name in BLINK_RECT) scope.launch { withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/blink_$name.webp") }.getOrNull() }?.let { lids[name] = it } }
    }
    /** A painting, decoded once and kept for a while (Kamon's only: the game's own wide paintings are too big to keep). */
    suspend fun picture(name: String): List<ImageBitmap> {
        val imgs = pictures.remove(name) ?: loadBg(ctx, name)
        if (imgs.isNotEmpty() && KAMON_ART.any { name.startsWith(it) }) {
            pictures[name] = imgs  // the last one used goes last, the oldest leaves first
            while (pictures.size > 8) pictures.remove(pictures.keys.first())
        }
        return imgs
    }
    /** Decodes the paintings of the next few steps in the background, each one once. */
    val decoding = remember { HashSet<String>() }
    fun prefetch(i: Int) {
        val next = PrologueScript.images(script.subList((i + 1).coerceAtMost(script.size), (i + 9).coerceAtMost(script.size)))
            .filter { n -> KAMON_ART.any { n.startsWith(it) } && n !in pictures }.take(4).filter { decoding.add(it) }
        if (next.isNotEmpty()) scope.launch { next.forEach { picture(it); decoding.remove(it) } }
    }
    suspend fun setBg(s: PStep.Bg, instant: Boolean) {
        val imgs = picture(s.name)
        towerDark = if (Fx.TOWER in s.fx) picture("${s.name}_dark").firstOrNull() else null
        prevCamera = camera
        bgSince = now
        camera = s.cam?.let { CamMove(it, it, now, 0, Move.SOFT) }
        if (instant || s.fadeMs == 0) {
            prevBg = emptyList(); bg = imgs; bgName = s.name; bgStyle = s; bgIn.snapTo(1f); dim.snapTo(s.dim)
        } else {
            prevBg = bg; prevName = bgName
            bgIn.snapTo(0f)
            bg = imgs; bgName = s.name; bgStyle = s
            scope.launch { dim.animateTo(s.dim, tween(s.fadeMs)) }
            scope.launch { bgIn.animateTo(1f, tween(s.fadeMs, easing = LinearEasing)); prevBg = emptyList() }
        }
    }
    fun setSlot(isLeft: Boolean, name: String?, instant: Boolean) {
        loadFace(name)
        val anim = if (isLeft) leftIn else rightIn
        val old = if (isLeft) left else right
        if (isLeft) left = name else right = name
        if (isLeft) scope.launch { leftX.snapTo(0f) }
        if (isLeft && name != null) fell = -1L
        scope.launch {
            when {
                instant -> anim.snapTo(if (name != null) 1f else 0f)
                old == null && name != null -> { anim.snapTo(0f); anim.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
                name == null -> anim.snapTo(0f)
                old != name -> { anim.snapTo(0.92f); anim.animateTo(1f, tween(160)) }  // a small bob on a new expression
            }
        }
    }
    fun shakeNow(px: Float, ms: Int) = scope.launch { shake.snapTo(px); shake.animateTo(0f, tween(ms)) }

    /** Her four sleepy portraits and the bubbles, all decoded before they are needed. */
    suspend fun loadDoze() {
        Doze.FACES.filter { it !in faces }.forEach { n -> withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/$n.webp") }.getOrNull() }?.let { faces[n] = it } }
        Doze.BUBBLES.filter { it !in bubbles }.forEach { n -> withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/bubble_$n.webp") }.getOrNull() }?.let { bubbles[n] = it } }
    }
    /** Another sleepy portrait, with no fade and no bob: only her face changes. */
    suspend fun sleepy(name: String) { if (left == null) leftIn.snapTo(1f); left = name; fell = -1L }
    fun endDoze() { dozeAt = -1L; dozePop = -1L; wakeTapAt = -1L; wakeTaps = 0 }
    suspend fun drowse(s: PStep.Drowse) {
        endDoze(); loadDoze()
        sleepy(Doze.HEAVY); delay(450); sleepy(Doze.AWAKE); delay(420); sleepy(Doze.HEAVY); delay(520); sleepy(Doze.CLOSED); delay(600)
        sleepy(Doze.ASLEEP); dozeAt = now; audio.sfx(R.raw.kds_cloth, 0.25f, 0.9f)
        delay(s.rest.toLong())
    }
    fun wakeTap(s: PStep.Wake) {
        // Taps left over from the line before don't count, or a fast player would never see her asleep.
        if (wakeTaps >= s.taps || now - wakeFrom < 600 || (wakeTapAt >= 0 && now - wakeTapAt < 130)) return
        wakeTaps++; wakeTapAt = now
        if (s.gentle) { audio.sfx(R.raw.kds_cloth, 0.3f, 1.15f); view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
        else { audio.sfx(R.raw.kds_tap_hat, 0.6f, 1f + 0.12f * wakeTaps); view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
    }
    suspend fun wake(s: PStep.Wake) {
        wakeFrom = Long.MAX_VALUE / 2; loadDoze(); wakeTaps = 0; wakeTapAt = -1L; wakeFrom = now
        var stirred = false
        while (wakeTaps < s.taps) {
            withFrameMillis { }
            // Halfway through the gentle taps her eyes open a little, and close again: it is working.
            if (s.gentle && !stirred && wakeTaps > s.taps / 2) { stirred = true; sleepy(Doze.HEAVY); delay(420); if (wakeTaps < s.taps) sleepy(Doze.CLOSED) }
        }
        if (s.gentle) { delay(500); sleepy(Doze.HEAVY); delay(1100); sleepy(Doze.AWAKE); delay(700) }
        else {
            sleepy(Doze.AWAKE); dozePop = now
            audio.sfx(R.raw.kds_bubble_pop, 0.8f); buzz(ctx, 60, 200); shakeNow(with(density) { 5.dp.toPx() }, 260)
            delay(110); audio.sfx(R.raw.kds_bubble_pop, 0.4f, 1.35f); delay(120); audio.sfx(R.raw.kds_bubble_pop, 0.3f, 1.6f); delay(520)
        }
        endDoze()
    }
    /** The camera goes from where it is to [to]. */
    fun look(to: Cam, ms: Int, move: Move) { camera = CamMove(camera?.at(now) ?: Cam(0.5f, 0.5f), to, now, ms, move) }
    fun blackTo(to: Float, ms: Int) {
        blackJob?.cancel()
        if (ms <= 0) { black = to; return }
        val from = black; val t0 = now
        blackJob = scope.launch { while (now - t0 < ms) { black = from + (to - from) * (now - t0) / ms; withFrameMillis { } }; black = to }
    }
    /** One moment of a [PStep.Reel]. [instant]: only what stays after it (skipping, or coming back to a save point). */
    suspend fun cue(c: Cue, instant: Boolean = false) {
        fun ramp(r: Ramp, to: Float, ms: Int) = if (instant) Ramp.still(to) else r.to(to, now, ms)
        when (c) {
            is Cue.Shot -> { setBg(PStep.Bg(c.img, c.fadeMs, cam = c.from, fx = c.fx), instant); look(c.to, if (instant) 0 else c.ms, c.move) }
            is Cue.Look -> look(c.to, if (instant) 0 else c.ms, c.move)
            is Cue.Hit -> if (!instant) audio.sfx(c.res, c.vol, c.rate)
            is Cue.Sound -> if (!instant) audio.once(c.res, c.vol)
            is Cue.Music -> if (!instant || c.loop) audio.set("music", c.res, c.vol, if (instant) 300 else c.fadeMs, loop = c.loop)
            is Cue.Loop -> { audio.set(c.key, c.res, c.vol, if (instant) 300 else c.fadeMs); audio.speed(c.key, c.speed) }
            is Cue.Jolt -> if (!instant) { if (c.dp > 0f) shakeNow(with(density) { c.dp.dp.toPx() }, c.ms); if (c.buzz > 0) buzz(ctx, c.buzz, c.amp) }
            is Cue.Quake -> quake = ramp(quake, c.to, c.ms)
            is Cue.Flash -> if (!instant) light = Light(Color(c.color), c.alpha, now, c.ms)
            is Cue.Red -> red = ramp(red, c.to, c.ms)
            is Cue.Dusk -> dusk = ramp(dusk, c.to, c.ms)
            is Cue.Black -> blackTo(c.to, if (instant) 0 else c.ms)
            is Cue.Shine -> shine = ramp(shine, c.to, c.ms)
            is Cue.Ring -> if (!instant) rings.add(now)
            is Cue.Blaze -> blaze = ramp(blaze, 1f, c.ms)
            is Cue.Flood -> flood = ramp(flood, 1f, c.ms)
            is Cue.Fall -> if (instant) setSlot(true, null, true) else fell = now
            is Cue.Silence -> { shake.snapTo(0f); audio.silence() }
        }
    }
    var lastSay by remember { mutableStateOf<PStep.Say?>(null) }  // the line that stays under the answer bars
    /** Plays a film clip: its paintings are decoded first, then every cue falls on its own moment. */
    suspend fun reel(r: PStep.Reel) {
        speaker = null; lastSay = null  // what was said before the clip doesn't lead to the answers after it
        val cues = r.cues.sortedBy { it.at }
        rings.clear(); blaze = Ramp.still(0f); flood = Ramp.still(0f)
        if (r.bars) bars = bars.to(1f, now, 450)
        PrologueScript.images(listOf(r)).forEach { picture(it) }
        val t0 = now
        var i = 0
        while (true) {
            val t = now - t0
            while (i < cues.size && cues[i].at <= t) cue(cues[i++])
            if (t >= r.ms) break
            withFrameMillis { }
        }
    }

    /** The light and the colours that [life] gives back: all of them under the finger ([grip] 1), a faint rest without it. */
    fun lifeLight(life: Float, grip: Float) { shine = Ramp.still(life * (0.3f + 0.7f * grip)); revived = life * (0.45f + 0.55f * grip) }

    /**
     * The player presses on the wound ([PStep.Hold]), four times, each stronger than the last (see [PRESSES]):
     * 1. nothing answers: small dry ticks under the finger;
     * 2. her heart starts, and stops when the press ends;
     * 3. it beats faster, with a green light on every beat, and the phone shakes between two beats;
     * 4. faster still, and the reverse cymbal climbs to the burst of light that follows. Behind it, Hizan's next spell ([PStep.Hold.rings]).
     * A lifted finger stops her heart and dims the light. The time already done is kept, except the climb, which starts again.
     */
    suspend fun hold(s: PStep.Hold) {
        val p = PRESSES[(s.press - 1).coerceIn(PRESSES.indices)]
        val climb = 2150f  // the swell of pro_sfx_cut peaks 3.75 s in: 1.6 s after the press, on the burst
        var done = 0f; var grip = 0f; var last = now; var nextTick = 0L; var nextBeat = 0L; var climbing = false
        val spell = s.rings.isNotEmpty(); var near = 0f; var beat = 0; var ring = 0; var ringAt = -9_999L; var beatAt = -9_999L
        fading?.cancel()
        heldOnce = false; held = s.from; pressAt = now; rings.clear()
        if (s.press == 1) { revived = 0f; shine = Ramp.still(0f) }
        audio.set("hold", R.raw.kds_shield, 0f, 60)
        var was = false
        while (done < s.ms) {
            withFrameMillis { }
            val t = now; val dt = (t - last).toFloat(); last = t
            if (holding != was) {
                was = holding
                if (holding) {
                    if (spell && !heldOnce) audio.set("dark", R.raw.kds_dark_loop, 0f, 60)
                    heldOnce = true; buzz(ctx, 90, p.amp0.coerceAtLeast(170)); shakeNow(with(density) { p.shake.dp.toPx() }, 260)
                    nextTick = t + 260; nextBeat = t + 420; quake = quake.to(p.quake, t, s.ms)
                } else {
                    stopBuzz(ctx); quake = quake.to(0f, t, 300); rings.clear()  // no beat any more: the circle blinks by itself again
                    if (climbing) { climbing = false; audio.set("rise", null, fadeMs = 250); done = s.ms - climb }
                }
            }
            if (holding) done += dt
            grip = (grip + (if (holding) dt / 400f else -dt / 700f)).coerceIn(0f, 1f)
            val f = (done / s.ms).coerceIn(0f, 1f); held = s.from + (s.to - s.from) * f
            lifeLight(held, grip)
            audio.now("hold", (if (spell) 0.2f else 0.5f) * held * grip)
            if (spell && heldOnce) {
                // His spell goes on when the finger is lifted. It steps back under each heartbeat and each ring. A ring comes just after a
                // beat (her heart sounds for a third of a second), so neither hides the other.
                if (ring < s.rings.size && beat >= s.rings[ring] && t - beatAt >= 330) {
                    audio.sfx(R.raw.kds_ring, 0.4f + 0.045f * ring, 0.8f + 0.115f * ring); ringAt = t; ring++
                }
                near = (near + dt / 1200f).coerceAtMost(1f)
                val under = maxOf(1f - (t - ringAt) / 900f, 1f - (t - beatAt) / 400f).coerceIn(0f, 1f)
                audio.now("dark", near * (0.5f + 0.15f * f) * (1f - 0.5f * under))
            }
            if (!holding) continue
            if (s.last && !climbing && s.ms - done <= climb) { climbing = true; audio.set("rise", R.raw.pro_sfx_cut, 0.45f, 40, loop = false) }
            if (p.every0 == 0L) {
                if (t >= nextTick) { buzz(ctx, 30, (p.amp0 + (p.amp1 - p.amp0) * f).roundToInt()); nextTick = t + 240 }
            } else if (t >= nextBeat && (!s.last || s.ms - done > 250f)) {  // the burst that follows brings its own beat
                val every = (p.every0 + (p.every1 - p.every0) * f).toLong()
                nextBeat = t + every; beatAt = t; beat++
                rings.add(t)
                audio.sfx(R.raw.kds_heart, p.vol, 1f)
                buzzHeart(ctx, (p.amp0 + (p.amp1 - p.amp0) * f).roundToInt(), low = p.low, rest = every - 360)
                shakeNow(with(density) { p.shake.dp.toPx() }, 280)
                if (p.flash > 0f) light = Light(LifeGreen, p.flash, t, 420)
            }
        }
        rings.clear(); stopBuzz(ctx); audio.set("hold", null, fadeMs = 150)
        if (s.last) { drain.snapTo(0f); revived = 0f; shine = Ramp.still(1f) }
        else {
            // Her heart stops with the press, and most of the light goes.
            buzz(ctx, 140, 230); quake = quake.to(0f, now, 300)
            val g0 = grip; val t0 = now
            fading = scope.launch { while (now - t0 < 900) { withFrameMillis { }; lifeLight(s.to, g0 * (1f - (now - t0) / 900f).coerceAtLeast(0f)) } }
        }
    }

    /** The grey-bakery flash under "I'm going, I'm gooone!", then Gogo holding her head. It plays every time the line does: until
     *  2026-12-28 it came once per save, so it was missing from every replay. The line can't move on before the end (see the runner);
     *  a tap meanwhile is remembered and moves it on right then. */
    suspend fun flash() {
        flashing = true
        grey = loadBg(ctx, "bg_bakery_grey")
        loadFace("gogo_31")
        delay(650)
        // Raphael (2026-12-18): about 2.4 s and clearly on purpose, built from his three sounds. The day's sound drops
        // out at once under the Red Crystal Influence; short CRT buzz bursts go with screen tears and a haptic tick, as if
        // the phone itself were failing; his whoosh peaks on the snap back to the bright bakery.
        suspend fun burst(res: Int, ms: Long) {
            audio.sfx(res, 0.55f)
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            val end = System.currentTimeMillis() + ms
            while (System.currentTimeMillis() < end) { glitch = 1 + (Math.random() * 9999).toInt(); delay(45) }
            glitch = 0
        }
        audio.level("fire", 0f, 40); audio.level("oven", 0f, 40); audio.level("music", 0f, 40)
        audio.set("influence", R.raw.pro_sfx_influence, 0.8f, 40, loop = false)
        flashA = 1f
        shakeNow(with(density) { 4.dp.toPx() }, 260)
        burst(R.raw.pro_sfx_buzz_b, 200)        // t 0.2
        delay(450); burst(R.raw.pro_sfx_buzz_a, 110)   // t 0.76
        delay(330); burst(R.raw.pro_sfx_buzz_a, 90)    // t 1.18
        delay(300); burst(R.raw.pro_sfx_buzz_b, 220)   // t 1.7
        delay(60)
        audio.sfx(R.raw.pro_sfx_whoosh, 0.8f)          // its peak is 0.65 s in: on the cut
        delay(650)
        flashA = 0f; glitch = 0
        audio.set("influence", null, fadeMs = 120)
        audio.level("fire", 0.45f, 250); audio.level("oven", 0.3f, 250); audio.level("music", 0.55f, 400)
        // Canon (Raphael 2026-12-18): her body feels these moments. Back in the bright bakery she holds her head for
        // a second, says nothing, then the scene goes on.
        val face = left
        setSlot(true, "gogo_31", true)
        delay(1000)
        setSlot(true, face, false)
        delay(400)  // let the sound settle back before the line can move on
        flashing = false
    }

    /** After the cold open (Raphael 2026-12-18): a locked cinematic, about 6 s. First Encounter fades out as the Red
     *  Crystal's rumble rises; short, soft glitches in the close-up, closer together and longer each time, each with a
     *  quiet CRT buzz and a tick; then everything stops dead for the hard cut to the running CG. */
    suspend fun cinematic() {
        speaker = null
        val total = 6000L
        audio.level("music", 0f, 5600)
        audio.set("influence", R.raw.pro_sfx_influence_long, 0.01f, 60, loop = false)
        val bursts = listOf(1800L to 60L, 3100L to 80L, 4100L to 110L, 4800L to 150L, 5400L to 230L)
        var next = 0
        glitchSoft = true
        val t0 = System.currentTimeMillis()
        try {
            while (true) {
                val t = System.currentTimeMillis() - t0
                if (t > total) break
                val lin = (t / total.toFloat()).coerceIn(0f, 1f)
                audio.now("influence", 0.75f * (0.02f + 0.98f * lin * lin))
                if (next < bursts.size && t >= bursts[next].first) {
                    val (_, len) = bursts[next]; next++
                    audio.sfx(if (len > 100) R.raw.pro_sfx_buzz_b else R.raw.pro_sfx_buzz_a, 0.2f + 0.3f * lin)
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    val end = t + len
                    while (System.currentTimeMillis() - t0 < end) { glitch = 1 + (Math.random() * 9999).toInt(); delay(40) }
                    glitch = 0
                } else delay(40)
            }
        } finally {
            glitch = 0; glitchSoft = false
            audio.set("influence", null, fadeMs = 60)
        }
    }

    /** The dream comes apart: silence, the glass breaks twice, black, the eruption pans down, black, 2 s of silence. */
    suspend fun breakdown() {
        val g1 = withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/glass_1.webp") }.getOrNull() }
        val g2 = withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/glass_2.webp") }.getOrNull() }
        val erupt = loadBg(ctx, "cg_eruption")
        loadFace("gogo_crouch")  // ready for the hard cut onto her first line
        speaker = null
        audio.set("music", null, fadeMs = 500)
        listOf("fire", "oven", "wind", "birds").forEach { audio.set(it, null, fadeMs = 500) }
        delay(900)
        // The glass sound breaks at about 0.0 s and 1.5 s (loudness analysis): one overlay on each break.
        audio.sfx(R.raw.pro_sfx_glass, 0.95f)
        glass = g1; shakeNow(with(density) { 6.dp.toPx() }, 280); view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        delay(1500)
        glass = g2; shakeNow(with(density) { 10.dp.toPx() }, 380); buzz(ctx, 120, 200)
        delay(500)
        black = 1f; glass = null
        setSlot(true, null, true); setSlot(false, null, true)
        delay(500)
        // The eruption: a slow pan from the sky down to the town, the rumble under it, the shake and the haptics grow.
        bg = erupt; bgName = "cg_eruption"; bgStyle = PStep.Bg("cg_eruption"); prevBg = emptyList(); bgIn.snapTo(1f)
        dim.snapTo(0f); drain.snapTo(0f)
        pan.snapTo(0f); panning = true
        // Raphael (build 405): eruption sound -30 %, screen shake -70 %, haptics -25 %, a slow 4 s fade in.
        // Raphael (build 405+): a crescendo, near-silent at first, reaching that -30 % ceiling just before the cut.
        audio.set("erupt", R.raw.pro_sfx_eruption, 0.02f, 60, loop = false)
        audio.set("rumble", R.raw.pro_amb_rumble, 0.02f, 60)
        // Raphael's crowd panic, under everything at about 38 %, rising with the rest.
        audio.set("panic", R.raw.pro_sfx_panic, 0.01f, 60, loop = false)
        // Raphael (2026-12-18): much slower, an 8 s fade in from black, 12 s in all before the cut.
        val total = 12000L
        scope.launch { pan.animateTo(1f, tween(total.toInt(), easing = FastOutSlowInEasing)) }
        scope.launch { val steps = 200; for (i in 1..steps) { delay(40); black = 1f - i / steps.toFloat() }; black = 0f }
        val t0 = System.currentTimeMillis()
        var nextBuzz = 0L
        var cymbal = false
        while (true) {
            val t = System.currentTimeMillis() - t0
            if (t > total) break
            // Raphael's reverse cymbal (trimmed to start at its first sound): its swell peaks 3.75 s in, on the cut.
            if (!cymbal && t >= total - 3750) { cymbal = true; audio.once(R.raw.pro_sfx_cut, 0.9f) }
            // Ease-in curve: the ear hears volume on a log scale, so a squared ramp feels like a steady swell.
            val lin = (t / (total - 300f)).coerceIn(0f, 1f)
            val grow = 0.03f + 0.97f * lin * lin
            audio.now("erupt", 0.9f * 0.7f * grow)
            audio.now("rumble", 0.7f * grow)
            audio.now("panic", 0.38f * grow)
            shake.snapTo(with(density) { (9f * grow * 0.3f).dp.toPx() })
            if (t >= nextBuzz) { buzz(ctx, 60 + (grow * 140).toLong(), ((40 + grow * 215) * 0.75f).roundToInt()); nextBuzz = t + (900 - grow * 500).toLong() }
            delay(70)
        }
        // A brutal cut to black on the cymbal's peak; the script then fades the real Atelier in (PStep.FadeIn).
        shake.snapTo(0f)
        audio.silence()
        panning = false
        black = 1f
    }

    /** Gogo runs off, the shutters slide open and the morning light comes in. */
    suspend fun exitAndShutters() {
        leftX.animateTo(1.2f, tween(650, easing = FastOutSlowInEasing))
        setSlot(true, null, true)
        delay(250)
        audio.sfx(R.raw.pro_sfx_shutter, 0.8f)
        dim.animateTo(0f, tween(3200, easing = LinearEasing))
        audio.sfx(R.raw.pro_sfx_door, 0.6f)
        delay(600)
    }

    /** A tap or an Auto step that landed on the previous line (or during a pause) must never skip the next one
     *  (Raphael, build 405: a line went by too fast in Auto). */
    fun drainTaps() { while (go.tryReceive().isSuccess) { } }

    // ---- The runner. It restarts (runKey) when the player goes back a line.
    LaunchedEffect(runKey) {
        val start = (if (jumpTo >= 0) jumpTo else if (from >= 0 && runKey == 0) from else Prologue.at(ctx, story.key)).coerceIn(0, script.lastIndex)
        val rollback = jumpTo >= 0
        if (from >= 0 && runKey == 0) Prologue.freshAsks(ctx, story, start)
        jumpTo = -1
        stop = null; skipping = false; glass = null; flashA = 0f; panning = false; blackTo(0f, 0)
        quake = Ramp.still(0f); red = Ramp.still(0f); dusk = Ramp.still(0f); shine = Ramp.still(0f); bars = Ramp.still(0f); blaze = Ramp.still(0f); flood = Ramp.still(0f)
        light = null; rings.clear(); starsOpen = false; holding = false; fading?.cancel(); revived = 0f
        var life = 0f
        var under: PStep.Say? = null  // the line that led to the answers at [start]
        // Rebuild the picture and the sound from every state step before [start] (resume, or a rollback).
        var music: PStep.Music? = null
        val loops = LinkedHashMap<String, PStep.Loop>()
        val speeds = HashMap<String, Float>()
        var lastBg: PStep.Bg? = null
        var l: String? = null; var r: String? = null; var dr = 0f; var exited = false
        var cam: Cam? = null; var blk = 0f; var asleep = false
        endDoze()
        fun after(cues: List<Cue>) { for (c in cues.sortedBy { it.at }) when (c) {
            is Cue.Shot -> { lastBg = PStep.Bg(c.img, fx = c.fx, cam = c.to); exited = false; cam = c.to }
            is Cue.Look -> cam = c.to
            is Cue.Music -> music = PStep.Music(if (c.loop) c.res else null, c.vol)
            is Cue.Loop -> { loops[c.key] = PStep.Loop(c.key, c.res, c.vol); speeds[c.key] = c.speed }
            is Cue.Silence -> { music = null; loops.clear() }
            is Cue.Red -> red = Ramp.still(c.to)
            is Cue.Dusk -> dusk = Ramp.still(c.to)
            is Cue.Quake -> quake = Ramp.still(c.to)
            is Cue.Shine -> shine = Ramp.still(c.to)
            is Cue.Black -> blk = c.to
            is Cue.Fall -> l = null
            else -> {}
        } }
        for (j in 0 until start) {
            when (val s = Prologue.resolve(ctx, story.key, script[j])) {
                is PStep.Bg -> { lastBg = s; exited = false; cam = s.cam }
                is PStep.Look -> cam = s.to
                is PStep.Red -> red = Ramp.still(s.to)
                is PStep.Dusk -> dusk = Ramp.still(s.to)
                is PStep.Quake -> quake = Ramp.still(s.to)
                is PStep.Shine -> shine = Ramp.still(s.to)
                is PStep.FadeIn -> blk = 0f
                is PStep.Mark -> under = null
                is PStep.Drowse -> { l = Doze.ASLEEP; asleep = true }
                is PStep.Wake -> { l = Doze.AWAKE; asleep = false }
                is PStep.Reel -> { under = null; after(s.cues) }
                is PStep.Hold -> if (s.last) { dr = 0f; life = 0f; shine = Ramp.still(1f) } else life = s.to
                is PStep.Music -> music = s
                is PStep.Loop -> loops[s.key] = s
                is PStep.Stage -> { l = s.left; r = s.right }
                is PStep.Drain -> dr = s.to
                is PStep.Say -> { under = s; if (s.face != null) { if (s.who == "Gogo") l = s.face else r = s.face }; after(s.cues) }
                is PStep.Exit -> { l = null; exited = true }
                // The eruption ends in silence and black (breakdown()); the cold open's glitch fades its music out.
                is PStep.Breakdown -> { l = null; r = null; dr = 0f; music = null; loops.clear(); blk = 1f }
                is PStep.Cinematic -> music = null
                else -> {}
            }
        }
        // B9 (review 2026-12-24): the Log was empty after a restart. On a resume it is rebuilt from the lines before the
        // save point (the last 80 entries), with the player's answers, so a player who comes back can reread them.
        if (!rollback && start > 0 && log.isEmpty()) {
            val past = ArrayList<Pair<Boolean, String>>()
            for (j in 0 until start) when (val s = Prologue.resolve(ctx, story.key, script[j])) {
                is PStep.Say -> past += false to logMarkup(s, withName(s.text))
                is PStep.Letter -> past += false to (s.text + (s.sign?.let { sg -> "\n\n$sg" } ?: ""))
                is PStep.Choice -> Prologue.choice(ctx, story.key, s.id).let { k -> s.options.getOrNull(k)?.let { past += true to it } }
                is PStep.Name -> Save(ctx).playerName.trim().takeIf { it.isNotEmpty() }?.let { past += true to it }
                else -> {}
            }
            log.addAll(past.takeLast(80))
            val t = Prologue.savedTime(ctx, story.key)
            if (runKey == 0 && from < 0 && t > 0L && System.currentTimeMillis() - t > 8 * 3_600_000L && past.isNotEmpty()) recap = true
        }
        if (start > 0) {
            drain.snapTo(dr)
            if (life > 0f) lifeLight(life, 0f)
            lastSay = under
            val lb = lastBg
            if (lb != null) { setBg(lb, true); if (exited) dim.snapTo(0f) }
            cam?.let { look(it, 0, Move.SOFT) }
            blackTo(blk, 0)
            setSlot(true, l, true); setSlot(false, r, true)
            if (asleep) { loadDoze(); dozeAt = now }
            val m = music
            if (m?.res != null) audio.set("music", m.res, m.vol, if (rollback) 400 else 1500, loop = m.loop) else audio.set("music", null, fadeMs = 400)
            val want = loops.values.filter { it.res != null }.associateBy { it.key }
            audio.keys().filter { it != "music" && !it.startsWith("once") && it !in want }.forEach { audio.set(it, null, fadeMs = 400) }
            want.values.forEach { lp -> audio.set(lp.key, lp.res, lp.vol, if (rollback) 400 else 1500, pan = lp.pan) }
        }
        speeds.forEach { (key, x) -> audio.speed(key, x) }
        var i = start
        while (i < script.size) {
            stepAt = i
            prefetch(i)
            when (val s = Prologue.resolve(ctx, story.key, script[i])) {
                is PStep.Bg -> setBg(s, skipping)
                is PStep.Music -> audio.set("music", s.res, s.vol, if (skipping) 300 else s.fadeMs, loop = s.loop)
                is PStep.Loop -> audio.set(s.key, s.res, s.vol, if (skipping) 300 else s.fadeMs, pan = s.pan)
                is PStep.Stage -> { setSlot(true, s.left, skipping); setSlot(false, s.right, skipping) }
                is PStep.Drain -> if (skipping) drain.snapTo(s.to) else scope.launch { drain.animateTo(s.to, tween(s.ms)) }
                is PStep.Look -> look(s.to, if (skipping) 0 else s.ms, s.move)
                is PStep.Red -> red = red.to(s.to, now, if (skipping) 0 else s.ms)
                is PStep.Dusk -> dusk = dusk.to(s.to, now, if (skipping) 0 else s.ms)
                is PStep.Quake -> quake = quake.to(s.to, now, if (skipping) 0 else s.ms)
                is PStep.Shine -> shine = shine.to(s.to, now, if (skipping) 0 else s.ms)
                is PStep.Mark -> lastSay = null  // a new part: the line before it doesn't lead to the answers in it
                is PStep.Reel -> {
                    if (skipping && i > readMax) skipping = false  // Skip never passes a clip not seen yet
                    if (skipping) s.cues.sortedBy { it.at }.forEach { cue(it, true) }
                    else { reel(s); Prologue.markRead(ctx, story.key, i); if (i > readMax) readMax = i }
                }
                is PStep.Sfx -> if (!skipping) audio.sfx(s.res, s.vol)
                is PStep.Sound -> if (!skipping) audio.once(s.res, s.vol)
                is PStep.Wait -> if (!skipping) delay(s.ms)
                is PStep.Cinematic -> if (skipping) audio.set("music", null, fadeMs = 300) else cinematic()
                is PStep.FadeIn -> if (skipping) blackTo(0f, 0) else {
                    blackJob?.cancel()
                    val steps = max(1, s.ms / 30)
                    for (k in 1..steps) { delay(30); black = 1f - k / steps.toFloat() }
                    black = 0f
                }
                is PStep.Card -> if (!skipping) {
                    card = s.text
                    s.bowls.let { if (it != null) it.play(audio.soundK) else Sfx.play(R.raw.sfx_whoosh, 0.35f * audio.soundK) }
                    cardA.snapTo(0f); cardA.animateTo(1f, tween(700)); delay(if (s.bowls?.deep == true) Bowls.DEEP_HOLD else 1700L); cardA.animateTo(0f, tween(700)); card = null
                }
                is PStep.Exit -> if (skipping) { setSlot(true, null, true); dim.snapTo(0f) } else exitAndShutters()
                is PStep.Breakdown -> { skipping = false; Prologue.saveAt(ctx, story.key, i); breakdown() }
                is PStep.Say -> {
                    if (s.face != null) setSlot(s.who == "Gogo", s.face, skipping)
                    speaker = s.who
                    bars = bars.to(0f, now, 350)
                    if (skipping && (i > readMax || s.lock != null)) skipping = false  // Skip never passes a line not read yet, or a locked one
                    if (skipping) log.add(false to logMarkup(s, withName(s.text)))
                    else {
                        Prologue.markRead(ctx, story.key, i); if (i > readMax) readMax = i
                        Prologue.saveAt(ctx, story.key, i)
                        drainTaps()
                        stop = s
                        if (s.loud) {
                            shakeNow(with(density) { 9.dp.toPx() }, 450); buzz(ctx, 90, 220)
                        }
                        val moment = if (s.flash) scope.launch { flash() } else null
                        go.receive()
                        moment?.join()  // Skip, or a remembered tap: it goes on when the moment is over
                        stop = null
                    }
                }
                is PStep.Letter -> {
                    speaker = null
                    if (skipping && i > readMax) skipping = false
                    if (skipping) log.add(false to s.text)
                    else { Prologue.markRead(ctx, story.key, i); if (i > readMax) readMax = i; Prologue.saveAt(ctx, story.key, i); drainTaps(); stop = s; audio.sfx(R.raw.pro_sfx_page, 0.6f); go.receive(); stop = null }
                }
                is PStep.Runes, is PStep.Search, is PStep.Give, is PStep.Name, is PStep.Choice, is PStep.Circle, is PStep.Touch, is PStep.Stars -> {
                    skipping = false; speaker = null
                    bars = bars.to(0f, now, 350)
                    Prologue.saveAt(ctx, story.key, i); drainTaps(); stop = s; go.receive(); stop = null
                }
                is PStep.Drowse -> {
                    if (skipping && i > readMax) skipping = false
                    if (skipping) { loadDoze(); sleepy(Doze.ASLEEP); dozeAt = now }
                    else { bars = bars.to(0f, now, 350); stop = s; drowse(s); stop = null; Prologue.markRead(ctx, story.key, i); if (i > readMax) readMax = i }
                }
                is PStep.Wake -> {
                    skipping = false; bars = bars.to(0f, now, 350)
                    Prologue.saveAt(ctx, story.key, i); stop = s; wake(s); stop = null
                }
                is PStep.Hold -> {
                    skipping = false; speaker = null
                    bars = bars.to(0f, now, 350)
                    Prologue.saveAt(ctx, story.key, i); stop = s; hold(s); stop = null
                }
                is PStep.Ask -> {
                    // The question menu: each answer plays like a line, then the menu comes back without that question.
                    skipping = false
                    var asked = max(0, Prologue.choice(ctx, story.key, "ask_${s.id}"))
                    while (true) {
                        val open = s.questions.indices.filter { q -> asked and (1 shl q) == 0 && (s.questions[q].after < 0 || asked and (1 shl s.questions[q].after) != 0) }
                        if (open.isEmpty()) break
                        val menu = PStep.Choice("ask_${s.id}_pick", open.map { s.questions[it].text } + s.leave)
                        speaker = null; bars = bars.to(0f, now, 350)
                        Prologue.saveAt(ctx, story.key, i); drainTaps(); stop = menu; go.receive(); stop = null
                        val k = Prologue.choice(ctx, story.key, menu.id)
                        if (k !in open.indices) break
                        asked = asked or (1 shl open[k]); Prologue.setChoice(ctx, story.key, "ask_${s.id}", asked)
                        val q = s.questions[open[k]]
                        for (ans in listOfNotNull(q.answer, q.then)) {
                            if (ans.face != null) setSlot(ans.who == "Gogo", ans.face, false)
                            speaker = ans.who
                            drainTaps(); stop = ans; go.receive(); stop = null
                        }
                    }
                }
                is PStep.If -> {}  // already resolved above
            }
            i++
        }
        // Into the game: the last picture fades into the game's own dusty Atelier.
        stop = null; speaker = null
        audio.set("music", null, fadeMs = 1400); audio.set("wind", null, fadeMs = 1400)
        for (k in 1..30) { delay(40); fadeOut = k / 30f }
        if (story === Story.OPENING) Prologue.finish(ctx) else Prologue.saveAt(ctx, story.key, 0)
        onDone()
    }
    fun advance() { go.trySend(Unit) }
    /** The line to go back to: the read line before this one, never across a player action, the shutters or the eruption. */
    fun backTarget(): Int {
        var j = stepAt - 1
        while (j >= 0) {
            when (Prologue.resolve(ctx, story.key, script[j])) {
                is PStep.Say, is PStep.Letter -> return j
                is PStep.Runes, is PStep.Search, is PStep.Give, is PStep.Name, is PStep.Choice, is PStep.Ask, is PStep.Exit, is PStep.Breakdown, is PStep.Cinematic, is PStep.Circle,
                is PStep.Touch, is PStep.Hold, is PStep.Stars, is PStep.Reel, is PStep.Drowse, is PStep.Wake -> return -1
                else -> j--
            }
        }
        return -1
    }
    fun back() {
        val j = backTarget()
        if (flashing || j < 0 || !(stop is PStep.Say || stop is PStep.Letter) || (stop as? PStep.Say)?.lock != null) return
        auto = false
        if (log.isNotEmpty()) log.removeAt(log.lastIndex)
        Sfx.play(R.raw.sfx_page2, 0.4f * audio.soundK)
        jumpTo = j; runKey++
    }
    fun skip() { skipping = true; auto = false; advance(); scope.launch { Bowls.hush() } }

    // ---- Drawing.
    val textBox = stop is PStep.Say
    val curSay = stop as? PStep.Say
    val sayParsed = remember(curSay) { curSay?.let { parseItalics(withName(it.text)) } }
    // A shout is there at once. With two lines, the second one comes a very short beat after the first.
    var shown by remember(curSay) { mutableIntStateOf(if (curSay?.loud == true) sayParsed!!.first.let { t -> t.indexOf('\n').takeIf { it > 0 } ?: t.length } else 0) }
    val full = sayParsed == null || shown >= sayParsed.first.length
    LaunchedEffect(curSay) {
        val p = sayParsed ?: return@LaunchedEffect
        if (curSay?.loud == true) { if (shown < p.first.length) { delay(SHOUT_BEAT); shown = p.first.length }; return@LaunchedEffect }
        val ms = if (curSay?.lock != null) LOCKED_PACE else when (speed) { 0 -> 48L; 2 -> 12L; else -> 28L } * (if (curSay?.quiet == true) 3 else if (curSay?.rune == true) 2 else 1)
        // Raphael's pencil scratch while the text writes itself: higher and quicker for Gogo, lower for the others.
        val blip = when (curSay?.who) { null -> R.raw.pro_blip_narr; "Gogo" -> R.raw.pro_blip_gogo; else -> R.raw.pro_blip_other }
        if (!skipping) audio.set("blip", blip, 0.21f, 60, anyStart = true)
        try {
            while (shown < p.first.length) {
                delay(ms)
                if (shown >= p.first.length) break  // a tap has shown the whole line meanwhile ([tapLine])
                shown++
                // Each sign of her trance taps in the hand as it appears.
                if (curSay?.rune == true && p.first[shown - 1].isLetter()) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                // A rest after "..." on lines that ask for it (Say.beats).
                if (curSay?.beats == true && !skipping && shown >= 3 && p.first.substring(shown - 3, shown) == "..." && p.first.getOrNull(shown) != '.') delay(550)
            }
        }
        finally { audio.set("blip", null, 0f, 90) }
    }
    fun tapLine() {
        if (curSay?.lock != null) return
        val p = sayParsed ?: return
        if (!full) { shown = p.first.length; return }
        if (flashing) { tapWaits = true; return }
        log.add(false to (curSay?.let { logMarkup(it, withName(it.text)) } ?: p.first))
        if (curSay?.cut != true) Sfx.play(if (stepAt % 2 == 0) R.raw.sfx_page1 else R.raw.sfx_page2, 0.4f)
        advance()
    }
    // A tap during the grey flash moves the line on as soon as the flash is over.
    LaunchedEffect(flashing) { if (!flashing && tapWaits) { tapWaits = false; if (!skipping) tapLine() } }
    // A line that is cut short doesn't wait for a tap: what interrupts it happens now.
    LaunchedEffect(curSay, full, showLog) { if (curSay?.cut == true && full && !showLog) { delay(160); tapLine() } }
    // A locked line: nothing the player does shortens it. Its cues run on the picture's clock, so they stop with it when the game is paused.
    LaunchedEffect(curSay, full) {
        val s = curSay ?: return@LaunchedEffect
        val hold = s.lock ?: return@LaunchedEffect
        if (!full) return@LaunchedEffect
        val cues = s.cues.sortedBy { it.at }; val t0 = now; var i = 0
        while (true) {
            while (i < cues.size && cues[i].at <= now - t0) cue(cues[i++])
            if (now - t0 >= hold) break
            withFrameMillis { }
        }
        log.add(false to logMarkup(s, withName(s.text)))
        advance()
    }
    val curLetter = stop as? PStep.Letter
    if (curSay != null) SideEffect { lastSay = curSay }
    // Under the choice bars the last line stays visible, dimmed (Raphael 2026-12-18).
    val dSay = curSay ?: (if (stop is PStep.Choice || stop is PStep.Drowse || stop is PStep.Wake) lastSay else null)
    val dParsed = if (curSay != null) sayParsed else remember(dSay) { dSay?.let { parseItalics(withName(it.text)) } }
    var letterReady by remember(curLetter) { mutableStateOf(false) }
    val letterPager = remember { mutableStateOf<(() -> Unit)?>(null) }
    fun tapLetter() { if (!letterReady) { letterPager.value?.invoke(); return }; curLetter?.let { log.add(false to (it.text + (it.sign?.let { sg -> "\n\n$sg" } ?: ""))) }; advance() }
    LaunchedEffect(auto, full, curSay, curLetter, showLog, flashing) {
        if (!auto || showLog || flashing || curSay?.lock != null) return@LaunchedEffect
        // Long enough to read: 1.6 s + 50 ms a letter; a shout stays at least 3.5 s.
        curSay?.let { if (full) { delay(max(1600L + 50L * it.text.length, if (it.loud) 3500L else 0L)); tapLine() } }
        curLetter?.let { snapshotFlow { letterReady }.first { r -> r }; delay(2500L); tapLetter() }
    }
    val tapNow = rememberUpdatedState<() -> Unit>({
        if (hidden) { hidden = false } else if (curSay != null) { tapLine() } else if (curLetter != null) { tapLetter() }
        Unit
    })

    val backNow = rememberUpdatedState<() -> Unit>({ back(); Unit })
    val rnd = remember { Random(7) }

    Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - fadeOut }.background(Color.Black)
        .pointerInput(Unit) { detectTapGestures(onLongPress = { if ((stop as? PStep.Say)?.lock == null && stop is PStep.Say) hidden = true }, onTap = { tapNow.value() }) }
        .pointerInput(Unit) {
            // Swipe right: back one line (the VN rollback gesture).
            var dx = 0f
            detectHorizontalDragGestures(onDragStart = { dx = 0f },
                onDragEnd = { if (dx > 90.dp.toPx()) backNow.value() }) { _, d: Float -> dx += d }
        }) {
        // Background, stage and effects.
        Canvas(Modifier.fillMaxSize().graphicsLayer {
            // The picture jumps around its place. It grows a little with the shake, so its edges never show.
            val amp = max(shake.value, quake.at(now).dp.toPx())
            if (amp > 0.5f) { translationX = (rnd.nextFloat() - 0.5f) * 2f * amp; translationY = (rnd.nextFloat() - 0.5f) * 2f * amp }
            val grow = max(1.02f, 1f + 2.2f * amp / size.height.coerceAtLeast(1f))
            scaleX = grow; scaleY = grow
        }) {
            @Suppress("UNUSED_VARIABLE") val tick = now
            val late = dusk.at(now)
            val filter = redden(filterFor(drain.value * (1f - revived), dim.value, late), red.at(now))
            fun solid(name: String, a: Float) { if (name == "white") drawRect(Color.White, alpha = a) }
            val pc = prevCamera; val cc = camera
            val prevFilter = filterFor(drain.value, if (prevName == "bg_bakery") dim.value else 0f, late)
            if (prevBg.isNotEmpty()) { if (pc != null) drawCam(prevBg, pc.alive(now), 1f, prevFilter) else drawCover(prevBg, 1f, prevFilter) } else solid(prevName, 1f)
            if (bg.isNotEmpty() && cc != null) {
                drawCam(bg, cc.alive(now), bgIn.value, filter)
                drawFx(bgStyle.fx, bg.first(), cc.alive(now), now, now - bgSince, bgIn.value, shine.at(now), towerDark, rings, blaze.at(now))
            }
            else if (bg.isNotEmpty()) drawCover(bg, bgIn.value, filter, zoom = if (panning) 1.06f + 0.04f * pan.value else 1f, panY = if (panning) pan.value else 0.5f)
            else solid(bgName, bgIn.value)
            if (flashA > 0f && grey.isNotEmpty()) drawCover(grey, flashA)
            // The screen "goes wrong" with each buzz: torn bands slide sideways, the colours split, scanlines.
            val gImg = if (glitchSoft) bg else grey
            if (glitch > 0 && (glitchSoft || flashA > 0f) && gImg.isNotEmpty()) {
                val rng = java.util.Random(glitch.toLong())
                val k = if (glitchSoft) 0.55f else 1f
                drawCover(gImg, 0.35f * k, ColorFilter.tint(Color(0xFFFF3030), BlendMode.Modulate), zoom = 1.01f)
                repeat(if (glitchSoft) 3 else 5) {
                    val y0 = rng.nextFloat() * size.height
                    val bh = (8 + rng.nextInt(50)).dp.toPx()
                    val dx = ((if (rng.nextBoolean()) 1 else -1) * (10 + rng.nextInt(34)) * k).dp.toPx()
                    clipRect(0f, y0, size.width, y0 + bh) { translate(left = dx) { drawCover(gImg) } }
                }
                translate(left = 5.dp.toPx() * k) { drawCover(gImg, 0.3f * k, ColorFilter.tint(Color(0xFF30FFFF), BlendMode.Modulate)) }
                val step = 4.dp.toPx(); var y = 0f
                while (y < size.height) { drawRect(Color.Black.copy(alpha = 0.22f * k), Offset(0f, y), Size(size.width, 1.dp.toPx())); y += step }
            }
            // A dark vignette closes in with the grey flash.
            if (flashA > 0f) drawRect(androidx.compose.ui.graphics.Brush.radialGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f * flashA)), center = center, radius = size.maxDimension * 0.62f))
            if (bgStyle.smoke) drawSmoke(now, bg)
            if (bgStyle.ash) drawAsh(now)
            if (bgStyle.sparks) drawSparks(now)
            if (bgStyle.eyeGlow) drawEyeGlow(now)
            fun atelierCircleAt(imgs: List<ImageBitmap>, cam: CamMove?, t: Long): Pair<Offset, Float> =
                if (cam != null && imgs.isNotEmpty()) camPointOf(imgs, cam.alive(t), 2330f / 4344f, 1185f / 1448f).let { (p, k) -> p to k }
                else coverPoint(4344f, 1448f, size.width, size.height, 2330f, 1185f)
            if (Fx.ATELIER_CIRCLE_ASLEEP in bgStyle.fx) {
                val (c, k) = atelierCircleAt(bg, cc, now)
                drawAtelierCircle(c, 690f * k, 140f * k, now, bgIn.value * (0.12f + 0.2f * (0.5f + 0.5f * sin(now / 1300f))))
            }
            if (Fx.ATELIER_CIRCLE in bgStyle.fx) {
                val (c, k) = atelierCircleAt(bg, cc, now)
                drawAtelierCircle(c, 690f * k, 140f * k, now, bgIn.value)
            }
            // The Atelier's circle follows the painting: under the slow camera moves, and on any screen shape.
            // (It used to ignore the camera, so a ring stayed behind where the painting had moved away.)
            // The stage: Gogo on the left, the other speaker on the right; whoever is not speaking is a little darker.
            fun slot(name: String?, inA: Float, cx: Float, dimmed: Boolean, dx: Float, trip: Float = 0f) {
                val f = name?.let { faces[it] } ?: return
                if (inA <= 0f) return
                val whole = name == "gogo_24" || name == "gogo_08" || name == "gogo_09" || name == "gogo_26" || name == "gogo_27"
                // Sitting on the floor (gogo_08, gogo_09): framed from the hat to the waist, the waist on the bottom edge of the screen,
                // in the left corner (Raphael, build 554: no legs, no faded sides).
                val sitting = name == "gogo_08" || name == "gogo_09"
                // On a tablet the whole pose shows and must be smaller (Raphael 2026-12-25: "way too big"); on a phone the box would then hide her mouth.
                // The crouch: her head as big as on the standing poses, her boots on the bottom edge of the screen (Raphael 2026-12-25: higher up
                // she seemed to fly on his tablet, where the dialogue box is a small one in the corner and hides nothing).
                val crouch = name == "gogo_crouch"
                val hFrac = when (name) { "gogo_24" -> 0.98f; "gogo_08", "gogo_09" -> if (size.width > 1100.dp.toPx()) 0.72f else 0.84f; "gogo_crouch" -> 0.9f; else -> 1.55f }
                val h = size.height * hFrac
                val w = f.width * h / f.height
                val slide = (1f - inA) * 30.dp.toPx() * (if (cx < 0.5f) -1f else 1f)
                val x = if (sitting) 0.07f * size.width + dx * size.width + slide else cx * size.width - w / 2f + dx * size.width + slide
                val y = if (sitting) size.height - h else if (crouch) size.height - h * 0.98f else if (whole && name != "gogo_26" && name != "gogo_27") size.height - h * (if (name == "gogo_24") 0.98f else 0.92f) else size.height * 0.04f
                // Living portraits on a few standing Gogo poses only: a slow breath and a faint sway (no blink: that needs
                // closed-eye art).
                val alive = name in LIVING
                val breath = if (name == Doze.CLOSED || name == Doze.ASLEEP) 1f + 0.008f * sin(now / 1100f) else if (alive) 1f + 0.006f * sin(now / 700f) else if (sitting) 1f + 0.008f * sin(now / 1500f) else 1f
                val sway = if (name == "gogo_31") sin(now / 1100f) * 5.dp.toPx() else if (alive) sin(now / 1900f) * 1.5.dp.toPx() else 0f
                withTransform({
                    if (trip > 0f) { translate(0f, trip * trip * size.height * 1.15f); rotate(22f * trip, Offset(x + w / 2f, size.height)) }  // faster and faster
                    if (name in Doze.FACES) { val d = Doze.nudge(now, dozeAt, dozePop, wakeTapAt); translate(d.x * size.height, d.y * size.height) }
                    scale(1f, breath, Offset(x + w / 2f, y + h)); translate(sway, 0f)
                }) {
                    drawImage(f, IntOffset.Zero, IntSize(f.width, f.height), IntOffset(x.roundToInt(), y.roundToInt()), IntSize(w.roundToInt(), h.roundToInt()),
                        alpha = inA.coerceIn(0f, 1f), colorFilter = filterFor(drain.value, if (dimmed) 0.4f else if (sitting) 0.16f else 0f, late), filterQuality = FilterQuality.Medium)
                    // The blink: her closed eyes over the open ones (same size and filter as the portrait, so they stay glued to it).
                    val r = BLINK_RECT[name]
                    if (r != null && trip == 0f) {
                        val lid = if (blinkClosed(now, name!!.hashCode())) lids[name] else null
                        if (lid != null) {
                            val k = h / f.height
                            drawImage(lid, IntOffset.Zero, IntSize(lid.width, lid.height),
                                IntOffset((x + r[0] * k).roundToInt(), (y + r[1] * k).roundToInt()), IntSize((r[2] * k).roundToInt().coerceAtLeast(1), (r[3] * k).roundToInt().coerceAtLeast(1)),
                                alpha = inA.coerceIn(0f, 1f), colorFilter = filterFor(drain.value, if (dimmed) 0.4f else 0f, late), filterQuality = FilterQuality.Medium)
                        }
                    }
                }
            }
            val gogoTalks = speaker == "Gogo"
            val otherTalks = speaker != null && speaker != "Gogo"
            slot(right, rightIn.value, 0.76f, gogoTalks, 0f)
            val down = if (fell < 0) 0f else ((now - fell) / TRIP_MS.toFloat()).coerceIn(0f, 1f)
            slot(left, leftIn.value, 0.25f, otherTalks, leftX.value, down)
            with(Doze) { drawBubbles(bubbles, now, dozeAt, dozePop, wakeTapAt, wakeTaps) }
            if (down == 1f) drawPuff(now - fell - TRIP_MS)
            glass?.let { drawCover(listOf(it)) }
            light?.let { drawLight(it, now) }
            drawFlood(flood.at(now))
            if (black > 0f) drawRect(Color.Black, alpha = black)
            // The cinema bars: nothing to tap while they are there.
            val b = bars.at(now)
            if (b > 0f) { val h = size.height * 0.075f * b; drawRect(Color.Black, Offset.Zero, Size(size.width, h)); drawRect(Color.Black, Offset(0f, size.height - h), Size(size.width, h)) }
        }

        // The player's actions.
        when (stop) {
            is PStep.Runes -> RunePrompt(bg) { runeGame = true }
            is PStep.Search -> SearchLetter(now) {
                audio.sfx(R.raw.pro_sfx_paper_grab, 0.9f); view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); advance()
            }
            is PStep.Give -> GiveLetter(now) {
                audio.sfx(R.raw.pro_sfx_paper_grab, 0.8f); view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); advance()
            }
            is PStep.Name -> NameEntry { name ->
                Save(ctx).playerName = name
                Sfx.play(R.raw.sfx_wake, 0.6f); view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                log.add(true to name)
                advance()
            }
            is PStep.Circle -> CirclePuzzle { advance() }
            is PStep.Touch, is PStep.Stars -> if (!starsOpen) {
                val t = stop as? PStep.Touch; val st = stop as? PStep.Stars
                TouchPoint(t?.prompt ?: st!!.prompt, now, wholeBody = t?.gogo == true, anywhere = t?.anywhere == true, target = { w, h ->
                    val img = bg.firstOrNull(); val c = camera
                    if (st != null && c == null && img != null) coverPoint(img.width.toFloat(), img.height.toFloat(), w, h, st.x * img.width, st.y * img.height).first  // a circle in an uncamera'd painting
                    else if (t?.gogo == true || img == null || c == null) Offset(w * 0.25f + h * 0.195f, h * 0.83f)  // her hand
                    // Never outside the screen, whatever the camera shows: the player would be stuck.
                    else camPoint(c.alive(now), img.width.toFloat(), img.height.toFloat(), w, h, t?.x ?: st!!.x, t?.y ?: st!!.y).let { Offset(it.x.coerceIn(0.05f * w, 0.95f * w), it.y.coerceIn(0.12f * h, 0.9f * h)) }
                }) {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    if (st != null) { audio.sfx(R.raw.pro_sfx_glow_tap, 0.9f); starsOpen = true } else advance()
                }
            }
            is PStep.Wake -> { val s = stop as PStep.Wake; WakePoint(s.prompt, now) { wakeTap(s) } }
            is PStep.Hold -> {
                val h = stop as PStep.Hold
                HoldPoint(if (heldOnce && !holding) h.again else h.prompt, now, pressAt, held, rings.lastOrNull(), holding, target = { w, hh ->
                    val img = bg.firstOrNull(); val c = camera
                    if (img == null || c == null) Offset(w * h.x, hh * h.y) else camPoint(c.alive(now), img.width.toFloat(), img.height.toFloat(), w, hh, h.x, h.y)
                }) { holding = it }
            }
            else -> {}
        }
        if (curLetter != null && !hidden) LetterPage(curLetter, letterPager) { letterReady = true }

        // The VN box: name plate on the top edge, Auto / Skip / Log on the frame.
        if ((textBox || curLetter != null || stop is PStep.Choice || (dSay != null && (stop is PStep.Drowse || stop is PStep.Wake))) && !hidden) {
            Column(Modifier.align(Alignment.BottomEnd).graphicsLayer { alpha = if (stop is PStep.Choice) 0.7f else 1f }.safe().padding(start = 18.dp, end = 14.dp, bottom = 10.dp).widthIn(max = 760.dp).fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.Bottom) {
                    if (dSay?.who != null) KitNamePlate(dSay.who, Modifier.padding(start = 6.dp).offset(y = 10.dp))
                    Spacer(Modifier.weight(1f))
                    // Raphael (2026-12-18): one size, grouped. History (Back, Log), then playback (Auto, Skip), then the gear.
                    if (stop !is PStep.Choice && stop !is PStep.Drowse && stop !is PStep.Wake && curSay?.lock == null) {
                    val bw = 80.dp
                    KitImageButton(R.drawable.kit_btn_back, "Back", bw, on = backTarget() >= 0) { back() }
                    Spacer(Modifier.width(4.dp))
                    KitImageButton(R.drawable.kit_btn_log, "Log", bw) { showLog = true }
                    Spacer(Modifier.width(12.dp))
                    KitImageButton(R.drawable.kit_btn_auto, "Auto", bw, on = auto, lit = auto) { auto = !auto }
                    Spacer(Modifier.width(4.dp))
                    // Skip only works on lines already read (first play: greyed out, Raphael 2026-12-17).
                    val canSkip = stepAt < readMax
                    KitImageButton(R.drawable.kit_btn_skip, "Skip", bw, on = canSkip) { if (canSkip) skip() }
                    Spacer(Modifier.width(12.dp))
                    KitImageButton(R.drawable.kit_btn_settings, "Settings", 40.dp) { auto = false; showSettings = true }
                    }
                }
                if (dSay != null && dParsed != null) {
                    Column(Modifier.fillMaxWidth().heightIn(min = 132.dp).kitDialogBox(fill = 0.75f).padding(start = 40.dp, end = 40.dp, top = 24.dp, bottom = 18.dp)) {
                        Box(Modifier.fillMaxWidth()) {
                            Text(typed(dParsed.first, dParsed.second, if (curSay != null) shown else dParsed.first.length, dSay.rune), color = if (dSay.rune) TranceRunes.Ink else if (dSay.thought) Color(0xFFD9C8F2) else Kit.Cream,
                                fontFamily = if (dSay.rune) TranceRunes.Signs else Cormorant,
                                fontWeight = if (dSay.rune) FontWeight.Normal else if (dSay.loud) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = tsp(if (dSay.loud) 30 else if (dSay.quiet) 18 else 22), lineHeight = tsp(if (dSay.loud) 34 else if (dSay.quiet) 23 else 27),
                                style = if (dSay.rune) LocalTextStyle.current.copy(shadow = TranceRunes.Glow) else LocalTextStyle.current,
                                // Narration and Gogo's thoughts are in italics; spoken lines are upright.
                                fontStyle = if (dSay.who == null || dSay.thought) FontStyle.Italic else FontStyle.Normal,
                                // Always the full width: a text as wide as its words is measured in two parts (written, still hidden), and
                                // where the cut falls inside "..." it came out a little too narrow, so the last word dropped a line for a moment.
                                modifier = Modifier.fillMaxWidth().padding(end = 22.dp))
                            if (full && !flashing && curSay != null && curSay.lock == null) KitNextArrow(Modifier.align(Alignment.BottomEnd).offset(y = 2.dp))
                        }
                    }
                }
            }
        }
        // HARD RULE (Raphael 2026-12-20): answer bars are drawn LAST, above every other layer (portraits, dialogue box, buttons),
        // and must always be fully visible and tappable. The previous dialogue box stays under them at 70% opacity.
        // Applies to every choice screen in the game, now and later.
        (stop as? PStep.Choice)?.let { c ->
            ChoiceBars(c.options, c.quiet) { k ->
                Prologue.setChoice(ctx, story.key, c.id, k)
                log.add(true to c.options[k])
                Sfx.play(R.raw.sfx_page1, (if (c.quiet) 0.2f else 0.5f) * audio.soundK); view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                // An answer in capitals is shouted: the screen feels it, as it does when Gogo shouts.
                if (c.options[k].any { it.isLetter() } && c.options[k].none { it.isLowerCase() }) { shakeNow(with(density) { 8.dp.toPx() }, 400); buzz(ctx, 90, 220) }
                advance()
            }
        }
        card?.let { c ->
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = cardA.value }, contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxWidth().height(110.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f), Color.Black.copy(alpha = 0.62f), Color.Transparent))))
                Text(c, style = TextStyle(color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 40.sp, shadow = Kit.Shade),
                    modifier = Modifier.graphicsLayer { translationY = (1f - cardA.value) * 10.dp.toPx() })
            }
        }
        if (showLog) DialogueLog(log) { showLog = false }
        if (recap) DialogueLog(log.takeLast(6), title = "Last time...") { recap = false }
        if (showSettings) VnSettings(speed, audio.musicK, audio.soundK,
            onSpeed = { speed = it; Prologue.setSpeed(ctx, it) },
            onMusic = { audio.musicK = it; audio.refresh(); Music.setMaster(ctx, it) },
            onSound = { audio.soundK = it; audio.refresh(); Prologue.setSound(ctx, it) }) { showSettings = false }
        (stop as? PStep.Stars)?.let { st -> if (starsOpen) CirclePuzzle(st.place, onClose = { starsOpen = false }, signal = st.signal, sinkTo = if (st.sink) ({ w, h -> val (c, k) = coverPoint(4344f, 1448f, w, h, 2330f, 1185f); c to 690f * k }) else null) { starsOpen = false; advance() } }
        if (runeGame) CirclePuzzle("observatory", onClose = { runeGame = false }, signal = 0) {
            runeGame = false
            advance()
        }
    }
}

// ------------------------------------------------------------------------------------------------ Effects

/** The dream circle puffs white, flour-like smoke from its cracks. */
private fun DrawScope.drawSmoke(now: Long, bg: List<ImageBitmap>) {
    if (bg.isEmpty()) return
    val (c, k) = coverPoint(4344f, 1448f, size.width, size.height, 2038f, 1168f)
    val rx = 700f * k
    for (i in 0 until 16) {
        val seed = (i * 7919 % 1000) / 1000f
        val period = 2600f + seed * 1800f
        val ph = ((now + seed * 5000f) % period) / period
        val x = c.x + (seed - 0.5f) * rx * 1.6f + sin((now / 700f) + i) * 12f * k * 4f
        val y = c.y - ph * size.height * 0.45f
        val r = (20f + ph * 90f) * (size.height / 400f)
        val a = (1f - ph) * 0.32f * (if (ph < 0.1f) ph * 10f else 1f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFF4F0EA).copy(alpha = a), Color.Transparent), Offset(x, y), r), r, Offset(x, y))
    }
}

/** Grey ash motes drifting down (the real world). */
private fun DrawScope.drawAsh(now: Long) {
    for (i in 0 until 40) {
        val s = (i * 4271 % 1000) / 1000f
        val period = 9000f + s * 7000f
        val ph = ((now + s * 20000f) % period) / period
        val x = (s * size.width + sin(now / 1600f + i) * 18f + ph * 60f) % size.width
        val y = ph * size.height
        drawCircle(Color(0xFFCFCAC4).copy(alpha = 0.35f * sin(ph * PI.toFloat())), 1.2f + s * 2.2f, Offset(x, y))
    }
}

/** How long Gogo takes to fall out of the picture ([Cue.Fall]). */
internal const val TRIP_MS = 360

/** The ash that rises where Gogo lands, [t] ms after she hits the ground: it jumps up, spreads and thins out. */
private fun DrawScope.drawPuff(t: Long) {
    for (i in 0 until 22) {
        val s = (i * 7919 % 1000) / 1000f; val s2 = (i * 4271 % 1000) / 1000f
        val f = t / (1100f + 1100f * s2)
        if (f !in 0f..1f) continue
        val out = 1f - (1f - f) * (1f - f)
        val x = size.width * (0.25f + (s - 0.5f) * (0.16f + 0.40f * out))
        val y = size.height * (1.04f - (0.12f + 0.46f * s2) * out)
        val r = size.height * (0.09f + 0.17f * out)
        val a = 0.5f * (1f - f) * (f * 12f).coerceAtMost(1f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFB9B2AB).copy(alpha = a), Color(0xFFB9B2AB).copy(alpha = a * 0.45f), Color.Transparent), Offset(x, y), r), r, Offset(x, y))
    }
}

/** Tiny light motes drifting up inside her sea-green crystal eye, with a slow twinkle (the close-up is 1536 x 1024). */
private fun DrawScope.drawEyeGlow(now: Long) {
    val (c, k) = coverPoint(1536f, 1024f, size.width, size.height, 980f, 456f)
    val r = 88f * k
    for (i in 0 until 16) {
        val s = (i * 7919 % 1000) / 1000f
        val period = 2600f + s * 2200f
        val ph = ((now + s * 9000f) % period) / period
        val a = sin(ph * PI.toFloat()).coerceIn(0f, 1f)
        val x = c.x + (s - 0.5f) * 1.5f * r + sin(now / 700f + i) * 0.06f * r
        val y = c.y + r * (0.8f - 1.6f * ph)
        if ((x - c.x) * (x - c.x) + (y - c.y) * (y - c.y) > r * r) continue
        val m = (1.2f + 2.2f * s) * k.coerceAtLeast(0.6f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFD9FFF5).copy(alpha = 0.7f * a), Color.Transparent), Offset(x, y), m * 3.5f), m * 3.5f, Offset(x, y))
        drawCircle(Color.White.copy(alpha = 0.9f * a), m * 0.6f, Offset(x, y))
    }
}

/** Fire sparks rising past her eye. */
private fun DrawScope.drawSparks(now: Long) {
    for (i in 0 until 26) {
        val s = (i * 6151 % 1000) / 1000f
        val period = 1800f + s * 1600f
        val ph = ((now + s * 6000f) % period) / period
        val x = s * size.width + sin(now / 400f + i * 1.7f) * 20f
        val y = size.height * (1.05f - ph * 0.9f)
        val r = 2f + s * 3.5f
        val a = (1f - ph) * (0.6f + 0.4f * sin(now / 60f + i))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFC46B).copy(alpha = a.coerceIn(0f, 1f)), Color.Transparent), Offset(x, y), r * 3f), r * 3f, Offset(x, y))
        drawCircle(Color(0xFFFFF1C9).copy(alpha = (a * 0.9f).coerceIn(0f, 1f)), r * 0.6f, Offset(x, y))
    }
}

// ------------------------------------------------------------------------------------------------ Player actions

/** A short prompt at the top centre: a call to action, turquoise with an arrow (the game's guide style). */
@Composable
private fun Prompt(text: String, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "prompt").animateFloat(0.85f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "p")
    Box(modifier.safe().padding(top = 14.dp).clip(RoundedCornerShape(16.dp)).background(KitInk)
        .padding(horizontal = 18.dp, vertical = 9.dp).graphicsLayer { alpha = pulse }) {
        Text("→ $text", color = ProTurquoise, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(21), textAlign = TextAlign.Center)
    }
}

/** A pulsing ring and hand on a target, so the player never has to guess where to tap. */
private fun DrawScope.drawPointer(c: Offset, r: Float, now: Long) {
    val p = (now % 1100L) / 1100f
    drawCircle(Color(0xFFFFE08A).copy(alpha = 0.55f * (1f - p)), r * (0.7f + 0.5f * p), c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f + 4f * (1f - p)))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE08A).copy(alpha = 0.28f), Color.Transparent), c, r), r, c)
}

/** The same idea for a painting: a turquoise ring that never fades out, with a dark edge so it stays readable on skin and light. */
private fun DrawScope.drawTouchRing(c: Offset, r: Float, now: Long) {
    val p = (now % 1300L) / 1300f
    val line = 3.dp.toPx()
    val beat = r * (1f + 0.06f * kotlin.math.sin(p * 2f * Math.PI.toFloat()))
    fun ring(color: Color, radius: Float, width: Float) =
        drawCircle(color, radius, c, style = androidx.compose.ui.graphics.drawscope.Stroke(width))
    drawCircle(Brush.radialGradient(0.5f to Color.Transparent, 0.67f to Color.Black.copy(alpha = 0.4f), 1f to Color.Transparent,
        center = c, radius = r * 1.5f), r * 1.5f, c)
    ring(ProTurquoise.copy(alpha = 0.7f * (1f - p)), r * (1f + 0.7f * p), line)
    ring(Color.Black.copy(alpha = 0.55f), beat, line * 2f)
    ring(ProTurquoise, beat, line)
}

/** One point of the picture to touch: the prompt, a pulsing pointer that follows the camera, and a generous target around it ([wholeBody] = Gogo's whole side of the screen,
 *  [anywhere] = the whole screen). */
@Composable
private fun TouchPoint(prompt: String, now: Long, wholeBody: Boolean, anywhere: Boolean, target: (Float, Float) -> Offset, onTap: () -> Unit) {
    val at = rememberUpdatedState(target)
    val tap = rememberUpdatedState(onTap)
    var done by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
            detectTapGestures { p ->
                val hit = if (anywhere) true else if (wholeBody) p.x < size.width * 0.5f
                    else (p - at.value(size.width.toFloat(), size.height.toFloat())).getDistance() < 78.dp.toPx()
                if (!done && hit) { done = true; tap.value() }
            }
        }) { drawTouchRing(target(size.width, size.height), 34.dp.toPx(), now) }
        Prompt(prompt, Modifier.align(Alignment.TopCenter))
    }
}

/** Gogo asleep on the left: the prompt and the pulsing pointer stay until she wakes up. A tap anywhere counts, so nobody misses her. */
@Composable
internal fun WakePoint(prompt: String?, now: Long, onTap: () -> Unit) {
    val tap = rememberUpdatedState(onTap)
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume(); tap.value() } }) {
            if (prompt != null) drawTouchRing(Offset(size.width * 0.25f + size.height * 0.02f, size.height * 0.3f), 34.dp.toPx(), now)
        }
        if (prompt != null) Prompt(prompt, Modifier.align(Alignment.TopCenter))
    }
}

/** The light of her green eye, on the beats of her heart. */
private val LifeGreen = Color(0xFF6CFFC0)
private val WoundRed = Color(0xFFFF1E2D)

/** What one press on the wound does: the time between two heartbeats and their strength in the hand, at its start and at its end
 *  ([every0] = 0: no heart yet, only ticks), the rumble between them ([low]), the sound of the heart, how much the picture jumps and
 *  shakes, and the green light on each beat. */
private class Press(val every0: Long, val every1: Long, val amp0: Int, val amp1: Int, val low: Int, val vol: Float, val shake: Float, val quake: Float, val flash: Float)
/** The beats never come faster than 440 ms: their light has to stay well under 3 flashes a second. */
private val PRESSES = listOf(
    Press(0, 0, 70, 115, 0, 0f, 1.5f, 0f, 0f),
    Press(1150, 900, 135, 180, 0, 0.7f, 2.5f, 0f, 0f),
    Press(800, 620, 190, 235, 60, 0.85f, 5f, 2f, 0.38f),
    Press(540, 440, 240, 255, 130, 1f, 9f, 6f, 0.5f))

/** The wound to press on (Raphael: "bright red blinking circle with red light aura into the illustration"). The circle and its light turn
 *  green as her life comes back ([life] 0..1), and blink with her heart ([beat] = its last beat) once it beats. The prompt stays while the
 *  finger is there, and jumps out again at each new press ([since]). The finger has to land on the point, then it may slide anywhere. */
@Composable
private fun HoldPoint(prompt: String, now: Long, since: Long, life: Float, beat: Long?, holding: Boolean, target: (Float, Float) -> Offset, onHold: (Boolean) -> Unit) {
    val at = rememberUpdatedState(target)
    val hold = rememberUpdatedState(onHold)
    val on = remember { Animatable(0f) }
    LaunchedEffect(holding) { on.animateTo(if (holding) 1f else 0f, tween(if (holding) 300 else 250)) }
    // On for the first half of 0.9 s, then off: once a second. With a heartbeat, one blink for each beat.
    val blink = if (beat != null) (1f - (now - beat) / 420f).coerceIn(0f, 1f) else { val p = ((now - since) % 900L) / 900f; ((0.62f - p) / 0.12f).coerceIn(0f, 1f) }
    val green = ((life - 0.45f) / 0.08f).coerceIn(0f, 1f)
    val color = lerp(WoundRed, LifeGreen, green)
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                var down = false
                try {
                    do {
                        val ev = awaitPointerEvent()
                        val c = at.value(size.width.toFloat(), size.height.toFloat())
                        if (!down && ev.changes.any { it.pressed && (it.position - c).getDistance() < 110.dp.toPx() }) { down = true; hold.value(true) }
                        ev.changes.forEach { it.consume() }
                    } while (ev.changes.any { it.pressed })
                } finally { if (down) hold.value(false) }
            }
        }) {
            val c = target(size.width, size.height); val k = on.value
            fun stroke(w: Float) = androidx.compose.ui.graphics.drawscope.Stroke(w, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            fun aura(r: Float, a: Float) = drawCircle(Brush.radialGradient(0f to color.copy(alpha = a), 0.4f to color.copy(alpha = 0.42f * a), 1f to color.copy(alpha = 0f), center = c, radius = r), r, c, blendMode = BlendMode.Screen)
            // The light on the picture: wide and soft, then strong around the wound.
            aura(size.height * (0.95f + 0.25f * k), 0.30f + 0.28f * blink)
            aura(size.height * 0.36f, 0.25f + 0.45f * blink)
            val r = 46.dp.toPx() * (1f + 0.3f * k + 0.06f * blink)
            // A wave that leaves the circle while nobody presses: this is where the finger goes.
            if (k < 1f) { val p = ((now - since) % 900L) / 900f; drawCircle(color.copy(alpha = 0.75f * (1f - p) * (1f - k)), r * (1f + 0.75f * p), c, style = stroke(4.dp.toPx())) }
            drawCircle(Color.Black.copy(alpha = 0.5f), r, c, style = stroke(13.dp.toPx()))
            drawCircle(color.copy(alpha = 0.25f + 0.35f * blink), r, c, style = stroke(20.dp.toPx()), blendMode = BlendMode.Screen)
            drawCircle(color.copy(alpha = 0.22f + 0.78f * blink), r, c, style = stroke(7.dp.toPx()))
            // Her life so far, around the finger: wide enough to be seen past a thumb.
            if (life > 0f) {
                val o = r + 12.dp.toPx(); val box = Size(o * 2, o * 2); val corner = Offset(c.x - o, c.y - o)
                drawArc(Color.Black.copy(alpha = 0.45f), -90f, 360f, false, corner, box, style = stroke(8.dp.toPx()))
                drawArc(LifeGreen.copy(alpha = 0.4f), -90f, 360f * life, false, corner, box, style = stroke(9.dp.toPx()))
                drawArc(LifeGreen, -90f, 360f * life, false, corner, box, style = stroke(4.dp.toPx()))
            }
        }
        val pop = 1f + 0.35f * (1f - ((now - since) / 380f).coerceIn(0f, 1f)).let { it * it }
        // In the corner: her eyes stay in sight on the widest phones, they are what changes.
        Box(Modifier.align(Alignment.TopEnd).safe().padding(top = 16.dp, end = 18.dp).graphicsLayer { transformOrigin = TransformOrigin(1f, 0f); scaleX = pop; scaleY = pop; alpha = 1f - 0.2f * on.value }
            .clip(RoundedCornerShape(16.dp)).background(KitInk).border(2.dp, color.copy(alpha = 0.35f + 0.65f * blink), RoundedCornerShape(16.dp))
            .padding(horizontal = 22.dp, vertical = 9.dp)) {
            Text(prompt, color = Color.White, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(27), textAlign = TextAlign.Center)
        }
    }
}

/** The dream circle: the prompt, a pulse on the circle; tapping the circle opens the rune mini-game. */
@Composable
private fun RunePrompt(bg: List<ImageBitmap>, onTap: () -> Unit) {
    var now by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { val t0 = withFrameMillis { it }; while (true) withFrameMillis { now = it - t0 } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sw = constraints.maxWidth.toFloat(); val sh = constraints.maxHeight.toFloat()
        val (c, k) = coverPoint(4344f, 1448f, sw, sh, 2038f, 1168f)
        val rx = 778f * k; val ry = 168f * k
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
            detectTapGestures { p ->
                // The circle and a generous margin around it.
                val dx = (p.x - c.x) / (rx * 1.15f); val dy = (p.y - c.y) / (ry * 2.2f)
                if (dx * dx + dy * dy <= 1f) onTap()
            }
        }) {
            @Suppress("UNUSED_VARIABLE") val t = now
            val pp = (now % 1300L) / 1300f
            withTransform({ scale(1f, ry / rx, c) }) {
                drawCircle(Color(0xFFFFE08A).copy(alpha = 0.6f * (1f - pp)), rx * (0.85f + 0.2f * pp), c,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f + 6f * (1f - pp)))
            }
        }
        Prompt("Send the light from star to star to fix the circle!",
            Modifier.align(Alignment.TopCenter).padding(horizontal = 40.dp))
    }
}

/** Where the letter lies on the grey bakery's counter (painting pixels, 1672 x 941). */
private val LETTER_AT = Offset(1128f, 536f)

/**
 * The grey bakery: a blurry floating hint and the folded letter on the counter. A soft glow on the letter after 8 s,
 * so nobody stays stuck. Tapping the letter picks it up (close-up), then [onFound].
 */
@Composable
private fun SearchLetter(now: Long, onFound: () -> Unit) {
    val ctx = LocalContext.current
    var prop by remember { mutableStateOf<ImageBitmap?>(null) }
    var warm by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            prop = runCatching { loadAssetBitmap(ctx, "prologue/letter_prop_grey.webp") }.getOrNull()
            warm = runCatching { loadAssetBitmap(ctx, "prologue/letter_prop.webp") }.getOrNull()
        }
    }
    val t0 = remember { now }
    val waited = now - t0
    var found by remember { mutableStateOf(false) }
    val zoom = remember { Animatable(0f) }
    LaunchedEffect(found) { if (found) { zoom.animateTo(1f, tween(700, easing = FastOutSlowInEasing)); delay(1100); onFound() } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sw = constraints.maxWidth.toFloat(); val sh = constraints.maxHeight.toFloat()
        val (c, k) = coverPoint(1672f, 941f, sw, sh, LETTER_AT.x, LETTER_AT.y)
        val reach = with(LocalDensity.current) { 64.dp.toPx() }
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
            detectTapGestures { p -> if (!found && (p - c).getDistance() < reach) found = true }
        }) {
            val p = prop ?: return@Canvas
            if (waited > 8000 && !found) drawPointer(c, 70f * k * 2.2f, now)
            // Drawn small and flattened: the prop is painted top-down, the counter is seen from the side.
            val w = 120f * k; val h = w * p.height / p.width * 0.32f
            // Lies flat in the counter's perspective: a slight turn and shear (Raphael: "can we tilt?").
            if (zoom.value < 1f) withTransform({ translate(c.x, c.y); rotate(-4f, Offset.Zero) }) { drawContext.canvas.skew(-0.5f, 0f); translate(-c.x, -c.y) { drawImage(p, IntOffset.Zero, IntSize(p.width, p.height), IntOffset((c.x - w / 2).roundToInt(), (c.y - h / 2).roundToInt()),
                IntSize(w.roundToInt(), h.roundToInt()), alpha = 1f - zoom.value, filterQuality = FilterQuality.Medium) } }
            // Picked up: the letter comes close, in its own warm colours.
            val wp = warm
            if (found && wp != null) {
                val z = zoom.value
                val tw = size.height * 0.8f * wp.width / wp.height
                val cw = w + (tw - w) * z; val ch = cw * wp.height / wp.width * (0.32f + 0.68f * z)
                val cx = c.x + (size.width / 2f - c.x) * z; val cy = c.y + (size.height / 2f - c.y) * z
                drawRect(Color.Black, alpha = 0.45f * z)
                drawImage(wp, IntOffset.Zero, IntSize(wp.width, wp.height), IntOffset((cx - cw / 2).roundToInt(), (cy - ch / 2).roundToInt()),
                    IntSize(cw.roundToInt(), ch.roundToInt()), alpha = z.coerceIn(0.3f, 1f), filterQuality = FilterQuality.Medium)
            }
        }
        if (!found) DreamHint("There is something on the counter, is that... A letter?", now, Modifier.align(Alignment.TopCenter))
    }
}

/** Floating text that feels wrong but stays readable: a soft blur, two faint ghost copies drifting a few pixels, a slow shimmer. */
@Composable
private fun DreamHint(text: String, now: Long, modifier: Modifier) {
    val style = TextStyle(color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic,
        fontSize = tsp(26), textAlign = TextAlign.Center, shadow = androidx.compose.ui.graphics.Shadow(Color.Black, Offset(0f, 2f), 8f))
    val t = now / 1000f
    Box(modifier.safe().padding(top = 26.dp, start = 60.dp, end = 60.dp)) {
        Text(text, style = style, modifier = Modifier.graphicsLayer { translationX = sin(t * 1.3f) * 4.dp.toPx(); translationY = sin(t * 0.9f) * 2.dp.toPx(); alpha = 0.22f })
        Text(text, style = style, modifier = Modifier.graphicsLayer { translationX = -sin(t * 1.1f) * 4.dp.toPx(); translationY = sin(t * 1.4f + 1f) * 2.dp.toPx(); alpha = 0.22f })
        Text(text, style = style, modifier = Modifier.blur(0.8.dp).graphicsLayer { alpha = 0.86f + 0.14f * sin(t * 2f); translationY = sin(t * 0.7f) * 3.dp.toPx() })
    }
}

/**
 * Back in the dream: "Give her the letter." The letter glows at the bottom and a soft glow pulses around Gogo. The player
 * can drag the letter onto her or tap her (or the letter): both give it. A drag that ends anywhere else glides back.
 * After 4 s with nothing done, a faint copy of the letter slides toward her to show the gesture (Raphael, build 405:
 * no finger pointer, he dragged the letter by instinct).
 */
@Composable
private fun GiveLetter(now: Long, onGive: () -> Unit) {
    val ctx = LocalContext.current
    var prop by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(Unit) { prop = withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/letter_prop.webp") }.getOrNull() } }
    var given by remember { mutableStateOf(false) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    val back = remember { Animatable(1f) }      // 1 = at rest; a released drag eases back
    var dropFrom by remember { mutableStateOf(Offset.Zero) }
    val fly = remember { Animatable(0f) }
    var flyFrom by remember { mutableStateOf<Offset?>(null) }
    var lastTouch by remember { mutableLongStateOf(now) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(given) { if (given) { fly.animateTo(1f, tween(520, easing = FastOutSlowInEasing)); onGive() } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sw = constraints.maxWidth.toFloat(); val sh = constraints.maxHeight.toFloat()
        val gogo = Offset(sw * 0.25f, sh * 0.5f)
        val home = Offset(sw * 0.5f, sh * 0.78f)
        val d = LocalDensity.current
        val reach = with(d) { 70.dp.toPx() }
        fun onGogo(p: Offset) = p.x in (sw * 0.08f)..(sw * 0.42f)
        fun give(from: Offset) { if (!given) { flyFrom = from; given = true } }
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                lastTouch = now
                val onLetter = (down.position - home).getDistance() < reach
                var moved = false
                var pos = down.position
                while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) break
                    if (onLetter && !given) {
                        if ((ch.position - down.position).getDistance() > viewConfiguration.touchSlop) moved = true
                        if (moved) { dragging = true; drag = ch.position - home; ch.consume() }
                    }
                    pos = ch.position
                }
                if (given) return@awaitEachGesture
                if (moved) {
                    dragging = false
                    // Dropped on Gogo: she takes it. Anywhere else: it glides back to its place.
                    if (onGogo(pos)) give(home + drag)
                    else { dropFrom = drag; scope.launch { back.snapTo(0f); back.animateTo(1f, tween(380, easing = FastOutSlowInEasing)); drag = Offset.Zero } }
                } else if (onLetter || onGogo(pos)) give(home)
            }
        }) {
            val p = prop ?: return@Canvas
            // A soft glow pulsing around Gogo: she is where the letter goes.
            if (!given) {
                val g = 0.5f + 0.5f * sin(now / 380f)
                drawOval(Brush.radialGradient(listOf(Color(0xFFFFE6A8).copy(alpha = 0.10f + 0.12f * g), Color.Transparent),
                    gogo, sh * 0.62f), topLeft = Offset(gogo.x - sw * 0.17f, gogo.y - sh * 0.62f), size = androidx.compose.ui.geometry.Size(sw * 0.34f, sh * 1.24f))
            }
            val baseW = 96.dp.toPx()
            val h0 = baseW * p.height / p.width
            fun letterAt(c: Offset, w: Float, a: Float) {
                val h = w * p.height / p.width
                drawImage(p, IntOffset.Zero, IntSize(p.width, p.height), IntOffset((c.x - w / 2).roundToInt(), (c.y - h / 2).roundToInt()),
                    IntSize(w.roundToInt(), h.roundToInt()), alpha = a, filterQuality = FilterQuality.Medium)
            }
            val pos = when {
                given -> { val f = flyFrom ?: home; f + (gogo - f) * fly.value }
                dragging -> home + drag
                back.value < 1f -> home + dropFrom * (1f - back.value)
                else -> home
            }
            if (!given) {
                // Its own soft glow, a slow breath.
                val g = 0.5f + 0.5f * sin(now / 300f)
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE08A).copy(alpha = 0.22f + 0.25f * g), Color.Transparent), pos, baseW * 1.1f), baseW * 1.1f, pos)
                // Waiting: a faint copy slides toward Gogo to show the gesture.
                if (!dragging && now - lastTouch > 4000) {
                    val t = ((now - lastTouch - 4000) % 2400L) / 2400f
                    if (t < 0.75f) { val k = FastOutSlowInEasing.transform(t / 0.75f); letterAt(home + (gogo - home) * k, baseW * (1f - 0.25f * k), 0.35f * (1f - k)) }
                }
            }
            letterAt(pos, if (given) baseW * (1f - 0.5f * fly.value) else baseW * (if (dragging) 1.08f else 1f + 0.03f * sin(now / 300f)),
                if (given) 1f - 0.7f * fly.value else 1f)
            @Suppress("UNUSED_VARIABLE") val unused = h0
        }
        if (!given) Prompt("Please give her the letter.", Modifier.align(Alignment.TopCenter))
    }
}

/**
 * Baku's whole letter on one page. It scrolls by itself at a reading pace AND by hand (Raphael, 2026-12-27). A finger on the
 * page stops the automatic scroll at once; it carries on from where the text is 1 s after the finger lifts (Raphael). A tap before
 * the end scrolls down by most of a window, and never closes the letter. A bouncing arrow and a scrollbar show there is
 * more. Once the signature is in view: a light buzz and "Tap to continue"; taps count from half a second later ([onEnd]),
 * so a tap meant for the page as the end arrives doesn't skip ahead.
 */
@Composable
private fun LetterPage(step: PStep.Letter, pager: androidx.compose.runtime.MutableState<(() -> Unit)?>, onEnd: () -> Unit) {
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(Unit) { page = withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/letter_page.webp") }.getOrNull() } }
    val appear = remember(step) { Animatable(0f) }
    LaunchedEffect(step) { appear.animateTo(1f, tween(700)) }
    val sc = remember(step) { ScrollState(0) }
    var pressed by remember(step) { mutableStateOf(false) }
    var resumeAt by remember(step) { mutableLongStateOf(0L) }
    fun nowMs() = System.nanoTime() / 1_000_000L
    var done by remember(step) { mutableStateOf(false) }
    var textK by remember { mutableFloatStateOf(1f) }
    fun laidOut() = sc.viewportSize > 0 && sc.maxValue < Int.MAX_VALUE
    DisposableEffect(step) {
        pager.value = { if (!done && laidOut()) { resumeAt = nowMs() + 1450L; scope.launch { sc.animateScrollBy(sc.viewportSize * 0.6f, tween(450)) } } }
        onDispose { pager.value = null }
    }
    // The end counts once the signature is in view (a few px of slack for rounding).
    LaunchedEffect(step) {
        snapshotFlow { laidOut() && sc.value >= sc.maxValue - 4 }.first { it }
        done = true; buzz(ctx, 25, 70); delay(500); onEnd()
    }
    // The automatic scroll: starts 1.5 s after the page opens (time to read the first lines), about 21.6 dp a second on a
    // phone (Raphael's pace of 2026-12-20), faster in step with bigger writing on a tablet. It waits while a finger is
    // down, and until 1 s after the finger lifts or a fling or a tap's page-down ends.
    LaunchedEffect(step) {
        delay(1500)
        var last = withFrameMillis { it }
        while (!done) {
            val t = withFrameMillis { it }
            val dt = (t - last).coerceAtMost(50L); last = t
            if (sc.isScrollInProgress) resumeAt = max(resumeAt, nowMs() + 1000L)
            else if (laidOut() && !pressed && nowMs() >= resumeAt) {
                val px = with(density) { (21.6.dp * textK).toPx() } / 1000f * dt
                sc.dispatchRawDelta(px)   // no scroll lock to take, so a finger landing mid-frame never cancels this loop
            }
        }
    }
    val bounce by rememberInfiniteTransition(label = "letterArrow").animateFloat(0f, 1f, infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b")
    val p = page ?: return
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))) {
        // The Back / Log / Auto / Skip row stays on screen (bottom right, about LETTER_CTRL_W wide and LETTER_CTRL_H tall).
        // Wide phones: the page slides left until it is clear of that row. Narrower ones: the page gets a little shorter
        // and ends above the row. The prompt sits right above the row, never on the page (Raphael, build 554).
        val ratio = p.width.toFloat() / p.height
        val room = maxWidth - LETTER_CTRL_W
        val fullH = maxHeight * 0.96f
        val beside = room >= fullH * ratio + 24.dp
        val h = if (beside) fullH else minOf(fullH, maxHeight - LETTER_CTRL_H - 6.dp)
        val w = h * ratio
        val left = if (beside) (room - w) / 2 else (maxWidth - w) / 2
        val top = if (beside) (maxHeight - h) / 2 else 4.dp
        val ink = Color(0xFF3B2412)
        val padL = w * 0.13f; val padR = w * 0.11f; val padT = h * 0.17f; val padB = h * 0.1f
        // The writing grows with the page (Raphael, 2026-12-26, on his tablet: "the scrolling of dad's letter is gone"). On a
        // big screen the page is big, and at a fixed size the whole letter fitted, so there was nothing to scroll. Now the
        // letter fills the same part of the page on every screen and is read by scrolling everywhere. LETTER_REF_H is the
        // page's height on a common phone (Pixel 6, landscape); smaller pages keep the phone's size.
        val tk = max(1f, h / LETTER_REF_H)
        SideEffect { textK = tk }
        Box(Modifier.offset(x = left, y = top).width(w).height(h).graphicsLayer { alpha = appear.value }
            .pointerInput(step) { awaitPointerEventScope { while (true) {
                val e = awaitPointerEvent()
                val down = e.changes.any { it.pressed }
                if (pressed && !down) resumeAt = max(resumeAt, nowMs() + 1000L)
                pressed = down
            } } }) {
            Canvas(Modifier.fillMaxSize()) { drawImage(p, IntOffset.Zero, IntSize(p.width, p.height), IntOffset.Zero, IntSize(size.width.roundToInt(), size.height.roundToInt()), filterQuality = FilterQuality.Medium) }
            // Clear of the wheat emblem at the top and the flour smudge at the bottom. A soft fade on an edge only while
            // there is more text past it, so the first line and the signature are never faded.
            Box(Modifier.fillMaxSize().padding(start = padL, end = padR, top = padT, bottom = padB)
                .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val fTop = if (sc.value > 0) 0.1f else 0f
                    val fBot = if (laidOut() && sc.value < sc.maxValue) 0.9f else 1f
                    drawRect(Brush.verticalGradient(0f to (if (fTop > 0f) Color.Transparent else Color.Black), max(fTop, 0.001f) to Color.Black,
                        min(fBot, 0.999f) to Color.Black, 1f to (if (fBot < 1f) Color.Transparent else Color.Black)), blendMode = BlendMode.DstIn)
                }) {
                Column(Modifier.fillMaxSize().verticalScroll(sc)) {
                    Text(step.text, color = ink, fontFamily = Hand, fontSize = (17f * tk).sp, lineHeight = (23f * tk).sp)
                    step.sign?.let {
                        Spacer(Modifier.height(14.dp * tk))
                        Text(it, color = ink, fontFamily = Hand, fontSize = (26f * tk).sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.End))
                    }
                    Spacer(Modifier.height(6.dp * tk))
                }
            }
            // Scrollbar on the right margin, and a bouncing arrow under the text while there is more to read.
            Canvas(Modifier.fillMaxSize()) {
                if (!laidOut() || sc.maxValue <= 0) return@Canvas
                val x = size.width - padR.toPx() + 7.dp.toPx()
                val y0 = padT.toPx(); val y1 = size.height - padB.toPx()
                val track = y1 - y0
                val thumb = max(track * sc.viewportSize / (sc.viewportSize + sc.maxValue).toFloat(), 24.dp.toPx())
                val ty = y0 + (track - thumb) * sc.value / sc.maxValue.toFloat()
                val bw = 3.dp.toPx()
                drawLine(ink.copy(alpha = 0.15f), Offset(x, y0), Offset(x, y1), bw, androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(ink.copy(alpha = 0.55f), Offset(x, ty), Offset(x, ty + thumb), bw, androidx.compose.ui.graphics.StrokeCap.Round)
                if (!done) {
                    val cx = padL.toPx() + (size.width - padL.toPx() - padR.toPx()) / 2
                    val cy = y1 + padB.toPx() * 0.35f + 4.dp.toPx() * bounce
                    val a = 9.dp.toPx()
                    val path = androidx.compose.ui.graphics.Path().apply { moveTo(cx - a, cy - a * 0.45f); lineTo(cx, cy + a * 0.45f); lineTo(cx + a, cy - a * 0.45f) }
                    drawPath(path, ink.copy(alpha = 0.6f + 0.3f * bounce), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }
        }
        if (done) Prompt("Tap to continue", Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = LETTER_CTRL_H))
    }
}

/** The letter page's height on a Pixel 6 in landscape (411 dp tall): the size its writing (17 sp) was made for. */
private val LETTER_REF_H = 394.dp

/** The VN control row (4 buttons of 84 dp, gaps, the 40 dp gear, the 14 dp margin) and its height with the bottom margin. */
private val LETTER_CTRL_W = 440.dp
private val LETTER_CTRL_H = 58.dp

/** "What's your name?": the player types a name. The OK button sits on the frame, under the field. */
@Composable
private fun NameEntry(onName: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(300); runCatching { focus.requestFocus() } }
    fun ok() { val n = name.trim(); if (n.isNotEmpty()) onName(n.take(16)) }
    Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }, contentAlignment = Alignment.TopCenter) {
        Column(Modifier.safe().padding(top = 18.dp).width(440.dp).kitDialogBox(fill = 0.9f).padding(horizontal = 40.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Your name", color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(22))
            Spacer(Modifier.height(8.dp))
            BasicTextField(name, { name = it.replace("\n", "").take(16) }, singleLine = true,
                textStyle = TextStyle(color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 26.sp, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(Kit.Gold),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { ok() }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus).clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.35f)).padding(vertical = 8.dp))
            Spacer(Modifier.height(12.dp))
            KitButton("OK", glow = name.isNotBlank()) { ok() }
        }
    }
}

/** The VN settings (gear on the box frame): text speed, music and sound volume. Saved for every later visual-novel scene. */
@Composable
private fun VnSettings(speed: Int, music: Float, sound: Float, onSpeed: (Int) -> Unit, onMusic: (Float) -> Unit, onSound: (Float) -> Unit,
                       onClose: () -> Unit) {
    val panel = ImageBitmap.imageResource(R.drawable.kit_panel)
    var m by remember { mutableFloatStateOf(music) }
    var so by remember { mutableFloatStateOf(sound) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).pointerInput(Unit) { detectTapGestures { onClose() } }.safe(),
        contentAlignment = Alignment.Center) {
        Box(Modifier.width(460.dp.coerceAtMost(maxWidth - 24.dp)).pointerInput(Unit) { detectTapGestures { } }) {
            Column(Modifier.fillMaxWidth().drawBehind {
                drawSliced(panel, intArrayOf(40, 532), 1, intArrayOf(40, 213), 1, (size.height / panel.height).coerceIn(0.4f, 0.8f))
            }.padding(start = 34.dp, end = 34.dp, top = 22.dp, bottom = 24.dp)) {
                Text("Settings", color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(24),
                    modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(10.dp))
                Text("Text speed", color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(19))
                Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
                    listOf("Slow", "Normal", "Fast").forEachIndexed { i, label ->
                        val on = i == speed
                        Box(Modifier.weight(1f).padding(horizontal = 4.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (on) Kit.Gold else Color.Black.copy(alpha = 0.3f))
                            .pointerInput(i) { detectTapGestures { onSpeed(i); Sfx.play(R.raw.sfx_click, 0.5f) } }.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center) {
                            Text(label, color = if (on) Kit.Plum else Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
                        }
                    }
                }
                Text("Music", color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(19))
                androidx.compose.material3.Slider(m, { m = it; onMusic(it) }, colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = Kit.Gold, activeTrackColor = Kit.Gold, inactiveTrackColor = Kit.Cream.copy(alpha = 0.25f)))
                Text("Sound", color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(19))
                androidx.compose.material3.Slider(so, { so = it; onSound(it) }, colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = Kit.Gold, activeTrackColor = Kit.Gold, inactiveTrackColor = Kit.Cream.copy(alpha = 0.25f)))
            }
            KitImageButton(R.drawable.kit_btn_close, "Close", 42.dp, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-8).dp)) { onClose() }
        }
    }
}


/** A long answer on two lines: cut after a sentence (or else a comma) that ends near the middle, or else at the space closest to it.
 *  A "..." in the middle of a sentence is no place to cut. */
private fun twoLines(text: String): String {
    fun pull(i: Int) = when { text[i - 1] in ".!?" && text.getOrNull(i + 1)?.isUpperCase() == true -> 36; text[i - 1] == ',' -> 20; else -> 0 }
    val at = text.indices.filter { it > 0 && text[it] == ' ' }.minByOrNull { abs(2 * it - text.length) - pull(it) } ?: return text
    return text.substring(0, at) + "\n" + text.substring(at + 1)
}

/** The player's answers, stacked in the middle of the screen (the VN standard), each a kit bar that lights under the finger. [quiet]: whispered. */
@Composable
private fun ChoiceBars(options: List<String>, quiet: Boolean, onPick: (Int) -> Unit) {
    val big = if (quiet) 16 else 20
    val dark = ImageBitmap.imageResource(R.drawable.kit_bar_dark2)
    val lit = ImageBitmap.imageResource(R.drawable.kit_bar_lit)
    val inA = remember { Animatable(0f) }
    LaunchedEffect(Unit) { inA.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
    var picked by remember { mutableIntStateOf(-1) }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f * inA.value)), contentAlignment = Alignment.Center) {
        // One line, in a bar as high as the art. A long answer shrinks its text a little; if that is not enough, it takes two lines in a
        // higher bar, whose ends grow with it.
        Column(Modifier.widthIn(max = 820.dp).fillMaxWidth(0.86f).graphicsLayer { alpha = inA.value; translationY = (1f - inA.value) * 24.dp.toPx() },
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            options.forEachIndexed { k, text ->
                val src = remember { MutableInteractionSource() }
                val pressed by src.collectIsPressedAsState()
                val on = pressed || picked == k
                var size by remember(text) { mutableIntStateOf(big) }
                var two by remember(text) { mutableStateOf(false) }
                val grow = if (two) 1.4f else 1f
                Box(Modifier.fillMaxWidth().height(56.dp * grow).drawBehind { drawBar(if (on) lit else dark) }
                    .clickable(interactionSource = src, indication = null) { if (picked < 0) { picked = k; onPick(k) } }
                    .padding(start = 60.dp * grow, end = 54.dp * grow), contentAlignment = Alignment.Center) {
                    Text(if (two) twoLines(text) else text, color = if (on) Kit.Plum else Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                        fontSize = tsp(size), lineHeight = tsp(size + 3), maxLines = if (two) 2 else 1, softWrap = false, textAlign = TextAlign.Center,
                        onTextLayout = {
                            if (it.hasVisualOverflow) { if (!two && size <= big - 3 && options.size <= 3) { two = true; size = big } else if (size > big - 6) size-- }
                        })
                }
            }
        }
    }
}
