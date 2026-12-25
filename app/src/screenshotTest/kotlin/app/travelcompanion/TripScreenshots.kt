package app.travelcompanion

import androidx.compose.runtime.Composable
import app.travelcompanion.guide.Category
import app.travelcompanion.guide.City
import app.travelcompanion.guide.EatScreen
import app.travelcompanion.guide.Food
import app.travelcompanion.guide.HomeScreen
import app.travelcompanion.guide.HomeState
import app.travelcompanion.guide.KnowScreen
import app.travelcompanion.guide.Place
import app.travelcompanion.guide.ShootScreen
import app.travelcompanion.guide.Shot
import app.travelcompanion.guide.Tip
import app.travelcompanion.guide.Trend
import app.travelcompanion.guide.TrendingScreen
import com.android.tools.screenshot.PreviewTest

private const val SOURCE = "https://example.org/guide"
private const val DAY = "2026-12-25"

private val dishes =
    listOf(
        Food(
            "pho",
            "Pho",
            "Clear broth with rice noodles and herbs.",
            "Beef; fish sauce is usually in the broth.",
            "About 40,000 to 55,000 VND",
            "Say \"một phở bò\".",
            SOURCE,
            DAY,
            localName = "Phở",
        ),
        Food("banh", "Banh mi", "A filled baguette.", "Pork and pate.", "About 20,000 VND", "Point.", SOURCE, DAY, localName = "Bánh mì"),
    )

private val shots =
    listOf(
        Shot("a", "The gate in line", "Early morning", "Centred", "Keep quiet.", SOURCE, DAY, "temple"),
        Shot("b", "Lanterns on the water", "Blue hour", "Low", "Ask first.", SOURCE, DAY, "temple"),
        Shot("c", "Rooftops", "Late afternoon", "From above", "None.", SOURCE, DAY, "temple"),
    )

private val city =
    City(
        "sample",
        "Hoi An",
        "VND",
        emptyList(),
        listOf(Place("temple", "historical", "Old Temple", "About.", checked = DAY)),
        emptyList(),
        shots = shots,
    )

private val tips =
    listOf(
        Tip("a", "scam", "Ask the price before you sit down.", SOURCE, DAY),
        Tip("b", "safety", "Stay off the tracks when a train is due.", SOURCE, DAY),
        Tip("c", "dress", "Cover shoulders and knees at temples.", SOURCE, DAY),
    )

private val trends = listOf(Trend("a", "A cafe of notes", "Walls covered in notes.", "A guide to photo spots", SOURCE, DAY))

@PreviewTest
@PhonePreviews
@Composable
fun HomeWithSectionsShot() {
    val full = city.copy(food = dishes, tips = tips, trending = trends)
    val categories = listOf(Category("historical", "Historical places", localName = "Di tích"))
    AppTheme { HomeScreen(HomeState.Guide(full, categories, emptyList()), {}, {}, {}, {}, {}, {}) }
}

@PreviewTest
@PhonePreviews
@Composable
fun EatShot() = AppTheme { EatScreen("Hanoi", dishes, {}, {}, {}, expandedAtStart = "pho") }

@PreviewTest
@PhonePreviews
@Composable
fun CaptureShot() = AppTheme { ShootScreen(city, setOf("sample/a"), { _, _ -> }, {}, {}, {}) }

@PreviewTest
@PhonePreviews
@Composable
fun TrendingShot() = AppTheme { TrendingScreen("Hanoi", trends, {}, {}) }

@PreviewTest
@PhonePreviews
@Composable
fun KnowShot() = AppTheme { KnowScreen("Hanoi", tips, {}, {}) }
