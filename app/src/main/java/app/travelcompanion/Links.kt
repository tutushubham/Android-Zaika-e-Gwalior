package app.travelcompanion

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch

/** Where the exchange rates come from; its terms ask for a link. */
internal const val RATES_URL = "https://www.exchangerate-api.com"

/** False when no app on the device takes the intent. */
internal fun Context.tryStart(intent: Intent): Boolean =
    try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

/** Opens a web address in the browser, or says in [snackbar] that there is none. */
@Composable
internal fun linkOpener(snackbar: SnackbarHostState): (String) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val noBrowser = stringResource(R.string.currency_no_browser)
    return { url ->
        if (!context.tryStart(Intent(Intent.ACTION_VIEW, Uri.parse(url)))) scope.launch { snackbar.showSnackbar(noBrowser) }
    }
}
