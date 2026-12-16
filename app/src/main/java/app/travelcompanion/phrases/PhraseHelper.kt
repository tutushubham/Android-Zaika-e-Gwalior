package app.travelcompanion.phrases

import kotlinx.coroutines.CancellationException

/**
 * Asks the on-device model first and falls back to the built-in phrasebook,
 * so the feature always answers something, offline and on any phone.
 */
class PhraseHelper(
    private val onDevice: (suspend (String) -> Phrase?)?,
) {
    suspend fun answer(situation: String): PhraseAnswer? {
        if (situation.isBlank()) return null
        val fromModel =
            onDevice?.let { ask ->
                try {
                    ask(situation)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            }
        if (fromModel != null) return PhraseAnswer(fromModel, PhraseSource.OnDevice)
        return Phrasebook.lookup(situation)?.let { PhraseAnswer(it, PhraseSource.Phrasebook) }
    }
}
