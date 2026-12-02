package com.swordfish.lemuroid.app.shared.game

import android.os.Build
import android.view.MotionEvent
import android.view.View
import android.view.Window
import timber.log.Timber

/**
 * Controllers with a touchpad (e.g. DualShock 4 clones) show up on Android as a mouse pointer,
 * which draws a cursor over the game and can tap the on-screen controls.
 *
 * While the game window has focus we request pointer capture: the cursor disappears and all
 * touchpad/mouse events come to us instead of the screen. The touchscreen is unaffected.
 * A click of the touchpad (primary button) is turned into [onClick].
 *
 * Android delivers captured events only to the *focused* view, so the listener is attached to
 * whichever view holds focus each time the window gains it.
 */
class TouchpadPointerCapture(private val onClick: () -> Unit) {
    private var lastButtonState = 0
    private var captureTarget: View? = null

    fun onWindowFocusChanged(
        window: Window,
        hasFocus: Boolean,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        lastButtonState = 0
        if (!hasFocus) return

        window.decorView.post {
            val target = findFocusedView(window)
            if (captureTarget !== target) {
                captureTarget?.setOnCapturedPointerListener(null)
                target.setOnCapturedPointerListener { _, event -> handleCapturedEvent(event) }
                captureTarget = target
            }
            target.requestPointerCapture()
            Timber.d("Touchpad capture requested on %s", target.javaClass.simpleName)
        }
    }

    private fun findFocusedView(window: Window): View {
        window.currentFocus?.let { return it }
        // Nothing focused yet: make the root focusable so captured events have somewhere to go.
        return window.decorView.apply {
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
        }
    }

    private fun handleCapturedEvent(event: MotionEvent): Boolean {
        val pressedNow = event.buttonState and MotionEvent.BUTTON_PRIMARY != 0
        val pressedBefore = lastButtonState and MotionEvent.BUTTON_PRIMARY != 0
        lastButtonState = event.buttonState

        val isButtonPress =
            event.actionMasked == MotionEvent.ACTION_BUTTON_PRESS &&
                event.actionButton == MotionEvent.BUTTON_PRIMARY

        // Some touchpads only report the click through the button state, so watch both.
        if (isButtonPress || (pressedNow && !pressedBefore)) {
            Timber.d("Touchpad click captured, opening menu")
            onClick()
        }
        return true
    }
}
