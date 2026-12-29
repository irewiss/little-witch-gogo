package com.littlewitch.gogo

/**
 * The visual-novel prologue (storyboard Doc "Gogo storyboard: day 1 to 3", sections 2b, 10 and 11, 2026-12-17).
 * Every line is Raphael's text with the light grammar fixes recorded in the Doc; the Amasu scene is the Doc's draft
 * that he edited (box 9 fixed by him). No line here was invented by the build.
 *
 * The script is a flat list of steps. State steps (background, music, loops, who stands on stage) are replayed when
 * the prologue resumes from its save point; stops (a line, a letter page, a player action) are where it saves.
 */
sealed class PStep {
    // ---- State: replayed on resume.
    /** Background: an image in assets/prologue, or "observatory" / "atelier" (the game's paintings), "black", "white".
     *  [dim]: darkened (shutters closed); [smoke]: the dream circle puffs; [sparks]: fire sparks; [ash]: grey motes.
     *  [cam]: where the camera starts (null: the whole painting, still); [fx]: more effects drawn over it. */
    data class Bg(val name: String, val fadeMs: Int = 700, val dim: Float = 0f, val smoke: Boolean = false,
                  val sparks: Boolean = false, val ash: Boolean = false, val eyeGlow: Boolean = false,
                  val cam: Cam? = null, val fx: Set<Fx> = emptySet()) : PStep()
    /** The camera travels to [to] over [ms] while the scene goes on (needs a [Bg] with a [Bg.cam]). */
    data class Look(val to: Cam, val ms: Int, val move: Move = Move.SOFT) : PStep()
    /** Red light falls on the picture (0 none, 1 full). */
    data class Red(val to: Float, val ms: Int) : PStep()
    /** The evening falls on every picture (0 as painted, 1 almost night). The image files stay as Raphael made them. */
    data class Dusk(val to: Float, val ms: Int) : PStep()
    /** The ground trembles until told otherwise ([to] in dp, 0 = still). */
    data class Quake(val to: Float, val ms: Int) : PStep()
    /** How strongly the magic in the painting shines (the cave's circle, and Hizan's gold: see [Fx]): 0 barely, 1 full. */
    data class Shine(val to: Float, val ms: Int) : PStep()
    /** The name of a part of the story: the chapter list of the "Gogo Dragon" icon and of the developer menu (DevMenu.kt).
     *  Never right before a [Choice]: it clears the line that stays under the answers. */
    data class Mark(val title: String) : PStep()
    data class Music(val res: Int?, val vol: Float = 0.6f, val fadeMs: Int = 1500, val loop: Boolean = true) : PStep()
    /** A looping ambience under its own key (null res stops it). [pan]: where it comes from, -1 left to 1 right. */
    data class Loop(val key: String, val res: Int?, val vol: Float = 0.5f, val fadeMs: Int = 1200, val pan: Float = 0f) : PStep()
    /** Who stands on stage: Gogo on the left, the other speaker on the right (portrait names in assets/prologue). */
    data class Stage(val left: String?, val right: String?) : PStep()
    /** Colour drains out of the picture (0 = full colour, 1 = grey). */
    data class Drain(val to: Float, val ms: Int) : PStep()

    // ---- Live only.
    data class Sfx(val res: Int, val vol: Float = 0.8f) : PStep()
    /** A long one-shot sound (MediaPlayer). */
    data class Sound(val res: Int, val vol: Float = 0.8f) : PStep()
    data class Wait(val ms: Long) : PStep()
    /** A title card ("Prologue", "Kamon, morning"): fades in over the picture, holds, fades out. */
    data class Card(val text: String, val bowls: Bowls? = Bowls()) : PStep()

