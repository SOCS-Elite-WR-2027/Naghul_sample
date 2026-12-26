package com.switchcontrol.app.input

import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.domain.model.ScanMode

/**
 * Turns one completed switch press into a [SwitchCommand].
 *
 * Single-switch semantics:
 *  - Automatic scanning: any press selects the highlighted option.
 *  - Manual scanning: a short press moves to the next option, a press held for
 *    at least [ScanDefaults.LONG_PRESS_MS] selects it.
 *
 * Pure Kotlin so the rule can be unit tested without Android key events; the
 * key handling in [SwitchInputHandler] only measures the press duration.
 */
object SwitchPressInterpreter {

    fun commandFor(mode: ScanMode, heldMs: Long): SwitchCommand =
        if (mode == ScanMode.MANUAL && heldMs < ScanDefaults.LONG_PRESS_MS) {
            SwitchCommand.Next
        } else {
            SwitchCommand.Select
        }
}
