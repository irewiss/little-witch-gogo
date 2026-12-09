package com.littlewitch.gogo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Chapter 1: Tea for Two (game plan v5, 2026-12-09). The story's beats, what fires them, and what they give.
 * Gogo's lines come from the plan; narration, Journal and place pages from assets/story/ch1.txt ([StoryText]).
 * Everything is kept on the phone in prefs "gogo_story".
 */
object Chapter {
    const val TITLE = "Chapter 1: Tea for Two"
    const val GOAL = "Bring the old tea garden back to life."
    const val TURQUOISE_GOAL = 10
    const val FRAGMENTS = 10
    private const val FRAGMENTS_PER_DAY = 2
    /** Two beats never fire closer than this, so old players catch up one beat at a time. */
    private const val BEAT_GAP_MS = 2 * 60_000L

    // ---- the people Gogo remembers, 5 fragments each (Tomo first, then Kaede)
    data class Person(val id: String, val name: String, val title: String, val loc: Int, val hint: String,
                      val fragments: List<String>, val card: String)
    val TOMO = Person("tomo", "Tomo", "Tomo, the lantern keeper", 8, "Someone who kept the lanterns.", listOf(
        "Hands that smell of wax and pine. A ladder against a tree, one rung mended with string.",
        "Counting lanterns at dusk. Forty-one. Always forty-one, even the winter the storm took a branch.",
        "A child asks why the lamps burn for nobody. He says: they burn for whoever comes back late.",
        "He sings to the trees while he works. Badly. The trees don't seem to mind.",
        "His last evening: he lit every lantern, sat on the bench, and held a red stone up to the light. It was so warm.",
    ), "Forty-one lanterns, one ladder, terrible singing. He lit the Lantern Grove every evening for thirty years. It still burns, because he built it to.")
    val KAEDE = Person("kaede", "Kaede", "Kaede, the crystal trader", 11, "Someone who travelled the coast road.", listOf(
        "A wagon painted yellow, a pony called Biscuit, and a road along the sea she never once looked at.",
        "Her first red stone, bought with a month of wages. She sleeps with it under her pillow. Her dreams get louder.",
        "A man in a grey coat pours a heap of gold on her counter for her whole wagon. She takes it. She tells herself it's for the children, and it is.",
        "She holds a shard to the light and thinks: this one hums like it's hungry. She sells it anyway.",
        "The caravans stop all at once on the coast road, every wagon turned the same way. She doesn't remember turning hers.",
    ), "A yellow wagon, a pony called Biscuit, two children waiting at home. For twelve years she came to Kamouhnarimon every second week and kept her word, until the day somebody offered her more gold than anyone could refuse.")
    val PEOPLE = listOf(TOMO, KAEDE)

    // ---- open questions
    data class Question(val id: String, val text: String, val loc: Int, val opensOn: String,
                        val solvedOn: String? = null, val solved: String? = null)
    val QUESTIONS = listOf(
        Question("cave", "The Glowing Cave gets a little brighter each night. The mushrooms swear it isn't them.", 9, "4"),
        Question("lanterns", "Forty-one lanterns burn in the Lantern Grove every night. Nobody lights them. A few are flickering.", 8, "5",
            "6", "Solved: the lanterns run on an old keeper's spell, fed by the trees. Gogo topped it up. They'll burn for years."),
        Question("robe", "Who was the man in the dark green robe who pulled Gogo out of the river?", 9, "7b"),
        Question("caravans", "Every wagon on the coast road stopped facing north-east, as if the ponies had heard something.", 11, "8",
            "9", "Solved: the caravans faced the far north-east, where the old star map marks a single red point: Endless."),
        Question("northeast", "What is in the far north-east, and why did everyone turn towards it?", 11, "9"),
        Question("temple", "Who erased the temple's name, and why did they spare the carving?", 14, "10"),
        Question("library", "What did Amasu find in the Great Library?", 8, "9b"),
    )

