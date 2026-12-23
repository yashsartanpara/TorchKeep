package com.captaintorch.vault.parse

import java.time.LocalDate
import java.time.YearMonth

data class ParsedCard(
    val cardNumber: String,
    val pin: String?,
    val amount: Double? = null,
    val expiry: LocalDate? = null,
    /** Set only when one paste holds codes from two or more brands; otherwise [ParseResult.brand] covers all. */
    val brand: String? = null,
)

data class ParseResult(val cards: List<ParsedCard>, val brand: String?)

/**
 * Kotlin port of the CaptainTorch web Gift Card Extractor (app/tools/gift-card/page.tsx).
 * Phase 1 and 2 (card number + PIN) follow the web logic exactly; this version also pulls
 * amount, expiry, brand and Amazon-style dashed claim codes.
 */
object GiftCardParser {
    private const val PIN_KW = "(?:pin|code|cvv|pwd|password)"
    private val IC = RegexOption.IGNORE_CASE

    private val STRUCT_RE = Regex("""([A-Z0-9]{16})[^0-9\n]{0,60}?$PIN_KW[^0-9\n]{0,30}?(\d{6})(?!\d)""", IC)
    private val CARD_RE = Regex("""(?<![A-Z0-9])([A-Z0-9]{16})(?![A-Z0-9])""", IC)
    private val DASHED_RE = Regex("""(?<![A-Za-z0-9-])([A-Z0-9]{4}-[A-Z0-9]{6}-[A-Z0-9]{4,5})(?![A-Za-z0-9-])""")
    /** Codes printed in groups: "6001 2200 1234 5678" (Flipkart, Pine Labs), Google Play's 4 or 5 groups of 4. */
    private val GROUPED_RE = Regex("""(?<![A-Za-z0-9-])([A-Z0-9]{4}(?:( |-)[A-Z0-9]{4})(?:\2[A-Z0-9]{4}){2,3})(?![A-Za-z0-9-])""", IC)
    /** "Voucher code: …", "Claim code - …", "Gift card no …": any 10 to 20 character code after such a label. */
    private val CODE_LABEL = Regex("""(?:voucher|gift ?card|e-?gift|egv|claim|redemption|redeem|promo|gift|card)\s*(?:code|no\.?|number|#)\s*(?:is)?\s*[:\-–]?\s*""", IC)
    private val CODE_TOKEN = Regex("""[A-Z0-9]+""", IC)
    private val NOT_CODE = setOf("PIN", "VALID", "VALIDITY", "EXPIRY", "EXPIRES", "EXP", "AMOUNT", "VALUE", "RS", "INR", "AND", "IS", "FOR", "OF", "WORTH", "CODE", "BALANCE")
    private val LABELED_PIN = Regex("""$PIN_KW[^0-9]{0,30}(\d{6})(?!\d)""", IC)
    private val BARE_PIN = Regex("""(?<!\d)(\d{6})(?!\d)""")
    private val PIN_HINT = Regex("""pin|code|pwd|pass""", IC)
    /** "PIN: " / "Pin -" / "Password" immediately before a number means that number is a PIN. */
    private val PIN_LABEL_BEFORE = Regex("""(?:\bpin|password|\bpwd)\b[^A-Za-z0-9]{0,6}$""", IC)

    private val EXP_KW = Regex("""valid|expir|\bexp\b|till|until|upto|up to|use by|use before""", IC)
    private val ORDER_KW = Regex("""order|issued?|purchased?|txn|transaction|invoice|bought|delivered|date of""", IC)
    private val CURRENCY_AMT = Regex("""(?:₹|(?<![A-Za-z])(?:rs\.?|inr))\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""", IC)
    private val LABEL_AMT = Regex("""(?:amount|value|denomination|balance|worth)[^0-9\n]{0,20}?([0-9][0-9,]*(?:\.[0-9]{1,2})?)""", IC)

