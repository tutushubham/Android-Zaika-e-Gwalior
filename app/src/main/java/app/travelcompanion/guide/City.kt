package app.travelcompanion.guide

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** One city's guide, as written in `assets/cities/<id>/city.json`. */
@Serializable
data class City(
    val id: String,
    val name: String,
    val currency: String,
    val categories: List<Category>,
    val places: List<Place>,
    val keyNumbers: List<KeyNumber>,
    /** The colour theme's name; none or unknown means the default. */
    val theme: String? = null,
    val tips: List<Tip> = emptyList(),
    val food: List<Food> = emptyList(),
    val shots: List<Shot> = emptyList(),
    val trending: List<Trend> = emptyList(),
)

@Serializable
data class Category(
    val id: String,
    val name: String,
    val image: String? = null,
    /** The category's word in the city's own language, shown like a sign. */
    val localName: String? = null,
)

@Serializable
data class Place(
    val id: String,
    val category: String,
    val name: String,
    val about: String,
    val address: String = "",
    val lat: Double? = null,
    val lon: Double? = null,
    val image: String? = null,
    val source: String = "",
    val imageCredit: String? = null,
    val checked: String,
    /** The place's name in the city's own language, for showing to a driver. */
    val localName: String = "",
)

@Serializable
data class KeyNumber(
    val name: String,
    val number: String,
    val source: String = "",
)

/** Throws `IllegalArgumentException` on text that is not a city, misspelt field names included. */
fun parseCity(json: String): City = Json.decodeFromString(json)

private val dialable = Regex("""\+?[0-9][0-9 -]*""")

/** Everything wrong with a city read from [folder], which holds [files]. Empty when it can be shown. */
fun City.problems(
    folder: String,
    files: Set<String>,
): List<String> =
    buildList {
        fun required(
            value: String,
            what: String,
        ) {
            if (value.isBlank()) add("$what is missing")
        }

        fun present(
            image: String?,
            what: String,
        ) {
            if (image != null && image !in files) add("$what: no image file \"$image\"")
        }

        if (id != folder) add("id \"$id\" does not match the folder \"$folder\"")
        required(name, "name")
        required(currency, "currency")
        categories.groupBy { it.id }.filter { it.value.size > 1 }.forEach { add("category \"${it.key}\" is listed twice") }
        places.groupBy { it.id }.filter { it.value.size > 1 }.forEach { add("place \"${it.key}\" is listed twice") }
        categories.forEach {
            required(it.name, "category \"${it.id}\": name")
            present(it.image, "category \"${it.id}\"")
        }
        val known = categories.map { it.id }.toSet()
        places.forEach {
            val what = "place \"${it.id}\""
            if (it.category !in known) add("$what: unknown category \"${it.category}\"")
            required(it.name, "$what: name")
            required(it.about, "$what: about")
            required(it.source, "$what: source")
            if (!isDate(it.checked)) add("$what: checked is not a date like 2026-12-22")
            present(it.image, what)
            if (it.image != null) required(it.imageCredit.orEmpty(), "$what: imageCredit")
            if ((it.lat == null) != (it.lon == null)) add("$what: lat and lon go together")
            if (it.lat != null && it.lat !in -90.0..90.0) add("$what: lat is out of range")
            if (it.lon != null && it.lon !in -180.0..180.0) add("$what: lon is out of range")
        }
        addAll(tripProblems())
        keyNumbers.forEach {
            required(it.name, "key number \"${it.number}\": name")
            required(it.source, "key number \"${it.name}\": source")
            if (!dialable.matches(it.number)) add("key number \"${it.name}\": \"${it.number}\" cannot be dialled")
        }
    }

internal fun isDate(text: String): Boolean =
    try {
        LocalDate.parse(text)
        true
    } catch (e: DateTimeParseException) {
        false
    }
