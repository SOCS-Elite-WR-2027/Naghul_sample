package com.switchcontrol.app.scanner

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A dangerous action must never run twice from one intended press. */
class ActivationGuardTest {

    @Test
    fun `first activation is allowed`() {
        assertTrue(ActivationGuard(500).allow(1_000))
    }

    @Test
    fun `duplicate inside the cooldown is rejected`() {
        val guard = ActivationGuard(500)
        assertTrue(guard.allow(1_000))
        assertFalse(guard.allow(1_100))
        assertFalse(guard.allow(1_499))
    }

    @Test
    fun `activation after the cooldown is allowed`() {
        val guard = ActivationGuard(500)
        assertTrue(guard.allow(1_000))
        assertTrue(guard.allow(1_500))
    }

    @Test
    fun `reset clears the cooldown`() {
        val guard = ActivationGuard(500)
        assertTrue(guard.allow(1_000))
        guard.reset()
        assertTrue(guard.allow(1_010))
    }

    @Test
    fun `a clock that jumps backwards does not lock the guard`() {
        val guard = ActivationGuard(500)
        assertTrue(guard.allow(10_000))
        assertTrue(guard.allow(1_000))
    }
}
