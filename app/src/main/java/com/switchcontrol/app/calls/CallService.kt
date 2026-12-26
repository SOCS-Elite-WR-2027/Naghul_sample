package com.switchcontrol.app.calls

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the call UI should show right now. */
sealed interface CallStatus {
    data object Idle : CallStatus

    /** A call the app can still cancel (only possible for simulated calls). */
    data class Active(
        val number: String,
        val displayName: String?,
        val simulated: Boolean
    ) : CallStatus

    /** The request was handed to the system, or a simulated call ended. */
    data class Finished(
        val message: String,
        val simulated: Boolean = false
    ) : CallStatus
}

/**
 * Placement and status of calls.
 *
 * The system implementation only hands the request to Android - an app cannot
 * observe or end a real call without telecom privileges. The simulated one is
 * used in development environments without telephony so the whole UI can be
 * exercised without pretending a real call happened.
 */
interface CallService {
    val status: StateFlow<CallStatus>
    fun placeCall(number: String, displayName: String? = null)
    fun cancel()
    fun dismiss()
}

/** Uses the platform dialer. Android owns the call once it starts. */
class SystemCallService(private val context: Context) : CallService {

    private val _status = MutableStateFlow<CallStatus>(CallStatus.Idle)
    override val status: StateFlow<CallStatus> = _status.asStateFlow()

    override fun placeCall(number: String, displayName: String?) {
        val who = displayName ?: number
        _status.value = when (val result = CallLauncher.call(context, number)) {
            CallResult.CallStarted -> CallStatus.Finished(
                "Calling $who. Android takes over from here - use the system call screen to end it."
            )

            CallResult.DialerOpened -> CallStatus.Finished(
                "Dialer opened for $who. Confirm the call there."
            )

            is CallResult.Failed -> CallStatus.Finished(result.message)
        }
    }

    override fun cancel() {
        // Once Android owns the call, an app cannot end it.
        _status.value = CallStatus.Finished("Use the system call screen to end the call.")
    }

    override fun dismiss() {
        _status.value = CallStatus.Idle
    }
}

/**
 * Development stand-in when the device has no telephony integration. It never
 * contacts anyone: it shows a clearly labelled simulated call that the user can
 * cancel, so selection, confirmation and cancellation can be tested.
 */
class SimulatedCallService : CallService {

    private val _status = MutableStateFlow<CallStatus>(CallStatus.Idle)
    override val status: StateFlow<CallStatus> = _status.asStateFlow()

    override fun placeCall(number: String, displayName: String?) {
        _status.value = CallStatus.Active(
            number = number,
            displayName = displayName,
            simulated = true
        )
    }

    override fun cancel() {
        val active = _status.value as? CallStatus.Active ?: return
        _status.value = CallStatus.Finished(
            message = "Simulated call to ${active.displayName ?: active.number} cancelled.",
            simulated = true
        )
    }

    override fun dismiss() {
        _status.value = CallStatus.Idle
    }
}

/** Picks a real dialer when the device has one, otherwise a simulation. */
object CallServiceFactory {

    fun create(context: Context): CallService {
        val hasTelephony =
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
        val hasDialer = context.packageManager
            .resolveActivity(Intent(Intent.ACTION_DIAL), 0) != null
        return if (hasTelephony || hasDialer) SystemCallService(context) else SimulatedCallService()
    }
}
