package com.littlewitch.gogo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * The Critter Pen (Raphael, 2026-12-15): a big low fence with no roof where the small critters Gogo collects hop
 * around and look silly. Tap one: it does its trick and says its name. Snacks left here lure a new critter.
 *
 * Art hooks: the painting goes in assets/places/critter_pen_0.webp and _1.webp (two 2172-wide strips, like the
 * Scenes); each critter's frames in assets/critters/<id>/ as idle_01.webp... and silly_01.webp..., facing right.
 * Until then the pen is drawn in code and the critters are round placeholder blobs in their colours.
 */
private class Roamer(val c: Critter, var x: Float, val y: Float, var dir: Float, val speed: Float, val hopEvery: Float) {
    var hopT = Random.nextFloat() * 2f
    var sillyT = -10f
    var nameT = -10f
    var turnAt = 2f + Random.nextFloat() * 5f
}

@Composable
fun PenScreen(save: Save, ver: Int, onLure: (String) -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    var bg by remember { mutableStateOf<List<ImageBitmap>?>(null) }
    var frames by remember { mutableStateOf<Map<String, Pair<List<ImageBitmap>, List<ImageBitmap>>>>(emptyMap()) }
    LaunchedEffect(Unit) {
        bg = withContext(Dispatchers.IO) {
            runCatching { listOf("places/critter_pen_0.webp", "places/critter_pen_1.webp").map { loadAssetBitmap(ctx, it) } }.getOrNull()
        }
        frames = withContext(Dispatchers.IO) {
            Critters.all.filter { save.hasCritter(it.id) }.mapNotNull { c ->
                val files = runCatching { ctx.assets.list("critters/${c.id}")?.sorted() }.getOrNull() ?: return@mapNotNull null
                val idle = files.filter { it.startsWith("idle") }.map { loadAssetBitmap(ctx, "critters/${c.id}/$it") }
                val silly = files.filter { it.startsWith("silly") }.map { loadAssetBitmap(ctx, "critters/${c.id}/$it") }
                if (idle.isEmpty()) null else c.id to (idle to silly.ifEmpty { idle })
            }.toMap()
        }
    }
    val owned = remember(ver) { Critters.all.filter { save.hasCritter(it.id) } }
    val roamers = remember(owned.size) {
        owned.mapIndexed { i, c ->
            Roamer(c, 0.12f + Random.nextFloat() * 0.76f, 0.66f + (i % 5) * 0.055f + Random.nextFloat() * 0.02f,
                if (Random.nextBoolean()) 1f else -1f, 0.018f + Random.nextFloat() * 0.025f, 1.2f + Random.nextFloat() * 2.2f)
        }
    }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val s0 = System.nanoTime(); var last = 0f
        while (true) withFrameNanos { now ->
            t = (now - s0) / 1e9f
            val dt = (t - last).coerceIn(0f, 0.05f); last = t
            roamers.forEach { r ->
                if (t - r.sillyT < 1.1f) return@forEach
                r.x += r.dir * r.speed * dt
                if (r.x < 0.08f) r.dir = 1f
                if (r.x > 0.92f) r.dir = -1f
                if (t > r.turnAt) { r.turnAt = t + 2f + Random.nextFloat() * 5f; if (Random.nextInt(3) == 0) r.dir = -r.dir }
            }
        }
    }
    var tick by remember { mutableIntStateOf(0) }

    Box(Modifier.fillMaxSize().background(Color(0xFF8FC7E8))) {
        Canvas(Modifier.fillMaxSize().pointerInput(roamers) {
            detectTapGestures { o ->
                val w = size.width.toFloat(); val h = size.height.toFloat()
                val unit = h * 0.11f
                roamers.minByOrNull { r -> abs(r.x * w - o.x) + abs(r.y * h - unit * 0.5f - o.y) }?.let { r ->
                    if (abs(r.x * w - o.x) < unit && abs(r.y * h - unit * 0.5f - o.y) < unit) {
                        r.sillyT = t; r.nameT = t; Sfx.play(R.raw.sfx_tap, 0.6f); tick++
                    }
                }
            }
        }) {
            @Suppress("UNUSED_VARIABLE") val k = tick
            val b = bg
            if (b != null) drawPenPainting(b) else drawPenPlaceholder()
            val unit = size.height * 0.11f
            roamers.sortedBy { it.y }.forEach { r ->
                val since = t - r.sillyT
                val silly = since in 0f..1.1f
                val hopPhase = ((t + r.hopT) % r.hopEvery) / r.hopEvery
                val hop = if (silly) abs(sin(since / 1.1f * PI.toFloat() * 2f)) * unit * 0.9f
                    else if (hopPhase > 0.8f) sin((hopPhase - 0.8f) / 0.2f * PI.toFloat()) * unit * 0.25f else 0f
                val cx = r.x * size.width; val gy = r.y * size.height
                // Contact shadow.
                drawOval(Color.Black.copy(alpha = 0.18f), Offset(cx - unit * 0.42f, gy - unit * 0.08f), Size(unit * 0.84f, unit * 0.18f))
                val art = frames[r.c.id]
                if (art != null) {
                    val list = if (silly) art.second else art.first
                    // Idle: hold the first pose 1.5-2.5 s (differs per critter), then flick through the others at 200 ms each.
                    val f = if (silly || list.size < 2) list[((t * 8f).toInt()) % list.size] else {
                        val hold = 1.5f + (r.hopEvery - 1.2f) / 2.2f
                        val ph = (t + r.hopT) % (hold + (list.size - 1) * 0.2f)
                        if (ph < hold) list[0] else list[1 + ((ph - hold) / 0.2f).toInt().coerceAtMost(list.size - 2)]
                    }
                    val hh = unit * 1.3f; val ww = hh * f.width / f.height
                    translate(cx, gy - hop) {
                        scale(if (r.dir < 0) -1f else 1f, 1f, Offset.Zero) {
                            drawImage(f, IntOffset.Zero, IntSize(f.width, f.height), IntOffset((-ww / 2).toInt(), (-hh).toInt()), IntSize(ww.toInt(), hh.toInt()))
                        }
                    }
                } else drawBlob(r.c, cx, gy - hop, unit, r.dir, t, if (silly) since / 1.1f * 360f else 0f)
                if (t - r.nameT < 2.2f) {
                    // The name, drawn by the overlay below (Compose text); here only a small sparkle.
                    drawCircle(Color(0xFFFFF3B0), unit * 0.06f, Offset(cx + unit * 0.4f, gy - unit * 1.2f - hop))
                }
            }
        }
        // Names of the critters just tapped, over their heads.
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            val W = maxWidth; val H = maxHeight
            roamers.filter { t - it.nameT < 2.2f }.forEach { r ->
                Text(r.c.name, color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1,
                    modifier = Modifier.offset(x = W * r.x - 45.dp, y = H * r.y - H * 0.11f * 2.1f)
                        .clip(RoundedCornerShape(10.dp)).background(HudParch.copy(alpha = 0.95f))
                        .border(1.5.dp, HudGoldLine, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }

        // Title plaque, top left.
        PlacePlaque("Critter Pen", save.level, (save.xp - World.xpFor(save.level)).toFloat() / (World.xpFor(save.level + 1) - World.xpFor(save.level)),
            Modifier.align(Alignment.TopStart).safe().padding(start = 10.dp, top = 6.dp))
        Text("Critters: ${owned.size}/${Critters.all.size}", color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp,
            modifier = Modifier.align(Alignment.TopStart).safe().padding(start = 262.dp, top = 18.dp).clip(RoundedCornerShape(12.dp))
                .background(HudParch.copy(alpha = 0.95f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 3.dp))
        CloseSeal(Modifier.align(Alignment.TopEnd).safe().padding(10.dp), onClose)

        // Bottom: what to do here. An empty pen says plainly how critters come.
        Column(Modifier.align(Alignment.BottomCenter).safe().padding(start = 12.dp, end = 12.dp, bottom = 10.dp).widthIn(max = 560.dp).clip(RoundedCornerShape(14.dp))
            .background(HudParch.copy(alpha = 0.95f)).border(1.5.dp, HudGoldLine, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            val lure = Recipes.byId(save.penLure)
            val snacks = Recipes.all.filter { it.kind == RecipeKind.SNACK && save.snacks(it.id) > 0 }
            when {
                lure != null -> Body("The **${lure.name}** waits in the trough. A critter will come for it by your next Walk or Study!", center = true, size = 15)
                owned.isEmpty() -> Body("No critters yet. They come home with long **Walks**, a long **Study** with no pause, and **snacks** left here.", center = true, size = 15)
                snacks.isEmpty() -> Body("Tap a critter to see its trick. Make a **snack** and leave it here to lure a new one!", center = true, size = 15)
                else -> Body("Leave a snack in the trough to lure a new critter:", center = true, size = 15)
            }
            if (lure == null && snacks.isNotEmpty() && owned.size < Critters.all.size) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                snacks.forEach { r ->
                    HudButton("${r.name} ×${save.snacks(r.id)}", icon = { Image(painterResource(r.icon), null, it) }) { onLure(r.id) }
                }
            }
        }
    }
}

/** The pen painting: two strips side by side, scaled to the screen's height and centred. */
private fun DrawScope.drawPenPainting(b: List<ImageBitmap>) {
    val h = size.height
    val s = h / b[0].height
    val total = b.sumOf { it.width } * s
    var x = (size.width - total) / 2f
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
