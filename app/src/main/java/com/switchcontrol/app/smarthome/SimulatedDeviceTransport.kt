package com.switchcontrol.app.smarthome

/**
 * In-memory communication layer for simulated devices.
 *
 * It stands in for the network exactly like a real transport would: the service
 * calls it with the same operations, and it returns the updated device state.
 * Every device it produces is marked `simulated = true` so the UI can never
 * mistake it for a physical device.
 */
class SimulatedDeviceTransport {

    private var devices: List<SmartDevice> = defaultDevices()

    fun snapshot(): List<SmartDevice> = devices

    fun setPower(entityId: String, on: Boolean): SmartDevice? = update(entityId) { device ->
        when (device.domain) {
            "light" -> device.copy(
                state = if (on) "on" else "off",
                brightness = if (on) device.brightness ?: 100 else device.brightness
            )

            "fan" -> device.copy(
                state = if (on) "on" else "off",
                fanSpeed = if (on) device.fanSpeed ?: 40 else device.fanSpeed
            )

            "climate" -> device.copy(state = if (on) "heat" else "off")
            else -> device.copy(state = if (on) "on" else "off")
        }
    }

    fun setBrightness(entityId: String, percent: Int): SmartDevice? = update(entityId) {
        val value = percent.coerceIn(1, 100)
        it.copy(brightness = value, state = "on")
    }

    fun setFanSpeed(entityId: String, percent: Int): SmartDevice? = update(entityId) {
        val value = percent.coerceIn(1, 100)
        it.copy(fanSpeed = value, state = "on")
    }

    fun setTemperature(entityId: String, celsius: Float): SmartDevice? = update(entityId) {
        it.copy(temperature = celsius.coerceIn(16f, 30f), state = "heat")
    }

    /** Applies a preset action to every simulated device of [domain]. */
    fun applyDomain(domain: String, turnOn: Boolean): Int {
        var changed = 0
        devices = devices.map { device ->
            if (device.domain != domain) return@map device
            changed++
            when {
                !turnOn -> device.copy(state = "off")
                device.domain == "climate" ->
                    device.copy(state = "heat", temperature = device.temperature ?: 22f)

                device.domain == "light" ->
                    device.copy(state = "on", brightness = device.brightness ?: 100)

                device.domain == "fan" ->
                    device.copy(state = "on", fanSpeed = device.fanSpeed ?: 40)

                else -> device.copy(state = "on")
            }
        }
        return changed
    }

    private fun update(entityId: String, transform: (SmartDevice) -> SmartDevice): SmartDevice? {
        var updated: SmartDevice? = null
        devices = devices.map { device ->
            if (device.entityId == entityId) transform(device).also { updated = it } else device
        }
        return updated
    }

    private fun defaultDevices(): List<SmartDevice> = listOf(
        SmartDevice("light.living_room", "Living room light", "light", "on", simulated = true, brightness = 70),
        SmartDevice("light.bedroom", "Bedroom light", "light", "off", simulated = true, brightness = 40),
        SmartDevice("fan.ceiling", "Ceiling fan", "fan", "off", simulated = true, fanSpeed = 30),
        SmartDevice("climate.ac", "Air conditioner", "climate", "off", simulated = true, temperature = 24f),
        SmartDevice("switch.smart_plug", "Smart plug", "switch", "on", simulated = true)
    )
}
