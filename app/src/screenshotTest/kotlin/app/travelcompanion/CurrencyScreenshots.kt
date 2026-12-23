package app.travelcompanion

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.travelcompanion.currency.CurrencyOption
import app.travelcompanion.currency.CurrencyPicker
import app.travelcompanion.currency.CurrencyScreen
import app.travelcompanion.currency.CurrencyState
import com.android.tools.screenshot.PreviewTest

private val fresh =
    CurrencyState(
        base = "VND",
        second = "INR",
        amount = "250000",
        result = "800",
        rateDate = "22 Dec 2026",
        options = listOf(CurrencyOption("INR", "Indian Rupee")),
    )

@Composable
private fun Converter(state: CurrencyState) {
    AppTheme { CurrencyScreen(state, {}, {}, {}, {}, {}, {}) }
}

@PreviewTest
@PhonePreviews
@Composable
fun CurrencyFreshShot() = Converter(fresh)

@PreviewTest
@PhonePreviews
@Composable
fun CurrencyOfflineShot() = Converter(fresh.copy(offline = true))

@PreviewTest
@PhonePreviews
@Composable
fun CurrencyNoRateShot() = Converter(CurrencyState(base = "VND", second = "INR", offline = true))

@PreviewTest
@PhonePreviews
@Composable
fun CurrencySwappedShot() = Converter(fresh.copy(swapped = true, amount = "1250.5", result = "390,781"))

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun CurrencyEmptyShot() = Converter(fresh.copy(amount = "", result = null))

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun CurrencyRefreshingShot() = Converter(fresh.copy(refreshing = true))

@PreviewTest
@PhonePreviews
@Composable
fun CurrencyPickerShot() {
    val options =
        listOf(
            CurrencyOption("AUD", "Australian Dollar"),
            CurrencyOption("EUR", "Euro"),
            CurrencyOption("INR", "Indian Rupee"),
            CurrencyOption("USD", "US Dollar"),
        )
    AppTheme { Surface { CurrencyPicker(options, "INR", {}) {} } }
}
