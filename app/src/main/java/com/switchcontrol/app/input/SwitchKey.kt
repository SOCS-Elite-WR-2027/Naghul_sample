package com.switchcontrol.app.input

import android.view.KeyEvent

/** A key that can be assigned as the single switch. */
data class SwitchKeyOption(val code: Int, val label: String)

/**
 * Common keys produced by commercial switch interfaces. Most USB/Bluetooth
 * switches emulate a keyboard, so the switch is simply a key.
 */
object SwitchKeys {

    val options: List<SwitchKeyOption> = listOf(
        SwitchKeyOption(KeyEvent.KEYCODE_SPACE, "Space"),
        SwitchKeyOption(KeyEvent.KEYCODE_ENTER, "Enter"),
        SwitchKeyOption(KeyEvent.KEYCODE_DPAD_CENTER, "D-pad center"),
        SwitchKeyOption(KeyEvent.KEYCODE_BUTTON_A, "Gamepad A"),
        SwitchKeyOption(KeyEvent.KEYCODE_BUTTON_1, "Button 1"),
        SwitchKeyOption(KeyEvent.KEYCODE_F1, "F1"),
        SwitchKeyOption(KeyEvent.KEYCODE_VOLUME_DOWN, "Volume down")
    )

    fun labelFor(code: Int): String =
        options.firstOrNull { it.code == code }?.label
            ?: KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_")
}
