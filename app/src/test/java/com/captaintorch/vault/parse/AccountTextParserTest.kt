package com.captaintorch.vault.parse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Made-up account numbers and names in real message shapes.
class AccountTextParserTest {
    @Test
    fun bankAppShareMessage() {
        val text = """
            Account number: 123401505678
            IFSC: ICIC0001234
            Account holder’s name: TEST KUMAR SAMPLE
            Bank name: ICICI Bank
        """.trimIndent()
        assertEquals(ParsedAccount("TEST KUMAR SAMPLE", "123401505678", "ICIC0001234"), AccountTextParser.parse(text))
    }

    @Test
    fun customerIdIsReadAndNotTakenForTheNumber() {
        val text = """
            Customer ID: 87654321
            A/c: 123401505678
            IFSC: ICIC0001234
        """.trimIndent()
        assertEquals(ParsedAccount("", "123401505678", "ICIC0001234", customerId = "87654321"), AccountTextParser.parse(text))
        val unlabelled = "IFSC ICIC0001234 CIF No. 876543219 123401505678"
        assertEquals("123401505678", AccountTextParser.parse(unlabelled)?.number)
        assertEquals("876543219", AccountTextParser.parse(unlabelled)?.customerId)
        assertEquals("", AccountTextParser.parse("Customer ID: not available\nA/c: 123401505678\nIFSC: ICIC0001234")?.customerId)
    }

    @Test
    fun shortLabelsSpacesAndMmid() {
        val text = "Name - Test Person\nA/c No. 5010 0012 3456 78\nIFSC Code: hdfc0001234\nMMID: 9229123\nMobile 9876543210"
        assertEquals(ParsedAccount("Test Person", "50100012345678", "HDFC0001234", "9229123"), AccountTextParser.parse(text))
    }

    @Test
    fun onOneLine() {
        val p = AccountTextParser.parse("Please send to Acct No: 11112222333, IFSC SBIN0004321. Thanks")
        assertEquals("11112222333", p?.number)
        assertEquals("SBIN0004321", p?.ifsc)
        assertEquals("", p?.holder)
    }

    @Test
    fun unlabelledNumberNextToLabelledIfsc() {
        val p = AccountTextParser.parse("Beneficiary: Test Person\n000123456789\nIFSC: UTIB0000123\nCall 9876543210")
        assertEquals("000123456789", p?.number) // the mobile number is not the account
        assertEquals("Test Person", p?.holder)
    }

    @Test
    fun bankNameIsNotTheHolder() {
        val p = AccountTextParser.parse("Bank name: HDFC Bank\nAccount number: 50100012345678\nIFSC: HDFC0001234")
        assertEquals("", p?.holder)
    }

    @Test
    fun needsBothNumberAndIfsc() {
        assertNull(AccountTextParser.parse("Account number: 50100012345678"))
        assertNull(AccountTextParser.parse("IFSC: HDFC0001234"))
        assertNull(AccountTextParser.parse("IFSC: HDFC1001234\nAccount number: 50100012345678")) // not a real IFSC shape
    }

    @Test
    fun giftCardMessageIsNotAnAccount() {
        // A gift card code can look like an IFSC, next to a long card number, but nothing is labelled as an account
        assertNull(AccountTextParser.parse("Your Amazon Pay gift card\nCard number 6001220012345678\nCode ABCD0EFGHJK\nPIN 123456"))
    }

    @Test
    fun sharedPhotoOfAccountDetails() {
        val found = SharedPhoto.classify(listOf("Account number: 123401505678", "IFSC: ICIC0001234", "Account holder's name: TEST PERSON"))
        assertTrue(found is SharedPhoto.Found.Account)
    }
}
