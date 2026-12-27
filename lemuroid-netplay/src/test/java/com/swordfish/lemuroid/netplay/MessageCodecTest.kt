package com.swordfish.lemuroid.netplay

import com.swordfish.lemuroid.netplay.protocol.MessageCodec
import com.swordfish.lemuroid.netplay.protocol.MismatchReason
import com.swordfish.lemuroid.netplay.protocol.NetplayMessage
import com.swordfish.lemuroid.netplay.protocol.PROTOCOL_VERSION
import com.swordfish.lemuroid.netplay.protocol.PeerRole
import com.swordfish.lemuroid.netplay.protocol.PlayerInput
import com.swordfish.lemuroid.netplay.protocol.ProtocolException
import com.swordfish.lemuroid.netplay.protocol.SyncReason
import com.swordfish.lemuroid.netplay.rom.GameFingerprint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class MessageCodecTest {
    private val fingerprint = GameFingerprint("snes", 1_048_576L, "ab".repeat(32))

    private fun encode(message: NetplayMessage): ByteArray {
        val out = ByteArrayOutputStream()
        MessageCodec.write(out, message)
        return out.toByteArray()
    }

    private fun roundTrip(message: NetplayMessage): NetplayMessage? {
        return MessageCodec.read(ByteArrayInputStream(encode(message)))
    }

    private fun frame(vararg body: Int): ByteArray {
        val bytes = ByteArrayOutputStream()
        bytes.write(byteArrayOf(0, 0, 0, body.size.toByte()))
        body.forEach { bytes.write(it) }
        return bytes.toByteArray()
    }

    /** Checks the bytes are rejected, and (optionally) for the expected reason, not by accident. */
    private fun expectProtocolError(
        bytes: ByteArray,
        reason: String? = null,
    ) {
        try {
            MessageCodec.read(ByteArrayInputStream(bytes))
            fail("Expected a ProtocolException")
        } catch (e: ProtocolException) {
            if (reason != null) {
                assertTrue("Unexpected error: ${e.message}", e.message.orEmpty().contains(reason))
            }
        }
    }

    @Test
    fun everyMessageSurvivesARoundTrip() {
        val messages =
            listOf(
                NetplayMessage.Hello(PROTOCOL_VERSION, "Diego", PeerRole.HOST),
                NetplayMessage.Hello(7, "", PeerRole.GUEST),
                NetplayMessage.GameInfo(fingerprint),
                NetplayMessage.Ready,
                NetplayMessage.Mismatch(MismatchReason.PROTOCOL_VERSION),
                NetplayMessage.Mismatch(MismatchReason.SYSTEM),
                NetplayMessage.Mismatch(MismatchReason.ROM_CONTENT),
                NetplayMessage.Ping(42, Long.MAX_VALUE),
                NetplayMessage.Pong(-1, Long.MIN_VALUE),
                NetplayMessage.Bye,
                NetplayMessage.StartGame,
                NetplayMessage.FrameInput(3, 1200, PlayerInput(0xFFFF, 127, -127, 5, -5, 100, -100)),
                NetplayMessage.FrameInput(Int.MAX_VALUE, Int.MAX_VALUE, PlayerInput.NEUTRAL),
                NetplayMessage.StateBegin(9, SyncReason.START, 500_000, 120_000, -123456),
                NetplayMessage.StateBegin(10, SyncReason.LOAD, 0, 0, 0),
                NetplayMessage.StateChunk(9, 8192, ByteArray(8192) { it.toByte() }),
                NetplayMessage.StateChunk(9, 0, ByteArray(0)),
                NetplayMessage.StateAck(9, true),
                NetplayMessage.StateAck(9, false),
                NetplayMessage.StateApply(9, 3),
                NetplayMessage.Checksum(2, 600, Int.MIN_VALUE),
                NetplayMessage.SyncRequest(SyncReason.DESYNC),
            )

        messages.forEach { assertEquals(it, roundTrip(it)) }
    }

    @Test
    fun everySyncReasonSurvivesARoundTrip() {
        SyncReason.values().forEach {
            assertEquals(NetplayMessage.SyncRequest(it), roundTrip(NetplayMessage.SyncRequest(it)))
        }
    }

    @Test
    fun frameInputKeepsEveryField() {
        val input =
            PlayerInput(
                keys = 0x8421,
                dpadX = -1,
                dpadY = 1,
                leftX = -127,
                leftY = 127,
                rightX = 64,
                rightY = -64,
            )
        val decoded = roundTrip(NetplayMessage.FrameInput(5, 77, input)) as NetplayMessage.FrameInput
        assertEquals(5, decoded.epoch)
        assertEquals(77, decoded.frame)
        assertEquals(input, decoded.input)
    }

    @Test
    fun frameInputsAreSmall() {
        // One of these is sent every frame by each phone: they must stay tiny.
        assertEquals(4 + 1 + 4 + 4 + 2 + 6, encode(NetplayMessage.FrameInput(0, 0, PlayerInput.NEUTRAL)).size)
    }

    @Test
    fun stateChunksBiggerThanTheLimitCannotBeWritten() {
        val tooBig = NetplayMessage.StateChunk(1, 0, ByteArray(MessageCodec.STATE_CHUNK_BYTES + 1))
        try {
            encode(tooBig)
            fail("Expected an IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message.orEmpty().contains("too big"))
        }
    }

    @Test
    fun aStateChunkAlwaysFitsInAFrame() {
        val biggest = NetplayMessage.StateChunk(1, 0, ByteArray(MessageCodec.STATE_CHUNK_BYTES))
        assertTrue(encode(biggest).size - 4 <= MessageCodec.MAX_FRAME_BYTES)
    }

    @Test
    fun stateChunkWithAnInflatedLengthIsRejected() {
        // type, transferId, offset, declared size 0xFFFF but nothing after it
        expectProtocolError(frame(11, 0, 0, 0, 1, 0, 0, 0, 0, 0xFF, 0xFF), "State chunk too big")
    }

    @Test
    fun unknownSyncReasonsAreRejected() {
        expectProtocolError(frame(15, 99), "Unknown sync reason")
    }

    @Test
    fun unicodeNamesSurviveARoundTrip() {
        val message = NetplayMessage.Hello(PROTOCOL_VERSION, "Peña ñandú 🎮", PeerRole.GUEST)
        assertEquals(message, roundTrip(message))
    }

    @Test
    fun longNamesAreTruncated() {
        val message = NetplayMessage.Hello(PROTOCOL_VERSION, "a".repeat(100), PeerRole.HOST)
        val decoded = roundTrip(message) as NetplayMessage.Hello
        assertEquals(MessageCodec.MAX_NAME_CHARS, decoded.playerName.length)
    }

    @Test
    fun cleanEndOfStreamReturnsNull() {
        assertNull(MessageCodec.read(ByteArrayInputStream(ByteArray(0))))
    }

    @Test
    fun messagesCanBeReadBackToBack() {
        val out = ByteArrayOutputStream()
        MessageCodec.write(out, NetplayMessage.Ready)
        MessageCodec.write(out, NetplayMessage.Ping(1, 2))
        MessageCodec.write(out, NetplayMessage.Bye)

        val input = ByteArrayInputStream(out.toByteArray())
        assertEquals(NetplayMessage.Ready, MessageCodec.read(input))
        assertEquals(NetplayMessage.Ping(1, 2), MessageCodec.read(input))
        assertEquals(NetplayMessage.Bye, MessageCodec.read(input))
        assertNull(MessageCodec.read(input))
    }

    @Test
    fun frameCutInTheMiddleIsAProtocolError() {
        val bytes = encode(NetplayMessage.Ping(1, 2))
        expectProtocolError(bytes.copyOf(bytes.size - 1), "middle of a message")
    }

    @Test
    fun lengthHeaderCutInTheMiddleIsAProtocolError() {
        expectProtocolError(byteArrayOf(0, 0), "middle of a message")
    }

    @Test
    fun oversizedFramesAreRejected() {
        expectProtocolError(byteArrayOf(0x7F, 0x7F, 0x7F, 0x7F), "Invalid frame length")
        expectProtocolError(byteArrayOf(0, 0, 0x40, 0x01), "Invalid frame length") // 16385 > MAX_FRAME_BYTES
    }

    @Test
    fun negativeLengthsAreRejected() {
        val allOnes = ByteArray(4) { 0xFF.toByte() }
        expectProtocolError(allOnes, "Invalid frame length")
    }

    @Test
    fun emptyFramesAreRejected() {
        expectProtocolError(byteArrayOf(0, 0, 0, 0), "Invalid frame length")
    }

    @Test
    fun unknownMessageTypesAreRejected() {
        expectProtocolError(frame(99), "Unknown message type")
    }

    @Test
    fun extraBytesAfterAMessageAreRejected() {
        expectProtocolError(frame(3, 0), "extra bytes") // READY with a stray payload byte
    }

    @Test
    fun unknownRolesAreRejected() {
        // HELLO: version (4 bytes), role = 9 (invalid), empty name (2 bytes).
        expectProtocolError(frame(1, 0, 0, 0, 1, 9, 0, 0), "Unknown role")
    }

    @Test
    fun unknownMismatchReasonsAreRejected() {
        expectProtocolError(frame(4, 77), "Unknown mismatch reason")
    }

    @Test
    fun payloadShorterThanExpectedIsRejected() {
        expectProtocolError(frame(5, 0, 0), "shorter than expected") // PING needs 12 bytes of payload
    }
}
