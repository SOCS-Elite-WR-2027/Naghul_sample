package com.switchcontrol.app.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `whole seconds are shown without decimals`() {
        assertEquals("1 s", formatSeconds(1_000))
        assertEquals("2 s", formatSeconds(2_000))
        assertEquals("5 s", formatSeconds(5_000))
    }

    @Test
    fun `partial seconds keep one decimal`() {
        assertEquals("1.5 s", formatSeconds(1_500))
        assertEquals("0.5 s", formatSeconds(500))
    }

    @Test
    fun `media positions are formatted as minutes and seconds`() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("1:05", formatDuration(65_000))
        assertEquals("3:00", formatDuration(180_000))
    }

    @Test
    fun `initials use the first two words`() {
        assertEquals("AS", initialsOf("Alex Smith"))
        assertEquals("M", initialsOf("Maria"))
        assertEquals("JV", initialsOf("jane van dyke"))
    }

    @Test
    fun `initials fall back to a hash without letters`() {
        assertEquals("#", initialsOf("+1 555 123 4567"))
        assertEquals("#", initialsOf("   "))
    }
}
