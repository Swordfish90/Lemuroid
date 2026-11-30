package com.swordfish.lemuroid.lib.storage.local

import android.content.Context
import android.os.Environment
import com.swordfish.lemuroid.lib.library.db.entity.DataFile
import com.swordfish.lemuroid.lib.library.db.entity.Game
import timber.log.Timber
import java.io.File

object GameCacheUtils {
    fun getDataFileForGame(
        folderName: String,
        context: Context,
        game: Game,
        dataFile: DataFile,
    ): File {
        val cacheDirs = getCacheDirsForGame(folderName, game, context)
        return cacheDirs.firstNotNullOfOrNull { dir ->
            File(dir, dataFile.fileName).takeIf { it.isFile && it.length() > 0L }
        } ?: cacheDirs.first() .let { File(it, dataFile.fileName) }
    }

    fun getCacheFileForGame(
        folderName: String,
        context: Context,
        game: Game,
    ): File {
        val cacheDirs = getCacheDirsForGame(folderName, game, context)
        return cacheDirs.firstNotNullOfOrNull { dir ->
            File(dir, game.fileName).takeIf { it.isFile && it.length() > 0L }
        } ?: File(cacheDirs.first(), game.fileName)
    }

    private fun getCacheDirsForGame(
        folderName: String,
        game: Game,
        context: Context,
    ): List<File> {
        val gamesCachePath = buildPath(folderName, game.systemId)
        val internalCacheDir = File(context.cacheDir, gamesCachePath)

        // SAF ROMs that require a filesystem path (such as ARMSX2) must be staged.
        // Prefer an app-private cache directory on removable storage so large ISOs
        // do not consume the phone's internal storage a second time.
        val externalCacheDirs = context.externalCacheDirs
            .filterNotNull()
            .map { File(it, gamesCachePath) }
            .filter { candidate ->
                runCatching { (candidate.isDirectory || candidate.mkdirs()) && candidate.isDirectory }.getOrDefault(false)
            }

        val removableCacheDir = externalCacheDirs
            .filter { runCatching { Environment.isExternalStorageRemovable(it) }.getOrDefault(false) }
            .maxByOrNull { it.usableSpace }

        val selected = removableCacheDir
            ?: externalCacheDirs.maxByOrNull { it.usableSpace }
            ?: internalCacheDir.also { it.mkdirs() }

        val ordered = (listOf(selected) + externalCacheDirs + internalCacheDir)
            .distinctBy { it.absolutePath }
        Timber.i(
            "ROM cache locations: %s",
            ordered.joinToString { "${it.absolutePath} (free=${it.usableSpace})" },
        )
        return ordered
    }

    private fun buildPath(vararg chunks: String): String {
        return chunks.joinToString(separator = File.separator)
    }
}
