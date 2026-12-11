package com.littlewitch.gogo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Gogo's voice inside the Grimoire: turquoise-edged bubbles (mock-up approved 2026-12-09). */
private val SayEdge = Color(0xFF9FD3CB)
private val SayLast = Color(0xFF1F8F86)
private val Amber = Color(0xFFD98E2B)
private val Lnum = TextStyle(fontFeatureSettings = "lnum")

/** One line in the Story list. */
sealed class StoryNode(val key: String, val label: String) {
    object Card : StoryNode("card", Chapter.TITLE)
    object Journal : StoryNode("journal", "Journal")
    class Page(val d: Discovery) : StoryNode(d.id, d.title)
    class Person(val p: Chapter.Person, label: String) : StoryNode(p.id, label)
    object Questions : StoryNode("questions", "Open questions")
    object Dreams : StoryNode("dreams", "Dreams")
    class Place(val loc: Location, val open: Boolean) : StoryNode("place${loc.id}", if (open) loc.name else "???")
}

/** The Location each beat happened in, for "What Gogo said here" on the place pages. */
private val BEAT_LOC = mapOf(
    "1" to 9, "2" to 9, "3" to 9, "4" to 9, "7" to 9, "7b" to 9, "13" to 9, "14t" to 9,
    "5" to 8, "6" to 8, "11" to 8, "9b" to 8, "t1" to 8,
    "8" to 11, "9s" to 11, "9" to 11, "12" to 11,
    "10" to 14,
)
/** Which beat makes each page of the Chapter available. */
private val PAGE_BEAT = mapOf(Chapter.PAGE_MENDING.id to "2", Chapter.PAGE_CARVING.id to "10", Chapter.PAGE_TEA.id to "13")
private val PLACE_BEAT = mapOf(9 to "1", 8 to "5", 11 to "8", 14 to "10")

