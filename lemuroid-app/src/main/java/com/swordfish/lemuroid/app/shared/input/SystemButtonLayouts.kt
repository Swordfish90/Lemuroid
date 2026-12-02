package com.swordfish.lemuroid.app.shared.input

import android.view.KeyEvent
import com.swordfish.lemuroid.lib.library.SystemID

/** A console's button, as the player knows it, and the virtual pad input that drives it. */
data class SystemButton(val label: String, val target: RetroKey)

/**
 * Virtual targets for the right analog stick, used where a core reads buttons from it (the N64
 * C-buttons). Mapping a controller button to one of these pushes the stick while it is held.
 * The values are outside Android's key code range so they never collide with real keys.
 */
object StickTargets {
    const val RIGHT_STICK_UP = 0x7F000001
    const val RIGHT_STICK_DOWN = 0x7F000002
    const val RIGHT_STICK_LEFT = 0x7F000003
    const val RIGHT_STICK_RIGHT = 0x7F000004

    fun isStickTarget(keyCode: Int): Boolean = keyCode in RIGHT_STICK_UP..RIGHT_STICK_RIGHT

    /** Stick position (x, y) for a set of held directions; y is negative for up. */
    fun position(held: Set<Int>): Pair<Float, Float> {
        val x = (if (RIGHT_STICK_RIGHT in held) 1f else 0f) - (if (RIGHT_STICK_LEFT in held) 1f else 0f)
        val y = (if (RIGHT_STICK_DOWN in held) 1f else 0f) - (if (RIGHT_STICK_UP in held) 1f else 0f)
        return x to y
    }
}

/**
 * Button names per system, matching how Lemuroid's on-screen controls drive each core
 * (see lemuroid-touchinput radial/layouts). Systems not listed use the generic virtual pad.
 */
object SystemButtonLayouts {
    private fun button(
        label: String,
        keyCode: Int,
    ) = SystemButton(label, RetroKey(keyCode))

    private val START = button("Start", KeyEvent.KEYCODE_BUTTON_START)
    private val SELECT = button("Select", KeyEvent.KEYCODE_BUTTON_SELECT)

    private val NINTENDO_HANDHELD =
        listOf(
            button("A", KeyEvent.KEYCODE_BUTTON_A),
            button("B", KeyEvent.KEYCODE_BUTTON_B),
            START,
            SELECT,
        )

    private val SEGA_8BIT =
        listOf(
            button("1", KeyEvent.KEYCODE_BUTTON_B),
            button("2", KeyEvent.KEYCODE_BUTTON_A),
            START,
        )

    private val GENESIS =
        listOf(
            button("A", KeyEvent.KEYCODE_BUTTON_Y),
            button("B", KeyEvent.KEYCODE_BUTTON_B),
            button("C", KeyEvent.KEYCODE_BUTTON_A),
            button("X", KeyEvent.KEYCODE_BUTTON_L1),
            button("Y", KeyEvent.KEYCODE_BUTTON_X),
            button("Z", KeyEvent.KEYCODE_BUTTON_R1),
            START,
            button("Mode", KeyEvent.KEYCODE_BUTTON_SELECT),
        )

    private val PLAYSTATION_FACE =
        listOf(
            button("✕ Cross", KeyEvent.KEYCODE_BUTTON_B),
            button("○ Circle", KeyEvent.KEYCODE_BUTTON_A),
            button("□ Square", KeyEvent.KEYCODE_BUTTON_Y),
            button("△ Triangle", KeyEvent.KEYCODE_BUTTON_X),
        )

    private val PSX =
        PLAYSTATION_FACE +
            listOf(
                button("L1", KeyEvent.KEYCODE_BUTTON_L1),
                button("R1", KeyEvent.KEYCODE_BUTTON_R1),
                button("L2", KeyEvent.KEYCODE_BUTTON_L2),
                button("R2", KeyEvent.KEYCODE_BUTTON_R2),
                button("L3", KeyEvent.KEYCODE_BUTTON_THUMBL),
                button("R3", KeyEvent.KEYCODE_BUTTON_THUMBR),
                START,
                SELECT,
            )

    private val PSP =
        PLAYSTATION_FACE +
            listOf(
                button("L", KeyEvent.KEYCODE_BUTTON_L1),
                button("R", KeyEvent.KEYCODE_BUTTON_R1),
                START,
                SELECT,
            )

    private val SNES =
        listOf(
            button("A", KeyEvent.KEYCODE_BUTTON_A),
            button("B", KeyEvent.KEYCODE_BUTTON_B),
            button("X", KeyEvent.KEYCODE_BUTTON_X),
            button("Y", KeyEvent.KEYCODE_BUTTON_Y),
            button("L", KeyEvent.KEYCODE_BUTTON_L1),
            button("R", KeyEvent.KEYCODE_BUTTON_R1),
            START,
            SELECT,
        )

    private val N64 =
        listOf(
            button("A", KeyEvent.KEYCODE_BUTTON_B),
            button("B", KeyEvent.KEYCODE_BUTTON_Y),
            button("Z", KeyEvent.KEYCODE_BUTTON_L2),
            button("L", KeyEvent.KEYCODE_BUTTON_L1),
            button("R", KeyEvent.KEYCODE_BUTTON_R1),
            START,
            button("C-Up", StickTargets.RIGHT_STICK_UP),
            button("C-Down", StickTargets.RIGHT_STICK_DOWN),
            button("C-Left", StickTargets.RIGHT_STICK_LEFT),
            button("C-Right", StickTargets.RIGHT_STICK_RIGHT),
        )

    private val GENERIC =
        listOf(
            button("A", KeyEvent.KEYCODE_BUTTON_A),
            button("B", KeyEvent.KEYCODE_BUTTON_B),
            button("X", KeyEvent.KEYCODE_BUTTON_X),
            button("Y", KeyEvent.KEYCODE_BUTTON_Y),
            button("L1", KeyEvent.KEYCODE_BUTTON_L1),
            button("R1", KeyEvent.KEYCODE_BUTTON_R1),
            button("L2", KeyEvent.KEYCODE_BUTTON_L2),
            button("R2", KeyEvent.KEYCODE_BUTTON_R2),
            button("L3", KeyEvent.KEYCODE_BUTTON_THUMBL),
            button("R3", KeyEvent.KEYCODE_BUTTON_THUMBR),
            START,
            SELECT,
        )

    private val DPAD =
        listOf(
            button("D-pad Up", KeyEvent.KEYCODE_DPAD_UP),
            button("D-pad Down", KeyEvent.KEYCODE_DPAD_DOWN),
            button("D-pad Left", KeyEvent.KEYCODE_DPAD_LEFT),
            button("D-pad Right", KeyEvent.KEYCODE_DPAD_RIGHT),
        )

    fun forSystem(systemId: SystemID): List<SystemButton> = DPAD + buttonsFor(systemId)

    private fun buttonsFor(systemId: SystemID): List<SystemButton> {
        return when (systemId) {
            SystemID.N64 -> N64
            SystemID.PSX -> PSX
            SystemID.PSP -> PSP
            SystemID.SNES -> SNES
            SystemID.GENESIS, SystemID.SEGACD -> GENESIS
            SystemID.NES, SystemID.GB, SystemID.GBC -> NINTENDO_HANDHELD
            SystemID.GBA ->
                NINTENDO_HANDHELD +
                    listOf(
                        button("L", KeyEvent.KEYCODE_BUTTON_L1),
                        button("R", KeyEvent.KEYCODE_BUTTON_R1),
                    )
            SystemID.SMS, SystemID.GG -> SEGA_8BIT
            else -> GENERIC
        }
    }
}
