package com.switchcontrol.app.scanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanEngineTest {

    @Test
    fun `sequential scan wraps forward and backward`() {
        val scanner = SequentialScanEngine(3)
        assertEquals(setOf(0), scanner.highlight().itemIndices)
        scanner.next()
        assertEquals(setOf(1), scanner.highlight().itemIndices)
        scanner.next()
        scanner.next()
        assertEquals(setOf(0), scanner.highlight().itemIndices)
        scanner.previous()
        assertEquals(setOf(2), scanner.highlight().itemIndices)
    }

    @Test
    fun `select returns the highlighted item`() {
        val scanner = SequentialScanEngine(3)
        scanner.next()
        assertEquals(1, scanner.select())
    }

    @Test
    fun `empty sequence never selects`() {
        val scanner = SequentialScanEngine(0)
        assertNull(scanner.select())
        scanner.next()
        assertTrue(scanner.highlight().itemIndices.isEmpty())
    }

    @Test
    fun `resize clamps the current index`() {
        val scanner = SequentialScanEngine(5)
        repeat(4) { scanner.next() }
        scanner.resize(2)
        assertEquals(setOf(1), scanner.highlight().itemIndices)
    }

    @Test
    fun `short pressing changes interval while scanning`() {
        val scanner = SequentialScanEngine(4)
        scanner.next()
        val before = scanner.highlight()
        val selected = scanner.select()
        assertEquals(before.itemIndices.first(), selected)
    }

    @Test
    fun `group scan locks a group before selecting an item`() {
        val scanner = GroupScanEngine(itemCount = 5, groupSize = 2)
        assertEquals(setOf(0, 1), scanner.highlight().itemIndices)
        assertEquals(ScanPhase.ROW, scanner.highlight().phase)

        assertNull(scanner.select()) // first press locks the group

        assertEquals(ScanPhase.COLUMN, scanner.highlight().phase)
        assertEquals(setOf(0), scanner.highlight().itemIndices)

        scanner.next()
        assertEquals(1, scanner.select())
    }

    @Test
    fun `group scan wraps between groups`() {
        val scanner = GroupScanEngine(itemCount = 4, groupSize = 2)
        scanner.next()
        assertEquals(setOf(2, 3), scanner.highlight().itemIndices)
        scanner.next()
        assertEquals(setOf(0, 1), scanner.highlight().itemIndices)
    }

    @Test
    fun `empty group sequence stays safe`() {
        val scanner = GroupScanEngine(itemCount = 0, groupSize = 3)

        assertTrue(scanner.highlight().itemIndices.isEmpty())
        assertNull(scanner.select())

        scanner.next()
        scanner.previous()

        assertTrue(scanner.highlight().itemIndices.isEmpty())
        assertNull(scanner.select())
    }
}
