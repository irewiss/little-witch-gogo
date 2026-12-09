package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat

private val PanelBg = Color(0xFF2A1B3D)
private val PanelGold = Color(0xFFF2C46D)
private val PanelPaper = Color(0xFFFFF8EC)
private val Lnum = TextStyle(fontFeatureSettings = "lnum")
/** Turns the turquoise crystal icon red, keeping its shading. */
private val RedCrystal = ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix(floatArrayOf(
    0f, 1f, 0f, 0f, 0f,
    0.55f, 0f, 0f, 0f, 0f,
    0.55f, 0f, 0f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f,
)))

/** Icon for each item, from Raphael's two item packs (2026-12-05). */
@DrawableRes
fun itemIcon(id: String): Int = when (id) {
    "pebble" -> R.drawable.item_pebble
    "acorn" -> R.drawable.item_acorn
    "twig" -> R.drawable.item_twig
    "leaf" -> R.drawable.item_leaf
    "moss" -> R.drawable.item_moss
    "moonmint" -> R.drawable.item_moonmint
    "ribbon" -> R.drawable.item_ribbon
    "feather" -> R.drawable.item_feather
    "starAnise" -> R.drawable.item_star_anise
    "snailShell" -> R.drawable.item_snail_shell
    "fireflyJar" -> R.drawable.item_firefly_jar
    "gigglecap" -> R.drawable.item_gigglecap
    "dullShard" -> R.drawable.item_dull_shard
    "mapCorner" -> R.drawable.item_map_corner
    "statueTear" -> R.drawable.item_statue_tear
    "cloudWool" -> R.drawable.item_cloud_wool
    "templeBell" -> R.drawable.item_temple_bell
    "singingShard" -> R.drawable.item_singing_shard
    "dragonScale" -> R.drawable.item_dragon_scale
    "firstCrystalSplinter" -> R.drawable.item_first_crystal
    "inkBlot" -> R.drawable.item_ink_blot
    "bookmark" -> R.drawable.item_bookmark
    "doodle" -> R.drawable.item_doodle
    "teaRecipe" -> R.drawable.item_tea_recipe
    "notes" -> R.drawable.item_notes
    "spellPage" -> R.drawable.item_spell_page
    "crystalMoods" -> R.drawable.item_crystal_moods
    "purifyRite" -> R.drawable.item_purify_rite
    "letter" -> R.drawable.item_letter
    "tradeLedger" -> R.drawable.item_trade_ledger
    "lostSpell" -> R.drawable.item_lost_spell
    "spectacles" -> R.drawable.item_spectacles
    "ashBead" -> R.drawable.item_ash_bead
    "wick" -> R.drawable.item_wick
    "seaGlass" -> R.drawable.item_sea_glass
    "nameStone" -> R.drawable.item_name_stone
    "readingLens" -> R.drawable.item_reading_lens
    "redPieces" -> R.drawable.item_red_pieces
    "cuttingGrove" -> R.drawable.item_cutting_grove
    "cuttingSky" -> R.drawable.item_cutting_sky
    "cuttingTemple" -> R.drawable.item_cutting_temple
    else -> R.drawable.ui_ic_book_open
}

@DrawableRes
fun discoveryIcon(k: DKind): Int = when (k) {
    DKind.SPELL -> R.drawable.ui_ic_grimoire
    DKind.LORE -> R.drawable.ui_ic_book_open
    DKind.MEMORY -> R.drawable.item_singing_shard
    DKind.POSTCARD -> R.drawable.item_map_corner
    DKind.POTION -> R.drawable.ui_ic_craft
    DKind.ARCANA -> R.drawable.item_dull_shard
    DKind.SKILL -> R.drawable.ui_ic_progress
    DKind.TEA -> R.drawable.item_moonmint
    DKind.CREATURE -> R.drawable.item_feather
    DKind.CONSTELLATION -> R.drawable.ui_ic_star
    DKind.STORY -> R.drawable.ui_ic_book_open
}

/** Large centred window used by the Inventory and the Grimoire. */
@Composable
fun BigPanel(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        ScrollWindow(
            Modifier.fillMaxWidth(0.92f).fillMaxHeight(0.95f).pointerInput(Unit) { detectTapGestures { } },
            padH = 26.dp, padV = 16.dp,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Parch.Title, fontSize = 26.sp, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Text("✕", color = Parch.Ink, fontSize = 22.sp, modifier = Modifier.clickable(onClick = onClose).padding(8.dp))
            }
            content()
        }
    }
}

