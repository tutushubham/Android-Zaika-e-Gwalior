package app.travelcompanion.currency

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class KeypadTest {
    private fun type(
        keys: String,
        from: String = "",
    ) = keys.fold(from) { amount, c -> pressKey(amount, checkNotNull(keyOf(c, Locale.US))) }

    @Test
    fun `digits and one decimal point are typed`() {
        assertEquals("250", type("250"))
        assertEquals("12.05", type("12.0.5"))
        assertEquals("0.5", type(".5"))
    }

    @Test
    fun `an amount does not lead with zeros`() {
        assertEquals("7", type("007"))
        assertEquals("", pressKey("", AmountKey.ThreeZeros))
        assertEquals("0", pressKey("0", AmountKey.ThreeZeros))
    }

    @Test
    fun `three zeros follow a whole number only`() {
        assertEquals("25000", pressKey("25", AmountKey.ThreeZeros))
        assertEquals("2.5", pressKey("2.5", AmountKey.ThreeZeros))
    }

    @Test
    fun `no key makes the amount longer than fifteen characters`() {
        val full = "123456789012345"
        listOf(AmountKey.Digit('6'), AmountKey.ThreeZeros, AmountKey.Point).forEach {
            assertEquals(full, pressKey(full, it))
        }
        // Three zeros that do not all fit are not taken in part.
        assertEquals("1234567890123", pressKey("1234567890123", AmountKey.ThreeZeros))
    }

    @Test
    fun `delete takes one character, clear takes all, a note replaces`() {
        assertEquals("12", pressKey("12.", AmountKey.Delete))
        assertEquals("", pressKey("", AmountKey.Delete))
        assertEquals("", pressKey("250", AmountKey.Clear))
        assertEquals("50000", pressKey("123", AmountKey.Note(50_000)))
    }

    @Test
    fun `a comma is the decimal point where the language writes one`() {
        assertEquals(AmountKey.Point, keyOf(',', Locale.GERMANY))
        assertEquals(AmountKey.Point, keyOf('.', Locale.GERMANY))
        assertNull(keyOf(',', Locale.US))
        assertNull(keyOf('a', Locale.US))
        assertNull(keyOf('-', Locale.US))
    }

    @Test
    fun `the amount is grouped as typed`() {
        assertEquals("0", groupAmount("", Locale.US))
        assertEquals("250,000", groupAmount("250000", Locale.US))
        assertEquals("1,234.", groupAmount("1234.", Locale.US))
        assertEquals("1,234.50", groupAmount("1234.50", Locale.US))
        assertEquals("1.234,5", groupAmount("1234.5", Locale.GERMANY))
    }

    @Test
    fun `dong has no decimals, so its keypad has three zeros`() {
        assertTrue(hasNoDecimals("VND"))
        assertFalse(hasNoDecimals("INR"))
        assertFalse(hasNoDecimals("not a currency"))
    }

    @Test
    fun `the common currencies lead the list, and search reads code and name`() {
        val options =
            listOf("AUD" to "Australian Dollar", "EUR" to "Euro", "INR" to "Indian Rupee", "THB" to "Thai Baht", "USD" to "US Dollar")
                .map { CurrencyOption(it.first, it.second) }

        fun codes(query: String) = searchCurrencies(options, query).map { it.code }

        assertEquals(listOf("INR", "USD", "EUR", "AUD", "THB"), codes(""))
        assertEquals(listOf("USD", "AUD"), codes("dollar"))
        assertEquals(listOf("THB"), codes(" thb "))
        assertEquals(emptyList<String>(), codes("yen"))
    }
}
