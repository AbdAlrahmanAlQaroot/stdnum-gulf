package io.github.abdalrahmanalqaroot.stdnum.gulf

/**
 * Saudi VAT registration number: 15 digits, first and last digit are 3.
 *
 * Shape source: ZATCA e-invoicing technical specification (VAT registration number, 15 digits starting
 * and ending with 3) and the ZATCA VAT registration guide, https://zatca.gov.sa.
 * No public check-digit algorithm exists, so this is a format and length check only.
 * [format] returns the compact form because ZATCA defines no grouping.
 */
public object SaudiVat {
    private const val LENGTH = 15

    public fun compact(number: String): String = Digits.compact(number)

    public fun validate(number: String): String {
        val c = compact(number)
        if (c.length != LENGTH) throw InvalidLengthException("Saudi VAT number must have $LENGTH digits, got ${c.length}")
        Digits.requireDigits("Saudi VAT number", c)
        if (c.first() != '3' || c.last() != '3') {
            throw InvalidFormatException("Saudi VAT number must start and end with 3")
        }
        return c
    }

    public fun isValid(number: String): Boolean = checked { validate(number) }

    public fun format(number: String): String = compact(number)
}
