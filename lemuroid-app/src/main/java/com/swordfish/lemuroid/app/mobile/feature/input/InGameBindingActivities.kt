package com.swordfish.lemuroid.app.mobile.feature.input

/**
 * Copies of the binding dialogs that run in the ":game" process (see AndroidManifest).
 *
 * The game reads bindings through SharedPreferences listeners, which only fire for edits made in
 * the same process. Opening the regular dialogs from the in-game menu would write from the main
 * process, and the running game would not pick up the change until restarted.
 */
class InGameGamePadBindingActivity : GamePadBindingActivity()

class InGameGamePadShortcutBindingActivity : GamePadShortcutBindingActivity()
