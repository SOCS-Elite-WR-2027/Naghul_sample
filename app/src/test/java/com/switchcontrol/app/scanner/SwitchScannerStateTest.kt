package com.switchcontrol.app.scanner

import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDirection
import com.switchcontrol.app.domain.model.ScanMode
import com.switchcontrol.app.domain.model.ScanStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Behaviour of the reusable in-app scanner state: configuration, pause/resume,
 * speed changes and row-column selection. The timer itself lives in Compose,
 * but the state machine it drives is fully testable on the JVM.
 */
class SwitchScannerStateTest {

    private val settings = AppSettings()

    @Test
    fun `configure applies interval, mode and item count`() {
        val state = SwitchScannerState()
        state.configure(4, settings.copy(scanIntervalMs = 1_500L), isEnabled = true)

        assertEquals(4, state.itemCount)
        assertEquals(1_500L, state.intervalMs)
        assertTrue(state.enabled)
        assertTrue(state.autoMode)
        assertTrue(state.isHighlighted(0))
    }

    @Test
    fun `disabled scanner reports itself as disabled`() {
        val state = SwitchScannerState()
        state.configure(3, settings, isEnabled = false)

        assertFalse(state.enabled)
    }

    @Test
    fun `manual mode disables the automatic timer`() {
        val state = SwitchScannerState()
        state.configure(3, settings.copy(scanMode = ScanMode.MANUAL), isEnabled = true)

        assertFalse(state.autoMode)
    }

    @Test
    fun `pause and resume keep the highlighted item`() {
        val state = SwitchScannerState()
        state.configure(3, settings, isEnabled = true)
        state.next()
        val highlighted = state.highlight

        state.pause()
        assertTrue(state.paused)
        assertEquals(highlighted, state.highlight)

        state.resume()
        assertFalse(state.paused)
        assertEquals(highlighted, state.highlight)
    }

    @Test
    fun `interval changes are picked up without losing the position`() {
        val state = SwitchScannerState()
        state.configure(5, settings.copy(scanIntervalMs = 2_000L), isEnabled = true)
        state.next()
        state.next()
        val highlighted = state.highlight

        state.configure(5, settings.copy(scanIntervalMs = 500L), isEnabled = true)

        assertEquals(500L, state.intervalMs)
        assertEquals(highlighted, state.highlight)
    }

    @Test
    fun `shrinking the item count keeps the highlight in range`() {
        val state = SwitchScannerState()
        state.configure(6, settings, isEnabled = true)
        repeat(5) { state.next() }

        state.configure(2, settings, isEnabled = true)

        assertTrue(state.highlight.itemIndices.all { it in 0..1 })
    }

    @Test
    fun `row column requires a row lock before an item is selected`() {
        val state = SwitchScannerState()
        state.configure(
            4,
            settings.copy(scanStrategy = ScanStrategy.ROW_COLUMN, rowColumnColumns = 2),
            isEnabled = true
        )
        assertTrue(state.isRowColumn)

        assertNull(state.select()) // first press locks the row
        assertEquals(ScanPhase.COLUMN, state.highlight.phase)
        assertEquals(0, state.select()) // second press selects the item
    }

    @Test
    fun `configure applies scanning direction and group size`() {
        val state = SwitchScannerState()
        state.configure(
            6,
            settings.copy(
                scanStrategy = ScanStrategy.GROUP,
                scanDirection = ScanDirection.BACKWARD,
                groupSize = 3
            ),
            isEnabled = true
        )

        assertEquals(ScanDirection.BACKWARD, state.direction)
        assertEquals(ScanPhase.ROW, state.highlight.phase)
        assertEquals(setOf(0, 1, 2), state.highlight.itemIndices)
    }

    @Test
    fun `reset returns to the first item and clears pause`() {
        val state = SwitchScannerState()
        state.configure(3, settings, isEnabled = true)
        state.next()
        state.pause()

        state.reset()

        assertFalse(state.paused)
        assertTrue(state.isHighlighted(0))
    }
}
