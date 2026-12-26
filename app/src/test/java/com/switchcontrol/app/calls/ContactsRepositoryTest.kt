package com.switchcontrol.app.calls

import org.junit.Assert.assertEquals
import org.junit.Test

class ContactsRepositoryTest {

    @Test
    fun `phone numbers are compared by their last ten digits`() {
        assertEquals(
            ContactsRepository.normalizeNumber("+1 (555) 123-4567"),
            ContactsRepository.normalizeNumber("5551234567")
        )
    }

    @Test
    fun `short numbers are kept as digits`() {
        assertEquals("112", ContactsRepository.normalizeNumber("112"))
    }
}
