package com.littlewitch.gogo

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

/** Short sound effects: small feedback that makes taps feel alive (game "juice"). */
object Sfx {
    private var pool: SoundPool? = null
    private val ids = HashMap<Int, Int>()

    fun init(ctx: Context) {
        if (pool != null) return
        val p = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()
        listOf(R.raw.sfx_tap, R.raw.sfx_click, R.raw.sfx_found, R.raw.sfx_spell, R.raw.sfx_page1, R.raw.sfx_page2, R.raw.sfx_whoosh,
            R.raw.sfx_wake, R.raw.sfx_make, R.raw.sfx_creak,  // wake: circle awake (also fits a level-up); make: item crafted (Raphael, 2026-12-16)
            // Cleaning (Clean.kt): the wipe, the crystal's crackle, and Gogo's beam pulling it out (his sounds from the ash scene).
            // The first two were played but never loaded, so they were silent until 2026-12-25.
            R.raw.kds_cloth, R.raw.kds_crackle, R.raw.kds_ice, R.raw.kds_shatter, R.raw.kds_dissipate,
            // A patch of a Kamon place is clean (GogoBeam): his glow tap from the prologue as a rising chime, and the ash scene's sparkle.
            R.raw.pro_sfx_glow_tap, R.raw.kds_shield_cast,
            // Raphael's sliding stone (2026-12-26): a half turn of a buried crystal (SmallCircle), and the loop of StoneLine.
            R.raw.stone_short, R.raw.stone_loop,
            // The three bowls of a scene change ([Bowls]).
            R.raw.tmp_el_bowl_light, R.raw.tmp_el_bowl_deep,
            // Gogo's bubbles bursting when she is woken in a conversation (Nap).
            R.raw.kds_bubble_pop)
            .forEach { ids[it] = p.load(ctx.applicationContext, it, 1) }
        pool = p
    }

    /** [rate] changes the pitch too (0.5 to 2): used for rising chimes. */
    fun play(res: Int, volume: Float = 0.7f, rate: Float = 1f) { start(res, volume, rate) }

    /** Like [play], and returns the stream (0: not loaded), for a long sound that may have to stop early. */
    fun start(res: Int, volume: Float, rate: Float = 1f): Int =
        ids[res]?.let { pool?.play(it, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f)) } ?: 0
    fun volume(stream: Int, volume: Float) { pool?.setVolume(stream, volume, volume) }

    /** Starts a seamless loop almost silent and returns its stream (0: not loaded). It outranks the short sounds, so they never cut it. */
    fun loop(res: Int): Int = (ids[res]?.let { pool?.play(it, 0.01f, 0.01f, 2, -1, 1f) } ?: 0).also { looping = it }
    private var looping = 0
    fun loopSet(stream: Int, volume: Float, rate: Float) {
        if (stream == 0) return
        pool?.setVolume(stream, volume, volume); pool?.setRate(stream, rate.coerceIn(0.5f, 2f))
    }
    fun loopStop(stream: Int) { if (stream != 0) pool?.stop(stream) }
    /** The app goes to the background: nothing may keep playing there. */
    fun hush() = loopStop(looping)
}

/**
 * The sound of a scene change: Raphael's Tibetan bowl struck three times, on the three notes of "First Encounter" (F, A flat, C).
 * Two versions (Raphael, 2026-12-28), chosen by the mood of the scene the card opens:
 *  - light: at the theme's own speed, half a second between the strikes, 4.4 s;
 *  - [deep]: an octave lower, 1.6 s between the strikes ("more space to each note", "very slow"), 7.2 s.
 * The strikes fall inside the card (3.1 s, or 4.4 s for the deep one: [DEEP_HOLD]) and the last note rings on, fading, over the start of the scene. Skip fades it out
 * ([hush]). The Prologue's cards keep the old whoosh (bowls = null).
 * [semitones] moves the three notes to fit the music already playing: +1 (F#, A, C#) over the cave's song and the circle's hum,
 * -1 (E, G, B) over the game's lullaby. The recording may come from ElevenLabs: replace it before publishing, like every tmp_el_
 * file. The deep one is 32 kHz because SoundPool cuts a sound at 1 MB once decoded.
 */
