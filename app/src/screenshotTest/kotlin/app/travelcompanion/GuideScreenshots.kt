package app.travelcompanion

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.travelcompanion.guide.Category
import app.travelcompanion.guide.City
import app.travelcompanion.guide.CityChoice
import app.travelcompanion.guide.HomeScreen
import app.travelcompanion.guide.HomeState
import app.travelcompanion.guide.KeyNumber
import app.travelcompanion.guide.KeyNumbersScreen
import app.travelcompanion.guide.Place
import app.travelcompanion.guide.PlaceListScreen
import app.travelcompanion.guide.PlaceScreen
import com.android.tools.screenshot.PreviewTest

@Preview(name = "light", widthDp = 360, heightDp = 640)
@Preview(name = "dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "large-text", widthDp = 360, heightDp = 640, fontScale = 2f)
@Preview(name = "short", widthDp = 640, heightDp = 360)
annotation class PhonePreviews

private val categories =
    listOf(
        Category("historical", "Historical places", localName = "Di tích"),
        Category("worship", "Places of worship", localName = "Chùa · Đền"),
        Category("food", "Markets and food", localName = "Chợ · Ẩm thực"),
        Category("medical", "Medical", localName = "Y tế"),
        Category("museums", "Museums and galleries"),
    )

private val place =
    Place(
        id = "temple",
        category = "historical",
        name = "Temple of the Very Long Name by the Lake",
        about = "A quiet courtyard temple with old trees, stone tablets and a pond that is worth an unhurried hour.",
        address = "58 Sample Street, Sample District",
        source = "https://en.wikipedia.org/wiki/Sample",
        checked = "2026-12-22",
    )

private val places = listOf(place, place.copy(id = "gate", name = "Old Gate", about = "A gate."))

private val guide =
    HomeState.Guide(City("sample", "Sample City", "VND", categories, places, emptyList()), categories, emptyList())

private val cities =
    listOf(
        CityChoice("sample", "Hanoi"),
        CityChoice("hcmc", "Ho Chi Minh City"),
        CityChoice("danang", "Da Nang"),
        CityChoice("hoian", "Hoi An"),
    )

private fun themed(theme: String) = guide.copy(city = guide.city.copy(theme = theme), choices = cities)

@Composable
private fun Home(state: HomeState) {
    AppTheme { HomeScreen(state, {}, {}, {}, {}, {}, {}) }
}

@PreviewTest
@PhonePreviews
@Composable
fun HomeShot() = Home(guide)

@PreviewTest
@PhonePreviews
@Composable
fun HomeWithSwitcherShot() = Home(themed("jade"))

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun HomeVermilionShot() = Home(themed("vermilion"))

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun HomeSeaShot() = Home(themed("sea"))

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun HomeLanternShot() = Home(themed("lantern"))

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun HomeLoadingShot() = Home(HomeState.Loading)

@PreviewTest
@PhonePreviews
@Composable
fun HomeBrokenShot() = Home(HomeState.Broken(listOf(CityChoice("other", "Other City"))))

@PreviewTest
@PhonePreviews
@Composable
fun PlaceListShot() {
    AppTheme { PlaceListScreen("Historical places", "sample", "Sample City", places, {}, {}) }
}

@PreviewTest
@PhonePreviews
@Composable
fun PlaceShot() {
    AppTheme { PlaceScreen("sample", place, {}, {}, {}, {}) }
}

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun PlaceWithPhotoCreditShot() {
    AppTheme { PlaceScreen(
            "sample",
            place.copy(image = "none.webp", imageCredit = "A. Photographer, CC BY 4.0"),
            {},
            {},
            {},
            {},
        ) }
}

@PreviewTest
@PhonePreviews
@Composable
fun KeyNumbersShot() {
    val numbers = listOf(KeyNumber("Sample tourist help line", "+00 000 000 000", "S"), KeyNumber("Police", "000", "S"))
    AppTheme { KeyNumbersScreen(numbers, {}, {}) }
}

@PreviewTest
@PhonePreviews
@Composable
fun AboutShot() {
    AppTheme { AboutScreen(
            "2.0.0",
            listOf("https://en.wikipedia.org/wiki/Sample", "https://www.openstreetmap.org/node/1", "Sample data, not a real source"),
            {},
            {},
        ) }
}
