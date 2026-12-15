package io.github.abdalrahmanalqaroot.stdnum.gulf

/**
 * UAE Emirates ID: 784-YYYY-NNNNNNN-C, 15 digits.
 *
 * Shape: country code 784 (ISO 3166-1 numeric for the UAE), a 4-digit year, a 7-digit serial and a
 * check digit, as described by the Federal Authority for Identity, Citizenship, Customs and Port
 * Security (ICP), https://icp.gov.ae. Checksum: Luhn (ISO/IEC 7812-1) over all 15 digits, as widely
 * published in public validators. ICP does not publish the algorithm, so the checksum rests on those
 * public implementations and not on an official specification. The year is not range checked.
 */
public object EmiratesId {
    private const val LENGTH = 15

    public fun compact(number: String): String = Digits.compact(number)

    public fun validate(number: String): String {
        val c = compact(number)
        if (c.length != LENGTH) throw InvalidLengthException("Emirates ID must have $LENGTH digits, got ${c.length}")
        Digits.requireDigits("Emirates ID", c)
        if (!c.startsWith("784")) throw InvalidFormatException("Emirates ID must start with 784")
        if (!Digits.luhnValid(c)) throw InvalidChecksumException("Emirates ID check digit does not match")
        return c
    }

    public fun isValid(number: String): Boolean = checked { validate(number) }

    public fun format(number: String): String {
        val c = validate(number)
        return "${c.substring(0, 3)}-${c.substring(3, 7)}-${c.substring(7, 14)}-${c.substring(14)}"
    }
}
