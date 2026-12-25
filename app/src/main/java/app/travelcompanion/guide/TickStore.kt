package app.travelcompanion.guide

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStore
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

/** The keys of the shots the traveller has captured, kept on the phone. */
internal object TickSerializer : Serializer<Set<String>> {
    override val defaultValue: Set<String> = emptySet()

    override suspend fun readFrom(input: InputStream): Set<String> =
        try {
            Json.decodeFromString(input.readBytes().decodeToString())
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("not a list of ticks", e)
        }

    override suspend fun writeTo(
        t: Set<String>,
        output: OutputStream,
    ) {
        output.write(Json.encodeToString(t).encodeToByteArray())
    }
}

val Context.tickStore: DataStore<Set<String>> by dataStore(
    fileName = "ticks.json",
    serializer = TickSerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { emptySet() },
)

/** [key] added or taken out. Saying which, not "the other", keeps a double tap harmless. */
internal fun Set<String>.with(
    key: String,
    ticked: Boolean,
): Set<String> = if (ticked) this + key else this - key
