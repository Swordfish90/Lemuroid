package com.swordfish.lemuroid.lib.game.fileprocessor

import com.swordfish.lemuroid.lib.game.GameLoaderError
import com.swordfish.lemuroid.lib.game.GameLoaderException
import com.swordfish.lemuroid.lib.library.db.entity.DataFile
import com.swordfish.lemuroid.lib.library.db.entity.Game

object ArmSX2GameFileProcessor : GameFileProcessor {

    override fun process(game: Game, dataFiles: List<DataFile>): Pair<Game, List<DataFile>> {
        if (!game.fileName.endsWith(".cue", ignoreCase = true)) return game to dataFiles

        val bin = dataFiles.singleOrNull { it.fileName.endsWith(".bin", ignoreCase = true) }
            ?: throw GameLoaderException(GameLoaderError.LoadGame)

        return game.copy(fileName = bin.fileName, fileUri = bin.fileUri) to (dataFiles - bin)
    }
}
