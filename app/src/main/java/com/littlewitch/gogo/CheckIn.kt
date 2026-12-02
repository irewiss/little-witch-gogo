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
            "I dreamt the crystals were singing again. Just a dream. Right?",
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
            "I saw a fox today! It didn't turn to crystal. Good fox.",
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
            "My spell was meant to save everyone. It saved me. I'm still working on everyone.",
            "My crystal eye itches when I'm close to a big crystal. Useful. Annoying.",
            "I can see you and hear you. Can you hear me? Blink twice. Wait, I can't see that.",
            "There are statues in the village square. I say good morning to them anyway.",
            "Some animals are fine. The birds are fine. I talk to the birds a lot.",
            "I purified a tiny crystal today. It went from scary to just pretty.",
            "Before you, I talked to my teapot. The teapot never answered.",
            "If the curse breaks, do you think they'll remember me?",
            "Somewhere there's a first crystal. I'll find it. Then I'll give it a piece of my mind.",
        ),
        Moment.EVERYDAY to listOf(
            "Rain? No problem, I have a spell. Puddles? Big problem.",
            "Coffee? Never heard of it. Is it a kind of tea?",
            "I tidied the Atelier! Don't open the cupboard.",
            "My hat has a name. I won't tell you. It's embarrassing for the hat.",
            "Mishap count this week: three. A personal best!",
            "Water is fine in tea. Water is not fine anywhere else.",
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

    private const val NO_REPEAT_MS = 7L * 24 * 60 * 60 * 1000
    private const val MIN_GAP_MS = 2L * 60 * 1000

    data class Visit(
        val charging: Boolean,
        val walkedSinceLast: Long,
        val firstVisitToday: Boolean,
        val tod: TimeOfDay,
        val phoneMinutesToday: Long,
    )

    /** The line for this visit, or null if Gogo spoke less than two minutes ago. */
    @Synchronized
    fun lineFor(ctx: Context, v: Visit, now: Long = System.currentTimeMillis()): String? {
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
        val pool = lines.getValue(moment)
        var candidates = pool.filter(::fresh)
        if (candidates.isEmpty()) {
            // This moment is used up for the week: try the general pools, then allow repeats.
            candidates = (lines.getValue(Moment.LORE) + lines.getValue(Moment.EVERYDAY) + lines.getValue(Moment.JOKE))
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
        return line
    }
}
