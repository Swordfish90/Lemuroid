package com.swordfish.lemuroid.netplay.protocol

import kotlin.math.roundToInt

/**
 * Everything one player is pressing at one instant: the buttons as a bit mask (see [InputKeys]) and the three
 * directional sources (D-pad, left stick, right stick) quantized to the range -127..127.
 *
 * Small and immutable on purpose: it is sent for every single frame, and compared to know what changed.
 */
data class PlayerInput(
    val keys: Int = 0,
    val dpadX: Int = 0,
    val dpadY: Int = 0,
    val leftX: Int = 0,
    val leftY: Int = 0,
    val rightX: Int = 0,
    val rightY: Int = 0,
) {
    fun isPressed(keyBit: Int): Boolean = (keys and (1 shl keyBit)) != 0

    fun withKey(
        keyBit: Int,
        pressed: Boolean,
    ): PlayerInput {
        val mask = 1 shl keyBit
        return copy(keys = if (pressed) keys or mask else keys and mask.inv())
    }

    companion object {
        val NEUTRAL = PlayerInput()

        const val AXIS_MAX = 127

        fun quantize(value: Float): Int {
            // Some controls report NaN when released: that is "centered".
            if (value.isNaN()) return 0
            return (value * AXIS_MAX).roundToInt().coerceIn(-AXIS_MAX, AXIS_MAX)
        }

        fun dequantize(value: Int): Float = value / AXIS_MAX.toFloat()
    }
}

/**
 * The buttons that travel over the network, as bit positions of [PlayerInput.keys]. The platform key codes are mapped
 * by the app (this module doesn't know Android); the order here is part of the wire format.
 */
object InputKeys {
    const val A = 0
    const val B = 1
    const val X = 2
    const val Y = 3
    const val L1 = 4
    const val R1 = 5
    const val L2 = 6
    const val R2 = 7
    const val START = 8
    const val SELECT = 9
    const val THUMB_L = 10
    const val THUMB_R = 11
    const val DPAD_UP = 12
    const val DPAD_DOWN = 13
    const val DPAD_LEFT = 14
    const val DPAD_RIGHT = 15

    const val COUNT = 16
}
