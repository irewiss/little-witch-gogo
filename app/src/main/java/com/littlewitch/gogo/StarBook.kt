package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * The old star book (Raphael, 2026-12-29): once a constellation's puzzle is solved, its page opens, deep blue old paper
 * with the constellation drawn again as an engraving, how to find it in the real sky, and one small trivia.
 *
 * A page = assets/stars/book/<code>.txt (its words, stars and labels) + <code>.webp (the figure Raphael paints in ChatGPT,
 * pale gold on black, black made transparent). paper.webp is the paper all pages share, painted by Raphael. Both are made by tools/starbook.
 * A constellation without these files simply has no page.
 *
 * It opens by itself the first time only ([due]); after that it is read in the Star Atlas. Save keys: book_seen (codes),
 * book_open (a page left open when the app was closed: the solved puzzle isn't asked again, see StarPuzzle).
 */
object StarBook {
    const val W = 1024f   // the plate the stars and the figure share
    const val H = 1536f

    class Star(val at: Offset, val r: Float, val col: Color)
    class Label(val text: String, val at: Offset, val d: Offset)
    class Page(
        val code: String, val title: String, val sub: String, val text: String, val trivia: String,
        /** How far the figure is moved so its body meets the real stars. */ val move: Offset,
        val stars: List<Star>, val lines: List<Pair<Int, Int>>, val clouds: List<Offset>, val labels: List<Label>,
    )

    fun page(ctx: Context, code: String): Page? {
        val rows = try {
            ctx.assets.open("stars/book/$code.txt").bufferedReader().use { it.readText() }
        } catch (e: Exception) { return null }.lines().filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split('|') }
        fun word(k: String) = rows.firstOrNull { it[0] == k }?.getOrNull(1).orEmpty()
        fun at(r: List<String>, i: Int) = Offset(r[i].toFloat(), r[i + 1].toFloat())
        return Page(code, word("title"), word("sub"), word("text"), word("trivia"),
            rows.firstOrNull { it[0] == "figure" }?.let { at(it, 1) } ?: Offset.Zero,
            rows.filter { it[0] == "star" }.map { Star(at(it, 1), it[3].toFloat(), Color(0xFF000000 or it[4].toLong(16))) },
            word("lines").split(' ').filter { it.isNotEmpty() }.map { l -> l.split('.').let { it[0].toInt() to it[1].toInt() } },
            rows.filter { it[0] == "cloud" }.map { at(it, 1) },
            rows.filter { it[0] == "label" }.map { Label(it[1], at(it, 2), at(it, 4)) })
    }

    fun picture(ctx: Context, name: String): ImageBitmap? = try {
        ctx.assets.open("stars/book/$name.webp").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
    } catch (e: Exception) { null }

    /** The page to open after [code]'s puzzle, or null (no page, or already seen). */
    fun due(ctx: Context, save: Save, code: String): Page? =
        if (code in (save.p.getStringSet("book_seen", null) ?: emptySet())) null else page(ctx, code)

    /** The page [code] is open and its puzzle's reward still waits behind it. */
    fun leftOpen(save: Save, code: String) = save.p.getString("book_open", null) == code
    fun opened(save: Save, code: String) = save.p.edit().putString("book_open", code).apply()
    fun read(save: Save, code: String) = save.p.edit().remove("book_open")
        .putStringSet("book_seen", (save.p.getStringSet("book_seen", null) ?: emptySet()) + code).apply()
}

private val BookGold = Color(0xFFD9B76A)
private val BookTitle = Color(0xFFF3D48A)
private val BookInk = Color(0xFFF1E4C3)
private val BookLine = Color(0xFFFFDF8F)
private const val BOOK_MS = 4200

/** The painted paper's corners (moons and branches), in its own pixels: they keep their shape on every screen ([paper]). */
private const val PAPER_CORNER_X = 210
private const val PAPER_CORNER_Y = 180

/** How far a part of the entrance has come: it runs from [from] to [to] ms. */
private fun part(t: Float, from: Int, to: Int) = FastOutSlowInEasing.transform(((t * BOOK_MS - from) / (to - from)).coerceIn(0f, 1f))

/**
 * One page. It draws itself: the paper, the hero, the lines from star to star, then the names and the words. A tap while
 * it draws shows it whole, the next one closes it.
 */
