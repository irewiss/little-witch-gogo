package com.littlewitch.gogo

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * The Away pot (Raphael, 2026-12-18): an AFK reward with no server. Gogo keeps a pot simmering; it fills while the
 * player is away (1 point a minute, at most 12 hours counted per absence; a clock set backwards counts nothing),
 * 3 points a minute of Study and 5 points per 100 steps walked (counted when the step data arrives, at the check-in).
 * Opening it gives snacks, materials, a small XP trickle, and finishes furniture Gogo is building.
 * It never gives Ley energy: the ley line and the magic circles stay Study- and walk-only.
 */
object Away {
    const val CAP_MS = 12 * 3_600_000L
    /** The pot shows once it holds this many points (30 minutes away). */
    const val MIN = 30L
    const val STUDY_PER_MIN = 3L
    const val WALK_PER_100 = 5L

    /** Counts the time since the game was left. Call once on each return. */
    fun accrue(save: Save) {
        val left = save.p.getLong("awayAt", 0L)
        if (left <= 0L) return
        val ms = (GameClock.now() - left).coerceIn(0L, CAP_MS)
        save.p.edit().putLong("awayAt", 0L).putLong("pot", pot(save) + ms / 60_000L).apply()
    }
    fun leave(save: Save) = save.p.edit().putLong("awayAt", GameClock.now()).apply()
    fun pot(save: Save) = save.p.getLong("pot", 0L)
    /** Study minutes and walked steps since the last check-in. */
    fun addActive(save: Save, studyMin: Int, steps: Long) {
        val add = studyMin * STUDY_PER_MIN + steps / 100L * WALK_PER_100
        if (add > 0) save.p.edit().putLong("pot", pot(save) + add).putLong("potActive", save.p.getLong("potActive", 0L) + add)
            .putBoolean("potWalk", steps / 100L * WALK_PER_100 > studyMin * STUDY_PER_MIN).apply()
    }

    class Haul(val snacks: Map<String, Int>, val mats: Map<String, Int>, val xp: Long, val made: Recipe?, val line: String)

    /** Empties the pot into the save and says what came out. */
    fun open(save: Save): Haul {
        val u = pot(save)
        val active = save.p.getLong("potActive", 0L)
        val walk = save.p.getBoolean("potWalk", false)
        val snacks = LinkedHashMap<String, Int>()
        val nSnacks = (u / 90L).toInt().coerceIn(1, 8)
        repeat(nSnacks) { i -> val id = if (i % 2 == 0) "moonmint_tea" else "acorn_cookie"; snacks[id] = (snacks[id] ?: 0) + 1 }
        snacks.forEach { (k, v) -> save.addSnack(k, v) }
        val mats = LinkedHashMap<String, Int>()
        val pool = Game.walkTarget(save).materials
        repeat((u / 40L).toInt().coerceIn(1, 20)) { val m = pool.random(); mats[m] = (mats[m] ?: 0) + 1 }
        mats.forEach { (k, v) -> save.add(k, v) }
        val xp = (u / 6L).coerceAtMost(150L)
        save.xp = save.xp + xp
        val made = if (u >= 60L) Recipes.byId(save.crafting)?.also { save.addFurniture(it.id); save.crafting = null } else null
        save.p.edit().putLong("pot", 0L).putLong("potActive", 0L).putBoolean("potWalk", false).apply()
        val line = when {
            active * 2 >= u && walk -> "Your walk stirred the pot! It is full of things from outside."
            active * 2 >= u -> "You studied so well that the pot filled up fast!"
            else -> "I kept the pot simmering while you were away. Look what is inside!"
        }
        save.addLog("My Away pot", "${nSnacks} snacks · ${Game.findsText(mats)}" + (made?.let { " · finished the ${it.name}" } ?: ""))
        return Haul(snacks, mats, xp, made, line)
    }
}

/**
 * The pot on return. Feel pass: the pot bubbles and rocks (anticipation), the Open button glows; on open the lid pops
 * with a burst, sound and a firm buzz, then each line lands one after the other with a tick while the XP counts up.
 */
