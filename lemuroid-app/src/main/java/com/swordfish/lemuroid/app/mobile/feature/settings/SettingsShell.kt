package com.swordfish.lemuroid.app.mobile.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.home.ConsoleColors
import com.swordfish.lemuroid.app.mobile.feature.home.RequestInitialFocus
import com.swordfish.lemuroid.app.mobile.feature.home.gamepadButtons
import com.swordfish.lemuroid.app.mobile.feature.main.MainRoute

/** The sections in the settings side list, each backed by an existing settings screen. */
enum class SettingsSection(
    val route: MainRoute,
    @StringRes val labelId: Int,
) {
    GENERAL(MainRoute.SETTINGS, R.string.settings_section_general),
    CONTROLLERS(MainRoute.SETTINGS_INPUT_DEVICES, R.string.home_button_controllers),
    CORES(MainRoute.SETTINGS_CORES_SELECTION, R.string.settings_section_cores),
    BIOS(MainRoute.SETTINGS_BIOS, R.string.settings_section_bios),
    ADVANCED(MainRoute.SETTINGS_ADVANCED, R.string.settings_section_advanced),
    SAVE_SYNC(MainRoute.SETTINGS_SAVE_SYNC, R.string.settings_title_save_sync),
    ;

    companion object {
        fun forRoute(route: MainRoute): SettingsSection = values().firstOrNull { it.route == route } ?: GENERAL
    }
}

/** Colours that make the stock settings rows match the console screens. */
private val CONSOLE_SETTINGS_COLORS =
    darkColorScheme(
        primary = ConsoleColors.ACCENT,
        onPrimary = Color.Black,
        secondary = ConsoleColors.ACCENT,
        background = ConsoleColors.BACKGROUND,
        surface = ConsoleColors.BACKGROUND,
        surfaceVariant = ConsoleColors.CARD_BACKGROUND,
        surfaceContainer = ConsoleColors.CARD_BACKGROUND,
        surfaceContainerHigh = ConsoleColors.CARD_BACKGROUND,
        surfaceContainerHighest = ConsoleColors.CARD_BACKGROUND,
        onSurface = Color.White,
        onSurfaceVariant = ConsoleColors.SECONDARY_TEXT,
        outline = ConsoleColors.DIVIDER,
        outlineVariant = ConsoleColors.DIVIDER,
    )

/**
 * Console-style settings frame: a header, the section list on the left, the selected section's
 * options on the right, and controller hints along the bottom.
 */
@Composable
fun SettingsShell(
    current: SettingsSection,
    sections: List<SettingsSection>,
    onSelect: (SettingsSection) -> Unit,
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = CONSOLE_SETTINGS_COLORS, typography = MaterialTheme.typography) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(ConsoleColors.BACKGROUND)
                    .systemBarsPadding(),
        ) {
            Header()
            HorizontalLine()
            Row(modifier = Modifier.weight(1f)) {
                SectionList(current, sections, onSelect)
                Box(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .padding(vertical = 16.dp)
                            .width(1.dp)
                            .background(ConsoleColors.DIVIDER),
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 16.dp)) {
                    content()
                }
            }
            HorizontalLine()
            Hints()
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.padding(start = 40.dp, top = 18.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        Text(
            text = stringResource(R.string.title_settings),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun HorizontalLine() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(ConsoleColors.DIVIDER),
    )
}

@Composable
private fun SectionList(
    current: SettingsSection,
    sections: List<SettingsSection>,
    onSelect: (SettingsSection) -> Unit,
) {
    val currentFocus = remember { FocusRequester() }
    RequestInitialFocus(key = current, target = currentFocus)

    Column(
        modifier =
            Modifier
                .width(260.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        sections.forEach { section ->
            SectionItem(
                label = stringResource(section.labelId),
                isSelected = section == current,
                modifier = if (section == current) Modifier.focusRequester(currentFocus) else Modifier,
                onClick = { if (section != current) onSelect(section) },
            )
        }
    }
}

@Composable
private fun SectionItem(
    label: String,
    isSelected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(6.dp)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .border(3.dp, if (isFocused) ConsoleColors.ACCENT else Color.Transparent, shape)
                .onFocusChanged { isFocused = it.isFocused }
                .gamepadButtons(onConfirm = onClick, onOptions = null)
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .padding(start = 6.dp)
                    .width(4.dp)
                    .height(28.dp)
                    .background(if (isSelected) ConsoleColors.ACCENT else Color.Transparent),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (isSelected) ConsoleColors.ACCENT else Color.White,
        )
    }
}

@Composable
private fun Hints() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Hint("B", stringResource(R.string.library_hint_back))
        Hint("A", stringResource(R.string.settings_hint_ok))
    }
}

@Composable
private fun Hint(
    button: String,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(22.dp).background(Color.White, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = button, style = MaterialTheme.typography.labelSmall, color = ConsoleColors.BACKGROUND)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}
