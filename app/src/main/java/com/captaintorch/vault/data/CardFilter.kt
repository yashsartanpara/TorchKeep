package com.captaintorch.vault.data

/** The empty holder selects cards with no name. Null means all holders. */
data class CardFilter(
    val query: String = "",
    val type: CardType? = null,
    val holder: String? = null,
    val bank: String? = null,
) {
    private val terms = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    private val digits = terms.joinToString("").takeIf { it.isNotEmpty() && it.all(Char::isDigit) }

    fun matches(card: CreditCard, issuer: String): Boolean {
        if (type != null && type != card.type) return false
        if (bank != null && bank != issuer) return false
        if (holder != null && !card.holder.trim().equals(holder, ignoreCase = true)) return false
        if (terms.isEmpty()) return true
        // Keep number searches limited to the visible suffix.
        if (digits != null) return card.last4.contains(digits)
        val text = "${card.bank} $issuer ${card.name} ${card.network.label} ${card.holder} ${card.type.label} card"
        return terms.all { text.contains(it, ignoreCase = true) || card.last4.contains(it) }
    }
}
