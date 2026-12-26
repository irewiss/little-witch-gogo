package com.littlewitch.gogo

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * A town's connection to the next towns (Raphael, 2026-12-26; it replaces the Ley Line that grew with walks and Study).
 *
 * Every magic circle of a town gives three steps: its place is cleaned, its red crystal is pulled out, the circle is
 * fixed. The bar fills with these steps only; walks, Study and quests give finds and XP. Once it is full, one last
 * constellation lights up every road out of the town, and the player picks where to go first.
 *
 * Save keys: ash_<circle> (cleaned, its crystal still there), clean_<circle> (crystal out), circle_<circle> (fixed),
 * linked_<town>, linkSky_<town> (the last constellation, chosen once), linkSeen (towns whose roads the map has played),
 * pickNew (the towns the map must announce), linkMig (an old save was moved over).
 */
object Connection {
    /** Steps each circle gives. */
    const val PER_CIRCLE = 3

    /** The circles of a town: the big one of each place, then a small town's small ones (SmallCircle.kt). */
    fun circles(loc: Loc): List<String> = loc.scenes.map { it.place.id } + SmallCircles.of(loc).map { it.id }

    /** The steps done for one circle, 0 to 3. */
    fun steps(save: Save, circle: String): Int = when {
        save.circleDone(circle) -> 3
        // The Atelier's ash and crystals went in the ash scene, before the first evening at home.
        circle == Places.ATELIER.id || Clean.done(save, circle) -> 2
        Clean.ashDone(save, circle) -> 1
        else -> 0
    }

    fun done(save: Save, loc: Loc): Int = circles(loc).sumOf { steps(save, it) }
    fun total(loc: Loc): Int = circles(loc).size * PER_CIRCLE

    /** The last constellation is drawn: the town's roads are lit. */
    fun linked(save: Save, loc: Loc): Boolean = save.p.getBoolean("linked_${loc.id}", false)

    /** The towns around [loc] that are not open yet. */
    fun ahead(save: Save, loc: Loc): List<Loc> = World.open(save).let { open -> World.neighbours(loc).filter { it !in open } }

    /** Every step is done and the last constellation waits to be drawn. Only where it opens something (see [settle]). */
    fun ready(save: Save, loc: Loc): Boolean = !linked(save, loc) && World.restored(save, loc) && ahead(save, loc).isNotEmpty()

    /** Lights the roads out of [loc]: the first place of every town around it opens. Returns the towns that just opened. */
    fun link(save: Save, loc: Loc): List<Loc> {
        val opened = ahead(save, loc)
        opened.forEach { save.openScene(it.scenes.first().place.id) }
        save.p.edit().putBoolean("linked_${loc.id}", true).apply()
        settle(save)
        return opened
    }

    /**
     * A finished town whose neighbours are all open already (a dead end, or a town reached from the other side): its last
     * constellation would open nothing, so its roads light up by themselves.
     */
    fun settle(save: Save) {
        World.locations.filter { !linked(save, it) && World.restored(save, it) && ahead(save, it).isEmpty() }
            .forEach { save.p.edit().putBoolean("linked_${it.id}", true).apply() }
    }

    /**
     * The last constellation of a town: a small sky with only rules the player knows, chosen the first time and kept, so
     * closing the puzzle never changes it. Kamon's is Cassiopeia, the one famous constellation no circle uses. The
     * others avoid the constellations of the towns around (SmallCircles.fresh), so nobody draws the same one twice in a row.
     */
    fun sky(ctx: Context, save: Save, loc: Loc): Sky? {
        val book = Skies.book(ctx)
        val key = "linkSky_${loc.id}"
        save.p.getString(key, null)?.let { id -> book.byId(id)?.let { return it } }
        val easy = StarBonus.pool(ctx, save, 6..10)
        val pick = (if (loc.id == World.HOME.id) easy.filter { it.con in SkyPlan.BONUS } else emptyList())
            .ifEmpty { SmallCircles.fresh(save, book, loc, easy) }
            .ifEmpty { StarBonus.pool(ctx, save, 3..14) }
        if (pick.isEmpty()) return null
        val e = pick[(loc.id * 31) % pick.size]
        save.p.edit().putString(key, e.id).apply()
        return book.build(e)
    }

