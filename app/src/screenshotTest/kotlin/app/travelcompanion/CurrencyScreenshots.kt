package app.travelcompanion

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.travelcompanion.currency.CurrencyOption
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
