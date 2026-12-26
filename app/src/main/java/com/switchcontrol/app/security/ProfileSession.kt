package com.switchcontrol.app.security

/**
 * Unlock state for the current process only. It is never persisted, so a fresh
 * launch starts locked whenever a PIN is configured.
 */
object ProfileSession {
    @Volatile
    var unlocked: Boolean = false
}