    // ---- pages written into the Grimoire (shown as discoveries of kind STORY)
    val PAGE_MENDING = Discovery("chMending", DKind.STORY, "Mending",
        "Red crystals hold on: to the light, to the warmth of a hand, to whoever touched them last. Tonight I watched one let go.\n\n" +
            "My eye didn't break its grip. It eased it, slowly, the way you work a knot loose with a fingernail when you can't bear to cut the string. When it was over, the stone was turquoise, quiet, and nothing more than a stone.\n\n" +
            "Long before any of this, my teacher used to tell me that emeralds are the stones of menders: that they find the place where a thing went wrong, and gently put it back. He was talking about the emerald he kept in a drawer for my necklace, the one I was supposed to wear when I became a real witch. I never got to wear it. It ended up in my eye.\n\n" +
            "So the mending he described is what my eye can do. I think I'm only now beginning to understand what he was trying to give me.")
    val PAGE_CARVING = Discovery("chCarving", DKind.STORY, "The green-eyed carving",
        "On the back wall: people on one side, a great sleeping shape on the other, and between them a small figure with one green eye. Someone scratched the names off everything else in this temple. They left this. Gogo stood in front of it for a long time.")
    val PAGE_TEA = Discovery("chTea", DKind.STORY, "Tea for Two",
        "The garden is green again: three cuttings, ten turquoise crystals worked into the ash, and a great deal of watering, done with my eyes closed. The first pot was too sweet. Amasu would have hated it. I brought him a cup anyway, and told him about you.")
    val PAGES = listOf(PAGE_MENDING, PAGE_CARVING, PAGE_TEA)
    fun page(id: String): Discovery? = PAGES.firstOrNull { it.id == id }

    const val DREAM_1 = "Gogo dreamed the ground was breathing. Far below, something opened one green eye, looked at her, and went back to sleep."

