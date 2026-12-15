# stdnum-gulf

Kotlin/JVM library that validates and formats Gulf identifiers: Saudi VAT numbers, Saudi national IDs and iqamas, UAE TRNs, Emirates IDs, and IBANs for SA, AE, KW, BH, QA, OM and JO. In the spirit of python-stdnum. No runtime dependencies, JDK 17+.

Status: early (0.1.0), the API may change.

## Installation

Not published yet. Coordinates will be `io.github.abdalrahmanalqaroot:stdnum-gulf:0.1.0`. Until then, build from source:

```
./gradlew build
```

## Usage

Every identifier is an `object` with the same four functions:

- `isValid(String): Boolean`
- `validate(String): String` returns the compact form or throws a `StdNumException`
- `compact(String): String` strips spaces and dashes and converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits; it does not validate
- `format(String): String` returns the display form

```kotlin
import io.github.abdalrahmanalqaroot.stdnum.gulf.*

EmiratesId.format("784199012345676")        // 784-1990-1234567-6
SaudiId.validate("١٠٠٠٠٠٠٠٠٨")              // 1000000008
GulfIban.format("sa0380000000608010167519") // SA03 8000 0000 6080 1016 7519
SaudiVat.isValid("300000000000001")         // false

try {
    SaudiId.validate("1000000009")
} catch (e: InvalidChecksumException) {
    println(e.message)
}
```

Exceptions, all subtypes of `StdNumException` (an `IllegalArgumentException`):

- `InvalidLengthException`: wrong number of characters
- `InvalidFormatException`: wrong characters, prefix or country
- `InvalidChecksumException`: well formed, check digit or check value does not match

## Identifiers

- Saudi VAT: 15 digits, starts and ends with 3. Checksum: no. Source: ZATCA e-invoicing technical specification, https://zatca.gov.sa
- Saudi national ID / iqama: 10 digits, first digit 1 (citizen) or 2 (resident). Checksum: yes, Luhn (ISO/IEC 7812-1). Source for the shape: Saudi Ministry of Interior, https://www.moi.gov.sa. Luhn as used by public Saudi ID validators; not published by the authority.
- UAE TRN: 15 digits. Checksum: no. Source: Federal Tax Authority, https://tax.gov.ae
- UAE Emirates ID: 784-YYYY-NNNNNNN-C, 15 digits. Checksum: yes, Luhn. Source for the shape: ICP, https://icp.gov.ae. Luhn as used by public Emirates ID validators; not published by the authority.
- IBAN for SA (24), AE (23), KW (30), BH (22), QA (29), OM (23), JO (30): country length, BBAN character classes, ISO 13616 mod-97-10. Checksum: yes. Source: SWIFT IBAN Registry, https://www.swift.com/standards/data-standards/iban-international-bank-account-number

## Limits

- Saudi VAT and UAE TRN are format and length only. No public check-digit algorithm exists for either, so none is implemented. A number that passes is well formed, not necessarily registered.
- The Luhn checks for Saudi ID and Emirates ID follow widely published implementations, not an official specification. They catch typos; they do not prove the number was issued.
- The Emirates ID year and the IBAN bank code are not checked against any list.
- `format` for Saudi VAT, Saudi ID and UAE TRN returns the compact form because no official grouping exists.
- Validation says nothing about whether a number belongs to a person or company.

## Test data

No real personal data. Tests use the example IBANs from the SWIFT registry, and Saudi ID, Emirates ID, VAT and TRN numbers I generated to pass the stated rules (or to fail them, for the negative cases).

## License

Apache-2.0
