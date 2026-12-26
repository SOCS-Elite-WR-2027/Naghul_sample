package com.switchcontrol.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.domain.model.ScanStatus
import com.switchcontrol.app.domain.model.ScanUiState
import com.switchcontrol.app.scanner.ScanPhase
import com.switchcontrol.app.scanner.SwitchScannerState
import com.switchcontrol.app.ui.theme.LocalControlScale
import com.switchcontrol.app.ui.theme.Radius
import com.switchcontrol.app.ui.theme.Sizes
import com.switchcontrol.app.ui.theme.Spacing
import com.switchcontrol.app.utils.SpeechAnnouncer
import com.switchcontrol.app.utils.formatSeconds

/**
 * Large card that participates in single-switch scanning. When it is the
 * highlighted option it gets a thick border, a filled background and a spoken
 * state description, so the cue never relies on colour alone.
 */
@Composable
fun AccessibleCard(
    index: Int,
    scanner: SwitchScannerState?,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    initials: String? = null,
    highlightedColor: Color = MaterialTheme.colorScheme.primaryContainer,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val highlighted = scanner?.isHighlighted(index) == true
    val controlScale = LocalControlScale.current
    val shape = RoundedCornerShape(Radius.xl)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (highlighted) highlightedColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (highlighted) Sizes.highlightBorder else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.minCard * controlScale)
            .focusRing(shape)
            .semantics {
                role = Role.Button
                if (highlighted) stateDescription = "Highlighted"
            }
    ) {
        Column(modifier = Modifier.padding(Spacing.xl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (initials != null) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                if (highlighted) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (highlighted) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(Spacing.lg))
                } else if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                if (highlighted) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (highlighted) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(Spacing.lg))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (content != null) {
                Spacer(Modifier.height(Spacing.md))
                content()
            }
        }
    }
}

/** Large action button that also shows the scanning highlight. */
@Composable
fun LargeActionButton(
    index: Int,
    scanner: SwitchScannerState?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val highlighted = scanner?.isHighlighted(index) == true
    val controlScale = LocalControlScale.current
    val shape = RoundedCornerShape(Radius.lg)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.minAction * controlScale)
            .focusRing(shape)
            .border(
                width = if (highlighted) Sizes.highlightBorder else 0.dp,
                color = if (highlighted) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = shape
            )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(Spacing.md))
        }
        Column(Modifier.weight(1f, fill = false)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}

/**
 * Compact bar shown above scannable content: what is highlighted right now,
 * which phase (row or item) and a pause control reachable by touch too.
 */
