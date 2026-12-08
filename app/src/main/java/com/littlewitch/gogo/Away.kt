package com.littlewitch.gogo

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

/** The "While you were away" scroll appears after this long without opening Gogo. */
const val AWAY_MIN_MS = 30 * 60_000L

/** How long the level-up sparkles last, in seconds. */
const val SPARKLE_S = 3.2f

data class AwaySummary(
    val awayMs: Long,
    val steps: Long,
    val researchMin: Long,
    val naps: Int,
    val found: List<Pair<Item, Int>>,
    val discoveries: List<Discovery>,
    val levels: List<String>,
    val line: String,
) {
    companion object {
        fun build(
            ctx: Context, seenAt: Long, entries: List<LogEntry>, seenSteps: Long, seenResearch: Long, phoneMinToday: Long,
        ): AwaySummary? {
            val since = entries.filter { it.time > seenAt }
            val steps = if (seenSteps >= 0) (GogoLog.lifetimeSteps(ctx) - seenSteps).coerceAtLeast(0) else 0L
            val research = if (seenResearch >= 0) (GogoLog.researchMinutes(ctx, phoneMinToday) - seenResearch).coerceAtLeast(0) else 0L
            val found = since.filter { it.kind == Kind.WALK || it.kind == Kind.PHONE }.flatMap { it.items }
                .mapNotNull { id -> Loot.items.firstOrNull { it.id == id } }
                .groupingBy { it }.eachCount().entries.sortedByDescending { it.key.rarity }.map { it.key to it.value }
            val disc = since.filter { it.kind == Kind.DISCOVERY }.flatMap { it.items }.mapNotNull { Discoveries.byId(it) }.reversed()
            val levels = since.filter { it.kind == Kind.LEVEL || it.kind == Kind.DISCOVERY }.map { it.signal }.reversed()
            val naps = since.count { it.kind == Kind.CHARGE }
            if (steps == 0L && research == 0L && found.isEmpty() && disc.isEmpty() && naps == 0) return null
            val line = when {
                disc.isNotEmpty() -> listOf("I found something big while you were gone. Look!", "Quick, read this! I made a discovery!")
                steps >= 3_000 -> listOf("So many steps! My boots are muddy and very happy.", "We walked so far! I only stepped in one puddle.")
                found.isNotEmpty() -> listOf("I kept everything for you. The good stuff is on top.", "My pockets are full. Want to see?")
                naps > 0 -> listOf("I had a lovely nap. Did you sleep well too?", "Zzz... Oh! You're back!")
                else -> listOf("I kept reading while you were gone. I missed you a bit.", "Welcome back! The kettle's still warm.")
            }.let { it[Random.nextInt(it.size)] }
            return AwaySummary(System.currentTimeMillis() - seenAt, steps, research, naps, found, disc, levels, line)
        }
    }
}

private val ScrollInk = Color(0xFF2B1D14)
private val ParchLight = Color(0xFFF6E7C6)
private val ParchDark = Color(0xFFE2C793)
private val RollDark = Color(0xFF7A4E25)
private val RollLight = Color(0xFFE8C58A)

/** Parchment, two wooden rolls and a few discreet ink blotches. */
private fun DrawScope.drawScroll() {
    val roll = 18.dp.toPx()
    val inset = 10.dp.toPx()
    // Paper
    val body = Rect(inset, roll * 0.5f, size.width - inset, size.height - roll * 0.5f)
    drawRect(Brush.horizontalGradient(listOf(ParchDark, ParchLight, ParchLight, ParchDark), body.left, body.right),
        body.topLeft, body.size)
    drawRect(Brush.verticalGradient(listOf(Color(0x33000000), Color.Transparent, Color.Transparent, Color(0x33000000)), body.top, body.bottom),
        body.topLeft, body.size)
    // Ink blotches: a drop and its splatter, kept faint.
    fun blot(cx: Float, cy: Float, r: Float, seed: Int) {
        val rnd = Random(seed)
        drawCircle(ScrollInk.copy(alpha = 0.13f), r, Offset(cx, cy))
        drawCircle(ScrollInk.copy(alpha = 0.10f), r * 0.7f, Offset(cx + r * 0.5f, cy - r * 0.35f))
        repeat(6) {
            val a = rnd.nextFloat() * 6.28f
            val d = r * (1.3f + rnd.nextFloat() * 1.4f)
            drawCircle(ScrollInk.copy(alpha = 0.09f + rnd.nextFloat() * 0.06f), r * (0.08f + rnd.nextFloat() * 0.16f),
                Offset(cx + kotlin.math.cos(a) * d, cy + sin(a) * d))
        }
    }
    val u = 1.dp.toPx()
    blot(body.right - 34 * u, body.top + 30 * u, 9 * u, 3)
    blot(body.left + 26 * u, body.bottom - 34 * u, 7 * u, 7)
    blot(body.left + body.width * 0.62f, body.bottom - 18 * u, 4 * u, 11)
    // Rolls, top and bottom
    for (y in listOf(0f, size.height - roll)) {
        drawRoundRect(Brush.verticalGradient(listOf(RollDark, RollLight, RollDark), y, y + roll),
            Offset(0f, y), Size(size.width, roll), CornerRadius(roll / 2, roll / 2))
        drawRoundRect(Color(0xFF4A2E14), Offset(0f, y), Size(size.width, roll), CornerRadius(roll / 2, roll / 2), style = Stroke(1.2f * u))
    }
}

