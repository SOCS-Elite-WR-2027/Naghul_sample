package com.switchcontrol.app.input

/** High level intents produced by the switch. */
sealed interface SwitchCommand {
    /** Activate the currently highlighted element. */
    data object Select : SwitchCommand

    /** Move the highlight to the next element (manual scanning). */
    data object Next : SwitchCommand

    /** Move the highlight to the previous element. */
    data object Previous : SwitchCommand
}

/** Last hardware input seen, used to display the switch connection status. */
data class InputActivity(
    val sourceLabel: String,
    val keyLabel: String,
    val atElapsedRealtime: Long
)