    private val BRANDS: List<Pair<String, Regex>> = listOf(
        "Amazon" to """\bamazon|\bamzn""", "Flipkart" to """\bflipkart""", "Myntra" to """\bmyntra""",
        "Ajio" to """\bajio""", "Swiggy" to """\bswiggy""", "Zomato" to """\bzomato""",
        "Blinkit" to """\bblinkit""", "Zepto" to """\bzepto""", "BigBasket" to """\bbig ?basket""",
        "Croma" to """\bcroma\b""", "Reliance Digital" to """\breliance digital""",
        "Tanishq" to """\btanishq""", "CaratLane" to """\bcaratlane""", "Titan" to """\btitan\b""",
        "Kalyan Jewellers" to """\bkalyan""", "Malabar Gold" to """\bmalabar""", "Joyalukkas" to """\bjoyalukkas""",
        "Nykaa" to """\bnykaa""", "Lenskart" to """\blenskart""", "Decathlon" to """\bdecathlon""",
        "IKEA" to """\bikea\b""", "Pantaloons" to """\bpantaloons""", "Shoppers Stop" to """\bshoppers ?stop""",
        "Westside" to """\bwestside""", "Tata CLiQ" to """\btata ?cliq""", "Tata Neu" to """\btata ?neu""",
        "MakeMyTrip" to """\bmake ?my ?trip""", "Yatra" to """\byatra\b""", "Cleartrip" to """\bcleartrip""",
        "Uber" to """\buber\b""", "BookMyShow" to """\bbook ?my ?show""", "PVR INOX" to """\bpvr\b|\binox\b""",
        "Starbucks" to """\bstarbucks""", "Domino's" to """\bdomino""", "McDonald's" to """\bmcdonald""",
        "Google Play" to """\bgoogle ?play""", "Apple" to """\bapple\b|\bitunes""", "Pluxee" to """\bpluxee|\bsodexo""",
    ).map { (name, re) -> name to Regex(re, IC) }

    private class Hit(val value: String, val line: Int, val pin: String?)

    fun parse(raw: String): ParseResult {
        val text = raw.replace("\r\n", "\n").replace('\r', '\n')
        val lines = text.split('\n')
        val lineStarts = IntArray(lines.size)
        run { var off = 0; lines.forEachIndexed { i, l -> lineStarts[i] = off; off += l.length + 1 } }
        fun lineOf(offset: Int): Int {
            var lo = 0; var hi = lines.size - 1
            while (lo < hi) { val mid = (lo + hi + 1) / 2; if (lineStarts[mid] <= offset) lo = mid else hi = mid - 1 }
            return lo
        }

        val hits = mutableListOf<Hit>()
        val seen = HashSet<String>()

        // Amazon emails pair a claim code (XXXX-XXXXXX-XXXXX) with an all-digit 16-number PIN.
        // That PIN is not a card, so all-digit 16-numbers are dropped whenever claim codes are present.
        val hasClaimCodes = DASHED_RE.containsMatchIn(text)
        fun isPinNotCard(v: String, line: String, col: Int): Boolean =
            v.all(Char::isDigit) && (hasClaimCodes || PIN_LABEL_BEFORE.containsMatchIn(line.substring(0, col)))

        // Phase 1 (structural): packed web-copied text like "QWIKBN81VER16328Card PINAmount119207"
        for (m in STRUCT_RE.findAll(text)) {
            val v = m.groupValues[1].uppercase()
            if (v.none(Char::isDigit)) continue
            val li = lineOf(m.range.first)
            if (isPinNotCard(v, lines[li], m.range.first - lineStarts[li])) continue
            if (seen.add(v)) hits += Hit(v, li, m.groupValues[2])
        }

        // Phase 2 (line by line): delimited cards in emails, tables, SMS
        class Span(val value: String, val line: Int, val col: Int, val end: Int)
        val spans = mutableListOf<Span>()
        lines.forEachIndexed { li, line ->
            for (m in CARD_RE.findAll(line)) {
                val v = m.groupValues[1].uppercase()
                if (v.any(Char::isDigit) && v !in seen && !isPinNotCard(v, line, m.range.first)) {
                    spans += Span(v, li, m.range.first, m.range.last + 1)
                }
            }
            for (m in DASHED_RE.findAll(line)) {
                val v = m.groupValues[1]
                if (v.any(Char::isDigit) && v !in seen) spans += Span(v, li, m.range.first, m.range.last + 1)
            }
            // Spaced or dashed groups of 4, saved without the gaps
            for (m in GROUPED_RE.findAll(line)) {
                val v = m.groupValues[1].replace(" ", "").replace("-", "").uppercase()
                if (DASHED_RE.matches(m.groupValues[1])) continue
                if (v.any(Char::isDigit) && v !in seen && !isPinNotCard(v, line, m.range.first)) spans += Span(v, li, m.range.first, m.range.last + 1)
            }
            // A labelled code of another length (Amazon Shopping Voucher, Google Play), up to the next word that isn't part of it
            for (m in CODE_LABEL.findAll(line)) {
                var end = m.range.last + 1
                val sb = StringBuilder()
                var pos = end
                while (true) {
                    val t = CODE_TOKEN.matchAt(line, pos) ?: break
                    val tok = t.value.uppercase()
                    if (tok in NOT_CODE || sb.length + tok.length > 20) break
                    sb.append(tok); end = t.range.last + 1
                    val sep = line.getOrNull(end)
                    if ((sep == ' ' || sep == '-') && line.getOrNull(end + 1)?.isLetterOrDigit() == true) pos = end + 1 else break
                }
                val v = sb.toString()
                if (v.length in 10..20 && v.any(Char::isDigit) && v.any(Char::isLetter) || v.length == 16 && v.all(Char::isDigit)) {
                    if (v !in seen && spans.none { it.line == li && it.value.replace("-", "") == v } && !isPinNotCard(v, line, m.range.last + 1)) {
                        spans += Span(v, li, m.range.last + 1, end)
                    }
                }
            }
        }
        for (s in spans.sortedWith(compareBy({ it.line }, { it.col }))) {
            if (!seen.add(s.value)) continue
            val pin = if ('-' in s.value) null else findPin(lines, s.line, s.col, s.end)
            hits += Hit(s.value, s.line, pin)
        }

        val cardLines = hits.map { it.line }.toHashSet()
        var cards = hits.sortedBy { it.line }.map { h ->
            val masks = listOfNotNull(h.value, h.pin)
            ParsedCard(
                cardNumber = h.value,
                pin = h.pin,
                amount = nearby(lines, h.line, cardLines) { l, same -> amountIn(mask(l, masks), same) },
                expiry = nearby(lines, h.line, cardLines) { l, same -> expiryIn(mask(l, masks), same) },
            )
        }

        // One validity line shared by several cards ("All vouchers valid till 31 Mar 2028")
        if (cards.any { it.expiry == null }) {
            val all = lines.mapNotNull { l -> EXP_KW.find(l)?.let { Dates.first(l, it.range.first) } }.toSet()
            if (all.size == 1) cards = cards.map { if (it.expiry == null) it.copy(expiry = all.first()) else it }
        }

        // Several brands in one paste ("Amazon … code, Flipkart … code"): the brand named on a card's own
        // line or above it (back to the previous card) belongs to it; cards with none take the one before.
        val sortedHits = hits.sortedBy { it.line }
        var last: String? = null
        val perCard = sortedHits.map { h ->
            val found = brandInLine(mask(lines[h.line], listOfNotNull(h.value, h.pin)))
                ?: (h.line - 1 downTo maxOf(h.line - 6, 0)).asSequence().takeWhile { it !in cardLines }
                    .firstNotNullOfOrNull { brandInLine(lines[it]) }
            (found ?: last).also { last = it }
        }
        if (perCard.filterNotNull().distinct().size >= 2) cards = cards.mapIndexed { i, c -> c.copy(brand = perCard[i]) }

        val brand = detectBrand(text) ?: if (hits.any { '-' in it.value }) "Amazon" else null
        return ParseResult(cards, brand)
    }

