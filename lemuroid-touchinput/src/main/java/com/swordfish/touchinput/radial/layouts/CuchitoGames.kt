package com.swordfish.touchinput.radial.layouts

import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swordfish.touchinput.radial.LocalLemuroidPadTheme
import com.swordfish.touchinput.radial.controls.LemuroidControlAnalog
import com.swordfish.touchinput.radial.layouts.shared.ComposeTouchLayouts
import com.swordfish.touchinput.radial.layouts.shared.SecondaryButtonMenu
import com.swordfish.touchinput.radial.layouts.shared.SecondaryButtonR
import com.swordfish.touchinput.radial.layouts.shared.SecondaryButtonSelect
import com.swordfish.touchinput.radial.layouts.shared.SecondaryButtonStart
import com.swordfish.touchinput.radial.settings.TouchControllerSettingsManager
import com.swordfish.touchinput.radial.ui.LemuroidButtonForeground
import com.swordfish.touchinput.radial.ui.LemuroidControlBackground
import gg.padkit.PadKitScope
import gg.padkit.controls.ControlButton
import gg.padkit.ids.Id
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Lets the touch layout press a key of the game directly. It is provided by the game screen.
 * Used by the magic wheel, which is not a normal PadKit control.
 */
val LocalCuchitoKeySender = staticCompositionLocalOf<(Int, Boolean) -> Unit> { { _, _ -> } }

/** Layout for the exclusive CuchitoGames game: joystick, a single A attack button and a magic wheel. */
@Composable
fun PadKitScope.CuchitoLeft(
    modifier: Modifier = Modifier,
    settings: TouchControllerSettingsManager.Settings,
) {
    BaseLayoutLeft(
        settings = settings,
        modifier = modifier,
        primaryDial = {
            LemuroidControlAnalog(
                id =
                    Id.ContinuousDirection(
                        ComposeTouchLayouts.joystickSourceFor(ComposeTouchLayouts.MOTION_SOURCE_DPAD),
                    ),
            )
        },
        secondaryDials = {
            SecondaryButtonSelect(position = 2)
        },
    )
}

@Composable
fun PadKitScope.CuchitoRight(
    modifier: Modifier = Modifier,
    settings: TouchControllerSettingsManager.Settings,
) {
    BaseLayoutRight(
        settings = settings,
        modifier = modifier,
        primaryDial = {
            ControlButton(
                id = Id.Key(KeyEvent.KEYCODE_BUTTON_A),
                foreground = { LemuroidButtonForeground(pressed = it, label = "A") },
                background = { LemuroidControlBackground() },
            )
        },
        secondaryDials = {
            SecondaryButtonR()
            SecondaryButtonStart(position = 2)
            SecondaryButtonMenu(settings)
            Box(modifier = Modifier.radialPosition(150f)) {
                CuchitoMagicWheel()
            }
        },
    )
}

private data class MagicPower(
    val name: String,
    val symbol: String,
    val color: Color,
    val keys: List<Int>,
    val angle: Float,
)

// The wheel sends a key combination the game understands: earth L+X, ice B, lightning Y, air A, fire R.
private val MAGIC_POWERS =
    listOf(
        MagicPower("TIERRA", "\uD83E\uDEA8", Color(0xFF9C6B3C), listOf(KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_X), 183f),
        MagicPower("HIELO", "\u2744", Color(0xFF4FB4F0), listOf(KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_B), 150f),
        MagicPower("RAYO", "\u26A1", Color(0xFFF0C828), listOf(KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_Y), 123f),
        MagicPower("AIRE", "\uD83D\uDCA8", Color(0xFF60D098), listOf(KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_A), 96f),
        MagicPower("FUEGO", "\uD83D\uDD25", Color(0xFFE85A20), listOf(KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_R1), 69f),
    )

private const val SECTOR_HALF_WIDTH = 13.5f
private const val FAN_RADIUS_DP = 90f
private const val FAN_THICKNESS_DP = 90f

/** Hold the button, slide over the fan and release on the power you want to cast. */
@Composable
fun CuchitoMagicWheel() {
    val sendKey = LocalCuchitoKeySender.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val theme = LocalLemuroidPadTheme.current
    var pressed by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(-1) }

    Box(
        modifier =
            Modifier
                .padding(theme.padding)
                .size(64.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        pressed = true
                        selected = -1
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val minDistance = with(density) { 28.dp.toPx() }
                        down.consume()
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            val delta = change.position - center
                            selected = sectorFor(delta, minDistance)
                            change.consume()
                            if (!change.pressed) break
                        }
                        val chosen = selected
                        pressed = false
                        selected = -1
                        if (chosen >= 0) {
                            val keys = MAGIC_POWERS[chosen].keys
                            scope.launch {
                                keys.forEach { sendKey(it, true) }
                                delay(140)
                                keys.forEach { sendKey(it, false) }
                            }
                        }
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(if (pressed) Color(0xFFFF7A30) else Color(0xCC1C1C28), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (selected >= 0) MAGIC_POWERS[selected].name else "MAGIA",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        if (pressed) {
            Canvas(modifier = Modifier.requiredSize(340.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = FAN_RADIUS_DP.dp.toPx()
                MAGIC_POWERS.forEachIndexed { index, power ->
                    drawArc(
                        color = if (index == selected) Color(0xDDE8B828) else Color(0xCC1E2E50),
                        startAngle = -(power.angle + SECTOR_HALF_WIDTH),
                        sweepAngle = SECTOR_HALF_WIDTH * 2f,
                        useCenter = false,
                        topLeft = Offset(c.x - r, c.y - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = FAN_THICKNESS_DP.dp.toPx()),
                    )
                }
            }
            MAGIC_POWERS.forEachIndexed { index, power ->
                val rad = power.angle * PI.toFloat() / 180f
                Box(
                    modifier =
                        Modifier
                            .offset(
                                x = (FAN_RADIUS_DP * cos(rad)).dp,
                                y = (-FAN_RADIUS_DP * sin(rad)).dp,
                            )
                            .requiredSize(if (index == selected) 46.dp else 38.dp)
                            .background(power.color, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = power.symbol, fontSize = 20.sp)
                }
            }
        }
    }
}

private fun sectorFor(
    delta: Offset,
    minDistance: Float,
): Int {
    if (hypot(delta.x, delta.y) < minDistance) return -1
    var angle = atan2(-delta.y, delta.x) * 180f / PI.toFloat()
    if (angle < 0f) angle += 360f
    var best = -1
    var bestDiff = Float.MAX_VALUE
    MAGIC_POWERS.forEachIndexed { index, power ->
        val diff = abs(angle - power.angle)
        if (diff < bestDiff) {
            bestDiff = diff
            best = index
        }
    }
    return if (bestDiff <= SECTOR_HALF_WIDTH + 2f) best else -1
}
