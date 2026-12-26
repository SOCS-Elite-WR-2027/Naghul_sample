package com.switchcontrol.app.input

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The development adapters must be honest: they never report real hardware,
 * only deliver commands while running, and the registry must clean them up.
 */
class SimulatedSwitchAdapterTest {

    @After
    fun tearDown() {
        InputSourceRegistry.clear()
    }

    @Test
    fun `simulated adapter only emits while started`() {
        val adapter = SimulatedSwitchAdapter.breath()
        var received: SwitchCommand? = null

        assertFalse(adapter.simulate(SwitchCommand.Select))

        adapter.start { received = it }
        assertTrue(adapter.isConnected.value)
        assertTrue(adapter.simulate(SwitchCommand.Next))
        assertEquals(SwitchCommand.Next, received)

        adapter.stop()
        assertFalse(adapter.isConnected.value)
        assertFalse(adapter.simulate(SwitchCommand.Select))
    }

    @Test
    fun `simulated adapters are reported as unsupported and simulated`() {
        val adapter = SimulatedSwitchAdapter.headTracker()

        assertFalse(adapter.support.supported)
        assertTrue(adapter.support.simulated)
        assertNotNull(adapter.support.reason)
        assertEquals(InputAdapterKind.HEAD_TRACKER, adapter.kind)
    }

    @Test
    fun `registry tracks and clears adapters`() {
        val breath = SimulatedSwitchAdapter.breath()
        val head = SimulatedSwitchAdapter.headTracker()

        InputSourceRegistry.register(breath)
        InputSourceRegistry.register(head)

        assertEquals(2, InputSourceRegistry.all().size)
        assertEquals(breath, InputSourceRegistry.find(breath.id))

        InputSourceRegistry.unregister(breath.id)
        assertEquals(listOf(head), InputSourceRegistry.all())

        InputSourceRegistry.clear()
        assertTrue(InputSourceRegistry.all().isEmpty())
    }
}
