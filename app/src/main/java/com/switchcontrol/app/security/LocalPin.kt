package com.switchcontrol.app.security

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Salted PIN hashing for the optional local app lock.
 *
 * This is a convenience lock that keeps someone holding the phone out of the
 * UI. It is **not** encryption: the DataStore file itself is not encrypted, so
 * it must not be presented as protection against a determined attacker with
 * access to the device's files. The PIN is never stored, only its hash.
 *
 * Pure JVM so it can be unit tested.
 */
object LocalPin {

    const val MIN_LENGTH = 4
    const val MAX_LENGTH = 8

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt.toByteArray(Charsets.UTF_8))
        digest.update(pin.toByteArray(Charsets.UTF_8))
        return digest.digest().toHex()
    }

    fun isValid(pin: String): Boolean =
        pin.length in MIN_LENGTH..MAX_LENGTH && pin.all { it.isDigit() }

    fun verify(pin: String, salt: String, expectedHash: String): Boolean =
        expectedHash.isNotBlank() && salt.isNotBlank() &&
            MessageDigest.isEqual(
                hash(pin, salt).toByteArray(Charsets.UTF_8),
                expectedHash.toByteArray(Charsets.UTF_8)
            )

    private fun ByteArray.toHex(): String =
        joinToString("") { byte -> "%02x".format(byte) }
}
