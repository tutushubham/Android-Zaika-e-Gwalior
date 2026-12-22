package app.travelcompanion.currency

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.travelcompanion.R
import app.travelcompanion.guide.AppScreen
import app.travelcompanion.guide.Loading
import app.travelcompanion.tryStart
import kotlinx.coroutines.launch

private const val ATTRIBUTION_URL = "https://www.exchangerate-api.com"

private fun nowEpochSeconds() = System.currentTimeMillis() / 1000

/** The converter wired to the phone: the stored rates, the rate source and the browser. */
@Composable
fun CurrencyRoute(
    base: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember { RateRepository(openExchangeRates, context.applicationContext.currencyStore) }
    val data by repository.data.collectAsState(initial = null)
    var amount by rememberSaveable { mutableStateOf("") }
    var swapped by rememberSaveable { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val noBrowser = stringResource(R.string.currency_no_browser)

    LaunchedEffect(base) {
        failed = !repository.refreshIfDue(base, nowEpochSeconds())
        refreshing = false
    }

    val stored = data
    if (stored == null) {
        AppScreen(stringResource(R.string.tool_currency), onBack) { Loading() }
        return
    }
    CurrencyScreen(
        state = currencyState(base, stored, amount, swapped, refreshing, failed, nowEpochSeconds()),
        snackbar = snackbar,
        onBack = onBack,
        onAmount = { if (isAmount(it)) amount = it },
        onSwap = { swapped = !swapped },
        onChoose = { scope.launch { repository.choose(it) } },
        onRetry = {
            refreshing = true
            scope.launch {
                failed = !repository.refresh(base)
                refreshing = false
            }
        },
        onAttribution = {
            if (!context.tryStart(Intent(Intent.ACTION_VIEW, Uri.parse(ATTRIBUTION_URL)))) {
                scope.launch { snackbar.showSnackbar(noBrowser) }
            }
        },
    )
}
