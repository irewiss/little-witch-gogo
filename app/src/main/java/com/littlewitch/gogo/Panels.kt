package com.littlewitch.gogo

import androidx.compose.foundation.Image
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.composed
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Keeps HUD and windows clear of a camera cutout. The game draws under it (shortEdges), and in landscape the
 * punch hole sits on the left or right edge, right where the To-Go List, the menu and the close buttons are.
 */
fun Modifier.safe(): Modifier = this.composed { windowInsetsPadding(WindowInsets.displayCutout) }

/** "Large" text setting: window text only (concept v3). */
val LocalTextScale = compositionLocalOf { 1f }

@Composable
fun tsp(n: Int): TextUnit = (n * LocalTextScale.current).sp

@Composable
fun Title(text: String) = Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(24),
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    Flourish(Modifier.padding(bottom = 4.dp))
}

@Composable
fun Body(text: String, modifier: Modifier = Modifier, center: Boolean = false, size: Int = 16) =
    Text(rich(text), fontSize = tsp(size), lineHeight = tsp(size + 4), modifier = modifier, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
        textAlign = if (center) TextAlign.Center else TextAlign.Start)

/** A parchment window over a dimmed screen. Tapping outside closes it. It opens with a small spring and a page
 *  sound (juice: a window that pops in reads as a thing you opened, not a screen that changed). */
@Composable
fun Modal(onClose: () -> Unit, width: Dp = 520.dp, height: Dp? = 330.dp, align: Alignment = Alignment.Center,
    buttons: (@Composable RowScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { Sfx.play(R.raw.sfx_page1, 0.35f); appear.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 620f)) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f * appear.value.coerceIn(0f, 1f)))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose).safe(),
        contentAlignment = align) {
        // Never wider or taller than the screen (a 640 x 360 phone, a notch, big system text): a window cut off at the
        // edge hides its buttons. Its content scrolls instead (review 2026-12-16).
        @Suppress("NAME_SHADOWING") val width = width.coerceAtMost(maxWidth - 24.dp)
        @Suppress("NAME_SHADOWING") val height = height?.coerceAtMost(maxHeight - 24.dp)
        val maxH = maxHeight - 24.dp
        // height null: the window is as tall as its content (no empty paper below).
        Box(Modifier.then(if (align == Alignment.Center) Modifier else Modifier.padding(top = 14.dp)).graphicsLayer {
            val v = appear.value
            scaleX = 0.9f + 0.1f * v; scaleY = 0.9f + 0.1f * v; alpha = v.coerceIn(0f, 1f)
        }) {
            if (height == null) ScrollWindow(Modifier.width(width).heightIn(max = maxH)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, wrap = true) {
                ScrollBody(content = content)
                buttons?.let { WindowButtons(content = it) }
            } else ScrollWindow(Modifier.width(width).height(height)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) {
                // Only the text scrolls; the buttons belong to the frame (WINDOW RULE, Scroll.kt).
                ScrollBody(fill = true, content = content)
                buttons?.let { WindowButtons(content = it) }
            }
            CloseSeal(Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = (-6).dp), onClose)
        }
    }
}

/** A soft golden pulse behind a button, drawn inside its Box. RULE (Raphael, 2026-12-15): every button the game
 *  asks the player to press for the first time glows; so do buttons with something waiting. */
@Composable
fun BoxScope.Glow() {
    val pulse by rememberInfiniteTransition(label = "glow").animateFloat(0.25f, 0.85f,
        infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "glow")
    Box(Modifier.matchParentSize().scale(1.12f, 1.35f).clip(RoundedCornerShape(28.dp))
        .background(Brush.radialGradient(listOf(Color(0xFFFFE08A).copy(alpha = pulse), Color(0x00FFE08A)))))
}

