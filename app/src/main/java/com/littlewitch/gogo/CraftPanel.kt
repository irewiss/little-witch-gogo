package com.littlewitch.gogo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Lnum = TextStyle(fontFeatureSettings = "lnum")
private val Short = Color(0xFFB3261E)

/** The cauldron, the shelf of finished brews, and the recipe book. [tick] changes whenever any of it does. */
@Composable
fun CraftPanel(tick: Int, turquoise: Int, onBrew: (Recipe) -> Unit, onUse: (Recipe) -> Unit, onClose: () -> Unit,
               focus: Recipe? = null, onItem: (String) -> Unit = {},
               /** The crafting lesson's line, shown at the top of the recipes, and the recipe it is about. */
               tutorialNote: String? = null, tutorialFocus: Recipe? = null,
               /** The lesson wants Use on the shelf now (else Brew on the recipe): the small finger points there. */
               tutorialUse: Boolean = false,
               /** The crafting lesson is over: the finger points at ✕ to close the window. */
               tutorialClose: Boolean = false) {
    val ctx = LocalContext.current
    val brewing = remember(tick) { Craft.brewing(ctx) }
    val left = remember(tick) { Craft.brewLeft(ctx) }
    val shelf = remember(tick) { Craft.shelf(ctx) }
    val found = remember(tick) { Discoveries.found(ctx) }
    val have = remember(tick) { Loot.counts(ctx) }
    val boost = remember(tick) { GogoLog.brewBoost(ctx) }
    val fresh = remember(tick) { Craft.fresh(ctx) }
    BigPanel("Crafting", onClose, pointClose = tutorialClose) {
        Row(Modifier.fillMaxSize()) {
            // Left: cauldron, crystals, shelf, active effects.
            Column(Modifier.width(250.dp).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Heading("The cauldron")
                if (brewing != null) {
                    Text(brewing.name, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    GoldBar(1f - left.toFloat() / brewing.brewMin, BarColor.TEAL, height = 10.dp)
                    Text("${Story.duration(left)} of Focus left. " +
                        if (GogoLog.mode(ctx) == Mode.EXPLORE) "Paused while Gogo explores: it bubbles again in Focus." else "It only bubbles while Gogo researches.",
                        color = Parch.Ink.copy(alpha = 0.7f), fontSize = 12.sp, style = Lnum)
                } else {
                    Text("Empty and a little sad. Pick a recipe on the right.", color = Parch.Ink.copy(alpha = 0.7f), fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ui_ic_crystal), null, Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("$turquoise turquoise crystals", color = Parch.Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, style = Lnum)
                }
                Text("Explore finds the ingredients and the red crystals; Focus purifies them and brews.",
                    color = Parch.Ink.copy(alpha = 0.6f), fontSize = 11.sp, fontStyle = FontStyle.Italic)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Heading("The shelf")
                    // A brew finished since Craft was last closed.
                    if (fresh) { Spacer(Modifier.width(6.dp)); NewDot(size = 12.dp) }
                }
                if (shelf.isEmpty()) {
                    Text("Nothing brewed yet.", color = Parch.Ink.copy(alpha = 0.6f), fontSize = 13.sp)
                }
                shelf.forEach { (r, n) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("${r.name}${if (n > 1) " ×$n" else ""}", color = Parch.Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, style = Lnum)
                            Text(r.effectText, color = Parch.Accent, fontSize = 11.sp, style = Lnum)
                        }
                        if (r == tutorialFocus && tutorialUse) TapFinger()
                        SmallButton("Use", true, glow = r == tutorialFocus) { onUse(r) }
                    }
                }
                if (boost != null) {
                    Spacer(Modifier.height(4.dp))
                    Heading("Active")
                    Text("Research +${boost.first}% for ${Story.duration(boost.second)} more of Focus", color = Parch.Accent, fontSize = 12.sp, style = Lnum)
                }
            }
            Spacer(Modifier.width(16.dp))
            // Right: the recipe book.
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Heading("Recipes")
                Text("New recipes come from Research: tea blends and potion recipes in the Grimoire. The ones still locked are listed at the bottom.",
                    color = Parch.Ink.copy(alpha = 0.6f), fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                tutorialNote?.let { note ->
                    Text(note, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(HudBrown.copy(alpha = 0.92f))
                            .border(1.5.dp, Parch.Gold, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp))
                    Spacer(Modifier.height(6.dp))
                }
                // The trail snack first (Raphael, 2026-12-10), the Turquoise Infusion right under it once found
                // (Raphael, 2026-12-11; hidden before: no discovery teaches it), then what Gogo knows, then the locked ones.
                val order = remember(found, tick) {
                    Craft.recipes.filter { it.id != Tutorial.INFUSION || Craft.known(ctx, it, found) }
                        .sortedBy { r -> if (r.id == "trailSnack") 0 else if (r.id == Tutorial.INFUSION) 1 else if (Craft.known(ctx, r, found)) 2 else 3 }
                }
                // Opened from the Grimoire: scroll to that recipe and outline it.
                val list = rememberLazyListState()
                LaunchedEffect(focus) { focus?.let { f -> order.indexOf(f).takeIf { it >= 0 }?.let { list.scrollToItem(it) } } }
                androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
                    LazyColumn(state = list, verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(end = 10.dp)) {
                        itemsIndexed(order) { _, r ->
                            RecipeCard(r, Craft.known(ctx, r, found), have, turquoise, brewing == null, r == focus || r == tutorialFocus, onItem,
                                tutorial = r == tutorialFocus, point = r == tutorialFocus && !tutorialUse) { onBrew(r) }
                        }
                    }
                    ScrollBar(list, Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(5.dp))
                }
            }
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(text, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp)
}

