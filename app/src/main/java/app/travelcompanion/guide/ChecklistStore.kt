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

/** Ticks and own items, apart from the shot ticks: Today counts those as captured shots. */
internal object ChecklistSerializer : Serializer<ChecklistData> {
    override val defaultValue = ChecklistData()

    // A key this version does not know must not count as damage, which would replace the file with an empty one.
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun readFrom(input: InputStream): ChecklistData =
        try {
            json.decodeFromString(input.readBytes().decodeToString())
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("not a checklist", e)
        }

    override suspend fun writeTo(
        t: ChecklistData,
        output: OutputStream,
    ) {
        output.write(Json.encodeToString(t).encodeToByteArray())
    }
}

val Context.checklistStore: DataStore<ChecklistData> by dataStore(
    fileName = "checklist.json",
    serializer = ChecklistSerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { ChecklistData() },
)
