package com.switchcontrol.app.ui.smarthome

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.smarthome.AutomationPreset
import com.switchcontrol.app.smarthome.DeviceGroup
import com.switchcontrol.app.smarthome.SmartDevice
import com.switchcontrol.app.smarthome.SmartHomeRepository
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.launch

class SmartHomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SmartHomeRepository = ServiceLocator.smartHomeRepository

    val devices = repository.devices
    val status = repository.status
    val message = repository.message

    fun groups(): List<DeviceGroup> = repository.groups()

    fun refresh(settings: AppSettings) {
        viewModelScope.launch { repository.refresh(settings) }
    }

    fun setPower(device: SmartDevice, on: Boolean, settings: AppSettings) {
        viewModelScope.launch { repository.setPower(device, on, settings) }
    }

    fun adjustBrightness(device: SmartDevice, delta: Int, settings: AppSettings) {
        viewModelScope.launch { repository.adjustBrightness(device, delta, settings) }
    }

    fun adjustFanSpeed(device: SmartDevice, delta: Int, settings: AppSettings) {
        viewModelScope.launch { repository.adjustFanSpeed(device, delta, settings) }
    }

    fun adjustTemperature(device: SmartDevice, delta: Float, settings: AppSettings) {
        viewModelScope.launch { repository.adjustTemperature(device, delta, settings) }
    }

    fun applyPreset(preset: AutomationPreset, settings: AppSettings) {
        viewModelScope.launch { repository.applyPreset(preset, settings) }
    }

    fun clearMessage() {
        repository.clearMessage()
    }
}
