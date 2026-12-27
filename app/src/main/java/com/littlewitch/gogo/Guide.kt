package com.littlewitch.gogo

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Guided lessons (Raphael, 2026-12-15): a grey veil with the target lit and glowing, and Gogo's speech window that
 * grows one line at a time. Tap anywhere for the next line (only once the current one has finished typing, so
 * tapping through without reading does not work). The last line starts with "→": it is the objective button.
 * Pressing it closes the window; the veil stays on the target until the player has pressed it.
 *
 * Rules: at most 3 lines, one fact per line, compact window (<= 38% of the width), placed by the caller away
 * from the target. Never chain lessons.
 *
 * @param hole the lit target in screen pixels (null: nothing to press, so the veil only dims while the window is open)
 * @param closed true when this lesson was already dismissed (the window is not shown again)
 * @param handsOff the last line is an instruction to stop touching the phone, so it is no button: [onClosed] runs
 *   as soon as it has been typed, and the window stays until the caller removes it
 * @param autoMs the lines come by themselves, one every [autoMs] ms, with no tap and no closing button (the
 *   player has been told to leave the phone alone); taps go through to the game
 * @param gate with [autoMs]: the next line also waits until this is true (the phone lies still)
 * @param holeTaps taps inside the lit opening reach the game (the target can be pressed). False when the opening only
 *   shows something (the Scene lesson's sleeping circle): there a tap is "next line", like anywhere else. Gogo stands
 *   in that circle, and taps going through poked her and opened her snack bubble (Raphael, 2026-12-16, Lantern Grove).
 */
@Composable
fun GuideLesson(
    lines: List<String>,
    hole: Rect?,
    align: Alignment = Alignment.TopStart,
    closed: Boolean = false,
    oval: Boolean = true,
    handsOff: Boolean = false,
    autoMs: Long? = null,
    gate: (() -> Boolean)? = null,
    warning: String? = null,
    onLine: ((Int) -> Unit)? = null,
    /** A wider window (the big walking lesson); null = the usual 38% of the screen. */
    width: Dp? = null,
    /** Drawn under the lines, across the window (the walking lesson's Trail). */
    footer: (@Composable (allShown: Boolean) -> Unit)? = null,
    holeTaps: Boolean = true,
    /** Once the last line shows, taps beside the window reach the screen under it ("Tap one on the map": tapping one does it). */
    through: Boolean = false,
    onClosed: () -> Unit,
) {
    val ctx = LocalContext.current
    var shown by remember(lines) { mutableIntStateOf(1) }
    var typed by remember(lines) { mutableIntStateOf(0) }
    var isClosed by remember(lines) { mutableStateOf(closed) }
    var face by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(Unit) { face = withContext(Dispatchers.IO) { vnPortrait(ctx, "gogo_11") } }
    val plainLen = remember(lines, shown) { lines[shown - 1].replace("**", "").length }
    // The typewriter: about 60 characters a second. A tap counts once the line has finished.
    LaunchedEffect(lines, shown) {
        typed = 0
        while (typed < plainLen) { delay(16); typed += 1 }
    }
    val lineDone = typed >= plainLen
    val last = shown >= lines.size
    if (autoMs != null) LaunchedEffect(lines) {
        while (shown < lines.size) {
            delay(autoMs)
            while (typed < lines[shown - 1].replace("**", "").length) delay(50)
            if (gate != null) while (!gate()) delay(20)
            Sfx.play(if (shown % 2 == 0) R.raw.sfx_page1 else R.raw.sfx_page2, 0.5f); typed = 0; shown += 1
        }
    }
    if (onLine != null) LaunchedEffect(shown) { onLine(shown) }
    val tapNext = autoMs == null
    if (handsOff) LaunchedEffect(last, lineDone) { if (last && lineDone) onClosed() }
    val screenW = LocalConfiguration.current.screenWidthDp

    if (isClosed) {
        // The veil stays until the target is pressed (the caller stops showing this lesson then).
        if (hole != null) Veil(hole, blockOutside = true, oval = oval)
        return
    }
    // While the window is open: tap anywhere = next line. Everything else stays untouched.
    val next: () -> Unit = { if (lineDone && !last) { Sfx.play(if (shown % 2 == 0) R.raw.sfx_page1 else R.raw.sfx_page2, 0.5f); shown += 1; typed = 0 } }
    // RULE (Raphael, 2026-12-15): the lit target always works, even while the window is still open. A player who
    // does what the objective says (taps the target) goes straight on; taps anywhere else show the next line.
    Box(Modifier.fillMaxSize()
        .then(if (!tapNext || (hole != null && holeTaps) || (through && last && lineDone)) Modifier else Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { next() })) {
        // No target: no dim either (a dark screen looked broken, Raphael 2026-12-15).
        if (hole != null) Veil(hole, blockOutside = tapNext, oval = oval, onOutside = next)
        // Placement (review 2026-12-16): the asked corner first; if the window would cover its lit target, the next free
        // corner. Never under a camera cutout, never over the right-hand menu column (UX rule: a hint must never hide
        // the thing it points at). The window pops in softly: it reads as Gogo speaking up, not as a screen change.
        val appear = remember(lines) { Animatable(0f) }
        LaunchedEffect(lines) { appear.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 600f)) }
        val dens = LocalDensity.current
        val dir = androidx.compose.ui.platform.LocalLayoutDirection.current
        val cut = WindowInsets.displayCutout
        val insL = cut.getLeft(dens, dir); val insR = cut.getRight(dens, dir); val insT = cut.getTop(dens); val insB = cut.getBottom(dens)
        val menuCol = with(dens) { 84.dp.toPx() }
        val avoid = hole?.let { with(dens) { val m = 10.dp.toPx(); Rect(it.left - m, it.top - m, it.right + m, it.bottom + m) } }
        androidx.compose.ui.layout.Layout(content = {
        ScrollWindow(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            .width(width ?: (screenW * 0.38f).dp.coerceAtMost(330.dp)).animateContentSize()
            .graphicsLayer { val v = appear.value; scaleX = 0.92f + 0.08f * v; scaleY = scaleX; alpha = v.coerceIn(0f, 1f) }
            // Taps on the window itself count as "next" too (the click above is on the parent).
            .then(if (!tapNext) Modifier else Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { next() }),
            roller = 22.dp, padH = 16.dp, padV = 18.dp, wrap = true) {
            // WINDOW RULE (Raphael, 2026-12-16): with big text on a small phone the lines scroll (and follow the
            // newest line); the objective button and the footer stay on the frame, always visible.
            val body = rememberScrollState()
            LaunchedEffect(shown, typed) { body.scrollTo(body.maxValue) }
            val objectiveButton = last && lineDone && !handsOff && autoMs == null && lines.last().startsWith("→")
            ScrollBody(state = body) {
            Row(verticalAlignment = Alignment.Top) {
                face?.let { f ->
                    // Her face in a small round frame: she is the one speaking. The square is her face in gogo_11.
                    Canvas(Modifier.size(46.dp).clip(CircleShape).background(HudParch).border(1.5.dp, HudGoldLine, CircleShape)) {
                        drawImage(f, srcOffset = IntOffset(182, 88), srcSize = IntSize(350, 350),
                            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)), filterQuality = androidx.compose.ui.graphics.FilterQuality.High)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Column(Modifier.weight(1f)) {
                    for (i in 0 until shown) {
                        val text = lines[i]
                        val isObjective = text.startsWith("→") && i == lines.lastIndex
                        val n = if (i < shown - 1) Int.MAX_VALUE else typed
                        if (isObjective && objectiveButton) {
                            // Drawn below, on the frame.
                        } else {
                            Text(richUpTo(text, n), fontSize = tsp(15), lineHeight = tsp(19), modifier = Modifier.fillMaxWidth())
                        }
                        Spacer(Modifier.height(3.dp))
                    }
                    warning?.let { Text(it, fontSize = tsp(15), lineHeight = tsp(19), fontWeight = FontWeight.Bold, color = Color(0xFFFF8A7A)) }
                    // A small pulsing arrow says "tap to go on" once the line is read.
                    if (lineDone && !last && tapNext) {
                        val pulse by rememberInfiniteTransition(label = "next").animateFloat(0.3f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "next")
                        Text("tap ▾", color = Kit.Gold.copy(alpha = pulse), fontSize = tsp(14), modifier = Modifier.align(Alignment.End))
                    }
                }
            }
            }
            if (objectiveButton) ObjectiveButton(lines.last()) { isClosed = true; onClosed() }
            // A lesson whose last line is not an objective still needs a way to close.
            if (last && lineDone && tapNext && !handsOff && !lines.last().startsWith("→")) {
                ObjectiveButton("→ Got it!") { isClosed = true; onClosed() }
            }
            footer?.let { Spacer(Modifier.height(8.dp)); it(last && lineDone) }
        }
        }, modifier = Modifier.fillMaxSize()) { ms, c ->
            val areaW = (c.maxWidth - insL - insR).coerceAtLeast(1); val areaH = (c.maxHeight - insT - insB).coerceAtLeast(1)
            val pl = ms.first().measure(c.copy(minWidth = 0, minHeight = 0, maxWidth = areaW, maxHeight = areaH))
            val size = androidx.compose.ui.unit.IntSize(pl.width, pl.height)
            fun spot(a: Alignment): androidx.compose.ui.unit.IntOffset {
                val o = a.align(size, androidx.compose.ui.unit.IntSize(areaW, areaH), layoutDirection)
                // Keep the right-hand menu column clear (an End corner stops left of it).
                val maxX = (areaW - pl.width - (if (o.x + pl.width > areaW - menuCol) menuCol.toInt() else 0)).coerceAtLeast(0)
                return androidx.compose.ui.unit.IntOffset(insL + o.x.coerceAtMost(maxX), insT + o.y)
            }
            fun covers(o: androidx.compose.ui.unit.IntOffset) = avoid != null &&
                avoid.overlaps(Rect(o.x.toFloat(), o.y.toFloat(), (o.x + pl.width).toFloat(), (o.y + pl.height).toFloat()))
            val chosen = listOf(align, Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.CenterStart, Alignment.BottomEnd)
                .map { spot(it) }.firstOrNull { !covers(it) } ?: spot(align)
            layout(c.maxWidth, c.maxHeight) { pl.place(chosen) }
        }
    }
}

