package com.switchcontrol.app.messages

/** Letters shown on the scanning keyboard, in a predictable A-Z order. */
val composerLetters: List<String> = ('a'..'z').map(Char::toString)

/** Extra keys below the letters. */
val composerActionKeys: List<String> = listOf("Shift", "Space", "Delete", "Speak", "Done")

/**
 * Applies one on-screen key to the composer text.
 *
 * Pure Kotlin so the keyboard behaviour can be unit tested without Compose.
 */
fun applyComposerKey(text: String, key: String, shift: Boolean = false): String = when (key) {
    "Space" -> if (text.isEmpty() || text.endsWith(" ")) text else "$text "
    "Delete" -> text.dropLast(1)
    else -> text + if (shift) key.uppercase() else key
}
