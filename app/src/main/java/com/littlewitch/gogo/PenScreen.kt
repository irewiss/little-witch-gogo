package com.littlewitch.gogo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * The Critter Pen (Raphael, 2026-12-15): a big low fence with no roof where the small critters Gogo collects hop
 * around and look silly. Starter rush (2026-12-18): the first visit hands out a critter, snacks and Pen toys; a snack
 * left in the trough calls a new critter who hops in a few seconds later, while you watch; tapping a critter feeds
 * it, and every few hearts it brings a gift (a Pen toy, else materials). Toys stand on their own spots and the
 * critters use them.
 *
 * Art hooks: the painting goes in assets/places/critter_pen_0.webp and _1.webp (two 2172-wide strips, like the
 * Scenes); each critter's frames in assets/critters/<id>/ as idle_01.webp... and silly_01.webp..., facing right;
 * each toy in assets/pen/<toy id>.webp. Until then the pen, the toys and unpainted critters are drawn in code.
 */
private class Roamer(val c: Critter, var x: Float, var y: Float, var dir: Float, val speed: Float, val hopEvery: Float) {
    var hopT = Random.nextFloat() * 2f
    var sillyT = -10f
    var nameT = -10f
    var say: String? = null
    var turnAt = 2f + Random.nextFloat() * 5f
    /** Hopping in over the fence: start time (or -1), from where, to where. */
    var enterT = -1f; var fromX = 0f; var toX = 0f; var toY = 0f
    /** Going to use a toy: which, and until when it stays there. */
    var toy: PenToy? = null; var useUntil = -1f; var nextToyAt = 4f + Random.nextFloat() * 8f
}

/** The trough's spot (feet), as fractions of the screen. */
private const val TROUGH_X = 0.095f
private const val TROUGH_Y = 0.535f
private const val ENTER_S = 1.6f
private val CallTeal = Color(0xFF0A6E5F)

