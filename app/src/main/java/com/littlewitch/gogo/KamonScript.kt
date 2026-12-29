package com.littlewitch.gogo

/**
 * Chapter 1, first part: from the Atelier's circle to the morning after the fight with Hizan (Raphael's illustrations and order, 2026-12-23 and 24).
 * It plays right after [PrologueScript]; the "Gogo Dragon" icon plays it alone.
 *
 * THE WRITING (third version, 2026-12-23). Every line comes from what Gogo wants at that moment, never from something the
 * player should learn. What she wants, all the way through: to be a good host. "Wait... I'll show you around!" is the first
 * thing she promises in the game, she repeats it when they land in Kamon, and it is the last thing she says before she dies.
 * Lines marked RAPHAEL are his. Anything else is a draft he may change.
 *
 * PLAYER RULES (Raphael, 2026-12-23): the narration never says "you"; the player only touches, or picks what to say; what
 * they did shows in Gogo's reaction ("I told you to stay inside!").
 *
 * THE FIGHT (rewritten 2026-12-25, second pass 2026-12-26): no narration, the pictures tell what happens. While Gogo can talk, she
 * carries the scene. Once she is dead, then in her trance, the player's shouts do. The player has one answer at a time (Raphael: "just
 * one that sounds good is better"). What Gogo knows, in order: she doesn't know what flies over the house; she sees him and asks if it
 * is Hizan; he doesn't remember her; the player says it aloud (he is dead) and she admits it. From there the monster is "it", for both
 * of them, and "Hizan" is only her friend, whose magic is still in the garden.
 *
 * Loudness: the kds_ sounds are stand-ins made by code (project files, gogo-demo/audio/kamon-dragon/synth.py). Swapping one for
 * a real recording means replacing its file in res/raw under the same name.
 */
object KamonScript {
    private fun g(text: String, face: String? = null) = PStep.Say("Gogo", text, face)
    /** A line that takes its time: the text rests at each "..." (Raphael, 2026-12-23). */
    private fun slow(text: String, face: String? = null) = PStep.Say("Gogo", text, face, beats = true)
    private fun shout(text: String) = PStep.Say("Gogo", text, loud = true)
    private fun n(text: String) = PStep.Say(null, text)
    /** Gogo in her trance speaks Ley Language: the screen only shows [signs], and nothing tells the player what they mean or what
     *  the language is called (Raphael, 2026-12-24). [meaning] is what she says, for the day the real language exists. See [TranceRunes]. */
    @Suppress("UNUSED_PARAMETER")
    private fun ley(meaning: String, signs: String) = PStep.Say("Gogo", signs, rune = true)
    /** The same language, shouted: she casts a spell. */
    @Suppress("UNUSED_PARAMETER")
    private fun leySpell(meaning: String, signs: String) = PStep.Say("Gogo", signs, loud = true, rune = true)
    /** The narration, almost a whisper. */
    private fun low(text: String) = PStep.Say(null, text, quiet = true)

    private const val WIND = 0.4f

    // The red crystals' crackle (Raphael's two samples, 2026-12-27). Each one loops on itself and they never play together: a place has
    // one or the other. kds_crackle_loop: outside (the figure in the doorway, the ash road, her street). kds_crackle_loop_b: her parents,
    // and everything in their house. In a fight, Cue.Loop's speed makes them faster.
    /** How far her house is from Kamon, and the card in the middle of the way: change both together (Raphael hasn't confirmed the hour). */
    private const val WALK = "an hour"
    private const val HALFWAY = "Half an hour later"
    /** The player's answer before the stairs. Teasing on purpose: they barely know each other yet (Raphael, 2026-12-27). */
    private const val LETTER_AGAIN = "Then I give you another letter from your dad?"
    /**
     * The theme of "First Encounter" from far away, on Raphael's bowls and in his phrasing (2026-12-28): Fa, La-b Do, La-b / Fa Mi, La-b Do,
     * La-b, very slow. For the gloomy places that have no music ("a volume level that's decent and not too oppressive"), never for a silence
     * that means something: Mr Genzo's crystal, the first minute with her parents, the wound, the whispers in the night, the goodbye.
     * The file starts 3.2 s before its first note, so it comes in softly, after the last note of a title card. F minor, like the songs next
     * to it, except the dread music and the cave song: let it end before those. [vol] 0.5 is about as loud as the wind outside.
     */
    private fun bowls(vol: Float) = PStep.Music(R.raw.tmp_el_bowl_ambience, vol, 1500)

    /** [count] steps of her walk from [from] ms on: his recording of footsteps on a nature trail (Dragon Studio, Pixabay), slowed a little and
     *  softened on top, played as one stretch so its natural rhythm stays (about 560 ms a step). It fades in softly, once the picture is black,
     *  and out before the next picture. To swap it, replace res/raw/pro_walk_ash.ogg (6.9 s or longer) with real steps in ash or snow. */
    private fun footsteps(from: Int, count: Int): List<Cue> =
        listOf(Cue.Loop(from, "steps", R.raw.pro_walk_ash, 0.7f, 600), Cue.Loop(from + count * 560, "steps", null, fadeMs = 500))
    /** Her arm: the ice hits this long after it starts (its place in kds_ice.ogg), then the arm bursts with the glass. */
    private const val ICE = 1560
    private const val SHATTER = 2120
    /** How long "arou..." stays before her arm bursts (Raphael, 2026-12-26: 6 seconds). */
    private const val LAST_WORD = 6000
    private const val RED = 0xFFFF2A3C
    private const val WHITE = 0xFFFFFFFF
    private const val BLUE = 0xFFA9D4FF
    /** Hizan's magic is gold, Gogo's is blue. */
    private const val GOLD = 0xFFFFC45A
    /** The light of her green eye. */
    private const val GREEN = 0xFF8CFFCB

    /** What floats in the light after the fight. */
    private val AIR = setOf(Fx.DUST)

    /** Her parents' room after the fight, with holes in the roof (Raphael, 2026-12-27): kamon_09 at night, kamon_10 in the morning, both with Gogo
     *  on the left, wrapped in the quilt. Her face, asleep, awake, then close; the whole room (the phone is wider than the picture: first with
     *  the moon and the holes, then with her face above the answers); the two crystals without her. */
    private val SLEEPING = Cam(0.29f, 0.45f, 1.9f)
    private val AWAKE = Cam(0.31f, 0.5f, 1.6f)
    private val STARE = Cam(0.27f, 0.47f, 2.5f)
    private val MOON = Cam(0.5f, 0.4f, 1f)
    private val ROOM = Cam(0.5f, 0.58f, 1f)
    private val CRYSTALS = Cam(0.70f, 0.38f, 1.6f)

    /** When each ring of the spell lights up, in ms after the spell starts. (The song kds_mus_battle no longer plays under
     *  them: it enters at SONG_IN.)
     *  Never closer than 600 ms: the last ones come fast, but the screen must never strobe. */
    private val RINGS = listOf(0, 1800, 3300, 4600, 5700, 6500, 7300, 8100, 8800, 9400)
    private const val SPELL_AT = 1200
    private const val SPELL_END = SPELL_AT + 12800
    /** The battle song enters after the tenth ring (9.4 s), its sound (about 1 s) and half a second of silence. */
    private const val SONG_IN = 10900

    /** The wound in fight_19, and what the player reads while pressing on it (Raphael's words). */
    private const val WOUND_X = 0.43f
    private const val WOUND_Y = 0.86f
    private const val PRESS = "APPLY PRESSURE ON THE WOUND!"
    private const val LIFTED = "DON'T LET GO!"
    /** The rings of Hizan's next spell, heard during the last press: the heartbeats that each of them follows. The press lasts 12 beats. */
    private val FAR_RINGS = listOf(1, 3, 5, 7, 8, 9, 10, 11)
    /** The moment of the burst inside kds_heal. */
    private const val BURST = 1600
    /** When each of the next three pictures of her arm comes in, after the burst, and where the camera waits for them. */
    private val ARM = listOf(1700, 3300, 5000)
    private val ARM_CAM = Cam(0.435f, 0.48f, 1.15f)
    /** The length of kds_charge_fast: he fires when it ends. The ticks come closer and closer until then. */
    private const val CHARGE = 4400
    private val CHARGE_TICKS = listOf(0, 520, 1000, 1430, 1810, 2150, 2450, 2720, 2960, 3180, 3380, 3560, 3730, 3890, 4040, 4180, 4310)
    /** The moment of the peak inside kds_shield_cast. */
    private const val CAST = 550
    /** All of her, with room around her palms. */
    private val CALM_CAM = Cam(0.5f, 0.41f, 1.06f)
    /** When the shield touches Hizan and he is gone (was 800 ms; longer, so that his reverse sound can climb to it). */
    private const val VANISH = 2350

    val steps: List<PStep> = listOf(
        // ======================================================================== 1. The Atelier (quiet, 1 out of 10)
        // She wants to celebrate, then to put right what she did to the player.
        PStep.Mark("The Atelier"),
        PStep.Music(null, fadeMs = 2500),
        PStep.Stage(null, null),
        PStep.Bg("atelier", fadeMs = 0, dim = 0.25f, ash = true, fx = setOf(Fx.ATELIER_CIRCLE)),  // no fade: the prologue has just lit this circle
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.5f, 1500),
        PStep.Loop("hum", R.raw.kds_hum, 0.4f, 300),
        // I14 (review 2026-12-24): the prologue is over, the chapter starts. The name is Raphael's to change.
        PStep.Card("Chapter 1: Kamon", Bowls(semitones = 1)),
        PStep.Wait(1200),  // time to see the circle on the floor before the box covers it
        PStep.Loop("hum", R.raw.kds_hum, 0.06f, 3500),
        n("The magic circle hums, low and steady."),
        PStep.Stage("gogo_11", null),
        g("It worked... It really worked! We did it, {name}!", "gogo_11"),
        // Three moods, for the later affinity counter: warm, wants to leave, annoyed.
        PStep.Choice("sorry", listOf("That was actually fun.", "Great. Can I go home now?", "Ten minutes ago I was playing a game on my phone.")),
        PStep.If("sorry", 0, g("Right? And you're so good at it! I said it was easy, but it took me a month to learn.", "gogo_11")),
        PStep.If("sorry", 1, g("Home. Yes. Of course you want to go home.", "gogo_30")),
        PStep.If("sorry", 2, g("I don't know what a phone is. But I'm really sorry I took you away from it.", "gogo_13")),
        g("Listen... I'd send you home right now if I could. But I have no idea how to do it backwards.", "gogo_30"),
        PStep.Choice("stuck", listOf("It's okay. We'll figure it out.", "NO idea?!")),
        PStep.If("stuck", 0, g("You're being really nice about this.", "gogo_13")),
        PStep.If("stuck", 1, g("I was only trying to call for help! I didn't think a whole person would come through!", "gogo_23")),
        g("Amasu would know what to do. And he wrote everything down. Everything! He has a whole notebook about soup.", "gogo_04"),
        g("If anybody ever worked out how to send a person home, it's somewhere in his notes.", "gogo_27"),
        PStep.Look(Cam(0.5f, 0.5f, 1.08f), 14000),  // slow move so the picture never sits still (Raphael)
        g("And his notes are at my parents' house. Near Kamon.", "gogo_30"),
        // Voice check (2026-12-26): the player pushes to leave, so the reasons for the cave come out as answers.
        PStep.Choice("go", listOf("Great. Let's go!")),
        // "Keeping Gogo awake" (Raphael, 2026-12-27): the circle lights up, then dies while they wait, because of the spell that brought
        // the player here. She is so tired that falling asleep is the danger: she would fall back into a memorillusion.
        g("Just give the circle a minute to warm up.", "gogo_11"),
        PStep.Loop("hum", null, fadeMs = 1400),
        PStep.Reel(1900, listOf(Cue.Black(0, 1f, 1300)), bars = false),
        PStep.Stage(null, null),
        PStep.Bg("black", fadeMs = 0),
        PStep.Reel(200, listOf(Cue.Black(0, 0f)), bars = false),
        PStep.Card("A few moments later"),
        PStep.Reel(100, listOf(Cue.Black(0, 1f)), bars = false),
        PStep.Bg("atelier", fadeMs = 0, dim = 0.35f, ash = true),  // the circle is dark
        PStep.Reel(3200, listOf(Cue.Black(200, 0f, 2600)), bars = false),
        PStep.Stage("gogo_33", null),
        g("Oh no. No no no.", "gogo_33"),
        PStep.Choice("my_fault", listOf("Did I do something wrong?")),
        // RAPHAEL.
        g("No, you were perfect! It's me. I just used way too much energy when I brought you here. It's going to take days to fix it.", "gogo_13"),
        PStep.Choice("walk", listOf("Can't we just walk?")),
        // Raphael, 2026-12-28: "This needs a bit more context". Where they would walk, and why she must not fall asleep.
        g("To Kamon? It's half a day from here, and I can barely stay awake.", "gogo_30"),
        // Approved by Raphael as a whole ("Yo this is fire", 2026-12-28).
        PStep.Choice("narcoleptic", listOf("Wait, does this happen a lot? Are you narcoleptic?")),
        g("No, I'm not! I just... keep falling asleep!", "gogo_32"),
        PStep.Choice("what_it_means", listOf("That's... what narcoleptic means.")),
        slow("Oh. It sounded like you were accusing me of something...", "gogo_23"),
        PStep.Choice("nap", listOf("Okay, so we stop, you take a nap, and I wake you up.")),
        g("No! If I fall asleep, I might end up in another memorillusion!", "gogo_33"),
        g("We can't take that risk. We need to find another way.", "gogo_30"),
        g("There's a second circle, in the cave downstairs. We can teleport from there!", "gogo_11"),
        PStep.Choice("worst", listOf("Is it safe?")),
        g("YES! I promise. I've never had an accident!", "gogo_11"),
        g("...Apart from that time I landed in a pond.", "gogo_23"),
        // Names the cave again, because the question in between breaks the link.
        g("Anyway, let's make our way down to the cave. If we take it slow, I'll be fine.", "gogo_13"),
        // RAPHAEL.
        g("Stay close to me, okay? And if you see me doze off, even for half a second...", "gogo_30"),
        PStep.Choice("letter_again", listOf(LETTER_AGAIN)),
        g("...Just don't let me hit my head on the stairs.", "gogo_13"),
        PStep.Touch("Tap Gogo to go with her", gogo = true),

