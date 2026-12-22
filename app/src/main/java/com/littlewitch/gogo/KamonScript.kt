package com.littlewitch.gogo

/**
 * Chapter 1, first part: from the Atelier's circle to the dragon casting his spell (Raphael's illustrations and order,
 * 2026-12-23). It plays right after [PrologueScript]; the "Gogo Dragon" icon plays it alone.
 *
 * WHOSE WORDS: a line marked RAPHAEL is his, word for word. Every other line is a DRAFT for him to rewrite.
 * It stops on the cast. What the beam hits comes with his next illustrations.
 *
 * Loudness: the kds_ sounds are stand-ins made by code (project files, gogo-demo/audio/kamon-dragon/synth.py). Swapping one for
 * a real recording means replacing its file in res/raw under the same name.
 */
object KamonScript {
    private fun g(text: String, face: String? = null) = PStep.Say("Gogo", text, face)
    private fun n(text: String) = PStep.Say(null, text)

    private const val WIND = 0.4f
    private const val RED = 0xFFFF2A3C
    private const val WHITE = 0xFFFFFFFF
    private const val BLUE = 0xFFA9D4FF

    /** When each ring of the spell lights up, in ms after the spell starts. The music kds_mus_tower is cut to these times.
     *  Never closer than 600 ms: the last ones come fast, but the screen must never strobe. */
    private val RINGS = listOf(0, 1800, 3600, 4800, 6000, 6600, 7200, 7800, 8400, 9000)
    private const val SPELL_AT = 1200
    private const val SPELL_END = SPELL_AT + 12800

    val steps: List<PStep> = listOf(
        // ======================================================================== 1. The Atelier (quiet, 1 out of 10)
        PStep.Mark("The Atelier"),
        PStep.Music(null, fadeMs = 2500),
        PStep.Stage(null, null),
        PStep.Bg("atelier", fadeMs = 900, dim = 0.25f, ash = true, fx = setOf(Fx.ATELIER_CIRCLE)),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.5f, 1500),
        PStep.Loop("hum", R.raw.kds_hum, 0.4f, 300),
        PStep.Wait(2800),  // time to see the circle on the floor before the box covers it
        PStep.Loop("hum", R.raw.kds_hum, 0.06f, 3500),
        n("The circle hums once, low and steady. Then it goes quiet. It is awake."),
        PStep.Stage("gogo_11", null),
        g("It worked. It really worked! Thank you, {name}. I couldn't have done that alone.", "gogo_11"),
        g("I'm sorry again. I didn't mean to pull anyone out of their own life.", "gogo_30"),
        // The upset answer (Raphael 2026-12-22: more upset answers). Tagged for the later affinity counter: warm, upset, angry.
        PStep.Choice("sorry", listOf("It's okay. I'll help you.", "You took me out of my life without asking. I'm upset.", "Then send me back. Now.")),
        PStep.If("sorry", 0, g("Thank you. I really needed to hear that.", "gogo_11")),
        PStep.If("sorry", 1, g("You're right. I did, and that is a serious thing to do to someone. I will fix it.", "gogo_30")),
        PStep.If("sorry", 2, g("I would, if I could. That's exactly what we have to find out how to do.", "gogo_30")),
        g("I want to send you home. But I have to be honest with you. With the power I have now, I can't.", "gogo_30"),
        g("Undoing a spell takes even more energy than casting it. And the spell that brought you here is the biggest one I've ever cast.", "gogo_12"),
        g("But knowledge is power. With the right knowledge, it might be possible.", "gogo_27"),
        g("Amasu wrote down everything he knew about summoning. When part of the roof fell in here, I carried all his files to my parents' house.", "gogo_12"),
        g("My parents' house is in Kamon. That's half a day on foot, and I'm too tired after that spell to walk so far.", "gogo_04"),
        g("But magic circles were built in pairs. This one has a partner very close to here, in the Glowing Cave.", "gogo_12"),
        g("Each circle lends its power to the other. Together, they are strong enough to carry us to Kamon.", "gogo_27"),
        g("Will you come with me?", "gogo_11"),
        PStep.Touch("Tap Gogo to go with her", gogo = true),

