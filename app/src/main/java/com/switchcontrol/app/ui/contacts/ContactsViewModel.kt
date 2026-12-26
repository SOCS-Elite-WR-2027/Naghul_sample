package com.switchcontrol.app.ui.contacts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.switchcontrol.app.calls.Contact
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactsUiState(
    val permissionGranted: Boolean = false,
    val loading: Boolean = false,
    val contacts: List<Contact> = emptyList(),
    val error: String? = null
)

/** Loads the device contacts through the Contacts provider. */
class ContactsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ServiceLocator.contactsRepository

    private val _state = MutableStateFlow(ContactsUiState())
    val state: StateFlow<ContactsUiState> = _state.asStateFlow()

    fun refresh() {
        val granted = repository.canReadContacts()
        _state.update { it.copy(permissionGranted = granted) }
        if (!granted) {
            _state.update { it.copy(contacts = emptyList(), loading = false) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repository.loadContacts() }
                .onSuccess { contacts ->
                    _state.update { it.copy(loading = false, contacts = contacts) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.message ?: "Could not read contacts.")
                    }
                }
        }
    }
}
