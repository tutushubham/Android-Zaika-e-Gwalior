package app.travelcompanion.phrases

/** One thing to say: the Vietnamese text, how to say it, and what it means in English. */
data class Phrase(
    val vietnamese: String,
    val sayItLike: String,
    val english: String,
)

/** Where a phrase came from, shown to the user so they know how far to trust it. */
enum class PhraseSource { OnDevice, Phrasebook }

data class PhraseAnswer(
    val phrase: Phrase,
    val source: PhraseSource,
)
