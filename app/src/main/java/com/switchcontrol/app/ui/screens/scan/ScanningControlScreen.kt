package com.switchcontrol.app.ui.screens.scan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.navigation.Route
import com.switchcontrol.app.service.ScanSession
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.ScanningControlPanel
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SettingNavRow
import com.switchcontrol.app.ui.components.StatusChip
import com.switchcontrol.app.ui.theme.SuccessContainerLight
import com.switchcontrol.app.ui.theme.SuccessGreen
import com.switchcontrol.app.ui.theme.WarningAmber
import com.switchcontrol.app.ui.theme.WarningContainerLight
import com.switchcontrol.app.utils.AccessibilityUtils
import com.switchcontrol.app.utils.formatSeconds

/**
 * Controls for the accessibility-service scanner. This screen deliberately
 * does not run the in-app scanner: the switch must drive the global scanner
 * here, so the user can practice before leaving the app.
 */
@Composable
fun ScanningControlScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenSpeed: () -> Unit
) {
    val context = LocalContext.current
    val state by ScanSession.state.collectAsStateWithLifecycle()
    var serviceEnabled by remember { mutableStateOf(AccessibilityUtils.isScanningServiceEnabled(context)) }

    LifecycleResumeEffect(Unit) {
        serviceEnabled = AccessibilityUtils.isScanningServiceEnabled(context)
        onPauseOrDispose { }
    }

    ScreenScaffold(title = "Scan controls", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (serviceEnabled) {
                        StatusChip("Accessibility on", SuccessContainerLight, SuccessGreen, icon = Icons.Rounded.Accessibility)
                    } else {
                        StatusChip("Accessibility off", WarningContainerLight, WarningAmber, icon = Icons.Rounded.Accessibility)
                    }
                    StatusChip(
                        text = "${formatSeconds(settings.scanIntervalMs)} · ${settings.scanStrategy.label}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!serviceEnabled) {
                item {
                    SectionCard(
                        title = "Enable the service first",
                        subtitle = "Android requires your explicit consent",
                        icon = Icons.Rounded.Accessibility
                    ) {
                        Text(
                            "SwitchControl can only scan other apps while its accessibility service is enabled in system settings.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        BigControlButton(
                            label = "Open accessibility setup",
                            icon = Icons.Rounded.Accessibility,
                            onClick = onOpenSetup
                        )
                    }
                }
            }

            item {
                SectionCard(
                    title = "Cross-app scanning",
                    subtitle = "Highlights elements in any app",
                    icon = Icons.Rounded.Radar
                ) {
                    ScanningControlPanel(
                        state = state,
                        onStart = { if (serviceEnabled) ScanSession.start() else onOpenSetup() },
                        onPause = { ScanSession.pause() },
                        onResume = { ScanSession.resume() },
                        onStop = { ScanSession.stop() },
                        onNext = { ScanSession.next() },
                        onSelect = { ScanSession.select() }
                    )
                }
            }

            item {
                SectionCard(title = "Tuning", icon = Icons.Rounded.Speed) {
                    SettingNavRow(
                        title = "Scanning speed and strategy",
                        description = "${formatSeconds(settings.scanIntervalMs)} · ${settings.scanStrategy.label}",
                        onClick = onOpenSpeed
                    )
                }
            }

            item {
                SectionCard(title = "How this works", icon = Icons.Rounded.Info) {
                    Text(
                        "The highlight is drawn over the current app and the switch activates the highlighted element. System Back, Home, Recents and Notifications are always part of the scan. Protected screens cannot be controlled.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Text(
                    "Buttons on this screen also work with touch, so a helper can start scanning for you.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
