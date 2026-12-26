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
    class Quest(val id: String, val town: Int, val kind: Kind, val sky: String?, val place: String) {
        /** Set for a find quest: what lies hidden under its place's cover (see [Find]). */
        val find: Find? get() = FINDS[id]
    }

    /**
     * FIND QUESTS (Raphael, 2026-12-25, call 3 of the whole-game review: "we can give specific targets for players to find
     * while they clean"). The thing lies under its place's cover; the cleaning card names it, and the quest is done when
     * the cleaning uncovers it (or when the place is finished, if it was missed). It gives what it is, as an Album sticker
     * ([sticker]) or one [material], with the usual XP and town materials.
     * [what]: its name in the card and in the lines. [fx], [fy]: where it lies, as shares of the painting (null: on the
     * stones of the circle on the left, inside the view the place opens on and clear of the chest button).
     * Lines in quests.txt: <quest>_find_title, <quest>_find (when the cleaning starts), <quest>_found (once it is found).
     * A place cleaned before find quests existed keeps the quest's constellation and its first lines (<quest>_intro, _done).
     * One per town where the art fits (14 of 78); the others wait for art of their own.
     */
    class Find(val what: String, val art: Int, val sticker: String? = null, val material: String? = null, val fx: Float? = null, val fy: Float? = null)

    private val FINDS = mapOf(
        // At the foot of the tea house's steps, inside the first view and clear of the chest button.
        "q9s2" to Find("the tea house's recipe card", R.drawable.item_tea_recipe, sticker = "tea_recipe", fx = 0.335f, fy = 0.69f),
        "q8s1" to Find("the lamplighter's firefly jar", R.drawable.item_firefly_jar, sticker = "firefly"),
        "q8s2" to Find("the hunter's name stone", R.drawable.item_name_stone, sticker = "name_stone"),
        "q11s1" to Find("the pony's pink ribbon", R.drawable.item_ribbon, sticker = "ribbon"),
        "q11s2" to Find("the singing chime", R.drawable.item_singing_shard, sticker = "singing_shard"),
        "q14s1" to Find("the cats' breakfast bell", R.drawable.item_temple_bell, sticker = "temple_bell"),
        "q10s1" to Find("the carpenter's spectacles", R.drawable.item_spectacles, sticker = "spectacles"),
        "q12s1" to Find("the guides' map", R.drawable.item_map_corner, sticker = "map_corner"),
        "q20s1" to Find("the lost letter", R.drawable.item_letter, sticker = "letter"),
        "q2s1" to Find("the market ledger", R.drawable.item_trade_ledger, sticker = "ledger"),
        "q6s1" to Find("the gardener's reading lens", R.drawable.item_reading_lens, sticker = "reading_lens"),
        "q4s1" to Find("the beekeeper's notes", R.drawable.item_notes, material = "notes"),
        "q23s1" to Find("the baker's star anise", R.drawable.item_star_anise, material = "star_anise"),
        "q3s1" to Find("the glassblower's green glass", R.drawable.item_sea_glass, material = "sea_glass"),
    )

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
        if (save.tutorial < Tutorial.DONE) return false
        if (World.open(save).none { it.id == q.town }) return false
        // A find quest is open while its place is still to clean: the cleaning plays it (no light, no waiting for the others).
        if (finding(save, q)) return true
        if (!save.circleDone(q.place)) return false
        val stories = ofTown(q.town).filter { it.kind == Kind.STORY }
        return if (q.kind == Kind.STORY) stories.takeWhile { it !== q }.all { done(save, it) } else stories.all { done(save, it) }
    }

    fun open(save: Save, q: Quest) = !done(save, q) && unlocked(save, q)

    // ---- Find quests (see Find)

    /** A find quest whose place still has to be cleaned: its town is open and nothing has found it yet. */
    fun finding(save: Save, q: Quest) = q.find != null && save.tutorial >= Tutorial.DONE && !done(save, q) &&
        Clean.needed(save, q.place) && World.open(save).any { it.id == q.town }
    /** The things hidden under this place's cover now. */
    fun findsHere(save: Save, place: String): List<Quest> = all.filter { it.place == place && finding(save, it) }
    /** Found by cleaning (its title and lines are the find's from then on). */
    fun foundByCleaning(save: Save, q: Quest) = save.p.getBoolean("q_found_${q.id}", false)
    /** Where it lies (painting pixels). */
    fun spot(place: Place, f: Find): Pt = Pt(f.fx?.let { it * place.width } ?: (place.circle.x - place.circleRx * 0.55f),
        f.fy?.let { it * place.height } ?: (place.circle.y - place.circleRy * 0.45f))
    /** Its height in the painting. */
    fun findSize(place: Place) = place.height * 0.1f
    /** Uncovered: most of the cleaning grid's cells over it are clean. */
    fun uncovered(wipe: Clean.Wipe, place: Place, f: Find): Boolean {
        val p = spot(place, f)
        val r = max(findSize(place) * 0.5f, max(place.width / wipe.cols.toFloat(), place.height / wipe.rows.toFloat()))
        return wipe.cleanIn(p.x - r, p.x + r, p.y - r * 1.2f, p.y + r * 0.4f) >= 0.6f
    }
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

    fun title(ctx: Context, q: Quest, save: Save? = null): String =
        (if (save != null && q.find != null && (finding(save, q) || foundByCleaning(save, q)) && Dialogue.has(ctx, "${q.id}_find_title"))
            Dialogue.lines(ctx, "${q.id}_find_title").firstOrNull() else null)
        ?: (if (Dialogue.has(ctx, "${q.id}_title")) Dialogue.lines(ctx, "${q.id}_title").firstOrNull() else null) ?: when (q.kind) {
            Kind.RESCUE -> "The critters of ${Atlas.name(q.town)}"
            Kind.HARD -> "The great constellation of ${Atlas.name(q.town)}"
            Kind.STORY -> "A story of ${Atlas.name(q.town)}"
        }

    /**
     * Before a quest. Only the player's first critter rescue explains the red crystal and the ley light (block rescue_first, in
     * place of the town's own second line); the same town keeps the explanation until its rescue has been played.
     */
    fun intro(ctx: Context, save: Save, q: Quest): List<Dialogue.Beat> {
        val own = Dialogue.block(ctx, "${q.id}_intro")
        if (q.kind != Kind.RESCUE) return own
        if (all.any { it.kind == Kind.RESCUE && Rescue.rescued(save, it.town) > 0 }) return own
        val told = save.p.getInt("rescue_told", 0)
        if (told != 0 && told != q.town) return own
        save.p.edit().putInt("rescue_told", q.town).apply()
        return own.take(1) + Dialogue.block(ctx, "rescue_first")
    }
    fun outro(ctx: Context, q: Quest): List<Dialogue.Beat> = if (Dialogue.has(ctx, "${q.id}_done")) Dialogue.block(ctx, "${q.id}_done") else emptyList()
    /** A find quest's lines when its cleaning starts, and once the thing is found. */
    fun findIntro(ctx: Context, q: Quest): List<Dialogue.Beat> = if (Dialogue.has(ctx, "${q.id}_find")) Dialogue.block(ctx, "${q.id}_find") else emptyList()
    fun findOutro(ctx: Context, q: Quest): List<Dialogue.Beat> = if (Dialogue.has(ctx, "${q.id}_found")) Dialogue.block(ctx, "${q.id}_found") else emptyList()

    /** Its constellation at the player's stage (the hard ones mix more rules and more stars). */
    fun sky(ctx: Context, save: Save, q: Quest): Sky? {
        val code = q.sky ?: return null
        return Skies.forQuest(ctx, code, if (q.kind == Kind.HARD) SkyKind.CHALLENGE else SkyKind.SIDE, save)
    }

    // ---- Rewards: a story quest gives XP and two of the town's materials; a hard constellation more, and a sticker.

    class Reward(val xp: Long, val finds: Map<String, Int>, val sticker: Sticker?)

    fun complete(ctx: Context, save: Save, q: Quest, byFind: Boolean = false): Reward? {
        if (q.kind == Kind.RESCUE || done(save, q)) return null
        val e = save.p.edit().putBoolean("q_done_${q.id}", true)
        if (byFind) e.putBoolean("q_found_${q.id}", true)
        e.apply()
        save.bump("quests")  // the To-Go List's "Finish a town quest"
        val hard = q.kind == Kind.HARD
        val xp = if (hard) HARD_XP else STORY_XP
        save.xp = save.xp + xp
        val pool = World.loc(q.town)?.materials ?: listOf("twig", "leaf", "pebble")
        val r = Random(System.nanoTime())
        val finds = LinkedHashMap<String, Int>()
        repeat(if (hard) HARD_MATS else STORY_MATS) { val m = pool[r.nextInt(pool.size)]; finds[m] = (finds[m] ?: 0) + 1 }
        // A find quest also gives the thing that was found: one of it, or its sticker (once).
        val f = if (byFind) q.find else null
        f?.material?.let { finds[it] = (finds[it] ?: 0) + 1 }
        finds.forEach { (k, v) -> save.add(k, v) }
        val sticker = if (hard) save.nextSticker()?.also { save.addSticker(it.id) }
            else f?.sticker?.let { Stickers.byId(it) }?.takeIf { !save.hasSticker(it.id) }?.also { save.addSticker(it.id) }
        save.addLog(title(ctx, q, save), "Quest done in ${Atlas.name(q.town)}: +$xp XP, ${Game.findsText(finds)}" +
            (sticker?.let { ", and the ${it.name} sticker" } ?: "") + ".")
        return Reward(xp, finds, sticker)
    }

    fun rewardText(r: Reward) = "✓ **Quest done!** +${r.xp} XP · ${Game.findsText(r.finds)}" + (r.sticker?.let { " · the **${it.name}** sticker" } ?: "")

    // ---- A find quest's thing in the place

    /** Under the cover (drawn under the dust layer, so the cleaning uncovers it): its picture on the floor, with a soft shadow. */
    fun DrawScope.drawHiddenFind(layout: SceneLayout, f: Find, img: androidx.compose.ui.graphics.ImageBitmap) {
        val place = layout.place
        val p = layout.pt(spot(place, f)); val h = findSize(place) * layout.scale; val w = h * img.width / img.height
        drawOval(Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent), p, w * 0.55f), Offset(p.x - w * 0.55f, p.y - h * 0.12f), Size(w * 1.1f, h * 0.24f))
        drawThing(img, p, w, h, 1f)
    }

    /**
     * Over the cover, where something lies: a soft glow that comes and goes every 3 seconds, with a ring that opens (GUIDE
     * RULE: nobody has to guess). It is easy to miss at first and gets stronger with [near] (0..1, the share already cleaned),
     * so there is something to look for. Round glows only (BANNED FX).
     */
    fun DrawScope.drawFindGlint(layout: SceneLayout, f: Find, t: Float, near: Float) {
        val place = layout.place
        val sp = spot(place, f)
        val size0 = findSize(place)
        val p = layout.pt(Pt(sp.x, sp.y - size0 * 0.5f))
        val u = ((t % 3f) / 3f / 0.55f).coerceIn(0f, 1f)
        val k = sin(u * kotlin.math.PI.toFloat()) * (0.6f + 0.4f * near.coerceIn(0f, 1f))
        if (k <= 0.01f) return
        val r = size0 * layout.scale * 1.15f
        drawCircle(Brush.radialGradient(0f to Color(0xFFFFE9A8).copy(alpha = 0.85f * k), 0.35f to Color(0xFFFFD98A).copy(alpha = 0.38f * k),
            1f to Color.Transparent, center = p, radius = r), r, p, blendMode = androidx.compose.ui.graphics.BlendMode.Screen)
        drawCircle(Color(0xFFFFF3CF).copy(alpha = 0.55f * k), r * (0.25f + 0.65f * u), p, style = Stroke(r * 0.035f))
        drawCircle(Color.White.copy(alpha = 0.9f * k), r * 0.07f, p)
    }

    /**
     * Just found: it bounces out of the floor, rises big in front of everything with a warm glow, and floats there until its
     * lines are said. From [gone] on (seconds of [age]; -1 = not yet) it flies to Gogo's hands ([hands], screen) and is hers.
     */
    fun DrawScope.drawFoundFind(layout: SceneLayout, f: Find, img: androidx.compose.ui.graphics.ImageBitmap, age: Float, gone: Float, hands: Offset) {
        val small = findSize(layout.place) * layout.scale / img.height          // screen pixels per picture pixel, on the floor
        val big = size.height * 0.27f / max(img.width, img.height)              // and held up in the air
        val from = layout.pt(spot(layout.place, f)).let { Offset(it.x, it.y - img.height * small * 0.5f) }
        val side = size.height * 0.2f
        val up = Offset(from.x.coerceIn(side, max(side, size.width - side)), size.height * 0.4f)
        // The bounce (0.3 s), then the rise (0.55 s, soft at both ends).
        val b = (age / 0.3f).coerceIn(0f, 1f) - 1f
        val back = 1f + 2.7f * b * b * b + 1.7f * b * b
        val v = ((age - 0.22f) / 0.55f).coerceIn(0f, 1f); val rise = v * v * (3f - 2f * v)
        // And home to her hands (0.45 s, faster and faster).
        val w = if (gone >= 0f) ((age - gone) / 0.45f).coerceIn(0f, 1f) else 0f
        if (w >= 1f) return
        val fly = w * w
        val bob = size.height * 0.008f * sin(age * 2.6f) * rise
        val held = Offset(from.x + (up.x - from.x) * rise, from.y + (up.y - from.y) * rise + bob)
        val c = Offset(held.x + (hands.x - held.x) * fly, held.y + (hands.y - held.y) * fly)
        val k = (small * (0.55f + 0.45f * back) + (big - small) * rise) * (1f - 0.8f * fly)
        val pw = img.width * k; val ph = img.height * k
        val glow = max(pw, ph) * (1.05f + 0.05f * sin(age * 3f))
        val flash = (1f - age / 0.5f).coerceIn(0f, 1f)
        drawCircle(Brush.radialGradient(0f to Color(0xFFFFF0C8).copy(alpha = 0.6f + 0.35f * flash), 0.45f to Color(0xFFFFD98A).copy(alpha = 0.3f + 0.3f * flash),
            1f to Color.Transparent, center = c, radius = glow), glow, c, blendMode = androidx.compose.ui.graphics.BlendMode.Screen)
        // Small dots of light thrown out by the bounce.
        val d = age / 0.8f
        if (d < 1f) for (n in 0 until 16) {
            val a = n * 0.3927f + 0.2f * (n % 3)
            val far = size.height * (0.06f + (0.14f + 0.05f * (n % 4)) * (1f - (1f - d) * (1f - d)))
            drawCircle(Color(0xFFFFE9A8).copy(alpha = 1f - d), size.height * (0.004f + 0.002f * (n % 3)) * (1f - 0.5f * d),
                Offset(from.x + kotlin.math.cos(a) * far, from.y + sin(a) * far))
        }
        drawThing(img, Offset(c.x, c.y + ph / 2f), pw, ph, 1f)
    }

    private fun DrawScope.drawThing(img: androidx.compose.ui.graphics.ImageBitmap, feet: Offset, w: Float, h: Float, a: Float) {
        drawImage(img, androidx.compose.ui.unit.IntOffset.Zero, androidx.compose.ui.unit.IntSize(img.width, img.height),
            androidx.compose.ui.unit.IntOffset((feet.x - w / 2f).toInt(), (feet.y - h).toInt()), androidx.compose.ui.unit.IntSize(w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)),
            alpha = a, filterQuality = androidx.compose.ui.graphics.FilterQuality.High)
    }

    // ---- The light in the place.

    /**
     * Where a quest light floats: left (slot 0) or right (slot 1) of the circle, above the ground. It stays inside the view
     * the place opens on (centred on Gogo in her circle), so a narrow screen or a wide panorama never leaves it off screen.
     */
    fun lightAt(layout: SceneLayout, slot: Int): Pt {
        val place = layout.place
        val side = if (slot == 0) -1f else 1f
        // A small town's small circles lie at both sides: its lights float nearer to Gogo.
        val off = minOf(place.circleRx * (if (SmallCircles.here(place).isEmpty()) 1.3f else 0.68f), layout.screen.width / layout.scale / 2f * 0.72f)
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
                val finding = Quests.finding(save, q)
                val kind = if (finding || Quests.foundByCleaning(save, q)) "Find"
                    else when (q.kind) { Quests.Kind.STORY -> "Story"; Quests.Kind.RESCUE -> "Critter rescue"; Quests.Kind.HARD -> "Hard constellation" }
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text((if (done) "✓ " else "") + if (open || done) Quests.title(ctx, q, save) else "A new quest", color = if (done) CallInk else Parch.Ink,
                            fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = tsp(18))
                        val detail = when {
                            done -> "$kind · done"
                            finding -> "Clean **${place?.name ?: Atlas.name(id)}** to find **${q.find?.what}**."
                            open -> "$kind · ${place?.name ?: Atlas.name(id)}" + if (q.kind == Quests.Kind.HARD) " · **bigger rewards**" else ""
                            !save.circleDone(q.place) -> "Fix the magic circle of **${place?.name ?: Atlas.name(id)}** first."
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
        if (towns.isEmpty()) Body("Fix a magic circle, and its town's quests appear here.", center = true, modifier = Modifier.fillMaxWidth())
    }
}