/** The Story section of the Grimoire: chapter goals, Journal, pages, people, questions, dreams and places. */
@Composable
fun StoryBook(startKey: String?, storyNew: Set<String>, onReplay: (String) -> Unit, tick: Int, onGive: () -> Unit,
              onSeen: (Set<String>) -> Unit = {}) {
    val ctx = LocalContext.current
    val tier = remember(tick) { Chapter.tier(ctx) }
    fun d(id: String) = Chapter.done(ctx, id)
    val nodes = remember(tick) {
        buildList {
            add(StoryNode.Card)
            if (d("1")) add(StoryNode.Journal)
            Chapter.PAGES.filter { d(PAGE_BEAT.getValue(it.id)) }.forEach { add(StoryNode.Page(it)) }
            if (d("3")) Chapter.PEOPLE.forEach { p ->
                val n = Chapter.fragmentsOf(ctx, p)
                if (n > 0) add(StoryNode.Person(p, if (n >= 5) p.title else "Someone remembered"))
            }
            if (Chapter.questions(ctx).isNotEmpty()) add(StoryNode.Questions)
            if (d("14")) add(StoryNode.Dreams)
            if (d("1")) listOf(Atlas.HOME, Atlas.FOREST, Atlas.SOUTH, Atlas.MOUNTAIN).forEach {
                add(StoryNode.Place(it, d(PLACE_BEAT.getValue(it.id))))
            }
        }
    }
    var sel by remember { mutableStateOf(nodes.firstOrNull { it.key == startKey } ?: if (d("1")) StoryNode.Journal else StoryNode.Card) }
    /** The "new" keys behind each entry's dot: beats for the Journal, "page:id" for a page, fragments for a person. */
    fun newKeys(n: StoryNode): Set<String> = when (n) {
        is StoryNode.Journal -> storyNew.filter { !it.startsWith("frag") && !it.startsWith("page:") }.toSet()
        is StoryNode.Page -> storyNew.filter { it == "page:${n.d.id}" }.toSet()
        is StoryNode.Person -> storyNew.filter { it.startsWith("frag") && (it.removePrefix("frag").toIntOrNull() ?: 0).let { f -> if (n.p == Chapter.TOMO) f <= 5 else f > 5 } }.toSet()
        else -> emptySet()
    }
    fun isNew(n: StoryNode) = newKeys(n).isNotEmpty()
    // An entry's dot clears as soon as it is opened (Raphael, 2026-12-09).
    LaunchedEffect(sel.key, storyNew) { newKeys(sel).takeIf { it.isNotEmpty() }?.let(onSeen) }
    Row(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.width(200.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            items(nodes, key = { it.key }) { n ->
                val on = n.key == sel.key
                val locked = n is StoryNode.Place && !n.open
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .background(if (on) Parch.Ink.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable(enabled = !locked) { sel = n }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val group = when (n) { is StoryNode.Place -> "· "; is StoryNode.Page -> "Page · "; else -> "" }
                    Text(group + n.label, color = if (locked) Parch.Ink.copy(alpha = 0.35f) else Parch.Ink, fontSize = 14.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                    if (isNew(n)) { Spacer(Modifier.width(6.dp)); NewDot(size = 12.dp) }
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        BarScrollColumn(Modifier.weight(1f).fillMaxHeight()) {
            when (val n = sel) {
                is StoryNode.Card -> ChapterGoals(tick, onGive)
                is StoryNode.Journal -> JournalView(tier)
                is StoryNode.Page -> {
                    Heading(n.d.title, "Chapter page")
                    n.d.text.split("\n\n").forEach { Body(it) }
                }
                is StoryNode.Person -> PersonView(n.p)
                is StoryNode.Questions -> {
                    Heading("Open questions", Chapter.TITLE)
                    Chapter.questions(ctx).forEach { (q, solved) -> QuestionCard(q, solved) }
                }
                is StoryNode.Dreams -> {
                    Heading("Dreams", null)
                    Text("Dream 1: The ground breathes.", color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Body(Chapter.DREAM_1)
                }
                is StoryNode.Place -> PlaceView(n.loc, tier, onReplay)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Heading(title: String, sub: String?) {
    Text(title, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 26.sp, style = Lnum)
    if (sub != null) Text(sub, color = Parch.Ink.copy(alpha = 0.65f), fontFamily = Cormorant, fontStyle = FontStyle.Italic, fontSize = 16.sp)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun Sub(title: String) {
    Spacer(Modifier.height(12.dp))
    Text(title, color = Parch.Title, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 20.sp)
    Box(Modifier.fillMaxWidth().height(1.dp).background(Parch.Ink.copy(alpha = 0.2f)))
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun Body(s: String, italic: Boolean = false) {
    Text(s, color = Parch.Ink, fontSize = 15.sp, lineHeight = 21.sp, style = Lnum,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal, modifier = Modifier.padding(bottom = 8.dp))
}

/** One of Gogo's lines inside the book; the last of a group gets the darker edge. */
@Composable
private fun Say(s: String, last: Boolean) {
    Text(s, color = Parch.Ink, fontSize = 14.5.sp, lineHeight = 19.sp, style = Lnum,
        modifier = Modifier.padding(start = 12.dp, bottom = 6.dp).widthIn(max = 520.dp)
            .clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFFAF0))
            .border(if (last) 2.dp else 1.5.dp, if (last) SayLast else SayEdge, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp))
}

@Composable
private fun Locked(title: String, hint: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(10.dp))
            .border(1.5.dp, Color(0xFFBBA57A), RoundedCornerShape(10.dp)).padding(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text("🔒", fontSize = 13.sp)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, color = Color(0xFF6D5A45), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(hint, color = Color(0xFF8A7558), fontSize = 13.sp)
        }
    }
}

/** The chapter card: the goal and its five parts. Also shown on its own when the chapter begins. */
@Composable
fun ChapterGoals(tick: Int, onGive: () -> Unit, here: Guide.Here? = null) {
    val ctx = LocalContext.current
    val lv = remember(tick) { Levels.research(GogoLog.researchMinutes(ctx, GogoLog.appMinutesToday(ctx))).level }
    Heading(Chapter.TITLE, Chapter.GOAL)
    // Where to go next (Raphael, 2026-12-09): the first step, set apart, before the list. The Scene Gogo is in comes
    // first when it needs healing (Raphael, 2026-12-11): it is what the player can do right now, right here.
    val next = remember(tick, lv) { Guide.next(ctx, lv) }
    if (here != null) HereStep(here) else if (next != null) NextStep(next)
    GoalList(tick, onGive)
    val steps = remember(tick, lv, here) {
        val skip = if (here != null) 0 else 1
        Guide.chapterSteps(ctx, lv).drop(skip) + Guide.afterChapter(ctx).let { a -> if (Guide.chapterSteps(ctx, lv).isEmpty()) a.drop(skip) else a }
    }
    if (steps.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Sub("Also to do")
        steps.forEach { GuideLine(it) }
    }
    val stories = remember(tick, lv) { Guide.stories(ctx, lv) }
    if (stories.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Sub("Stories waiting")
        Body("Gogo has something to say in these places. The Map marks them with a gold \"!\".", italic = true)
        stories.forEach { GuideLine(it) }
    }
    if (Chapter.complete(ctx)) {
        Spacer(Modifier.height(8.dp))
        Body(if (Chapter.done(ctx, "14t")) "Chapter 1 complete. Chapter 2: The Unnamed, coming soon. Who erased the temple's name? And what is dreaming under the mountain?"
            else "The garden is green again.", italic = true)
    }
}

@Composable
private fun NextStep(step: Guide.Step) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(10.dp)).background(Amber.copy(alpha = 0.16f))
        .border(1.5.dp, Amber, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
        Text("NEXT STEP", color = Amber, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(keyWords(step.text), color = Parch.Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, style = Lnum)
        step.how.forEach { HowLine(it) }
    }
}

/** One instruction under a goal, behind a bent arrow (Raphael, 2026-12-11: the goal, then "go there, do this"). */
@Composable
private fun HowLine(text: String, call: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(start = 6.dp, top = 2.dp)) {
        Text(if (call) "➜" else "↳", color = if (call) CallInk else Amber, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
        Text(if (call) androidx.compose.ui.text.AnnotatedString(text) else keyWords(text), color = if (call) CallInk else Parch.Ink,
            fontWeight = if (call) FontWeight.Bold else FontWeight.Normal, fontSize = 15.sp, lineHeight = 19.sp, style = Lnum, modifier = Modifier.weight(1f))
    }
}

/** The job in this Scene: the goal, how to do it, and the crystals counted out (Raphael, 2026-12-11). */
@Composable
private fun HereStep(h: Guide.Here) {
    val ctx = LocalContext.current
    val teal = Color(0xFF2C9C93)
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(10.dp)).background(teal.copy(alpha = 0.12f))
        .border(1.5.dp, teal, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 7.dp)) {
        Text("NEXT STEP · HERE", color = CallInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("${h.title} (stage ${h.stage + 1} of ${Mend.STAGES})", color = Parch.Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, style = Lnum)
        HowLine(h.why)
        HowLine("In Focus, Gogo purifies 1 red crystal into 1 turquoise crystal every ${GogoLog.PURIFY_MIN} minutes.")
        HowLine("Stage ${h.stage + 1} needs ${h.cost} turquoise crystals.")
        Spacer(Modifier.height(6.dp))
        // The counters: what is in the bag, and how much of this stage is purified.
        Row(Modifier.padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ui_ic_crystal), null, Modifier.size(24.dp), colorFilter = RedCrystal)
            Text(" ${h.red} red in the bag", color = Parch.Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp, style = Lnum)
            Spacer(Modifier.width(16.dp))
            Image(painterResource(R.drawable.ui_ic_crystal), null, Modifier.size(24.dp))
            Text(" ${minOf(h.turq, h.cost)} / ${h.cost} turquoise", color = if (h.turq >= h.cost) CallInk else Parch.Ink,
                fontWeight = FontWeight.Bold, fontSize = 15.sp, style = Lnum)
        }
        if (h.red > 0 && h.turq < h.cost) {
            val m = GogoLog.purifyMinutes(ctx).coerceIn(0, GogoLog.PURIFY_MIN)
            Spacer(Modifier.height(4.dp))
            Column(Modifier.padding(start = 28.dp)) {
                Text("Next turquoise: $m / ${GogoLog.PURIFY_MIN} min of Focus", color = Parch.Ink.copy(alpha = 0.75f), fontSize = 13.sp, style = Lnum)
                GoldBar(m / GogoLog.PURIFY_MIN.toFloat(), BarColor.TEAL, Modifier.widthIn(max = 260.dp), height = 8.dp)
            }
        }
        Spacer(Modifier.height(4.dp))
        HowLine(h.action, call = true)
    }
}

@Composable
private fun GuideLine(step: Guide.Step) {
    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text("▸", color = Amber, fontSize = 14.sp, modifier = Modifier.width(18.dp))
            Text(keyWords(step.text), color = Parch.Ink, fontWeight = if (step.how.isEmpty()) FontWeight.Normal else FontWeight.Bold,
                fontSize = 14.5.sp, lineHeight = 19.sp, style = Lnum, modifier = Modifier.weight(1f))
        }
        Column(Modifier.padding(start = 12.dp)) { step.how.forEach { HowLine(it) } }
    }
}

@Composable
fun GoalList(tick: Int, onGive: () -> Unit) {
    val ctx = LocalContext.current
    val turq = remember(tick) { GogoLog.turquoiseCrystals(ctx) }
    val given = remember(tick) { Chapter.turquoiseGiven(ctx) }
    @Composable fun Goal(done: Boolean, text: String, extra: (@Composable () -> Unit)? = null) {
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            DoneMark(done, modifier = Modifier.padding(end = 6.dp))
            Text(if (done) androidx.compose.ui.text.AnnotatedString(text) else keyWords(text), color = Parch.Ink.copy(alpha = if (done) 0.55f else 1f), fontSize = 14.sp, lineHeight = 18.sp, style = Lnum, modifier = Modifier.weight(1f))
            extra?.invoke()
        }
    }
    val complete = Chapter.complete(ctx)
    val first = Chapter.done(ctx, "2")
    Goal(first, "Purify your first red crystal")
    if (!first) {
        // The rest of the quest opens once Gogo has told the player about the garden (beat 2).
        Text("Every 10 minutes of Focus purifies one red crystal. More goals appear as the story goes on.",
            color = Parch.Ink.copy(alpha = 0.7f), fontSize = 13.5.sp, lineHeight = 18.sp, style = Lnum,
            fontStyle = FontStyle.Italic, modifier = Modifier.padding(start = 24.dp, top = 2.dp))
        return
    }
    Goal(complete || Chapter.done(ctx, "6"), "Grove Tea Seed (Lantern Grove, Mouhtsue)")
    Goal(complete || Chapter.done(ctx, "9s"), "Sky Tea Seed (Sky Garden, Fukuyamouh)")
    Goal(complete || Chapter.done(ctx, "10"), "Temple Tea Seed (Himouhji)")
    Goal(Chapter.peopleRemembered(ctx) == 2, "Remember two people (${Chapter.peopleRemembered(ctx)}/2)")
    // The turquoise goes in through the Tea Garden's Magic Circle (Mending Circle, 2026-12-09).
    Goal(given >= Chapter.TURQUOISE_GOAL, "Mend the Tea Garden with turquoise crystals ($given / ${Chapter.TURQUOISE_GOAL} set in its Magic Circle, $turq in the bag)")
    if (!complete && Chapter.goalsDone(ctx)) Body("Everything is ready. Gogo will brew the first pot as soon as she is home.", italic = true)
}

