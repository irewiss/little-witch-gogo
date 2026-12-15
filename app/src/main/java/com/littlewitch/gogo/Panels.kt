package com.littlewitch.gogo

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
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

/** "Large" text setting: window text only (concept v3). */
val LocalTextScale = compositionLocalOf { 1f }

@Composable
fun tsp(n: Int): TextUnit = (n * LocalTextScale.current).sp

@Composable
fun Title(text: String) = Text(text, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(24),
    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

@Composable
fun Body(text: String, modifier: Modifier = Modifier, center: Boolean = false, size: Int = 16) =
    Text(rich(text), fontSize = tsp(size), lineHeight = tsp(size + 4), modifier = modifier,
        textAlign = if (center) TextAlign.Center else TextAlign.Start)

/** A parchment window over a dimmed screen. Tapping outside closes it. */
@Composable
fun Modal(onClose: () -> Unit, width: Dp = 520.dp, height: Dp = 330.dp, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
        contentAlignment = Alignment.Center) {
        ScrollWindow(Modifier.width(width).height(height)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), content = content)
        }
        Text("✕", color = HudCream, fontSize = 22.sp, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
            .clip(RoundedCornerShape(20.dp)).background(HudBrown.copy(alpha = 0.85f)).clickable(onClick = onClose)
            .padding(horizontal = 12.dp, vertical = 4.dp))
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

/** The edge of the rolled-up menu parchment, peeking from the right side of the screen. */
@Composable
fun MenuTab(modifier: Modifier = Modifier, glow: Boolean = false, dot: Boolean = false, onClick: () -> Unit) {
    Box(modifier.width(40.dp).height(150.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = debounced(onClick))) {
        if (glow) Glow()
        Row(Modifier.fillMaxSize()) {
            Image(painterResource(R.drawable.ui_scroll_roller), null, Modifier.width(24.dp).fillMaxHeight(), contentScale = ContentScale.FillBounds)
            Image(painterResource(R.drawable.ui_scroll_sheet), null, Modifier.weight(1f).fillMaxHeight().padding(vertical = 8.dp), contentScale = ContentScale.FillBounds)
        }
        if (dot) Box(Modifier.align(Alignment.TopStart).padding(2.dp).size(12.dp).clip(RoundedCornerShape(6.dp)).background(CrystalRed))
    }
}

/** The menu parchment, unrolled: a roller on its left edge, the medallions on the sheet. */
@Composable
fun MenuRoll(content: @Composable ColumnScope.() -> Unit) {
    Row(Modifier.height(IntrinsicSize.Min)) {
        Image(painterResource(R.drawable.ui_scroll_roller), null, Modifier.width(24.dp).fillMaxHeight(), contentScale = ContentScale.FillBounds)
        Box {
            Image(painterResource(R.drawable.ui_scroll_sheet), null, Modifier.matchParentSize().padding(vertical = 6.dp), contentScale = ContentScale.FillBounds)
            Column(Modifier.padding(horizontal = 8.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp), content = content)
        }
    }
}

/** A round brown HUD button with a label. */
@Composable
fun HudButton(text: String, modifier: Modifier = Modifier, big: Boolean = false, dot: Boolean = false, glow: Boolean = false, onClick: () -> Unit) {
    Box(modifier) {
        if (glow) Glow()
        Text(text, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = if (big) 22.sp else 17.sp,
            maxLines = 1, softWrap = false,
            modifier = Modifier.clip(RoundedCornerShape(22.dp)).background(HudParch.copy(alpha = 0.96f))
                .border(2.dp, HudGoldLine, RoundedCornerShape(22.dp)).clickable(onClick = debounced(onClick))
                .padding(horizontal = if (big) 22.dp else 14.dp, vertical = if (big) 10.dp else 6.dp))
        if (dot) Box(Modifier.align(Alignment.TopEnd).size(12.dp).clip(RoundedCornerShape(6.dp)).background(CrystalRed))
    }
}

/** Round cream medallion with a gold frame, icon above the label: the old menu buttons (beige UI). */
@Composable
fun Medallion(icon: Int, label: String, size: Dp = 62.dp, dot: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(size).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = debounced(onClick)),
        contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.ui_medallion), null, Modifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(icon), null, Modifier.size(size * 0.4f))
            Text(label, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 11.sp)
        }
        if (dot) Box(Modifier.align(Alignment.TopEnd).size(12.dp).clip(RoundedCornerShape(6.dp)).background(CrystalRed))
    }
}

