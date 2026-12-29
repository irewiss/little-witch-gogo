package com.littlewitch.gogo

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * DEVELOPER MENU (Raphael, 2026-12-24): a small "DEV" button over the title, the story and the game (MainActivity). It jumps
 * straight to any part of the opening story (every [PStep.Mark] of the prologue and of Kamon), to the Atelier, or to the ash
 * scene, even on a fresh save while the prologue plays. The button can be dragged out of the way; it stays where it was dropped.
 *
 * A story part plays inside the real game, so when it ends the game goes on as usual (the ash scene if not played yet, then
 * the Atelier). KamonActivity (once the "Gogo Dragon" icon, hidden on 2026-12-25) still plays Kamon alone, on its own save point.
 *
 * Before a public release: set [Dev.ENABLED] to false.
 */
object Dev {
    const val ENABLED = true

    /** Where a dev jump goes. */
    sealed class Jump {
        /** The opening story ([Story.OPENING]) from this step. */
        data class Part(val step: Int) : Jump()
        /** The game in the Atelier: the prologue (and the ash scene) count as played. */
        data object Atelier : Jump()
        /** The ash scene, story version: it marks itself as played and goes back to the game. */
        data object Ash : Jump()
        /** Kamon and Mouhtsue restored, the towns around them open: to try the open map, the far towns and the quests. */
        data object Towns : Jump()
        /** The same, with every town of the map open (its first place): to visit the far towns, their cleaning and quests. */
        data object AllTowns : Jump()
        /** The same as Towns, but the Glowing Cave, the Observatory and the Tea Garden still to clean: to try Gogo's beam (GogoBeam.kt),
         *  and the Tea Garden's find quest. */
        data object Beam : Jump()
        /** Kamon with one circle left to draw: to try the last constellation and the map lighting the roads (Connection.kt). */
        data object LastLink : Jump()
        /** In this small town, its big circle fixed and its small ones as they were found (SmallCircle.kt). */
        data class Small(val town: Int) : Jump()
        data object Title : Jump()
    }

    /** The parts of the opening story, in order: title and first step. */
    val parts: List<Pair<String, Int>> by lazy {
        Story.OPENING.steps.mapIndexedNotNull { i, s -> (s as? PStep.Mark)?.let { it.title to i } }
    }

    /** The parts before this step are the prologue's; the rest are Kamon's. */
    val kamonFrom: Int get() = PrologueScript.steps.size
}

private val CHIP_W = 46.dp
private val CHIP_H = 26.dp
private val DevGold = Color(0xCCF3D48A)

