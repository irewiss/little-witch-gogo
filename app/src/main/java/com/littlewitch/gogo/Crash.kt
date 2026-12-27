package com.littlewitch.gogo

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.webkit.ConsoleMessage
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Crash reports that stay on the phone, like everything else in Gogo. The DEV menu's "Last crash" page shows them (CrashPage.kt);
 * nothing is sent anywhere. Three sources:
 * - an error in the app's own code: written to last_crash.txt as the app goes down;
 * - a problem in one of the web pages (the ash scene, the rescue, the test pages), which doesn't close the app: page_errors.txt;
 * - Android's own list of why the app was closed (Android 11 and newer): lack of memory, a crash in native code, a freeze.
 */
object Crash {
    private fun file(ctx: Context) = File(ctx.filesDir, "last_crash.txt")
    private fun pageFile(ctx: Context) = File(ctx.filesDir, "page_errors.txt")
    private val build get() = "Little Witch Gogo ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})"
    private fun date(ms: Long) = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(ms))
    private var installed = false

    fun install(ctx: Context) {
        if (installed) return
        installed = true
        val app = ctx.applicationContext
        // Android keeps this with its own record of how the app closed, so the page can say which build it was.
        if (Build.VERSION.SDK_INT >= 30) runCatching {
            (app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).setProcessStateSummary("build ${BuildConfig.VERSION_CODE}".toByteArray())
        }
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            try {
                val info = "$build\n" +
                    "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                    "Thread: ${thread.name}\n\n" + e.stackTraceToString()
                file(app).writeText(info.take(60_000))
            } catch (_: Throwable) {}
            previous?.uncaughtException(thread, e)
        }
    }

    /** A problem in a web page: the newest first, the last 20 kept. */
    @Synchronized
    fun page(ctx: Context, page: String, what: String) {
        runCatching {
            val f = pageFile(ctx)
            val old = if (f.exists()) f.readText().split(SEP) else emptyList()
            f.writeText((listOf("${date(System.currentTimeMillis())}, $build\nPage: $page\n${what.take(2_000)}") + old).take(20).joinToString(SEP))
        }
    }
    private const val SEP = "\n\n"

    /** Android closed a page's process. */
    fun pageGone(ctx: Context, page: String, detail: RenderProcessGoneDetail) =
        page(ctx, page, if (detail.didCrash()) "The page's process crashed." else "Android closed the page's process, most likely for lack of memory.")

    /** Notes the errors a page's own code didn't catch. */
    class PageErrors(private val ctx: Context, private val page: String) : WebChromeClient() {
        private var n = 0
        override fun onConsoleMessage(m: ConsoleMessage): Boolean {
            // An error that comes back on every frame is noted a few times, not for ever.
            if (m.messageLevel() == ConsoleMessage.MessageLevel.ERROR && m.message().startsWith("Uncaught") && n++ < 5)
                page(ctx, page, "${m.message()}\n${m.sourceId()}:${m.lineNumber()}")
            return false  // still goes to the system's log
        }
    }

    /** One entry of the "Last crash" page. */
    class Report(val title: String, val text: String)

    /** Everything known, the newest of each kind first. Reads files: not on the main thread. */
    fun reports(ctx: Context): List<Report> {
        val out = ArrayList<Report>()
        val f = file(ctx)
        // The file's own date: reports written before this page existed have no date inside.
        if (f.exists()) runCatching { out += Report("Last error in the game's code, ${date(f.lastModified())}", f.readText()) }
        if (Build.VERSION.SDK_INT >= 30) runCatching { exits(ctx) }.onSuccess { out += it }
        val p = pageFile(ctx)
        if (p.exists()) runCatching { out += Report("Problems in the web pages (the app stayed open)", p.readText()) }
        return out
    }

    @androidx.annotation.RequiresApi(30)
    private fun exits(ctx: Context): List<Report> {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return am.getHistoricalProcessExitReasons(ctx.packageName, 0, 30).mapNotNull { x ->
            val why = when (x.reason) {
                ApplicationExitInfo.REASON_CRASH -> "an error in the game's code"
                ApplicationExitInfo.REASON_CRASH_NATIVE -> "a crash in native code (graphics, sound, web page)"
                ApplicationExitInfo.REASON_ANR -> "the game stopped responding"
                ApplicationExitInfo.REASON_LOW_MEMORY -> "Android needed the memory"
                ApplicationExitInfo.REASON_SIGNALED -> "killed by the system (signal ${x.status})"
                ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "Android found it used too much of the device"
                ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "it could not start"
                ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "something it depends on closed"
                else -> return@mapNotNull null  // closed by the player, by an update...
            }
            val b = x.processStateSummary?.let { String(it) } ?: "build not noted"
            val trace = runCatching { x.traceInputStream?.use { it.readBytes() } }.getOrNull()?.let { readable(it, x.reason) }.orEmpty()
            val seen = if (x.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE) "on screen" else "in the background"
            Report("Android closed the game, ${date(x.timestamp)}: $why", listOf(
                "$b, ${if (x.processName == ctx.packageName) "the game" else x.processName}, $seen",
                "Reason ${x.reason}, status ${x.status}, memory ${x.rss / 1024} MB", x.description.orEmpty(), trace,
            ).filter { it.isNotBlank() }.joinToString("\n"))
        }.take(8)
    }

    /** Android's trace: plain text for a freeze; for a native crash a binary record, of which the words are kept. */
    private fun readable(b: ByteArray, reason: Int): String {
        if (reason != ApplicationExitInfo.REASON_CRASH_NATIVE) return String(b).take(12_000)
        val out = StringBuilder(); val run = StringBuilder()
        for (c in b) {
            val ch = (c.toInt() and 0xFF).toChar()
            if (ch in ' '..'~') run.append(ch) else { if (run.length >= 5) out.append(run).append('\n'); run.setLength(0) }
            if (out.length > 12_000) break
        }
        return out.toString()
    }

    fun copy(ctx: Context, text: String) {
        // A clip much over this can be refused by Android.
        (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("Little Witch Gogo crash report", text.take(100_000)))
    }
}
