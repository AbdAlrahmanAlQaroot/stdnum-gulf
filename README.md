# stdnum-gulf

Kotlin/JVM library that validates and formats Gulf identifiers: Saudi VAT numbers, Saudi national IDs and iqamas, UAE TRNs, Emirates IDs, and IBANs for SA, AE, KW, BH, QA, OM and JO. In the spirit of python-stdnum. No runtime dependencies, JDK 17+.

Status: early (0.1.0), the API may change.

## Installation

Gradle (Kotlin DSL):

```
implementation("io.github.abdalrahmanalqaroot:stdnum-gulf:0.1.0")
```

To build from source:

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

- Saudi VAT: 15 digits, starts and ends with 3. Checksum: no. Source: ZATCA Electronic Invoice XML Implementation Standard v1.2, BR-KSA-40 / BR-KSA-44, https://zatca.gov.sa/ar/E-Invoicing/SystemsDevelopers/Documents/20220624_ZATCA_Electronic_Invoice_XML_Implementation_Standard_vF.pdf
- Saudi national ID / iqama: 10 digits, first digit 1 (citizen) or 2 (resident). Checksum: yes, Luhn (ISO/IEC 7812-1). Source for the shape: NPHIES patient profile rules BV-00797 / BV-00798, https://portal.nphies.sa/ig. Luhn is a community convention (for example https://github.com/dralshehri/saudi-id-validator); no official source documents it, and Microsoft Purview lists no checksum for this ID.
- UAE TRN: 15 digits. Checksum: no. Source: FTA e-invoicing page (15-digit TRN, TIN = first 10 digits), https://tax.gov.ae/en/content/uae.einvoicing.aspx. The common "100" prefix is not in any FTA document and is not enforced. For numbers going on a UAE e-invoice use `UaeTrn.validateForEInvoice` (from 0.2.0), which also requires the number to start with 1 and end with 03. Source: PINT-AE rule ibr-132-ae, https://docs.peppol.eu/poac/ae/pint-ae/.
- UAE Emirates ID: 784-YYYY-NNNNNNN-C, 15 digits. Checksum: yes, Luhn. No official source: ICP publishes neither the layout nor the algorithm. Both follow community validators, for example https://docs.rs/al-imarat-raqm-al-huwiyah/latest/al_imarat_raqm_al_huwiyah/ ; 784 is the ISO 3166-1 numeric code for the UAE.
- IBAN for SA (24), AE (23), KW (30), BH (22), QA (29), OM (23), JO (30): country length, BBAN character classes, ISO 13616 mod-97-10. Checksum: yes. Source: SWIFT IBAN Registry release 101, https://www.swift.com/sites/default/files/files/iban-registry-v101.pdf (cross-checked with https://github.com/arthurdejong/python-stdnum/blob/master/stdnum/iban.dat)

## Limits

- Saudi VAT and UAE TRN are format and length only. No public check-digit algorithm exists for either, so none is implemented. A number that passes is well formed, not necessarily registered.
- The Luhn checks for Saudi ID and Emirates ID follow widely published implementations, not an official specification. They catch typos; they do not prove the number was issued.
- The Emirates ID year and the IBAN bank code are not checked against any list.
- `format` for Saudi VAT, Saudi ID and UAE TRN returns the compact form because no official grouping exists.
- Validation says nothing about whether a number belongs to a person or company.

## Test data

No real personal data. Tests use the example IBANs from the SWIFT registry, and Saudi ID, Emirates ID, VAT and TRN numbers I generated to pass the stated rules (or to fail them, for the negative cases).

## FAQ

### How do I validate a Saudi VAT number in Kotlin or Java?

Use SaudiVat.isValid("...") or SaudiVat.validate("...") from stdnum-gulf. A Saudi VAT number is 15 digits, starts and ends with 3. There is no public check-digit algorithm, so the check is format and length only: a number that passes is well formed, not necessarily registered.

### How do I validate a Saudi national ID or iqama number?

Use SaudiId.validate("..."). It expects 10 digits, the first digit 1 (citizen) or 2 (resident), and a Luhn check digit. The Luhn rule is a community convention, not an official specification, so it catches typos but does not prove the number was issued.

### Which Gulf IBANs can I validate on the JVM?

GulfIban checks IBANs for SA (24 characters), AE (23), KW (30), BH (22), QA (29), OM (23) and JO (30): country length, BBAN character classes and the ISO 13616 mod-97-10 checksum. The bank code is not checked against any list.

### Does it accept Arabic-Indic digits?

Yes. compact() strips spaces and dashes and converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits, and validate() works on the converted form. For example SaudiId.validate("١٠٠٠٠٠٠٠٠٨") returns 1000000008.

### How do I add stdnum-gulf to a Gradle project?

Add implementation("io.github.abdalrahmanalqaroot:stdnum-gulf:0.1.0") to your dependencies. It has no runtime dependencies and needs JDK 17 or newer. It is an early release (0.1.0), so the API may change.

## License

Apache-2.0
