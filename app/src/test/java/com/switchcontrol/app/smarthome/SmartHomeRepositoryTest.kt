package com.switchcontrol.app.smarthome

import com.switchcontrol.app.domain.model.AppSettings
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartHomeRepositoryTest {

    private val demo = AppSettings(smartHomeDemoMode = true)

    @Test
    fun `demo refresh exposes labelled simulated devices`() = runTest {
        val repository = SmartHomeRepository()

        repository.refresh(demo)

        assertEquals(SmartHomeStatus.Demo, repository.status.value)
        assertTrue(repository.devices.value.isNotEmpty())
        assertTrue(repository.devices.value.all { it.simulated })
    }

    @Test
    fun `power changes a simulated device and says it is not real`() = runTest {
        val repository = SmartHomeRepository()
        repository.refresh(demo)
        val light = repository.devices.value.first { it.domain == "light" }
        val wasOn = light.isOn

        repository.setPower(light, !wasOn, demo)

        val updated = repository.devices.value.first { it.entityId == light.entityId }
        assertEquals(!wasOn, updated.isOn)
        assertTrue(repository.message.value.orEmpty().contains("No real device"))
    }

    @Test
    fun `brightness fan speed and temperature are adjustable`() = runTest {
        val repository = SmartHomeRepository()
        repository.refresh(demo)

        val light = repository.devices.value.first { it.domain == "light" }
        repository.adjustBrightness(light, -100, demo)
        assertEquals(5, repository.devices.value.first { it.entityId == light.entityId }.brightness)

        val fan = repository.devices.value.first { it.domain == "fan" }
        repository.adjustFanSpeed(fan, 100, demo)
        assertEquals(100, repository.devices.value.first { it.entityId == fan.entityId }.fanSpeed)

        val climate = repository.devices.value.first { it.domain == "climate" }
        repository.adjustTemperature(climate, 100f, demo)
        assertEquals(30f, repository.devices.value.first { it.entityId == climate.entityId }.temperature)
    }

    @Test
    fun `automation presets update only simulated devices`() = runTest {
        val repository = SmartHomeRepository()
        repository.refresh(demo)

        repository.applyPreset(automationPresets.first { it.id == "away" }, demo)

        assertTrue(repository.devices.value.none { it.isOn })
        assertTrue(repository.message.value.orEmpty().startsWith("Demo:"))
    }

    @Test
    fun `groups split devices by domain`() = runTest {
        val repository = SmartHomeRepository()
        repository.refresh(demo)

        val labels = repository.groups().map { it.label }

        assertTrue("Lights" in labels)
        assertTrue("Fans" in labels)
        assertTrue("Climate" in labels)
        assertTrue("Plugs" in labels)
    }

    @Test
    fun `unavailable devices are not controlled`() = runTest {
        val repository = SmartHomeRepository()
        val unavailable = SmartDevice("light.x", "Missing light", "light", "unavailable")

        repository.setPower(unavailable, true, demo)

        assertFalse(repository.message.value.isNullOrBlank())
        assertTrue(repository.message.value.orEmpty().contains("unavailable"))
    }
}
