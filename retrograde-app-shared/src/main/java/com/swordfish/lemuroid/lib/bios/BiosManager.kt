package com.swordfish.lemuroid.lib.bios

import com.swordfish.lemuroid.common.files.safeDelete
import com.swordfish.lemuroid.common.kotlin.associateByNotNull
import com.swordfish.lemuroid.common.kotlin.writeToFile
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.storage.DirectoriesManager
import com.swordfish.lemuroid.lib.storage.StorageFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.InputStream

class BiosManager(
    private val directoriesManager: DirectoriesManager,
) {

    fun getMissingBiosFiles(
        coreConfig: SystemCoreConfig,
        game: Game,
    ): List<String> {
        val regionalBiosFiles = coreConfig.regionalBIOSFiles

        val gameLabels =
            Regex("\\([A-Za-z]+\\)")
                .findAll(game.title)
                .map { it.value.drop(1).dropLast(1) }
                .filter { it.isNotBlank() }
                .toSet()

        Timber.d("Found game labels: $gameLabels")

        val requiredRegionalFiles =
            gameLabels
                .intersect(regionalBiosFiles.keys)
                .ifEmpty { regionalBiosFiles.keys }
                .mapNotNull { regionalBiosFiles[it] }

        Timber.d("Required regional files for game: $requiredRegionalFiles")

        val systemDirectory = directoriesManager.getSystemDirectory()
        val requiredFiles = coreConfig.requiredBIOS
            .filter { requirement -> requirement.alternatives.none { File(systemDirectory, it).isFile } }
            .flatMap { it.alternatives }

        return (requiredFiles + requiredRegionalFiles)
            .filter { !File(systemDirectory, it).isFile }
    }

    fun deleteBiosBefore(timestampMs: Long) {
        Timber.i("Pruning old bios files")
        SUPPORTED_BIOS
            .map { File(directoriesManager.getSystemDirectory(), it.libretroFileName) }
            .filter { it.lastModified() < normalizeTimestamp(timestampMs) }
            .forEach {
                Timber.d("Pruning old bios file: ${it.path}")
                it.safeDelete()
            }
    }

    @Deprecated("Use the suspend variant")
    fun getBiosInfo(): BiosInfo {
        val bios =
            SUPPORTED_BIOS
                .groupBy {
                    File(directoriesManager.getSystemDirectory(), it.libretroFileName).exists()
                }.withDefault { listOf() }

        return BiosInfo(bios.getValue(true), bios.getValue(false))
    }

    suspend fun getBiosInfoAsync(): BiosInfo =
        withContext(Dispatchers.IO) {
            getBiosInfo()
        }

    @Synchronized
    fun tryAddBiosAfter(
        storageFile: StorageFile,
        inputStream: InputStream,
        timestampMs: Long,
    ): Boolean {
        val bios = findBios(storageFile.crc, storageFile.name) ?: return false

        Timber.i("Importing bios file: $bios")

        val biosFile = File(directoriesManager.getSystemDirectory(), bios.libretroFileName)
        biosFile.parentFile?.mkdirs()
        inputStream.writeToFile(biosFile)
        biosFile.setLastModified(normalizeTimestamp(timestampMs))
        return true
    }

    private fun normalizeTimestamp(timestamp: Long) = (timestamp / 1000) * 1000

    data class BiosInfo(
        val detected: List<Bios>,
        val notDetected: List<Bios>,
    )

    companion object {
        private val SUPPORTED_BIOS =
            listOf(
                Bios(
                    "scph101.bin",
                    "6E3735FF4C7DC899EE98981385F6F3D0",
                    "PS One 4.5 NTSC-U/C",
                    SystemID.PSX,
                    "171BDCEC",
                ),
                Bios(
                    "scph7001.bin",
                    "1E68C231D0896B7EADCAD1D7D8E76129",
                    "PS Original 4.1 NTSC-U/C",
                    SystemID.PSX,
                    "502224B6",
                ),
                Bios(
                    "scph5501.bin",
                    "490F666E1AFB15B7362B406ED1CEA246",
                    "PS Original 3.0 NTSC-U/C",
                    SystemID.PSX,
                    "8D8CB7E4",
                ),
                Bios(
                    "scph1001.bin",
                    "924E392ED05558FFDB115408C263DCCF",
                    "PS Original 2.2 NTSC-U/C",
                    SystemID.PSX,
                    "37157331",
                ),
                Bios(
                    "pcsx2/bios/scph39001.bin",
                    "D5CE2C7D119F563CE04BC04DBC3A323E",
                    "PlayStation 2 SCPH-39001 (USA)",
                    SystemID.PS2,
                    "A19E0BF5",
                    "scph39001.bin",
                ),
                Bios(
                    "pcsx2/bios/SCPH30004R.bin",
                    "28922C703CC7D2CF856F177F2985B3A9",
                    "PlayStation 2 SCPH-30004R (Europe)",
                    SystemID.PS2,
                    "9386A740",
                    "SCPH30004R.bin",
                ),
                Bios(
                    "pcsx2/bios/ps2-0200j-20040614.bin",
                    "0EEE5D1C779AA50E94EDD168B4EBF42E",
                    "PlayStation 2 2.00 (Japan)",
                    SystemID.PS2,
                    "2F314730",
                    "ps2-0200j-20040614.bin",
                ),
                Bios(
                    "pcsx2/bios/ps2-0230a-20080220.bin",
                    "21038400DC633070A78AD53090C53017",
                    "PlayStation 2 2.30 (USA)",
                    SystemID.PS2,
                    "286897C2",
                    "ps2-0230a-20080220.bin",
                ),
                Bios(
                    "pcsx2/bios/ps2-0230e-20080220.bin",
                    "DC69F0643A3030AAA4797501B483D6C4",
                    "PlayStation 2 2.30 (Europe)",
                    SystemID.PS2,
                    "19EB1081",
                    "ps2-0230e-20080220.bin",
                ),
                Bios(
                    "pcsx2/bios/ps2-0230j-20080220.bin",
                    "80AC46FA7E77B8AB4366E86948E54F83",
                    "PlayStation 2 2.30 (Japan)",
                    SystemID.PS2,
                    "2912FAA5",
                    "ps2-0230j-20080220.bin",
                ),
                Bios(
                    "lynxboot.img",
                    "FCD403DB69F54290B51035D82F835E7B",
                    "Lynx Boot Image",
                    SystemID.LYNX,
                    "0D973C9D",
                ),
                Bios(
                    "bios_CD_E.bin",
                    "E66FA1DC5820D254611FDCDBA0662372",
                    "Sega CD E",
                    SystemID.SEGACD,
                    "529AC15A",
                ),
                Bios(
                    "bios_CD_J.bin",
                    "278A9397D192149E84E820AC621A8EDD",
                    "Sega CD J",
                    SystemID.SEGACD,
                    "9D2DA8F2",
                ),
                Bios(
                    "bios_CD_U.bin",
                    "2EFD74E3232FF260E371B99F84024F7F",
                    "Sega CD U",
                    SystemID.SEGACD,
                    "C6D10268",
                ),
                Bios(
                    "bios7.bin",
                    "DF692A80A5B1BC90728BC3DFC76CD948",
                    "Nintendo DS ARM7",
                    SystemID.NDS,
                    "1280F0D5",
                ),
                Bios(
                    "bios9.bin",
                    "A392174EB3E572FED6447E956BDE4B25",
                    "Nintendo DS ARM9",
                    SystemID.NDS,
                    "2AB23573",
                ),
                Bios(
                    "firmware.bin",
                    "E45033D9B0FA6B0DE071292BBA7C9D13",
                    "Nintendo DS Firmware",
                    SystemID.NDS,
                    "945F9DC9",
                    "nds_firmware.bin",
                ),
            )
        private val crcLookup = SUPPORTED_BIOS.associateByNotNull { it.externalCRC32 }
        private val nameLookup = SUPPORTED_BIOS.associateByNotNull { it.externalName }

        internal fun findBios(crc: String?, name: String): Bios? = crcLookup[crc] ?: nameLookup[name]
    }
}