/** One level with its bar, for the portrait column. */
@Composable
private fun LevelBlock(name: String, lv: Levels.Lv, unit: String, color: BarColor) {
    val nf = remember { NumberFormat.getIntegerInstance() }
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(name, color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                modifier = Modifier.weight(1f), style = Lnum)
            Text("Lv ${lv.level}", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp, style = Lnum)
        }
        GoldBar(lv.frac, color, height = 10.dp)
        Text(if (lv.max) "Max level for the demo!" else "${nf.format(lv.intoLevel)} / ${nf.format(lv.span)} $unit to level ${lv.level + 1}",
            color = Parch.Ink.copy(alpha = 0.65f), fontSize = 11.sp, style = Lnum)
    }
}

/** Gogo in a round frame with her two levels. */
@Composable
fun GogoPortrait(explore: Levels.Lv, research: Levels.Lv, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val idle = remember { SpriteBank.frames(ctx, Anim.IDLE)[0] }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(104.dp).clip(CircleShape).background(PanelPaper.copy(alpha = 0.92f))
                .border(3.dp, HudGoldLine, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // The figure sits in the lower part of the 512 px frame: zoom in a little.
            Image(idle, null, Modifier.size(150.dp).padding(top = 22.dp), contentScale = ContentScale.Fit)
        }
        Text("Gogo", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        LevelBlock("Exploration", explore, "steps", BarColor.TEAL)
        LevelBlock("Research", research, "min", BarColor.AMBER)
    }
}

// ---------------------------------------------------------------- Inventory

@Composable
private fun CrystalRow(@DrawableRes icon: Int, filter: ColorFilter?, n: Int, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Image(painterResource(icon), null, Modifier.size(26.dp),
            colorFilter = filter)
        Spacer(Modifier.width(6.dp))
        Text("$n", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp, style = Lnum)
        Spacer(Modifier.width(6.dp))
        Text(label, color = Parch.Ink.copy(alpha = 0.75f), fontSize = 12.sp)
    }
}

@Composable
fun InventoryPanel(found: Map<Item, Int>, known: Set<Item>, explore: Levels.Lv, research: Levels.Lv, reds: Int, turquoise: Int, newIds: Set<String>,
                   onClose: () -> Unit, startOn: Item? = null, crystalsNew: Boolean = false) {
    var selected by remember { mutableStateOf<Item?>(startOn ?: known.filter { it.id in newIds }.maxByOrNull { it.rarity } ?: known.maxByOrNull { it.rarity }) }
    /** Filter tabs: everything, recipe ingredients, or the finds from her books. */
    var tab by remember { mutableStateOf(0) }
    // Dots stay on while the Inventory is open; they clear when it closes (GogoScreen.seeInventory).
    /** The item held down: shown big, with its story on a small scroll. */
    var held by remember { mutableStateOf<Item?>(null) }
    BackHandler(enabled = held != null) { held = null }
    Box(Modifier.fillMaxSize()) {
    BigPanel("Inventory", onClose) {
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.width(178.dp).fillMaxHeight().verticalScroll(rememberScrollState())) {
                GogoPortrait(explore, research, Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Crystals", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (crystalsNew) { Spacer(Modifier.width(6.dp)); NewDot(size = 12.dp) }
                }
                CrystalRow(R.drawable.ui_ic_crystal, RedCrystal, reds, "red, to purify")
                CrystalRow(R.drawable.ui_ic_crystal, null, turquoise, "purified")
                Text("Research purifies one red crystal every 10 min.", color = Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Ingredients", "Books").forEachIndexed { i, label ->
                        val on = i == tab
                        Text(label, color = if (on) HudCream else Parch.Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) Parch.Title else Parch.Ink.copy(alpha = 0.1f))
                                .clickable { tab = i }.padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text("${known.size} of ${Loot.items.count { it.tier == 0 || it in known }} found · hold an item to look closer", color = Parch.Ink.copy(alpha = 0.7f),
                        fontSize = 12.sp, style = Lnum, maxLines = 1)
                }
                Spacer(Modifier.height(4.dp))
                val ingredients = remember { Craft.recipes.flatMap { r -> r.ingredients.map { it.first } }.toSet() }
                val ordered = remember(tab) {
                    Loot.items.sortedWith(compareBy<Item> { it.source }.thenBy { it.rarity }).filter {
                        // Items from later in the story stay off the shelf until found.
                        (it.tier == 0 || it in known) &&
                        when (tab) { 1 -> it.id in ingredients; 2 -> it.source != Source.WALK; else -> true }
                    }
                }
                LazyVerticalGrid(
                    GridCells.Adaptive(58.dp),
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(ordered) { item ->
                        ItemSlot(item, found[item] ?: 0, item in known, item == selected, item.id in newIds,
                            onHold = { selected = item; held = item }) { selected = item }
                    }
                }
                Spacer(Modifier.height(6.dp))
                ItemDetail(selected, selected?.let { found[it] } ?: 0, selected != null && selected in known)
            }
        }
    }
    held?.let { ItemZoom(it, found[it] ?: 0, it in known) { held = null } }
    }
}