    /** Same-line then up to 4 lines either side, exactly like the web tool. */
    private fun findPin(lines: List<String>, li: Int, col: Int, end: Int): String? {
        val raw = lines[li]
        val masked = raw.substring(0, col) + " ".repeat(end - col) + raw.substring(end)
        LABELED_PIN.find(masked)?.let { return it.groupValues[1] }
        BARE_PIN.find(masked)?.let { return it.groupValues[1] }
        for (r in 1..4) for (dir in intArrayOf(-1, 1)) {
            val i = li + dir * r
            if (i < 0 || i >= lines.size) continue
            val adj = lines[i]
            LABELED_PIN.find(adj)?.let { return it.groupValues[1] }
            if (PIN_HINT.containsMatchIn(adj)) {
                BARE_PIN.find(adj)?.let { return it.groupValues[1] }
                // Header row ("PIN    Amount") with the values on the next line (Woohoo / Pine Labs emails)
                val below = i + 1
                if (below < lines.size && below != li) BARE_PIN.find(lines[below])?.let { return it.groupValues[1] }
            }
        }
        return null
    }

    /**
     * Looks on the card's own line, then forward, then backward (max 4 lines each way),
     * never crossing into another card's line so card 2 doesn't steal card 1's details.
     */
    private fun <T> nearby(lines: List<String>, li: Int, cardLines: Set<Int>, probe: (String, Boolean) -> T?): T? {
        probe(lines[li], true)?.let { return it }
        for (i in li + 1..minOf(li + 4, lines.size - 1)) {
            if (i in cardLines) break
            probe(lines[i], false)?.let { return it }
        }
        for (i in li - 1 downTo maxOf(li - 4, 0)) {
            if (i in cardLines) break
            probe(lines[i], false)?.let { return it }
        }
        return null
    }

