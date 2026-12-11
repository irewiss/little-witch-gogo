package com.littlewitch.gogo

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Companions (Raphael, 2026-12-10): animals that join Gogo. Each one arrives with a story page, then a
 * "Companion unlocked!" window, and stays in the Inventory. Pouic is the first; more will follow, so a new one is
 * one entry in [all] plus whatever unlocks it calling [announce].
 */
object Companions {
    class Companion(
        val id: String,
        val name: String,
        val kind: String,
        /** Its idle animation: the first frame is its portrait. */
        val anim: Anim,
        val how: String,
        val lore: String,
        /** The story page told when it joins (narration paragraphs, story-window style). */
        val story: List<String>,
        /** The "Companion unlocked!" window: short lines, one fact each (Raphael's UI text style). */
        val intro: String = "",
        /** Played in a loop in that window. */
        val showAnim: Anim = anim,
    )

    val POUIC = Companion(
        "pouic", "Pouic", "Otter · first companion", Anim.POUIC_IDLE,
        "Joined after 3,000 steps",
        "A small brown otter. She swims in cold rivers without a second thought, which Gogo finds very brave and a little rude. She follows Gogo everywhere and sleeps on her feet.",
        listOf(
            "On the way home, Gogo hears small wet steps behind her. She stops. The steps stop.",
            "She turns round. A small otter sits on the path, dripping wet, and looks up at Gogo. The otter wants to come with her.",
            "\"You're soaking,\" Gogo says. \"You've been in the river. The cold river.\" She takes one step back. The otter takes one step forward.",
            "Gogo walks on. The otter walks on. At the Atelier door Gogo gives up, dries her by the stove and makes two cups of tea, though the otter only sniffs hers.",
            "\"Fine. You can stay. I'll call you Pouic.\" The otter curls up on Gogo's feet and falls asleep at once. From today, Gogo doesn't walk alone.",
        ),
        // Raphael (2026-12-11): the window tells the player more companions are coming ("way more companions" stressed).
        intro = "Pouic the otter is now Gogo's friend!\nShe walks with Gogo on every Trail.\nYou will find way more companions along the way!",
        showAnim = Anim.POUIC_DANCE,
    )

    val all = listOf(POUIC)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_companions", Context.MODE_PRIVATE)

    fun unlocked(ctx: Context, c: Companion): Boolean = when (c.id) {
        "pouic" -> GogoLog.hasPouic(ctx)
        else -> prefs(ctx).getBoolean("u_${c.id}", false)
    }
    fun unlockedList(ctx: Context): List<Companion> = all.filter { unlocked(ctx, it) }

    /** A companion just joined: its story page goes in the story queue, its window waits behind it. */
    fun announce(ctx: Context, c: Companion) {
        prefs(ctx).edit().putBoolean("u_${c.id}", true).putString("pending", c.id)
            .putStringSet("new", newIds(ctx) + c.id).apply()
        Chapter.enqueue(ctx, c.story, emptyList(), story = true, beat = "comp_${c.id}")
    }
    /** The companion whose "Companion unlocked!" window is still to show. */
    fun pending(ctx: Context): Companion? = prefs(ctx).getString("pending", null)?.let { id -> all.firstOrNull { it.id == id } }
    fun shown(ctx: Context) = prefs(ctx).edit().remove("pending").apply()

    /** Companions not looked at in the Inventory yet (red dot). */
    fun newIds(ctx: Context): Set<String> = prefs(ctx).getStringSet("new", emptySet())!!.toSet()
    fun seenAll(ctx: Context) = prefs(ctx).edit().putStringSet("new", emptySet()).apply()
}

@Composable
private fun CompanionPortrait(c: Companions.Companion, modifier: Modifier) {
    val ctx = LocalContext.current
    val frame = remember(c.id) { SpriteBank.frames(ctx, c.anim).firstOrNull() }
    if (frame != null) Image(frame, c.name, modifier, contentScale = ContentScale.Fit)
}

/** The companion's animation, looping on its own timing (the window shows it moving, Raphael 2026-12-11). */
@Composable
private fun CompanionAnim(c: Companions.Companion, modifier: Modifier) {
    val ctx = LocalContext.current
    val frames = remember(c.id) { SpriteBank.frames(ctx, c.showAnim) }
    var i by remember { mutableIntStateOf(0) }
    LaunchedEffect(frames) {
        if (frames.size < 2) return@LaunchedEffect
        while (true) { kotlinx.coroutines.delay(c.showAnim.ms(i)); i = (i + 1) % frames.size }
    }
    frames.getOrNull(i)?.let { Image(it, c.name, modifier, contentScale = ContentScale.Fit) }
}

/** The "Companion unlocked!" window, in the Found! window's style. It closes with its button or a tap outside. */
@Composable
fun CompanionScroll(c: Companions.Companion, onClose: () -> Unit) {
    val pop = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        Sound.play(Sound.Sfx.FOUND)
        pop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
    }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        ScrollWindow(Modifier.scale(pop.value).width(560.dp).height(320.dp)
            .clickable(remember { MutableInteractionSource() }, null) {}, padH = 18.dp, padV = 18.dp) {
            Text("Companion unlocked!", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 24.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                CompanionAnim(c, Modifier.size(170.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text(c.name, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                    Text(c.kind, color = Parch.Ink.copy(alpha = 0.6f), fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    if (c.intro.isNotEmpty()) Text(keyWords(c.intro, listOf("way more companions", c.name)), color = Parch.Ink, fontFamily = Cormorant,
                        fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 23.sp)
                    else Text(c.lore, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
                        lineHeight = 21.sp, fontStyle = FontStyle.Italic)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                ScrollButton("Welcome, ${c.name}!", main = true, onClick = onClose)
            }
        }
    }
}

/** The Inventory's Companions list (under the crystals). Marks them seen when the Inventory closes. */
@Composable
fun CompanionList() {
    val ctx = LocalContext.current
    val list = remember { Companions.unlockedList(ctx) }
    if (list.isEmpty()) return
    val fresh = remember { Companions.newIds(ctx) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { Companions.seenAll(ctx) } }
    Spacer(Modifier.height(8.dp))
    Text("Companions", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    list.forEach { c ->
        Row(Modifier.padding(top = 4.dp).panelCard(dark = c.id in fresh), verticalAlignment = Alignment.CenterVertically) {
            CompanionPortrait(c, Modifier.size(44.dp))
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(c.name, color = Parch.Ink, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(c.how, color = Parch.Ink.copy(alpha = 0.6f), fontSize = 11.sp)
            }
            if (c.id in fresh) NewDot(size = 12.dp)
        }
    }
}
