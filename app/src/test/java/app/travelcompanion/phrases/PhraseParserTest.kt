package app.travelcompanion.phrases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhraseParserTest {
    @Test
    fun readsThreeLabelledLines() {
        val phrase = PhraseParser.parse("VI: Không cay\nSAY: khom kai\nEN: Not spicy")
        assertEquals(Phrase("Không cay", "khom kai", "Not spicy"), phrase)
    }

    @Test
    fun ignoresPreambleBulletsAndBold() {
        val text =
            """
            Sure! Here is your phrase:
            - **VI:** Tính tiền
            * **SAY:** ting tee-en
            > EN: The bill, please
            """.trimIndent()
        assertEquals(Phrase("Tính tiền", "ting tee-en", "The bill, please"), PhraseParser.parse(text))
    }

    @Test
    fun labelsAreCaseInsensitiveAndFirstOneWins() {
        val phrase = PhraseParser.parse("vi: Xin chào\nsay: sin chow\nen: Hello\nEN: Goodbye")
        assertEquals("Hello", phrase?.english)
    }

    @Test
    fun missingLineMeansUnusable() {
        assertNull(PhraseParser.parse("VI: Xin chào\nEN: Hello"))
        assertNull(PhraseParser.parse(""))
        assertNull(PhraseParser.parse("VI:\nSAY: sin chow\nEN: Hello"))
    }
}
