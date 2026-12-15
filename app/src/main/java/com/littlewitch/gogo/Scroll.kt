package com.littlewitch.gogo

import androidx.compose.foundation.Image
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
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = noOnce),
        contentAlignment = Alignment.Center,
    ) {
        ScrollWindow(Modifier.width(460.dp).height(height ?: if (detail != null) 232.dp else 180.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) {
            Text(question, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            if (detail != null) {
                Spacer(Modifier.height(6.dp))
                Text(detail, color = Parch.Ink.copy(alpha = 0.75f), fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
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
