package com.swordfish.lemuroid.app.shared.input

import kotlin.math.abs

/** One instance per active controller. Only changes need to reach the emulation thread. */
internal class GamePadMotion(
    val port: Int,
    axes: Map<Int, Int>,
) {
    internal class Trigger(val key: Int, val axes: IntArray) {
        var pressed = false
    }

    private val triggers =
        axes.entries.groupBy({ it.value }, { it.key })
            .map { (key, values) -> Trigger(key, values.toIntArray()) }
            .toTypedArray()

    val dpad = Stick()
    val left = Stick()
    val right = Stick()

    class Stick {
        private var x = 0f
        private var y = 0f

        fun update(
            newX: Float,
            newY: Float,
        ): Boolean {
            if (x == newX && y == newY) return false
            x = newX
            y = newY
            return true
        }
    }

    inline fun updateTriggers(
        readAxis: (Int) -> Float,
        onChange: (Int, Boolean) -> Unit,
    ) {
        for (trigger in triggers) {
            // Android can report one physical trigger as both BRAKE and LTRIGGER, for example.
            val pressed = trigger.axes.any { readAxis(it) > 0.5f }
            if (trigger.pressed != pressed) {
                trigger.pressed = pressed
                onChange(trigger.key, pressed)
            }
        }
    }

    companion object {
        fun strongestAxis(
            hat: Float,
            stick: Float,
        ): Float = if (abs(hat) >= abs(stick)) hat else stick
    }
}
