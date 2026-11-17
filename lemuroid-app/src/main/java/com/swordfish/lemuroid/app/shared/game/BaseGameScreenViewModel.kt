package com.swordfish.lemuroid.app.shared.game

import android.content.Context
import android.content.SharedPreferences
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.unit.Density
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.app.mobile.feature.game.GameService
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelInput
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelSaves
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelSideEffects
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelTilt
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelTouchControls
import com.swordfish.lemuroid.app.shared.input.InputDeviceManager
import com.swordfish.lemuroid.app.shared.rumble.RumbleManager
import com.swordfish.lemuroid.app.shared.settings.ControllerConfigsManager
import com.swordfish.lemuroid.app.shared.settings.HapticFeedbackMode
import com.swordfish.lemuroid.lib.controller.ControllerConfig
import com.swordfish.lemuroid.lib.core.CoreVariablesManager
import com.swordfish.lemuroid.lib.game.GameLoader
import com.swordfish.lemuroid.lib.game.GameLoaderError
import com.swordfish.lemuroid.lib.game.GameLoaderException
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.saves.SavesManager
import com.swordfish.lemuroid.lib.saves.StatesManager
import com.swordfish.lemuroid.lib.saves.StatesPreviewManager
import com.swordfish.libretrodroid.RetroException
import com.swordfish.libretrodroid.Variable
import com.swordfish.libretrodroid.session.LibretroDroidSession
import com.swordfish.touchinput.radial.sensors.TiltConfiguration
import com.swordfish.touchinput.radial.settings.TouchControllerSettingsManager
import gg.padkit.inputevents.InputEvent
import gg.padkit.inputstate.InputState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class BaseGameScreenViewModel(
    private val appContext: Context,
    game: Game,
    private val settingsManager: SettingsManager,
    inputDeviceManager: InputDeviceManager,
    controllerConfigsManager: ControllerConfigsManager,
    private val system: GameSystem,
    private val systemCoreConfig: SystemCoreConfig,
    // TODO This causes a rather large disk read violation that we should fix.
    sharedPreferences: SharedPreferences,
    savesManager: SavesManager,
    statesManager: StatesManager,
    statesPreviewManager: StatesPreviewManager,
    private val coreVariablesManager: CoreVariablesManager,
    private val rumbleManager: RumbleManager,
    gameLoader: GameLoader,
    requestLoadSave: Boolean,
) : ViewModel() {
    private val sideEffects = GameViewModelSideEffects(viewModelScope)
    internal val tilt = GameViewModelTilt(appContext, settingsManager)
    internal val inputs =
        GameViewModelInput(
            appContext,
            system,
            systemCoreConfig,
            inputDeviceManager,
            controllerConfigsManager,
            tilt,
            sideEffects,
            viewModelScope,
        )
    internal val touchControls =
        GameViewModelTouchControls(
            settingsManager,
            TouchControllerSettingsManager(sharedPreferences),
            inputs,
            tilt,
            sideEffects,
            viewModelScope,
        )
    private val saves =
        GameViewModelSaves(
            appContext,
            system,
            game,
            systemCoreConfig,
            settingsManager,
            savesManager,
            statesManager,
            statesPreviewManager,
            sideEffects,
        )

    data class GameState(
        val running: Boolean = false,
        val busy: Boolean = false,
        val exiting: Boolean = false,
    ) {
        val displayLoading: Boolean get() = !running || busy
        val displayOverlay: Boolean get() = !running
    }

    private val mutableState = MutableStateFlow(GameState())
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                startGame(gameLoader, game, requestLoadSave)
                observeSessionErrors()
            } catch (e: Exception) {
                reportStartupError(e)
            }
        }
    }

    private suspend fun startGame(gameLoader: GameLoader, game: Game, requestLoadSave: Boolean) {
        val gameLoaderEvents = gameLoader.load(
            appContext,
            game,
            requestLoadSave && settingsManager.autoSave(),
            systemCoreConfig,
            settingsManager.allowDirectGameLoad(),
        )

        val data = gameLoaderEvents
            .filterIsInstance<GameLoader.LoadingState.Ready>()
            .first()
            .gameData

        val config = GameSessionConfig.build(appContext, data, systemCoreConfig, settingsManager)

        LibretroDroidSession.create(config, data.saveRAMData, data.initialState)

        mutableState.update { it.copy(running = true) }
    }

    private suspend fun observeSessionErrors() {
        LibretroDroidSession.errors.collect {
            sideEffects.requestFailureFinish(
                GameMessages.gameErrorMessage(
                    appContext,
                    GameMessages.sessionError((it as? RetroException)?.errorCode ?: LibretroDroidSession.ERROR_GENERIC),
                ),
            )
        }
    }

    private fun reportStartupError(exception: Exception) {
        Timber.e(exception, "Could not start game")
        val error = when (exception) {
            is GameLoaderException -> exception.error
            is RetroException -> GameMessages.sessionError(exception.errorCode)
            else -> GameLoaderError.Generic
        }
        sideEffects.requestFailureFinish(GameMessages.gameErrorMessage(appContext, error))
    }

    override fun onCleared() {
        GameService.schedule {
            withContext(Dispatchers.Main) {
                LibretroDroidSession.detach()
                LibretroDroidSession.destroy()
            }
        }
        super.onCleared()
    }

    private fun withLoading(block: suspend () -> Unit) {
        val currentState = state.value
        if (!currentState.running || currentState.busy) return
        viewModelScope.launch {
            mutableState.update { currentState.copy(busy = true) }
            runCatching { block() }
            mutableState.update { currentState.copy(busy = false) }
        }
    }

    fun getSideEffects(): Flow<GameViewModelSideEffects.UiEffect> {
        return sideEffects.getUiEffects()
    }

    fun getTiltConfiguration(): Flow<TiltConfiguration> {
        return tilt.getTiltConfiguration()
    }

    fun getSimulatedTiltEvents(): Flow<InputState> {
        return tilt.getSimulatedTiltEvents()
    }

    fun getTouchControlsSettings(
        density: Density,
        insets: WindowInsets,
    ): Flow<TouchControllerSettingsManager.Settings?> {
        return touchControls.getTouchControlsSettings(density, insets)
    }

    fun getTouchHapticFeedbackMode(): Flow<HapticFeedbackMode> {
        return touchControls.getTouchHapticFeedbackMode()
    }

    val hasTouchScreen: Boolean get() = system.hasTouchScreen

    fun showEditControls(show: Boolean) {
        touchControls.showEditControls(show)
    }

    fun isEditControlShown(): Flow<Boolean> {
        return touchControls.isEditControlsShown()
    }

    fun updateTouchControllerSettings(touchControllerSettings: TouchControllerSettingsManager.Settings) {
        touchControls.updateTouchControllerSettings(touchControllerSettings)
    }

    fun resetTouchControls() {
        touchControls.resetTouchControls()
    }

    fun onScreenOrientationChanged(orientation: TouchControllerSettingsManager.Orientation) {
        touchControls.updateScreenOrientation(orientation)
    }

    fun isTouchControllerVisible(): Flow<Boolean> {
        return touchControls.isTouchControllerVisible()
    }

    fun getTouchControllerConfig(): Flow<ControllerConfig> {
        return touchControls.getTouchControllerConfig()
    }

    fun changeTiltConfiguration(tiltConfig: TiltConfiguration) {
        tilt.changeTiltConfiguration(tiltConfig)
    }

    fun isMenuPressed(): Flow<Boolean> {
        return touchControls.isMenuPressed()
    }

    fun saveSlot(index: Int) {
        withLoading {
            saves.saveSlot(index)
        }
    }

    fun loadSlot(index: Int) {
        withLoading {
            saves.loadSlot(index)
        }
    }

    fun saveQuickSave() {
        withLoading {
            saves.saveQuickSave()
        }
    }

    fun loadQuickSave() {
        withLoading {
            saves.loadQuickSave()
        }
    }

    fun reset() {
        withLoading {
            LibretroDroidSession.reset()
        }
    }

    fun toggleFastForward() {
        if (!state.value.running) return
        LibretroDroidSession.apply {
            frameSpeed = if (frameSpeed == 1) 2 else 1
        }
    }

    fun requestFinish() {
        val currentState = state.value
        if (!currentState.running) {
            sideEffects.requestSuccessfulFinish()
            return
        }
        if (currentState.busy) return
        mutableState.update { it.copy(busy = true, exiting = true) }
        GameService.schedule {
            runCatching {
                saves.writeSaveSnapshot(saves.captureSaveSnapshot())
            }
            sideEffects.requestSuccessfulFinish()
        }
    }

    fun requestBackgroundSave() {
        val currentState = state.value
        if (!currentState.running || currentState.busy) return
        GameService.schedule {
            saves.writeSaveSnapshot(saves.captureSaveSnapshot())
        }
    }

    fun handleVirtualInputEvent(events: List<InputEvent>) {
        touchControls.handleVirtualInputEvent(events)
    }

    internal suspend fun updateCoreVariables() {
        try {
            val options = coreVariablesManager.getOptionsForCore(system.id, systemCoreConfig)
            val variables = options
                .map { Variable(it.key, it.value) }
                .toTypedArray()
            LibretroDroidSession.updateVariables(*variables)
        } catch (e: Exception) {
            Timber.e(e, "Could not update core variables")
        }
    }

    internal suspend fun processRumbleEvents() {
        rumbleManager.collectAndProcessRumbleEvents(
            systemCoreConfig,
            LibretroDroidSession.rumbleEvents
        )
    }

    fun sendKeyEvent(
        keyCode: Int,
        event: KeyEvent,
    ): Boolean {
        return inputs.sendKeyEvent(keyCode, event)
    }

    fun sendMotionEvent(event: MotionEvent): Boolean {
        return inputs.sendMotionEvent(event)
    }
}
