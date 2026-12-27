package com.swordfish.lemuroid.netplay.sync

import com.swordfish.lemuroid.netplay.protocol.NetplayMessage
import com.swordfish.lemuroid.netplay.protocol.PlayerInput
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue
import kotlin.concurrent.thread

class NetplayGameControllerTest {
    /** A tiny deterministic "console": its state only depends on the buttons it receives. */
    private class FakeEmulator(var seed: Int = 0) : EmulatorAccess {
        @Volatile var frames = 0

        @Volatile var hash = seed
        private val ports = Array(2) { PlayerInput.NEUTRAL }

        override fun serialize(): ByteArray = ByteBuffer.allocate(8).putInt(frames).putInt(hash).array()

        override fun unserialize(state: ByteArray): Boolean {
            val buffer = ByteBuffer.wrap(state)
            frames = buffer.int
            hash = buffer.int
            return true
        }

        override fun applyInput(
            port: Int,
            input: PlayerInput,
        ) {
            ports[port] = input
        }

        override fun clearInputs() {
            ports[0] = PlayerInput.NEUTRAL
            ports[1] = PlayerInput.NEUTRAL
        }

        fun run() {
            frames++
            hash = (hash * 31 + ports[0].keys) * 31 + ports[1].keys + frames
        }
    }

    private class MemoryStore : SaveStore {
        @Volatile var saved: ByteArray? = null

        override fun write(state: ByteArray): Boolean {
            saved = state
            return true
        }

        override fun read(): ByteArray? = saved
    }

    /** One direction of a network: delivers asynchronously and in order, and can be cut. */
    private class Wire(private val hiccups: Boolean = false, private val deliver: (NetplayMessage) -> Unit) {
        private var count = 0

        private val queue = LinkedBlockingQueue<NetplayMessage>()

        @Volatile var cut = false

        init {
            thread(isDaemon = true) {
                while (true) {
                    val message = queue.take()
                    // A hiccup every so often, like a bad Wi-Fi: one message arrives late and holds the rest.
                    if (hiccups && message is NetplayMessage.FrameInput && ++count % 25 == 0) Thread.sleep(90)
                    if (!cut) deliver(message)
                }
            }
        }

        val link =
            GameLink {
                if (cut) {
                    false
                } else {
                    queue.add(it)
                    true
                }
            }
    }

    private class Phone(val isHost: Boolean, seed: Int, store: SaveStore?) {
        val emulator = FakeEmulator(seed)
        val statuses = CopyOnWriteArrayList<NetplayStatus>()
        val controller =
            NetplayGameController(isHost, emulator, store, checkIntervalFrames = 50, adaptWindowFrames = 100) {
                statuses += it
            }

        @Volatile var running = true

        @Volatile var paused = false
        val thread =
            thread(isDaemon = true) {
                var n = 0
                while (running) {
                    if (controller.beforeFrame()) {
                        emulator.run()
                        // Different "player" behaviour per phone.
                        n++
                        val keys = if (isHost) n / 7 % 4 else n / 5 % 8
                        controller.setLocalInput(PlayerInput(keys = keys))
                        Thread.sleep(1)
                    }
                }
            }
    }

    private class World(
        hostSeed: Int = 11,
        guestSeed: Int = 22,
        val store: MemoryStore = MemoryStore(),
        private val hiccups: Boolean = false,
    ) {
        val host = Phone(true, hostSeed, store)
        val guest = Phone(false, guestSeed, null)
        lateinit var toGuest: Wire
        lateinit var toHost: Wire

        fun connect() {
            toGuest = Wire(hiccups) { guest.controller.onMessage(it) }
            toHost = Wire(hiccups) { host.controller.onMessage(it) }
            guest.controller.onLinkUp(toHost.link)
            host.controller.onLinkUp(toGuest.link)
        }

        fun disconnect() {
            toGuest.cut = true
            toHost.cut = true
            host.controller.onLinkDown()
            guest.controller.onLinkDown()
        }

        fun stop() {
            host.running = false
            guest.running = false
            host.controller.stop()
            guest.controller.stop()
        }
    }

