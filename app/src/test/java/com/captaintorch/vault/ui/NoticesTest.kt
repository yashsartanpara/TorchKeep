package com.captaintorch.vault.ui

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoticesTest {
    private fun titles() = Notices.queue.map { it.title }

    @After fun clear() = Notices.stop()

    @Test fun newestMessageReplacesTheLast() {
        Notices.show(Notice("Expiry copied"))
        Notices.show(Notice("CVV copied"))
        assertEquals(listOf("CVV copied"), titles())
    }

    @Test fun keyboardWarningIsNeverLost() {
        Notices.show(Notice("Keyboard", mustSee = true)) // raised by the copy, before Pay's own message
        Notices.show(Notice("Card number copied"))
        Notices.show(Notice("CVV copied"))
        assertEquals(listOf("CVV copied", "Keyboard"), titles())
        Notices.done(Notices.queue.first())
        assertEquals(listOf("Keyboard"), titles())
    }

    @Test fun leavingTheScreenClearsMessages() {
        Notices.start()
        assertTrue(Notices.onScreen)
        Notices.show(Notice("CVV copied"))
        Notices.stop()
        assertFalse(Notices.onScreen)
        assertTrue(Notices.queue.isEmpty())
    }
}