    // ---- Stops: the prologue saves here.
    /** A VN box. [who] null = narration. [face] changes that speaker's portrait. [loud]: a shout (big text, shake,
     *  haptic). [flash]: the one-off grey-bakery flash plays under this line. [thought]: Gogo thinks it, she doesn't say it
     *  (italics in a softer lavender, the VN convention; the name plate stays hers). [quiet]: almost a whisper (smaller
     *  text that writes itself slowly). */
    data class Say(val who: String?, val text: String, val face: String? = null, val loud: Boolean = false,
                   val flash: Boolean = false, val thought: Boolean = false, val quiet: Boolean = false,
                   /** The text rests for half a second at each "..." instead of typing straight through. */ val beats: Boolean = false,
                   /** Something interrupts her: the line goes on by itself as soon as it is written. */ val cut: Boolean = false,
                   /** Gogo speaks the language of her trance: drawn in signs nobody can read ([TranceRunes]). */ val rune: Boolean = false,
                   /** A locked timer (Raphael, 2026-12-26): no tap, no Skip and no button. The line writes itself at its own pace, stays
                    *  this many ms after its last letter, then the story goes on by itself. */ val lock: Int? = null,
                   /** What happens while a locked line stays: each cue counts from its last letter. */ val cues: List<Cue> = emptyList()) : PStep()
    /** The player picks one answer (saved under [id]); the answer is the player's own words, shown in the log. */
    data class Choice(val id: String, val options: List<String>,
                      /** The player whispers: smaller letters, as in a [Say.quiet] line. */ val quiet: Boolean = false) : PStep()
    /** A locked cinematic: the close-up glitches, softly at first, as the Red Crystal's rumble takes over the music. */
    data object Cinematic : PStep()
    /** The Atelier's magic circle puzzle (rotating rings) that ends the prologue. */
    data object Circle : PStep()
    /** From full black, the picture fades in over [ms] (after the eruption's cut). */
    data class FadeIn(val ms: Int) : PStep()
    /** A question menu: the player asks any of [questions], in any order, and hears each answer; [leave] (always offered)
     *  ends it, and so does running out of questions. A question with [Q.after] is offered only once that one was asked. */
    data class Ask(val id: String, val questions: List<Q>, val leave: String) : PStep() {
        data class Q(val text: String, val answer: Say, val after: Int = -1, /** A second box of the same answer. */ val then: Say? = null)
    }
    /** [step] plays only if the player picked [option] at the choice [id]. */
    data class If(val id: String, val option: Int, val step: PStep) : PStep()
    /** One paragraph of Baku's letter on the letter page. */
    data class Letter(val text: String, val sign: String? = null) : PStep()
    /** The dream circle: the rune mini-game. */
    data object Runes : PStep()
    /** The grey bakery: the player looks for the letter on the counter. */
    data object Search : PStep()
    /** The player gives the letter to Gogo. */
    data object Give : PStep()
    /** The player types their name. */
    data object Name : PStep()
    /** The player touches a point of the painting ([x], [y] in 0..1), or Gogo herself ([gogo]): prompt and pulsing pointer.
     *  [anywhere]: a tap on any part of the screen counts, for a black screen where there is nothing to aim at. */
    data class Touch(val prompt: String, val x: Float = 0.5f, val y: Float = 0.5f, val gogo: Boolean = false, val anywhere: Boolean = false) : PStep()
    /** Gogo falls asleep on her feet: heavy eyes, one last fight, eyes closed, and her head drops. Gogo-shaped bubbles rise from her hat
     *  until [Wake] (see [Doze]). The line before it stays in the box. It ends [rest] ms after her head has dropped. */
    data class Drowse(val rest: Int = 900) : PStep()
    /** The player taps her [taps] times. She always wakes up. [gentle]: no bubbles, no jump, only soft taps and her eyes opening slowly. */
    data class Wake(val prompt: String, val taps: Int = 3, val gentle: Boolean = false) : PStep()
    /** The player presses on a point of the painting for [ms] in all. Bringing her back takes several presses: [press] is the number of
     *  this one (1 to 4), and [from], [to] say how much of her life it gives back (0 to 1; the one that ends at 1 is the last).
     *  The vibrations, the heartbeats and the light grow with it ([Fx.WOUND] draws the light). A lifted finger loses nothing but the
     *  last seconds of the last press, and [again] takes the place of [prompt]. */
    data class Hold(val prompt: String, val again: String, val x: Float, val y: Float, val ms: Int,
                    val press: Int, val from: Float, val to: Float,
                    /** Hizan is charging his next spell while the player presses: it is only heard. One ring follows each of these heartbeats
                     *  (1 = the first), and never comes twice. */ val rings: List<Int> = emptyList()) : PStep() { val last get() = to >= 1f }
    /** A magic circle in the painting: [Touch] it, then the constellation of [place] opens. */
    data class Stars(val place: String, val prompt: String, val x: Float, val y: Float,
                     /** Forces a puzzle level (0-based) instead of the place's own; the prologue's circle is level 1. */ val signal: Int? = null,
                     /** The finished constellation sinks onto the Atelier's floor circle (the prologue's only). */ val sink: Boolean = false) : PStep()
    /** A locked piece of film, [ms] long: shots, sounds, shakes and light, each at its own moment (see [Cue]). */
    data class Reel(val ms: Int, val cues: List<Cue>, val bars: Boolean = true) : PStep()
    /** Gogo runs off and the shutters open. */
    data object Exit : PStep()
    /** The dream comes apart: glass, the eruption, black, silence. */
    data object Breakdown : PStep()
}

/** The camera over a painting: [x], [y] = the point of the painting (0..1) in the middle of the screen, [z] = zoom
 *  (1 = the painting just covers the screen). The edges of the painting never show. */
data class Cam(val x: Float, val y: Float, val z: Float = 1f)

/** How a camera move feels: SOFT starts and ends gently, OUT hits fast and settles, IN winds up, LINEAR never changes pace. */
enum class Move { SOFT, OUT, IN, LINEAR }

