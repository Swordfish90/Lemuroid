package com.swordfish.lemuroid.lib.core.assetsmanager

import android.content.SharedPreferences
import com.swordfish.lemuroid.lib.core.CoreUpdater
import com.swordfish.lemuroid.lib.library.CoreID
import com.swordfish.lemuroid.lib.storage.DirectoriesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.core.content.edit

class DolphinAssetsManager : CoreID.AssetsManager {
    override suspend fun clearAssets(directoriesManager: DirectoriesManager) {
        getAssetsDirectory(directoriesManager).deleteRecursively()
    }

    override suspend fun retrieveAssetsIfNeeded(
        coreUpdaterApi: CoreUpdater.CoreManagerApi,
        directoriesManager: DirectoriesManager,
        sharedPreferences: SharedPreferences,
    ) = withContext(Dispatchers.IO) {
        val assetsDirectory = getAssetsDirectory(directoriesManager)
        val installedVersion = sharedPreferences.getString(DOLPHIN_ASSETS_VERSION_KEY, null)
        if (assetsDirectory.exists() && installedVersion == DOLPHIN_ASSETS_VERSION) return@withContext

        val systemDirectory = directoriesManager.getSystemDirectory()
        val canonicalSystemDirectory = systemDirectory.canonicalFile
        try {
            val response = coreUpdaterApi.downloadZip(DOLPHIN_ASSETS_URL)
            check(response.isSuccessful) { "Dolphin assets download failed: ${response.code()}" }

            assetsDirectory.deleteRecursively()
            response.body()?.use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val destination = File(systemDirectory, entry.name).canonicalFile
                    check(generateSequence(destination) { it.parentFile }.any { it == canonicalSystemDirectory }) {
                        "Invalid Dolphin asset path"
                    }
                    if (entry.isDirectory) {
                        destination.mkdirs()
                    } else {
                        destination.parentFile?.mkdirs()
                        destination.outputStream().use(zip::copyTo)
                    }
                }
            } ?: error("Dolphin assets download was empty")

            sharedPreferences
                .edit(commit = true) {
                    putString(DOLPHIN_ASSETS_VERSION_KEY, DOLPHIN_ASSETS_VERSION)
                }
        } catch (error: Throwable) {
            assetsDirectory.deleteRecursively()
            throw error
        }
    }

    private fun getAssetsDirectory(directoriesManager: DirectoriesManager) =
        File(directoriesManager.getSystemDirectory(), DOLPHIN_ASSETS_FOLDER_NAME)

    // TODO Replace this from the buildbot version to the our "cached" version tied to our tagged cores version
    companion object {
        private const val DOLPHIN_ASSETS_URL = "https://buildbot.libretro.com/assets/system/Dolphin.zip"
        private const val DOLPHIN_ASSETS_VERSION = "2026-07-29"
        private const val DOLPHIN_ASSETS_VERSION_KEY = "dolphin_assets_version_key"
        private const val DOLPHIN_ASSETS_FOLDER_NAME = "dolphin-emu"
    }
}
