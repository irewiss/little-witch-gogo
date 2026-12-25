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
            R.raw.pro_sfx_glow_tap, R.raw.kds_shield_cast)
            .forEach { ids[it] = p.load(ctx.applicationContext, it, 1) }
        pool = p
    }

    /** [rate] changes the pitch too (0.5 to 2): used for rising chimes. */
    fun play(res: Int, volume: Float = 0.7f, rate: Float = 1f) {
        val id = ids[res] ?: return
        pool?.play(id, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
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
