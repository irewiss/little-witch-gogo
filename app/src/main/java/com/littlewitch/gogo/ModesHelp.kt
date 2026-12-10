package com.littlewitch.gogo

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * What Focus and Explore do (Raphael, 2026-12-09: "it is not clear which mode does what"). Opened from the "?"
 * beside the switch. Plain sentences, side by side, the current mode marked.
 */
@Composable
fun ModesHelp(current: Mode, onClose: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        ScrollWindow(Modifier.widthIn(max = 640.dp).fillMaxWidth(0.82f).fillMaxHeight(0.9f)
            .clickable(remember { MutableInteractionSource() }, null) {}, padH = 16.dp, padV = 14.dp) {
            Text("Focus and Explore", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("The switch at the bottom left tells Gogo what to do while the app is open. You can change it at any time.",
                color = Parch.Ink.copy(alpha = 0.8f), fontFamily = Cormorant, fontSize = 15.sp, lineHeight = 17.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f).verticalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ModeColumn("Focus", R.drawable.ui_ic_quill, "Gogo stays home and studies.", current == Mode.FOCUS, listOf(
                    "Time with the app open raises her Research level. If you allow screen time, time in your other apps counts too, up to 6 hours a day.",
                    "Every 10 minutes of research purifies one red crystal into a turquoise one. Turquoise crystals mend the Scenes at their Magic Circle.",
                    "Brews in the cauldron only bubble in Focus.",
                    "When the phone charges, she naps.",
                ), Modifier.weight(1f))
                ModeColumn("Explore", R.drawable.ui_ic_steps, "Gogo goes out and looks around.", current == Mode.EXPLORE, listOf(
                    "If the Scene she is in hides a red crystal that blocks the next Scene, she searches for it first. That opens the next Scene.",
                    "When every Scene of the Location is open, she walks the Trails. Her steps raise her Explorer level, grow the ley lines toward new Locations, find items and open the daily chests.",
                    "With the phone still, she walks on her own: up to 6,000 steps a day (90 minutes). When those are used up, shake the phone and she teleports to another Scene.",
                    "Your real steps always count, with no daily limit, and they count 25% more. When you walk with the phone, she switches to Explore by herself, and back to Focus after the walk.",
                ), Modifier.weight(1f))
            }
            Box(Modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.Center) {
                ScrollButton("Got it", main = true, onClick = onClose)
            }
        }
    }
}

@Composable
private fun ModeColumn(name: String, icon: Int, lead: String, on: Boolean, points: List<String>, modifier: Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(icon), null, Modifier.size(24.dp))
            Spacer(Modifier.width(6.dp))
            Text(name, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            if (on) Text("  · on now", color = Parch.Accent, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Text(lead, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(4.dp))
        points.forEach { p ->
            Row(Modifier.padding(vertical = 2.dp)) {
                Text("•", color = Parch.Gold, fontSize = 15.sp, modifier = Modifier.width(12.dp))
                Text(p, color = Parch.Ink, fontFamily = Cormorant, fontSize = 15.sp, lineHeight = 17.sp)
            }
        }
    }
}

/** The small "?" beside the switch that opens [ModesHelp]. */
@Composable
fun ModesHelpButton(modifier: Modifier = Modifier, highlight: Boolean = false, onClick: () -> Unit) {
    // Gold-beige with a brown "?" (Raphael, 2026-12-10); a gold glow pulses around it until the tutorial is over.
    val pulse = if (highlight) {
        val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "help")
        t.animateFloat(0f, 1f, androidx.compose.animation.core.infiniteRepeatable<Float>(
            androidx.compose.animation.core.tween<Float>(1100), androidx.compose.animation.core.RepeatMode.Reverse), label = "glow").value
    } else 0f
    Box(modifier.size(40.dp), contentAlignment = Alignment.Center) {
        if (highlight) Box(Modifier.size((30 + 10 * pulse).dp).clip(CircleShape)
            .background(Color(0xFFFFD45A).copy(alpha = 0.25f + 0.35f * (1f - pulse))))
        Box(Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFEBD3A0))
            .border(1.5.dp, Color(0xFFB07A22), CircleShape).clickable(onClick = onClick),
            contentAlignment = Alignment.Center) {
            Text("?", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
