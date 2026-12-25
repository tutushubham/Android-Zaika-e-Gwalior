package app.travelcompanion.guide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.time.LocalDate
import kotlin.io.path.createTempDirectory

/** A made-up plan: no real trip is ever written here. */
private const val SAMPLE =
    """{"start":"2030-04-14","days":[
      {"cities":["sample"],"meals":"Breakfast is covered","pack":"poncho",
       "stops":[{"text":"Train to Sample City"},{"place":"temple"},{"place":"gone"}]},
      {"cities":["sample"]}
    ]}"""

class PlanTest {
    private val plan = parsePlan(SAMPLE)!!
    private val city =
        City(
            "sample",
            "Sample City",
            "VND",
            emptyList(),
            listOf(Place("temple", "historical", "Old Temple", "About.", checked = "2030-01-01")),
            emptyList(),
            tips = listOf(Tip("a", "safety", "City rule"), Tip("b", "dress", "Temple rule", place = "temple")),
            shots = listOf(Shot("s", "Gate", "Morning", "Centred", "Ask.", place = "temple")),
        )

    @Test
    fun aFileThatIsNotAPlanIsRefused() {
        listOf(
            "",
            "hello",
            "{}",
            """{"start":"+999999999-12-31","days":[{"cities":[]}]}""",
            """{"start":"soon","days":[{"cities":[]}]}""",
            """{"start":"2030-04-14","days":[]}""",
        ).forEach { assertNull(it, parsePlan(it)) }
    }

    @Test
    fun theTripIsBeforeDuringOrAfter() {
        assertEquals(TripTime.Before(2), plan.timeOn(LocalDate.parse("2030-04-12")))
        assertEquals(TripTime.During(0), plan.timeOn(LocalDate.parse("2030-04-14")))
        assertEquals(TripTime.During(1), plan.timeOn(LocalDate.parse("2030-04-15")))
        assertEquals(TripTime.After, plan.timeOn(LocalDate.parse("2030-04-16")))
    }

    @Test
    fun aDayGathersItsStopsShotsAndWarnings() {
        val day = plan.today(0, listOf(city))
        assertEquals(listOf("Train to Sample City", "Old Temple", "gone"), day.stops.map { it.title })
        assertEquals(listOf(null, "temple", null), day.stops.map { it.placeId })
        assertEquals(listOf("s"), day.shots.map { it.shot.id })
        assertEquals(listOf("Temple rule", "City rule"), day.warnings.map { it.text })
        assertEquals(listOf("poncho"), day.pack)
    }

    @Test
    fun aBadFileNeverReplacesAGoodPlan() {
        val folder = createTempDirectory().toFile()
        try {
            val store = PlanStore(File(folder, "plan.json"))
            assertEquals(PlanState.None, store.read())
            assertEquals(true, store.save(SAMPLE))
            assertEquals(false, store.save("not a plan"))
            assertEquals(PlanState.Ready(plan), store.read())
            File(folder, "plan.json").writeText("damaged")
            assertEquals(PlanState.Broken, store.read())
            store.remove()
            assertEquals(PlanState.None, store.read())
        } finally {
            folder.deleteRecursively()
        }
    }
}
