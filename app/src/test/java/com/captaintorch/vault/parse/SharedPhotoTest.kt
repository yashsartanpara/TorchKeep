package com.captaintorch.vault.parse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedPhotoTest {

    @Test fun bankCardBack() {
        val found = SharedPhoto.classify(
            listOf("CARD NUMBER", "5555 5555", "5555 4444", "VALID THRU", "CVC", "05/31", "792", "This Credit Card is the property of Example Bank"),
            2026,
        )
        assertTrue(found is SharedPhoto.Found.Card)
        assertEquals("5555555555554444", (found as SharedPhoto.Found.Card).scan.number)
    }

    @Test fun giftCardScreenshot() {
        val found = SharedPhoto.classify(
            listOf("Amazon Pay Gift Card", "₹10,000", "Gift card number", "6014880500000011", "PIN", "11AA-2BBBBB-CC33", "Valid till 25-12-2027"),
            2026,
        )
        assertTrue(found is SharedPhoto.Found.Gift)
    }

    @Test fun nothingUseful() {
        assertNull(SharedPhoto.classify(listOf("Happy New Year", "See you soon"), 2026))
    }
}
