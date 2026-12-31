package app.travelcompanion.guide

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The lists to go through before leaving, as written in `assets/checklist.json`. */
@Serializable
data class Checklist(
    val groups: List<ChecklistGroup>,
)

@Serializable
data class ChecklistGroup(
    val id: String,
    val name: String,
    val items: List<ChecklistItem>,
)

/** One thing to do or pack. A [note] that states a fact says where it is from and when that was checked. */
@Serializable
data class ChecklistItem(
    val id: String,
    val text: String,
    val note: String = "",
    val source: String = "",
    val checked: String = "",
)

/** Something the traveller added. */
@Serializable
data class OwnItem(
    val id: String,
    val text: String,
) : java.io.Serializable

/** What is kept on the phone: the ids of ticked rows and the traveller's own items, in one document. */
@Serializable
data class ChecklistData(
    val done: Set<String> = emptySet(),
    val own: List<OwnItem> = emptyList(),
)

/** An own item as it was before it was deleted, so Undo can put it back. */
data class Removed(
    val item: OwnItem,
    val index: Int,
    val ticked: Boolean,
) : java.io.Serializable

fun parseChecklist(text: String): Checklist = Json.decodeFromString(text)

/** The key a data item's tick is kept under. Own items are kept under their own id. */
fun itemKey(
    groupId: String,
    itemId: String,
) = "$groupId/$itemId"

/** Ticked rows and all rows, counting only rows that exist. */
fun Checklist.progress(data: ChecklistData): Pair<Int, Int> {
    val keys = groups.flatMap { group -> group.items.map { itemKey(group.id, it.id) } } + data.own.map { it.id }
    return keys.count { it in data.done } to keys.size
}

/** Each page a note is from, once. */
fun Checklist.noteSources(): List<ChecklistItem> =
    groups
        .flatMap { it.items }
        .filter { it.source.isNotBlank() }
        .distinctBy { it.source }

fun ChecklistData.ticked(
    key: String,
    ticked: Boolean,
) = copy(done = done.with(key, ticked))

fun ChecklistData.without(id: String) = copy(done = done - id, own = own.filter { it.id != id })

/** [removed] back where it was; nothing changes when it is already there. */
fun ChecklistData.restored(removed: Removed): ChecklistData {
    if (own.any { it.id == removed.item.id }) return this
    val items = own.toMutableList().apply { add(removed.index.coerceIn(0, size), removed.item) }
    return ChecklistData(done.with(removed.item.id, removed.ticked), items)
}

/** Everything wrong with the bundled lists. */
internal fun Checklist.problems(): List<String> =
    buildList {
        groups.groupBy { it.id }.filter { it.value.size > 1 }.forEach { add("group \"${it.key}\" is listed twice") }
        groups.forEach { group ->
            if (group.name.isBlank()) add("group \"${group.id}\": name is missing")
            group.items
                .groupBy { it.id }
                .filter { it.value.size > 1 }
                .forEach { add("item \"${it.key}\" is listed twice") }
            group.items.forEach {
                val what = "item \"${group.id}/${it.id}\""
                if (it.text.isBlank()) add("$what: text is missing")
                if (it.note.isNotBlank() && it.source.isBlank()) add("$what: source is missing")
                if (it.note.isNotBlank() && !isDate(it.checked)) add("$what: checked is not a date like 2026-12-22")
            }
        }
    }
