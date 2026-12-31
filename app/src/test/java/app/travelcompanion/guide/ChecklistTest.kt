package app.travelcompanion.guide

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

class ChecklistTest {
    private val bundled = parseChecklist(File("src/main/assets/checklist.json").readText())
    private val lists = Checklist(listOf(ChecklistGroup("g", "Group", listOf(ChecklistItem("a", "A"), ChecklistItem("b", "B")))))
    private val hat = OwnItem("own-1", "Hat")
    private val pen = OwnItem("own-2", "Pen")

    @Test
    fun theBundledListsAreTheFiveGroupsAndEveryNoteHasASourceAndDate() {
        assertEquals(emptyList<String>(), bundled.problems())
        assertEquals(listOf("Documents", "Money", "Phone", "Clothes", "Creator kit"), bundled.groups.map { it.name })
        assertEquals(emptyList<String>(), bundled.groups.filter { it.items.isEmpty() }.map { it.id })
    }

    @Test
    fun aNoteWithoutSourceOrDateAndARepeatedItemFail() {
        val bad = Checklist(listOf(ChecklistGroup("g", "G", listOf(ChecklistItem("a", "", "A fact."), ChecklistItem("a", "A")))))
        assertEquals(
            listOf(
                "item \"a\" is listed twice",
                "item \"g/a\": text is missing",
                "item \"g/a\": source is missing",
                "item \"g/a\": checked is not a date like 2026-12-22",
            ),
            bad.problems(),
        )
    }

    @Test
    fun progressCountsOwnItemsAndIgnoresTicksOfRowsThatAreGone() {
        val data = ChecklistData(setOf("g/a", "own-1", "g/gone"), listOf(hat, pen))
        assertEquals(2 to 4, lists.progress(data))
    }

    @Test
    fun aDeletedItemTakesItsTickAndUndoPutsBothBackInPlace() {
        val before = ChecklistData(setOf("own-1"), listOf(hat, pen))
        val after = before.without(hat.id)
        assertEquals(ChecklistData(own = listOf(pen)), after)
        val restored = after.restored(Removed(hat, 0, ticked = true))
        assertEquals(before, restored)
        assertEquals(before, restored.restored(Removed(hat, 0, ticked = true)))
    }

    @Test
    fun ticksAndOwnItemsReadBackAsWritten() =
        runBlocking {
            val data = ChecklistData(setOf("g/a", "own-1"), listOf(hat))
            val bytes = ByteArrayOutputStream()
            ChecklistSerializer.writeTo(data, bytes)
            assertEquals(data, ChecklistSerializer.readFrom(bytes.toByteArray().inputStream()))
        }

    @Test
    fun theUndoOfferCanBeWrittenIntoSavedState() {
        // Saved state is parcelled when the app is left, which writes it with Java serialization.
        val removed = Removed(hat, 0, ticked = true)
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { it.writeObject(removed) }
        assertEquals(removed, ObjectInputStream(bytes.toByteArray().inputStream()).use { it.readObject() })
    }

    @Test
    fun aKeyThisVersionDoesNotKnowKeepsTheRest() =
        runBlocking {
            val later = """{"done":["g/a"],"own":[{"id":"own-1","text":"Hat","colour":"red"}],"order":1}"""
            assertEquals(ChecklistData(setOf("g/a"), listOf(hat)), ChecklistSerializer.readFrom(later.byteInputStream()))
        }

    @Test
    fun aDamagedFileIsReportedAsCorrupt() {
        assertThrows(CorruptionException::class.java) {
            runBlocking { ChecklistSerializer.readFrom("{".byteInputStream()) }
        }
    }
}
