package com.switchcontrol.app.messages

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The demo transport must behave like a backend while never claiming delivery. */
class DemoMessagingServiceTest {

    @Test
    fun `demo conversations are seeded with history`() = runTest {
        val conversations = DemoMessagingService().loadConversations()

        assertTrue(conversations.size >= 3)
        assertTrue(conversations.all { it.messages.isNotEmpty() })
    }

    @Test
    fun `sending stores the message locally and never claims delivery`() = runTest {
        val service = DemoMessagingService()
        val number = "+1 555 010 0101"
        val before = service.loadConversations().first { it.address == number }.messages.size

        val result = service.send(number, "Hello from the demo")

        assertEquals(SendResult.StoredLocally, result)
        val after = service.loadConversations().first { it.address == number }
        assertEquals(before + 1, after.messages.size)
        assertEquals("Hello from the demo", after.lastMessage)
        assertTrue(after.messages.last().fromMe)
    }

    @Test
    fun `empty recipient or message is rejected`() = runTest {
        val service = DemoMessagingService()

        assertTrue(service.send("", "Hi") is SendResult.Failed)
        assertTrue(service.send("112", "   ") is SendResult.Failed)
    }
}
