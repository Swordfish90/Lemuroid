package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuite
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteColors
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.layout.onSizeChanged

// This is requested because the NavigationSuiteScaffold doesn't allow to see the NavigationBar/Rail to activate focus on
// the selected destination. We should replace it with the default component when the bug is fixed.
@Composable
fun LemuroidNavigationSuiteScaffold(
    navigationSuiteType: NavigationSuiteType,
    selectedItemFocus: FocusRequester,
    navigationSuiteColors: NavigationSuiteColors,
    modifier: Modifier = Modifier,
    navigationItems: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    var navigationHeight by remember { mutableIntStateOf(0) }
    Surface(
        modifier = modifier,
        color = NavigationSuiteScaffoldDefaults.containerColor,
        contentColor = NavigationSuiteScaffoldDefaults.contentColor,
    ) {
        NavigationSuiteScaffoldLayout(
            navigationSuiteType = navigationSuiteType,
            navigationSuite = {
                NavigationSuite(
                    navigationSuiteType = navigationSuiteType,
                    modifier = Modifier
                        .onSizeChanged { navigationHeight = it.height }
                        .focusProperties { onEnter = { selectedItemFocus.requestFocus() } }
                        .focusGroup(),
                    colors = navigationSuiteColors,
                    verticalArrangement = Arrangement.Center,
                    content = navigationItems,
                )
            },
        ) {
            val navigationInsets = if (navigationSuiteType == NavigationSuiteType.NavigationBar) {
                WindowInsets(bottom = navigationHeight)
            } else {
                NavigationRailDefaults.windowInsets.only(WindowInsetsSides.Start)
            }
            Box(Modifier.consumeWindowInsets(navigationInsets)) { content() }
        }
    }
}
