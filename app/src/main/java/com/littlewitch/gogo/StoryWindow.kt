package com.littlewitch.gogo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Lnum = TextStyle(fontFeatureSettings = "lnum")
private val GogoTeal = Color(0xFF1F8F86)
private val GogoEdge = Color(0xFF9FD3CB)
private val TagGold = Color(0xFFF2C46D)

/**
 * The story window (Raphael, 2026-12-09): important story beats play on a scroll, apart from her everyday
 * bubbles. The narrator's lines are in italics; Gogo's lines carry her name. Each tap shows the next line,
 * and the earlier ones stay on the page so the player can read back.
 *
 * [steps] are the lines shown so far (text, true for narration). [last] turns the button into "Close".
 */
@Composable
fun StoryScroll(title: String?, steps: List<Pair<String, Boolean>>, last: Boolean, onTap: () -> Unit) {
    val tap = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).clickable(tap, null, onClick = onTap),
        contentAlignment = Alignment.Center,
    ) {
        ScrollWindow(Modifier.widthIn(max = 640.dp).fillMaxWidth(0.76f).fillMaxHeight(0.9f), padH = 20.dp, padV = 16.dp) {
            Text(Chapter.TITLE.uppercase(), color = Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp, letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            if (title != null) {
                Text(title, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 24.sp,
                    textAlign = TextAlign.Center, style = Lnum, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Parch.Ink.copy(alpha = 0.2f)))
            val scroll = rememberScrollState()
            LaunchedEffect(steps.size) {
                delay(60) // let the new line be measured first
                scroll.animateScrollTo(scroll.maxValue)
            }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(vertical = 8.dp)) {
                steps.forEachIndexed { i, (text, narration) ->
                    key(i) { FadeIn { if (narration) Narration(text) else GogoSays(text, firstOfRun = i == 0 || steps[i - 1].second) } }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tap anywhere to go on", color = Parch.Ink.copy(alpha = 0.5f), fontSize = 12.sp)
                ScrollButton(if (last) "Close" else "Next ▸", main = true, onClick = onTap)
            }
        }
    }
}

@Composable
private fun FadeIn(content: @Composable () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(450)) }
    Box(Modifier.alpha(a.value)) { content() }
}

@Composable
private fun Narration(text: String) {
    Text(text, color = Parch.Ink.copy(alpha = 0.85f), fontFamily = Cormorant, fontStyle = FontStyle.Italic, fontSize = 19.sp,
        lineHeight = 26.sp, textAlign = TextAlign.Center, style = Lnum,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp))
}

@Composable
private fun GogoSays(text: String, firstOfRun: Boolean) {
    Column(Modifier.fillMaxWidth().padding(top = if (firstOfRun) 6.dp else 2.dp, bottom = 4.dp)) {
        if (firstOfRun) {
            Text("Gogo", color = GogoTeal, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                modifier = Modifier.padding(start = 6.dp, bottom = 2.dp))
        }
        Text(text, color = Parch.Ink, fontSize = 15.5.sp, lineHeight = 21.sp, style = Lnum,
            modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFFAF0))
                .border(1.5.dp, GogoEdge, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

/** "New quest" / "Quest updated": waits on the main screen, glowing, until the player taps it to read the quest. */
@Composable
fun QuestTag(label: String, modifier: Modifier, onOpen: () -> Unit) {
    val glow by rememberInfiniteTransition(label = "quest").animateFloat(
        0.35f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "questGlow")
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(HudBrown.copy(alpha = 0.95f))
            .border(2.dp, TagGold.copy(alpha = glow), RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen).padding(horizontal = 20.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("✦ $label ✦", color = TagGold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text("Tea for Two · tap to read", color = HudCream, fontSize = 12.sp)
    }
}
