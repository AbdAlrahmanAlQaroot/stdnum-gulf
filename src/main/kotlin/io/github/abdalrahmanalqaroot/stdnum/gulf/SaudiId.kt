package io.github.abdalrahmanalqaroot.stdnum.gulf

/**
 * Saudi national ID (starts with 1) or iqama / resident ID (starts with 2): 10 digits.
 *
 * Length and leading digit: NPHIES patient profile business rules BV-00797 (national ID, 10 characters,
 * first character 1) and BV-00798 (iqama, 10 characters, first character 2),
 * https://portal.nphies.sa/ig (profile http://nphies.sa/fhir/ksa/nphies-fs/StructureDefinition/patient).
 * Checksum: the Luhn algorithm (ISO/IEC 7812-1) over all 10 digits, as implemented in community
 * validators such as https://github.com/dralshehri/saudi-id-validator. No official source documents
 * the checksum; the NPHIES rules above are structure only. It is a convention, not a specification.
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
