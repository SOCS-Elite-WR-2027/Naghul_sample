package com.switchcontrol.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.input.SwitchInputGate
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.theme.Radius
import com.switchcontrol.app.ui.theme.Spacing

/**
 * Outlined text field that temporarily stops the switch from being captured
 * while it has focus, so Space/Enter can actually be typed. Scanning resumes
 * when the field loses focus.
 */
@Composable
fun AccessibleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    supportingText: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    DisposableEffect(Unit) {
        onDispose { SwitchInputGate.textEntryActive = false }
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(Radius.md),
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(
            onDone = {
                focusManager.clearFocus()
                SwitchInputGate.textEntryActive = false
            }
        ),
        supportingText = supportingText?.let { text -> { Text(text) } },
        trailingIcon = trailing,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { state ->
                SwitchInputGate.textEntryActive = state.isFocused
            }
    )
}

/**
 * Modal choice list that is itself single-switch scannable. Every option is a
 * large target and the chosen index is reported back. Use it for confirmations
 * of calls, messages and anything that has real-world consequences: the safe
 * option is placed first so the initial highlight is the non-destructive one.
 */
@Composable
fun SwitchActionDialog(
    title: String,
    message: String,
    options: List<String>,
    settings: AppSettings,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
    destructiveIndex: Int? = null
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(Radius.dialog),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(Spacing.xxl)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spacing.lg))

                val scanner = rememberSwitchScanner(
                    itemCount = options.size,
                    enabled = true,
                    settings = settings,
                    labels = options,
                    onSelect = onSelect
                )

                ScanStatusBar(scanner = scanner, labels = options)
                Spacer(Modifier.height(Spacing.md))
                options.forEachIndexed { index, option ->
                    val destructive = index == destructiveIndex
                    LargeActionButton(
                        index = index,
                        scanner = scanner,
                        label = option,
                        onClick = { onSelect(index) },
                        containerColor = if (destructive) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary,
                        contentColor = if (destructive) MaterialTheme.colorScheme.onError
                        else MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.height(Spacing.sm))
                }
            }
        }
    }
}