    // ---- Gogo's lines for each beat (plan v5). Each inner list is one group of bubbles.
    private val LINES: Map<String, List<List<String>>> = mapOf(
        // The first meeting (Raphael, 2026-12-09: more emotional, never cringe; she is set on mending the world and thinks you can help).
        "1" to listOf(listOf(
            "Hello? Is someone there?",
            "You are. You can hear me. And I can see you, through my eye.",
            "I'm sorry. Give me a moment. I've called out every night for a very long time, and nobody ever answered. I stopped counting the days, because the number was getting too big.",
        ), listOf(
            "My name is Gogo. I'm a witch. A clumsy one, and the only one left in Kamouhnarimon. The red crystals took everyone else.",
            "I'm going to find out why the red crystal began to grow, and then I'm going to undo what it did to this village and to everyone in it. I decided that on my first night alone here, and I haven't changed my mind since.",
            "I can't do it by myself. I've tried. But you can see me and hear me, and that is more help than I've had in a long time. Will you help me?",
        ), listOf(
            "Thank you. I'm going to make tea for two. You don't have to drink yours.",
            "Let's start right here. There's a red crystal somewhere in this room. I can feel it humming. Press Explore, and I'll find it.",
        )),
        // The first Trail, 30 seconds after setting off (Raphael, 2026-12-09).
        "t1" to listOf(listOf(
            "We're going to Mouhtsue. It's a forest town, two valleys from here.",
            "Red crystal grows thick along this road. It follows the old ley lines. We should find some on the way, and every crystal we find is one more we can purify.",
        ), listOf(
            "In the middle of Mouhtsue there's an old temple, overgrown now. The forest people kept their records there: births, harvests, storms, everything. If anyone wrote down what happened in the year the red crystal began to grow, it will be in that temple.",
            "That's where we start looking for answers.",
            "And if there's a river on the way, tell me before I step in it. Please.",
        )),
        "2" to listOf(listOf(
            "Look. It stopped humming.",
            "All this time it was holding on to something, and now it has let go, and it's just a pretty stone. I didn't know a stone could look relieved.",
        ), listOf(
            "Can I tell you what I miss? Real tea. Leaves I picked myself, from bushes I watered myself, badly, with my eyes shut.",
            "There was a garden behind the Observatory. It's under a foot of ash now. But the bushes are still in there somewhere, I'm sure of it. Tea is stubborn. So am I.",
            "I'd like to bring it back. Will you help me?",
        )),
        "3" to listOf(listOf(
            "Oh. There was someone in that crystal.",
            "Only a little of them. A smell of wax, a pair of hands. Like a coat left behind on a chair, still holding the shape of whoever wore it.",
            "I'll keep it safe. If I find enough pieces, maybe I'll find out who they were. And then they won't be lost any more. Not completely.",
        )),
        "4" to listOf(listOf(
            "Is it me, or is the cave brighter tonight than it was last night?",
            "And last night was brighter than the night before. I keep telling myself it's the mushrooms. The mushrooms keep looking innocent.",
            "I'm writing it down. The things that change slowly are the ones worth watching.",
        )),
        "5" to listOf(listOf(
            "The lanterns are lit.",
            "Every one of them, all through the forest, and there's nobody left to light them. Nobody to walk beneath them, either. They just burn, night after night, over an empty path.",
            "Somebody must have loved this place very much, to make it keep going without them.",
        )),
        "6" to listOf(listOf(
            "Look at the biggest tree. Right underneath it, where the lantern light falls warmest, someone planted a tea bush.",
            "Whoever looked after these lanterns looked after this too. Of course they did. You don't keep a light burning for thirty years without wanting a cup of something while you do it.",
            "I'm taking one cutting. Just one, and politely. I'll tell the tree it's going somewhere it will be loved.",
        )),
        "7" to listOf(listOf(
            "Did you see that? He jumped into the puddle. On purpose. With his whole body.",
            "Then he came out again, perfectly fine, shook himself, and looked at me as if I were the strange one.",
            "I've decided he's my water scout. Wherever there's water, he goes first and tells me if it's safe. I'll take care of everything else.",
        )),
        "7b" to listOf(listOf(
            "I should tell you something, before you think I'm afraid of all water. I'm not. It's cold water I'm afraid of: rivers, ponds, puddles, the sea, and rain when it gets inside my collar.",
            "Hot water is a completely different thing. Hot water comes in a teacup, or in a bath with a towel warming by the fire, and I have never said one bad word about it.",
            "When I was six, I fell into the river in spring, when it was full of melted snow. I still remember how cold it was. It squeezed all the air out of me, so I couldn't even scream.",
            "Someone jumped in and pulled me out. A man in a dark green robe. He made sure I was warm, and then he left before anyone could ask his name. I never found out who he was.",
        )),
        "8" to listOf(listOf(
            "All the caravans are parked facing the same way.",
            "Nobody parks like that. People stop where there's shade, or near the well, or wherever the pony gave up. These all turned, every single one, and stopped.",
            "Like a field of sunflowers. Except there's no sun where they're looking.",
        )),
        "9s" to listOf(listOf(
            "Tea grows up here. On a floating island. In the sky.",
            "This must be the furthest tea in the world from any lake, river, pond or puddle. I think I've found the most perfect place there is.",
        )),
        "9" to listOf(listOf(
            "I found where they were all facing. It's on the old star map, painted on the ceiling.",
            "Far to the north-east, past the edge of every map I own, someone painted one small red mark, and next to it, one word: Endless.",
            "I don't know what's there. I don't know why the caravans turned towards it at the very end, all of them together. But now I know which way to look.",
        )),
        "10" to listOf(listOf(
            "Someone took a chisel to the temple's name.",
            "Whoever did it was calm about it. Look how neat it is. Every letter, one by one, taken away so carefully that you can still see the shape of the stone where the words used to be.",
            "Somebody wanted this place forgotten, and they took their time making sure.",
        ), listOf(
            "There's a tea bush in the courtyard. It's older than the village, older than the Observatory, maybe as old as the name somebody chiselled away.",
            "Its leaves are exactly the same shape as the ones from our garden at home. I think ours came from here, a very long time ago. Someone carried a cutting down the mountain, the way I'm about to carry one back.",
        )),
        "9b" to listOf(listOf(
            "Amasu came here once. He walked ten days along the coast road, in the middle of the night, to read these books.",
            "He was looking for the answer to a question I helped him ask: where does red crystal get its power from? He never told me what he found here.",
            "I'm going to read every book on these shelves until I find it myself. It might take a while. I've brought tea.",
        )),
        "11" to listOf(listOf(
            "Tomo. His name was Tomo.",
            "I'm going to say it out loud, so the forest can hear it. The forest has been waiting for him every evening since he stopped coming, and it deserves to know.",
            "Tomo, your lanterns are still burning. I made sure.",
        )),
        "12" to listOf(listOf(
            "Kaede. I knew her, you know.",
            "She sold my parents the stone they gave me for my apprentice ceremony. And once, in front of the whole village, she had to choose between keeping her word to me and more gold than she had ever seen.",
            "She chose the gold, for her children, and she said sorry to me with tears in her eyes. I was angry for about a day. I forgave her a long time ago.",
            "Her pony is fine, by the way. Biscuit. I found him in a field by the coast road, very round and very happy. Somebody should tell her. I suppose that somebody is me.",
        )),
        "13" to listOf(listOf(
            "His name is Amasu. He was my teacher.",
            "He taught me how to read the little lines of magic inside a crystal, how to listen to old spells, and how to tell when a book is lying. He tried to teach me tidiness too. That one never took.",
            "He's still in the Observatory, standing where he was when the crystal took him. I brought him a cup of the first tea from the garden. I know he can't drink it. I wanted him to have it anyway.",
            "Thank you for staying with me through all of this. Same time tomorrow? I'll make it less sweet. Probably.",
        )),
        "14t" to listOf(listOf(
            "I had the strangest dream last night.",
            "The ground was breathing, slowly, the way a house breathes in winter. And somewhere very far down, something opened one green eye and looked at me. I wasn't afraid. I don't know why I wasn't afraid.",
            "Then it closed its eye and went back to sleep. And when I woke up... come and look at the map.",
        )),
    )
    private const val TOMO_LANTERNS = "Wait. I know these lanterns. I saw them in one of the memories: the ladder, the hands that smelled of wax. They were his."

