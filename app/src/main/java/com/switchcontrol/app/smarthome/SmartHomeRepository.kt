package com.switchcontrol.app.smarthome

import com.switchcontrol.app.domain.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Connection state of the smart-home dashboard. */
sealed interface SmartHomeStatus {
    data object Demo : SmartHomeStatus
    data object Loading : SmartHomeStatus
    data object Connected : SmartHomeStatus
    data class Error(val message: String) : SmartHomeStatus
}

/**
 * Owns the smart-home device list and controls.
 *
 * In demo mode (the default, and whenever no server is configured) devices come
 * from [SimulatedDeviceTransport] and every card is labelled as simulated. With
 * a configured Home Assistant server the list and the commands go through
 * [HomeAssistantDeviceAdapter]; a failed call clears stale state and reports the
 * real error instead of pretending the device changed.
 */
class SmartHomeRepository : SmartDeviceService {

    private val transport = SimulatedDeviceTransport()

    private val _devices = MutableStateFlow(transport.snapshot())
    override val devices: StateFlow<List<SmartDevice>> = _devices.asStateFlow()

    private val _status = MutableStateFlow<SmartHomeStatus>(SmartHomeStatus.Demo)
    override val status: StateFlow<SmartHomeStatus> = _status.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    override val message: StateFlow<String?> = _message.asStateFlow()

    override fun groups(): List<DeviceGroup> =
        _devices.value
            .groupBy { groupLabelFor(it.domain) }
            .map { (label, devices) -> DeviceGroup(label, devices) }

    fun isConfigured(settings: AppSettings): Boolean =
        settings.smartHomeUrl.isNotBlank() && settings.smartHomeToken.isNotBlank()

    private fun usesSimulation(settings: AppSettings): Boolean =
        settings.smartHomeDemoMode || !isConfigured(settings)

    override suspend fun refresh(settings: AppSettings) {
        if (usesSimulation(settings)) {
            _devices.value = transport.snapshot()
            _status.value = SmartHomeStatus.Demo
            return
        }
        _status.value = SmartHomeStatus.Loading
        HomeAssistantDeviceAdapter(settings).fetchDevices()
            .onSuccess { fetched ->
                _devices.value = fetched
                _status.value = SmartHomeStatus.Connected
            }
            .onFailure { error ->
                _devices.value = emptyList()
                _status.value = SmartHomeStatus.Error(
                    error.message ?: "Could not reach Home Assistant."
                )
            }
    }

    override suspend fun setPower(device: SmartDevice, on: Boolean, settings: AppSettings) {
        if (!device.isAvailable) {
            _message.value = "${device.name} is unavailable right now."
            return
        }
        if (device.simulated) {
            transport.setPower(device.entityId, on)
            _devices.value = transport.snapshot()
            _message.value = "Demo: \"${device.name}\" turned ${if (on) "on" else "off"} locally. No real device changed."
            return
        }
        HomeAssistantDeviceAdapter(settings)
            .callService(device.domain, if (on) "turn_on" else "turn_off", device.entityId)
            .onSuccess {
                refresh(settings)
                _message.value = "${device.name}: ${if (on) "turn on" else "turn off"} sent to Home Assistant."
            }
            .onFailure { error ->
                _message.value = "Could not control ${device.name}: ${error.message}"
            }
    }

    override suspend fun adjustBrightness(
        device: SmartDevice,
        deltaPercent: Int,
        settings: AppSettings
    ) {
        val target = ((device.brightness ?: 50) + deltaPercent).coerceIn(5, 100)
        if (device.simulated) {
            transport.setBrightness(device.entityId, target)
            _devices.value = transport.snapshot()
            _message.value = "Demo: brightness of \"${device.name}\" set to $target%."
            return
        }
        HomeAssistantDeviceAdapter(settings)
            .callService("light", "turn_on", device.entityId, mapOf("brightness_pct" to target))
            .onSuccess {
                refresh(settings)
                _message.value = "${device.name}: brightness set to $target%."
            }
            .onFailure { error ->
                _message.value = "Could not set brightness: ${error.message}"
            }
    }

    override suspend fun adjustFanSpeed(
        device: SmartDevice,
        deltaPercent: Int,
        settings: AppSettings
    ) {
        val target = ((device.fanSpeed ?: 50) + deltaPercent).coerceIn(1, 100)
        if (device.simulated) {
            transport.setFanSpeed(device.entityId, target)
            _devices.value = transport.snapshot()
            _message.value = "Demo: fan speed of \"${device.name}\" set to $target%."
            return
        }
        HomeAssistantDeviceAdapter(settings)
            .callService("fan", "set_percentage", device.entityId, mapOf("percentage" to target))
            .onSuccess {
                refresh(settings)
                _message.value = "${device.name}: fan speed set to $target%."
            }
            .onFailure { error ->
                _message.value = "Could not set fan speed: ${error.message}"
            }
    }

    override suspend fun adjustTemperature(
        device: SmartDevice,
        deltaCelsius: Float,
        settings: AppSettings
    ) {
        val target = ((device.temperature ?: 22f) + deltaCelsius).coerceIn(16f, 30f)
        if (device.simulated) {
            transport.setTemperature(device.entityId, target)
            _devices.value = transport.snapshot()
            _message.value = "Demo: temperature of \"${device.name}\" set to ${target.toInt()}°C."
            return
        }
        HomeAssistantDeviceAdapter(settings)
            .callService("climate", "set_temperature", device.entityId, mapOf("temperature" to target))
            .onSuccess {
                refresh(settings)
                _message.value = "${device.name}: temperature set to ${target.toInt()}°C."
            }
            .onFailure { error ->
                _message.value = "Could not set temperature: ${error.message}"
            }
    }

    override suspend fun applyPreset(preset: AutomationPreset, settings: AppSettings) {
        if (usesSimulation(settings)) {
            val changed = preset.actions.sumOf { action ->
                transport.applyDomain(action.domain, action.turnOn)
            }
            _devices.value = transport.snapshot()
            _message.value = "Demo: ${preset.label} applied to $changed simulated devices."
            return
        }
        val adapter = HomeAssistantDeviceAdapter(settings)
        var failures = 0
        preset.actions.forEach { action ->
            _devices.value.filter { it.domain == action.domain }.forEach { device ->
                adapter.callService(
                    device.domain,
                    if (action.turnOn) "turn_on" else "turn_off",
                    device.entityId
                ).onFailure { failures++ }
            }
        }
        refresh(settings)
        _message.value = if (failures == 0) {
            "${preset.label} sent to Home Assistant."
        } else {
            "${preset.label}: $failures device(s) could not be reached."
        }
    }

    override fun clearMessage() {
        _message.value = null
    }
}
