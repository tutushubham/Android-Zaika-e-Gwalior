# Architecture

## Shape today
One Gradle module, `app`, in Kotlin and Compose, from the factory's Android template: one Activity and a Navigation 3 back stack (`TravelApp.kt`) over the `guide`, `currency`, `phrases` and `design` packages. The 2018 Java app is in git history.

Stack: AGP 9.5.3, Kotlin 2.4.21, Gradle 9.9.2, Compose BOM 2026.11.01, `compileSdk` 37.2, `targetSdk` 36, `minSdk` 26, JDK 21. `applicationId` stays `com.iiitm.android.gwalior_tourism`; the code namespace is `app.travelcompanion`. The app uses no key yet; one that is added comes from an untracked local file. Passwords and network settings stay out of the repository, and `checkTrackedFiles` fails the build if one is tracked.

## Target
One `app` module: one app, one developer, little time. A second module or library waits for a second user of the code.

| Package | Holds |
|---|---|
| `design` | City colour themes and shapes, tile art, Vietnamese text; the only experimental Material opt-ins (`Expressive.kt`) |
| `guide` | City data, categories, list, place (F1, F6, the maps hand-off) |
| `currency` | Rate source, cache, converter (F2) |
| `phrases` | Phrasebook, on-device helper, translation (F3) |
| `itinerary` | Days and entries on the phone (F5) |
| `nearby` | Location and distance sorting (F4) |

Each package keeps its logic in plain Kotlin, tested on the JVM, with Android types and Compose at its edge. Screens take state and callbacks, so screenshot tests can draw them.

## City content as data
`app/src/main/assets/cities/<cityId>/city.json` with the photos beside it. The app lists the folders, so a new city is files only (R3).

```json
{"id": "hanoi", "name": "Hanoi", "currency": "VND", "theme": "jade",
 "categories": [{"id": "historical", "name": "Historical places", "localName": "Di tích", "image": "historical.webp"}],
 "places": [{"id": "temple-of-literature", "category": "historical", "name": "...", "about": "...",
             "address": "...", "lat": 0.0, "lon": 0.0, "image": "...",
             "source": "...", "imageCredit": "...", "checked": "2026-12-22"}],
 "keyNumbers": [{"name": "Police", "number": "113", "source": "..."}]}
```

`theme` (`jade`, `vermilion`, `sea` or `lantern`; none or unknown means `jade`) and a category's `localName` are optional. A place's `address` and `localName` (its name in Vietnamese, for showing to a driver) are optional. `image` is optional on a category and a place (a placeholder is shown), as are `lat` and `lon`, which go together; a place with an image needs `imageCredit`. A category has no credit field, so its image is one that a place credits. Every other field is required and a misspelt one is rejected. `id` is the folder name.

Trip content (F8) is four more lists in the same file, each optional:

```json
"tips":     [{"id": "...", "kind": "pack", "text": "...", "source": "...", "checked": "2026-12-24", "place": "..."}],
"food":     [{"id": "...", "name": "...", "localName": "...", "about": "...", "contains": "...", "price": "...", "order": "...", "source": "...", "checked": "..."}],
"shots":    [{"id": "...", "place": "...", "title": "...", "light": "...", "framing": "...", "rules": "...", "source": "...", "checked": "..."}],
"trending": [{"id": "...", "name": "...", "about": "...", "seen": "...", "source": "...", "checked": "..."}]
```

Every entry needs a `source` and the date it was `checked`. `place` is a place id of the same city; a shot needs one, the other kinds may leave it out, and `localName` on food is optional. A tip's `kind` is `pack`, `scam`, `dress`, `etiquette`, `price`, `hours`, `transport`, `money`, `safety` or `trick`. `contains` says what is in a dish, meat and fish sauce included. `seen` says where a trend was seen (a video, a forum, an article).

A test reads every city folder and fails on a missing source, an unknown category or a missing image, and on trip content without a source or date or naming a missing place. In the app, a city that fails these checks says it could not be opened and the others still work.

