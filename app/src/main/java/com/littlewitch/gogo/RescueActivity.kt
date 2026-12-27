package com.littlewitch.gogo

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream

/**
 * The critter rescue of one town (see [Rescue]). Like the ash scene (AshActivity), the game is a page (assets/rescue)
 * read from the APK under a made-up https address. It uses the game's own art and sounds, so a few folders are
 * shared with the rest of the game: places/, critters/, gogo/, chest/, pen/ and prologue/ in assets, and
 * drawable/<name>.webp, raw/<name>.ogg and font/<name>.ttf from the app's resources.
 *
 * The page talks to the game through window.GogoApp: config() at start, round() after each round (saves the critters),
 * finish() at the end, seen() when Gogo has explained a twist, haptic(), close() and again().
 */
class RescueActivity : ComponentActivity() {
    private lateinit var web: WebView
    private var town = 0
    @Volatile private var visit = Rescue.Visit(0)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Crash.install(this)
        town = intent.getIntExtra(EXTRA_TOWN, 0)
        if (!Rescue.has(town)) { finish(); return }
        visit = Rescue.Visit(town)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this).apply {
            setBackgroundColor(Color.rgb(13, 7, 20))
            overScrollMode = View.OVER_SCROLL_NEVER
            isHapticFeedbackEnabled = true
            settings.javaScriptEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.textZoom = 100 // the page sizes its own text
            webChromeClient = Crash.PageErrors(this@RescueActivity, "Critter rescue")
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest) = serve(request)

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

                // Android can close the page's process when memory is short: leave the rescue (finished rounds are saved).
                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    Crash.pageGone(this@RescueActivity, "Critter rescue", detail)
                    finish()
                    return true
                }
            }
            addJavascriptInterface(Bridge(), "GogoApp")
        }
        setContentView(web, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        web.loadUrl("https://$HOST/index.html")
        // Back: the page asks "Leave the critters for now?" first.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = web.evaluateJavascript("window.rescueBack ? rescueBack() : 0", null)
        })
    }

    /** Called by the page, on a background thread. */
    private inner class Bridge {
        @JavascriptInterface
        fun config(): String {
            visit = Rescue.Visit(town)
            return Rescue.config(this@RescueActivity, visit)
        }

        @JavascriptInterface
        fun round(json: String): String = Rescue.round(this@RescueActivity, visit, json)

        @JavascriptInterface
        fun finish(json: String): String = Rescue.finish(this@RescueActivity, visit)

        @JavascriptInterface
        fun seen(twist: String) = Rescue.seen(this@RescueActivity, twist)

        @JavascriptInterface
        fun haptic(kind: String) = runOnUiThread {
            if (!::web.isInitialized) return@runOnUiThread
            when (kind) {
                "success" -> Haptic.success(web)
                "tick" -> Haptic.tick(web)
                else -> Haptic.tap(web)
            }
        }

        @JavascriptInterface
        fun close() = runOnUiThread { this@RescueActivity.finish() }

        /** "Play again": the page starts over, as a replay of the town. */
        @JavascriptInterface
        fun again() = runOnUiThread { if (::web.isInitialized) web.reload() }
    }

    /** Every request is answered from the APK; anything unknown gets an empty 404. */
    private fun serve(request: WebResourceRequest): WebResourceResponse {
        val url = request.url
        val path = url.path.orEmpty().removePrefix("/")
        if (url.host != HOST || path.contains("..")) return notFound()
        val mime = MIME[path.substringAfterLast('.')] ?: "application/octet-stream"
        // Music and ambience play in <audio>, which asks for byte ranges to loop and seek: answer them.
        if (path.startsWith("raw/")) sound(path, mime, request.requestHeaders)?.let { return it }
        val file = open(path) ?: return notFound()
        return WebResourceResponse(mime, null, file)
    }

    private fun notFound() = WebResourceResponse("text/plain", "utf-8", 404, "Not found", emptyMap(), ByteArrayInputStream(ByteArray(0)))

    @SuppressLint("DiscouragedApi")
    private fun sound(path: String, mime: String, headers: Map<String, String>?): WebResourceResponse? {
        val id = resources.getIdentifier(path.removePrefix("raw/").substringBeforeLast('.'), "raw", packageName)
        if (id == 0) return null
        val fd = try { resources.openRawResourceFd(id) } catch (_: Exception) { null } ?: return null
        val total = fd.length
        if (total <= 0) { fd.close(); return null }
        val range = headers?.entries?.firstOrNull { it.key.equals("Range", ignoreCase = true) }?.value
        val m = range?.let { Regex("""bytes=(\d*)-(\d*)""").find(it) }
        var start = m?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        var end = m?.groupValues?.get(2)?.toLongOrNull() ?: (total - 1)
        if (m != null && m.groupValues[1].isEmpty() && m.groupValues[2].isNotEmpty()) { start = (total - end).coerceAtLeast(0); end = total - 1 }
        end = end.coerceAtMost(total - 1)
        if (start > end) { fd.close(); return WebResourceResponse(mime, null, 416, "Range Not Satisfiable", mapOf("Content-Range" to "bytes */$total"), ByteArrayInputStream(ByteArray(0))) }
        val input = fd.createInputStream()
        var skipped = 0L
        while (skipped < start) { val k = input.skip(start - skipped); if (k <= 0) break; skipped += k }
        val len = end - start + 1
        val out = mutableMapOf("Accept-Ranges" to "bytes", "Content-Length" to len.toString())
        if (m != null) out["Content-Range"] = "bytes $start-$end/$total"
        return WebResourceResponse(mime, null, if (m != null) 206 else 200, if (m != null) "Partial Content" else "OK", out, Limited(input, len))
    }

    /** At most [left] bytes of [inner]. */
    private class Limited(private val inner: InputStream, private var left: Long) : InputStream() {
        override fun read(): Int {
            if (left <= 0) return -1
            val b = inner.read()
            if (b >= 0) left--
            return b
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (left <= 0) return -1
            val n = inner.read(b, off, minOf(len.toLong(), left).toInt())
            if (n > 0) left -= n
            return n
        }

        override fun available(): Int = minOf(inner.available().toLong(), left).toInt()
        override fun close() = inner.close()
    }

    @SuppressLint("DiscouragedApi")
    private fun open(path: String): InputStream? = try {
        val top = path.substringBefore('/')
        val name = path.substringAfter('/').substringBeforeLast('.')
        fun res(type: String): InputStream? = resources.getIdentifier(name, type, packageName).takeIf { it != 0 }?.let { resources.openRawResource(it) }
        when (top) {
            "places", "critters", "gogo", "chest", "pen", "prologue" -> assets.open(path)
            "drawable" -> res("drawable")
            "raw" -> res("raw")
            "font" -> res("font")
            else -> assets.open("rescue/$path")
        }
    } catch (_: IOException) { null } catch (_: android.content.res.Resources.NotFoundException) { null }

    // The page stops its music and its clock while it is hidden.
    override fun onPause() { if (::web.isInitialized) web.onPause(); super.onPause() }

    override fun onResume() { super.onResume(); if (::web.isInitialized) web.onResume() }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.removeJavascriptInterface("GogoApp")
            web.destroy()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_TOWN = "town"
        private const val HOST = "rescue.gogo.invalid"
        private val MIME = mapOf(
            "html" to "text/html", "css" to "text/css", "js" to "text/javascript", "json" to "application/json",
            "webp" to "image/webp", "png" to "image/png", "ogg" to "audio/ogg", "mp3" to "audio/mpeg", "ttf" to "font/ttf",
        )
    }
}
