package com.littlewitch.gogo

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

// The story window's book (StoryWindow.kt), so the manual reads as the same object.
private val MPage = Color(0xFFF1E4C6)
private val MIndex = Color(0xFFE8D6B0)
private val MInk = Color(0xFF3A2A1C)
private val MSoft = Color(0xFF6D5A45)
private val MRule = Color(0xFFD3BD92)
private val MFrameGold = Color(0xFFD9B878)
private val MFrameLight = Color(0xFFA27A46)
private val MFrameDark = Color(0xFF6B4D2A)
private val MAmber = Color(0xFFD98E2B)
private val MNew = Color(0xFFD32F45)
private val MLnum = TextStyle(fontFeatureSettings = "lnum")

/**
 * The game manual (Raphael, 2026-12-10), opened by the "?" beside the Focus/Explore switch. It is the story
 * window's book: dark wood, a gold rim, a parchment page and the two spindles. On the left, the list of pages,
 * with "???" for the ones the player hasn't reached. On the right, every page one after the other, with a big gold
 * scroll bar that can be dragged or tapped. A page counts as read once it has been on screen.
 *
 * [startId] opens the book at that page; null opens it at the first unread one (or at the top).
 */
@Composable
fun ManualBook(startId: String?, researchLv: Int, mode: Mode, onClose: () -> Unit, onRead: () -> Unit) {
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val openIds = remember { Manual.open(ctx, researchLv).map { it.id }.toSet() }
    // The "New" tags stay for this visit, so the player can still see which pages just arrived.
    val newIds = remember { Manual.unread(ctx, researchLv).map { it.id }.toSet() }
    var readNow by remember { mutableStateOf(Manual.read(ctx)) }
    val scroll = rememberScrollState()
    val spans = remember { mutableStateMapOf<String, Pair<Int, Int>>() }
    var viewH by remember { mutableIntStateOf(0) }
    val hero by produceState<ImageBitmap?>(null) {
        value = withContext(Dispatchers.IO) { loadThumb(ctx, Places.ATELIER.asset) }
    }

    // Open at the page asked for, or at the first new one.
    val start = remember { startId ?: Manual.pages.firstOrNull { it.id in newIds && it.id != Manual.pages.first().id }?.id }
    var placed by remember { mutableStateOf(start == null) }
    LaunchedEffect(spans.size) {
        if (!placed && start != null) spans[start]?.let { placed = true; scroll.scrollTo(it.first) }
    }
    // Pages on screen are read.
    LaunchedEffect(scroll.value, viewH, spans.size, placed) {
        if (viewH == 0 || !placed) return@LaunchedEffect
        val m = with(density) { 40.dp.toPx() }.toInt()
        val seen = spans.filter { (id, s) -> id in openIds && s.first < scroll.value + viewH - m && s.second > scroll.value + m }.keys
        if (seen.isNotEmpty() && !readNow.containsAll(seen)) {
            Manual.markRead(ctx, seen)
            readNow = Manual.read(ctx)
            onRead()
        }
    }
    val atTop = with(density) { 30.dp.toPx() }
    val current = spans.entries.filter { it.value.first <= scroll.value + atTop }.maxByOrNull { it.value.first }?.key
        ?: Manual.pages.first().id

    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.widthIn(max = 1000.dp).fillMaxWidth(0.93f).fillMaxHeight(0.93f)
            .clickable(remember { MutableInteractionSource() }, null) {}) {
            Box(Modifier.fillMaxSize().shadow(14.dp, RoundedCornerShape(10.dp)).clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(MFrameLight, MFrameDark, MFrameLight))).padding(6.dp)
                .border(2.dp, MFrameGold, RoundedCornerShape(6.dp)).padding(2.dp).clip(RoundedCornerShape(5.dp))
                .background(MPage)) {
                Row(Modifier.fillMaxSize()) {
                    // ---- The list of pages
                    Column(Modifier.width(206.dp).fillMaxHeight().background(MIndex).padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 10.dp)) {
                        Text("How to play", color = MInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 28.sp)
                        Text("Gogo's handbook", color = MSoft, fontFamily = Cormorant, fontStyle = FontStyle.Italic, fontSize = 16.sp)
                        Spacer(Modifier.height(6.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(MRule))
                        Spacer(Modifier.height(4.dp))
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            Manual.pages.forEachIndexed { i, pg ->
                                val open = pg.id in openIds
                                val on = pg.id == current
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                        .background(if (on) MInk.copy(alpha = 0.14f) else Color.Transparent)
                                        .clickable(enabled = open) {
                                            Sound.play(Sound.Sfx.CLICK)
                                            spans[pg.id]?.let { s -> scope.launch { scroll.animateScrollTo(s.first) } }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("${i + 1}", color = if (open) MAmber else MSoft.copy(alpha = 0.5f), fontFamily = Cormorant,
                                        fontWeight = FontWeight.Bold, fontSize = 15.sp, style = MLnum, modifier = Modifier.width(22.dp))
                                    Text(if (open) pg.title else "???", color = if (open) MInk else MInk.copy(alpha = 0.35f), fontSize = 14.sp,
                                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1,
                                        modifier = Modifier.weight(1f, fill = false))
                                    if (open && pg.id !in readNow) { Spacer(Modifier.width(6.dp)); NewDot(size = 12.dp) }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("${openIds.size} of ${Manual.pages.size} pages open", color = MSoft, fontSize = 12.sp, style = MLnum)
                        Spacer(Modifier.height(6.dp))
                        ScrollButton("Close", main = true, onClick = onClose)
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(MRule))
                    // ---- The pages
                    // The edges fade where more text waits (Raphael's build 205: a half-cut line at the bottom read as garbage).
                    Box(Modifier.weight(1f).fillMaxHeight().onSizeChanged { viewH = it.height }
                        .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            val f = 26.dp.toPx()
                            if (scroll.canScrollForward) drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - f, endY = size.height),
                                blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                            if (scroll.canScrollBackward) drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = f),
                                blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                        }) {
                        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                            // The Atelier's painting fading into the paper, as at the top of a story page.
                            Box(Modifier.fillMaxWidth().height(104.dp)) {
                                hero?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.3f to Color.Transparent, 1f to MPage)))
                                Text("New pages open as you play. When one is waiting, the ? button shows a red dot.",
                                    color = MSoft, fontFamily = Cormorant, fontStyle = FontStyle.Italic, fontSize = 16.sp,
                                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 44.dp))
                            }
                            Manual.pages.forEachIndexed { i, pg ->
                                Box(Modifier.fillMaxWidth().onGloballyPositioned { c ->
                                    val y = c.positionInParent().y.roundToInt()
                                    val s = y to y + c.size.height
                                    if (spans[pg.id] != s) spans[pg.id] = s
                                }.padding(start = 20.dp, end = 44.dp)) {
                                    if (pg.id in openIds) ManualPageView(i + 1, pg, pg.id in newIds, mode) else LockedPageView(i + 1)
                                }
                            }
                            // Room to bring the last page up to the top.
                            Spacer(Modifier.height(with(density) { (viewH * 0.45f).toDp() }))
                        }
                        ManualScrollBar(scroll, viewH, Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                            .padding(top = 10.dp, bottom = 10.dp, end = 6.dp))
                    }
                }
            }
            MSpindle(Modifier.align(Alignment.CenterStart).offset(x = (-6).dp))
            MSpindle(Modifier.align(Alignment.CenterEnd).offset(x = 6.dp))
        }
    }
}

