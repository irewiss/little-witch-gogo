package com.littlewitch.gogo

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * The "Gogo Dragon" icon (2026-12-23): plays [KamonScript] alone, from any of its parts, so Raphael can review the scene without
 * starting the game over. It has its own save point and never changes the game's; it only reads the player's name.
 */
class KamonActivity : ComponentActivity() {
    private val resumed = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Crash.install(this)
        Sfx.init(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            // The same limit on the phone's own text size as the game (see MainActivity).
            val dens = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(dens.density, dens.fontScale.coerceAtMost(1.15f))) {
                var from by remember { mutableIntStateOf(-1) }  // the step to play from; -1: the list of parts
                Box(Modifier.fillMaxSize().background(Color.Black)) {
                    if (from < 0) KamonParts { from = it }
                    else {
                        BackHandler { from = -1 }
                        PrologueScreen(foreground = resumed.value, story = Story.KAMON, from = from) { from = -1 }
                    }
                }
            }
        }
    }

    override fun onResume() { super.onResume(); resumed.value = true }
    override fun onPause() { super.onPause(); resumed.value = false }
}

/** The list of the parts: three columns on a wide phone, two on a narrower one. It scrolls when it is taller than the screen. */
@Composable
internal fun KamonParts(onPick: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Kit.Plum), contentAlignment = Alignment.Center) {
        val columns = if (maxWidth >= 840.dp) 3 else 2
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("Kamon and the dragon", style = TextStyle(color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 26.sp, shadow = Kit.Shade))
            Text("Pick where to start. It plays to the end from there.", style = TextStyle(color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 17.sp))
            KamonScript.parts.withIndex().chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (i, part) -> KitButton("${i + 1}. ${part.first}", Modifier.width(272.dp), glow = i == 0) { onPick(part.second) } }
                }
            }
        }
    }
}
