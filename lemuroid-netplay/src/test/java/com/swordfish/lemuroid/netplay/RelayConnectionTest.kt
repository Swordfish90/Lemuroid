package com.swordfish.lemuroid.netplay

import com.swordfish.lemuroid.netplay.transport.RelayConnection
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.concurrent.thread

class RelayConnectionTest {
    private fun connection(sent: MutableList<ByteArray> = mutableListOf()) =
        RelayConnection("test", {
            sent.add(it)
            true
        }, {})

    @Test
    fun joinsMessagesIntoAStream() {
        val c = connection()
        c.deliver(byteArrayOf(1, 2, 3))
        c.deliver(byteArrayOf(4, 5))
        val out = ByteArray(5)
        var read = 0
        while (read < 5) read += c.input.read(out, read, 5 - read)
        assertArrayEquals(byteArrayOf(1, 2, 3, 4, 5), out)
    }

    @Test
    fun readByteByByteAcrossMessages() {
        val c = connection()
        c.deliver(byteArrayOf(-1))
        c.deliver(byteArrayOf(7))
        assertEquals(255, c.input.read())
        assertEquals(7, c.input.read())
    }

    @Test
    fun blocksUntilDataArrives() {
        val c = connection()
        thread {
            Thread.sleep(100)
            c.deliver(byteArrayOf(42))
        }
        assertEquals(42, c.input.read())
    }

    @Test
    fun remoteCloseGivesEndOfStreamAfterPendingData() {
        val c = connection()
        c.deliver(byteArrayOf(9))
        c.remoteClosed()
        assertEquals(9, c.input.read())
        assertEquals(-1, c.input.read())
        assertEquals(-1, c.input.read())
    }

    @Test
    fun flushSendsOneMessageWithEverythingWritten() {
        val sent = mutableListOf<ByteArray>()
        val c = connection(sent)
        c.output.write(byteArrayOf(1, 2))
        c.output.write(3)
        assertTrue(sent.isEmpty())
        c.output.flush()
        c.output.flush()
        assertEquals(1, sent.size)
        assertArrayEquals(byteArrayOf(1, 2, 3), sent[0])
    }

    @Test(expected = IOException::class)
    fun flushFailsWhenTheChannelRefuses() {
        val c = RelayConnection("x", { false }, {})
        c.output.write(1)
        c.output.flush()
    }

    @Test(expected = IOException::class)
    fun writingAfterCloseFails() {
        val c = connection()
        c.close()
        c.output.write(1)
    }

    @Test
    fun closeNotifiesOnce() {
        var closes = 0
        val c = RelayConnection("x", { true }, { closes++ })
        c.close()
        c.close()
        assertEquals(1, closes)
    }

    @Test(expected = IOException::class)
    fun readingAfterLocalCloseFails() {
        val c = connection()
        thread {
            Thread.sleep(50)
            c.close()
        }
        c.input.read()
    }
}
