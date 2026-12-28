package com.captaintorch.vault.data

/**
 * Indian credit cards by issuer, for the Bank and Card name dropdowns.
 * Includes older and discontinued cards on purpose: people still carry them.
 * Names are short (no bank prefix, no "Credit Card" suffix) because the card tile shows bank + name.
 * Typing is always free text; this list only suggests.
 */
object CardCatalog {

    data class Issuer(val name: String, val aliases: List<String>, val cards: List<String>)

    val issuers: List<Issuer> = listOf(
        Issuer(
            "HDFC Bank", listOf("HDFC"),
            listOf(
                "Infinia", "Infinia Metal", "Diners Club Black", "Diners Club Black Metal", "Diners Club Privilege",
                "Diners Club Rewardz", "Diners ClubMiles", "Regalia Gold", "Regalia", "Regalia First", "Millennia",
                "MoneyBack", "MoneyBack+", "Freedom", "Platinum Times", "Titanium Times", "Easy EMI", "Solitaire",
                "Teacher's Platinum", "Doctor's Regalia", "Doctor's Superia", "Superia", "Platinum Plus", "Titanium Edge",
                "Swiggy", "Swiggy BLCK", "Swiggy ORNGE", "Tata Neu Infinity", "Tata Neu Plus", "Marriott Bonvoy",
                "6E Rewards IndiGo", "6E Rewards XL IndiGo", "Ka-ching 6E Rewards", "IRCTC", "IndianOil", "Shoppers Stop",
                "Shoppers Stop Black", "PhonePe Ultimo", "PhonePe UNO", "Paytm Select", "Paytm Mobile", "Paytm Digital",
                "Pixel Play", "Pixel Go", "Bharat Cashback", "RuPay", "UPI RuPay", "Business Regalia", "Business MoneyBack",
                "BizBlack Metal", "BizPower", "BizGrow", "BizFirst", "Retailio",
            ),
        ),
        Issuer(
            "ICICI Bank", listOf("ICICI"),
            listOf(
                "Emeralde Private Metal", "Emeralde", "Sapphiro", "Rubyx", "Coral", "Platinum Chip", "Amazon Pay",
                "Times Black", "MakeMyTrip Platinum", "MakeMyTrip Signature", "HPCL Super Saver", "HPCL Coral",
                "Emirates Skywards Emeralde", "Emirates Skywards Sapphiro", "Emirates Skywards Rubyx", "Adani One Signature",
                "Adani One Platinum", "Manchester United Signature", "Manchester United Platinum", "Ferrari Signature",
                "Ferrari Platinum", "Parakram Select", "Parakram", "Expressions", "Instant Platinum", "Coral RuPay",
                "Mine", "Unifare",
            ),
        ),
        Issuer(
            "SBI Card", listOf("SBI", "State Bank of India"),
            listOf(
                "Aurum", "Elite", "Prime", "Pulse", "Cashback", "SimplyCLICK", "SimplySAVE", "SimplySAVE UPI",
                "Miles", "Miles Elite", "Miles Prime", "BPCL", "BPCL Octane", "Tata Neu Infinity", "Tata Neu Plus",
                "Flipkart", "PhonePe SELECT BLACK", "PhonePe PURPLE", "Paytm", "Paytm SELECT", "Reliance", "Reliance Prime",
                "IRCTC Platinum", "IRCTC Premier", "Air India Signature", "Air India Platinum", "Etihad Guest",
                "Etihad Guest Premier", "Club Vistara", "Club Vistara Prime", "Yatra", "Apollo", "Titan", "Lifestyle Home Centre",
                "Lifestyle Home Centre Prime", "Lifestyle Home Centre Select", "Max", "Spar", "Fabindia", "Ola Money",
                "Doctor's", "Shaurya", "Shaurya Select", "Unnati", "Platinum", "Gold", "Flex (Google Pay)",
            ),
        ),
        Issuer(
            "Axis Bank", listOf("Axis", "Citi", "Citibank"),
            listOf(
                "Reserve", "Burgundy Private", "Magnus", "Magnus for Burgundy", "Atlas", "Horizon", "Olympus", "Primus",
                "Select", "Privilege", "Privilege Easy", "Privilege Amex", "Rewards", "MyZone", "MY Zone Easy", "Neo", "ACE",
                "Cashback", "Flipkart", "Flipkart SuperElite", "Airtel", "IndianOil", "IndianOil RuPay", "IndianOil Premium",
                "IndianOil Easy", "IndiGo", "IndiGo Premium", "Miles & More World", "Miles & More World Select", "Scapia",
                "Google Pay Flex", "Samsung Signature", "Samsung Infinite",
                "Vistara", "Vistara Signature", "Vistara Infinite", "SpiceJet Voyage", "SpiceJet Voyage Black",
                "Shoppers Stop", "LIC Platinum", "LIC Signature", "LIC RuPay", "My Wings", "Pride Platinum", "Pride Signature",
                "Aura", "Freecharge", "Freecharge Plus", "Supermoney RuPay", "Kiwi", "Kwik", "Fibe", "Insta Easy",
                // Citi cards migrated to Axis
                "Citi Prestige", "Citi PremierMiles", "Citi Rewards", "Citi Cashback", "IndianOil Citi",
            ),
        ),
        Issuer(
            "Kotak Mahindra Bank", listOf("Kotak"),
            listOf(
                "White Reserve", "White", "Solitaire", "Infinite", "Privy League Signature", "Zen Signature",
                "Royale Signature", "League Platinum", "Urbane Gold", "Essentia Platinum", "Delight Platinum", "Mojo Platinum",
                "Cashback+", "Cashback+ Prime", "Air", "Air+", "Air+ Prime", "811 #DreamDifferent", "Myntra",
                "IndianOil", "PVR INOX", "PVR Platinum", "PVR Gold", "IndiGo 6E Rewards", "IndiGo 6E Rewards XL",
                "UPI RuPay", "Corporate Gold",
            ),
        ),
        Issuer(
            "IndusInd Bank", listOf("IndusInd", "Indus"),
            listOf(
                "Pinnacle", "Legend", "Celesta", "Crest", "Iconia", "Indulge", "Pioneer Heritage", "Pioneer Legacy",
                "Pioneer Private", "Indus Solitaire", "Avios Visa Infinite", "Tiger", "Nexxt", "Platinum", "Platinum Aura Edge",
                "Platinum RuPay", "Samman RuPay", "Duo", "EazyDiner Signature", "EazyDiner Platinum", "CRED Gold",
                "Club Vistara Explorer", "Jet Airways Voyage",
            ),
        ),
        Issuer(
            "YES Bank", listOf("YES"),
            listOf(
                "Private", "RESERV", "Marquee", "First Exclusive", "First Preferred", "Elite+", "Select", "ACE", "Prosperity Edge",
                "Prosperity Rewards Plus", "Prosperity Business", "First Business", "Premia", "Wellness", "Wellness Plus",
                "BYOC", "PaisaSave", "Klick RuPay", "POP-Club RuPay", "Kiwi RuPay", "Uni RuPay", "FinBooster RuPay",
                "Zagg RuPay", "Anq RuPay",
            ),
        ),
        Issuer(
            "IDFC FIRST Bank", listOf("IDFC"),
            listOf(
                "Private", "Gaj", "Mayura", "Ashva", "Wealth", "Select", "Classic", "Millennia", "Power", "Power+",
                "HPCL Power+", "WOW", "SWYP", "Hello Cashback", "IndiGo Dual", "LIC Classic", "LIC Select", "Club Vistara",
                "Earn", "Digital", "Business Max", "Business Multiplier", "Business",
            ),
        ),
        Issuer(
            "RBL Bank", listOf("RBL"),
            listOf(
                "Insignia Preferred", "Icon", "World Safari", "Lumiere", "NOVA", "Platinum Maxima", "Platinum Maxima Plus",
                "Platinum Delight", "Titanium Delight", "Monthly Treats", "Popcorn", "Fun+", "Shoprite", "Cookies", "Play",
                "Super Binge", "IndianOil", "IndianOil XTRA", "IRCTC", "Paisabazaar Duet", "Zomato Edition",
                "Bajaj Finserv Platinum Choice", "Bajaj Finserv SuperCard", "Bajaj Finserv World Prime",
                "Bajaj Finserv Platinum Plus", "Bajaj Finserv DMart", "Bajaj Finserv Shop Daily", "LIC Platinum",
            ),
        ),
        Issuer(
            "Standard Chartered", listOf("StanChart", "SC", "Standard Chartered Bank"),
            listOf(
                "Priority Visa Infinite", "Ultimate", "Smart", "EaseMyTrip", "Rewards", "Platinum Rewards", "Manhattan Platinum",
                "Super Value Titanium", "Emirates World", "DigiSmart",
            ),
        ),
        Issuer(
            "HSBC", listOf("HSBC Bank"),
            listOf(
                "Premier", "TravelOne", "Live+", "Cashback", "Platinum", "Visa Platinum", "RuPay Platinum", "RuPay Cashback",
                "Smart Value", "Taj",
            ),
        ),
        Issuer(
            "American Express", listOf("Amex"),
            listOf(
                "Platinum Card", "Platinum Reserve", "Platinum Travel", "Gold Card", "Gold Charge", "Membership Rewards",
                "SmartEarn", "Corporate Platinum", "Corporate Gold",
            ),
        ),
        Issuer(
            "AU Small Finance Bank", listOf("AU", "AU Bank"),
            listOf(
                "Zenith+", "Zenith", "Vetta", "Altura Plus", "Altura", "LIT", "Xcite", "Xcite Ultra", 
                "SwipeUp", "ixigo", "NOMO", "Ananta", "Lakshya", "Tejas", "Prathama",
            ),
        ),
        Issuer(
            "Bank of Baroda (BOBCARD)", listOf("BOB", "BoB", "BOBCARD", "Bank of Baroda"),
            listOf(
                "Eterna", "Premier", "Select", "Easy", "Prime", "Cashback", "Etihad Guest", "Etihad Guest Premium",
                "HPCL Energie", "IRCTC", "Snapdeal", "Tiara", "Swavalamban", "Varunah", "Yoddha", "Empower",
                "Corporate",
            ),
        ),
        Issuer(
            "Federal Bank", listOf("Federal"),
            listOf("Celesta", "Imperio", "Signet", "Scapia", "OneCard", "Jupiter Edge"),
        ),
        Issuer("OneCard", listOf("One Card", "FPL"), listOf("OneCard Metal", "OneCard (SBM)", "OneCard (Federal)", "OneCard (BOB)", "OneCard (CSB)", "OneCard (IDFC)", "OneCard (South Indian Bank)", "OneCard (Indian Bank)")),
        Issuer("Scapia", listOf(), listOf("Scapia (Federal)", "Scapia (BOBCARD)", "Scapia RuPay")),
        Issuer("CSB Bank", listOf("CSB"), listOf("Edge CSB RuPay", "Jupiter Edge", "OneCard")),
        Issuer("SBM Bank", listOf("SBM"), listOf("Kredit.Pe", "ZET", "Paisa+", "OneCard")),
        Issuer("Equitas Small Finance Bank", listOf("Equitas"), listOf("Selfe")),
        Issuer("Punjab National Bank", listOf("PNB"), listOf("RuPay Select", "RuPay Platinum", "RuPay Millennial", "Patanjali RuPay Select", "Patanjali RuPay Platinum", "Global Gold", "Global Platinum", "Rakshak RuPay Select", "Rakshak RuPay Platinum", "Visa Signature", "Kiwi RuPay")),
        Issuer("Canara Bank", listOf("Canara"), listOf("RuPay Select", "RuPay Select Secured", "RuPay Platinum", "Visa Platinum", "Visa Gold", "Visa Classic")),
        Issuer("Union Bank of India", listOf("Union Bank", "UBI"), listOf("RuPay Select", "RuPay Platinum", "Visa Signature", "Visa Platinum")),
        Issuer("Bank of India", listOf("BOI"), listOf("RuPay Select", "RuPay Platinum", "Visa Signature", "Visa Platinum", "Mastercard Gold")),
        Issuer("Indian Bank", listOf(), listOf("RuPay Select", "RuPay Platinum")),
        Issuer("IDBI Bank", listOf("IDBI"), listOf("Euphoria", "Aspire", "Winnings", "Royale", "Imperium Platinum")),
        Issuer("Indian Overseas Bank", listOf("IOB"), listOf("RuPay Platinum", "RuPay Select", "Visa Classic")),
        Issuer("Central Bank of India", listOf("Central Bank"), listOf("RuPay Select", "RuPay Platinum")),
        Issuer("Bank of Maharashtra", listOf("Mahabank"), listOf("RuPay Platinum", "RuPay Select")),
        Issuer("South Indian Bank", listOf("SIB"), listOf("SIB OneCard", "RuPay Platinum", "Visa Signature")),
        Issuer("City Union Bank", listOf("CUB"), listOf("SalarySe LevelUp", "RuPay Platinum")),
        Issuer("Bandhan Bank", listOf("Bandhan"), emptyList()),
        Issuer("DBS Bank", listOf("DBS"), listOf("Vantage")),
        Issuer("Utkarsh Small Finance Bank", listOf("Utkarsh"), listOf("RuPay Select", "RuPay Platinum")),
        Issuer("Unity Small Finance Bank", listOf("Unity Bank"), listOf("BharatPe", "Unity Bank Credit Card")),
        Issuer("Karnataka Bank", listOf(), listOf("RuPay Platinum", "Visa Signature")),
        Issuer("Karur Vysya Bank", listOf("KVB"), listOf("RuPay Platinum", "Visa Signature")),
        Issuer("Tata Neu", listOf(), listOf("Tata Neu Infinity (HDFC)", "Tata Neu Plus (HDFC)", "Tata Neu Infinity (SBI)", "Tata Neu Plus (SBI)")),
        Issuer("Kiwi", listOf(), listOf("Kiwi (YES)", "Kiwi (Axis)", "Kiwi (PNB)")),
        Issuer("Slice", listOf(), listOf("Slice Super Card")),
        Issuer("Uni", listOf(), listOf("Uni Pay 1/3rd", "Uni Carbon")),
        Issuer("Other", listOf(), emptyList()),
    )

