package com.switchcontrol.app.smarthome

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeAssistantServiceTest {

    @Test
    fun `turning on and off maps to the standard services`() {
        assertEquals("turn_on", HomeAssistantClient.serviceFor("light", turnOn = true))
        assertEquals("turn_off", HomeAssistantClient.serviceFor("light", turnOn = false))
        assertEquals("turn_on", HomeAssistantClient.serviceFor("fan", turnOn = true))
    }

    @Test
    fun `scenes only support turn_on`() {
        assertEquals("turn_on", HomeAssistantClient.serviceFor("scene", turnOn = false))
    }
}
