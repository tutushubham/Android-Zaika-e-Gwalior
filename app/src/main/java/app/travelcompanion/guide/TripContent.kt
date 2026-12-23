package app.travelcompanion.guide

import kotlinx.serialization.Serializable

/** What every piece of trip content carries: where the fact came from and when it was checked. */
sealed interface TripEntry {
    val id: String
    val source: String
    val checked: String

    /** The id of a place in the same city, or null when the entry is about the city. */
    val place: String?
}

/** Something to know before acting: `kind` groups it on screen. */
@Serializable
data class Tip(
    override val id: String,
    val kind: String,
    val text: String,
    override val source: String = "",
    override val checked: String = "",
    override val place: String? = null,
) : TripEntry

/** A dish or drink: what is in it, what it costs and how to ask for it. */
@Serializable
data class Food(
    override val id: String,
    val name: String,
    val about: String,
    /** What is in it, meat and fish sauce included. */
    val contains: String,
    val price: String,
    val order: String,
    override val source: String = "",
    override val checked: String = "",
    override val place: String? = null,
    val localName: String = "",
) : TripEntry

/** A photo or reel to take at a place. */
@Serializable
data class Shot(
    override val id: String,
    val title: String,
    val light: String,
    val framing: String,
    /** What is and is not allowed when filming there. */
    val rules: String,
    override val source: String = "",
    override val checked: String = "",
    override val place: String? = null,
) : TripEntry

/** Something people are sharing now. */
@Serializable
data class Trend(
    override val id: String,
    val name: String,
    val about: String,
    /** Where it was seen: a video, a forum, an article. */
    val seen: String,
    override val source: String = "",
    override val checked: String = "",
    override val place: String? = null,
) : TripEntry

/** The kinds a [Tip] can be. */
val tipKinds = setOf("pack", "scam", "dress", "etiquette", "price", "hours", "transport", "money", "safety", "trick")

/** Everything wrong with a city's trip content. */
internal fun City.tripProblems(): List<String> =
    buildList {
        val known = places.map { it.id }.toSet()

        fun <T : TripEntry> check(
            kind: String,
            entries: List<T>,
            fields: (T) -> Map<String, String>,
        ) {
            entries.groupBy { it.id }.filter { it.value.size > 1 }.forEach { add("$kind \"${it.key}\" is listed twice") }
            entries.forEach { entry ->
                val what = "$kind \"${entry.id}\""
                (fields(entry) + ("source" to entry.source))
                    .filterValues { it.isBlank() }
                    .forEach { add("$what: ${it.key} is missing") }
                if (!isDate(entry.checked)) add("$what: checked is not a date like 2026-12-22")
                entry.place?.let { if (it !in known) add("$what: unknown place \"$it\"") }
            }
        }

        check("tip", tips) { mapOf("text" to it.text) }
        check("food", food) {
            mapOf("name" to it.name, "about" to it.about, "contains" to it.contains, "price" to it.price, "order" to it.order)
        }
        check("shot", shots) {
            mapOf("title" to it.title, "light" to it.light, "framing" to it.framing, "rules" to it.rules)
        }
        check("trend", trending) { mapOf("name" to it.name, "about" to it.about, "seen" to it.seen) }
        tips.filter { it.kind !in tipKinds }.forEach { add("tip \"${it.id}\": unknown kind \"${it.kind}\"") }
        // A shot is taken somewhere; the other kinds may be about the whole city.
        shots.filter { it.place == null }.forEach { add("shot \"${it.id}\": place is missing") }
    }