/** An item up close: the icon large, its story on a small scroll. Tap anywhere to put it back. */
@Composable
private fun ItemZoom(item: Item, count: Int, known: Boolean, onClose: () -> Unit) {
    val have = known
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                    drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(
                        listOf(Color(item.rarity.color).copy(alpha = 0.45f), Color.Transparent)), size.minDimension / 2)
                }
                Image(painterResource(itemIcon(item.id)), item.name, Modifier.size(200.dp).alpha(if (have) 1f else 0.35f),
                    colorFilter = if (have) null else ColorFilter.tint(Color(0xFF0E0816)))
            }
            Spacer(Modifier.width(8.dp))
            ScrollWindow(Modifier.width(420.dp).height(270.dp), roller = 22.dp, padH = 16.dp, padV = 18.dp) {
                Text(if (have) item.name else "???", color = if (have) item.rarity.ink else Parch.Ink.copy(alpha = 0.6f),
                    fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp, style = Lnum, maxLines = 2)
                Text(item.rarity.label + (if (item.source == Source.WALK) " · found outside" else " · found in a book") +
                    if (count > 1) " · ×$count" else "", color = Parch.Ink.copy(alpha = 0.6f), fontSize = 12.sp, style = Lnum)
                Spacer(Modifier.height(6.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text(
                        if (have) item.lore else if (item.source == Source.WALK) "Not found yet. Keep walking!" else "Not found yet. Gogo needs more research time.",
                        color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 21.sp,
                        fontStyle = FontStyle.Italic,
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemSlot(item: Item, count: Int, known: Boolean, selected: Boolean, isNew: Boolean, onHold: () -> Unit, onClick: () -> Unit) {
    val have = known
    val edge = if (have) item.rarity.ink else Parch.Ink.copy(alpha = 0.15f)
    Box(
        Modifier.aspectRatio(1f).clip(RoundedCornerShape(10.dp))
            .background(if (selected) Parch.Ink.copy(alpha = 0.18f) else Parch.Ink.copy(alpha = 0.07f))
            .border(if (selected) 2.dp else 1.dp, if (selected) Parch.Title else edge.copy(alpha = if (have) 0.7f else 1f), RoundedCornerShape(10.dp))
            .pointerInput(item) { detectTapGestures(onTap = { onClick() }, onLongPress = { onHold() }) },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painterResource(itemIcon(item.id)), null, Modifier.fillMaxSize(0.72f).alpha(if (have) 1f else 0.35f),
            colorFilter = if (have) null else ColorFilter.tint(Color(0xFF0E0816))
        )
        if (!have) Text("?", color = Parch.Ink.copy(alpha = 0.5f), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (isNew) NewDot(Modifier.align(Alignment.TopEnd).padding(2.dp), size = 13.dp)
        if (count > 1 || (known && count == 0)) {
            Text("×$count", color = Parch.Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold, style = Lnum,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 4.dp, bottom = 1.dp))
        }
    }
}

@Composable
private fun ItemDetail(item: Item?, count: Int, known: Boolean) {
    Row(
        Modifier.fillMaxWidth().height(76.dp).clip(RoundedCornerShape(12.dp)).background(Parch.Ink.copy(alpha = 0.07f)).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item == null) {
            Text("Nothing on the shelf yet. Go for a walk, or keep Gogo company while she does her research.",
                color = Parch.Ink.copy(alpha = 0.8f), fontSize = 13.sp)
            return@Row
        }
        val have = known
        Image(painterResource(itemIcon(item.id)), null, Modifier.size(56.dp).alpha(if (have) 1f else 0.3f),
            colorFilter = if (have) null else ColorFilter.tint(Color(0xFF0E0816)))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(if (have) item.name else "???", color = if (have) item.rarity.ink else Parch.Ink.copy(alpha = 0.6f),
                fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(item.rarity.label + (if (item.source == Source.WALK) " · found outside" else " · found in a book") +
                (if (count > 1) " · ×$count" else "") + " · hold an item to read its story",
                color = Parch.Ink.copy(alpha = 0.55f), fontSize = 11.sp, style = Lnum, maxLines = 1)
            // Ingredients say what they go into (secret recipes stay secret).
            val ctx = LocalContext.current
            val usedIn = remember(item) {
                Craft.recipes.filter { r -> r.ingredients.any { it.first == item.id } }
                    .map { r -> if (Craft.known(ctx, r)) r.name else "a recipe not yet found" }.distinct()
            }
            if (usedIn.isNotEmpty()) {
                Text("Used in: " + usedIn.joinToString(", "), color = Parch.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Text(if (have) item.flavor else if (item.source == Source.WALK) "Not found yet. Keep walking!" else "Not found yet. Gogo needs more research time.",
                color = Parch.Ink.copy(alpha = 0.85f), fontSize = 13.sp, maxLines = if (usedIn.isNotEmpty()) 1 else 2)
        }
    }
}

// ---------------------------------------------------------------- Grimoire (discoveries)

internal fun loadThumb(ctx: Context, path: String): ImageBitmap? = try {
    ctx.assets.open(path).use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 4 })?.asImageBitmap()
    }
} catch (e: Exception) { null }

@Composable
fun GrimoirePanel(foundIds: List<String>, explore: Levels.Lv, research: Levels.Lv, newIds: Set<String>,
                  onClose: () -> Unit, startOn: Discovery? = null, onBrew: (Recipe) -> Unit = {},
                  /** Chapter 1: the Story section (2026-12-09). */
                  storyNew: Set<String> = emptySet(), storyTick: Int = 0, startStory: String? = null,
                  onReplay: (List<List<String>>) -> Unit = {}, onGive: () -> Unit = {}) {
    val ctx0 = LocalContext.current
    val have = remember(foundIds) { foundIds.toSet() }
    // The Story tab opens first when the story has something new (or a chapter page was asked for).
    var story by remember {
        mutableStateOf(startOn?.kind == DKind.STORY || startStory != null ||
            (startOn == null && foundIds.none { it in newIds } && Chapter.started(ctx0) && storyNew.isNotEmpty()))
    }
    val firstNew = foundIds.lastOrNull { it in newIds }?.let { Discoveries.byId(it) }
    var kind by remember { mutableStateOf(startOn?.kind ?: firstNew?.kind ?: foundIds.lastOrNull()?.let { Discoveries.byId(it)?.kind } ?: DKind.SPELL) }
    var selected by remember { mutableStateOf(startOn ?: firstNew ?: foundIds.lastOrNull()?.let { Discoveries.byId(it) }) }
    // Dots stay on while the Grimoire is open; they clear when it closes (GogoScreen.seeGrimoire).
    BigPanel("Grimoire", onClose) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (Chapter.started(ctx0)) Row(
                Modifier.clip(RoundedCornerShape(50)).background(if (story) Parch.Title else Parch.Ink.copy(alpha = 0.1f))
                    .clickable { story = true }.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(R.drawable.ui_ic_book_open), null, Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Story", color = if (story) HudCream else Parch.Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                if (storyNew.isNotEmpty()) { Spacer(Modifier.width(4.dp)); NewDot(size = 12.dp) }
            }
            DKind.entries.filter { it != DKind.STORY }.forEach { k ->
                val list = Discoveries.all.filter { it.kind == k }
                val n = list.count { it.id in have }
                val hasNew = list.any { it.id in newIds }
                val on = k == kind && !story
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(if (on) Parch.Title else Parch.Ink.copy(alpha = 0.1f))
                        .clickable { story = false; kind = k; selected = list.lastOrNull { it.id in newIds } ?: list.lastOrNull { it.id in have } }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painterResource(discoveryIcon(k)), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${k.plural} $n/${list.size}", color = if (on) HudCream else Parch.Ink, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, style = Lnum)
                    if (hasNew) { Spacer(Modifier.width(4.dp)); NewDot(size = 12.dp) }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        if (story) {
            StoryBook(startStory ?: startOn?.takeIf { it.kind == DKind.STORY }?.id, storyNew, onReplay, storyTick, onGive)
            return@BigPanel
        }
        if (have.isEmpty()) {
            Text(
                "Nothing here yet. Each time Gogo's Research level goes up (Research Lv ${research.level} now, " +
                    "${research.span - research.intoLevel} min to go), she discovers something: a spell, a page of the story, " +
                    "a freed memory, a postcard, a potion, a rune, a skill, a tea, a creature or a constellation.",
                color = Parch.Ink.copy(alpha = 0.8f), fontSize = 14.sp
            )
            return@BigPanel
        }
        Row(Modifier.fillMaxSize()) {
            val list = Discoveries.all.filter { it.kind == kind }
            LazyColumn(Modifier.width(200.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(list) { d ->
                    val got = d.id in have
                    val on = d == selected
                        Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(if (on) Parch.Ink.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable(enabled = got) { selected = d }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (got) d.title else "???",
                            color = if (got) Parch.Ink else Parch.Ink.copy(alpha = 0.35f),
                            fontSize = 14.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (d.id in newIds) { Spacer(Modifier.width(6.dp)); NewDot(size = 12.dp) }
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            val d = selected?.takeIf { it.kind == kind && it.id in have }
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                if (d == null) {
                    Text("Gogo hasn't found any ${kind.plural.lowercase()} yet.", color = Parch.Ink.copy(alpha = 0.7f), fontSize = 14.sp)
                    return@Column
                }
                Text(d.kind.label, color = Parch.Title.copy(alpha = 0.8f), fontSize = 12.sp, fontStyle = FontStyle.Italic)
                Text(d.title, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 24.sp, style = Lnum)
                Spacer(Modifier.height(6.dp))
                val place = d.place
                if (place != null) {
                    val ctx = LocalContext.current
                    val thumb by produceState<ImageBitmap?>(null, place) { value = withContext(Dispatchers.IO) { loadThumb(ctx, place.asset) } }
                    Box(
                        Modifier.fillMaxWidth(0.8f).aspectRatio(place.width.toFloat() / place.height)
                            .clip(RoundedCornerShape(6.dp)).background(PanelPaper).padding(6.dp)
                    ) {
                        thumb?.let { Image(it, d.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Text(d.text, color = Parch.Ink, fontSize = 15.sp, lineHeight = 21.sp,
                    fontStyle = if (d.kind == DKind.MEMORY) FontStyle.Italic else FontStyle.Normal)
                // A tea or potion page: straight to the recipe in the Craft window.
                Craft.recipes.firstOrNull { it.unlock == d.id }?.let { r ->
                    Spacer(Modifier.height(8.dp))
                    Text("Brew it · ${r.name}", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(HudBrown).clickable { onBrew(r) }
                            .padding(horizontal = 14.dp, vertical = 5.dp))
                }
            }
        }
    }
}

/** Small card that pops up when a discovery happens; tap to open the Grimoire. */
@Composable
fun DiscoveryToast(d: Discovery, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).background(PanelBg.copy(alpha = 0.95f))
            .border(2.dp, PanelGold, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(discoveryIcon(d.kind)), null, Modifier.size(34.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text("New discovery · ${d.kind.label}", color = PanelGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(d.title, color = Color.White, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp,
                textAlign = TextAlign.Start, style = Lnum)
            Text("Tap to open the Grimoire", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
        }
    }
}

/** Small card when a brew is ready on the shelf; tap to open the Craft window. */
@Composable
fun BrewReadyToast(r: Recipe, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).background(PanelBg.copy(alpha = 0.95f))
            .border(2.dp, PanelGold, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(if (r.kind == "Tea") R.drawable.item_moonmint else if (r.kind == "Snack") R.drawable.item_acorn else R.drawable.ui_ic_craft),
            null, Modifier.size(34.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text("Ready on the shelf · ${r.kind}", color = PanelGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(r.name, color = Color.White, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp, style = Lnum)
            Text("Tap to use it", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
        }
    }
}

/** Small card when a new Location or Hidden Scene opens; tap to see it on the map. */
@Composable
fun PlaceToast(loc: Location, headline: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).background(PanelBg.copy(alpha = 0.95f))
            .border(2.dp, PanelGold, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(R.drawable.item_map_corner), null, Modifier.size(34.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(headline, color = PanelGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(loc.name, color = Color.White, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp, style = Lnum)
            Text("Tap to see it on the map", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
        }
    }
}