@Composable
fun ScanStatusBar(
    scanner: SwitchScannerState,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val index = scanner.highlight.itemIndices.firstOrNull()
    val label = when {
        !scanner.enabled -> "Scanning off"
        index == null -> "Nothing to scan"
        else -> labels.getOrNull(index) ?: "Option ${index + 1}"
    }
    val phase = when (scanner.highlight.phase) {
        ScanPhase.ROW -> "Choose a row"
        ScanPhase.COLUMN -> "Choose an item"
        ScanPhase.ITEM -> "Choose an option"
    }
    val total = scanner.itemCount
    val position = index?.plus(1)
    val active = scanner.enabled && !scanner.paused
    val context = LocalContext.current
    val announcer = remember { SpeechAnnouncer(context) }
    DisposableEffect(Unit) {
        onDispose { announcer.release() }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(
                start = Spacing.lg,
                end = 6.dp,
                top = Spacing.sm,
                bottom = Spacing.md
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            if (active) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.outline,
                            CircleShape
                        )
                )
                Spacer(Modifier.width(Spacing.md))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = when {
                            !scanner.enabled -> "Scanning off"
                            scanner.paused -> "Scanning paused"
                            index == null -> "Nothing to scan"
                            else -> label
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (!scanner.enabled) {
                            "Enable scanning in Settings"
                        } else {
                            buildString {
                                append(phase)
                                append(" · every ")
                                append(formatSeconds(scanner.intervalMs))
                                if (position != null && total > 0) {
                                    append(" · $position of $total")
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { scanner.togglePause() }, enabled = scanner.enabled) {
                    Icon(
                        imageVector = if (scanner.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (scanner.paused) "Resume scanning" else "Pause scanning"
                    )
                }
                IconButton(onClick = { scanner.reset() }, enabled = scanner.enabled) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Restart scanning from the first option"
                    )
                }
                IconButton(
                    onClick = {
                        val spoken = when {
                            !scanner.enabled -> "Scanning is off."
                            scanner.paused -> "Scanning paused."
                            index == null -> "Nothing to scan."
                            else -> "Option ${index + 1} of $total: $label."
                        }
                        announcer.speak(spoken)
                    },
                    enabled = scanner.enabled
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = "Read the highlighted option aloud"
                    )
                }
            }
            if (scanner.enabled && total > 0) {
                Spacer(Modifier.height(Spacing.sm))
                LinearProgressIndicator(
                    progress = { (position ?: 0).toFloat() / total },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = Spacing.md),
                    color = if (active) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.outline,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}

/** Controls for the accessibility-service scanner that highlights other apps. */
@Composable
fun ScanningControlPanel(
    state: ScanUiState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onNext: () -> Unit,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        val statusLabel = when {
            !state.available -> "Accessibility service off"
            state.status == ScanStatus.SCANNING -> "Scanning"
            state.status == ScanStatus.PAUSED -> "Paused"
            else -> "Ready"
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (state.available) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (state.available) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(statusLabel, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.weight(1f))
            if (state.total > 0) {
                Text(
                    "${state.position} / ${state.total}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = state.currentLabel ?: if (state.available) "Nothing highlighted yet"
            else "Enable the SwitchControl accessibility service to scan other apps.",
            style = MaterialTheme.typography.bodyLarge
        )
        if (state.message != null) {
            Text(
                text = state.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(Spacing.lg))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            when {
                state.status == ScanStatus.SCANNING -> ControlTile(
                    label = "Pause",
                    icon = Icons.Rounded.Pause,
                    onClick = onPause,
                    modifier = Modifier.weight(1f)
                )

                state.status == ScanStatus.PAUSED -> ControlTile(
                    label = "Resume",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onResume,
                    modifier = Modifier.weight(1f)
                )

                else -> ControlTile(
                    label = "Start",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onStart,
                    modifier = Modifier.weight(1f),
                    enabled = state.available
                )
            }
            ControlTile(
                label = "Next",
                icon = Icons.Rounded.TouchApp,
                onClick = onNext,
                modifier = Modifier.weight(1f),
                enabled = state.available
            )
            ControlTile(
                label = "Stop",
                icon = Icons.Rounded.Stop,
                onClick = onStop,
                modifier = Modifier.weight(1f),
                enabled = state.available,
                tint = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(10.dp))
        BigControlButton(
            label = "Select highlighted",
            icon = Icons.Rounded.TouchApp,
            onClick = onSelect,
            enabled = state.available
        )
    }
}

/**
 * Dialog with deliberately large, explicit actions. Used for anything that has
 * real-world consequences (calls, SMS, emergency) so a single accidental press
 * can never trigger it.
 */
@Composable
fun AccessibleDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancel",
    destructive: Boolean = false,
    extraContent: (@Composable () -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Radius.dialog),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(message, style = MaterialTheme.typography.bodyLarge)
                if (extraContent != null) {
                    Spacer(Modifier.height(Spacing.md))
                    extraContent()
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (destructive) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, style = MaterialTheme.typography.titleSmall)
            }
        }
    )
}

/** Connection state of the single switch. */
@Composable
fun SwitchStatusIndicator(
    connected: Boolean,
    sourceLabel: String,
    lastInputLabel: String?,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    if (connected) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.outline,
                    CircleShape
                )
        )
        Spacer(Modifier.width(Spacing.sm))
        Text(
            text = buildString {
                append(if (connected) "Switch connected" else "Switch not detected")
                append(" · ")
                append(sourceLabel)
                if (lastInputLabel != null) append(" · $lastInputLabel")
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