@Composable
fun AwayPotCard(save: Save, onDone: () -> Unit) {
    val view = LocalView.current
    var haul by remember { mutableStateOf<Away.Haul?>(null) }
    var shown by remember { mutableIntStateOf(0) }
    val pop = remember { Animatable(0f) }
    val xpCount = remember { Animatable(0f) }
    val wob by rememberInfiniteTransition(label = "pot").animateFloat(0f, 6.283f, infiniteRepeatable(tween(900), RepeatMode.Restart), label = "w")
    LaunchedEffect(haul) {
        val h = haul ?: return@LaunchedEffect
        Sfx.play(R.raw.sfx_found, 0.7f); Sfx.play(R.raw.sfx_make, 0.6f); Haptic.success(view)
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 380f))
        val rows = h.snacks.size + 1 + (if (h.made != null) 1 else 0)
        repeat(rows) { delay(260); shown++; Sfx.play(R.raw.sfx_tap, 0.5f); Haptic.tick(view) }
        xpCount.animateTo(h.xp.toFloat(), tween(700))
    }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, contentAlignment = Alignment.Center) {
        Column(Modifier.width(440.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xF0352448))
            .border(2.dp, Color(0xFFD9B45A), RoundedCornerShape(18.dp)).padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("My Away pot", color = Color(0xFFFFD27A), fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Box(Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(100.dp).graphicsLayer { rotationZ = if (haul == null) sin(wob) * 4f else 0f }) { drawPot(wob, haul != null, pop.value) }
                if (haul != null) SparkBurst(Modifier.size(200.dp), count = 18, durationMs = 1_000)
            }
            val h = haul
            if (h == null) {
                Text(rich("I kept a pot simmering while you were away.", Kit.Cream, Color(0xFFFFD27A)), fontSize = 16.sp, textAlign = TextAlign.Center)
                // Study and Walk are taught once Kamon is restored: the pot doesn't name them before (review 2026-12-25).
                val faster = when {
                    save.studyOpen && save.walkOpen -> "It fills **3 times faster** while you **Study**, and **5 times faster** while you **walk**."
                    save.studyOpen -> "It fills **3 times faster** while you **Study**."
                    save.walkOpen -> "It fills **5 times faster** while you **walk**."
                    else -> null
                }
                if (faster != null) Text(rich(faster, Kit.Cream, Color(0xFFFFD27A)), fontSize = 15.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Box { ScrollButton("Open my pot", main = true, glow = true) { haul = Away.open(save) } }
            } else {
                Text(rich("“${h.line}”", Kit.Cream, Color(0xFFFFD27A)), fontSize = 16.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                var i = 0
                h.snacks.forEach { (id, n) -> if (shown > i++) Text(rich("✦ **$n ${Recipes.byId(id)?.name ?: id}**", Kit.Cream, Color(0xFFFFD27A)), fontSize = 16.sp) }
                if (shown > i++) Text(rich("✦ ${Game.findsText(h.mats).replaceFirstChar { it.uppercase() }}", Kit.Cream, Color(0xFFFFD27A)), fontSize = 16.sp, textAlign = TextAlign.Center)
                h.made?.let { r -> if (shown > i++) Text(rich("✦ I finished the **${r.name}**!", Kit.Cream, Color(0xFFFFD27A)), fontSize = 16.sp) }
                Text(rich("+**${xpCount.value.toLong()} XP**", Kit.Cream, Color(0xFFFFD27A)), fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(10.dp))
                ScrollButton("Collect", main = true, onClick = onDone)
            }
        }
    }
}

/** A round witch's pot, drawn: bubbles while it waits, the lid flies up when [open] ([k] 0..1 the pop). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPot(t: Float, open: Boolean, k: Float) {
    val w = size.width; val h = size.height
    val ink = Color(0xFF2A1A12)
    // Bubbles over the rim.
    for (i in 0..2) {
        val ph = ((t / 6.283f) + i / 3f) % 1f
        drawCircle(Color(0xFF7FE8D6).copy(alpha = (1f - ph) * 0.8f), w * (0.04f + 0.02f * i), Offset(w * (0.38f + 0.12f * i), h * (0.36f - 0.25f * ph)))
    }
    drawOval(Color(0xFF3A3340), Offset(w * 0.12f, h * 0.34f), Size(w * 0.76f, h * 0.58f))
    drawOval(Color(0xFF55495E), Offset(w * 0.2f, h * 0.42f), Size(w * 0.3f, h * 0.22f))
    drawOval(ink, Offset(w * 0.12f, h * 0.34f), Size(w * 0.76f, h * 0.58f), style = Stroke(w * 0.025f))
    drawOval(Brush.radialGradient(listOf(Color(0xFF9AF2E2), Color(0xFF2FA89A)), Offset(w / 2, h * 0.38f), w * 0.3f),
        Offset(w * 0.18f, h * 0.32f), Size(w * 0.64f, h * 0.12f))
    drawOval(ink, Offset(w * 0.15f, h * 0.31f), Size(w * 0.7f, h * 0.14f), style = Stroke(w * 0.03f))
    // The lid: on the pot, or up in the air.
    val ly = if (open) h * (0.24f - 0.3f * k) else h * 0.24f
    drawOval(Color(0xFF6E5A3A), Offset(w * 0.2f, ly), Size(w * 0.6f, h * 0.1f))
    drawCircle(Color(0xFFD9B45A), w * 0.05f, Offset(w / 2, ly))
}
