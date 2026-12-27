package com.littlewitch.gogo

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream

/**
 * TEST PAGES (2026-12-25): web prototypes opened from the DEV menu, such as the live 3D Atelier (assets/atelier3d) and the
 * 3D creature pen (assets/pen3d). Each one is the same page as its browser version, read from the APK (the app has no
 * internet permission) under its own made-up address, https://<folder>.lab.gogo.invalid/, so every page keeps its own
 * localStorage. Nothing here can reach the game's save: the page gets no bridge to it, only the vibration one.
 *
 * A folder may hold alias.txt, to serve files the APK already has instead of a second copy. One line per file:
 * `served/path assets:other/path`, `served/path raw:sound_name` (a sound in res/raw) or `served/path font:cormorant_bold`.
 */
class LabActivity : ComponentActivity() {
    private lateinit var web: WebView
    private val folder by lazy { intent.getStringExtra(EXTRA_FOLDER).orEmpty().filter { it.isLetterOrDigit() || it == '_' } }
    private val host by lazy { "$folder.$HOST" }
    private val alias: Map<String, String> by lazy {
        runCatching {
            assets.open("$folder/alias.txt").bufferedReader().readLines().mapNotNull { l ->
                val p = l.trim().split(Regex("\\s+")); if (p.size == 2 && !l.startsWith("#")) p[0] to p[1] else null
            }.toMap()
        }.getOrDefault(emptyMap())
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Crash.install(this)
        if (folder.isEmpty()) { finish(); return }
        intent.getStringExtra(EXTRA_TITLE)?.let { title = it }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideBars()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this).apply {
            setBackgroundColor(Color.rgb(18, 11, 25))
            overScrollMode = View.OVER_SCROLL_NEVER
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true // the page's own progress, apart from the game's save
            settings.mediaPlaybackRequiresUserGesture = false
            settings.textZoom = 100
            webChromeClient = Crash.PageErrors(this@LabActivity, "Test page")
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest) = serve(request.url)

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

                // Android can close the page's process when memory is short: leave the page, keep the app alive.
                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    Crash.pageGone(this@LabActivity, "Test page", detail)
                    finish()
                    return true
                }
            }
        }
        // Android's WebView has no navigator.vibrate: the page buzzes through this ("ms" or "on,off,on" like the web API).
        web.addJavascriptInterface(object {
            @android.webkit.JavascriptInterface
            fun buzz(pattern: String) {
                val ms = pattern.split(',').mapNotNull { it.trim().toLongOrNull() }.map { it.coerceIn(0L, 600L) }.take(12)
                if (ms.isEmpty()) return
                runCatching {
                    val v = if (android.os.Build.VERSION.SDK_INT >= 31) getSystemService(android.os.VibratorManager::class.java).defaultVibrator
                        else getSystemService(android.os.Vibrator::class.java)
                    v.vibrate(android.os.VibrationEffect.createWaveform(longArrayOf(0L) + ms.toLongArray(), -1))
                }
            }
        }, "GogoHaptic")
        setContentView(web, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        web.loadUrl("https://$host/index.html?app")
    }

    private fun hideBars() = WindowInsetsControllerCompat(window, window.decorView).run {
        hide(WindowInsetsCompat.Type.systemBars())
        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideBars() }

    /** Every request is answered from the APK; anything unknown, or from another address, gets an empty 404. */
    private fun serve(url: Uri): WebResourceResponse {
        val path = url.path.orEmpty().removePrefix("/").ifEmpty { "index.html" }
        val file = if (url.host == host && !path.contains("..")) open(path) else null
        return if (file == null) WebResourceResponse("text/plain", "utf-8", 404, "Not found", emptyMap(), ByteArrayInputStream(ByteArray(0)))
        else WebResourceResponse(MIME[path.substringAfterLast('.').lowercase()] ?: "application/octet-stream", null, 200, "OK",
            mapOf("Access-Control-Allow-Origin" to "https://$host", "Cache-Control" to "no-cache"), file)
    }

    private fun open(path: String): InputStream? = try {
        val a = alias[path]
        when {
            a == null -> assets.open("$folder/$path")
            a.startsWith("assets:") -> assets.open(a.removePrefix("assets:"))
            a.startsWith("raw:") -> rawId(a.removePrefix("raw:")).takeIf { it != 0 }?.let { resources.openRawResource(it) }
            a == "font:cormorant_bold" -> resources.openRawResource(R.font.cormorant_bold)
            a == "font:cormorant_semibold" -> resources.openRawResource(R.font.cormorant_semibold)
            else -> null
        }
    } catch (_: IOException) { null }

    /** The game's sounds live in res/raw, looked up by file name so a test page can share them without a second copy. */
    @SuppressLint("DiscouragedApi")
    private fun rawId(name: String) = if (name.all { it.isLetterOrDigit() || it == '_' }) resources.getIdentifier(name, "raw", packageName) else 0

    // The page stops its music and its clock while it is hidden.
    override fun onPause() { if (::web.isInitialized) web.onPause(); super.onPause() }

    override fun onResume() { super.onResume(); if (::web.isInitialized) web.onResume() }

    override fun onDestroy() { if (::web.isInitialized) web.closePage(); super.onDestroy() }

    companion object {
        private const val EXTRA_FOLDER = "folder"
        private const val EXTRA_TITLE = "title"
        private const val HOST = "lab.gogo.invalid"
        private val MIME = mapOf(
            "html" to "text/html", "css" to "text/css", "js" to "text/javascript", "mjs" to "text/javascript", "json" to "application/json",
            "webp" to "image/webp", "png" to "image/png", "jpg" to "image/jpeg", "jpeg" to "image/jpeg", "svg" to "image/svg+xml",
            "mp3" to "audio/mpeg", "ogg" to "audio/ogg", "wav" to "audio/wav", "ttf" to "font/ttf", "woff2" to "font/woff2", "txt" to "text/plain",
        )

        /** Opens the test page in assets/[folder]; [title] names it in the list of recent apps. */
        fun open(ctx: Context, folder: String, title: String = folder) =
            ctx.startActivity(Intent(ctx, LabActivity::class.java).putExtra(EXTRA_FOLDER, folder).putExtra(EXTRA_TITLE, title))
    }
}
