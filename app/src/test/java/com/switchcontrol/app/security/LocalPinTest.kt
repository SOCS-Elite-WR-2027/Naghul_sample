package com.switchcontrol.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPinTest {

    @Test
    fun `only 4 to 8 digit pins are valid`() {
        assertTrue(LocalPin.isValid("1234"))
        assertTrue(LocalPin.isValid("12345678"))
        assertFalse(LocalPin.isValid("123"))
        assertFalse(LocalPin.isValid("123456789"))
        assertFalse(LocalPin.isValid("12a4"))
    }

    @Test
    fun `the same pin and salt produce the same hash`() {
        val salt = LocalPin.newSalt()
        assertEquals(LocalPin.hash("1234", salt), LocalPin.hash("1234", salt))
    }

    @Test
    fun `a different salt produces a different hash`() {
        assertNotEquals(
            LocalPin.hash("1234", LocalPin.newSalt()),
            LocalPin.hash("1234", LocalPin.newSalt())
        )
    }

    @Test
    fun `verify accepts the right pin and rejects everything else`() {
        val salt = LocalPin.newSalt()
        val hash = LocalPin.hash("2468", salt)

        assertTrue(LocalPin.verify("2468", salt, hash))
        assertFalse(LocalPin.verify("1357", salt, hash))
        assertFalse(LocalPin.verify("2468", LocalPin.newSalt(), hash))
        assertFalse(LocalPin.verify("2468", salt, ""))
    }

    @Test
    fun `the pin itself never appears in the stored hash`() {
        val salt = LocalPin.newSalt()
        assertFalse(LocalPin.hash("1234", salt).contains("1234"))
    }
}