    /** The order of the Journal (9b sits between 9 and 10 once written). */
    val JOURNAL_ORDER = listOf("1", "2", "t1", "3", "4", "5", "6", "7", "8", "9", "9b", "10", "11", "12", "13", "14")
    /** Spoiler tier of each Journal entry. */
    fun beatTier(id: String) = if (id in setOf("13", "14", "14t", "9b")) 1 else 0
    /** Gogo's bubbles for a beat (for replays in the Grimoire). */
    fun linesOf(id: String): List<List<String>> = LINES[id].orEmpty()

    /** Everything the story has written so far, for the Grimoire's "new" dots: beats, and "frag1".."frag10". */
    fun storyKeys(ctx: Context): Set<String> = doneSet(ctx) + (1..fragments(ctx)).map { "frag$it" } +
        PAGE_BEATS.filter { done(ctx, it.value) }.keys.map { "page:$it" }
    /** The beat that writes each story page. */
    val PAGE_BEATS: Map<String, String> by lazy { mapOf(PAGE_MENDING.id to "2", PAGE_CARVING.id to "10", PAGE_TEA.id to "13") }

    // ---- state
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_story", Context.MODE_PRIVATE)
    private fun doneSet(ctx: Context): Set<String> = prefs(ctx).getStringSet("done", emptySet()) ?: emptySet()
    fun done(ctx: Context, id: String) = id in doneSet(ctx)
    private fun mark(ctx: Context, vararg ids: String) {
        val p = prefs(ctx)
        val s = doneSet(ctx) + ids
        val times = JSONObject(p.getString("times", "{}")!!)
        ids.forEach { if (!times.has(it)) times.put(it, System.currentTimeMillis()) }
        p.edit().putStringSet("done", s).putString("times", times.toString()).putLong("lastBeat", System.currentTimeMillis()).apply()
    }
    fun doneAt(ctx: Context, id: String): Long = JSONObject(prefs(ctx).getString("times", "{}")!!).optLong(id, 0)
    /** 0 from the start, 1 once the chapter's reveal (beat 13) has played. */
    fun tier(ctx: Context): Int = if (done(ctx, "13")) 1 else 0
    fun started(ctx: Context) = done(ctx, "1")
    fun complete(ctx: Context) = done(ctx, "13")

    fun purified(ctx: Context): Int = prefs(ctx).getInt("purified", 0)
    fun fragments(ctx: Context): Int = prefs(ctx).getInt("frags", 0)
    fun fragmentsOf(ctx: Context, who: Person): Int = (fragments(ctx) - if (who == TOMO) 0 else 5).coerceIn(0, 5)
    fun turquoiseGiven(ctx: Context): Int = prefs(ctx).getInt("turqGiven", 0)
    fun cuttings(ctx: Context): Int = listOf("6", "9s", "10").count { done(ctx, it) }
    fun peopleRemembered(ctx: Context): Int = PEOPLE.count { fragmentsOf(ctx, it) >= 5 }
    fun goalsDone(ctx: Context) = cuttings(ctx) == 3 && peopleRemembered(ctx) == 2 && turquoiseGiven(ctx) >= TURQUOISE_GOAL