/** The closing line of a lesson: a turquoise button with an arrow (CallInk). */
@Composable
private fun ObjectiveButton(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Text(rich(text), fontFamily = Cormorant, fontSize = tsp(16), lineHeight = tsp(20),
            modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(CallInk.copy(alpha = 0.12f))
                .border(1.5.dp, CallInk, RoundedCornerShape(14.dp))
                .clickable(onClick = debounced(onClick)).padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

/** Text with **key words** up to the first [n] visible characters. */
private fun richUpTo(line: String, n: Int): AnnotatedString {
    val call = line.startsWith("→")
    var left = n
    return buildAnnotatedString {
        line.split("**").forEachIndexed { i, part ->
            val take = part.take(left)
            left -= take.length
            val key = i % 2 == 1
            withStyle(SpanStyle(color = when { call -> CallInk; key -> KeyAmber; else -> Parch.Ink },
                fontWeight = if (key || call) FontWeight.Bold else null)) {
                append(take)
                // The rest is there but invisible, so no word jumps to the next line while the text writes itself.
                if (take.length < part.length) withStyle(SpanStyle(color = Color.Transparent)) { append(part.drop(take.length)) }
            }
        }
    }
}

/**
 * The grey veil with a lit, pulsing opening on the target. With [blockOutside], every tap outside the opening is
 * swallowed (four blockers around it), so the target is the only thing the player can press.
 */
@Composable
fun Veil(hole: Rect, blockOutside: Boolean, oval: Boolean = true, onOutside: () -> Unit = {}) {
    val pulse by rememberInfiniteTransition(label = "veil").animateFloat(0.35f, 0.95f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "veil")
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawRect(Color.Black.copy(alpha = 0.55f))
            val gold = Color(0xFFFFE08A)
            val g = Rect(hole.left - 10f, hole.top - 10f, hole.right + 10f, hole.bottom + 10f)
            val cr = CornerRadius(minOf(hole.width, hole.height) / 2f)
            if (oval) {
                drawOval(Color.Transparent, hole.topLeft, hole.size, blendMode = BlendMode.Clear)
                drawOval(gold.copy(alpha = pulse), hole.topLeft, hole.size, style = Stroke(5f))
                drawOval(gold.copy(alpha = pulse * 0.35f), g.topLeft, g.size, style = Stroke(10f))
            } else {
                drawRoundRect(Color.Transparent, hole.topLeft, hole.size, cr, blendMode = BlendMode.Clear)
                drawRoundRect(gold.copy(alpha = pulse), hole.topLeft, hole.size, cr, style = Stroke(5f))
                drawRoundRect(gold.copy(alpha = pulse * 0.35f), g.topLeft, g.size, CornerRadius(cr.x + 10f), style = Stroke(10f))
            }
        }
        if (blockOutside) BoxWithConstraints(Modifier.fillMaxSize()) {
            val d = LocalDensity.current
            val noRipple = remember { MutableInteractionSource() }
            // Four blockers around the opening: the lit target is the only thing that can be pressed.
            @Composable fun Eat(l: Float, t: Float, r: Float, b: Float) {
                if (r - l < 1f || b - t < 1f) return
                with(d) {
                    Box(Modifier.offset(l.toDp(), t.toDp()).size((r - l).toDp(), (b - t).toDp())
                        .clickable(interactionSource = noRipple, indication = null) { onOutside() })
                }
            }
            val w = with(d) { maxWidth.toPx() }; val h = with(d) { maxHeight.toPx() }
            Eat(0f, 0f, w, hole.top.coerceIn(0f, h))
            Eat(0f, hole.bottom.coerceIn(0f, h), w, h)
            Eat(0f, hole.top.coerceIn(0f, h), hole.left.coerceIn(0f, w), hole.bottom.coerceIn(0f, h))
            Eat(hole.right.coerceIn(0f, w), hole.top.coerceIn(0f, h), w, hole.bottom.coerceIn(0f, h))
        }
    }
}

