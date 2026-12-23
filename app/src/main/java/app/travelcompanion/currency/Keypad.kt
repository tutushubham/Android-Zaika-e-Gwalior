package app.travelcompanion.currency

import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** The longest amount that is taken. */
private const val MAX_AMOUNT_LENGTH = 15

/** The notes offered for dong. */
val dongNotes = listOf(20_000, 50_000, 100_000, 500_000)

/** Listed first among the currencies to choose from. */
private val topCurrencies = listOf("INR", "USD", "EUR")

/** What a key of the keypad, a note or a physical keyboard does to the amount. */
sealed interface AmountKey {
    data class Digit(
        val value: Char,
    ) : AmountKey

    data object ThreeZeros : AmountKey

    data object Point : AmountKey

    data object Delete : AmountKey

    data object Clear : AmountKey

    data class Note(
        val value: Int,
    ) : AmountKey
}

/**
 * The amount after [key]. An amount is digits with at most one "."; a key that would break that,
 * lead with a zero or make it too long changes nothing.
 */
fun pressKey(
    amount: String,
    key: AmountKey,
): String {
    val next =
        when (key) {
            is AmountKey.Digit -> if (amount == "0") key.value.toString() else amount + key.value
            AmountKey.ThreeZeros -> if (amount.isEmpty() || amount == "0" || '.' in amount) amount else amount + "000"
            AmountKey.Point -> if ('.' in amount) amount else amount.ifEmpty { "0" } + "."
            AmountKey.Delete -> amount.dropLast(1)
            AmountKey.Clear -> ""
            is AmountKey.Note -> key.value.toString()
        }
    return if (next.length > MAX_AMOUNT_LENGTH) amount else next
}

fun decimalSeparator(locale: Locale = Locale.getDefault()): Char = DecimalFormatSymbols.getInstance(locale).decimalSeparator

/** The key a typed character stands for, or null. A comma counts only where [locale] writes a decimal comma. */
fun keyOf(
    typed: Char,
    locale: Locale = Locale.getDefault(),
): AmountKey? =
    when {
        typed in '0'..'9' -> AmountKey.Digit(typed)
        typed == '.' || (typed == ',' && decimalSeparator(locale) == ',') -> AmountKey.Point
        else -> null
    }

/** The amount as it is shown: grouped, with the decimals as typed and "0" while there is none. */
fun groupAmount(
    amount: String,
    locale: Locale = Locale.getDefault(),
): String {
    val whole = NumberFormat.getIntegerInstance(locale).format(amount.substringBefore('.').toLongOrNull() ?: 0L)
    return if ('.' in amount) whole + decimalSeparator(locale) + amount.substringAfter('.') else whole
}

/** Whether [code] is written without decimals, so that its keypad has "000" instead of the decimal key. */
fun hasNoDecimals(code: String): Boolean =
    try {
        Currency.getInstance(code).defaultFractionDigits == 0
    } catch (e: IllegalArgumentException) {
        false
    }

/** [options] matching [query] by code or name, the common ones first. */
fun searchCurrencies(
    options: List<CurrencyOption>,
    query: String,
): List<CurrencyOption> {
    val wanted = query.trim()
    return options
        .filter { it.code.contains(wanted, ignoreCase = true) || it.name.contains(wanted, ignoreCase = true) }
        .sortedBy { option -> topCurrencies.indexOf(option.code).takeIf { it >= 0 } ?: topCurrencies.size }
}
