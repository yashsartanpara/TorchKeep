package com.captaintorch.vault.parse

/** Decides what a photo shared into TorchKeep shows: a gift card (or several) or a bank card. Pure Kotlin. */
object SharedPhoto {
    sealed interface Found {
        /** Text to open in the gift card paste screen. */
        data class Gift(val text: String) : Found
        data class Card(val scan: ScannedCard) : Found
        /** A screenshot of account details: a bank card never shows an IFSC. */
        data class Account(val account: ParsedAccount) : Found
    }

    private val IC = RegexOption.IGNORE_CASE
    private val GIFT_WORDS = Regex("""gift|voucher|e-?gv\b|\begv\b|claim|redeem|\bpin\b""", IC)
    private val CARD_WORDS = Regex(
        """valid\s*(?:thru|through|till|upto)|good\s*thru|\bcvv\b|\bcvc\b|credit|debit|\bvisa\b|mastercard|rupay|american express|member since|authori[sz]ed signature""", IC,
    )

    /** [lines]: OCR lines of the photo. Null when it holds neither. */
    fun classify(lines: List<String>, thisYear: Int = java.time.LocalDate.now().year): Found? {
        val text = lines.joinToString("\n")
        AccountTextParser.parse(text)?.let { return Found.Account(it) }
        val card = CardTextParser.parse(lines, thisYear)
        val giftWords = GIFT_WORDS.containsMatchIn(text)
        // A bank card looks like one (expiry or card words) and doesn't talk about gift cards
        if (card.number != null && (card.expMonth != null || CARD_WORDS.containsMatchIn(text)) && !giftWords) return Found.Card(card)
        if (GiftCardParser.parse(text).cards.isNotEmpty()) return Found.Gift(text)
        return card.number?.let { Found.Card(card) }
    }
}