@Composable
fun StarBookPage(page: StarBook.Page, /** The page covers the whole screen. */ onShown: () -> Unit = {}, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val tm = rememberTextMeasurer()
    val density = LocalDensity.current
    var pics by remember { mutableStateOf<Pair<ImageBitmap?, ImageBitmap?>?>(null) }
    val draw = remember { Animatable(0f) }
    val shade = remember { Animatable(0f) }    // the whole page fades in and out
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        pics = withContext(Dispatchers.Default) { StarBook.picture(ctx, "paper") to StarBook.picture(ctx, page.code) }
        Sfx.play(R.raw.sfx_page1, 0.55f)
        launch { shade.animateTo(1f, tween(450)); onShown() }
        launch { draw.animateTo(1f, tween(BOOK_MS, easing = LinearEasing)) }
        // A soft note as the lines start, and a light touch when the drawing is whole.
        delay(1300)
        if (draw.value < 1f && !closing) Sfx.play(R.raw.sfx_found, 0.35f, 0.8f)
        delay(1500)
        if (draw.value < 1f && !closing) Haptic.tick(view)
    }
    fun tap() {
        if (closing || shade.value < 0.9f) return
        if (draw.value < 1f) { scope.launch { draw.snapTo(1f) }; return }
        closing = true
        Sfx.play(R.raw.sfx_page2, 0.5f); Haptic.tap(view)
        scope.launch { shade.animateTo(0f, tween(350)); onClose() }
    }
    BackHandler { tap() }

    BoxWithConstraints(Modifier.fillMaxSize().graphicsLayer { alpha = shade.value }.background(Color(0xFF05070F))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tap() }) {
        val w = maxWidth; val h = maxHeight
        // The paper's fold is in the middle: the plate is a circle left of it, the words are right of it, both inside the
        // painted border. All sizes follow the page's.
        val radius = minOf(h * 0.42f, w * 0.213f)
        val cx = w * 0.262f; val cy = h * 0.5f
        val fs = minOf(h * 0.041f, w * 0.0185f) * LocalTextScale.current
        fun size(k: Float) = with(density) { (fs * k).toSp() }

        Canvas(Modifier.fillMaxSize()) {
            pics?.first?.let { paper(it) }
            val t = draw.value
            val c = Offset(cx.toPx(), cy.toPx())
            dial(c, radius.toPx(), part(t, 0, 900))
            // The figure and the stars: one plate, a little smaller than the dial.
            val k = radius.toPx() * 1.98f / StarBook.H
            val o = c - Offset(StarBook.W / 2f, StarBook.H / 2f) * k
            fun at(p: Offset) = o + p * k
            pics?.second?.let {
                val p = at(page.move)
                drawImage(it, dstOffset = IntOffset(p.x.toInt(), p.y.toInt()), dstSize = IntSize((StarBook.W * k).toInt(), (StarBook.H * k).toInt()),
                    alpha = 0.76f * part(t, 300, 1500), filterQuality = FilterQuality.Medium)
            }
            // The lines are drawn one after another, from star to star.
            val n = page.lines.size.coerceAtLeast(1)
            page.lines.forEachIndexed { i, (a, b) ->
                val from = 1300 + 1300 * i / n
                val g = part(t, from, from + 260)
                if (g > 0f) { val p = at(page.stars[a].at); drawLine(BookLine, p, p + (at(page.stars[b].at) - p) * g, 4.4f * k, StrokeCap.Round) }
            }
            val s = part(t, 1000, 1700)
            page.stars.forEach { st ->
                val p = at(st.at); val r = st.r * k
                drawCircle(Brush.radialGradient(listOf(st.col.copy(alpha = 0.45f * s), Color.Transparent), p, r * 3f), r * 3f, p)
                drawCircle(st.col.copy(alpha = s), r * (1.5f - 0.5f * s), p)
            }
            page.clouds.forEach { cl ->
                val p = at(cl)
                drawCircle(Brush.radialGradient(listOf(Color(0xFFE9A6D8).copy(alpha = 0.8f * s), Color.Transparent), p, 20f * k), 20f * k, p)
                drawCircle(Color(0xFFFFD6F2).copy(alpha = s), 6f * k, p)
            }
            // The names, each with a thin line to its star.
            val l = part(t, 2500, 3200)
            if (l > 0f) page.labels.forEach { lb ->
                val p = at(lb.at); val d = lb.d * k * 1.55f
                val txt = tm.measure(lb.text, TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic, fontSize = size(0.76f)))
                val e = p + d
                val left = d.x < 0f
                val tall = kotlin.math.abs(d.y) > kotlin.math.abs(d.x)   // the words sit above (or under) the end of the line
                val gap = fs.toPx() * 0.2f
                val x = if (tall) e.x - txt.size.width * 0.15f else if (left) e.x - txt.size.width - gap else e.x + gap
                val y = if (tall) (if (d.y < 0f) e.y - txt.size.height else e.y) else e.y - txt.size.height / 2f
                drawLine(BookGold.copy(alpha = 0.85f * l), p + d * 0.1f, e, 1.dp.toPx())
                drawText(txt, Color(0xFFF6E3B0), Offset(x, y), alpha = l)
            }
        }

        // The words: they fit the right page, and scroll if the player's text is very large.
        val words = part(draw.value, 2700, 3700)
        val colH = h * 0.8f
        Box(Modifier.offset(x = w * 0.548f, y = h * 0.09f).width(w * 0.35f).height(colH), contentAlignment = Alignment.Center) {
            Column(Modifier.fillMaxWidth().heightIn(max = colH).verticalScroll(rememberScrollState()).graphicsLayer { alpha = words; translationY = (1f - words) * 10.dp.toPx() }) {
                @Composable
                fun line(s: String, k: Float, col: Color, weight: FontWeight = FontWeight.SemiBold, style: FontStyle = FontStyle.Normal) =
                    Text(s, color = col, fontFamily = Cormorant, fontWeight = weight, fontStyle = style, fontSize = size(k), lineHeight = size(k * 1.22f))
                line(page.title, 2.7f, BookTitle, FontWeight.Bold)
                line(page.sub, 1.05f, Color(0xFFCDB98A), style = FontStyle.Italic)
                Spacer(Modifier.height(fs * 0.5f))
                line(page.text, 1f, BookInk)
                if (page.trivia.isNotEmpty()) {
                    Box(Modifier.padding(vertical = fs * 0.75f).fillMaxWidth().height(1.dp).background(BookGold.copy(alpha = 0.55f)))
                    line("Did you know?", 1f, BookTitle, FontWeight.Bold)
                    line(page.trivia, 1f, BookInk)
                }
            }
        }
        Text("Tap to close", Modifier.align(Alignment.BottomEnd).padding(end = w * 0.14f, bottom = h * 0.085f)
            .graphicsLayer { alpha = 0.85f * part(draw.value, 3700, BOOK_MS) },
            color = BookGold, fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic, fontSize = size(0.8f))
    }
}

