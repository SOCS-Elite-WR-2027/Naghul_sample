package com.switchcontrol.app.ui.screens.appearance

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.utils.formatSeconds
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.domain.model.ThemeMode
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SegmentedChoice
import com.switchcontrol.app.ui.components.SettingNavRow
import com.switchcontrol.app.ui.components.SettingSlider
import com.switchcontrol.app.ui.components.SettingToggleRow
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.utils.SpeechAnnouncer
import kotlin.math.roundToInt

private data class HighlightColor(val name: String, val argb: Long)

private val highlightColors = listOf(
    HighlightColor("Blue", 0xFF2563EB),
    HighlightColor("Teal", 0xFF14B8A6),
    HighlightColor("Amber", 0xFFF59E0B),
    HighlightColor("Red", 0xFFDC2626),
    HighlightColor("Purple", 0xFF7C3AED),
    HighlightColor("Black", 0xFF111827)
)

@Composable
fun AppearanceScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val announcer = remember(context) { SpeechAnnouncer(context) }
    DisposableEffect(Unit) {
        onDispose { announcer.release() }
    }
    val themeLabel = when (settings.themeMode) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }
    ScreenScaffold(title = "Appearance & accessibility", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "Theme", icon = Icons.Rounded.Palette) {
                SegmentedChoice(
                    options = ThemeMode.entries.toList(),
                    selected = settings.themeMode,
                    onSelect = { mode -> settingsViewModel.update { it.copy(themeMode = mode) } },
                    label = { mode ->
                        when (mode) {
                            ThemeMode.SYSTEM -> "System"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        }
                    }
                )
            }

            SectionCard(title = "Current preferences", icon = Icons.Rounded.Tune) {
                PreferenceRow("Theme", themeLabel)
                PreferenceRow("Text size", "${(settings.fontScale * 100).roundToInt()}%")
                PreferenceRow("Button size", "${(settings.buttonScale * 100).roundToInt()}%")
                PreferenceRow("Contrast", if (settings.highContrast) "High" else "Standard")
                PreferenceRow("Motion", if (settings.reducedMotion) "Reduced" else "Full")
                PreferenceRow("Scan speed", formatSeconds(settings.scanIntervalMs))
                PreferenceRow("Switch", "${settings.switchKeyLabel} · ${settings.switchSource.label}")
                PreferenceRow(
                    "Feedback",
                    listOfNotNull(
                        "Sound".takeIf { settings.soundFeedback },
                        "Vibration".takeIf { settings.vibrationFeedback },
                        "Speech".takeIf { settings.audioGuidance }
                    ).joinToString(", ").ifBlank { "Off" }
                )
            }

            SectionCard(title = "Text & controls", icon = Icons.Rounded.FormatSize) {
                SettingSlider(
                    title = "Text scale",
                    valueLabel = "${(settings.fontScale * 100).roundToInt()}%",
                    value = settings.fontScale,
                    onValueChange = { value ->
                        settingsViewModel.update { it.copy(fontScale = value) }
                    },
                    valueRange = ScanDefaults.MIN_FONT_SCALE..ScanDefaults.MAX_FONT_SCALE,
                    steps = 14
                )
                Spacer(Modifier.height(12.dp))
                SettingSlider(
                    title = "Button size",
                    valueLabel = "${(settings.buttonScale * 100).roundToInt()}%",
                    value = settings.buttonScale,
                    onValueChange = { value ->
                        settingsViewModel.update { it.copy(buttonScale = value) }
                    },
                    valueRange = ScanDefaults.MIN_BUTTON_SCALE..ScanDefaults.MAX_BUTTON_SCALE,
                    steps = 10
                )
                Text(
                    "Text and controls scale independently. Large targets never shrink below the 48dp accessibility minimum.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(title = "Contrast", icon = Icons.Rounded.Contrast) {
                SettingToggleRow(
                    title = "High contrast",
                    checked = settings.highContrast,
                    onCheckedChange = { enabled ->
                        settingsViewModel.update { it.copy(highContrast = enabled) }
                    },
                    description = "Pure black/white surfaces and a strong yellow focus colour"
                )
            }

            SectionCard(title = "Motion", icon = Icons.Rounded.Animation) {
                SettingToggleRow(
                    title = "Reduce motion",
                    checked = settings.reducedMotion,
                    onCheckedChange = { enabled ->
                        settingsViewModel.update { it.copy(reducedMotion = enabled) }
                    },
                    description = "Removes fades and transitions; content appears instantly"
                )
            }

            SectionCard(title = "Scan highlight", icon = Icons.Rounded.Palette) {
                Text("Colour", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    highlightColors.forEach { option ->
                        val selected = settings.highlightColorArgb == option.argb
                        Surface(
                            onClick = { settingsViewModel.update { it.copy(highlightColorArgb = option.argb) } },
                            shape = CircleShape,
                            color = Color(option.argb),
                            border = if (selected) {
                                BorderStroke(4.dp, MaterialTheme.colorScheme.onSurface)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .semantics {
                                    contentDescription = "${option.name} highlight colour"
                                    if (selected) stateDescription = "Selected"
                                }
                        ) {}
                    }
                }
                Spacer(Modifier.height(16.dp))
                SettingSlider(
                    title = "Thickness",
                    valueLabel = "${settings.highlightThicknessDp} dp",
                    value = settings.highlightThicknessDp.toFloat(),
                    onValueChange = { value ->
                        settingsViewModel.update { it.copy(highlightThicknessDp = value.roundToInt()) }
                    },
                    valueRange = 1f..8f,
                    steps = 6
                )
                Text(
                    "Opening the accessibility service settings enables the overlay used when scanning other apps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(title = "Feedback", icon = Icons.Rounded.VolumeUp) {
                SettingToggleRow(
                    title = "Sound feedback",
                    checked = settings.soundFeedback,
                    onCheckedChange = { enabled ->
                        settingsViewModel.update { current -> current.copy(soundFeedback = enabled) }
                    },
                    icon = Icons.Rounded.VolumeUp,
                    description = "A short tone when the highlight moves or is selected"
                )
                SettingToggleRow(
                    title = "Vibration feedback",
                    checked = settings.vibrationFeedback,
                    onCheckedChange = { enabled ->
                        settingsViewModel.update { current -> current.copy(vibrationFeedback = enabled) }
                    },
                    icon = Icons.Rounded.Vibration,
                    description = "A short haptic pulse"
                )
                SettingToggleRow(
                    title = "Audio guidance",
                    checked = settings.audioGuidance,
                    onCheckedChange = { enabled ->
                        settingsViewModel.update { current -> current.copy(audioGuidance = enabled) }
                    },
                    icon = Icons.Rounded.RecordVoiceOver,
                    description = "Speaks the label of the highlighted option"
                )
            }

            SectionCard(title = "Voice assistance", icon = Icons.Rounded.RecordVoiceOver) {
                SettingSlider(
                    title = "Speaking speed",
                    valueLabel = String.format(java.util.Locale.US, "%.1f×", settings.speechRate),
                    value = settings.speechRate,
                    onValueChange = { value ->
                        settingsViewModel.update { it.copy(speechRate = value) }
                    },
                    valueRange = ScanDefaults.MIN_SPEECH_RATE..ScanDefaults.MAX_SPEECH_RATE,
                    steps = 5
                )
                Spacer(Modifier.height(10.dp))
                SettingSlider(
                    title = "Speech volume",
                    valueLabel = "${(settings.speechVolume * 100).roundToInt()}%",
                    value = settings.speechVolume,
                    onValueChange = { value ->
                        settingsViewModel.update { it.copy(speechVolume = value) }
                    },
                    valueRange = ScanDefaults.MIN_SPEECH_VOLUME..ScanDefaults.MAX_SPEECH_VOLUME,
                    steps = 9
                )
                Spacer(Modifier.height(12.dp))
                BigControlButton(
                    label = "Preview voice",
                    icon = Icons.Rounded.RecordVoiceOver,
                    onClick = {
                        announcer.speak(
                            "This is how SwitchControl will speak.",
                            rate = settings.speechRate,
                            volume = settings.speechVolume
                        )
                    }
                )
                Spacer(Modifier.height(8.dp))
                SettingNavRow(
                    title = "System voice",
                    description = "Pick the installed voice in Android settings",
                    icon = Icons.Rounded.RecordVoiceOver,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                        }
                    }
                )
                Text(
                    "Voice output is optional. Turn spoken feedback off under Feedback; basic operation never depends on it. If no text-to-speech engine is installed, these controls stay silent.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(title = "Preview", subtitle = "How a highlighted card looks") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(
                        settings.highlightThicknessDp.dp,
                        Color(settings.highlightColorArgb)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("1", color = MaterialTheme.colorScheme.onPrimary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Highlighted option", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Thick border plus fill, never colour alone",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Label/value row used by the current-preferences summary. */
@Composable
private fun PreferenceRow(label: String, value: String) {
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
