package com.littlewitch.gogo

import android.content.Context
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

/**
 * The star bonuses of the transitions review (2026-12-24, ideas C3, C4 and C5). None of them is ever required.
 *
 * - Tonight's sky (C3): at the Observatory, one small constellation a day, picked from the skies already made, with only
 *   rules the player knows. Small reward. Save keys: tonightDay (the day it was drawn).
 * - A star from the road (C4): after a Walk or a Study, the recap offers a tiny 3 to 5 star sky Gogo saw on the way,
 *   once a day. Save keys: roadDay (the day it was offered).
 * - The Star Atlas (C5): every constellation drawn so far, with its line and "Draw again". Save key: atlas (codes).
 *   "Read" opens its page in the old star book (StarBook.kt), for the constellations that have one.
 *   Older saves get theirs from what they did (circles, quests, the story, the chest).
 */
object StarBonus {
    const val TONIGHT_XP = 60L
    const val ROAD_XP = 30L

    // ---- Tonight's sky

    /** At the Observatory once its circle is awake, after the tutorial, not yet drawn today. */
    fun tonightReady(save: Save, place: Place) = place.id == Places.OBSERVATORY.id && save.circleDone(place.id) &&
        save.tutorial >= Tutorial.DONE && save.p.getString("tonightDay", null) != dayKey()

    /** Today's sky: the same all day, a new one each day. 4 to 8 stars, no rule the player hasn't had. */
    fun tonight(ctx: Context, save: Save): Sky? = pick(ctx, save, 4..8, salt = 7919L)

    /** Drawn: the reward, once a day. Returns its text for the toast. */
    fun tonightDone(ctx: Context, save: Save): String {
        save.p.edit().putString("tonightDay", dayKey()).apply()
        save.xp = save.xp + TONIGHT_XP
        val pool = Game.walkTarget(save).materials
        val m = pool[Random.nextInt(pool.size)]
        save.add(m, 1)
        save.addLog("Tonight's sky", "+$TONIGHT_XP XP · ${Game.findsText(mapOf(m to 1))}")
        return "✓ **+$TONIGHT_XP XP** · ${Game.findsText(mapOf(m to 1))}"
    }

    // ---- A star from the road

    /** The recap's little sky, or null (tutorial, already offered today, nothing small enough). Offered = counted. */
    fun road(ctx: Context, save: Save): Sky? {
        if (save.tutorial < Tutorial.DONE || save.p.getString("roadDay", null) == dayKey()) return null
        return pick(ctx, save, 3..5, salt = 104729L)?.also { save.p.edit().putString("roadDay", dayKey()).apply() }
    }

    fun roadDone(save: Save): String {
        save.xp = save.xp + ROAD_XP
        return "✓ **+$ROAD_XP XP**"
    }

    /** Every side or main sky of [stars] stars that teaches nothing new, in a fixed order (also a town's last constellation, Connection). */
    fun pool(ctx: Context, save: Save, stars: IntRange): List<SkyBook.Entry> {
        val known = Skies.seen(save) + SkyPlan.BASICS
        val codesKnown = known.map { it.code }.toSet()
        return Skies.book(ctx).entries().filter { e ->
            if (e.kind != SkyKind.SIDE && e.kind != SkyKind.MAIN) return@filter false
            val f = e.line.split('|')
            val n = f.getOrNull(6)?.trim()?.split(' ')?.count { it.isNotEmpty() } ?: 0
            val mechs = f.getOrNull(5)?.split(',')?.filter { it.isNotEmpty() } ?: emptyList()
            n in stars && f.getOrNull(4) == "-" && mechs.all { it in codesKnown }
        }.sortedBy { it.id }
    }

    /** One of them, picked by the day (and [salt]). */
    private fun pick(ctx: Context, save: Save, stars: IntRange, salt: Long): Sky? {
        val book = Skies.book(ctx)
        val pool = pool(ctx, save, stars)
        if (pool.isEmpty()) return null
        val day = java.time.LocalDate.now().toEpochDay()
        return book.build(pool[((day * salt) % pool.size).toInt().let { if (it < 0) it + pool.size else it }])
    }

    // ---- The Star Atlas

    /** A puzzle was solved: its constellation joins the Atlas. */
    fun record(save: Save, sky: Sky) {
        val now = (save.p.getStringSet("atlas", null) ?: emptySet()) + sky.con
        save.p.edit().putStringSet("atlas", now).apply()
    }