    /** How green the Tea Garden is, 0 (ash) to 1 (restored, after beat 13). */
    fun gardenProgress(ctx: Context): Float {
        if (complete(ctx)) return 1f
        if (!done(ctx, "2")) return 0f
        val parts = cuttings(ctx) / 3f + fragments(ctx) / FRAGMENTS.toFloat() + turquoiseGiven(ctx) / TURQUOISE_GOAL.toFloat()
        return 0.85f * parts / 3f
    }

    fun flag(ctx: Context, f: String) = prefs(ctx).getBoolean("f_$f", false)
    private fun setFlag(ctx: Context, f: String) { if (!flag(ctx, f)) prefs(ctx).edit().putBoolean("f_$f", true).apply() }

    /** The Tea Garden's Mending Circle stages (Mend) record the turquoise given here. */
    fun setTurquoiseGiven(ctx: Context, n: Int) = prefs(ctx).edit().putInt("turqGiven", n.coerceIn(0, TURQUOISE_GOAL)).apply()

    /** "Give to the garden": 10 turquoise crystals from the purse. */
    @Synchronized
    fun giveTurquoise(ctx: Context): Boolean {
        if (!done(ctx, "2") || turquoiseGiven(ctx) >= TURQUOISE_GOAL) return false
        if (!GogoLog.spendTurquoise(ctx, TURQUOISE_GOAL)) return false
        prefs(ctx).edit().putInt("turqGiven", TURQUOISE_GOAL).apply()
        GogoLog.log(ctx, LogEntry(System.currentTimeMillis(), Kind.CHEST, "10 turquoise crystals",
            "Gogo worked ten turquoise crystals into the ash of the old tea garden. The ground felt warmer under her hands."))
        return true
    }

    /**
     * Red crystals purified (by research or a potion): every second one frees the next memory fragment,
     * at most 2 a day. Returns the log lines to add.
     */
    // Not locked on Chapter: it runs inside GogoLog's lock (sync, purifyNow), and Chapter.check takes GogoLog's lock after its own.
    fun onPurified(ctx: Context, n: Int, now: Long = System.currentTimeMillis()): List<LogEntry> {
        if (n <= 0) return emptyList()
        val p = prefs(ctx)
        var total = p.getInt("purified", 0)
        var frags = p.getInt("frags", 0)
        val today = dayKey(now)
        var givenToday = if (p.getString("fragDay", null) == today) p.getInt("fragToday", 0) else 0
        val out = ArrayList<LogEntry>()
        repeat(n) {
            total++
            if (total % 2 == 0 && frags < FRAGMENTS && givenToday < FRAGMENTS_PER_DAY && started(ctx)) {
                val who = if (frags < 5) TOMO else KAEDE
                val text = who.fragments[frags % 5]
                frags++; givenToday++
                out += LogEntry(now, Kind.CHEST, "Memory fragment ${(frags - 1) % 5 + 1} of 5",
                    "A memory came loose from the purified crystal. \"$text\"")
            }
        }
        p.edit().putInt("purified", total).putInt("frags", frags).putString("fragDay", today).putInt("fragToday", givenToday).apply()
        return out
    }

    // ---- what is going on around Gogo, for the beat checks
    data class Now(
        val place: Place,
        val tod: TimeOfDay,
        val researchLv: Int,
        val pouicHere: Boolean,
        val charging: Boolean,
        /** A puddle jump with Pouic, a bath, anything with water since the last check. */
        val water: Boolean = false,
        /** True on the check right after the app was opened. */
        val opened: Boolean = false,
        /** Seconds since she set off on the Trail she is on (0 when not on a Trail). */
        val trailSecs: Long = 0,
    )

    /** One beat that just fired: the UI plays its narration and bubbles, and shows any page or card. */
    data class Fired(
        val id: String,
        val narration: List<String>,
        val groups: List<List<String>>,
        val page: Discovery? = null,
        /** "New quest" or "Quest updated": a tag on the main screen that opens the quest. */
        val quest: String? = null,
        val brew: Boolean = false,
        val mapCrack: Boolean = false,
    )

