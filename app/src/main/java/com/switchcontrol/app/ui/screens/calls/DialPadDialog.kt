package com.switchcontrol.app.ui.screens.calls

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.theme.Elevation
import com.switchcontrol.app.ui.theme.Radius
import com.switchcontrol.app.ui.theme.Spacing

private val dialKeys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")

/**
 * Fully scannable dial pad. Every key, Delete, Call and Cancel is part of the
 * same single-switch scan, so no gesture or tiny target is required.
 */
@Composable
fun DialPadDialog(
    settings: AppSettings,
    onCall: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var number by remember { mutableStateOf("") }
    val actions = remember { dialKeys + listOf("Delete", "Call", "Cancel") }

    fun runAction(action: String) {
        when (action) {
            "Delete" -> number = number.dropLast(1)
            "Call" -> if (number.isNotBlank()) onCall(number)
            "Cancel" -> onDismiss()
            else -> number += action
        }
    }

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = true,
        settings = settings,
        labels = actions.map { action ->
            when (action) {
                "Delete" -> "Delete last digit"
                "Call" -> if (number.isBlank()) "Call" else "Call $number"
                else -> action
            }
        },
        onSelect = { index -> actions.getOrNull(index)?.let(::runAction) }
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
                Text("Dial pad", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = number.ifBlank { "Enter a number" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (number.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.md))
                ScanStatusBar(scanner = scanner, labels = actions)
                Spacer(Modifier.height(Spacing.md))

                actions.indices.chunked(3).forEach { rowIndices ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        rowIndices.forEach { index ->
                            val action = actions[index]
                            LargeActionButton(
                                index = index,
                                scanner = scanner,
                                label = action,
                                onClick = { runAction(action) },
                                modifier = Modifier.weight(1f),
                                enabled = action != "Call" || number.isNotBlank()
                            )
                        }
                        repeat(3 - rowIndices.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(Spacing.sm))
                }
            }
        }
    }
}
