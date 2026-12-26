package com.switchcontrol.app.utils

/** Human readable time helpers used across scanning screens. */
fun formatSeconds(ms: Long): String = when {
    ms % 1000L == 0L -> "${ms / 1000} s"
    else -> String.format(java.util.Locale.US, "%.1f s", ms / 1000.0)
}

/** Formats a media position as m:ss. */
fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

/** Formats a phone number for display without changing the dialable value. */
fun formatPhoneNumber(number: String): String {
    val digits = number.filter { it.isDigit() || it == '+' }
    return if (digits.length < 7) number else number.trim()
}

/**
 * Two-letter initials used as an avatar placeholder, e.g. "Alex Smith" -> "AS".
 * Falls back to "#" when the text has no letters (a bare phone number).
 */
fun initialsOf(name: String): String {
    val initials = name.split(' ', ',', '.', '-', '_')
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { part -> part.firstOrNull()?.uppercaseChar() }
        .joinToString("")
    return if (initials.any { it.isLetter() }) initials else "#"
}
