package com.switchcontrol.app.messages

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordAssistTest {

    @Test
    fun `current word is what follows the last space`() {
        assertEquals("wor", WordAssist.currentWord("hello wor"))
        assertEquals("", WordAssist.currentWord("hello "))
    }

    @Test
    fun `predictions match a prefix`() {
        val predictions = WordAssist.predictions("hel")

        assertTrue("help" in predictions)
        assertTrue("hello" in predictions)
        assertTrue(predictions.all { it.startsWith("hel") })
    }

    @Test
    fun `misspelled words get a correction`() {
        val fix = WordAssist.spellingSuggestion("helo")
        assertTrue(fix == "hello" || fix == "help")
        assertNull(WordAssist.spellingSuggestion("hello"))
        assertNull(WordAssist.spellingSuggestion("xy"))
    }

    @Test
    fun `suggestions include a spelling fix`() {
        val suggestion = WordAssist.suggestions("helo")
            .first { it.kind == Suggestion.Kind.SPELLING }

        assertTrue(suggestion.insertText == "hello" || suggestion.insertText == "help")
    }

    @Test
    fun `applying a word replaces the current word`() {
        val suggestion = Suggestion("help", "help", Suggestion.Kind.WORD)

        assertEquals("hello help ", WordAssist.apply("hello hel", suggestion))
    }

    @Test
    fun `applying a sentence fills an empty composer`() {
        val sentence = Suggestion("Please call me.", "Please call me.", Suggestion.Kind.SENTENCE)

        assertEquals("Please call me.", WordAssist.apply("", sentence))
    }

    @Test
    fun `levenshtein distance is correct`() {
        assertEquals(1, WordAssist.levenshtein("hello", "helo"))
        assertEquals(3, WordAssist.levenshtein("kitten", "sitting"))
        assertEquals(0, WordAssist.levenshtein("same", "same"))
    }
}
