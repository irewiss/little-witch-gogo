package com.littlewitch.gogo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

/** Short effects through a SoundPool, one looping ambience per place, and a mute switch. */
object Sound {
    enum class Sfx(val res: Int, val volume: Float) {
        CLICK(R.raw.sfx_click, 0.6f),
        TAP(R.raw.sfx_tap, 0.7f),
        FOUND(R.raw.sfx_found, 0.8f),
        PAGE1(R.raw.sfx_page1, 0.5f),
        PAGE2(R.raw.sfx_page2, 0.5f),
        WHOOSH(R.raw.sfx_whoosh, 0.8f),
        SPELL(R.raw.sfx_spell, 0.7f),
        YAWN(R.raw.sfx_yawn, 0.7f),
        SIGH(R.raw.sfx_sigh, 0.6f),
    }

    private var pool: SoundPool? = null
    private val ids = HashMap<Sfx, Int>()
    private var ambience: MediaPlayer? = null
    private var ambienceRes = 0
    private lateinit var appCtx: Context

    var muted: Boolean = false
        private set

    /** Play even when the phone is on silent or vibrate (Settings; off by default: Gogo follows the phone). */
    var playOnSilent: Boolean = false
        private set

    /** The phone is on silent or vibrate, and Gogo follows it. */
    private fun silenced(): Boolean {
        if (playOnSilent || !::appCtx.isInitialized) return false
        val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return am.ringerMode != AudioManager.RINGER_MODE_NORMAL
    }

    /** False while the app is in the background: no effects play then (page turns, sighs...). */
    @Volatile var foreground: Boolean = true

    fun init(ctx: Context) {
        if (pool != null) return
        appCtx = ctx.applicationContext
        muted = appCtx.getSharedPreferences("gogo_ui", Context.MODE_PRIVATE).getBoolean("muted", false)
        playOnSilent = appCtx.getSharedPreferences("gogo_ui", Context.MODE_PRIVATE).getBoolean("playOnSilent", false)
        // The ringer switch flipped: the ambience follows at once.
        androidx.core.content.ContextCompat.registerReceiver(appCtx, object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) { if (silenced()) ambience?.pause() else resumeAmbience() }
        }, IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION), androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build().also { p ->
            Sfx.entries.forEach { ids[it] = p.load(appCtx, it.res, 1) }
        }
    }

    fun play(s: Sfx) {
        if (muted || !foreground || silenced()) return
        val id = ids[s] ?: return
        pool?.play(id, s.volume, s.volume, 1, 0, 1f)
    }

    fun setMuted(m: Boolean) {
        muted = m
        appCtx.getSharedPreferences("gogo_ui", Context.MODE_PRIVATE).edit().putBoolean("muted", m).apply()
        if (m || silenced()) ambience?.pause() else ambience?.start()
    }

    fun setPlayOnSilent(on: Boolean) {
        playOnSilent = on
        appCtx.getSharedPreferences("gogo_ui", Context.MODE_PRIVATE).edit().putBoolean("playOnSilent", on).apply()
        if (silenced()) ambience?.pause() else resumeAmbience()
    }

    /** Switches the background loop; 0 stops it. */
    fun ambience(res: Int) {
        if (res == ambienceRes && ambience != null) {
            if (!muted && !silenced() && ambience?.isPlaying == false) ambience?.start()
            return
        }
        ambience?.release()
        ambience = null
        ambienceRes = res
        if (res == 0) return
        ambience = MediaPlayer.create(appCtx, res)?.apply {
            isLooping = true
            setVolume(0.45f, 0.45f)
            if (!muted && !silenced()) start()
        }
    }

    fun pauseAmbience() { ambience?.pause() }
    fun resumeAmbience() { if (!muted && !silenced() && foreground) ambience?.start() }
}