## Checklists
`assets/checklist.json` holds the groups and their items (`id`, `text`, and optionally `note` with its `source` and `checked` date, which a note needs; a test checks this). Ticks and the traveller's own items are one DataStore document, `checklist.json`, apart from the shot and stop ticks, because Today counts those as captured shots. A data item is remembered by `<group id>/<item id>`, so those ids are persistence keys: renaming one drops its tick. Keys a version does not know are ignored when the document is read.

## Stack and services
| Need | Choice | Licence and cost | Size | Offline |
|---|---|---|---|---|
| City data, rate cache, itinerary parsing | kotlinx.serialization 1.13.0 | Apache-2.0, free | small | yes |
| List and detail navigation | AndroidX Navigation 3 1.2.2 | Apache-2.0, free | small | yes |
| Photos | Coil 3.7.0 (`coil-compose`) from assets | Apache-2.0, free | small | yes |
| Rate cache, itinerary | AndroidX DataStore 1.3.0, one JSON document each | Apache-2.0, free | small | yes |
| Exchange rates | ExchangeRate-API open access, `https://open.er-api.com/v6/latest/VND`, over `HttpURLConnection` | free, no key; attribution link required; rate limited, updates once a day; caching allowed, redistribution not ([terms](https://www.exchangerate-api.com/terms)) | none | last answer kept |
| Short phrases | Bundled phrasebook, then ML Kit GenAI Prompt (in the app) | ML Kit terms, free | model is the phone's | yes |
| Free-text translation (#14) | ML Kit Translation 17.0.3, English and Vietnamese | ML Kit terms, free, Google attribution | about 30 MB model per language, downloaded once | yes after download |
| Maps | `geo:` and dialler intents | free | none | maps app's own |
| Location | Platform `LocationManager` through AndroidX core, coarse only | free | none | yes |

The exchange source was checked on 2026-12-22: it lists VND and INR. Frankfurter was rejected because it has no VND. Versions are the latest stable on Maven on that day; the card that adds one checks it builds.

**Factory reuse** (`registry/modules.yml`): the app starts from `android-template` and takes its screenshot and CI setup from `android-libs`. It does not depend on `android-libs` yet: nothing is published, and its libraries need `minSdk` 31 while the app has 26. Revisit `disclosure` with the location permission (F4) and `designsystem` after the trip.

## Hardest screen: currency converter
It has a network, a cache, a clock and four states (fresh, stale, offline with a rate, no rate yet).

```kotlin
@Serializable data class Rates(val base: String, val updatedEpochSeconds: Long, val nextUpdateEpochSeconds: Long, val rates: Map<String, Double>)
@Serializable data class CurrencyData(val rates: Rates? = null, val second: String = "INR")   // the one stored document

fun interface RateSource { suspend fun latest(base: String): Rates }          // HttpURLConnection + Json.decodeFromString
val Context.currencyStore: DataStore<CurrencyData>                            // dataStore(serializer = CurrencySerializer)

class RateRepository(private val source: RateSource, private val store: DataStore<CurrencyData>) {
    val data: Flow<CurrencyData>
    suspend fun refreshIfDue(base: String, now: Long): Boolean                // only when the next update is past
    suspend fun refresh(base: String): Boolean                                // false keeps the stored rates
    suspend fun choose(second: String)
}

@Composable fun CurrencyScreen(state: CurrencyState, onKey: (AmountKey) -> Unit, onSwap: () -> Unit, onChoose: (String) -> Unit, onRetry: () -> Unit, onAttribution: () -> Unit)
```

A failed refresh keeps the stored rates; the screen always shows their date and the attribution link.

## Order of work
#9 checks, #10 screens, #11 guide from data, #12 content, then #13 currency, #14 phrases, #15 itinerary, #16 nearby. Content can be written against the JSON above while #11 is built.

## Decisions
- Screens are rebuilt in this repository, not refactored from the Java line by line: the content and most screens are being replaced.
- `minSdk` 26, as in the factory template.
- Keep the flow of the old app: categories, list, place.
- Quick translations (F3) start with a phrase helper: Gemini Nano through the ML Kit GenAI Prompt API answers on the phone when the model is there, and a built-in phrasebook answers on every other phone. What is typed never leaves the phone, and no key is needed.

## Verification
Each card names its checks; screens are checked on the test phone.