    private fun mask(line: String, tokens: List<String>): String {
        var out = line
        for (t in tokens) out = out.replace(t, " ".repeat(t.length), ignoreCase = true)
        return out
    }

    private fun amountIn(line: String, @Suppress("UNUSED_PARAMETER") sameLine: Boolean): Double? {
        val m = CURRENCY_AMT.find(line) ?: LABEL_AMT.find(line) ?: return null
        return m.groupValues[1].replace(",", "").toDoubleOrNull()?.takeIf { it in 1.0..10_000_000.0 }
    }

    private fun expiryIn(line: String, sameLine: Boolean): LocalDate? {
        val kw = EXP_KW.find(line)
        if (kw != null) return Dates.first(line, kw.range.first) ?: if (sameLine) Dates.first(line) else null
        // A bare date on the card's own row (tables) is usually its expiry, unless it's an order date
        if (sameLine && !ORDER_KW.containsMatchIn(line)) return Dates.first(line)
        return null
    }

    /** The brand named first on this line, if any. */
    private fun brandInLine(line: String): String? =
        BRANDS.mapNotNull { (name, re) -> re.find(line)?.let { name to it.range.first } }.minByOrNull { it.second }?.first

    private fun detectBrand(text: String): String? =
        BRANDS.map { (name, re) -> name to re.findAll(text).count() }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }?.first
}

internal object Dates {
    private val FULL = listOf(
        "january", "february", "march", "april", "may", "june",
        "july", "august", "september", "october", "november", "december",
    )

    private fun month(word: String): Int? {
        val w = word.lowercase()
        if (w.length < 3) return null
        val i = FULL.indexOfFirst { it.startsWith(w.take(3)) }
        if (i < 0) return null
        return if (FULL[i].startsWith(w) || w == "sept") i + 1 else null
    }

    private fun year(s: String): Int = s.toInt().let { if (s.length == 2) 2000 + it else it }

    private fun date(y: Int, m: Int, d: Int): LocalDate? =
        if (y !in 2000..2100) null else runCatching { LocalDate.of(y, m, d) }.getOrNull()

    private val parsers: List<Pair<Regex, (List<String>) -> LocalDate?>> = listOf(
        // 2027-12-31
        Regex("""(?<!\d)(\d{4})[-/.](\d{1,2})[-/.](\d{1,2})(?!\d)""") to { g -> date(g[1].toInt(), g[2].toInt(), g[3].toInt()) },
        // 31/12/2027, 31-12-27 (Indian day-first; flips if the first part can't be a month... or day)
        Regex("""(?<!\d)(\d{1,2})[-/.](\d{1,2})[-/.](\d{4}|\d{2})(?!\d)""") to { g ->
            val a = g[1].toInt(); val b = g[2].toInt(); val y = year(g[3])
            if (b > 12 && a <= 12) date(y, a, b) else date(y, b, a)
        },
        // 31 Dec 2027, 31st December, 2027, 08-Jan-28
        Regex("""(?<!\d)(\d{1,2})(?:st|nd|rd|th)?[\s\-/.,]*([A-Za-z]{3,9})[\s\-/.,']*(\d{4}|\d{2})(?!\d)""") to { g ->
            month(g[2])?.let { date(year(g[3]), it, g[1].toInt()) }
        },
        // Dec 31, 2027
        Regex("""(?<![A-Za-z])([A-Za-z]{3,9})[\s.\-]*(\d{1,2})(?:st|nd|rd|th)?[,\s\-]+(\d{4})(?!\d)""") to { g ->
            month(g[1])?.let { date(g[3].toInt(), it, g[2].toInt()) }
        },
        // Dec 2027 -> last day of that month
        Regex("""(?<![A-Za-z])([A-Za-z]{3,9})[\s.\-',]*(\d{4})(?!\d)""") to { g ->
            month(g[1])?.let { m -> g[2].toInt().takeIf { it in 2000..2100 }?.let { YearMonth.of(it, m).atEndOfMonth() } }
        },
    )

    /** Earliest valid date at or after [from]; on ties the more specific pattern wins. */
    fun first(s: String, from: Int = 0): LocalDate? {
        var best: Pair<Int, LocalDate>? = null
        for ((re, build) in parsers) {
            for (m in re.findAll(s, from)) {
                val d = build(m.groupValues) ?: continue
                if (best == null || m.range.first < best.first) best = m.range.first to d
                break
            }
        }
        return best?.second
    }
}