/** A thin scroll bar beside a list: the thumb's size and place follow the visible part. Hidden when all of it fits. */
@Composable
private fun ScrollBar(list: androidx.compose.foundation.lazy.LazyListState, modifier: Modifier) {
    val info = list.layoutInfo
    val total = info.totalItemsCount
    val visible = info.visibleItemsInfo.size
    if (total == 0 || visible >= total) return
    androidx.compose.foundation.Canvas(modifier) {
        val track = size.height
        val thumb = (track * visible / total).coerceAtLeast(24.dp.toPx())
        val first = list.firstVisibleItemIndex + (info.visibleItemsInfo.firstOrNull()?.let { -it.offset.toFloat() / it.size.coerceAtLeast(1) } ?: 0f)
        val top = ((track - thumb) * (first / (total - visible).coerceAtLeast(1))).coerceIn(0f, track - thumb)
        drawRoundRect(Parch.Ink.copy(alpha = 0.12f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width / 2))
        drawRoundRect(Parch.Gold, topLeft = androidx.compose.ui.geometry.Offset(0f, top),
            size = androidx.compose.ui.geometry.Size(size.width, thumb), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width / 2))
    }
}

/**
 * A small pointing finger just left of the button the crafting lesson wants tapped (Raphael, 2026-12-11). It bobs
 * toward the button like the big tutorial finger, and goes away when the lesson moves on.
 */
@Composable
private fun TapFinger() {
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "tapFinger")
    val dx by t.animateFloat(initialValue = 0f, targetValue = 5f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween<Float>(500),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse), label = "dx")
    PointerHand(90f, 24.dp, Modifier.padding(end = 2.dp).offset { androidx.compose.ui.unit.IntOffset(dx.dp.roundToPx(), 0) })
}

@Composable
private fun SmallButton(text: String, enabled: Boolean, glow: Boolean = false, onClick: () -> Unit) {
    Text(text, color = if (enabled) HudCream else Parch.Ink.copy(alpha = 0.4f), fontSize = 13.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(16.dp))
            .then(if (glow && enabled) Modifier.border(2.dp, Color(0xFFFFD45A), RoundedCornerShape(16.dp)) else Modifier)
            .background(if (enabled) HudBrown else Parch.Ink.copy(alpha = 0.08f))
            .clickable(onClick = debounced(onClick))
            .padding(horizontal = 14.dp, vertical = 5.dp))
}

