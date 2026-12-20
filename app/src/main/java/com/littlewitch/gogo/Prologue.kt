package com.littlewitch.gogo

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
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
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** Where the prologue stands between launches: its save point, and whether it is over. */
object Prologue {
    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("gogo_prologue", Context.MODE_PRIVATE)

    /** It plays once, on a fresh save (first launch or Start over), before the first-gameplay tutorial. */
    fun needed(ctx: Context): Boolean = !prefs(ctx).getBoolean("done", false) && Save(ctx).tutorial == Tutorial.INTRO

    fun at(ctx: Context): Int = prefs(ctx).getInt("at", 0)
    fun saveAt(ctx: Context, i: Int) = prefs(ctx).edit().putInt("at", i).apply()

    /** The grey-bakery flash plays once only, even if the prologue resumes before it. */
    fun flashed(ctx: Context) = prefs(ctx).getBoolean("flashed", false)
    fun markFlashed(ctx: Context) = prefs(ctx).edit().putBoolean("flashed", true).apply()

    fun finish(ctx: Context) {
        prefs(ctx).edit().putBoolean("done", true).putInt("at", 0).apply()
        // The old "intro" talk is replaced by the prologue: the tutorial goes straight to its first Study.
        val s = Save(ctx)
        if (s.tutorial == Tutorial.INTRO) s.tutorial = Tutorial.STUDY
    }

    /** The furthest line ever read, kept through Start over: Skip only skips lines already read (VN standard). */
    private fun readPrefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("gogo_prologue_read", Context.MODE_PRIVATE)
    fun maxRead(ctx: Context) = readPrefs(ctx).getInt("max", -1)
    fun markRead(ctx: Context, i: Int) { if (i > maxRead(ctx)) readPrefs(ctx).edit().putInt("max", i).apply() }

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
    fun choice(ctx: Context, id: String) = prefs(ctx).getInt("choice_$id", -1)
    fun setChoice(ctx: Context, id: String, v: Int) = prefs(ctx).edit().putInt("choice_$id", v).apply()

    /** A step as it plays: an [PStep.If] becomes its line or nothing. */
    fun resolve(ctx: Context, s: PStep): PStep = if (s is PStep.If) { if (choice(ctx, s.id) == s.option) s.step else PStep.Wait(0) } else s
}

/** Baku's handwriting for the letter (Kalam, SIL Open Font License). */
private val Hand = FontFamily(Font(R.font.kalam_regular, FontWeight.Normal), Font(R.font.kalam_bold, FontWeight.Bold))

private val ProTurquoise = Color(0xFF7FF5E0)

/** The portraits that breathe (Raphael: "don't do it on all portraits"). */
private val LIVING = setOf("gogo_11", "gogo_12", "gogo_13", "gogo_27", "gogo_25", "gogo_01")

// ------------------------------------------------------------------------------------------------ Audio

/**
 * Music and ambience for the prologue: one MediaPlayer per key, faded in and out; a new sound on a key crossfades.
 * Short effects go through a SoundPool.
 */