@Composable
private fun JournalView(tier: Int) {
    val ctx = LocalContext.current
    Heading("Journal", Chapter.TITLE)
    val written = Chapter.JOURNAL_ORDER.filter { Chapter.done(ctx, it) && Chapter.beatTier(it) <= tier }
    written.forEach { id ->
        val e = StoryText.beat(ctx, id) ?: return@forEach
        Sub(e.title)
        e.body.forEachIndexed { i, p ->
            when (p) {
                is StoryText.Para.Text -> Body(p.s)
                is StoryText.Para.Say -> Say(p.s, last = e.body.getOrNull(i + 1) !is StoryText.Para.Say)
            }
        }
    }
    // What comes next: the teaser of each written entry whose next entry isn't written yet.
    val teasers = written.mapNotNull { id ->
        val i = Chapter.JOURNAL_ORDER.indexOf(id)
        val next = Chapter.JOURNAL_ORDER.drop(i + 1).firstOrNull { it != "9b" || tier >= 1 } ?: return@mapNotNull null
        if (Chapter.done(ctx, next) || Chapter.beatTier(next) > tier) null else StoryText.beat(ctx, id)?.teaser
    }.distinct()
    teasers.forEach { t ->
        val parts = t.split(". ", limit = 2)
        Locked("Next entry: ${parts[0]}", parts.getOrNull(1) ?: "")
    }
}

