package com.switchcontrol.app.input

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Development-only input source. It never talks to real hardware: it exists so
 * the testing UI can exercise the selection path on a machine without a
 * sensor. It is always reported as unsupported and simulated, never as a
 * working breath or head-tap switch.
 */
class SimulatedSwitchAdapter private constructor(
    override val id: String,
    override val label: String,
    override val kind: InputAdapterKind,
    reason: String
) : AssistiveInputSource {

    override val support = InputAdapterSupport(
        supported = false,
        simulated = true,
        reason = reason
    )

    private val _connected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> = _connected.asStateFlow()

    private var listener: ((SwitchCommand) -> Unit)? = null

    override fun start(onCommand: (SwitchCommand) -> Unit) {
        listener = onCommand
        _connected.value = true
    }

    override fun stop() {
        listener = null
        _connected.value = false
    }

    override fun simulate(command: SwitchCommand): Boolean {
        val callback = listener ?: return false
        callback(command)
        return true
    }

    companion object {
        fun breath(): SimulatedSwitchAdapter = SimulatedSwitchAdapter(
            id = "sim-breath",
            label = "Breath switch",
            kind = InputAdapterKind.BREATH_SENSOR,
            reason = "No breath sensor detected. Real breath switches need compatible hardware and drivers."
        )

        fun headTracker(): SimulatedSwitchAdapter = SimulatedSwitchAdapter(
            id = "sim-head",
            label = "Head-tap switch",
            kind = InputAdapterKind.HEAD_TRACKER,
            reason = "No head-tap or head-movement sensor detected. Compatible hardware and drivers are required."
        )
    }
}
