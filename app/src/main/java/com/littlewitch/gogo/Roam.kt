package com.littlewitch.gogo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * "Where should Gogo explore?" (Raphael, 2026-12-11). Asked the first time Explore is turned on after the tutorial,
 * then remembered; tapping Explore while it is on, or the choice tag above the switch, asks again. The last answer is the bright button, so a player
 * who always picks the same one taps the same spot. A tap outside cancels: the switch stays as it was.
 */
@Composable
fun RoamAsk(loc: Location, nextScene: Place?, left: Int, last: Atlas.Roam?, onPick: (Atlas.Roam) -> Unit, onCancel: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onCancel)
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
        .clickable(remember { MutableInteractionSource() }, null, onClick = onCancel), contentAlignment = Alignment.Center) {
        ScrollWindow(Modifier.width(520.dp).height(290.dp).clickable(remember { MutableInteractionSource() }, null) {},
            padH = 22.dp, padV = 18.dp) {
            Text("Where should Gogo explore?", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            Spacer(Modifier.height(10.dp))
            // Raphael's own text (2026-12-11); his capitals mark the words to stress, shown here as key words.
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Option("Explore local area", "In Explore mode, Gogo will stick around and unlock new Scenes in this Location.",
                    main = last != Atlas.Roam.TRAIL, Modifier.weight(1f)) { onPick(Atlas.Roam.AREA) }
                Option("Explore a Trail", "Gogo will walk along a Ley Line. If she reaches a Location where all Scenes are unlocked, she will explore a new Ley Line.",
                    main = last == Atlas.Roam.TRAIL, Modifier.weight(1f)) { onPick(Atlas.Roam.TRAIL) }
            }
            Text("Gogo remembers your choice. Tap the tag above the switch to change it.", color = Parch.Ink.copy(alpha = 0.6f),
                fontFamily = Cormorant, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
        }
    }
}

@Composable
private fun Option(title: String, text: String, main: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Parch.Ink.copy(alpha = 0.07f)).clickable(onClick = debounced(onClick))
        .padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(keyWords(text, listOf("Ley Line", "Explore mode")), color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, lineHeight = 19.sp,
            textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        ScrollButton(title, main = main, onClick = onClick)
    }
}

/**
 * "Choose Gogo's next Ley Line" (Raphael, 2026-12-11). Every Scene around her is open and two or more Locations wait
 * in the fog: nothing is picked for the player. Steps walked meanwhile are saved for the line and count the moment a
 * Location is picked; finds and red crystals from those walks were already given on the way.
 */
@Composable
fun LineAsk(choices: List<Location>, saved: Long, span: Long, onPick: (Location) -> Unit, onLater: () -> Unit) {
    val nf = remember { java.text.NumberFormat.getIntegerInstance() }
    androidx.activity.compose.BackHandler(onBack = onLater)
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
        .clickable(remember { MutableInteractionSource() }, null, onClick = onLater), contentAlignment = Alignment.Center) {
        ScrollWindow(Modifier.width(520.dp).height(270.dp).clickable(remember { MutableInteractionSource() }, null) {},
            padH = 22.dp, padV = 18.dp) {
            Text("Choose Gogo's next Ley Line", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            Text(keyWords("Your steps are saved for it: ${nf.format(saved)} of ${nf.format(span)} steps!", listOf("Ley Line")),
                color = Parch.Ink, fontFamily = Cormorant, fontSize = 16.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                choices.forEach { loc ->
                    Option(loc.name, "The Ley Line grows toward ${loc.name}.", main = true, Modifier.weight(1f)) { onPick(loc) }
                }
            }
            Text("Later", color = Parch.Ink.copy(alpha = 0.6f), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().clickable(onClick = onLater).padding(top = 6.dp))
        }
    }
}
