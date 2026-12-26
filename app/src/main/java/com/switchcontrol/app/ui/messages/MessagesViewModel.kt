package com.switchcontrol.app.ui.messages

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.switchcontrol.app.messages.Conversation
import com.switchcontrol.app.messages.DemoMessagingService
import com.switchcontrol.app.messages.MessagingService
import com.switchcontrol.app.messages.SendResult
import com.switchcontrol.app.messages.SmsMessagingService
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MessagesUiState(
    val recipientNumber: String = "",
    val recipientName: String = "",
    val text: String = "",
    val conversations: List<Conversation> = emptyList(),
    val openConversation: Conversation? = null,
    val demoMode: Boolean = false,
    val sending: Boolean = false,
    val loadingThreads: Boolean = false,
    val result: String? = null
)

/**
 * Drives message composition. Delivery goes through [MessagingService], so the
 * real SMS transport and the local demo transport are interchangeable and a
 * future API backend can be added without changing the screens.
 */
class MessagesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ServiceLocator.messagesRepository
    private val smsService = SmsMessagingService(repository)
    private val demoService = DemoMessagingService()
    private var service: MessagingService = smsService

    val presets: List<String> = repository.presets

    private val _state = MutableStateFlow(MessagesUiState(text = presets.first()))
    val state: StateFlow<MessagesUiState> = _state.asStateFlow()

    fun setRecipient(number: String, name: String = "") {
        _state.update { it.copy(recipientNumber = number, recipientName = name) }
    }

    fun setText(text: String) {
        _state.update { it.copy(text = text) }
    }

    fun clearResult() {
        _state.update { it.copy(result = null) }
    }

    /** Switches between the real SMS transport and the local demo transport. */
    fun setDemoMode(enabled: Boolean) {
        if (_state.value.demoMode == enabled) return
        service = if (enabled) demoService else smsService
        _state.update {
            it.copy(
                demoMode = enabled,
                conversations = emptyList(),
                openConversation = null,
                result = if (enabled) "Demo messaging: messages stay on this device." else null
            )
        }
        loadThreads()
    }

    fun openConversation(conversation: Conversation) {
        _state.update {
            it.copy(
                recipientNumber = conversation.address,
                recipientName = conversation.displayName.orEmpty(),
                openConversation = conversation
            )
        }
    }

    fun send() {
        val snapshot = _state.value
        if (snapshot.sending) return
        viewModelScope.launch {
            _state.update { it.copy(sending = true, result = null) }
            val outcome = service.send(snapshot.recipientNumber, snapshot.text)
            val message = when (outcome) {
                SendResult.Submitted ->
                    "Message submitted to the mobile network. Delivery depends on your carrier and signal."

                SendResult.OpenedMessagingApp ->
                    "Opened your messaging app with the message ready. Press send there to deliver it."

                SendResult.StoredLocally ->
                    "Demo mode: message saved on this device only. Nothing was sent."

                is SendResult.Failed -> outcome.message
            }
            _state.update { it.copy(sending = false, result = message) }
            if (outcome == SendResult.StoredLocally) {
                val updated = demoService.conversations.value
                _state.update { current ->
                    current.copy(
                        conversations = updated,
                        openConversation = updated.firstOrNull {
                            it.address == snapshot.recipientNumber
                        }
                    )
                }
            }
        }
    }

    fun loadThreads() {
        viewModelScope.launch {
            _state.update { it.copy(loadingThreads = true, result = null) }
            val conversations = runCatching { service.loadConversations() }
                .getOrDefault(emptyList())
            _state.update {
                it.copy(
                    loadingThreads = false,
                    conversations = conversations,
                    result = if (conversations.isEmpty() && !service.isDemo) {
                        "No conversations could be read. Reading SMS may require granting permission or being the default messaging app."
                    } else {
                        null
                    }
                )
            }
        }
    }
}
