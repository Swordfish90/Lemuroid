package com.swordfish.lemuroid.lib.storage

import android.content.Context
import java.io.File

class DirectoriesManager(private val appContext: Context) {
    private val userDataLocation = UserDataLocation(appContext)

    @Deprecated("Use the external states directory")
    fun getInternalStatesDirectory(): File =
        File(appContext.filesDir, "states").apply {
            mkdirs()
        }

    fun getCoresDirectory(): File =
        File(appContext.filesDir, "cores").apply {
            mkdirs()
        }

    fun getSystemDirectory(): File =
        File(appContext.filesDir, "system").apply {
            mkdirs()
        }

    fun getStatesDirectory(): File = userDataLocation.directory(UserDataLocation.STATES)

    fun getStatesPreviewDirectory(): File = userDataLocation.directory(UserDataLocation.STATE_PREVIEWS)

    fun getSavesDirectory(): File = userDataLocation.directory(UserDataLocation.SAVES)

    fun getInternalRomsDirectory(): File =
        File(appContext.getExternalFilesDir(null), "roms").apply {
            mkdirs()
        }
}
