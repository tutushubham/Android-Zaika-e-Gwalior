package app.travelcompanion.phrases

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.GenerativeModel
import kotlinx.coroutines.flow.Flow

/** What Gemini Nano can do on this phone right now. */
enum class ModelState { Checking, Ready, NeedsDownload, Downloading, Unavailable }

/**
 * Gemini Nano through the ML Kit GenAI Prompt API. Nothing typed here leaves
 * the phone: the model runs in AICore on the device.
 */
class OnDevicePhrases(
    private val model: GenerativeModel,
) {
    suspend fun state(): ModelState =
        when (model.checkStatus()) {
            FeatureStatus.AVAILABLE -> ModelState.Ready
            FeatureStatus.DOWNLOADABLE -> ModelState.NeedsDownload
            FeatureStatus.DOWNLOADING -> ModelState.Downloading
            else -> ModelState.Unavailable
        }

    fun download(): Flow<DownloadStatus> = model.download()

    /**
     * Follows a download, starting one if needed, and warms the model when it lands.
     * Also used when the phone was already downloading at launch, so the state moves on.
     */
    suspend fun downloadAndWarm(): ModelState {
        var result = ModelState.Downloading
        download().collect { status ->
            when (status) {
                is DownloadStatus.DownloadCompleted -> result = ModelState.Ready
                is DownloadStatus.DownloadFailed -> result = ModelState.Unavailable
                else -> Unit
            }
        }
        if (result == ModelState.Downloading) result = state()
        if (result == ModelState.Ready) warmup()
        return result
    }

    /** Loads the model into memory ahead of the first question, so the first answer is quicker. */
    suspend fun warmup() = model.warmup()

    suspend fun suggest(situation: String): Phrase? {
        val response = model.generateContent(prompt(situation))
        return PhraseParser.parse(
            response.candidates
                .firstOrNull()
                ?.text
                .orEmpty(),
        )
    }

    fun close() = model.close()

    companion object {
        /** Kept short: the on-device context window is small, and a short prompt answers faster. */
        fun prompt(situation: String): String =
            """
            You help a tourist in Vietnam say one short, polite thing.
            Situation: ${situation.trim().take(MAX_SITUATION_CHARS)}
            Answer with exactly three lines and nothing else:
            VI: the phrase in Vietnamese with tone marks
            SAY: how an English speaker can pronounce it
            EN: what it means in English
            """.trimIndent()

        const val MAX_SITUATION_CHARS = 200
    }
}
