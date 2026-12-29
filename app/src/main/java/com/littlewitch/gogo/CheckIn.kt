package com.littlewitch.gogo

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToLong
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** How long the Trail recap of a Walk lasts (concept v3: under ~15 s, skippable). */
private const val TRAIL_RECAP_S = 10f

/**
 * The check-in: a short Trail recap after a Walk, then Gogo tells what happened (visual novel), then the rewards.
 * [bg] is the current Scene's painting, blurred behind the dialogue.
 */
@Composable
fun CheckInScreen(recap: Recap, bg: List<ImageBitmap>?, save: Save, onSky: ((Sky) -> Unit)? = null, onDone: () -> Unit) {
    var phase by remember { mutableIntStateOf(if (recap.isWalk) 0 else 1) }
    when (phase) {
        0 -> TrailRecap(recap) { phase = 1 }
        1 -> DialogueScreen(recap.beats, bg) { phase = 2 }
        else -> RewardScreen(recap, save, onSky, onDone)
    }
}

@Composable
fun TrailRecap(recap: Recap, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var art by remember { mutableStateOf<TrailArt?>(null) }
    var walk by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var otter by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            walk = SpriteBank.frames(ctx, Anim.WALK_RIGHT)
            if (recap.pouic) otter = SpriteBank.frames(ctx, Anim.POUIC_WALK_RIGHT)
            art = loadTrailArt(ctx, Trails.forWalk(recap.trailLoc, World.HOME.id))
        }
    }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(art) {
        if (art == null) return@LaunchedEffect
        val s0 = System.nanoTime()
        while (t < TRAIL_RECAP_S) withFrameNanos { t = (it - s0) / 1e9f }
        onDone()
    }
    val finds = remember { recap.finds.flatMap { (k, v) -> List(v.coerceAtMost(3)) { k } }.shuffled().take(6) }
    val icons = Materials.all.associate { it.id to ImageBitmap.imageResource(it.icon) }
    val tod = remember { timeOfDayNow() }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        val a = art
        if (a != null) BoxWithConstraints(Modifier.fillMaxSize()) {
            val screen = with(LocalDensity.current) { Size(maxWidth.toPx(), maxHeight.toPx()) }
            val layout = remember(screen) { SceneLayout(screen, Places.TRAIL) }
            Canvas(Modifier.fillMaxSize()) {
                val frame = if (walk.isNotEmpty()) walk[((t * 1000 / Anim.WALK_RIGHT.frameMs).toInt()) % walk.size] else null
                val pf = if (otter.isNotEmpty()) otter[((t * 1000 / Anim.POUIC_WALK_RIGHT.frameMs).toInt()) % otter.size] else null
                drawTrail(layout, a, tod, t, t * 260f, frame, Anim.WALK_RIGHT, pf, if (pf != null) Anim.POUIC_WALK_RIGHT else null, -260f)
                // Highlights: each find pops up over her head and floats away.
                finds.forEachIndexed { i, id ->
                    val at = (i + 1) * (TRAIL_RECAP_S - 1f) / (finds.size + 1)
                    val k = (t - at) / 1.6f
                    if (k in 0f..1f) {
                        val img = icons[id] ?: return@forEachIndexed
                        val size = 120f * layout.scale * (0.8f + 0.4f * k)
                        val cx = layout.feetX(0f)
                        val cy = layout.headTop(Anim.WALK_RIGHT) - 60f * layout.scale - k * 140f * layout.scale
                        drawImage(img, IntOffset.Zero, IntSize(img.width, img.height),
                            IntOffset((cx - size / 2).roundToInt(), (cy - size / 2).roundToInt()), IntSize(size.roundToInt(), size.roundToInt()),
                            alpha = (1f - k * k), filterQuality = FilterQuality.High)
                    }
                }
            }
        }
        Text("My walk toward ${World.loc(recap.trailLoc)?.name ?: "the Trail"}", color = HudCream, fontFamily = Cormorant,
            fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.align(Alignment.TopCenter).safe().padding(top = 14.dp)
                .clip(RoundedCornerShape(12.dp)).background(HudBrown.copy(alpha = 0.85f)).padding(horizontal = 16.dp, vertical = 4.dp))
        HudButton("Skip ›", Modifier.align(Alignment.BottomEnd).safe().padding(16.dp)) { onDone() }
    }
}

