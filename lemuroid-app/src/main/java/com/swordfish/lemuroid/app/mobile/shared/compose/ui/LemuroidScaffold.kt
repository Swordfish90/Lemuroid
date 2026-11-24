package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.window.core.layout.WindowSizeClass
import com.swordfish.lemuroid.R

@Composable
fun LemuroidScaffold(
    modifier: Modifier = Modifier,
    navController: NavController,
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior = defaultScrollBehavior(),
    loading: Boolean = false,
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
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = title,
                modifier =
                    Modifier.onFocusChanged { focusState ->
                        if (focusState.hasFocus) scrollBehavior.state.heightOffset = 0f
                    },
                scrollBehavior = scrollBehavior,
                navigationIcon = navigationIcon,
                actions = actions,
            )
        },
        content = { padding ->
            Box(modifier = Modifier.fillMaxSize()) {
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
