package com.swordfish.lemuroid.netplay

import com.swordfish.lemuroid.netplay.protocol.PeerRole
import com.swordfish.lemuroid.netplay.protocol.PlayerInput
import com.swordfish.lemuroid.netplay.rom.GameFingerprint
import com.swordfish.lemuroid.netplay.session.LinkEnd
import com.swordfish.lemuroid.netplay.session.NetplaySession
import com.swordfish.lemuroid.netplay.session.ResilientLink
import com.swordfish.lemuroid.netplay.sync.EmulatorAccess
import com.swordfish.lemuroid.netplay.sync.NetplayGameController
import com.swordfish.lemuroid.netplay.sync.NetplayStatus
import com.swordfish.lemuroid.netplay.transport.Connection
import com.swordfish.lemuroid.netplay.transport.ConnectionProvider
import com.swordfish.lemuroid.netplay.transport.TcpClientProvider
import com.swordfish.lemuroid.netplay.transport.TcpHostProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ServerSocket
import java.nio.ByteBuffer
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

class ResilientLinkTest {
    private val game = GameFingerprint("snes", 1_048_576L, "cd".repeat(32))
    private val timing =
        NetplaySession.Timing(
            handshakeTimeoutMs = 1_000,
            pingIntervalMs = 50,
            peerSilenceTimeoutMs = 600,
        )

    private class Emu(var hash: Int) : EmulatorAccess {
        @Volatile var frames = 0
        private val keys = IntArray(2)

        override fun serialize(): ByteArray = ByteBuffer.allocate(8).putInt(frames).putInt(hash).array()

        override fun unserialize(state: ByteArray): Boolean {
            val b = ByteBuffer.wrap(state)
            frames = b.int
            hash = b.int
            return true
        }

        override fun applyInput(
            port: Int,
            input: PlayerInput,
        ) {
            keys[port] = input.keys
        }

        override fun clearInputs() {
            keys.fill(0)
        }

        fun run() {
            frames++
            hash = (hash * 31 + keys[0]) * 31 + keys[1] + frames
        }
    }

    private class RecordingProvider(private val inner: ConnectionProvider, private val sink: (Connection) -> Unit) :
        ConnectionProvider {
        override fun open(): Connection = inner.open().also(sink)

        override fun close() = inner.close()
    }

    private inner class Phone(val isHost: Boolean, port: Int, maxOfflineMs: Long = 20_000) {
        val emu = Emu(if (isHost) 1 else 2)
        val statuses = CopyOnWriteArrayList<NetplayStatus>()
        val controller = NetplayGameController(isHost, emu, null, checkIntervalFrames = 50) { statuses += it }

        @Volatile var connection: Connection? = null

        @Volatile var ended: LinkEnd? = null

        @Volatile var running = true
        val link =
            ResilientLink(
                role = if (isHost) PeerRole.HOST else PeerRole.GUEST,
                playerName = if (isHost) "H" else "G",
                game = game,
                controller = controller,
                providerFactory = {
                    val inner =
                        if (isHost) {
                            TcpHostProvider(
                                port,
                            ).also { it.bind() }
                        } else {
                            TcpClientProvider("127.0.0.1", port)
                        }
                    RecordingProvider(inner) { connection = it }
                },
                timing = timing,
                attemptTimeoutMs = 3_000,
                retryDelayMs = 50,
                maxOfflineMs = maxOfflineMs,
                onEnded = { ended = it },
            )

        init {
            thread(isDaemon = true) {
                var n = 0
                while (running) {
                    if (controller.beforeFrame()) {
                        emu.run()
                        n++
                        controller.setLocalInput(PlayerInput(keys = (n / 6) % 5 + if (isHost) 0 else 8))
                        Thread.sleep(1)
                    }
                }
            }
        }

        fun stop() {
            running = false
            link.close()
        }
    }

    private fun freePort() = ServerSocket(0).use { it.localPort }

    private fun waitUntil(
        timeoutMs: Long = 15_000,
        condition: () -> Boolean,
    ): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (condition()) return true
            Thread.sleep(10)
        }
        return condition()
    }

    private fun inSync(
        a: Phone,
        b: Phone,
    ) = waitUntil { a.emu.frames == b.emu.frames && a.emu.hash == b.emu.hash }

    @Test
    fun playsTogetherOverARealSocket() {
        val port = freePort()
        val host = Phone(true, port)
        val guest = Phone(false, port)
        host.link.start()
        guest.link.start()
        assertTrue(waitUntil { host.emu.frames > 150 && guest.emu.frames > 150 })
        assertTrue(inSync(host, guest))
        host.stop()
        guest.stop()
    }

    @Test
    fun guestStartedFirstKeepsTryingUntilTheHostAppears() {
        val port = freePort()
        val host = Phone(true, port)
        val guest = Phone(false, port)
        guest.link.start()
        Thread.sleep(400)
        assertEquals(0, guest.emu.frames)
        host.link.start()
        assertTrue(waitUntil { host.emu.frames > 100 && guest.emu.frames > 100 })
        assertTrue(inSync(host, guest))
        host.stop()
        guest.stop()
    }

    @Test
    fun reconnectsByItselfAfterTheConnectionBreaks() {
        val port = freePort()
        val host = Phone(true, port)
        val guest = Phone(false, port)
        host.link.start()
        guest.link.start()
        assertTrue(waitUntil { host.emu.frames > 100 && guest.emu.frames > 100 })

        // Several breaks in a row, like a bad Wi-Fi.
        repeat(2) {
            val before = host.emu.frames
            host.connection?.close()
            assertTrue(waitUntil { host.statuses.contains(NetplayStatus.Reconnecting) })
            assertTrue(waitUntil { host.emu.frames > before + 150 && guest.emu.frames > before + 150 })
            assertTrue(inSync(host, guest))
        }
        assertEquals(null, host.ended)
        assertEquals(null, guest.ended)
        host.stop()
        guest.stop()
    }

    @Test
    fun leavingOnPurposeEndsTheOtherSide() {
        val port = freePort()
        val host = Phone(true, port)
        val guest = Phone(false, port)
        host.link.start()
        guest.link.start()
        assertTrue(waitUntil { host.emu.frames > 50 && guest.emu.frames > 50 })
        guest.stop()
        assertTrue(waitUntil { host.ended == LinkEnd.PEER_LEFT })
        assertEquals(
            LinkEnd.LOCAL,
            guest.ended ?: run {
                waitUntil { guest.ended != null }
                guest.ended
            },
        )
        host.stop()
    }

    @Test
    fun givesUpWhenTheOtherPhoneNeverComesBack() {
        val port = freePort()
        val guest = Phone(false, port, maxOfflineMs = 800)
        guest.link.start()
        assertTrue(waitUntil { guest.ended == LinkEnd.GAVE_UP })
        guest.stop()
    }
}
