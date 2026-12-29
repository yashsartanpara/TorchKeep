package com.captaintorch.vault.parse

import com.captaintorch.vault.data.Ifsc

/** Bank account details read from a pasted or shared message. Pure Kotlin. */
data class ParsedAccount(val holder: String, val number: String, val ifsc: String, val mmid: String = "", val customerId: String = "")

/**
 * Reads messages like the ones banks and people send:
 *
 *     Account number: 1234 5678 9012
 *     IFSC: ABCD0001234
 *     Account holder's name: TEST PERSON
 *     Bank name: Some Bank
 *
 * An IFSC and an account number are needed, and at least one of them labelled; the name and MMID are
 * taken when they are labelled.
 */
object AccountTextParser {
    private val IC = RegexOption.IGNORE_CASE
    private val IFSC_LABELLED = Regex("""ifsc(?:\s*code)?\s*[:\-–]?\s*([A-Z]{4}\s*0\s*[A-Z0-9]{6})\b""", IC)
    private val IFSC_ANY = Regex("""\b[A-Z]{4}0[A-Z0-9]{6}\b""")
    // "Account number", "A/c no.", "Acct No", "Account #": then digits, maybe spaced or dashed
    private val NUMBER_LABELLED = Regex(
        """(?:\ba/?c|\bacc(?:oun)?t|\baccount)\.?\s*(?:no\.?|number|num|#)?\s*[:\-–]?\s*(\d[\d \-]{4,24}\d)""", IC,
    )
    private val DIGIT_RUN = Regex("""(?<![\dA-Za-z])\d{9,18}(?![\dA-Za-z])""")
    private val CUSTOMER_ID = Regex("""\b(?:customer\s*id|cust(?:omer)?\.?\s*id|cif(?:\s*(?:no\.?|number|id))?|crn)\s*[:\-–]?\s*((?=[A-Z]*\d)[A-Z0-9]{5,20})\b""", IC)
    private val MMID = Regex("""\bmmid\s*[:\-–]?\s*(\d{7})\b""", IC)
    // At the start of a line, so "Bank name:" is never read as the holder's name
    private val HOLDER = Regex(
        """^\s*(?:account\s*holder(?:'?s)?(?:\s*name)?|a/?c\s*holder(?:'?s)?(?:\s*name)?|beneficiary(?:'?s)?(?:\s*name)?|account\s*name|holder(?:'?s)?\s*name|name)\s*[:\-–]\s*(.+)$""",
        setOf(IC, RegexOption.MULTILINE),
    )

    fun parse(text: String): ParsedAccount? {
        val t = text.replace('’', '\'').replace('‘', '\'').replace('\u00A0', ' ')
        val customerId = CUSTOMER_ID.find(t)?.groupValues?.get(1)?.uppercase().orEmpty()
        val ifscLabel = IFSC_LABELLED.find(t)
        val numberLabels = NUMBER_LABELLED.findAll(t).toList()
        // Labelled details only: a gift card message can hold a code shaped like an IFSC next to a long number
        if (ifscLabel == null && numberLabels.isEmpty()) return null
        val ifsc = (ifscLabel?.groupValues?.get(1) ?: IFSC_ANY.find(t.uppercase())?.value)
            ?.let(Ifsc::clean)?.takeIf(Ifsc::isValid) ?: return null
        val number = numberLabels.map { it.groupValues[1].filter(Char::isDigit) }.firstOrNull(Ifsc::isAccountNumber)
            ?: DIGIT_RUN.findAll(t).map { it.value }.filterNot { it.length == 10 && it[0] in "6789" } // a mobile number
                .filterNot { it == customerId }
                .maxByOrNull { it.length }
            ?: return null
        val holder = HOLDER.find(t)?.groupValues?.get(1)?.trim()?.replace(Regex("\\s+"), " ")
            ?.takeIf { it.any(Char::isLetter) && it.none(Char::isDigit) }.orEmpty()
        val mmid = MMID.find(t)?.groupValues?.get(1).orEmpty()
        return ParsedAccount(holder, number, ifsc, mmid, customerId)
    }
}
