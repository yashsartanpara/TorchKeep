package com.captaintorch.vault.parse

import com.captaintorch.vault.data.Network
import com.captaintorch.vault.data.luhnValid

/** What could be read off a photo of the front (or back) of a card. Any field may be missing. */
data class ScannedCard(
    val number: String? = null,
    val expMonth: Int? = null,
    val expYear: Int? = null,
    val holder: String? = null,
) {
    val isEmpty get() = number == null && expMonth == null && holder == null
}

/** Turns OCR text lines from a card photo into card fields. Pure Kotlin, no Android. */
object CardTextParser {

    private val DIGIT_RUN = Regex("""(?:\d[ \-]?){12,22}""")
    private val EXPIRY = Regex("""(?<!\d)(0[1-9]|1[0-2])\s?[/\-]\s?(\d{4}|\d{2})(?!\d)""")

    private val NOT_A_NAME = setOf(
        "VALID", "THRU", "FROM", "UPTO", "UP", "TO", "MONTH", "YEAR", "GOOD", "EXPIRES", "EXPIRY", "EXP", "END", "MEMBER", "SINCE",
        "BANK", "CARD", "CREDIT", "DEBIT", "VISA", "MASTERCARD", "RUPAY", "AMEX", "AMERICAN", "EXPRESS", "DINERS", "CLUB",
        "DISCOVER", "JCB", "PLATINUM", "GOLD", "SIGNATURE", "INFINITE", "WORLD", "ELITE", "SELECT", "PREMIER", "PRIVATE",
        "BUSINESS", "CORPORATE", "INTERNATIONAL", "ELECTRONIC", "USE", "ONLY", "CONTACTLESS", "REWARDS", "CASHBACK", "LIFETIME",
        "FREE", "HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "YES", "IDFC", "FIRST", "INDUSIND", "RBL", "HSBC", "STANDARD", "CHARTERED",
        "CITI", "AU", "SMALL", "FINANCE", "FEDERAL", "BOB", "BARODA", "EQUITAS", "ONECARD", "SCAPIA", "REGALIA", "INFINIA",
        "DINERS", "MILLENNIA", "MAGNUS", "ATLAS", "AMAZON", "PAY", "FLIPKART", "SWIGGY", "TATA", "NEU", "RESERV", "ETERNA",
        "SELFE", "LIT", "MOMENTUM", "CUSTOMER", "SERVICE", "AUTHORIZED", "SIGNATURE", "NOT", "TRANSFERABLE", "PROPERTY", "OF",
        "THE", "THIS", "IS", "IF", "FOUND", "PLEASE", "RETURN", "CALL", "WWW", "COM", "IN", "LIMITED", "LTD",
    )

    fun parse(lines: List<String>, thisYear: Int = java.time.LocalDate.now().year): ScannedCard {
        val text = lines.joinToString("\n")

        // Card number: the longest Luhn-valid 13-19 digit run (spaces/dashes allowed between groups).
        val number = DIGIT_RUN.findAll(text)
            .map { it.value.filter(Char::isDigit) }
            .flatMap { d -> candidates(d) }
            .filter { it.length in 13..19 && luhnValid(it) }
            .maxByOrNull { it.length }
            ?: splitNumber(lines)

        // Expiry: of all MM/YY on the card, the latest plausible one (the first is usually "valid from").
        val expiries = EXPIRY.findAll(text).mapNotNull { m ->
            val mm = m.groupValues[1].toInt()
            val y = m.groupValues[2].toInt().let { if (it < 100) 2000 + it else it }
            if (y in (thisYear - 15)..(thisYear + 20)) mm to y else null
        }.toList()
        val expiry = expiries.maxByOrNull { (m, y) -> y * 12 + m }

        val holder = lines.asSequence()
            .map { it.trim().replace(Regex("\\s+"), " ") }
            .filter(::looksLikeName)
            .maxByOrNull { it.length }

        return ScannedCard(number, expiry?.first, expiry?.second, holder)
    }

    /** Bracket lines and borders printed around the digits, which OCR reads as | [ ! l I. */
    private val GROUP_NOISE = Regex("""[|\[\]!lI:;.,'"()]""")

    /**
     * Numbers printed over two lines ("5363 0320" above "9196 7763", YES Bank backs): 4-digit groups from
     * lines that hold nothing but digits, joined in reading order. A bracket read as a leading or trailing
     * "1" is tried both ways. Only an answer that is the one Luhn-valid number with a known network is kept.
     */
    private fun splitNumber(lines: List<String>): String? {
        val groups = mutableListOf<List<String>>()
        for (l in lines) {
            if (EXPIRY.containsMatchIn(l)) continue
            val clean = GROUP_NOISE.replace(l, " ").trim()
            if (clean.isEmpty() || !clean.all { it.isDigit() || it == ' ' || it == '-' }) continue
            for (g in clean.split(' ', '-').filter { it.isNotEmpty() }) when (g.length) {
                4 -> groups += listOf(g)
                5 -> groups += listOf(g.drop(1), g.dropLast(1))
                8 -> { groups += listOf(g.take(4)); groups += listOf(g.drop(4)) }
            }
        }
        if (groups.size !in 4..8) return null
        val found = HashSet<String>()
        for (i in 0..groups.size - 4) {
            var joins = listOf("")
            for (variants in groups.subList(i, i + 4)) joins = joins.flatMap { j -> variants.map { j + it } }
            found += joins.filter { luhnValid(it) && Network.detect(it) != Network.UNKNOWN }
        }
        return found.singleOrNull()
    }

    private val CVV_LABELED = Regex("""(?i)(?:cvv2?|cvc2?|cv2|security code)\D{0,5}(\d{3,4})(?!\d)""")
    private val SHORT_RUN = Regex("""(?<!\d)\d{3,4}(?!\d)""")

    /**
     * CVV from pasted text (e.g. "number / expiry / CVV" on 3 lines): a labelled CVV, else the only
     * 3-4 digit group left once the card number and expiry are taken out. Null when unsure.
     */
    fun cvv(text: String, number: String?): String? {
        var t = DIGIT_RUN.replace(text) { m ->
            if (number != null && m.value.filter(Char::isDigit).contains(number)) " " else m.value
        }
        t = EXPIRY.replace(t, " ")
        CVV_LABELED.find(t)?.let { return it.groupValues[1] }
        return SHORT_RUN.findAll(t).map { it.value }.toList().singleOrNull()
    }

    /** OCR sometimes glues a stray digit or two onto either end; trim those, but only keep a real network prefix. */
    private fun candidates(d: String): Sequence<String> = sequence {
        yield(d)
        if (d.length in 17..21) for (cut in 1..2) {
            yieldAll(listOf(d.drop(cut), d.dropLast(cut)).filter { Network.detect(it) != Network.UNKNOWN })
        }
    }

    private fun looksLikeName(s: String): Boolean {
        if (s.length !in 4..28) return false
        if (!s.all { it.isLetter() || it == ' ' || it == '.' || it == '\'' }) return false
        val letters = s.filter(Char::isLetter)
        if (letters.any { it.isLowerCase() }) return false // embossed names are upper case
        val words = s.split(' ', '.').filter { it.isNotEmpty() }
        if (words.size !in 2..4) return false
        if (words.any { it.uppercase() in NOT_A_NAME }) return false
        return words.count { it.length >= 2 } >= 2
    }
}
