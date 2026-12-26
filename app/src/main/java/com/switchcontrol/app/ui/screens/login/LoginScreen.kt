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
import androidx.compose.material.icons.rounded.LockOpen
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
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.PinKeypad
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.settings.SettingsViewModel

/**
 * Local sign-in screen shown at launch.
 *
 * With a PIN it asks for it (and offers a reset); without one it offers to
 * continue as a guest or to create a PIN. There is no account and no network:
 * the PIN only unlocks this device's UI.
 */
@Composable
fun LoginScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onCreatePin: () -> Unit,
    onUnlocked: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    val hasPin = settings.pinHash.isNotBlank()

    val actions = remember(hasPin) {
        if (hasPin) {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "Delete", "Unlock", "Reset app lock")
        } else {
            listOf("Continue without a PIN", "Create a PIN")
        }
    }

    fun tryUnlock() {
        if (LocalPin.verify(pin, settings.pinSalt, settings.pinHash)) {
            ProfileSession.unlocked = true
            onUnlocked()
        } else {
            error = "That PIN is not correct. Try again."
            pin = ""
        }
    }

    fun continueAsGuest() {
        ProfileSession.unlocked = true
        onUnlocked()
    }

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = settings.appScanningEnabled && !confirmReset,
        settings = settings,
        labels = actions,
        onSelect = { index ->
            if (!hasPin) {
                when (index) {
                    0 -> continueAsGuest()
                    1 -> onCreatePin()
                }
            } else {
                when {
                    index in 0..9 -> if (pin.length < LocalPin.MAX_LENGTH) {
                        pin += actions[index]
                        error = null
                    }

                    index == 10 -> pin = pin.dropLast(1)
                    index == 11 -> tryUnlock()
                    index == 12 -> confirmReset = true
                }
            }
        }
    )

    ScreenScaffold(title = "Sign in", onBack = null) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(
                    title = "Welcome back",
                    subtitle = "Local profile · no account",
                    icon = Icons.Rounded.Lock
                ) {
                    Text(
                        text = if (settings.displayName.isBlank()) {
                            "SwitchControl runs entirely on this device."
                        } else {
                            "Hi ${settings.displayName}. SwitchControl runs entirely on this device."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    if (hasPin) {
                        Text(
                            text = "•".repeat(pin.length).ifBlank { "Enter PIN" },
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${pin.length} of ${LocalPin.MAX_LENGTH} digits",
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
                    } else {
                        Text(
                            text = "No PIN is set. Continue as a guest, or create a PIN to lock the app at launch.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { ScanStatusBar(scanner = scanner, labels = actions) }

            if (hasPin) {
                item {
                    PinKeypad(
                        scanner = scanner,
                        baseIndex = 0,
                        extraLabel = "Unlock",
                        onDigit = { digit ->
                            if (pin.length < LocalPin.MAX_LENGTH) {
                                pin += digit
                                error = null
                            }
                        },
                        onDelete = { pin = pin.dropLast(1) },
                        onExtra = ::tryUnlock
                    )
                }

                item {
                    AccessibleCard(
                        index = 12,
                        scanner = scanner,
                        title = "Reset app lock",
                        subtitle = "Forgot the PIN? Removes the lock but keeps your data.",
                        icon = Icons.Rounded.LockOpen,
                        onClick = { confirmReset = true }
                    )
                }
            } else {
                item {
                    LargeActionButton(
                        index = 0,
                        scanner = scanner,
                        label = "Continue without a PIN",
                        subtitle = "Opens the app as a guest",
                        icon = Icons.Rounded.LockOpen,
                        onClick = ::continueAsGuest
                    )
                }
                item {
                    LargeActionButton(
                        index = 1,
                        scanner = scanner,
                        label = "Create a PIN",
                        subtitle = "Ask for it at launch",
                        icon = Icons.Rounded.Lock,
                        onClick = onCreatePin
                    )
                }
            }

            item {
                Text(
                    "This is a local convenience lock, not encryption. It keeps the interface closed but does not encrypt the app's files. The PIN is stored only as a salted hash.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (confirmReset) {
        SwitchActionDialog(
            title = "Reset app lock?",
            message = "The PIN will be removed and the app will open without it. Your settings and messages are kept.",
            options = listOf("Cancel", "Reset app lock"),
            settings = settings,
            destructiveIndex = 1,
            onDismiss = { confirmReset = false },
            onSelect = { index ->
                confirmReset = false
                if (index == 1) {
                    settingsViewModel.update { it.copy(pinHash = "", pinSalt = "") }
                    ProfileSession.unlocked = true
                    onUnlocked()
                }
            }
        )
    }
}
