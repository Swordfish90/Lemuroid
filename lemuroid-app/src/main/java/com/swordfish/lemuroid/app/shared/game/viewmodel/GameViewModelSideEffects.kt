package com.swordfish.lemuroid.app.shared.game.viewmodel

import com.swordfish.touchinput.radial.sensors.TiltConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class GameViewModelSideEffects(
    private val scope: CoroutineScope,
) {
    sealed interface UiEffect {
        data class ShowMenu(
            val currentTiltConfiguration: TiltConfiguration,
            val tiltConfigurations: List<TiltConfiguration>,
        ) : UiEffect

        data class ShowToast(
            val message: String,
        ) : UiEffect

        data object SuccessfulFinish : UiEffect

        data class FailureFinish(
            val message: String,
        ) : UiEffect

        data object LoadQuickSave : UiEffect

        data object SaveQuickSave : UiEffect

        data object ToggleFastForward : UiEffect
    }

    private val uiEffects = Channel<UiEffect>(Channel.BUFFERED)

    fun getUiEffects(): Flow<UiEffect> = uiEffects.receiveAsFlow()

    fun showToast(message: String) {
        scope.launch {
            uiEffects.send(UiEffect.ShowToast(message))
        }
    }

    fun showMenu(
        tilt: GameViewModelTilt,
        inputs: GameViewModelInput,
    ) {
        scope.launch {
            val currentTiltConfiguration = tilt.getTiltConfiguration().firstOrNull() ?: return@launch
            val tiltConfigurations = inputs.getAllTiltConfigurations()

            uiEffects.send(UiEffect.ShowMenu(currentTiltConfiguration, tiltConfigurations))
        }
    }

    fun loadQuickSave() {
        scope.launch {
            uiEffects.send(UiEffect.LoadQuickSave)
        }
    }

    fun requestSuccessfulFinish() {
        scope.launch {
            uiEffects.send(UiEffect.SuccessfulFinish)
        }
    }

    fun requestFailureFinish(message: String) {
        scope.launch {
            uiEffects.send(UiEffect.FailureFinish(message))
        }
    }

    fun saveQuickSave() {
        scope.launch {
            uiEffects.send(UiEffect.SaveQuickSave)
        }
    }

    fun toggleFastForward() {
        scope.launch {
            uiEffects.send(UiEffect.ToggleFastForward)
        }
    }
}