/** The "DEV" button, and the menu it opens. Drawn last, over everything else on the screen. */
@Composable
fun DevMenu(onJump: (Dev.Jump) -> Unit) {
    if (!Dev.ENABLED) return
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val prefs = remember { ctx.applicationContext.getSharedPreferences("gogo_dev", Context.MODE_PRIVATE) }
    var open by remember { mutableStateOf(false) }
    // Where the button sits (px from the top left of the safe area). NaN: not moved yet. The default spot, top left between the
    // To-Go List button and the place plaque, is free on the game screen; on the title and in the story it sits over the art.
    var pos by remember { mutableStateOf(Offset(prefs.getFloat("x", Float.NaN), prefs.getFloat("y", Float.NaN))) }
    Box(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().safe()) {
            val maxX = constraints.maxWidth - with(density) { CHIP_W.toPx() }
            val maxY = constraints.maxHeight - with(density) { CHIP_H.toPx() }
            val default = with(density) { Offset(230.dp.toPx(), 4.dp.toPx()) }
            fun clamp(o: Offset) = Offset(o.x.coerceIn(0f, maxX.coerceAtLeast(0f)), o.y.coerceIn(0f, maxY.coerceAtLeast(0f)))
            val at = clamp(if (pos.x.isNaN()) default else pos)
            Box(
                Modifier.offset { IntOffset(at.x.roundToInt(), at.y.roundToInt()) }.size(CHIP_W, CHIP_H)
                    .clip(RoundedCornerShape(7.dp)).background(Color(0x99140A1E)).border(1.dp, DevGold, RoundedCornerShape(7.dp))
                    .pointerInput(maxX, maxY) {
                        detectDragGestures(onDragEnd = { prefs.edit().putFloat("x", pos.x).putFloat("y", pos.y).apply() }) { change, d ->
                            change.consume()
                            pos = clamp((if (pos.x.isNaN()) default else pos) + d)
                        }
                    }
                    .pointerInput(Unit) { detectTapGestures { open = true } },
                contentAlignment = Alignment.Center,
            ) {
                Text("DEV", color = DevGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (open) DevPanel(onClose = { open = false }) { open = false; onJump(it) }
    }
}

/** The list of jumps: the game, the prologue's parts, Kamon's parts. Plain buttons (Raphael: they don't need to be nice). */
@Composable
private fun DevPanel(onClose: () -> Unit, onJump: (Dev.Jump) -> Unit) {
    val ctx = LocalContext.current
    BackHandler { onClose() }
    // Where the story stands now, to mark its part in the list.
    val at = remember { if (Prologue.up.value) Prologue.at(ctx, Story.OPENING.key) else -1 }
    val current = if (at < 0) -1 else Dev.parts.lastOrNull { it.second <= at }?.second ?: -1
    val (prologue, kamon) = Dev.parts.partition { it.second < Dev.kamonFrom }
    var puzzle by remember { mutableStateOf<Sky?>(null) }   // a star puzzle opened from the list
    var demo by remember { mutableStateOf(false) }
    var crash by remember { mutableStateOf(false) }          // the crash reports (CrashPage.kt)
    var stone by remember { mutableStateOf(StoneLine.on(ctx)) }   // the sliding stone under the finger in star puzzles
    var findOrion by remember { mutableStateOf(false) }       // the Observatory's night: the player finds Orion
    var firstCircle by remember { mutableStateOf(false) }     // the game's first circle, with its turning lesson
    var tour by remember { mutableStateOf(false) }            // several skies one after another, then a solve (for checks)
    androidx.compose.runtime.LaunchedEffect(tour) {
        if (!tour) return@LaunchedEffect
        val book = Skies.book(ctx); val es = book.entries()
        fun teach(code: String) = es.firstOrNull { it.line.split('|').getOrNull(4) == code }?.let { book.build(it) }
        firstCircle = true; kotlinx.coroutines.delay(9000); firstCircle = false
        for (s in listOfNotNull(teach("dead"), teach("crys"), teach("planet"), es.firstOrNull { it.kind == SkyKind.CHALLENGE }?.let { book.build(it) })) {
            demo = false; puzzle = s; kotlinx.coroutines.delay(7000); puzzle = null; kotlinx.coroutines.delay(400)
        }
        demo = true; puzzle = Skies.chest(ctx); tour = false
    }
    // Blocks every touch to the screen under it; a tap on the dark outside the list does nothing.
    Box(Modifier.fillMaxSize().background(Color(0xF0140A1E)).pointerInput(Unit) { detectTapGestures { } }) {
        Column(Modifier.fillMaxSize().safe().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Developer menu", color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Spacer(Modifier.width(14.dp))
                Text("A story part plays to its end, then the ash scene, then the game goes on as usual.", color = Kit.Cream.copy(alpha = 0.75f),
                    fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f),
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                DevButton("Close", Modifier.width(96.dp)) { onClose() }
            }
            Spacer(Modifier.height(6.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DevHeading("Game")
                DevGrid(listOf(
                    DevItem("Atelier (skip the story)") { onJump(Dev.Jump.Atelier) },
                    DevItem("Ash scene") { onJump(Dev.Jump.Ash) },
                    DevItem("Title screen") { onJump(Dev.Jump.Title) },
                    DevItem("Last crash") { crash = true },
                    DevItem("Kamon: one circle left, then the last constellation") { onJump(Dev.Jump.LastLink) },
                    DevItem("Kamon + Mouhtsue restored (new towns)") { onJump(Dev.Jump.Towns) },
                    DevItem("Same, with every town open on the map") { onJump(Dev.Jump.AllTowns) },
                    DevItem("Gogo's beam: Kamon's 3 places to clean again") { onJump(Dev.Jump.Beam) },
                    DevItem("Lock the magic chest again") { Save(ctx).p.edit().putBoolean("g_chestlock", false).apply(); onClose() },
                ))
                DevHeading("Small towns: the small circles beside the big one (one is buried, the other has red crystals all around)")
                DevGrid(listOf(14 to "temple, one circle", 20 to "forest", 4 to "blossom", 24 to "coast", 18 to "snow").map { (id, what) ->
                    DevItem("${Atlas.name(id)} ($what)") { onJump(Dev.Jump.Small(id)) }
                })
                DevHeading("3D tests (web pages, each with its own save)")
                DevGrid(listOf(DevItem("Creature pen, 3D test") { LabActivity.open(ctx, "pen3d", "Creature pen 3D") }))
                DevHeading("Star puzzles: the first puzzle of each rule (nothing is saved)")
                DevGrid(listOf(DevItem("Stone sound while drawing a line: ${if (stone) "ON" else "OFF"} (tap to change)") { stone = !stone; StoneLine.set(ctx, stone) }, DevItem("0. Turning the sky (the game's first circle)") { firstCircle = true }, DevItem("Observatory: finding Orion (story)") { findOrion = true }, DevItem("Tour of skies (for checks)") { tour = true }) + puzzleItems(ctx) { sky, d -> demo = d; puzzle = sky })
                DevHeading("Critter rescue (the towns' mini-game, Rescue.kt)")
                DevGrid(rescueItems(ctx, onClose))
                DevHeading("Prologue")
                DevGrid(prologue.mapIndexed { i, (t, step) -> DevItem("${i + 1}. $t", step == current) { onJump(Dev.Jump.Part(step)) } })
                DevHeading("Chapter 1: Kamon and the dragon")
                DevGrid(kamon.mapIndexed { i, (t, step) -> DevItem("${i + 1}. $t", step == current) { onJump(Dev.Jump.Part(step)) } })
            }
        }
        puzzle?.let { sky -> androidx.compose.runtime.key(sky.id) { StarCircle(sky, onClose = { puzzle = null }, demo = demo, keep = false) { puzzle = null } } }
        if (crash) CrashPage { crash = false }
        if (findOrion) {
            BackHandler { findOrion = false }
            FindOrionScene { findOrion = false; puzzle = Skies.book(ctx).pickFor("Ori", SkyKind.MAIN, 2, SkyPlan.known(3)) }
        }
        if (firstCircle) CirclePuzzle("observatory", onClose = { firstCircle = false }, signal = 0) { firstCircle = false }
    }
}

/** One star puzzle per rule, in the order the game teaches them, plus the chest's lock and a hard sky. */
private fun puzzleItems(ctx: Context, open0: (Sky, Boolean) -> Unit): List<DevItem> {
    val open = { s: Sky -> open0(s, false) }
    val book = Skies.book(ctx)
    val entries = book.entries()
    fun first(code: String) = entries.firstOrNull { it.line.split('|').getOrNull(4) == code }
    val items = ArrayList<DevItem>()
    Skies.chest(ctx)?.let { s -> items += DevItem("Watch it solve itself (${s.title})") { open0(s, true) } }
    SkyPlan.TEACH.keys.forEachIndexed { i, m ->
        val e = first(m.code) ?: return@forEachIndexed
        items += DevItem("${i + 1}. ${if (m == Mech.WHITE) "White stars" else SkyRules.name(m)}") { book.build(e)?.let(open) }
    }
    Skies.chest(ctx)?.let { s ->
        items += DevItem("Chest lock (${s.title})") { open(s) }
    }
    entries.firstOrNull { it.kind == SkyKind.CHALLENGE }?.let { e -> items += DevItem("A hard sky") { book.build(e)?.let(open) } }
    return items
}

/**
 * The critter rescue of a few towns (one of each region), the next town on the twist curve, and a reset. A town's rescue
 * opens over the game; Back or its close button comes back here.
 */
private fun rescueItems(ctx: Context, close: () -> Unit): List<DevItem> {
    val save = Save(ctx)
    fun label(town: Int, what: String) = when (Rescue.state(save, town)) {
        Rescue.State.DONE -> "${Atlas.name(town)} ($what, done)"
        else -> "${Atlas.name(town)} ($what, ${Rescue.rounds(save, town)}/${Rescue.ROUNDS})"
    }
    fun go(town: Int) { close(); Rescue.start(ctx, town) }
    // The towns in the order the map opens them (rings around Kamon): the first one never played gets the next twists.
    val next = RESCUE_ORDER.firstOrNull { !save.p.contains("rescue_tier_$it") }
    return listOfNotNull(
        DevItem(label(8, "forest, first")) { go(8) },
        DevItem(label(11, "coast")) { go(11) },
        DevItem(label(14, "temple")) { go(14) },
        DevItem(label(12, "snow")) { go(12) },
        DevItem(label(4, "meadows")) { go(4) },
        next?.let { t -> DevItem("Next new town: ${Atlas.name(t)}") { go(t) } },
        DevItem("Reset every rescue") { Rescue.reset(save); close() },
    )
}

private val RESCUE_ORDER = listOf(8, 11, 14, 10, 21, 13, 20, 3, 22, 12, 19, 2, 4, 24, 18, 1, 5, 6, 23, 16, 7, 15, 17)

@Composable
internal fun DevHeading(text: String) {
    Text(text, color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp))
}

/** A button of the list. [here]: the story is in this part now. */
private class DevItem(val label: String, val here: Boolean = false, val go: () -> Unit)

/** Three buttons a row. */
@Composable
private fun DevGrid(items: List<DevItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { DevButton(if (it.here) "▶ ${it.label}" else it.label, Modifier.weight(1f), lit = it.here, onClick = it.go) }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun DevButton(text: String, modifier: Modifier = Modifier, lit: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier.height(40.dp).clip(shape).background(if (lit) Color(0xFF5A3A78) else Color(0xFF34204A))
            .border(1.dp, if (lit) Kit.Gold else Kit.Gold.copy(alpha = 0.45f), shape)
            .clickable { Sfx.play(R.raw.sfx_page2, 0.4f); onClick() }.padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text, color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
