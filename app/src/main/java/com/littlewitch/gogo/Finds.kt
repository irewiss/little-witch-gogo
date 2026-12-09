package com.littlewitch.gogo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The "Found!" pop-up (Raphael, 2026-12-09): every item gained shows here, and everything gained
 * together shares ONE pop-up with one icon per item. When it closes, Gogo reacts ([Story.afterFind]).
 * [finds]: each item found, and whether it was the first one ever.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FindScroll(finds: List<Pair<Item, Boolean>>, onClose: () -> Unit, onItem: (Item) -> Unit) {
    // Same item twice: one icon with ×2. Best rarity first.
    val groups = remember(finds) {
        finds.groupBy { it.first }.map { (item, l) -> Triple(item, l.size, l.any { it.second }) }
            .sortedWith(compareByDescending<Triple<Item, Int, Boolean>> { it.first.rarity }.thenByDescending { it.third })
    }
    val anyNew = groups.any { it.third }
    val single = groups.size == 1
    val pop = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        Sound.play(Sound.Sfx.FOUND)
        pop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
    }
    val ink = TextStyle(color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "lnum")
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        // Fixed height per case (the scroll art needs one); the middle scrolls when it doesn't fit,
        // so a short landscape phone never cuts the button off.
        val h = when {
            single -> 400.dp
            groups.size <= 4 -> 380.dp
            else -> 560.dp
        }
        ScrollWindow(
            Modifier.scale(pop.value).widthIn(max = 620.dp).fillMaxWidth(if (single) 0.52f else 0.7f)
                .heightIn(max = h).fillMaxHeight(0.92f)
                .clickable(remember { MutableInteractionSource() }, null) {},
            padH = 18.dp, padV = 18.dp,
        ) {
            val title = when {
                single && anyNew -> "A new find!"
                anyNew -> "Found, and something new!"
                else -> "Found!"
            }
            Text(title, style = ink.copy(color = Parch.Title, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 26.sp),
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            val sources = groups.map { it.first.source }.toSet()
            Text(
                when {
                    sources.size > 1 -> "On the Trail and between the pages"
                    Source.STUDY in sources -> "Between the pages of her books"
                    else -> "On the Trail"
                },
                style = ink.copy(fontStyle = FontStyle.Italic, fontSize = 14.sp, color = Parch.Ink.copy(alpha = 0.7f)),
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (single) {
                    val (item, n, new) = groups[0]
                    FindIcon(item, n, new, 120.dp) { onItem(item) }
                    Spacer(Modifier.height(6.dp))
                    Text(item.name, style = ink.copy(color = item.rarity.ink, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 22.sp),
                        textAlign = TextAlign.Center)
                    Text(item.rarity.label, style = ink.copy(fontSize = 13.sp, color = item.rarity.ink.copy(alpha = 0.8f)))
                    Spacer(Modifier.height(4.dp))
                    Text("“${item.flavor}”", style = ink.copy(fontStyle = FontStyle.Italic, fontSize = 15.sp, lineHeight = 17.sp),
                        textAlign = TextAlign.Center)
                } else {
                    val size = if (groups.size <= 4) 84.dp else 64.dp
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        groups.forEach { (item, n, new) ->
                            Column(Modifier.width(size + 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                FindIcon(item, n, new, size) { onItem(item) }
                                Spacer(Modifier.height(3.dp))
                                Text(item.name, style = ink.copy(color = item.rarity.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                    lineHeight = 13.sp), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Tap an item to see it in the Inventory.", style = ink.copy(fontSize = 12.sp, color = Parch.Ink.copy(alpha = 0.55f)),
                    textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                ScrollButton(if (finds.size == 1) "Keep it" else "Keep them", main = true, onClick = onClose)
            }
        }
    }
}

@Composable
private fun FindIcon(item: Item, count: Int, new: Boolean, size: Dp, onClick: () -> Unit) {
    val glow = Color(item.rarity.color)
    Box(
        Modifier.size(size).clip(RoundedCornerShape(14.dp))
            .background(
                if (item.rarity >= Rarity.UNCOMMON) Brush.radialGradient(listOf(glow.copy(alpha = 0.35f), Color.Transparent))
                else Brush.radialGradient(listOf(Parch.Ink.copy(alpha = 0.08f), Parch.Ink.copy(alpha = 0.04f)))
            )
            .border(1.5.dp, item.rarity.ink.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(itemIcon(item.id)), item.name, Modifier.fillMaxSize(0.82f))
        if (new) Text("NEW", color = HudCream, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFC0392B)).padding(horizontal = 5.dp, vertical = 1.dp))
        if (count > 1) Text("×$count", color = Parch.Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = "lnum"),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 3.dp))
    }
}
