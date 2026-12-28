package com.captaintorch.vault.ui

import com.captaintorch.vault.data.CreditCard
import org.junit.Assert.assertEquals
import org.junit.Test

class CardDetailsTest {
    @Test fun labeledDetailsExcludeNotesAndPreserveLeadingZeros() {
        val card = CreditCard(
            bank = "Example Bank", name = "Platinum", number = "4111111111111111",
            expMonth = 3, expYear = 2030, cvv = "007", holder = "Asha Rao", notes = "private",
        )
        assertEquals(
            """
            Card name: Example Bank Platinum
            Card number: 4111 1111 1111 1111
            Expiry: 03/30
            CVV: 007
            Cardholder: Asha Rao
            """.trimIndent(),
            Fmt.cardDetails(card, includeCvv = true),
        )
    }

    @Test fun cvvIsExcludedByDefault() {
        val card = CreditCard(bank = "Example Bank", number = "4111111111111111", cvv = "123")
        assertEquals("Card name: Example Bank\nCard number: 4111 1111 1111 1111", Fmt.cardDetails(card))
    }

    @Test fun missingDetailsAreOmitted() {
        val card = CreditCard(bank = "Example Bank", number = "378282246310005")
        assertEquals("Card name: Example Bank\nCard number: 3782 822463 10005", Fmt.cardDetails(card))
    }
}
