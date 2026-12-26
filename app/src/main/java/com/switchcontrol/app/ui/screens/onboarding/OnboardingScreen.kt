package com.switchcontrol.app.ui.screens.onboarding

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.input.SwitchInputRouter
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AppLogo
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.utils.formatSeconds

private data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val body: String
)

private val introPages = listOf(
    OnboardingPage(
        Icons.Rounded.TouchApp,
        "Built for one switch",
        "Use a Bluetooth switch, a keyboard key, or any device that acts like a keyboard. No gestures, no tiny targets."
    ),
    OnboardingPage(
        Icons.Rounded.Radar,
        "Automatic scanning",
        "Options light up one at a time. The highlight moves on its own at the speed you choose."
    ),
    OnboardingPage(
        Icons.Rounded.CheckCircle,
        "One press to select",
        "When the option you want is highlighted, press your switch once. A short cooldown prevents accidental double presses."
    )
)

/**
 * First-run introduction, switch calibration and completion.
 *
 * Every action is a scannable button, so the onboarding itself can be
 * completed with a single switch (or a keyboard).
 */
@Composable
fun OnboardingScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onFinish: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    val lastInput by SwitchInputRouter.lastInput.collectAsStateWithLifecycle()
    val setupPage = introPages.size
    val finishPage = setupPage + 1

    val actions: List<Pair<String, () -> Unit>> = when (index) {
        0 -> listOf(
            "Next" to { index++ },
            "Skip" to onFinish
        )

        in 1 until setupPage -> listOf(
            "Next" to { index++ },
            "Back" to { index-- }
        )

        setupPage -> listOf(
            "Switch key: ${settings.switchKeyLabel}" to {
                val useSpace = settings.switchKeyCode != KeyEvent.KEYCODE_SPACE
                settingsViewModel.update {
                    it.copy(
                        switchKeyCode = if (useSpace) KeyEvent.KEYCODE_SPACE else KeyEvent.KEYCODE_ENTER,
                        switchKeyLabel = if (useSpace) "Space" else "Enter"
                    )
                }
            },
            "Scan speed: ${formatSeconds(settings.scanIntervalMs)}" to {
                val presets = ScanDefaults.INTERVAL_PRESETS_MS
                val current = presets.indexOf(settings.scanIntervalMs).coerceAtLeast(0)
                settingsViewModel.setScanInterval(presets[(current + 1) % presets.size])
            },
            "Next" to { index++ },
            "Back" to { index-- }
        )

        else -> listOf(
            "Start using SwitchControl" to onFinish,
            "Open accessibility settings" to onOpenSettings,
            "Back" to { index-- }
        )
    }

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = true,
        settings = settings,
        labels = actions.map { it.first },
        onSelect = { selected -> actions.getOrNull(selected)?.second?.invoke() }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLogo(size = 44.dp)
            TextButton(onClick = onFinish) {
                Text("Skip")
            }
        }

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                index < setupPage -> {
                    val page = introPages[index]
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = page.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = page.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                index == setupPage -> {
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = "Test and tune",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "A keyboard key works as a switch. Press your switch (or Space/Enter) when an option is highlighted - this page is the test. Change the key and speed below.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Last switch press: ${lastInput?.keyLabel ?: "none yet"}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = "You're ready",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Switch: ${settings.switchKeyLabel} · Speed: ${formatSeconds(settings.scanIntervalMs)} · Theme: ${settings.themeMode.name.lowercase()}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "You can change every preference later in Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(finishPage + 1) { dot ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (dot == index) 12.dp else 8.dp)
                        .background(
                            if (dot == index) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            CircleShape
                        )
                )
            }
        }

        ScanStatusBar(scanner = scanner, labels = actions.map { it.first })
        Spacer(Modifier.height(10.dp))

        actions.forEachIndexed { actionIndex, action ->
            LargeActionButton(
                index = actionIndex,
                scanner = scanner,
                label = action.first,
                onClick = action.second
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
