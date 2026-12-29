package com.captaintorch.vault.data

import com.captaintorch.vault.ui.lensSpan
import com.captaintorch.vault.ui.shareText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Sample details only: made-up account numbers and real IFSC shapes.
class BankAccountTest {
    private fun account(id: String, number: String, ifsc: String, mmid: String = "") =
        BankAccount(id = id, holder = "Test Person", number = number, ifsc = ifsc, mmid = mmid, addedAt = 1L)

    @Test
    fun ifscShape() {
        assertTrue(Ifsc.isValid("HDFC0001234"))
        assertTrue(Ifsc.isValid("SBIN0A12B34"))
        assertFalse(Ifsc.isValid("HDFC1001234")) // fifth character must be 0
        assertFalse(Ifsc.isValid("HDF00001234"))
        assertFalse(Ifsc.isValid("HDFC000123"))
        assertEquals("HDFC0001234", Ifsc.clean(" hdfc 0001 234 "))
    }

    @Test
    fun bankFromIfsc() {
        assertEquals("HDFC Bank", Ifsc.bank("HDFC0001234"))
        assertEquals("State Bank of India", Ifsc.bank("sbin0001234"))
        assertEquals("Axis Bank", Ifsc.bank("UTIB0000123"))
        assertNull(Ifsc.bank("ZZZZ0000123"))
        // Logos come from the card artwork, under the name it was registered with
        assertNotNull(Ifsc.brand("SBIN0001234"))
        assertNotNull(Ifsc.brand("BARB0ABCDEF"))
        assertNotNull(Ifsc.brand("HDFC0001234"))
        assertNull(Ifsc.brand("AIRP0000001"))
    }

    @Test
    fun numberAndMmid() {
        assertTrue(Ifsc.isAccountNumber("50100012345678"))
        assertFalse(Ifsc.isAccountNumber("12345"))
        assertFalse(Ifsc.isAccountNumber("1234567890123456789"))
        assertFalse(Ifsc.isAccountNumber("5010 0012"))
        assertTrue(Ifsc.isMmid("9229123"))
        assertFalse(Ifsc.isMmid("922912"))
    }

    @Test
    fun jsonRoundTrip() {
        val v = VaultData(bankAccounts = listOf(account("a", "50100012345678", "HDFC0001234", "9229123"), account("b", "12345678901", "SBIN0001234")))
        val back = VaultJson.decode(VaultJson.encode(v))
        assertEquals(v.bankAccounts, back.bankAccounts)
        assertEquals(v.bankAccounts, VaultJson.decode(VaultJson.encodeBackup(v)).bankAccounts)
    }

    @Test
    fun vaultWithoutAccountsIsWrittenAsBefore() {
        assertFalse(VaultJson.encode(VaultData()).contains("bankAccounts"))
    }

    @Test
    fun damagedAccountIsDropped() {
        val json = """{"version":1,"creditCards":[],"giftCards":[],"bankAccounts":[{"id":"x","holder":"A","ifsc":"HDFC0001234"},{"id":"y","holder":"B","number":"1234 5678 90","ifsc":"hdfc0001234"}]}"""
        val accounts = VaultJson.decode(json).bankAccounts
        assertEquals(1, accounts.size)
        assertEquals("1234567890", accounts[0].number)
        assertEquals("HDFC0001234", accounts[0].ifsc)
    }

    @Test
    fun importSkipsAccountsAlreadySaved() {
        val now = VaultData(bankAccounts = listOf(account("a", "50100012345678", "HDFC0001234")))
        val m = now.mergeFrom(VaultData(bankAccounts = listOf(
            account("z", "50100012345678", "HDFC0009999"), // same account, another branch's IFSC
            account("a", "11112222333", "ICIC0001111"), // new account whose id is taken
        )))
        assertEquals(1, m.accounts)
        assertEquals(2, m.data.bankAccounts.size)
        assertEquals(2, m.data.bankAccounts.map { it.id }.toSet().size)
        val (merged, cards, gifts) = m
        assertEquals(m.data, merged); assertEquals(0, cards); assertEquals(0, gifts)
    }

    @Test
    fun shareTextHasWhatAPayerNeeds() {
        assertEquals(
            "Account holder: Test Person\nAccount number: 50100012345678\nIFSC: HDFC0001234\nBank: HDFC Bank\nMMID: 9229123",
            account("a", "50100012345678", "HDFC0001234", "9229123").shareText(),
        )
        assertEquals(
            "Account holder: Test Person\nAccount number: 12345678901\nIFSC: ZZZZ0000001",
            account("a", "12345678901", "ZZZZ0000001").shareText(),
        )
    }

    @Test
    fun customerIdIsKeptButNeverShared() {
        val a = account("a", "50100012345678", "HDFC0001234").copy(customerId = "CUST9876")
        assertEquals("CUST9876", VaultJson.decode(VaultJson.encode(VaultData(bankAccounts = listOf(a)))).bankAccounts.single().customerId)
        assertFalse(a.shareText().contains("CUST9876"))
        assertFalse(VaultJson.encode(VaultData(bankAccounts = listOf(account("b", "12345678901", "SBIN0001234")))).contains("customerId"))
        assertEquals("AB12CD", com.captaintorch.vault.data.Ifsc.cleanCustomerId(" ab-12 cd "))
    }

    @Test
    fun dockLensWithThreeTabs() {
        assertEquals(2f to 1f, lensSpan(2f, 2f, 3))
        assertEquals(1f to 2f, lensSpan(1f, 2f, 3)) // stretched from the middle tab to the last
        assertEquals(0f to 1f, lensSpan(0f, 0f, 3))
    }
}