/** A round brown HUD button with a label. */
@Composable
fun HudButton(text: String, modifier: Modifier = Modifier, big: Boolean = false, dot: Boolean = false, glow: Boolean = false,
              icon: (@Composable (Modifier) -> Unit)? = null, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.94f else 1f, label = "hudPress")
    Box(modifier.scale(press)) {
        if (glow) Glow()
        Row(Modifier.shadow(3.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF6E0), HudParch)))
            .border(2.dp, HudGoldLine, RoundedCornerShape(22.dp)).clickable(interactionSource = src, indication = null, onClick = debounced(onClick))
            .padding(start = if (icon != null) (if (big) 12.dp else 8.dp) else (if (big) 22.dp else 14.dp), end = if (big) 22.dp else 14.dp,
                top = if (big) 8.dp else 5.dp, bottom = if (big) 8.dp else 5.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { icon(Modifier.size(if (big) 30.dp else 24.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = if (big) 22.sp else 17.sp,
                maxLines = 1, softWrap = false)
        }
        if (dot) NewDot(Modifier.align(Alignment.TopEnd).offset(x = 3.dp, y = (-3).dp))
    }
}

/** Round cream medallion with a gold frame, icon above the label: the old menu buttons (beige UI). */
@Composable
fun Medallion(icon: Int, label: String, size: Dp = 62.dp, dot: Boolean = false, compass: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    // Pressed: the medallion sinks in a little, like a real button (the earlier version had it).
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.88f else 1f, label = "medPress")
    Box(modifier.size(size).scale(press).clickable(interactionSource = src, indication = null, onClick = debounced(onClick)),
        contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.ui_medallion), null, Modifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(y = size * 0.02f)) {
            if (compass) CompassIcon(Modifier.size(size * 0.4f)) else Image(painterResource(icon), null, Modifier.size(size * 0.4f))
            Text(label, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                fontSize = maxOf(13f, size.value * if (label.length > 7) 0.17f else 0.19f).sp, lineHeight = maxOf(14f, size.value * 0.2f).sp, maxLines = 1, softWrap = false)
        }
        if (dot) NewDot(Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp))
    }
}

@Composable
fun ItemRow(icon: Int, name: String, detail: String, dim: Boolean = false, action: String? = null, onAction: (() -> Unit)? = null,
            actionModifier: Modifier = Modifier, extra: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).alpha(if (dim) 0.5f else 1f), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(icon), null, Modifier.size(42.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
            if (detail.isNotEmpty()) Text(rich(detail), fontSize = tsp(15), lineHeight = tsp(19))
            extra?.invoke()
        }
        if (action != null && onAction != null) Box(actionModifier) { ScrollButton(action, main = true, onClick = onAction) }
    }
}

fun costText(save: Save, cost: Map<String, Int>) = cost.entries.joinToString(" · ") { (k, v) ->
    val m = Materials.byId(k)
    "${m?.name ?: k} ${save.count(k)}/$v"
}

// ---------------------------------------------------------------- Menu

@Composable
fun MenuPanel(onPick: (String) -> Unit, onClose: () -> Unit) {
    Modal(onClose, width = 360.dp, height = 340.dp) {
        Title("Menu")
        Spacer(Modifier.height(8.dp))
        listOf("map" to "World map", "craft" to "Crafting", "decorate" to "Decorate", "album" to "Album",
            "journal" to "Journal", "settings" to "Settings").forEach { (id, label) ->
            Text(label, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(20),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = debounced({ onPick(id) })).padding(vertical = 6.dp),
                textAlign = TextAlign.Center)
        }
    }
}

// ---------------------------------------------------------------- Crafting

