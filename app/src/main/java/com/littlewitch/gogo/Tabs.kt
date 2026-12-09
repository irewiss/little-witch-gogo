package com.littlewitch.gogo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

/** One index tab: [key] identifies it, [icon] is an optional drawable, [dot] shows the "new" dot. */
data class FileTab(val key: String, val label: String, val icon: Int? = null, val dot: Boolean = false)

private val TabFront = Color(0xFFF6EBD0)   // the open tab: the same paper as the page below it
private val TabBack = Color(0xFFD8BE8A)    // the tabs behind: older, darker card
private val TabEdge = Color(0xFF8E6B3C)
private val Lnum = TextStyle(fontFeatureSettings = "lnum")

/**
 * Index tabs like the ones on an old case file (Raphael, 2026-12-09): card tabs with sloped sides that stick
 * up from the folder's edge and overlap a little. The open one is in front, paper-coloured and a little taller,
 * and sits over the edge line; the others are darker and tucked behind.
 */
@Composable
fun FileTabs(tabs: List<FileTab>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth()) {
        // The folder's edge, under every tab.
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(1.5.dp).background(TabEdge))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(start = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy((-5).dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            tabs.forEachIndexed { i, t ->
                val on = t.key == selected
                val shape = CaseTabShape(9.dp)
                Row(
                    Modifier.zIndex(if (on) 100f else (tabs.size - i).toFloat())
                        .padding(top = if (on) 0.dp else 5.dp, bottom = if (on) 0.dp else 1.5.dp)
                        .then(if (on) Modifier.shadow(3.dp, shape) else Modifier)
                        .clip(shape)
                        .background(if (on) TabFront else TabBack)
                        .border(1.dp, TabEdge, shape)
                        .clickable { onSelect(t.key) }
                        .padding(start = 16.dp, end = 16.dp, top = if (on) 6.dp else 4.dp, bottom = if (on) 6.dp else 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    t.icon?.let {
                        Image(painterResource(it), null, Modifier.size(if (on) 18.dp else 16.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(t.label, color = if (on) Parch.Title else Parch.Ink.copy(alpha = 0.75f), fontFamily = Cormorant,
                        fontWeight = FontWeight.Bold, fontSize = if (on) 16.sp else 15.sp, style = Lnum, maxLines = 1, softWrap = false)
                    if (t.dot) { Spacer(Modifier.width(4.dp)); NewDot(size = 11.dp) }
                }
            }
        }
    }
}

/** A card index tab: sloped sides, softly rounded top corners, open at the bottom. */
private class CaseTabShape(private val slant: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { slant.toPx() }
        val r = s * 0.7f
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(0f, h)
            lineTo(s * 0.55f, r * 0.6f)
            quadraticBezierTo(s * 0.75f, 0f, s + r * 0.4f, 0f)
            lineTo(w - s - r * 0.4f, 0f)
            quadraticBezierTo(w - s * 0.75f, 0f, w - s * 0.55f, r * 0.6f)
            lineTo(w, h)
            close()
        }
        return Outline.Generic(p)
    }
}
