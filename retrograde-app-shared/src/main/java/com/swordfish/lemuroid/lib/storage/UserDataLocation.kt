package com.swordfish.lemuroid.lib.storage

import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import timber.log.Timber
import java.io.File
import java.io.IOException

/**
 * Where game saves, save states and their previews live.
 *
 * With "All files access" granted and a portable SD card mounted, they go in a plain folder on the
 * card ([CARD_FOLDER_NAME]). That folder is not encrypted, survives the loss of an adopted card's
 * key, can be read on a PC, and can be synced to the cloud by another app. Otherwise they stay in
 * the app's own external files directory, as in upstream Lemuroid.
 *
 * The first time the card folder is used, existing saves are copied into it. The old copies are
 * left in place as a fallback.
 */
class UserDataLocation(private val appContext: Context) {
    fun directory(name: String): File {
        val root = cardRoot()?.takeIf { prepareCardRoot(it) } ?: legacyRoot()
        return File(root, name).apply { mkdirs() }
    }

    private fun legacyRoot(): File = appContext.getExternalFilesDir(null) ?: appContext.filesDir

    private fun cardRoot(): File? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        if (!Environment.isExternalStorageManager()) return null

        val storageManager = appContext.getSystemService(StorageManager::class.java) ?: return null
        val cardDirectory =
            storageManager.storageVolumes
                // Not the primary volume: on a split card that is the encrypted part, which also
                // reports itself as removable.
                .firstOrNull {
                    it.isRemovable && !it.isPrimary && it.state == Environment.MEDIA_MOUNTED && it.directory != null
                }
                ?.directory
                ?: return null
        return File(cardDirectory, CARD_FOLDER_NAME)
    }

    /** Creates the card folder and copies existing saves into it once. False if it is unusable. */
    private fun prepareCardRoot(root: File): Boolean {
        if (!root.isDirectory && !root.mkdirs()) {
            Timber.w("Cannot create $root, keeping saves in the app folder")
            return false
        }
        if (!root.canWrite()) {
            Timber.w("Cannot write to $root, keeping saves in the app folder")
            return false
        }

        val marker = File(root, MIGRATION_MARKER)
        if (marker.exists()) return true

        return try {
            ALL_DIRECTORIES.forEach { name -> copyMissing(File(legacyRoot(), name), File(root, name)) }
            marker.writeText("Saves copied from ${legacyRoot()}\n")
            Timber.i("Copied existing saves to $root")
            true
        } catch (e: IOException) {
            Timber.e(e, "Copying saves to $root failed, keeping saves in the app folder")
            false
        }
    }

    /** Copies files from [from] that [to] does not already have; never overwrites newer saves. */
    private fun copyMissing(
        from: File,
        to: File,
    ) {
        if (!from.isDirectory) return
        from.walkTopDown()
            .filter { it.isFile }
            .forEach { source ->
                val target = File(to, source.relativeTo(from).path)
                if (!target.exists()) {
                    source.copyTo(target)
                    target.setLastModified(source.lastModified())
                }
            }
    }

    companion object {
        const val SAVES = "saves"
        const val STATES = "states"
        const val STATE_PREVIEWS = "state-previews"
        private val ALL_DIRECTORIES = listOf(SAVES, STATES, STATE_PREVIEWS)

        /** Folder at the root of the SD card; point a cloud sync app at it. */
        const val CARD_FOLDER_NAME = "Lemuroid Saves"
        private const val MIGRATION_MARKER = ".copied-from-app-folder"
    }
}
