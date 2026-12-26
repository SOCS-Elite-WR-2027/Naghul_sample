package com.switchcontrol.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.domain.model.ScanStatus
import com.switchcontrol.app.domain.model.ScanUiState
import com.switchcontrol.app.navigation.Route
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.AppLogo
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.StatusChip
import com.switchcontrol.app.ui.components.SwitchStatusIndicator
import com.switchcontrol.app.ui.dashboard.DashboardViewModel
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.ui.theme.Radius
import com.switchcontrol.app.ui.theme.Sizes
import com.switchcontrol.app.ui.theme.Spacing
import com.switchcontrol.app.ui.theme.SuccessContainerLight
import com.switchcontrol.app.ui.theme.SuccessGreen
import com.switchcontrol.app.ui.theme.WarningAmber
import com.switchcontrol.app.ui.theme.WarningContainerLight
import com.switchcontrol.app.utils.formatSeconds

private data class DashboardFeature(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: Route? = null,
    val perform: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onNavigate: (Route) -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val serviceEnabled by viewModel.serviceEnabled.collectAsStateWithLifecycle()
    val lastInput by viewModel.lastInput.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    val features = remember(settings.scanIntervalMs) {
        listOf(
            DashboardFeature(
                title = "Faster scan",
                subtitle = "Now ${formatSeconds(settings.scanIntervalMs)}",
                icon = Icons.Rounded.Speed,
                perform = {
                    settingsViewModel.setScanInterval(
                        (settings.scanIntervalMs / 1.5).toLong()
                            .coerceAtLeast(ScanDefaults.MIN_INTERVAL_MS)
                    )
                }
            ),
            DashboardFeature(
                title = "Slower scan",
                subtitle = "Now ${formatSeconds(settings.scanIntervalMs)}",
                icon = Icons.Rounded.Speed,
                perform = {
                    settingsViewModel.setScanInterval(
                        (settings.scanIntervalMs * 1.5).toLong()
                            .coerceAtMost(ScanDefaults.MAX_INTERVAL_MS)
                    )
                }
            ),
            DashboardFeature("Phone calls", "Call a contact or emergency number", Icons.Rounded.Call, route = Route.Calls),
            DashboardFeature("Messages", "Preset and custom text messages", Icons.Rounded.Chat, route = Route.Messages),
            DashboardFeature("Media control", "Play, pause, next, volume", Icons.Rounded.PlayCircle, route = Route.Media),
            DashboardFeature("Smart home", "Lights, fans, AC and plugs", Icons.Rounded.Home, route = Route.SmartHome),
            DashboardFeature("Emergency", "Call for help with confirmation", Icons.Rounded.Emergency, route = Route.Emergency),
            DashboardFeature("Switch settings", "Input, scanning and accessibility", Icons.Rounded.Settings, route = Route.Settings)
        )
    }

    val scanner = rememberSwitchScanner(
        itemCount = features.size,
        enabled = settings.appScanningEnabled,
        settings = settings,
        labels = features.map { it.title },
        onSelect = { index ->
            val feature = features.getOrNull(index) ?: return@rememberSwitchScanner
            feature.route?.let(onNavigate) ?: feature.perform?.invoke()
        }
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppLogo(size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "SwitchControl",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigate(Route.Help) }) {
                        Icon(Icons.Rounded.HelpOutline, contentDescription = "Help and tutorial")
                    }
                    IconButton(onClick = { onNavigate(Route.Settings) }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                WelcomeCard(
                    serviceEnabled = serviceEnabled,
                    scanState = scanState,
                    onOpenScanControls = { onNavigate(Route.ScanControl) },
                    onToggleScanning = viewModel::toggleScanning,
                    onStopScanning = viewModel::stopScanning
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(
                        text = if (serviceEnabled) "Accessibility on" else "Accessibility off",
                        containerColor = if (serviceEnabled) SuccessContainerLight else WarningContainerLight,
                        contentColor = if (serviceEnabled) SuccessGreen else WarningAmber
                    )
                    StatusChip(
                        text = settings.switchSource.label,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SwitchStatusIndicator(
                    connected = lastInput != null,
                    sourceLabel = settings.switchKeyLabel,
                    lastInputLabel = lastInput?.let { "last press ${it.keyLabel}" }
                )
            }

            item {
                ScanStatusBar(scanner = scanner, labels = features.map { it.title })
            }

            itemsIndexed(features) { index, feature ->
                AccessibleCard(
                    index = index,
                    scanner = scanner,
                    title = feature.title,
                    subtitle = feature.subtitle,
                    icon = feature.icon,
                    onClick = {
                        feature.route?.let(onNavigate) ?: feature.perform?.invoke()
                    }
                )
            }

            item {
                Text(
                    text = if (settings.appScanningEnabled) {
                        "Press your switch when a card is highlighted to open it."
                    } else {
                        "In-app scanning is off. Turn it on in Settings, or use touch."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomeCard(
    serviceEnabled: Boolean,
    scanState: ScanUiState,
    onOpenScanControls: () -> Unit,
    onToggleScanning: () -> Unit,
    onStopScanning: () -> Unit
) {
    val statusText = when {
        !serviceEnabled -> "Setup needed"
        scanState.status == ScanStatus.SCANNING -> "Scanning other apps"
        scanState.status == ScanStatus.PAUSED -> "Scanning paused"
        else -> "Ready"
    }
    val actionLabel = when {
        !scanState.available -> "Set up scanning"
        scanState.status == ScanStatus.SCANNING -> "Pause scanning"
        scanState.status == ScanStatus.PAUSED -> "Resume scanning"
        else -> "Start scanning"
    }
    val actionIcon = when (scanState.status) {
        ScanStatus.SCANNING -> Icons.Rounded.Pause
        ScanStatus.PAUSED -> Icons.Rounded.PlayArrow
        ScanStatus.IDLE -> Icons.Rounded.TouchApp
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.dialog))
            .background(
                Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                )
            )
            .padding(Spacing.xxl)
    ) {
        Column {
            Text(
                text = "Welcome back",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = "Your phone, one press at a time",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(Modifier.height(Spacing.lg))
            StatusChip(
                text = statusText,
                containerColor = Color.White.copy(alpha = 0.18f),
                contentColor = Color.White
            )
            Spacer(Modifier.height(Spacing.lg))
            Button(
                onClick = {
                    if (scanState.available) onToggleScanning() else onOpenScanControls()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.minAction),
                shape = RoundedCornerShape(Radius.lg),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(actionIcon, contentDescription = null)
                Spacer(Modifier.width(Spacing.md))
                Text(actionLabel, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(Spacing.xs))
            Row {
                TextButton(onClick = onOpenScanControls, modifier = Modifier.weight(1f)) {
                    Text("Scan controls", color = Color.White)
                }
                if (scanState.status != ScanStatus.IDLE) {
                    TextButton(onClick = onStopScanning, modifier = Modifier.weight(1f)) {
                        Text("Stop scanning", color = Color.White)
                    }
                }
            }
        }
    }
}
