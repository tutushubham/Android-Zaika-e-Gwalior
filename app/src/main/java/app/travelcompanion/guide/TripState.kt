package app.travelcompanion.guide

/** The content screens of a city, in the order Home offers them. */
enum class Section { Eat, Shoot, Trending, Know }

/** Only the sections the city has something for. */
fun City.sections(): List<Section> =
    Section.entries.filter {
        when (it) {
            Section.Eat -> food
            Section.Shoot -> shots
            Section.Trending -> trending
            Section.Know -> tips
        }.isNotEmpty()
    }

/** Dishes whose name, Vietnamese name, description or ingredients hold every word of [query]. */
fun searchFood(
    food: List<Food>,
    query: String,
): List<Food> {
    val words = query.lowercase().split(' ').filter { it.isNotBlank() }
    return food.filter { dish ->
        val text = "${dish.name} ${dish.localName} ${dish.about} ${dish.contains}".lowercase()
        words.all { it in text }
    }
}

/** The order the tip groups are shown in: what can hurt or cost you first. */
private val kindOrder = listOf("safety", "scam", "money", "transport", "dress", "etiquette", "price", "hours", "pack", "trick")

/** Tips grouped by kind, in reading order; kinds without a tip are left out. */
fun tipGroups(tips: List<Tip>): List<Pair<String, List<Tip>>> {
    val byKind = tips.groupBy { it.kind }
    return kindOrder.mapNotNull { kind -> byKind[kind]?.let { kind to it } }
}

/** What a card says about when to shoot, read from the longer advice. */
enum class Light { Night, Sunset, Morning, Midday, Any }

fun lightOf(advice: String): Light {
    val text = advice.lowercase()

    fun has(vararg words: String) = words.any { Regex("\\b$it\\b").containsMatchIn(text) }
    return when {
        has("night", "after dark", "evening", "blue hour") -> Light.Night
        has("sunset", "golden", "afternoon") -> Light.Sunset
        has("morning", "sunrise", "early") -> Light.Morning
        has("midday", "noon") -> Light.Midday
        else -> Light.Any
    }
}

/** How a captured shot is remembered. */
fun tickKey(
    cityId: String,
    shotId: String,
) = "$cityId/$shotId"