        // ======================================================================== 2. The Glowing Cave (wonder, 2)
        // She wants to get across the water without looking frightened of it.
        PStep.Mark("The Glowing Cave"),
        PStep.Sfx(R.raw.pro_sfx_stairs, 0.5f),
        PStep.Stage(null, null),
        PStep.Loop("hum", null, fadeMs = 700),
        PStep.Loop("wind", null, fadeMs = 700),
        PStep.Bg("black", fadeMs = 600),
        PStep.Wait(900),
        // The first time she dozes off (Raphael: "brilliant! We keep it!"), on his painting of the stairs (2026-12-27). The whole
        // painting first; then the camera goes down toward the blue glow, which stays to the right of her portrait.
        PStep.Loop("cave", R.raw.amb_cave, 0.25f, 2500),
        PStep.Bg("cave_stairs", fadeMs = 1600, cam = Cam(0.5f, 0.5f, 1f)),
        PStep.Wait(1800),
        PStep.Look(Cam(0.3f, 0.63f, 1.6f), 4500),
        PStep.Wait(1700),
        PStep.Stage(Doze.AWAKE, null),
        PStep.Wait(500),
        PStep.Say("Gogo", "So the trick with these stairs is to never look d...", Doze.AWAKE, cut = true),
        PStep.Drowse(rest = 1500),
        PStep.Wake("Tap Gogo to wake her up"),
        g("OW! I was awake!", Doze.AWAKE),
        PStep.Choice("snoring", listOf("You were snoring.")),
        PStep.Stage(null, null),
        PStep.Sfx(R.raw.pro_sfx_stairs, 0.5f),
        // Down into the glow, and the cave opens out of it.
        PStep.Look(Cam(0.36f, 0.59f, 2.6f), 4000),
        PStep.Wait(1700),
        PStep.Loop("cave", R.raw.amb_cave, 0.5f, 2500),
        PStep.Music(R.raw.kds_mus_cave, 0.42f, 3500),
        // The whole painting first (Raphael, 2026-12-27: "We don't see anything else from the whole scene?"): from the light in the
        // ceiling down to the stairs, with Gogo striding ahead (she has just said that she was awake). It stays until the tap.
        PStep.Bg("cave_01", fadeMs = 2000, cam = Cam(0.5f, 0f, 1.25f)),
        PStep.Look(Cam(0.5f, 0.55f, 1f), 5000),
        PStep.Card("The Glowing Cave", Bowls(0.62f, 1)),
        PStep.Wait(2600),  // the whole cave, before the box covers its lower third
        n("It smells of wet stone down here."),
        // Then in on the bridge, away from her painted back, before her portrait comes: never two Gogos.
        PStep.Look(Cam(0.7f, 0.62f, 1.75f), 3000),
        PStep.Wait(2600),
        // RAPHAEL.
        g("I like this place... If only it wasn't so... wet."),
        // From RAPHAEL's lines (2026-12-28).
        n("She walks down the exact middle of the bridge, staring straight ahead."),
        n("Her fingers knead the air a little harder with each step."),
        PStep.Choice("water", listOf("Are you afraid of the water?", "You can hold on to me, if you want.")),
        PStep.If("water", 0, g("Afraid? No! I just like it better when it stays over there.")),
        PStep.If("water", 1, g("...Just until we get to the other side. Thank you.")),
        PStep.Shine(0f, 0),
        PStep.Bg("cave_02", fadeMs = 1100, cam = Cam(0.42f, 0.4f, 1.35f), fx = setOf(Fx.CAVE_CIRCLE)),
        PStep.Look(Cam(0.52f, 0.6f, 1f), 6000),
        PStep.Wait(2600),
        // Voice check (2026-12-26): the player has just drawn a constellation at the Atelier, so nobody explains it again.
        g("All right! I'll give it magic, and you draw the stars."),
        PStep.Choice("tired", listOf("What if you fall asleep halfway through?")),
        // Never two Gogos (Raphael): her tired line is told over the circle, away from her painted face.
        PStep.Look(Cam(0.82f, 0.6f, 1.8f), 2500),
        g("Then draw faster!"),
        // RAPHAEL's rule (2026-12-29): the mage gives the Ley energy first, then the navigator sees which constellation resonates
        // between the magic circle and the Ley Line under it. Gogo does both jobs here, until the player finds Orion at the
        // Observatory (FindOrion.kt). She simply says that the line is "following" a constellation.
        // Her magic goes in first: the circle glows, half way, then she looks for the constellation.
        PStep.Sfx(R.raw.pro_sfx_glow_swell, 0.5f),
        PStep.Shine(0.45f, 1300),
        PStep.Wait(900),
        g("Wait, let me find the Ley Line..."),
        PStep.Wait(2300),  // it takes her a while: at the Observatory she says it takes her ages
        g("There! It's following the Little Bear today. He's my favourite!"),
        PStep.Stars("cave", "Tap the circle to draw the Little Bear", 0.683f, 0.63f),
        PStep.Loop("hum", R.raw.kds_hum, 0.5f, 900),
        PStep.Reel(2200, listOf(
            Cue.Hit(0, R.raw.sfx_spell, 0.7f),
            Cue.Flash(100, BLUE, 0.6f, 1100),
            Cue.Shine(0, 1f, 900),
            Cue.Jolt(100, 3f, 700, 60, 90),
            Cue.Look(0, Cam(0.6f, 0.55f, 1.15f), 2200)), bars = false),
        g("See? Still awake!"),
        // Navigators (Raphael's idea, 2026-12-28): the word, once, and nothing more.
        PStep.Choice("navigator", listOf("Who drew the stars before I got here?")),
        g("I did. That's how I ended up in the pond."),
        g("Finding the right stars and drawing them, that's a navigator's job. And I'm a terrible navigator."),
        PStep.Choice("navigator_me", listOf("So I'm your navigator now?")),
        g("I guess you are! Next stop, Kamon! I've done this hundreds of times."),
        PStep.Choice("times", listOf("And how many times did you land on your feet?", "I trust you.")),
        PStep.If("times", 0, g("...Just give me your hand.")),
        PStep.If("times", 1, g("You do? Nobody ever says that before I teleport them.")),
        PStep.Look(Cam(0.47f, 0.66f, 1.2f), 1500),
        PStep.Touch("Take her hand", 0.436f, 0.84f),
        // The teleport: the hum climbs, white, black, then the ground.
        PStep.Music(null, fadeMs = 900),
        PStep.Reel(5950, listOf(
            // Raphael 2026-12-24: the menu blip was silly. Her robe at the touch, his magic glow swelling under it and rising into the teleport
            // (cloth about -25 LUFS as played, glow about -24, teleport about -14; the teleport comes 600 ms after the touch so the touch is heard).
            Cue.Hit(0, R.raw.kds_cloth, 0.35f), Cue.Hit(0, R.raw.pro_sfx_glow_swell, 0.8f), Cue.Jolt(0, 0f, 1, 40, 120),
            Cue.Hit(600, R.raw.kds_teleport, 0.8f),
            Cue.Look(600, Cam(0.683f, 0.6f, 2.4f), 1650, Move.IN),
            Cue.Quake(600, 5f, 1500), Cue.Shine(600, 1.6f, 1500),
            Cue.Flash(2000, WHITE, 1f, 900),
            Cue.Loop(2100, "cave", null, fadeMs = 60), Cue.Loop(2100, "hum", null, fadeMs = 60),
            Cue.Quake(2150, 0f, 0), Cue.Black(2150, 1f, 350),
            Cue.Shot(3050, "kamon_01", Cam(0.44f, 0.56f, 1.55f), Cam(0.47f, 0.54f, 1.12f), 1100),
            Cue.Black(3050, 0f), Cue.Hit(3050, R.raw.tmp_el_fall_teleport, 1f), Cue.Jolt(3050, 16f, 700, 180, 230),
            Cue.Loop(3250, "wind", R.raw.pro_amb_wind, WIND, 1500),
            // Raphael: about a second on the picture before the box covers her hand and boot.
            Cue.Look(4250, Cam(0.5f, 0.52f, 1f), 5000))),

        // ======================================================================== 3. Kamon (uneasy, 3)
        // She wants to show her village to a guest, and she wants to get through it quickly.
        PStep.Mark("Kamon"),
        g("Ow... I'm fine! I'm fine. Are you all right?"),
        PStep.Choice("land", listOf("That was horrible.", "Can we do that again?")),
        PStep.If("land", 0, g("Really? That was one of my better ones.")),
        PStep.If("land", 1, g("You're the first person who has ever asked me that!")),
        PStep.Look(Cam(0.8f, 0.2f, 1.5f), 3500),
        PStep.Wait(1800),
        g("Well... I said I'd show you around. This is Kamon."),
        PStep.Bg("kamon_view", fadeMs = 1400, ash = true, cam = Cam(0.2f, 0.5f, 1.3f)),
        PStep.Look(Cam(0.6f, 0.5f, 1.3f), 18000, Move.LINEAR),
        // The same card as "Kamon, morning" in her dream, and the dream's first line: "It's just another day in Kamon."
        PStep.Card("Kamon, today", Bowls(deep = true)),
        bowls(0.5f),
        // RAPHAEL (2026-12-28): it's winter, four o'clock, the sun is already low. After the walk it sets behind them.
        n("It's four in the afternoon in Kamon, and there is nobody outside."),
        PStep.Choice("village", listOf("I miss the Kamon from your memory.", "Where is everybody?")),
        PStep.If("village", 0, g("So do I.")),
        PStep.If("village", 1, g("They're all still here.")),
        PStep.If("village", 1, PStep.Choice("still_here", listOf("Still here? I can't see anybody."))),  // no answer: she changes the subject
        PStep.Look(Cam(0.82f, 0.42f, 1.5f), 3500),
        PStep.Wait(900),
        g("Do you remember those stairs? Two hundred and twelve steps, and I was late every single morning."),
        g("My parents' house is outside the village. It's about $WALK on foot."),
        PStep.Choice("that_far", listOf("Can you walk that far?")),
        g("Just make sure I stay awake."),  // RAPHAEL
        PStep.Stage(null, null),
        PStep.Music(null, fadeMs = 1500),  // the bowls are gone before the dread is heard: another key
        // The crystal figure (Raphael's image). Nobody says what it is yet: that comes at her parents' house (Raphael, build 554).
        // The line comes after the picture changes, so the doorway it names is on screen; "Look closer" then opens it. Her
        // crystal hardly looks human (Raphael, 2026-12-29), so the player can't guess.
        // First the streets, in RAPHAEL's picture of the tea house (2026-12-29): the sign, then her back and her steps. The joke about the cold
        // is his. The dread and the crackling wait until it is over. Nobody comments on the red
        // crystals in the tea house and the temple, and they are silent: only Mrs Ume's crackles. The sign speaks for itself.
        PStep.Bg("kamon_13", fadeMs = 1200, ash = true, cam = Cam(0.2f, 0.3f, 1.7f)),
        PStep.Look(Cam(0.3f, 0.32f, 1.5f), 9000, Move.SOFT),
        PStep.Reel(3600, footsteps(300, 5), bars = false),
        // Her steps come quicker.
        PStep.Reel(2600, listOf(Cue.Look(0, Cam(0.68f, 0.42f, 1.3f), 5000, Move.SOFT),
            Cue.Loop(100, "steps", R.raw.pro_walk_ash, 0.7f, 300, speed = 1.25f), Cue.Loop(2400, "steps", null, fadeMs = 700)), bars = false),
        n("Gogo walks faster here, and doesn't say a word."),
        PStep.Choice("cold", listOf("Dammit, I didn't get dressed for winter weather...")),
        g("You can have my cape, I'm never cold!"),
        PStep.Choice("no_cape", listOf("...I'm okay. If you fall asleep and I can't wake you up, you'll freeze out here.")),
        PStep.Music(R.raw.kds_mus_dread, 0.22f, 6000),
        PStep.Loop("tick", R.raw.kds_crackle_loop, 0.3f, 2500),
        PStep.Bg("kamon_06", fadeMs = 1100, ash = true, cam = Cam(0.3f, 0.42f, 1.4f)),
        PStep.Look(Cam(0.8f, 0.41f, 1.45f), 6500),
        n("The crystal in this doorway is crackling softly."),
        PStep.Wait(2500),
        PStep.Touch("Look closer", 0.83f, 0.42f),
        // The pitched-up scrape was the "musical buzz" (Raphael 2026-12-24). Now nothing tonal: the dread music fades out, and only the
        // crystal's own crackle grows with the camera, cut dead by her shout.
        PStep.Reel(1500, listOf(
            Cue.Music(0, null, fadeMs = 600),
            Cue.Look(0, Cam(0.82f, 0.38f, 1.9f), 1400, Move.OUT),
            Cue.Loop(0, "grow", R.raw.pro_sfx_crackle_grow, 0.9f, 250),
            Cue.Loop(1480, "grow", null, fadeMs = 30)), bars = false),
        shout("DON'T TOUCH IT!"),
        PStep.Look(Cam(0.55f, 0.46f, 1.1f), 2500),
        g("Sorry! I'm sorry. I didn't mean to shout."),
        PStep.Look(Cam(0.72f, 0.42f, 1.5f), 6000),
        PStep.Wait(1800),
        PStep.Choice("figure", listOf("Why? What is it?")),
        g("Just... please don't touch it. Come on."),

