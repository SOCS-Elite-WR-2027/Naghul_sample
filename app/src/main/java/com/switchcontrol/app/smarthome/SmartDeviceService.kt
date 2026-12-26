package com.switchcontrol.app.smarthome

import com.switchcontrol.app.domain.model.AppSettings
import kotlinx.coroutines.flow.StateFlow

/** A logical group of devices shown together on the dashboard. */
data class DeviceGroup(val label: String, val devices: List<SmartDevice>)

/** One change an automation preset makes. */
data class PresetAction(
    val domain: String,
    val turnOn: Boolean,
    val description: String
)

data class AutomationPreset(
    val id: String,
    val label: String,
    val description: String,
    val actions: List<PresetAction>
)

val automationPresets: List<AutomationPreset> = listOf(
    AutomationPreset(
        id = "evening",
        label = "Evening",
        description = "Lights on, fan on",
        actions = listOf(
            PresetAction("light", true, "Lights on"),
            PresetAction("fan", true, "Fan on")
        )
    ),
    AutomationPreset(
        id = "away",
        label = "Away",
        description = "Everything off",
        actions = listOf(
            PresetAction("switch", false, "Plugs off"),
            PresetAction("fan", false, "Fans off"),
            PresetAction("light", false, "Lights off"),
            PresetAction("climate", false, "Climate off")
        )
    ),
    AutomationPreset(
        id = "comfort",
        label = "Comfort",
        description = "Fan on, climate on",
        actions = listOf(
            PresetAction("fan", true, "Fan on"),
            PresetAction("climate", true, "Climate on")
        )
    )
)

/** Group label used by the dashboard for a device domain. */
fun groupLabelFor(domain: String): String = when (domain) {
    "light" -> "Lights"
    "fan" -> "Fans"
    "climate" -> "Climate"
    "switch", "input_boolean" -> "Plugs"
    else -> "Other"
}

/**
 * Reusable smart-device service. The dashboard depends on this contract, so a
 * different home platform can be plugged in by writing another adapter.
 */
interface SmartDeviceService {
    val devices: StateFlow<List<SmartDevice>>
    val status: StateFlow<SmartHomeStatus>
    val message: StateFlow<String?>

    fun groups(): List<DeviceGroup>

    suspend fun refresh(settings: AppSettings)
    suspend fun setPower(device: SmartDevice, on: Boolean, settings: AppSettings)
    suspend fun adjustBrightness(device: SmartDevice, deltaPercent: Int, settings: AppSettings)
    suspend fun adjustFanSpeed(device: SmartDevice, deltaPercent: Int, settings: AppSettings)
    suspend fun adjustTemperature(device: SmartDevice, deltaCelsius: Float, settings: AppSettings)
    suspend fun applyPreset(preset: AutomationPreset, settings: AppSettings)

    fun clearMessage()
}
