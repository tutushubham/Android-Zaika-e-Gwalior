package app.travelcompanion.guide

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class TripContentTest {
    private val testville = parseCity(File("src/test/resources/cities/testville/city.json").readText())

    private fun problems(city: City) = city.problems("testville", setOf("park.webp"))

    @Test
    fun oneEntryOfEachKindLoads() {
        assertEquals(emptyList<String>(), problems(testville))
        assertEquals(
            listOf(1, 1, 1, 1),
            listOf(testville.tips.size, testville.food.size, testville.shots.size, testville.trending.size),
        )
    }

    @Test
    fun anEntryOfAnyKindNeedsItsSourceAndDate() {
        val bare =
            testville.copy(
                tips = testville.tips.map { it.copy(source = " ", checked = "") },
                food = testville.food.map { it.copy(source = "", checked = "soon") },
                shots = testville.shots.map { it.copy(source = "", checked = "") },
                trending = testville.trending.map { it.copy(source = "", checked = "") },
            )
        val expected =
            listOf("tip \"t\"", "food \"f\"", "shot \"s\"", "trend \"n\"").flatMap {
                listOf("$it: source is missing", "$it: checked is not a date like 2026-12-22")
            }
        assertEquals(expected, problems(bare))
    }

    @Test
    fun anEntryNamingAMissingPlaceFails() {
        val lost =
            testville.copy(
                tips = testville.tips.map { it.copy(place = "gone") },
                food = testville.food.map { it.copy(place = "gone") },
                shots = testville.shots.map { it.copy(place = "gone") },
                trending = testville.trending.map { it.copy(place = "gone") },
            )
        assertEquals(
            listOf("tip \"t\"", "food \"f\"", "shot \"s\"", "trend \"n\"").map { "$it: unknown place \"gone\"" },
            problems(lost),
        )
    }

    @Test
    fun aShotWithoutAPlaceAnUnknownKindABlankFieldAndARepeatFail() {
        val bad =
            testville.copy(
                tips = testville.tips.map { it.copy(kind = "other") },
                food = testville.food.map { it.copy(contains = "") },
                shots = testville.shots.map { it.copy(place = null) },
                trending = testville.trending + testville.trending,
            )
        assertEquals(
            listOf(
                "food \"f\": contains is missing",
                "trend \"n\" is listed twice",
                "tip \"t\": unknown kind \"other\"",
                "shot \"s\": place is missing",
            ),
            problems(bad),
        )
    }
}