@Composable
private fun PersonView(p: Chapter.Person) {
    val ctx = LocalContext.current
    val n = Chapter.fragmentsOf(ctx, p)
    Heading(if (n >= 5) p.title else "Someone remembered", "Remembered")
    Body("People Gogo has pieced back together from purified crystals. She can't wake them yet. She can keep them from being forgotten.", italic = true)
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(5) { i -> Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (i < n) Amber else Color(0xFFDCC8A0))) }
    }
    if (n < 5) Text("${p.hint} $n of 5 fragments.", color = Parch.Ink.copy(alpha = 0.7f), fontSize = 14.sp)
    Spacer(Modifier.height(6.dp))
    p.fragments.forEachIndexed { i, f ->
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text("${i + 1}", color = Amber, fontFamily = Cormorant, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                textAlign = TextAlign.End, modifier = Modifier.width(24.dp))
            Spacer(Modifier.width(8.dp))
            if (i < n) Text(f, color = Parch.Ink, fontSize = 14.5.sp, lineHeight = 20.sp)
            else Text(if (i == n) "Still inside a red crystal somewhere. Purify more to free it." else "Still inside a red crystal somewhere.",
                color = Color(0xFFA8957A), fontSize = 14.sp, fontStyle = FontStyle.Italic)
        }
    }
    if (n >= 5) {
        Text(p.card, color = Parch.Ink, fontFamily = Cormorant, fontStyle = FontStyle.Italic, fontSize = 17.sp, lineHeight = 23.sp,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFF8EED7))
                .border(1.dp, Color(0xFFD9C290), RoundedCornerShape(10.dp)).padding(12.dp))
    }
}

