package com.switchcontrol.app.scanner

import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanMode
import com.switchcontrol.app.domain.model.ScanStrategy
import com.switchcontrol.app.input.Debouncer
import com.switchcontrol.app.input.SwitchCommand
import com.switchcontrol.app.input.SwitchPressInterpreter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * End-to-end (JVM) check of the single-switch workflow: a press is debounced,
 * interpreted, and dispatched to the reusable scanner.
 */
class SwitchSelectionWorkflowTest {

    private fun dispatch(state: SwitchScannerState, command: SwitchCommand): Int? =
        when (command) {
            SwitchCommand.Next -> {
                state.next()
                null
            }

            SwitchCommand.Previous -> {
                state.previous()
                null
            }

            SwitchCommand.Select -> state.select()
        }

    @Test
    fun `automatic scanning selects the highlighted option once`() {
        val state = SwitchScannerState()
        state.configure(4, AppSettings(scanMode = ScanMode.AUTO), isEnabled = true)
        state.next()
        state.next()

        val debouncer = Debouncer(500)
        assertTrue(debouncer.shouldAccept(1_000))

        val selected = dispatch(state, SwitchPressInterpreter.commandFor(ScanMode.AUTO, 80))

        assertEquals(2, selected)
        // A bounce inside the debounce window must not activate anything twice.
        assertFalse(debouncer.shouldAccept(1_100))
    }

    @Test
    fun `manual mode moves first and selects on a long press`() {
        val state = SwitchScannerState()
        state.configure(3, AppSettings(scanMode = ScanMode.MANUAL), isEnabled = true)

        dispatch(state, SwitchPressInterpreter.commandFor(ScanMode.MANUAL, 100))
        assertTrue(state.isHighlighted(1))

        val selected = dispatch(state, SwitchPressInterpreter.commandFor(ScanMode.MANUAL, 900))
        assertEquals(1, selected)
    }

    @Test
    fun `row column selection locks a row before selecting an item`() {
        val state = SwitchScannerState()
        state.configure(
            4,
            AppSettings(scanStrategy = ScanStrategy.ROW_COLUMN, rowColumnColumns = 2),
            isEnabled = true
        )

        assertNull(state.select())
        assertEquals(ScanPhase.COLUMN, state.highlight.phase)
        assertEquals(0, state.select())
    }
}
