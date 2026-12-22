package app.travelcompanion

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import app.travelcompanion.currency.CurrencyRoute
import app.travelcompanion.guide.AppScreen
import app.travelcompanion.guide.City
import app.travelcompanion.guide.CityStore
import app.travelcompanion.guide.HomeScreen
import app.travelcompanion.guide.HomeState
import app.travelcompanion.guide.KeyNumbersScreen
import app.travelcompanion.guide.LoadedCity
import app.travelcompanion.guide.Loading
import app.travelcompanion.guide.PlaceListScreen
import app.travelcompanion.guide.PlaceScreen
import app.travelcompanion.guide.Unavailable
import app.travelcompanion.guide.city
import app.travelcompanion.guide.homeState
import app.travelcompanion.guide.mapsUri
import app.travelcompanion.phrases.PhrasesScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
private data object Home : NavKey

@Serializable
private data class Places(
    val cityId: String,
    val categoryId: String,
) : NavKey

@Serializable
private data class PlaceDetail(
    val cityId: String,
    val placeId: String,
) : NavKey

@Serializable
private data class KeyNumbers(
    val cityId: String,
) : NavKey

@Serializable
private data class Currency(
    val base: String,
) : NavKey

@Serializable
private data object Phrases : NavKey

@Serializable
private data object About : NavKey

/** What the converter starts from while no city is open: the currency of Vietnam, the first edition. */
private const val DEFAULT_BASE = "VND"

/** The screens and the way between them: categories, list, place. */
@Composable
fun TravelApp() {
    val context = LocalContext.current
    val cities by produceState<List<LoadedCity>?>(null) {
        value = withContext(Dispatchers.IO) { assetCities(context).load() }
    }
    var selectedCity by rememberSaveable { mutableStateOf<String?>(null) }
    val backStack = rememberNavBackStack(Home)
    // A second tap while a screen is animating out must not empty the stack.
    val back: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }

    NavDisplay(
        backStack = backStack,
        onBack = back,
        entryProvider =
            entryProvider {
                entry<Home> {
                    val state = homeState(cities, selectedCity)
                    val cityId = (state as? HomeState.Guide)?.city?.id
                    HomeScreen(
                        state = state,
                        onCity = { selectedCity = it },
                        onCategory = { category -> cityId?.let { backStack.add(Places(it, category)) } },
                        onKeyNumbers = { cityId?.let { backStack.add(KeyNumbers(it)) } },
                        onCurrency = {
                            val base = (state as? HomeState.Guide)?.city?.currency ?: DEFAULT_BASE
                            backStack.add(Currency(base))
                        },
                        onPhrases = { backStack.add(Phrases) },
                        onAbout = { backStack.add(About) },
                    )
                }
                entry<Places> { key ->
                    WithCity(cities, key.cityId, back) { city ->
                        PlaceListScreen(
                            title =
                                city.categories
                                    .find { it.id == key.categoryId }
                                    ?.name
                                    .orEmpty(),
                            cityId = city.id,
                            places = city.places.filter { it.category == key.categoryId },
                            onPlace = { backStack.add(PlaceDetail(city.id, it)) },
                            onBack = back,
                        )
                    }
                }
                entry<PlaceDetail> { key ->
                    WithCity(cities, key.cityId, back) { city ->
                        val place = city.places.find { it.id == key.placeId }
                        if (place == null) {
                            Missing(back)
                        } else {
                            val snackbar = remember { SnackbarHostState() }
                            val scope = rememberCoroutineScope()
                            val clipboard = LocalClipboard.current
                            val noMaps = stringResource(R.string.no_maps)
                            PlaceScreen(
                                cityId = city.id,
                                place = place,
                                snackbar = snackbar,
                                onBack = back,
                                onOpenMaps = {
                                    val geo = mapsUri(place, city.name, Uri::encode)
                                    if (!context.tryStart(Intent(Intent.ACTION_VIEW, Uri.parse(geo)))) {
                                        scope.launch {
                                            clipboard.setClipEntry(
                                                ClipEntry(
                                                    ClipData.newPlainText(
                                                        place.name,
                                                        place.address.ifBlank { "${place.name}, ${city.name}" },
                                                    ),
                                                ),
                                            )
                                            snackbar.showSnackbar(noMaps)
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
                entry<KeyNumbers> { key ->
                    WithCity(cities, key.cityId, back) { city ->
                        val snackbar = remember { SnackbarHostState() }
                        val scope = rememberCoroutineScope()
                        val noDialler = stringResource(R.string.no_dialler)
                        KeyNumbersScreen(
                            numbers = city.keyNumbers,
                            snackbar = snackbar,
                            onBack = back,
                            onDial = { number ->
                                val dial = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
                                if (!context.tryStart(dial)) scope.launch { snackbar.showSnackbar(noDialler) }
                            },
                        )
                    }
                }
                entry<Currency> { key -> CurrencyRoute(base = key.base, onBack = back) }
                entry<Phrases> { PhrasesScreen(onBack = back) }
                entry<About> {
                    AboutScreen(
                        version =
                            remember {
                                context.packageManager
                                    .getPackageInfo(context.packageName, 0)
                                    .versionName
                                    .orEmpty()
                            },
                        sources = sources(cities.orEmpty()),
                        onBack = back,
                    )
                }
            },
    )
}

@Composable
private fun WithCity(
    cities: List<LoadedCity>?,
    cityId: String,
    onBack: () -> Unit,
    content: @Composable (City) -> Unit,
) {
    val city = cities?.city(cityId)
    when {
        cities == null -> AppScreen(stringResource(R.string.app_name), onBack) { Loading(Modifier.padding(it)) }
        city == null -> Missing(onBack)
        else -> content(city)
    }
}

@Composable
private fun Missing(onBack: () -> Unit) {
    AppScreen(stringResource(R.string.app_name), onBack) { Unavailable(Modifier.padding(it)) }
}

private fun sources(cities: List<LoadedCity>): List<String> =
    cities
        .filterIsInstance<LoadedCity.Ready>()
        .flatMap { loaded ->
            loaded.city.places.flatMap { listOfNotNull(it.source, it.imageCredit) } + loaded.city.keyNumbers.map { it.source }
        }.distinct()

private fun assetCities(context: Context) =
    CityStore(
        list = {
            context.assets
                .list(it)
                .orEmpty()
                .toList()
        },
        read = { path ->
            context.assets
                .open(path)
                .bufferedReader()
                .use { it.readText() }
        },
    )

/** False when no app on the device takes the intent. */
internal fun Context.tryStart(intent: Intent): Boolean =
    try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
