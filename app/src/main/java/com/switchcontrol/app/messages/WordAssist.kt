package com.switchcontrol.app.messages

/** A scannable completion for the composer. */
data class Suggestion(
    val label: String,
    val insertText: String,
    val kind: Kind
) {
    enum class Kind { WORD, SENTENCE, SPELLING }
}

/**
 * Offline text assistance: word prediction from a small local vocabulary,
 * sentence starters and a basic spelling correction.
 *
 * Everything is a suggestion - the caller decides whether to apply it - and no
 * network or third-party service is involved.
 */
object WordAssist {

    private val vocabulary: List<String> = listOf(
        "hello", "help", "please", "thanks", "thank", "you", "call", "need", "want",
        "water", "food", "hungry", "thirsty", "tired", "toilet", "light", "home",
        "morning", "afternoon", "evening", "good", "bad", "yes", "no", "maybe",
        "mother", "father", "friend", "carer", "doctor", "nurse", "medicine",
        "pain", "safe", "unsafe", "emergency", "message", "phone", "today",
        "tomorrow", "now", "later", "more", "less", "stop", "start", "open",
        "close", "turn", "can", "could", "would", "should", "will", "am", "is",
        "are", "not", "the", "and"
    ).distinct().sorted()

    private val sentences: List<String> = listOf(
        "Hello, how are you?",
        "I need help, please.",
        "Please call me.",
        "Thank you very much.",
        "I would like some water.",
        "I am not feeling well."
    )

    /** The word being typed at the end of [text] (may be empty). */
    fun currentWord(text: String): String = text.takeLastWhile { it.isLetter() || it == '\'' }

    fun predictions(prefix: String, limit: Int = 4): List<String> {
        val word = prefix.lowercase()
        if (word.isEmpty()) return emptyList()
        return vocabulary
            .filter { it.startsWith(word) && it != word }
            .take(limit)
    }

    /** A likely correction for a misspelled word, or null. */
    fun spellingSuggestion(word: String): String? {
        val lower = word.lowercase()
        if (lower.length < 3 || lower in vocabulary) return null
        return vocabulary
            .map { candidate -> candidate to levenshtein(candidate, lower) }
            .filter { (_, distance) -> distance in 1..2 }
            .minByOrNull { (_, distance) -> distance }
            ?.first
    }

    fun suggestions(text: String, limit: Int = 4): List<Suggestion> {
        val word = currentWord(text)
        val result = LinkedHashSet<Suggestion>()

        spellingSuggestion(word)?.let { fix ->
            result += Suggestion("Fix: $fix", fix, Suggestion.Kind.SPELLING)
        }
        if (word.isEmpty() || text.endsWith(" ")) {
            sentences.filter { !text.contains(it) }.forEach { sentence ->
                result += Suggestion(sentence, sentence, Suggestion.Kind.SENTENCE)
            }
        }
        predictions(word).forEach { predicted ->
            result += Suggestion(predicted, predicted, Suggestion.Kind.WORD)
        }
        return result.take(limit)
    }

    /** Applies [suggestion] to [text], replacing the word being typed. */
    fun apply(text: String, suggestion: Suggestion): String = when (suggestion.kind) {
        Suggestion.Kind.SENTENCE ->
            if (text.isBlank()) suggestion.insertText else "$text${suggestion.insertText} "

        Suggestion.Kind.WORD, Suggestion.Kind.SPELLING ->
            text.dropLast(currentWord(text).length) + suggestion.insertText + " "
    }

    /** Standard edit distance, only ever used for short words. */
    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val current = IntArray(b.length + 1)
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(
                    previous[j] + 1,
                    current[j - 1] + 1,
                    previous[j - 1] + cost
                )
            }
            previous = current
        }
        return previous[b.length]
    }
}
