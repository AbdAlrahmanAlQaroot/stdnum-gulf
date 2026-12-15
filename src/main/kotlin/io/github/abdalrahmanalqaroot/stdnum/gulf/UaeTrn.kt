package io.github.abdalrahmanalqaroot.stdnum.gulf

/**
 * UAE Tax Registration Number (TRN): 15 digits.
 *
 * Source: UAE Federal Tax Authority, TRN format as shown on FTA tax certificates and in the e-Services
 * guides, https://tax.gov.ae. The FTA publishes no check-digit algorithm, so this is a format and length
 * check only. TRNs are commonly seen starting with 100 but that prefix is not enforced here.
 * [format] returns the compact form because the FTA defines no grouping.
 */
public object UaeTrn {
    private const val LENGTH = 15

    public fun compact(number: String): String = Digits.compact(number)

    public fun validate(number: String): String {
        val c = compact(number)
        if (c.length != LENGTH) throw InvalidLengthException("UAE TRN must have $LENGTH digits, got ${c.length}")
        Digits.requireDigits("UAE TRN", c)
        return c
    }

    public fun isValid(number: String): Boolean = checked { validate(number) }

    public fun format(number: String): String = compact(number)
}