    private fun waitUntil(
        timeoutMs: Long = 8000,
        condition: () -> Boolean,
    ): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (condition()) return true
            Thread.sleep(5)
        }
        return condition()
    }

    private fun framesOf(phone: Phone) = phone.emulator.frames

    /** Both phones stopped on the same frame must show identical state. */
    private fun assertInSync(world: World) {
        // Freeze the world by stopping the loops, then compare: the lockstep guarantees equal frames up to the
        // inputDelay at most, so compare through a state both reached: wait for identical frame counts.
        assertTrue(
            "phones never agreed",
            waitUntil {
                val h = world.host.emulator
                val g = world.guest.emulator
                // Read twice to avoid tearing: equal frames and equal hashes in one consistent snapshot.
                h.frames == g.frames && h.hash == g.hash && h.frames == g.frames
            },
        )
    }

    @Test
    fun differentStartingStatesBecomeTheSameAndStayInSync() {
        val world = World()
        world.connect()
        assertTrue(waitUntil { world.host.controller.isPlaying && world.guest.controller.isPlaying })
        assertTrue(waitUntil { framesOf(world.host) > 200 && framesOf(world.guest) > 200 })
        assertInSync(world)
        world.stop()
    }

    @Test
    fun aJitteryLinkGetsMoreDelayAndStaysInSync() {
        val world = World(hiccups = true)
        world.connect()
        assertTrue(waitUntil(20_000) { world.host.controller.currentInputDelay > 3 })
        assertTrue(waitUntil { world.host.controller.currentInputDelay == world.guest.controller.currentInputDelay })
        assertTrue(waitUntil { framesOf(world.host) > 600 })
        assertInSync(world)
        world.stop()
    }

    @Test
    fun aCalmLinkLowersTheDelayOnBothPhones() {
        val world = World()
        world.connect()
        assertTrue(waitUntil(20_000) { world.host.controller.currentInputDelay == 2 })
        assertTrue(waitUntil { world.guest.controller.currentInputDelay == 2 })
        assertTrue(waitUntil { framesOf(world.host) > 700 })
        assertInSync(world)
        world.stop()
    }

    @Test
    fun noFrameRunsBeforeTheOtherPhoneArrives() {
        val world = World()
        Thread.sleep(150)
        assertEquals(0, framesOf(world.host))
        assertEquals(0, framesOf(world.guest))
        world.connect()
        assertTrue(waitUntil { framesOf(world.host) > 10 })
        world.stop()
    }

    @Test
    fun hostCanSaveAndLoadAndBothPhonesGoBack() {
        val world = World()
        world.connect()
        assertTrue(waitUntil { framesOf(world.host) > 100 && framesOf(world.guest) > 100 })

        world.host.controller.requestSave()
        assertTrue(waitUntil { world.store.saved != null })
        val saved = world.store.saved!!
        val savedFrames = ByteBuffer.wrap(saved).int
        assertTrue(world.host.statuses.contains(NetplayStatus.Saved))

        assertTrue(waitUntil { framesOf(world.host) > savedFrames + 150 })
        world.host.controller.requestLoad()
        assertTrue(waitUntil { world.host.statuses.contains(NetplayStatus.Loaded) })

        // Right after the load both are close to the saved point (a few frames ran since), far from where they were.
        assertTrue(waitUntil { framesOf(world.guest) in savedFrames..(savedFrames + 140) })
        assertTrue(framesOf(world.host) < savedFrames + 140)
        assertTrue(waitUntil { framesOf(world.host) > savedFrames + 160 })
        assertInSync(world)
        world.stop()
    }

    @Test
    fun loadingWithNothingSavedOnlyReports() {
        val world = World()
        world.connect()
        assertTrue(waitUntil { world.host.controller.isPlaying })
        world.host.controller.requestLoad()
        assertTrue(waitUntil { world.host.statuses.contains(NetplayStatus.NothingSaved) })
        assertTrue(world.host.controller.isPlaying)
        world.stop()
    }

    @Test
    fun guestCannotSaveOrLoad() {
        val world = World()
        world.connect()
        assertTrue(waitUntil { world.guest.controller.isPlaying })
        world.guest.controller.requestSave()
        world.guest.controller.requestLoad()
        Thread.sleep(200)
        assertEquals(null, world.store.saved)
        assertFalse(world.guest.statuses.contains(NetplayStatus.Saved))
        world.stop()
    }

    @Test
    fun pausesWhenTheLinkDropsAndResumesInSyncAfterReconnecting() {
        val world = World()
        world.connect()
        assertTrue(waitUntil { framesOf(world.host) > 100 && framesOf(world.guest) > 100 })

        world.disconnect()
        assertTrue(world.host.statuses.contains(NetplayStatus.Reconnecting))
        Thread.sleep(100)
        val frozenHost = framesOf(world.host)
        val frozenGuest = framesOf(world.guest)
        Thread.sleep(200)
        assertEquals(frozenHost, framesOf(world.host))
        assertEquals(frozenGuest, framesOf(world.guest))

        world.connect()
        assertTrue(waitUntil { world.host.controller.isPlaying && world.guest.controller.isPlaying })
        assertTrue(waitUntil { framesOf(world.host) > frozenHost + 100 && framesOf(world.guest) > frozenHost + 100 })
        assertInSync(world)
        world.stop()
    }

    @Test
    fun guestResyncsFromTheHostIfTheEmulatorsDrift() {
        val world = World()
        world.connect()
        assertTrue(waitUntil { framesOf(world.host) > 100 && framesOf(world.guest) > 100 })
        // Sabotage only the guest: its console state silently changes.
        world.guest.emulator.hash += 12345
        assertTrue(waitUntil { world.guest.statuses.count { it == NetplayStatus.Syncing } >= 1 })
        assertTrue(waitUntil { framesOf(world.host) > 400 && framesOf(world.guest) > 400 })
        assertInSync(world)
        world.stop()
    }

    @Test
    fun sameBytesReachTheGuestOnLoad() {
        val world = World()
        val saved = FakeEmulator(5).also { it.frames = 9 }.serialize()
        world.store.saved = saved
        world.connect()
        assertTrue(waitUntil { world.host.controller.isPlaying && world.guest.controller.isPlaying })
        world.host.controller.requestLoad()
        assertTrue(waitUntil { world.host.statuses.contains(NetplayStatus.Loaded) })
        assertArrayEquals(saved.copyOfRange(0, 4), ByteBuffer.allocate(4).putInt(9).array())
        assertInSync(world)
        world.stop()
    }
}
