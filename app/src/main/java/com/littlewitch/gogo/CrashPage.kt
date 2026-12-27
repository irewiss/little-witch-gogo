package com.littlewitch.gogo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** DEV menu, "Last crash" (Raphael, 2026-12-27): every report the device still holds ([Crash.reports]), with a button that copies them all. */
@Composable
internal fun CrashPage(onClose: () -> Unit) {
    val ctx = LocalContext.current
    BackHandler { onClose() }
    var reports by remember { mutableStateOf<List<Crash.Report>?>(null) }
    LaunchedEffect(Unit) { reports = withContext(Dispatchers.IO) { Crash.reports(ctx) } }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) { if (copied) { delay(2_000); copied = false } }
    val list = reports
    Box(Modifier.fillMaxSize().background(Color(0xFF140A1E)).pointerInput(Unit) { detectTapGestures { } }) {
        Column(Modifier.fillMaxSize().safe().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Last crash", color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("You are on build ${BuildConfig.VERSION_CODE}.", color = Kit.Cream, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp, modifier = Modifier.weight(1f))
                if (!list.isNullOrEmpty()) DevButton(if (copied) "Copied" else "Copy", Modifier.width(96.dp), lit = copied) {
                    Crash.copy(ctx, list.joinToString("\n\n") { "## ${it.title}\n${it.text}" }); copied = true
                }
                DevButton("Close", Modifier.width(96.dp)) { onClose() }
            }
            Spacer(Modifier.height(6.dp))
            val scroll = rememberScrollState()
            Column(Modifier.weight(1f).fillMaxWidth().scrollbar(scroll).verticalScroll(scroll).padding(end = 12.dp)) {
                if (list != null && list.isEmpty()) Text("No crash on record.", color = Kit.Cream, fontSize = 16.sp)
                list?.forEach { r ->
                    DevHeading(r.title)
                    // A very long report is cut on screen; the copy has all of it.
                    Text(r.text.take(6_000), color = Kit.Cream, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}
