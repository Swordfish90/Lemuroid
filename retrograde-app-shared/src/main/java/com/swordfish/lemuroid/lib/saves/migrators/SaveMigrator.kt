package com.swordfish.lemuroid.lib.saves.migrators.single

import com.swordfish.lemuroid.lib.library.CoreID
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.storage.DirectoriesManager

interface SaveMigrator {
    suspend fun loadPreviousSaveForGame(
        game: Game,
        directoriesManager: DirectoriesManager,
    ): ByteArray?
}

fun SystemCoreConfig.getSavesMigrator(): SaveMigrator? =
    when (this.coreID) {
        CoreID.MELONDS -> MelonDsSaveMigrator
        else -> null
    }
