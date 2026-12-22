package io.github.abdalrahmanalqaroot.stdnum.gulf

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SaudiVatTest {
    @Test fun valid() {
        assertEquals("300000000000003", SaudiVat.validate("300000000000003"))
        assertEquals("310122393500003", SaudiVat.validate("3101 2239-3500003"))
        assertEquals("310122393500003", SaudiVat.validate("٣١٠١٢٢٣٩٣٥٠٠٠٠٣"))
        assertEquals("310122393500003", SaudiVat.validate("۳۱۰۱۲۲۳۹۳۵۰۰۰۰۳"))
    }
    @Test fun invalid() {
        assertFailsWith<InvalidLengthException> { SaudiVat.validate("30000000000003") }
        assertFailsWith<InvalidFormatException> { SaudiVat.validate("300000000000001") }
        assertFailsWith<InvalidFormatException> { SaudiVat.validate("100000000000003") }
        assertFailsWith<InvalidFormatException> { SaudiVat.validate("30000000000000A") }
        assertFalse(SaudiVat.isValid(""))
    }
    @Test fun formatIsCompact() = assertEquals("300000000000003", SaudiVat.format("3000-0000-0000-003"))
}

class UaeTrnTest {
    @Test fun valid() {
        assertEquals("100000000000003", UaeTrn.validate("100000000000003"))
        assertEquals("100123456700003", UaeTrn.validate("1001 2345 6700 003"))
        assertEquals("100123456700003", UaeTrn.validate("١٠٠١٢٣٤٥٦٧٠٠٠٠٣"))
    }
    @Test fun invalid() {
        assertFailsWith<InvalidLengthException> { UaeTrn.validate("10000000000003") }
        assertFailsWith<InvalidLengthException> { UaeTrn.validate("1000000000000003") }
        assertFailsWith<InvalidFormatException> { UaeTrn.validate("10000000000000X") }
    }
    @Test fun validForEInvoice() {
        assertEquals("100123456700003", UaeTrn.validateForEInvoice("1001 2345 6700 003"))
        assertEquals("100123456700003", UaeTrn.validateForEInvoice("١٠٠١٢٣٤٥٦٧٠٠٠٠٣"))
        assertTrue(UaeTrn.isValidForEInvoice("135790246801003"))
    }
    @Test fun invalidForEInvoice() {
        for (n in listOf("200123456700003", "100123456789012", "100123456700013")) {
            assertTrue(UaeTrn.isValid(n))
            assertFalse(UaeTrn.isValidForEInvoice(n))
            assertFailsWith<InvalidFormatException> { UaeTrn.validateForEInvoice(n) }
        }
        assertFailsWith<InvalidLengthException> { UaeTrn.validateForEInvoice("10000000000003") }
        assertFailsWith<InvalidFormatException> { UaeTrn.validateForEInvoice("1000000000000X3") }
    }
}

class SaudiIdTest {
    @Test fun valid() {
        assertEquals("1000000008", SaudiId.validate("1000000008"))
        assertEquals("2000000014", SaudiId.validate("2000000014"))
        assertEquals("1234567897", SaudiId.validate("١٢٣٤٥٦٧٨٩٧"))
        assertEquals("1234567897", SaudiId.validate("12345 67897"))
        assertTrue(SaudiId.isIqama("2000000014"))
        assertFalse(SaudiId.isIqama("1000000008"))
    }
    @Test fun invalid() {
        assertFailsWith<InvalidChecksumException> { SaudiId.validate("1000000009") }
        assertFailsWith<InvalidLengthException> { SaudiId.validate("100000008") }
        assertFailsWith<InvalidLengthException> { SaudiId.validate("10000000080") }
        assertFailsWith<InvalidFormatException> { SaudiId.validate("3000000004") }
        assertFailsWith<InvalidFormatException> { SaudiId.validate("10000000O8") }
    }
}

class EmiratesIdTest {
    @Test fun valid() {
        assertEquals("784199012345676", EmiratesId.validate("784199012345676"))
        assertEquals("784-1990-1234567-6", EmiratesId.format("784199012345676"))
        assertEquals("784200012345672", EmiratesId.validate("784-2000-1234567-2"))
        assertEquals("784199012345676", EmiratesId.validate("٧٨٤-١٩٩٠-١٢٣٤٥٦٧-٦"))
    }
    @Test fun invalid() {
        assertFailsWith<InvalidChecksumException> { EmiratesId.validate("784199012345677") }
        assertFailsWith<InvalidLengthException> { EmiratesId.validate("78419901234567") }
        assertFailsWith<InvalidFormatException> { EmiratesId.validate("785199012345675") }
        assertFailsWith<InvalidFormatException> { EmiratesId.format("78419901234567A") }
    }
}

class GulfIbanTest {
    private val samples = mapOf(
        "SA" to "SA03 8000 0000 6080 1016 7519",
        "AE" to "AE07 0331 2345 6789 0123 456",
        "KW" to "KW81 CBKU 0000 0000 0000 1234 5601 01",
        "BH" to "BH67 BMAG 0000 1299 1234 56",
        "QA" to "QA58 DOHB 0000 1234 5678 90AB CDEF G",
        "OM" to "OM81 0180 0000 0129 9123 456",
        "JO" to "JO94 CBJO 0010 0000 0000 0131 0003 02",
    )

    @Test fun registryExamplesAreValid() {
        assertEquals(GulfIban.countries, samples.keys)
        samples.forEach { (cc, iban) ->
            assertTrue(GulfIban.isValid(iban), cc)
            assertEquals(iban, GulfIban.format(iban.replace(" ", "").lowercase()))
        }
    }
    @Test fun arabicDigits() {
        assertEquals("SA0380000000608010167519", GulfIban.validate("SA٠٣ ٨٠٠٠ ٠٠٠٠ ٦٠٨٠ ١٠١٦ ٧٥١٩"))
    }
    @Test fun badChecksum() {
        assertFailsWith<InvalidChecksumException> { GulfIban.validate("SA04 8000 0000 6080 1016 7519") }
        assertFailsWith<InvalidChecksumException> { GulfIban.validate("JO94 CBJO 0010 0000 0000 0131 0003 03") }
    }
    @Test fun badLength() {
        assertFailsWith<InvalidLengthException> { GulfIban.validate("SA03 8000 0000 6080 1016 751") }
        assertFailsWith<InvalidLengthException> { GulfIban.validate("AE07 0331 2345 6789 0123 4567") }
    }
    @Test fun badFormat() {
        assertFailsWith<InvalidFormatException> { GulfIban.validate("DE89 3704 0044 0532 0130 00") }
        assertFailsWith<InvalidFormatException> { GulfIban.validate("12345") }
        assertFailsWith<InvalidFormatException> { GulfIban.validate("") }
        assertFailsWith<InvalidFormatException> { GulfIban.validate("AE07 0331 2345 6789 0123 45A") }
        assertFailsWith<InvalidFormatException> { GulfIban.validate("KW81 1BKU 0000 0000 0000 1234 5601 01") }
    }
}
