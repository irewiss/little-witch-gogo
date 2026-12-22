package com.littlewitch.gogo

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/** Short sound effects: small feedback that makes taps feel alive (game "juice"). */
object Sfx {
    private var pool: SoundPool? = null
    private val ids = HashMap<Int, Int>()

    fun init(ctx: Context) {
        if (pool != null) return
        val p = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()
        listOf(R.raw.sfx_tap, R.raw.sfx_click, R.raw.sfx_found, R.raw.sfx_spell, R.raw.sfx_page1, R.raw.sfx_page2, R.raw.sfx_whoosh,
            R.raw.sfx_wake, R.raw.sfx_make, R.raw.sfx_creak)  // wake: circle awake (also fits a level-up); make: item crafted (Raphael, 2026-12-16)
            .forEach { ids[it] = p.load(ctx.applicationContext, it, 1) }
        pool = p
    }

    /** [rate] changes the pitch too (0.5 to 2): used for rising chimes. */
    fun play(res: Int, volume: Float = 0.7f, rate: Float = 1f) {
        val id = ids[res] ?: return
        pool?.play(id, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
    }
}