/**
 * The paper over the whole screen. It is painted 16:9: on a longer or squarer screen its corners keep their shape and only
 * the plain paper between them stretches, so the moons stay round and no edge is cut.
 */
private fun DrawScope.paper(img: ImageBitmap) {
    val w = size.width.toInt() + 1; val h = size.height.toInt() + 1
    val k = min(w / img.width.toFloat(), h / img.height.toFloat())
    fun cuts(len: Int, corner: Int) = intArrayOf(0, corner, len - corner, len)
    fun ends(len: Int, corner: Int) = (corner * k).toInt().let { intArrayOf(0, it, len - it, len) }
    val sx = cuts(img.width, PAPER_CORNER_X); val sy = cuts(img.height, PAPER_CORNER_Y)
    val dx = ends(w, PAPER_CORNER_X); val dy = ends(h, PAPER_CORNER_Y)
    for (i in 0..2) for (j in 0..2) drawImage(img, IntOffset(sx[i], sy[j]), IntSize(sx[i + 1] - sx[i], sy[j + 1] - sy[j]),
        IntOffset(dx[i], dy[j]), IntSize(dx[i + 1] - dx[i], dy[j + 1] - dy[j]), filterQuality = FilterQuality.Medium)
}

/** The atlas's graduated circle: two rings, a mark every 3 degrees, and a faint net inside. [a] draws the marks around it. */
private fun DrawScope.dial(c: Offset, r: Float, a: Float) {
    val thin = 0.7.dp.toPx()
    fun ray(deg: Float, from: Float, to: Float, w: Float, al: Float) {
        val x = Math.toRadians(deg - 90.0); val d = Offset(cos(x).toFloat(), sin(x).toFloat())
        drawLine(BookGold.copy(alpha = al), c + d * (r * from), c + d * (r * to), w)
    }
    drawCircle(BookGold.copy(alpha = 0.95f * a), r, c, style = Stroke(1.4.dp.toPx()))
    drawCircle(BookGold.copy(alpha = 0.9f * a), r * 0.956f, c, style = Stroke(thin))
    val shown = (120 * a).toInt()
    for (i in 0 until min(120, shown)) if (i % 6 == 0) ray(i * 3f, 0.956f, 1f, 1.4.dp.toPx(), 0.95f) else ray(i * 3f, 0.978f, 1f, thin, 0.9f)
    for (q in listOf(0.32f, 0.64f)) drawCircle(BookGold.copy(alpha = 0.26f * a), r * q, c, style = Stroke(thin))
    for (i in 0 until 12) ray(i * 30f, 0f, 0.956f, thin, 0.18f * a)
}
