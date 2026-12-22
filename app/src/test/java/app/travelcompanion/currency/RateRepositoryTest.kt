package app.travelcompanion.currency

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.IOException

/** Stands in for the file store, which cannot replace its file in a JVM test on Windows. */
private class MemoryStore : DataStore<CurrencyData> {
    private val state = MutableStateFlow(CurrencyData())
    override val data: Flow<CurrencyData> = state

    override suspend fun updateData(transform: suspend (t: CurrencyData) -> CurrencyData): CurrencyData =
        transform(state.value).also { state.value = it }
}

class RateRepositoryTest {
    private val rates = parseRates(sampleResponse(), "VND")
    private val store = MemoryStore()
    private var asked = 0
    private var answer: (String) -> Rates = { rates }
    private val source =
        RateSource {
            asked++
            answer(it)
        }

    private fun <T> launch(block: suspend (RateRepository) -> T): T = runBlocking { block(RateRepository(source, store)) }

    @Test
    fun `the source is asked only once the next update is due`() {
        launch {
            assertTrue(it.refreshIfDue("VND", 0))
            assertTrue(it.refreshIfDue("VND", rates.nextUpdateEpochSeconds - 1))
            assertEquals(1, asked)
            assertTrue(it.refreshIfDue("VND", rates.nextUpdateEpochSeconds))
            assertEquals(2, asked)
        }
    }

    @Test
    fun `rates of another base are due`() {
        launch {
            it.refresh("VND")
            answer = { base -> rates.copy(base = base) }
            it.refreshIfDue("THB", 0)
            assertEquals(2, asked)
        }
    }

    @Test
    fun `a failed refresh keeps the stored rates and the choice`() {
        launch {
            it.refresh("VND")
            it.choose("USD")
            listOf<(String) -> Rates>(
                { throw IOException("offline") },
                { base -> parseRates("not json", base) },
            ).forEach { failure ->
                answer = failure
                assertFalse(it.refresh("VND"))
                assertFalse(it.refreshIfDue("VND", rates.nextUpdateEpochSeconds))
                assertEquals(CurrencyData(rates, "USD"), it.data.first())
            }
        }
    }

    @Test
    fun `without stored rates a failed refresh leaves none`() {
        answer = { throw IOException("offline") }
        launch {
            assertFalse(it.refreshIfDue("VND", 0))
            assertNull(it.data.first().rates)
        }
    }

    @Test
    fun `rates and the chosen currency survive the file`() =
        runBlocking {
            val kept = CurrencyData(rates, "USD")
            val file = ByteArrayOutputStream()
            CurrencySerializer.writeTo(kept, file)
            assertEquals(kept, CurrencySerializer.readFrom(file.toByteArray().inputStream()))
        }

    @Test
    fun `a damaged file is reported as damaged, so that it is replaced`() {
        listOf("", "{half", """{"rates": 1}""").forEach {
            assertThrows(it, CorruptionException::class.java) {
                runBlocking { CurrencySerializer.readFrom(it.byteInputStream()) }
            }
        }
    }
}
