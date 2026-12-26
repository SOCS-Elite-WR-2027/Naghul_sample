package com.switchcontrol.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanStrategy
import com.switchcontrol.app.input.SwitchInputRouter
import com.switchcontrol.app.navigation.Route
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.components.SwitchStatusIndicator
import com.switchcontrol.app.utils.AccessibilityUtils
import com.switchcontrol.app.utils.formatSeconds
import com.switchcontrol.app.ui.settings.SettingsViewModel

private data class SettingsAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val perform: () -> Unit
)

@Composable
fun SettingsHubScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onNavigate: (Route) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var serviceEnabled by remember { mutableStateOf(AccessibilityUtils.isScanningServiceEnabled(context)) }
    var confirmReset by remember { mutableStateOf(false) }
    val lastInput by SwitchInputRouter.lastInput.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        serviceEnabled = AccessibilityUtils.isScanningServiceEnabled(context)
        onPauseOrDispose { }
    }

    fun toggle(transform: (AppSettings) -> AppSettings) {
        settingsViewModel.update(transform)
    }

    val strategyDetail = when (settings.scanStrategy) {
        ScanStrategy.SEQUENTIAL -> "single switch"
        ScanStrategy.ROW_COLUMN -> "${settings.rowColumnColumns} columns"
        ScanStrategy.GROUP -> "${settings.groupSize} per group"
    }

    val actions = listOf(
        SettingsAction(
            "Switch input",
            "${settings.switchKeyLabel} · ${settings.switchSource.label} · debounce ${settings.debounceMs} ms",
            Icons.Rounded.Keyboard
        ) { onNavigate(Route.SwitchConfig) },
        SettingsAction(
            "Accessibility service",
            if (serviceEnabled) "Enabled · scans other apps" else "Not enabled · needed to scan other apps",
            Icons.Rounded.Accessibility
        ) { onNavigate(Route.AccessibilitySetup) },
        SettingsAction(
            "Scanning speed",
            "Highlight moves every ${formatSeconds(settings.scanIntervalMs)}",
            Icons.Rounded.Speed
        ) { onNavigate(Route.ScanSpeed) },
        SettingsAction(
            "Scan strategy",
            "${settings.scanStrategy.label} · $strategyDetail · ${settings.scanDirection.label}",
            Icons.Rounded.Radar
        ) {
            toggle {
                val next = ScanStrategy.entries[
                    (it.scanStrategy.ordinal + 1) % ScanStrategy.entries.size
                ]
                it.copy(scanStrategy = next)
            }
        },
        SettingsAction(
            "In-app scanning",
            if (settings.appScanningEnabled) "On · cards are scannable" else "Off · touch only",
            Icons.Rounded.TouchApp
        ) { toggle { it.copy(appScanningEnabled = !it.appScanningEnabled) } },
        SettingsAction(
            "Sound feedback",
            if (settings.soundFeedback) "On · tone when the highlight moves" else "Off",
            Icons.Rounded.VolumeUp
        ) { toggle { it.copy(soundFeedback = !it.soundFeedback) } },
        SettingsAction(
            "Vibration feedback",
            if (settings.vibrationFeedback) "On · haptic pulse" else "Off",
            Icons.Rounded.Vibration
        ) { toggle { it.copy(vibrationFeedback = !it.vibrationFeedback) } },
        SettingsAction(
            "Audio guidance",
            if (settings.audioGuidance) "On · speaks highlighted items" else "Off",
            Icons.Rounded.RecordVoiceOver
        ) { toggle { it.copy(audioGuidance = !it.audioGuidance) } },
        SettingsAction(
            "Profile & preferences",
            "Display name, stored preferences and profile reset",
            Icons.Rounded.Person
        ) { onNavigate(Route.Profile) },
        SettingsAction(
            "Appearance & accessibility",
            "Theme, text and button size, contrast, motion, feedback",
            Icons.Rounded.Palette
        ) { onNavigate(Route.Appearance) },
        SettingsAction(
            "Smart home connection",
            if (settings.smartHomeDemoMode) "Demo mode · simulated devices"
            else settings.smartHomeUrl.ifBlank { "Not configured" },
            Icons.Rounded.Home
        ) { onNavigate(Route.SmartHome) },
        SettingsAction(
            "Emergency contact",
            listOf(settings.emergencyContactName, settings.emergencyContactNumber)
                .filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Not configured" },
            Icons.Rounded.Emergency
        ) { onNavigate(Route.Emergency) },
        SettingsAction(
            "Help & tutorial",
            "Scanning, hardware and permissions",
            Icons.Rounded.HelpOutline
        ) { onNavigate(Route.Help) },
        SettingsAction(
            "About & privacy",
            "Version, data handling and limits",
            Icons.Rounded.Info
        ) { onNavigate(Route.About) },
        SettingsAction(
            "Reset settings",
            "Restore every preference to its default",
            Icons.Rounded.RestartAlt
        ) { confirmReset = true }
    )

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = settings.appScanningEnabled && !confirmReset,
        settings = settings,
        labels = actions.map { it.title },
        onSelect = { index -> actions.getOrNull(index)?.perform?.invoke() }
    )

    ScreenScaffold(title = "Settings", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SwitchStatusIndicator(
                    connected = lastInput != null,
                    sourceLabel = settings.switchSource.label,
                    lastInputLabel = lastInput?.keyLabel
                )
            }
            item { ScanStatusBar(scanner = scanner, labels = actions.map { it.title }) }
            itemsIndexed(actions) { index, action ->
                AccessibleCard(
                    index = index,
                    scanner = scanner,
                    title = action.title,
                    subtitle = action.subtitle,
                    icon = action.icon,
                    onClick = action.perform
                )
            }
            item {
                Text(
                    when (settings.scanStrategy) {
                        ScanStrategy.SEQUENTIAL ->
                            "Sequential scanning: the highlight visits every option in order."
                        ScanStrategy.ROW_COLUMN ->
                            "Row-column scanning: first pick a row, then an item inside it."
                        ScanStrategy.GROUP ->
                            "Group scanning: first pick a block of options, then an item inside it."
                    } + " Direction: ${settings.scanDirection.label.lowercase()}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (confirmReset) {
        SwitchActionDialog(
            title = "Reset all settings?",
            message = "Theme, scanning speed, switch key, contacts favourites and the smart-home connection will be restored to defaults. This cannot be undone.",
            options = listOf("Cancel", "Reset everything"),
            settings = settings,
            destructiveIndex = 1,
            onDismiss = { confirmReset = false },
            onSelect = { index ->
                confirmReset = false
                if (index == 1) settingsViewModel.reset()
            }
        )
    }
}