    /** Banks whose name or alias contains [query] (case-insensitive). Empty query = all. */
    fun banks(query: String): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return issuers.map { it.name }
        return issuers.filter { i -> i.name.lowercase().contains(q) || i.aliases.any { it.lowercase().contains(q) } }
            .sortedBy { i -> if (i.name.lowercase().startsWith(q) || i.aliases.any { it.lowercase() == q }) 0 else 1 }
            .map { it.name }
    }

    fun issuerFor(bank: String): Issuer? {
        val b = bank.trim().lowercase()
        if (b.isEmpty()) return null
        return issuers.find { it.name.lowercase() == b } ?: issuers.find { i -> i.aliases.any { it.lowercase() == b } }
    }

    /** A suggestion for the Card name field; [bank] is set when the card was found under another bank. */
    data class CardHit(val card: String, val bank: String)

    /**
     * Card suggestions. With a known bank: that bank's cards matching [query].
     * Without one: matching cards across all banks (so "Scapia" or "Regalia" also fills in the bank).
     */
    fun cards(bank: String, query: String, limit: Int = 60): List<CardHit> {
        val q = query.trim().lowercase()
        val issuer = issuerFor(bank)
        if (issuer != null) {
            return issuer.cards.filter { q.isEmpty() || it.lowercase().contains(q) }
                .sortedBy { if (it.lowercase().startsWith(q)) 0 else 1 }
                .map { CardHit(it, issuer.name) }.take(limit)
        }
        if (q.length < 2) return emptyList()
        return issuers.flatMap { i -> i.cards.filter { it.lowercase().contains(q) }.map { CardHit(it, i.name) } }
            .sortedBy { if (it.card.lowercase().startsWith(q)) 0 else 1 }
            .take(limit)
    }

    val totalCards: Int get() = issuers.sumOf { it.cards.size }
}
