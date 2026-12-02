package com.swordfish.lemuroid.app.shared.input

import android.content.Context
import android.content.Intent
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.input.inputclass.getInputClass
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import kotlin.math.abs

/**
 * Captures one controller input and maps it to the requested virtual pad target.
 *
 * Accepts button presses and analog trigger pulls (L2/R2 on controllers that only report them as
 * axes). Saves to the requested [BindingScope]; the main settings use [BindingScope.Global].
 */
class InputBindingUpdater(private val inputDeviceManager: InputDeviceManager, intent: Intent) {
    val extras = parseExtras(intent)

    private var heldTriggerKeyCode: Int? = null

    fun getTitle(context: Context): String {
        val keyName = extras.label ?: InputKey(extras.retroKey).displayName()
        return context.getString(R.string.gamepad_binding_update_title, keyName)
    }

    fun getMessage(context: Context): String {
        val message = context.getString(R.string.gamepad_binding_update_description, extras.device.name)
        if (!StickTargets.isStickTarget(extras.retroKey)) return message
        return message + "\n\n" + context.getString(R.string.gamepad_binding_stick_hint)
    }

    fun handleKeyEvent(event: KeyEvent): Boolean {
        Timber.d("Received input binding event: $event ${event.device}")
        return when (event.action) {
            KeyEvent.ACTION_DOWN -> onKeyDown(event)
            KeyEvent.ACTION_UP -> onKeyUp(event)
            else -> false
        }
    }

    /**
     * Handles analog triggers. Returns true once a trigger has been pulled and released, at which
     * point the binding has been saved.
     */
    fun handleMotionEvent(event: MotionEvent): Boolean {
        val device = event.device ?: return false
        if (!isTargetedDevice(device)) return false

        if (StickTargets.isStickTarget(extras.retroKey) && isRightStickPushed(event)) {
            runBlocking { inputDeviceManager.clearBinding(device, RetroKey(extras.retroKey), extras.scope) }
            return true
        }

        val pressedTrigger =
            device.getInputClass().getAxesMap().entries
                .firstOrNull { (axis, _) -> event.getAxisValue(axis) > TRIGGER_PRESS_THRESHOLD }
                ?.value
                ?: hatDirection(event)

        val held = heldTriggerKeyCode
        if (held == null) {
            heldTriggerKeyCode = pressedTrigger
            return false
        }
        if (pressedTrigger == null) {
            heldTriggerKeyCode = null
            saveBinding(device, held)
            return true
        }
        return false
    }

    private fun isRightStickPushed(event: MotionEvent): Boolean {
        return maxOf(abs(event.getAxisValue(MotionEvent.AXIS_Z)), abs(event.getAxisValue(MotionEvent.AXIS_RZ))) >
            STICK_PUSH_THRESHOLD
    }

    /** Many controllers report the d-pad as the HAT axes; treat a push as the matching d-pad key. */
    private fun hatDirection(event: MotionEvent): Int? {
        val x = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val y = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
        return when {
            x < -TRIGGER_PRESS_THRESHOLD -> KeyEvent.KEYCODE_DPAD_LEFT
            x > TRIGGER_PRESS_THRESHOLD -> KeyEvent.KEYCODE_DPAD_RIGHT
            y < -TRIGGER_PRESS_THRESHOLD -> KeyEvent.KEYCODE_DPAD_UP
            y > TRIGGER_PRESS_THRESHOLD -> KeyEvent.KEYCODE_DPAD_DOWN
            else -> null
        }
    }

    private fun onKeyDown(event: KeyEvent): Boolean {
        return isTargetedDevice(event.device)
    }

    private fun onKeyUp(event: KeyEvent): Boolean {
        if (!isTargetedDevice(event.device)) return false
        saveBinding(event.device, event.keyCode)
        return true
    }

    private fun saveBinding(
        device: InputDevice,
        keyCode: Int,
    ) {
        // Store what the game will look up: Fire OS reports Start/Select as MENU/BACK.
        val inputKey = InputKey(GamePadKeyAliases.normalize(device, keyCode))
        runBlocking {
            inputDeviceManager.updateBinding(device, RetroKey(extras.retroKey), inputKey, extras.scope)
        }
    }

    private fun isTargetedDevice(device: InputDevice?): Boolean {
        return device != null && extras.device.name == device.name
    }

    private fun parseExtras(intent: Intent): IntentExtras {
        val device =
            intent.extras?.getParcelable<InputDevice>(REQUEST_DEVICE)
                ?: throw IllegalArgumentException("REQUEST_DEVICE has not been passed")

        val retroKey =
            intent.extras?.getInt(REQUEST_RETRO_KEY)
                ?: throw IllegalArgumentException("REQUEST_RETRO_KEY has not been passed")

        val scope = intent.getSerializableExtra(REQUEST_SCOPE) as? BindingScope ?: BindingScope.Global
        val label = intent.getStringExtra(REQUEST_LABEL)

        return IntentExtras(device, retroKey, scope, label)
    }

    data class IntentExtras(
        val device: InputDevice,
        val retroKey: Int,
        val scope: BindingScope,
        val label: String?,
    )

    companion object {
        const val REQUEST_DEVICE = "REQUEST_DEVICE"
        const val REQUEST_RETRO_KEY = "REQUEST_RETRO_KEY"
        const val REQUEST_SCOPE = "REQUEST_SCOPE"
        const val REQUEST_LABEL = "REQUEST_LABEL"
        private const val TRIGGER_PRESS_THRESHOLD = 0.5f
        private const val STICK_PUSH_THRESHOLD = 0.7f
    }
}
