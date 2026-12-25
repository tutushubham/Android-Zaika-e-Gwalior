package app.travelcompanion.guide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class PlaceInfoTest {
    private val place = Place(id = "p", category = "c", name = "Place", about = "About", checked = "2026-12-02")

    @Test
    fun knownSitesAreNamedWhateverTheSubdomain() {
        assertEquals("Wikipedia", sourceLink("https://vi.wikipedia.org/wiki/A").site)
        assertEquals("OpenStreetMap", sourceLink("https://www.openstreetmap.org/node/1").site)
        assertEquals("GOV.UK", sourceLink("https://www.gov.uk/foreign-travel-advice/vietnam").site)
    }

    @Test
    fun anUnknownSiteIsNamedByItsHost() {
        assertEquals("notwikipedia.org", sourceLink("https://www.notwikipedia.org/x").site)
    }

    @Test
    fun aSourceThatIsNotAnAddressIsNotALink() {
        assertEquals(SourceLink("Owner's notes", null), sourceLink("Owner's notes"))
        assertEquals(SourceLink("https://bad address", null), sourceLink("https://bad address"))
    }

    @Test
    fun eachSiteIsListedOnceAndLinkedToTheSite() {
        val sites =
            sourceSites(
                listOf(
                    "https://en.wikipedia.org/wiki/A",
                    "https://vi.wikipedia.org/wiki/B",
                    "https://www.openstreetmap.org/node/1",
                    "https://example.org/x/y",
                    "Owner's notes",
                ),
            )
        assertEquals(
            listOf(
                SourceLink("example.org", "https://example.org"),
                SourceLink("OpenStreetMap", "https://www.openstreetmap.org/copyright"),
                SourceLink("Owner's notes", null),
                SourceLink("Wikipedia", "https://www.wikipedia.org"),
            ),
            sites,
        )
    }

    @Test
    fun policeFireAndAmbulanceAreEmergencies() {
        val names = listOf("Police", "Fire", "Ambulance", "Search and rescue")
        assertEquals(listOf(true, true, true, false), names.map { KeyNumber(it, "1").isEmergency() })
    }

    @Test
    fun theCheckedDateFollowsTheLocale() {
        assertEquals("Dec 2, 2026", checkedDate("2026-12-02", Locale.US))
        assertEquals("soon", checkedDate("soon", Locale.US))
    }

    @Test
    fun aDriverIsShownTheLocalNameAndTheAddress() {
        assertNull(place.forDriver())
        assertEquals("58 Street", place.copy(address = "58 Street").forDriver())
        assertEquals("Chùa\n58 Street", place.copy(localName = "Chùa", address = "58 Street").forDriver())
    }

    @Test
    fun aCitysSourcesIncludeItsTripContentAndPhotoCredits() {
        val city =
            City(
                id = "x",
                name = "X",
                currency = "VND",
                categories = emptyList(),
                places = listOf(place.copy(source = "place", imageCredit = "photo")),
                keyNumbers = listOf(KeyNumber("Police", "1", "number")),
                tips = listOf(Tip("t", "pack", "Text", source = "tip")),
                food = listOf(Food("f", "Pho", "A", "C", "P", "O", source = "food")),
                shots = listOf(Shot("s", "T", "L", "F", "R", source = "shot")),
                trending = listOf(Trend("n", "N", "A", "S", source = "trend")),
            )
        assertEquals(listOf("place", "photo", "number", "tip", "food", "shot", "trend"), city.sources())
    }
}
