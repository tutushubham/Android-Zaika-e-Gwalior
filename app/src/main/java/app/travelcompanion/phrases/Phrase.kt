package app.travelcompanion.phrases

/** One thing to say: the Vietnamese text, how to say it, and what it means in English. */
data class Phrase(
    val vietnamese: String,
    val sayItLike: String,
    val english: String,
)

/** The headings of the phrase list. */
enum class PhraseGroup { Greetings, Food, Shopping, GettingAround, Help }

/** Where a phrase came from, shown to the user so they know how far to trust it. */
enum class PhraseSource { OnDevice, Phrasebook }

data class PhraseAnswer(
    val phrase: Phrase,
    val source: PhraseSource,
)
