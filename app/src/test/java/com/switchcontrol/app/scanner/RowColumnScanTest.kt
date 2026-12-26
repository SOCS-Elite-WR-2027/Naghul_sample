package com.switchcontrol.app.scanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RowColumnScanTest {

    @Test
    fun `rows are built from the column count`() {
        val scanner = RowColumnScanEngine(itemCount = 5, columns = 2)
        assertEquals(setOf(0, 1), scanner.highlight().itemIndices)
        scanner.next()
        assertEquals(setOf(2, 3), scanner.highlight().itemIndices)
        scanner.next()
        assertEquals(setOf(4), scanner.highlight().itemIndices)
        scanner.next()
        assertEquals(setOf(0, 1), scanner.highlight().itemIndices)
    }

    @Test
    fun `selecting a row enters column phase and then returns the item`() {
        val scanner = RowColumnScanEngine(itemCount = 5, columns = 2)
        scanner.next() // row 2..3
        assertNull(scanner.select()) // lock the row
        assertEquals(ScanPhase.COLUMN, scanner.highlight().phase)
        assertEquals(setOf(2), scanner.highlight().itemIndices)
        scanner.next()
        assertEquals(setOf(3), scanner.highlight().itemIndices)
        assertEquals(3, scanner.select())
    }

    @Test
    fun `column scan wraps inside the locked row`() {
        val scanner = RowColumnScanEngine(itemCount = 5, columns = 2)
        scanner.next() // row 2..3
        scanner.next() // last row has one item (4)
        assertNull(scanner.select())
        scanner.next()
        assertEquals(setOf(4), scanner.highlight().itemIndices)
    }

    @Test
    fun `back to rows leaves the column phase`() {
        val scanner = RowColumnScanEngine(itemCount = 4, columns = 2)
        assertNull(scanner.select())
        assertTrue(scanner.backToRows())
        assertEquals(ScanPhase.ROW, scanner.highlight().phase)
    }

    @Test
    fun `resize keeps the state valid`() {
        val scanner = RowColumnScanEngine(itemCount = 6, columns = 3)
        scanner.next()
        assertNull(scanner.select())
        scanner.next()
        scanner.resize(2)
        val highlight = scanner.highlight()
        assertTrue(highlight.itemIndices.all { it in 0..1 })
    }
}
