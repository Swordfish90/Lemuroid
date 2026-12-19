package com.swordfish.lemuroid.app.mobile.shared.compose.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

private val LocalFocusRestoration = staticCompositionLocalOf<FocusRestorationState?> { null }

private class FocusRestorationState(
    val lastFocusedKey: MutableState<String?>,
    val selectFocusKey: State<(String?) -> String?>,
) {
    val requesters = mutableMapOf<String, FocusRequester>()

    fun restoreFocus(): Boolean = selectFocusKey.value(lastFocusedKey.value)?.let { requesters[it]?.requestFocus() } ?: false
}

// TODO It seems the compose default way doesn't work when NavHost is involved. We roll our own for now but we should check for updates.
@Composable
fun FocusRestore(
    selectFocusKey: (lastFocusedKey: String?) -> String? = { it },
    content: @Composable () -> Unit,
) {
    val lastFocusedKey = rememberSaveable { mutableStateOf<String?>(null) }
    val currentSelector = rememberUpdatedState(selectFocusKey)
    val state = remember(lastFocusedKey) { FocusRestorationState(lastFocusedKey, currentSelector) }
    CompositionLocalProvider(LocalFocusRestoration provides state, content = content)
}

@Composable
fun Modifier.restoreFocusOnEnter(): Modifier {
    val state = checkNotNull(LocalFocusRestoration.current) { "A FocusRestore is required" }
    return focusProperties { onEnter = { state.restoreFocus() } }
}

fun Modifier.saveFocus(key: String? = null): Modifier = composed {
    val state = LocalFocusRestoration.current ?: return@composed Modifier
    val resolvedKey = key ?: "composition:${currentCompositeKeyHashCode}"
    val requester = remember(resolvedKey) { FocusRequester() }

    DisposableEffect(state, resolvedKey, requester) {
        state.requesters[resolvedKey] = requester
        onDispose {
            if (state.requesters[resolvedKey] === requester) state.requesters.remove(resolvedKey)
        }
    }

    focusRequester(requester)
        .onFocusChanged {
            if (it.hasFocus) {
                state.lastFocusedKey.value = resolvedKey
            }
        }
}