// ---------------------------------------------------------------- Visual novel

/**
 * Gogo's anime portraits (assets/prologue), by the face names of assets/dialogue. Every line she says beside a portrait uses
 * them, never the chibi (Raphael, 2026-12-27); the chibi is only the little Gogo who walks around.
 * "surprised" is a happy surprise; for bad news or something strange, use "worried".
 */
val VN_FACES = mapOf(
    "happy" to "gogo_11", "delighted" to "gogo_06", "thinking" to "gogo_04", "cheeky" to "gogo_23",
    "sad" to "gogo_01", "worried" to "gogo_30", "scared" to "gogo_33", "surprised" to "gogo_32",
)

fun vnPortrait(ctx: Context, name: String): ImageBitmap? = runCatching { loadAssetBitmap(ctx, "prologue/$name.webp") }.getOrNull()

/** A portrait on screen, with its closed eyes when it has them (see BLINK_RECT). */
private class VnFace(val name: String, val img: ImageBitmap, val lid: ImageBitmap?)

/** Where her portrait stands in a dialogue, in parts of the screen: its middle, its top and its height. As in the prologue (Prologue.kt, slot). */
const val VN_PORTRAIT_X = 0.25f
const val VN_PORTRAIT_TOP = 0.04f
const val VN_PORTRAIT_H = 1.55f

/** Draws her portrait in its place, breathing slowly, and blinking when it has closed eyes. */
private fun DrawScope.drawVnPortrait(f: VnFace, now: Long, alpha: Float = 1f, move: Offset = Offset.Zero) {
    val h = size.height * VN_PORTRAIT_H
    val k = h / f.img.height
    val w = f.img.width * k
    val x = VN_PORTRAIT_X * size.width - w / 2f
    val y = VN_PORTRAIT_TOP * size.height
    withTransform({ translate(move.x * size.height, move.y * size.height); scale(1f, 1f + 0.006f * kotlin.math.sin(now / 700f), Offset(x + w / 2f, y + h)) }) {
        drawImage(f.img, IntOffset.Zero, IntSize(f.img.width, f.img.height), IntOffset(x.roundToInt(), y.roundToInt()),
            IntSize(w.roundToInt(), h.roundToInt()), alpha = alpha, filterQuality = FilterQuality.Medium)
        val r = BLINK_RECT[f.name]
        if (alpha >= 1f && f.lid != null && r != null && blinkClosed(now, f.name.hashCode())) drawImage(f.lid, IntOffset.Zero, IntSize(f.lid.width, f.lid.height),
            IntOffset((x + r[0] * k).roundToInt(), (y + r[1] * k).roundToInt()), IntSize((r[2] * k).roundToInt(), (r[3] * k).roundToInt()),
            filterQuality = FilterQuality.Medium)
    }
}

/** Opacity of the dialogue box's purple fill (Raphael 2026-12-17, "just for a try"); text and gold frame stay opaque. */
private const val DIALOG_BOX_FILL = 0.75f

@Composable
fun DialogueScreen(beats: List<Dialogue.Beat>, bg: List<ImageBitmap>?, see: Boolean = false, vnFaces: Map<String, String> = VN_FACES, onDone: () -> Unit) =
    // A dialogue often opens the next one as it closes (the Atelier's circle, then Pouic): without the key, the next one took over
    // this screen with the line number of the one before. It started past its first lines, or closed the game (build 901).
    StoryScale { androidx.compose.runtime.key(beats) { DialoguePlay(beats, bg, see, vnFaces, onDone) } }

