package com.switchcontrol.app.messages

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhraseBankTest {

    @Test
    fun `groups include the standard categories`() {
        val categories = PhraseBank.groups().map { it.category }

        assertTrue(PhraseCategory.GREETINGS in categories)
        assertTrue(PhraseCategory.HELP in categories)
        assertTrue(PhraseCategory.EMERGENCY in categories)
        assertTrue(PhraseCategory.DAILY_NEEDS in categories)
        assertFalse(PhraseCategory.MY_PHRASES in categories)
    }

    @Test
    fun `custom phrases get their own group`() {
        val groups = PhraseBank.groups(setOf("More water."))

        assertEquals(PhraseCategory.MY_PHRASES, groups.last().category)
        assertEquals(listOf("More water."), groups.last().phrases)
    }

    @Test
    fun `favourites are lifted to the top without duplicates`() {
        val groups = PhraseBank.groups(favorites = setOf("Hello."))

        assertEquals(PhraseCategory.FAVOURITES, groups.first().category)
        assertEquals(listOf("Hello."), groups.first().phrases)

        val all = groups.flatMap { it.phrases }
        assertEquals(all.size, all.distinct().size)
    }

    @Test
    fun `search filters phrases case insensitively`() {
        val matches = PhraseBank.search(PhraseBank.groups(), "help").flatMap { it.phrases }

        assertTrue(matches.isNotEmpty())
        assertTrue(matches.all { it.contains("help", ignoreCase = true) })
    }

    @Test
    fun `blank search keeps every group`() {
        val groups = PhraseBank.groups()
        assertEquals(groups, PhraseBank.search(groups, "   "))
    }

    @Test
    fun `flattened phrases keep the group order used by the scanner`() {
        val custom = setOf("A", "B")
        assertEquals(
            PhraseBank.groups(custom).flatMap { it.phrases },
            PhraseBank.all(custom)
        )
    }
}