@Composable
private fun MSpindle(modifier: Modifier) {
    Box(modifier.width(12.dp).fillMaxHeight().clip(RoundedCornerShape(6.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFF5A3D20), Color(0xFFA27A46), Color(0xFF5A3D20)))))
}

/** One page: its number and icon, the title, the lead, the text, and a small ornament to close it. */
@Composable
private fun ManualPageView(n: Int, pg: Manual.Page, new: Boolean, mode: Mode) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFFBEBC4), Color(0xFFE0BE7C))))
                .border(2.dp, MFrameDark.copy(alpha = 0.8f), CircleShape), contentAlignment = Alignment.Center) {
                Image(painterResource(pg.icon), null, Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("PAGE $n", color = MAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, style = MLnum)
                Text(pg.title, color = MInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 29.sp)
            }
            if (new) Text("NEW", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(MNew).padding(horizontal = 8.dp, vertical = 2.dp))
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(MRule))
        Spacer(Modifier.height(10.dp))
        Text(pg.lead, color = MInk, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 25.sp,
            style = MLnum, modifier = Modifier.padding(bottom = 10.dp))
        pg.blocks.forEach { b ->
            when (b) {
                is Manual.Block.P -> Text(b.text, color = MInk, fontSize = 16.sp, lineHeight = 24.sp, style = MLnum,
                    modifier = Modifier.padding(bottom = 10.dp))
                is Manual.Block.Sub -> Text(b.text, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    fontSize = 20.sp, modifier = Modifier.padding(top = 2.dp, bottom = 4.dp))
                is Manual.Block.Points -> Column(Modifier.padding(bottom = 8.dp)) { b.items.forEach { Point(it) } }
                is Manual.Block.Says -> Box(Modifier.padding(top = 2.dp, bottom = 6.dp)) { GogoSays(b.text, lastOfRun = true) }
                Manual.Block.Modes -> ModesSideBySide(mode)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("✦   ✦   ✦", color = MFrameGold, fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun Point(text: String) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text("✦", color = MAmber, fontSize = 12.sp, modifier = Modifier.width(18.dp).padding(top = 4.dp))
        Text(text, color = MInk, fontSize = 16.sp, lineHeight = 23.sp, style = MLnum)
    }
}

/** A page the player hasn't reached yet. */
@Composable
private fun LockedPageView(n: Int) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(MRule.copy(alpha = 0.6f))
                .border(2.dp, MSoft.copy(alpha = 0.35f), CircleShape), contentAlignment = Alignment.Center) {
                Text("?", color = MSoft.copy(alpha = 0.6f), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("PAGE $n", color = MSoft.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, style = MLnum)
                Text("???", color = MInk.copy(alpha = 0.35f), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 29.sp)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("This page opens when Gogo gets this far. Keep playing.", color = MSoft, fontFamily = Cormorant,
            fontStyle = FontStyle.Italic, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Text("✦   ✦   ✦", color = MFrameGold.copy(alpha = 0.6f), fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

/** Focus and Explore side by side, the mode that is on now marked. */
@Composable
private fun ModesSideBySide(mode: Mode) {
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ModeCard("Focus", R.drawable.ui_ic_quill, "Gogo studies and purifies.", mode == Mode.FOCUS, Manual.FOCUS_POINTS, Modifier.weight(1f))
        ModeCard("Explore", R.drawable.ui_ic_steps, "Gogo searches and walks.", mode == Mode.EXPLORE, Manual.EXPLORE_POINTS, Modifier.weight(1f))
    }
}

@Composable
private fun ModeCard(name: String, icon: Int, lead: String, on: Boolean, points: List<String>, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.35f))
        .border(if (on) 2.dp else 1.dp, if (on) Parch.Accent else MRule, RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(icon), null, Modifier.size(24.dp))
            Spacer(Modifier.width(6.dp))
            Text(name, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            if (on) Text("  · on now", color = Parch.Accent, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Text(lead, color = MInk, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        points.forEach { p ->
            Row(Modifier.padding(vertical = 3.dp)) {
                Text("•", color = Parch.Gold, fontSize = 15.sp, modifier = Modifier.width(12.dp))
                Text(p, color = MInk, fontSize = 15.sp, lineHeight = 21.sp, style = MLnum)
            }
        }
    }
}

/**
 * The manual's scroll bar (Raphael: "very visible"): a dark wooden groove with gold caps and a gold thumb with
 * grip lines. Drag the thumb, or tap the groove to jump there.
 */
@Composable
fun ManualScrollBar(scroll: ScrollState, viewH: Int, modifier: Modifier) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.width(22.dp)) {
        val trackH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val content = (scroll.maxValue + viewH).toFloat().coerceAtLeast(1f)
        val minThumb = with(density) { 44.dp.toPx() }
        val thumbH = (trackH * (viewH / content)).coerceIn(minThumb.coerceAtMost(trackH), trackH)
        val thumbY = if (scroll.maxValue <= 0) 0f else (trackH - thumbH) * scroll.value / scroll.maxValue
        val perPx = if (trackH > thumbH) scroll.maxValue / (trackH - thumbH) else 0f
        Box(Modifier.fillMaxSize()
            .pointerInput(perPx) {
                detectVerticalDragGestures { change, dy ->
                    change.consume()
                    scope.launch { scroll.scrollBy(dy * perPx) }
                }
            }
            .pointerInput(trackH, thumbH, scroll.maxValue) {
                detectTapGestures { o ->
                    val f = ((o.y - thumbH / 2) / (trackH - thumbH).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    scope.launch { scroll.animateScrollTo((f * scroll.maxValue).roundToInt()) }
                }
            }) {
            // The groove, with a gold cap at each end.
            Box(Modifier.align(Alignment.Center).width(8.dp).fillMaxHeight().clip(RoundedCornerShape(4.dp))
                .background(Brush.horizontalGradient(listOf(MFrameDark, Color(0xFF8A6438), MFrameDark))))
            Box(Modifier.align(Alignment.TopCenter).size(12.dp).clip(CircleShape).background(MFrameGold).border(1.dp, MFrameDark, CircleShape))
            Box(Modifier.align(Alignment.BottomCenter).size(12.dp).clip(CircleShape).background(MFrameGold).border(1.dp, MFrameDark, CircleShape))
            // The thumb.
            Box(Modifier.align(Alignment.TopCenter).offset { IntOffset(0, thumbY.roundToInt()) }
                .width(20.dp).height(with(density) { thumbH.toDp() })
                .shadow(4.dp, RoundedCornerShape(10.dp)).clip(RoundedCornerShape(10.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFB8862E), Color(0xFFF6D98A), Color(0xFFB8862E))))
                .border(1.5.dp, MFrameDark, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) { Box(Modifier.width(9.dp).height(2.dp).clip(RoundedCornerShape(1.dp)).background(MFrameDark.copy(alpha = 0.7f))) }
                }
            }
        }
    }
}