        // ======================================================================== 2. The Glowing Cave (wonder, 2)
        PStep.Mark("The Glowing Cave"),
        PStep.Sfx(R.raw.pro_sfx_stairs, 0.5f),
        PStep.Stage(null, null),
        PStep.Loop("hum", null, fadeMs = 700),
        PStep.Loop("wind", null, fadeMs = 700),
        PStep.Bg("black", fadeMs = 600),
        PStep.Wait(700),
        PStep.Loop("cave", R.raw.amb_cave, 0.5f, 2500),
        PStep.Music(R.raw.kds_mus_cave, 0.42f, 3500),
        PStep.Bg("cave_01", fadeMs = 2000, cam = Cam(0.76f, 0.56f, 1.8f)),
        PStep.Look(Cam(0.5f, 0.52f, 1f), 10000),
        PStep.Card("The Glowing Cave"),
        PStep.Wait(1200),
        n("The cave is blue and very quiet. Water drips somewhere far back in the dark."),
        n("A long bridge with small lanterns crosses a black lake. The second circle lies on the stone in the middle of it."),
        PStep.Look(Cam(0.27f, 0.46f, 1.5f), 3500),
        // RAPHAEL (canon line).
        g("I like this place... If only it wasn't so... wet."),
        n("She walks fast, in the middle of the bridge, as far from the water as she can."),
        PStep.Shine(0f, 0),
        PStep.Bg("cave_02", fadeMs = 1100, cam = Cam(0.42f, 0.4f, 1.35f), fx = setOf(Fx.CAVE_CIRCLE)),
        PStep.Look(Cam(0.52f, 0.6f, 1f), 6000),
        PStep.Wait(2600),
        g("Waking a circle takes two people. Pressing the runes needs no magic, so that part is yours. Casting the spell is mine."),
        // RAPHAEL approved this wording.
        g("Each magic circle has its own constellation. To travel to a circle, you have to draw its constellation."),
        g("This one is the Little Bear. Can you draw it for me?"),
        PStep.Stars("cave", "Tap the circle to draw the Little Bear", 0.683f, 0.63f),
        PStep.Loop("hum", R.raw.kds_hum, 0.5f, 900),
        PStep.Reel(2200, listOf(
            Cue.Hit(0, R.raw.sfx_spell, 0.7f),
            Cue.Flash(100, BLUE, 0.6f, 1100),
            Cue.Shine(0, 1f, 900),
            Cue.Jolt(100, 3f, 700, 60, 90),
            Cue.Look(0, Cam(0.6f, 0.55f, 1.15f), 2200)), bars = false),
        g("Both circles are awake! Now I'll draw Kamon's constellation. I've drawn that one hundreds of times."),
        g("Hold on to me. Teleporting is the thing I'm worst at."),
        PStep.Look(Cam(0.47f, 0.66f, 1.2f), 1500),
        PStep.Touch("Take her hand", 0.436f, 0.84f),
        // The teleport: the hum climbs, white, black, then the ground.
        PStep.Music(null, fadeMs = 900),
        PStep.Reel(5600, listOf(
            Cue.Hit(0, R.raw.sfx_found, 0.6f), Cue.Jolt(0, 0f, 1, 40, 120),
            Cue.Hit(250, R.raw.kds_teleport, 0.8f),
            Cue.Look(250, Cam(0.683f, 0.6f, 2.4f), 1650, Move.IN),
            Cue.Quake(250, 5f, 1500), Cue.Shine(250, 1.6f, 1500),
            Cue.Flash(1650, WHITE, 1f, 900),
            Cue.Loop(1750, "cave", null, fadeMs = 60), Cue.Loop(1750, "hum", null, fadeMs = 60),
            Cue.Quake(1800, 0f, 0), Cue.Black(1800, 1f, 350),
            Cue.Shot(2700, "kamon_01", Cam(0.44f, 0.56f, 1.55f), Cam(0.47f, 0.54f, 1.12f), 1100),
            Cue.Black(2700, 0f), Cue.Hit(2700, R.raw.kds_land, 0.9f), Cue.Jolt(2700, 16f, 700, 180, 230),
            Cue.Loop(2900, "wind", R.raw.pro_amb_wind, WIND, 1500),
            // Raphael: about a second on the picture before the box covers her hand and boot.
            Cue.Look(3900, Cam(0.5f, 0.52f, 1f), 5000))),