@Composable
fun CraftPanel(save: Save, ver: Int, onCraft: (Recipe) -> Boolean, onMade: (Recipe) -> Unit = {}, spot: (String) -> Modifier = { Modifier },
               onClose: () -> Unit) = Box(Modifier.fillMaxSize()) {
    var tab by remember { mutableStateOf("furniture") }
    // The recipe just made: its reveal plays over the window (ingredients swirl in, burst, result pops).
    var made by remember { mutableStateOf<Recipe?>(null) }
    Modal(onClose, width = 600.dp, height = 340.dp) {
        Title("Crafting")
        val busy = Recipes.byId(save.crafting)
        val ctx = androidx.compose.ui.platform.LocalContext.current
        // The status line (Raphael, 2026-12-18): after tapping Craft the player must see that it is queued.
        if (busy != null) QueueBanner(busy, Steps.pending(ctx).coerceAtLeast(0))
        else Body(if (tab == "furniture") (if (Game.buildsLater(save)) "Furniture is built during your next **Walk** or **Study**." else "Furniture is made at once.") else "Snacks are ready at once.", center = true, size = 15,
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(4.dp))
        val kinds = listOf("furniture" to RecipeKind.FURNITURE, "snacks" to RecipeKind.SNACK)
        FileTabs(kinds.map { (k, kind) ->
            val known = Recipes.all.filter { it.kind == kind && it.level <= save.level }
            FileTab(k, if (kind == RecipeKind.FURNITURE) "Furniture" else "Snacks", dot = known.any { save.canPay(it.cost) && !(kind == RecipeKind.FURNITURE && busy != null) })
        }, tab, { tab = it })
        Spacer(Modifier.height(6.dp))
        // Neat boxes: three cards to a row, icon on top, cost chips, one button at the bottom.
        Recipes.all.filter { it.kind == (if (tab == "furniture") RecipeKind.FURNITURE else RecipeKind.SNACK) }.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max).padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { r ->
                    val known = r.level <= save.level
                    val isBusy = busy?.id == r.id
                    val blocked = r.kind == RecipeKind.FURNITURE && busy != null
                    val can = known && save.canPay(r.cost) && !blocked
                    RecipeCard(Modifier.weight(1f).fillMaxHeight(), r, save, known, isBusy, blocked, can,
                        spot(r.id)) { if (made == null && onCraft(r)) made = r }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    made?.let { r -> MakeReveal(r, pouic = save.pouic, later = Game.buildsLater(save)) { made = null; onMade(r) } }
}

// ---------------------------------------------------------------- Album (collection with empty slots)

/** Where a material comes from, for the Album's hint line. */
private fun materialHow(id: String): String {
    val walks = World.locations.filter { id in it.materials }.map { "**${it.name}**" }
    val study = id in Materials.study
    return buildString {
        // Cleaning a place finds its town's materials (review 2026-12-25), so that comes first.
        // Twenty-four towns now: at most three names (the twig hint listed fifteen).
        val names = if (walks.size > 3) walks.take(3).joinToString(", ") + " and other towns" else walks.joinToString(" and ")
        if (walks.isNotEmpty()) append("Found when we clean places in $names, and on Walks there")
        if (study) append(if (walks.isNotEmpty()) ", and while you **Study**" else "Found while you **Study**")
        append(".")
    }
}

@Composable
fun AlbumPanel(save: Save, onClose: () -> Unit) {
    var tab by remember { mutableStateOf("furniture") }
    // What a tapped slot says: its name when it is yours, how to get it when it is still "???".
    var hint by remember { mutableStateOf<String?>(null) }
    Modal(onClose, width = 620.dp, height = 340.dp) {
        Title("Album")
        class Cell(val icon: Int, val name: String, val has: Boolean, val how: String)
        val cells = mapOf(
            "furniture" to Recipes.all.filter { it.kind == RecipeKind.FURNITURE }.map {
                Cell(it.icon, it.name, save.made(it.id), "Learned at **Witchcraft level ${it.level}**. Then I build it in **Crafting**.") },
            "stickers" to Stickers.all.map {
                Cell(it.icon, it.name, save.hasSticker(it.id), "Stickers come from a **Study** with no pause, a **7,000-step** day, three To-Go goals in a day, some **Witchcraft levels**, the **hard constellations** of the town quests, and **Pouic** when she loves you.") },
            "materials" to Materials.all.map { Cell(it.icon, "${it.name} ×${save.count(it.id)}", save.seen(it.id), materialHow(it.id)) },
            // Placeholder icon until the critter art: the Pen shows them moving.
            "critters" to Critters.all.map { Cell(R.drawable.item_snail_shell, it.name, save.hasCritter(it.id), it.where) },
        )
        val labels = mapOf("furniture" to "Furniture", "stickers" to "Stickers", "materials" to "Materials", "critters" to "Critters")
        // Counts on the tabs: the completionist's first question is "how many are left?".
        FileTabs(cells.map { (k, list) -> FileTab(k, "${labels[k]} ${list.count { it.has }}/${list.size}") }, tab, { tab = it; hint = null })
        Spacer(Modifier.height(6.dp))
        Body(hint ?: "Tap a **???** and I'll show you how to get it.", center = true, size = 14, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        cells.getValue(tab).chunked(6).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { c ->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { hint = if (c.has) "**${c.name}**" else c.how },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(54.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (c.has) Color(0x33F3D48A) else Parch.Ink.copy(alpha = 0.07f))
                            .border(if (c.has) 1.5.dp else 1.dp, if (c.has) HudGoldLine else Parch.Ink.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            if (c.has) Image(painterResource(c.icon), null, Modifier.size(46.dp))
                            else Text("?", color = Parch.Ink.copy(alpha = 0.35f), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }
                        Text(if (c.has) c.name else "???", color = Parch.Ink, fontSize = tsp(13), textAlign = TextAlign.Center, maxLines = 2, lineHeight = tsp(15))
                    }
                }
                repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

// ---------------------------------------------------------------- Journal (archive of check-ins)

@Composable
fun JournalPanel(save: Save, onClose: () -> Unit) {
    Modal(onClose, width = 600.dp, height = 340.dp) {
        Title("Journal")
        val dayFmt = remember { java.text.SimpleDateFormat("EEEE d MMMM", java.util.Locale.getDefault()) }
        val timeFmt = remember { java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()) }
        val log = save.log()
        if (log.isEmpty()) Body("Nothing yet. The places we clean and restore, our quests, walks and Study sessions appear here.", center = true, modifier = Modifier.fillMaxWidth())
        var lastDay = ""
        log.forEach { (t, title, detail) ->
            // One heading per day, like the pages of a diary.
            val day = dayFmt.format(java.util.Date(t))
            if (day != lastDay) {
                lastDay = day
                Text(day, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18),
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                Text(timeFmt.format(java.util.Date(t)), color = Parch.Ink.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, fontSize = tsp(14),
                    modifier = Modifier.width(46.dp).padding(top = 2.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(16))
                    Text(detail, color = Parch.Ink.copy(alpha = 0.85f), fontSize = tsp(15), lineHeight = tsp(19))
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Gogo's To-Go List

/** How to do a goal: the quest-step format (a goal line, then "↳" instructions). Each line says what really happens
 *  (review 2026-12-16): Gogo studies once the phone lies still a moment, the desk only where it stands, and the
 *  desk goal is done when she has built it. */
private fun howTo(k: Goals.Kind, deskPlaced: Boolean, deskBuilding: Boolean) = when (k) {
    Goals.Kind.STEPS -> "↳ Walk with your phone. The game can stay closed."
    // Study is timed now: touching the game is fine, leaving it pauses (StudyPick says the same).
    Goals.Kind.STUDY -> "↳ Tap **Study** and pick a time. Keep the game open." +
        (if (deskPlaced) "\n↳ Or tap my **study desk** in the **Atelier**." else "")
    Goals.Kind.DESK -> if (deskBuilding) "↳ I'm building it.\n↳ Walk or **Study**: it is ready when I'm back."
        else "↳ Open **Crafting** and tap **Craft** on the **Study desk**."
    Goals.Kind.CRAFT -> "↳ Open **Crafting** and pick a recipe."
    Goals.Kind.PLACE -> "↳ Open **Decorate** and tap a glowing **+**."
    Goals.Kind.TELEPORT -> "↳ Open the **Map**, tap another town, then **Teleport**."
    Goals.Kind.SEARCH -> "↳ Go there, **clean** it if it needs it, and draw the constellation of its **magic circle**."
    Goals.Kind.QUEST -> "↳ Open **Quests** in the menu and tap **Go**, or tap a **quest light** in a place."
}

/** Gogo's list: a parchment that drops down under its button (Raphael, 2026-12-14). Tap outside to close. */
@Composable
fun ListPanel(goals: List<Goals.Goal>, done: List<Boolean>, progress: List<Long>, doneToday: Int,
              onCollect: (Int) -> Unit, onGo: (Goals.Go) -> Unit, deskPlaced: Boolean = false, deskBuilding: Boolean = false, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)) {
        // Under the big button; never taller than the screen, whatever the text size (scrolls inside).
        ScrollWindow(Modifier.padding(start = 8.dp, top = 64.dp, bottom = 8.dp).widthIn(max = 760.dp).fillMaxWidth(0.8f).fillMaxHeight()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, padV = 14.dp) {
            ScrollBody(fill = true) {
                Text("My To-Go List!", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(28))
                // The list refills as goals are collected, so "4/3" could show: after the 3rd, the box is simply earned.
                // No "0/3" here: the list can hold fewer than 3 goals, and "/3" read as a count of the goals shown.
                Body(if (doneToday >= 3) "**Gift box** earned today! More goals still give **XP** and materials."
                    else "Finish **3 goals** today for a **gift box**! A new goal comes each time one is done. Done today: **$doneToday**.", size = 18)
                Spacer(Modifier.height(4.dp))
                goals.forEachIndexed { i, g ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text((if (done[i]) "✓ " else "") + g.text, color = if (done[i]) CallInk else Parch.Ink, fontFamily = Cormorant,
                                fontWeight = FontWeight.Bold, fontSize = tsp(23), lineHeight = tsp(27))
                            if (!done[i]) Body(howTo(g.kind, deskPlaced, deskBuilding), size = 18)
                            if (g.target > 1 && !done[i]) Text("   ${"%,d".format(progress[i].coerceIn(0, g.target))} / ${"%,d".format(g.target)}",
                                color = Parch.Ink.copy(alpha = 0.75f), fontSize = tsp(17))
                        }
                        if (done[i]) ScrollButton("Collect", main = true, glow = true) { onCollect(i) }
                        else ScrollButton("Go", main = false) { onGo(g.kind.go) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Study picker

@Composable
fun StudyPick(tutorialSeconds: Int?, onPick: (Int) -> Unit, onClose: () -> Unit) {
    Modal(onClose, width = 520.dp, height = null, buttons = {
        if (tutorialSeconds != null) ScrollButton(if (tutorialSeconds < 60) "$tutorialSeconds sec" else "${tutorialSeconds / 60} min", main = true, glow = true) { onPick(tutorialSeconds) }
        else Study.CHOICES.forEach { m -> ScrollButton("$m min", main = true) { onPick(m * 60) } }
    }) {
        Title("Study with me")
        // What happens, then what to do if it stops (review 2026-12-16: there was no Resume button to "resume any time").
        Body("I study until the time is up. Keep the game open: touching it is fine.", center = true, modifier = Modifier.fillMaxWidth())
        Body("Leaving the game pauses it. Come back and tap **Resume**.", center = true, modifier = Modifier.fillMaxWidth())
    }
}

// ---------------------------------------------------------------- Walk info

@Composable
fun WalkPanel(save: Save, stepsToday: Long, pending: Long, stepSource: String, onSeeWalk: (() -> Unit)?,
              onConnectHealth: (() -> Unit)?, onAllowSensor: (() -> Unit)?, onMap: () -> Unit, onClose: () -> Unit) {
    val noSource = stepSource.startsWith("nothing")
    Modal(onClose, width = 560.dp, height = null, buttons = {
        if (onSeeWalk != null) ScrollButton("See her walk", main = true, onClick = onSeeWalk)
        // "Choose where" opened the map's "Send my Walks here", hidden since 2026-12-25 (walks find things in Gogo's town).
        if (onConnectHealth != null) ScrollButton("Connect Health Connect", main = noSource && onAllowSensor == null, glow = noSource && onAllowSensor == null, onClick = onConnectHealth)
        if (onAllowSensor != null) ScrollButton("Allow step counter", main = noSource, glow = noSource, onClick = onAllowSensor)
    }) {
        Title("Walk")
        // Without a step source nothing counts: say so first, and make the button to fix it the main one (review 2026-12-16).
        val canAsk = onConnectHealth != null || onAllowSensor != null
        Body(when {
            noSource && canAsk -> "First, let the game count your **steps**: tap the glowing button below."
            noSource -> "This phone can't count steps. **Study** with me instead: it gives the same kinds of rewards!"
            else -> "Walk with your phone, the game can stay closed. I explore on my own!"
        }, center = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Body("Today: **${"%,d".format(stepsToday)} steps**. New since her last walk: **${"%,d".format(pending)}**.", center = true,
            modifier = Modifier.fillMaxWidth())
        // Steps count once a day (Raphael, 2026-12-22). Missed days wait; nothing is lost.
        Body("I come back from my walk every day at **${Steps.hourText(save)}**. Your steps wait for me until then.", center = true,
            size = 14, modifier = Modifier.fillMaxWidth())
        Body("I look for things around **${Game.walkTarget(save).name}**, where we are.", center = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        val given = save.milestonesGiven(dayKey())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
            World.MILESTONES.forEach { m ->
                val got = m in given || stepsToday >= m
                Text((if (got) "✓ " else "") + "%,d".format(m) + (if (m == 7_000L) " ♥" else ""), color = if (got) CallInk else Parch.Ink.copy(alpha = 0.6f),
                    fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(15),
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Parch.Ink.copy(alpha = 0.07f)).padding(horizontal = 8.dp, vertical = 3.dp))
            }
        }
        Body("Step goals of the day. **7,000** is the healthy day!", center = true, size = 13, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Body("Steps from: $stepSource", center = true, size = 13, modifier = Modifier.fillMaxWidth())
    }
}

// ---------------------------------------------------------------- Settings

@Composable
fun SettingsPanel(save: Save, onChanged: () -> Unit, onNotify: () -> Unit, onTestSteps: () -> Unit, onFinishStudy: () -> Unit, onNewGame: () -> Unit,
                  onClose: () -> Unit) {
    Modal(onClose, width = 560.dp, height = 330.dp) {
        Title("Settings")
        @Composable fun toggle(label: String, detail: String, on: Boolean, flip: () -> Unit) {
            Row(Modifier.fillMaxWidth().clickable(onClick = debounced({ flip(); onChanged() }, 250L)).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(label, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
                    Text(detail, color = Parch.Ink.copy(alpha = 0.85f), fontSize = tsp(14), lineHeight = tsp(18))
                }
                Spacer(Modifier.width(10.dp))
                ParchSwitch(on)
            }
        }
        // Only while Ley energy still opens a town (review 2026-12-25): otherwise the switch changes nothing anyone can see.
        if (World.leyMatters(save)) toggle("Study pays the same as walking", "For players who can't walk much: a Study minute gives 100 Ley energy.", save.studyEqual) { save.studyEqual = !save.studyEqual }
        toggle("Large text", "Bigger text in windows.", save.largeText) { save.largeText = !save.largeText }
        // The same Music slider as the story scenes' settings gear (one saved value).
        val ctx = androidx.compose.ui.platform.LocalContext.current
        var music by remember { mutableFloatStateOf(Prologue.music(ctx)) }
        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Music", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18), modifier = Modifier.width(90.dp))
            androidx.compose.material3.Slider(music, { music = it; Music.setMaster(ctx, it) }, Modifier.weight(1f),
                colors = androidx.compose.material3.SliderDefaults.colors(thumbColor = Kit.Gold, activeTrackColor = Kit.Gold,
                    inactiveTrackColor = Parch.Ink.copy(alpha = 0.25f)))
        }
        toggle("Music while studying", "Off: the music fades out while I study, so the quiet stays quiet.",
            Music.whileStudying.value) { Music.setStudyMusic(ctx, !Music.whileStudying.value) }
        // The hour the day's steps count (Raphael, 2026-12-22). Shown once Walk is unlocked. Tapping moves it an hour,
        // 17:00 to 23:00 and round again. Changing it can't count the same steps twice: counted steps leave the ledger.
        if (save.walkOpen) Row(Modifier.fillMaxWidth().clickable(onClick = debounced({
            save.stepHour = if (save.stepHour !in 17..22) 17 else save.stepHour + 1; onChanged()
        }, 250L)).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Steps count at", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
                Text("Once a day, your steps count at this time. Tap to change it.", color = Parch.Ink.copy(alpha = 0.85f), fontSize = tsp(14), lineHeight = tsp(18))
            }
            Spacer(Modifier.width(10.dp))
            Text(Steps.hourText(save), color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(20))
        }
        if (save.walkOpen) toggle("My daily note", "One short note a day at most, when your steps have counted.", save.notify == 1) { onNotify() }
        Spacer(Modifier.height(10.dp))
        Text("Test tools", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScrollButton("+1,000 steps", main = false, onClick = onTestSteps)
            ScrollButton("Finish Study now", main = false, onClick = onFinishStudy)
            ScrollButton("Start a new game", main = false, onClick = onNewGame)
        }
        Spacer(Modifier.height(8.dp))
        Text("Build ${BuildConfig.VERSION_NAME}", color = Parch.Ink.copy(alpha = 0.5f), fontSize = 12.sp)
    }
}

// ---------------------------------------------------------------- Pick a decoration for a spot

@Composable
fun FurniturePick(save: Save, slot: Slot, onPick: (Recipe) -> Unit, onClose: () -> Unit) {
    Modal(onClose, width = 480.dp, height = 300.dp) {
        Title(slot.name)
        // The study desk only fits its own spot, and nothing else goes there.
        val owned = Recipes.all.filter { it.kind == RecipeKind.FURNITURE && save.furniture(it.id) > 0 && ((it.id == "study_desk") == (slot.id == "desk")) && (slot.id == "desk" || Furn.fits(it.id, slot.kind)) }
        if (owned.isEmpty()) Body(if (slot.kind == SlotKind.WALL) "Nothing to hang yet. Craft a hanging piece with me!" else "Nothing to place yet. Craft furniture with me!", center = true, modifier = Modifier.fillMaxWidth())
        owned.forEach { r -> ItemRow(r.icon, r.name, "×${save.furniture(r.id)}", action = "Place", onAction = { onPick(r) }) }
    }
}

/** The line that says what Gogo is building and how far the walk has got. It pops in when something is queued and breathes while it waits. */
@Composable
private fun QueueBanner(r: Recipe, pending: Long) {
    val pop = remember(r.id) { Animatable(0.85f) }
    LaunchedEffect(r.id) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f)) }
    val breathe by rememberInfiniteTransition(label = "queue").animateFloat(0.55f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "queue")
    val frac = (pending.toFloat() / Game.WALK_MIN).coerceIn(0f, 1f)
    Row(Modifier.fillMaxWidth().scale(pop.value).clip(RoundedCornerShape(12.dp)).background(Color(0x22F3D48A))
        .border(1.5.dp, HudGoldLine.copy(alpha = breathe), RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(r.icon), null, Modifier.size(36.dp).alpha(breathe))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Next to be built: ${r.name}", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
            // Steps count once a day (2026-12-22): the hour is in Settings.
            Body("Waiting for a **Study** of 1 minute, or for your steps to count (**${Game.WALK_MIN}+ steps**). Steps so far: **${pending.coerceAtMost(Game.WALK_MIN)}/${Game.WALK_MIN}**.", size = 14)
            Box(Modifier.fillMaxWidth().padding(top = 3.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Parch.Ink.copy(alpha = 0.15f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(frac).background(CallInk))
            }
        }
    }
}

/** One recipe in its own box. */
@Composable
private fun RecipeCard(modifier: Modifier, r: Recipe, save: Save, known: Boolean, isBusy: Boolean, blocked: Boolean, can: Boolean,
                       actionModifier: Modifier, onCraft: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Column(modifier.clip(shape).background(if (isBusy) Color(0x2AF3D48A) else Parch.Ink.copy(alpha = 0.07f))
        .border(if (isBusy) 2.dp else 1.dp, if (isBusy) HudGoldLine else Parch.Ink.copy(alpha = 0.2f), shape).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(r.icon), null, Modifier.size(46.dp).alpha(if (known) 1f else 0.35f))
        Text(if (known) r.name else "???", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18),
            textAlign = TextAlign.Center, maxLines = 1)
        val detail = if (!known) "Learned at **Witchcraft level ${r.level}**"
            else if (r.kind == RecipeKind.SNACK) r.effect + (if (save.snacks(r.id) > 0) " You have **${save.snacks(r.id)}**." else "") else ""
        if (detail.isNotEmpty()) Text(rich(detail), fontSize = tsp(13), lineHeight = tsp(16), textAlign = TextAlign.Center)
        if (known) CostChips(save, r.cost)
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(4.dp))
        when {
            isBusy -> Text("Queued ✓", color = CallInk, fontWeight = FontWeight.Bold, fontSize = tsp(15))
            !known -> {}
            can -> Box(actionModifier) { ScrollButton("Craft", main = true, onClick = onCraft) }
            blocked -> Text("Waiting for the one in progress", color = Parch.Ink.copy(alpha = 0.6f), fontSize = tsp(12), textAlign = TextAlign.Center)
            else -> Text("Missing materials", color = Parch.Ink.copy(alpha = 0.6f), fontSize = tsp(13))
        }
    }
}