@Composable
private fun QuestionCard(q: Chapter.Question, solved: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
            .background(Color(0xFFEEF4EC)).padding(start = 0.dp)
    ) {
        Row {
            Box(Modifier.width(3.dp).height(1.dp))
            Column(Modifier.padding(10.dp)) {
                if (solved) {
                    Text(q.solved ?: "", color = Parch.Ink, fontSize = 14.sp, lineHeight = 19.sp)
                    Text(q.text, color = Parch.Ink.copy(alpha = 0.5f), fontSize = 12.sp, fontStyle = FontStyle.Italic)
                } else Text(q.text, color = Parch.Ink, fontSize = 14.sp, lineHeight = 19.sp)
            }
        }
    }
}

/** Is a place-page layer open? Its unlock line comes from the story file. */
private fun layerOpen(ctx: android.content.Context, loc: Location, layer: StoryText.Layer): Boolean {
    val u = layer.unlock?.lowercase() ?: return true
    return when {
        "first open" in u -> Chapter.started(ctx)
        "first arrival" in u -> Chapter.done(ctx, PLACE_BEAT.getValue(loc.id))
        "tomo is remembered" in u -> Chapter.done(ctx, "11")
        "kaede is remembered" in u -> Chapter.done(ctx, "12")
        "grand library" in u -> Chapter.done(ctx, "9b")
        "ground breathes" in u -> Chapter.done(ctx, "14")
        "tea for two" in u -> Chapter.done(ctx, "13")
        "grove after dark" in u -> Chapter.flag(ctx, "night_${Places.GROVE.id}")
        "after dark" in u -> Chapter.flag(ctx, "night${loc.id}")
        else -> false
    }
}

