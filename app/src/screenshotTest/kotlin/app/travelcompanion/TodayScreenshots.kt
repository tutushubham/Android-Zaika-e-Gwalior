package app.travelcompanion

import androidx.compose.runtime.Composable
import app.travelcompanion.guide.City
import app.travelcompanion.guide.Food
import app.travelcompanion.guide.Place
import app.travelcompanion.guide.Plan
import app.travelcompanion.guide.PlanDay
import app.travelcompanion.guide.Shot
import app.travelcompanion.guide.Stop
import app.travelcompanion.guide.Tip
import app.travelcompanion.guide.TodayActions
import app.travelcompanion.guide.TodayScreen
import com.android.tools.screenshot.PreviewTest
import java.time.LocalDate

private const val DAY = "2026-12-25"

/** A made-up city and plan. */
private val city =
    City(
        "sample",
        "Sample City",
        "VND",
        emptyList(),
        listOf(Place("temple", "historical", "Old Temple", "About.", checked = DAY)),
        emptyList(),
        theme = "lantern",
        food = listOf(Food("p", "Noodle soup", "Clear broth.", "Beef.", "About 40,000 VND", "One, please.", checked = DAY)),
        tips = listOf(Tip("d", "dress", "Cover shoulders and knees at the temple.", place = "temple", checked = DAY)),
        shots = listOf(Shot("g", "The gate in line", "Morning", "Centred.", "Ask.", place = "temple", checked = DAY)),
    )
private val plan =
    Plan(
        "2030-04-14",
        listOf(
            PlanDay(
                listOf("sample"),
                listOf(Stop(text = "Train to Sample City"), Stop(place = "temple")),
                pack = "A light layer and a poncho.",
                meals = "Breakfast is covered.",
            ),
            PlanDay(listOf("sample")),
        ),
    )
private val actions = TodayActions({ _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {}, {})

@Composable
private fun Shown(today: String) =
    AppTheme { TodayScreen(plan, listOf(city), LocalDate.parse(today), setOf("stop/0/Train to Sample City"), actions) }

@PreviewTest
@PhonePreviews
@Composable
private fun TodayShot() = Shown("2030-04-14")

@PreviewTest
@PhonePreviews
@Composable
private fun BeforeTripShot() = Shown("2030-04-02")

@PreviewTest
@PhonePreviews
@Composable
private fun AfterTripShot() = Shown("2030-05-01")
