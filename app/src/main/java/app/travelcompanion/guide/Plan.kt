package app.travelcompanion.guide

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

/** The traveller's own day-by-day plan. It is personal: it lives on the phone, never in this project. */
@Serializable
data class Plan(
    /** The first day, like 2027-04-14. */
    val start: String,
    val days: List<PlanDay>,
) {
    val firstDay: LocalDate get() = LocalDate.parse(start)
}

@Serializable
data class PlanDay(
    /** City ids of the day; the first gives the day its colour. */
    val cities: List<String>,
    val stops: List<Stop> = emptyList(),
    /** What to wear and pack today. */
    val pack: String = "",
    /** Which meals are already covered. */
    val meals: String = "",
)

/** A place of one of the day's cities, or plain text such as a flight. */
@Serializable
data class Stop(
    val place: String? = null,
    val text: String = "",
)

private const val MOST_DAYS = 60
private val YEARS = 2000..2100
private val planFormat = Json { ignoreUnknownKeys = true }

/** Null when [text] is not a plan: not JSON, no date, or no days. */
fun parsePlan(text: String): Plan? =
    try {
        planFormat
            .decodeFromString<Plan>(text)
            .takeIf { it.days.size in 1..MOST_DAYS && it.firstDay.year in YEARS }
    } catch (e: IllegalArgumentException) {
        null
    } catch (e: DateTimeParseException) {
        null
    }

/** Where today falls in a plan. */
sealed interface TripTime {
    data class Before(
        val daysToGo: Int,
    ) : TripTime

    data class During(
        val day: Int,
    ) : TripTime

    data object After : TripTime
}

fun Plan.timeOn(today: LocalDate): TripTime {
    val day = ChronoUnit.DAYS.between(firstDay, today).toInt()
    return when {
        day < 0 -> TripTime.Before(-day)
        day < days.size -> TripTime.During(day)
        else -> TripTime.After
    }
}

/** One stop as shown: its place when the plan names one that exists. */
data class StopItem(
    val title: String,
    val cityId: String?,
    val placeId: String?,
    /** How "done" is remembered. */
    val key: String,
)

/** A shot together with the city it belongs to, for its tick. */
data class CityShot(
    val cityId: String,
    val shot: Shot,
    val placeName: String,
)

data class TodayContent(
    val date: LocalDate,
    val cities: List<City>,
    val stops: List<StopItem>,
    val pack: List<String>,
    val meals: String,
    val dishes: List<Food>,
    val shots: List<CityShot>,
    val warnings: List<Tip>,
)

private val warningKinds = setOf("scam", "dress", "safety", "hours")
private const val MOST_DISHES = 3
private const val MOST_WARNINGS = 4

/** Everything day [index] of the plan shows, from the cities the app holds. */
fun Plan.today(
    index: Int,
    all: List<City>,
): TodayContent {
    val day = days[index]
    val cities = day.cities.mapNotNull { id -> all.find { it.id == id } }
    val stops =
        day.stops.map { stop ->
            val found =
                cities.firstNotNullOfOrNull { city -> city.places.find { it.id == stop.place }?.let { city to it } }
            StopItem(
                title = found?.second?.name ?: stop.text.ifBlank { stop.place.orEmpty() },
                cityId = found?.first?.id,
                placeId = found?.second?.id,
                // By what it is, so an edited plan does not move ticks to other stops.
                key = "stop/$index/${stop.place ?: stop.text}",
            )
        }
    val here = stops.mapNotNull { it.placeId }.toSet()
    // Tips about today's places come before those about the city as a whole.
    val tips = cities.flatMap { it.tips }.filter { it.place == null || it.place in here }.sortedBy { it.place == null }
    return TodayContent(
        date = firstDay.plusDays(index.toLong()),
        cities = cities,
        stops = stops,
        pack = listOf(day.pack).filter { it.isNotBlank() } + tips.filter { it.kind == "pack" }.map { it.text },
        meals = day.meals,
        dishes = cities.flatMap { it.food }.take(MOST_DISHES),
        shots =
            cities.flatMap { city ->
                city.shots.filter { it.place in here }.map { shot ->
                    CityShot(
                        city.id,
                        shot,
                        city.places
                            .find { it.id == shot.place }
                            ?.name
                            .orEmpty(),
                    )
                }
            },
        warnings = tips.filter { it.kind in warningKinds }.take(MOST_WARNINGS),
    )
}
