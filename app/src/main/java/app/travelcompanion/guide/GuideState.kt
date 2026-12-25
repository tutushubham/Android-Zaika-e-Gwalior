package app.travelcompanion.guide

data class CityChoice(
    val id: String,
    val name: String,
)

sealed interface HomeState {
    data object Loading : HomeState

    data class Guide(
        val city: City,
        /** Only the categories that hold a place. */
        val categories: List<Category>,
        /** Empty when there is only one city, so no picker is offered. */
        val choices: List<CityChoice>,
    ) : HomeState

    data class Broken(
        val others: List<CityChoice>,
    ) : HomeState
}

/** [cities] is null while they are read. Without a choice, the first city that opens is shown. */
fun homeState(
    cities: List<LoadedCity>?,
    selectedId: String?,
): HomeState {
    if (cities == null) return HomeState.Loading
    val selected =
        cities.find { it.id == selectedId }
            ?: cities.firstOrNull { it is LoadedCity.Ready }
            ?: cities.firstOrNull()
    val choices = cities.map { CityChoice(it.id, it.name) }
    return when (selected) {
        is LoadedCity.Ready -> {
            HomeState.Guide(
                city = selected.city,
                categories = selected.city.categories.filter { category -> selected.city.places.any { it.category == category.id } },
                choices = if (choices.size > 1) choices else emptyList(),
            )
        }

        else -> {
            HomeState.Broken(choices.filter { it.id != selected?.id })
        }
    }
}

fun List<LoadedCity>.city(id: String): City? = filterIsInstance<LoadedCity.Ready>().find { it.id == id }?.city

/** Where a photo in a city's folder is read from. */
fun photoModel(
    cityId: String,
    image: String?,
): String? = image?.let { "file:///android_asset/cities/$cityId/$it" }

/**
 * The `geo:` address of a place: its pin when the coordinates are known, else a search for it by
 * its local name, which maps know best. Round brackets mark a label in `geo:`, so a name drops its own.
 */
fun mapsUri(
    place: Place,
    cityName: String,
    encode: (String) -> String,
): String {
    val name = place.name.substringBefore(" (")
    if (place.lat != null && place.lon != null) {
        return "geo:${place.lat},${place.lon}?q=${place.lat},${place.lon}(${encode(name)})"
    }
    val search = listOf(place.localName.ifBlank { name }, place.address, cityName).filter { it.isNotBlank() }
    return "geo:0,0?q=${encode(search.joinToString())}"
}