/**
 * Gogo's speech bubble during a Study: centred above [anchor] (her head, screen pixels), kept on screen.
 * It pops in softly and needs no tap.
 */
@Composable
fun StudyBubble(line: String, anchor: Offset) {
    val pop = remember(line) { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(line) { pop.animateTo(1f, tween(220)) }
    androidx.compose.ui.layout.Layout(content = {
        Column(Modifier.widthIn(max = 230.dp).graphicsLayer { alpha = pop.value; scaleX = 0.9f + 0.1f * pop.value; scaleY = scaleX
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f) },
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(rich(line, Kit.Cream), fontSize = tsp(15), lineHeight = tsp(19), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xF52A1638))
                    .border(2.dp, HudGoldLine, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 6.dp))
            // The little tail pointing at her.
            Canvas(Modifier.size(16.dp, 9.dp)) {
                val p = androidx.compose.ui.graphics.Path().apply { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2f, size.height); close() }
                drawPath(p, HudGoldLine)
            }
        }
    }, modifier = Modifier.fillMaxSize()) { ms, c ->
        val pl = ms.first().measure(c.copy(minWidth = 0, minHeight = 0))
        layout(c.maxWidth, c.maxHeight) {
            val x = (anchor.x - pl.width / 2f).toInt().coerceIn(8, (c.maxWidth - pl.width - 8).coerceAtLeast(8))
            val y = (anchor.y - pl.height).toInt().coerceIn(8, (c.maxHeight - pl.height - 8).coerceAtLeast(8))
            pl.place(x, y)
        }
    }
}
