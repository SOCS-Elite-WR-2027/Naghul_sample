package com.switchcontrol.app.input

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DebouncerTest {

    @Test
    fun `first activation is always accepted`() {
        assertTrue(Debouncer(500).shouldAccept(1_000))
    }

    @Test
    fun `activation inside the window is rejected`() {
        val debouncer = Debouncer(500)
        assertTrue(debouncer.shouldAccept(1_000))
        assertFalse(debouncer.shouldAccept(1_100))
        assertFalse(debouncer.shouldAccept(1_499))
    }

    @Test
    fun `activation after the window is accepted`() {
        val debouncer = Debouncer(500)
        assertTrue(debouncer.shouldAccept(1_000))
        assertTrue(debouncer.shouldAccept(1_500))
    }

    @Test
    fun `reset clears the window`() {
        val debouncer = Debouncer(500)
        assertTrue(debouncer.shouldAccept(1_000))
        debouncer.reset()
        assertTrue(debouncer.shouldAccept(1_010))
    }

    @Test
    fun `a clock that jumps backwards does not lock the switch forever`() {
        val debouncer = Debouncer(500)
        assertTrue(debouncer.shouldAccept(10_000))
        assertTrue(debouncer.shouldAccept(1_000))
    }
}