@Composable
fun ItemRow(icon: Int, name: String, detail: String, dim: Boolean = false, action: String? = null, onAction: (() -> Unit)? = null, actionModifier: Modifier = Modifier) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).alpha(if (dim) 0.5f else 1f), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(icon), null, Modifier.size(42.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
            Text(rich(detail), fontSize = tsp(14), lineHeight = tsp(17))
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
        listOf("map" to "World map", "craft" to "Make something", "decorate" to "Decorate", "album" to "Album",
            "journal" to "Journal", "settings" to "Settings").forEach { (id, label) ->
            Text(label, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(20),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onPick(id) }.padding(vertical = 6.dp),
                textAlign = TextAlign.Center)
        }
    }
}

// ---------------------------------------------------------------- Crafting

@Composable
fun CraftPanel(save: Save, ver: Int, onCraft: (Recipe) -> Unit, spot: (String) -> Modifier = { Modifier }, onClose: () -> Unit) {
    Modal(onClose, width = 560.dp, height = 340.dp) {
        Title("Make something")
        val busy = Recipes.byId(save.crafting)
        Body(if (busy != null) "Gogo is making a **${busy.name}** during your next Walk or Study."
            else "Furniture is made during your next **Walk** or **Study**. Snacks are made now.", center = true, size = 15)
        Spacer(Modifier.height(6.dp))
        Recipes.all.forEach { r ->
            val known = r.level <= save.level
            val can = known && save.canPay(r.cost) && !(r.kind == RecipeKind.FURNITURE && busy != null)
            val what = if (r.kind == RecipeKind.FURNITURE) "Furniture" else r.effect
            ItemRow(r.icon, if (known) r.name else "???",
                if (known) "$what\n${costText(save, r.cost)}" else "Learned at **Witchcraft level ${r.level}**",
                dim = !known, action = if (can) "Make" else null, onAction = { onCraft(r) }, actionModifier = spot(r.id))
        }
    }
}

// ---------------------------------------------------------------- Album (collection with empty slots)

