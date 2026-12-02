package com.swordfish.lemuroid.app.mobile.feature.gamemenu.controller

import android.content.Intent
import android.view.InputDevice
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.alorma.compose.settings.storage.memory.rememberMemoryIntSettingState
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.input.InGameGamePadBindingActivity
import com.swordfish.lemuroid.app.shared.input.BindingScope
import com.swordfish.lemuroid.app.shared.input.InputBindingUpdater
import com.swordfish.lemuroid.app.shared.input.StickTargets
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidCardSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsList
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsPage

/**
 * In-game "Controller buttons" page: maps the current console's buttons to the player's
 * controller, for every game on this system or only for the current game.
 */
@Composable
fun GameMenuControllerScreen(viewModel: GameMenuControllerViewModel) {
    val state = viewModel.uiState.collectAsState().value
    val systemName = stringResource(viewModel.system.shortTitleResId)

    LemuroidSettingsPage(modifier = Modifier.fillMaxSize()) {
        ScopeCategory(state, systemName, viewModel::setGameOnly)

        if (state.devices.isEmpty()) {
            LemuroidCardSettingsGroup {
                Text(text = stringResource(R.string.game_menu_controller_no_device))
            }
        }

        state.devices.forEach { (device, rows) ->
            DeviceButtonsCategory(device, rows, state.scope)
        }

        ResetCategory(state, systemName, viewModel::resetCurrentScope)
    }
}

@Composable
private fun ScopeCategory(
    state: GameMenuControllerViewModel.State,
    systemName: String,
    onGameOnlyChanged: (Boolean) -> Unit,
) {
    val items =
        listOf(
            stringResource(R.string.game_menu_controller_all_system, systemName),
            stringResource(R.string.game_menu_controller_only_game),
        )
    val selection = rememberMemoryIntSettingState(0)
    LaunchedEffect(state.gameOnly) {
        selection.value = if (state.gameOnly) 1 else 0
    }
    LemuroidCardSettingsGroup {
        LemuroidSettingsList(
            title = { Text(text = stringResource(R.string.game_menu_controller_apply_to)) },
            items = items,
            state = selection,
            onItemSelected = { index, _ -> onGameOnlyChanged(index == 1) },
        )
    }
}

@Composable
private fun DeviceButtonsCategory(
    device: InputDevice,
    rows: List<GameMenuControllerViewModel.ButtonRow>,
    scope: BindingScope,
) {
    val context = LocalContext.current
    val unmapped = stringResource(R.string.game_menu_controller_unmapped)
    val rightStick = stringResource(R.string.game_menu_controller_right_stick)

    LemuroidCardSettingsGroup(title = { Text(text = device.name) }) {
        rows.forEach { row ->
            LemuroidSettingsMenuLink(
                title = { Text(text = row.button.label) },
                subtitle = {
                    // Unmapped C-buttons still follow the controller's right stick.
                    val fallback = if (StickTargets.isStickTarget(row.button.target.keyCode)) rightStick else unmapped
                    Text(text = row.mappedTo?.displayName() ?: fallback)
                },
                onClick = {
                    val intent =
                        Intent(context, InGameGamePadBindingActivity::class.java).apply {
                            putExtra(InputBindingUpdater.REQUEST_DEVICE, device)
                            putExtra(InputBindingUpdater.REQUEST_RETRO_KEY, row.button.target.keyCode)
                            putExtra(InputBindingUpdater.REQUEST_SCOPE, scope)
                            putExtra(InputBindingUpdater.REQUEST_LABEL, row.button.label)
                        }
                    context.startActivity(intent)
                },
            )
        }
    }
}

@Composable
private fun ResetCategory(
    state: GameMenuControllerViewModel.State,
    systemName: String,
    onReset: () -> Unit,
) {
    val subtitle =
        when {
            !state.hasOwnMapping -> stringResource(R.string.game_menu_controller_reset_nothing)
            state.gameOnly -> stringResource(R.string.game_menu_controller_reset_game, systemName)
            else -> stringResource(R.string.game_menu_controller_reset_system)
        }
    LemuroidCardSettingsGroup {
        LemuroidSettingsMenuLink(
            title = { Text(text = stringResource(R.string.game_menu_controller_reset)) },
            subtitle = { Text(text = subtitle) },
            enabled = state.hasOwnMapping,
            onClick = onReset,
        )
    }
}