    /** Notes places after dark (for the place pages), then fires the next beat whose time has come, if any. */
    @Synchronized
    fun check(ctx: Context, n: Now): Fired? {
        val loc = Atlas.locationOf(n.place)
        if (n.tod == TimeOfDay.NIGHT && n.place != Places.TRAIL) {
            loc?.let { setFlag(ctx, "night${it.id}") }
            setFlag(ctx, "night_${n.place.id}")
        }
        val p = prefs(ctx)
        val now = System.currentTimeMillis()
        // Players who started before the quest tag existed (build 66) get it once, if the quest has not opened yet.
        if (done(ctx, "1") && !flag(ctx, "questGiven")) {
            setFlag(ctx, "questGiven")
            if (!done(ctx, "2")) setQuestNote(ctx, NEW_QUEST)
        }
        // The tutorial's two beats play at once, whatever the gap: the first purification, then the first Trail.
        if (done(ctx, "1") && !done(ctx, "2") && purified(ctx) >= 1) { mark(ctx, "2"); return fire(ctx, "2", page = PAGE_MENDING, quest = NEW_QUEST) }
        if (!done(ctx, "t1") && done(ctx, "2") && n.place == Places.TRAIL && n.trailSecs >= 30 && !Atlas.isOpen(ctx, Atlas.FOREST)) { mark(ctx, "t1"); return fire(ctx, "t1") }
        if (done(ctx, "1") && now - p.getLong("lastBeat", 0) < BEAT_GAP_MS) return null
        fun d(id: String) = done(ctx, id)
        val inLoc = { id: Int -> loc?.id == id && n.place != Places.TRAIL }

        if (!d("1")) {
            mark(ctx, "1")
            GogoLog.log(ctx, LogEntry(now, Kind.HELLO, "Someone answered", "After months of calling every night, Gogo's spell reached someone: you. She made tea for two."))
            setFlag(ctx, "questGiven")
            // The first quest is the tutorial's: open every Scene of Kamouhnarimon. Tea for Two starts at beat 2.
            return fire(ctx, "1", quest = NEW_QUEST)
        }
        if (!d("3") && d("2") && fragments(ctx) >= 1) { mark(ctx, "3"); return fire(ctx, "3") }
        // Remembered: the names come back.
        if (!d("11") && d("3") && fragments(ctx) >= 5) { mark(ctx, "11"); return fire(ctx, "11", quest = UPDATED) }
        if (!d("12") && d("11") && fragments(ctx) >= 10) { mark(ctx, "12"); return fire(ctx, "12", quest = UPDATED) }
        if (!d("4") && n.place == Places.CAVE && n.tod != TimeOfDay.DAY) { mark(ctx, "4"); return fire(ctx, "4") }
        if (!d("5") && inLoc(Atlas.FOREST.id)) {
            mark(ctx, "5")
            val extra = if (fragments(ctx) >= 1) listOf(listOf(TOMO_LANTERNS)) else emptyList()
            return fire(ctx, "5", more = extra)
        }
        if (!d("6") && d("5") && n.place == Places.GROVE && n.researchLv >= 5) {
            mark(ctx, "6")
            Discoveries.learn(ctx, "lanternCall")
            GogoLog.log(ctx, LogEntry(now, Kind.PHONE, "Lantern call", "Gogo whistled the Lantern call twice. Thirty-nine lanterns steadied. Two lit her hat. She calls that a success."))
            give(ctx, "cuttingGrove")
            return fire(ctx, "6", quest = UPDATED)
        }
        if (!d("7") && d("1") && n.pouicHere) { mark(ctx, "7"); return fire(ctx, "7") }
        if (!d("7b") && d("7") && (n.water || n.place == Places.SEASIDE || now - doneAt(ctx, "7") > 20 * 3_600_000L)) {
            mark(ctx, "7b"); return fire(ctx, "7b")
        }
        if (!d("8") && inLoc(Atlas.SOUTH.id)) { mark(ctx, "8"); return fire(ctx, "8") }
        if (!d("9s") && d("8") && n.place == Places.SKY) { mark(ctx, "9s"); give(ctx, "cuttingSky"); return fire(ctx, "9s", quest = UPDATED) }
        if (!d("9") && d("8") && n.place == Places.GALAXY_DOME) {
            mark(ctx, "9")
            Discoveries.learn(ctx, "lore8")
            return fire(ctx, "9")
        }
        if (!d("10") && inLoc(Atlas.MOUNTAIN.id)) {
            mark(ctx, "10")
            give(ctx, "cuttingTemple"); give(ctx, "nameStone")
            return fire(ctx, "10", page = PAGE_CARVING, quest = UPDATED)
        }
        if (!d("13") && goalsDone(ctx) && loc?.id == Atlas.HOME_ID && n.place != Places.TRAIL) {
            mark(ctx, "13")
            Loot.take(ctx, listOf("cuttingGrove" to 1, "cuttingSky" to 1, "cuttingTemple" to 1))
            GogoLog.log(ctx, LogEntry(now, Kind.CRAFT, "The first pot", "Gogo brewed the first pot from the old garden. She poured two cups and drank both, for you."))
            return fire(ctx, "13", page = PAGE_TEA, brew = true, quest = UPDATED)
        }
        if (!d("9b") && d("13") && n.place == Places.GRAND_LIBRARY) { mark(ctx, "9b"); return fire(ctx, "9b") }
        // The dream: the first night or nap on the charger after the reveal (or the next morning's first open).
        if (!d("14") && d("13") && (n.charging || n.tod == TimeOfDay.NIGHT ||
                (n.opened && dayKey(doneAt(ctx, "13")) != dayKey(now)))) {
            mark(ctx, "14")
            GogoLog.log(ctx, LogEntry(now, Kind.DAY, "A dream", DREAM_1))
            return fire(ctx, "14", talk = false)
        }
        if (!d("14t") && d("14") && n.opened && now - doneAt(ctx, "14") > 20 * 60_000L) {
            mark(ctx, "14t"); return fire(ctx, "14t", crack = true)
        }
        return null
    }

