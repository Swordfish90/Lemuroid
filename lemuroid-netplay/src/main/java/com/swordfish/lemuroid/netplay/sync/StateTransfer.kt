package com.swordfish.lemuroid.netplay.sync

import com.swordfish.lemuroid.netplay.protocol.MessageCodec
import com.swordfish.lemuroid.netplay.protocol.NetplayMessage
import com.swordfish.lemuroid.netplay.protocol.SyncReason
import java.io.ByteArrayOutputStream
import java.util.zip.CRC32
import java.util.zip.DataFormatException
import java.util.zip.Deflater
import java.util.zip.Inflater

/** Helpers to move a whole emulator state from one phone to the other, in small checked pieces. */
object StateTransfer {
    /** Largest raw state accepted. Far above what any supported console produces. */
    const val MAX_RAW_BYTES = 32 * 1024 * 1024

    fun crc(data: ByteArray): Int = CRC32().also { it.update(data) }.value.toInt()

    fun compress(raw: ByteArray): ByteArray {
        val deflater = Deflater(Deflater.BEST_SPEED)
        try {
            deflater.setInput(raw)
            deflater.finish()
            val out = ByteArrayOutputStream(raw.size / 2 + 64)
            val buffer = ByteArray(16 * 1024)
            while (!deflater.finished()) {
                out.write(buffer, 0, deflater.deflate(buffer))
            }
            return out.toByteArray()
        } finally {
            deflater.end()
        }
    }

    /** Returns null if [compressed] isn't a valid stream of exactly [rawSize] bytes. */
    fun decompress(
        compressed: ByteArray,
        rawSize: Int,
    ): ByteArray? {
        if (rawSize < 0 || rawSize > MAX_RAW_BYTES) return null
        val inflater = Inflater()
        try {
            inflater.setInput(compressed)
            val out = ByteArray(rawSize)
            var filled = 0
            while (filled < rawSize) {
                val n = inflater.inflate(out, filled, rawSize - filled)
                if (n == 0 && (inflater.finished() || inflater.needsInput() || inflater.needsDictionary())) return null
                filled += n
            }
            // Anything left over means the stream is longer than announced.
            val probe = ByteArray(1)
            if (inflater.inflate(probe) != 0) return null
            return out
        } catch (e: DataFormatException) {
            return null
        } finally {
            inflater.end()
        }
    }

    /** Splits [raw] into the messages that carry it: one begin and as many chunks as needed. */
    fun toMessages(
        transferId: Int,
        reason: SyncReason,
        raw: ByteArray,
    ): List<NetplayMessage> {
        val compressed = compress(raw)
        val messages = ArrayList<NetplayMessage>()
        messages += NetplayMessage.StateBegin(transferId, reason, raw.size, compressed.size, crc(raw))
        var offset = 0
        while (offset < compressed.size) {
            val end = minOf(compressed.size, offset + MessageCodec.STATE_CHUNK_BYTES)
            messages += NetplayMessage.StateChunk(transferId, offset, compressed.copyOfRange(offset, end))
            offset = end
        }
        return messages
    }

    /** Rebuilds a state from the messages of one transfer. Not thread safe: use from one thread. */
    class Assembler {
        private var begin: NetplayMessage.StateBegin? = null
        private var buffer = ByteArray(0)
        private var received = 0

        val transferId: Int? get() = begin?.transferId

        fun reset() {
            begin = null
            buffer = ByteArray(0)
            received = 0
        }

        /** Returns false if the announced sizes are unacceptable. */
        fun begin(message: NetplayMessage.StateBegin): Boolean {
            reset()
            if (message.rawSize < 0 || message.rawSize > MAX_RAW_BYTES) return false
            if (message.compressedSize < 0 || message.compressedSize > MAX_RAW_BYTES) return false
            begin = message
            buffer = ByteArray(message.compressedSize)
            return true
        }

        /** Chunks must arrive in order (the transport is ordered); anything else is ignored. */
        fun chunk(message: NetplayMessage.StateChunk) {
            val current = begin ?: return
            if (message.transferId != current.transferId) return
            if (message.offset != received) return
            if (received + message.data.size > buffer.size) return
            System.arraycopy(message.data, 0, buffer, received, message.data.size)
            received += message.data.size
        }

        val isComplete: Boolean get() = begin != null && received == buffer.size

        /** The verified raw state, or null if it's incomplete or damaged. */
        fun result(): ByteArray? {
            val current = begin ?: return null
            if (!isComplete) return null
            val raw = decompress(buffer, current.rawSize) ?: return null
            return if (crc(raw) == current.rawCrc) raw else null
        }
    }
}
