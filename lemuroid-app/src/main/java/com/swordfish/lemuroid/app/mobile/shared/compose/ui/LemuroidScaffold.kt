package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.window.core.layout.WindowSizeClass
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.FocusRestore
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.restoreFocusOnEnter

@Composable
fun LemuroidScaffold(
    modifier: Modifier = Modifier,
    navController: NavController,
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior = defaultScrollBehavior(),
    loading: Boolean = false,
    autoFocusContent: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val backStackEntry = navController.currentBackStackEntryAsState().value
    val canNavigateBack = backStackEntry != null && navController.previousBackStackEntry != null

    LemuroidScaffold(
        modifier = modifier,
        title = title,
        scrollBehavior = scrollBehavior,
        loading = loading,
        autoFocusContent = autoFocusContent,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            }
        },
        actions = actions,
        content = content,
    )
}

@Composable
fun LemuroidScaffold(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior = defaultScrollBehavior(),
    loading: Boolean = false,
    autoFocusContent: Boolean = true,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val contentFocus = remember { FocusRequester() }
    Scaffold(
        modifier = modifier
            .focusProperties {
                onEnter = { if (autoFocusContent) contentFocus.requestFocus() }
            }
            .focusGroup()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = title,
                modifier =
                    Modifier
                        .focusProperties {
                            onEnter = {
                                val blackList = setOf(FocusDirection.Left, FocusDirection.Right)
                                if (requestedFocusDirection in blackList) {
                                    cancelFocusChange()
                                }
                            }
                        }
                        .onFocusChanged { focusState ->
                            if (focusState.hasFocus) scrollBehavior.state.heightOffset = 0f
                        }
                        .focusGroup(),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    Box(Modifier.focusProperties { down = contentFocus }) { navigationIcon() }
                },
                actions = {
                    Row(Modifier.focusProperties { down = contentFocus }, content = actions)
                },
            )
        },
        content = { padding ->
            FocusRestore {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .restoreFocusOnEnter()
                            .focusRequester(contentFocus)
                            .focusGroup(),
                ) {
                    content(padding)
                    LemuroidOperationProgressIndicator(
                        visible = loading,
                        modifier =
                            Modifier.padding(
                                top =
                                    maxOf(
                                        padding.calculateTopPadding(),
                                        WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
                                    ),
                            ),
                    )
                }
            }
        },
    )
}

@Composable
private fun defaultScrollBehavior(): TopAppBarScrollBehavior {
    val usePinnedBar =
        currentWindowAdaptiveInfo()
            .windowSizeClass
            .isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)

    return if (usePinnedBar) {
        TopAppBarDefaults.pinnedScrollBehavior()
    } else {
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    }
}
