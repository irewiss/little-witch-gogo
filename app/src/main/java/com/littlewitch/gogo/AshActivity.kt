package com.littlewitch.gogo

import android.annotation.SuppressLint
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
 * PROTOTYPE (2026-12-22): "Kamon under the ash". Gogo clears the ash with a beam of ley energy from her hand and pulls the red
 * crystals out of the ley line. It has its own icon, so it can be tested alone, and it never touches the game's save.
 *
 * The scene is the same WebGL page as the browser version Raphael approved: its files are in assets/ash. They are read
 * from the APK (the app has no internet permission), under a made-up https address, because a page opened from a file://
 * address may not load its own images and sounds with fetch().
 */
class AshActivity : ComponentActivity() {
    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Crash.install(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideBars()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this).apply {
            // In the story it follows a black screen, and the page opens the scene by itself (html.story in assets/ash).
            setBackgroundColor(if (story) Color.BLACK else Color.rgb(13, 7, 20))
            overScrollMode = View.OVER_SCROLL_NEVER
            settings.javaScriptEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.textZoom = 100 // the scene sizes its own text to the screen
            webChromeClient = Crash.PageErrors(this@AshActivity, "Ash scene")
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest) = serve(request.url)

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

                // Android can close the page's process when memory is short: leave the scene, keep the app alive.
                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    Crash.pageGone(this@AshActivity, "Ash scene", detail)
                    finish()
                    return true
                }
            }
        }
        // In the story (opened by the game after the prologue), the scene's end window gets a Continue button that
        // marks the scene as played and goes back to the game. Opened from its own icon, nothing is saved.
        if (story) web.addJavascriptInterface(object {
            @android.webkit.JavascriptInterface
            fun done() = runOnUiThread { leaveStory() }
            /** I7 (review 2026-12-24): what the end card counts reaches the save, once: moonmint in the bag, the dust bunny in the Pen. */
            @android.webkit.JavascriptInterface
            fun finds(mint: Int, bunny: Int) = runOnUiThread {
                val save = Save(this@AshActivity)
                if (save.p.getBoolean("ashFinds", false)) return@runOnUiThread
                save.p.edit().putBoolean("ashFinds", true).apply()
                if (mint > 0) save.add("moonmint", mint.coerceAtMost(3))
                if (bunny > 0 && !save.hasCritter("dust_bunny")) save.addCritter("dust_bunny")
            }
        }, "GogoApp")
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
        web.loadUrl("https://$HOST/index.html?app")
        // Back in the story asks first (2026-12-24, transitions review B1): Back, or an edge swipe while holding the beam,
        // used to end the scene at once, and it never played again. Leaving still counts as played, so nobody is stuck.
        if (story) onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = askLeave()
        })
    }

    private val story get() = intent.getBooleanExtra(EXTRA_STORY, false)

    private fun hideBars() = WindowInsetsControllerCompat(window, window.decorView).run {
        hide(WindowInsetsCompat.Type.systemBars())
        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private var asking: android.app.AlertDialog? = null

    /** "Stay" is the main button, and Back or a tap outside also stays. */
    private fun askLeave() {
        if (asking?.isShowing == true) return
        asking = android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Leave Kamon?")
            .setMessage("If you leave now, this scene ends and won't play again.")
            .setPositiveButton("Stay", null)
            .setNegativeButton("Leave") { _, _ -> leaveStory() }
            .setOnDismissListener { if (!isFinishing) hideBars() }
            .show()
    }

    private fun leaveStory() {
        Save(this).ashDone = true
        finish()
    }

    /** Every request is answered from the APK; anything unknown gets an empty 404. */
    private fun serve(url: Uri): WebResourceResponse {
        val path = url.path.orEmpty().removePrefix("/")
        val file = if (url.host == HOST) open(path) else null
        return if (file == null) WebResourceResponse("text/plain", "utf-8", 404, "Not found", emptyMap(), ByteArrayInputStream(ByteArray(0)))
        else WebResourceResponse(MIME[path.substringAfterLast('.')] ?: "application/octet-stream", null, file)
    }

    private fun open(path: String): InputStream? = try {
        when (path) {
            // The page uses the game's own font.
            "font/cormorant_semibold.ttf" -> resources.openRawResource(R.font.cormorant_semibold)
            "font/cormorant_bold.ttf" -> resources.openRawResource(R.font.cormorant_bold)
            // Her portraits are the prologue's, so there is one copy of each in the app.
            else -> assets.open(if (path.startsWith("prologue/")) path else "ash/$path")
        }
    } catch (_: IOException) { null }

    // The page stops its music and its clock while it is hidden.
    override fun onPause() { web.onPause(); super.onPause() }

    override fun onResume() { super.onResume(); web.onResume() }

    override fun onDestroy() { asking?.dismiss(); web.closePage(); super.onDestroy() }

    companion object {
        /** Opened by the game as part of the story (Chapter 1), not from the Gogo Ash icon. */
        const val EXTRA_STORY = "story"
        private const val HOST = "ash.gogo.invalid"
        private val MIME = mapOf(
            "html" to "text/html", "css" to "text/css", "js" to "text/javascript",
            "webp" to "image/webp", "mp3" to "audio/mpeg", "ttf" to "font/ttf",
        )
    }
}
