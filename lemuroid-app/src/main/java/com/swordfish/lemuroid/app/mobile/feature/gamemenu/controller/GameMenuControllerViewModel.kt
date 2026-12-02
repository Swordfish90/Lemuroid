package com.swordfish.lemuroid.app.mobile.feature.gamemenu.controller

import android.view.InputDevice
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.app.shared.input.BindingScope
import com.swordfish.lemuroid.app.shared.input.InputDeviceManager
import com.swordfish.lemuroid.app.shared.input.InputKey
import com.swordfish.lemuroid.app.shared.input.RetroKey
import com.swordfish.lemuroid.app.shared.input.SystemButton
import com.swordfish.lemuroid.app.shared.input.SystemButtonLayouts
import com.swordfish.lemuroid.lib.library.GameSystem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Backs the in-game "Controller buttons" page: per-system (or per-game) mapping of the console's
 * buttons to the player's controller.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameMenuControllerViewModel(
    private val inputDeviceManager: InputDeviceManager,
    val system: GameSystem,
    gameId: Int,
) : ViewModel() {
    class Factory(
        private val inputDeviceManager: InputDeviceManager,
        private val system: GameSystem,
        private val gameId: Int,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameMenuControllerViewModel(inputDeviceManager, system, gameId) as T
        }
    }

    /** A console button and the controller input currently driving it (null when unmapped). */
    data class ButtonRow(val button: SystemButton, val mappedTo: InputKey?)

    data class State(
        val gameOnly: Boolean = false,
        val scope: BindingScope,
        val hasOwnMapping: Boolean = false,
        val devices: Map<InputDevice, List<ButtonRow>> = emptyMap(),
    )

    val systemScope = BindingScope.System(system.id.dbname)
    val gameScope = BindingScope.Game(system.id.dbname, gameId)

    private val buttons = SystemButtonLayouts.forSystem(system.id)
    private val gameOnly = MutableStateFlow(false)

    init {
        // Start on "this game only" if the game already has its own mapping.
        viewModelScope.launch {
            val overrides = inputDeviceManager.getScopeOverridesObservable(gameScope).first()
            gameOnly.value = overrides.values.any { it }
        }
    }

    val uiState =
        gameOnly
            .flatMapLatest { onlyThisGame ->
                val scope = if (onlyThisGame) gameScope else systemScope
                combine(
                    inputDeviceManager.getEnabledInputsObservable(),
                    inputDeviceManager.getInputBindingsObservable(scope),
                    inputDeviceManager.getScopeOverridesObservable(scope),
                ) { devices, bindings, overrides ->
                    State(
                        gameOnly = onlyThisGame,
                        scope = scope,
                        hasOwnMapping = overrides.values.any { it },
                        devices = devices.associateWith { device -> buildRows(bindings(device)) },
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, State(scope = systemScope))

    fun setGameOnly(onlyThisGame: Boolean) {
        gameOnly.value = onlyThisGame
    }

    /** Clears the mapping for the scope being edited, so it falls back to the broader one. */
    fun resetCurrentScope() {
        viewModelScope.launch {
            inputDeviceManager.resetBindings(uiState.value.scope)
        }
    }

    private fun buildRows(bindings: Map<InputKey, RetroKey>): List<ButtonRow> {
        return buttons.map { button ->
            val input = bindings.entries.firstOrNull { it.value == button.target }?.key
            ButtonRow(button, input)
        }
    }
}