/** Effects drawn over a painting. Soft round lights only (never 4-point sparkles, Raphael 2026-12-20). */
enum class Fx {
    /** The Atelier's circle glows gently: it is awake. */ ATELIER_CIRCLE,
    /** The Atelier's circle, still asleep: only a faint, slow pulse that draws the eye to it. */ ATELIER_CIRCLE_ASLEEP,
    /** The cave's circle follows [PStep.Shine]. */ CAVE_CIRCLE,
    /** Red glints between Kamon's roof tiles. */ GLINTS,
    /** The red light behind the hills breathes. */ HORIZON,
    /** Dust in the light of the window. */ DUST,
    /** Red motes in the air. */ EMBERS,
    /** A soft light inside the crystal of whichever of Gogo's parents is speaking (kamon_09). It follows [PStep.Shine]: at 1 it is in
     *  the smaller one, at 2 it has passed to the taller one, at 0 and from 3 on it is in neither. */ PARENTS,
    /** Pieces of the roof fly past (the first seconds of the picture). */ DEBRIS,
    /** The spell over the valley: rings light up one by one ([Cue.Ring]). */ TOWER,
    // Hizan's magic, in gold. All of these but GOLD follow [PStep.Shine].
    /** Gold dust in the air. */ GOLD,
    /** The two rings turn around her raised hand (fight_11). */ HAND,
    /** Light bursts from under her palm (fight_12). */ PALM,
    /** The dome over the house (fight_14); each [Cue.Ring] cracks it. */ DOME,
    /** The pieces of the dome in her arm: seen from the front (fight_15a to 15c). */ ARM_FRONT,
    /** The same, seen from the side (fight_16b and fight_17b). */ ARM_BACK,
    /** The light grows from the wound to her green eye, and beats with her heart (fight_19, driven by [PStep.Hold]). */ WOUND,
}

/** One thing that happens in a [PStep.Reel], [at] ms after it starts. */
sealed class Cue {
    abstract val at: Int
    /** A new picture: hard cut, or a crossfade of [fadeMs]. The camera goes from [from] to [to] over [ms]. */
    data class Shot(override val at: Int, val img: String, val from: Cam, val to: Cam, val ms: Int, val move: Move = Move.OUT,
                    val fadeMs: Int = 0, val fx: Set<Fx> = emptySet()) : Cue()
    /** The camera moves on inside the same picture. */
    data class Look(override val at: Int, val to: Cam, val ms: Int, val move: Move = Move.SOFT) : Cue()
    /** A short sound; [rate] changes its pitch (0.5 to 2). */
    data class Hit(override val at: Int, val res: Int, val vol: Float = 0.9f, val rate: Float = 1f) : Cue()
    /** A long sound that plays once. */
    data class Sound(override val at: Int, val res: Int, val vol: Float = 0.8f) : Cue()
    /** Music (null fades it out). [loop] false: it plays once. */
    data class Music(override val at: Int, val res: Int?, val vol: Float = 0.6f, val fadeMs: Int = 400, val loop: Boolean = true) : Cue()
    /** [speed] plays it faster at the same pitch (0.5 to 2), for example the red crystals' crackle in a fight: stay near 1.35. Give the same key again to change it. */
    data class Loop(override val at: Int, val key: String, val res: Int?, val vol: Float = 0.5f, val fadeMs: Int = 400, val speed: Float = 1f) : Cue()
    /** One blow: the picture jumps ([dp], fading over [ms]) and the phone buzzes ([buzz] ms at [amp] 1..255). */
    data class Jolt(override val at: Int, val dp: Float, val ms: Int = 500, val buzz: Long = 0, val amp: Int = 0) : Cue()
    data class Quake(override val at: Int, val to: Float, val ms: Int = 400) : Cue()
    /** A burst of light over the whole screen that fades over [ms]. */
    data class Flash(override val at: Int, val color: Long, val alpha: Float, val ms: Int = 500) : Cue()
    data class Red(override val at: Int, val to: Float, val ms: Int = 0) : Cue()
    /** See [PStep.Dusk]. */
    data class Dusk(override val at: Int, val to: Float, val ms: Int = 0) : Cue()
    /** Fades to black (1) or back to the picture (0). */
    data class Black(override val at: Int, val to: Float, val ms: Int = 0) : Cue()
    data class Shine(override val at: Int, val to: Float, val ms: Int = 0) : Cue()
    /** The [n]-th ring of the spell lights up (1 to 10); over [Fx.DOME], the dome cracks for the [n]-th time. */
    data class Ring(override val at: Int, val n: Int) : Cue()
    /** The whole spell burns (the painting as it is). */
    data class Blaze(override val at: Int, val ms: Int) : Cue()
    /** White light grows out of the lower right corner until it covers everything. */
    data class Flood(override val at: Int, val ms: Int) : Cue()
    /** Gogo trips: her portrait tips over and drops out of the picture, and a cloud of ash rises where she lands ([TRIP_MS] later). */
    data class Fall(override val at: Int) : Cue()
    /** Every sound stops dead. */
    data class Silence(override val at: Int) : Cue()
}

