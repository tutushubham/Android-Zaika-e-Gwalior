package app.travelcompanion.guide

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream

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
        assertEquals(Light.Sunset, lightOf("Afternoon"))
        assertEquals(Light.Any, lightOf("Nearly any time"))
    }

    @Test
    fun aDoubleTapKeepsTheStampAndUndoTakesItAway() {
        val key = tickKey("hanoi", "gate")
        val stamped = emptySet<String>().with(key, true).with(key, true)
        assertEquals(setOf("hanoi/gate"), stamped)
        assertEquals(emptySet<String>(), stamped.with(key, false))
    }

    @Test
    fun ticksSurviveBeingWrittenAndRead() =
        runBlocking {
            val bytes = ByteArrayOutputStream()
            TickSerializer.writeTo(setOf("hanoi/gate"), bytes)
            assertEquals(setOf("hanoi/gate"), TickSerializer.readFrom(bytes.toByteArray().inputStream()))
        }

    @Test(expected = CorruptionException::class)
    fun aDamagedFileIsReportedAsCorrupt() {
        runBlocking { TickSerializer.readFrom("not json".byteInputStream()) }
    }
}