    /** The story's skies that are drawn in the story (story.2, Cassiopeia, never is: the Queen is a bonus sky, [SkyPlan.BONUS]). */
    private val STORY = listOf(0, 1, 3, 4, 5)

    /** The codes drawn so far, in the order of the game. */
    fun atlas(ctx: Context, save: Save): List<String> {
        val book = Skies.book(ctx)
        val got = HashSet(save.p.getStringSet("atlas", null) ?: emptySet())
        // Older saves: what they did before the Atlas existed.
        World.allScenes.filter { save.circleDone(it.place.id) }.mapNotNullTo(got) { Skies.codeOf(it.place.id) }
        Quests.all.filter { it.sky != null && Quests.done(save, it) }.mapNotNullTo(got) { it.sky }
        if (save.p.getBoolean("g_chestlock", false)) got += SkyPlan.CHEST
        val story = STORY.mapNotNull { book.byId("story.$it")?.con }
        if (save.ashDone) got += story else if (save.tutorial > Tutorial.INTRO) got += story.take(2)
        val order = story + SkyPlan.TOWNS.flatMap { it.mains + it.sides + it.hard } + SkyPlan.CHEST + SkyPlan.BONUS
        return order.distinct().filter { it in got && book.con(it) != null }
    }

    /** The total the Atlas counts to: the story's skies and every constellation. */
    fun total(ctx: Context): Int {
        val book = Skies.book(ctx)
        val story = STORY.mapNotNull { book.byId("story.$it")?.con }
        return (story + SkyPlan.TOWNS.flatMap { it.mains + it.sides + it.hard } + SkyPlan.CHEST + SkyPlan.BONUS).distinct().count { book.con(it) != null }
    }

    /** A puzzle to draw [code] again: the story's own sky, or one made for the player's stage. */
    fun again(ctx: Context, save: Save, code: String): Sky? {
        val book = Skies.book(ctx)
        (0..5).firstOrNull { book.byId("story.$it")?.con == code }?.let { return book.byId("story.$it") }
        val kind = SkyPlan.roleOf(code)?.second ?: return null
        return book.pickFor(code, kind, Skies.stage(save), Skies.seen(save))
    }
}

/** The Star Atlas page (C5): every constellation drawn so far, its line, and "Draw again" (no reward, just for fun). */
@Composable
fun AtlasPanel(save: Save, onDraw: (Sky) -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val codes = remember { StarBonus.atlas(ctx, save) }
    val total = remember { StarBonus.total(ctx) }
    val book = remember { Skies.book(ctx) }
    var reading by remember { mutableStateOf<StarBook.Page?>(null) }   // its page in the old star book, for those that have one
    Modal(onClose, width = 640.dp, height = 340.dp) {
        Title("Star Atlas")
        Body("Constellations drawn: **${codes.size}/$total**. Every circle, quest and story sky adds one.", size = 16)
        Spacer(Modifier.height(4.dp))
        if (codes.isEmpty()) Body("Nothing yet. Fix a **magic circle** to draw the first one!", size = 16)
        codes.forEach { code ->
            val c = book.con(code) ?: return@forEach
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(c.title, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
                    Text(rich(c.about), fontSize = tsp(14), lineHeight = tsp(18))
                }
                val page = remember(code) { StarBook.page(ctx, code) }
                if (page != null) { ScrollButton("Read", main = false) { reading = page }; Spacer(Modifier.width(6.dp)) }
                ScrollButton("Draw again", main = false) { StarBonus.again(ctx, save, code)?.let(onDraw) }
            }
        }
    }
    reading?.let { StarBookPage(it) { reading = null } }
}

/** The Observatory's button while tonight's sky waits (C3): a small round star that pulses, with its name under it. */
@Composable
fun TonightButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "tonight").animateFloat(0f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "tonight")
    Column(modifier.clickable(onClick = debounced(onClick)), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(54.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE6A0).copy(alpha = 0.25f + 0.35f * pulse), Color.Transparent), c, size.minDimension * 0.6f), size.minDimension * 0.6f, c)
            }
            Box(Modifier.size(40.dp).clip(CircleShape).background(KitInk).border(1.5.dp, HudGoldLine, CircleShape)
                .graphicsLayer { val k = 1f + 0.06f * pulse; scaleX = k; scaleY = k }, contentAlignment = Alignment.Center) {
                Text("★", color = Kit.Gold, fontSize = 22.sp)
            }
        }
        Text("Tonight's sky", color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(KitInk).padding(horizontal = 6.dp, vertical = 1.dp))
    }
}

