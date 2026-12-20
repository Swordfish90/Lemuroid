/*
 * FileKt.kt
 *
 * Copyright (C) 2017 Retrograde Project
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.swordfish.lemuroid.common.kotlin

import android.util.AtomicFile
import androidx.documentfile.provider.DocumentFile
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FilterOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.CRC32
import java.util.zip.CheckedInputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipInputStream

private const val CRC32_BYTE_ARRAY_SIZE = 16 * 1024
private const val GZIP_INPUT_STREAM_BUFFER_SIZE = 8 * 1024
private const val MAX_INITIAL_READ_SIZE = 128 * 1024 * 1024

fun InputStream.calculateCrc32(): String =
    this.use { fileStream ->
        val buffer = ByteArray(CRC32_BYTE_ARRAY_SIZE)
        return CheckedInputStream(fileStream, CRC32()).use { crcStream ->
            while (crcStream.read(buffer) != -1) {
                // Read file in completely
            }
            crcStream.checksum.value.toStringCRC32()
        }
    }

fun File.calculateMd5(): String {
    val bytes =
        MessageDigest
            .getInstance("MD5")
            .digest(this.readBytes())
    return bytes.toHexString()
}

fun File.calculateSha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().buffered().use { input ->
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

fun InputStream.writeToFile(file: File) {
    this.use { inputStream ->
        file.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
    }
}

fun ZipInputStream.extractEntryToFile(
    entryName: String,
    gameFile: File,
) {
    this.use { inputStream ->
        while (true) {
            val entry = inputStream.nextEntry
            if (entry.name == entryName) break
        }
        inputStream.writeToFile(gameFile)
    }
}

fun File.isZipped() = extension == "zip"

fun DocumentFile.isZipped() = type == "application/zip"

fun File.writeBytesAtomic(data: ByteArray) {
    val atomicFile = AtomicFile(this)
    val outputStream = atomicFile.startWrite()
    try {
        outputStream.write(data)
        atomicFile.finishWrite(outputStream)
    } catch (e: Throwable) {
        atomicFile.failWrite(outputStream)
        throw e
    }
}

fun File.readTextAtomic(): String {
    val atomicFile = AtomicFile(this)
    return atomicFile.openRead().bufferedReader().use { it.readText() }
}

fun File.writeTextAtomic(text: String) {
    writeBytesAtomic(text.toByteArray(Charsets.UTF_8))
}

fun File.writeBytesCompressedAtomic(array: ByteArray) {
    val atomicFile = AtomicFile(this)
    val output = atomicFile.startWrite()
    try {
        GZIPOutputStream(output.makeNonClosable(), GZIP_INPUT_STREAM_BUFFER_SIZE).use { gzip ->
            gzip.write(array)
        }
        atomicFile.finishWrite(output)
    } catch (e: Throwable) {
        atomicFile.failWrite(output)
        throw e
    }
}

fun File.readBytesUncompressedAtomic(): ByteArray =
    AtomicFile(this).openRead().use { input ->
        if (input.hasGzipHeader()) {
            val sizeHint = input.gzipUncompressedSize()
            input.channel.position(0)
            GZIPInputStream(input, GZIP_INPUT_STREAM_BUFFER_SIZE).use { gzip ->
                gzip.readBytesWithSizeHint(sizeHint)
            }
        } else {
            input.channel.position(0)
            input.readBytesWithSizeHint(input.channel.size())
        }
    }

private fun FileInputStream.hasGzipHeader(): Boolean = read() == 0x1f && read() == 0x8b

private fun InputStream.readBytesWithSizeHint(sizeHint: Long): ByteArray {
    val bytes = ByteArray(sizeHint.coerceAtMost(MAX_INITIAL_READ_SIZE.toLong()).toInt())
    var bytesRead = 0
    while (bytesRead < bytes.size) {
        val count = read(bytes, bytesRead, bytes.size - bytesRead)
        if (count == -1) return bytes.copyOf(bytesRead)
        if (count == 0) break
        bytesRead += count
    }

    val nextByte = read()
    if (nextByte == -1) {
        return if (bytesRead == bytes.size) bytes else bytes.copyOf(bytesRead)
    }

    val output = ByteArrayOutputStream()
    output.write(bytes, 0, bytesRead)
    output.write(nextByte)
    copyTo(output)
    return output.toByteArray()
}

private fun FileInputStream.gzipUncompressedSize(): Long {
    val fileSize = channel.size()
    if (fileSize < Int.SIZE_BYTES) throw IOException("Truncated gzip file")

    // The last four bytes store the final member's size as an unsigned little-endian integer.
    channel.position(fileSize - Int.SIZE_BYTES)
    val size = DataInputStream(this).readInt()
    return Integer.reverseBytes(size).toUInt().toLong()
}

private fun OutputStream.makeNonClosable(): OutputStream =
    object : FilterOutputStream(this) {
        override fun write(bytes: ByteArray, offset: Int, length: Int) = out.write(bytes, offset, length)

        override fun close() = flush()
    }
