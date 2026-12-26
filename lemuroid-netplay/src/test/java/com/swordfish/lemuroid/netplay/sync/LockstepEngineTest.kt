package com.swordfish.lemuroid.netplay.sync

import com.swordfish.lemuroid.netplay.protocol.PlayerInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class LockstepEngineTest {
    private fun input(value: Int) = PlayerInput(keys = value and 0xFFFF, dpadX = value % 3 - 1)

    /** Two engines wired to each other as if there was a perfect network between them. */
    private class EnginePair(delay: Int = 4) {
        lateinit var guest: LockstepEngine
        val host: LockstepEngine = LockstepEngine(0, delay) { e, f, i -> guest.onRemoteInput(e, f, i) }

        init {
            guest = LockstepEngine(1, delay) { e, f, i -> host.onRemoteInput(e, f, i) }
        }

        fun reset(epoch: Int = 1) {
            host.reset(epoch)
            guest.reset(epoch)
        }
    }

    private fun runFrames(
        engine: LockstepEngine,
        frames: Int,
        inputForFrame: (Int) -> PlayerInput,
        seen: MutableList<FrameInputs>,
    ) {
        for (f in 0 until frames) {
            engine.setLocalInput(inputForFrame(f))
            val step = engine.nextFrame(5_000) ?: throw AssertionError("Timed out at frame $f")
            seen.add(step)
        }
    }

    @Test
    fun bothPhonesSeeExactlyTheSameInputsOnEveryFrame() {
        val pair = EnginePair()
        pair.reset()
        val hostSeen = mutableListOf<FrameInputs>()
        val guestSeen = mutableListOf<FrameInputs>()

        val hostThread = thread { runFrames(pair.host, 600, { input(it * 7) }, hostSeen) }
        val guestThread = thread { runFrames(pair.guest, 600, { input(it * 13 + 1) }, guestSeen) }
        hostThread.join(20_000)
        guestThread.join(20_000)

        assertEquals(600, hostSeen.size)
        assertEquals(hostSeen, guestSeen)
    }

    @Test
    fun buttonsPressedNowArePlayedInputDelayFramesLater() {
        val pair = EnginePair(delay = 4)
        pair.reset()
        val hostSeen = mutableListOf<FrameInputs>()
        val guestSeen = mutableListOf<FrameInputs>()

        val hostThread = thread { runFrames(pair.host, 100, { input(it * 7) }, hostSeen) }
        val guestThread = thread { runFrames(pair.guest, 100, { input(it * 13 + 1) }, guestSeen) }
        hostThread.join(20_000)
        guestThread.join(20_000)

        for (frame in 0 until 100) {
            val expectedHost = if (frame < 4) PlayerInput.NEUTRAL else input((frame - 4) * 7)
            val expectedGuest = if (frame < 4) PlayerInput.NEUTRAL else input((frame - 4) * 13 + 1)
            assertEquals("host input at $frame", expectedHost, hostSeen[frame].port0)
            assertEquals("guest input at $frame", expectedGuest, hostSeen[frame].port1)
        }
    }

    @Test
    fun theFirstFramesAreNeutralAndNeedNothingFromTheNetwork() {
        val delay = 3
        val sent = CopyOnWriteArrayList<Triple<Int, Int, PlayerInput>>()
        val engine = LockstepEngine(0, delay) { e, f, i -> sent.add(Triple(e, f, i)) }
        engine.reset(1)

        // Frames 0..2 never wait for the other phone.
        for (f in 0 until delay) {
            val step = engine.nextFrame(0)
            assertEquals(FrameInputs(f, PlayerInput.NEUTRAL, PlayerInput.NEUTRAL), step)
        }
        // Frame 3 does.
        assertNull(engine.nextFrame(20))
        assertEquals(listOf(3, 4, 5, 6), sent.map { it.second })
    }

    @Test
    fun aTimedOutFrameIsNotConsumedAndNotPublishedTwice() {
        val sent = CopyOnWriteArrayList<Int>()
        val engine = LockstepEngine(0, 0) { _, f, _ -> sent.add(f) }
        engine.reset(1)

        assertNull(engine.nextFrame(10))
        assertNull(engine.nextFrame(10))
        assertEquals(0, engine.frame)
        assertEquals(listOf(0), sent)

        engine.onRemoteInput(1, 0, input(5))
        val step = engine.nextFrame(10)
        assertEquals(FrameInputs(0, PlayerInput.NEUTRAL, input(5)), step)
        assertEquals(1, engine.frame)
    }

    @Test
    fun theLocalPlayerIsAlwaysOnItsOwnPort() {
        val delay = 0
        val host = LockstepEngine(0, delay) { _, _, _ -> }
        val guest = LockstepEngine(1, delay) { _, _, _ -> }
        host.reset(1)
        guest.reset(1)
        host.setLocalInput(input(1))
        guest.setLocalInput(input(2))
        host.onRemoteInput(1, 0, input(2))
        guest.onRemoteInput(1, 0, input(1))

        assertEquals(FrameInputs(0, input(1), input(2)), host.nextFrame(10))
        assertEquals(FrameInputs(0, input(1), input(2)), guest.nextFrame(10))
    }

    @Test
    fun inputsOfAnOlderEpochAreIgnored() {
        val engine = LockstepEngine(0, 0) { _, _, _ -> }
        engine.reset(5)
        engine.onRemoteInput(4, 0, input(9)) // a leftover from before the last synchronization
        assertNull(engine.nextFrame(10))

        engine.onRemoteInput(5, 0, input(1))
        assertEquals(input(1), engine.nextFrame(10)?.port1)
    }

    @Test
    fun inputsOfTheNextEpochThatArriveEarlyAreKept() {
        val engine = LockstepEngine(0, 2) { _, _, _ -> }
        engine.reset(1)
        // The other phone applied the new state first and already started playing it.
        engine.onRemoteInput(2, 2, input(8))
        engine.onRemoteInput(2, 3, input(9))
        engine.reset(2)

        assertEquals(FrameInputs(0, PlayerInput.NEUTRAL, PlayerInput.NEUTRAL), engine.nextFrame(10))
        assertEquals(FrameInputs(1, PlayerInput.NEUTRAL, PlayerInput.NEUTRAL), engine.nextFrame(10))
        assertEquals(input(8), engine.nextFrame(10)?.port1)
        assertEquals(input(9), engine.nextFrame(10)?.port1)
    }

    @Test
    fun resetStartsOverFromFrameZeroAndDropsPendingInputs() {
        val pair = EnginePair(delay = 2)
        pair.reset(1)
        val hostSeen = mutableListOf<FrameInputs>()
        val guestSeen = mutableListOf<FrameInputs>()
        val hostThread = thread { runFrames(pair.host, 50, { input(it) }, hostSeen) }
        val guestThread = thread { runFrames(pair.guest, 50, { input(it) }, guestSeen) }
        hostThread.join(20_000)
        guestThread.join(20_000)

        pair.reset(2)
        assertEquals(0, pair.host.frame)
        assertEquals(2, pair.host.currentEpoch)

        val hostAgain = mutableListOf<FrameInputs>()
        val guestAgain = mutableListOf<FrameInputs>()
        val hostThread2 = thread { runFrames(pair.host, 30, { input(it + 100) }, hostAgain) }
        val guestThread2 = thread { runFrames(pair.guest, 30, { input(it + 200) }, guestAgain) }
        hostThread2.join(20_000)
        guestThread2.join(20_000)

        assertEquals(30, hostAgain.size)
        assertEquals(hostAgain, guestAgain)
        assertEquals(PlayerInput.NEUTRAL, hostAgain[0].port0)
        assertEquals(input(100), hostAgain[2].port0)
    }

    @Test
    fun inactiveEngineHandsOutNothing() {
        val engine = LockstepEngine(0, 0) { _, _, _ -> }
        assertFalse(engine.isActive)
        assertNull(engine.nextFrame(10))
    }

    @Test
    fun deactivatingWakesUpAWaitingEmulationThread() {
        val engine = LockstepEngine(0, 0) { _, _, _ -> }
        engine.reset(1)
        val done = CountDownLatch(1)
        var result: FrameInputs? = PlayerInput.NEUTRAL.let { FrameInputs(0, it, it) }

        thread {
            result = engine.nextFrame(60_000)
            done.countDown()
        }
        Thread.sleep(100)
        engine.deactivate()

        assertTrue(done.await(2, TimeUnit.SECONDS))
        assertNull(result)
        assertFalse(engine.isActive)
    }

    @Test
    fun aSlowNetworkMakesThePhoneWaitInsteadOfDrifting() {
        val pair = EnginePair(delay = 4)
        pair.reset()
        val hostSeen = mutableListOf<FrameInputs>()
        val guestSeen = mutableListOf<FrameInputs>()
        val hostThread = thread { runFrames(pair.host, 80, { input(it) }, hostSeen) }
        val guestThread =
            thread {
                for (f in 0 until 80) {
                    if (f % 10 == 0) Thread.sleep(15) // the guest is slower than the host
                    pair.guest.setLocalInput(input(f))
                    guestSeen.add(pair.guest.nextFrame(5_000)!!)
                }
            }
        hostThread.join(20_000)
        guestThread.join(20_000)

        assertEquals(hostSeen, guestSeen)
    }
}
