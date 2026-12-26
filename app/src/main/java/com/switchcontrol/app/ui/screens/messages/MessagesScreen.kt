package com.switchcontrol.app.ui.screens.messages

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.switchcontrol.app.calls.Contact
import com.switchcontrol.app.calls.ContactsRepository
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.messages.Conversation
import com.switchcontrol.app.messages.PhraseBank
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.AccessibleTextField
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.contacts.ContactsViewModel
import com.switchcontrol.app.ui.messages.MessagesViewModel
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.utils.ServiceLocator

@Composable
fun MessagesScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val viewModel: MessagesViewModel = viewModel()
    val contactsViewModel: ContactsViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val contactsState by contactsViewModel.state.collectAsStateWithLifecycle()

    var showPicker by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var keyboardOpen by remember { mutableStateOf(false) }
    var phraseQuery by remember { mutableStateOf("") }

    val contactsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { contactsViewModel.refresh() }
    val smsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LifecycleResumeEffect(Unit) {
        contactsViewModel.refresh()
        onPauseOrDispose { }
    }

    val phraseGroups = remember(settings.customPhrases, settings.favoritePhrases, phraseQuery) {
        PhraseBank.search(
            PhraseBank.groups(settings.customPhrases, settings.favoritePhrases),
            phraseQuery
        )
    }
    val phrases = remember(phraseGroups) { phraseGroups.flatMap { it.phrases } }
    val phraseCount = phrases.size
    val recipientIndex = 0
    val keyboardIndex = 1 + phraseCount
    val sendIndex = keyboardIndex + 1
    val demoIndex = sendIndex + 1
    val savePhraseIndex = demoIndex + 1
    val clearPhrasesIndex = savePhraseIndex + 1
    val favouriteIndex = clearPhrasesIndex + 1
    val messageIsFavourite = state.text.trim() in settings.favoritePhrases

    val actions = remember(phrases, state.demoMode, messageIsFavourite) {
        buildList {
            add("Choose recipient")
            phrases.forEach { add(it) }
            add("Type with keyboard")
            add("Send message")
            add(if (state.demoMode) "Demo messaging: on" else "Demo messaging: off")
            add("Save message as my phrase")
            add("Clear my phrases")
            add(if (messageIsFavourite) "Remove from favourites" else "Favourite this message")
        }
    }

    fun toggleFavourite() {
        val phrase = state.text.trim()
        if (phrase.isEmpty()) return
        settingsViewModel.update { current ->
            if (phrase in current.favoritePhrases) {
                current.copy(favoritePhrases = current.favoritePhrases - phrase)
            } else {
                current.copy(favoritePhrases = current.favoritePhrases + phrase)
            }
        }
    }

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = settings.appScanningEnabled && !showPicker && !showConfirm && !keyboardOpen,
        settings = settings,
        labels = actions,
        onSelect = { index ->
            when (index) {
                recipientIndex -> if (contactsState.permissionGranted) showPicker = true
                in 1..phraseCount -> viewModel.setText(phrases[index - 1])
                keyboardIndex -> keyboardOpen = true
                sendIndex -> {
                    if (state.recipientNumber.isBlank()) {
                        if (contactsState.permissionGranted) showPicker = true
                    } else {
                        showConfirm = true
                    }
                }
                demoIndex -> viewModel.setDemoMode(!state.demoMode)
                savePhraseIndex -> if (state.text.isNotBlank()) {
                    val phrase = state.text.trim()
                    settingsViewModel.update {
                        it.copy(customPhrases = it.customPhrases + phrase)
                    }
                }
                clearPhrasesIndex ->
                    settingsViewModel.update { it.copy(customPhrases = emptySet()) }

                favouriteIndex -> toggleFavourite()
            }
        }
    )

    fun sendMessage() {
        if (state.recipientNumber.isBlank()) {
            if (contactsState.permissionGranted) showPicker = true
        } else {
            showConfirm = true
        }
    }

    ScreenScaffold(title = "Messages", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScanStatusBar(scanner = scanner, labels = actions)
            }

            item {
                AccessibleCard(
                    index = recipientIndex,
                    scanner = scanner,
                    title = "Recipient",
                    subtitle = when {
                        state.recipientNumber.isNotBlank() ->
                            listOf(state.recipientName, state.recipientNumber)
                                .filter { it.isNotBlank() }.joinToString(" · ")

                        contactsState.permissionGranted -> "Choose from your contacts"
                        else -> "Allow contacts access, or type a number below"
                    },
                    icon = Icons.Rounded.ContactPhone,
                    onClick = { if (contactsState.permissionGranted) showPicker = true }
                )
            }

            item {
                SectionCard(title = "Or type a number", icon = Icons.Rounded.Chat) {
                    AccessibleTextField(
                        value = state.recipientNumber,
                        onValueChange = { viewModel.setRecipient(it) },
                        label = "Phone number",
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!contactsState.permissionGranted) {
                            BigControlButton(
                                label = "Allow contacts",
                                onClick = { contactsPermission.launch(Manifest.permission.READ_CONTACTS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (!state.demoMode && !ServiceLocator.messagesRepository.canSendSms()) {
                            BigControlButton(
                                label = "Allow SMS",
                                onClick = { smsPermission.launch(Manifest.permission.SEND_SMS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            var phraseIndex = 0
            phraseGroups.forEach { group ->
                item(key = "category_${group.category.name}") {
                    Text(
                        text = group.category.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                group.phrases.forEach { phrase ->
                    val index = phraseIndex
                    phraseIndex++
                    item(key = "phrase_$index") {
                        AccessibleCard(
                            index = index + 1,
                            scanner = scanner,
                            title = buildString {
                                if (phrase in settings.favoritePhrases) append("★ ")
                                if (state.text == phrase) append("✓ ")
                                append(phrase)
                            },
                            subtitle = group.category.label,
                            icon = if (state.text == phrase) Icons.Rounded.CheckCircle
                            else Icons.Rounded.Chat,
                            onClick = { viewModel.setText(phrase) }
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Custom message", icon = Icons.Rounded.Send) {
                    AccessibleTextField(
                        value = state.text,
                        onValueChange = { viewModel.setText(it) },
                        label = "Message",
                        singleLine = false,
                        supportingText = "While typing, the switch key types normally instead of scanning."
                    )
                    Spacer(Modifier.height(10.dp))
                    AccessibleTextField(
                        value = phraseQuery,
                        onValueChange = { phraseQuery = it },
                        label = "Search phrases",
                        placeholder = "Filter by words"
                    )
                }
            }

            item {
                LargeActionButton(
                    index = keyboardIndex,
                    scanner = scanner,
                    label = "Type with keyboard",
                    subtitle = "Scan-friendly A-Z keyboard",
                    icon = Icons.Rounded.Keyboard,
                    onClick = { keyboardOpen = true }
                )
            }

            item {
                LargeActionButton(
                    index = sendIndex,
                    scanner = scanner,
                    label = if (state.sending) "Sending…" else "Send message",
                    subtitle = "Asks for confirmation first",
                    icon = Icons.Rounded.Send,
                    enabled = !state.sending,
                    onClick = ::sendMessage
                )
            }

            item {
                AccessibleCard(
                    index = demoIndex,
                    scanner = scanner,
                    title = if (state.demoMode) "Demo messaging: on" else "Demo messaging: off",
                    subtitle = "Local demo conversations; nothing is sent",
                    icon = Icons.Rounded.Chat,
                    onClick = { viewModel.setDemoMode(!state.demoMode) }
                )
            }

            item {
                AccessibleCard(
                    index = savePhraseIndex,
                    scanner = scanner,
                    title = "Save message as my phrase",
                    subtitle = if (state.text.isBlank()) "Type a message first"
                    else state.text.take(60),
                    icon = Icons.Rounded.Chat,
                    onClick = {
                        if (state.text.isNotBlank()) {
                            val phrase = state.text.trim()
                            settingsViewModel.update {
                                it.copy(customPhrases = it.customPhrases + phrase)
                            }
                        }
                    }
                )
            }

            item {
                AccessibleCard(
                    index = clearPhrasesIndex,
                    scanner = scanner,
                    title = "Clear my phrases",
                    subtitle = "${settings.customPhrases.size} saved",
                    icon = Icons.Rounded.Chat,
                    onClick = {
                        settingsViewModel.update { it.copy(customPhrases = emptySet()) }
                    }
                )
            }

            item {
                AccessibleCard(
                    index = favouriteIndex,
                    scanner = scanner,
                    title = actions[favouriteIndex],
                    subtitle = state.text.ifBlank { "Type a message first" }.take(60),
                    icon = Icons.Rounded.Chat,
                    onClick = { toggleFavourite() }
                )
            }

            if (state.result != null) {
                item {
                    SectionCard {
                        Text(state.result!!, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        BigControlButton(
                            label = "Dismiss",
                            onClick = { viewModel.clearResult() },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionCard(
                    title = "Conversations",
                    subtitle = if (state.demoMode) "Local demo conversations"
                    else "Reads received SMS when allowed",
                    icon = Icons.Rounded.Chat
                ) {
                    if (state.loadingThreads) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(20.dp).width(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Reading messages…", style = MaterialTheme.typography.bodySmall)
                        }
                    } else if (state.conversations.isEmpty()) {
                        if (state.demoMode) {
                            Text(
                                "No demo conversations yet. Send a message to start one.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                "SMS history is not requested: reading the inbox is restricted and optional. Turn on Demo messaging above to explore conversations.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        state.conversations.take(5).forEach { conversation ->
                            val contact = contactsState.contacts.firstOrNull {
                                ContactsRepository.normalizeNumber(it.number) ==
                                    ContactsRepository.normalizeNumber(conversation.address)
                            }
                            ConversationRow(
                                conversation = conversation,
                                contact = contact,
                                onClick = { viewModel.openConversation(conversation) }
                            )
                        }
                    }
                }
            }

            val open = state.openConversation
            if (open != null) {
                item {
                    SectionCard(
                        title = "Conversation history",
                        subtitle = open.displayName ?: open.address,
                        icon = Icons.Rounded.Chat
                    ) {
                        open.messages.forEach { message ->
                            Text(
                                text = (if (message.fromMe) "You: " else "Them: ") + message.body,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }

            item {
                Text(
                    "Sending uses Android's SMS APIs and only reports success when the network accepts the message. Without the SMS permission your messaging app is opened instead. Demo mode never leaves this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showPicker) {
        val contacts = contactsState.contacts.take(12)
        val options = contacts.map { "${it.name} · ${it.number}" } + "Cancel"
        SwitchActionDialog(
            title = "Choose recipient",
            message = if (contacts.isEmpty()) "No contacts found. Type a number on the previous screen."
            else "Press your switch when the right contact is highlighted.",
            options = options,
            settings = settings,
            onDismiss = { showPicker = false },
            onSelect = { index ->
                showPicker = false
                contacts.getOrNull(index)?.let { contact: Contact ->
                    viewModel.setRecipient(contact.number, contact.name)
                }
            }
        )
    }

    if (showConfirm) {
        SwitchActionDialog(
            title = "Send this message?",
            message = "To ${state.recipientName.ifBlank { state.recipientNumber }}: \"${state.text}\"",
            options = listOf("Cancel", "Send"),
            settings = settings,
            onDismiss = { showConfirm = false },
            onSelect = { index ->
                showConfirm = false
                if (index == 1) viewModel.send()
            }
        )
    }

    if (keyboardOpen) {
        MessageKeyboardDialog(
            settings = settings,
            text = state.text,
            onTextChange = { viewModel.setText(it) },
            onDismiss = { keyboardOpen = false }
        )
    }
}

@Composable
private fun ConversationRow(
    conversation: Conversation,
    contact: Contact?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.Chat,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                contact?.name ?: conversation.displayName ?: conversation.address,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                conversation.lastMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Text(
            "${conversation.messages.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
