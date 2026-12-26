package com.switchcontrol.app.input

/**
 * Time based de-duplication for switch activations. A physical switch can
 * bounce or repeat, and a user may press twice by accident; only the first
 * activation inside the window is accepted.
 *
 * Pure Kotlin so it is unit tested on the JVM.
 */
class Debouncer(val windowMs: Long) {

    private var lastAcceptedMs: Long? = null

    /** Returns true when an activation at [nowMs] should be handled. */
    fun shouldAccept(nowMs: Long): Boolean {
        val last = lastAcceptedMs
        if (last != null) {
            val delta = nowMs - last
            if (delta in 0 until windowMs) return false
        }
        lastAcceptedMs = nowMs
        return true
    }

    fun reset() {
        lastAcceptedMs = null
    }
}
