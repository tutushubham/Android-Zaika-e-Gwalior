package app.travelcompanion.currency

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.util.Locale

/** The shape of a real answer with made-up figures: the source does not allow its rates to be republished. */
fun sampleResponse(): String = checkNotNull(object {}.javaClass.getResource("/rates/vnd.json")).readText()

class CurrencyTest {
    private val rates = parseRates(sampleResponse(), "VND")
    private val updated = rates.updatedEpochSeconds
    private val day = 24 * 60 * 60L

    private fun state(
        data: CurrencyData = CurrencyData(rates),
        amount: String = "100000",
        swapped: Boolean = false,
        refreshing: Boolean = false,
        failed: Boolean = false,
        now: Long = updated,
        base: String = "VND",
    ) = currencyState(base, data, amount, swapped, refreshing, failed, now, ZoneOffset.UTC, Locale.US)

    @Test
    fun `a response is read`() {
        assertEquals("VND", rates.base)
        assertEquals(1798070551, rates.updatedEpochSeconds)
        assertEquals(1798157801, rates.nextUpdateEpochSeconds)
        assertEquals(0.0032, rates.rates.getValue("INR"), 0.0)
    }

    @Test
    fun `an answer that is not usable rates is refused`() {
        listOf(
            """{"result": "error", "error-type": "unsupported-code"}""",
            sampleResponse().replace("\"success\"", "\"error\""),
            sampleResponse().replace("0.0032", "0"),
            sampleResponse().replace("0.0032", "-1"),
            "<html>sign in to the hotel network</html>",
            "",
        ).forEach { assertThrows(it, IllegalArgumentException::class.java) { parseRates(it, "VND") } }
        assertThrows(IllegalArgumentException::class.java) { parseRates(sampleResponse(), "THB") }
    }

    @Test
    fun `an amount is converted both ways`() {
        assertEquals("320", state().result)
        assertEquals("31,250", state(amount = "100", swapped = true).result)
        assertEquals("INR" to "VND", state(swapped = true).let { it.from to it.to })
        assertEquals("0.0032", state(amount = "1").result)
    }

    @Test
    fun `no amount gives no result but keeps the date`() {
        listOf("", ".").forEach {
            assertNull(state(amount = it).result)
            assertEquals("24 Dec 2026", state(amount = it).rateDate)
        }
    }

    @Test
    fun `only a number can be typed`() {
        listOf("", "12", "12.", ".5", "123456789012345").forEach { assertTrue(it, isAmount(it, Locale.US)) }
        listOf("a", "1,000", "1.2.3", "-1", "1e5", " 1", "1234567890123456").forEach { assertFalse(it, isAmount(it, Locale.US)) }
    }

    @Test
    fun `a comma is the decimal point where the language writes one`() {
        assertTrue(isAmount("12,5", Locale.GERMANY))
        assertFalse(isAmount("12,5.1", Locale.GERMANY))
        assertEquals(12.5, parseAmount("12,5")!!, 0.0)
    }

    @Test
    fun `a rate is old from two days on`() {
        assertFalse(state(now = updated + 2 * day - 1).offline)
        assertTrue(state(now = updated + 2 * day).offline)
        assertEquals("320", state(now = updated + 30 * day).result)
        assertFalse(state(now = updated + 2 * day, refreshing = true).offline)
    }

    @Test
    fun `a failed refresh shows the kept rate as offline`() {
        val failed = state(failed = true, refreshing = true)
        assertTrue(failed.offline)
        assertEquals("320", failed.result)
    }

    @Test
    fun `without a rate there is no result`() {
        listOf(
            state(data = CurrencyData(), failed = true),
            state(base = "THB", failed = true),
            state(data = CurrencyData(rates, second = "XYZ")),
        ).forEach {
            assertNull(it.result)
            assertNull(it.rateDate)
        }
    }

    @Test
    fun `the list holds every currency but the city's, by name where known`() {
        assertEquals(listOf("INR", "USD"), state().options.map { it.code })
        assertEquals("Indian Rupee", state().options.first().name)
        assertEquals("INR", CurrencyData().second)
    }
}