@Composable
fun PenScreen(save: Save, ver: Int, onChanged: () -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    var pv by remember { mutableIntStateOf(0) }
    fun changed() { pv++; onChanged() }
    var bg by remember { mutableStateOf<List<ImageBitmap>?>(null) }
    var frames by remember { mutableStateOf<Map<String, Pair<List<ImageBitmap>, List<ImageBitmap>>>>(emptyMap()) }
    var toyArt by remember { mutableStateOf<Map<String, ImageBitmap>>(emptyMap()) }
    var t by remember { mutableFloatStateOf(0f) }
    var pan by remember { mutableFloatStateOf(0.5f) }
    val roamers = remember { mutableStateListOf<Roamer>() }
    fun newRoamer(c: Critter, i: Int) = Roamer(c, 0.15f + Random.nextFloat() * 0.7f, 0.62f + (i % 5) * 0.05f + Random.nextFloat() * 0.02f,
        if (Random.nextBoolean()) 1f else -1f, 0.018f + Random.nextFloat() * 0.025f, 1.2f + Random.nextFloat() * 2.2f)
    if (roamers.isEmpty()) Critters.all.filter { save.hasCritter(it.id) }.forEachIndexed { i, c -> roamers += newRoamer(c, i) }

    // ---- Moments: a critter hopping in, the big cards, hearts, toys popping onto their spots.
    var lureSnack by remember { mutableStateOf<String?>(null) }   // in the trough, waiting
    var lureAt by remember { mutableFloatStateOf(-10f) }
    val cards = remember { mutableStateListOf<Triple<String, List<String>, Int>>() }  // title, lines, sound
    var sel by remember { mutableStateOf<Roamer?>(null) }   // the critter whose feeding bubble is open
    var troughOpen by remember { mutableStateOf(false) }
    val hearts = remember { mutableStateListOf<Triple<Float, Float, Float>>() }  // x, y, start
    val toyPop = remember { mutableStateMapOf<String, Float>() }  // toy id -> placed at
    var burstAt by remember { mutableStateOf<Offset?>(null) }; var burstKey by remember { mutableIntStateOf(0) }

    fun arrive(c: Critter) {
        val fromLeft = Random.nextBoolean()
        val r = newRoamer(c, roamers.size).apply {
            enterT = t; fromX = if (fromLeft) -0.06f else 1.06f; x = fromX; toX = if (fromLeft) 0.25f + Random.nextFloat() * 0.2f else 0.55f + Random.nextFloat() * 0.2f
            toY = y; dir = if (fromLeft) 1f else -1f
        }
        roamers += r
        Sfx.play(R.raw.sfx_whoosh, 0.5f)
    }

    // Until the painting has loaded (or failed to), nothing of the Pen is drawn: the drawn placeholder used to flash
    // for a frame or two on every opening (Raphael, 2026-12-19).
    var bgTried by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        bg = withContext(Dispatchers.IO) {
            runCatching { listOf("places/critter_pen_0.webp", "places/critter_pen_1.webp").map { loadAssetBitmap(ctx, it) } }.getOrNull()
        }
        bgTried = true
        toyArt = withContext(Dispatchers.IO) {
            PenToys.all.mapNotNull { toy -> runCatching { toy.id to loadAssetBitmap(ctx, "pen/${toy.id}.webp") }.getOrNull() }.toMap()
        }
        // An old save's snack left in the pen: its critter comes now.
        save.penLure?.let { snack -> save.penLure = null; save.addSnack(snack); lureSnack = snack; lureAt = t }
        // First visit: the starter pack. A critter is already waiting by the fence; it hops in, then the cards.
        if (!save.penStarter) {
            delay(900)
            Game.penStarter(save)?.let { c ->
                arrive(c); changed()
                delay((ENTER_S * 1000).toLong())
                cards += Triple("New critter!", listOf("**${c.name}** moved into the Pen!"), R.raw.sfx_wake)
                cards += Triple("A starter pack!", listOf("**5 snacks** for your critters", "**Hay bed** and **Water bowl** for the Pen",
                    "**Pouic's basket** for home: place it with **Decorate**"), R.raw.sfx_make)
            }
        }
    }
    // Frames for every critter on screen (new arrivals included).
    val ids = roamers.map { it.c.id }
    LaunchedEffect(ids.size) {
        val need = ids.filter { it !in frames }
        if (need.isEmpty()) return@LaunchedEffect
        val add = withContext(Dispatchers.IO) {
            need.mapNotNull { id ->
                val files = runCatching { ctx.assets.list("critters/$id")?.sorted() }.getOrNull() ?: return@mapNotNull null
                val idle = files.filter { it.startsWith("idle") }.map { loadAssetBitmap(ctx, "critters/$id/$it") }
                val silly = files.filter { it.startsWith("silly") }.map { loadAssetBitmap(ctx, "critters/$id/$it") }
                if (idle.isEmpty()) null else id to (idle to silly.ifEmpty { idle })
            }.toMap()
        }
        frames = frames + add
    }
    // A snack in the trough: the grass rustles (anticipation), then the critter hops in and its card lands.
    LaunchedEffect(lureSnack) {
        val snack = lureSnack ?: return@LaunchedEffect
        repeat(3) { delay(Rush.LURE_WAIT_MS / 4); Sfx.play(R.raw.sfx_tap, 0.35f); Haptic.tick(view) }
        delay(Rush.LURE_WAIT_MS / 4)
        val c = Game.lure(save, snack)
        lureSnack = null
        if (c != null) {
            arrive(c); changed()
            delay((ENTER_S * 1000).toLong())
            cards += Triple("New critter!", listOf("**${c.name}** came for the ${Recipes.byId(snack)?.name ?: "snack"}!"), R.raw.sfx_wake)
            if (save.penLesson == 4) save.penLesson = 5
        }
    }

    val toys = PenToys.all.filter { save.toyPlaced(it.id) }.also { pv }
    var ballX by remember { mutableFloatStateOf(PenToys.byId("ball")!!.x) }
    var ballV by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val s0 = System.nanoTime(); var last = 0f
        while (true) withFrameNanos { now ->
            t = (now - s0) / 1e9f
            val dt = (t - last).coerceIn(0f, 0.05f); last = t
            val placed = PenToys.all.filter { save.toyPlaced(it.id) }
            val ballOn = placed.any { it.id == "ball" }
            roamers.forEach { r ->
                if (r.enterT >= 0f) {
                    val k = (t - r.enterT) / ENTER_S
                    if (k >= 1f) { r.enterT = -1f; r.x = r.toX; r.y = r.toY } else { r.x = r.fromX + (r.toX - r.fromX) * k; r.y = r.toY }
                    return@forEach
                }
                if (t - r.sillyT < 1.1f || (sel === r)) return@forEach
                if (t < r.useUntil) return@forEach
                // Now and then a critter goes to play with a toy.
                if (r.toy == null && t > r.nextToyAt && placed.isNotEmpty()) { r.toy = placed.filter { it.id != "ball" }.randomOrNull(); r.nextToyAt = t + 8f + Random.nextFloat() * 10f }
                val toy = r.toy
                if (toy != null) {
                    val dx = toy.x - r.x; val dy = (toy.y + 0.01f) - r.y
                    r.dir = if (dx >= 0f) 1f else -1f
                    val sp = r.speed * 1.6f * dt
                    if (abs(dx) < 0.01f && abs(dy) < 0.01f) { r.useUntil = t + 3f + Random.nextFloat() * 2f; r.toy = null; r.turnAt = r.useUntil + 1f; useToy[r] = toy }
                    else { r.x += dx.coerceIn(-sp, sp); r.y += dy.coerceIn(-sp * 0.6f, sp * 0.6f) }
                    return@forEach
                }
                useToy.remove(r)
                r.x += r.dir * r.speed * dt
                if (r.x < 0.08f) r.dir = 1f
                if (r.x > 0.92f) r.dir = -1f
                if (t > r.turnAt) { r.turnAt = t + 2f + Random.nextFloat() * 5f; if (Random.nextInt(3) == 0) r.dir = -r.dir }
                // A critter that walks into the ball kicks it.
                if (ballOn && abs(r.x - ballX) < 0.025f && abs(r.y - PenToys.byId("ball")!!.y) < 0.06f && abs(ballV) < 0.05f) ballV = r.dir * 0.22f
            }
            if (ballOn) { ballX = (ballX + ballV * dt).coerceIn(0.1f, 0.9f); ballV *= (1f - 1.6f * dt); if (ballX <= 0.1f || ballX >= 0.9f) ballV = -ballV }
            hearts.removeAll { t - it.third > 1.4f }
        }
    }

    Box(Modifier.fillMaxSize().background(if (bgTried) Color(0xFF8FC7E8) else Color(0xFF120A1E))) {
        if (!bgTried) return@Box
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val W = maxWidth; val H = maxHeight
            val d = LocalDensity.current
            val wPx = with(d) { W.toPx() }; val hPx = with(d) { H.toPx() }
            // Everything stands in painting coordinates (0..1 across the painting). The painting fills the height and is
            // wider than the screen: a sideways drag pans it. Without the painting, the screen is the pen.
            val pw = bg?.let { b -> hPx * b.sumOf { it.width } / b[0].height } ?: wPx
            fun sx(x: Float) = (wPx - pw) * pan + x * pw
            fun sxDp(x: Float) = with(d) { sx(x).toDp() }
            val unit = hPx * 0.11f
            val lesson = save.penLesson.also { pv }
            var lastPage by remember { mutableStateOf(false) }
            // The trough lesson slides the painting to its left edge, where the trough stands.
            LaunchedEffect(lesson == 4) { if (lesson == 4) { val a = Animatable(pan); a.animateTo(0f, tween(700)) { pan = value } } }
            val first = roamers.firstOrNull { it.enterT < 0f }
            Canvas(Modifier.fillMaxSize().pointerInput(pw) {
                if (pw > wPx) detectHorizontalDragGestures { _, dx -> pan = (pan - dx / (pw - wPx)).coerceIn(0f, 1f) }
            }.pointerInput(pw) {
                detectTapGestures { o ->
                    // The trough first, then the critters; a tap on nothing closes an open bubble.
                    if (abs(sx(TROUGH_X) - o.x) < unit * 1.6f && abs(TROUGH_Y * hPx - unit * 0.6f - o.y) < unit * 0.8f) {
                        sel = null; troughOpen = !troughOpen; Sfx.play(R.raw.sfx_click, 0.6f); return@detectTapGestures
                    }
                    val hit = roamers.filter { it.enterT < 0f }.minByOrNull { r -> abs(sx(r.x) - o.x) + abs(r.y * hPx - unit * 0.5f - o.y) }
                        ?.takeIf { r -> abs(sx(r.x) - o.x) < unit && abs(r.y * hPx - unit * 0.5f - o.y) < unit }
                    if (hit != null) {
                        hit.sillyT = t; hit.nameT = t; hit.say = CritterVoice.say(hit.c.id); Sfx.play(R.raw.sfx_tap, 0.6f); Haptic.tap(view)
                        troughOpen = false; sel = if (sel === hit) null else hit
                    } else { sel = null; troughOpen = false }
                }
            }) {
                val b = bg
                if (b != null) drawPenPainting(b, sx(0f)) else drawPenPlaceholder()
                // Toys behind the critters that stand lower on screen: everything is drawn by its feet's height.
                val tt = t
                data class D(val y: Float, val draw: DrawScope.() -> Unit)
                val list = mutableListOf<D>()
                list += D(TROUGH_Y) { drawTrough(sx(TROUGH_X), TROUGH_Y * size.height, unit, lureSnack != null, tt, box = b == null) }
                toys.forEach { toy ->
                    val pop = toyPop[toy.id]?.let { ((tt - it) / 0.5f).coerceIn(0f, 1f) } ?: 1f
                    val s = if (pop < 1f) 1f + 0.25f * sin(pop * PI.toFloat()) else 1f
                    val x = if (toy.id == "ball") ballX else toy.x
                    list += D(toy.y) {
                        translate(sx(x), toy.y * size.height) { scale(s * if (pop < 1f) pop.coerceAtLeast(0.2f) else 1f, Offset.Zero) {
                            val art = toyArt[toy.id]
                            val tw = toy.w * size.height
                            if (art != null) { val th = tw * art.height / art.width
                                drawImage(art, IntOffset.Zero, IntSize(art.width, art.height), IntOffset((-tw / 2).toInt(), (-th).toInt()), IntSize(tw.toInt(), th.toInt())) }
                            else drawToy(toy.id, tw, tt + if (toy.id == "ball") ballX * 40f else 0f)
                        } }
                    }
                }
                roamers.forEach { r ->
                    // A sleeping critter lies in the middle of the hay bed (Raphael, 2026-12-18): drawn just after the bed.
                    val bed = useToy[r]?.takeIf { it.id == "hay_bed" }
                    list += D(if (bed != null) bed.y + 0.001f else r.y) {
                        val using = useToy[r]
                        if (using?.id == "log_tunnel") return@D  // hiding inside
                        val since = tt - r.sillyT
                        val silly = since in 0f..1.1f
                        val hopPhase = ((tt + r.hopT) % r.hopEvery) / r.hopEvery
                        val hop = when {
                            r.enterT >= 0f -> { val k = (tt - r.enterT) / ENTER_S; abs(sin(k * PI.toFloat() * 3f)) * unit * (0.9f - 0.4f * k) }
                            silly -> abs(sin(since / 1.1f * PI.toFloat() * 2f)) * unit * 0.9f
                            using?.id == "mushroom_stool" -> unit * 0.75f
                            using?.id == "water_bowl" -> -abs(sin(tt * 5f)) * unit * 0.05f
                            using == null && hopPhase > 0.8f -> sin((hopPhase - 0.8f) / 0.2f * PI.toFloat()) * unit * 0.25f
                            else -> 0f
                        }
                        val asleep = bed != null
                        // In the bed: feet in the straw hollow, about a third of the bed's height above its bottom edge.
                        val cx = sx(bed?.x ?: r.x); val gy = if (bed != null) (bed.y - bed.w * 0.22f) * size.height else r.y * size.height
                        if (!asleep) drawOval(Color.Black.copy(alpha = 0.18f), Offset(cx - unit * 0.42f, gy - unit * 0.08f), Size(unit * 0.84f, unit * 0.18f))
                        val art = frames[r.c.id]
                        if (art != null) {
                            val fl = if (silly) art.second else art.first
                            val f = if (asleep || fl.size < 2) fl[0] else if (silly) fl[((tt * 8f).toInt()) % fl.size] else {
                                val hold = 1.5f + (r.hopEvery - 1.2f) / 2.2f
                                val ph = (tt + r.hopT) % (hold + (fl.size - 1) * 0.2f)
                                if (ph < hold) fl[0] else fl[1 + ((ph - hold) / 0.2f).toInt().coerceAtMost(fl.size - 2)]
                            }
                            // Single-frame critters (the Boop sheet) flip to their happy face in mid-hop and now and then.
                            val happyFlip = !asleep && !silly && using == null && art.first.size < 2 && art.second !== art.first && (hop > 0.01f || (tt + r.hopT * 3f) % 9f < 0.7f)
                            val fr = if (happyFlip) art.second[0] else f
                            // Slow breathing squash around the feet (every critter, Raphael 2026-12-20).
                            val br = if (asleep) 0.035f else 0.022f
                            val sq = sin(tt * (if (asleep) 1.1f else 1.9f) + r.hopT * 3f)
                            val hh = unit * 1.3f * (if (asleep) 0.85f else 1f); val ww = hh * fr.width / fr.height
                            translate(cx, gy - hop) { scale((if (r.dir < 0) -1f else 1f) * (1f - br * sq * 0.6f), 1f + br * sq, Offset.Zero) {
                                drawImage(fr, IntOffset.Zero, IntSize(fr.width, fr.height), IntOffset((-ww / 2).toInt(), (-hh).toInt()), IntSize(ww.toInt(), hh.toInt()))
                            } }
                        } else drawBlob(r.c, cx, gy - hop, unit, r.dir, tt, if (silly) since / 1.1f * 360f else 0f)
                        if (asleep) for (i in 0..1) {   // little z's floating up
                            val k = ((tt * 0.6f + i * 0.5f) % 1f)
                            drawZ(Offset(cx + unit * (0.3f + 0.3f * k), gy - unit * (1.1f + 0.6f * k)), unit * (0.12f + 0.06f * i), 1f - k)
                        }
                        if (using?.id == "flower_patch" && ((tt * 2f).toInt() % 3 == 0)) drawHeart(Offset(cx + unit * 0.3f, gy - unit * 1.4f), unit * 0.12f, Color(0xFFFF8FB0))
                    }
                }
                list.sortedBy { it.y }.forEach { it.draw(this) }
                // Hearts rising from a fed critter.
                hearts.forEach { (hx, hy, h0) ->
                    val k = ((tt - h0) / 1.4f).coerceIn(0f, 1f)
                    drawHeart(Offset(sx(hx) + sin(k * 9f) * unit * 0.15f, hy * size.height - unit * (1.2f + 1.4f * k)), unit * (0.16f + 0.1f * k), Color(0xFFFF6F91).copy(alpha = 1f - k))
                }
                // GUIDE RULE: the target of the current Pen lesson pulses.
                val target: Offset? = when {
                    cards.isNotEmpty() -> null
                    lastPage && (lesson == 1 || lesson == 2) && sel == null -> first?.let { Offset(sx(it.x), it.y * size.height - unit * 0.6f) }
                    lastPage && lesson == 4 && !troughOpen && lureSnack == null -> Offset(sx(TROUGH_X), TROUGH_Y * size.height - unit * 0.6f)
                    else -> null
                }
                if (target != null) {
                    val p = (sin(tt * 4f) + 1f) / 2f
                    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE08A).copy(alpha = 0.35f + 0.3f * p), Color.Transparent), target, unit * (1.1f + 0.2f * p)), unit * (1.1f + 0.2f * p), target)
                    drawCircle(Color(0xFFFFD27A).copy(alpha = 0.6f + 0.4f * p), unit * (0.85f + 0.15f * p), target, style = Stroke(unit * 0.06f))
                }
            }

            // Names of the critters just tapped, over their heads.
            roamers.filter { t - it.nameT < 2.2f && sel !== it }.forEach { r ->
                Text(r.say ?: r.c.name, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1,
                    modifier = Modifier.offset(x = sxDp(r.x) - 45.dp, y = H * r.y - H * 0.11f * 2.1f)
                        .clip(RoundedCornerShape(10.dp)).background(HudParch.copy(alpha = 0.95f))
                        .border(1.5.dp, HudGoldLine, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
            }
            val snacks = Recipes.all.filter { it.kind == RecipeKind.SNACK && save.snacks(it.id) > 0 }.also { pv }
            burstAt?.let { at ->
                androidx.compose.runtime.key(burstKey) {
                    SparkBurst(Modifier.offset { IntOffset((at.x - 90.dp.toPx()).toInt(), (at.y - 90.dp.toPx()).toInt()) }.size(180.dp), count = 16) { burstAt = null }
                }
            }

            // ---- Top: title, count, close; Gogo's prompt for the current Pen lesson.
            PlacePlaque("Critter Pen", save.level, (save.xp - World.xpFor(save.level)).toFloat() / (World.xpFor(save.level + 1) - World.xpFor(save.level)),
                Modifier.align(Alignment.TopStart).safe().padding(start = 10.dp, top = 6.dp))
            val owned = roamers.count { it.enterT < 0f }
            Text("Critters: $owned/${Critters.all.size}", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                modifier = Modifier.align(Alignment.TopStart).safe().padding(start = 262.dp, top = 18.dp).clip(RoundedCornerShape(12.dp))
                    .background(HudParch.copy(alpha = 0.95f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 3.dp))
            CloseSeal(Modifier.align(Alignment.TopEnd).safe().padding(10.dp), onClose)
            val unplaced = PenToys.all.filter { save.hasToy(it.id) && !save.toyPlaced(it.id) }.also { pv }
            // Lesson 2 waits until there is a toy to place (a gift brings one if the starter ones are gone).
            if (lesson == 3 && unplaced.isEmpty() && cards.isEmpty()) { save.penLesson = 4 }
            // Gogo's lessons (Raphael, 2026-12-18): assume the player knows nothing. One fact per line, full plain
            // sentences, taught when it happens. Pages end with Next; the last page ends with the action to take.
            val name = first?.c?.name ?: "your critter"
            val toyName = unplaced.firstOrNull()?.name ?: "toy"
            val pages: List<List<String>>? = when {
                cards.isNotEmpty() || roamers.any { it.enterT >= 0f } -> null
                lureSnack != null -> listOf(listOf("There's a snack in the trough!", "Listen! I think something is coming to get it…"))
                lesson == 1 -> listOf(
                    listOf("This is my **Critter Pen**!", "Little creatures called **critters** live here.", "**$name** is our first critter!"),
                    listOf("Critters love **snacks**.", "When you give a critter a snack, it gets one **heart**.", "When all its hearts are full, it brings you a **gift**!"),
                    listOf("→ Tap **$name**, then tap a snack to feed it."))
                lesson == 2 -> listOf(
                    listOf("Yay! **$name** got one **heart**!", "You can see its hearts above it.", "It needs one more snack to fill its hearts."),
                    listOf("→ Feed **$name** one more snack."))
                lesson == 3 -> listOf(
                    listOf("**Toys** are things my critters can play with.", "Each toy has its own place in the Pen.", "My critters use them. They nap on the **Hay bed** and drink from the **Water bowl**."),
                    listOf("Your toys are in the **toy tray** at the bottom of the screen.", "→ Tap the **$toyName** in the toy tray to place it."))
                lesson == 4 -> listOf(
                    listOf("Can you see the wooden box by the fence?", "That's the **trough**."),
                    listOf("When you leave a snack in the trough, a **new critter** can smell it.", "Then it comes to live in the Pen!", "Each snack you leave brings one new critter."),
                    listOf("→ Tap the trough, then tap a snack."))
                lesson == 5 -> listOf(
                    listOf("A new friend! Welcome to our Pen!", "Here's how we can welcome more critters."),
                    listOf("Leave a snack in the **trough**. One snack brings one critter.",
                        "For your first **${Rush.RUSH} critters**, each **Study** of 1 minute or more also brings one.",
                        "Each **walk** of ${Rush.STEPS} steps or more brings one too.", "Each one also gives you **${Rush.SNACKS} snacks**."),
                    listOf("After that, critters come less often, so each new one is a lovely surprise.", "When you run out of snacks, I can make more in **Crafting**."))
                else -> null
            }
            var page by remember(lesson) { mutableIntStateOf(0) }
            lastPage = pages == null || page >= pages.size - 1
            if (pages != null && sel == null && !troughOpen) Column(Modifier.align(Alignment.TopStart).safe().padding(start = 10.dp, top = 64.dp).widthIn(max = 380.dp)
                .clip(RoundedCornerShape(14.dp)).background(HudParch.copy(alpha = 0.96f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)) {
                pages[page.coerceAtMost(pages.size - 1)].forEach { line ->
                    val call = line.startsWith("→")
                    Text(rich(line, if (call) CallTeal else HudBrown, if (call) CallTeal else KeyAmber), fontSize = 16.sp,
                        fontWeight = if (call) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.padding(vertical = 1.dp))
                }
                val more = page < pages.size - 1
                if (more || lesson == 5) Box(Modifier.align(Alignment.End).padding(top = 6.dp)) {
                    HudButton(if (more) "Next" else "OK", glow = true) {
                        Sfx.play(R.raw.sfx_page1, 0.6f)
                        if (more) page++ else { save.penLesson = 6; changed() }
                    }
                }
            }

            // ---- Bottom: the toy tray (toys not placed yet). Buttons sit in the frame, never in a scroll.
            if (unplaced.isNotEmpty()) Row(Modifier.align(Alignment.BottomCenter).safe().padding(bottom = 10.dp).clip(RoundedCornerShape(14.dp))
                .background(HudParch.copy(alpha = 0.95f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Toys:", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                unplaced.forEach { toy ->
                    HudButton(toy.name, glow = lesson == 3 && lastPage && toy == unplaced.first(), icon = { m -> toyArt[toy.id]?.let { Image(it, toy.name, m) } ?: ToyIcon(toy.id, m) }) {
                        save.placeToy(toy.id); toyPop[toy.id] = t
                        burstAt = Offset(sx(toy.x), toy.y * hPx - toy.w * hPx * 0.3f); burstKey++
                        Sfx.play(R.raw.sfx_make, 0.7f); Haptic.success(view)
                        if (lesson == 3) save.penLesson = 4
                        changed()
                    }
                }
            } else if (pages == null && cards.isEmpty()) Text(
                rich(if (snacks.isEmpty()) "Make **snacks** in **Crafting** so you can feed critters and welcome new ones!" else "Tap a critter to feed it. Tap the **trough** to invite a new one!", HudBrown),
                fontSize = 15.sp, modifier = Modifier.align(Alignment.BottomCenter).safe().padding(bottom = 10.dp).clip(RoundedCornerShape(14.dp))
                    .background(HudParch.copy(alpha = 0.95f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 6.dp))
            // ---- The feeding and trough windows sit in the middle of the screen, over everything else, so they never
            // hide under the plaque or Gogo's lesson box (Raphael, 2026-12-18). The lesson box hides while one is open.
            // ---- Feeding bubble over the tapped critter: its hearts, and the snacks to give.
            sel?.let { r ->
                val need = Rush.heartsFor(save.critterGifts(r.c.id))
                val have = save.critterHearts(r.c.id).also { pv }
                PenBubble(Modifier.align(Alignment.Center)) {
                    Text(r.c.name, color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text((1..need).joinToString(" ") { if (it <= have) "♥" else "♡" } + "  → a gift!", color = Color(0xFFFFB3C6), fontSize = 16.sp)
                    if (snacks.isEmpty()) Text("No snacks left? I can make more in **Crafting**!".replace("**", ""), color = Kit.Cream.copy(alpha = 0.85f), fontSize = 14.sp)
                    else Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                        snacks.forEach { sn ->
                            HudButton("×${save.snacks(sn.id)}", glow = lesson == 1 || lesson == 2, icon = { Image(painterResource(sn.icon), sn.name, it) }) {
                                val fed = Game.feed(save, r.c.id, sn.id) ?: return@HudButton
                                r.sillyT = t
                                repeat(if (fed.gift != null) 4 else 2) { i -> hearts += Triple(r.x + (i - 1) * 0.015f, r.y, t + i * 0.12f) }
                                Sfx.play(R.raw.sfx_found, 0.6f); Haptic.tick(view)
                                if (lesson == 1) save.penLesson = 2
                                else if (lesson == 2 && fed.gift != null) save.penLesson = 3
                                fed.gift?.let { g ->
                                    sel = null
                                    cards += Triple("A gift!", listOf(g) + (if (fed.toy != null) listOf("Place it from the **toy tray** below.") else emptyList()), R.raw.sfx_make)
                                }
                                changed()
                            }
                        }
                    }
                }
            }
            // ---- The trough: leave a snack to call a new critter.
            if (troughOpen) {
                val full = roamers.size >= Critters.all.size
                PenBubble(Modifier.align(Alignment.Center)) {
                    Text(rich(when { full -> "All the critters already live here!"; snacks.isEmpty() -> "No snacks left? I can make more in **Crafting**!"
                        else -> "Leave a snack to invite a **new critter**:" }, Kit.Cream, Color(0xFFFFD27A)), fontSize = 16.sp)
                    if (!full && snacks.isNotEmpty() && lureSnack == null) Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                        snacks.forEach { sn ->
                            HudButton("×${save.snacks(sn.id)}", glow = lesson == 4, icon = { Image(painterResource(sn.icon), sn.name, it) }) {
                                troughOpen = false; lureSnack = sn.id; lureAt = t
                                Sfx.play(R.raw.sfx_click, 0.7f); Haptic.tap(view)
                            }
                        }
                    }
                }
            }
        }
        // ---- The big cards, one at a time (feel rule: dim, swell, bounce, burst, sound, buzz).
        cards.firstOrNull()?.let { (title, lines, sound) ->
            androidx.compose.runtime.key(cards.size, title, lines) {
                CelebrateOverlay(title, lines, sound = sound) {
                    cards.removeAt(0)
                    if (cards.isEmpty() && save.penLesson == 0) save.penLesson = 1
                    changed()
                }
            }
        }
    }
}

/** Which toy each critter is using right now (kept outside the class so the draw pass can read it). */
private val useToy = HashMap<Any, PenToy>()

@Composable
private fun PenBubble(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier.widthIn(max = 240.dp).shadow(4.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp))
        .background(Color(0xF0352448)).border(1.5.dp, Color(0xFFD9B45A), RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
        content = content)

/** A small drawn icon of a toy for the tray (until toy art exists). */
@Composable
private fun ToyIcon(id: String, m: Modifier) = Canvas(m) {
    val toy = PenToys.byId(id) ?: return@Canvas
    // Drawn at its real width, then scaled so it fills about 90% of the icon's width.
    translate(size.width / 2, size.height * 0.95f) { scale(size.width * 0.9f / (toy.w * 300f), Offset.Zero) { drawToy(id, toy.w * 300f, 0f) } }
}

/** The trough by the fence; a snack in it bobs, and the grass beside it rustles. */
private fun DrawScope.drawTrough(cx: Float, footY: Float, unit: Float, full: Boolean, t: Float, box: Boolean) {
    val w = unit * 1.3f; val h = unit * 0.45f
    // The painting has its own trough; the box is drawn only on the placeholder pen.
    if (box) {
        drawRect(Color(0xFF8A5A30), Offset(cx - w / 2, footY - h), Size(w, h))
        drawRect(Color(0xFF5A3A1E), Offset(cx - w / 2, footY - h), Size(w, h), style = Stroke(unit * 0.04f))
        drawRect(Color(0xFF6E4524), Offset(cx - w * 0.42f, footY - h * 0.95f), Size(w * 0.84f, h * 0.3f))
    }
    if (full) {
        // In the painted trough the snacks sit on its rim, and the grass rustles past its right end.
        val h = if (box) h else unit * 1.1f
        val gap = if (box) 1.0f else 2.0f
        val b = abs(sin(t * 6f)) * unit * 0.06f
        drawCircle(Color(0xFFD9A066), unit * 0.14f, Offset(cx - unit * 0.12f, footY - h - b))
        drawCircle(Color(0xFFA6E3C8), unit * 0.12f, Offset(cx + unit * 0.14f, footY - h - b * 0.6f))
        // Rustling grass by the fence: something is on its way.
        for (i in 0..4) {
            val gx = cx + unit * (gap + i * 0.18f); val sway = sin(t * 14f + i) * unit * 0.08f
            drawLine(Color(0xFF5E9A48), Offset(gx, footY - unit * 0.05f), Offset(gx + sway, footY - unit * 0.45f), strokeWidth = unit * 0.05f)
        }
    }
}

/** A Pen toy drawn in code, bottom-centred at (0,0), [w] pixels wide. Placeholder until assets/pen/<id>.webp. */
private fun DrawScope.drawToy(id: String, w: Float, t: Float) {
    val ink = Color(0xFF4A3024); val st = Stroke(w * 0.02f + 1f)
    when (id) {
        "hay_bed" -> {
            drawOval(Color(0xFFE2C25E), Offset(-w / 2, -w * 0.28f), Size(w, w * 0.3f))
            drawOval(Color(0xFFC9A13A), Offset(-w * 0.36f, -w * 0.24f), Size(w * 0.72f, w * 0.16f))
            for (i in 0..8) { val x = -w * 0.4f + i * w * 0.1f; drawLine(Color(0xFFF2DA8A), Offset(x, -w * 0.05f), Offset(x + w * 0.05f, -w * 0.3f), strokeWidth = w * 0.012f) }
            drawOval(ink, Offset(-w / 2, -w * 0.28f), Size(w, w * 0.3f), style = st)
        }
        "water_bowl" -> {
            drawOval(Color(0xFF9AA3AD), Offset(-w / 2, -w * 0.34f), Size(w, w * 0.34f))
            drawOval(Color(0xFF6FC3E8), Offset(-w * 0.4f, -w * 0.32f), Size(w * 0.8f, w * 0.16f))
            drawOval(Color.White.copy(alpha = 0.5f), Offset(-w * 0.2f + sin(t * 2f) * w * 0.05f, -w * 0.29f), Size(w * 0.18f, w * 0.05f))
            drawOval(ink, Offset(-w / 2, -w * 0.34f), Size(w, w * 0.34f), style = st)
        }
        "ball" -> {
            val r = w / 2
            rotate(t * 57f, Offset(0f, -r)) {
                drawCircle(Color(0xFFE85A5A), r, Offset(0f, -r))
                drawArc(Color.White, 0f, 180f, true, Offset(-r, -2 * r), Size(2 * r, 2 * r))
                drawCircle(Color(0xFF5AA0E8), r * 0.25f, Offset(0f, -r))
            }
            drawCircle(ink, r, Offset(0f, -r), style = st)
        }
        "log_tunnel" -> {
            val h = w * 0.36f
            drawRect(Color(0xFF8C6A42), Offset(-w / 2 + h / 2, -h), Size(w - h, h))
            drawOval(Color(0xFF8C6A42), Offset(-w / 2, -h), Size(h, h))
            drawOval(Color(0xFFC9A877), Offset(w / 2 - h, -h), Size(h, h))
            drawOval(Color(0xFF2A1A12), Offset(w / 2 - h * 0.82f, -h * 0.82f), Size(h * 0.64f, h * 0.64f))
            drawLine(Color(0xFF6E4A2A), Offset(-w * 0.2f, -h * 0.7f), Offset(w * 0.1f, -h * 0.7f), strokeWidth = w * 0.015f)
            drawRect(ink, Offset(-w / 2 + h / 2, -h), Size(w - h, h), style = st)
        }
        "flower_patch" -> {
            drawOval(Color(0xFF6FAE52), Offset(-w / 2, -w * 0.14f), Size(w, w * 0.16f))
            val cols = listOf(Color(0xFFFF8FB0), Color(0xFFFFE07A), Color(0xFFB9A6E8), Color.White, Color(0xFFFF8F6A))
            for (i in 0..6) {
                val x = -w * 0.4f + i * w * 0.13f; val y = -w * (0.14f + (i % 3) * 0.05f) + sin(t * 2f + i) * w * 0.01f
                drawLine(Color(0xFF4E8A3A), Offset(x, -w * 0.04f), Offset(x, y), strokeWidth = w * 0.012f)
                drawCircle(cols[i % cols.size], w * 0.035f, Offset(x, y))
                drawCircle(Color(0xFFFFD45C), w * 0.012f, Offset(x, y))
            }
        }
        "mushroom_stool" -> {
            drawRect(Color(0xFFF2E6D0), Offset(-w * 0.18f, -w * 0.45f), Size(w * 0.36f, w * 0.45f))
            drawArc(Color(0xFFD9483B), 180f, 180f, true, Offset(-w / 2, -w * 0.75f), Size(w, w * 0.6f))
            for ((dx, dy) in listOf(-0.25f to -0.55f, 0.05f to -0.65f, 0.28f to -0.52f)) drawCircle(Color.White, w * 0.06f, Offset(w * dx, w * dy))
            drawArc(ink, 180f, 180f, true, Offset(-w / 2, -w * 0.75f), Size(w, w * 0.6f), style = st)
        }
    }
}

private fun DrawScope.drawHeart(c: Offset, r: Float, col: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y + r * 0.9f)
        cubicTo(c.x - r * 1.6f, c.y - r * 0.2f, c.x - r * 0.7f, c.y - r * 1.3f, c.x, c.y - r * 0.4f)
        cubicTo(c.x + r * 0.7f, c.y - r * 1.3f, c.x + r * 1.6f, c.y - r * 0.2f, c.x, c.y + r * 0.9f)
        close()
    }
    drawPath(p, col)
}

