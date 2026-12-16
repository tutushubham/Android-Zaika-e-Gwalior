package app.travelcompanion.phrases

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhraseHelperTest {
    private val modelPhrase = Phrase("Cho tôi xem thực đơn", "chaw toy sem tuk dun", "May I see the menu?")

    @Test
    fun usesTheModelWhenItAnswers() =
        runBlocking {
            val answer = PhraseHelper { modelPhrase }.answer("ask for the menu")
            assertEquals(PhraseAnswer(modelPhrase, PhraseSource.OnDevice), answer)
        }

    @Test
    fun fallsBackWhenThereIsNoModel() =
        runBlocking {
            val answer = PhraseHelper(null).answer("thank the driver")
            assertEquals(PhraseSource.Phrasebook, answer?.source)
            assertEquals("Thank you", answer?.phrase?.english)
        }

    @Test
    fun fallsBackWhenTheModelFailsOrGivesNothing() =
        runBlocking {
            val failing = PhraseHelper { error("AICore is busy") }.answer("thanks")
            val empty = PhraseHelper { null }.answer("thanks")
            assertEquals(PhraseSource.Phrasebook, failing?.source)
            assertEquals(PhraseSource.Phrasebook, empty?.source)
        }

    @Test
    fun blankOrUnknownSituationGivesNothing() =
        runBlocking {
            assertNull(PhraseHelper { modelPhrase }.answer("  "))
            assertNull(PhraseHelper(null).answer("rent a motorbike"))
        }
}
