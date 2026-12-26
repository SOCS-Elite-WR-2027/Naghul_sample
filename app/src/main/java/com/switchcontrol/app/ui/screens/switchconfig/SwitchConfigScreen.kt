package com.switchcontrol.app.ui.screens.switchconfig

import android.view.KeyEvent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.domain.model.ScanMode
import com.switchcontrol.app.domain.model.SwitchSource
import com.switchcontrol.app.input.AssistiveInputSource
import com.switchcontrol.app.input.ExternalInputMonitor
import com.switchcontrol.app.input.InputSourceRegistry
import com.switchcontrol.app.input.SwitchCommand
import com.switchcontrol.app.input.SwitchInputGate
import com.switchcontrol.app.input.SwitchInputRouter
import com.switchcontrol.app.input.SwitchKeys
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SegmentedChoice
import com.switchcontrol.app.ui.components.SettingSlider
import com.switchcontrol.app.ui.components.StatusChip
import com.switchcontrol.app.ui.settings.SettingsViewModel
import kotlinx.coroutines.delay

@Composable
fun SwitchConfigScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    val monitor = remember(context) { ExternalInputMonitor(context) }
    val devices by monitor.devices.collectAsStateWithLifecycle()
    val lastInput by SwitchInputRouter.lastInput.collectAsStateWithLifecycle()
    val adapters = InputSourceRegistry.all()

    var listening by remember { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        monitor.start()
        onPauseOrDispose { monitor.stop() }
    }

    DisposableEffect(Unit) {
        onDispose {
            SwitchInputGate.captureSuspended = false
            SwitchInputGate.textEntryActive = false
        }
    }

    LaunchedEffect(listening) {
        if (!listening) {
            SwitchInputGate.captureSuspended = false
            return@LaunchedEffect
        }
        SwitchInputGate.captureSuspended = true
        delay(80)
        runCatching { focusRequester.requestFocus() }
        delay(10_000)
        listening = false
    }

    ScreenScaffold(title = "Switch input", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(
                title = "Your switch key",
                subtitle = "Currently ${settings.switchKeyLabel}",
                icon = Icons.Rounded.Keyboard
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .focusable()
                        .onPreviewKeyEvent { event ->
                            if (!listening) return@onPreviewKeyEvent false
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent true
                            val keyCode = event.nativeKeyEvent.keyCode
                            if (keyCode == KeyEvent.KEYCODE_BACK) {
                                listening = false
                                return@onPreviewKeyEvent false
                            }
                            val label = SwitchKeys.labelFor(keyCode)
                            settingsViewModel.update {
                                it.copy(switchKeyCode = keyCode, switchKeyLabel = label)
                            }
                            SwitchInputRouter.reportHardwareInput("Switch test", label)
                            listening = false
                            true
                        }
                        .border(
                            width = if (listening) 4.dp else 1.dp,
                            color = if (listening) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Keyboard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (listening) "Press your switch now…" else "Press to test your switch",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (listening) "Waiting up to 10 seconds. Back cancels."
                        else "Any key can be the switch: Space, Enter, a gamepad button…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
                BigControlButton(
                    label = if (listening) "Listening…" else "Detect key",
                    onClick = { listening = !listening }
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BigControlButton(
                        label = "Use Space",
                        onClick = {
                            settingsViewModel.update {
                                it.copy(switchKeyCode = KeyEvent.KEYCODE_SPACE, switchKeyLabel = "Space")
                            }
                        },
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                    BigControlButton(
                        label = "Use Enter",
                        onClick = {
                            settingsViewModel.update {
                                it.copy(switchKeyCode = KeyEvent.KEYCODE_ENTER, switchKeyLabel = "Enter")
                            }
                        },
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = lastInput?.let { "Last press: ${it.keyLabel} · ${it.sourceLabel}" }
                        ?: "No switch press seen yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(
                title = "Input source",
                subtitle = "Describes the hardware you use",
                icon = Icons.Rounded.Usb
            ) {
                SwitchSource.entries.forEach { source ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                settingsViewModel.update { it.copy(switchSource = source) }
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.switchSource == source,
                            onClick = { settingsViewModel.update { it.copy(switchSource = source) } }
                        )
                        Spacer(Modifier.width(4.dp))
                        Column(Modifier.weight(1f)) {
                            Text(source.label, style = MaterialTheme.typography.titleSmall)
                            if (source.requiresExternalHardware) {
                                Text(
                                    "Requires compatible external hardware",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    InputSourceRegistry.hardwareNote(settings.switchSource),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(
                title = "Activation",
                subtitle = "How one switch drives the scan",
                icon = Icons.Rounded.Speed
            ) {
                SegmentedChoice(
                    options = ScanMode.entries.toList(),
                    selected = settings.scanMode,
                    onSelect = { mode -> settingsViewModel.update { it.copy(scanMode = mode) } },
                    label = { if (it == ScanMode.AUTO) "Automatic" else "Manual" }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (settings.scanMode == ScanMode.AUTO) {
                        "Automatic: the highlight moves on its own; a press selects it."
                    } else {
                        "Manual: a short press moves the highlight; hold to select."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                SettingSlider(
                    title = "Debounce",
                    valueLabel = "${settings.debounceMs} ms",
                    value = settings.debounceMs.toFloat(),
                    onValueChange = { value ->
                        settingsViewModel.update { it.copy(debounceMs = value.toInt()) }
                    },
                    valueRange = ScanDefaults.MIN_DEBOUNCE_MS.toFloat()..ScanDefaults.MAX_DEBOUNCE_MS.toFloat(),
                    steps = 8
                )
                Text(
                    "Presses closer together than this are ignored to prevent accidental double activation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(
                title = "Input adapters",
                subtitle = if (adapters.isEmpty()) "None registered" else "${adapters.size} available",
                icon = Icons.Rounded.Gamepad
            ) {
                if (adapters.isEmpty()) {
                    Text(
                        "No vendor input adapters are registered. Breath and head-tap sensors need compatible hardware and drivers; the phone cannot sense them by itself.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    adapters.forEach { adapter -> InputAdapterRow(adapter) }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Unsupported adapters stay visible so you can see what is missing. Nothing here claims to talk to hardware that is not connected.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(
                title = "Connected input devices",
                subtitle = if (devices.isEmpty()) "None detected" else "${devices.size} detected",
                icon = Icons.Rounded.Gamepad
            ) {
                if (devices.isEmpty()) {
                    Text(
                        "Pair your Bluetooth switch first, or connect it with USB/OTG. It will appear here as a keyboard.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    devices.forEach { device ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (device.isGamepad) Icons.Rounded.Gamepad else Icons.Rounded.Keyboard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(device.name, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }
    }
}

/**
 * One registered input adapter with its honest connection state, the reason it
 * is unavailable, and (for simulated adapters only) test activation buttons.
 * Calibration is shown but disabled until real sensor hardware is present.
 */
@Composable
private fun InputAdapterRow(adapter: AssistiveInputSource) {
    val connected by adapter.isConnected.collectAsStateWithLifecycle()
    var lastCommand by remember(adapter.id) { mutableStateOf<String?>(null) }

    DisposableEffect(adapter.id) {
        adapter.start { command ->
            lastCommand = when (command) {
                SwitchCommand.Select -> "Select"
                SwitchCommand.Next -> "Next"
                SwitchCommand.Previous -> "Previous"
            }
        }
        onDispose { adapter.stop() }
    }

    val simulated = adapter.support.simulated
    val statusText = when {
        simulated && connected -> "Simulated · active"
        simulated -> "Simulated"
        !adapter.support.supported -> "Not supported"
        connected -> "Connected"
        else -> "Not connected"
    }
    val statusContainer = when {
        simulated -> MaterialTheme.colorScheme.tertiaryContainer
        !adapter.support.supported -> MaterialTheme.colorScheme.errorContainer
        connected -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val statusContent = when {
        simulated -> MaterialTheme.colorScheme.onTertiaryContainer
        !adapter.support.supported -> MaterialTheme.colorScheme.onErrorContainer
        connected -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Gamepad,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(adapter.label, style = MaterialTheme.typography.titleSmall)
                Text(
                    adapter.kind.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(text = statusText, containerColor = statusContainer, contentColor = statusContent)
        }
        val reason = adapter.support.reason
        if (reason != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (simulated) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { adapter.simulate(SwitchCommand.Select) }) {
                    Text("Test select")
                }
                TextButton(onClick = { adapter.simulate(SwitchCommand.Next) }) {
                    Text("Test next")
                }
                TextButton(onClick = {}, enabled = false) {
                    Text("Calibrate")
                }
            }
            Text(
                lastCommand?.let { "Last simulated activation: $it" } ?: "No test activation yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
