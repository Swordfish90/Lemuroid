package com.swordfish.lemuroid.lib.storage.scanner

import com.swordfish.lemuroid.lib.library.SystemID
import java.io.InputStream
import java.util.Locale

/** Reads SYSTEM.CNF from the ISO 9660 root directory of a PlayStation disc. */
internal object PlayStationDiscScanner {
    private const val SECTOR_SIZE = 2048
    private const val RAW_SECTOR_SIZE = 2352
    private const val MAX_DIRECTORY_SIZE = 2 * 1024 * 1024
    private const val MAX_CONFIG_SIZE = 64 * 1024
    private const val MAX_OFFSET = 64L * 1024 * 1024
    private val bootEntry = Regex("(?im)^\\s*(BOOT2?)\\s*=\\s*cdrom\\d*:\\\\\\s*([^;\\r\\n\\s]+)")
    private val serial = Regex("([A-Z]{4})[_-]?(\\d{3})\\.?(\\d{2})", RegexOption.IGNORE_CASE)

    fun extractInfo(header: ByteArray, stream: InputStream): SerialScanner.DiskInfo? {
        val layout = when {
            header.matchesAt(0x8001, "CD001") -> Layout(SECTOR_SIZE, 0)
            header.matchesAt(0x9319, "CD001") -> Layout(RAW_SECTOR_SIZE, 24)
            else -> return null
        }
        val pvd = 16 * layout.sectorSize + layout.dataOffset
        val rootOffset = header.uint32(pvd + 158) * SECTOR_SIZE
        val rootSize = header.uint32(pvd + 166)
        if (rootOffset < 0 || rootSize !in 1..MAX_DIRECTORY_SIZE.toLong()) return null

        val reader = SectorReader(stream, layout)
        val directory = reader.read(rootOffset, rootSize.toInt()) ?: return null
        var offset = 0
        while (offset < directory.size) {
            val length = directory[offset].toInt() and 0xff
            if (length == 0) {
                offset = ((offset / SECTOR_SIZE) + 1) * SECTOR_SIZE
                continue
            }
            if (length < 34 || offset + length > directory.size) return null
            val nameLength = directory[offset + 32].toInt() and 0xff
            if (33 + nameLength > length) return null
            val name = String(directory, offset + 33, nameLength, Charsets.US_ASCII)
            if (name.substringBefore(';').equals("SYSTEM.CNF", ignoreCase = true)) {
                val fileOffset = directory.uint32(offset + 2) * SECTOR_SIZE
                val fileSize = directory.uint32(offset + 10)
                if (fileSize !in 1..MAX_CONFIG_SIZE.toLong()) return null
                val config = reader.read(fileOffset, fileSize.toInt()) ?: return null
                return parseConfig(String(config, Charsets.US_ASCII))
            }
            offset += length
        }
        return null
    }

    private fun parseConfig(config: String): SerialScanner.DiskInfo? {
        val match = bootEntry.find(config) ?: return null
        val system = if (match.groupValues[1].equals("BOOT2", ignoreCase = true)) SystemID.PS2 else SystemID.PSX
        val executable = match.groupValues[2].uppercase(Locale.US)
        val serialMatch = serial.find(executable)
        val gameSerial = serialMatch?.let { "${it.groupValues[1]}-${it.groupValues[2]}${it.groupValues[3]}" }
        return SerialScanner.DiskInfo(gameSerial, system)
    }

    private data class Layout(val sectorSize: Int, val dataOffset: Int)

    private class SectorReader(private val stream: InputStream, private val layout: Layout) {
        private var position = 0L

        fun read(logicalOffset: Long, size: Int): ByteArray? {
            if (logicalOffset < 0 || size < 0 || logicalOffset + size > MAX_OFFSET) return null
            val result = ByteArray(size)
            var copied = 0
            while (copied < size) {
                val offset = logicalOffset + copied
                val sectorOffset = (offset % SECTOR_SIZE).toInt()
                val physical = (offset / SECTOR_SIZE) * layout.sectorSize + layout.dataOffset + sectorOffset
                if (physical < position || !skipTo(physical)) return null
                val count = minOf(size - copied, SECTOR_SIZE - sectorOffset)
                var read = 0
                while (read < count) {
                    val n = stream.read(result, copied + read, count - read)
                    if (n <= 0) return null
                    read += n
                    position += n
                }
                copied += count
            }
            return result
        }

        private fun skipTo(target: Long): Boolean {
            while (position < target) {
                val skipped = stream.skip(target - position)
                if (skipped > 0) {
                    position += skipped
                } else {
                    if (stream.read() < 0) return false
                    position++
                }
            }
            return true
        }
    }

    private fun ByteArray.matchesAt(offset: Int, text: String): Boolean =
        offset >= 0 && offset + text.length <= size &&
            text.toByteArray(Charsets.US_ASCII).indices.all { this[offset + it] == text[it].code.toByte() }

    private fun ByteArray.uint32(offset: Int): Long {
        if (offset < 0 || offset + 4 > size) return -1
        return (0..3).fold(0L) { result, i -> result or ((this[offset + i].toLong() and 0xff) shl (8 * i)) }
    }
}
