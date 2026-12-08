package com.littlewitch.gogo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Ink colours for text on the parchment windows (2026-12-07: windows look like old scrolls, text areas stay clean). */
object Parch {
    val Ink = Color(0xFF3B2418)
    val Title = Color(0xFF7A3E12)
    val Accent = Color(0xFF2B7A68)
    val Gold = Color(0xFFB07A22)
}

/** Rarity colours that read on parchment (the WoW-style ones are made for dark backgrounds). */
val Rarity.ink: Color get() = when (this) {
    Rarity.BASIC -> Color(0xFF7A746C)
    Rarity.COMMON -> Parch.Ink
    Rarity.UNCOMMON -> Color(0xFF2E7D32)
    Rarity.RARE -> Color(0xFF1560B8)
    Rarity.EPIC -> Color(0xFF7B1FA2)
    Rarity.LEGENDARY -> Color(0xFFC25E00)
}

/**
 * A worn parchment sheet between two rolled ends. The worn, stained part is the rim;
 * the middle is clean paper where the text goes ([content] is padded into it).
 */
@Composable
fun ScrollWindow(
    modifier: Modifier,
    roller: Dp = 30.dp,
    padH: Dp = 30.dp,
    padV: Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier) {
        Image(painterResource(R.drawable.ui_scroll_sheet), null,
            Modifier.fillMaxSize().padding(horizontal = roller * 0.5f, vertical = 8.dp), contentScale = ContentScale.FillBounds)
        Image(painterResource(R.drawable.ui_scroll_roller), null,
            Modifier.align(Alignment.CenterStart).width(roller).fillMaxHeight(), contentScale = ContentScale.FillBounds)
        Image(painterResource(R.drawable.ui_scroll_roller), null,
            Modifier.align(Alignment.CenterEnd).width(roller).fillMaxHeight(), contentScale = ContentScale.FillBounds)
        Column(Modifier.fillMaxSize().padding(horizontal = roller + padH, vertical = padV), content = content)
    }
}