private class ProAudio(private val ctx: Context, private val scope: CoroutineScope) {
    private class Track(val res: Int, val mp: MediaPlayer) { var vol = 0f; var job: Job? = null }
    private val tracks = HashMap<String, Track>()
    private val all = ArrayList<MediaPlayer>()
    private var paused = false
    private var n = 0
    private val pool = SoundPool.Builder().setMaxStreams(6).setAudioAttributes(AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val ids = HashMap<Int, Int>()
    /** Master volumes from the VN settings: the "music" key follows [musicK], everything else [soundK]. */
    var musicK = 1f
    var soundK = 1f
    private fun k(key: String) = if (key == "music") musicK else soundK
    private val keyOf = HashMap<Track, String>()

    /** Re-applies the master volumes to everything playing (a settings slider moved). */
    fun refresh() { tracks.forEach { (key, t) -> runCatching { t.mp.setVolume(t.vol * k(key), t.vol * k(key)) } } }

    init {
        listOf(R.raw.pro_sfx_stairs, R.raw.pro_sfx_door, R.raw.pro_sfx_shutter, R.raw.pro_sfx_paper_grab,
            R.raw.pro_sfx_page, R.raw.pro_sfx_glass, R.raw.pro_sfx_breath, R.raw.pro_sfx_buzz_a, R.raw.pro_sfx_buzz_b, R.raw.pro_sfx_whoosh)
            .forEach { ids[it] = pool.load(ctx.applicationContext, it, 1) }
    }

    fun sfx(res: Int, vol: Float = 0.8f) {
        val id = ids[res]
        if (id == null) { Sfx.play(res, vol); return }
        pool.play(id, vol * soundK, vol * soundK, 1, 0, 1f)
    }

    /** Sets [key] to [res] at [vol] over [fadeMs]; null fades it out. */
    fun set(key: String, res: Int?, vol: Float = 0.6f, fadeMs: Int = 1200, loop: Boolean = true, anyStart: Boolean = false) {
        val t = tracks[key]
        if (res == null) { if (t != null) { tracks.remove(key); ramp(t, 0f, fadeMs, release = true) }; return }
        if (t != null && t.res == res) { ramp(t, vol, fadeMs); return }
        if (t != null) ramp(t, 0f, fadeMs, release = true)
        val mp = runCatching { MediaPlayer.create(ctx, res) }.getOrNull() ?: return
        all += mp
        mp.isLooping = loop
        mp.setVolume(0f, 0f)
        if (anyStart) runCatching { mp.seekTo((Math.random() * mp.duration).toInt()) }
        if (!paused) mp.start()
        val nt = Track(res, mp)
        tracks[key] = nt
        keyOf[nt] = key
        if (!loop) mp.setOnCompletionListener { if (tracks[key] === nt) tracks.remove(key); release(mp) }
        ramp(nt, vol, fadeMs)
    }

    /** A long one-shot sound on its own key. */
    fun once(res: Int, vol: Float) = set("once${n++}", res, vol, 60, loop = false)

    /** Every key that is playing now (rollback stops the loops the earlier line didn't have). */
    fun keys(): Set<String> = tracks.keys.toSet()

    /** Sets a key's volume at once, with no ramp (the eruption's crescendo drives it every frame). */
    fun now(key: String, vol: Float) {
        val t = tracks[key] ?: return
        t.job?.cancel(); t.vol = vol
        val kk = k(key)
        runCatching { t.mp.setVolume(vol * kk, vol * kk) }
    }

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
                val kk = k(keyOf[t] ?: "")
                runCatching { t.mp.setVolume(t.vol * kk, t.vol * kk) }
            }
            if (release) { release(t.mp); keyOf.remove(t) }
        }
    }

    private fun release(mp: MediaPlayer) { runCatching { mp.stop() }; runCatching { mp.release() }; all.remove(mp) }

    /** Everything stops at once (the cut to black). */
    fun silence() {
        tracks.values.forEach { it.job?.cancel() }
        tracks.clear()
        all.toList().forEach { release(it) }
        pool.autoPause()
    }

    fun pause() { paused = true; all.forEach { runCatching { if (it.isPlaying) it.pause() } }; pool.autoPause() }
    fun resume() { paused = false; tracks.values.forEach { runCatching { it.mp.start() } }; pool.autoResume() }

    fun release() { silence(); pool.release() }
}

/** A stronger buzz than a UI haptic, for the eruption ([amp] 1..255). Needs the VIBRATE permission (no prompt). */
private fun buzz(ctx: Context, ms: Long, amp: Int) {
    runCatching {
        val v: Vibrator = if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(VibratorManager::class.java).defaultVibrator
        else ctx.getSystemService(Vibrator::class.java)
        v.vibrate(VibrationEffect.createOneShot(ms, if (v.hasAmplitudeControl()) amp.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE))
    }
}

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

private fun filterFor(drain: Float, darken: Float): ColorFilter? {
    if (drain <= 0.001f && darken <= 0.001f) return null
    val m = ColorMatrix().apply { setToSaturation(1f - drain) }
    if (darken > 0.001f) { val s = 1f - darken; m.timesAssign(ColorMatrix().apply { setToScale(s, s, s, 1f) }) }
    return ColorFilter.colorMatrix(m)
}

/** "Text *in italics*": the plain text and its italic ranges. */
/** A styled run of a line: *italic*, or _emphasis_ (italic in turquoise, the word a line leans on, Raphael 2026-12-18). */
private class Span(val range: IntRange, val emph: Boolean)

