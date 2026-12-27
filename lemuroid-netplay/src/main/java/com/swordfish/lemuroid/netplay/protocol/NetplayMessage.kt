package com.swordfish.lemuroid.netplay.protocol

import com.swordfish.lemuroid.netplay.rom.GameFingerprint

/** Bumped whenever the wire format changes in an incompatible way. Checked in the first message of a session. */
const val PROTOCOL_VERSION = 1

enum class PeerRole(val wireId: Int) {
    HOST(0),
    GUEST(1),
    ;

    companion object {
        fun fromWireId(id: Int): PeerRole? = values().firstOrNull { it.wireId == id }
    }
}

enum class MismatchReason(val wireId: Int) {
    /** The two apps speak different versions of the protocol. */
    PROTOCOL_VERSION(0),

    /** The players picked games from different consoles. */
    SYSTEM(1),

    /** Same console, but the ROM files are not identical. */
    ROM_CONTENT(2),
    ;

    companion object {
        fun fromWireId(id: Int): MismatchReason? = values().firstOrNull { it.wireId == id }
    }
}

/** Why the two emulators are being brought to the exact same state. */
enum class SyncReason(val wireId: Int) {
    /** First synchronization, before the first frame. */
    START(0),

    /** The connection dropped and came back. */
    RECONNECT(1),

    /** The host loaded a saved game. */
    LOAD(2),

    /** The emulators drifted apart and were caught doing so. */
    DESYNC(3),
    ;

    companion object {
        fun fromWireId(id: Int): SyncReason? = values().firstOrNull { it.wireId == id }
    }
}

sealed class NetplayMessage {
    /** First message sent by both peers. */
    data class Hello(
        val protocolVersion: Int,
        val playerName: String,
        val role: PeerRole,
    ) : NetplayMessage()

    /** Sent right after [Hello], so the other side can verify both players will run the same game. */
    data class GameInfo(val fingerprint: GameFingerprint) : NetplayMessage()

    /** "I checked your game and it matches mine." The session is ready once both peers sent it. */
    data object Ready : NetplayMessage()

    /** "I checked your game/version and we can't play together." */
    data class Mismatch(val reason: MismatchReason) : NetplayMessage()

    data class Ping(val sequence: Int, val sentAtNanos: Long) : NetplayMessage()

    /** Echoes the content of the [Ping] it answers; only the sender of the ping interprets [sentAtNanos]. */
    data class Pong(val sequence: Int, val sentAtNanos: Long) : NetplayMessage()

    /** Graceful close, so the other side can tell it apart from a dropped connection. */
    data object Bye : NetplayMessage()

    // Messages below are only used while a game is running, or to start it.

    /** Host → guest, from the lobby: "open the game now, I'm doing the same". */
    data object StartGame : NetplayMessage()

    /**
     * The buttons the sender will have pressed at [frame] of the current [epoch]. Sent [LockstepEngine.inputDelay]
     * frames ahead, so the other side already has them when it gets there.
     */
    data class FrameInput(val epoch: Int, val frame: Int, val input: PlayerInput) : NetplayMessage()

    /** Host → guest: a full emulator state is coming in [StateChunk]s. [rawCrc] is the CRC32 of the uncompressed state. */
    data class StateBegin(
        val transferId: Int,
        val reason: SyncReason,
        val rawSize: Int,
        val compressedSize: Int,
        val rawCrc: Int,
    ) : NetplayMessage()

    class StateChunk(val transferId: Int, val offset: Int, val data: ByteArray) : NetplayMessage() {
        override fun equals(other: Any?): Boolean {
            return other is StateChunk &&
                other.transferId == transferId &&
                other.offset == offset &&
                other.data.contentEquals(data)
        }

        override fun hashCode(): Int = 31 * (31 * transferId + offset) + data.contentHashCode()

        override fun toString(): String = "StateChunk(transferId=$transferId, offset=$offset, size=${data.size})"
    }

    /** Guest → host: "I got the whole state, it's intact" ([ok]) or "it's broken, don't use it". */
    data class StateAck(val transferId: Int, val ok: Boolean) : NetplayMessage()

    /** Host → guest: "load that state now and start counting frames from zero". */
    data class StateApply(val transferId: Int, val inputDelay: Int) : NetplayMessage()

    /** CRC32 of the emulator state at [frame] of [epoch]. Both sides must agree, or they drifted apart. */
    data class Checksum(val epoch: Int, val frame: Int, val crc: Int) : NetplayMessage()

    /** Guest → host: "please send me your state" (the guest noticed the emulators differ, or just started). */
    data class SyncRequest(val reason: SyncReason) : NetplayMessage()
}
