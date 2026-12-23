package com.captaintorch.vault.data

import com.captaintorch.vault.reminder.ReminderEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardFilterTest {
    private val card = CreditCard(
        bank = "HDFC", name = "Platinum", number = "4000000000009876",
        holder = "  Asha Rao ", cvv = "321", notes = "private", type = CardType.DEBIT,
    )

    private fun matches(query: String) = CardFilter(query).matches(card, "HDFC Bank")

    @Test fun searchCombinesTermsAndOnlyUsesVisibleDigits() {
        assertTrue(matches("rao PLATINUM 9876 debit Visa Bank"))
        assertTrue(matches("98 76"))
        assertFalse(matches("4000"))
        assertFalse(matches("321"))
        assertFalse(matches("private"))
    }

    @Test fun filtersIntersectAndUseExactHolder() {
        val filter = CardFilter("plat", CardType.DEBIT, "asha rao", "HDFC Bank")
        assertTrue(filter.matches(card, "HDFC Bank"))
        assertFalse(filter.matches(card, "Other"))
        assertFalse(filter.matches(card.copy(type = CardType.CREDIT), "HDFC Bank"))
        assertFalse(filter.matches(card.copy(holder = "Asha Rao Singh"), "HDFC Bank"))
        assertTrue(CardFilter(holder = "").matches(card.copy(holder = " "), "HDFC Bank"))
    }

    @Test fun legacyVaultDefaultsToCreditWithoutOptingIn() {
        val legacy = VaultJson.decode("""{"creditCards":[{"number":"1234","holder":"Asha"}]}""")
        assertEquals(CardType.CREDIT, legacy.creditCards.single().type)
        assertTrue(legacy.savedHolders.isEmpty())
        assertEquals(CardType.CREDIT, CreditCard(number = "").type)
    }

    @Test fun savedNamesAreOptionalUniqueAndMostRecentFirst() {
        val vault = VaultData(listOf(card)).withSavedHolder("Asha", true)
            .withSavedHolder("Ben", true).withSavedHolder(" ASHA ", true)
            .withSavedHolder(" ", true).withSavedHolder("Sam", false)
        val decoded = VaultJson.decode(VaultJson.encode(vault))
        assertEquals(listOf("ASHA", "Ben"), decoded.savedHolders)
        assertEquals(card, decoded.creditCards.single())
        assertEquals(listOf("Ben"), decoded.withSavedHolder("asha", false).savedHolders)
        assertTrue(VaultData().mergeFrom(decoded).first.savedHolders.isEmpty())
    }

    @Test fun backupPreservesCardButExcludesSuggestionList() {
        val local = VaultData(listOf(card), savedHolders = listOf("Local name"))
        val backup = VaultJson.encodeBackup(local)
        assertFalse(backup.contains("Local name"))
        val restored = VaultJson.decode(backup)
        assertEquals(card, restored.creditCards.single())
        assertTrue(restored.savedHolders.isEmpty())
    }

    @Test fun debitCannotScheduleEitherKindOfReminder() {
        val monthly = card.copy(dueDay = 12, remindDays = listOf(1))
        val statement = card.copy(billDay = 5, dueAfterBill = 20, remindDays = listOf(3))
        for (debit in listOf(monthly, statement)) {
            assertNull(debit.nextDue())
            assertNull(ReminderEntry.of(debit))
            assertTrue(ReminderEntry.of(debit.copy(type = CardType.CREDIT)) != null)
        }
    }
}
