package com.littlewitch.gogo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.produceState
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val Lnum = TextStyle(fontFeatureSettings = "lnum")
private val GogoTeal = Color(0xFF1F8F86)
private val GogoEdge = Color(0xFF9FD3CB)
private val TagGold = Color(0xFFF2C46D)
// The Journal mock-up's colours.
private val Page = Color(0xFFF1E4C6)
private val Ink = Color(0xFF3A2A1C)
private val Soft = Color(0xFF6D5A45)
private val Rule = Color(0xFFD3BD92)
private val Bubble = Color(0xFFFFFAF0)
private val FrameGold = Color(0xFFD9B878)
private val FrameLight = Color(0xFFA27A46)
private val FrameDark = Color(0xFF6B4D2A)

/**
 * The story window (Raphael, 2026-12-09): important story beats play in a book page styled after the Grimoire
 * Journal mock-up. The place's painting fades into the parchment at the top, then the entry's title, the
 * chapter in italics and a thin rule. The narrator's lines are paragraphs; Gogo's lines are her bubbles. Each
 * tap or Next shows the next line, and earlier lines stay on the page. Skip ends the beat (the Journal keeps it).
 * It sits right of centre, so Gogo stays in sight on the left.
 *
 * [steps] are the lines shown so far (text, true for narration). [last] turns Next into "Close".
 */
@Composable
fun StoryScroll(title: String?, heroAsset: String?, steps: List<Pair<String, Boolean>>, last: Boolean,
                onNext: () -> Unit, onSkip: () -> Unit) {
    val ctx = LocalContext.current
    val tap = remember { MutableInteractionSource() }
    val hero by produceState<ImageBitmap?>(null, heroAsset) {
        value = heroAsset?.let { withContext(Dispatchers.IO) { loadThumb(ctx, it) } }
    }
    Row(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(tap, null, onClick = onNext),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.weight(0.17f))
        Box(Modifier.weight(0.8f).fillMaxHeight(0.92f)) {
            // The frame: dark wood, a gold rim, then the page.
            Box(Modifier.fillMaxSize().shadow(14.dp, RoundedCornerShape(10.dp)).clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(FrameLight, FrameDark, FrameLight))).padding(6.dp)
                .border(2.dp, FrameGold, RoundedCornerShape(6.dp)).padding(2.dp).clip(RoundedCornerShape(5.dp))
                .background(Page)) {
                Column(Modifier.fillMaxSize()) {
                    val scroll = rememberScrollState()
                    LaunchedEffect(steps.size) {
                        delay(60) // let the new line be measured first
                        scroll.animateScrollTo(scroll.maxValue)
                    }
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {
                        // The painting, fading into the paper; the title sits on the fade.
                        Box(Modifier.fillMaxWidth().height(96.dp)) {
                            hero?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.35f to Color.Transparent, 1f to Page)))
                            if (title != null) {
                                Text(title, color = Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 32.sp,
                                    lineHeight = 34.sp, style = Lnum, maxLines = 2,
                                    modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 18.dp))
                            }
                        }
                        Column(Modifier.padding(horizontal = 18.dp)) {
                            Text(Chapter.TITLE, color = Soft, fontFamily = Cormorant, fontStyle = FontStyle.Italic, fontSize = 18.sp)
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
                            Spacer(Modifier.height(10.dp))
                            steps.forEachIndexed { i, (text, narration) ->
                                key(i) {
                                    FadeIn {
                                        if (narration) Narration(text)
                                        else GogoSays(text, lastOfRun = i == steps.lastIndex || steps[i + 1].second)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ScrollButton("Skip", main = false, onClick = onSkip)
                        Spacer(Modifier.weight(1f))
                        ScrollButton(if (last) "Close" else "Next ▸", main = true, onClick = onNext)
                    }
                }
            }
            // The book's spindles, left and right, as in the mock-up.
            Spindle(Modifier.align(Alignment.CenterStart).offset(x = (-6).dp))
            Spindle(Modifier.align(Alignment.CenterEnd).offset(x = 6.dp))
        }
        Spacer(Modifier.weight(0.03f))
    }
}

@Composable
private fun Spindle(modifier: Modifier) {
    Box(modifier.width(12.dp).fillMaxHeight(1f).padding(vertical = 0.dp).clip(RoundedCornerShape(6.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFF5A3D20), Color(0xFFA27A46), Color(0xFF5A3D20)))))
}

@Composable
private fun FadeIn(content: @Composable () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(450)) }
    Box(Modifier.alpha(a.value)) { content() }
}

@Composable
private fun Narration(text: String) {
    Text(text, color = Ink, fontSize = 16.sp, lineHeight = 25.sp, style = Lnum, modifier = Modifier.padding(bottom = 12.dp))
}

/** One of Gogo's lines: her bubble with a little tail on the left; the last of a run gets the teal edge. */
@Composable
internal fun GogoSays(text: String, lastOfRun: Boolean) {
    val edge = if (lastOfRun) GogoTeal else GogoEdge
    Box(Modifier.padding(start = 12.dp, bottom = 7.dp)) {
        Box(Modifier.offset(x = (-5).dp, y = 13.dp).size(10.dp).rotate(45f).background(Bubble)
            .border(if (lastOfRun) 2.dp else 1.5.dp, edge))
        Text(text, color = Ink, fontSize = 15.sp, lineHeight = 21.sp, style = Lnum,
            modifier = Modifier.widthIn(max = 560.dp).clip(RoundedCornerShape(14.dp)).background(Bubble)
                .border(if (lastOfRun) 2.dp else 1.5.dp, edge, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

/** "New quest" / "Quest updated": waits on the main screen, glowing, until the player taps it to read the quest. */
@Composable
fun QuestTag(label: String, modifier: Modifier, sub: String = "Tea for Two · tap to read", onOpen: () -> Unit) {
    val glow by rememberInfiniteTransition(label = "quest").animateFloat(
        0.35f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "questGlow")
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(HudBrown.copy(alpha = 0.95f))
            .border(2.dp, TagGold.copy(alpha = glow), RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen).padding(horizontal = 20.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("✦ $label ✦", color = TagGold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text(sub, color = HudCream, fontSize = 12.sp)
    }
}