    /**
     * The lit roads as (from, to): every road out of a linked town, and for a town opened some other way (an old save's
     * walks) the road from an open neighbour, so no open town stands alone on the map. [skip]: towns whose roads are not
     * lit yet (the map is about to play them).
     */
    fun roads(save: Save, skip: Set<Int> = emptySet()): List<Pair<Loc, Loc>> {
        val open = World.open(save)
        fun lit(l: Loc) = linked(save, l) && l.id !in skip
        val out = Atlas.ROADS.mapNotNull { (a, b) ->
            val la = World.loc(a) ?: return@mapNotNull null; val lb = World.loc(b) ?: return@mapNotNull null
            if (lit(la)) la to lb else if (lit(lb)) lb to la else null
        }.toMutableList()
        open.filter { l -> l.id != World.HOME.id && World.neighbours(l).none { linked(save, it) } && !lit(l) }.forEach { l ->
            World.neighbours(l).firstOrNull { it in open }?.let { o -> if (out.none { (x, y) -> (x == o && y == l) || (x == l && y == o) }) out += o to l }
        }
        return out
    }

    /** Before the bar, these towns opened with walks and Study: id and the Ley energy each one needed. */
    private val OLD_WALKS = mapOf(8 to 150L, 11 to 4_150L, 14 to 16_150L)

    /**
     * At launch. A save from before the bar keeps every town it had, and its restored towns are already connected. Then
     * what a closed game may have left halfway: Study and Walk open with Kamon's last circle.
     */
    fun sync(save: Save) {
        if (!save.p.getBoolean("linkMig", false)) {
            OLD_WALKS.forEach { (id, need) -> if (save.points >= need) World.loc(id)?.let { save.openScene(it.scenes.first().place.id) } }
            if (save.tutorial >= Tutorial.DONE) {
                // Small towns had one circle then: a finished one stays finished.
                val whole = World.locations.filter { l -> l.scenes.all { save.circleDone(it.place.id) } }
                whole.flatMap { SmallCircles.of(it) }.forEach { save.setCircleDone(it.id) }
                whole.forEach { link(save, it) }
                markSeen(save)
            }
            save.p.edit().putBoolean("linkMig", true).apply()
        }
        if (save.tutorial >= Tutorial.DONE) settle(save)
        if (save.tutorial >= Tutorial.DONE && World.restored(save, World.HOME) && !save.studyOpen) { save.studyOpen = true; save.walkOpen = true }
    }

    /** Linked towns whose roads the map has not played yet. */
    fun unseen(save: Save): List<Loc> {
        val seen = save.p.getStringSet("linkSeen", null) ?: emptySet()
        return World.locations.filter { linked(save, it) && it.id.toString() !in seen }
    }
    fun markSeen(save: Save) =
        save.p.edit().putStringSet("linkSeen", World.locations.filter { linked(save, it) }.map { it.id.toString() }.toSet()).apply()
}

private val SegTrack = Color(0xFF140A1E)
private val SegTop = Color(0xFF9FF5E6)
private val SegMid = Color(0xFF39D6C0)
private val SegLow = Color(0xFF1C8C86)

/**
 * The bar itself: one segment per step, with a wider gap after each circle, so a player sees how much one place is worth.
 * [done] may lie between two steps while it fills. [glow] 0..1 lights the next segment to fill.
 */
