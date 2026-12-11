package com.littlewitch.gogo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/** Default frame duration (Raphael, 2026-12-03); an animation can set its own. */
const val FRAME_MS = 180L

/**
 * One animation from "Gogo Animation Cleaned". Frames are 512 x 512.
 * [floorY] is the lowest opaque row in the frames, used to stand every animation on the same spot.
 */
enum class Anim(
    val folder: String,
    val frames: Int,
    val floorY: Int,
    /** Frame time as drawn in the sheets' first timing; see [frameMs]. */
    val baseMs: Long = FRAME_MS,
    /** Drawn as-is in both directions: the crystal eye must never swap sides, so these are never mirrored. */
    val directional: Boolean = false,
    /** Frame height; taller than [FRAME_SIZE] when she needs headroom (the level-up jump). */
    val frameH: Int = FRAME_SIZE,
    /** Walking (and the puddle hop, which rides the walk): kept at its speed when everything else slows down. */
    val walk: Boolean = false,
    /** Frame width; wider than [FRAME_SIZE] when a broom, a desk or a spell needs the room. She stands in the middle. */
    val frameW: Int = FRAME_SIZE,
    /** First file of the folder this animation plays (several animations can share one sheet). */
    val first: Int = 1,
    /**
     * How long each frame stays on screen, as a multiple of [frameMs] (Raphael, 2026-12-10): long holds on the
     * key poses, quick passes through the in-betweens. Empty means every frame gets [frameMs].
     */
    val holds: DoubleArray = DoubleArray(0),
) {
    /**
     * Standing, looking around calmly (Raphael's clean GIF, 2026-12-11; replaces the sheet-6 idle everywhere).
     * Every pose holds 3 to 4 s (Raphael): frameMs is 304 ms, so 10 = 3.0 s and 13 = 4.0 s. She breathes during the holds.
     * Frames 3 and 6 are in-betweens (head turning to the next pose): about 0.6 s, so the turns read as movement.
     * The portraits use frame 1. Never mirrored: the crystal eye stays on her left eye.
     */
    IDLE("idle", 8, 483, directional = true, holds = doubleArrayOf(13.0, 11.0, 2.0, 12.0, 11.0, 2.0, 12.0, 11.5)),
    /**
     * A happy wave hello (Raphael's GIF, 2026-12-11): the first time she arrives in a Scene, when you open the game
     * (once its windows are closed), and as the other tap reaction. Never mirrored.
     */
    WAVE("wave", 8, 483, directional = true, holds = doubleArrayOf(2.0, 1.0, 1.0, 1.5, 1.5, 1.3, 1.2, 4.0)),
    /**
     * Tapped (Raphael's GIF, 2026-12-11): startled, she looks down at her robe, brushes it off, huffs, and settles.
     * Quick reaction frames, holds on the startle and the huff. Never mirrored.
     */
    TAP("tap", 8, 483, directional = true, holds = doubleArrayOf(1.2, 2.6, 1.4, 1.4, 2.2, 3.2, 1.6, 3.0)),
    /**
     * Her second idle (Raphael's GIF, 2026-12-11), cycled with [IDLE]: a pause, a sigh, a yawn, then she shifts her
     * weight and balances on one foot in quick frames, and settles with a content puff.
     */
    IDLE2("idle2", 8, 483, directional = true, holds = doubleArrayOf(10.0, 3.0, 3.5, 1.4, 1.4, 1.6, 3.0, 6.0)),
    /** Research at her desk, writing (Raphael's sheet, 2026-12-05). Alternates with [RESEARCH_THINK]. */
    READING("research_write", 8, 474, baseMs = 200, holds = doubleArrayOf(1.0, 1.0, 1.0, 1.6, 1.0, 1.0, 1.0, 1.4)),
    /** Research at her desk: she lifts her head and thinks, then goes back to the book. */
    RESEARCH_THINK("research_think", 8, 474, baseMs = 220, holds = doubleArrayOf(1.0, 1.0, 1.2, 4.0, 2.0, 1.0, 1.0, 1.5)),
    /** She looks around, curious: "!" then "?" (Raphael's sheet 5, 2026-12-09). Replaces the old thinking sheet. */
    /**
     * Searching a Scene with her magnifying glass (Raphael's GIF, 2026-12-10). Long holds on the look-down (1) and
     * look-up (3, 6) poses, quick in-betweens, and the "?" at the end. Never mirrored.
     * Raphael, 2026-12-10: every pose about 5.5 s, the "?" a bit shorter (an experiment). Holds are in frameMs: 220 ms x 27/16 = 371 ms, so 15 = 5.6 s.
     */
    MAGNIFY("magnify", 7, 483, baseMs = 220, directional = true, holds = doubleArrayOf(15.0, 15.0, 15.0, 15.0, 15.0, 15.0, 9.0)),
    /** She spots a red crystal, picks it up and beams (Raphael's GIF, 2026-12-10): one quick movement, a held smile. */
    FIND_RED("find_red", 8, 483, baseMs = 180, directional = true, holds = doubleArrayOf(1.6, 1.0, 1.0, 1.0, 1.0, 1.0, 1.2, 5.0)),
    /** Looks around, ending under a big "?". Raphael dislikes it (2026-12-11): nothing plays it now; frames kept for his remake. */
    THINKING("look_around", 7, 483, holds = doubleArrayOf(2.5, 4.0, 1.5, 4.0, 1.2, 0.8, 0.7)),
    /** Asleep hugging her knees, on her own: Pouic sleeps beside her on his own sheet (2026-12-05). */
    SLEEPING("sleeping", 8, 474, baseMs = 300),
    /** Asleep lying on her arms, with her own "Zzz" (sheet 6). Alternates with [SLEEPING] every 20 minutes. */
    SLEEP_LIE("sleep_lie", 8, 483, baseMs = 400, frameW = 576),
    /**
     * Yawns and stretches (Raphael's GIF, 2026-12-11; replaces the sheet-6 stretch). He asked for half his GIF's speed:
     * 440 ms a frame (baseMs 261 x 27/16), with a little more time on the first look, the big yawn and the last pose.
     * Frames 1-3 are also the sleepy stir when she is tapped asleep.
     */
    STRETCHING("stretch", 8, 483, baseMs = 261, holds = doubleArrayOf(1.5, 1.0, 1.0, 1.0, 1.0, 1.5, 1.0, 2.0)),
    /**
     * 8 frames, 2 steps each (Raphael's walk sheets, 2026-12-09 14:40). Anchored on her brooch so her body stays put;
     * the right walk gets a small added bob, the left walk's little hop is softened.
     */
    WALK_LEFT("walk_left", 8, 483, baseMs = 140, directional = true, walk = true),
    WALK_RIGHT("walk_right", 8, 483, baseMs = 140, directional = true, walk = true),
    /** 24 frames (2026-12-09): 1-18 she casts and vanishes in a column of light, 19-24 she arrives. 512 x 544. */
    TELEPORTING("teleporting", 24, 497, baseMs = 90, frameH = 544, holds = doubleArrayOf(4.0, 2.0, 1.5, 2.5, 1.5, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.5, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 3.0)),
    /*
     * Brewing a potion at her cauldron, with books and bottles on the ground (Raphael's GIF, 2026-12-11). It replaces
     * every earlier potion animation (mixing table, soft cauldron, old chibi cauldron). One folder of 9 frames:
     * 1 rest pose, 2-5 stirring back and forth, 6 bubbles rise, 7 she startles, 8 a purple puff, 9 a proud grin.
     * The frame is 512 x 544: the props reach below her feet, so the floor line sits inside the drawn ground.
     */
    /** The stir, in a loop: a short pause on the rest pose, then four quick stirs. */
    BREW("cauldron", 5, 514, baseMs = 150, frameH = 544, holds = doubleArrayOf(3.0, 1.0, 1.0, 1.0, 1.0)),
    /** The potion is ready: bubbles, a start, the puff, and her grin (frames 6-9). Played after one last stir. */
    BREW_OK("cauldron", 4, 514, baseMs = 230, frameH = 544, first = 6, holds = doubleArrayOf(1.5, 2.0, 2.0, 4.0)),
    /** The potion went wrong: it stops on the puff (frames 6-8) until a failure ending is drawn. */
    BREW_FAIL("cauldron", 3, 514, baseMs = 230, frameH = 544, first = 6, holds = doubleArrayOf(1.5, 2.0, 4.5)),
    /** A book spell: she reads, the book glows and vanishes in a flash (2026-12-09). Replaces the soft "book to library". */
    BOOK_SPELL("book_spell", 7, 483, baseMs = 200, frameW = 544, holds = doubleArrayOf(4.0, 2.5, 1.5, 1.0, 0.8, 1.5, 3.0)),
    /** Writing at her desk; on frame 5 she gets an idea (2026-12-09). Replaces the soft research sheet. */
    WRITE("desk_write", 7, 483, baseMs = 240, frameW = 640, holds = doubleArrayOf(2.5, 2.5, 3.0, 1.0, 1.2, 2.0, 1.5)),
    /** Crafting at her little table with a turquoise crystal, in a loop. */
    CRAFT("craft", 8, 476, baseMs = 200),
    /** The craft worked: the crystal glows, hearts. */
    CRAFT_OK("craft_ok", 8, 476, baseMs = 230, holds = doubleArrayOf(1.0, 1.0, 1.0, 1.0, 1.0, 1.2, 1.5, 2.0)),
    /** The craft failed: the crystal shatters and she sulks on the table. */
    CRAFT_FAIL("craft_fail", 8, 476, baseMs = 230, holds = doubleArrayOf(1.0, 1.0, 1.0, 1.0, 1.0, 1.5, 1.5, 2.0)),
    /** Drinking tea, 16 frames (2026-12-09; frame 6 had no crystal eye, so frame 5 plays twice). Was "eating". */
    EATING("tea", 16, 483, baseMs = 170, holds = doubleArrayOf(4.0, 1.0, 1.0, 1.5, 2.5, 2.5, 2.0, 1.0, 1.5, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 2.0)),
    /** A second tea, with a little sigh of steam and a heart (sheet 6): some recipes play this one. */
    TEA2("tea2", 8, 483, baseMs = 200, holds = doubleArrayOf(3.0, 1.0, 1.5, 2.5, 1.0, 2.0, 1.5, 2.5)),
    /** Finds a chest outdoors: notices, crouches, lifts it, hugs it. Frame 7 is a jump. */
    TREASURE("treasure", 8, 483, baseMs = 240, holds = doubleArrayOf(2.5, 1.2, 1.0, 1.5, 1.0, 0.8, 0.8, 2.0)),
    /** Digs with a little shovel and finds a chest that glows when she opens it (sheet 6): finds on a walk. */
    DIG("dig", 8, 483, baseMs = 220, holds = doubleArrayOf(2.5, 3.0, 2.0, 3.0, 2.5, 0.8, 0.7, 1.5)),
    /** Research level-up reward: she finds a crystal, lifts it, hugs it (Raphael, 2026-12-04). */
    DISCOVERY("discovery", 8, 474, baseMs = 260, holds = doubleArrayOf(2.5, 1.5, 1.0, 1.0, 1.0, 1.5, 1.0, 2.5)),
    /** Purify (Raphael's sheet, 2026-12-09): the red crystal turns turquoise in her hands; she smiles on the last frame. */
    PURIFY("purify", 8, 483, baseMs = 300, holds = doubleArrayOf(2.5, 2.0, 1.0, 1.0, 1.0, 0.8, 1.5, 2.0)),
    /** Daily step chest: she digs, finds the chest, opens it on red crystals (Raphael's sheet, frames 7-8 dropped). */
    CHEST("chest", 8, 474, baseMs = 230, holds = doubleArrayOf(2.0, 1.5, 1.5, 1.0, 1.0, 0.8, 1.0, 2.0)),
    /**
     * Level-up: a magic circle lights under her, light rises, then it fades (Raphael's GIF, 2026-12-11; replaces the
     * sheet-5 victory jump). His GIF ran 830 ms a frame (5.0 s); here 4.0 s: the build-up frames 2-4 pass quicker,
     * the peak (5) and the calm smile (6) hold. frameMs is 200 x 27/16 = 337 ms. The game's sparkles burst on frame 5.
     */
    CELEBRATE("levelup", 6, 501, baseMs = 200, frameW = 544, frameH = 544, holds = doubleArrayOf(1.5, 1.3, 1.3, 1.5, 3.0, 3.3)),
    /** On a Trail: she spots a puddle, startles, and hops over it (Raphael's sheets, 2026-12-05). 512 x 640 frames. */
    JUMP_RIGHT("jump_right", 8, 606, baseMs = 130, directional = true, frameH = 640, walk = true),
    JUMP_LEFT("jump_left", 8, 606, baseMs = 130, directional = true, frameH = 640, walk = true),
    /** Sweeping with a broom: her chore in the Tea Garden (2026-12-09). */
    SWEEP("sweep", 7, 483, baseMs = 200, frameW = 672, holds = doubleArrayOf(2.0, 1.0, 1.3, 1.0, 1.3, 1.0, 1.5)),
    /** Happy, arms up: after the "Found!" pop-up closes (2026-12-09). */
    CHEER("cheer", 7, 483, baseMs = 170, holds = doubleArrayOf(2.0, 0.8, 1.0, 1.5, 1.0, 1.5, 2.5)),
    /** On a Trail, now and then: she trips and lands flat, dizzy. Played backwards, fast, she gets up. */
    TRIP("trip", 7, 483, baseMs = 150, frameW = 608, holds = doubleArrayOf(1.5, 0.8, 0.7, 0.7, 1.2, 1.5, 3.0)),
    /** Running to the right. Not used yet. */
    RUN("run", 7, 483, baseMs = 90, directional = true, walk = true, frameW = 544),
    /** Hop-running to the right: her puddle jump on Trails going right (Raphael, 2026-12-09). */
    HOP_RUN("hop_run", 7, 513, baseMs = 110, directional = true, walk = true, frameW = 608, frameH = 544),
    /** A spell circle at her feet, light rising: when she learns a spell. */
    CIRCLE_SPELL("circle_spell", 7, 483, baseMs = 200, frameW = 608, holds = doubleArrayOf(2.5, 1.5, 1.5, 1.0, 1.0, 1.5, 3.0)),
    /** Practising a small spell at home. */
    CAST_SPELL("cast_spell", 7, 483, baseMs = 200, holds = doubleArrayOf(2.5, 1.5, 2.0, 1.5, 1.0, 1.2, 3.0)),
    /** Floating above a ring of light. Not used yet. */
    FLOAT("float", 7, 513, baseMs = 200, frameH = 576, holds = doubleArrayOf(2.0, 1.2, 1.0, 2.0, 2.0, 1.0, 2.0)),
    /** Pouic the otter, trotting after Gogo outdoors (Raphael's new Pouic sheet, 2026-12-09). Drawn on Gogo's floor line. */
    POUIC_WALK_LEFT("pouic_walk_left", 8, 483, baseMs = 110, directional = true, walk = true),
    POUIC_WALK_RIGHT("pouic_walk_right", 8, 483, baseMs = 110, directional = true, walk = true),
    /** Pouic at home: sits, looks up and squeaks, with pauses in between. Faces right, toward Gogo. */
    POUIC_IDLE("pouic_idle", 8, 483, baseMs = 140, directional = true),
    /** A little dance (Raphael's sheet, 2026-12-10): played now and then at home while Gogo is in Focus and the phone is still. */
    POUIC_DANCE("pouic_dance", 16, 483, baseMs = 140, directional = true,
        holds = doubleArrayOf(4.0, 1.0, 1.0, 1.0, 1.5, 1.5, 2.0, 3.0, 1.0, 1.0, 1.0, 1.2, 1.2, 2.0, 1.5, 3.0)),
    /** Pouic asleep next to Gogo while she sleeps. */
    /**
     * Her second dance (Raphael's sheet, 2026-12-11): a head sway to the left and back, played 3 times in a row.
     * Takes turns with [POUIC_DANCE]. The sheet's one frame leaning right was dropped: it popped in and out alone.
     */
    POUIC_SWAY("pouic_sway", 7, 483, baseMs = 140, directional = true,
        holds = doubleArrayOf(1.2, 1.0, 1.0, 1.4, 1.0, 1.0, 1.2)),
    POUIC_SLEEP("pouic_sleep", 4, 483, baseMs = 400, directional = true),
    /** Pouic eats a fish, with hearts: now and then at home. */
    POUIC_EAT("pouic_eat", 8, 483, baseMs = 170, directional = true),
    /** Pouic spots something, pounces and lands with a sparkle: now and then at home. */
    POUIC_POUNCE("pouic_pounce", 8, 483, baseMs = 130, directional = true),
    /*
     * Pouic looks around (Raphael's sheet, 2026-12-10), played while Gogo explores a Scene. The sheet's 6 rows are cut
     * into 4 looks that all start and end facing front, so any of them can follow the plain sit without a jump.
     * Holds: long on the pose where she has spotted something (the yellow "!" marks) and when she settles back.
     */
    /** Looks up to the left, sniffs the air ("!"), turns back. */
    POUIC_LOOK_LEFT("pouic_look", 8, 483, baseMs = 130, directional = true, first = 1,
        holds = doubleArrayOf(2.0, 1.0, 1.2, 4.0, 2.5, 1.0, 1.0, 2.0)),
    /** Turns to look up to the right, hears something ("!"), turns back, then takes a second look. */
    POUIC_LOOK_UP("pouic_look", 24, 483, baseMs = 130, directional = true, first = 9,
        holds = doubleArrayOf(1.5, 1.0, 1.0, 1.0, 2.5, 1.0, 1.0, 1.5,
            1.0, 1.0, 1.0, 1.2, 4.0, 1.0, 1.0, 2.0,
            1.0, 1.0, 1.0, 3.0, 1.0, 1.0, 1.0, 2.0)),
    /** Noses at something on the ground ("!"), licks her lips, sits back up. */
    POUIC_SNIFF("pouic_look", 8, 483, baseMs = 130, directional = true, first = 33,
        holds = doubleArrayOf(1.5, 1.0, 1.2, 4.0, 2.0, 2.5, 1.0, 2.0)),
    /** A shorter glance to the left, then a happy face with her tongue out. */
    POUIC_GLANCE("pouic_look", 8, 483, baseMs = 130, directional = true, first = 41,
        holds = doubleArrayOf(1.5, 1.0, 1.0, 3.0, 1.5, 1.0, 3.0, 2.0)),
    ;

    /**
     * A tap may cut these short with [TAP]: calm, repeating moments. Story beats (teleport, finds, chests, level-ups,
     * spells learned, brew results, the search, waking up) always play to the end.
     */
    val pokeable: Boolean get() = this in setOf(IDLE, IDLE2, THINKING, READING, RESEARCH_THINK, WRITE, EATING, TEA2,
        CAST_SPELL, SWEEP, BREW, CRAFT)

    /** Long holds breathe: a slight bob from the feet while the pose waits (drawn in Scene.drawActors). */
    val breathes: Boolean get() = this == MAGNIFY || this == IDLE || this == IDLE2

    /**
     * All animations but the walks play slower: 25% (Raphael, 2026-12-08), then 35% slower again (2026-12-10).
     * 5/4 x 1.35 = 27/16 of the sheet's timing. Pouic keeps the 25% for now (Raphael will check his).
     */
    val frameMs: Long get() = when {
        walk -> baseMs
        name.startsWith("POUIC") -> baseMs * 5 / 4
        else -> baseMs * 27 / 16
    }

    /** How long frame [i] (from 0) stays on screen. */
    fun ms(i: Int): Long = if (i in holds.indices) (frameMs * holds[i]).toLong() else frameMs

    /** One full cycle of the animation. */
    val loopMs: Long get() = (0 until frames).sumOf { ms(it) }
}

