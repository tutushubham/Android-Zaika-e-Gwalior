package app.travelcompanion.phrases

/**
 * The built-in phrases that work on every phone, with no model and no network.
 * Used when Gemini Nano is not on the device, is still downloading, or gives an
 * answer that cannot be read.
 */
object Phrasebook {
    private data class Entry(
        val keywords: Set<String>,
        val phrase: Phrase,
    )

    private val entries =
        listOf(
            Entry(setOf("hello", "hi", "greet"), Phrase("Xin chào", "sin chow", "Hello")),
            Entry(setOf("thank", "thanks", "thx"), Phrase("Cảm ơn", "gahm uhn", "Thank you")),
            Entry(setOf("sorry", "excuse"), Phrase("Xin lỗi", "sin loy", "Sorry / excuse me")),
            Entry(setOf("price", "cost", "how much"), Phrase("Bao nhiêu tiền?", "bow nyew tee-en", "How much is it?")),
            Entry(setOf("bill", "check", "pay", "paying"), Phrase("Tính tiền", "ting tee-en", "The bill, please")),
            Entry(setOf("spicy", "chili", "chilli"), Phrase("Không cay", "khom kai", "Not spicy")),
            Entry(setOf("toilet", "bathroom", "restroom"), Phrase("Nhà vệ sinh ở đâu?", "nyah veh sing uh dow", "Where is the toilet?")),
            Entry(setOf("vegetarian", "meat", "vegan"), Phrase("Tôi ăn chay", "toy an chai", "I am vegetarian")),
            Entry(setOf("water"), Phrase("Cho tôi nước", "chaw toy nuh-uhk", "Water for me, please")),
            Entry(setOf("no", "don't want"), Phrase("Không, cảm ơn", "khom, gahm uhn", "No, thank you")),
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
}