@Composable
private fun DialoguePlay(beats: List<Dialogue.Beat>, bg: List<ImageBitmap>?, see: Boolean, vnFaces: Map<String, String>, onDone: () -> Unit) {
    // vnFaces: expression -> anime VN portrait (assets/prologue/<name>.webp).
    // see = true: no backdrop, what is behind stays visible (the open magic chest, 2026-12-20).
    val ctx = LocalContext.current
    var i by remember { mutableIntStateOf(0) }
    /** The reaction line after an answer, shown before moving on. */
    var reaction by remember { mutableStateOf<String?>(null) }
    /** VN controls (Raphael's UI kit, 2026-12-17): Auto reads on by itself, Skip jumps to the next question, Log lists the lines. */
    var auto by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    val log = remember { androidx.compose.runtime.mutableStateListOf<Pair<Boolean, String>>() }  // (player?, text)
    if (beats.isEmpty()) { LaunchedEffect(Unit) { onDone() }; return }
    val beat = beats[i.coerceAtMost(beats.lastIndex)]
    val expr = when (beat) { is Dialogue.Beat.Line -> beat.expr; is Dialogue.Beat.Choice -> beat.expr }
    var face by remember { mutableStateOf<VnFace?>(null) }
    LaunchedEffect(expr) {
        face = withContext(Dispatchers.IO) {
            val name = vnFaces[expr] ?: VN_FACES[expr] ?: "gogo_11"
            vnPortrait(ctx, name)?.let { VnFace(name, it, if (name in BLINK_RECT) vnPortrait(ctx, "blink_$name") else null) }
        }
    }
    var now by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) { while (true) androidx.compose.runtime.withFrameMillis { now = it } }
    // She falls asleep when the player stops tapping, only on the lines that have a "~" line in gogo.txt (Raphael, 2026-12-27; see Nap).
    val nap = remember { Nap() }
    val wake = if (reaction != null) (beat as? Dialogue.Beat.Choice)?.wakes?.get(reaction) else (beat as? Dialogue.Beat.Line)?.wake
    val said = nap.phase == Nap.Phase.SAID && wake != null  // her waking line; the line she fell asleep on comes back after it
    val raw = wake.takeIf { said } ?: reaction ?: when (beat) { is Dialogue.Beat.Line -> beat.text; is Dialogue.Beat.Choice -> null }
    // *word* in gogo.txt is said with a stress: italics, as in the story (Prologue.kt).
    val styled = remember(raw) { raw?.let { parseItalics(it) } }
    val text = styled?.first
    val logged = raw?.let { if ('*' in it || '_' in it) "\u0002$it" else it }
    // Typewriter: the line writes itself (about 35 letters a second); a tap shows it all, the next tap moves on.
    var shown by remember(i, reaction, said) { mutableIntStateOf(if (nap.over && !said) Int.MAX_VALUE else 0) }
    val full = text == null || shown >= text.length
    LaunchedEffect(i, reaction, said) {
        if (text == null) return@LaunchedEffect
        while (shown < text.length) { delay(28); shown++ }
    }
    // While answers show, the line that led to them stays visible under the answer layer at 70% (Raphael 2026-12-20).
    val prevLine = if (text == null) (i - 1 downTo 0).firstNotNullOfOrNull { (beats[it] as? Dialogue.Beat.Line)?.text } else null
    fun next() {
        if (logged != null) log.add(false to logged)
        Sfx.play(if (i % 2 == 0) R.raw.sfx_page1 else R.raw.sfx_page2, 0.5f); reaction = null; nap.reset()
        if (i >= beats.lastIndex) onDone() else i++
    }
    fun tap() { if (text == null || nap.justSaid) return; if (!full) shown = text.length else if (said) nap.done() else next() }
    val tapNow = androidx.compose.runtime.rememberUpdatedState({ tap() })
    fun skip() {
        // Up to the next question (the player must still answer it), or to the end.
        if (text == null) return  // a question waits for its answer
        log.add(false to (logged ?: text))
        reaction = null; nap.reset()
        val q = (i + 1..beats.lastIndex).firstOrNull { beats[it] is Dialogue.Beat.Choice }
        if (q == null) onDone() else i = q
    }
    // Auto: once a line is fully written, wait long enough to read it (1.2 s + 45 ms a letter), then go on. Stops at questions.
    LaunchedEffect(auto, full, i, reaction) {
        if (auto && full && text != null && !showLog) { delay(1200L + 45L * text.length); next() }
    }
    // Long press hides the box and buttons to look at the picture (a visual-novel standard); any tap brings them back.
    var hidden by remember { mutableStateOf(false) }
    LaunchedEffect(i, reaction, full, auto, showLog, hidden) {
        if (wake != null && full && !said && !auto && !showLog && !hidden) nap.watch(ctx, wake)
    }
    val napView = androidx.compose.ui.platform.LocalView.current
    LaunchedEffect(nap.phase) { if (nap.phase == Nap.Phase.WAKING) { Haptic.tap(napView); nap.wakeUp() } }
    Box(Modifier.fillMaxSize().background(if (see) Color.Transparent else Color(0xFF140C1C))
        .pointerInput(Unit) { detectTapGestures(onLongPress = { hidden = true }, onTap = { if (hidden) hidden = false else tapNow.value() }) }) {
        // The Scene behind, blurred and dimmed.
        if (bg != null) BlurredScene(bg, Modifier.fillMaxSize().blur(14.dp))
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (see) 0.12f else 0.35f)))
        // Gogo, large, on the left: the same size and place as in the prologue (Prologue.kt, slot), head to waist above the box.
        face?.let { f ->
            Canvas(Modifier.fillMaxSize()) {
                val z = nap.face?.let { n -> nap.faces[n]?.let { VnFace(n, it, null) } }
                val a = ((now - nap.fadeAt) / 280f).coerceIn(0f, 1f)
                if (nap.phase == Nap.Phase.NONE) {
                    // Awake again: her usual portrait comes back over the sleepy one.
                    if (z != null && a < 1f) { drawVnPortrait(z, now); drawVnPortrait(f, now, a) } else drawVnPortrait(f, now)
                } else {
                    if (z == null || a < 1f) drawVnPortrait(f, now)
                    if (z != null) drawVnPortrait(z, now, a, Doze.nudge(now, nap.sleptAt, nap.popAt, nap.popAt))
                }
                with(Doze) { drawBubbles(nap.bubbles, now, nap.sleptAt, nap.popAt, nap.popAt, 0) }
            }
        }
        // The text box: the kit's VN box, its name plate on the top edge and Auto / Skip / Log on the frame above it
        // (buttons belong to the frame, never to the text). At most 640 dp wide, as tall as its text.
        if (!hidden) Column(Modifier.align(Alignment.BottomEnd).graphicsLayer { alpha = if (text == null) 0.7f else 1f }.safe().padding(start = 18.dp, end = 14.dp, bottom = 10.dp).widthIn(max = 640.dp).fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.Bottom) {
                KitNamePlate("Gogo", Modifier.padding(start = 6.dp).offset(y = 10.dp))
                Spacer(Modifier.weight(1f))
                if (text != null && nap.phase == Nap.Phase.NONE) {
                    KitImageButton(R.drawable.kit_btn_auto, "Auto", 84.dp, on = auto, lit = auto) { auto = !auto }
                    Spacer(Modifier.width(4.dp))
                    KitImageButton(R.drawable.kit_btn_skip, "Skip", 92.dp) { skip() }
                    Spacer(Modifier.width(4.dp))
                    KitImageButton(R.drawable.kit_btn_log, "Log", 88.dp) { showLog = true }
                }
            }
            Column(Modifier.fillMaxWidth().heightIn(min = 132.dp).kitDialogBox(fill = DIALOG_BOX_FILL).padding(start = 40.dp, end = 40.dp, top = 24.dp, bottom = 18.dp)) {
                if (text != null) {
                    Box(Modifier.fillMaxWidth()) {
                        // The whole line is laid out from the start (invisible rest), so words never jump to the next line mid-write.
                        Text(typed(text, styled?.second ?: emptyList(), shown), color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = tsp(22), lineHeight = tsp(27),
                            modifier = Modifier.fillMaxWidth().padding(end = 22.dp))  // full width: see the same box in Prologue.kt
                        if (full && (said || nap.phase == Nap.Phase.NONE)) KitNextArrow(Modifier.align(Alignment.BottomEnd).offset(y = 2.dp))
                    }
                } else if (prevLine != null) {
                    Text(parseItalics(prevLine).first, color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = tsp(22), lineHeight = tsp(27),
                        modifier = Modifier.padding(end = 22.dp))
                }
            }
        }
        // HARD RULE (Raphael 2026-12-20): answers are drawn LAST, above every other layer, fully visible and tappable;
        // the previous line stays in the box under them at 70% opacity. Applies to every choice screen in the game.
        if (!hidden && beat is Dialogue.Beat.Choice && text == null) {
            Column(Modifier.align(Alignment.Center).safe().widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 18.dp)) {
                beat.answers.forEach { (answer, react) ->
                    KitAnswer(answer) {
                        log.add(true to answer)
                        if (react.isBlank()) next() else { nap.reset(); reaction = react }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
        // While she sleeps, the first tap anywhere only wakes her.
        if (nap.napping) WakePoint(if (nap.phase == Nap.Phase.ASLEEP && now - nap.sleptAt > 900) "Tap Gogo... gently" else null, now) { nap.tap() }
        if (showLog) DialogueLog(log) { showLog = false }
    }
}

/** One answer of a question: a kit bar the width of the box, gold text, lights up under the finger. */
@Composable
private fun KitAnswer(text: String, onClick: () -> Unit) {
    val dark = ImageBitmap.imageResource(R.drawable.kit_bar_dark2)
    val lit = ImageBitmap.imageResource(R.drawable.kit_bar_lit)
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    Box(Modifier.fillMaxWidth().heightIn(min = 42.dp).drawBehind { drawBar(if (pressed) lit else dark) }
        .clickable(interactionSource = src, indication = null, onClick = debounced(onClick))
        .padding(start = 50.dp, end = 44.dp, top = 6.dp, bottom = 6.dp), contentAlignment = Alignment.CenterStart) {
        Text(text, color = if (pressed) Kit.Plum else Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(20), lineHeight = tsp(23))
    }
}

/** Log: every line read so far in this talk, the player's answers in gold. The close button sits on the frame. */
@Composable
internal fun DialogueLog(log: List<Pair<Boolean, String>>, title: String = "Log", onClose: () -> Unit) {
    val panel = ImageBitmap.imageResource(R.drawable.kit_panel)
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose).safe(),
        contentAlignment = Alignment.Center) {
        Box(Modifier.width(560.dp.coerceAtMost(maxWidth - 24.dp)).height(maxHeight * 0.82f)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) {
            Column(Modifier.fillMaxSize().drawBehind {
                drawSliced(panel, intArrayOf(40, 532), 1, intArrayOf(40, 213), 1, (size.height / panel.height).coerceIn(0.4f, 0.8f))
            }.padding(start = 30.dp, end = 22.dp, top = 22.dp, bottom = 22.dp)) {
                Text(title, color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(24),
                    modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(6.dp))
                val st = rememberScrollState()
                LaunchedEffect(Unit) { st.scrollTo(st.maxValue) }  // open on the latest line
                Column(Modifier.weight(1f).fillMaxWidth().scrollbar(st).verticalScroll(st).padding(end = 12.dp)) {
                    if (log.isEmpty()) Text("Nothing yet.", color = Kit.Cream.copy(alpha = 0.7f), fontSize = tsp(16))
                    log.forEach { (player, line) ->
                        if (!player && line.startsWith("\u0002")) {
                            // A story line: the same italics and turquoise key words as in the dialogue box.
                            val italic = "\u0001" in line.take(4); val thought = "\u0003" in line.take(4); val rune = "\u0004" in line.take(4)
                            val (plain, spans) = parseItalics(line.trimStart('\u0001', '\u0002', '\u0003', '\u0004'))
                            Text(typed(plain, spans, plain.length), color = if (rune) TranceRunes.Ink else if (thought) Color(0xFFD9C8F2) else Kit.Cream,
                                fontFamily = if (rune) TranceRunes.Signs else Cormorant, fontWeight = if (rune) FontWeight.Normal else FontWeight.SemiBold, fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
                                fontSize = tsp(18), lineHeight = tsp(22))
                        } else
                        Text(if (player) "› $line" else line, color = if (player) Kit.Gold else Kit.Cream, fontFamily = Cormorant,
                            fontWeight = if (player) FontWeight.Bold else FontWeight.SemiBold, fontSize = tsp(18), lineHeight = tsp(22))
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            KitImageButton(R.drawable.kit_btn_close, "Close", 42.dp, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-8).dp)) { onClose() }
        }
    }
}

