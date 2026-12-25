package app.travelcompanion.guide

import org.junit.Assert.assertEquals
import org.junit.Test

class TripStateTest {
    private val dish = Food("pho", "Pho", "Noodle soup", "Beef; fish sauce in the broth.", "50", "Say pho", localName = "Phở")

    @Test
    fun onlySectionsWithContentAreOffered() {
        val empty = City("a", "A", "VND", emptyList(), emptyList(), emptyList())
        assertEquals(emptyList<Section>(), empty.sections())
        assertEquals(listOf(Section.Eat), empty.copy(food = listOf(dish)).sections())
    }

    @Test
    fun foodIsFoundByNameVietnameseNameOrIngredient() {
        listOf("pho", "phở", "fish sauce", "  beef pho ").forEach { assertEquals(it, listOf(dish), searchFood(listOf(dish), it)) }
        assertEquals(emptyList<Food>(), searchFood(listOf(dish), "pork"))
    }

    @Test
    fun tipsAreGroupedWithDangersFirst() {
        val tips = listOf(Tip("a", "trick", "t"), Tip("b", "safety", "s"), Tip("c", "trick", "u"))
        assertEquals(listOf("safety" to listOf("b"), "trick" to listOf("a", "c")), tipGroups(tips).map { (k, l) -> k to l.map { it.id } })
    }

    @Test
    fun everyKindOfTipHasAPlaceInTheOrder() {
        val tips = tipKinds.map { Tip(it, it, "text") }
        assertEquals(tipKinds, tipGroups(tips).map { it.first }.toSet())
    }

    @Test
    fun theLightLabelComesFromTheAdvice() {
        assertEquals(Light.Night, lightOf("Blue hour, when the lamps come on"))
        assertEquals(Light.Sunset, lightOf("Late afternoon, warm on the wall"))
        assertEquals(Light.Morning, lightOf("Early, before school groups"))
        assertEquals(Light.Any, lightOf("Indoor light"))
    }

    @Test
    fun tickingTwiceTakesTheTickAway() {
        val key = tickKey("hanoi", "gate")
        assertEquals(setOf("hanoi/gate"), emptySet<String>().toggled(key))
        assertEquals(emptySet<String>(), setOf(key).toggled(key))
    }
}
