package app.travelcompanion.guide

import java.net.URI
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val siteNames =
    mapOf(
        "wikipedia.org" to "Wikipedia",
        "wikivoyage.org" to "Wikivoyage",
        "openstreetmap.org" to "OpenStreetMap",
        "gov.uk" to "GOV.UK",
    )

/** A source that can be opened, and the name to show for it instead of its address. */
data class SourceLink(
    val site: String,
    /** Null when the source is not a web address: [site] is then the text as written. */
    val url: String?,
)

fun sourceLink(source: String): SourceLink {
    val host =
        if (source.startsWith("https://") || source.startsWith("http://")) {
            runCatching { URI(source).host }.getOrNull()?.removePrefix("www.")
        } else {
            null
        }
    if (host == null) return SourceLink(source, null)
    val known = siteNames.entries.find { host == it.key || host.endsWith(".${it.key}") }
    return SourceLink(known?.value ?: host, source)
}

private val siteHomes =
    mapOf(
        "Wikipedia" to "https://www.wikipedia.org",
        "Wikivoyage" to "https://www.wikivoyage.org",
        // The copyright page is the link OpenStreetMap asks for.
        "OpenStreetMap" to "https://www.openstreetmap.org/copyright",
        "GOV.UK" to "https://www.gov.uk",
    )

/** One entry per site in [sources], linked to the site rather than to every page used. */
fun sourceSites(sources: List<String>): List<SourceLink> =
    sources
        .map { source ->
            val link = sourceLink(source)
            val url = link.url?.let { siteHomes[link.site] ?: "https://${link.site}" }
            SourceLink(link.site, url)
        }.distinct()
        .sortedBy { it.site.lowercase() }

/** Everything a city's guide draws on, photo credits included. */
fun City.sources(): List<String> =
    places.flatMap { listOfNotNull(it.source, it.imageCredit) } +
        keyNumbers.map { it.source } +
        (tips + food + shots + trending).map { it.source }

private val emergencies = setOf("police", "fire", "ambulance")

/** Police, fire and ambulance are shown first, in the data's order. */
fun KeyNumber.isEmergency(): Boolean = name.lowercase() in emergencies

/** `checked` in the phone's own date style; the text as written if it is not a date. */
fun checkedDate(
    checked: String,
    locale: Locale,
): String =
    runCatching { LocalDate.parse(checked).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)) }
        .getOrDefault(checked)

/** What to hold up to a driver: the local name and the address. Null when the place has neither. */
fun Place.forDriver(): String? =
    listOf(localName, address)
        .filter { it.isNotBlank() }
        .joinToString("\n")
        .ifEmpty { null }