        // ======================================================================== The long walk (tired and warm, 3)
        // RAPHAEL, 2026-12-24: the way to her house must feel much longer, so that the player understands how far it is from
        // Kamon. Two cuts to black with only her steps, and the house stays out of the picture until the end.
        // She wants to keep her guest cheerful, until she is close enough to home to go quiet.
        PStep.Mark("The long walk"),
        PStep.Loop("tick", null, fadeMs = 2500),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 1.4f, 3000),
        PStep.Reel(4600, listOf(Cue.Black(0, 1f, 900)) + footsteps(1300, 5), bars = false),
        // RAPHAEL's two slides, as he sent them. The first starts on Kamon, tiny at the end of the road, and opens until Gogo is in it.
        PStep.Bg("kamon_07", fadeMs = 0, ash = true, cam = Cam(0.18f, 0.2f, 2.6f)),
        PStep.Reel(1800, listOf(Cue.Black(0, 0f, 1500)), bars = false),
        PStep.Card(HALFWAY),
        PStep.Look(Cam(0.5f, 0.48f, 1f), 7000),
        PStep.Wait(6200),
        n("From here, all of Kamon is smaller than Gogo's hat."),
        PStep.Choice("far", listOf("Is it still far?", "Did you walk this every morning?")),
        PStep.If("far", 0, slow("We're halfway... I think.")),
        PStep.If("far", 1, g("Every morning, and back again every night! Now you know why I was always late.")),
        g("All of this used to be rice fields. In summer the frogs were so loud, I had to shout to talk to Dad."),
        // The second time (Raphael: "I LOVE IT"). The camera leaves her painting for the empty road, so there is never two of her.
        PStep.Look(Cam(0.24f, 0.4f, 2f), 2600),
        PStep.Wait(2300),
        PStep.Say("Gogo", "I used to pretend I was asleep, so he would carry me home...", Doze.HEAVY),
        PStep.Drowse(rest = 1300),
        PStep.Choice("gogo_asleep", listOf("Gogo?")),
        PStep.Say("Gogo", "...", Doze.ASLEEP),
        PStep.Choice("pretending", listOf("Are you pretending right now?")),
        PStep.Wake("Tap Gogo to wake her up"),
        g("OW! Stop doing that!", Doze.AWAKE),
        PStep.Choice("fall_for_it", listOf("Did your dad fall for it?")),
        g("Never, but he carried me anyway.", Doze.AWAKE),
        PStep.Reel(5000, listOf(Cue.Black(0, 1f, 1400)) + footsteps(900, 6), bars = false),
        // The third time isn't funny. Her steps have stopped: only the wind, and red crystal somewhere close. RAPHAEL's lines.
        PStep.Stage(null, null),
        PStep.Bg("black", fadeMs = 0),
        PStep.Loop("tick", R.raw.kds_crackle_loop, 0.35f, 2500, pan = 0.6f),  // from the big crystals on the right of the road
        PStep.Reel(1900, listOf(Cue.Black(0, 0f)), bars = false),
        PStep.Stage(Doze.CLOSED, null),
        PStep.Wait(900),
        // RAPHAEL's empty road (2026-12-27) comes in behind her as she mumbles. The crystals stay clear of her and of the box.
        PStep.Bg("kamon_road", fadeMs = 3000, ash = true, cam = Cam(0.56f, 0.42f, 1.08f)),
        PStep.Look(Cam(0.6f, 0.42f, 1.2f), 20000),
        PStep.Wait(700),
        PStep.Say("Gogo", "...Mum, five more minutes please...", Doze.CLOSED, quiet = true),
        PStep.Wake("Tap Gogo... gently", taps = 5, gentle = true),
        PStep.Say("Gogo", "...Thanks.", Doze.AWAKE, quiet = true),
        PStep.Choice("sorry_mum", listOf("I'm sorry...")),
        g("It's okay.", Doze.AWAKE),
        PStep.Reel(900, listOf(Cue.Black(0, 1f, 700)), bars = false),
        PStep.Stage(null, null),
        PStep.Loop("tick", null, fadeMs = 2500),
        // The second slide: from her boots up to her face. She is close to home now, and worried.
        PStep.Bg("kamon_08", fadeMs = 0, ash = true, cam = Cam(0.5f, 0.8f, 1.9f)),
        PStep.Reel(5200, listOf(Cue.Black(0, 0f, 1500), Cue.Look(600, Cam(0.5f, 0.3f, 1.5f), 4600, Move.SOFT)) + footsteps(300, 7), bars = false),
        PStep.Look(Cam(0.5f, 0.38f, 1.15f), 9000),
        g("We're nearly there."),

        // ======================================================================== 4. Her house (dread, 5)
        // She doesn't want to be here, she doesn't want to say so, and she would much rather talk about Hizan.
        PStep.Mark("Gogo's house"),
        // Mr Genzo first, in RAPHAEL's picture of her waving at his house (2026-12-27). Her own house stays out of the frame: next to that
        // green garden, somebody normal seemed to live there and to be the one she calls.
        PStep.Bg("kamon_11", fadeMs = 1200, ash = true, cam = Cam(0.27f, 0.41f, 1.9f), fx = setOf(Fx.HORIZON)),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND, 3000),
        PStep.Loop("tick", R.raw.kds_crackle_loop, 0.18f, 2500),
        PStep.Look(Cam(0.25f, 0.41f, 2.05f), 9000),
        PStep.Wait(2300),
        // RAPHAEL's dialogue (2026-12-27): the player doesn't believe her. She shouts: the morning after the fight, the player says so.
        shout("MR GENZO! IT'S ME, GOGO!"),
        PStep.Choice("genzo", listOf("Are you daydreaming again? There's no one here.")),
        g("He's just inside his house. Trust me, I've known him since I was a kid."),
        PStep.Say("Gogo", "I used to play with his grandkids. One day we even tr...", cut = true),
        PStep.Choice("move_on", listOf("Please, can we go? We've got a lot left to do.",
            "Gogo, I'm telling you, there's no one here. Let's go, we've got a lot left to do.")),
        g("Oh yes, of course. I'm sorry, let's move on."),
        // She has turned away and walks on. Then his crystal answers: people who still crackle are still there. After the fight she calls him
        // again, and nothing does ("The goodbye").
        PStep.Bg("kamon_02", fadeMs = 900, ash = true, cam = Cam(0.2f, 0.36f, 2.1f), fx = setOf(Fx.HORIZON)),
        PStep.Wait(900),
        PStep.Reel(1900, listOf(Cue.Look(0, Cam(0.13f, 0.36f, 2.5f), 9000, Move.SOFT), Cue.Loop(200, "near", R.raw.kds_crackle_loop, 0.6f, 700)), bars = false),
        n("Something crackles softly behind a broken window."),
        PStep.Loop("near", null, fadeMs = 900),
        bowls(0.5f),  // until her breath at the door
        // The camera follows the footprints, from her boots to the gate, then opens on the whole street.
        PStep.Look(Cam(0.36f, 0.8f, 2.1f), 1800),
        PStep.Wait(1900),
        PStep.Look(Cam(0.55f, 0.76f, 1.9f), 4500),
        PStep.Wait(3800),
        PStep.Choice("prints", listOf("Whose footprints are those?", "Somebody was here before us.")),
        PStep.If("prints", 0, g("They're mine. I was here a few days ago.")),  // RAPHAEL
        PStep.If("prints", 1, g("That was me. I was here a few days ago.")),
        PStep.Look(Cam(0.5f, 0.5f, 1f), 5000),
        PStep.Wait(2600),
        // RAPHAEL.
        g("I don't like it here. Not anymore."),
        // Voice check (2026-12-26): the player answers that, and she is the one who changes the subject.
        PStep.Choice("why_back", listOf("Then why do you come back?")),
        // Zoom 1.65: the painting shows from x 0.39, clear of her cape and hat brim (they reach 0.37) on every screen shape.
        PStep.Look(Cam(0.8f, 0.42f, 1.65f), 4000),
        PStep.Wait(2600),
        g("...Look. The garden's still green."),
        PStep.Choice("green", listOf("How? There's ash everywhere!")),
        g("Hizan did that."),
        PStep.Choice("hizan", listOf("Who's Hizan?", "Is that your brother?")),
        PStep.If("hizan", 0, g("He was a dragon.")),
        PStep.If("hizan", 1, g("My brother? No! He was a dragon.")),
        // Voice check (2026-12-26, OK'd by Raphael), in place of his "He saved my family. He gave his life for us.": the player picks up
        // "was", and she answers. A protection spell, not a wall; stay vague.
        PStep.Choice("was", listOf("Was?")),
        g("He died protecting this house, when the volcano erupted."),
        PStep.Choice("sorry_hizan", listOf("I'm sorry.")),
        g("His name means \"flying mountain\". If you'd seen him, you'd know why."),
        g("After all this time, his magic is still in the ground."),
        PStep.Look(Cam(0.51f, 0.27f, 1.8f), 5000),
        PStep.Wait(2200),
        // RAPHAEL (2026-12-28): the sun sets behind them, in the picture before this street.
        g("Huh? That's weird..."),
        g("The sky is red over there, but... the sun is setting behind us."),
        g("Probably wildfires."),
        g("Let's get inside."),

        PStep.Bg("kamon_03", fadeMs = 1100, cam = Cam(0.5f, 0.4f, 1.12f)),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.4f, 1200),
        PStep.Loop("tick", null, fadeMs = 1200),
        PStep.Look(Cam(0.56f, 0.46f, 1.2f), 14000, Move.LINEAR),
        PStep.Wait(1800),
        n("Gogo doesn't open the door."),  // the picture shows her hand on it (Raphael 2026-12-25)
        PStep.Choice("door", listOf("We don't have to go in.", "Take your time.", "Is somebody in there?")),
        PStep.If("door", 0, g("We do. The notes are in there, and you have to get home.")),
        PStep.If("door", 1, g("Thank you. I've always come here alone.")),
        PStep.If("door", 2, g("Mum and Dad.")),
        // Eyes closed, one breath, no words.
        PStep.Music(null, fadeMs = 1500),
        PStep.Bg("kamon_04", fadeMs = 450, cam = Cam(0.56f, 0.46f, 1.2f)),
        PStep.Sound(R.raw.pro_sfx_breath, 1f),
        PStep.Wait(3200),
        PStep.Touch("Open the door with her", 0.69f, 0.62f),
        PStep.Reel(1700, listOf(
            Cue.Sound(0, R.raw.pro_sfx_shutter, 1f), Cue.Jolt(0, 2f, 500, 40, 90),
            Cue.Look(0, Cam(0.72f, 0.5f, 1.7f), 1500, Move.IN),
            Cue.Black(700, 1f, 700),
            Cue.Loop(1300, "wind", R.raw.pro_amb_wind, WIND * 0.2f, 600)), bars = false),
        // Her parents (Raphael, build 554): heavy, quiet, no jokes. She says almost nothing; the player may ask, or not.
        // No music. The camera goes slowly over the two crystals, and for a few seconds there are no words at all.
        PStep.Reel(7600, listOf(
            Cue.Shot(0, "kamon_05", Cam(0.63f, 0.46f, 1.5f), Cam(0.5f, 0.5f, 1f), 14000, Move.SOFT, fx = setOf(Fx.DUST)),
            Cue.Black(0, 1f), Cue.Black(300, 0f, 2200), Cue.Loop(1800, "tick", R.raw.kds_crackle_loop_b, 0.32f, 3000)), bars = false),
        // In her dream she left the bakery shouting "I'm going, I'm goooone!". Here it is almost a whisper. Nothing points it out.
        PStep.Say("Gogo", "Mum... Dad... I'm home.", quiet = true),
        PStep.Wait(1200),
        n("Nobody answers."),
        n("The two crystals crackle softly. Nothing else makes a sound."),
        PStep.Loop("tick", R.raw.kds_crackle_loop_b, 0.15f, 4000),
        PStep.Ask("parents", listOf(
            PStep.Ask.Q("Are those... your parents?", g("Yes.")),
            // RAPHAEL (2026-12-27): she is convinced that they are alive. The night in this house (15) answers her second box.
            PStep.Ask.Q("Can they hear you?", g("I'm sure they can. They just never answer."), then = slow("At least... not while I'm awake."))), leave = "..."),
        // Every player gets this part: they didn't believe her outside Mr Genzo's house, and find out here. The last answer is RAPHAEL's (2026-12-27).
        PStep.Choice("in_village", listOf("The crystal you didn't want me to touch... was that a person too?")),
        g("Mrs Ume. She used to wave at me every morning."),
        PStep.Choice("all_of_them", listOf("All of them?")),
        g("Everyone."),
        PStep.Choice("so_genzo", listOf("So Mr Genzo...")),
        g("Yes, he's somewhere in his house too."),
        PStep.Look(Cam(0.62f, 0.48f, 1.35f), 9000),
        bowls(0.22f),  // lower than outside: the wind is almost gone, and the two crystals must stay easy to hear
        PStep.Wait(2400),
        // The reveal: what memorillusions do, and her eye. Raphael's text (2026-12-26). It answers "I'll show you later" in the
        // Atelier. She only knows this much: what really happened to her that night stays hidden.
        g("You asked me why memorillusions are dangerous."),
        g("This is what happens when you don't get out."),
        PStep.Choice("dream", listOf("So that dream, when I got here...")),
        g("Yes. That's how it started for them too."),
        g("Then one night, the crystal took everything. Everyone."),
        PStep.Wait(1200),
        PStep.Choice("but_you", listOf("Everyone but you. How?")),
        // RAPHAEL (2026-12-28), cleared by the challenge thread.
        g("The night it happened, Amasu and I were trying to find a spell to save everyone."),
        g("But I'm the only one he managed to save..."),
        slow("...I have no idea how. That whole night is a blur."),
        // The close-up of her crystal eye, with the soft swell of his magic-glow recording. The answers are given to her face.
        PStep.Music(null, fadeMs = 1500),  // silent from her eye to the notes
        PStep.Bg("close_20", fadeMs = 1100, dim = 0.3f, eyeGlow = true),
        PStep.Loop("glow", R.raw.pro_loop_glow, 0.6f, 1100),
        PStep.Wait(900),
        g("All I know is that my eye has been weird ever since."),
        PStep.Choice("green_eye", listOf("Weird? Green looks good on you.", "Weird? I think it looks nice.")),
        // RAPHAEL (2026-12-27): her laugh is soft and discreet, so there is no picture of her laughing. The camera is already back on the two
        // crystals, she is outside the picture, and his narration says what nobody sees.
        PStep.Loop("glow", null, fadeMs = 1400),
        PStep.Bg("kamon_05", fadeMs = 1400, cam = Cam(0.66f, 0.46f, 1.5f), fx = setOf(Fx.DUST)),
        PStep.Wait(500),
        PStep.Say("Gogo", "Haha! Thanks...", quiet = true),
        PStep.Sfx(R.raw.kds_cloth, 0.3f),
        n("She quickly wipes her eyes."),
        PStep.Wait(1200),
        g("They're still in there somewhere. I know I can save them."),
        PStep.Look(Cam(0.5f, 0.5f, 1f), 6000),
        PStep.Wait(1800),
        g("Thank you for being here."),
        PStep.Wait(3200),  // a silence before she gets to work
        g("The notes are under the floor."),

        // ======================================================================== 5. The files (the light turns, 6)
        // She wants to get to work. Working is how she holds herself together.
        PStep.Mark("The files"),
        // Her star seal on the hiding place, drawn by the player (2026-12-24): a quiet puzzle right before the dragon. The seal line
        // is Raphael's (2026-12-28). The Telescope is for Amasu; the camera goes down to the mat that hides the notes.
        g("I put a magic seal on the hiding place, just to be safe. Can you help me open it, please?"),
        g("The constellation is the Telescope. I picked it for Amasu."),
        g("Same as at the cave: I give it magic, and you draw."),
        PStep.Look(Cam(0.56f, 0.66f, 1.2f), 1800),
        PStep.Stars("house", "Tap the floor to draw the Telescope", 0.6f, 0.88f, signal = 5),
        PStep.Sfx(R.raw.kds_mat, 0.6f),
        PStep.Bg("fight_01", fadeMs = 1100, cam = Cam(0.45f, 0.32f, 1.35f), fx = setOf(Fx.DUST)),
        PStep.Loop("tick", R.raw.kds_crackle_loop_b, 0.35f, 2000),
        // The calm song (Raphael's "First Encounter (Polished)"): a small fade in, looping without a gap, and an 8 s fade out that starts
        // when she hands over the book, so it is gone before the book is touched.
        PStep.Music(R.raw.kds_mus_files, 0.5f, 1600),
        PStep.Look(Cam(0.52f, 0.52f, 1f), 7000),
        PStep.Wait(2200),
        g("Here they are. All of Amasu's notes."),
        PStep.Choice("files", listOf("You carried all of this here?", "Which one is about soup?")),
        // "Knowledge is power" is Raphael's.
        PStep.If("files", 0, g("On my back. Amasu always says knowledge is power. He never says how heavy it is.")),
        PStep.If("files", 1, g("That one. No, put it down! We'd be here all night.")),
        // One idea per box, and the text rests at each "..." (Raphael: take your time with the words).
        g("Every time I opened Amasu's notes, I was only looking for a way to help Mum and Dad."),
        g("I skipped everything else."),
        slow("So this time... we read everything."),
        slow("Well... except the soup."),
        PStep.Music(R.raw.kds_mus_files, 0.12f, 8000),  // stays on very softly (it keeps looping if the player waits at the book); the touch silences it
        g("Here. You take this one."),
        PStep.Stage(null, null),  // her portrait leaves with the calm: from the dragon on, she is in the paintings
        PStep.Look(Cam(0.55f, 0.66f, 1.15f), 1600),
        PStep.Touch("Open the book", 0.594f, 0.84f),
        // The finger touches the book and every sound stops.
        PStep.Reel(1500, listOf(
            Cue.Hit(0, R.raw.pro_sfx_paper_grab, 0.6f), Cue.Jolt(0, 0f, 1, 40, 100), Cue.Music(0, null, fadeMs = 400),
            Cue.Loop(500, "tick", null, fadeMs = 1500), Cue.Loop(500, "wind", null, fadeMs = 30)), bars = false),
        // No words (Raphael): the crystals' crackle grows louder and faster as the dragon comes (8 s, ends at its peak).
        PStep.Reel(5200, listOf(
            Cue.Sound(0, R.raw.kds_crackle_rise, 1f),
            Cue.Sound(0, R.raw.pro_sfx_influence_long, 0.8f),
            Cue.Shot(300, "fight_02", Cam(0.55f, 0.66f, 1.15f), Cam(0.45f, 0.36f, 1.2f), 4900, Move.SOFT, fadeMs = 2600, fx = setOf(Fx.EMBERS)),
            Cue.Loop(600, "rumble", R.raw.pro_amb_rumble, 0.35f, 3500),
            Cue.Quake(900, 1.5f, 3500), Cue.Jolt(2600, 0f, 1, 200, 50))),
        // Something flies over the house: four wing beats, each one closer.
        PStep.Loop("heart", R.raw.kds_heart, 0.6f, 800),
        PStep.Reel(5000, listOf(
            Cue.Shot(0, "fight_03", Cam(0.4f, 0.5f, 1.55f), Cam(0.4f, 0.2f, 1.45f), 2600, Move.SOFT, fx = setOf(Fx.EMBERS)),
            Cue.Hit(300, R.raw.kds_wing, 0.35f), Cue.Jolt(720, 3f, 400, 60, 60),
            Cue.Hit(1600, R.raw.kds_wing, 0.55f), Cue.Jolt(2020, 5f, 450, 90, 110),
            Cue.Hit(2800, R.raw.kds_wing, 0.8f), Cue.Jolt(3220, 8f, 500, 120, 170),
            Cue.Hit(3850, R.raw.kds_wing, 1f), Cue.Jolt(4270, 12f, 600, 180, 230))),
        // Whispered. She doesn't know what it is: she only recognises Hizan once she sees him.
        PStep.Say("Gogo", "{name}... don't move.", quiet = true, beats = true),
        PStep.Choice("above", listOf("What is that?")),
        PStep.Say("Gogo", "I don't know.", quiet = true),
        PStep.Reel(620, listOf(
            Cue.Shot(0, "fight_04", Cam(0.36f, 0.8f, 1.8f), Cam(0.52f, 0.42f, 1.08f), 520, fx = setOf(Fx.EMBERS)),
            Cue.Hit(0, R.raw.kds_whip, 0.8f), Cue.Jolt(60, 7f, 450))),
        shout("STAY INSIDE!"),
        PStep.Reel(1500, listOf(
            Cue.Hit(0, R.raw.pro_sfx_stairs, 0.8f),
            Cue.Look(0, Cam(0.8f, 0.4f, 1.6f), 900, Move.IN),
            Cue.Black(500, 1f, 500), Cue.Loop(500, "rumble", null, fadeMs = 700))),

        // ======================================================================== 6. The dragon (first contact, 7 to 9)
        // She sees a friend who died for her. She wants him to be alive, and she wants him to know her.
        PStep.Mark("The dragon"),
        // In pieces first (a wing, the tails, an eye), each between two blacks. Then silence. Then all of him.
        PStep.Reel(13200, listOf(
            // Raphael's "red crystal influence" sound (about 50% lower) plays over these close-ups in one crescendo, with one wing beat per close-up
            // under it (2026-12-23): no heartbeat, scrape or eye hits. It ends with the last black, then comes silence, then all of him.
            Cue.Black(0, 1f), Cue.Quake(0, 0f), Cue.Music(0, null, fadeMs = 500), Cue.Loop(0, "heart", null, fadeMs = 300),  // the walk's music and the wing-beat heartbeat stop
            Cue.Loop(0, "influence", R.raw.pro_sfx_influence_long, 0.0195f, 300),
            Cue.Loop(300, "influence", R.raw.pro_sfx_influence_long, 0.465f, 6000),
            Cue.Hit(1200, R.raw.kds_wing, 0.39f), Cue.Hit(3100, R.raw.kds_wing, 0.47f), Cue.Hit(5000, R.raw.kds_wing, 0.55f),
            Cue.Shot(1200, "fight_05", Cam(0.1f, 0.24f, 2.7f), Cam(0.17f, 0.28f, 2.5f), 1000, Move.LINEAR), Cue.Black(1200, 0f),
            Cue.Black(2050, 1f, 120),
            Cue.Shot(3100, "fight_05", Cam(0.5f, 0.84f, 2.4f), Cam(0.68f, 0.8f, 2.4f), 1000, Move.LINEAR), Cue.Black(3100, 0f),
            Cue.Black(4000, 1f, 120),
            Cue.Shot(5000, "fight_08", Cam(0.225f, 0.645f, 3.2f), Cam(0.225f, 0.645f, 2.7f), 1400, Move.LINEAR), Cue.Black(5000, 0f),
            Cue.Jolt(5000, 0f, 1, 250, 120), Cue.Black(6300, 1f, 120),
            Cue.Loop(6300, "influence", null, fadeMs = 60),
            Cue.Shot(7500, "fight_05", Cam(0.585f, 0.27f, 2.3f), Cam(0.5f, 0.45f, 1f), 5200, Move.OUT, fx = setOf(Fx.EMBERS)),
            Cue.Black(7500, 0f), Cue.Flash(7500, RED, 0.55f, 900),
            Cue.Jolt(7500, 20f, 2200, 900, 255), Cue.Quake(7500, 6f), Cue.Quake(9800, 2f, 2500),
            Cue.Music(8600, R.raw.kds_mus_fight, 0.5f, 900))),
        // Gogo from above: a slow climb from her hands to her face, without words. Then one.
        PStep.Reel(6800, listOf(
            Cue.Shot(0, "fight_06", Cam(0.5f, 0.93f, 1.08f), Cam(0.52f, 0.42f, 1.08f), 5600, Move.SOFT, fadeMs = 500),
            Cue.Music(0, R.raw.kds_mus_fight, 0.16f, 900), Cue.Loop(0, "heart", R.raw.kds_heart, 0.9f, 500),
            Cue.Quake(0, 1f, 600))),
        slow("Hizan... Is that you?"),
        g("It's me! It's Gogo!"),
        // His tail goes through the roof behind her and strikes her shield. It holds. From here on the camera stays outside, on
        // her: the room and her parents are never shown again in the fight (Raphael, build 554).
        // Raphael (2026-12-25): the camera follows Hizan's fly-by from left to right, over the roof he tears apart, then settles on
        // Gogo under the blue shield. Made inside fight_07: the tail's red streaks on the left, the broken timbers on the right.
        PStep.Reel(8100, listOf(
            Cue.Music(0, R.raw.kds_mus_fight, 0.6f, 500), Cue.Loop(0, "heart", null, fadeMs = 300),
            Cue.Shot(0, "fight_05", Cam(0.62f, 0.8f, 2f), Cam(0.36f, 0.7f, 1.5f), 620, Move.IN), Cue.Hit(120, R.raw.kds_whip, 1f, 0.8f),
            // His path: close on the top of fight_07, from the tail on the left to the torn house on the right. Pieces of roof fall all the way.
            Cue.Shot(620, "fight_07", Cam(0.21f, 0.17f, 2.4f), Cam(0.79f, 0.3f, 2.4f), 1700, Move.LINEAR, fx = setOf(Fx.DEBRIS, Fx.EMBERS)),
            Cue.Hit(600, R.raw.kds_wing, 0.8f, 0.8f), Cue.Hit(700, R.raw.kds_whip, 0.8f, 0.7f),
            Cue.Jolt(700, 8f, 500, 200, 180), Cue.Quake(700, 2.5f),
            // The roof gives way as the camera reaches the broken timbers: Raphael's "exploding building" recording (floraphonic, 2026-12-25),
            // its first blast on 1450. The file is turned down 10 dB after 0.4 s so his shield whoosh and the blow on the shield stay clear.
            Cue.Hit(1350, R.raw.kds_roof_collapse, 1f), Cue.Jolt(1450, 14f, 700, 250, 220), Cue.Quake(1450, 4f),
            // Then the camera pulls back to Gogo, and the blow lands on her shield. Every blow on the blue shield = kds_blow (the first hit of
            // Raphael's exploding-building recording) + his shield whoosh. kds_impact rang like a bell here (his verdict, 2026-12-25).
            Cue.Look(2320, Cam(0.52f, 0.48f, 1.04f), 520, Move.OUT),
            // The shield's answer (Raphael 2026-12-25): his sparkle whoosh and elemental spell at once, cut to end together, both peaks on the blow.
            Cue.Hit(1760, R.raw.kds_whoosh_hit, 0.5f), Cue.Hit(1535, R.raw.kds_elem, 0.45f),
            Cue.Hit(2260, R.raw.kds_blow, 1f), Cue.Flash(2320, BLUE, 0.75f, 700), Cue.Jolt(2320, 24f, 900, 350, 255), Cue.Quake(2320, 4f),
            Cue.Hit(4100, R.raw.kds_whip, 0.7f, 0.9f), Cue.Hit(3940, R.raw.kds_whoosh_hit, 0.35f), Cue.Hit(3715, R.raw.kds_elem, 0.35f), Cue.Hit(4440, R.raw.kds_blow, 0.85f, 0.94f), Cue.Flash(4500, BLUE, 0.5f, 600), Cue.Jolt(4500, 17f, 800, 250, 220),
            Cue.Look(4800, Cam(0.53f, 0.54f, 1.3f), 3000), Cue.Quake(5200, 1.5f, 1500))),

        // ======================================================================== 7. She begs him, the player is beside her
        // A slow push in on her; the shield shakes with every blow.
        PStep.Reel(4200, listOf(
            Cue.Music(0, R.raw.kds_mus_fight, 0.3f, 900),
            Cue.Look(0, Cam(0.54f, 0.67f, 1.5f), 4200, Move.SOFT),  // her face stays above the box
            Cue.Hit(1600, R.raw.kds_whip, 0.45f, 0.8f), Cue.Hit(1440, R.raw.kds_whoosh_hit, 0.25f), Cue.Hit(1215, R.raw.kds_elem, 0.25f), Cue.Hit(1940, R.raw.kds_blow, 0.6f, 1.04f), Cue.Flash(2000, BLUE, 0.35f, 500), Cue.Jolt(2000, 10f, 700, 200, 180))),
        shout("HIZAN, STOP! DON'T YOU REMEMBER ME?"),
        // One more blow. She turns, and sees that the player has followed her out: her face, close.
        PStep.Reel(2000, listOf(
            Cue.Hit(400, R.raw.kds_whip, 0.8f, 0.85f), Cue.Hit(240, R.raw.kds_whoosh_hit, 0.45f), Cue.Hit(15, R.raw.kds_elem, 0.45f), Cue.Hit(740, R.raw.kds_blow, 0.95f, 0.9f),
            Cue.Flash(800, BLUE, 0.6f, 600), Cue.Jolt(800, 16f, 800, 300, 230), Cue.Quake(800, 3f, 300),
            Cue.Quake(1700, 0f), Cue.Shot(1800, "fight_07", Cam(0.54f, 0.65f, 2.5f), Cam(0.54f, 0.645f, 2.25f), 480), Cue.Jolt(1800, 6f, 400))),
        shout("{NAME}!\nI TOLD YOU TO STAY INSIDE!"),
        PStep.Choice("inside", listOf("WHAT INSIDE?! THE ROOF IS GONE!")),
        // The battle drops out. A heartbeat, and the Red Crystal's influence growing louder over the whole shot (Raphael, build 554:
        // this sound in a crescendo, in place of the eye hits).
        PStep.Reel(7600, listOf(
            Cue.Music(0, null, fadeMs = 700), Cue.Loop(0, "shield", null, fadeMs = 700), Cue.Loop(0, "heart", R.raw.kds_heart, 0.9f, 600),
            Cue.Loop(0, "influence", R.raw.pro_sfx_influence_long, 0.0195f, 300),
            Cue.Loop(400, "influence", R.raw.pro_sfx_influence_long, 0.465f, 6300),
            Cue.Hit(600, R.raw.kds_wing, 0.39f), Cue.Hit(3000, R.raw.kds_wing, 0.47f), Cue.Hit(5000, R.raw.kds_wing, 0.55f),
            Cue.Loop(6700, "influence", null, fadeMs = 300),  // the sound is 7 s long: it ends before it could loop
            Cue.Shot(0, "fight_05", Cam(0.5f, 0.42f, 1f), Cam(0.52f, 0.42f, 1.12f), 3600, Move.LINEAR, fadeMs = 700, fx = setOf(Fx.EMBERS)),
            // First the head without a face, then both hands and their eyes.
            Cue.Shot(3000, "fight_08", Cam(0.66f, 0.24f, 1.7f), Cam(0.66f, 0.27f, 1.6f), 2200, Move.LINEAR, fadeMs = 600, fx = setOf(Fx.EMBERS)),
            Cue.Look(5000, Cam(0.5f, 0.62f, 1f), 1300, Move.SOFT),
            Cue.Jolt(5700, 0f, 1, 90, 90), Cue.Jolt(6300, 2f, 500, 150, 130))),
        // The player remembers what she said in front of the garden, and she has to say it again.
        PStep.Choice("dead_dragon", listOf("That's Hizan? But... you said he was dead.")),
        PStep.Say("Gogo", "He is.", quiet = true),
        g("The crystal took him too."),  // "the crystal took everything. Everyone." (Raphael), at her parents' house

        // ======================================================================== 8. The spell (10 out of 10)
        // She hopes it is leaving. The player has to tell her that it isn't.
        PStep.Mark("The spell"),
        PStep.Reel(3600, listOf(
            Cue.Loop(0, "heart", null, fadeMs = 300), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.8f, 600),
            Cue.Hit(0, R.raw.kds_wing, 1f), Cue.Jolt(420, 9f, 600, 120, 170), Cue.Black(300, 1f, 350),
            Cue.Hit(1300, R.raw.kds_wing, 0.55f), Cue.Hit(2500, R.raw.kds_wing, 0.3f),
            Cue.Shot(1500, "fight_09", Cam(0.617f, 0.58f, 1.55f), Cam(0.617f, 0.62f, 2.1f), 3400, Move.SOFT, fx = setOf(Fx.TOWER, Fx.EMBERS)),
            Cue.Black(1500, 0f, 700))),
        slow("It's leaving... I think it's leaving."),
        PStep.Reel(SPELL_END + 1300, listOf<Cue>(
            Cue.Shot(0, "fight_09", Cam(0.617f, 0.62f, 2.1f), Cam(0.617f, 0.6f, 2.0f), 3000, Move.LINEAR, fx = setOf(Fx.TOWER, Fx.EMBERS)),
            // The ten rings play alone (Raphael: the song under them hides the ring sounds). The battle song enters, with its first hit, once
            // the tenth ring sound has died away, and plays with no cut until the beam lands (see "The dome"). It loops.
            Cue.Music(SPELL_AT + SONG_IN, R.raw.kds_mus_battle, 0.8f, 30),
            // The camera climbs with the rings.
            Cue.Look(SPELL_AT + 1800, Cam(0.617f, 0.53f, 1.7f), 1600, Move.OUT),
            Cue.Look(SPELL_AT + 3600, Cam(0.6f, 0.46f, 1.4f), 2200, Move.OUT),
            Cue.Look(SPELL_AT + 6000, Cam(0.55f, 0.36f, 1.12f), 2600, Move.OUT),
            Cue.Look(SPELL_AT + 9000, Cam(0.55f, 0.42f, 1f), 1400, Move.OUT),
            Cue.Quake(SPELL_AT, 1f), Cue.Quake(SPELL_AT + 3600, 2.5f, 2400), Cue.Quake(SPELL_AT + 6000, 5f, 3000), Cue.Quake(SPELL_AT + 9000, 9f, 3600),
            Cue.Loop(SPELL_AT, "rumble", R.raw.pro_amb_rumble, 0.15f, 500), Cue.Loop(SPELL_AT + 6000, "rumble", R.raw.pro_amb_rumble, 0.6f, 5000),
            Cue.Blaze(SPELL_AT + 9000, 700), Cue.Flash(SPELL_AT + 9000, RED, 0.45f, 900),
            // His power charges from the first ring to the last moment (Raphael's sound, cut to the length of the spell). It dips under each
            // ring: the rings stay in front.
            Cue.Sound(SPELL_AT, R.raw.kds_charge, 0.65f),
            // His dark spell (Raphael's sound) lies under the rings while they pile up. It climbs with them, dips under each one, and gives
            // way when the song enters.
            Cue.Sound(SPELL_AT, R.raw.kds_dark, 1f),
            // Everything pulls back toward him while the cymbal climbs...
            Cue.Sound(SPELL_END - 3750, R.raw.pro_sfx_cut, 0.8f),
            Cue.Look(SPELL_END - 2300, Cam(0.617f, 0.62f, 1.9f), 2300, Move.IN),
            // ...and stops. No sound, no movement. The whole spell is lit (the painting as it is), waiting.
            // The ambience stops and the song dips slightly under the dialogue; it never stops.
            Cue.Loop(SPELL_END, "rumble", null, fadeMs = 60), Cue.Loop(SPELL_END, "wind", null, fadeMs = 60), Cue.Loop(SPELL_END, "shield", null, fadeMs = 60),
            Cue.Loop(SPELL_END, "heart", null, fadeMs = 60), Cue.Music(SPELL_END, R.raw.kds_mus_battle, 0.72f, 900), Cue.Quake(SPELL_END, 0f, 0),
            Cue.Shot(SPELL_END + 40, "fight_09", Cam(0.617f, 0.62f, 1.9f), Cam(0.617f, 0.62f, 1.9f), 0, fx = setOf(Fx.EMBERS)),
            Cue.Loop(SPELL_END + 700, "heart", R.raw.kds_heart, 0.9f, 300))
            + RINGS.mapIndexed { i, t -> Cue.Ring(SPELL_AT + t, i + 1) }
            + RINGS.mapIndexed { i, t -> Cue.Hit(SPELL_AT + t, R.raw.kds_ring, 0.55f + 0.045f * i, 0.8f + 0.09f * i) }
            + RINGS.mapIndexed { i, t -> Cue.Jolt(SPELL_AT + t, 2f + i, 420, 60L + 14 * i, 70 + 18 * i) }),
        PStep.Choice("run", listOf("It's NOT leaving! Gogo, we have to run!")),
        g("I can't! Mum and Dad are in there!"),
        shout("GET BEHIND ME!"),

        // ======================================================================== 9. The dome (10)
        // There is one thing left to ask, and one friend left to ask it of.
        PStep.Mark("The dome"),
        PStep.Reel(3600, listOf(
            Cue.Loop(0, "heart", null, fadeMs = 60), Cue.Music(0, R.raw.kds_mus_battle, 0.8f, 500),
            // He fires.
            Cue.Shot(0, "fight_10", Cam(0.17f, 0.22f, 2.6f), Cam(0.52f, 0.5f, 1f), 520, Move.OUT),
            Cue.Hit(0, R.raw.kds_beam_cast, 1f), Cue.Flash(0, WHITE, 0.95f, 700),
            Cue.Jolt(0, 26f, 1700, 1300, 255), Cue.Quake(0, 9f),
            Cue.Loop(400, "rumble", R.raw.pro_amb_rumble, 0.6f, 800),
            Cue.Look(600, Cam(0.72f, 0.7f, 1.5f), 1000, Move.IN),
            // Her hand, two gold rings, then down to her face. This painting is drawn from very low: the camera never goes under
            // her belt (y + 0.5 / zoom stays below 0.65, on every screen shape).
            Cue.Shot(1500, "fight_11", Cam(0.45f, 0.15f, 2.5f), Cam(0.5f, 0.42f, 2.2f), 1900, Move.SOFT, fx = setOf(Fx.GOLD, Fx.HAND)),
            Cue.Shine(1500, 1f, 900), Cue.Quake(1500, 4f, 500), Cue.Flash(1500, GOLD, 0.4f, 700),
            // "I have a spell cast for her hand risen casting the spell" (Raphael, 2026-12-24). The beam and the song step back for it.
            Cue.Hit(1350, R.raw.kds_cast, 0.85f), Cue.Loop(1500, "shield", R.raw.kds_shield, 0.35f, 600),
            Cue.Music(1250, R.raw.kds_mus_battle, 0.5f, 500), Cue.Music(3000, R.raw.kds_mus_battle, 0.72f, 800))
            // The spell gathers in her hand.
            + (0 until 9).map { Cue.Jolt(1600 + 130 * it, 0f, 1, 36, 60 + 14 * it) }),
        // Raphael, 2026-12-24: she announces it, "something like: I can reactivate Hizan's magic! One more time!"
        // It is what she said in front of the garden ("his magic is still in the ground"). "Wake" is only for people.
        g("The garden! His magic is still in there!"),
        PStep.Reel(2300, listOf(
            Cue.Look(0, Cam(0.46f, 0.16f, 2f), 480, Move.OUT),
            Cue.Shot(560, "fight_12", Cam(0.46f, 0.86f, 2.6f), Cam(0.46f, 0.84f, 2.3f), 700, Move.OUT, fx = setOf(Fx.GOLD, Fx.PALM)),
            Cue.Look(1150, Cam(0.53f, 0.58f, 1.06f), 1000, Move.SOFT),
            // "A clap reverb when she slams her hand paired very shortly after with the elemental spell" (Raphael, 2026-12-24).
            Cue.Hit(550, R.raw.kds_clap, 1f), Cue.Hit(620, R.raw.kds_elem, 0.85f),
            Cue.Music(0, R.raw.kds_mus_battle, 0.42f, 450), Cue.Music(1500, R.raw.kds_mus_battle, 0.85f, 900),
            Cue.Flash(560, GOLD, 0.8f, 700), Cue.Jolt(560, 22f, 900, 300, 255), Cue.Quake(560, 6f, 200), Cue.Jolt(900, 0f, 1, 500, 150))),
        shout("HIZAN! PLEASE! ONE MORE TIME!"),
        // The gold runs into the ground, and the beam arrives.
        PStep.Reel(6200, listOf(
            Cue.Look(0, Cam(0.46f, 0.88f, 1.9f), 900, Move.IN), Cue.Shine(0, 2f, 800), Cue.Music(0, R.raw.kds_mus_battle, 0.85f, 600),
            Cue.Loop(100, "shield", R.raw.kds_shield, 0.8f, 500),
            Cue.Shot(900, "fight_13", Cam(0.16f, 0.14f, 1.5f), Cam(0.74f, 0.6f, 1.25f), 900, Move.IN),
            Cue.Hit(860, R.raw.kds_beam, 1f, 0.9f), Cue.Flash(900, RED, 0.5f, 600), Cue.Quake(900, 10f, 200),
            // It lands.
            Cue.Flash(1800, WHITE, 0.85f, 900), Cue.Hit(1700, R.raw.kds_roof_collapse, 1f), Cue.Hit(1900, R.raw.kds_roof, 0.9f, 0.7f),  // his exploding building, blast on 1800
            Cue.Jolt(1800, 30f, 2400, 1700, 255), Cue.Quake(1800, 14f, 100),
            Cue.Look(1850, Cam(0.5f, 0.74f, 1f), 2000, Move.OUT),
            // The song goes down under the white, so that the silence that follows is not a cut.
            Cue.Flood(3500, 1300), Cue.Loop(3600, "shield", null, fadeMs = 900), Cue.Music(3300, null, fadeMs = 1500),
            // White, and not one sound.
            Cue.Silence(4900), Cue.Quake(4900, 0f, 0))),
        // The white leaves. The house is the only thing still standing in a crater.
        PStep.Reel(14600, listOf(
            Cue.Flash(0, WHITE, 1f, 4200),
            Cue.Shot(0, "fight_14", Cam(0.5f, 0.5f, 1f), Cam(0.5f, 0.5f, 1f), 0, fx = setOf(Fx.DOME)),
            Cue.Shine(0, 1f), Cue.Loop(1200, "wind", R.raw.pro_amb_wind, WIND, 3500),
            Cue.Look(3800, Cam(0.69f, 0.6f, 2.3f), 8600, Move.SOFT),
            Cue.Loop(4200, "shield", R.raw.kds_shield, 0.16f, 4000),
            // Then it cracks, and it breaks. The glass sound breaks twice, 1.5 s apart: the second one is on the cut.
            Cue.Ring(11500, 1), Cue.Hit(11500, R.raw.kds_scrape, 0.5f, 1.9f), Cue.Jolt(11500, 2f, 300, 40, 90), Cue.Shine(11500, 0.4f, 90), Cue.Shine(11800, 0.8f, 300),
            Cue.Ring(13100, 2), Cue.Hit(13100, R.raw.pro_sfx_glass, 0.9f), Cue.Jolt(13100, 6f, 400, 90, 150), Cue.Shine(13100, 0.2f, 90),
            Cue.Ring(13800, 3), Cue.Jolt(13800, 4f, 300, 60, 120),
            Cue.Shine(13700, 2.2f, 900), Cue.Look(13300, Cam(0.69f, 0.6f, 2.7f), 1300, Move.IN))),

        // ======================================================================== 10. Her arm (from 10 to silence)
        // Raphael's second version, with his 12 pictures (2026-12-26). The light of the dome is in her arm: it blazes, then it goes inside.
        // She knows. The camera goes to her side, and she thinks of her parents, then of the player.
        PStep.Mark("Her arm"),
        PStep.Reel(9400, listOf(
            Cue.Shot(0, "fight_15a", Cam(0.42f, 0.68f, 2.3f), Cam(0.47f, 0.49f, 1.04f), 2600, Move.OUT, fx = setOf(Fx.GOLD, Fx.ARM_FRONT)),
            Cue.Flash(0, GOLD, 0.8f, 1100), Cue.Jolt(0, 22f, 1200, 500, 255), Cue.Shine(0, 1.8f),
            Cue.Hit(0, R.raw.kds_elem, 0.5f),
            Cue.Loop(0, "shield", null, fadeMs = 900), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.25f, 400),
            Cue.Sound(1500, R.raw.pro_sfx_breath, 0.9f),
            // The light goes into her arm, in two steps. His magic dissipating effect goes with it.
            Cue.Sound(2500, R.raw.kds_dissipate, 1f), Cue.Shine(2600, 0.3f, 4200),
            Cue.Shot(2800, "fight_15b", Cam(0.47f, 0.49f, 1.04f), Cam(0.47f, 0.49f, 1.04f), 0, fadeMs = 1500, fx = setOf(Fx.GOLD, Fx.ARM_FRONT)),
            Cue.Shot(4800, "fight_15c", Cam(0.47f, 0.49f, 1.04f), Cam(0.47f, 0.49f, 1.04f), 0, fadeMs = 1600, fx = setOf(Fx.GOLD, Fx.ARM_FRONT)),
            // Down to what is left under her skin.
            Cue.Look(6500, Cam(0.42f, 0.70f, 2.1f), 2300, Move.SOFT))
            // It crawls under the skin: small ticks in the hand, weaker and weaker.
            + (0 until 14).map { Cue.Jolt(2700 + 260 * it, 0f, 1, 40, 170 - 10 * it) }),
        PStep.Choice("arm", listOf("Gogo... your arm.")),
        // From the side. One beat of its wings, far away: it is still up there.
        PStep.Reel(2600, listOf(
            Cue.Shot(0, "fight_16b", Cam(0.47f, 0.49f, 1.04f), Cam(0.50f, 0.36f, 1.5f), 2600, Move.SOFT, fadeMs = 700, fx = setOf(Fx.GOLD, Fx.ARM_BACK)),
            Cue.Music(300, R.raw.pro_music_letter, 0.42f, 2500), Cue.Shine(0, 0.5f, 900),
            Cue.Hit(1300, R.raw.kds_wing, 0.4f), Cue.Loop(1300, "rumble", R.raw.pro_amb_rumble, 0.2f, 1500))),
        // Both lines are RAPHAEL's (2026-12-26).
        slow("Please, {name}... make sure my parents are okay..."),
        PStep.Reel(2200, listOf(
            Cue.Shot(0, "fight_17b", Cam(0.50f, 0.36f, 1.5f), Cam(0.50f, 0.36f, 1.5f), 0, fadeMs = 1500, fx = setOf(Fx.GOLD, Fx.ARM_BACK)))),
        // "The player cannot skip it, it has a locked timer, and after 6 seconds of displaying the last word the arm exploding scene
        // flashes." She stops in the middle of the word. The music leaves, her heart runs, the light comes back up in her arm. His ice
        // recording cracks and hits at 5.46 s; his cinematic reverse climbs from 3.7 s and stops dead on its loudest point: the burst.
        PStep.Say("Gogo", "I'm sorry, I really wish I could have shown you arou...", beats = true, lock = LAST_WORD, cues = listOf<Cue>(
            Cue.Music(0, null, fadeMs = 1500), Cue.Loop(0, "wind", null, fadeMs = 1800),
            Cue.Look(300, Cam(0.52f, 0.36f, 2.3f), LAST_WORD - 300, Move.SOFT),
            Cue.Shine(1000, 1.6f, 4200), Cue.Shine(LAST_WORD - 540, 3.4f, 500),
            Cue.Loop(1500, "rumble", R.raw.pro_amb_rumble, 0.6f, 4200), Cue.Quake(2600, 6f, 3300),
            Cue.Hit(LAST_WORD - SHATTER, R.raw.kds_ice, 1f), Cue.Hit(LAST_WORD - 2320, R.raw.kds_suck_rise, 0.6f),
            Cue.Jolt(LAST_WORD - SHATTER + 900, 3f, 160, 30, 120), Cue.Jolt(LAST_WORD - SHATTER + 1060, 5f, 200, 40, 170),
            Cue.Jolt(LAST_WORD - SHATTER + ICE, 12f, 540, 500, 235), Cue.Flash(LAST_WORD - SHATTER + ICE, GOLD, 0.45f, 450))
            // Her heart, faster and faster, until the ice covers it. The gold light beats with it, never more than twice a second.
            + listOf(500, 1500, 2350, 3050, 3650, 4150, 4600).flatMapIndexed { i, t -> listOf(Cue.Hit(t, R.raw.kds_heart, 0.5f + 0.07f * i), Cue.Jolt(t, 0f, 1, 90, 90 + 20 * i), Cue.Flash(t, GOLD, 0.08f + 0.035f * i, 420)) }),
        // White. The glass of the chandelier, and the first half second of the exploding building under it. Then no sound at all.
        PStep.Reel(7250, listOf<Cue>(
            Cue.Shot(0, "fight_18b", Cam(0.40f, 0.40f, 1.4f), Cam(0.48f, 0.38f, 1f), 900, Move.OUT), Cue.Flash(0, WHITE, 1f, 700),
            Cue.Hit(0, R.raw.kds_shatter, 1f), Cue.Hit(0, R.raw.kds_blow, 0.9f),
            Cue.Loop(0, "wind", null, fadeMs = 60), Cue.Loop(0, "rumble", null, fadeMs = 60), Cue.Music(0, null, fadeMs = 60),
            Cue.Quake(0, 0f, 0), Cue.Shine(0, 0f), Cue.Jolt(0, 24f, 900, 700, 255),
            Cue.Look(900, Cam(0.47f, 0.38f, 1.05f), 5000, Move.LINEAR),
            Cue.Black(4250, 1f, 1800))
            // The pieces of glass, fewer and weaker.
            + listOf(800, 890, 1000, 1140, 1320).mapIndexed { i, t -> Cue.Jolt(t, 0f, 1, 24, 130 - 22 * i) }),

        // ======================================================================== 11. She is dead (from silence)
        // Raphael, 2026-12-24: "She's dead. The player puts pressure on her wound. We make the player press on the screen for a long
        // time, lots of haptic feedback." Then his script of the four presses, with the player's two shouts between them. The colours
        // have left the picture. Dad's letter music comes in out of the silence.
        // From here to the end, his pictures with simple cuts and slow pans (Raphael: "don't go crazy on the animation"). She can't speak,
        // so there is no narration over her: the player is the one who talks (Raphael, 2026-12-23 and 2026-12-25).
        PStep.Mark("Her wound"),
        PStep.Drain(0.8f, 0),
        PStep.Reel(10600, listOf(
            Cue.Black(0, 1f), Cue.Loop(400, "wind", R.raw.pro_amb_wind, WIND * 0.3f, 3500),
            Cue.Music(1200, R.raw.pro_music_letter, 0.55f, 3500),
            // Her two eyes, open. Neither of them looks at anything. Then the arm that is gone.
            Cue.Shot(1200, "fight_19", Cam(0.36f, 0.47f, 2.7f), Cam(0.35f, 0.50f, 2.3f), 4300, Move.LINEAR, fx = setOf(Fx.WOUND)),
            Cue.Shine(1200, 0f), Cue.Black(1200, 0f, 2600),
            Cue.Look(5500, Cam(0.43f, 0.85f, 1.9f), 2400, Move.SOFT),
            Cue.Look(8800, Cam(0.40f, 0.60f, 1.3f), 1800, Move.SOFT))),
        PStep.Choice("breath", listOf("No. No, no, no... Gogo!")),
        PStep.Look(Cam(0.5f, 0.62f, 1f), 1300),
        PStep.Wait(1300),
        // The presses: see hold() in Prologue.kt.
        PStep.Hold(PRESS, LIFTED, WOUND_X, WOUND_Y, 4500, press = 1, from = 0f, to = 0.18f),
        PStep.Wait(700),
        PStep.Choice("wake", listOf("WAKE UP! PLEASE! DON'T DIE ON ME!")),
        PStep.Look(Cam(0.49f, 0.615f, 1.04f), 700),
        PStep.Hold(PRESS, LIFTED, WOUND_X, WOUND_Y, 5200, press = 2, from = 0.18f, to = 0.45f),
        PStep.Wait(1300),
        PStep.Choice("back", listOf("PLEASE COME BACK!")),
        PStep.Look(Cam(0.48f, 0.63f, 1.08f), 700),
        PStep.Hold(PRESS, LIFTED, WOUND_X, WOUND_Y, 4600, press = 3, from = 0.45f, to = 0.72f),
        // The last press: "you hear the spell being charged again, and the circles piling up again, you just hear their sound" (Raphael,
        // 2026-12-24). It plays only once, and Dad's music goes down under it.
        PStep.Music(R.raw.pro_music_letter, 0.15f, 4000),
        PStep.Hold(PRESS, LIFTED, WOUND_X, WOUND_Y, 6300, press = 4, from = 0.72f, to = 1f, rings = FAR_RINGS),

        // ======================================================================== 12. She comes back (10)
        // "Sudden bright green flash burst of light, accelerated heartbeat sound. Healing and lightning magic sound plays. Illustration with
        // her arm fixed shows up paired with the sound of course. A little moment of silence and [Fight music fades back in]." (Raphael)
        PStep.Mark("She comes back"),
        PStep.Drain(0f, 0),
        PStep.Reel(BURST + ARM[2] + 2400, listOf<Cue>(
            // The light has reached her eye: the camera dives into it while the healing sound climbs (it bursts 1.6 s in).
            Cue.Sound(0, R.raw.kds_heal, 1f), Cue.Music(0, null, fadeMs = 1300), Cue.Loop(BURST - 200, "dark", null, fadeMs = 250),
            Cue.Look(0, Cam(0.374f, 0.40f, 3f), BURST, Move.IN), Cue.Shine(0, 2.6f, BURST), Cue.Quake(0, 6f, 200),
            // Her arm comes back piece by piece (Raphael's four pictures, 2026-12-26). The first one is drawn a little larger and further
            // right: its camera makes up for it, so that she doesn't jump when it melts into the second.
            Cue.Shot(BURST, "fight_20a", Cam(0.478f, 0.479f, 1.126f), Cam(0.478f, 0.479f, 1.126f), 0, fx = setOf(Fx.GOLD)),
            Cue.Flash(BURST, GREEN, 1f, 1500), Cue.Shine(BURST, 0f), Cue.Quake(BURST, 1.5f, 900), Cue.Jolt(BURST, 16f, 1200, 900, 255),
            Cue.Shot(BURST + ARM[0], "fight_20b", ARM_CAM, ARM_CAM, 0, fadeMs = 700, fx = setOf(Fx.GOLD)),
            Cue.Shot(BURST + ARM[1], "fight_20c", ARM_CAM, ARM_CAM, 0, fadeMs = 700, fx = setOf(Fx.GOLD)),
            // It closes: his reverse sound pulls the last piece in, his elemental spell lands on it, and we see all of her.
            Cue.Hit(BURST + ARM[2] - 2320, R.raw.kds_suck_rise, 0.4f),
            Cue.Shot(BURST + ARM[2], "fight_20d", ARM_CAM, Cam(0.5f, 0.42f, 1f), 1300, Move.OUT, fadeMs = 350, fx = setOf(Fx.GOLD)),
            Cue.Hit(BURST + ARM[2] - 100, R.raw.kds_elem, 0.8f), Cue.Flash(BURST + ARM[2], GOLD, 0.6f, 1300), Cue.Jolt(BURST + ARM[2], 14f, 1000, 600, 240),
            Cue.Quake(BURST + ARM[2] + 600, 0f, 1500))
            // Each piece: his magic glow, a little light, a knock in the hand.
            + ARM.take(2).flatMap { listOf(Cue.Hit(BURST + it - 600, R.raw.pro_sfx_glow_swell, 0.8f), Cue.Flash(BURST + it, GOLD, 0.3f, 700), Cue.Jolt(BURST + it, 7f, 500, 260, 200)) }
            // Her heart races into the burst, then slows down and stays.
            // The phone never stops shaking until the burst.
            + listOf(0, 440, 880, 1320).flatMapIndexed { i, t -> listOf(Cue.Hit(t, R.raw.kds_heart, 1f), Cue.Jolt(t, 6f, 260, if (i < 3) 430 else 240, 195 + 20 * i)) }
            + listOf(0, 440, 880).map { Cue.Flash(it, GREEN, 0.45f, 420) }
            + listOf(560, 1120, 1760, 2500, 3340, 4280, 5320).mapIndexed { i, t -> Cue.Hit(BURST + t, R.raw.kds_heart, 0.85f - 0.09f * i) }
            + (0 until 22).map { Cue.Jolt(BURST + ARM[1] + 420 + 80 * it, 0f, 1, 34, 60 + 7 * it) }.filter { it.at < BURST + ARM[2] }),
        // The short silence. Then one breath. No box: she comes back without a word, and the pictures run on until she stands.
        PStep.Reel(3400, listOf(
            Cue.Loop(0, "wind", null, fadeMs = 500), Cue.Look(0, Cam(0.38f, 0.32f, 1.9f), 3400, Move.SOFT),
            Cue.Sound(1900, R.raw.kds_breath, 0.3f), Cue.Jolt(1950, 0f, 1, 240, 110), Cue.Music(2400, R.raw.kds_mus_battle, 0.85f, 4500))),
        // She gets up: from her boots to her face, slowly, and her green eye flashes when the camera reaches it (Raphael, 2026-12-26).
        // His magic glow swells into the flash, his elemental spell peaks on it (0.9 s in).
        PStep.Reel(7400, listOf(
            Cue.Shot(0, "fight_21b", Cam(0.5f, 0.90f, 2.4f), Cam(0.5f, 0.88f, 2.3f), 1100, Move.LINEAR, fx = setOf(Fx.GOLD)),
            Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND, 600),
            Cue.Flash(0, GOLD, 0.6f, 900), Cue.Hit(0, R.raw.kds_land, 1f, 0.8f), Cue.Jolt(0, 18f, 900, 420, 255), Cue.Quake(0, 1.5f, 600),
            Cue.Look(1100, Cam(0.515f, 0.18f, 2.3f), 3500, Move.SOFT),
            Cue.Hit(3900, R.raw.pro_sfx_glow_swell, 1f), Cue.Hit(3700, R.raw.kds_elem, 0.7f),
            Cue.Flash(4600, GREEN, 0.95f, 1500), Cue.Jolt(4600, 18f, 1400, 900, 255), Cue.Quake(4600, 5f, 100),
            Cue.Look(5500, Cam(0.5f, 0.38f, 1.05f), 1100, Move.OUT), Cue.Quake(5600, 1.5f, 1200))),
        PStep.Choice("alive", listOf("You're alive! Your arm! How did you... Never mind, RUN!")),
        // The four lines of the trance and the player's two shouts are RAPHAEL's (2026-12-24). He wrote them as two lines of hers, then two
        // shouts: here each of her lines answers the shout before it ("RUN!" / "I'm not running away." / "PLEASE RUN!" / "This is my home.").
        ley("I'm not running away.", "Osir venath dural."),
        PStep.Choice("runes", listOf("I CAN'T UNDERSTAND A WORD YOU'RE SAYING! PLEASE RUN!")),
        // Behind her second line, Hizan's next attack is charging: red light, and the ground trembles.
        PStep.Loop("rumble", R.raw.pro_amb_rumble, 0.35f, 2500),
        PStep.Red(0.8f, 3500),
        PStep.Quake(2.5f, 2500),
        ley("This is my home.", "Thal osema nir."),
        // He opens his hands and charges (Raphael's power sound, held for as long as the player takes to answer).
        PStep.Reel(2600, listOf(
            Cue.Shot(0, "fight_08", Cam(0.225f, 0.63f, 2.5f), Cam(0.225f, 0.62f, 2.3f), 900, Move.LINEAR, fx = setOf(Fx.EMBERS)),
            Cue.Red(0, 0f), Cue.Loop(0, "wind", null, fadeMs = 300), Cue.Loop(0, "charge", R.raw.kds_charge_loop, 0.5f, 1800),
            Cue.Music(0, R.raw.kds_mus_battle, 0.45f, 900),  // the song goes down: the charge is what matters
            Cue.Hit(0, R.raw.kds_roar, 0.9f, 0.9f), Cue.Flash(0, RED, 0.6f, 800), Cue.Jolt(0, 10f, 900, 500, 220), Cue.Quake(0, 3f, 200),
            Cue.Look(900, Cam(0.5f, 0.51f, 1f), 900, Move.OUT))),
        PStep.Choice("charge", listOf("IT'S CHARGING ANOTHER ATTACK!!!")),

        // ======================================================================== 13. The giant shield (10 out of 10)
        // "The dragon fires another beam. She makes a giant fucking massive shield."
        PStep.Mark("The giant shield"),
        PStep.Reel(CHARGE + 7000, listOf<Cue>(
            // The charge climbs to the top and he fires on it: everything shakes harder and harder, and the camera ends in the eye of his palm.
            Cue.Sound(0, R.raw.kds_charge_fast, 0.9f), Cue.Loop(300, "charge", null, fadeMs = 1500),
            Cue.Look(0, Cam(0.42f, 0.55f, 1.15f), 2700, Move.SOFT), Cue.Look(2700, Cam(0.225f, 0.63f, 2.6f), CHARGE - 2700, Move.IN),
            Cue.Red(0, 0.75f, CHARGE), Cue.Quake(0, 9f, CHARGE),
            // The second beam, fired like the first one.
            Cue.Shot(CHARGE, "fight_10", Cam(0.17f, 0.22f, 2.6f), Cam(0.52f, 0.5f, 1f), 520, Move.OUT), Cue.Red(CHARGE, 0f),
            Cue.Music(CHARGE, R.raw.kds_mus_battle, 0.85f, 400),
            Cue.Hit(CHARGE, R.raw.kds_beam, 0.85f), Cue.Flash(CHARGE, WHITE, 0.9f, 700), Cue.Jolt(CHARGE, 26f, 1700, 1300, 255), Cue.Quake(CHARGE, 9f, 100),
            Cue.Loop(CHARGE + 300, "rumble", R.raw.pro_amb_rumble, 0.45f, 600), Cue.Look(CHARGE + 600, Cam(0.72f, 0.7f, 1.5f), 1000, Move.IN),
            // The beam is coming, and she closes her eyes and lifts her palms (Raphael: "almost in a meditative state before going BOOM").
            // Everything goes away but her heart, slow, and his singing bowl. Only the red light on her says what is coming.
            Cue.Shot(CHARGE + 1600, "fight_21b", CALM_CAM, CALM_CAM, 0, fx = setOf(Fx.GOLD)),
            Cue.Red(CHARGE + 1600, 0.5f), Cue.Quake(CHARGE + 1600, 3f, 100),
            Cue.Music(CHARGE + 1900, R.raw.kds_mus_battle, 0f, 1300), Cue.Loop(CHARGE + 2000, "rumble", R.raw.pro_amb_rumble, 0.06f, 1200),
            Cue.Red(CHARGE + 2300, 0f, 1200), Cue.Quake(CHARGE + 2300, 0f, 900),
            Cue.Shot(CHARGE + 2400, "fight_21c", CALM_CAM, CALM_CAM, 0, fadeMs = 1500, fx = setOf(Fx.GOLD)),
            Cue.Sound(CHARGE + 2500, R.raw.kds_bowl, 0.6f), Cue.Hit(CHARGE + 2700, R.raw.kds_cloth, 0.25f, 0.9f),
            Cue.Look(CHARGE + 3900, Cam(0.5f, 0.34f, 1.35f), 3300, Move.SOFT), Cue.Red(CHARGE + 5200, 0.7f, 2000))
            + listOf(3300, 4600, 5900).flatMap { listOf(Cue.Hit(CHARGE + it, R.raw.kds_heart, 0.45f), Cue.Jolt(CHARGE + it, 0f, 1, 90, 90)) }
            // Ticks in the hand, closer and closer.
            + CHARGE_TICKS.mapIndexed { i, t -> Cue.Jolt(t, 0f, 1, 40, 70 + 185 * i / CHARGE_TICKS.lastIndex) }),
        // "I also want her to say something when she casts the shield." (Raphael)
        // It goes on by itself: nothing holds the shield back.
        leySpell("Repel!", "Koraen!").copy(lock = 450),
        // 3.6 s on the picture: no box holds it any more.
        PStep.Reel(CAST + 3600, listOf(
            // She casts: the sparkle whoosh (Raphael) climbs on her face...
            Cue.Hit(0, R.raw.kds_shield_cast, 0.55f), Cue.Look(0, Cam(0.5f, 0.2f, 2.4f), CAST, Move.IN), Cue.Jolt(0, 0f, 1, CAST.toLong(), 120),
            Cue.Music(CAST - 100, R.raw.kds_mus_battle, 0.85f, 150), Cue.Hit(CAST, R.raw.kds_roof_collapse, 1f),
            // ...and the shield is there, right in the player's face, then from behind her: the beam lands on it.
            Cue.Shot(CAST, "fight_23", Cam(0.506f, 0.36f, 3.2f), Cam(0.506f, 0.37f, 2.7f), 500, Move.LINEAR), Cue.Look(CAST + 500, Cam(0.5f, 0.62f, 1f), 1100, Move.OUT), Cue.Red(CAST, 0f),
            Cue.Flash(CAST, WHITE, 0.95f, 500), Cue.Hit(CAST + 80, R.raw.kds_roof, 0.4f, 0.7f),
            // The beam pushes on the shield: his elemental spell and lightning magic 2 at once (Raphael 2026-12-25), both peaks 0.8 s in.
            Cue.Hit(CAST - 300, R.raw.kds_elem, 1f), Cue.Hit(CAST - 300, R.raw.kds_lightning, 1f),
            Cue.Loop(CAST, "shield", R.raw.kds_shield, 0.5f, 200), Cue.Jolt(CAST, 32f, 2300, 1900, 255), Cue.Quake(CAST, 12f, 60), Cue.Quake(CAST + 700, 4f, 1500))),
        // How big it is, seen from the side: down to its foot, where the temple gates are tiny, then back up.
        PStep.Reel(5600, listOf(
            Cue.Shot(0, "fight_22", Cam(0.60f, 0.56f, 1.7f), Cam(0.5f, 0.58f, 1f), 1100, Move.OUT),
            Cue.Hit(0, R.raw.kds_elem, 0.6f), Cue.Hit(0, R.raw.kds_lightning, 0.6f), Cue.Flash(0, WHITE, 0.6f, 800), Cue.Jolt(0, 16f, 1200, 900, 230), Cue.Quake(0, 5f, 200),
            Cue.Look(1400, Cam(0.5f, 0.82f, 1f), 2300, Move.SOFT), Cue.Jolt(2000, 4f, 600, 600, 170),
            Cue.Look(3900, Cam(0.5f, 0.66f, 1f), 1700, Move.SOFT), Cue.Jolt(3900, 4f, 600, 600, 190))),
        // The player draws the shield's stars (2026-12-24). She is in her trance and says nothing; his battle music and the
        // shield's hum go on under the puzzle. Every star can send one link, so it can't go wrong. The drawing only makes the
        // shield light up: why the shield came back stays Raphael's mystery.
        PStep.Reel(900, listOf(
            Cue.Shot(0, "fight_23", Cam(0.5f, 0.62f, 1f), Cam(0.5f, 0.62f, 1f), 1, Move.LINEAR, fadeMs = 300),
            Cue.Hit(0, R.raw.kds_elem, 0.35f), Cue.Hit(0, R.raw.kds_lightning, 0.35f), Cue.Jolt(0, 6f, 600, 500, 180))),
        // "Same as at the cave: I give it magic, and you draw." (Gogo, over the hiding place): the player gives her line back to her.
        PStep.Choice("stars", listOf("Stars! Same as at the cave, Gogo! I'll draw!")),
        PStep.Stars("kamon", "Tap the shield to draw its stars", 0.506f, 0.39f, signal = 4),
        // Phase two: the same view, and the whole shield lights up.
        PStep.Reel(4700, listOf(
            Cue.Shot(0, "fight_23", Cam(0.5f, 0.62f, 1f), Cam(0.5f, 0.5f, 1.15f), 1500, Move.IN),
            Cue.Loop(0, "shield", R.raw.kds_shield, 0.75f, 1200), Cue.Quake(0, 9f, 1500),
            Cue.Jolt(0, 3f, 500, 460, 120), Cue.Jolt(500, 4f, 500, 460, 170), Cue.Jolt(1000, 5f, 500, 460, 220),
            Cue.Shot(1500, "fight_24", Cam(0.5f, 0.5f, 1.5f), Cam(0.5f, 0.62f, 1f), 1500, Move.OUT),
            Cue.Flash(1500, GOLD, 1f, 1600), Cue.Hit(700, R.raw.kds_lightning, 1f),  // lightning magic 2, strike on the flash; he may pick a cooler one
            Cue.Jolt(1500, 34f, 2600, 2200, 255), Cue.Quake(1500, 13f, 60), Cue.Quake(2400, 2f, 2000), Cue.Loop(1900, "rumble", null, fadeMs = 1500))),
        // The camera runs back along the beam to him, and the red light fills the screen.
        PStep.Reel(3900, listOf(
            Cue.Shot(0, "fight_10", Cam(0.72f, 0.7f, 1.5f), Cam(0.16f, 0.20f, 2.6f), 900, Move.IN),
            Cue.Hit(0, R.raw.kds_beam, 0.7f, 1.15f), Cue.Quake(0, 8f, 100), Cue.Jolt(0, 8f, 800, 850, 200), Cue.Red(0, 0f), Cue.Red(50, 1f, 850),
            Cue.Shot(900, "fight_25", Cam(0.585f, 0.62f, 2f), Cam(0.5f, 0.54f, 1f), 1700, Move.OUT, fx = setOf(Fx.EMBERS)),
            Cue.Flash(900, 0xFFFF1420, 1f, 2800), Cue.Red(900, 1f), Cue.Red(1100, 0f, 2600), Cue.Hit(800, R.raw.kds_roof_collapse, 1f), Cue.Hit(1050, R.raw.kds_roar, 0.7f, 0.85f),
            Cue.Jolt(900, 34f, 2600, 2200, 255), Cue.Quake(900, 13f, 60), Cue.Quake(1900, 2f, 2200))),
        // "We did it, {name}!" is the first thing she says in this chapter.
        PStep.Choice("did_it", listOf("YES! WE DID IT, GOGO!")),
        // "He's like very slightly damaged." The cracks, close, and one beat of its wings. The song steps back for it, until she casts again.
        PStep.Music(R.raw.kds_mus_battle, 0.4f, 700),
        PStep.Look(Cam(0.62f, 0.32f, 1.5f), 1500),
        PStep.Wait(900),
        PStep.Sfx(R.raw.kds_wing, 0.8f),
        PStep.Wait(1300),
        PStep.Choice("still_flying", listOf("How is it STILL flying?!")),
        // Her back, under the shield. She doesn't turn round.
        PStep.Reel(1500, listOf(
            Cue.Shot(0, "fight_24", Cam(0.47f, 0.66f, 1.7f), Cam(0.48f, 0.68f, 1.5f), 5000, Move.LINEAR), Cue.Quake(0, 1f, 400),
            Cue.Music(0, R.raw.kds_mus_battle, 0.85f, 1400),
            Cue.Loop(0, "shield", R.raw.kds_shield, 0.6f, 300))),
        // She casts again, and the shield leaves her hand.
        PStep.Reel(1300, listOf(
            Cue.Look(0, Cam(0.49f, 0.62f, 2f), 1300, Move.IN), Cue.Loop(0, "shield", R.raw.kds_shield, 0.9f, 1200), Cue.Quake(0, 5f, 1300),
            Cue.Jolt(0, 2f, 400, 380, 110), Cue.Jolt(430, 3f, 400, 380, 160), Cue.Jolt(860, 4f, 400, 400, 210))),
        leySpell("Teleport!", "Isuvaro!"),
        // "Gogo pushes the shield flat thing in his face..."
        PStep.Reel(2600, listOf(
            Cue.Shot(0, "fight_26", Cam(0.515f, 0.8f, 2.4f), Cam(0.5f, 0.48f, 1f), 1300, Move.OUT, fx = setOf(Fx.EMBERS)),
            Cue.Flash(0, GOLD, 0.9f, 1000), Cue.Hit(0, R.raw.kds_whip, 0.8f, 0.7f), Cue.Hit(0, R.raw.kds_ring, 0.9f, 0.7f),
            Cue.Jolt(0, 22f, 1500, 1200, 255), Cue.Quake(0, 8f, 60), Cue.Quake(1200, 3f, 1000),
            Cue.Hit(1300, R.raw.kds_roar, 0.6f, 1.05f))),
        // "...and it actually teleports him away." The camera goes with the shield. When it touches him, the song stops with him.
        // His cinematic reverse (Raphael 2026-12-25), as if Hizan were sucked into something: it climbs while the shield reaches him
        // and the file stops dead on its loudest point, at VANISH. The teleport sound follows, a little quieter.
        PStep.Reel(5200 + VANISH - 800, listOf(
            Cue.Look(0, Cam(0.585f, 0.26f, 2.5f), VANISH, Move.IN), Cue.Hit(VANISH - 2320, R.raw.kds_suck, 0.7f), Cue.Quake(0, 9f, VANISH), Cue.Jolt(0, 4f, VANISH, VANISH - 20L, 190),
            Cue.Shot(VANISH, "fight_27", Cam(0.585f, 0.26f, 2.5f), Cam(0.56f, 0.3f, 2.1f), 1700, Move.LINEAR),
            Cue.Flash(VANISH, 0xFFFFF0C8, 1f, 2200), Cue.Hit(VANISH, R.raw.kds_teleport, 0.7f, 0.85f),
            Cue.Jolt(VANISH, 34f, 2000, 1700, 255), Cue.Music(VANISH, null, fadeMs = 700), Cue.Quake(VANISH, 10f, 40), Cue.Quake(VANISH + 300, 0f, 1800),
            Cue.Loop(VANISH, "shield", R.raw.kds_shield, 0.25f, 900), Cue.Loop(VANISH + 600, "wind", R.raw.pro_amb_wind, WIND * 0.35f, 2500),
            // All of the sky: his rings are still turning over nothing.
            Cue.Look(VANISH + 1700, Cam(0.5f, 0.46f, 1f), 2500, Move.SOFT))),
        // She sucked at teleportation classes (the prologue). She doesn't answer, and the light goes out.
        PStep.Choice("gone_away", listOf("Did you just teleport a DRAGON?! You said you were BAD at this!")),
        // "And then there's only like a little blip of light left, and everything disappears, and it's quiet again."
        PStep.Reel(5200, listOf(
            Cue.Shot(300, "fight_28", Cam(0.514f, 0.5f, 1f), Cam(0.514f, 0.55f, 1.25f), 9000, Move.LINEAR, fadeMs = 2600),
            Cue.Loop(300, "shield", null, fadeMs = 2600), Cue.Loop(2500, "wind", R.raw.pro_amb_wind, WIND * 0.15f, 2500))),
        PStep.Reel(8200, listOf(
            Cue.Shot(0, "fight_29", Cam(0.514f, 0.55f, 1.25f), Cam(0.512f, 0.53f, 1.7f), 6000, Move.LINEAR, fadeMs = 2800),
            Cue.Loop(2500, "wind", null, fadeMs = 2500),
            // Raphael's "magical dissipating effect", placed here to try it: this line is all there is to remove. It is silent again before
            // the picture is black.
            Cue.Sound(150, R.raw.kds_dissipate, 1f),
            Cue.Black(4000, 1f, 1500), Cue.Jolt(5300, 0f, 1, 30, 60))),
        // Black, and not one sound. The answer is the noise of her fall.
        PStep.Choice("dark", listOf("...Gogo?")),

        // ======================================================================== 14. She wakes up (out of silence)
        // Third version (2026-12-27), after his wife's notes: the water and her parents came out of nowhere. Soon after the fight, in the
        // last light (Raphael, 2026-12-28: the sun was setting before it), she remembers the shield exploding, and her arm. The player brings her water (RAPHAEL's dialogue), and the word "survived"
        // reminds her of her parents: they were in her last words before she died. Then the cut in time: the player tells her everything in the
        // dark, and "That evening" finds them after hours of talking. That she was dead, she only knows from the player.
        // Every line from "Here, you have to drink something" to her fall is Raphael's, except the ones marked MINE (he OK'd them all).
        PStep.Mark("Gogo wakes up"),
        // Her fall is only heard, in the dark.
        PStep.Reel(2300, listOf(Cue.Black(0, 1f), Cue.Hit(700, R.raw.kds_land, 0.38f, 0.75f), Cue.Jolt(700, 0f, 1, 260, 200))),
        PStep.Card("A little later", Bowls(deep = true)),
        // Then her, slowly: her open hand and her face.
        PStep.Reel(4400, listOf(
            Cue.Shot(0, "fight_30", Cam(0.24f, 0.67f, 2.3f), Cam(0.32f, 0.565f, 1.7f), 7000, Move.SOFT), Cue.Black(0, 0f, 2600),
            Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.2f, 3000))),
        bowls(0.3f),
        low("The air smells of burnt wood and hot stone. Gogo is breathing."),
        // Her eyes open on what she saw last.
        PStep.Reel(4600, listOf(
            Cue.Black(0, 1f, 450), Cue.Loop(0, "wind", null, fadeMs = 600),
            Cue.Shot(1000, "fight_31", Cam(0.355f, 0.37f, 2.9f), Cam(0.40f, 0.42f, 1.45f), 1700, Move.OUT, fx = AIR), Cue.Black(1000, 0f, 90),
            Cue.Sound(950, R.raw.kds_breath, 0.32f), Cue.Hit(1000, R.raw.kds_cloth, 0.3f), Cue.Jolt(1000, 9f, 600, 260, 210),
            Cue.Loop(1600, "wind", R.raw.pro_amb_wind, WIND * 0.35f, 2500))
            // Her heart, fast, then slower.
            + listOf(1450, 1960, 2560, 3280, 4120).flatMapIndexed { i, t -> listOf(Cue.Hit(t, R.raw.kds_heart, 0.4f - 0.07f * i), Cue.Jolt(t, 0f, 1, 60, 150 - 25 * i)) }),
        PStep.Say("Gogo", "The shield... It exploded.", quiet = true, beats = true),
        // Her two hands: she has both of them. They shake, and so does the phone.
        PStep.Reel(2300, listOf<Cue>(
            Cue.Shot(0, "fight_32", Cam(0.42f, 0.50f, 2.1f), Cam(0.42f, 0.49f, 2.6f), 5200, Move.SOFT, fadeMs = 500, fx = AIR),
            Cue.Hit(0, R.raw.kds_cloth, 0.35f), Cue.Quake(500, 1.2f, 900))
            + (0 until 9).map { Cue.Jolt(700 + 170 * it, 0f, 1, 40, 45 + 5 * it) }),
        PStep.Say("Gogo", "And my arm...", quiet = true, beats = true),
        // MINE: the player answers her, and goes to the well. The water itself stays a surprise.
        PStep.Choice("back", listOf("I know. Don't move, okay? I'll be right back.")),
        // The steps go away, and come back.
        PStep.Reel(5600, listOf(
            Cue.Quake(0, 0f, 500), Cue.Black(0, 1f, 800), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.2f, 1200),
            Cue.Loop(300, "steps", R.raw.pro_walk_ash, 0.6f, 300), Cue.Loop(900, "steps", null, fadeMs = 1800),
            Cue.Loop(3300, "steps", R.raw.pro_walk_ash, 0.65f, 1700), Cue.Loop(5250, "steps", null, fadeMs = 350))),
        PStep.Reel(1700, listOf(
            Cue.Shot(0, "fight_32", Cam(0.45f, 0.40f, 1.12f), Cam(0.46f, 0.39f, 1.3f), 14000, Move.LINEAR, fx = AIR), Cue.Black(0, 0f, 1200),
            Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.35f, 2000)), bars = false),
        PStep.Music(null, fadeMs = 2000),  // no bowls under the water joke
        PStep.Choice("drink", listOf("Here, you have to drink something.")),
        // His ladle. She only ever drinks tea, and cold water scares her.
        PStep.Reel(900, listOf(
            Cue.Shot(0, "fight_32b", Cam(0.47f, 0.40f, 1.25f), Cam(0.47f, 0.40f, 1.4f), 16000, Move.LINEAR, fadeMs = 600, fx = AIR), Cue.Hit(0, R.raw.kds_cloth, 0.3f)), bars = false),
        slow("Mmh..."),
        PStep.Choice("mmh", listOf("What?")),
        slow("N-nothing. Thank you for the... water."),
        // She drinks: the ladle comes closer, then the dark, with his recording (a gulp, and she chokes on it). Her face comes back on the last
        // cough, 2500 ms into it, and "Urgh!" follows at once. It plays on the ladle picture.
        PStep.Reel(3080, listOf(
            Cue.Look(0, Cam(0.49f, 0.42f, 2.3f), 1000, Move.IN), Cue.Black(850, 1f, 200),
            Cue.Hit(450, R.raw.tmp_el_gulp, 1f), Cue.Jolt(1170, 0f, 1, 30, 70), Cue.Jolt(1910, 0f, 1, 50, 110),
            Cue.Shot(2930, "fight_32b", Cam(0.47f, 0.25f, 2.1f), Cam(0.47f, 0.25f, 2.0f), 9000, Move.OUT, fx = AIR), Cue.Black(2930, 0f, 60)), bars = false),
        shout("Urgh!"),
        PStep.Choice("poison", listOf("What's wrong?! Is it poisoned?!")),
        PStep.Look(Cam(0.47f, 0.33f, 1.5f), 5000),
        slow("No... It's okay, I just... I just HATE water, ugh."),
        PStep.Choice("never", listOf("Wait... Do you just never drink at all?")),
        g("I drink tea. Oh, I'd do anything for a cup right now!"),
        PStep.Choice("miracle", listOf("Tea? It's a miracle that the well in the backyard survived!")),
        // "Survived". She lets go of the ladle.
        PStep.Reel(1500, listOf(
            Cue.Shot(0, "fight_32", Cam(0.47f, 0.36f, 1.35f), Cam(0.47f, 0.34f, 1.6f), 9000, Move.SOFT, fadeMs = 160, fx = AIR),
            Cue.Hit(0, R.raw.kds_cloth, 0.35f, 1.2f), Cue.Hit(180, R.raw.kds_land, 0.22f, 1.8f), Cue.Jolt(180, 3f, 200, 40, 100)), bars = false),
        bowls(0.3f),
        g("...My parents! Did you check on them? Are they okay?"),
        PStep.Choice("piles", listOf("I mean... there are still two big piles of red crystal in the house. So... yes?")),
        slow("I know it's hard to imagine, but they're still alive... I know they are."),
        g("Thank you for checking on them, {name}."),
        PStep.Choice("thanks", listOf("You're thanking ME? If it wasn't for you, we'd be...")),
        // MINE. The long story is told in the dark.
        slow("...What did I do?"),
        PStep.Music(null, fadeMs = 1500),
        PStep.Reel(1500, listOf(Cue.Black(0, 1f, 900), Cue.Loop(0, "wind", null, fadeMs = 1200)), bars = false),
        low("It took a long time to tell her what happened."),

        // What is left of the valley: only the left of the picture, because the gold dome on its right is gone. From here to the night the light
        // goes down little by little ([PStep.Dusk]): her pictures show the same sky as in the afternoon.
        PStep.Mark("That evening"),
        PStep.Reel(2200, listOf(
            Cue.Dusk(0, 0.3f),
            Cue.Shot(0, "fight_14", Cam(0.27f, 0.25f, 1.9f), Cam(0.27f, 0.62f, 1.9f), 22000, Move.LINEAR, fx = setOf(Fx.EMBERS)), Cue.Black(0, 0f, 1800),
            Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.8f, 2000), Cue.Loop(0, "fire", R.raw.pro_amb_fire, 0.12f, 2500))),
        PStep.Card("That evening", Bowls(deep = true)),
        bowls(0.4f),  // until the piano, in the same key
        slow("Everything is gone..."),
        slow("There were still people in the houses down the road..."),
        // MINE: they are gone for good (Raphael, 2026-12-27), the first people she can't save.
        slow("I was going to save them too."),
        PStep.Choice("everyone", listOf("You saved us, Gogo. You saved your parents.")),
        // "Camera showing the parents' statues" (Raphael). The piano he chose for the two of them starts here. The house has been hit: this is his
        // picture of the next morning, framed on the crystals and darkened (kamon_05 shows the room before the dragon).
        PStep.Reel(4600, listOf(
            Cue.Shot(0, "kamon_10", CRYSTALS, CRYSTALS.copy(z = 1.75f), 16000, Move.LINEAR, fadeMs = 1100, fx = setOf(Fx.DUST)), Cue.Dusk(0, 0.5f, 1100),
            Cue.Loop(0, "fire", null, fadeMs = 1500), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.15f, 1500),
            Cue.Loop(400, "tick", R.raw.kds_crackle_loop_b, 0.3f, 2000), Cue.Music(900, R.raw.kds_mus_piano, 0.3f, 3500))),
        slow("I wouldn't really call that... *saved*."),
        PStep.Choice("heal", listOf("Gogo, you came back from the DEAD today. I think you can handle a crystal.")),
        PStep.Reel(1800, listOf(
            Cue.Shot(0, "fight_32", Cam(0.47f, 0.345f, 1.7f), Cam(0.47f, 0.335f, 2.1f), 14000, Move.LINEAR, fadeMs = 800, fx = AIR), Cue.Dusk(0, 0.65f, 800),
            Cue.Loop(0, "tick", null, fadeMs = 900), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.3f, 2500)), bars = false),
        slow("Are you sure? Are you sure it was..."),
        PStep.Say("Gogo", "That I was dead?", quiet = true),
        PStep.Choice("dead", listOf("I told you what I saw. You were lying there. Your arm was gone. And then...")),
        // Her hands, then her face again.
        PStep.Look(Cam(0.42f, 0.455f, 2.3f), 2600),
        g("Then I used Hizan's power?"),
        PStep.Look(Cam(0.47f, 0.325f, 2.5f), 5000),
        slow("But how... It's impossible. Once a spell is shattered, it's gone. Gone for good."),
        PStep.Choice("gone", listOf("Just like you were gone for good, yeah?")),
        // Neither of them finds anything to say. The piano stops too.
        PStep.Reel(3800, listOf(Cue.Music(0, null, fadeMs = 1600), Cue.Look(0, Cam(0.42f, 0.37f, 1.05f), 5200, Move.SOFT), Cue.Dusk(0, 0.8f, 5200))),
        slow("..."),
        PStep.Choice("silence", listOf("...")),
        // Her hat is on the ground in this picture, and on her head in the next one: she puts it back on.
        PStep.Reel(6000, listOf(
            Cue.Look(0, Cam(0.17f, 0.74f, 2.2f), 2600, Move.SOFT), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.2f, 2000),
            Cue.Black(2800, 1f, 300), Cue.Hit(2900, R.raw.kds_cloth, 0.45f, 1.2f), Cue.Jolt(2900, 0f, 1, 30, 110), Cue.Jolt(3140, 0f, 1, 45, 150),
            Cue.Shot(3800, "close_29", Cam(0.5f, 0.60f, 1f), Cam(0.5f, 0.63f, 1.07f), 20000, Move.LINEAR), Cue.Black(3800, 0f, 1100))),
        slow("If I ever get my parents back, and you're still around..."),
        slow("Please don't tell them I... died. Please."),
        PStep.Choice("why", listOf("Why?")),
        // Her dad: the music of his letter, very low, until she falls.
        PStep.Music(R.raw.pro_music_letter, 0.26f, 3500),
        g("I would be grounded for the rest of my life. You don't know my dad."),
        PStep.Choice("shoes", listOf("I saw him in your dream. Yeah... I wouldn't want to be in your shoes.")),
        // She takes it literally.
        PStep.Bg("close_20", fadeMs = 0, cam = Cam(0.5f, 0.66f, 1f)),
        g("My shoes? They wouldn't fit you."),
        // MINE: "It's getting dark" and the house. It says where they will sleep (his wife's question).
        PStep.Dusk(1f, 6000),
        PStep.Choice("walk", listOf("...Never mind. It's getting dark. Can you walk to the house?")),
        PStep.Bg("close_28", fadeMs = 250, cam = Cam(0.5f, 0.60f, 1f)),
        g("Yes! Let's go!"),
        // "[Gets up and trips over her feet]" (Raphael). Her boots: she is up, she takes one step, and the picture goes down with her.
        PStep.Reel(4300, listOf(
            Cue.Shot(0, "fight_33", Cam(0.5f, 0.97f, 3f), Cam(0.5f, 0.86f, 2.4f), 420, Move.OUT),
            Cue.Hit(0, R.raw.kds_cloth, 0.5f, 1.1f), Cue.Hit(150, R.raw.kds_land, 0.25f, 1.35f), Cue.Jolt(150, 5f, 300, 40, 110),
            Cue.Hit(1000, R.raw.kds_land, 0.2f, 1.5f), Cue.Look(1000, Cam(0.57f, 0.86f, 2.4f), 300, Move.OUT), Cue.Jolt(1000, 3f, 200, 30, 90),
            Cue.Look(1450, Cam(0.40f, 1f, 3.2f), 330, Move.IN), Cue.Hit(1560, R.raw.kds_cloth, 0.5f, 0.9f), Cue.Music(1600, null, fadeMs = 120),
            Cue.Black(1700, 1f, 80), Cue.Hit(1860, R.raw.kds_land, 0.55f, 0.8f), Cue.Jolt(1860, 16f, 700, 320, 235),
            Cue.Shot(2900, "fight_31", Cam(0.40f, 0.42f, 1.5f), Cam(0.40f, 0.42f, 1.25f), 6000, Move.OUT, fx = AIR), Cue.Black(2900, 0f, 140))),
        // No line: the pictures show her standing up and falling (Raphael 2026-12-25).
        // She lays her head back down, in the picture that opened the scene.
        PStep.Reel(1700, listOf(
            Cue.Shot(0, "fight_30", Cam(0.34f, 0.53f, 1.5f), Cam(0.40f, 0.5f, 1.15f), 16000, Move.LINEAR, fadeMs = 700),
            Cue.Hit(100, R.raw.kds_cloth, 0.25f, 0.9f)), bars = false),
        slow("Okay... Maybe I need to rest a little more..."),
        // Why it is safe to let her sleep now: somebody watches over her (a line of mine, OK'd by Raphael).
        PStep.Choice("sleep_now", listOf("Sleep. I'll wake you up if you start talking to your mum.")),
        // Her heart, slow and regular. The piano goes on into the night.
        PStep.Reel(6400, listOf(
            Cue.Look(0, Cam(0.5f, 0.5f, 1f), 6400, Move.SOFT), Cue.Music(300, R.raw.kds_mus_piano, 0.4f, 2500),
            Cue.Black(2400, 1f, 3000), Cue.Loop(2400, "wind", null, fadeMs = 3000))
            + listOf(500, 1700, 2900, 4100).flatMapIndexed { i, t -> listOf(Cue.Hit(t, R.raw.kds_heart, 0.26f - 0.05f * i, 0.9f), Cue.Jolt(t, 0f, 1, 60, 90 - 15 * i)) }),

        // ======================================================================== 15. The night, in the house (tender, then funny, 3)
        // Where they sleep (his wife's question). Raphael, 2026-12-27: Gogo is asleep in the house, the player puts a blanket over her and hears
        // her parents. The pictures speak, nobody explains anything. The player doesn't trust their own ears, so Gogo isn't told: a later chapter
        // has to let her find out. The crackling never stops here, it only gets softer: a crystal that stays silent is somebody who is gone.
        PStep.Mark("The night"),
        // The player carries her in: footsteps, the door slides shut on the wind, and she is put down.
        PStep.Reel(4300, listOf(
            Cue.Black(0, 1f), Cue.Dusk(0, 0f), Cue.Shine(0, 0f), Cue.Look(0, Cam(0.5f, 0.5f), 0),  // the whole picture, for the touch point in the dark
            Cue.Music(0, R.raw.kds_mus_piano, 0.3f, 2500), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.35f, 600), Cue.Hit(1300, R.raw.pro_sfx_slide, 0.6f),
            Cue.Loop(2800, "wind", R.raw.pro_amb_wind, WIND * 0.15f, 500), Cue.Loop(2800, "tick", R.raw.kds_crackle_loop_b, 0.3f, 2500),
            Cue.Hit(3300, R.raw.kds_cloth, 0.4f, 0.85f)) + footsteps(0, 3), bars = false),
        // In his picture she is already covered, so the blanket is found in the dark: a drawer (his sound), then the cloth.
        PStep.Touch("Tap to find a blanket for Gogo", anywhere = true),
        PStep.Reel(11800, listOf(
            Cue.Hit(0, R.raw.tmp_el_drawer, 0.7f), Cue.Jolt(0, 0f, 1, 30, 60), Cue.Jolt(1290, 0f, 1, 30, 100),  // the drawer knocks at its end
            Cue.Hit(1800, R.raw.kds_cloth, 0.4f, 0.95f), Cue.Hit(2600, R.raw.kds_cloth, 0.45f, 0.75f), Cue.Jolt(2600, 0f, 1, 40, 90),
            Cue.Shot(3200, "kamon_09", SLEEPING.copy(z = 2.1f), SLEEPING, 4000, Move.SOFT, fx = setOf(Fx.PARENTS)), Cue.Black(3200, 0f, 2400),
            // The piano stops. The camera goes back until her parents are there too, and the crackling goes down to almost nothing.
            Cue.Music(6200, null, fadeMs = 3000), Cue.Look(6600, MOON, 3600, Move.SOFT), Cue.Look(10200, ROOM, 2600, Move.SOFT), Cue.Loop(7200, "tick", R.raw.kds_crackle_loop_b, 0.1f, 2500),
            Cue.Hit(10700, R.raw.pro_sfx_glow_swell, 0.3f), Cue.Shine(10800, 1f, 1000)), bars = false),
        PStep.Say("???", "Please...", quiet = true, beats = true),
        PStep.Sfx(R.raw.pro_sfx_glow_swell, 0.3f),
        PStep.Shine(2f, 1200),
        PStep.Wait(1000),
        PStep.Say("???", "...take care of her.", quiet = true, beats = true),
        PStep.Shine(3f, 1600),
        PStep.Wait(1500),
        // RAPHAEL's lines. The player whispers: Gogo is asleep right there.
        PStep.Choice("who", listOf("Who's there? I'm warning you, I have a weapon!"), quiet = true),
        PStep.Wait(900),
        PStep.Choice("nobody", listOf("..."), quiet = true),
        // "(silence)(increased wind sound.)" A gust, from the start of his recording, which rises right away. The paper windows tremble.
        PStep.Reel(3400, listOf(
            Cue.Loop(0, "gust", R.raw.pro_amb_wind, 0.9f, 900), Cue.Quake(700, 1f, 700), Cue.Jolt(900, 0f, 1, 260, 45),
            Cue.Quake(2300, 0f, 900), Cue.Loop(2700, "gust", null, fadeMs = 2000)), bars = false),
        PStep.Choice("losing_it", listOf("I'm totally losing it..."), quiet = true),
        // The crackling comes back as it was. Gogo hasn't heard a thing.
        PStep.Reel(8200, listOf(
            Cue.Shine(0, 0f), Cue.Loop(700, "tick", R.raw.kds_crackle_loop_b, 0.3f, 1800),
            Cue.Look(2000, SLEEPING, 3600, Move.SOFT), Cue.Music(3000, R.raw.kds_mus_piano, 0.24f, 3000),
            Cue.Black(5800, 1f, 2200), Cue.Loop(5800, "wind", null, fadeMs = 2200)), bars = false),

        // ======================================================================== 16. The next morning, in the house (warm, 3)
        // The player carried her in, as her dad used to ("Never, but he carried me anyway."). She talks in the dark, and it looks like a dream
        // again. Lines MINE, OK'd by Raphael.
        PStep.Mark("The next morning"),
        PStep.Reel(900, listOf(
            Cue.Black(0, 1f), Cue.Dusk(0, 0f),
            Cue.Music(0, R.raw.kds_mus_piano, 0.24f, 3000), Cue.Loop(0, "tick", R.raw.kds_crackle_loop_b, 0.18f, 2500),
            Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.12f, 2500)), bars = false),  // a little of it comes in through the holes
        PStep.Card("The next morning"),
        // RAPHAEL's picture (2026-12-28): she stares at her parents. After her line, nothing moves for a while: is she lost in a memorillusion?
        PStep.Reel(3000, listOf(
            Cue.Shot(0, "kamon_12", Cam(0.5f, 0.5f, 1f), Cam(0.43f, 0.5f, 1.12f), 9000, Move.SOFT, fx = setOf(Fx.DUST)), Cue.Black(0, 0f, 1800)), bars = false),
        PStep.Say("Gogo", "Good morning, Mum. Good morning, Dad.", quiet = true),
        PStep.Wait(2600),
        PStep.Touch("Shake Gogo gently", 0.27f, 0.62f),
        // His picture of the morning carries all her lines: no portrait here.
        PStep.Reel(1500, listOf(
            Cue.Hit(0, R.raw.kds_cloth, 0.45f, 1.15f), Cue.Jolt(0, 0f, 1, 40, 120), Cue.Jolt(220, 0f, 1, 40, 120), Cue.Hit(420, R.raw.kds_cloth, 0.5f, 0.9f),
            Cue.Shot(450, "kamon_10", Cam(0.28f, 0.44f, 2.4f), AWAKE, 420, Move.OUT, fx = setOf(Fx.DUST)), Cue.Black(450, 0f, 120), Cue.Jolt(450, 4f, 300, 40, 110)), bars = false),
        g("I'm awake! I'm awake! I was just saying good morning!"),
        // The player still doesn't know what they heard, so they greet her parents too, just in case ("after hesitating a bit", Raphael).
        PStep.Look(CRYSTALS, 1900),
        PStep.Wait(2600),
        PStep.Choice("greet", listOf("...Good morning, Mr and Mrs Mojiwara.")),
        // She stares, without a word: closer than before, on her eyes, so the silence is her answer to the good morning.
        PStep.Look(STARE, 1100, Move.OUT),
        PStep.Wait(2700),
        slow("...Did you carry me in here?"),
        // RAPHAEL's words ("lights out" is "out like a light" in English).
        PStep.Choice("carried", listOf("I thought you were pretending for a moment there, but... you were out like a light.")),
        PStep.Wait(900),

        // ======================================================================== 17. The goodbye (the saddest, 2)
        // RAPHAEL's scene (2026-12-29), checked line by line, final. The neighbours are gone for good: Mr Genzo is the first one she
        // fails to save, and she understands that the people in the crystal aren't safe there. Nobody compares them to the hares.
        PStep.Mark("The goodbye"),
        PStep.Reel(3600, listOf(
            Cue.Black(0, 1f, 700), Cue.Music(0, null, fadeMs = 900), Cue.Loop(0, "tick", null, fadeMs = 700)) + footsteps(800, 3), bars = false),
        PStep.Stage(null, null),
        n("Gogo opens the door slowly."),
        // The door hits its frame 1.5 s after its sound starts, and there is the daylight: the whole crater, and her, tiny, in front of her house.
        PStep.Reel(6800, listOf(
            Cue.Hit(0, R.raw.pro_sfx_slide, 0.7f), Cue.Loop(1500, "wind", R.raw.pro_amb_wind, WIND * 0.9f, 300),
            Cue.Shot(1500, "fight_34", Cam(0.5f, 0.57f, 1f), Cam(0.6f, 0.57f, 1.08f), 9000, Move.SOFT), Cue.Black(1500, 0f, 300)), bars = false),
        PStep.Say("Gogo", "Mr Genzo's house was right there.", quiet = true),
        // The game's title track, very softly (Raphael: 25 %).
        PStep.Music(R.raw.music_witch_lullaby, 0.25f, 3500),
        PStep.Wait(3000),
        // RAPHAEL's two pictures of her memory, used as they are. The fields are the road they crossed in ashes the day before (kamon_07), so it
        // opens with the same camera: Kamon, tiny at the end of the road, then everything. Nobody points it out.
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.2f, 1800),
        PStep.Bg("kamon_14", fadeMs = 1800, cam = Cam(0.18f, 0.2f, 2.6f)),
        PStep.Look(Cam(0.5f, 0.48f, 1f), 7000),
        PStep.Wait(5400),
        g("When the whole village was getting ready to harvest the rice, he would always send us kids into the fields first."),
        PStep.Bg("kamon_15", fadeMs = 1200, cam = Cam(0.5f, 0.5f, 1.05f)),
        PStep.Look(Cam(0.5f, 0.56f, 1.4f), 16000),
        g("In case there were still baby hares hiding in there."),
        PStep.Choice("hares", listOf("He sent you running after hares?")),
        g("No, the babies don't even run. When they're scared, they just lie there and wait for their mum."),
        PStep.Wait(1800),
        // The far side of the field, at the end of the picture.
        PStep.Bg("kamon_14", fadeMs = 1200, cam = Cam(0.6f, 0.45f, 1.15f)),
        PStep.Look(Cam(0.68f, 0.42f, 1.6f), 9000),
        g("One year I was tired and hungry, so I didn't check the far side of the field."),
        PStep.Bg("kamon_15", fadeMs = 900, cam = Cam(0.5f, 0.56f, 1.4f)),
        PStep.Look(Cam(0.53f, 0.52f, 1.7f), 9000),
        g("There was a whole litter still in there when the mages cut the rice."),
        // A straight cut to the grey, and only the wind for a moment.
        PStep.Music(R.raw.music_witch_lullaby, 0.1f, 200),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.9f, 60),
        PStep.Bg("fight_34", fadeMs = 0, cam = Cam(0.62f, 0.56f, 1.12f)),
        PStep.Wait(2200),
        PStep.Choice("just_a_kid", listOf("You were just a kid.")),
        PStep.Music(R.raw.music_witch_lullaby, 0.25f, 2500),
        PStep.Look(Cam(0.68f, 0.54f, 1.25f), 24000, Move.LINEAR),
        g("Mr Genzo knew, but he never said a word about it."),
        g("The next year, he gave me the far side again."),
        g("He said, \"You start by taking care of small things.\""),
        // The night before, the player heard her parents: "Please... take care of her."
        g("\"And one day, maybe you'll take care of your dad. Or even me, when we're too old!\""),
        g("I searched through that whole field twice."),
        // The longest silence. The music is gone.
        PStep.Music(null, fadeMs = 3000),
        PStep.Look(Cam(0.5f, 0.57f, 1f), 6500, Move.SOFT),
        PStep.Wait(6000),
        slow("After the crystal took everyone, I thought nothing worse could happen."),
        slow("I told myself they were just lost in a dream, and at least they weren't suffering."),
        PStep.Say("Gogo", "And now this...", quiet = true),
        // The camera goes along the crater, and comes back to her.
        PStep.Reel(9500, listOf(Cue.Look(0, Cam(0.27f, 0.6f, 1.5f), 5200, Move.SOFT), Cue.Look(5600, Cam(0.6f, 0.56f, 1.1f), 3800, Move.SOFT)), bars = false),
        slow("We have to find a way to wake them up. All of them. Before this happens again."),
        PStep.Choice("notes", listOf("Maybe we can find some answers in Amasu's notes.")),
        g("Let's take them back to the Atelier and read every single page."),
        PStep.Wait(2600),
        slow("{name}? ...What if Kamon's gone too?"),
        PStep.Choice("find_out", listOf("Let's go find out.")),
        // They hurry away in the dark. Her steps stop, for him, and then she runs.
        PStep.Reel(4600, listOf(
            Cue.Black(0, 1f, 900), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.5f, 1500),
            Cue.Loop(900, "steps", R.raw.pro_walk_ash, 0.7f, 200, speed = 1.25f), Cue.Loop(3000, "steps", null, fadeMs = 250)), bars = false),
        PStep.Say("Gogo", "Goodbye, Mr Genzo.", quiet = true),
        PStep.Reel(3600, listOf(
            Cue.Loop(700, "steps", R.raw.pro_walk_ash, 0.75f, 150, speed = 1.5f), Cue.Loop(2500, "steps", null, fadeMs = 900)), bars = false),

        // ======================================================================== 18. Back in Kamon (warm, 3)
        // The way into the game: Kamon again, where the ash scene (assets/ash) starts right after this, at the foot of the statue, with
        // Gogo on the ground and the player's line about the dragon (Raphael's). Every line here is a draft of mine. The valley is gone and
        // Kamon isn't; she can walk again, and falls again; and she asks for the end of the story, which that line of the player gives her.
        // What Amasu's notes say is still Raphael's to write.
        PStep.Mark("Back in Kamon"),
        PStep.Music(R.raw.kds_mus_piano, 0.24f, 3000),
        PStep.Bg("kamon_view", fadeMs = 0, ash = true, cam = Cam(0.72f, 0.42f, 1.5f)),
        PStep.Reel(2600, listOf(Cue.Black(0, 0f, 2200), Cue.Look(0, Cam(0.55f, 0.46f, 1.25f), 9000, Move.SOFT)), bars = false),
        slow("It's still standing...", "gogo_30"),
        // The crystal figure is still in her doorway. Will she answer? Mr Genzo didn't.
        PStep.Stage(null, null),
        PStep.Bg("kamon_06", fadeMs = 900, ash = true, cam = Cam(0.76f, 0.44f, 1.6f)),
        PStep.Look(Cam(0.81f, 0.38f, 1.8f), 9000),
        PStep.Wait(1600),
        PStep.Say("Gogo", "Mrs Ume...?", quiet = true, beats = true),
        PStep.Wait(900),
        PStep.Loop("near", R.raw.kds_crackle_loop, 0.6f, 500),
        PStep.Wait(700),
        n("The crystal crackles softly."),
        PStep.Say("Gogo", "At least you're still here.", quiet = true),
        PStep.Loop("near", null, fadeMs = 1800),
        PStep.Wait(1200),
        PStep.Bg("kamon_view", fadeMs = 700, ash = true, cam = Cam(0.55f, 0.46f, 1.25f)),
        PStep.Look(Cam(0.5f, 0.5f, 1.12f), 14000),  // slow move so the picture never sits still (Raphael)
        g("I carried Amasu's notes all the way here, and I didn't fall once!", "gogo_27"),
        // A roof tile doesn't let her finish: she falls because she's in a hurry.
        PStep.Say("Gogo", "Come on, there's no time to lo-", "gogo_24", cut = true),
        // She drops out of the picture, with the music. The ash scene opens on her, still on the ground.
        PStep.Reel(1800, listOf(
            Cue.Fall(0), Cue.Hit(0, R.raw.kds_cloth, 0.42f, 1.1f), Cue.Hit(TRIP_MS - 40, R.raw.kds_land, 0.38f, 1.2f), Cue.Jolt(TRIP_MS, 12f, 700, 200, 210),
            Cue.Music(TRIP_MS, null, fadeMs = 200)), bars = false),
        PStep.Stage(null, null),
        n("There's a roof tile hidden under the ash."),  // the fall is shown; only the cause is told
        slow("..."),
        slow("Last night you said \"And then...\" and I didn't let you finish."),
        g("And then what?"),
    )

    /** The parts of the scene and where each one starts (for the "Gogo Dragon" icon). */
    val parts: List<Pair<String, Int>> = steps.mapIndexedNotNull { i, s -> (s as? PStep.Mark)?.let { it.title to i } }
}
