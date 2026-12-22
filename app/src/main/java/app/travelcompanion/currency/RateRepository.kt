package app.travelcompanion.currency

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** What is kept on the phone: the last answer of the rate source and the chosen second currency. */
@Serializable
data class CurrencyData(
    val rates: Rates? = null,
    val second: String = "INR",
)

object CurrencySerializer : Serializer<CurrencyData> {
    override val defaultValue = CurrencyData()

    override suspend fun readFrom(input: InputStream): CurrencyData =
        try {
            Json.decodeFromString(input.readBytes().decodeToString())
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("not a currency document", e)
        }

    override suspend fun writeTo(
        t: CurrencyData,
        output: OutputStream,
    ) {
        output.write(Json.encodeToString(t).encodeToByteArray())
    }
}

val Context.currencyStore: DataStore<CurrencyData> by dataStore(
    fileName = "currency.json",
    serializer = CurrencySerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { CurrencyData() },
)

class RateRepository(
    private val source: RateSource,
    private val store: DataStore<CurrencyData>,
) {
    val data: Flow<CurrencyData> =
        store.data.catch { e ->
            if (e !is IOException) throw e
            emit(CurrencyData())
        }

    /** Asks the source only when there is no rate for [base] or the stored one has had its next update. */
    suspend fun refreshIfDue(
        base: String,
        nowEpochSeconds: Long,
    ): Boolean {
        val stored = data.first().rates
        val due = stored == null || stored.base != base || nowEpochSeconds >= stored.nextUpdateEpochSeconds
        return !due || refresh(base)
    }

    /** False when no new rates could be had or kept; the stored ones stay as they were. */
    suspend fun refresh(base: String): Boolean =
        try {
            val new = source.latest(base)
            store.updateData { it.copy(rates = new) }
            true
        } catch (e: IOException) {
            false
        } catch (e: IllegalArgumentException) {
            false
        }

    suspend fun choose(second: String) {
        try {
            store.updateData { it.copy(second = second) }
        } catch (e: IOException) {
            // The choice is not kept; the one on screen stays the stored one.
        }
    }
}