    private fun give(ctx: Context, id: String) { Loot.byId(id)?.let { Loot.add(ctx, listOf(it)) } }

    private fun fire(ctx: Context, id: String, page: Discovery? = null, quest: String? = null, brew: Boolean = false,
                     crack: Boolean = false, more: List<List<String>> = emptyList(), talk: Boolean = true): Fired {
        val narr = if (talk) StoryText.beat(ctx, id)?.narration.orEmpty() else emptyList()
        val groups = if (talk) LINES[id].orEmpty() + more else emptyList()
        if (narr.isNotEmpty() || groups.isNotEmpty()) enqueue(ctx, narr, groups, story = true, beat = id)
        // An unopened "New quest" stays "New quest" when the quest moves on before the player looks.
        if (quest != null && !(quest == UPDATED && questNote(ctx) == NEW_QUEST)) setQuestNote(ctx, quest)
        return Fired(id, narr, groups, page, quest, brew, crack)
    }

    /** Plays a beat again from the Grimoire ("What Gogo said here"), in the story window. */
    fun replay(ctx: Context, id: String) {
        enqueue(ctx, StoryText.beat(ctx, id)?.narration.orEmpty(), LINES[id].orEmpty(), story = true, beat = id)
    }

    // ---- the quest tag: waits on the main screen (even across app restarts) until the player opens the quest
    const val NEW_QUEST = "New quest"
    const val UPDATED = "Quest updated"
    fun questNote(ctx: Context): String? = prefs(ctx).getString("questNote", null)
    fun setQuestNote(ctx: Context, s: String?) { prefs(ctx).edit().putString("questNote", s).apply() }

    // ---- what Gogo still has to say: kept on the phone so a story moment survives the app closing halfway
    /** One group of the talk queue. [story] groups play in the story window; the others are ordinary bubbles. */
    data class Talk(val narration: List<String>, val lines: List<String>, val story: Boolean = false, val beat: String? = null)

    @Synchronized
    fun enqueue(ctx: Context, narration: List<String>, groups: List<List<String>>, story: Boolean = false, beat: String? = null) {
        val p = prefs(ctx)
        val q = JSONArray(p.getString("talk", "[]")!!)
        fun item(n: List<String>, l: List<String>) = JSONObject().put("n", JSONArray(n)).put("l", JSONArray(l))
            .put("s", story).put("b", beat ?: "")
        groups.forEachIndexed { i, g -> q.put(item(if (i == 0) narration else emptyList(), g)) }
        if (groups.isEmpty() && narration.isNotEmpty()) q.put(item(narration, emptyList()))
        p.edit().putString("talk", q.toString()).apply()
    }