@Composable
fun AlbumPanel(save: Save, onClose: () -> Unit) {
    Modal(onClose, width = 600.dp, height = 340.dp) {
        Title("Album")
        @Composable fun grid(title: String, items: List<Triple<Int, String, Boolean>>) {
            Text(title, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
            items.chunked(6).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { (icon, name, has) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Parch.Ink.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center) {
                                if (has) Image(painterResource(icon), null, Modifier.size(44.dp))
                                else Text("?", color = Parch.Ink.copy(alpha = 0.35f), fontSize = 22.sp)
                            }
                            Text(if (has) name else "???", color = Parch.Ink, fontSize = tsp(12), textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                    repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        grid("Materials", Materials.all.map { Triple(it.icon, "${it.name} ×${save.count(it.id)}", save.seen(it.id)) })
        grid("Furniture", Recipes.all.filter { it.kind == RecipeKind.FURNITURE }.map { Triple(it.icon, it.name, save.made(it.id)) })
        grid("Stickers", Stickers.all.map { Triple(it.icon, it.name, save.hasSticker(it.id)) })
    }
}

// ---------------------------------------------------------------- Journal (archive of check-ins)

@Composable
fun JournalPanel(save: Save, onClose: () -> Unit) {
    Modal(onClose, width = 600.dp, height = 340.dp) {
        Title("Journal")
        val fmt = remember { java.text.SimpleDateFormat("d MMM, HH:mm", java.util.Locale.getDefault()) }
        val log = save.log()
        if (log.isEmpty()) Body("Nothing yet. Walks and Study sessions appear here.", center = true)
        log.forEach { (t, title, detail) ->
            Text("${fmt.format(java.util.Date(t))} · $title", color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(16))
            Text(detail, color = Parch.Ink.copy(alpha = 0.8f), fontSize = tsp(14))
            Spacer(Modifier.height(6.dp))
        }
    }
}

// ---------------------------------------------------------------- Gogo's To-Go List

/** How to do a goal: the quest-step format (a goal line, then "↳" instructions). */
private fun howTo(k: Goals.Kind) = when (k) {
    Goals.Kind.STEPS -> "↳ Walk with your phone. The game can stay closed."
    Goals.Kind.STUDY -> "↳ Put your phone down: Gogo studies after 15 seconds.\n↳ Or tap her **study desk** and pick a time."
    Goals.Kind.DESK -> "↳ Open **Make** and pick the **Study desk**.\n↳ Then place it with **Decorate**."
    Goals.Kind.CRAFT -> "↳ Open **Make** and pick a recipe."
    Goals.Kind.PLACE -> "↳ Open **Decorate** and tap a glowing **+**."
    Goals.Kind.TELEPORT -> "↳ Open the **Map** and tap **Teleport**."
    Goals.Kind.SEARCH -> "↳ Go there and tap its glowing **magic circle**."
}

/** Gogo's list: a parchment that drops down under its button (Raphael, 2026-12-14). Tap outside to close. */
@Composable
fun ListPanel(goals: List<Goals.Goal>, done: List<Boolean>, progress: List<Long>, doneToday: Int,
              onCollect: (Int) -> Unit, onGo: (Goals.Go) -> Unit, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)) {
        // Under the big button; never taller than the screen, whatever the text size (scrolls inside).
        ScrollWindow(Modifier.padding(start = 8.dp, top = 64.dp, bottom = 8.dp).widthIn(max = 760.dp).fillMaxWidth(0.8f).fillMaxHeight()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, padV = 14.dp) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Text("Gogo's To-Go List!", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(28))
                Body("Done today: **$doneToday/3**. All 3 give a **gift box**!", size = 18)
                Spacer(Modifier.height(4.dp))
                goals.forEachIndexed { i, g ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text((if (done[i]) "✓ " else "") + g.text, color = if (done[i]) CallInk else Parch.Ink, fontFamily = Cormorant,
                                fontWeight = FontWeight.Bold, fontSize = tsp(23), lineHeight = tsp(27))
                            if (!done[i]) Body(howTo(g.kind), size = 18)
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
    Modal(onClose, width = 520.dp, height = 250.dp) {
        Title("Study with Gogo")
        Body("Put your phone down and keep the game open.", center = true, modifier = Modifier.fillMaxWidth())
        Body("Leaving the game pauses the session. Resume any time!", center = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            if (tutorialSeconds != null) ScrollButton(if (tutorialSeconds < 60) "$tutorialSeconds sec" else "${tutorialSeconds / 60} min", main = true, glow = true) { onPick(tutorialSeconds) }
            else Study.CHOICES.forEach { m -> ScrollButton("$m min", main = true) { onPick(m * 60) } }
        }
    }
}

// ---------------------------------------------------------------- Walk info

@Composable
fun WalkPanel(save: Save, stepsToday: Long, pending: Long, stepSource: String, onSeeWalk: (() -> Unit)?,
              onConnectHealth: (() -> Unit)?, onAllowSensor: (() -> Unit)?, onMap: () -> Unit, onClose: () -> Unit) {
    Modal(onClose, width = 560.dp, height = 330.dp) {
        Title("Walk")
        Body("Walk with your phone, the game can stay closed. Gogo explores on her own!", center = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Body("Today: **${"%,d".format(stepsToday)} steps**. Since her last story: **${"%,d".format(pending)}**.", center = true,
            modifier = Modifier.fillMaxWidth())
        Body("Heading to **${Game.walkTarget(save).name}**.", center = true, modifier = Modifier.fillMaxWidth())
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
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            if (onSeeWalk != null) ScrollButton("See her walk", main = true, onClick = onSeeWalk)
            ScrollButton("Choose where", main = false, onClick = onMap)
            if (onConnectHealth != null) ScrollButton("Connect Health Connect", main = false, onClick = onConnectHealth)
            if (onAllowSensor != null) ScrollButton("Allow step counter", main = false, onClick = onAllowSensor)
        }
    }
}

// ---------------------------------------------------------------- Settings

@Composable
fun SettingsPanel(save: Save, onChanged: () -> Unit, onTestSteps: () -> Unit, onFinishStudy: () -> Unit, onNewGame: () -> Unit,
                  onClose: () -> Unit) {
    Modal(onClose, width = 560.dp, height = 330.dp) {
        Title("Settings")
        @Composable fun toggle(label: String, detail: String, on: Boolean, flip: () -> Unit) {
            Row(Modifier.fillMaxWidth().clickable { flip(); onChanged() }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(label, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
                    Text(detail, color = Parch.Ink.copy(alpha = 0.75f), fontSize = tsp(13))
                }
                Text(if (on) "On" else "Off", color = if (on) CallInk else Parch.Ink.copy(alpha = 0.5f), fontFamily = Cormorant,
                    fontWeight = FontWeight.Bold, fontSize = tsp(18))
            }
        }
        toggle("Study pays the same as walking", "For players who can't walk much: a Study minute gives 100 Ley energy.", save.studyEqual) { save.studyEqual = !save.studyEqual }
        toggle("Large text", "Bigger text in windows.", save.largeText) { save.largeText = !save.largeText }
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
        val owned = Recipes.all.filter { it.kind == RecipeKind.FURNITURE && save.furniture(it.id) > 0 && ((it.id == "study_desk") == (slot.id == "desk")) }
        if (owned.isEmpty()) Body("Nothing to place yet. Make furniture with Gogo!", center = true, modifier = Modifier.fillMaxWidth())
        owned.forEach { r -> ItemRow(r.icon, r.name, "×${save.furniture(r.id)}", action = "Place", onAction = { onPick(r) }) }
    }
}
