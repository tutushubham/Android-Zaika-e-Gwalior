package app.travelcompanion.guide

import org.junit.Assert.assertEquals
import org.junit.Test

class GuideStateTest {
    private val place = Place("p", "full", "Old Fort", "About", "1 Road", source = "S", checked = "2026-12-22")

    private fun ready(
        id: String,
        vararg places: Place,
    ) = LoadedCity.Ready(
        City(id, id.uppercase(), "VND", listOf(Category("full", "Full"), Category("empty", "Empty")), places.toList(), emptyList()),
    )

    private val broken = LoadedCity.Broken("bad", listOf("no"))

    @Test
    fun loadingUntilTheCitiesAreRead() {
        assertEquals(HomeState.Loading, homeState(null, null))
    }

    @Test
    fun oneCityOffersNoPickerAndHidesEmptyCategories() {
        val state = homeState(listOf(ready("a", place)), null) as HomeState.Guide
        assertEquals(emptyList<CityChoice>(), state.choices)
        assertEquals(listOf("full"), state.categories.map { it.id })
    }

    @Test
    fun theChosenCityIsShownAndTheRestCanBePicked() {
        val state = homeState(listOf(ready("a"), ready("b")), "b") as HomeState.Guide
        assertEquals("b", state.city.id)
        assertEquals(listOf("a", "b"), state.choices.map { it.id })
    }

    @Test
    fun withoutAChoiceABrokenCityIsPassedOver() {
        assertEquals("a", (homeState(listOf(broken, ready("a")), null) as HomeState.Guide).city.id)
    }

    @Test
    fun aChosenBrokenCitySaysSoAndOffersTheOthers() {
        val state = homeState(listOf(broken, ready("a")), "bad")
        assertEquals(HomeState.Broken(listOf(CityChoice("a", "A"))), state)
        assertEquals(HomeState.Broken(emptyList()), homeState(emptyList(), null))
    }

    @Test
    fun mapsOpensThePinOrSearchesByNameAndAddress() {
        assertEquals("geo:21.0,105.8?q=21.0,105.8(Old Fort)", mapsUri(place.copy(lat = 21.0, lon = 105.8), "Hanoi") { it })
        assertEquals("geo:0,0?q=Old Fort, 1 Road, Hanoi", mapsUri(place, "Hanoi") { it })
    }

    @Test
    fun mapsSearchesByLocalNameAndLeavesBracketsOut() {
        val trip = place.copy(name = "Tunnels (day trip)", address = "")
        assertEquals("geo:0,0?q=Tunnels, Hanoi", mapsUri(trip, "Hanoi") { it })
        assertEquals("geo:0,0?q=Địa đạo, Hanoi", mapsUri(trip.copy(localName = "Địa đạo"), "Hanoi") { it })
        assertEquals("geo:1.0,2.0?q=1.0,2.0(Tunnels)", mapsUri(trip.copy(lat = 1.0, lon = 2.0), "Hanoi") { it })
    }
}