        // ======================================================================== 3. Kamon (uneasy, 3)
        PStep.Mark("Kamon"),
        g("Ow. We made it, even if I landed badly."),
        PStep.Look(Cam(0.8f, 0.2f, 1.5f), 3500),
        g("This is Kamon's circle, on the terrace below the castle."),
        PStep.Bg("kamon_view", fadeMs = 1400, ash = true, cam = Cam(0.2f, 0.5f, 1.3f), fx = setOf(Fx.GLINTS)),
        PStep.Look(Cam(0.8f, 0.5f, 1.3f), 26000, Move.LINEAR),
        // The same card as "Kamon, morning" in her dream.
        PStep.Card("Kamon, today"),
        n("Below the terrace, the village is grey. The ash has gone hard, and weeds have grown through it."),
        n("Nobody is outside. The paper windows are torn, and the air smells of cold stone."),
        PStep.Stage("gogo_12", null),
        g("Stay close to me. My house is ten minutes from here.", "gogo_12"),
        PStep.Stage(null, null),
        PStep.Music(R.raw.kds_mus_dread, 0.22f, 6000),
        PStep.Loop("tick", R.raw.kds_tick, 0.7f, 2500),
        n("Small red glints shine between the roof tiles. They tick softly in the cold."),
        // The crystal figure (Raphael's image): she doesn't explain it. The player understands inside her house.
        PStep.Bg("kamon_06", fadeMs = 1200, ash = true, cam = Cam(0.25f, 0.46f, 1.45f)),
        PStep.Look(Cam(0.8f, 0.45f, 1.45f), 6500),
        PStep.Wait(4200),
        n("A red shape stands in a broken doorway. It is as tall as a person, and it holds one arm out to the street."),
        PStep.Touch("Look closer", 0.7f, 0.42f),
        PStep.Reel(1300, listOf(
            Cue.Look(0, Cam(0.74f, 0.4f, 1.95f), 1100, Move.OUT),
            Cue.Hit(150, R.raw.kds_scrape, 0.25f, 1.6f)), bars = false),
        PStep.Say("Gogo", "DON'T TOUCH IT!", loud = true),
        PStep.Look(Cam(0.55f, 0.46f, 1.1f), 2500),
        PStep.Choice("figure", listOf("Is that a person?", "I wasn't going to touch it.")),
        PStep.If("figure", 0, n("Gogo looks at the ground.")),
        PStep.If("figure", 1, g("Good. Thank you.")),
        g("Let's keep going. Please."),

        // ======================================================================== 4. Her house (dread, 5)
        PStep.Mark("Gogo's house"),
        PStep.Bg("kamon_02", fadeMs = 1200, ash = true, cam = Cam(0.36f, 0.8f, 2.1f), fx = setOf(Fx.HORIZON)),
        PStep.Loop("tick", R.raw.kds_tick, 0.35f, 2500),
        // The camera follows the footprints, from her boots to the gate, then opens on the whole street.
        PStep.Look(Cam(0.55f, 0.76f, 1.9f), 4500),
        PStep.Wait(3000),
        n("There are footprints in the ash ahead of you. They are small, and they lead to a house behind a stone wall."),
        PStep.Look(Cam(0.5f, 0.5f, 1f), 5000),
        PStep.Choice("prints", listOf("Whose footprints are those?", "Someone else was here.")),
        // RAPHAEL confirmed this one.
        g("They're mine. I was here a few days ago."),
        // RAPHAEL, word for word (laconic).
        g("I don't like it here. Not anymore."),
        PStep.Look(Cam(0.8f, 0.42f, 1.55f), 4000),
        n("Inside the wall, the grass is green. No ash has fallen on it."),
        PStep.Look(Cam(0.51f, 0.27f, 1.8f), 5000),
        n("Far behind the hills, the sky is red. It is the middle of the day."),

