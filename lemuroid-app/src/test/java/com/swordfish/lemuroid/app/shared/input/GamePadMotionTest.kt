package com.swordfish.lemuroid.app.shared.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GamePadMotionTest {
    private val axes = mapOf(0 to 10, 1 to 10, 2 to 11)

    @Test
    fun triggerAliasesProduceOnePressAndRelease() {
        val pad = GamePadMotion(0, axes)
        val changes = mutableListOf<Pair<Int, Boolean>>()

        fun update(vararg values: Float) {
            pad.updateTriggers({ values[it] }) { key, pressed -> changes.add(key to pressed) }
        }

        update(0f, 0f, 0.5f)
        update(1f, 0f, 0.51f)
        update(1f, 1f, 0.8f)
        update(0f, 1f, 0f)
        update(0f, 0f, 0f)
        assertEquals(listOf(10 to true, 11 to true, 11 to false, 10 to false), changes)
    }

    @Test
    fun interleavedGamepadsKeepIndependentTriggerState() {
        val first = GamePadMotion(0, axes)
        val second = GamePadMotion(1, axes)
        val changes = mutableListOf<Int>()
        for (pad in listOf(first, second, first, second)) {
            pad.updateTriggers({ if (it == 1) 1f else 0f }) { _, _ -> changes.add(pad.port) }
        }
        assertEquals(listOf(0, 1), changes)
    }

    @Test
    fun repeatedStickSamplesAreSkippedButCenterAndNewSessionsAreDelivered() {
        val pad = GamePadMotion(0, axes)
        assertFalse(pad.right.update(0f, 0f))
        assertTrue(pad.left.update(0.5f, -1f))
        repeat(1000) { assertFalse(pad.left.update(0.5f, -1f)) }
        assertTrue(pad.right.update(0.5f, -1f))
        assertTrue(pad.left.update(0f, 0f))
        assertTrue(GamePadMotion(0, axes).right.update(0.5f, -1f))
    }

    @Test
    fun mergedDirectionsKeepSignAndPreferHatOnTies() {
        assertEquals(-1f, GamePadMotion.strongestAxis(-1f, 1f), 0f)
        assertEquals(-0.9f, GamePadMotion.strongestAxis(0.2f, -0.9f), 0f)
        assertEquals(1f, GamePadMotion.strongestAxis(1f, -0.5f), 0f)
    }
}
