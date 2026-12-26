package com.switchcontrol.app.ui.screens.speed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.domain.model.ScanDirection
import com.switchcontrol.app.domain.model.ScanStrategy
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SegmentedChoice
import com.switchcontrol.app.ui.components.SettingSlider
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.utils.formatSeconds
import kotlinx.coroutines.delay

@Composable
fun ScanSpeedScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    var previewIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(settings.scanIntervalMs, settings.scanDirection) {
        while (true) {
            delay(settings.scanIntervalMs)
            previewIndex = if (settings.scanDirection == ScanDirection.BACKWARD) {
                (previewIndex - 1 + 4) % 4
            } else {
                (previewIndex + 1) % 4
            }
        }
    }

    ScreenScaffold(title = "Scanning", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(
                title = "Live preview",
                subtitle = "Highlight moves every ${formatSeconds(settings.scanIntervalMs)}",
                icon = Icons.Rounded.Speed
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) { index ->
                        val highlighted = index == previewIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (highlighted) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (highlighted) {
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 72.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    if (highlighted) "Now" else "Option",
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            SectionCard(title = "Speed presets", icon = Icons.Rounded.Speed) {
                ScanDefaults.INTERVAL_PRESETS_MS.forEach { preset ->
                    val selected = settings.scanIntervalMs == preset
                    BigControlButton(
                        label = formatSeconds(preset),
                        onClick = { settingsViewModel.setScanInterval(preset) },
                        containerColor = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                }
                SettingSlider(
                    title = "Custom interval",
                    valueLabel = formatSeconds(settings.scanIntervalMs),
                    value = settings.scanIntervalMs.toFloat() / 1000f,
                    onValueChange = { seconds ->
                        settingsViewModel.setScanInterval((seconds * 1000).toLong())
                    },
                    valueRange = (ScanDefaults.MIN_INTERVAL_MS / 1000f)..(ScanDefaults.MAX_INTERVAL_MS / 1000f),
                    steps = 37
                )
            }

            SectionCard(title = "Scan strategy", icon = Icons.Rounded.Radar) {
                SegmentedChoice(
                    options = ScanStrategy.entries.toList(),
                    selected = settings.scanStrategy,
                    onSelect = { strategy -> settingsViewModel.update { it.copy(scanStrategy = strategy) } },
                    label = { it.label }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    when (settings.scanStrategy) {
                        ScanStrategy.SEQUENTIAL ->
                            "One by one: every option is highlighted in order. Simple and predictable."

                        ScanStrategy.ROW_COLUMN ->
                            "Row then item: the scanner first highlights a whole row. One press locks it, the next press picks an item. Best for grids."

                        ScanStrategy.GROUP ->
                            "Group then item: related options are highlighted as a block first, then a press picks inside the block. Fewer presses on long lists."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when (settings.scanStrategy) {
                    ScanStrategy.ROW_COLUMN -> {
                        Spacer(Modifier.height(12.dp))
                        SettingSlider(
                            title = "Columns",
                            valueLabel = "${settings.rowColumnColumns}",
                            value = settings.rowColumnColumns.toFloat(),
                            onValueChange = { value ->
                                settingsViewModel.update { it.copy(rowColumnColumns = value.toInt()) }
                            },
                            valueRange = 1f..4f,
                            steps = 2
                        )
                    }

                    ScanStrategy.GROUP -> {
                        Spacer(Modifier.height(12.dp))
                        SettingSlider(
                            title = "Items per group",
                            valueLabel = "${settings.groupSize}",
                            value = settings.groupSize.toFloat(),
                            onValueChange = { value ->
                                settingsViewModel.update { it.copy(groupSize = value.toInt()) }
                            },
                            valueRange = ScanDefaults.MIN_GROUP_SIZE.toFloat()..ScanDefaults.MAX_GROUP_SIZE.toFloat(),
                            steps = ScanDefaults.MAX_GROUP_SIZE - ScanDefaults.MIN_GROUP_SIZE - 1
                        )
                    }

                    ScanStrategy.SEQUENTIAL -> Unit
                }
                Spacer(Modifier.height(14.dp))
                Text("Direction", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                SegmentedChoice(
                    options = ScanDirection.entries.toList(),
                    selected = settings.scanDirection,
                    onSelect = { direction ->
                        settingsViewModel.update { it.copy(scanDirection = direction) }
                    },
                    label = { it.label }
                )
            }

            SectionCard(title = "Mode") {
                SegmentedChoice(
                    options = com.switchcontrol.app.domain.model.ScanMode.entries.toList(),
                    selected = settings.scanMode,
                    onSelect = { mode -> settingsViewModel.update { it.copy(scanMode = mode) } },
                    label = { mode ->
                        when (mode) {
                            com.switchcontrol.app.domain.model.ScanMode.AUTO -> "Automatic"
                            com.switchcontrol.app.domain.model.ScanMode.MANUAL -> "Manual"
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (settings.scanMode == com.switchcontrol.app.domain.model.ScanMode.AUTO) {
                        "Automatic: the highlight moves by itself; your switch selects."
                    } else {
                        "Manual: each press moves the highlight; hold the switch to select."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
