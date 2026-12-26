package com.switchcontrol.app.input

import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.domain.model.ScanMode
import org.junit.Assert.assertEquals
import org.junit.Test

/** One switch press must map to exactly one command in each scanning mode. */
class SwitchPressInterpreterTest {

    @Test
    fun `automatic mode always selects`() {
        assertEquals(SwitchCommand.Select, SwitchPressInterpreter.commandFor(ScanMode.AUTO, 0))
        assertEquals(SwitchCommand.Select, SwitchPressInterpreter.commandFor(ScanMode.AUTO, 2_000))
    }

    @Test
    fun `manual short press moves to the next option`() {
        assertEquals(
            SwitchCommand.Next,
            SwitchPressInterpreter.commandFor(ScanMode.MANUAL, ScanDefaults.LONG_PRESS_MS - 1)
        )
    }

    @Test
    fun `manual long press selects`() {
        assertEquals(
            SwitchCommand.Select,
            SwitchPressInterpreter.commandFor(ScanMode.MANUAL, ScanDefaults.LONG_PRESS_MS)
        )
        assertEquals(SwitchCommand.Select, SwitchPressInterpreter.commandFor(ScanMode.MANUAL, 5_000))
    }
}
