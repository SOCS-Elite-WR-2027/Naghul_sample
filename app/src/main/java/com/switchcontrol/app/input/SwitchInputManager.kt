package com.switchcontrol.app.input

import android.content.Context
import android.view.KeyEvent
import com.switchcontrol.app.domain.model.AppSettings
import kotlinx.coroutines.flow.StateFlow

/**
 * Central entry point for everything that produces switch input.
 *
 * Supported today:
 *  - USB / Bluetooth switches and keyboards (they all arrive as HID key events),
 *  - the phone's built-in keyboard,
 *  - on-screen controls.
 *
 * Breath and head-tap switches are supported *through their hardware*: those
 * devices must present themselves as a HID keyboard (or a supported
 * accessibility input). See [AssistiveInputSource] and docs/HARDWARE.md.
 */
class SwitchInputManager(
    context: Context,
    private val settingsProvider: () -> AppSettings
) {
    val devices = ExternalInputMonitor(context)
    val handler = SwitchInputHandler(settingsProvider)
    val lastInput: StateFlow<InputActivity?> = SwitchInputRouter.lastInput

    fun start() = devices.start()

    fun stop() {
        devices.stop()
        handler.reset()
    }

    /** Feeds a key event from any hardware source. Returns true when consumed. */
    fun onKeyEvent(event: KeyEvent): Boolean = handler.onKeyEvent(event)
}
