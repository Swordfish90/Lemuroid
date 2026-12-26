package com.swordfish.lemuroid.netplay.sync

import com.swordfish.lemuroid.netplay.protocol.NetplayMessage
import com.swordfish.lemuroid.netplay.protocol.SyncReason
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class StateTransferTest {
    private fun sample(size: Int): ByteArray {
        val random = Random(7)
        return ByteArray(size) { if (it % 5 == 0) random.nextInt().toByte() else 0 }
    }

    private fun assemble(messages: List<NetplayMessage>): StateTransfer.Assembler {
        val assembler = StateTransfer.Assembler()
        assertTrue(assembler.begin(messages[0] as NetplayMessage.StateBegin))
        messages.drop(1).forEach { assembler.chunk(it as NetplayMessage.StateChunk) }
        return assembler
    }

    @Test
    fun roundTripsAStateInManyChunks() {
        val raw = sample(300_000)
        val messages = StateTransfer.toMessages(3, SyncReason.START, raw)
        assertTrue(messages.size > 2)
        val assembler = assemble(messages)
        assertTrue(assembler.isComplete)
        assertArrayEquals(raw, assembler.result())
    }

    @Test
    fun roundTripsAnEmptyState() {
        val assembler = assemble(StateTransfer.toMessages(1, SyncReason.LOAD, ByteArray(0)))
        assertArrayEquals(ByteArray(0), assembler.result())
    }

    @Test
    fun missingChunkIsNotComplete() {
        val messages = StateTransfer.toMessages(1, SyncReason.START, sample(100_000))
        val assembler = assemble(messages.filterIndexed { index, _ -> index != 2 })
        assertFalse(assembler.isComplete)
        assertNull(assembler.result())
    }

    @Test
    fun corruptedChunkIsRejected() {
        val messages = StateTransfer.toMessages(1, SyncReason.START, sample(100_000)).toMutableList()
        val chunk = messages[1] as NetplayMessage.StateChunk
        val damaged = chunk.data.copyOf().also { it[it.size / 2] = (it[it.size / 2] + 1).toByte() }
        messages[1] = NetplayMessage.StateChunk(chunk.transferId, chunk.offset, damaged)
        assertNull(assemble(messages).result())
    }

    @Test
    fun wrongCrcIsRejected() {
        val messages = StateTransfer.toMessages(1, SyncReason.START, sample(50_000)).toMutableList()
        val begin = messages[0] as NetplayMessage.StateBegin
        messages[0] = begin.copy(rawCrc = begin.rawCrc + 1)
        assertNull(assemble(messages).result())
    }

    @Test
    fun lyingAboutTheRawSizeIsRejected() {
        val messages = StateTransfer.toMessages(1, SyncReason.START, sample(50_000)).toMutableList()
        val begin = messages[0] as NetplayMessage.StateBegin
        messages[0] = begin.copy(rawSize = begin.rawSize - 10)
        assertNull(assemble(messages).result())
    }

    @Test
    fun absurdSizesAreRefused() {
        val assembler = StateTransfer.Assembler()
        val huge = NetplayMessage.StateBegin(1, SyncReason.START, Int.MAX_VALUE, 10, 0)
        assertFalse(assembler.begin(huge))
    }

    @Test
    fun outOfOrderChunksAreIgnored() {
        val messages = StateTransfer.toMessages(1, SyncReason.START, sample(100_000))
        val assembler = StateTransfer.Assembler()
        assembler.begin(messages[0] as NetplayMessage.StateBegin)
        assembler.chunk(messages[2] as NetplayMessage.StateChunk)
        assertFalse(assembler.isComplete)
        assertNull(assembler.result())
    }
}
