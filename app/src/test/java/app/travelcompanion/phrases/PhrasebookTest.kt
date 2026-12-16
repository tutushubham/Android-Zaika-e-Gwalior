package app.travelcompanion.phrases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhrasebookTest {
    @Test
    fun matchesWholeWords() {
        assertEquals("Not spicy", Phrasebook.lookup("Please make it not too spicy")?.english)
        assertEquals("The bill, please", Phrasebook.lookup("I want to pay")?.english)
    }

    @Test
    fun doesNotMatchInsideOtherWords() {
        // "hi" is inside "chili" and "this", but neither is a greeting.
        assertEquals("Not spicy", Phrasebook.lookup("this chili")?.english)
    }

    @Test
    fun matchesMultiWordKeywords() {
        assertEquals("How much is it?", Phrasebook.lookup("How much for two?")?.english)
    }

    @Test
    fun returnsNullWhenNothingMatches() {
        assertNull(Phrasebook.lookup("rent a motorbike"))
    }

    @Test
    fun everyPhraseIsFilledIn() {
        Phrasebook.all.forEach { phrase ->
            assert(phrase.vietnamese.isNotBlank() && phrase.sayItLike.isNotBlank() && phrase.english.isNotBlank())
        }
    }
}
