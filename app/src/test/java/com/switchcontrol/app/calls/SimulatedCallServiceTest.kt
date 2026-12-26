package com.switchcontrol.app.calls

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The development call service must behave like a real state machine while
 * always being clearly marked as simulated.
 */
class SimulatedCallServiceTest {

    @Test
    fun `placing a call enters a simulated active state`() {
        val service = SimulatedCallService()
        service.placeCall("+15551234567", "Alex")

        val active = service.status.value as CallStatus.Active
        assertEquals("+15551234567", active.number)
        assertEquals("Alex", active.displayName)
        assertTrue(active.simulated)
    }

    @Test
    fun `cancelling ends the simulated call`() {
        val service = SimulatedCallService()
        service.placeCall("112", null)

        service.cancel()

        val finished = service.status.value as CallStatus.Finished
        assertTrue(finished.simulated)
        assertTrue(finished.message.contains("cancelled"))
    }

    @Test
    fun `dismiss returns to idle`() {
        val service = SimulatedCallService()
        service.placeCall("112", null)
        service.cancel()

        service.dismiss()

        assertEquals(CallStatus.Idle, service.status.value)
    }

    @Test
    fun `cancel without a call does nothing`() {
        val service = SimulatedCallService()

        service.cancel()

        assertEquals(CallStatus.Idle, service.status.value)
    }
}
