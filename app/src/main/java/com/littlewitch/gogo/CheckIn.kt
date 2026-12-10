package com.littlewitch.gogo

import android.content.Context
import org.json.JSONObject
import kotlin.random.Random

/**
 * The lines Gogo says when you check on her, one per visit.
 * Source: the "Gogo check-in lines (demo)" doc, approved by Raphael on 2026-12-02.
 */
object CheckIn {
    enum class Moment { MORNING, NIGHT, WALK, PHONE, CHARGING, LORE, EVERYDAY, JOKE, CAVE, SKY, TEMPLE }

    private val lines: Map<Moment, List<String>> = mapOf(
        Moment.MORNING to listOf(
            "Morning! I already had two cups of tea. Maybe three.",
            "You're up! I was starting to talk to the books.",
            "I dreamt the crystals were humming again. It was only a dream, but I checked the windowsill anyway.",
            "Good morning! My hat slept on the floor, it's grumpy.",
            "New day, new spell to get wrong. Let's go!",
            "Did you sleep well? My crystal eye kept glowing all night.",
        ),
        Moment.NIGHT to listOf(
            "It's late... Shouldn't you be asleep? I won't tell anyone.",
            "The candles are getting short. One more chapter, then bed.",
            "At night the crystals outside hum. I sleep with my hat over my ears.",
            "You're here! The Atelier is too quiet at night.",
            "I'm brewing chamomile. Want some? Oh. Right. Screen.",
            "Stars look the same as before the curse. That helps a little.",
        ),
        Moment.WALK to listOf(
            "I'm back! My boots are full of grass and I regret nothing.",
            "We went so far! I almost found the edge of the map.",
            "I found something shiny. Let me check it's not cursed first.",
            "I took the long way round. There was a puddle on the short way.",
            "Walking with you is the best. My legs disagree.",
            "I saw a fox today! It walked right past a red crystal and didn't even look at it. Good fox.",
        ),
        Moment.PHONE to listOf(
            "I read half a book while you were busy! Ask me anything about mushrooms.",
            "You've been busy! I took notes. Some are even readable.",
            "I studied so much my crystal eye is tired.",
            "Chapter twelve says crystals remember things. I don't like chapter twelve.",
            "I tried the spell from page 40. The ceiling is purple now.",
            "You and your phone, me and my books. We make a good team.",
        ),
        Moment.CHARGING to listOf(
            "Zzz... five more minutes... Zzz",
            "(mumbling) ...no, the blue potion... the other blue...",
            "Zzz... the otter is stealing my blanket... Zzz",
            "(half awake) Oh, hi. Recharging too. Zzz",
        ),
        Moment.LORE to listOf(
            "Everyone traded crystals like treasure. Nobody asked what the crystals wanted.",
            "My teacher's spell was meant to protect the whole village. It only saved me. I'm still working on everyone else.",
            "My crystal eye itches when I'm close to a big crystal. Useful. Annoying.",
            "I can see you and hear you. Can you hear me? Blink twice. Wait, I can't see that.",
            "There are statues in the village square. I say good morning to them anyway.",
            "The curse only took people. The animals are all fine. I talk to the birds a lot.",
            "I purified a tiny crystal today. It went from scary to just pretty.",
            "Before you, I talked to my teapot. The teapot never answered.",
            "If the curse breaks, do you think they'll remember me?",
            "Every crystal I purify, I write down where I found it. One day that list is going to tell me something.",
        ),
        Moment.EVERYDAY to listOf(
            "Rain? No problem, I have a spell. Puddles? Big problem. Puddles are cold.",
            "Coffee? Never heard of it. Is it a kind of tea?",
            "I tidied the Atelier! Don't open the cupboard.",
            "My hat has a name. I won't tell you. It's embarrassing for the hat.",
            "Mishap count this week: three. A personal best!",
            "Hot water is fine: tea, baths. Cold water is not fine anywhere.",
        ),
        Moment.JOKE to listOf(
            "I used to be an adventurer like you. Then I took a crystal to the eye.",
            "I put on my robe and witch hat. Then I sat on the hat.",
            "The cauldron is on fire. This is fine. This is tea.",
            "Spell result: task failed successfully.",
            "I am once again asking you to go for a walk.",
            "Instructions unclear. The broom is now a teapot.",
            "Hold my tea. ...Okay, you can give it back.",
            "It's dangerous to go alone! Take me. I'm small, I fit in a pocket.",
            "One does not simply walk into a puddle.",
            "Have you tried turning the spell off and on again?",
        ),
        // For the later scenes.
        Moment.CAVE to listOf(
            "I like this place... If only it wasn't so... wet.",
            "The mushrooms glow when I talk to them. Or I'm very tired.",
            "If you hear a splash, I wasn't here.",
        ),
        Moment.SKY to listOf(
            "Up here the clouds are close enough to pet. They're damp. I don't pet them.",
            "Tea tastes better at this altitude. That's science.",
        ),
        Moment.TEMPLE to listOf(
            "Someone built this for their gods. Now it's for moss and me.",
            "The vines are taking over. Fair, they were here first.",
        ),
    )

