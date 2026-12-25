package com.littlewitch.gogo

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * TOWN QUESTS (Raphael, 2026-12-24: "In every single location we visit we have quests that appear that are tied to the
 * lore"). Every town has a short chain: its story quests (one per small constellation of the town, SkyPlan sides), then
 * the critter rescue (every town but Kamon) and the town's hard constellation (optional, bigger rewards).
 * Nothing waits on them: the map opens by waking circles.
 *
 * A quest shows as a light in its place once that place's circle is awake. A tap plays Gogo's lines
 * (assets/dialogue/quests.txt: <id>_intro, <id>_done, <id>_title), then its constellation or the rescue.
 * Save keys: q_done_<id>, q_seen_<id> (the menu's dot). A rescue is done when Rescue says so.
 */
object Quests {
    enum class Kind { STORY, RESCUE, HARD }

    /** [sky]: the constellation code (none for a rescue). Its light shows in [place] (a place id). */
    class Quest(val id: String, val town: Int, val kind: Kind, val sky: String?, val place: String)

    const val STORY_XP = 120L
    const val HARD_XP = 300L
    private const val STORY_MATS = 2
    private const val HARD_MATS = 4

    /** Where the quests of the first towns happen (the far towns have one place each; a rescue uses its own painting). */
    private val PLACES = mapOf(
        "q9s1" to "cave", "q9s2" to "tea_garden", "q9h" to "observatory",
        "q8s1" to "grove", "q8s2" to "red_ruins", "q8h" to "grand_library",
        "q11s1" to "caravan", "q11s2" to "sky", "q11h" to "galaxy",
    )

    /** Every quest, town by town in SkyPlan order; in a town: s1, s2, the rescue, the hard one. */
    val all: List<Quest> by lazy {
        SkyPlan.TOWNS.flatMap { t ->
            val loc = World.loc(t.id) ?: return@flatMap emptyList()
            val first = loc.scenes.first().place.id
            fun at(id: String) = PLACES[id] ?: first
            buildList {
                t.sides.forEachIndexed { i, c -> "q${t.id}s${i + 1}".let { add(Quest(it, t.id, Kind.STORY, c, at(it))) } }
                if (Rescue.has(t.id)) add(Quest("q${t.id}r", t.id, Kind.RESCUE, null, Rescue.backdrop(t.id).id))
                add(Quest("q${t.id}h", t.id, Kind.HARD, t.hard, at("q${t.id}h")))
            }
        }
    }

    fun byId(id: String?) = all.firstOrNull { it.id == id }
    fun ofTown(town: Int) = all.filter { it.town == town }

    fun done(save: Save, q: Quest) = if (q.kind == Kind.RESCUE) Rescue.done(save, q.town) else save.p.getBoolean("q_done_${q.id}", false)

    /** Its town is open and its place restored. Story quests come one after the other; the rescue and the hard
     *  constellation wait for the town's stories. */
    fun unlocked(save: Save, q: Quest): Boolean {
        if (save.tutorial < Tutorial.DONE || !save.circleDone(q.place)) return false
        if (World.open(save).none { it.id == q.town }) return false
        val stories = ofTown(q.town).filter { it.kind == Kind.STORY }
        return if (q.kind == Kind.STORY) stories.takeWhile { it !== q }.all { done(save, it) } else stories.all { done(save, it) }
    }

    fun open(save: Save, q: Quest) = !done(save, q) && unlocked(save, q)
    fun openAll(save: Save) = all.filter { open(save, it) }
    /** The lights of this place: at most two, one on each side of its circle. */
    fun here(save: Save, place: String): List<Quest> = all.filter { it.place == place && open(save, it) }.take(2)

    /** An open quest the Quests list hasn't shown yet (the menu's dot; it clears once the list is opened). */
    fun news(save: Save) = openAll(save).any { !save.p.getBoolean("q_seen_${it.id}", false) }
    fun markSeen(save: Save) { val e = save.p.edit(); openAll(save).forEach { e.putBoolean("q_seen_${it.id}", true) }; e.apply() }
    /** A light the player has never tapped gets a small red dot. */
    fun fresh(save: Save, q: Quest) = !save.p.getBoolean("q_tap_${q.id}", false)
    fun tapped(save: Save, q: Quest) = save.p.edit().putBoolean("q_tap_${q.id}", true).apply()

    // ---- Words (Raphael can change them all in quests.txt).

    fun title(ctx: Context, q: Quest): String =
        (if (Dialogue.has(ctx, "${q.id}_title")) Dialogue.lines(ctx, "${q.id}_title").firstOrNull() else null) ?: when (q.kind) {
            Kind.RESCUE -> "The critters of ${Atlas.name(q.town)}"
            Kind.HARD -> "The great constellation of ${Atlas.name(q.town)}"
            Kind.STORY -> "A story of ${Atlas.name(q.town)}"
        }

    fun intro(ctx: Context, q: Quest): List<Dialogue.Beat> = Dialogue.block(ctx, "${q.id}_intro")
    fun outro(ctx: Context, q: Quest): List<Dialogue.Beat> = if (Dialogue.has(ctx, "${q.id}_done")) Dialogue.block(ctx, "${q.id}_done") else emptyList()

    /** Its constellation at the player's stage (the hard ones mix more rules and more stars). */
    fun sky(ctx: Context, save: Save, q: Quest): Sky? {
        val code = q.sky ?: return null
        return Skies.forQuest(ctx, code, if (q.kind == Kind.HARD) SkyKind.CHALLENGE else SkyKind.SIDE, save)
    }

    // ---- Rewards: a story quest gives XP and two of the town's materials; a hard constellation more, and a sticker.

    class Reward(val xp: Long, val finds: Map<String, Int>, val sticker: Sticker?)

    fun complete(ctx: Context, save: Save, q: Quest): Reward? {
        if (q.kind == Kind.RESCUE || done(save, q)) return null
        save.p.edit().putBoolean("q_done_${q.id}", true).apply()
        save.bump("quests")  // the To-Go List's "Finish a town quest"
        val hard = q.kind == Kind.HARD
        val xp = if (hard) HARD_XP else STORY_XP
        save.xp = save.xp + xp
        val pool = World.loc(q.town)?.materials ?: listOf("twig", "leaf", "pebble")
        val r = Random(System.nanoTime())
        val finds = LinkedHashMap<String, Int>()
        repeat(if (hard) HARD_MATS else STORY_MATS) { val m = pool[r.nextInt(pool.size)]; finds[m] = (finds[m] ?: 0) + 1 }
        finds.forEach { (k, v) -> save.add(k, v) }
        val sticker = if (hard) save.nextSticker()?.also { save.addSticker(it.id) } else null
        save.addLog(title(ctx, q), "Quest done in ${Atlas.name(q.town)}: +$xp XP, ${Game.findsText(finds)}" +
            (sticker?.let { ", and the ${it.name} sticker" } ?: "") + ".")
        return Reward(xp, finds, sticker)
    }

    fun rewardText(r: Reward) = "✓ **Quest done!** +${r.xp} XP · ${Game.findsText(r.finds)}" + (if (r.sticker != null) " · a **sticker**" else "")

    // ---- The light in the place.

    /**
     * Where a quest light floats: left (slot 0) or right (slot 1) of the circle, above the ground. It stays inside the view
     * the place opens on (centred on Gogo in her circle), so a narrow screen or a wide panorama never leaves it off screen.
     */
    fun lightAt(layout: SceneLayout, slot: Int): Pt {
        val place = layout.place
        val side = if (slot == 0) -1f else 1f
        val off = minOf(place.circleRx * 1.3f, layout.screen.width / layout.scale / 2f * 0.72f)
        val x = (place.circle.x + side * off).coerceIn(place.width * 0.07f, place.width * 0.93f)
        return Pt(x, place.circle.y - place.circleRy - place.height * 0.10f)
    }

    fun radius(layout: SceneLayout) = max(layout.screen.height * 0.055f, 44f)

    fun onLight(layout: SceneLayout, slot: Int, o: Offset): Boolean {
        val c = layout.pt(lightAt(layout, slot))
        return hypot(o.x - c.x, o.y - c.y) < radius(layout) * 1.7f
    }

    /** The light's box on screen (for the first lesson's spotlight). */
    fun lightRect(layout: SceneLayout, slot: Int): androidx.compose.ui.geometry.Rect {
        val c = layout.pt(lightAt(layout, slot)); val r = radius(layout) * 1.5f
        return androidx.compose.ui.geometry.Rect(c.x - r, c.y - r, c.x + r, c.y + r)
    }

    private val GOLD = Color(0xFFF3D48A)
    private val CREAM = Color(0xFFFFF4DC)
    private fun tint(k: Kind) = when (k) {
        Kind.STORY -> Color(0xFF5EE6CF)   // turquoise, like the call to action
        Kind.RESCUE -> Color(0xFF8CF08A)  // Gogo's ley green
        Kind.HARD -> Color(0xFFFFB45A)    // amber: harder, better rewards
    }

    /**
     * A floating medallion over the place: a soft glow that breathes, a ground glow under it, rising motes, and its sign
     * (a little constellation for a story, a bigger one with a second ring for a hard one, a paw for a rescue).
     * Soft round glows only (BANNED FX: no cross sparkles). [fresh]: never tapped, a small red dot.
     */
    fun DrawScope.drawLight(layout: SceneLayout, q: Quest, slot: Int, t: Float, fresh: Boolean) {
        val base = layout.pt(lightAt(layout, slot))
        val r = radius(layout)
        val col = tint(q.kind)
        val pulse = 0.5f + 0.5f * sin(t * 2.6f + slot * 1.3f)
        val c = Offset(base.x, base.y + sin(t * 2.1f + slot * 1.7f) * r * 0.12f)
        // On the ground below: a soft pool of light.
        val g = layout.pt(Pt(lightAt(layout, slot).x, layout.place.circle.y + layout.place.circleRy * 0.15f))
        val gw = r * 2.4f; val gh = r * 0.55f
        drawOval(Brush.radialGradient(listOf(col.copy(alpha = 0.30f + 0.12f * pulse), col.copy(alpha = 0f)), g, gw),
            Offset(g.x - gw, g.y - gh), Size(gw * 2f, gh * 2f))
        // A faint thread of light from the ground up to it.
        drawLine(Brush.verticalGradient(listOf(col.copy(alpha = 0f), col.copy(alpha = 0.35f)), c.y, g.y), Offset(c.x, c.y + r), Offset(c.x, g.y),
            strokeWidth = r * 0.10f, cap = StrokeCap.Round)
        // The breathing glow.
        val gr = r * (2.0f + 0.3f * pulse)
        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.42f + 0.22f * pulse), col.copy(alpha = 0f)), c, gr), gr, c)
        // The medallion.
        drawCircle(Color(0xFF241538).copy(alpha = 0.94f), r, c)
        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.35f), Color.Transparent), c, r), r, c)
        drawCircle(GOLD, r, c, style = Stroke(r * 0.11f))
        if (q.kind == Kind.HARD) drawCircle(GOLD.copy(alpha = 0.55f + 0.35f * pulse), r * 1.2f, c, style = Stroke(r * 0.05f))
        // Its sign.
        if (q.kind == Kind.RESCUE) {
            drawOval(CREAM, Offset(c.x - r * 0.30f, c.y - r * 0.02f), Size(r * 0.60f, r * 0.46f))
            listOf(-0.40f to -0.14f, -0.15f to -0.40f, 0.15f to -0.40f, 0.40f to -0.14f).forEach { (x, y) ->
                drawCircle(CREAM, r * 0.13f, Offset(c.x + x * r, c.y + y * r))
            }
        } else {
            val pts = (if (q.kind == Kind.HARD) listOf(-0.52f to 0.22f, -0.22f to -0.32f, 0.08f to 0.10f, 0.36f to -0.40f, 0.50f to 0.30f)
                else listOf(-0.46f to 0.24f, -0.12f to -0.30f, 0.20f to 0.08f, 0.46f to -0.28f)).map { (x, y) -> Offset(c.x + x * r, c.y + y * r) }
            pts.zipWithNext { a, b -> drawLine(col.copy(alpha = 0.9f), a, b, strokeWidth = r * 0.07f, cap = StrokeCap.Round) }
            pts.forEachIndexed { i, p ->
                val tw = 0.75f + 0.25f * sin(t * 3.1f + i * 1.9f)
                drawCircle(Brush.radialGradient(listOf(CREAM.copy(alpha = 0.7f * tw), Color.Transparent), p, r * 0.26f), r * 0.26f, p)
                drawCircle(CREAM, r * 0.10f, p)
            }
        }
        // Motes rising from it.
        for (i in 0 until 6) {
            val ph = (t * 0.32f + i / 6f) % 1f
            val p = Offset(c.x + sin(i * 2.3f + t * 0.9f) * r * 0.7f, c.y - r * 0.6f - ph * r * 1.6f)
            drawCircle(col.copy(alpha = (1f - ph) * 0.65f), r * 0.055f * (1.2f - ph * 0.6f), p)
        }
        if (fresh) {
            val d = Offset(c.x + r * 0.74f, c.y - r * 0.74f)
            drawCircle(Color.White, r * (0.22f + 0.03f * pulse), d)
            drawCircle(Color(0xFFE0453A), r * (0.17f + 0.03f * pulse), d)
        }
    }
}

