package com.littlewitch.gogo

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Ink colours for text on the parchment windows (2026-12-07: windows look like old scrolls, text areas stay clean). */
object Parch {
    val Ink = Color(0xFF3B2418)
    val Title = Color(0xFF7A3E12)
    val Accent = Color(0xFF2B7A68)
    val Gold = Color(0xFFB07A22)
}

/**
 * A worn parchment sheet between two rolled ends. The worn, stained part is the rim;
 * the middle is clean paper where the text goes ([content] is padded into it).
 */
@Composable
fun ScrollWindow(
    modifier: Modifier,
    roller: Dp = 30.dp,
    padH: Dp = 30.dp,
    padV: Dp = 22.dp,
    wrap: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    // [wrap]: the height follows the text (no fixed height, no empty paper, nothing can overflow).
    Box(modifier) {
        Image(painterResource(R.drawable.ui_scroll_sheet), null,
            Modifier.matchParentSize().padding(horizontal = roller * 0.5f, vertical = 8.dp), contentScale = ContentScale.FillBounds)
        Box(Modifier.matchParentSize()) {
            Image(painterResource(R.drawable.ui_scroll_roller), null,
                Modifier.align(Alignment.CenterStart).width(roller).fillMaxHeight(), contentScale = ContentScale.FillBounds)
            Image(painterResource(R.drawable.ui_scroll_roller), null,
                Modifier.align(Alignment.CenterEnd).width(roller).fillMaxHeight(), contentScale = ContentScale.FillBounds)
        }
        Column(Modifier.then(if (wrap) Modifier else Modifier.fillMaxSize()).padding(horizontal = roller + padH, vertical = padV), content = content)
    }
}

/**
 * WINDOW RULE (Raphael, 2026-12-16): buttons are part of the window frame, never part of the text. Only the body
 * scrolls, with a visible scrollbar; the buttons ([WindowButtons]) stay below it, always on screen.
 *
 * Use inside a [ScrollWindow] (or any Column with a height limit): the body takes the room the buttons leave.
 * [fill] true keeps the buttons at the bottom of a fixed-height window; false lets a window that wraps its text
 * end right under the text.
 */
@Composable
fun ColumnScope.ScrollBody(
    modifier: Modifier = Modifier,
    fill: Boolean = false,
    state: ScrollState = rememberScrollState(),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.weight(1f, fill = fill).fillMaxWidth().scrollbar(state).verticalScroll(state).padding(end = 12.dp),
        horizontalAlignment = horizontalAlignment, content = content)
}

/** A scrollbar on the right edge, shown only when there is more to read (a thin track and a brown thumb). */
fun Modifier.scrollbar(state: ScrollState): Modifier = drawWithContent {
    drawContent()
    val max = state.maxValue
    if (max <= 0 || max == Int.MAX_VALUE) return@drawWithContent
    val w = 5.dp.toPx(); val x = size.width - w
    val view = size.height
    val thumb = (view * view / (view + max)).coerceAtLeast(24.dp.toPx())
    val y = (view - thumb) * state.value / max
    drawRoundRect(Parch.Ink.copy(alpha = 0.12f), Offset(x, 0f), Size(w, view), CornerRadius(w / 2, w / 2))
    drawRoundRect(HudBrown.copy(alpha = 0.8f), Offset(x, y), Size(w, thumb), CornerRadius(w / 2, w / 2))
}

/** The button row of a window, under its [ScrollBody]: always visible, centred. */
@Composable
fun WindowButtons(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically, content = content)
}

/**
 * A small yes/no question on a scroll, over a dimmed screen. Tapping outside counts as [no].
 * [yes] is the main button; [no] cancels.
 */
@Composable
fun ConfirmScroll(question: String, detail: String?, yes: String, no: String, onYes: () -> Unit, onNo: () -> Unit,
                  height: androidx.compose.ui.unit.Dp? = null) {
    // One answer per question: a double tap must not answer twice, and a tap on Yes then the backdrop must not
    // answer both. A plain flag, so two taps in the same frame both see it.
    val answered = remember(question, detail) { booleanArrayOf(false) }
    val yesOnce = { if (!answered[0]) { answered[0] = true; onYes() } }
    val noOnce = { if (!answered[0]) { answered[0] = true; onNo() } }
    // It pops in like the other windows (a question that just appears reads as a glitch); 0.45 dim fades in with it.
    val appear = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) { Sfx.play(R.raw.sfx_page1, 0.35f); appear.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 620f)) }
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f * appear.value.coerceIn(0f, 1f)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = noOnce).safe(),
        contentAlignment = Alignment.Center,
    ) {
        // Sized to its text (a fixed height clipped the buttons with big system text), never wider than the screen.
        ScrollWindow(Modifier.width(460.dp.coerceAtMost(maxWidth - 24.dp))
            .then(if (height != null) Modifier.height(height.coerceAtMost(maxHeight - 24.dp)) else Modifier.heightIn(min = 150.dp, max = maxHeight - 24.dp))
            .graphicsLayer { val v = appear.value; scaleX = 0.9f + 0.1f * v; scaleY = scaleX; alpha = v.coerceIn(0f, 1f) }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, wrap = height == null) {
            ScrollBody(fill = height != null) {
                Text(question, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(22),
                    lineHeight = tsp(26), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                if (detail != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(detail, color = Parch.Ink.copy(alpha = 0.85f), fontSize = tsp(15), lineHeight = tsp(19), textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth())
                }
            }
            WindowButtons(Modifier.padding(top = 4.dp)) {
                ScrollButton(no, main = false, onClick = noOnce)
                ScrollButton(yes, main = true, onClick = yesOnce)
            }
        }
    }
}

@Composable
fun ScrollButton(text: String, main: Boolean, glow: Boolean = false, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    // Squash while held, springy release: a button that moves under the finger feels pressed.
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.9f else 1f, spring(dampingRatio = 0.4f, stiffness = 700f), label = "btnPress")
    Box(Modifier.scale(press)) {
    if (glow) Glow()
    Text(text, color = if (main) HudCream else Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp,
        modifier = Modifier.clip(RoundedCornerShape(18.dp))
            .background(if (main) HudBrown else Parch.Ink.copy(alpha = 0.1f))
            .clickable(interactionSource = src, indication = null, onClick = debounced(onClick))
            .padding(horizontal = 18.dp, vertical = 10.dp))
    }
}

/**
 * The same tap twice in quick succession counts once (a shaky double tap, or a tap that lands while the screen is
 * still changing). For buttons that spend, start or use something.
 */
@Composable
fun debounced(onClick: () -> Unit, ms: Long = 600L): () -> Unit {
    val last = remember { longArrayOf(Long.MIN_VALUE / 2) }
    val current by rememberUpdatedState(onClick)
    val view = androidx.compose.ui.platform.LocalView.current
    return remember {
        {
            val t = android.os.SystemClock.uptimeMillis()
            // Every button clicks (Raphael, 2026-12-15); SoundPool follows the phone's media volume.
            if (t - last[0] >= ms) { last[0] = t; Sfx.play(R.raw.sfx_click, 0.5f); Haptic.tap(view); current() }
        }
    }
}