@Composable
fun StepBar(done: Float, total: Int, modifier: Modifier, height: Dp = 9.dp, glow: Float = 0f) {
    Canvas(modifier.height(height)) {
        if (total <= 0) return@Canvas
        val groups = (total + Connection.PER_CIRCLE - 1) / Connection.PER_CIRCLE
        val gap = 1.5.dp.toPx(); val wide = 5.dp.toPx()
        val w = (size.width - (groups - 1) * wide - (total - groups) * gap) / total
        val r = CornerRadius(size.height * 0.35f)
        var x = 0f
        for (i in 0 until total) {
            val f = (done - i).coerceIn(0f, 1f)
            drawRoundRect(SegTrack, Offset(x, 0f), Size(w, size.height), r)
            if (f > 0f) {
                drawRoundRect(Brush.verticalGradient(listOf(SegTop, SegMid, SegLow)), Offset(x, 0f), Size((w * f).coerceAtLeast(size.height * 0.5f).coerceAtMost(w), size.height), r)
                if (f < 1f) {   // a soft round light rides the fill
                    val c = Offset(x + w * f, size.height / 2f); val g = size.height * 2.2f
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), Turquoise.copy(alpha = 0.5f), Color.Transparent), c, g), g, c)
                }
            } else if (glow > 0f && i == done.toInt()) drawRoundRect(Turquoise.copy(alpha = 0.45f * glow), Offset(x, 0f), Size(w, size.height), r)
            x += w + if ((i + 1) % Connection.PER_CIRCLE == 0) wide else gap
        }
    }
}

/**
 * The slim corner chip with the bar of the town Gogo is in (bottom left, never over the magic circle's runes). A new step
 * fills its segment with a chime that climbs as the bar fills, a tick and a pop. [fill] lives in the game screen, so a step
 * made while the chip is hidden (a puzzle, a dialogue) still plays when it comes back.
 * [ready]: the bar is full, and the chip opens the last constellation.
 */
@Composable
fun ConnectionChip(fill: Animatable<Float, AnimationVector1D>, steps: Int, total: Int, title: String, ready: Boolean, modifier: Modifier, onTap: (() -> Unit)?) {
    val view = LocalView.current
    val ctx = LocalContext.current
    val pop = remember { Animatable(0f) }
    var burst by remember { mutableIntStateOf(0) }
    val beat = rememberInfiniteTransition(label = "bar")
    val pulse by beat.animateFloat(0f, 1f, infiniteRepeatable(tween(850), RepeatMode.Reverse), label = "bar")
    LaunchedEffect(steps, total) {
        if (fill.value > steps) fill.snapTo(steps.toFloat())
        if (fill.value < steps - 0.01f) {
            delay(250)
            fill.animateTo(steps.toFloat(), tween(650, easing = FastOutSlowInEasing))
            val full = steps >= total
            burst++
            if (full) { Sfx.play(R.raw.sfx_wake, 0.6f); Haptic.buzz(ctx, 30, 60, 60) }
            else { Sfx.play(R.raw.sfx_found, 0.45f, 0.8f + 0.5f * steps / total.coerceAtLeast(1)); Haptic.tick(view) }
            pop.snapTo(if (full) 1.6f else 1f)
            pop.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = 260f))
        }
    }
    val shape = RoundedCornerShape(10.dp)
    Column(modifier
        .graphicsLayer { val k = 1f + 0.08f * pop.value + (if (ready) 0.02f * pulse else 0f); scaleX = k; scaleY = k; transformOrigin = TransformOrigin(0f, 1f) }
        .width(if (ready) 226.dp else 190.dp).clip(shape)
        .background(KitInk).border(if (ready) 2.dp else 1.5.dp, if (ready) Turquoise.copy(alpha = 0.55f + 0.45f * pulse) else HudGoldLine, shape)
        // Nothing to press while the place is being cleaned: a wipe that starts here goes through to the scene.
        .then(if (onTap != null) Modifier.clickable(onClick = debounced(onTap)) else Modifier)
        .padding(horizontal = 8.dp, vertical = 4.dp)) {
        Row {
            Text(if (ready) "→ Draw the last constellation" else title, color = if (ready) CallInk else Kit.Cream, maxLines = 1, softWrap = false,
                fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
            if (!ready) {
                Spacer(Modifier.width(6.dp))
                Text("${fill.value.roundToInt()}/$total", color = Kit.Gold, maxLines = 1, softWrap = false, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        Spacer(Modifier.height(2.dp))
        Box {
            StepBar(fill.value, total, Modifier.fillMaxWidth(), glow = pulse)
            if (burst > 0) androidx.compose.runtime.key(burst) { SparkBurst(Modifier.matchParentSize().scale(1f, 7f), count = if (steps >= total) 22 else 10) }
        }
    }
}
