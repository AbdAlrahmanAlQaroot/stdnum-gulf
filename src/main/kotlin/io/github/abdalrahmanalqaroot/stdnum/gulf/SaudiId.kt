package io.github.abdalrahmanalqaroot.stdnum.gulf

/**
 * Saudi national ID (starts with 1) or iqama / resident ID (starts with 2): 10 digits.
 *
 * Length and leading digit: Saudi Ministry of Interior / Absher conventions as documented in public
 * validators. Checksum: the Luhn algorithm (ISO/IEC 7812-1) over all 10 digits, which is how Saudi
 * ID validators are widely published. The authority does not publish the algorithm itself, so the
 * checksum rests on those public implementations and not on an official specification.
 * [format] returns the compact form because no grouping is defined.
 */
public object SaudiId {
    private const val LENGTH = 10

    public fun compact(number: String): String = Digits.compact(number)

    public fun validate(number: String): String {
        val c = compact(number)
        if (c.length != LENGTH) throw InvalidLengthException("Saudi ID must have $LENGTH digits, got ${c.length}")
        Digits.requireDigits("Saudi ID", c)
        if (c.first() != '1' && c.first() != '2') throw InvalidFormatException("Saudi ID must start with 1 or 2")
        if (!Digits.luhnValid(c)) throw InvalidChecksumException("Saudi ID check digit does not match")
        return c
    }

    public fun isValid(number: String): Boolean = checked { validate(number) }

    public fun format(number: String): String = compact(number)

    public fun isIqama(number: String): Boolean = compact(number).startsWith("2")
}
