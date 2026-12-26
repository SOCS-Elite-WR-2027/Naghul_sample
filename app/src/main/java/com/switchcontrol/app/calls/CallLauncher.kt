package com.switchcontrol.app.calls

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat

/** A contact as shown in the large call cards. */
data class Contact(
    val id: Long,
    val name: String,
    val number: String,
    val photoUri: String? = null,
    val favorite: Boolean = false
)

sealed interface CallResult {
    data object CallStarted : CallResult
    data object DialerOpened : CallResult
    data class Failed(val message: String) : CallResult
}

/**
 * Places calls through the standard Android mechanisms only. With the
 * CALL_PHONE permission the call is started directly; otherwise the system
 * dialer opens so the user still has to confirm, which the UI explains.
 */
object CallLauncher {

    fun canCallDirectly(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED

    fun call(context: Context, number: String): CallResult {
        val trimmed = number.trim()
        if (trimmed.isEmpty()) return CallResult.Failed("No phone number saved.")
        val uri = Uri.fromParts("tel", trimmed, null)
        return if (canCallDirectly(context)) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_CALL, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                CallResult.CallStarted
            }.getOrElse { error ->
                openDialer(context, uri) ?: CallResult.Failed(error.message ?: "Could not start the call.")
            }
        } else {
            openDialer(context, uri) ?: CallResult.Failed("No dialer app is available on this device.")
        }
    }

    /** Opens the dialer without a number so the user can type one. */
    fun openDialer(context: Context): CallResult = runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        CallResult.DialerOpened
    }.getOrElse { error ->
        CallResult.Failed(error.message ?: "No dialer app is available on this device.")
    }

    private fun openDialer(context: Context, uri: Uri): CallResult? = runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        CallResult.DialerOpened
    }.getOrNull()
}