    /** The group playing now (or next), and how far into it the player got. */
    fun currentTalk(ctx: Context): Pair<Talk, Int>? {
        val p = prefs(ctx)
        val q = JSONArray(p.getString("talk", "[]")!!)
        if (q.length() == 0) return null
        return talkAt(q, 0) to p.getInt("talkIdx", 0)
    }
    /** The group after the current one, if any (the story window keeps going while it is the same beat). */
    fun nextTalk(ctx: Context): Talk? {
        val q = JSONArray(prefs(ctx).getString("talk", "[]")!!)
        return if (q.length() > 1) talkAt(q, 1) else null
    }
    private fun talkAt(q: JSONArray, i: Int): Talk {
        val o = q.getJSONObject(i)
        fun list(a: JSONArray) = (0 until a.length()).map { a.getString(it) }
        return Talk(list(o.getJSONArray("n")), list(o.getJSONArray("l")), o.optBoolean("s", false),
            o.optString("b", "").ifEmpty { null })
    }
    fun setTalkIndex(ctx: Context, i: Int) = prefs(ctx).edit().putInt("talkIdx", i).apply()
    @Synchronized
    fun finishTalk(ctx: Context) {
        val p = prefs(ctx)
        val q = JSONArray(p.getString("talk", "[]")!!)
        if (q.length() > 0) q.remove(0)
        p.edit().putString("talk", q.toString()).putInt("talkIdx", 0).apply()
    }
    /** Skip: drops what is left of this beat from the queue (the Journal still has all of it). */
    @Synchronized
    fun skipBeat(ctx: Context, beat: String?) {
        val p = prefs(ctx)
        val q = JSONArray(p.getString("talk", "[]")!!)
        while (q.length() > 0 && talkAt(q, 0).let { it.story && it.beat == beat }) q.remove(0)
        p.edit().putString("talk", q.toString()).putInt("talkIdx", 0).apply()
    }
    fun talking(ctx: Context) = JSONArray(prefs(ctx).getString("talk", "[]")!!).length() > 0

    /** Which questions are open, and which are solved, right now. */
    fun questions(ctx: Context): List<Pair<Question, Boolean>> =
        QUESTIONS.filter { done(ctx, it.opensOn) && (Chapter.beatTier(it.opensOn) <= tier(ctx)) }
            .map { it to (it.solvedOn != null && done(ctx, it.solvedOn)) }

    // ---- test tools
    /** Fires the next beat now, whatever its condition (Settings, developer tools). */
    fun forceNext(ctx: Context): Fired? {
        val order = listOf("1", "2", "t1", "3", "4", "5", "6", "7", "7b", "8", "9s", "9", "10", "11", "12", "13", "9b", "14", "14t")
        val next = order.firstOrNull { !done(ctx, it) } ?: return null
        val p = prefs(ctx)
        when (next) {
            "2" -> p.edit().putInt("purified", maxOf(1, purified(ctx))).apply()
            "3" -> p.edit().putInt("frags", maxOf(1, fragments(ctx))).apply()
            "11" -> p.edit().putInt("frags", maxOf(5, fragments(ctx))).apply()
            "12" -> p.edit().putInt("frags", 10).apply()
            "13" -> {
                p.edit().putInt("frags", 10).putInt("turqGiven", TURQUOISE_GOAL).apply()
                listOf("6", "9s", "10").filter { !done(ctx, it) }.forEach { mark(ctx, it) }
            }
        }
        p.edit().putLong("lastBeat", 0).apply()
        val place = when (next) {
            "4" -> Places.CAVE; "5" -> Places.GROVE; "6" -> Places.GROVE; "7b" -> Places.SEASIDE; "8" -> Places.CARAVAN
            "9s" -> Places.SKY; "9" -> Places.GALAXY_DOME; "10" -> Places.UNNAMED_TEMPLE; "9b" -> Places.GRAND_LIBRARY
            "t1" -> Places.TRAIL
            else -> Places.ATELIER
        }
        if (next == "14t") p.edit().putString("times", JSONObject(p.getString("times", "{}")!!).put("14", 0L).toString()).apply()
        return check(ctx, Now(place, if (next == "4") TimeOfDay.NIGHT else TimeOfDay.DAY, 10, next == "7", next == "14", water = next == "7b", opened = true, trailSecs = 60))
    }

    fun reset(ctx: Context) = prefs(ctx).edit().clear().apply()
}
