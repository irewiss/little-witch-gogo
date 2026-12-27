package com.littlewitch.gogo

import android.view.ViewGroup
import android.webkit.WebView

/**
 * Closes a page for good, from its activity's onDestroy. Android wants a WebView out of its window before destroy(): at that
 * point the window is still attached, and a page destroyed inside it could still be asked to draw, while the game's next
 * scene is already on the screen.
 */
internal fun WebView.closePage() {
    stopLoading()
    (parent as? ViewGroup)?.removeView(this)
    removeJavascriptInterface("GogoApp")
    removeJavascriptInterface("GogoHaptic")
    destroy()
}
