package app.travelcompanion.guide

import app.travelcompanion.design.CityTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CityDataTest {
    private val place =
        Place(
            id = "p",
            category = "c",
            name = "Place",
            about = "About",
            address = "Address",
            source = "Source",
            checked = "2026-12-22",
        )
    private val city =
        City(
            id = "x",
            name = "X",
            currency = "VND",
            categories = listOf(Category("c", "Category")),
            places = listOf(place),
            keyNumbers = listOf(KeyNumber("Line", "113", "Source")),
        )

    private fun problemsWith(
        place: Place,
        files: Set<String> = emptySet(),
    ) = city.copy(places = listOf(place)).problems("x", files)

    @Test
    fun aCompleteCityHasNoProblems() {
        assertEquals(emptyList<String>(), city.problems("x", emptySet()))
    }

    @Test
    fun aMissingSourceFails() {
        assertEquals(listOf("place \"p\": source is missing"), problemsWith(place.copy(source = " ")))
        val numbers = city.copy(keyNumbers = listOf(KeyNumber("Line", "113")))
        assertEquals(listOf("key number \"Line\": source is missing"), numbers.problems("x", emptySet()))
    }

    @Test
    fun aSourceLeftOutOfTheFileFails() {
        val json =
            """{"id":"x","name":"X","currency":"VND","categories":[{"id":"c","name":"C"}],
            "places":[{"id":"p","category":"c","name":"P","about":"A","address":"B","checked":"2026-12-22"}],"keyNumbers":[]}"""
        assertEquals(listOf("place \"p\": source is missing"), parseCity(json).problems("x", emptySet()))
    }

    // An address that could not be confirmed is left out, not guessed.
    @Test
    fun anAddressMayBeLeftOut() {
        val json =
            """{"id":"x","name":"X","currency":"VND","categories":[{"id":"c","name":"C"}],
            "places":[{"id":"p","category":"c","name":"P","about":"A","source":"S","checked":"2026-12-22"}],"keyNumbers":[]}"""
        val parsed = parseCity(json)
        assertEquals(emptyList<String>(), parsed.problems("x", emptySet()))
        assertEquals("geo:0,0?q=P, X", mapsUri(parsed.places.single(), "X") { it })
    }

    @Test
    fun themeAndLocalNameAreReadAndMayBeLeftOut() {
        val json =
            """{"id":"x","name":"X","currency":"VND","theme":"sea",
            "categories":[{"id":"c","name":"C","localName":"Di tích"},{"id":"d","name":"D"}],"places":[],"keyNumbers":[]}"""
        val parsed = parseCity(json)
        assertEquals("sea", parsed.theme)
        assertEquals(listOf("Di tích", null), parsed.categories.map { it.localName })
        assertEquals(emptyList<String>(), parsed.problems("x", emptySet()))
        assertNull(city.theme)
    }

    @Test
    fun aMissingOrUnknownThemeIsJade() {
        assertEquals(CityTheme.Vermilion, CityTheme.of("vermilion"))
        assertEquals(CityTheme.Sea, CityTheme.of("sea"))
        assertEquals(CityTheme.Lantern, CityTheme.of("lantern"))
        assertEquals(CityTheme.Jade, CityTheme.of(null))
        assertEquals(CityTheme.Jade, CityTheme.of(""))
        assertEquals(CityTheme.Jade, CityTheme.of("purple"))
    }

    @Test
    fun anUnknownCategoryFails() {
        assertEquals(listOf("place \"p\": unknown category \"z\""), problemsWith(place.copy(category = "z")))
    }

    @Test
    fun aNamedImageThatIsNotInTheFolderFails() {
        val withImage = place.copy(image = "a.webp", imageCredit = "Someone")
        assertEquals(listOf("place \"p\": no image file \"a.webp\""), problemsWith(withImage))
        assertEquals(listOf("place \"p\": no image file \"a.webp\""), problemsWith(withImage, setOf("A.webp")))
        assertEquals(emptyList<String>(), problemsWith(withImage, setOf("a.webp")))
        val category = city.copy(categories = listOf(Category("c", "Category", "c.webp")))
        assertEquals(listOf("category \"c\": no image file \"c.webp\""), category.problems("x", emptySet()))
    }

    @Test
    fun aPhotoNeedsItsCredit() {
        assertEquals(listOf("place \"p\": imageCredit is missing"), problemsWith(place.copy(image = "a.webp"), setOf("a.webp")))
    }

    @Test
    fun badDatesCoordinatesNumbersAndIdsFail() {
        assertEquals(1, problemsWith(place.copy(checked = "2026-02-30")).size)
        assertEquals(1, problemsWith(place.copy(lat = 1.0)).size)
        assertEquals(2, problemsWith(place.copy(lat = 91.0, lon = 181.0)).size)
        assertEquals(1, city.copy(keyNumbers = listOf(KeyNumber("Line", "call us", "S"))).problems("x", emptySet()).size)
        assertEquals(1, city.problems("other", emptySet()).size)
        assertEquals(1, city.copy(places = listOf(place, place)).problems("x", emptySet()).size)
    }

    @Test
    fun aMisspeltFieldIsNotIgnored() {
        assertThrows(IllegalArgumentException::class.java) {
            parseCity("""{"id":"x","name":"X","currency":"VND","categories":[],"places":[],"keyNumber":[]}""")
        }
    }

    @Test
    fun everyCityInTheAppCanBeShown() {
        val cities = storeAt(File("src/main/assets")).load()
        assertTrue("no city in the app", cities.isNotEmpty())
        cities.filterIsInstance<LoadedCity.Broken>().let { assertEquals(emptyList<LoadedCity.Broken>(), it) }
    }

    @Test
    fun everySightHasTwoShotsAndNoEntryCitesThisProject() {
        val cities = storeAt(File("src/main/assets")).load().filterIsInstance<LoadedCity.Ready>().map { it.city }
        val withoutShots =
            cities.flatMap { city ->
                city.places
                    .filter { place -> place.category !in listOf("medical", "stays") && city.shots.count { it.place == place.id } < 2 }
                    .map { "${city.id}/${it.id}" }
            }
        assertEquals(emptyList<String>(), withoutShots)
        val entries = cities.flatMap { city -> (city.tips + city.food + city.shots + city.trending).map { "${city.id}/${it.id}" to it.source } }
        assertEquals(emptyList<String>(), entries.filter { "tutushubham" in it.second }.map { it.first })
    }

    @Test
    fun anotherCityFolderIsAllItTakesToAddACity() {
        val assets = createTempDirectory()
        try {
            File("src/main/assets/cities").copyRecursively(File(assets, "cities"))
            val before = storeAt(assets).load().map { it.id }
            File("src/test/resources/cities/testville").copyRecursively(File(assets, "cities/testville"))

            val cities = storeAt(assets).load()

            assertEquals((before + "testville").sorted(), cities.map { it.id }.sorted())
            assertNotNull(cities.city("testville"))
        } finally {
            assets.deleteRecursively()
        }
    }

    @Test
    fun aBrokenCityDoesNotTakeTheOthersWithIt() {
        val assets = createTempDirectory()
        try {
            File("src/test/resources/cities/testville").copyRecursively(File(assets, "cities/testville"))
            File(assets, "cities/bad").mkdirs()
            File(assets, "cities/bad/city.json").writeText("{")
            File(assets, "cities/empty").mkdirs()
            File(assets, "cities/empty/photo.webp").writeText("")
            File(assets, "cities/notes.txt").writeText("a file is not a city")

            val cities = storeAt(assets).load()

            assertEquals(listOf("Testville", "bad", "empty"), cities.map { it.name })
            assertEquals(2, cities.filterIsInstance<LoadedCity.Broken>().size)
        } finally {
            assets.deleteRecursively()
        }
    }

    private fun createTempDirectory() =
        java.nio.file.Files
            .createTempDirectory("cities")
            .toFile()

    /** Reads a folder the way the app reads its assets. */
    private fun storeAt(assets: File) =
        CityStore(
            list = { File(assets, it).list().orEmpty().toList() },
            read = { File(assets, it).readText() },
        )
}
