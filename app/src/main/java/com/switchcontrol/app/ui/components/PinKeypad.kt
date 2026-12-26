package com.switchcontrol.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.switchcontrol.app.scanner.SwitchScannerState
import com.switchcontrol.app.ui.theme.Spacing

/**
 * Large, scannable PIN keypad.
 *
 * Scan indices are laid out sequentially from [baseIndex]: digits 1-9, then 0,
 * Delete and the caller's extra action. The caller's action list must use the
 * same order.
 */
@Composable
fun PinKeypad(
    scanner: SwitchScannerState,
    baseIndex: Int,
    extraLabel: String,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onExtra: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9").chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                row.forEach { digit ->
                    LargeActionButton(
                        index = baseIndex + digit.toInt() - 1,
                        scanner = scanner,
                        label = digit,
                        onClick = { onDigit(digit) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            LargeActionButton(
                index = baseIndex + 9,
                scanner = scanner,
                label = "0",
                onClick = { onDigit("0") },
                modifier = Modifier.weight(1f)
            )
            LargeActionButton(
                index = baseIndex + 10,
                scanner = scanner,
                label = "Delete",
                onClick = onDelete,
                modifier = Modifier.weight(1f)
            )
            LargeActionButton(
                index = baseIndex + 11,
                scanner = scanner,
                label = extraLabel,
                onClick = onExtra,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
