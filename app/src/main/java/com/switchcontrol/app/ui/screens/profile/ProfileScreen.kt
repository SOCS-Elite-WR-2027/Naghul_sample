package com.switchcontrol.app.ui.screens.profile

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ThemeMode
import com.switchcontrol.app.navigation.Route
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.AccessibleTextField
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.ui.theme.Spacing
import com.switchcontrol.app.utils.formatSeconds
import com.switchcontrol.app.utils.initialsOf

private data class ProfileAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val perform: () -> Unit
)

/**
 * Local profile and a readable summary of every stored preference.
 * Only a display name is collected - no account, email or other personal data.
 */
@Composable
fun ProfileScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onNavigate: (Route) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmRemoveLock by remember { mutableStateOf(false) }

    val themeLabel = when (settings.themeMode) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }

    val actions = listOf(
        ProfileAction(
            "Save display name",
            name.ifBlank { "No name entered" },
            Icons.Rounded.Badge
        ) { settingsViewModel.update { it.copy(displayName = name.trim()) } },
        ProfileAction(
            "Appearance & accessibility",
            "Theme, text and button size, contrast, motion",
            Icons.Rounded.Palette
        ) { onNavigate(Route.Appearance) },
        ProfileAction(
            "Switch input",
            "${settings.switchKeyLabel} · ${settings.switchSource.label}",
            Icons.Rounded.TouchApp
        ) { onNavigate(Route.SwitchConfig) },
        ProfileAction(
            "Scanning",
            "${formatSeconds(settings.scanIntervalMs)} · ${settings.scanStrategy.label}",
            Icons.Rounded.Speed
        ) { onNavigate(Route.ScanSpeed) },
        ProfileAction(
            "Set or change PIN",
            if (settings.pinHash.isBlank()) "No app lock yet" else "App lock is on",
            Icons.Rounded.Lock
        ) { onNavigate(Route.PinSetup) },
        ProfileAction(
            "Remove app lock",
            if (settings.pinHash.isBlank()) "No PIN is set" else "Open the app without a PIN",
            Icons.Rounded.Lock
        ) { confirmRemoveLock = true },
        ProfileAction(
            "Lock now",
            if (settings.pinHash.isBlank()) "Set a PIN first" else "Ask for the PIN again",
            Icons.Rounded.Lock
        ) {
            if (settings.pinHash.isBlank()) onNavigate(Route.PinSetup) else onSignOut()
        },
        ProfileAction(
            "Reset profile",
            "Clears the display name and saved phrases",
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

    ScreenScaffold(title = "Profile", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = Spacing.xl,
                end = Spacing.xl,
                top = Spacing.sm,
                bottom = 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initialsOf(settings.displayName.ifBlank { "SwitchControl user" }),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.size(Spacing.lg))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = settings.displayName.ifBlank { "Your profile" },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Stored only on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Display name", icon = Icons.Rounded.Person) {
                    AccessibleTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Name",
                        supportingText = "Used for the greeting and avatar. Nothing is uploaded."
                    )
                }
            }

            item {
                SectionCard(title = "Stored preferences", icon = Icons.Rounded.Storage) {
                    SummaryRow("Switch input", "${settings.switchKeyLabel} · ${settings.switchSource.label}")
                    SummaryRow(
                        "Scanning",
                        "${formatSeconds(settings.scanIntervalMs)} · ${settings.scanStrategy.label} · ${settings.scanDirection.label}"
                    )
                    SummaryRow("Saved phrases", "${settings.customPhrases.size} custom")
                    SummaryRow("Theme", themeLabel)
                    SummaryRow("Text size", "${(settings.fontScale * 100).toInt()}%")
                    SummaryRow(
                        "Feedback",
                        listOfNotNull(
                            "Sound".takeIf { settings.soundFeedback },
                            "Vibration".takeIf { settings.vibrationFeedback },
                            "Speech".takeIf { settings.audioGuidance }
                        ).joinToString(", ").ifBlank { "Off" }
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        "These preferences are saved with Android DataStore and survive app restarts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
        }
    }

    if (confirmReset) {
        SwitchActionDialog(
            title = "Reset profile?",
            message = "The display name and every saved phrase will be cleared. Accessibility settings stay as they are.",
            options = listOf("Cancel", "Reset profile"),
            settings = settings,
            destructiveIndex = 1,
            onDismiss = { confirmReset = false },
            onSelect = { index ->
                confirmReset = false
                if (index == 1) {
                    name = ""
                    settingsViewModel.resetProfile()
                }
            }
        )
    }

    if (confirmRemoveLock) {
        SwitchActionDialog(
            title = "Remove app lock?",
            message = "The PIN will be deleted and the app will open without it. Your other settings are kept.",
            options = listOf("Cancel", "Remove app lock"),
            settings = settings,
            destructiveIndex = 1,
            onDismiss = { confirmRemoveLock = false },
            onSelect = { index ->
                confirmRemoveLock = false
                if (index == 1) {
                    settingsViewModel.update { it.copy(pinHash = "", pinSalt = "") }
                }
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}