@Composable
private fun RecipeCard(r: Recipe, known: Boolean, have: Map<String, Int>, turquoise: Int, cauldronFree: Boolean, focused: Boolean,
                       onItem: (String) -> Unit, tutorial: Boolean = false, point: Boolean = false, onBrew: () -> Unit) {
    val ctx = LocalContext.current
    val left = remember(r, have, cauldronFree) { Craft.leftToday(ctx, r) }
    val short = r.ingredients.any { (id, n) -> (have[id] ?: 0) < n } || turquoise < r.turquoise || (left == 0 && !tutorial)
    /** The greyed Brew button was tapped: say what's missing. */
    var why by remember(r, have, turquoise, cauldronFree) { mutableStateOf(false) }
    Row(
        // A little darker than the parchment, so each card stands out (Raphael, 2026-12-10).
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Parch.Ink.copy(alpha = if (focused) 0.18f else 0.11f))
            .border(if (focused) 2.dp else 1.dp, if (focused) Parch.Title else Parch.Gold.copy(alpha = 0.75f), RoundedCornerShape(10.dp)).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(if (r.kind == "Tea") R.drawable.item_moonmint else if (r.kind == "Snack") R.drawable.item_acorn else R.drawable.ui_ic_craft),
            null, Modifier.size(40.dp).alpha(if (known) 1f else 0.3f))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            if (!known) {
                Text("??? · ${r.kind}", color = Parch.Ink.copy(alpha = 0.5f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("A ${r.kind.lowercase()} discovery in the Grimoire will teach it. Research levels bring discoveries.",
                    color = Parch.Ink.copy(alpha = 0.5f), fontSize = 12.sp)
                return@Column
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(r.name, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.width(6.dp))
                Text("${r.kind} · ${Story.duration(r.brewMin.toLong())} to brew" + (left?.let { " · $it of ${r.perDay} left today" } ?: ""),
                    color = Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp, style = Lnum)
            }
            Text(r.effectText, color = Parch.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, style = Lnum)
            Text(r.note, color = Parch.Ink.copy(alpha = 0.7f), fontSize = 11.sp, fontStyle = FontStyle.Italic, maxLines = 2)
            Spacer(Modifier.height(3.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                r.ingredients.forEach { (id, n) ->
                    val h = have[id] ?: 0
                    // Tap an ingredient to see it in the Inventory.
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { onItem(id) }) {
                        Image(painterResource(itemIcon(id)), null, Modifier.size(24.dp))
                        Text("$h/$n", color = if (h >= n) Parch.Ink else Short, fontSize = 12.sp, fontWeight = FontWeight.Bold, style = Lnum)
                    }
                }
                if (r.turquoise > 0) Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ui_ic_crystal), null, Modifier.size(20.dp))
                    Text("$turquoise/${r.turquoise}", color = if (turquoise >= r.turquoise) Parch.Ink else Short, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, style = Lnum)
                }
            }
            if (why) {
                val missing = r.ingredients.mapNotNull { (id, n) ->
                    (n - (have[id] ?: 0)).takeIf { it > 0 }?.let { k -> "$k more ${Loot.items.firstOrNull { it.id == id }?.name ?: id}" }
                } + listOfNotNull((r.turquoise - turquoise).takeIf { it > 0 }?.let { "$it more turquoise crystal${if (it > 1) "s" else ""}" })
                Text(
                    if (!cauldronFree) "The cauldron is busy. Wait for the current brew to finish."
                    else if (left == 0) "That's ${r.perDay} today already. More tomorrow!"
                    else "Needs " + missing.joinToString(", ") + ".",
                    color = Short, fontSize = 12.sp, fontWeight = FontWeight.Bold, style = Lnum)
            }
        }
        if (known) {
            Spacer(Modifier.width(6.dp))
            val can = cauldronFree && !short
            if (point && can) TapFinger()
            SmallButton(if (!cauldronFree) "Busy" else "Brew", can, glow = tutorial) { if (can) onBrew() else why = true }
        }
    }
}
