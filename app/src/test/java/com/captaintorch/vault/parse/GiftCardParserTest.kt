package com.captaintorch.vault.parse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class GiftCardParserTest {

    @Test fun labeledSameLine() {
        val r = GiftCardParser.parse("Card Number: 5010100012345678    PIN: 123456")
        assertEquals(1, r.cards.size)
        assertEquals("5010100012345678", r.cards[0].cardNumber)
        assertEquals("123456", r.cards[0].pin)
    }

    @Test fun tableWithHeader() {
        val r = GiftCardParser.parse("GC Number          PIN\n4111111111111111   987654")
        assertEquals("987654", r.cards.single().pin)
    }

    @Test fun pinOnNextLine() {
        val r = GiftCardParser.parse("Ref 5010 1000 12 is not a card\nCard: ABCD1234EFGH5678\nPIN: 654321")
        assertEquals("ABCD1234EFGH5678", r.cards.single().cardNumber)
        assertEquals("654321", r.cards.single().pin)
    }

    @Test fun packedWebCopy() {
        val r = GiftCardParser.parse("Order 2026QWIKBN81VER16328Card PINAmount119207")
        assertEquals("QWIKBN81VER16328", r.cards.single().cardNumber)
        assertEquals("119207", r.cards.single().pin)
    }

    @Test fun amountAndExpiry() {
        val r = GiftCardParser.parse(
            "Your Myntra gift card\nCard Number: 5010100012345678\nPIN: 123456\nAmount: ₹1,500\nValid till: 31 Dec 2027",
        )
        val c = r.cards.single()
        assertEquals(1500.0, c.amount!!, 0.001)
        assertEquals(LocalDate.of(2027, 12, 31), c.expiry)
        assertEquals("Myntra", r.brand)
    }

    @Test fun sharedValidityLine() {
        val r = GiftCardParser.parse(
            "Your Amazon gift cards\nCard 1: 1111222233334444 PIN 111111\nCard 2: 5555666677778888 PIN 222222\nValid until 15/03/2028",
        )
        assertEquals(2, r.cards.size)
        r.cards.forEach { assertEquals(LocalDate.of(2028, 3, 15), it.expiry) }
        assertEquals("222222", r.cards[1].pin)
        assertEquals("Amazon", r.brand)
    }

    @Test fun tableRowDate() {
        val c = GiftCardParser.parse("1111222233334444 123456 Rs. 500 31/12/2027").cards.single()
        assertEquals(LocalDate.of(2027, 12, 31), c.expiry)
        assertEquals(500.0, c.amount!!, 0.001)
    }

    @Test fun orderDateIsNotExpiry() {
        val c = GiftCardParser.parse("Order date 01/12/2026 code 1111222233334444 pin 123456").cards.single()
        assertNull(c.expiry)
    }

    @Test fun amazonClaimCode() {
        val r = GiftCardParser.parse("Claim code: AQ4X-7JKLMN-ABC2D\nExpires on Jan 5, 2036")
        assertEquals("AQ4X-7JKLMN-ABC2D", r.cards.single().cardNumber)
        assertNull(r.cards.single().pin)
        assertEquals(LocalDate.of(2036, 1, 5), r.cards.single().expiry)
        assertEquals("Amazon", r.brand)
    }

    @Test fun amazonNumericPinIsNotACard() {
        val r = GiftCardParser.parse(
            "Amazon Pay E-Gift Card\nGift Card Code: AQ4X-7JKLMN-ABC2D\nPIN: 6014868780411559\nValue: Rs. 1000\nValid till 08/12/2027",
        )
        assertEquals(listOf("AQ4X-7JKLMN-ABC2D"), r.cards.map { it.cardNumber })
        assertEquals(1000.0, r.cards.single().amount!!, 0.001)
    }

    @Test fun amazonTableWithNumericPins() {
        val r = GiftCardParser.parse(
            "Code                 Pin\nAQ4X-7JKLMN-ABC2D    6014868780411559\nBX7Q-2HJKLP-QW9ER    6014868780412001",
        )
        assertEquals(listOf("AQ4X-7JKLMN-ABC2D", "BX7Q-2HJKLP-QW9ER"), r.cards.map { it.cardNumber })
    }

    @Test fun labeledNumericPinIsNeverACard() {
        val r = GiftCardParser.parse("Card No: QWIKBN81VER16328\nPIN: 6014868780411559")
        assertEquals(listOf("QWIKBN81VER16328"), r.cards.map { it.cardNumber })
    }

    @Test fun numericCardWithShortPinStillWorks() {
        val c = GiftCardParser.parse("Card Number: 6001220012345678 PIN: 123456").cards.single()
        assertEquals("6001220012345678", c.cardNumber)
        assertEquals("123456", c.pin)
    }

    @Test fun woohooEmailsWithPinUnderHeader() {
        val email = { order: String, card: String, pin: String, amt: String ->
            """
            store_logo
            Woohoo !
            Your gift card is ready to use.
            Dear Test User
            Order ID
            $order
            Product
            Flipkart E-Gift Voucher
            ✓
            The gift card will be linked to your account automatically. Click here to know about most important terms and conditions.
            Card 1
            Card Number	Validity Sep 8, 2027
            $card
            PIN	Amount
            $pin	₹ $amt
            Show quoted text
            """.trimIndent()
        }
        val r = GiftCardParser.parse(
            listOf(
                email("WHAD0000492350", "6000171110236939", "131965", "100"),
                email("WHAD0000492397", "6000171111989337", "189554", "200"),
                email("WHAD0000492404", "6000171110330593", "145425", "200"),
            ).joinToString("\n\n"),
        )
        assertEquals(listOf("6000171110236939", "6000171111989337", "6000171110330593"), r.cards.map { it.cardNumber })
        assertEquals(listOf("131965", "189554", "145425"), r.cards.map { it.pin })
        assertEquals(listOf(100.0, 200.0, 200.0), r.cards.map { it.amount })
        r.cards.forEach { assertEquals(LocalDate.of(2027, 9, 8), it.expiry) }
        assertEquals("Flipkart", r.brand)
    }

    @Test fun plainWordsAreNotCards() {
        assertEquals(0, GiftCardParser.parse("responsibilities and CONGRATULATIONS").cards.size)
    }

    @Test fun mixedBrandsGetOneEach() {
        val r = GiftCardParser.parse(
            """
            Amazon Pay Gift Card
            Code: AMZN1234ABCD5678 PIN: 111111
            Code: AMZN9999ABCD0000 PIN: 222222

            Flipkart E-Gift Voucher Rs 500
            Card: FKRT1234ABCD5678 PIN: 333333
            Myntra | MYNT1234ABCD5678 | 444444
            """.trimIndent(),
        )
        assertEquals(listOf("Amazon", "Amazon", "Flipkart", "Myntra"), r.cards.map { it.brand })
    }

    @Test fun spacedFlipkartNumber() {
        val r = GiftCardParser.parse("Flipkart Gift Card\nCard Number: 6001 2200 1234 5678\nPIN: 112233\nValue: Rs 1,000")
        assertEquals("6001220012345678", r.cards.single().cardNumber)
        assertEquals("112233", r.cards.single().pin)
        assertEquals(1000.0, r.cards.single().amount!!, 0.0)
    }

    @Test fun googlePlayCodes() {
        val r = GiftCardParser.parse("Google Play gift code\nCode: 7HKD 2MQX 9TZB 4WPL\nCode: ABCD-1234-EFGH-5678-JKLM")
        assertEquals(listOf("7HKD2MQX9TZB4WPL", "ABCD1234EFGH5678JKLM"), r.cards.map { it.cardNumber })
        assertEquals("Google Play", r.brand)
    }

    @Test fun amazonShoppingVoucherCode() {
        val r = GiftCardParser.parse("Amazon Shopping Voucher worth Rs 500\nVoucher Code: AQ3FPYQN2QZD6H\nValid till 31 Dec 2027")
        assertEquals("AQ3FPYQN2QZD6H", r.cards.single().cardNumber)
        assertEquals("Amazon", r.brand)
    }

    @Test fun oneBrandLeavesCardsUnbranded() {
        val r = GiftCardParser.parse("Amazon Gift Card\nCode: AMZN1234ABCD5678 PIN: 111111\nCode: AMZN9999ABCD0000 PIN: 222222")
        assertEquals("Amazon", r.brand)
        assertEquals(listOf(null, null), r.cards.map { it.brand })
    }

    /** CRED Amazon Pay gift cards forwarded on WhatsApp: the "PIN" is Amazon's claim code. */
    @Test fun credAmazonPayWhatsApp() {
        val text = "Date of expiry: 25-12-2027\n\nClaim it whenever you're ready.\n" +
            "[25/12, 10:00] Papa: *Here's something special for you.* \n\nI've picked out a ₹10000 Amazon Pay gift card for you via CRED.\nHere are the details:\n- Gift card number: 6014880500000011\n- PIN: 11AA-2BBBBB-CC33\n- Date of expiry: 25-12-2027\n\nClaim it whenever you're ready.\n" + "[25/12, 10:00] Papa: *Here's something special for you.* \n\nI've picked out a ₹10000 Amazon Pay gift card for you via CRED.\nHere are the details:\n- Gift card number: 6014880500000022\n- PIN: 44DD-5EEEEE-FF66\n- Date of expiry: 25-12-2027\n\nClaim it whenever you're ready.\n" + "[25/12, 10:00] Papa: *Here's something special for you.* \n\nI've"
        val r = GiftCardParser.parse(text)
        assertEquals(listOf("11AA-2BBBBB-CC33", "44DD-5EEEEE-FF66"), r.cards.map { it.cardNumber })
        assertEquals("Amazon", r.brand)
        r.cards.forEach {
            assertEquals(10000.0, it.amount!!, 0.0)
            assertEquals(LocalDate.of(2027, 12, 25), it.expiry)
        }
    }
}