/** A Scene's painting, filling the box (for the blurred dialogue background). */
@Composable
fun BlurredScene(bg: List<ImageBitmap>, modifier: Modifier) {
    Canvas(modifier) { drawStrips(bg) }
}

/** The strips side by side, filling the height, centred. */
fun DrawScope.drawStrips(bg: List<ImageBitmap>) {
    val h = bg.first().height.toFloat()
    val totalW = bg.sumOf { it.width }.toFloat()
    val k = maxOf(size.height / h, size.width / totalW)
    var x = (size.width - totalW * k) / 2f
    val y = (size.height - h * k) / 2f
    bg.forEach { img ->
        drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset(x.roundToInt(), y.roundToInt()),
            IntSize((img.width * k).roundToInt() + 1, (h * k).roundToInt()), filterQuality = FilterQuality.Low)
        x += img.width * k
    }
}

// ---------------------------------------------------------------- Rewards

@Composable
fun RewardScreen(recap: Recap, save: Save, onSky: ((Sky) -> Unit)? = null, onDone: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // C4 (review 2026-12-24): a tiny sky Gogo saw on the way, once a day, never required.
    val road = remember { if (onSky != null) StarBonus.road(ctx, save) else null }
    val view = LocalView.current
    // The result plays out in beats (anticipation, then payoff): the window lands, the XP bar fills from where it was, then
    // the finds pop in with a chime. Continue works at any time. Walks and Study fill no other bar since 2026-12-26 (Connection.kt).
    val appear = remember { Animatable(0f) }
    val xpA = remember { Animatable(0f) }       // 0 -> 1 (-> 2 with a level-up: full, then the new level's bar)
    var finds by remember { mutableStateOf(false) }
    var levelBurst by remember { mutableStateOf(false) }
    val tutorial = save.tutorial < Tutorial.DONE
    val levelUp = recap.levelAfter > recap.levelBefore
    LaunchedEffect(Unit) {
        Sfx.play(R.raw.sfx_page1, 0.4f)
        appear.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 520f))
        if (!tutorial) {
            if (save.p.getBoolean("lvHelp", false)) {
                xpA.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
                if (levelUp) {
                    levelBurst = true; Sfx.play(R.raw.sfx_spell, 0.6f); Haptic.success(view)
                    xpA.animateTo(2f, tween(500))
                }
            }
        } else delay(250)
        finds = true
        delay(120); Sfx.play(R.raw.sfx_found, 0.6f); Haptic.success(view)
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f * appear.value.coerceIn(0f, 1f)))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}.safe(), contentAlignment = Alignment.Center) {
        // As tall as its content, never taller than the screen. Only the body scrolls; Continue sits on the frame
        // (WINDOW RULE, Raphael 2026-12-16: he thought he was stuck on a Continue hidden at the bottom of a scroll).
        ScrollWindow(Modifier.padding(12.dp).widthIn(max = 600.dp).fillMaxWidth().heightIn(max = maxHeight - 24.dp).graphicsLayer {
            val k = 0.86f + 0.14f * appear.value; scaleX = k; scaleY = k; alpha = appear.value.coerceIn(0f, 1f) }, padV = 18.dp, wrap = true) {
            // The tutorial's Studies (Raphael, 2026-12-16: "We barely know what studying is"): only what she studied
            // and what she found. XP is taught in its own lesson, later.
            if (tutorial) {
                ScrollBody(horizontalAlignment = Alignment.CenterHorizontally) {
                    val time = if (recap.studyMin > 0) "${recap.studyMin} minute" + (if (recap.studyMin > 1) "s" else "") else "${recap.studySec} seconds"
                    Body("I studied for $time and found:", center = true, size = 18)
                    Spacer(Modifier.height(10.dp))
                    FindsRow(recap, finds)
                    Spacer(Modifier.height(12.dp))
                    Title("Study complete!")
                }
                WindowButtons { ScrollButton("Continue", main = true, onClick = onDone) }
                return@ScrollWindow
            }
            ScrollBody(horizontalAlignment = Alignment.CenterHorizontally) {
                Title(when {
                    recap.isWalk && recap.studyMin > 0 -> "Back from her Walk and her studies!"
                    recap.isWalk -> "Back from her Walk!"
                    else -> "Study complete!"
                })
                val how = buildList {
                    if (recap.isWalk) add("${"%,d".format(recap.walkSteps)} steps")
                    if (recap.studyMin > 0) add("${recap.studyMin} min of Study")
                    // Under a minute (the tutorial's 15 s, a circle filled in 40 s): seconds, not an empty "→ +37".
                    else if (recap.studySec > 0) add("${recap.studySec} s of Study")
                }.joinToString(" · ")
                // One fact per line: what she did, then a snack's bonus on a small line of its own.
                Body(how, center = true, size = 17)
                if (recap.boosted) Text("+${Game.SNACK_FINDS} finds from a snack", color = Parch.Ink.copy(alpha = 0.7f), fontSize = tsp(14),
                    lineHeight = tsp(17), textAlign = TextAlign.Center)
                val lv = save.level
                // XP and Witchcraft levels are taught at the first level-up (lvHelp): not shown before that lesson.
                val xpTaught = save.p.getBoolean("lvHelp", false)
                if (xpTaught) {
                    Spacer(Modifier.height(8.dp))
                    fun frac(xp: Long, l: Int) = ((xp - World.xpFor(l)).toFloat() / (World.xpFor(l + 1) - World.xpFor(l))).coerceIn(0f, 1f)
                    val xpFrom = frac(save.xp - recap.xp, recap.levelBefore)
                    val xpTo = frac(save.xp, lv)
                    val v = xpA.value
                    val barFrac = if (!levelUp) xpFrom + (xpTo - xpFrom) * v.coerceAtMost(1f)
                        else if (v <= 1f) xpFrom + (1f - xpFrom) * v else xpTo * (v - 1f)
                    // The level line changes at the moment the bar fills, with a pop: that is the payoff.
                    val lvPop by animateFloatAsState(if (levelBurst) 1f else 0f, spring(dampingRatio = 0.4f, stiffness = 400f), label = "lvPop")
                    Box(contentAlignment = Alignment.Center) {
                        Body(if (levelBurst) "My **Witchcraft level ${recap.levelAfter}!** " + Levels.text(recap.levelAfter)
                            else "My Witchcraft level ${recap.levelBefore} · **+${(recap.xp * v.coerceAtMost(1f)).roundToLong()} XP**", center = true, size = 15,
                            modifier = Modifier.graphicsLayer { val k = 1f + 0.15f * lvPop * (1f - lvPop).coerceAtLeast(0f) * 4f; scaleX = k; scaleY = k })
                        if (levelBurst) SparkBurst(Modifier.overlay(320.dp, 90.dp), count = 16)
                    }
                    GoldBar(barFrac, BarColor.LILAC, Modifier.width(300.dp), height = 10.dp)
                }
                // The finds take their place from the start and only appear later: the window never grows or jumps.
                val hasFinds = recap.milestones.isNotEmpty() || recap.finds.isNotEmpty() || recap.gifts.isNotEmpty() ||
                    recap.critter != null || recap.made != null || recap.sticker != null
                if (hasFinds) Spacer(Modifier.height(8.dp))
                // A step goal is a real-life achievement: it gets its own line with a mark, not a footnote.
                if (recap.milestones.isNotEmpty()) Beat(finds, 0) { Body("✦ I reached my step goal: **" + recap.milestones.joinToString(", ") { "%,d".format(it) } + "**" +
                    (if (7_000L in recap.milestones) " · a healthy day!" else "") + " ✦", center = true, size = 16) }
                FindsRow(recap, finds)
                recap.gifts.forEachIndexed { i, g -> Beat(finds, i + 3) { Body("✦ $g", center = true, size = 15) } }
                recap.critter?.let { c -> Beat(finds, 5) { ItemRow(R.drawable.item_snail_shell, "Yay! ${c.name} joined my Critter Pen!", "You can visit it from **Menu → Pen**.") } }
                recap.made?.let { r -> Beat(finds, 6) { ItemRow(r.icon, "I made ${Game.aOrAn(r.name)}!", "Place it from **Menu → Decorate**.") } }
                recap.sticker?.let { s -> Beat(finds, 7) { ItemRow(s.icon, "New sticker: ${s.name}", if (recap.unbroken) "For a Study session with no pause!" else "For a healthy day!") } }
                road?.let { sky -> Beat(finds, 8) { Body("✦ " + (if (recap.isWalk) "On the way, I saw **${sky.title}** in the sky." else "When I looked up from my books, I saw **${sky.title}** in the sky.") + " Want to draw it?", center = true, size = 15) } }
            }
            WindowButtons {
                road?.let { sky -> ScrollButton("Draw it", main = false) { onSky?.invoke(sky); onDone() } }
                ScrollButton("Continue", main = true, onClick = onDone)
            }
        }
    }
}

