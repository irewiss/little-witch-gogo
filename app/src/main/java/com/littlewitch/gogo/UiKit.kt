package com.littlewitch.gogo

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Raphael's purple-and-gold UI kit (magenta sheet, 2026-12-17), keyed into res/drawable-nodpi/kit_*.webp.
 * Pieces: dialog_box (VN text box), name_plate, btn_auto/skip/log, bar_dark/bar_dark2/bar_lit (long buttons and
 * answer bars), panel, portrait_frame, scrollbar, btn_close/settings/up/down, arrows, gems, dividers, stars, icons.
 * First used by the title screen (Start) and the dialogue (VN) screen; the parchment windows are unchanged for now.
 */
object Kit {
    /** Text on the kit's dark purple: warm cream for reading, gold for names and buttons. */
    val Cream = Color(0xFFF6EAD0)
    val Gold = Color(0xFFF3D48A)
    val Plum = Color(0xFF2A1638)
    /** Background of small kit boxes drawn in code (hints, bubbles, toasts): the panel's deep purple. */
    val Ink = Color(0xF52A1638)
    val Shade = Shadow(Color(0xE0180A22), Offset(0f, 2f), 5f)
}

/**
 * Draws [img] stretched to the box without stretching its ornaments (nine-slice, with extra fixed columns).
 * [cols] and [rows] are cut lines in source pixels; the column [stretchCol] (and row [stretchRow]) between two cuts
 * takes the leftover room, every other piece keeps its shape at scale [k] (destination px per source px).
 */
fun DrawScope.drawSliced(img: ImageBitmap, cols: IntArray, stretchCol: Int, rows: IntArray, stretchRow: Int, k: Float, alpha: Float = 1f) {
    val cx = intArrayOf(0, *cols, img.width)
    val cy = intArrayOf(0, *rows, img.height)
    fun dests(c: IntArray, stretch: Int, total: Float): FloatArray {
        val sizes = FloatArray(c.size - 1) { (c[it + 1] - c[it]) * k }
        val fixed = sizes.sum() - sizes[stretch]
        sizes[stretch] = (total - fixed).coerceAtLeast(0f)
        val out = FloatArray(c.size); for (i in sizes.indices) out[i + 1] = out[i] + sizes[i]
        return out
    }
    val dx = dests(cx, stretchCol, size.width)
    val dy = dests(cy, stretchRow, size.height)
    for (j in 0 until cy.size - 1) for (i in 0 until cx.size - 1) {
        val sw = cx[i + 1] - cx[i]; val sh = cy[j + 1] - cy[j]
        val x0 = dx[i].roundToInt(); val y0 = dy[j].roundToInt()
        val w = dx[i + 1].roundToInt() - x0; val h = dy[j + 1].roundToInt() - y0
        if (sw <= 0 || sh <= 0 || w <= 0 || h <= 0) continue
        drawImage(img, IntOffset(cx[i], cy[j]), IntSize(sw, sh), IntOffset(x0, y0), IntSize(w, h), alpha = alpha, filterQuality = FilterQuality.High)
    }
}

/** The tallest screen (dp, landscape) that the story's boxes and text are laid out for: a large phone. */
private const val STORY_HEIGHT = 480f

/**
 * The story on a large screen: boxes, text and buttons grow with the screen's height, so a tablet shows the picture a phone shows.
 * Without it the dialogue box stays 760 dp wide, a small one in the corner of a tablet (Raphael, 2026-12-27). Phones: unchanged.
 */
@Composable
fun StoryScale(content: @Composable () -> Unit) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val d = LocalDensity.current
    val k = (maxHeight.value / STORY_HEIGHT).coerceAtLeast(1f)
    CompositionLocalProvider(LocalDensity provides Density(d.density * k, d.fontScale), content = content)
}

/** The box height (dp) at which the circle and the leaves stop growing, so they keep their size when a long line makes the box taller. */
private const val DIALOG_ART_HEIGHT = 132f

/**
 * The VN text box (dialog_box): fixed notched corners, plain purple that stretches. The magic circle (right) and the leaves (left)
 * are pictures of their own, always drawn with their painted proportions: inside the sliced box they came out squashed (2026-12-29).
 * Cut from Raphael's sheet by tools/ui-kit/split_dialog_art.py.
 * [fill] is the opacity of the purple inside (Raphael 2026-12-17: try 75 % so the illustration shows through); the gold
 * frame (kit_dialog_frame, the box's outer band cut out) is always drawn fully opaque on top.
 */
