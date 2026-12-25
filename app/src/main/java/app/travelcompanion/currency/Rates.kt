package app.travelcompanion.currency

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** One answer of the rate source: what one unit of [base] is worth in each currency. */
@Serializable
data class Rates(
    val base: String,
    val updatedEpochSeconds: Long,
    val nextUpdateEpochSeconds: Long,
    val rates: Map<String, Double>,
)

fun interface RateSource {
    suspend fun latest(base: String): Rates
}

@Serializable
private data class Response(
    val result: String,
    @SerialName("base_code") val base: String,
    @SerialName("time_last_update_unix") val updated: Long,
    @SerialName("time_next_update_unix") val nextUpdate: Long,
    val rates: Map<String, Double>,
)

private val responseJson = Json { ignoreUnknownKeys = true }

/** Throws `IllegalArgumentException` unless [json] is a successful answer for [base] with usable rates. */
fun parseRates(
    json: String,
    base: String,
): Rates {
    val response = responseJson.decodeFromString<Response>(json)
    require(response.result == "success") { "the rate source answered \"${response.result}\"" }
    require(response.base == base) { "rates for ${response.base}, not $base" }
    require(response.rates.isNotEmpty() && response.rates.values.all { it > 0 && it.isFinite() }) { "unusable rates" }
    return Rates(response.base, response.updated, response.nextUpdate, response.rates)
}

/** The link the rate source asks for. */
const val RATES_SITE = "https://www.exchangerate-api.com"

private const val TIMEOUT_MILLIS = 10_000

/** ExchangeRate-API open access: no key, attribution required, updated once a day. */
val openExchangeRates =
    RateSource { base ->
        withContext(Dispatchers.IO) {
            val connection = URL("https://open.er-api.com/v6/latest/$base").openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = TIMEOUT_MILLIS
                connection.readTimeout = TIMEOUT_MILLIS
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("HTTP ${connection.responseCode}")
                }
                parseRates(connection.inputStream.bufferedReader().use { it.readText() }, base)
            } finally {
                connection.disconnect()
            }
        }
    }
