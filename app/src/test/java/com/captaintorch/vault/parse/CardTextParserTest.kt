package com.captaintorch.vault.parse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CardTextParserTest {

    @Test fun typicalFront() {
        val c = CardTextParser.parse(
            listOf("HDFC BANK", "REGALIA GOLD", "4111 1111 1111 1111", "VALID FROM 03/24", "VALID THRU 03/29", "RAHUL K SHARMA", "VISA SIGNATURE"),
            thisYear = 2026,
        )
        assertEquals("4111111111111111", c.number)
        assertEquals(3, c.expMonth)
        assertEquals(2029, c.expYear)
        assertEquals("RAHUL K SHARMA", c.holder)
    }

    @Test fun amexFifteenDigitsAndFourDigitYear() {
        val c = CardTextParser.parse(listOf("AMERICAN EXPRESS", "3782 822463 10005", "MEMBER SINCE 19", "VALID THRU 11/2030", "PRIYA MEHTA"), 2026)
        assertEquals("378282246310005", c.number)
        assertEquals(11, c.expMonth)
        assertEquals(2030, c.expYear)
        assertEquals("PRIYA MEHTA", c.holder)
    }

    @Test fun ignoresNonLuhnNumbersAndBankWords() {
        val c = CardTextParser.parse(listOf("1234 5678 9012 3456", "Customer care 1800 202 6161", "AXIS BANK", "PLATINUM CARD"), 2026)
        assertNull(c.number)
        assertNull(c.holder)
        assertNull(c.expMonth)
    }

    @Test fun ocrSplitsNumberAcrossSpacesAndDashes() {
        val c = CardTextParser.parse(listOf("5555-5555 5555 4444", "05/31"), 2026)
        assertEquals("5555555555554444", c.number)
        assertEquals(2031, c.expYear)
    }

    @Test fun pastedThreeLines() {
        val text = "4111 1111 1111 1111\n12/33\n123"
        val c = CardTextParser.parse(text.lines(), thisYear = 2026)
        assertEquals("4111111111111111", c.number)
        assertEquals(12, c.expMonth); assertEquals(2033, c.expYear)
        assertEquals("123", CardTextParser.cvv(text, c.number))
    }

    @Test fun pastedLabelledAmexCvv() {
        val text = "Card: 378282246310005 Exp 01/30 CVV: 1234"
        val c = CardTextParser.parse(text.lines(), thisYear = 2026)
        assertEquals("1234", CardTextParser.cvv(text, c.number))
    }

    @Test fun pastedWithoutCvv() {
        val text = "4111111111111111\n12/33"
        assertEquals(null, CardTextParser.cvv(text, CardTextParser.parse(text.lines(), thisYear = 2026).number))
    }

    /** Number printed 2 x 2 inside a bracket graphic (YES Bank backs). */
    @Test fun numberOnTwoLines() {
        val c = CardTextParser.parse(listOf("CARD NUMBER", "5555 5555 |", "|5555 4444", "VALID THRU", "CVC", "05/31", "792"), 2026)
        assertEquals("5555555555554444", c.number)
        assertEquals(5, c.expMonth)
        val glued = CardTextParser.parse(listOf("CARD NUMBER", "5555 5555", "15555 4444", "VALID THRU 05/31"), 2026)
        assertEquals("5555555555554444", glued.number)
    }

    @Test fun phoneNumbersAreNotJoinedIntoACard() {
        val c = CardTextParser.parse(listOf("Customer Care 1860 210 1200", "+91 22 4935 0000", "2024", "0001"), 2026)
        assertEquals(null, c.number)
    }
}
