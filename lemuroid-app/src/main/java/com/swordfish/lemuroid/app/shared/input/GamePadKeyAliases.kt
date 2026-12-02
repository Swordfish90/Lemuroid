package com.swordfish.lemuroid.app.shared.input

import android.view.InputDevice
import android.view.KeyEvent

/**
 * Fire OS ships key layouts for common controllers (Xbox, DualShock 4, Switch Pro, Luna) that
 * report Start as KEYCODE_MENU and Select as KEYCODE_BACK, so the system UI can be navigated.
 * On those devices `hasKeys(BUTTON_START)` is false and Start/Select never reach the game.
 *
 * This treats MENU/BACK from a gamepad as Start/Select, but only when the device has no real
 * Start/Select keys, so controllers with a standard layout are left untouched.
 */
object GamePadKeyAliases {
    private val ALIASES =
        mapOf(
            KeyEvent.KEYCODE_BUTTON_START to KeyEvent.KEYCODE_MENU,
            KeyEvent.KEYCODE_BUTTON_SELECT to KeyEvent.KEYCODE_BACK,
        )

    private fun isGamePad(device: InputDevice?): Boolean {
        return device != null &&
            device.sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD
    }

    /** Returns true if the device has [keyCode], either natively or through an alias. */
    fun hasKey(
        device: InputDevice,
        keyCode: Int,
    ): Boolean {
        if (device.hasKeys(keyCode).first()) return true
        val alias = ALIASES[keyCode] ?: return false
        return isGamePad(device) && device.hasKeys(alias).first()
    }

    fun hasAllKeys(
        device: InputDevice,
        keyCodes: Collection<Int>,
    ): Boolean = keyCodes.all { hasKey(device, it) }

    /** Maps an incoming key code to the gamepad button it stands for on this device. */
    fun normalize(
        device: InputDevice?,
        keyCode: Int,
    ): Int {
        if (device == null || !isGamePad(device)) return keyCode
        val target = ALIASES.entries.firstOrNull { it.value == keyCode }?.key ?: return keyCode
        return if (device.hasKeys(target).first()) keyCode else target
    }
}
