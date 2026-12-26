package com.switchcontrol.app.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.security.LocalPin
import com.switchcontrol.app.security.ProfileSession
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.PinKeypad
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.settings.SettingsViewModel

/** Two-step PIN creation (enter, then confirm) for the optional app lock. */
@Composable
fun PinSetupScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onDone: () -> Unit,
    onCancel: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var firstEntry by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val extraLabel = if (firstEntry == null) "Continue" else "Save PIN"
    val actions = remember(extraLabel) {
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "Delete", extraLabel, "Cancel")
    }

    fun proceed() {
        if (!LocalPin.isValid(pin)) {
            error = "Use 4 to 8 digits."
            return
        }
        val first = firstEntry
        if (first == null) {
            firstEntry = pin
            pin = ""
            error = null
        } else if (first != pin) {
            error = "The PINs do not match. Enter the first PIN again."
            firstEntry = null
            pin = ""
        } else {
            val salt = LocalPin.newSalt()
            settingsViewModel.update {
                it.copy(pinSalt = salt, pinHash = LocalPin.hash(pin, salt))
            }
            ProfileSession.unlocked = true
            onDone()
        }
    }

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = settings.appScanningEnabled,
        settings = settings,
        labels = actions,
        onSelect = { index ->
            when {
                index in 0..9 -> if (pin.length < LocalPin.MAX_LENGTH) {
                    pin += actions[index]
                    error = null
                }

                index == 10 -> pin = pin.dropLast(1)
                index == 11 -> proceed()
                index == 12 -> onCancel()
            }
        }
    )

    ScreenScaffold(title = "App lock", onBack = onCancel) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(
                    title = if (firstEntry == null) "Choose a PIN" else "Confirm your PIN",
                    subtitle = "4 to 8 digits",
                    icon = Icons.Rounded.Lock
                ) {
                    Text(
                        text = "•".repeat(pin.length).ifBlank { "Enter PIN" },
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = if (firstEntry == null) {
                            "This PIN is asked for at launch. You can reset it later if you forget it."
                        } else {
                            "Enter the same PIN again to save it."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (error != null) {
                        Text(
                            text = error!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            item { ScanStatusBar(scanner = scanner, labels = actions) }

            item {
                PinKeypad(
                    scanner = scanner,
                    baseIndex = 0,
                    extraLabel = extraLabel,
                    onDigit = { digit ->
                        if (pin.length < LocalPin.MAX_LENGTH) {
                            pin += digit
                            error = null
                        }
                    },
                    onDelete = { pin = pin.dropLast(1) },
                    onExtra = ::proceed
                )
            }

            item {
                AccessibleCard(
                    index = 12,
                    scanner = scanner,
                    title = "Cancel",
                    subtitle = "Leave the PIN unchanged",
                    icon = Icons.Rounded.Lock,
                    onClick = onCancel
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "The PIN is stored only as a salted hash. This is a convenience lock, not encryption of the app's data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