@Composable
fun Modifier.kitDialogBox(fill: Float = 1f): Modifier {
    val img = ImageBitmap.imageResource(R.drawable.kit_dialog_box)
    val frame = ImageBitmap.imageResource(R.drawable.kit_dialog_frame)
    val circle = ImageBitmap.imageResource(R.drawable.kit_dialog_circle)
    val leaves = ImageBitmap.imageResource(R.drawable.kit_dialog_leaves)
    return drawBehind {
        // Corner art drawn at about 60 % of its painted size (the sheet is drawn for a 1500 px wide box).
        val k = (size.height / img.height).coerceIn(0.32f, 0.62f)
        drawSliced(img, intArrayOf(80, 420, 1050, 1421), 2, intArrayOf(80, 234), 1, k, fill)
        // One scale for both directions: the height between the gold lines (22 source px each), at most 30 % of the width.
        val art = minOf((minOf(size.height, DIALOG_ART_HEIGHT.dp.toPx()) - 44 * k) / circle.height, size.width * 0.3f / circle.width)
        val bottom = size.height - 22 * k
        fun drawArt(a: ImageBitmap, left: Float) {
            val w = (a.width * art).roundToInt(); val h = (a.height * art).roundToInt()
            if (w > 0 && h > 0) drawImage(a, dstOffset = IntOffset(left.roundToInt(), (bottom - h).roundToInt()), dstSize = IntSize(w, h),
                alpha = fill, filterQuality = FilterQuality.High)
        }
        drawArt(leaves, 28 * k)
        drawArt(circle, size.width - 24 * k - circle.width * art)
        if (fill < 1f) drawSliced(frame, intArrayOf(80, 420, 1050, 1421), 2, intArrayOf(80, 234), 1, k)
    }
}

/** A long kit bar (bar_dark, bar_lit): the pointed ends keep their shape. */
fun DrawScope.drawBar(img: ImageBitmap, alpha: Float = 1f) {
    val k = size.height / img.height
    drawSliced(img, intArrayOf(70, 447), 1, intArrayOf(), 0, k, alpha)
}

/** The name plate (gem and star on the left, point on the right) behind a speaker's name. */
@Composable
fun KitNamePlate(name: String, modifier: Modifier = Modifier) {
    val img = ImageBitmap.imageResource(R.drawable.kit_name_plate)
    Box(modifier.height(46.dp).widthIn(min = 170.dp).drawBehind {
        val k = size.height / img.height
        drawSliced(img, intArrayOf(150, 560), 1, intArrayOf(), 0, k)
    }.padding(start = 62.dp, end = 30.dp, top = 6.dp), contentAlignment = Alignment.CenterStart) {
        Text(name, style = TextStyle(color = Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 21.sp, shadow = Kit.Shade))
    }
}

/**
 * A long purple-and-gold button (bar_dark): squashes under the finger and lights up (bar_lit) while held.
 * [glow]: a soft gold pulse behind it, for the button the game wants pressed.
 */
@Composable
fun KitButton(text: String, modifier: Modifier = Modifier, height: Dp = 48.dp, fontSize: Int = 20, glow: Boolean = false,
              onClick: () -> Unit) {
    val dark = ImageBitmap.imageResource(R.drawable.kit_bar_dark)
    val lit = ImageBitmap.imageResource(R.drawable.kit_bar_lit)
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.93f else 1f, spring(dampingRatio = 0.45f, stiffness = 700f), label = "kitPress")
    val light by animateFloatAsState(if (pressed) 1f else 0f, tween(90), label = "kitLight")
    Box(modifier.scale(press), contentAlignment = Alignment.Center) {
        if (glow) Glow()
        Box(Modifier.height(height).widthIn(min = 180.dp)
            .drawBehind { drawBar(dark); if (light > 0f) drawBar(lit, light) }
            .clickable(interactionSource = src, indication = null, onClick = debounced(onClick))
            // Keep the label clear of the bar's pointed ends and the star on the left (each end is ~1.05 x the bar's height).
            .padding(start = height * 1.1f, end = height * 1.0f), contentAlignment = Alignment.Center) {
            Text(text, maxLines = 1, softWrap = false, style = TextStyle(
                color = if (light > 0.5f) Kit.Plum else Kit.Gold, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                fontSize = fontSize.sp, shadow = if (light > 0.5f) null else Kit.Shade))
        }
    }
}

/** One of the kit's ready-made buttons (Auto, Skip, Log, close, settings), with the usual squash. [on] dims it when off. */
@Composable
fun KitImageButton(res: Int, label: String, width: Dp, modifier: Modifier = Modifier, on: Boolean = true, lit: Boolean = false,
                   onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.9f else 1f, spring(dampingRatio = 0.45f, stiffness = 700f), label = "kitImgPress")
    Box(modifier.scale(press)) {
        // Lit: a mode that is on (Auto, Skip) glows softly so the player sees it is running.
        if (lit) Glow()
        Image(painterResource(res), label, Modifier.width(width)
            .graphicsLayer { alpha = if (on) 1f else 0.72f }
            .clickable(interactionSource = src, indication = null, onClick = debounced(onClick)))
    }
}

/** The kit's bobbing "more text" arrow at the end of a VN line. */
@Composable
fun KitNextArrow(modifier: Modifier = Modifier) {
    val bob by rememberInfiniteTransition(label = "next").animateFloat(0f, 1f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "next")
    Image(painterResource(R.drawable.kit_arrow_down), null, modifier.size(18.dp, 15.dp).graphicsLayer { translationY = bob * 5.dp.toPx() })
}

/** The deep purple of the kit's panels, for small boxes drawn in code (hints, speech bubbles, toasts, chips). */
val KitInk = Color(0xF52A1638)