/**
 * A scrolling column with the manual's gold scroll bar on its right, shown only when the content doesn't fit
 * (Raphael, 2026-12-11: every quest window needs a visible scroll bar). Takes the height it is given.
 */
@Composable
fun BarScrollColumn(modifier: Modifier, scroll: ScrollState = rememberScrollState(), content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    var viewH by remember { mutableIntStateOf(0) }
    Row(modifier) {
        // The edges fade where more text waits (Raphael's build 205: a half-cut line at the bottom read as garbage).
        Box(Modifier.weight(1f).fillMaxHeight().onSizeChanged { viewH = it.height }
            .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val f = 26.dp.toPx()
                if (scroll.canScrollForward) drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - f, endY = size.height),
                    blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                if (scroll.canScrollBackward) drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = f),
                    blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
            }) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll), content = content)
        }
        if (scroll.maxValue > 0) {
            Spacer(Modifier.width(6.dp))
            ManualScrollBar(scroll, viewH, Modifier.fillMaxHeight())
        }
    }
}

/**
 * The "?" beside the switch that opens the manual. Bigger than the other small buttons and always ringed in gold, so
 * it reads as the place to learn the game. It pulses while the tutorial runs ([highlight]) and whenever a page is
 * waiting to be read ([unread]), which also puts a red dot on it.
 */
@Composable
fun ModesHelpButton(modifier: Modifier = Modifier, highlight: Boolean = false, unread: Boolean = false, onClick: () -> Unit) {
    val pulsing = highlight || unread
    val pulse = if (pulsing) {
        rememberInfiniteTransition(label = "help").animateFloat(0f, 1f,
            infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "glow").value
    } else 0f
    Box(modifier.size(54.dp), contentAlignment = Alignment.Center) {
        // A steady gold halo, brighter and breathing when something is new.
        Box(Modifier.size((42 + (if (pulsing) 12 * pulse else 0f)).dp).clip(CircleShape)
            .background(Color(0xFFFFD45A).copy(alpha = if (pulsing) 0.22f + 0.38f * (1f - pulse) else 0.2f)))
        Box(Modifier.size(38.dp).shadow(4.dp, CircleShape).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFFBEBC4), Color(0xFFE2C185))))
            .border(2.dp, Color(0xFFB07A22), CircleShape).clickable(onClick = onClick),
            contentAlignment = Alignment.Center) {
            Text("?", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        }
        if (unread) NewDot(Modifier.align(Alignment.TopEnd).offset(x = (-1).dp, y = 1.dp), size = 16.dp)
    }
}