private fun parseItalics(s: String): Pair<String, List<Span>> {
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

private fun typed(plain: String, spans: List<Span>, shown: Int): AnnotatedString = buildAnnotatedString {
    append(plain)
    spans.forEach {
        addStyle(if (it.emph) SpanStyle(fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, color = ProTurquoise)
            else SpanStyle(fontStyle = FontStyle.Italic), it.range.first, it.range.last + 1)
    }
    if (shown < plain.length) addStyle(SpanStyle(color = Color.Transparent), shown, plain.length)
}

// ------------------------------------------------------------------------------------------------ Screen

/**
 * The prologue, over the game, after the title screen. It walks [PrologueScript.steps]; the player taps through the
 * lines (Auto / Skip / Log on the box frame, long press hides the box) and acts at the rune circle, the grey-bakery
 * search, the letter hand-over and the name. [onDone] runs once the real Atelier fades into the game.
 */
@Composable
fun PrologueScreen(foreground: Boolean, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val script = PrologueScript.steps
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
    var left by remember { mutableStateOf<String?>(null) }
    var right by remember { mutableStateOf<String?>(null) }
    val leftIn = remember { Animatable(0f) }
    val rightIn = remember { Animatable(0f) }
    val leftX = remember { Animatable(0f) }  // Gogo running off (screen widths)
    var speaker by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }
    var flashA by remember { mutableFloatStateOf(0f) }
    var flashing by remember { mutableStateOf(false) }
    var glitch by remember { mutableIntStateOf(0) }
    var glitchSoft by remember { mutableStateOf(false) }  // the opening cinematic: tears in the close-up itself, gentler  // > 0: the screen "goes wrong" this frame (the number seeds the tears)  // the grey flash is playing: no tap or Auto moves on until it ends
    var grey by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var glass by remember { mutableStateOf<ImageBitmap?>(null) }
    var black by remember { mutableFloatStateOf(0f) }
    val pan = remember { Animatable(0f) }
    var panning by remember { mutableStateOf(false) }
    var fadeOut by remember { mutableFloatStateOf(0f) }
    var now by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { val t0 = withFrameMillis { it }; while (true) withFrameMillis { now = it - t0 } }

    // ---- Script state.
    var stop by remember { mutableStateOf<PStep?>(null) }
    val go = remember { Channel<Unit>(Channel.CONFLATED) }
    var skipping by remember { mutableStateOf(false) }
    var auto by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    var hidden by remember { mutableStateOf(false) }
    val log = remember { mutableStateListOf<Pair<Boolean, String>>() }
    var runeGame by remember { mutableStateOf(false) }
    var stepAt by remember { mutableIntStateOf(0) }
    var readMax by remember { mutableIntStateOf(Prologue.maxRead(ctx)) }
    /** Rollback: the runner restarts at [jumpTo] when [runKey] changes. */
    var runKey by remember { mutableIntStateOf(0) }
    var jumpTo by remember { mutableIntStateOf(-1) }
    var showSettings by remember { mutableStateOf(false) }
    var speed by remember { mutableIntStateOf(Prologue.speed(ctx)) }
    LaunchedEffect(Unit) { audio.musicK = Prologue.music(ctx); audio.soundK = Prologue.sound(ctx) }
    var card by remember { mutableStateOf<String?>(null) }
    val cardA = remember { Animatable(0f) }

    /** {name} = the name the player typed; with no name, ", {name}" simply drops out ("Welcome to Nohan!"). */
    fun withName(text: String): String {
        if (!text.contains("{name}")) return text
        val n = Save(ctx).playerName.trim()
        return if (n.isEmpty()) text.replace(", {name}", "").replace("{name}", "") else text.replace("{name}", n)
    }
    fun loadFace(name: String?) {
        if (name == null || faces.containsKey(name)) return
        scope.launch { withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/$name.webp") }.getOrNull() }?.let { faces[name] = it } }
    }
    suspend fun setBg(s: PStep.Bg, instant: Boolean) {
        val imgs = loadBg(ctx, s.name)
        if (instant || s.fadeMs == 0) {
            prevBg = emptyList(); bg = imgs; bgName = s.name; bgStyle = s; bgIn.snapTo(1f); dim.snapTo(s.dim)
        } else {
            prevBg = bg; prevName = bgName; bg = imgs; bgName = s.name; bgStyle = s
            bgIn.snapTo(0f)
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

    /** The one-off grey-bakery flash under "I'm going, I'm gooone!" (0.3 s full, 0.5 s fade, wind, fire and oven cut). */
    suspend fun flash() {
        if (Prologue.flashed(ctx)) return
        Prologue.markFlashed(ctx)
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
        loadFace("gogo_08")  // ready for the hard cut onto her first line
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
        val start = (if (jumpTo >= 0) jumpTo else Prologue.at(ctx)).coerceIn(0, script.lastIndex)
        val rollback = jumpTo >= 0
        jumpTo = -1
        stop = null; skipping = false; glass = null; flashA = 0f; panning = false; black = 0f
        // Rebuild the picture and the sound from every state step before [start] (resume, or a rollback).
        var music: PStep.Music? = null
        val loops = LinkedHashMap<String, PStep.Loop>()
        var lastBg: PStep.Bg? = null
        var l: String? = null; var r: String? = null; var dr = 0f; var exited = false
        for (j in 0 until start) {
            when (val s = Prologue.resolve(ctx, script[j])) {
                is PStep.Bg -> { lastBg = s; exited = false }
                is PStep.Music -> music = s
                is PStep.Loop -> loops[s.key] = s
                is PStep.Stage -> { l = s.left; r = s.right }
                is PStep.Drain -> dr = s.to
                is PStep.Say -> if (s.face != null) { if (s.who == "Gogo") l = s.face else r = s.face }
                is PStep.Exit -> { l = null; exited = true }
                is PStep.Breakdown -> { l = null; r = null; dr = 0f }
                else -> {}
            }
        }
        if (start > 0) {
            drain.snapTo(dr)
            val lb = lastBg
            if (lb != null) { setBg(lb, true); if (exited) dim.snapTo(0f) }
            setSlot(true, l, true); setSlot(false, r, true)
            val m = music
            if (m?.res != null) audio.set("music", m.res, m.vol, if (rollback) 400 else 1500) else audio.set("music", null, fadeMs = 400)
            val want = loops.values.filter { it.res != null }.associateBy { it.key }
            audio.keys().filter { it != "music" && !it.startsWith("once") && it !in want }.forEach { audio.set(it, null, fadeMs = 400) }
            want.values.forEach { lp -> audio.set(lp.key, lp.res, lp.vol, if (rollback) 400 else 1500) }
        }
        var i = start
        while (i < script.size) {
            stepAt = i
            when (val s = Prologue.resolve(ctx, script[i])) {
                is PStep.Bg -> setBg(s, skipping)
                is PStep.Music -> audio.set("music", s.res, s.vol, if (skipping) 300 else s.fadeMs)
                is PStep.Loop -> audio.set(s.key, s.res, s.vol, if (skipping) 300 else s.fadeMs)
                is PStep.Stage -> { setSlot(true, s.left, skipping); setSlot(false, s.right, skipping) }
                is PStep.Drain -> if (skipping) drain.snapTo(s.to) else scope.launch { drain.animateTo(s.to, tween(s.ms)) }
                is PStep.Sfx -> if (!skipping) audio.sfx(s.res, s.vol)
                is PStep.Sound -> if (!skipping) audio.once(s.res, s.vol)
                is PStep.Wait -> if (!skipping) delay(s.ms)
                is PStep.Cinematic -> if (skipping) audio.set("music", null, fadeMs = 300) else cinematic()
                is PStep.FadeIn -> if (skipping) black = 0f else {
                    val steps = max(1, s.ms / 30)
                    for (k in 1..steps) { delay(30); black = 1f - k / steps.toFloat() }
                    black = 0f
                }
                is PStep.Card -> if (!skipping) {
                    card = s.text
                    Sfx.play(R.raw.sfx_whoosh, 0.35f * audio.soundK)
                    cardA.snapTo(0f); cardA.animateTo(1f, tween(700)); delay(1700); cardA.animateTo(0f, tween(700)); card = null
                }
                is PStep.Exit -> if (skipping) { setSlot(true, null, true); dim.snapTo(0f) } else exitAndShutters()
                is PStep.Breakdown -> { skipping = false; Prologue.saveAt(ctx, i); breakdown() }
                is PStep.Say -> {
                    if (s.face != null) setSlot(s.who == "Gogo", s.face, skipping)
                    speaker = s.who
                    if (skipping && i > readMax) skipping = false  // Skip never passes a line not read yet
                    if (skipping) log.add(false to parseItalics(withName(s.text)).first)
                    else {
                        Prologue.markRead(ctx, i); if (i > readMax) readMax = i
                        Prologue.saveAt(ctx, i)
                        drainTaps()
                        stop = s
                        if (s.loud) {
                            shakeNow(with(density) { 9.dp.toPx() }, 450); buzz(ctx, 90, 220)
                        }
                        if (s.flash) scope.launch { flash() }
                        go.receive()
                        stop = null
                    }
                }
                is PStep.Letter -> {
                    speaker = null
                    if (skipping && i > readMax) skipping = false
                    if (skipping) log.add(false to s.text)
                    else { Prologue.markRead(ctx, i); if (i > readMax) readMax = i; Prologue.saveAt(ctx, i); drainTaps(); stop = s; audio.sfx(R.raw.pro_sfx_page, 0.6f); go.receive(); stop = null }
                }
                is PStep.Runes, is PStep.Search, is PStep.Give, is PStep.Name, is PStep.Choice, is PStep.Circle -> {
                    skipping = false; speaker = null
                    Prologue.saveAt(ctx, i); drainTaps(); stop = s; go.receive(); stop = null
                }
                is PStep.If -> {}  // already resolved above
            }
            i++
        }
        // Into the game: the real Atelier fades into the game's own dusty Atelier.
        stop = null; speaker = null
        audio.set("music", null, fadeMs = 1400); audio.set("wind", null, fadeMs = 1400)
        for (k in 1..30) { delay(40); fadeOut = k / 30f }
        Prologue.finish(ctx)
        onDone()
    }
    fun advance() { go.trySend(Unit) }
    /** The line to go back to: the read line before this one, never across a player action, the shutters or the eruption. */
    fun backTarget(): Int {
        var j = stepAt - 1
        while (j >= 0) {
            when (Prologue.resolve(ctx, script[j])) {
                is PStep.Say, is PStep.Letter -> return j
                is PStep.Runes, is PStep.Search, is PStep.Give, is PStep.Name, is PStep.Choice, is PStep.Exit, is PStep.Breakdown, is PStep.Cinematic, is PStep.Circle -> return -1
                else -> j--
            }
        }
        return -1
    }
    fun back() {
        val j = backTarget()
        if (j < 0 || !(stop is PStep.Say || stop is PStep.Letter)) return
        auto = false
        if (log.isNotEmpty()) log.removeAt(log.lastIndex)
        Sfx.play(R.raw.sfx_page2, 0.4f * audio.soundK)
        jumpTo = j; runKey++
    }
    fun skip() { skipping = true; auto = false; advance() }

    // ---- Drawing.
    val textBox = stop is PStep.Say
    val curSay = stop as? PStep.Say
    val sayParsed = remember(curSay) { curSay?.let { parseItalics(withName(it.text)) } }
    var shown by remember(curSay) { mutableIntStateOf(0) }
    val full = sayParsed == null || shown >= sayParsed.first.length
    LaunchedEffect(curSay) {
        val p = sayParsed ?: return@LaunchedEffect
        if (curSay?.loud == true) { shown = p.first.length; return@LaunchedEffect }
        val ms = when (speed) { 0 -> 48L; 2 -> 12L; else -> 28L }
        // Raphael's pencil scratch while the text writes itself: higher and quicker for Gogo, lower for the others.
        val blip = when (curSay?.who) { null -> R.raw.pro_blip_narr; "Gogo" -> R.raw.pro_blip_gogo; else -> R.raw.pro_blip_other }
        if (!skipping) audio.set("blip", blip, 0.21f, 60, anyStart = true)
        try {
            while (shown < p.first.length) {
                // A short breath before an emphasised word.
                if (p.second.any { it.emph && it.range.first == shown }) delay(450)
                delay(ms); shown++
            }
        }
        finally { audio.set("blip", null, 0f, 90) }
    }
    fun tapLine() {
        val p = sayParsed ?: return
        if (flashing) return
        if (!full) { shown = p.first.length; return }
        log.add(false to p.first)
        Sfx.play(if (stepAt % 2 == 0) R.raw.sfx_page1 else R.raw.sfx_page2, 0.4f)
        advance()
    }
    val curLetter = stop as? PStep.Letter
    var lastSay by remember { mutableStateOf<PStep.Say?>(null) }
    if (curSay != null) SideEffect { lastSay = curSay }
    // Under the choice bars the last line stays visible, dimmed (Raphael 2026-12-18).
    val dSay = curSay ?: (if (stop is PStep.Choice) lastSay else null)
    val dParsed = if (curSay != null) sayParsed else remember(dSay) { dSay?.let { parseItalics(withName(it.text)) } }
    var letterReady by remember(curLetter) { mutableStateOf(false) }
    fun tapLetter() { if (!letterReady) return; curLetter?.let { log.add(false to (it.text + (it.sign?.let { sg -> "\n\n$sg" } ?: ""))) }; advance() }
    LaunchedEffect(auto, full, curSay, curLetter, showLog, flashing) {
        if (!auto || showLog || flashing) return@LaunchedEffect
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
    val shakeOff = if (shake.value > 0.5f) Offset((rnd.nextFloat() - 0.5f) * 2f * shake.value, (rnd.nextFloat() - 0.5f) * 2f * shake.value) else Offset.Zero

    Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - fadeOut }.background(Color.Black)
        .pointerInput(Unit) { detectTapGestures(onLongPress = { if (stop is PStep.Say || stop is PStep.Letter) hidden = true }, onTap = { tapNow.value() }) }
        .pointerInput(Unit) {
            // Swipe right: back one line (the VN rollback gesture).
            var dx = 0f
            detectHorizontalDragGestures(onDragStart = { dx = 0f },
                onDragEnd = { if (dx > 90.dp.toPx()) backNow.value() }) { _, d: Float -> dx += d }
        }) {
        // Background, stage and effects.
        Canvas(Modifier.fillMaxSize().graphicsLayer { translationX = shakeOff.x; translationY = shakeOff.y; scaleX = 1.02f; scaleY = 1.02f }) {
            @Suppress("UNUSED_VARIABLE") val tick = now
            val filter = filterFor(drain.value, dim.value)
            fun solid(name: String, a: Float) { if (name == "white") drawRect(Color.White, alpha = a) }
            if (prevBg.isNotEmpty()) drawCover(prevBg, 1f, filterFor(drain.value, if (prevName == "bg_bakery") dim.value else 0f)) else solid(prevName, 1f)
            if (bg.isNotEmpty()) drawCover(bg, bgIn.value, filter, zoom = if (panning) 1.06f + 0.04f * pan.value else 1f, panY = if (panning) pan.value else 0.5f)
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
            // The stage: Gogo on the left, the other speaker on the right; whoever is not speaking is a little darker.
            fun slot(name: String?, inA: Float, cx: Float, dimmed: Boolean, dx: Float) {
                val f = name?.let { faces[it] } ?: return
                if (inA <= 0f) return
                val whole = name == "gogo_24" || name == "gogo_08" || name == "gogo_09" || name == "gogo_26" || name == "gogo_27"
                val hFrac = when (name) { "gogo_24" -> 0.98f; "gogo_08" -> 0.76f; "gogo_09" -> 1.08f; else -> 1.55f }
                val h = size.height * hFrac
                val w = f.width * h / f.height
                val x = cx * size.width - w / 2f + dx * size.width + (1f - inA) * 30.dp.toPx() * (if (cx < 0.5f) -1f else 1f)
                val y = if (whole && name != "gogo_26" && name != "gogo_27") size.height - h * (if (name == "gogo_24") 0.98f else 0.92f) else size.height * 0.04f
                // Living portraits on a few standing Gogo poses only: a slow breath and a faint sway (no blink: that needs
                // closed-eye art).
                val alive = name in LIVING
                val breath = if (alive) 1f + 0.006f * sin(now / 700f) else 1f
                val sway = if (name == "gogo_31") sin(now / 1100f) * 5.dp.toPx() else if (alive) sin(now / 1900f) * 1.5.dp.toPx() else 0f
                val softEdge = name == "gogo_08"
                withTransform({ scale(1f, breath, Offset(x + w / 2f, y + h)); translate(sway, 0f) }) {
                    if (softEdge) drawContext.canvas.saveLayer(androidx.compose.ui.geometry.Rect(x, y, x + w, y + h), androidx.compose.ui.graphics.Paint())
                    drawImage(f, IntOffset.Zero, IntSize(f.width, f.height), IntOffset(x.roundToInt(), y.roundToInt()), IntSize(w.roundToInt(), h.roundToInt()),
                        alpha = inA.coerceIn(0f, 1f), colorFilter = filterFor(drain.value, if (dimmed) 0.4f else 0f), filterQuality = FilterQuality.Medium)
                    if (softEdge) {
                        // The painting was cropped with a hard left and right edges: fade both out.
                        drawRect(Brush.horizontalGradient(0f to Color.Transparent, 0.2f to Color.Black, 0.8f to Color.Black, 1f to Color.Transparent, startX = x, endX = x + w), Offset(x, y), Size(w, h), blendMode = BlendMode.DstIn)
                        drawContext.canvas.restore()
                    }
                }
            }
            val gogoTalks = speaker == "Gogo"
            val otherTalks = speaker != null && speaker != "Gogo"
            slot(right, rightIn.value, 0.76f, gogoTalks, 0f)
            slot(left, leftIn.value, 0.25f, otherTalks, leftX.value)
            glass?.let { drawCover(listOf(it)) }
            if (black > 0f) drawRect(Color.Black, alpha = black)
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
            else -> {}
        }
        if (curLetter != null && !hidden) LetterPage(curLetter) { letterReady = true }

        // The VN box: name plate on the top edge, Auto / Skip / Log on the frame.
        if ((textBox || curLetter != null || stop is PStep.Choice) && !hidden) {
            Column(Modifier.align(Alignment.BottomEnd).graphicsLayer { alpha = if (stop is PStep.Choice) 0.7f else 1f }.safe().padding(start = 18.dp, end = 14.dp, bottom = 10.dp).widthIn(max = 640.dp).fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.Bottom) {
                    if (dSay?.who != null) KitNamePlate(dSay.who, Modifier.padding(start = 6.dp).offset(y = 10.dp))
                    Spacer(Modifier.weight(1f))
                    // Raphael (2026-12-18): one size, grouped. History (Back, Log), then playback (Auto, Skip), then the gear.
                    if (stop !is PStep.Choice) {
                    val bw = 84.dp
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
                            Text(typed(dParsed.first, dParsed.second, if (curSay != null) shown else dParsed.first.length), color = if (dSay.thought) Color(0xFFD9C8F2) else Kit.Cream, fontFamily = Cormorant,
                                fontWeight = if (dSay.loud) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = tsp(if (dSay.loud) 30 else 22), lineHeight = tsp(if (dSay.loud) 34 else 27),
                                // Narration and Gogo's thoughts are in italics; spoken lines are upright.
                                fontStyle = if (dSay.who == null || dSay.thought) FontStyle.Italic else FontStyle.Normal,
                                modifier = Modifier.padding(end = 22.dp))
                            if (full && curSay != null) KitNextArrow(Modifier.align(Alignment.BottomEnd).offset(y = 2.dp))
                        }
                    }
                }
            }
        }
        // HARD RULE (Raphael 2026-12-20): answer bars are drawn LAST, above every other layer (portraits, dialogue box, buttons),
        // and must always be fully visible and tappable. The previous dialogue box stays under them at 70% opacity.
        // Applies to every choice screen in the game, now and later.
        (stop as? PStep.Choice)?.let { c ->
            ChoiceBars(c.options) { k ->
                Prologue.setChoice(ctx, c.id, k)
                log.add(true to c.options[k])
                Sfx.play(R.raw.sfx_page1, 0.5f * audio.soundK); view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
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
        if (showSettings) VnSettings(speed, audio.musicK, audio.soundK,
            onSpeed = { speed = it; Prologue.setSpeed(ctx, it) },
            onMusic = { audio.musicK = it; audio.refresh(); Music.setMaster(ctx, it) },
            onSound = { audio.soundK = it; audio.refresh(); Prologue.setSound(ctx, it) }) { showSettings = false }
        if (runeGame) CirclePuzzle("observatory", onClose = { runeGame = false }) {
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
    // A glint that passes over the eye now and then.
    val g = ((now % 3200L) / 3200f)
    if (g < 0.35f) {
        val ga = sin(g / 0.35f * PI.toFloat())
        val gc = Offset(c.x + (g / 0.35f - 0.5f) * r * 1.2f, c.y - r * 0.35f); val gr = r * 0.28f
        drawLine(Color.White.copy(alpha = ga), Offset(gc.x - gr, gc.y), Offset(gc.x + gr, gc.y), 2.5f)
        drawLine(Color.White.copy(alpha = ga), Offset(gc.x, gc.y - gr), Offset(gc.x, gc.y + gr), 2.5f)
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
        Prompt("Connect the stars to wake the circle! Drag from star to star along the faint lines!",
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
        if (!given) Prompt("Give her the letter.", Modifier.align(Alignment.TopCenter))
    }
}

/** Baku's whole letter on one page: the text scrolls up once, credits style, at a reading pace. Holding a finger pauses it. */
@Composable
private fun LetterPage(step: PStep.Letter, onEnd: () -> Unit) {
    val ctx = LocalContext.current
    val density = LocalDensity.current
    var page by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(Unit) { page = withContext(Dispatchers.IO) { runCatching { loadAssetBitmap(ctx, "prologue/letter_page.webp") }.getOrNull() } }
    val appear = remember(step) { Animatable(0f) }
    LaunchedEffect(step) { appear.animateTo(1f, tween(700)) }
    var viewH by remember(step) { mutableFloatStateOf(0f) }
    var contentH by remember(step) { mutableFloatStateOf(0f) }
    var held by remember(step) { mutableStateOf(false) }
    var done by remember(step) { mutableStateOf(false) }
    // Start just below the window, end with the signature resting near the bottom (or centred if it all fits).
    val startY = viewH
    val endY = min(0f, viewH * 0.9f - contentH)
    var pos by remember(step) { mutableFloatStateOf(Float.NaN) }
    LaunchedEffect(step, viewH > 0f && contentH > 0f) {
        if (viewH <= 0f || contentH <= 0f) return@LaunchedEffect
        pos = startY
        val speed = with(density) { 21.6.dp.toPx() } / 1000f   // px per ms: about 21.6 dp a second (40% slower than 36, Raphael 2026-12-20)
        var last = withFrameMillis { it }
        while (pos > endY) {
            val t = withFrameMillis { it }
            if (!held) pos = (pos - (t - last) * speed).coerceAtLeast(endY)
            last = t
        }
        done = true; onEnd()
    }
    val p = page ?: return
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
        val h = maxHeight * 0.96f
        val w = h * (p.width.toFloat() / p.height)
        Box(Modifier.width(w).height(h)) {
            Canvas(Modifier.fillMaxSize()) { drawImage(p, IntOffset.Zero, IntSize(p.width, p.height), IntOffset.Zero, IntSize(size.width.roundToInt(), size.height.roundToInt()), filterQuality = FilterQuality.Medium) }
            // Clear of the wheat emblem at the top and the flour smudge at the bottom; soft fades on both edges.
            Box(Modifier.fillMaxSize().padding(start = w * 0.13f, end = w * 0.11f, top = h * 0.17f, bottom = h * 0.1f)
                .onSizeChanged { viewH = it.height.toFloat() }
                .pointerInput(step) { awaitPointerEventScope { while (true) { val e = awaitPointerEvent(); held = e.changes.any { it.pressed } } } }
                .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.1f to Color.Black, 0.9f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
                }) {
                Column(Modifier.fillMaxWidth().wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .onSizeChanged { contentH = it.height.toFloat() }
                    .graphicsLayer { alpha = if (pos.isNaN()) 0f else appear.value; translationY = if (pos.isNaN()) 0f else pos }) {
                    Text(step.text, color = Color(0xFF3B2412), fontFamily = Hand, fontSize = 17.sp, lineHeight = 23.sp)
                    step.sign?.let {
                        Spacer(Modifier.height(14.dp))
                        Text(it, color = Color(0xFF3B2412), fontFamily = Hand, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.End))
                    }
                }
            }
        }
        if (done) Prompt("Tap to continue", Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
    }
}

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


/** The player's answers, stacked in the middle of the screen (the VN standard), each a kit bar that lights under the finger. */
@Composable
private fun ChoiceBars(options: List<String>, onPick: (Int) -> Unit) {
    val dark = ImageBitmap.imageResource(R.drawable.kit_bar_dark2)
    val lit = ImageBitmap.imageResource(R.drawable.kit_bar_lit)
    val inA = remember { Animatable(0f) }
    LaunchedEffect(Unit) { inA.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
    var picked by remember { mutableIntStateOf(-1) }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f * inA.value)), contentAlignment = Alignment.Center) {
        // The bars keep the art's own height (one line): a taller bar breaks its slices. Long answers shrink their text instead.
        Column(Modifier.widthIn(max = 820.dp).fillMaxWidth(0.86f).graphicsLayer { alpha = inA.value; translationY = (1f - inA.value) * 24.dp.toPx() },
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            options.forEachIndexed { k, text ->
                val src = remember { MutableInteractionSource() }
                val pressed by src.collectIsPressedAsState()
                val on = pressed || picked == k
                var size by remember(text) { mutableIntStateOf(20) }
                Box(Modifier.fillMaxWidth().height(56.dp).drawBehind { drawBar(if (on) lit else dark) }
                    .clickable(interactionSource = src, indication = null) { if (picked < 0) { picked = k; onPick(k) } }
                    .padding(start = 60.dp, end = 54.dp), contentAlignment = Alignment.Center) {
                    Text(text, color = if (on) Kit.Plum else Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                        fontSize = tsp(size), maxLines = 1, softWrap = false, textAlign = TextAlign.Center,
                        onTextLayout = { if (it.hasVisualOverflow && size > 14) size-- })
                }
            }
        }
    }
}
