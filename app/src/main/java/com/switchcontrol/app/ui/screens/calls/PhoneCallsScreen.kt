package com.switchcontrol.app.ui.screens.calls

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.switchcontrol.app.calls.CallLauncher
import com.switchcontrol.app.calls.CallServiceFactory
import com.switchcontrol.app.calls.CallStatus
import com.switchcontrol.app.calls.Contact
import com.switchcontrol.app.calls.ContactsRepository
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.AccessibleTextField
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.contacts.ContactsViewModel
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.utils.formatPhoneNumber
import com.switchcontrol.app.utils.initialsOf

private data class CallItem(
    val title: String,
    val subtitle: String,
    val number: String,
    val contact: Contact?
)

@Composable
fun PhoneCallsScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val contactsViewModel: ContactsViewModel = viewModel()
    val contactsState by contactsViewModel.state.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var pendingContact by remember { mutableStateOf<Contact?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var dialPadOpen by remember { mutableStateOf(false) }
    val callService = remember(context) { CallServiceFactory.create(context) }
    val callStatus by callService.status.collectAsStateWithLifecycle()

    val contactsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { contactsViewModel.refresh() }
    val callPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        message = if (granted) "One-press calling is now allowed."
        else "Call permission not granted. Calls will open the dialer."
    }

    LifecycleResumeEffect(Unit) {
        contactsViewModel.refresh()
        onPauseOrDispose { }
    }

    val favoriteKeys = remember(settings.favoriteNumbers) {
        settings.favoriteNumbers.map { ContactsRepository.normalizeNumber(it) }.toSet()
    }
    fun Contact.isFavorite() = ContactsRepository.normalizeNumber(number) in favoriteKeys

    val items = remember(contactsState.contacts, query, favoriteKeys) {
        val filtered = contactsState.contacts.filter { contact ->
            query.isBlank() ||
                contact.name.contains(query, ignoreCase = true) ||
                contact.number.contains(query)
        }
        val favourites = filtered.filter { ContactsRepository.normalizeNumber(it.number) in favoriteKeys }
        val others = filtered
            .filterNot { ContactsRepository.normalizeNumber(it.number) in favoriteKeys }
            .take(40)
        buildList {
            favourites.forEach {
                add(CallItem(it.name, "Favourite · ${it.number}", it.number, it))
            }
            others.forEach { add(CallItem(it.name, it.number, it.number, it)) }
            add(CallItem("Dial pad", "Type any number", "", null))
        }
    }

    val scanner = rememberSwitchScanner(
        itemCount = items.size,
        enabled = settings.appScanningEnabled && pendingContact == null && !dialPadOpen,
        settings = settings,
        labels = items.map { it.title },
        onSelect = { index ->
            val item = items.getOrNull(index) ?: return@rememberSwitchScanner
            if (item.contact == null) {
                dialPadOpen = true
            } else {
                pendingContact = item.contact
            }
        }
    )

    ScreenScaffold(title = "Phone calls", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(
                    title = "Contacts",
                    subtitle = if (contactsState.permissionGranted) {
                        "${contactsState.contacts.size} contacts available"
                    } else {
                        "Permission needed to show your contacts"
                    },
                    icon = Icons.Rounded.Person
                ) {
                    if (!contactsState.permissionGranted) {
                        Text(
                            "SwitchControl only reads your contacts to show them as large call cards. Nothing is copied or uploaded.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        BigControlButton(
                            label = "Allow contacts access",
                            icon = Icons.Rounded.Person,
                            onClick = { contactsPermission.launch(Manifest.permission.READ_CONTACTS) }
                        )
                    } else {
                        AccessibleTextField(
                            value = query,
                            onValueChange = { query = it },
                            label = "Search contacts",
                            placeholder = "Name or number"
                        )
                        if (!CallLauncher.canCallDirectly(context)) {
                            Spacer(Modifier.height(10.dp))
                            BigControlButton(
                                label = "Allow one-press calling",
                                subtitle = "Without it, calls open in your dialer",
                                icon = Icons.Rounded.Call,
                                onClick = { callPermission.launch(Manifest.permission.CALL_PHONE) }
                            )
                        }
                    }
                    if (contactsState.loading) {
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.height(20.dp).width(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Loading contacts…", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    contactsState.error?.let { error ->
                        Spacer(Modifier.height(8.dp))
                        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (message != null) {
                item {
                    SectionCard {
                        Text(message!!, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        BigControlButton(
                            label = "Dismiss",
                            onClick = { message = null },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (callStatus !is CallStatus.Idle) {
                item {
                    CallStatusCard(
                        status = callStatus,
                        onCancel = { callService.cancel() },
                        onDismiss = { callService.dismiss() }
                    )
                }
            }

            item {
                ScanStatusBar(scanner = scanner, labels = items.map { it.title })
            }

            itemsIndexed(items) { index, item ->
                AccessibleCard(
                    index = index,
                    scanner = scanner,
                    title = item.title,
                    subtitle = item.subtitle,
                    icon = if (item.contact == null) Icons.Rounded.Dialpad else null,
                    initials = item.contact?.name?.let { initialsOf(it) },
                    onClick = {
                        if (item.contact == null) {
                            dialPadOpen = true
                        } else {
                            pendingContact = item.contact
                        }
                    }
                )
            }

            item {
                Text(
                    "Direct calls need the phone permission. Without it Android opens the dialer so you can confirm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    val contact = pendingContact
    if (contact != null) {
        val favourite = contact.isFavorite()
        val options = listOf(
            "Cancel",
            "Call ${contact.name}",
            if (favourite) "Remove from favourites" else "Add to favourites"
        )
        SwitchActionDialog(
            title = "Call ${contact.name}?",
            message = contact.number,
            options = options,
            settings = settings,
            onDismiss = { pendingContact = null },
            onSelect = { choice ->
                when (choice) {
                    1 -> {
                        pendingContact = null
                        callService.placeCall(contact.number, contact.name)
                    }

                    2 -> {
                        pendingContact = null
                        settingsViewModel.update { current ->
                            val numbers = current.favoriteNumbers
                            if (favourite) current.copy(favoriteNumbers = numbers - contact.number)
                            else current.copy(favoriteNumbers = numbers + contact.number)
                        }
                        message = if (favourite) {
                            "${contact.name} removed from favourites."
                        } else {
                            "${contact.name} added to favourites."
                        }
                    }

                    else -> pendingContact = null
                }
            }
        )
    }

    if (dialPadOpen) {
        DialPadDialog(
            settings = settings,
            onCall = { number ->
                dialPadOpen = false
                pendingContact = Contact(
                    id = -1,
                    name = formatPhoneNumber(number),
                    number = number
                )
            },
            onDismiss = { dialPadOpen = false }
        )
    }
}

/** Shows what happened to the last call request, with cancel when possible. */
@Composable
private fun CallStatusCard(
    status: CallStatus,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    when (status) {
        CallStatus.Idle -> Unit

        is CallStatus.Active -> SectionCard(
            title = if (status.simulated) "Simulated call" else "Call in progress",
            subtitle = status.displayName ?: status.number,
            icon = Icons.Rounded.Call
        ) {
            Text(
                text = if (status.simulated) {
                    "Development simulation: no call is being placed and nobody is contacted."
                } else {
                    "Android is handling the call."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            BigControlButton(
                label = "Cancel call",
                icon = Icons.Rounded.Call,
                onClick = onCancel,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            )
        }

        is CallStatus.Finished -> SectionCard(title = "Call status", icon = Icons.Rounded.Call) {
            Text(status.message, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            BigControlButton(
                label = "Dismiss",
                onClick = onDismiss,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
