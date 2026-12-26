package com.switchcontrol.app.messages

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One message in a conversation. */
data class MessageEntry(
    val body: String,
    val timestamp: Long,
    val fromMe: Boolean
)

/** A conversation summary plus its history. */
data class Conversation(
    val address: String,
    val displayName: String? = null,
    val messages: List<MessageEntry> = emptyList()
) {
    val lastMessage: String
        get() = messages.lastOrNull()?.body.orEmpty()

    val timestamp: Long
        get() = messages.lastOrNull()?.timestamp ?: 0L
}

/**
 * Extensible messaging backend. The UI only depends on this interface, so a
 * future API (RCS, a web service, a vendor SDK) can be added without touching
 * the screens. Implementations must never claim a message was sent unless the
 * transport really accepted it.
 */
interface MessagingService {

    /** True when messages are stored locally only (demo mode). */
    val isDemo: Boolean

    /** Whether this backend can deliver a message right now. */
    val canSend: Boolean

    suspend fun send(number: String, text: String): SendResult

    suspend fun loadConversations(limit: Int = 30): List<Conversation>
}

/** Real SMS transport on top of [MessagesRepository]. */
class SmsMessagingService(private val repository: MessagesRepository) : MessagingService {

    override val isDemo: Boolean = false
    override val canSend: Boolean
        get() = repository.canSendSms()

    override suspend fun send(number: String, text: String): SendResult =
        repository.send(number, text)

    override suspend fun loadConversations(limit: Int): List<Conversation> =
        repository.loadRecentThreads(limit).map { thread ->
            Conversation(
                address = thread.address,
                displayName = thread.displayName,
                messages = listOf(
                    MessageEntry(
                        body = thread.lastMessage,
                        timestamp = thread.timestamp,
                        fromMe = false
                    )
                )
            )
        }
}

/**
 * Offline demo backend for development and for devices without SMS.
 *
 * Everything stays in memory, nothing leaves the device, and [send] returns
 * [SendResult.StoredLocally] - never [SendResult.Submitted] - so the UI cannot
 * accidentally tell the user a message was delivered.
 */
class DemoMessagingService : MessagingService {

    override val isDemo: Boolean = true
    override val canSend: Boolean = true

    private val _conversations = MutableStateFlow(seedConversations())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    override suspend fun send(number: String, text: String): SendResult {
        val address = number.trim()
        if (address.isEmpty()) return SendResult.Failed("Choose a recipient first.")
        if (text.isBlank()) return SendResult.Failed("The message is empty.")

        val entry = MessageEntry(
            body = text,
            timestamp = System.currentTimeMillis(),
            fromMe = true
        )
        val updated = _conversations.value.toMutableList()
        val index = updated.indexOfFirst { it.address == address }
        if (index >= 0) {
            updated[index] = updated[index].copy(messages = updated[index].messages + entry)
        } else {
            updated.add(0, Conversation(address = address, messages = listOf(entry)))
        }
        _conversations.value = updated
        return SendResult.StoredLocally
    }

    override suspend fun loadConversations(limit: Int): List<Conversation> =
        _conversations.value.sortedByDescending { it.timestamp }.take(limit)

    private fun seedConversations(): List<Conversation> {
        val now = System.currentTimeMillis()
        fun minutesAgo(minutes: Long) = now - minutes * 60_000
        return listOf(
            Conversation(
                address = "+1 555 010 0101",
                displayName = "Sam (demo)",
                messages = listOf(
                    MessageEntry("Hi! Are you free for lunch?", minutesAgo(35), fromMe = false),
                    MessageEntry("I can come by at noon.", minutesAgo(30), fromMe = true)
                )
            ),
            Conversation(
                address = "+1 555 010 0202",
                displayName = "Care team (demo)",
                messages = listOf(
                    MessageEntry("Your appointment is confirmed for Friday.", minutesAgo(120), fromMe = false)
                )
            ),
            Conversation(
                address = "+1 555 010 0303",
                displayName = "Jordan (demo)",
                messages = listOf(
                    MessageEntry("Thanks for your help yesterday!", minutesAgo(360), fromMe = false)
                )
            )
        )
    }
}
