package com.switchcontrol.app.ui.screens.help

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard

@Composable
fun HelpScreen(onBack: () -> Unit) {
    ScreenScaffold(title = "Help & tutorial", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(
                title = "Getting started",
                subtitle = "Four steps",
                icon = Icons.Rounded.HelpOutline
            ) {
                Step(1, "Pair your switch", "Bluetooth or USB/OTG. Most switches act like a keyboard.")
                Step(2, "Detect the key", "Settings → Switch input → Detect key, then press your switch.")
                Step(3, "Enable accessibility", "Settings → Accessibility service. Android asks for your consent.")
                Step(4, "Start scanning", "Open Scan controls and press your switch.")
            }

            SectionCard(title = "Inside the app") {
                Text(
                    "Every app screen shows a scanning bar when in-app scanning is on. The highlight moves automatically; press your switch to open the highlighted card. In row-column mode, the first press locks a row and the second picks an item.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SectionCard(title = "In other apps") {
                Text(
                    "With the accessibility service enabled, SwitchControl highlights real buttons and fields in any app that exposes them. Back, Home, Recents and Notifications are always included.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SectionCard(title = "Switch hardware") {
                Text(
                    "Supported today: any switch, keyboard, gamepad or breath/head-tap device that Android sees as a keyboard/HID device. Pair it in Android settings first.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    "The phone cannot sense breath or head taps by itself, and SwitchControl does not claim to. A vendor SDK can be added through the AssistiveInputSource interface.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(title = "What it cannot do") {
                Text(
                    "SwitchControl does not control the lock screen, secure password fields, some system dialogs, or apps that block accessibility. It cannot place calls or send messages without the matching Android permission, and it never bypasses a system confirmation.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SectionCard(title = "Tips for reliability") {
                Text(
                    "• Increase debounce if a switch bounces.\n• Slow the scan down if it moves too fast.\n• Turn on sound or vibration feedback as a second cue.\n• Keep the phone charged: scanning uses the CPU continuously.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun Step(number: Int, title: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 6.dp)) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text("$number. $title", style = MaterialTheme.typography.titleSmall)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
