package com.switchcontrol.app.ui.screens.messages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.messages.WordAssist
import com.switchcontrol.app.messages.applyComposerKey
import com.switchcontrol.app.messages.composerActionKeys
import com.switchcontrol.app.messages.composerLetters
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.theme.Elevation
import com.switchcontrol.app.ui.theme.Radius
import com.switchcontrol.app.ui.theme.Spacing
import com.switchcontrol.app.utils.SpeechAnnouncer

private const val SuggestionSlots = 4

/**
 * On-screen keyboard driven entirely by the single-switch scanner.
 *
 * The scan order is fixed: four suggestion slots first (word predictions,
 * sentence starters, spelling fix), then an A-Z grid of five columns, then
 * Shift, Space, Delete, Speak and Done. Keeping the number of items constant
 * means typing a letter never resets the highlight to the first item.
 */
@Composable
fun MessageKeyboardDialog(
    settings: AppSettings,
    text: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val announcer = remember { SpeechAnnouncer(context) }
    DisposableEffect(Unit) {
        onDispose { announcer.release() }
    }

    var shift by remember { mutableStateOf(false) }
    val keys = remember { composerLetters + composerActionKeys }
    val suggestions = WordAssist.suggestions(text, SuggestionSlots)

    fun press(key: String) {
        when (key) {
            "Shift" -> shift = !shift
            "Speak" -> announcer.speak(
                text.ifBlank { "Nothing to speak yet." },
                rate = settings.speechRate,
                volume = settings.speechVolume
            )
            "Done" -> onDismiss()
            else -> {
                onTextChange(applyComposerKey(text, key, shift))
                if (shift && key != "Space" && key != "Delete") shift = false
            }
        }
    }

    fun selectSuggestion(index: Int) {
        suggestions.getOrNull(index)?.let { suggestion ->
            onTextChange(WordAssist.apply(text, suggestion))
        }
    }

    val labels = buildList {
        repeat(SuggestionSlots) { slot ->
            add(suggestions.getOrNull(slot)?.label ?: "No suggestion")
        }
        keys.forEach { key -> add(if (key == "Shift" && shift) "Shift on" else key) }
    }

    val scanner = rememberSwitchScanner(
        itemCount = SuggestionSlots + keys.size,
        enabled = true,
        settings = settings,
        labels = labels,
        onSelect = { index ->
            if (index < SuggestionSlots) {
                selectSuggestion(index)
            } else {
                keys.getOrNull(index - SuggestionSlots)?.let(::press)
            }
        }
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(Radius.dialog),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = Elevation.dialog
        ) {
            Column(
                modifier = Modifier
                    .padding(Spacing.xl)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Message keyboard", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = text.ifBlank { "Message is empty" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (text.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.md))
                ScanStatusBar(scanner = scanner, labels = labels)
                Spacer(Modifier.height(Spacing.md))

                Text("Suggestions", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(Spacing.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    repeat(SuggestionSlots) { slot ->
                        val suggestion = suggestions.getOrNull(slot)
                        LargeActionButton(
                            index = slot,
                            scanner = scanner,
                            label = suggestion?.label ?: "–",
                            onClick = { selectSuggestion(slot) },
                            modifier = Modifier.weight(1f),
                            enabled = suggestion != null
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.md))

                var offset = 0
                composerLetters.chunked(5).forEach { row ->
                    val start = offset
                    offset += row.size
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        row.forEachIndexed { i, key ->
                            LargeActionButton(
                                index = SuggestionSlots + start + i,
                                scanner = scanner,
                                label = if (shift) key.uppercase() else key,
                                onClick = { press(key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(Spacing.sm))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    composerActionKeys.forEachIndexed { i, key ->
                        LargeActionButton(
                            index = SuggestionSlots + composerLetters.size + i,
                            scanner = scanner,
                            label = when (key) {
                                "Shift" -> if (shift) "SHIFT" else "Shift"
                                else -> key
                            },
                            onClick = { press(key) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
