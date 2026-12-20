package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.swordfish.lemuroid.app.mobile.feature.app.LocalReservedBottomSpace
import com.swordfish.lemuroid.app.utils.android.compose.DefaultBringIntoViewSpec
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class SheetPosition { Hidden, Expanded }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LemuroidModalAdaptiveSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape, // This looks better when using a gamepad, otherwise the focus ring is clipped with rounded shapes
    header: (@Composable ColumnScope.(dismiss: () -> Unit) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val reservedBottomSpace = LocalReservedBottomSpace.current
    val windowSize = LocalWindowInfo.current.containerSize
    val useSideSheet =
        with(LocalDensity.current) {
            windowSize.width.toDp() > windowSize.height.toDp() - reservedBottomSpace
        }

    CompositionLocalProvider(LocalBringIntoViewSpec provides DefaultBringIntoViewSpec) {
        if (useSideSheet) {
            LemuroidModalSideSheet(
                modifier = modifier,
                onDismissRequest = onDismissRequest,
                shape = shape,
            ) {
                dismiss -> SheetContent(dismiss, header, content)
            }
        } else {
            LemuroidModalBottomSheet(
                modifier = modifier,
                onDismissRequest = onDismissRequest,
                reservedBottomSpace = reservedBottomSpace,
                shape = shape,
            ) {
                dismiss -> SheetContent(dismiss, header, content)
            }
        }
    }
}

@Composable
private fun SheetContent(
    dismiss: () -> Unit,
    header: (@Composable ColumnScope.(() -> Unit) -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val contentFocus = remember { FocusRequester() }
    Column(
        modifier = Modifier
            .focusProperties { onEnter = { contentFocus.requestFocus() } }
            .focusGroup(),
    ) {
        if (header != null) {
            header(dismiss)
            HorizontalDivider()
        }
        Column(
            modifier = Modifier
                .focusRequester(contentFocus)
                .focusGroup(),
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LemuroidModalSideSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    shape: Shape,
    content: @Composable ColumnScope.(requestDismiss: () -> Unit) -> Unit,
) {
    val reservedBottomSpace = LocalReservedBottomSpace.current
    val state = remember { AnchoredDraggableState(SheetPosition.Hidden) }
    val scope = rememberCoroutineScope()
    val defaultFling = AnchoredDraggableDefaults.flingBehavior(state)
    val dismissingFling =
        remember(state, defaultFling, onDismissRequest) {
            object : FlingBehavior {
                override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                    val remainingVelocity = with(defaultFling) { performFling(initialVelocity) }
                    if (state.currentValue == SheetPosition.Hidden) onDismissRequest()
                    return remainingVelocity
                }
            }
        }

    fun dismiss() {
        scope.launch {
            state.animateTo(SheetPosition.Hidden)
            if (state.settledValue == SheetPosition.Hidden) {
                onDismissRequest()
            }
        }
    }

    Dialog(
        onDismissRequest = ::dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val window = (LocalView.current.parent as DialogWindowProvider).window
        SideEffect { window.setWindowAnimations(0) }
        if (state.anchors.size > 0) {
            LaunchedEffect(state) { state.animateTo(SheetPosition.Expanded) }
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(state) { detectTapGestures { dismiss() } }
            )
            Surface(
                modifier =
                    modifier
                        .align(Alignment.CenterEnd)
                        .padding(bottom = reservedBottomSpace)
                        .fillMaxHeight()
                        .width(minOf(maxWidth * 0.8f, 400.dp))
                        .onSizeChanged { size ->
                            state.updateAnchors(
                                DraggableAnchors {
                                    SheetPosition.Expanded at 0f
                                    SheetPosition.Hidden at size.width.toFloat()
                                },
                            )
                        }
                        .offset {
                            IntOffset(if (state.offset.isNaN()) 0 else state.requireOffset().roundToInt(), 0)
                        }
                        .anchoredDraggable(
                            state = state,
                            orientation = Orientation.Horizontal,
                            enabled = state.settledValue != SheetPosition.Hidden,
                            flingBehavior = dismissingFling,
                        ),
                shape = shape,
                color = BottomSheetDefaults.ContainerColor,
            ) {
                Column(
                    modifier =
                        Modifier.windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End),
                        ),
                ) {
                    content(::dismiss)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun LemuroidModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    shape: Shape = RectangleShape,
    reservedBottomSpace: Dp,
    content: @Composable (ColumnScope.(() -> Unit) -> Unit)
) {
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier.padding(bottom = reservedBottomSpace),
        dragHandle = null,
        sheetState = sheetState,
        shape = shape,
    ) {
        content {
            scope.launch {
                sheetState.hide()
                if (!sheetState.isVisible) onDismissRequest()
            }
        }
    }
}