/** A [width] x [height] layer centred on its parent that takes no room in the layout (for sparkle bursts). */
private fun Modifier.overlay(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp) =
    layout { m, _ ->
        val p = m.measure(androidx.compose.ui.unit.Constraints.fixed(width.roundToPx(), height.roundToPx()))
        layout(0, 0) { p.place(-p.width / 2, -p.height / 2) }
    }

/** Laid out from the start, shown with a pop once [show] turns true (staggered by [index]): a beat that appears
 *  later must not make the window grow or jump. */
@Composable
private fun Beat(show: Boolean, index: Int, content: @Composable () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(show) { if (show) { delay(60L + index * 45L); a.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 520f)) } }
    Box(Modifier.graphicsLayer { val v = a.value; scaleX = 0.55f + 0.45f * v; scaleY = scaleX; alpha = v.coerceIn(0f, 1f) }) { content() }
}

/** What she found, as icons with their names. */
@Composable
private fun FindsRow(recap: Recap, show: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        // Each find pops in a beat after the one before (a staggered reveal reads as "one, and another, and another!").
        recap.finds.entries.forEachIndexed { i, (id, n) ->
            val m = Materials.byId(id) ?: return@forEachIndexed
            Beat(show, i) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(m.icon), null, Modifier.size(46.dp))
                    Text("${m.name} ×$n", color = Parch.Ink, fontSize = tsp(14), textAlign = TextAlign.Center)
                }
            }
        }
    }
}
