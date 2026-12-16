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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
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
fun CheckInScreen(recap: Recap, bg: List<ImageBitmap>?, save: Save, onDone: () -> Unit) {
    var phase by remember { mutableIntStateOf(if (recap.isWalk) 0 else 1) }
    when (phase) {
        0 -> TrailRecap(recap) { phase = 1 }
        1 -> DialogueScreen(recap.beats, bg) { phase = 2 }
        else -> RewardScreen(recap, save, onDone)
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
        Text("Gogo's walk toward ${World.loc(recap.trailLoc)?.name ?: "the Trail"}", color = HudCream, fontFamily = Cormorant,
            fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.align(Alignment.TopCenter).safe().padding(top = 14.dp)
                .clip(RoundedCornerShape(12.dp)).background(HudBrown.copy(alpha = 0.85f)).padding(horizontal = 16.dp, vertical = 4.dp))
        HudButton("Skip ›", Modifier.align(Alignment.BottomEnd).safe().padding(16.dp)) { onDone() }
    }
}

// ---------------------------------------------------------------- Visual novel

/** Placeholder portraits until Raphael's waist-up expressions exist (assets/portraits/<expression>.webp). */
private fun portraitFallback(expr: String): Pair<Anim, Int> = when (expr) {
    "sad" -> Anim.IDLE2 to 1
    "scared", "surprised" -> Anim.TAP to 1
    "thinking" -> Anim.IDLE to 3
    "cheeky" -> Anim.WAVE to 4
    else -> Anim.CHEER to 3
}

/** Painted portraits are already waist-up, so they are drawn whole; sprite fallbacks are full-body frames and get cropped. */
private val paintedPortraits = java.util.Collections.newSetFromMap(java.util.WeakHashMap<ImageBitmap, Boolean>())
fun portraitCrop(f: ImageBitmap, spriteFrac: Float) = if (f in paintedPortraits) 1f else spriteFrac

fun portrait(ctx: Context, expr: String): ImageBitmap? {
    val path = "portraits/$expr.webp"
    val has = runCatching { ctx.assets.list("portraits")?.contains("$expr.webp") == true }.getOrDefault(false)
    if (has) return runCatching { loadAssetBitmap(ctx, path) }.getOrNull()?.also { paintedPortraits.add(it) }
    val (anim, i) = portraitFallback(expr)
    return SpriteBank.frames(ctx, anim).getOrNull(i)
}