object PrologueScript {
    private fun g(text: String, face: String? = null) = PStep.Say("Gogo", text, face)
    private fun baku(text: String, face: String? = null) = PStep.Say("Baku", text, face)
    private fun amasu(text: String, face: String? = null) = PStep.Say("Amasu", text, face)
    private fun n(text: String) = PStep.Say(null, text)

    /** Volumes from Raphael's notes: robe flapping -25 %, winter wind -15 %. */
    private const val FLAP = 0.75f * 0.8f
    private const val WIND = 0.85f * 0.6f

    val steps: List<PStep> = listOf(
        PStep.Mark("Cold open"),
        // ---------------- P0 Cold open (Raphael's 4 lines). Music: Intro First Encounter.
        PStep.Bg("black", fadeMs = 0),
        // Raphael's remastered "First Encounter (Polished)". It loops for as long as the player stays on a line (Raphael,
        // 2026-12-25: the music must never stop here): before its fade-out it crossfades back to an earlier spot (see ProAudio's
        // seams). The glitch build-up after the four lines cuts it. The old track pro_music_cold stays for the later scenes.
        PStep.Music(R.raw.kds_mus_files, 0.6f, 2500),
        PStep.Card("Prologue", bowls = null),
        PStep.Bg("close_19", fadeMs = 1600),
        PStep.Wait(900),
        g("He-hello? Is someone there?... I think... I can see you."),
        PStep.Bg("close_20", fadeMs = 500),
        g("I've been seeing things for a while now. Are you real?"),
        PStep.Bg("close_29", fadeMs = 500),  // Raphael: worried and sad here, not smiling
        g("Please, if you're real, don't go. I'm so alone."),
        PStep.Bg("close_21", fadeMs = 500),
        g("Wait... I'll show you around. You'll see! I'm sure you'll want to stick around!"),

        // Raphael (2026-12-18): a locked glitch build-up, then a hard cut to her running down the hill.
        PStep.Cinematic,

        // ---------------- P1 The dream day: Gogo runs down to the village (Raphael's narration).
        PStep.Music(null, fadeMs = 60),
        PStep.Mark("The dream day"),
        PStep.Bg("cg_running", fadeMs = 0),
        PStep.Music(R.raw.pro_music_kamon, 0.55f, 1200),
        PStep.Loop("birds", R.raw.pro_amb_birds, 0.4f, 800),
        PStep.Card("Kamon, morning", bowls = null),
        PStep.Sfx(R.raw.pro_sfx_stairs, 0.9f),
        n("It's just another day in Kamon. Gogo is running down the stairs far too fast, as usual."),
        PStep.Sound(R.raw.pro_sfx_flap, FLAP),
        n("Her footsteps awaken the creatures hiding in the tall grass beside the observatory's stone pathway, while her robe flaps wildly behind her in the cold air."),
        n("Her father keeps reminding her that *\"Being late is not a career choice and you cannot do good if you do late!\"*"),
        n("But sometimes you don't get to choose anything."),
        PStep.Mark("The sputtering circle"),
        PStep.Bg("observatory", fadeMs = 900, smoke = true),
        PStep.Loop("hiss", R.raw.pro_sfx_hiss, 0.45f, 800),
        n("For example, this morning was all good and smooth sailing, until the magic circle at the observatory started sputtering,"),
        n("and white clouds of dusty smoke were coming out from the cracks along its runes."),
        n("It was as if it had been eating a whole bag of flour and was trying to spit it out."),
        n("And it sounds fun until it happens to you. It happened to Gogo just the one time and she never forgot."),
        PStep.Runes,
        PStep.Loop("hiss", null, fadeMs = 600),
        PStep.Bg("observatory", fadeMs = 0, smoke = false),
        PStep.Wait(500),
        // Raphael (2026-12-26): after the first puzzle, a fade to black (held a moment), then the bakery fades in.
        PStep.Loop("birds", null, fadeMs = 1500),
        PStep.Reel(1900, listOf(Cue.Black(0, 1f, 1200)), bars = false),

        PStep.Mark("The bakery"),
        // ---------------- The bakery, shutters still closed. It fades in from black.
        PStep.Bg("bg_bakery", fadeMs = 0, dim = 0.62f),
        PStep.Loop("fire", R.raw.pro_amb_fire, 0.45f, 1500),
        PStep.Loop("oven", R.raw.pro_amb_oven, 0.3f, 1500),
        PStep.Reel(1600, listOf(Cue.Black(0, 0f, 1500)), bars = false),
        n("Gogo's father is the baker of the village."),
        n("Every single day he puts the bread out on the shelves before the sun has even managed to reach the top of the highest trees in Kamon."),
        // Name reveal (Raphael).
        g("My father hates it when I'm late for the opening. I help him every morning and...", "gogo_11"),
        PStep.Say("Baku", "MOJIWARA KOKONE! YOU ARE LATE AGAIN!", loud = true),
        g("Ah, here we go... Oh, by the way, my name is Kokone, but everyone calls me Gogo! Nice to meet you!", "gogo_23"),
        // Bakery dialogue (Raphael).
        baku("Why are you late again?", "baku_04"),
        // Choices 1-5 (Raphael approved 2026-12-18). In 1-3 the player picks what Gogo says; in 4-5 the player answers her.
        PStep.Choice("late", listOf("I'm sorry, Dad!", "I'm not late, the sun came up early!")),
        PStep.If("late", 0, g("I'm sorry, Dad!", "gogo_23")),
        PStep.If("late", 1, g("I'm not late, the sun came up early!", "gogo_13")),
        baku("You know that...", "baku_04"),
        PStep.Look(Cam(0.5f, 0.5f, 1.08f), 14000),  // slow move so the picture never sits still (Raphael)
        g("Yes, yes! YES! You can't do good if you do late!", "gogo_23"),
        baku("That's not what I was going to say.", "baku_01"),
        g("Isn't it though?", "gogo_13"),
        baku("No. I was going to say that I've always been okay with you becoming an apprentice,", "baku_02"),
        baku("but until you become a real apprentice, we still need you at the bakery!", "baku_05"),  // Raphael: falsely stern
        baku("Now, please go and open the shop before I change my mind!", "baku_03"),
        PStep.Choice("bun", listOf("Grab a bun on the way out.", "Run straight out.")),
        PStep.If("bun", 0, g("Just one! I'll eat it on the way!", "gogo_13")),
        PStep.Sfx(R.raw.pro_sfx_stairs, 0.8f),
        PStep.Say("Gogo", "I'm going, I'm going, I'm goooone!...", face = "gogo_24", flash = true),
        PStep.Exit,
        PStep.Stage(null, null),

        PStep.Mark("Amasu's visit"),
        // ---------------- Amasu's visit (Doc section 11 + "Amasu scene end", box 9 fixed by Raphael).
        PStep.Wait(400),
        PStep.Stage("gogo_12", null),
        n("The shop smells of warm bread. Gogo sweeps the front step while Baku puts a second batch in the oven."),
        PStep.Sfx(R.raw.pro_sfx_door, 0.7f),
        // Amasu's faces (Raphael, build 554): never amasu_03 (its beard barely shows at game size), never the same face for
        // several lines in a row, and each face must fit its line. 04 = talking, 05 = closed mouth, 01 = stern, 02 = laughing.
        PStep.Stage("gogo_12", "amasu_05"),
        n("Professor Amasu comes in, brushing blossom petals off his coat."),
        amasu("Good morning, Gogo. You look tired. Did you sleep?", "amasu_04"),
        g("I was at the Observatory before sunrise, to practise my teleportation.", "gogo_12"),
        g("But the Magic Circle has been acting up, so I tried to fix it.", "gogo_12"),
        amasu("You tried to fix the Magic Circle? Alone?", "amasu_01"),
        amasu("You are not an apprentice yet, and I am not your teacher yet. You are the dean's assistant, and that is a good place to start.", "amasu_04"),
        amasu("The university has no student place for you until the next All-leaves Season. That is how it works.", "amasu_05"),
        g("I know. I just wanted to help.", "gogo_13"),  // RAPHAEL
        amasu("I know you have a gift for potions, but fixing a circle's runes is a totally different thing!", "amasu_01"),
        amasu("Next year you must choose your speciality, and choose it carefully.", "amasu_05"),
        PStep.Choice("speciality", listOf("Potions, then. At least I already know where every jar is.",
            "Magic circles. If I can repair this broken one, I can repair any of them.")),
        PStep.If("speciality", 0, g("Potions, then. At least I already know where every jar is.", "gogo_13")),
        PStep.If("speciality", 1, g("Magic circles. If I can repair this broken one, I can repair any of them.", "gogo_27")),  // shocked face = trauma only (Raphael)
        amasu("Remember that... a good witch has a mind clear as water and sharp as a wand.", "amasu_04"),
        PStep.Look(Cam(0.5f, 0.5f, 1.08f), 14000),  // slow move so the picture never sits still (Raphael)
        g("Does it have to be water? Can my mind be clear like tea instead? Hot tea?", "gogo_04"),
        amasu("Tea is mostly water, Kokone.", "amasu_02"),
        amasu("Now, can you tell me what's wrong with the magic circle?", "amasu_04"),
        g("It sputters, and white smoke comes out of the cracks along its runes. Then nothing happens at all.", "gogo_12"),
        // The crack: Gogo's own mind fighting back through Amasu's voice. Kamon theme out, eerie music in, colour drains.
        PStep.Stage("gogo_01", "amasu_05"),
        PStep.Music(R.raw.pro_music_cold, 0.55f, 2500),
        PStep.Loop("fire", null, fadeMs = 1800),
        PStep.Loop("oven", null, fadeMs = 1800),
        PStep.Drain(0.8f, 3000),
        PStep.Wait(2600),
        amasu("The magic circle has never been like this before.", "amasu_01"),
        amasu("This is not normal. None of this, none of it is normal.", "amasu_05"),
        g("Professor? You're frightening me.", "gogo_01"),
        amasu("You have to do something, Gogo.", "amasu_01"),
        amasu("Even if the solution isn't always obvious.", "amasu_05"),
        // A thought, not said aloud (Raphael, 2026-12-17: thoughts in italics).
        PStep.Say("Gogo", "Amasu would never say something like this.", face = "gogo_01", thought = true),
        PStep.Music(R.raw.pro_music_kamon, 0.55f, 2500),
        PStep.Loop("fire", R.raw.pro_amb_fire, 0.45f, 2000),
        PStep.Loop("oven", R.raw.pro_amb_oven, 0.3f, 2000),
        PStep.Drain(0f, 2000),
        amasu("You look pale. Eat something before we go.", "amasu_02"),

        PStep.Mark("The grey bakery"),
        // ---------------- The dream breaks: the grey bakery, only the player sees it.
        PStep.Wait(500),
        PStep.Music(null, fadeMs = 300),
        PStep.Loop("fire", null, fadeMs = 200),
        PStep.Loop("oven", null, fadeMs = 200),
        PStep.Stage(null, null),
        PStep.Bg("bg_bakery_grey", fadeMs = 350, ash = true),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND, 600),
        PStep.Search,
        // Back in the dream: the player hands the letter over.
        PStep.Loop("wind", null, fadeMs = 800),
        PStep.Bg("bg_bakery", fadeMs = 700),
        PStep.Music(R.raw.pro_music_kamon, 0.5f, 1500),
        PStep.Loop("fire", R.raw.pro_amb_fire, 0.45f, 1500),
        PStep.Loop("oven", R.raw.pro_amb_oven, 0.3f, 1500),
        PStep.Stage("gogo_11", null),
        PStep.Give,
        g("Where did you find this? It's Dad's handwriting.", "gogo_25"),