private fun DrawScope.drawZ(c: Offset, s: Float, a: Float) {
    val col = Color(0xFF4A3024).copy(alpha = a.coerceIn(0f, 1f) * 0.8f); val w = s * 0.25f
    drawLine(col, Offset(c.x - s / 2, c.y - s / 2), Offset(c.x + s / 2, c.y - s / 2), strokeWidth = w)
    drawLine(col, Offset(c.x + s / 2, c.y - s / 2), Offset(c.x - s / 2, c.y + s / 2), strokeWidth = w)
    drawLine(col, Offset(c.x - s / 2, c.y + s / 2), Offset(c.x + s / 2, c.y + s / 2), strokeWidth = w)
}

/** The pen painting: two strips side by side, scaled to the screen's height and centred. */
private fun DrawScope.drawPenPainting(b: List<ImageBitmap>, left: Float) {
    val h = size.height
    val s = h / b[0].height
    val total = b.sumOf { it.width } * s
    var x = left
    b.forEach { img ->
        val w = img.width * s
        drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset(x.toInt(), 0), IntSize(w.toInt() + 1, h.toInt()))
        x += w
    }
}

/** Placeholder until Raphael's painting: sky, far hills, a grassy yard and a low wooden fence. */
private fun DrawScope.drawPenPlaceholder() {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF9FD3F0), Color(0xFFE8F4E0)), 0f, h * 0.45f), Offset.Zero, Size(w, h * 0.45f))
    drawOval(Color(0xFF9CC48A), Offset(-w * 0.1f, h * 0.3f), Size(w * 0.7f, h * 0.35f))
    drawOval(Color(0xFF8DB97C), Offset(w * 0.45f, h * 0.33f), Size(w * 0.75f, h * 0.32f))
    drawRect(Brush.verticalGradient(listOf(Color(0xFFA8D48B), Color(0xFF86BE6C)), h * 0.45f, h), Offset(0f, h * 0.45f), Size(w, h * 0.55f))
    // Clover dots.
    val rnd = Random(7)
    repeat(70) { drawCircle(Color(0xFFC6E6A8).copy(alpha = 0.7f), h * 0.006f, Offset(rnd.nextFloat() * w, h * (0.5f + rnd.nextFloat() * 0.48f))) }
    // The back fence.
    val wood = Color(0xFFB88A55); val dark = Color(0xFF6E4A2A)
    val fy = h * 0.5f
    drawRect(wood, Offset(0f, fy), Size(w, h * 0.022f)); drawRect(wood, Offset(0f, fy + h * 0.05f), Size(w, h * 0.022f))
    var x = w * 0.02f
    while (x < w) {
        drawRect(wood, Offset(x, fy - h * 0.03f), Size(w * 0.012f, h * 0.11f))
        drawRect(dark, Offset(x, fy - h * 0.03f), Size(w * 0.012f, h * 0.11f), style = Stroke(1.5f))
        x += w * 0.06f
    }
    // A little burrow house and a trough.
    drawOval(Color(0xFF7A9A5A), Offset(w * 0.78f, h * 0.48f), Size(w * 0.1f, h * 0.12f))
    drawOval(Color(0xFF4A3024), Offset(w * 0.815f, h * 0.53f), Size(w * 0.03f, h * 0.05f))
    drawRect(Color(0xFF9A6A3A), Offset(w * 0.1f, h * 0.56f), Size(w * 0.09f, h * 0.04f))
}