/** Pouic's looks around while Gogo explores a Scene. */
val POUIC_LOOKS = listOf(Anim.POUIC_LOOK_LEFT, Anim.POUIC_LOOK_UP, Anim.POUIC_SNIFF, Anim.POUIC_GLANCE)

/** Gogo is drawn 20% smaller than the art (Raphael, 2026-12-03). */
const val GOGO_SIZE = 0.8f


const val FRAME_SIZE = 512
const val CLOUD_FRAMES = 8

object SpriteBank {
    /**
     * Frames are 1 MB each in memory, so only the animations played most recently are kept
     * (about [MAX_FRAMES] frames); the rest load again when needed.
     */
    private const val MAX_FRAMES = 72
    private val cache = object : LinkedHashMap<Anim, List<ImageBitmap>>(16, 0.75f, true) {}

    @Synchronized
    fun frames(context: Context, anim: Anim): List<ImageBitmap> {
        cache[anim]?.let { return it }
        val list = (anim.first until anim.first + anim.frames).map { i ->
            val path = "gogo/${anim.folder}/%02d.webp".format(i)
            context.assets.open(path).use { BitmapFactory.decodeStream(it).asImageBitmap() }
        }
        cache[anim] = list
        var total = cache.values.sumOf { it.size }
        val it = cache.entries.iterator()
        while (total > MAX_FRAMES && it.hasNext()) {
            val e = it.next()
            if (e.key == anim) continue
            total -= e.value.size
            it.remove()
        }
        return list
    }