        PStep.Bg("kamon_03", fadeMs = 1100, cam = Cam(0.5f, 0.4f, 1.12f)),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.4f, 1200),
        PStep.Loop("tick", null, fadeMs = 1200),
        PStep.Look(Cam(0.56f, 0.46f, 1.2f), 14000, Move.LINEAR),
        n("Gogo puts her hand on the door. She doesn't open it."),
        PStep.Choice("door", listOf("We don't have to go in.", "I'm here. Take your time.", "You said we need those files.")),
        PStep.If("door", 0, g("We do. Everything Amasu knew is in there.")),
        PStep.If("door", 1, g("Thank you. I've always come here alone.")),
        PStep.If("door", 2, g("I know what I said.")),
        // Eyes closed, one breath, no words.
        PStep.Music(null, fadeMs = 1500),
        PStep.Bg("kamon_04", fadeMs = 450, cam = Cam(0.56f, 0.46f, 1.2f)),
        PStep.Sound(R.raw.pro_sfx_breath, 1f),
        PStep.Wait(3200),
        PStep.Touch("Open the door with her", 0.69f, 0.62f),
        PStep.Reel(3400, listOf(
            Cue.Sound(0, R.raw.pro_sfx_shutter, 1f), Cue.Jolt(0, 2f, 500, 40, 90),
            Cue.Look(0, Cam(0.72f, 0.5f, 1.7f), 1500, Move.IN),
            Cue.Black(700, 1f, 700),
            Cue.Loop(1300, "wind", R.raw.pro_amb_wind, WIND * 0.2f, 600),
            Cue.Shot(1900, "kamon_05", Cam(0.63f, 0.46f, 1.5f), Cam(0.5f, 0.5f, 1f), 11000, Move.SOFT, fx = setOf(Fx.DUST)),
            Cue.Black(1900, 0f, 1500)), bars = false),
        PStep.Wait(1600),
        n("The house is cold and quiet. Two red shapes stand in the middle of the room, side by side."),
        PStep.Choice("parents", listOf("What are they?", "Gogo... Who are they?")),
        // RAPHAEL, word for word.
        g("These are my parents... This is what ultimately happens when the curse has progressed... The crystal takes everything."),
        PStep.Wait(1200),
        PStep.Look(Cam(0.62f, 0.48f, 1.35f), 9000),
        // In her dream she left the bakery shouting "I'm going, I'm goooone!". Nothing points it out.
        g("Mum, Dad... I'm home."),
        PStep.Wait(1800),
        n("She waits for a moment. The room stays quiet."),
        g("They can still be saved. It would take more magic than I have ever seen. But they can."),

        // ======================================================================== 5. The files (the light turns, 6)
        PStep.Mark("The files"),
        PStep.Sfx(R.raw.kds_mat, 0.6f),
        PStep.Bg("fight_01", fadeMs = 1100, cam = Cam(0.45f, 0.32f, 1.35f), fx = setOf(Fx.DUST)),
        PStep.Loop("tick", R.raw.kds_tick, 0.5f, 2000),
        PStep.Look(Cam(0.52f, 0.52f, 1f), 7000),
        g("I hid Amasu's files under the floor, after the eruption."),
        n("The space under the mat is full of books, scrolls and loose papers."),
        g("I've read all of it, looking for a way to break the curse. I never looked for a way to send someone home."),
        g("There is only one copy. If we ever find a way to save my parents, or to send you home, it will be thanks to these."),
        PStep.Look(Cam(0.55f, 0.66f, 1.15f), 1600),
        PStep.Touch("Reach for the book", 0.594f, 0.84f),
        // The finger touches the book and every sound stops.
        PStep.Reel(1500, listOf(
            Cue.Hit(0, R.raw.pro_sfx_paper_grab, 0.6f), Cue.Jolt(0, 0f, 1, 40, 100),
            Cue.Loop(500, "tick", null, fadeMs = 30), Cue.Loop(500, "wind", null, fadeMs = 30)), bars = false),
        n("The ticking has stopped."),
        PStep.Reel(5200, listOf(
            Cue.Sound(0, R.raw.pro_sfx_influence_long, 0.8f),
            Cue.Shot(300, "fight_02", Cam(0.55f, 0.66f, 1.15f), Cam(0.45f, 0.36f, 1.2f), 4900, Move.SOFT, fadeMs = 2600, fx = setOf(Fx.EMBERS)),
            Cue.Loop(600, "rumble", R.raw.pro_amb_rumble, 0.35f, 3500),
            Cue.Quake(900, 1.5f, 3500), Cue.Jolt(2600, 0f, 1, 200, 50))),
        // Something flies over the house: four wing beats, each one closer.
        PStep.Loop("heart", R.raw.kds_heart, 0.6f, 800),
        PStep.Reel(5000, listOf(
            Cue.Shot(0, "fight_03", Cam(0.4f, 0.5f, 1.55f), Cam(0.4f, 0.2f, 1.45f), 2600, Move.SOFT, fx = setOf(Fx.EMBERS)),
            Cue.Hit(300, R.raw.kds_wing, 0.35f, 0.95f), Cue.Jolt(720, 3f, 400, 60, 60),
            Cue.Hit(1600, R.raw.kds_wing, 0.55f, 0.9f), Cue.Jolt(2020, 5f, 450, 90, 110),
            Cue.Hit(2800, R.raw.kds_wing, 0.8f, 0.85f), Cue.Jolt(3220, 8f, 500, 120, 170),
            Cue.Hit(3850, R.raw.kds_wing, 1f, 0.8f), Cue.Jolt(4270, 12f, 600, 180, 230))),
        g("There's something above the house."),
        PStep.Reel(620, listOf(
            Cue.Shot(0, "fight_04", Cam(0.36f, 0.8f, 1.8f), Cam(0.52f, 0.42f, 1.08f), 520, fx = setOf(Fx.EMBERS)),
            Cue.Hit(0, R.raw.kds_whip, 0.8f), Cue.Jolt(60, 7f, 450))),
        PStep.Say("Gogo", "STAY INSIDE!", loud = true),
        PStep.Reel(1500, listOf(
            Cue.Hit(0, R.raw.pro_sfx_stairs, 0.8f),
            Cue.Look(0, Cam(0.8f, 0.4f, 1.6f), 900, Move.IN),
            Cue.Black(500, 1f, 500), Cue.Loop(500, "rumble", null, fadeMs = 700))),

        // ======================================================================== 6. The dragon (first contact, 7 to 9)
        PStep.Mark("The dragon"),
        // In pieces first (a wing, the tails, an eye), each between two blacks. Then silence. Then all of him.
        PStep.Reel(13200, listOf(
            Cue.Black(0, 1f), Cue.Quake(0, 0f), Cue.Loop(0, "heart", R.raw.kds_heart, 1f, 300),
            Cue.Shot(1200, "fight_05", Cam(0.1f, 0.24f, 2.7f), Cam(0.17f, 0.28f, 2.5f), 1000, Move.LINEAR), Cue.Black(1200, 0f),
            Cue.Hit(1000, R.raw.kds_wing, 1f, 0.75f), Cue.Black(2050, 1f, 120),
            Cue.Shot(3100, "fight_05", Cam(0.5f, 0.84f, 2.4f), Cam(0.68f, 0.8f, 2.4f), 1000, Move.LINEAR), Cue.Black(3100, 0f),
            Cue.Hit(3050, R.raw.kds_scrape, 0.8f, 0.8f), Cue.Black(4000, 1f, 120),
            Cue.Shot(5000, "fight_08", Cam(0.225f, 0.645f, 3.2f), Cam(0.225f, 0.645f, 2.7f), 1400, Move.LINEAR), Cue.Black(5000, 0f),
            Cue.Hit(5000, R.raw.kds_eye, 1f), Cue.Jolt(5000, 0f, 1, 250, 120), Cue.Black(6300, 1f, 120),
            Cue.Loop(6300, "heart", null, fadeMs = 60),
            Cue.Shot(7500, "fight_05", Cam(0.585f, 0.27f, 2.3f), Cam(0.5f, 0.45f, 1f), 5200, Move.OUT, fx = setOf(Fx.EMBERS)),
            Cue.Black(7500, 0f), Cue.Flash(7500, RED, 0.55f, 900), Cue.Hit(7500, R.raw.kds_roar, 1f),
            Cue.Jolt(7500, 20f, 2200, 900, 255), Cue.Quake(7500, 6f), Cue.Quake(9800, 2f, 2500),
            Cue.Music(8600, R.raw.kds_mus_fight, 0.5f, 900))),
        n("The dragon is bigger than the castle."),
        // Gogo from above: a slow climb from her hands to her face, without words.
        // RAPHAEL: her first words when she sees him are yours. They go right after this Reel.
        PStep.Reel(6800, listOf(
            Cue.Shot(0, "fight_06", Cam(0.5f, 0.93f, 1.08f), Cam(0.52f, 0.42f, 1.08f), 5600, Move.SOFT, fadeMs = 500),
            Cue.Music(0, R.raw.kds_mus_fight, 0.16f, 900), Cue.Loop(0, "heart", R.raw.kds_heart, 0.9f, 500),
            Cue.Quake(0, 1f, 600))),
        // His tail tears off the roof (seen from inside, where the player is), then strikes her shield. It holds.
        PStep.Reel(9000, listOf(
            Cue.Music(0, R.raw.kds_mus_fight, 0.6f, 500), Cue.Loop(0, "heart", null, fadeMs = 300),
            Cue.Shot(0, "fight_05", Cam(0.62f, 0.8f, 2f), Cam(0.36f, 0.7f, 1.5f), 620, Move.IN), Cue.Hit(120, R.raw.kds_whip, 1f, 0.8f),
            Cue.Red(620, 0.8f), 
            // Gogo is outside by now: the camera stays right of where she stands in this painting (x above 0.35).
            Cue.Shot(620, "kamon_05", Cam(0.69f, 0.36f, 1.75f), Cam(0.685f, 0.3f, 1.58f), 2700, fx = setOf(Fx.ROOF, Fx.DEBRIS, Fx.EMBERS)),
            Cue.Hit(620, R.raw.kds_roof, 1f), Cue.Jolt(620, 20f, 1600, 700, 255), Cue.Quake(620, 7f),
            Cue.Red(3500, 0f), Cue.Shot(3500, "fight_07", Cam(0.5f, 0.3f, 1.7f), Cam(0.52f, 0.48f, 1.04f), 420),
            Cue.Hit(3440, R.raw.kds_impact, 1f), Cue.Flash(3500, BLUE, 0.75f, 700), Cue.Jolt(3500, 24f, 900, 350, 255), Cue.Quake(3500, 4f),
            Cue.Loop(3500, "shield", R.raw.kds_shield, 0.3f, 300),
            Cue.Hit(5300, R.raw.kds_whip, 0.7f, 0.9f), Cue.Hit(5640, R.raw.kds_impact, 0.9f, 0.85f), Cue.Flash(5700, BLUE, 0.5f, 600), Cue.Jolt(5700, 17f, 800, 250, 220),
            Cue.Look(6000, Cam(0.53f, 0.54f, 1.3f), 3000), Cue.Quake(6400, 1.5f, 1500))),
        n("The shield holds."),

        // ======================================================================== 7. The player runs out (the choice)
        PStep.Reel(2600, listOf(
            Cue.Loop(0, "shield", null, fadeMs = 500), Cue.Music(0, R.raw.kds_mus_fight, 0.3f, 900), Cue.Red(0, 0.8f),
            Cue.Shot(0, "kamon_05", Cam(0.685f, 0.18f, 1.58f), Cam(0.685f, 0.3f, 1.58f), 5000, Move.SOFT, fadeMs = 500, fx = setOf(Fx.ROOF, Fx.EMBERS)),
            Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND, 600))),
        n("The roof is gone. Red light falls on the floor, on the files, and on Gogo's parents."),
        PStep.Choice("run", listOf("Stay inside, like she told you.", "Run to her.")),
        PStep.If("run", 0, n("The wall next to you cracks from the floor to the top. You can't stay here. You run.")),
        PStep.If("run", 1, n("You run out of the house, into the street.")),
        PStep.Reel(1900, listOf(
            Cue.Hit(0, R.raw.pro_sfx_stairs, 1f), Cue.Look(0, Cam(0.8f, 0.5f, 2.2f), 1000, Move.IN), Cue.Quake(0, 5f, 200),
            Cue.Black(600, 1f, 400), Cue.Quake(1100, 0f), Cue.Red(1100, 0f),
            // The battle drops out. Only the wind and a heartbeat.
            Cue.Music(700, null, fadeMs = 700), Cue.Loop(700, "heart", R.raw.kds_heart, 0.9f, 600))),
        PStep.Bg("fight_05", fadeMs = 0, cam = Cam(0.5f, 0.42f, 1f), fx = setOf(Fx.EMBERS)),
        PStep.Look(Cam(0.52f, 0.42f, 1.12f), 9000, Move.LINEAR),
        PStep.FadeIn(700),
        PStep.Wait(900),
        n("The dragon stops moving."),
        // First the head without a face, then both hands and their eyes.
        PStep.Reel(4600, listOf(
            Cue.Shot(0, "fight_08", Cam(0.66f, 0.24f, 1.7f), Cam(0.66f, 0.27f, 1.6f), 2200, Move.LINEAR, fadeMs = 600, fx = setOf(Fx.EMBERS)),
            Cue.Look(2000, Cam(0.5f, 0.62f, 1f), 1300, Move.SOFT),
            Cue.Hit(2700, R.raw.kds_eye, 0.9f, 1.1f), Cue.Jolt(2700, 0f, 1, 90, 90), Cue.Hit(3300, R.raw.kds_eye, 1f, 0.95f), Cue.Jolt(3300, 2f, 500, 150, 130))),
        n("He has no face. There is an eye in each of his hands, and both of them are looking at you."),
        PStep.Look(Cam(0.26f, 0.72f, 2.2f), 1100, Move.OUT),
        PStep.Say("Gogo", "RUN, {name}!", loud = true),

        // ======================================================================== 8. The spell (10 out of 10)
        PStep.Mark("The spell"),
        PStep.Reel(SPELL_END + 7400, listOf<Cue>(
            Cue.Loop(0, "heart", null, fadeMs = 300), Cue.Loop(0, "wind", R.raw.pro_amb_wind, WIND * 0.8f, 600),
            Cue.Shot(0, "fight_09", Cam(0.617f, 0.66f, 2.3f), Cam(0.617f, 0.6f, 2.0f), 3000, Move.LINEAR, fadeMs = 500, fx = setOf(Fx.TOWER, Fx.EMBERS)),
            Cue.Music(SPELL_AT - 40, R.raw.kds_mus_tower, 0.85f, 30, loop = false),
            // The camera climbs with the rings.
            Cue.Look(SPELL_AT + 1800, Cam(0.617f, 0.53f, 1.7f), 1600, Move.OUT),
            Cue.Look(SPELL_AT + 3600, Cam(0.6f, 0.46f, 1.4f), 2200, Move.OUT),
            Cue.Look(SPELL_AT + 6000, Cam(0.55f, 0.36f, 1.12f), 2600, Move.OUT),
            Cue.Look(SPELL_AT + 9000, Cam(0.55f, 0.42f, 1f), 1400, Move.OUT),
            Cue.Quake(SPELL_AT, 1f), Cue.Quake(SPELL_AT + 3600, 2.5f, 2400), Cue.Quake(SPELL_AT + 6000, 5f, 3000), Cue.Quake(SPELL_AT + 9000, 9f, 3600),
            Cue.Loop(SPELL_AT, "rumble", R.raw.pro_amb_rumble, 0.15f, 500), Cue.Loop(SPELL_AT + 6000, "rumble", R.raw.pro_amb_rumble, 0.6f, 5000),
            Cue.Blaze(SPELL_AT + 9000, 700), Cue.Flash(SPELL_AT + 9000, RED, 0.45f, 900),
            // Everything pulls back toward him while the cymbal climbs...
            Cue.Sound(SPELL_END - 3750, R.raw.pro_sfx_cut, 0.8f),
            Cue.Look(SPELL_END - 2300, Cam(0.617f, 0.62f, 1.9f), 2300, Move.IN),
            // ...and stops. Half a second without a sound, without a movement.
            Cue.Silence(SPELL_END), Cue.Quake(SPELL_END, 0f, 0),
            // He fires.
            Cue.Shot(SPELL_END + 550, "fight_10", Cam(0.17f, 0.22f, 2.6f), Cam(0.52f, 0.5f, 1f), 520, Move.OUT),
            Cue.Hit(SPELL_END + 520, R.raw.kds_beam, 1f), Cue.Flash(SPELL_END + 550, WHITE, 0.95f, 700),
            Cue.Jolt(SPELL_END + 550, 26f, 2600, 1700, 255), Cue.Quake(SPELL_END + 550, 11f),
            Cue.Look(SPELL_END + 1150, Cam(0.72f, 0.7f, 1.5f), 1500, Move.IN),
            Cue.Flood(SPELL_END + 1250, 1300),
            // White, then nothing. The next illustrations start here.
            Cue.Silence(SPELL_END + 2750), Cue.Black(SPELL_END + 2750, 1f), Cue.Quake(SPELL_END + 2750, 0f, 0))
            + RINGS.mapIndexed { i, t -> Cue.Ring(SPELL_AT + t, i + 1) }
            + RINGS.mapIndexed { i, t -> Cue.Hit(SPELL_AT + t, R.raw.kds_ring, 0.55f + 0.045f * i, 0.8f + 0.09f * i) }
            + RINGS.mapIndexed { i, t -> Cue.Jolt(SPELL_AT + t, 2f + i, 420, 60L + 14 * i, 70 + 18 * i) }),
        PStep.Card("To be continued"),
        PStep.Wait(600),
    )

    /** The parts of the scene and where each one starts (for the "Gogo Dragon" icon). */
    val parts: List<Pair<String, Int>> = steps.mapIndexedNotNull { i, s -> (s as? PStep.Mark)?.let { it.title to i } }
}
