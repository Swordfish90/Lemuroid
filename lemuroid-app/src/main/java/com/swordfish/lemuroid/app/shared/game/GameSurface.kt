package com.swordfish.lemuroid.app.shared.game

import android.view.MotionEvent
import android.view.SurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.swordfish.lemuroid.common.view.disableTouchEvents
import com.swordfish.libretrodroid.session.LibretroDroidSession

@Composable
fun GameSurface(
    viewModel: BaseGameScreenViewModel,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            SurfaceView(viewContext).apply {
                keepScreenOn = true
                isFocusable = false
                isFocusableInTouchMode = false
                if (viewModel.hasTouchScreen) {
                    // TODO This needs to be migrated to a PadKit touchpad for simplicity.
                    setOnTouchListener { view, event ->
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                                LibretroDroidSession.sendTouchEvent(
                                    (2f * event.x / view.width - 1f).coerceIn(-1f, 1f),
                                    (2f * event.y / view.height - 1f).coerceIn(-1f, 1f),
                                )
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                                LibretroDroidSession.sendTouchEvent(
                                    -10f,
                                    10f,
                                )
                        }
                        true
                    }
                } else {
                    disableTouchEvents()
                }
                LibretroDroidSession.attach(this)
            }
        },
        onRelease = { LibretroDroidSession.detach() },
    )
}
