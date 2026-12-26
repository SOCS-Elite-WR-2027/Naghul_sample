package com.switchcontrol.app.messages

import org.junit.Assert.assertEquals
import org.junit.Test

class ComposerTextTest {

    @Test
    fun `letters are appended in order`() {
        var text = ""
        listOf("h", "i").forEach { text = applyComposerKey(text, it) }
        assertEquals("hi", text)
    }

    @Test
    fun `shift uppercases the next letter`() {
        assertEquals("H", applyComposerKey("", "h", shift = true))
        assertEquals("Hi", applyComposerKey("H", "i"))
    }

    @Test
    fun `space is never doubled`() {
        assertEquals("Hello ", applyComposerKey("Hello", "Space"))
        assertEquals("Hello ", applyComposerKey("Hello ", "Space"))
    }

    @Test
    fun `delete removes the last character`() {
        assertEquals("Hell", applyComposerKey("Hello", "Delete"))
        assertEquals("", applyComposerKey("", "Delete"))
    }

    @Test
    fun `keyboard exposes every letter once`() {
        assertEquals(26, composerLetters.size)
        assertEquals(26, composerLetters.toSet().size)
    }
}
