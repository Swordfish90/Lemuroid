package com.swordfish.lemuroid.netplay.transport

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * A [Connection] on top of a message based channel (a WebSocket through the relay server): the bytes written are
 * sent as binary messages when flushed, the messages received are joined back into a byte stream.
 */
class RelayConnection(
    override val description: String,
    private val sendMessage: (ByteArray) -> Boolean,
    private val onClose: () -> Unit,
) : Connection {
    private val inbox = LinkedBlockingQueue<ByteArray>()

    @Volatile
    private var closed = false

    /** Called by the channel for every binary message received. */
    fun deliver(bytes: ByteArray) {
        if (!closed) inbox.add(bytes)
    }

    /** Called by the channel when the other end (or the channel itself) is gone. Pending data is still readable. */
    fun remoteClosed() {
        if (!closed) inbox.add(END)
    }

    override val input: InputStream =
        object : InputStream() {
            private var current = ByteArray(0)
            private var position = 0
            private var ended = false

            private fun fill(): Boolean {
                while (position >= current.size) {
                    if (ended) return false
                    val next =
                        try {
                            inbox.poll(POLL_MS, TimeUnit.MILLISECONDS)
                        } catch (e: InterruptedException) {
                            throw IOException("Interrupted", e)
                        }
                    if (next == null) {
                        if (closed) throw IOException("Closed")
                        continue
                    }
                    if (next === END) {
                        ended = true
                        return false
                    }
                    current = next
                    position = 0
                }
                return true
            }

            override fun read(): Int {
                if (!fill()) return -1
                return current[position++].toInt() and 0xff
            }

            override fun read(
                b: ByteArray,
                off: Int,
                len: Int,
            ): Int {
                if (len == 0) return 0
                if (!fill()) return -1
                val n = minOf(len, current.size - position)
                System.arraycopy(current, position, b, off, n)
                position += n
                return n
            }
        }

    override val output: OutputStream =
        object : OutputStream() {
            private val buffer = java.io.ByteArrayOutputStream()

            override fun write(b: Int) {
                check()
                buffer.write(b)
            }

            override fun write(
                b: ByteArray,
                off: Int,
                len: Int,
            ) {
                check()
                buffer.write(b, off, len)
            }

            override fun flush() {
                check()
                if (buffer.size() == 0) return
                val bytes = buffer.toByteArray()
                buffer.reset()
                if (!sendMessage(bytes)) throw IOException("Connection lost")
            }

            private fun check() {
                if (closed) throw IOException("Closed")
            }
        }

    override fun close() {
        if (closed) return
        closed = true
        onClose()
    }

    private companion object {
        val END = ByteArray(0)
        const val POLL_MS = 200L
    }
}
