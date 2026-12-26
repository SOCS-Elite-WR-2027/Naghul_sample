package com.switchcontrol.app.input

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Description of a keyboard-like input device (switches emulate keyboards). */
data class InputDeviceSummary(
    val id: Int,
    val name: String,
    val isKeyboard: Boolean,
    val isGamepad: Boolean
)

/**
 * Lists keyboard/gamepad style input devices. A USB or Bluetooth switch is
 * typically reported as a keyboard, which is also why scanning listens to key
 * events rather than to a vendor specific API.
 */
class ExternalInputMonitor(context: Context) {

    private val inputManager: InputManager? =
        context.applicationContext.getSystemService(InputManager::class.java)

    private val _devices = MutableStateFlow<List<InputDeviceSummary>>(emptyList())
    val devices: StateFlow<List<InputDeviceSummary>> = _devices.asStateFlow()

    private var listening = false

    private val listener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refresh()
        override fun onInputDeviceRemoved(deviceId: Int) = refresh()
        override fun onInputDeviceChanged(deviceId: Int) = refresh()
    }

    fun start() {
        if (listening) return
        runCatching { inputManager?.registerInputDeviceListener(listener, null) }
        listening = true
        refresh()
    }

    fun stop() {
        if (!listening) return
        runCatching { inputManager?.unregisterInputDeviceListener(listener) }
        listening = false
    }

    fun refresh() {
        val manager = inputManager ?: return
        _devices.value = manager.inputDeviceIds.toList()
            .mapNotNull { id -> runCatching { manager.getInputDevice(id) }.getOrNull() }
            .map { device ->
                InputDeviceSummary(
                    id = device.id,
                    name = device.name ?: "Input device",
                    isKeyboard = device.sources and InputDevice.SOURCE_KEYBOARD == InputDevice.SOURCE_KEYBOARD,
                    isGamepad = device.sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD
                )
            }
            .filter { it.isKeyboard || it.isGamepad }
    }
}
