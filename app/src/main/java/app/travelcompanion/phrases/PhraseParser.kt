package app.travelcompanion.phrases

/**
 * Reads the model's answer. The prompt asks for exactly three labelled lines:
 *
 *     VI: ...
 *     SAY: ...
 *     EN: ...
 *
 * Small models sometimes add a preamble, bullets or bold markers, so the parser
 * looks for the labels anywhere and strips that decoration. Anything missing
 * means the answer is not usable and the caller falls back to the phrasebook.
 */
object PhraseParser {
    private val decoration = Regex("""^[\s*\-•>#]+|\*+""")

    fun parse(text: String): Phrase? {
        val fields = mutableMapOf<String, String>()
        text.lineSequence().forEach { raw ->
            val line = raw.replace(decoration, "").trim()
            val colon = line.indexOf(':')
            if (colon <= 0) return@forEach
            val label = line.substring(0, colon).trim().uppercase()
            val value = line.substring(colon + 1).trim()
            if (label in LABELS && value.isNotEmpty() && label !in fields) fields[label] = value
        }
        val vietnamese = fields["VI"] ?: return null
        val sayItLike = fields["SAY"] ?: return null
        val english = fields["EN"] ?: return null
        return Phrase(vietnamese, sayItLike, english)
    }

    private val LABELS = setOf("VI", "SAY", "EN")
}
