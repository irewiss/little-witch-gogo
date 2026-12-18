package com.littlewitch.gogo

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The game's background music (Raphael, 2026-12-18): his title track "The Witch Lullaby" loops from the title screen through the whole
 * game until there are more songs. One player for the whole app, so the song runs on from the title into the game
 * without restarting. MainActivity says how loud it should be ([to]); it fades there, and it pauses (keeping its
 * place in the song) whenever it reaches silence: in the background, under the prologue (which has its own music),
 * and while Gogo studies (Study is a moment of stillness: only its end chime is heard).
 *
 * The volume follows the Music slider (shared by the VN settings gear and the game's Settings).
 */
object Music {
    /** Loudness on the title screen and in the game (0..1 of the media volume, before the Music slider). */
    const val TITLE = 0.75f
    const val GAME = 0.5f

    /** Gogo is studying: the music fades out and waits (GameScreen sets it). */
    val quiet = mutableStateOf(false)

    /** Settings → "Music while studying" (off by default, Raphael 2026-12-18): the music keeps playing through a Study. */
    val whileStudying = mutableStateOf(false)
    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("gogo_music", Context.MODE_PRIVATE)
    /** Reads the saved choice (MainActivity.onCreate). */
    fun init(ctx: Context) { whileStudying.value = prefs(ctx).getBoolean("study", false) }
    fun setStudyMusic(ctx: Context, on: Boolean) { prefs(ctx).edit().putBoolean("study", on).apply(); whileStudying.value = on }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mp: MediaPlayer? = null
    private var job: Job? = null
    private var cur = 0f
    private var target = 0f
    private var master = -1f

    private fun apply() { val v = cur * master; runCatching { mp?.setVolume(v, v) } }

    /** The Music slider moved. */
    fun setMaster(ctx: Context, v: Float) { Prologue.setMusic(ctx, v); master = v; apply() }

    /**
     * Fades to [level] over [fadeMs], after [delayMs]. Asking again for the level it is already going to changes nothing,
     * so a fade in progress is never restarted.
     */
    fun to(ctx: Context, level: Float, fadeMs: Int, delayMs: Long = 0) {
        if (level == target && job?.isActive == true) return
        target = level
        job?.cancel()
        if (master < 0f) master = Prologue.music(ctx)
        if (level > 0f && mp == null) mp = runCatching {
            MediaPlayer.create(ctx.applicationContext, R.raw.music_witch_lullaby)?.apply { isLooping = true; setVolume(0f, 0f) }
        }.getOrNull()
        val m = mp ?: return
        job = scope.launch {
            if (delayMs > 0) delay(delayMs)
            if (level > 0f) runCatching { if (!m.isPlaying) m.start() }
            val from = cur
            if (fadeMs > 0) {
                val t0 = System.nanoTime()
                while (true) {
                    val f = ((System.nanoTime() - t0) / 1e6f / fadeMs).coerceIn(0f, 1f)
                    cur = from + (level - from) * f; apply()
                    if (f >= 1f) break
                    delay(16)
                }
            }
            cur = level; apply()
            if (level == 0f) runCatching { if (m.isPlaying) m.pause() }
        }
    }
}