        PStep.Mark("Baku's letter"),
        // ---------------- Baku's letter (Raphael's text, with the fixes recorded in the Doc). Piano "Childhood" loop.
        PStep.Music(R.raw.pro_music_letter, 0.55f, 1800),
        PStep.Loop("fire", R.raw.pro_amb_fire, 0.2f, 1500),
        PStep.Loop("oven", null, fadeMs = 1500),
        PStep.Stage(null, null),
        // One page: the whole letter scrolls up once, credits style.
        PStep.Letter("My little ladybug,\nI know I don't say it nearly enough, but I'm so proud of you, of what you've become.\n\nYou will make the greatest Apprentice in the world. You'll show them all! Just like you showed me.\n\nI had my doubts, you know, I still remember when you burned half your bed trying to make a spell to change the colour of our dog.\n\nPoor thing, his fur never truly recovered. ...but by the emperor's beard did you show me what you were capable of!\n\nFathers are strange, you see ... We're always scared for our babies when we realise they're suddenly leaving the nest and ...\n\nIt's always too soon for us. But I'm ready to watch you fly away and become what you were always meant to be.\n\nLook over your shoulder and you'll see me there, I have your back!\n\nI'll see you at the ceremony.", sign = "Love, Dad."),

        // ---------------- She chooses (Raphael's narration and lines).
        PStep.Stage("gogo_27", null),
        PStep.Sfx(R.raw.pro_sfx_breath, 0.8f),
        n("She looks at the oven and breathes in deep."),
        PStep.Stage(null, null),
        PStep.Bg("close_20", fadeMs = 600, sparks = true),
        n("The flames throw sparks onto the crystal shards lodged in her green eye, and it shifts colour."),
        PStep.Bg("bg_bakery", fadeMs = 600),
        PStep.Stage("gogo_27", null),
        n("She stands still, as if she had been free-falling only a moment ago, and has now, after a long struggle, finally come to her senses."),
        g("Clear as water... Sharp... As a wand...", "gogo_27"),
        g("A part of me wants to stay here forever. The fire, and the smell of fresh bread.", "gogo_29"),
        g("And Dad... Dad is right there. I can just walk over and give him a hug.", "gogo_27"),
        g("But... I have to go. I have to save them all. Or all of this will have been for nothing.", "gogo_26"),
        PStep.Look(Cam(0.5f, 0.5f, 1.08f), 14000),  // slow move so the picture never sits still (Raphael)
        g("Dad said he had my back. So I'm going to the ceremony.", "gogo_26"),
        g("I'll see you there, Dad. And... I'll see _you_ too.", "gogo_27"),

