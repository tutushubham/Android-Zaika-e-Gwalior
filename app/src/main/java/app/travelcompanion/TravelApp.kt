package app.travelcompanion

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import app.travelcompanion.currency.CurrencyRoute
import app.travelcompanion.design.CityTheme
import app.travelcompanion.design.LocalSharedTransition
import app.travelcompanion.design.categoryKey
import app.travelcompanion.guide.AppScreen
import app.travelcompanion.guide.ChecklistRoute
import app.travelcompanion.guide.City
import app.travelcompanion.guide.CityStore
import app.travelcompanion.guide.EatScreen
import app.travelcompanion.guide.HomeScreen
import app.travelcompanion.guide.HomeState
import app.travelcompanion.guide.KeyNumbersScreen
import app.travelcompanion.guide.KnowScreen
import app.travelcompanion.guide.LoadedCity
import app.travelcompanion.guide.Loading
import app.travelcompanion.guide.PlaceListScreen
import app.travelcompanion.guide.PlaceScreen
import app.travelcompanion.guide.PlanState
import app.travelcompanion.guide.PlanStore
import app.travelcompanion.guide.Section
import app.travelcompanion.guide.ShootScreen
import app.travelcompanion.guide.TodayActions
import app.travelcompanion.guide.TodayScreen
import app.travelcompanion.guide.TrendingScreen
import app.travelcompanion.guide.Unavailable
import app.travelcompanion.guide.city
import app.travelcompanion.guide.homeState
import app.travelcompanion.guide.mapsUri
import app.travelcompanion.guide.sources
import app.travelcompanion.guide.tickStore
import app.travelcompanion.guide.with
import app.travelcompanion.phrases.PhrasesScreen
import app.travelcompanion.phrases.ShowCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.time.LocalDate

@Serializable
private data object Home : NavKey

@Serializable
private data object Today : NavKey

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
private data class Content(
    val cityId: String,
    val section: Section,
) : NavKey

@Serializable
private data class Currency(
    val base: String,
) : NavKey

@Serializable
private data object Checklists : NavKey

@Serializable
private data object Phrases : NavKey

@Serializable
private data object About : NavKey

@Serializable
private data class Show(
    val vietnamese: String,
    val english: String,
    /** The city's colour theme, for a card opened from its guide. */
    val theme: String? = null,
) : NavKey

private const val PREFERENCES = "choices"
private const val MAX_PLAN_BYTES = 64 * 1024
private const val CHOSEN_CITY = "city"

/** What the converter starts from while no city is open: the currency of Vietnam, the first edition. */
private const val DEFAULT_BASE = "VND"

/**
 * The cities once read. They are part of the app and do not change, and having them at once
 * after a rotation keeps the scroll position.
 */
private var readCities: List<LoadedCity>? = null

/** The plan as last read, so a rotation does not lose Today for a moment. */
private var readPlan: PlanState? = null

/** The captured shots as last read, so a rotation does not show them unstamped for a moment. */
private var readTicks: Set<String> = emptySet()

