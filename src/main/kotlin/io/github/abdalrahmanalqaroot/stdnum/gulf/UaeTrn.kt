package io.github.abdalrahmanalqaroot.stdnum.gulf

/**
 * UAE Tax Registration Number (TRN): 15 digits.
 *
 * Source: UAE Federal Tax Authority e-invoicing page, which describes the TRN as 15 digits and the TIN
 * as its first 10 digits, https://tax.gov.ae/en/content/uae.einvoicing.aspx. The FTA publishes no
 * check-digit algorithm, so this is a format and length check only. TRNs are commonly seen starting
 * with 100, but no FTA document states that prefix, so it is not enforced here.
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

    public fun validateForEInvoice(number: String): String {
        val c = validate(number)
        if (!c.startsWith("1") || !c.endsWith("03")) {
            throw InvalidFormatException("UAE TRN on an e-invoice must start with 1 and end with 03")
        }
        return c
    }

    public fun isValidForEInvoice(number: String): Boolean = checked { validateForEInvoice(number) }

    public fun format(number: String): String = compact(number)
}