        PStep.Mark("The eruption"),
        // ---------------- The dream comes apart.
        PStep.Breakdown,

        PStep.Mark("Waking up in the Atelier"),
        // ---------------- Wake-up in the real, dusty Atelier. Text: the full pass of 2026-12-25, approved by Raphael
        // ("make sure that the illustration matches the new text too"). The Red Crystal is no longer named in this scene.
        // Hard cut from the eruption to black on the cymbal peak, then the Atelier fades in (Raphael, 2026-12-18).
        PStep.Bg("atelier", fadeMs = 0, dim = 0.35f, ash = true),
        PStep.Stage("gogo_crouch", null),  // on the floor, one hand on the stone (Raphael's pick, 2026-12-25)
        PStep.Music(R.raw.pro_music_cold, 0.3f, 4000),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.4f, 3000),
        // Raphael (2026-12-18): a full blackout after the cut, then a slow fade in onto her on the floor.
        PStep.Wait(1200),
        PStep.FadeIn(4500),
        g("You saw all of that too... didn't you?", "gogo_crouch"),
        PStep.Choice("saw", listOf("The bakery? The volcano? Yeah... I saw it all.")),
        g("Nobody's ever been in there with me before.", "gogo_crouch"),
        // Getting up the way someone does after a long dream (Raphael 2026-12-24): from the crouch to dizzy, a sleepy stretch, then the name.
        PStep.Sfx(R.raw.kds_cloth, 0.5f),  // she gets up
        PStep.Stage("gogo_31", null),
        n("She holds her head for a moment and looks like she's waiting for the room to stop spinning."),  // Raphael's wording, 2026-12-25
        PStep.Stage("gogo_stretch", null),
        PStep.Sfx(R.raw.pro_sfx_breath, 0.6f),  // the yawn
        g("Owww, my back... I went really deep this time. And I fell asleep on the floor. Again."),  // Raphael's idea, 2026-12-25; stretch portrait stays
        g("Oh! I told you my name, but I never asked for yours!", "gogo_13"),  // she introduced herself in the bakery
        g("What's your name?", "gogo_11"),
        PStep.Name,
        // The name the player typed (Raphael); "Welcome to Nohan!" if there is none.
        g("Welcome to Nohan, {name}!", "gogo_11"),
        // Her joy in close-up: a teary smile, then she wipes the tear away and keeps smiling (holding back tears, not crying).
        // Her portrait leaves first: never her portrait on top of a picture of her face.
        PStep.Stage(null, null),
        PStep.Bg("close_22", fadeMs = 600),
        g("I can't believe you're really here. I'm so happy!"),
        PStep.Bg("close_28", fadeMs = 400),
        g("I've been alone for so long."),
        // Continuity (Raphael 2026-12-18): once she has stood up, she never sits on the floor again.
        // ---------------- The memorillusion: Raphael's text (2026-12-26, "What if we stayed vague and deliver more details later?"). It stays vague on purpose, the details come later in the story.
        // The player answers over her close-up; the Atelier comes back with her apology.
        PStep.Choice("alone", listOf("Alone? But... There were people right here! You were there too!")),
        PStep.Bg("atelier", fadeMs = 600, dim = 0.35f, ash = true),
        PStep.Wait(350),  // her portrait comes in once her close-up has mostly faded
        PStep.Stage("gogo_30", null),
        g("I'm sorry, {name}. What you saw was not entirely real.", "gogo_30"),
        PStep.Choice("real", listOf("It certainly looked real to you.")),
        g("It was a memory from a long time ago... I couldn't tell you when. I've lost count of the days.", "gogo_13"),
        g("We call them memorillusions.", "gogo_12"),
        PStep.Choice("word", listOf("...Well, at least the name checks out.")),
        g("They're extremely dangerous! If you hadn't brought me that letter...", "gogo_30"),
        g("Thank you.", "gogo_11"),
        PStep.Choice("why", listOf("Dangerous how? The headaches?")),
        // RAPHAEL (2026-12-27): the player notices the room and cuts her off, so her line breaks off in the middle of a word. She does show it
        // later, at her parents' house (KamonScript, "You asked me why memorillusions are dangerous.").
        PStep.Say("Gogo", "Not really... I'll show you later, it will be easier for you to underst...", "gogo_13", cut = true),
        PStep.Choice("wait", listOf("Wait...")),  // pops up by itself on her broken word; the rest of the sentence comes after the look around
        // The player looks around for the first time (Raphael: "camera panning on the atelier", then "should be faster"): quick glances at the
        // cobwebs over the hearth, along the shelves and the desk, then down to the crack in the circle.
        PStep.Stage(null, null),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND, 1500),
        PStep.Bg("atelier", fadeMs = 400, dim = 0.12f, ash = true, cam = Cam(0.5f, 0.5f)),  // same framing: only the light changes
        PStep.Wait(400),
        PStep.Look(Cam(0.2f, 0.36f, 1.55f), 900),
        PStep.Wait(950),
        PStep.Look(Cam(0.8f, 0.4f, 1.55f), 1700),
        PStep.Wait(1700),
        PStep.Look(Cam(0.57f, 0.88f, 1.7f), 900),
        PStep.Wait(950),
        PStep.Choice("place", listOf("What happened to this place? Everything was so cosy and warm in your dream! Or... memory.")),
        PStep.Loop("wind", R.raw.pro_amb_wind, WIND * 0.4f, 2500),
        PStep.Bg("atelier", fadeMs = 900, dim = 0.35f, ash = true),
        PStep.Wait(500),
        PStep.Stage("gogo_12", null),
        g("As I said, I've been alone a long time.", "gogo_12"),
        g("And the memorillusions have been getting worse recently...", "gogo_30"),
        PStep.Choice("how", listOf("And how exactly did I end up here?")),
        g("Well... that was me. I was trying to call for help, and I...", "gogo_13"),
        g("I guess you could say I accidentally summoned you?", "gogo_23"),
        g("I'd tried so many times, and nobody ever came. So this time, I did something you're really not supposed to do...", "gogo_04"),
        g("I tapped directly into the Ley Line. Haha...", "gogo_23"),
        PStep.Choice("ley", listOf("What's a... Lee Line?", "Ley what? I must be going crazy. I'm talking to a witch...")),
        // Raphael's own text (2026-12-26), after "We should explain all of this either in 10 words, or way later". She laughs it off
        // first, then owns up to bringing the player here. The rest of the explanation moved to gogo.txt, where the player runs into it: why
        // circles stop working (tutorial_bridge), the mages who took care of them (tutorial_end).
        PStep.If("ley", 0, g("Ley, like \"lay\"! It's a river of magic under our feet.", "gogo_11")),
        PStep.If("ley", 1, g("That's not crazy. I once saw a guy talk to a squirrel. Now _that_ is crazy!", "gogo_13")),
        PStep.If("ley", 1, g("A Ley Line is a river of magic. There's one right under our feet!", "gogo_11")),
        PStep.Look(Cam(0.5f, 0.5f, 1.08f), 14000),  // slow move so the picture never sits still (Raphael)
        g("I used its power to bring you here through the magic circle. I know! I know! It's crazy and reckless. I'm sorry.", "gogo_30"),
        g("And on top of that, now the magic circle is all out of whack.", "gogo_13"),
        g("But _DON'T WORRY!_ I know how to fix it!", "gogo_27"),
        g("Well, in theory. In practice, I always sucked at teleportation classes...", "gogo_23"),
        g("Do you want to help me?", "gogo_11"),
        PStep.Choice("help", listOf("So I'm stuck here because of you AND I have to help you?", "Of course! We'll fix it in no time, together!")),
        // "I can't send you back" is gone from here: she admits it in the Atelier after the puzzle (KamonScript, "The Atelier").
        PStep.If("help", 0, g("...Yes? When you say it like that, it sounds terrible.", "gogo_13")),
        PStep.If("help", 0, g("So... is that a yes?", "gogo_04")),
        PStep.Look(Cam(0.46f, 0.52f, 1f), 14000),  // slow move so the picture never sits still (Raphael)
        // "Keeping Gogo awake" (Raphael, 2026-12-27): she is too tired, so the player draws the constellation.
        g("Thank you! We just have to draw the right constellation on the magic circle. Today it's the Summer Triangle.", "gogo_11"),
        g("Well... you have to draw it.", "gogo_13"),
        PStep.Choice("why_me", listOf("Me? Why me?")),
        g("Because if I look at the floor right now, I'm going to throw up.", "gogo_31"),
        // RAPHAEL (2026-12-27): "A few mages to what? We just arrived so we need precision". The second sentence is his.
        // "people", not his "mages", since navigators are part of it (2026-12-29).
        g("It usually takes a few people to fix a magic circle. But the constellation you need to draw for this one is easy!", "gogo_13"),
        PStep.Mark("The constellation"),
        // The Atelier's circle: turn the rings until the Ley Line runs straight to the centre.
        PStep.Bg("atelier", fadeMs = 0, dim = 0.25f, ash = true, fx = setOf(Fx.ATELIER_CIRCLE_ASLEEP)),
        PStep.Stars("atelier", "Tap the circle to draw the constellation", 0.536f, 0.818f, signal = 1, sink = true),
        // The circle wakes: the glow rises from nothing over 2 s, with the same hum and shimmer as the puzzle's payoff.
        PStep.Sfx(R.raw.sfx_spell, 0.5f),
        PStep.Bg("atelier", fadeMs = 2000, dim = 0.25f, ash = true, fx = setOf(Fx.ATELIER_CIRCLE)),
        PStep.Wait(2200),
    )

    /** Every image a script names (for a missing-asset check). */
    fun images(steps: List<PStep> = this.steps): Set<String> = steps.flatMap {
        when (it) {
            is PStep.Bg -> listOf(it.name)
            is PStep.Stage -> listOfNotNull(it.left, it.right)
            is PStep.Say -> listOfNotNull(it.face) + it.cues.filterIsInstance<Cue.Shot>().map { c -> c.img }
            is PStep.Drowse, is PStep.Wake -> Doze.FACES + Doze.BUBBLES.map { b -> "bubble_$b" }
            is PStep.Reel -> it.cues.filterIsInstance<Cue.Shot>().flatMap { c -> listOf(c.img) + (if (Fx.TOWER in c.fx) listOf("${c.img}_dark") else emptyList()) }
            else -> emptyList()
        }
    }.toSet()
}
