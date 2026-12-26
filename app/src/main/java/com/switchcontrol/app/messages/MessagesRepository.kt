package com.switchcontrol.app.messages

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** One received message thread summary. */
data class SmsThread(
    val address: String,
    val displayName: String?,
    val lastMessage: String,
    val timestamp: Long
)

sealed interface SendResult {
    /** The mobile network accepted the message for sending. */
    data object Submitted : SendResult

    /** The user's own messaging app was opened because SwitchControl cannot send. */
    data object OpenedMessagingApp : SendResult

    /** Demo mode: kept on this device only, nothing was transmitted. */
    data object StoredLocally : SendResult

    data class Failed(val message: String) : SendResult
}

/**
 * SMS integration using only public Android APIs.
 *
 * Sending uses [SmsManager] with the SEND_SMS permission and reports the real
 * result from the network's sent-receipt. Without the permission SwitchControl
 * opens the user's messaging app instead of pretending a message was sent.
 * Reading conversations is optional and needs READ_SMS (Android restricts it;
 * many stores require the app to be the default SMS handler).
 */
class MessagesRepository(private val context: Context) {

    val presets: List<String> = listOf(
        "Hello.",
        "I need help.",
        "Please call me.",
        "Thank you.",
        "I am fine."
    )

    fun canSendSms(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED

    fun canReadSms(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun loadRecentThreads(limit: Int = 30): List<SmsThread> = withContext(Dispatchers.IO) {
        if (!canReadSms()) return@withContext emptyList()
        val threads = LinkedHashMap<String, SmsThread>()
        runCatching {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val addressColumn = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyColumn = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateColumn = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
                while (cursor.moveToNext() && threads.size < limit) {
                    val address = cursor.getString(addressColumn) ?: continue
                    if (threads.containsKey(address)) continue
                    threads[address] = SmsThread(
                        address = address,
                        displayName = null,
                        lastMessage = cursor.getString(bodyColumn).orEmpty(),
                        timestamp = cursor.getLong(dateColumn)
                    )
                }
            }
        }
        threads.values.toList()
    }

    /** Sends [text] to [number], waiting for the network's sent receipt. */
    suspend fun send(number: String, text: String): SendResult {
        val trimmed = number.trim()
        if (trimmed.isEmpty()) return SendResult.Failed("Choose a contact first.")
        if (text.isBlank()) return SendResult.Failed("The message is empty.")
        if (!canSendSms()) {
            return openMessagingApp(trimmed, text)
        }
        val smsManager = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
        }.getOrNull() ?: return SendResult.Failed("This device has no SMS service.")

        return withTimeoutOrNull(30_000) {
            suspendCancellableCoroutine { continuation ->
                val action = "com.switchcontrol.app.SMS_SENT.${System.nanoTime()}"
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(receiverContext: Context?, intent: Intent?) {
                        runCatching { context.unregisterReceiver(this) }
                        if (!continuation.isActive) return
                        val result = if (resultCode == Activity.RESULT_OK) {
                            SendResult.Submitted
                        } else {
                            SendResult.Failed("The network rejected the message (code $resultCode).")
                        }
                        continuation.resume(result)
                    }
                }
                ContextCompat.registerReceiver(
                    context,
                    receiver,
                    IntentFilter(action),
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                continuation.invokeOnCancellation {
                    runCatching { context.unregisterReceiver(receiver) }
                }
                val sentIntent = PendingIntent.getBroadcast(
                    context,
                    action.hashCode(),
                    Intent(action).setPackage(context.packageName),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                runCatching {
                    val parts = smsManager.divideMessage(text)
                    if (parts.size > 1) {
                        smsManager.sendMultipartTextMessage(
                            trimmed,
                            null,
                            parts,
                            ArrayList(List(parts.size) { sentIntent }),
                            null
                        )
                    } else {
                        smsManager.sendTextMessage(trimmed, null, text, sentIntent, null)
                    }
                }.onFailure { error ->
                    runCatching { context.unregisterReceiver(receiver) }
                    if (continuation.isActive) {
                        continuation.resume(
                            SendResult.Failed(error.message ?: "The message could not be sent.")
                        )
                    }
                }
            }
        } ?: SendResult.Failed("No response from the mobile network. Check signal and try again.")
    }

    /** Honest fallback: hand the message to the user's own SMS app. */
    private fun openMessagingApp(number: String, text: String): SendResult = runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).apply {
            putExtra("sms_body", text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        SendResult.OpenedMessagingApp
    }.getOrElse { error ->
        SendResult.Failed(error.message ?: "No messaging app is available.")
    }
}
