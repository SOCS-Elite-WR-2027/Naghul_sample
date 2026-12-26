package com.switchcontrol.app.scanner

/**
 * Second line of defence against accidental double activation.
 *
 * The input debouncer already rejects electrical bounce and very fast repeats,
 * but a nervous double press or a stuck switch can still deliver two distinct
 * activations in quick succession. This guard adds a cooldown on the *action*
 * itself, so a dangerous command (calling, sending a message) can never be
 * fired twice from one intended press.
 *
 * Pure Kotlin: the caller supplies a monotonic timestamp.
 */
class ActivationGuard(private val cooldownMs: Long = DEFAULT_COOLDOWN_MS) {

    private var lastActivationMs: Long? = null

    /** Returns true when an activation at [nowMs] may run. */
    fun allow(nowMs: Long): Boolean {
        val last = lastActivationMs
        if (last != null) {
            val delta = nowMs - last
            // A negative delta means the clock jumped backwards; accept rather
            // than locking the user out forever.
            if (delta in 0 until cooldownMs) return false
        }
        lastActivationMs = nowMs
        return true
    }

    fun reset() {
        lastActivationMs = null
    }

    companion object {
        const val DEFAULT_COOLDOWN_MS: Long = 700L
    }
}
