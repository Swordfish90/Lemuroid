package com.swordfish.lemuroid.app.utils.android.settings

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.alorma.compose.settings.storage.base.SettingValueState
import com.alorma.compose.settings.ui.SettingsGroup
import com.alorma.compose.settings.ui.SettingsMenuLink
import com.alorma.compose.settings.ui.SettingsSlider
import com.alorma.compose.settings.ui.SettingsSwitch
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.saveFocus
import kotlin.math.roundToInt

@Composable
fun LemuroidSettingsPage(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .focusGroup()
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        content()
    }
}

@Composable
fun LemuroidSettingsSwitch(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    state: SettingValueState<Boolean>,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable () -> Unit,
    subtitle: @Composable (() -> Unit)? = null,
    onCheckedChange: (Boolean) -> Unit = {},
) {
    Box(modifier.saveFocus()) {
        SettingsSwitch(
            enabled = enabled,
            state = state.value,
            icon = icon,
            title = title,
            subtitle = subtitle,
            onCheckedChange = {
                state.value = it
                onCheckedChange(it)
            },
            colors = lemuroidSettingsColor(enabled),
        )
    }
}

@Composable
fun LemuroidSettingsMenuLink(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    title: @Composable () -> Unit,
    subtitle: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Box(modifier.saveFocus()) {
        SettingsMenuLink(
            enabled = enabled,
            icon = icon,
            title = title,
            subtitle = subtitle,
            action = action,
            onClick = onClick,
            colors = lemuroidSettingsColor(enabled),
        )
    }
}

@Composable
fun LemuroidSettingsGroup(
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    SettingsGroup(
        modifier = modifier,
        title = title,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.primary),
        content = content,
    )
}

@Composable
fun LemuroidSettingsSlider(
    modifier: Modifier = Modifier,
    state: SettingValueState<Int>,
    steps: Int,
    enabled: Boolean,
    valueRange: ClosedFloatingPointRange<Float>,
    title: @Composable () -> Unit,
    subtitle: @Composable () -> Unit = { },
) {
    val defaultColors = ListItemDefaults.colors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent)
    val disabledColors =
        ListItemDefaults.colors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = defaultColors.disabledHeadlineColor,
            leadingContentColor = defaultColors.disabledLeadingIconColor,
            trailingContentColor = defaultColors.disabledTrailingIconColor,
            supportingContentColor = defaultColors.supportingTextColor.copy(alpha = 0.3f),
        )

    Box(modifier.saveFocus()) {
        SettingsSlider(
            steps = steps,
            value = state.value.toFloat(),
            onValueChange = { state.value = it.roundToInt() },
            valueRange = valueRange,
            title = title,
            subtitle = subtitle,
            enabled = enabled,
            colors = if (enabled) defaultColors else disabledColors,
        )
    }
}

@Composable
private fun lemuroidSettingsColor(enabled: Boolean): ListItemColors {
    val defaultColors = ListItemDefaults.colors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent)

    if (enabled) {
        return defaultColors
    }

    return ListItemDefaults.colors(
        containerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        contentColor = defaultColors.disabledHeadlineColor,
        leadingContentColor = defaultColors.disabledLeadingIconColor,
        trailingContentColor = defaultColors.disabledTrailingIconColor,
        supportingContentColor = defaultColors.supportingTextColor.copy(alpha = 0.3f),
    )
}
