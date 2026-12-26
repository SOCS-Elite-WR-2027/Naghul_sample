package com.switchcontrol.app.input

import android.view.KeyEvent
import com.switchcontrol.app.domain.model.AppSettings

/**
 * Translates raw key events from an external switch into [SwitchCommand]s.
 *
 * Single-switch semantics:
 *  - Auto scanning: a press selects the highlighted element.
 *  - Manual scanning: a short press moves to the next element, a long press
 *    (>= [ScanDefaults.LONG_PRESS_MS]) selects it.
 *
 * The same handler is used by the accessibility service (global key filter)
 * and by the Compose UI (in-app capture) so behaviour is identical. A
 * configurable [Debouncer] prevents repeated accidental activation.
 */
class SwitchInputHandler(
    private val settingsProvider: () -> AppSettings
) {
    private var downTime = 0L
    private var tracking = false
    private var debouncer = Debouncer(settingsProvider().debounceMs.toLong())

    /** Returns true when the event belongs to the switch and was consumed. */
    fun onKeyEvent(event: KeyEvent): Boolean {
        if (SwitchInputGate.captureSuspended || SwitchInputGate.textEntryActive) return false
        val settings = settingsProvider()
        if (event.keyCode != settings.switchKeyCode) return false
        if (event.isAltPressed || event.isCtrlPressed || event.isMetaPressed) return false

        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    downTime = event.eventTime
                    tracking = true
                }
                return true
            }

            KeyEvent.ACTION_UP -> {
                if (!tracking) return true
                tracking = false
                if (debouncer.windowMs != settings.debounceMs.toLong()) {
                    debouncer = Debouncer(settings.debounceMs.toLong())
                }
                if (!debouncer.shouldAccept(event.eventTime)) return true
                SwitchInputRouter.reportHardwareInput(
                    sourceLabel = settings.switchSource.label,
                    keyLabel = settings.switchKeyLabel
                )
                val heldMs = event.eventTime - downTime
                SwitchInputRouter.emit(SwitchPressInterpreter.commandFor(settings.scanMode, heldMs))
                return true
            }
        }
        return false
    }

    /** Clears the pending press, e.g. when a screen stops capturing keys. */
    fun reset() {
        tracking = false
        debouncer.reset()
    }
}
