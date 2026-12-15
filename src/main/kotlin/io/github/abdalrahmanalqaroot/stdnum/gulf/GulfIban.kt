package io.github.abdalrahmanalqaroot.stdnum.gulf

/**
 * IBAN validation for Saudi Arabia, UAE, Kuwait, Bahrain, Qatar, Oman and Jordan.
 *
 * Source: SWIFT IBAN Registry release 101, https://www.swift.com/sites/default/files/files/iban-registry-v101.pdf
 * (country lengths and BBAN structure; Oman is listed there with the example OM810180000001299123456),
 * cross-checked against https://github.com/arthurdejong/python-stdnum/blob/master/stdnum/iban.dat and ISO 13616 (mod-97-10 check, ISO 7064). Registry structures
 * used: SA 24 (2n 18c), AE 23 (3n 16n), KW 30 (4a 22c), BH 22 (4a 14c), QA 29 (4a 21c),
 * OM 23 (3n 16c), JO 30 (4a 4n 18c). Only the country length, character classes and the mod-97 check
 * are verified; bank codes are not looked up. [compact] upper-cases the input.
 */
public object GulfIban {
    private class Spec(val length: Int, structure: String) {
        val bban: String = Regex("(\\d+)([nac])").findAll(structure).joinToString("") { it.groupValues[2].repeat(it.groupValues[1].toInt()) }
    }

    private val specs: Map<String, Spec> = mapOf(
        "SA" to Spec(24, "2n18c"),
        "AE" to Spec(23, "3n16n"),
        "KW" to Spec(30, "4a22c"),
        "BH" to Spec(22, "4a14c"),
        "QA" to Spec(29, "4a21c"),
        "OM" to Spec(23, "3n16c"),
        "JO" to Spec(30, "4a4n18c"),
    )

    public val countries: Set<String> get() = specs.keys

    public fun compact(number: String): String = Digits.compact(number).uppercase()

    public fun validate(number: String): String {
        val c = compact(number)
        if (c.length < 2 || !c[0].isAsciiLetter() || !c[1].isAsciiLetter()) {
            throw InvalidFormatException("IBAN must start with a two-letter country code")
        }
        val spec = specs[c.substring(0, 2)]
            ?: throw InvalidFormatException("Country ${c.substring(0, 2)} is not supported, expected one of ${specs.keys.sorted()}")
        if (c.length != spec.length) {
            throw InvalidLengthException("IBAN for ${c.substring(0, 2)} must have ${spec.length} characters, got ${c.length}")
        }
        if (!c[2].isAsciiDigit() || !c[3].isAsciiDigit()) throw InvalidFormatException("IBAN check digits must be numeric")
        val bban = c.substring(4)
        spec.bban.forEachIndexed { i, kind ->
            val ch = bban[i]
            val ok = when (kind) {
                'n' -> ch.isAsciiDigit()
                'a' -> ch.isAsciiUpper()
                else -> ch.isAsciiDigit() || ch.isAsciiUpper()
            }
            if (!ok) throw InvalidFormatException("IBAN character ${i + 5} must be ${describe(kind)}")
        }
        if (mod97(c) != 1) throw InvalidChecksumException("IBAN check digits do not match")
        return c
    }

    public fun isValid(number: String): Boolean = checked { validate(number) }

    public fun format(number: String): String = validate(number).chunked(4).joinToString(" ")

    private fun describe(kind: Char) = when (kind) {
        'n' -> "a digit"
        'a' -> "an upper-case letter"
        else -> "a digit or upper-case letter"
    }

    private fun Char.isAsciiDigit() = this in '0'..'9'
    private fun Char.isAsciiUpper() = this in 'A'..'Z'
    private fun Char.isAsciiLetter() = this in 'A'..'Z' || this in 'a'..'z'

    private fun mod97(iban: String): Int {
        val rearranged = iban.substring(4) + iban.substring(0, 4)
        var rem = 0
        for (ch in rearranged) {
            rem = if (ch.isAsciiDigit()) (rem * 10 + (ch - '0')) % 97 else (rem * 100 + (ch - 'A' + 10)) % 97
        }
        return rem
    }
}
