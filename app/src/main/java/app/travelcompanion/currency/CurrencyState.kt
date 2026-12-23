package app.travelcompanion.currency

import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale
import kotlin.math.abs

/** From this age on, a rate is shown as an old one. */
private const val STALE_SECONDS = 2 * 24 * 60 * 60L

private const val MAX_AMOUNT_LENGTH = 15

private val amountPattern = Regex("""[0-9]*(\.[0-9]*)?""")

/** Whether the amount field takes [text]: digits with at most one decimal point, or comma where [locale] writes one. */
fun isAmount(
    text: String,
    locale: Locale = Locale.getDefault(),
): Boolean {
    val comma = DecimalFormatSymbols.getInstance(locale).decimalSeparator == ','
    return text.length <= MAX_AMOUNT_LENGTH && amountPattern.matches(if (comma) text.replace(',', '.') else text)
}

/** The number in an amount the field took, or null when there is none yet. */
fun parseAmount(text: String): Double? = text.replace(',', '.').toDoubleOrNull()

/** [amount] of the base currency in the other one, or the other way round when [toBase]. */
fun convert(
    amount: Double,
    rate: Double,
    toBase: Boolean,
): Double = if (toBase) amount / rate else amount * rate

data class CurrencyOption(
    val code: String,
    val name: String,
)

data class CurrencyState(
    val base: String,
    val second: String,
    /** True when converting from [second] to [base]. */
    val swapped: Boolean = false,
    val amount: String = "",
    /** Null without an amount or a rate. */
    val result: String? = null,
    /** The day of the rate in use, null while there is none. */
    val rateDate: String? = null,
    /** The rate is old or could not be refreshed, or there is none and none could be had. */
    val offline: Boolean = false,
    val refreshing: Boolean = false,
    val options: List<CurrencyOption> = emptyList(),
) {
    val from: String get() = if (swapped) second else base
    val to: String get() = if (swapped) base else second
}

fun currencyState(
    base: String,
    data: CurrencyData,
    amount: String,
    swapped: Boolean,
    refreshing: Boolean,
    failed: Boolean,
    nowEpochSeconds: Long,
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): CurrencyState {
    // Rates kept for another city's currency say nothing about this one.
    val rates = data.rates?.takeIf { it.base == base }
    val rate = rates?.rates?.get(data.second)
    val number = parseAmount(amount)
    val old = rates != null && nowEpochSeconds - rates.updatedEpochSeconds >= STALE_SECONDS
    return CurrencyState(
        base = base,
        second = data.second,
        swapped = swapped,
        amount = amount,
        result = if (number != null && rate != null) format(convert(number, rate, swapped), locale) else null,
        rateDate =
            rate?.let {
                DateTimeFormatter
                    .ofPattern("d MMM yyyy", locale)
                    .format(Instant.ofEpochSecond(rates.updatedEpochSeconds).atZone(zone))
            },
        offline = failed || (old && !refreshing),
        refreshing = refreshing,
        options =
            rates
                ?.rates
                ?.keys
                .orEmpty()
                .filter { it != base }
                .sorted()
                .map { CurrencyOption(it, currencyName(it, locale)) },
    )
}

private fun format(
    value: Double,
    locale: Locale,
): String =
    NumberFormat
        .getNumberInstance(locale)
        .apply { maximumFractionDigits = if (abs(value) < 1) 4 else 2 }
        .format(value)

/** The code itself for a currency the platform does not know. */
private fun currencyName(
    code: String,
    locale: Locale,
): String =
    try {
        Currency.getInstance(code).getDisplayName(locale)
    } catch (e: IllegalArgumentException) {
        code
    }
