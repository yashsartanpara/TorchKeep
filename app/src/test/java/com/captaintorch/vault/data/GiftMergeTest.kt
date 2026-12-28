package com.captaintorch.vault.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class GiftMergeTest {
    private val saved = GiftCard(
        id = "a", brand = "Gift card", cardNumber = "AB1C-DEFGHJ-KL2M", notes = "From Papa",
        uses = listOf(GiftUse(id = "u", amount = 1000.0)),
    )

    /** A code already saved: missing details filled in, nothing saved overwritten, no second card. */
    @Test fun duplicateFillsMissingDetails() {
        val r = GiftMerge.merge(
            listOf(saved),
            listOf(GiftCard(brand = "Amazon Pay", cardNumber = "ab1cdefghjkl2m", amount = 5000.0, expiry = LocalDate.of(2027, 12, 28), notes = "New note")),
        )
        assertEquals(1, r.cards.size)
        val c = r.cards.single()
        assertEquals("a", c.id)
        assertEquals("Amazon Pay", c.brand)
        assertEquals(5000.0, c.amount!!, 0.0)
        assertEquals(LocalDate.of(2027, 12, 28), c.expiry)
        assertEquals("From Papa", c.notes)
        assertEquals(1, c.uses.size)
        assertEquals(listOf(0, 1, 0), listOf(r.added, r.updated, r.skipped))
    }

    /** A duplicate with nothing new is skipped, and saved details are never replaced. */
    @Test fun duplicateWithNothingNewIsSkipped() {
        val full = saved.copy(brand = "Amazon Pay", amount = 5000.0)
        val r = GiftMerge.merge(listOf(full), listOf(GiftCard(brand = "Amazon", cardNumber = "AB1C-DEFGHJ-KL2M", amount = 2000.0)))
        assertEquals(listOf(full), r.cards)
        assertEquals(listOf(0, 0, 1), listOf(r.added, r.updated, r.skipped))
    }

    /** The same code twice in one paste is saved once; new codes are added. */
    @Test fun repeatsInOnePasteAndNewCodes() {
        val r = GiftMerge.merge(
            listOf(saved),
            listOf(
                GiftCard(brand = "Amazon Pay", cardNumber = "NP3Q-RSTUVW-XY4Z"),
                GiftCard(brand = "Amazon Pay", cardNumber = "NP3Q-RSTUVW-XY4Z", amount = 5000.0),
                GiftCard(brand = "Blinkit", cardNumber = "6010540000000022", pin = "135790"),
            ),
        )
        assertEquals(3, r.cards.size)
        assertEquals(5000.0, r.cards[1].amount!!, 0.0)
        assertEquals(listOf(2, 0, 0), listOf(r.added, r.updated, r.skipped))
    }
}