/**
 * The Quests list (menu): every open town with its quests. Done ones carry a check, open ones a Go button (or
 * "Here!"); the next ones only say what opens them. Opening the list clears the menu's dot.
 */
@Composable
fun QuestPanel(save: Save, here: Place, ver: Int, onGo: (Quests.Quest) -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { Quests.markSeen(save) }
    val towns = remember(ver) {
        val open = World.open(save).map { it.id }.toSet()
        SkyPlan.TOWNS.map { it.id }.filter { it in open }.sortedBy { if (it == World.locOf(here)?.id) 0 else 1 }
    }
    Modal(onClose, width = 640.dp, height = 340.dp) {
        Title("Quests")
        val doneAll = Quests.all.count { Quests.done(save, it) }
        Body("Done: **$doneAll/${Quests.all.size}**. A **quest light** shows where Gogo can help.", size = 16)
        Spacer(Modifier.height(4.dp))
        towns.forEach { id ->
            val qs = Quests.ofTown(id)
            if (qs.isEmpty()) return@forEach
            Text(Atlas.name(id), color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(19),
                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
            var lockedShown = false
            qs.forEach { q ->
                val done = Quests.done(save, q)
                val open = !done && Quests.unlocked(save, q)
                if (!done && !open) {
                    // Only the first locked quest says what opens it; the rest of the chain stays a surprise.
                    if (lockedShown) return@forEach
                    lockedShown = true
                }
                val place = Places.byId(q.place)
                val kind = when (q.kind) { Quests.Kind.STORY -> "Story"; Quests.Kind.RESCUE -> "Critter rescue"; Quests.Kind.HARD -> "Hard constellation" }
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text((if (done) "✓ " else "") + if (open || done) Quests.title(ctx, q) else "A new quest", color = if (done) CallInk else Parch.Ink,
                            fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
                        val detail = when {
                            done -> "$kind · done"
                            open -> "$kind · ${place?.name ?: Atlas.name(id)}" + if (q.kind == Quests.Kind.HARD) " · **bigger rewards**" else ""
                            !save.circleDone(q.place) -> "Wake the magic circle of **${place?.name ?: Atlas.name(id)}** first."
                            else -> "After the quests before it."
                        }
                        Text(rich(detail), fontSize = tsp(14), lineHeight = tsp(18))
                    }
                    if (open) {
                        if (q.place == here.id) Text("Here!", color = CallInk, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18),
                            modifier = Modifier.padding(end = 8.dp))
                        else ScrollButton("Go", main = true, glow = !save.p.getBoolean("q_tap_${q.id}", false)) { onGo(q) }
                    }
                }
            }
        }
        if (towns.isEmpty()) Body("Wake a magic circle, and its town's quests appear here.", center = true, modifier = Modifier.fillMaxWidth())
    }
}
