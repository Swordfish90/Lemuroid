package com.swordfish.lemuroid.lib.game.fileprocessor

import com.swordfish.lemuroid.lib.library.db.entity.DataFile
import com.swordfish.lemuroid.lib.library.db.entity.Game

object NoGameFileProcessor : GameFileProcessor {
    override fun process(game: Game, dataFiles: List<DataFile>): Pair<Game, List<DataFile>> = game to dataFiles
}
