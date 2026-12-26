package com.switchcontrol.app.ui.screens.accessibility

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.StatusChip
import com.switchcontrol.app.ui.theme.SuccessContainerLight
import com.switchcontrol.app.ui.theme.SuccessGreen
import com.switchcontrol.app.ui.theme.WarningAmber
import com.switchcontrol.app.ui.theme.WarningContainerLight
import com.switchcontrol.app.utils.AccessibilityUtils

@Composable
fun AccessibilitySetupScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(AccessibilityUtils.isScanningServiceEnabled(context)) }
    var notifications by remember { mutableStateOf(AccessibilityUtils.canPostNotifications(context)) }

    LifecycleResumeEffect(Unit) {
        enabled = AccessibilityUtils.isScanningServiceEnabled(context)
        notifications = AccessibilityUtils.canPostNotifications(context)
        onPauseOrDispose { }
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notifications = granted }

    ScreenScaffold(title = "Accessibility setup", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (enabled) {
                    StatusChip(
                        "Service enabled",
                        SuccessContainerLight,
                        SuccessGreen,
                        icon = Icons.Rounded.CheckCircle
                    )
                } else {
                    StatusChip(
                        "Service off",
                        WarningContainerLight,
                        WarningAmber,
                        icon = Icons.Rounded.Warning
                    )
                }
                if (notifications) {
                    StatusChip(
                        "Notifications on",
                        SuccessContainerLight,
                        SuccessGreen,
                        icon = Icons.Rounded.Notifications
                    )
                }
            }

            SectionCard(
                title = "What the service does",
                subtitle = "Enabled by you in Android settings",
                icon = Icons.Rounded.Accessibility
            ) {
                Bullet("Reads the interactive elements of the active screen.")
                Bullet("Draws the scanning highlight as an overlay.")
                Bullet("Activates the highlighted element for you.")
                Bullet("Receives key presses from your USB/Bluetooth switch.")
                Spacer(Modifier.height(12.dp))
                BigControlButton(
                    label = if (enabled) "Open accessibility settings" else "Enable SwitchControl",
                    icon = Icons.Rounded.Accessibility,
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "In the system list, choose SwitchControl scanning and turn it on. Android shows its own confirmation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(
                title = "Scanning notification",
                subtitle = "Keeps scanning alive in other apps",
                icon = Icons.Rounded.Notifications
            ) {
                Text(
                    "The ongoing notification offers Pause, Select and Stop, reachable with your switch or touch.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!notifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Spacer(Modifier.height(12.dp))
                    BigControlButton(
                        label = "Allow notifications",
                        icon = Icons.Rounded.Notifications,
                        onClick = {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    )
                }
            }

            SectionCard(
                title = "Honest limits",
                icon = Icons.Rounded.Info
            ) {
                Bullet("Without the service, SwitchControl cannot scan other apps - only its own screens.")
                Bullet("Screens that block accessibility services (lock screen, secure fields, some dialogs) cannot be controlled.")
                Bullet("Android does not let any app control other apps arbitrarily; everything here uses the APIs you enable.")
            }

            SectionCard(title = "Privacy", icon = Icons.Rounded.Lock) {
                Text(
                    "Screen content is processed in memory and is never stored or uploaded. Settings stay on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Bullet(text: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