    /**
     * Chapter 1 check-ins (game plan v5): each is a short group of bubbles. [ok] says when it may be said
     * (spoiler tier, who has been remembered).
     */
    private class Group(val lines: List<String>, val ok: (Context) -> Boolean = { true })
    private val chapterLore = listOf(
        Group(listOf("I used to have a teacher who hummed whenever he was wrong.",
            "He never knew he did it. Some days the whole Observatory hummed from morning to night, and I never told him, because it was the nicest sound in the building.")),
        Group(listOf("Pouic tells me the lake is perfectly fine.",
            "Pouic is an otter. Her opinion on water is the opinion of someone who has never once had to dry a hat.")) { GogoLog.hasPouic(it) },
        Group(listOf("Every crystal I purify is one less thing humming in the dark.",
            "The nights are getting quieter. I'm sleeping a little better every week, and I think that's thanks to you.")) { Chapter.purified(it) >= 3 },
        Group(listOf("I keep a list of names now. It's very short.",
            "But every name on it belongs to someone who was nearly forgotten and isn't any more. That makes it the most important thing I own.")) { Chapter.done(it, "11") },
        Group(listOf("Two hundred and twelve steps up to the Observatory. I've counted them more times than I can tell you.",
            "Halfway up there's an old iron railing, rough with rust. It caught me once, when I was running late and slipped on the moss. I pat it every time I go past. It seems only polite.")),
        Group(listOf("Sunday is bath night. A big copper tub of hot water, a towel warming by the fire, and Pouic sulking outside the door because I won't let her in.",
            "I know. A witch who's afraid of rivers, sitting happily in a bath. Hot water is different. Hot water is on my side.")),
        Group(listOf("The birds have come back to the Observatory roof.",
            "They don't know it's a sad place. They just think it's a good roof with a nice view. Some mornings, I almost agree with them.")),
        Group(listOf("Tomo's lanterns were still burning last night. I counted: forty-one, every one of them, steady as anything.",
            "Good lanterns. Good Tomo.")) { Chapter.done(it, "11") },
        Group(listOf("I visited Biscuit's field today. He has all the grass in the world and nobody to take it from him.",
            "He didn't miss me at all, which I've decided to find comforting.")) { Chapter.done(it, "12") },
        // Tier 1: after "Tea for two"
        Group(listOf("Amasu used to say that a good spell is a polite request to the world.",
            "Mine are more like shouting across a crowded room. The world still answers, most of the time. It just sounds a little annoyed.")) { Chapter.tier(it) >= 1 },
        Group(listOf("I took Amasu his cup this morning.",
            "He never liked my tea, not once in four years, and he still doesn't. It's nice to know that some things about a person never change.")) { Chapter.tier(it) >= 1 },
        Group(listOf("My father's purse still hangs on its nail behind the bakery counter.",
            "There are coins in it that he never knew came from me. He counted them twice and thought a customer had overpaid. I never told him. I think I'd like to, one day.")) { Chapter.tier(it) >= 1 },
        Group(listOf("The night Amasu left, he asked me to keep watch over three red stones and write down everything that changed, every morning and every evening.",
            "I've kept that crystal book every single day since. I've never missed one. These days, it's mostly about you.")) { Chapter.tier(it) >= 1 },
        Group(listOf("The wall around the old houses stays warm at night, even in the rain.",
            "I lean against it when I read. It feels like leaning on something that's glad I'm there.")) { Chapter.tier(it) >= 1 },
        Group(listOf("I dreamt the ground was breathing again. Slow and deep, like someone asleep in the next room.",
            "It's a good dream. I'm trying to have it more often.")) { Chapter.done(it, "14") },
    )

    private const val NO_REPEAT_MS = 7L * 24 * 60 * 60 * 1000
    private const val MIN_GAP_MS = 2L * 60 * 1000

    data class Visit(
        val charging: Boolean,
        val walkedSinceLast: Long,
        val firstVisitToday: Boolean,
        val tod: TimeOfDay,
        val phoneMinutesToday: Long,
    )

    /** The line for this visit (one bubble, or a few in a row), or null if Gogo spoke less than two minutes ago. */
    @Synchronized
    fun lineFor(ctx: Context, v: Visit, now: Long = System.currentTimeMillis()): List<String>? {
        val p = ctx.getSharedPreferences("gogo_checkin", Context.MODE_PRIVATE)
        if (now - p.getLong("lastAt", 0) < MIN_GAP_MS) return null
        val lastPhone = if (p.getString("phoneDay", null) == dayKey(now)) p.getLong("phoneMin", 0) else 0L

        val moment = when {
            v.charging -> Moment.CHARGING
            v.walkedSinceLast > 0 -> Moment.WALK
            v.firstVisitToday && v.tod != TimeOfDay.NIGHT -> Moment.MORNING
            v.phoneMinutesToday - lastPhone >= 30 -> Moment.PHONE
            v.tod == TimeOfDay.NIGHT && Random.nextFloat() < 0.5f -> Moment.NIGHT
            else -> listOf(Moment.LORE, Moment.EVERYDAY, Moment.JOKE, Moment.JOKE).let { it[Random.nextInt(it.size)] }
        }

        val shown = try { JSONObject(p.getString("shown", "{}")!!) } catch (e: Exception) { JSONObject() }
        fun fresh(line: String) = now - shown.optLong(line, 0) > NO_REPEAT_MS
        // A Chapter 1 group is kept as its bubbles joined with "\n" (one key for the week's no-repeat rule).
        val story = chapterLore.filter { it.ok(ctx) }.map { it.lines.joinToString("\n") }
        val pool = lines.getValue(moment) + if (moment == Moment.LORE) story else emptyList()
        var candidates = pool.filter(::fresh)
        if (candidates.isEmpty()) {
            // This moment is used up for the week: try the general pools, then allow repeats.
            candidates = (lines.getValue(Moment.LORE) + story + lines.getValue(Moment.EVERYDAY) + lines.getValue(Moment.JOKE))
                .filter(::fresh)
                .ifEmpty { pool }
        }
        val line = candidates[Random.nextInt(candidates.size)]
        shown.put(line, now)
        p.edit()
            .putString("shown", shown.toString())
            .putLong("lastAt", now)
            .putString("phoneDay", dayKey(now))
            .putLong("phoneMin", v.phoneMinutesToday)
            .apply()
        return line.split("\n")
    }
}
