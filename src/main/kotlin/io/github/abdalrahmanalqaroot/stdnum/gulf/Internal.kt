package io.github.abdalrahmanalqaroot.stdnum.gulf

internal object Digits {
    private val separators = setOf(' ', '-', ' ', '‎', '‏', '‪', '‫', '‬')

    fun compact(input: String): String {
        val out = StringBuilder(input.length)
        for (ch in input) {
            when {
                ch in separators -> Unit
                ch in '٠'..'٩' -> out.append('0' + (ch - '٠'))
                ch in '۰'..'۹' -> out.append('0' + (ch - '۰'))
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    fun requireDigits(name: String, value: String) {
        if (!value.all { it in '0'..'9' }) {
            throw InvalidFormatException("$name must contain digits only")
        }
    }

    fun luhnValid(digits: String): Boolean {
        var sum = 0
        var double = false
        for (i in digits.indices.reversed()) {
            var d = digits[i] - '0'
            if (double) {
                d *= 2
                if (d > 9) d -= 9
            }
            sum += d
            double = !double
        }
        return sum % 10 == 0
    }
}

internal inline fun checked(block: () -> String): Boolean =
    try {
        block()
        true
    } catch (e: StdNumException) {
        false
    }