    /** Loads the animations she starts with; the others load the first time they play. */
    fun loadAll(context: Context) {
        listOf(Anim.IDLE, Anim.WRITE, Anim.SLEEPING, Anim.POUIC_IDLE).forEach { frames(context, it) }
        cloud(context)
    }

    private var cloudFrames: List<ImageBitmap>? = null

    /** The dream cloud over sleeping Gogo: it grows, then pops. 256 x 256 frames, not a Gogo animation. */
    @Synchronized
    fun cloud(context: Context): List<ImageBitmap> =
        cloudFrames ?: (1..CLOUD_FRAMES).map { i ->
            context.assets.open("gogo/sleep_cloud/%02d.webp".format(i)).use { BitmapFactory.decodeStream(it).asImageBitmap() }
        }.also { cloudFrames = it }
}

fun loadAssetBitmap(context: Context, path: String): ImageBitmap =
    context.assets.open(path).use { BitmapFactory.decodeStream(it).asImageBitmap() }

/**
 * The Tea Garden at [progress] (0 ash, 0.5 halfway, 1 restored): the two nearest paintings, cross-faded.
 * The three paintings line up within a couple of pixels.
 */
fun loadGardenBitmap(context: Context, progress: Float): ImageBitmap {
    val states = listOf("places/tea_garden_ash.webp", "places/tea_garden_halfway.webp", "places/tea_garden_restored.webp")
    val x = progress.coerceIn(0f, 1f) * 2f
    val i = x.toInt().coerceAtMost(1)
    val t = x - i
    fun load(p: String) = context.assets.open(p).use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inMutable = true })!!
    }
    if (t < 0.02f) return load(states[i]).asImageBitmap()
    if (t > 0.98f) return load(states[i + 1]).asImageBitmap()
    val base = load(states[i])
    val top = load(states[i + 1])
    android.graphics.Canvas(base).drawBitmap(top, null,
        android.graphics.Rect(0, 0, base.width, base.height), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG).apply { alpha = (t * 255).toInt() })
    top.recycle()
    return base.asImageBitmap()
}