/** A placeholder critter: a round blob in its colour with eyes that look where it walks. [spin] in degrees. */
private fun DrawScope.drawBlob(c: Critter, cx: Float, footY: Float, unit: Float, dir: Float, t: Float, spin: Float) {
    val col = Color(c.color)
    val bw = unit * 0.9f; val bh = unit * 0.78f
    val squash = 1f + 0.04f * sin(t * 6f + cx)
    val top = footY - bh * squash
    rotate(spin, Offset(cx, footY - bh / 2)) {
        // Ears for every other critter, so they don't all look the same.
        if (c.id.length % 2 == 0) {
            drawOval(col, Offset(cx - bw * 0.32f, top - bh * 0.28f), Size(bw * 0.18f, bh * 0.45f))
            drawOval(col, Offset(cx + bw * 0.14f, top - bh * 0.28f), Size(bw * 0.18f, bh * 0.45f))
        }
        drawOval(col, Offset(cx - bw / 2, top), Size(bw, bh * squash))
        drawOval(Color.White.copy(alpha = 0.25f), Offset(cx - bw * 0.28f, top + bh * 0.45f), Size(bw * 0.56f, bh * 0.4f))
        drawOval(Color(0xFF4A3024), Offset(cx - bw / 2, top), Size(bw, bh * squash), style = Stroke(unit * 0.03f))
        val ex = cx + dir * bw * 0.12f
        for (s in listOf(-1f, 1f)) {
            drawCircle(Color.White, bw * 0.11f, Offset(ex + s * bw * 0.16f, top + bh * 0.38f))
            drawCircle(Color(0xFF2A1A12), bw * 0.06f, Offset(ex + s * bw * 0.16f + dir * bw * 0.03f, top + bh * 0.39f))
        }
        drawCircle(Color(0xFFE88A7A).copy(alpha = 0.5f), bw * 0.07f, Offset(ex - bw * 0.3f, top + bh * 0.55f))
        drawCircle(Color(0xFFE88A7A).copy(alpha = 0.5f), bw * 0.07f, Offset(ex + bw * 0.3f, top + bh * 0.55f))
    }
}
