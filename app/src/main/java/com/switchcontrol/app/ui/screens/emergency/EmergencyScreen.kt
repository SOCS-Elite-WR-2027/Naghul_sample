package com.switchcontrol.app.ui.screens.emergency

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.switchcontrol.app.calls.CallLauncher
import com.switchcontrol.app.calls.CallResult
import com.switchcontrol.app.calls.CallStatus
import com.switchcontrol.app.calls.SimulatedCallService
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.messages.DemoMessagingService
import com.switchcontrol.app.messages.SendResult
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.AccessibleTextField
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.launch

private val predefinedMessages = listOf(
    "I need help. This is an emergency. Please call me.",
    "I have fallen and cannot get up. Please come.",
    "I am not feeling well. Please check on me."
)

@Composable
fun EmergencyScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { ServiceLocator.messagesRepository }
    val simulatedCall = remember { SimulatedCallService() }
    val demoMessages = remember { DemoMessagingService() }
    val practiceCallStatus by simulatedCall.status.collectAsStateWithLifecycle()

    var confirmCall by remember { mutableStateOf(false) }
    var confirmMessage by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var practiceMode by remember { mutableStateOf(false) }
    var messageIndex by remember { mutableIntStateOf(0) }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    val messageText = predefinedMessages[messageIndex]
    var name by remember(settings.emergencyContactName) { mutableStateOf(settings.emergencyContactName) }
    var number by remember(settings.emergencyContactNumber) { mutableStateOf(settings.emergencyContactNumber) }

    val hasContact = settings.emergencyContactNumber.isNotBlank()
    val callPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        resultMessage = if (granted) "One-press calling is allowed." else "Call permission not granted; calls open the dialer."
    }

    val options = listOf(
        if (hasContact) "Call ${settings.emergencyContactName.ifBlank { "emergency contact" }}" else "Set emergency contact",
        "Send emergency message",
        if (editing) "Close contact editor" else "Edit emergency contact",
        "Change emergency message",
        if (practiceMode) "Practice mode: on" else "Practice mode: off"
    )

    val scanner = rememberSwitchScanner(
        itemCount = options.size,
        enabled = settings.appScanningEnabled && !confirmCall && !confirmMessage,
        settings = settings,
        labels = options,
        onSelect = { index ->
            when (index) {
                0 -> if (hasContact) confirmCall = true else editing = true
                1 -> if (hasContact) confirmMessage = true else editing = true
                2 -> editing = !editing
                3 -> messageIndex = (messageIndex + 1) % predefinedMessages.size
                4 -> practiceMode = !practiceMode
            }
        }
    )

    ScreenScaffold(title = "Emergency", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(
                    title = "Deliberate by design",
                    subtitle = "Every emergency action asks first",
                    icon = Icons.Rounded.Warning
                ) {
                    Text(
                        "A confirmation appears before anything is called or sent, and Cancel is the first option so an accidental press cannot trigger it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item { ScanStatusBar(scanner = scanner, labels = options) }

            item {
                LargeActionButton(
                    index = 0,
                    scanner = scanner,
                    label = options[0],
                    subtitle = if (hasContact) settings.emergencyContactNumber else "No contact configured yet",
                    icon = Icons.Rounded.Call,
                    onClick = { if (hasContact) confirmCall = true else editing = true },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            }

            item {
                LargeActionButton(
                    index = 1,
                    scanner = scanner,
                    label = options[1],
                    subtitle = messageText,
                    icon = Icons.Rounded.Send,
                    onClick = { if (hasContact) confirmMessage = true else editing = true }
                )
            }

            item {
                AccessibleCard(
                    index = 2,
                    scanner = scanner,
                    title = options[2],
                    subtitle = listOf(name, number).filter { it.isNotBlank() }.joinToString(" · ")
                        .ifBlank { "Name and number are stored only on this phone" },
                    icon = Icons.Rounded.Edit,
                    onClick = { editing = !editing }
                )
            }

            item {
                AccessibleCard(
                    index = 3,
                    scanner = scanner,
                    title = options[3],
                    subtitle = "Cycles through ${predefinedMessages.size} predefined messages",
                    icon = Icons.Rounded.Edit,
                    onClick = { messageIndex = (messageIndex + 1) % predefinedMessages.size }
                )
            }

            item {
                AccessibleCard(
                    index = 4,
                    scanner = scanner,
                    title = options[4],
                    subtitle = "Simulated call and local message; nothing leaves this phone",
                    icon = Icons.Rounded.Warning,
                    onClick = { practiceMode = !practiceMode }
                )
            }

            item {
                SectionCard(title = "Message preview", icon = Icons.Rounded.Send) {
                    Text(messageText, style = MaterialTheme.typography.bodyLarge)
                }
            }

            if (editing) {
                item {
                    SectionCard(title = "Emergency contact", icon = Icons.Rounded.Emergency) {
                        AccessibleTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "Contact name"
                        )
                        Spacer(Modifier.height(10.dp))
                        AccessibleTextField(
                            value = number,
                            onValueChange = { number = it },
                            label = "Phone number",
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                        )
                        Spacer(Modifier.height(12.dp))
                        BigControlButton(
                            label = "Save contact",
                            onClick = {
                                settingsViewModel.update {
                                    it.copy(
                                        emergencyContactName = name.trim(),
                                        emergencyContactNumber = number.trim()
                                    )
                                }
                                editing = false
                                resultMessage = "Emergency contact saved."
                            }
                        )
                    }
                }
            }

            if (!CallLauncher.canCallDirectly(context)) {
                item {
                    BigControlButton(
                        label = "Allow one-press calling",
                        subtitle = "Without it, calls open in your dialer",
                        onClick = { callPermission.launch(Manifest.permission.CALL_PHONE) },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (resultMessage != null) {
                item {
                    SectionCard {
                        Text(resultMessage!!, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        BigControlButton(
                            label = "Dismiss",
                            onClick = { resultMessage = null },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (practiceMode && practiceCallStatus !is CallStatus.Idle) {
                item {
                    SectionCard(title = "Practice call status", icon = Icons.Rounded.Call) {
                        Text(
                            when (val current = practiceCallStatus) {
                                CallStatus.Idle -> ""
                                is CallStatus.Active ->
                                    "Simulated call to ${current.displayName ?: current.number}. No call is being placed."

                                is CallStatus.Finished -> current.message
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        BigControlButton(
                            label = if (practiceCallStatus is CallStatus.Active) {
                                "Cancel simulated call"
                            } else {
                                "Dismiss"
                            },
                            onClick = {
                                if (practiceCallStatus is CallStatus.Active) {
                                    simulatedCall.cancel()
                                } else {
                                    simulatedCall.dismiss()
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Text(
                    "This screen calls and messages a person you choose. For public emergency services, use your phone's emergency dialer. SwitchControl cannot contact emergency services on its own.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (confirmCall) {
        SwitchActionDialog(
            title = "Call emergency contact?",
            message = "${settings.emergencyContactName.ifBlank { "Emergency contact" }} · ${settings.emergencyContactNumber}",
            options = listOf("Cancel", "Call now"),
            settings = settings,
            destructiveIndex = 1,
            onDismiss = { confirmCall = false },
            onSelect = { index ->
                confirmCall = false
                if (index == 1) {
                    if (practiceMode) {
                        simulatedCall.placeCall(
                            settings.emergencyContactNumber,
                            settings.emergencyContactName.ifBlank { null }
                        )
                        resultMessage = "Practice mode: simulated call started. Nothing was dialled."
                    } else {
                        resultMessage = when (
                            val result = CallLauncher.call(context, settings.emergencyContactNumber)
                        ) {
                            CallResult.CallStarted -> "Calling your emergency contact…"
                            CallResult.DialerOpened -> "Dialer opened. Press the call button to connect."
                            is CallResult.Failed -> result.message
                        }
                    }
                }
            }
        )
    }

    if (confirmMessage) {
        SwitchActionDialog(
            title = "Send emergency message?",
            message = "To ${settings.emergencyContactName.ifBlank { settings.emergencyContactNumber }}: \"$messageText\"",
            options = listOf("Cancel", "Send now"),
            settings = settings,
            destructiveIndex = 1,
            onDismiss = { confirmMessage = false },
            onSelect = { index ->
                confirmMessage = false
                if (index == 1) {
                    scope.launch {
                        if (practiceMode) {
                            resultMessage = when (
                                val result = demoMessages.send(
                                    settings.emergencyContactNumber,
                                    messageText
                                )
                            ) {
                                SendResult.StoredLocally ->
                                    "Practice mode: message saved locally. Nothing was sent."

                                is SendResult.Failed -> result.message
                                else -> "Practice mode: nothing was sent."
                            }
                        } else {
                            resultMessage = when (
                                val result = messages.send(
                                    settings.emergencyContactNumber,
                                    messageText
                                )
                            ) {
                                SendResult.Submitted ->
                                    "Emergency message submitted to the mobile network."

                                SendResult.OpenedMessagingApp ->
                                    "Your messaging app opened with the message ready."

                                SendResult.StoredLocally ->
                                    "Saved on this device only. Nothing was sent."

                                is SendResult.Failed -> result.message
                            }
                        }
                    }
                }
            }
        )
    }
}
