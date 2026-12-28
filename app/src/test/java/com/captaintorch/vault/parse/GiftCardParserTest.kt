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

    private val a = "AAAA1111BBBB2222"
    private val b = "CCCC3333DDDD4444"
    private val c = "EEEE5555FFFF6666"

    /** Checks the cards found, in order, and the PIN each one got. */
    private fun assertPins(text: String, vararg expected: Pair<String, String?>) =
        assertEquals(expected.toList(), GiftCardParser.parse(text).cards.map { it.cardNumber to it.pin })

    @Test fun pinBelowEachCard() {
        assertPins("Card: $a\nPIN: 111111\nCard: $b\nPIN: 222222", a to "111111", b to "222222")
        assertPins(
            "Card: $a\nPIN: 111111\nCard: $b\nPIN: 222222\nCard: $c\nPIN: 333333",
            a to "111111", b to "222222", c to "333333",
        )
    }

    @Test fun labelledPinBeatsBareNumberOnCardLine() {
        assertPins("Order 654321 voucher $a\nPIN: 111111", a to "111111")
        assertPins("Order 654321 vouchers $a and $b\nPIN: 111111", a to "111111", b to "111111")
    }

    @Test fun tableRowPinBeatsLabelledNumberNearby() {
        assertPins("$a 111111 Rs. 500\n$b 222222 Rs. 500\nUse code 999999", a to "111111", b to "222222")
    }

    @Test fun pinAboveEachCard() {
        assertPins("PIN: 111111\nCard: $a", a to "111111")
        assertPins(
            "PIN: 111111\nCard: $a\nPIN: 222222\nCard: $b\nPIN: 333333\nCard: $c",
            a to "111111", b to "222222", c to "333333",
        )
        assertPins("PIN: 111111\nCard: $a\n\nPIN: 222222\nCard: $b", a to "111111", b to "222222")
    }

    @Test fun cardWithoutPinStaysWithout() {
        assertPins("Card: $a\nPIN: 111111\nCard: $b\nCard: $c\nPIN: 333333", a to "111111", b to null, c to "333333")
        assertPins("PIN: 111111\nCard: $a\nCard: $b\nPIN: 333333\nCard: $c", a to "111111", b to null, c to "333333")
        assertPins("Card: $a\nPIN: 111111\n\nCard: $b\n\nCard: $c\nPIN: 333333", a to "111111", b to null, c to "333333")
    }

    @Test fun blankLinesSeparateCards() {
        assertPins("Card: $a\nPIN: 111111\n\nCard: $b\nPIN: 222222", a to "111111", b to "222222")
        assertPins("Card: $a\n\nPIN: 111111\n\nCard: $b\n\nPIN: 222222", a to "111111", b to "222222")
        assertPins("Your code 999999\nCard: $a\nPIN: 111111\n\nCard: $b", a to "111111", b to null)
    }

    @Test fun ambiguousPinsAreLeftOut() {
        assertPins("PIN: 111111\nCard: $a\nPIN: 222222\nCard: $b\nPIN: 333333", a to null, b to null)
    }

    @Test fun headerRowDoesNotReadAnotherCardsLine() {
        assertPins("Card: $a\nPIN\nCard: $b 222222", a to null, b to "222222")
    }

    @Test fun numbersInFootersAndHeadersAreNotPins() {
        val notPins = listOf(
            "Regd Office: Bangalore Pincode 560001", "Regd Office:\nMG Road, Bangalore\nPin Code 560001", "Gyftr, Pin Code 560001",
            "Pincode 560001", "Pin Code 560001", "Use code 999999 for 5% off", "Your OTP is 999999", "Help code 999999",
        )
        val rows = listOf("%s Rs. 500 %s", "%s Flipkart %s", "%s 31 Dec 2027 %s", "%2\$s %1\$s", "PIN: %2\$s\nCard: %1\$s", "Card: %s\nPIN: %s")
        for (x in notPins) for (row in rows) for (gap in listOf("\n", "\n\n")) {
            val one = row.format(a, "111111")
            val two = one + gap + row.format(b, "222222")
            assertPins("$one\n\n$x", a to "111111")
            assertPins("$x\n\n$one", a to "111111")
            assertPins("$two\n\n$x", a to "111111", b to "222222")
            assertPins("$x\n\n$two", a to "111111", b to "222222")
        }
    }

    @Test fun voucherPinCodeIsAPin() {
        for (label in listOf("Card PIN Code", "PIN Code", "Voucher Pincode", "Pincode", "Activation code"))
            assertPins("Card: $a\n$label: 111111", a to "111111")
    }

    @Test fun pinBelowBlankLineAndAboveNextCard() {
        assertPins("Card: $a\n\nPIN: 111111\nCard: $b\n\nPIN: 222222", a to "111111", b to "222222")
    }

    @Test fun orderNumberIsNeverThePin() {
        assertPins("Order 654321 voucher $a", a to null)
        assertPins("Card: $a\nTxn: TXN1234567890123\nPIN: 111111", a to "111111", "TXN1234567890123" to null)
    }

    @Test fun onePinForAllCards() {
        assertPins("PIN for all cards: 111111\n$a\n$b\n$c", a to "111111", b to "111111", c to "111111")
    }

    @Test fun severalCardsOnOneLine() {
        assertPins("$a 111111 $b 222222", a to "111111", b to "222222")
        assertPins("$a Rs. 500 PIN: 111111 $b Rs. 500 PIN: 222222", a to "111111", b to "222222")
        assertPins("111111 $a 222222 $b", a to "111111", b to "222222")
        assertPins("Cards $a, $b\nPIN: 111111\nPIN: 222222", a to null, b to null)
    }

    @Test fun repeatedPinsAndCardNumbers() {
        assertPins("Card: $a\nPIN: 111111\nCard: $b\nPIN: 111111", a to "111111", b to "111111")
        assertPins("Card: $a\n$a\nPIN: 111111\nCard: $b\n$b\nPIN: 222222", a to "111111", b to "222222")
        assertPins("Cards: $a, $b\n$a\nPIN: 111111\n$b\nPIN: 222222", a to "111111", b to "222222")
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
        assertEquals(listOf("Amazon Pay", "Amazon Pay", "Flipkart", "Myntra"), r.cards.map { it.brand })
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
        assertEquals("Amazon Shopping Voucher", r.brand)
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
        assertEquals("Amazon Pay", r.brand)
        r.cards.forEach {
            assertEquals(10000.0, it.amount!!, 0.0)
            assertEquals(LocalDate.of(2027, 12, 25), it.expiry)
        }
    }

    /** CRED gifts of several brands forwarded together: every card kept, each with its own brand, amount and PIN. */
    @Test fun credMixedBrands() {
        val text = "[25/12, 10:00] Papa: *Here's something special for you.* \n\nI've picked out a ₹10000 Amazon Pay gift card for you via CRED.\nHere are the details:\n- Gift card number: 6014880500000011\n- PIN: 11AA-2BBBBB-CC33\n- Date of expiry: 25-12-2027\n\nClaim it whenever you're ready.\n" +
            "[25/12, 10:00] Papa: *Here's something special for you.* \n\nI've picked out a ₹10000 Blinkit gift card for you via CRED.\nHere are the details:\n- Gift card number: 6010540000000022\n- PIN: 135790\n- Date of expiry: 24-12-2027\n\nClaim it whenever you're ready.\n" +
            "[25/12, 10:00] Papa: *Here's something special for you.* \n\nI've picked out a ₹10000 Amazon Pay gift card for you via CRED.\nHere are the details:\n- Gift card number: 6014880500000033\n- PIN: 44DD-5EEEEE-FF66\n- Date of expiry: 25-12-2027\n\nClaim it whenever you're ready.\n" +
            "[25/12, 10:00] Papa: *Here's something special for you.* \n\nI've picked out a ₹2000 Amazon Shopping Voucher gift card for you via CRED.\nHere are the details:\n- Gift card number: 6014867800000044\n- PIN: ABCDEF1GHJKLM\n- Date of expiry: 25-12-2027\n\nClaim it whenever you're ready.\n"
        val r = GiftCardParser.parse(text)
        assertEquals(listOf("11AA-2BBBBB-CC33", "6010540000000022", "44DD-5EEEEE-FF66", "6014867800000044"), r.cards.map { it.cardNumber })
        assertEquals(listOf("Amazon Pay", "Blinkit", "Amazon Pay", "Amazon Shopping Voucher"), r.cards.map { it.brand })
        assertEquals(listOf(null, "135790", null, "ABCDEF1GHJKLM"), r.cards.map { it.pin })
        assertEquals(listOf(10000.0, 10000.0, 10000.0, 2000.0), r.cards.map { it.amount })
        assertEquals(LocalDate.of(2027, 12, 24), r.cards[1].expiry)
    }

    /** A brand TorchKeep doesn't list is taken as the message writes it. */
    @Test fun unlistedBrandFromMessage() {
        val r = GiftCardParser.parse("I've picked out a ₹500 Rapido gift card for you via CRED.\n- Gift card number: 6010540000000055\n- PIN: 246810")
        assertEquals("Rapido", r.brand)
        val t = GiftCardParser.parse("Lifestyle Gift Card\nCard Number: 6010540000000066 PIN: 112233")
        assertEquals("Lifestyle", t.brand)
        assertEquals(null, GiftCardParser.parse("Your Gift Card\nCard Number: 6010540000000077 PIN: 445566").brand)
    }

    /** Uber e-gift email: the "Gift Code" is the card's PIN, not a second card. */
    @Test fun uberGiftCodeIsThePin() {
        val r = GiftCardParser.parse(
            "Asha Rao,\nYou've got a Uber E-Gift Card\n₹250.00\t\nRedeem on Uber\nGift Card Number: 6004910000000011\nGift Code: ABC12DEF3GHJ4\nValidity: 04-Jul-2028",
        )
        val c = r.cards.single()
        assertEquals("6004910000000011", c.cardNumber)
        assertEquals("ABC12DEF3GHJ4", c.pin)
        assertEquals(250.0, c.amount!!, 0.0)
        assertEquals(LocalDate.of(2028, 7, 4), c.expiry)
        assertEquals("Uber", r.brand)
    }
    /** Amazon Pay e-mail with several cards: the "₹ 5000.00" line sits 7 lines above each code, and a code can be all letters. */
    @Test fun amazonPayEmailAmounts() {
        val one = "Hi,\nYou’ve received a ₹5000.00 Amazon Pay Gift Card.\n\n\nHope you enjoy this gift card!\n\n₹ 5000.00\nAmazon Pay Gift Card\n\nExpiry date : 28-Dec-2027\t\nView Gift Card\nDon’t have an Amazon Account?\nSign-up to redeem.\nGift Card Code: CODE\nIf you experience any issues using your gift card, you can reference your gift card by providing the Reference ID REF to customer service.\nALERT! Beware of Gift Card scams. Please verify identity of the recipient or requestor before sending the Gift Cards. Click here to know more about common Gift Cards Scams.\nHow to use Gift Card?\n\n1. Redeem your gift card: To add our GC to your Amazon Pay balance, Visit www.amazon.in/addgiftcard. Alternatively, you can redeem by entering Gift Card Code at \"Amazon Pay- Add Gift Card\" through app.\n\n2. Start Shopping: Choose from over 10cr + product on Amazon.in and selected third party merchants.\n\n3. Pay using balance: Gift card added to your Amazon Pay balance will be available as payment method during checkout. Any unused balance will remain in your Amazon account and can be used for subsequent purchases.\n\n4. To check Gift Card balance or activation status of your card, please visit https://amazonbal.qwikcilver.com\n\nYour gift card balance can be selected as a payment option during the checkout process. Alternatively, you can enter the gift card code during checkout.\nTerms and ConditionsOrder Number : 405-1111111-2222222\n"
        val codes = listOf("AB1C-DEFGHJ-KL2M", "NP3Q-RSTUVW-XY4Z", "CDEF-GHJKLM-NPQR", "QR7S-TUVWXY-ZA8B")
        val refs = listOf("6014900000000011", "6014900000000022", "6014900000000033", "6014900000000044")
        val r = GiftCardParser.parse(codes.indices.joinToString("") { one.replace("CODE", codes[it]).replace("REF", refs[it]) })
        assertEquals(codes, r.cards.map { it.cardNumber })
        assertEquals(listOf(5000.0, 5000.0, 5000.0, 5000.0), r.cards.map { it.amount })
        assertEquals(LocalDate.of(2027, 12, 28), r.cards[0].expiry)
        assertEquals("Amazon Pay", r.brand)
    }
}