/** The screens and the way between them: categories, list, place. */
@Composable
fun TravelApp() {
    val context = LocalContext.current
    val cities by produceState(readCities) {
        value = value ?: withContext(Dispatchers.IO) { assetCities(context).load() }.also { readCities = it }
    }
    val choices = remember { context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE) }
    var selectedCity by rememberSaveable { mutableStateOf(choices.getString(CHOSEN_CITY, null)) }
    val backStack = rememberNavBackStack(Home)
    // A second tap while a screen is animating must neither open a screen twice nor close the one below.
    val open: (NavKey) -> Unit = { if (backStack.last() != it) backStack.add(it) }
    val close: (NavKey) -> Unit = { if (backStack.last() == it) backStack.removeAt(backStack.lastIndex) }

    // The show card springs in; read here because the metadata is built outside composition.
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    val scope = rememberCoroutineScope()
    // One flow for the screen's life: a new one on each recomposition would be collected from the start.
    val ticks =
        remember {
            context.tickStore.data
                .catch { if (it is IOException) emit(emptySet()) else throw it }
                .onEach { readTicks = it }
        }
    val done by ticks.collectAsState(readTicks)

    /** Stamps or unstamps a shot; says so in [snackbar] when it cannot be kept. */
    fun stamp(
        key: String,
        ticked: Boolean,
        snackbar: SnackbarHostState,
        failed: String,
    ) {
        scope.launch {
            try {
                context.tickStore.updateData { it.with(key, ticked) }
            } catch (e: IOException) {
                snackbar.showSnackbar(failed)
            }
        }
    }

    val planStore = remember { PlanStore(File(context.filesDir, "plan.json")) }
    var planState by remember { mutableStateOf(readPlan) }
    LaunchedEffect(Unit) { planState = planState ?: withContext(Dispatchers.IO) { planStore.read() } }
    SideEffect { readPlan = planState }
    val plan = (planState as? PlanState.Ready)?.plan
    // With a plan the app starts on Today, once: Back from there stays on Home.
    var startedOnToday by rememberSaveable { mutableStateOf(false) }
    // Decided once, when both are first read: a plan loaded later must not pull the screen away.
    LaunchedEffect(planState == null, cities == null) {
        if (!startedOnToday && planState != null && cities != null) {
            startedOnToday = true
            if (plan != null) open(Today)
        }
    }
    val planBad = stringResource(R.string.plan_bad)
    val planLoaded = stringResource(R.string.plan_loaded)

    SharedTransitionLayout {
        val sharedScope = this
        CompositionLocalProvider(LocalSharedTransition provides sharedScope) {
            NavDisplay(
                backStack = backStack,
                sharedTransitionScope = sharedScope,
                // Two Backs before the next frame must not empty the stack.
                onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                entryProvider =
                    entryProvider {
                        entry<Home> {
                            val state = homeState(cities, selectedCity)
                            val cityId = (state as? HomeState.Guide)?.city?.id
                            val snackbar = remember { SnackbarHostState() }
                            LaunchedEffect(planState) {
                                if (planState == PlanState.Broken) snackbar.showSnackbar(planBad)
                            }
                            HomeScreen(
                                snackbar = snackbar,
                                onToday = plan?.let { { open(Today) } },
                                state = state,
                                onCity = {
                                    selectedCity = it
                                    choices.edit().putString(CHOSEN_CITY, it).apply()
                                },
                                onCategory = { category -> cityId?.let { open(Places(it, category)) } },
                                onKeyNumbers = { cityId?.let { open(KeyNumbers(it)) } },
                                onCurrency = {
                                    val base = (state as? HomeState.Guide)?.city?.currency ?: DEFAULT_BASE
                                    open(Currency(base))
                                },
                                onPhrases = { open(Phrases) },
                                onAbout = { open(About) },
                                onSection = { section -> cityId?.let { open(Content(it, section)) } },
                                onChecklists = { open(Checklists) },
                            )
                        }
                        entry<Today> { key ->
                            val ready = cities?.filterIsInstance<LoadedCity.Ready>()?.map { it.city }
                            if (planState == null || ready == null) {
                                AppScreen(stringResource(R.string.today), { close(key) }) { Loading(Modifier.padding(it)) }
                            } else if (plan == null) {
                                Missing { close(key) }
                            } else {
                                val snackbar = remember { SnackbarHostState() }
                                val failed = stringResource(R.string.save_failed)
                                // Read again on each return, so an app left open overnight shows the new day.
                                var date by remember { mutableStateOf(LocalDate.now()) }
                                LifecycleResumeEffect(Unit) {
                                    date = LocalDate.now()
                                    onPauseOrDispose {}
                                }
                                TodayScreen(
                                    plan = plan,
                                    cities = ready,
                                    today = date,
                                    done = done,
                                    actions =
                                        TodayActions(
                                            onStamp = { tick, ticked -> stamp(tick, ticked, snackbar, failed) },
                                            onPlace = { city, place -> open(PlaceDetail(city, place)) },
                                            onSection = { city, section -> open(Content(city, section)) },
                                            onOpenSource = browser(snackbar),
                                            onAllPlaces = { close(key) },
                                            onChecklists = { open(Checklists) },
                                        ),
                                    snackbar = snackbar,
                                )
                            }
                        }
                        entry<Places> { key ->
                            WithCity(cities, key.cityId, { close(key) }) { city ->
                                PlaceListScreen(
                                    title =
                                        city.categories
                                            .find { it.id == key.categoryId }
                                            ?.name
                                            .orEmpty(),
                                    cityId = city.id,
                                    cityName = city.name,
                                    headerKey = categoryKey(city.id, key.categoryId),
                                    places = city.places.filter { it.category == key.categoryId },
                                    onPlace = { open(PlaceDetail(city.id, it)) },
                                    onBack = { close(key) },
                                )
                            }
                        }
                        entry<PlaceDetail> { key ->
                            WithCity(cities, key.cityId, { close(key) }) { city ->
                                val place = city.places.find { it.id == key.placeId }
                                if (place == null) {
                                    Missing { close(key) }
                                } else {
                                    val snackbar = remember { SnackbarHostState() }
                                    val scope = rememberCoroutineScope()
                                    val clipboard = LocalClipboard.current
                                    val noMaps = stringResource(R.string.no_maps)
                                    val failed = stringResource(R.string.save_failed)
                                    PlaceScreen(
                                        tips = city.tips.filter { it.place == place.id },
                                        shots = city.shots.filter { it.place == place.id },
                                        done = done,
                                        onStampShot = { key, ticked -> stamp(key, ticked, snackbar, failed) },
                                        cityId = city.id,
                                        place = place,
                                        snackbar = snackbar,
                                        onBack = { close(key) },
                                        onShowDriver = { open(Show(it, place.name, city.theme)) },
                                        onOpenSource = browser(snackbar),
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
                        entry<Content> { key ->
                            WithCity(cities, key.cityId, { close(key) }) { city ->
                                val snackbar = remember { SnackbarHostState() }
                                val openSource = browser(snackbar)
                                val back = { close(key) }
                                when (key.section) {
                                    Section.Eat -> {
                                        EatScreen(
                                            cityName = city.name,
                                            food = city.food,
                                            onShow = { open(Show(it.localName, it.name, city.theme)) },
                                            onOpenSource = openSource,
                                            onBack = back,
                                            snackbar = snackbar,
                                        )
                                    }

                                    Section.Shoot -> {
                                        val failed = stringResource(R.string.save_failed)
                                        ShootScreen(
                                            city = city,
                                            done = done,
                                            onStamp = { shot, ticked -> stamp(shot, ticked, snackbar, failed) },
                                            onOpenPlace = { open(PlaceDetail(city.id, it)) },
                                            onOpenSource = openSource,
                                            onBack = back,
                                            snackbar = snackbar,
                                        )
                                    }

                                    Section.Trending -> {
                                        TrendingScreen(city.name, city.trending, openSource, back, snackbar)
                                    }

                                    Section.Know -> {
                                        KnowScreen(city.name, city.tips, openSource, back, snackbar)
                                    }
                                }
                            }
                        }
                        entry<KeyNumbers> { key ->
                            WithCity(cities, key.cityId, { close(key) }) { city ->
                                val snackbar = remember { SnackbarHostState() }
                                val scope = rememberCoroutineScope()
                                val noDialler = stringResource(R.string.no_dialler)
                                KeyNumbersScreen(
                                    numbers = city.keyNumbers,
                                    snackbar = snackbar,
                                    onBack = { close(key) },
                                    onDial = { number ->
                                        val dial = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
                                        if (!context.tryStart(dial)) scope.launch { snackbar.showSnackbar(noDialler) }
                                    },
                                )
                            }
                        }
                        entry<Checklists> { key -> ChecklistRoute(onBack = { close(key) }) }
                        entry<Currency> { key -> CurrencyRoute(base = key.base, onBack = { close(key) }) }
                        entry<Phrases> { key ->
                            PhrasesScreen(onBack = { close(key) }, onShow = { open(Show(it.vietnamese, it.english)) })
                        }
                        entry<Show>(
                            metadata =
                                NavDisplay.transitionSpec {
                                    scaleIn(spatial, initialScale = 0.8f) + fadeIn(effects) togetherWith
                                        ExitTransition.KeepUntilTransitionsFinished
                                },
                        ) { key ->
                            AppTheme(CityTheme.of(key.theme)) { ShowCard(key.vietnamese, key.english, onClose = { close(key) }) }
                        }
                        entry<About> { key ->
                            val snackbar = remember { SnackbarHostState() }
                            val picker =
                                rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                                    if (uri == null) return@rememberLauncherForActivityResult
                                    scope.launch {
                                        val saved = withContext(Dispatchers.IO) { context.readText(uri)?.let(planStore::save) == true }
                                        if (saved) planState = withContext(Dispatchers.IO) { planStore.read() }
                                        snackbar.showSnackbar(if (saved) planLoaded else planBad)
                                    }
                                }
                            AboutScreen(
                                hasPlan = plan != null,
                                onLoadPlan = { picker.launch(arrayOf("*/*")) },
                                onRemovePlan = {
                                    planStore.remove()
                                    planState = PlanState.None
                                },
                                snackbar = snackbar,
                                onOpenLink = browser(snackbar),
                                version =
                                    remember {
                                        context.packageManager
                                            .getPackageInfo(context.packageName, 0)
                                            .versionName
                                            .orEmpty()
                                    },
                                sources = cities.orEmpty().filterIsInstance<LoadedCity.Ready>().flatMap { it.city.sources() },
                                onBack = { close(key) },
                            )
                        }
                    },
            )
        }
    }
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
        else -> AppTheme(CityTheme.of(city.theme)) { content(city) }
    }
}

@Composable
private fun Missing(onBack: () -> Unit) {
    AppScreen(stringResource(R.string.app_name), onBack) { Unavailable(Modifier.padding(it)) }
}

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

/** The text of a picked file, or null when it cannot be read or is far too large to be a plan. */
private fun Context.readText(uri: Uri): String? =
    try {
        contentResolver.openInputStream(uri)?.use { stream ->
            val bytes = stream.readNBytesUpTo(MAX_PLAN_BYTES + 1)
            bytes.takeIf { it.size <= MAX_PLAN_BYTES }?.decodeToString()
        }
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) {
        null
    }

private fun InputStream.readNBytesUpTo(limit: Int): ByteArray {
    val buffer = ByteArray(limit)
    var total = 0
    while (total < limit) {
        val read = read(buffer, total, limit - total)
        if (read < 0) break
        total += read
    }
    return buffer.copyOf(total)
}

/** False when no app on the device takes the intent. */
internal fun Context.tryStart(intent: Intent): Boolean =
    try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

/** Opens an address in the browser, or says in [snackbar] that there is none. */
@Composable
internal fun browser(snackbar: SnackbarHostState): (String) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val none = stringResource(R.string.no_browser)
    return { url ->
        if (!context.tryStart(Intent(Intent.ACTION_VIEW, Uri.parse(url)))) scope.launch { snackbar.showSnackbar(none) }
    }
}
