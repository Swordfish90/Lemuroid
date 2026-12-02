package com.swordfish.lemuroid.app.mobile.feature.home

import android.view.KeyEvent
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.swordfish.lemuroid.lib.library.GameSystem
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidGameImage
import com.swordfish.lemuroid.lib.library.db.entity.Game

/** Shared look of the console-style screens (home and library). */
object ConsoleColors {
    val BACKGROUND = Color(0xFF2B2D31)
    val TILE_BACKGROUND = Color(0xFF1C1D20)
    val BUTTON_BACKGROUND = Color(0xFF45474D)
    val CARD_BACKGROUND = Color(0xFF3A3C42)
    val ACCENT = Color(0xFF3CC8F0)
    val SECONDARY_TEXT = Color(0xFFB8BAC0)
    val DIVIDER = Color(0xFF5A5C62)
}

private const val FOCUSED_SCALE = 1.06f

/**
 * A focusable, clickable box with the console look: grows slightly and gets an accent outline
 * while selected. Controller A clicks, X/Y long-clicks.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConsoleSelectable(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(6.dp),
    outline: Dp = 4.dp,
    background: Color = ConsoleColors.TILE_BACKGROUND,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isFocused) FOCUSED_SCALE else 1f, label = "selectableScale")

    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .border(width = outline, color = if (isFocused) ConsoleColors.ACCENT else Color.Transparent, shape = shape)
                .padding(outline + 1.dp)
                .clip(shape)
                .background(background)
                .onFocusChanged {
                    isFocused = it.isFocused
                    if (it.isFocused) onFocused()
                }
                .gamepadButtons(onConfirm = onClick, onOptions = onLongClick)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        content(isFocused)
    }
}

/** A square game cover that can be selected and played. */
@Composable
fun ConsoleGameTile(
    game: Game,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    ConsoleSelectable(
        modifier = modifier,
        onFocused = onFocused,
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        LemuroidGameImage(game = game)
    }
}

/**
 * Controller A confirms and X/Y opens options. The d-pad is handled by Compose's focus system. The
 * press is consumed on key-down too, so the release does not trigger anything else.
 */
fun Modifier.gamepadButtons(
    onConfirm: () -> Unit,
    onOptions: (() -> Unit)?,
): Modifier =
    onPreviewKeyEvent { event ->
        val action =
            when (event.nativeKeyEvent.keyCode) {
                KeyEvent.KEYCODE_BUTTON_A -> onConfirm
                KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y -> onOptions
                else -> null
            } ?: return@onPreviewKeyEvent false

        if (event.type == KeyEventType.KeyUp) action()
        true
    }

private const val FOCUS_ATTEMPTS = 10

/**
 * Moves controller focus to [target] whenever [key] changes. In touch mode the hosting view does
 * not hold focus, so it is made focusable first; otherwise the first controller press would only
 * select an item instead of acting on it.
 */
@Composable
fun RequestInitialFocus(
    key: Any?,
    target: FocusRequester,
) {
    val hostView = LocalView.current
    LaunchedEffect(key) {
        if (key == null) return@LaunchedEffect
        hostView.isFocusableInTouchMode = true
        hostView.requestFocus()
        // The target may not be laid out yet on the first frames.
        repeat(FOCUS_ATTEMPTS) {
            withFrameNanos { }
            if (runCatching { target.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }
}

/** The selected game's name in the accent colour, with its console underneath. */
@Composable
fun ConsoleGameTitle(
    game: Game?,
    modifier: Modifier = Modifier,
) {
    val systemNameId = game?.let { runCatching { GameSystem.findById(it.systemId).shortTitleResId }.getOrNull() }
    val systemName = systemNameId?.let { stringResource(it) }

    Column(modifier = modifier) {
        Text(
            text = game?.title.orEmpty(),
            style = MaterialTheme.typography.headlineSmall,
            color = ConsoleColors.ACCENT,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = systemName.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = ConsoleColors.SECONDARY_TEXT,
            maxLines = 1,
        )
    }
}
