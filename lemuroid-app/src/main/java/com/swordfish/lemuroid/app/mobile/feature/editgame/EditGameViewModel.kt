package com.swordfish.lemuroid.app.mobile.feature.editgame

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.paging.map
import com.swordfish.lemuroid.common.paging.buildFlowPaging
import com.swordfish.lemuroid.lib.library.LemuroidLibrary
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.metadata.libretrodb.LibretroDBMetadataProvider
import com.swordfish.lemuroid.metadata.libretrodb.db.entity.LibretroRom
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.Serializable
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class, SavedStateHandleSaveableApi::class)
class EditGameViewModel(
    savedState: SavedStateHandle,
    private val game: Game,
    private val library: LemuroidLibrary,
    private val provider: LibretroDBMetadataProvider,
) : ViewModel() {
    data class UiState(
        val choosingGame: Boolean = false,
        val confirmingDiscard: Boolean = false,
        val busy: Boolean = false,
        val shouldDismiss: Boolean = false,
    ) : Serializable

    private val mutableState =
        savedState.getMutableStateFlow("state", UiState()).apply {
            value = value.copy(busy = false, shouldDismiss = false)
        }
    val state = mutableState.asStateFlow()
    val title by savedState.saveable(saver = TextFieldState.Saver) {
        TextFieldState(game.title)
    }
    val developer by savedState.saveable(saver = TextFieldState.Saver) {
        TextFieldState(game.developer.orEmpty())
    }

    var coverFrontUrl by savedState.saveable { mutableStateOf(game.coverFrontUrl) }

    var pickedImage by savedState.saveable { mutableStateOf<String?>(null) }

    val gameWithArtwork: Game
        get() = game.copy(coverFrontUrl = pickedImage ?: coverFrontUrl)

    val hasUnsavedChanges: Boolean
        get() {
            return sequenceOf(
                title.text.toString() != game.title,
                developer.text.toString() != game.developer.orEmpty(),
                coverFrontUrl != game.coverFrontUrl,
                pickedImage != null,
            ).any { it }
        }

    val query by savedState.saveable(saver = TextFieldState.Saver) { TextFieldState() }

    val candidates =
        snapshotFlow { query.text.toString() }
            .debounce(250.milliseconds)
            .flatMapLatest { query ->
                buildFlowPaging(30, viewModelScope) {
                    provider.searchGames(game.systemId, query)
                }
            }.map { page -> page.map(::toGame) }

    private fun toGame(rom: LibretroRom): Game {
        val metadata = provider.convertToGameMetadata(rom)
        return game.copy(
            id = rom.id,
            title = metadata.name.orEmpty(),
            developer = metadata.developer,
            coverFrontUrl = metadata.thumbnail,
        )
    }

    fun pickImage(uri: String) {
        pickedImage = uri
    }

    fun showDatabase(show: Boolean) {
        mutableState.update { it.copy(choosingGame = show) }
    }

    fun requestDismiss() {
        if (state.value.busy || state.value.shouldDismiss) return
        if (hasUnsavedChanges) {
            mutableState.update { it.copy(confirmingDiscard = true) }
        } else {
            mutableState.update { it.copy(shouldDismiss = true) }
        }
    }

    fun keepEditing() {
        mutableState.update { it.copy(confirmingDiscard = false) }
    }

    fun discardChanges() {
        if (state.value.busy || state.value.shouldDismiss) return
        keepEditing()
        mutableState.update { it.copy(shouldDismiss = true) }
    }

    fun chooseGame(game: Game) {
        title.setTextAndPlaceCursorAtEnd(game.title)
        developer.setTextAndPlaceCursorAtEnd(game.developer.orEmpty())
        coverFrontUrl = game.coverFrontUrl
        pickedImage = null
        showDatabase(false)
    }

    fun restoreDefaults() {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                chooseGame(library.resolveDefaultGame(game))
            } catch (exception: Exception) {
                Timber.e(exception, "Could not restore game defaults")
            } finally {
                mutableState.update { it.copy(busy = false) }
            }
        }
    }

    fun save() {
        val current = state.value
        if (current.busy || current.shouldDismiss || title.text.isBlank()) return
        val updatedGame =
            game.copy(
                title = title.text.toString(),
                developer = developer.text.toString(),
                coverFrontUrl = coverFrontUrl,
            )
        val image = pickedImage?.toUri()
        mutableState.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                library.updateGamePresentation(game, updatedGame, image)
                mutableState.update { it.copy(shouldDismiss = true) }
            } catch (exception: Exception) {
                Timber.e(exception, "Could not save game")
            } finally {
                mutableState.update { it.copy(busy = false) }
            }
        }
    }

    class Factory(
        private val savedState: SavedStateHandle,
        private val game: Game,
        private val library: LemuroidLibrary,
        private val provider: LibretroDBMetadataProvider,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            EditGameViewModel(savedState, game, library, provider) as T
    }
}
