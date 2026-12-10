package com.littlewitch.gogo

import android.content.Context
import android.content.Intent
import android.os.Build
import java.io.File

/**
 * Crash reports that stay on the phone, like everything else in Gogo: a crash is written to a file, and on the next
 * launch the player is asked whether to share it (any app: mail, chat, notes). Nothing is sent without that tap.
 */
object Crash {
    private fun file(ctx: Context) = File(ctx.filesDir, "last_crash.txt")

    fun install(ctx: Context) {
        val app = ctx.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            try {
                val info = "Little Witch Gogo ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})\n" +
                    "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                    "Thread: ${thread.name}\n\n" + e.stackTraceToString()
                file(app).writeText(info.take(60_000))
            } catch (_: Throwable) {}
            previous?.uncaughtException(thread, e)
        }
    }

    fun pending(ctx: Context): Boolean = file(ctx).exists()

    fun discard(ctx: Context) { file(ctx).delete() }

    /** Opens the share sheet with the report, then forgets it. */
    fun share(ctx: Context) {
        val f = file(ctx)
        val text = try { f.readText() } catch (_: Exception) { return }
        f.delete()
        val send = Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, "Little Witch Gogo crash report")
            .putExtra(Intent.EXTRA_TEXT, text)
        ctx.startActivity(Intent.createChooser(send, "Share the crash report").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
