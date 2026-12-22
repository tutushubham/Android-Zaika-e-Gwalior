package app.travelcompanion.guide

/** A city folder: its guide, or why it cannot be shown. */
sealed interface LoadedCity {
    val id: String
    val name: String

    data class Ready(
        val city: City,
    ) : LoadedCity {
        override val id get() = city.id
        override val name get() = city.name
    }

    data class Broken(
        override val id: String,
        val problems: List<String>,
    ) : LoadedCity {
        override val name get() = id
    }
}

/**
 * Reads every folder under `cities`, so a new city is files only. [list] names what a
 * folder holds (nothing for a file) and [read] returns a file's text.
 */
class CityStore(
    private val list: (String) -> List<String>,
    private val read: (String) -> String,
) {
    fun load(): List<LoadedCity> =
        list(ROOT)
            .filter { list("$ROOT/$it").isNotEmpty() }
            .map(::load)
            .sortedBy { it.name }

    private fun load(id: String): LoadedCity =
        try {
            val city = parseCity(read("$ROOT/$id/city.json"))
            val problems = city.problems(id, list("$ROOT/$id").toSet())
            if (problems.isEmpty()) LoadedCity.Ready(city) else LoadedCity.Broken(id, problems)
        } catch (e: Exception) {
            // One unreadable city must not take the others with it.
            LoadedCity.Broken(id, listOf(e.message ?: e.javaClass.simpleName))
        }

    private companion object {
        const val ROOT = "cities"
    }
}
