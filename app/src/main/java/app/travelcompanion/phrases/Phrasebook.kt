package app.travelcompanion.phrases

import java.text.Normalizer

/**
 * The built-in phrases that work on every phone, with no model and no network.
 * Used when Gemini Nano is not on the device, is still downloading, or gives an
 * answer that cannot be read.
 */
object Phrasebook {
    private data class Entry(
        val group: PhraseGroup,
        val keywords: Set<String>,
        val phrase: Phrase,
    )

    private val entries =
        listOf(
            Entry(PhraseGroup.Greetings, setOf("hello", "hi", "greet"), Phrase("Xin chào", "sin chow", "Hello")),
            Entry(PhraseGroup.Greetings, setOf("thank", "thanks", "thx"), Phrase("Cảm ơn", "gahm uhn", "Thank you")),
            Entry(PhraseGroup.Greetings, setOf("sorry", "excuse"), Phrase("Xin lỗi", "sin loy", "Sorry / excuse me")),
            Entry(
                PhraseGroup.Shopping,
                setOf("price", "cost", "how much"),
                Phrase("Bao nhiêu tiền?", "bow nyew tee-en", "How much is it?"),
            ),
            Entry(PhraseGroup.Food, setOf("bill", "check", "pay", "paying"), Phrase("Tính tiền", "ting tee-en", "The bill, please")),
            Entry(PhraseGroup.Food, setOf("spicy", "chili", "chilli"), Phrase("Không cay", "khom kai", "Not spicy")),
            Entry(
                PhraseGroup.GettingAround,
                setOf("toilet", "bathroom", "restroom"),
                Phrase("Nhà vệ sinh ở đâu?", "nyah veh sing uh dow", "Where is the toilet?"),
            ),
            Entry(PhraseGroup.Food, setOf("vegetarian", "meat", "vegan"), Phrase("Tôi ăn chay", "toy an chai", "I am vegetarian")),
            Entry(PhraseGroup.Food, setOf("water"), Phrase("Cho tôi nước", "chaw toy nuh-uhk", "Water for me, please")),
            Entry(PhraseGroup.Shopping, setOf("no", "don't want"), Phrase("Không, cảm ơn", "khom, gahm uhn", "No, thank you")),
        )

    /** The phrase whose keywords best match the situation, or null when nothing matches. */
    fun lookup(situation: String): Phrase? {
        val text = situation.lowercase()
        val words = text.split(Regex("""[^\p{L}']+""")).filter { it.isNotEmpty() }.toSet()
        return entries
            .map { entry -> entry to entry.keywords.count { if (' ' in it) it in text else it in words } }
            .filter { (_, hits) -> hits > 0 }
            .maxByOrNull { (_, hits) -> hits }
            ?.first
            ?.phrase
    }

    val all: List<Phrase> get() = entries.map { it.phrase }

    /**
     * The phrases by group, in the order of [PhraseGroup], groups without a match left out.
     * A blank [query] lists everything; Vietnamese is found with or without its marks.
     */
    fun search(query: String): List<Pair<PhraseGroup, List<Phrase>>> {
        val wanted = plain(query.trim())
        val found =
            entries.filter { entry ->
                wanted.isEmpty() ||
                    wanted in plain(entry.phrase.vietnamese) ||
                    wanted in plain(entry.phrase.english) ||
                    entry.keywords.any { it.startsWith(wanted) }
            }
        return PhraseGroup.entries.mapNotNull { group ->
            val phrases = found.filter { it.group == group }.map { it.phrase }
            if (phrases.isEmpty()) null else group to phrases
        }
    }

    private val marks = Regex("""\p{Mn}+""")

    private fun plain(text: String): String =
        Normalizer
            .normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(marks, "")
            .replace('đ', 'd')
}
