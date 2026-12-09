package com.littlewitch.gogo

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Raphael (2026-12-08): tapping a line of the log replays what Gogo did, in a small scroll window.
 * Which animation goes with which kind of line.
 */
fun replayAnim(ctx: Context, e: LogEntry): Anim {
    val soft = !Craft.oldBrewLook(ctx)
    return when (e.kind) {
        Kind.DISCOVERY -> if (soft) Anim.BOOK_SPELL else Anim.DISCOVERY
        Kind.WALK -> if (e.items.isNotEmpty()) (if (soft) Anim.CHEER else Anim.TREASURE) else Anim.WALK_RIGHT
        Kind.PHONE, Kind.DAY -> if (soft) Anim.WRITE else Anim.READING
        Kind.CHARGE -> Anim.SLEEPING
        Kind.WAKE -> Anim.STRETCHING
        Kind.HELLO -> Anim.IDLE
        Kind.FRIEND -> Anim.POUIC_IDLE
        Kind.LEVEL -> Anim.CELEBRATE
        Kind.CHEST -> if (e.signal.contains("research") || e.signal.startsWith("Memory fragment")) Anim.PURIFY else Anim.CHEST
        Kind.CRAFT -> {
            val cauldron = Craft.byId(e.items.firstOrNull())?.cauldron ?: true
            val ok = e.items.getOrNull(1) != "fail"
            when {
                !cauldron -> if (ok) Anim.CRAFT_OK else Anim.CRAFT_FAIL
                soft -> if (ok) Anim.MIX_POTION_OK else Anim.MIX_POTION_FAIL
                else -> if (ok) Anim.BREW_V2_OK else Anim.BREW_V2_FAIL
            }
        }
    }
}

/** Plays [anim] in a loop, with a short pause on the last frame. */
@Composable
fun AnimLoop(anim: Anim, modifier: Modifier) {
    val ctx = LocalContext.current
    var frames by remember(anim) { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var f by remember(anim) { mutableIntStateOf(0) }
    LaunchedEffect(anim) {
        frames = withContext(Dispatchers.IO) { SpriteBank.frames(ctx, anim) }
        while (true) {
            for (i in frames.indices) { f = i; delay(anim.frameMs) }
            delay(700)
        }
    }
    if (frames.isNotEmpty()) Image(frames[f.coerceIn(0, frames.size - 1)], null, modifier, contentScale = ContentScale.Fit)
}

@Composable
fun LogReplay(e: LogEntry, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val anim = remember(e) { replayAnim(ctx, e) }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        ScrollWindow(Modifier.width(560.dp).height(280.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AnimLoop(anim, Modifier.size(210.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text("${e.kind.icon}  ${GogoLog.clock(e.time)} · ${e.signal}", color = Parch.Accent, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                    Text(itemText(e.story), color = Parch.Ink, fontSize = 15.sp)
                    Text("Tap anywhere to close", color = Parch.Ink.copy(alpha = 0.5f), fontSize = 11.sp,
                        modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}