data class Bowls(val volume: Float = 0.5f, val semitones: Int = 0, val deep: Boolean = false) {
    fun play(master: Float = 1f) {
        level = volume * master
        stream = Sfx.start(if (deep) R.raw.tmp_el_bowl_deep else R.raw.tmp_el_bowl_light, level, Math.pow(2.0, semitones / 12.0).toFloat())
    }

    companion object {
        /** How long a card with the deep bowls stays, ms: the third strike comes at 3.2 s, before the card fades at 3.7 s. */
        const val DEEP_HOLD = 3000L
        private var stream = 0
        private var level = 0f

        /** Fades the bowls out if they are still ringing. */
        suspend fun hush() {
            val s = stream; stream = 0
            if (s == 0) return
            for (k in 9 downTo 0) { Sfx.volume(s, level * k / 10f); kotlinx.coroutines.delay(30) }
            Sfx.loopStop(s)
        }
    }
}

/**
 * Stone sliding while the player draws a line between two stars, as if the constellation were drawn on stone (Raphael,
 * 2026-12-26). The faster the finger, the louder; a still finger is silent. It stays under the music and is still heard: it is
 * louder over louder music, and the music steps back 5 dB while the line is drawn ([Music.dip]). In build 790 it was about 20 dB
 * under the Kamon song and nobody could hear it. Switch: DEV menu, "Star puzzles".
 */
class StoneLine(ctx: Context) {
    private val on = on(ctx)
    private var stream = 0
    private var vol = 0f
    private var idle = 0f

    /** Every frame. [speed]: the finger's, in dp a second, or 0 when it draws no line. */
    fun step(dt: Float, speed: Float) {
        if (!on || dt <= 0f) return
        val k = (speed / FAST_DP).coerceIn(0f, 1f)
        val to = if (speed < 12f) 0f else (ALONE + (OVER_MUSIC - ALONE) * (Music.level() / 0.5f).coerceIn(0f, 1f)) * (0.55f + 0.45f * k)
        vol += (to - vol) * (1f - kotlin.math.exp(-dt / (if (to > vol) 0.06f else 0.14f)))
        if (to > 0f) { idle = 0f; if (stream == 0) stream = Sfx.loop(R.raw.stone_loop) } else idle += dt
        if (stream == 0) return
        Music.dip(idle < 0.8f)   // a short stop between two stars doesn't make the music pump
        if (idle > 1f) stop() else Sfx.loopSet(stream, vol, 0.9f + 0.2f * k)
    }

    fun stop() { Music.dip(false); Sfx.loopStop(stream); stream = 0; vol = 0f }

    companion object {
        /** The loudest it gets, in silence and over music at its normal level, and the finger speed that gets there. */
        const val ALONE = 0.14f
        const val OVER_MUSIC = 0.26f
        const val FAST_DP = 700f
        private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("gogo_dev", Context.MODE_PRIVATE)
        fun on(ctx: Context) = prefs(ctx).getBoolean("stoneLine", true)
        fun set(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean("stoneLine", v).apply()
    }
}

/**
 * Gogo's beam in Kamon's places (2026-12-25): Raphael's Tibetan bowl in E flat, the ash scene's bowl for small things (his
 * rule: the size of what the beam touches sets the pitch; ash, dust and small crystals are small). One seamless loop. The
 * caller sets the volume every frame (fade, wobble); at 0 it pauses.
 */
object BeamSound {
    private var mp: MediaPlayer? = null
    private var cur = -1f

    /** Opens the bowl ahead of the first touch (it takes a moment). */
    fun prepare(ctx: Context): MediaPlayer? = mp ?: runCatching {
        MediaPlayer.create(ctx.applicationContext, R.raw.beam_bowl_eb)?.apply { isLooping = true; setVolume(0f, 0f) }
    }.getOrNull()?.also { mp = it; cur = 0f }

    fun set(ctx: Context, v: Float) {
        val vv = v.coerceIn(0f, 1f)
        if (vv <= 0.002f) {
            if (mp?.isPlaying == true) runCatching { mp?.pause() }
            cur = 0f; return
        }
        val p = prepare(ctx) ?: return
        if (kotlin.math.abs(vv - cur) > 0.003f) { runCatching { p.setVolume(vv, vv) }; cur = vv }
        if (!p.isPlaying) runCatching { p.start() }
    }

    fun stop() { runCatching { mp?.release() }; mp = null; cur = -1f }
}