@Composable
fun DialogueScreen(beats: List<Dialogue.Beat>, bg: List<ImageBitmap>?, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var i by remember { mutableIntStateOf(0) }
    /** The reaction line after an answer, shown before moving on. */
    var reaction by remember { mutableStateOf<String?>(null) }
    if (beats.isEmpty()) { LaunchedEffect(Unit) { onDone() }; return }
    val beat = beats[i.coerceAtMost(beats.lastIndex)]
    val expr = when (beat) { is Dialogue.Beat.Line -> beat.expr; is Dialogue.Beat.Choice -> beat.expr }
    var face by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(expr) { face = withContext(Dispatchers.IO) { portrait(ctx, expr) } }
    fun next() { Sfx.play(if (i % 2 == 0) R.raw.sfx_page1 else R.raw.sfx_page2, 0.5f); reaction = null; if (i >= beats.lastIndex) onDone() else i++ }
    Box(Modifier.fillMaxSize().background(Color(0xFF1B1410))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
            if (beat is Dialogue.Beat.Line || reaction != null) next()
        }) {
        // The Scene behind, blurred and dimmed.
        if (bg != null) BlurredScene(bg, Modifier.fillMaxSize().blur(14.dp))
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        // Gogo, large, on the left.
        face?.let { f ->
            Canvas(Modifier.fillMaxHeight().width(420.dp).align(Alignment.BottomStart)) {
                // Waist up: the top 70% of the frame, scaled to the screen height.
                val srcH = (f.height * portraitCrop(f, 0.72f)).roundToInt()
                val k = size.height * 1.05f / srcH
                val w = f.width * k
                drawImage(f, IntOffset(0, 0), IntSize(f.width, srcH),
                    IntOffset(((size.width - w) / 2).roundToInt(), (size.height - srcH * k).roundToInt() + (size.height * 0.08f).roundToInt()),
                    IntSize(w.roundToInt(), (srcH * k).roundToInt()), filterQuality = FilterQuality.High)
            }
        }
        // The text box.
        // At most 560 dp, never wider than the screen; as tall as its text (a fixed 170 dp cut the third answer with Large text).
        Column(Modifier.align(Alignment.BottomEnd).safe().padding(start = 18.dp, end = 18.dp, bottom = 14.dp).widthIn(max = 560.dp).fillMaxWidth()) {
            Text("Gogo", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                modifier = Modifier.padding(start = 34.dp).clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .background(Color(0xFFF6D98A)).padding(horizontal = 14.dp, vertical = 2.dp))
            ScrollWindow(Modifier.fillMaxWidth().heightIn(min = 170.dp), wrap = true) {
                val text = reaction ?: when (beat) { is Dialogue.Beat.Line -> beat.text; is Dialogue.Beat.Choice -> null }
                if (text != null) {
                    Text(text, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = tsp(21), lineHeight = tsp(25))
                    Spacer(Modifier.height(8.dp))
                    Text("Tap to continue ›", color = Parch.Ink.copy(alpha = 0.7f), fontSize = tsp(15), modifier = Modifier.align(Alignment.End))
                } else if (beat is Dialogue.Beat.Choice) {
                    beat.answers.forEach { (answer, react) ->
                        Text("› $answer", color = CallInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(20),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Parch.Ink.copy(alpha = 0.06f))
                                .clickable(onClick = debounced({ if (react.isBlank()) next() else reaction = react })).padding(horizontal = 10.dp, vertical = 6.dp))
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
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
fun RewardScreen(recap: Recap, save: Save, onDone: () -> Unit) {
    val next = World.next(save.points)
    val view = LocalView.current
    // The result plays out in beats (anticipation, then payoff): the window lands, the Ley energy counts up while
    // its bar fills from where it was, then the XP bar, then the finds pop in with a chime. Continue works at any time.
    val appear = remember { Animatable(0f) }
    val ley = remember { Animatable(0f) }       // 0 -> 1: the count-up and the Ley bar
    val xpA = remember { Animatable(0f) }       // 0 -> 1 (-> 2 with a level-up: full, then the new level's bar)
    var finds by remember { mutableStateOf(false) }
    var levelBurst by remember { mutableStateOf(false) }
    val tutorial = save.tutorial < Tutorial.DONE
    val levelUp = recap.levelAfter > recap.levelBefore
    LaunchedEffect(Unit) {
        Sfx.play(R.raw.sfx_page1, 0.4f)
        appear.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 520f))
        if (!tutorial) {
            // Soft ticks while the number climbs (a counter you can hear feels like it is being earned).
            launch { repeat(8) { i -> delay(110); if (ley.value < 1f) { Sfx.play(R.raw.sfx_click, 0.22f); if (i % 2 == 0) Haptic.tick(view) } } }
            ley.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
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
            // and what she found. Ley energy, the ley line and XP are each taught in their own lesson, later.
            if (tutorial) {
                ScrollBody(horizontalAlignment = Alignment.CenterHorizontally) {
                    val time = if (recap.studyMin > 0) "${recap.studyMin} minute" + (if (recap.studyMin > 1) "s" else "") else "${recap.studySec} seconds"
                    Body("Gogo has studied for $time and found:", center = true, size = 18)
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
                val shownPts = (recap.points * ley.value).roundToLong()
                // One fact per line: what she did and what it gave, then the bonuses on a small line of their own.
                Body("$how → **+${"%,d".format(shownPts)} Ley energy**", center = true, size = 17)
                val bonuses = listOfNotNull(if (recap.dayOne) "×3 on your first day!" else null, if (recap.boosted) "+20% from a snack" else null)
                if (bonuses.isNotEmpty()) Text(bonuses.joinToString(" · "), color = Parch.Ink.copy(alpha = 0.7f), fontSize = tsp(14),
                    lineHeight = tsp(17), textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                // A town reached by this very check-in is the news (the tutorial's second Study reaches Mouhtsue):
                // the bar must not jump to the next town as if nothing happened (review 2026-12-16).
                val before = save.points - recap.points
                val reachedNow = World.reached(save.points).filter { it !in World.reached(before) }
                val fromFrac = World.leyFrac(before)
                if (reachedNow.isNotEmpty()) {
                    Body("The ley line reached **${reachedNow.last().name}**!", center = true, size = 15)
                    Box(contentAlignment = Alignment.Center) {
                        GoldBar(fromFrac + (1f - fromFrac) * ley.value, BarColor.TEAL, Modifier.width(300.dp), height = 12.dp)
                        // Drawn over the bar without taking room (a sized burst left a big empty gap, Raphael 2026-12-16).
                        if (ley.value >= 1f) SparkBurst(Modifier.overlay(300.dp, 80.dp), count = 12)
                    }
                } else if (next != null) {
                    Body("Ley energy grows the ley line to **${next.name}**", center = true, size = 15)
                    val to = World.leyFrac(save.points)
                    GoldBar(fromFrac + (to - fromFrac).coerceAtLeast(0f) * ley.value, BarColor.TEAL, Modifier.width(300.dp), height = 12.dp)
                } else Body("The ley lines reached the wall of red crystal. More soon!", center = true, size = 15)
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
                        Body(if (levelBurst) "**Witchcraft level ${recap.levelAfter}!** " + Levels.text(recap.levelAfter)
                            else "Witchcraft level ${recap.levelBefore} · **+${(recap.xp * v.coerceAtMost(1f)).roundToLong()} XP**", center = true, size = 15,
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
                if (recap.milestones.isNotEmpty()) Beat(finds, 0) { Body("✦ Step goal reached: **" + recap.milestones.joinToString(", ") { "%,d".format(it) } + "**" +
                    (if (7_000L in recap.milestones) " · a healthy day!" else "") + " ✦", center = true, size = 16) }
                FindsRow(recap, finds)
                recap.gifts.forEachIndexed { i, g -> Beat(finds, i + 3) { Body("✦ $g", center = true, size = 15) } }
                recap.critter?.let { c -> Beat(finds, 5) { ItemRow(R.drawable.item_snail_shell, "${c.name} joined the Critter Pen!", "Visit it from **Menu → Pen**.") } }
                recap.made?.let { r -> Beat(finds, 6) { ItemRow(r.icon, "Gogo made a ${r.name}!", "Place it from **Menu → Decorate**.") } }
                recap.sticker?.let { s -> Beat(finds, 7) { ItemRow(s.icon, "New sticker: ${s.name}", if (recap.unbroken) "For a Study session with no pause!" else "For a healthy day!") } }
            }
            WindowButtons { ScrollButton("Continue", main = true, onClick = onDone) }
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
