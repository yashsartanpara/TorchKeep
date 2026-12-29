package com.captaintorch.vault.data

/**
 * Indian bank account details, checked offline. An IFSC is 11 characters: 4 letters for the bank,
 * a 0, then 6 letters or digits for the branch. The first four letters name the bank, so the bank
 * is known without a lookup. Branches are not: that would need a list of 1.6 lakh branches.
 */
object Ifsc {
    private val SHAPE = Regex("^[A-Z]{4}0[A-Z0-9]{6}$")

    /** Bank code to display name, and the name its logo is registered under in [BankBrands] when that differs. */
    private val banks: Map<String, Pair<String, String?>> = mapOf(
        "HDFC" to ("HDFC Bank" to null), "ICIC" to ("ICICI Bank" to null),
        "SBIN" to ("State Bank of India" to "SBI Card"), "UTIB" to ("Axis Bank" to null),
        "KKBK" to ("Kotak Mahindra Bank" to null), "INDB" to ("IndusInd Bank" to null),
        "YESB" to ("YES Bank" to null), "IDFB" to ("IDFC FIRST Bank" to null),
        "RATN" to ("RBL Bank" to null), "SCBL" to ("Standard Chartered" to null),
        "HSBC" to ("HSBC" to null), "AUBL" to ("AU Small Finance Bank" to null),
        "BARB" to ("Bank of Baroda" to "Bank of Baroda (BOBCARD)"), "FDRL" to ("Federal Bank" to null),
        "CSBK" to ("CSB Bank" to null), "STCB" to ("SBM Bank" to null),
        "ESFB" to ("Equitas Small Finance Bank" to null), "PUNB" to ("Punjab National Bank" to null),
        "CNRB" to ("Canara Bank" to null), "UBIN" to ("Union Bank of India" to null),
        "BKID" to ("Bank of India" to null), "IDIB" to ("Indian Bank" to null),
        "IBKL" to ("IDBI Bank" to null), "IOBA" to ("Indian Overseas Bank" to null),
        "CBIN" to ("Central Bank of India" to null), "MAHB" to ("Bank of Maharashtra" to null),
        "SIBL" to ("South Indian Bank" to null), "CIUB" to ("City Union Bank" to null),
        "BDBL" to ("Bandhan Bank" to null), "DBSS" to ("DBS Bank" to null),
        "UTKS" to ("Utkarsh Small Finance Bank" to null), "KARB" to ("Karnataka Bank" to null),
        "KVBL" to ("Karur Vysya Bank" to null), "DCBL" to ("DCB Bank" to null),
        "DLXB" to ("Dhanlaxmi Bank" to null), "JAKA" to ("J&K Bank" to null),
        "PSIB" to ("Punjab & Sind Bank" to null), "SRCB" to ("Saraswat Bank" to null),
        "TMBL" to ("Tamilnad Mercantile Bank" to null), "UCBA" to ("UCO Bank" to null),
        "AIRP" to ("Airtel Payments Bank" to null), "PYTM" to ("Paytm Payments Bank" to null),
        "FINO" to ("Fino Payments Bank" to null), "IPOS" to ("India Post Payments Bank" to null),
        "JSFB" to ("Jana Small Finance Bank" to null), "SURY" to ("Suryoday Small Finance Bank" to null),
        "UJVN" to ("Ujjivan Small Finance Bank" to null), "ESMF" to ("ESAF Small Finance Bank" to null),
        "CITI" to ("Citibank" to null), "DEUT" to ("Deutsche Bank" to null),
        "NTBL" to ("Nainital Bank" to null), "COSB" to ("Cosmos Bank" to null),
    )

    /** Upper case, without spaces: how an IFSC is typed or pasted. */
    fun clean(s: String): String = s.uppercase().filter { it.isLetterOrDigit() }

    fun isValid(ifsc: String): Boolean = SHAPE.matches(ifsc)

    /** The bank's name for an IFSC whose first four letters are known, else null. */
    fun bank(ifsc: String): String? = banks[clean(ifsc).take(4)]?.first

    /** The logo for an IFSC's bank, when TorchKeep has one. */
    /** Letters and digits only, as banks print it, at most 20. */
    fun cleanCustomerId(s: String): String = s.filter { it.isLetterOrDigit() && it.code < 128 }.uppercase().take(20)

    internal fun brand(ifsc: String): BankBrands.Brand? = banks[clean(ifsc).take(4)]?.let { (name, logo) -> BankBrands.forName(logo ?: name) }

    /** Account numbers in India are 9 to 18 digits; a few older ones are shorter. */
    fun isAccountNumber(s: String): Boolean = s.length in 6..18 && s.all { it.isDigit() }

    /** MMID: 7 digits, for IMPS transfers with the account holder's mobile number. */
    fun isMmid(s: String): Boolean = s.length == 7 && s.all { it.isDigit() }
}