@Composable
private fun PlaceView(loc: Location, tier: Int, onReplay: (String) -> Unit) {
    val ctx = LocalContext.current
    val page = remember(loc) { StoryText.place(ctx, loc.name) }
    val hero = loc.scenes.firstOrNull()
    val thumb by produceState<ImageBitmap?>(null, hero) { value = hero?.let { withContext(Dispatchers.IO) { loadThumb(ctx, it.asset) } } }
    Box(Modifier.fillMaxWidth().aspectRatio(4.2f).clip(RoundedCornerShape(8.dp))) {
        thumb?.let { Image(it, loc.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x66F1E4C6)))))
    }
    Spacer(Modifier.height(6.dp))
    Heading(loc.name, page?.subtitle)
    page?.layers?.forEach { layer ->
        val open = layerOpen(ctx, loc, layer) && layer.tier <= tier
        when {
            open -> {
                if (layer.title != "Before" && layer.title != "One more paragraph") Sub(layer.title)
                layer.body.split("\n\n").forEach { Body(it) }
            }
            layer.tier > tier -> {} // Tier 1 layers stay hidden until the chapter's reveal.
            else -> Locked(layer.title, (layer.unlock ?: "").removePrefix("locked until: ").replaceFirstChar { it.uppercase() } + ".")
        }
    }
    // What Gogo said here: each beat that happened at this Location, with a Replay button.
    val said = Chapter.JOURNAL_ORDER.flatMap { if (it == "7") listOf("7", "7b") else if (it == "9") listOf("9s", "9") else if (it == "14") listOf("14t") else listOf(it) }
        .filter { BEAT_LOC[it] == loc.id && Chapter.done(ctx, it) && Chapter.beatTier(it) <= tier }
    if (said.isNotEmpty()) {
        Sub("What Gogo said here")
        said.forEach { id ->
            val groups = Chapter.linesOf(id)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(StoryText.beat(ctx, when (id) { "9s" -> "9"; "7b" -> "7"; "14t" -> "14"; else -> id })?.title ?: "",
                    color = Parch.Ink.copy(alpha = 0.65f), fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                Text("Replay", color = SayLast, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onReplay(id) }.padding(6.dp))
            }
            groups.forEach { g -> g.forEachIndexed { i, s -> Say(s, i == g.lastIndex) } }
        }
    }
    Chapter.PEOPLE.filter { it.loc == loc.id && Chapter.fragmentsOf(ctx, it) > 0 }.forEach { p ->
        Sub("Remembered")
        val n = Chapter.fragmentsOf(ctx, p)
        Text(if (n >= 5) p.title else "${p.hint} $n of 5 fragments.", color = Parch.Ink, fontSize = 15.sp, fontWeight = if (n >= 5) FontWeight.Bold else FontWeight.Normal)
        if (n >= 5) Body(p.card, italic = true)
    }
    val qs = Chapter.questions(ctx).filter { it.first.loc == loc.id }
    if (qs.isNotEmpty()) {
        Sub("Open questions")
        qs.forEach { (q, solved) -> QuestionCard(q, solved) }
    }
}
