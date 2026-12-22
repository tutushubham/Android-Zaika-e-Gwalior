package app.travelcompanion.design

import androidx.compose.runtime.staticCompositionLocalOf

/** The colour and shape a city is known by. `city.json` names one with `"theme"`. */
enum class CityTheme {
    Jade,
    Vermilion,
    Sea,
    Lantern,
    ;

    companion object {
        /** None or unknown is [Jade], which also colours screens that have no city. */
        fun of(name: String?): CityTheme = entries.find { it.name.lowercase() == name } ?: Jade
    }
}

val LocalCityTheme = staticCompositionLocalOf { CityTheme.Jade }