@Composable
fun AwayScroll(a: AwaySummary, onClose: () -> Unit, onDiscovery: (Discovery) -> Unit = {}, onItem: (Item) -> Unit = {}) {
    val nf = NumberFormat.getIntegerInstance()
    val ink = TextStyle(color = HudBrown, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
        lineHeight = 19.sp, fontFeatureSettings = "lnum")
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        ScrollWindow(
            Modifier.widthIn(max = 680.dp).fillMaxWidth(0.76f).heightIn(max = 600.dp).fillMaxHeight(0.94f)
                .pointerInput(Unit) { detectTapGestures { } },
            padH = 22.dp, padV = 20.dp,
        ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("While you were away", style = ink.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 28.sp))
            Text(Story.duration(a.awayMs / 60_000), style = ink.copy(fontStyle = FontStyle.Italic, fontSize = 14.sp,
                color = HudBrown.copy(alpha = 0.7f)))
            Spacer(Modifier.height(6.dp))
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (a.steps > 0) Text("• Gogo explored ${nf.format(a.steps)} steps with you.", style = ink)
                if (a.researchMin > 0) Text("• She did ${Story.duration(a.researchMin)} of research.", style = ink)
                if (a.naps > 0) Text(if (a.naps == 1) "• She napped while your phone charged." else "• She napped ${a.naps} times while your phone charged.", style = ink)
                if (a.levels.isNotEmpty()) Text("• Reached " + a.levels.joinToString(", ") { it.replaceFirstChar { c -> c.lowercase() } } + "!", style = ink)
                // Tap a discovery or a find to open it (Grimoire, Inventory).
                a.discoveries.forEach { d -> Text("• Discovered a ${d.kind.label.lowercase()}: ${d.title}  ›", style = ink.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.clickable { onDiscovery(d) }) }
                if (a.found.isNotEmpty()) {
                    Text("• Found:", style = ink)
                    Row(Modifier.fillMaxWidth().padding(start = 10.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        a.found.take(8).forEach { (item, n) ->
                            Box(Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(HudBrown.copy(alpha = 0.10f)).clickable { onItem(item) }) {
                                Image(painterResource(itemIcon(item.id)), item.name, Modifier.fillMaxSize().padding(3.dp))
                                if (n > 1) Text("×$n", style = ink.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 2.dp))
                            }
                        }
                    }
                    Text(a.found.joinToString(", ") { (i, n) -> (if (n > 1) "$n× " else "") + i.name }, style = ink.copy(fontSize = 13.sp),
                        modifier = Modifier.padding(start = 10.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("“${a.line}”", style = ink.copy(fontStyle = FontStyle.Italic, fontSize = 17.sp), textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Thanks, Gogo!", color = HudCream, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(HudBrown).clickable(onClick = onClose)
                    .padding(horizontal = 18.dp, vertical = 6.dp))
        }
        }
    }
}

private fun hash(i: Int, k: Int): Float {
    val v = sin(i * 12.9898f + k * 78.233f) * 43758.547f
    return v - floor(v)
}

/** Gold and turquoise four-point stars rising around Gogo for [SPARKLE_S] seconds. */
fun DrawScope.drawSparkles(r: Rect, t: Float) {
    val fade = (1f - t / SPARKLE_S).coerceIn(0f, 1f)
    // A ring of light spreading from her feet in the first second.
    if (t < 1f) {
        val c = Offset(r.center.x, r.top + r.height * 0.92f)
        drawOval(Color(0xFFFFE9A8).copy(alpha = 0.55f * (1f - t)),
            topLeft = Offset(c.x - r.width * 0.5f * (0.3f + t), c.y - r.width * 0.09f * (0.3f + t)),
            size = Size(r.width * (0.3f + t), r.width * 0.18f * (0.3f + t)), style = Stroke(3f), blendMode = BlendMode.Screen)
    }
    for (i in 0 until 26) {
        val start = hash(i, 5) * 1.2f
        val lt = t - start
        if (lt < 0f) continue
        val x = r.left + r.width * (0.18f + 0.64f * hash(i, 1)) + sin(lt * 2f + i) * r.width * 0.02f
        val y = r.top + r.height * (0.4f + 0.5f * hash(i, 2)) - lt * r.height * 0.14f * (0.5f + hash(i, 3))
        val tw = 0.75f + 0.25f * sin(lt * 9f + i * 1.7f)
        val alpha = (kotlin.math.sqrt(fade) * tw).coerceIn(0f, 1f)
        val s = r.width * 0.045f * (0.5f + hash(i, 4))
        val col = if (i % 3 == 0) Color(0xFF5FF0E6) else Color(0xFFFFD45E)
        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = alpha * 0.55f), Color.Transparent), Offset(x, y), s * 2.2f),
            s * 2.2f, Offset(x, y))
        val p = Path().apply {
            moveTo(x, y - s); lineTo(x + s * 0.22f, y - s * 0.22f); lineTo(x + s, y); lineTo(x + s * 0.22f, y + s * 0.22f)
            lineTo(x, y + s); lineTo(x - s * 0.22f, y + s * 0.22f); lineTo(x - s, y); lineTo(x - s * 0.22f, y - s * 0.22f); close()
        }
        drawPath(p, col.copy(alpha = alpha))
        drawCircle(Color.White.copy(alpha = alpha), s * 0.18f, Offset(x, y))
    }
}
