package com.ahmedgeek.quicklaunch.overlay

import android.content.Context
import android.util.Log
import android.view.KeyEvent
import android.widget.FrameLayout

private const val TAG = "QL"

/** Root of the overlay window: routes keys to the panel and reports focus loss so the overlay can dismiss. */
class OverlayRootView(context: Context) : FrameLayout(context) {
    var onKey: ((KeyEvent) -> Boolean)? = null
    var onFocusLost: (() -> Unit)? = null
    var onFocusGained: (() -> Unit)? = null
    private var hadFocus = false

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (onKey?.invoke(event) == true) return true
        return super.dispatchKeyEvent(event)
    }

    val hasHadFocus: Boolean get() = hadFocus

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.d(TAG, "overlay window focus=$hasWindowFocus")
        }
        if (hasWindowFocus) {
            hadFocus = true
            onFocusGained?.invoke()
        } else if (hadFocus) {
            // Home pressed, notification shade, screen off, another window on top: never linger.
            onFocusLost?.invoke()
        }
    }
}
