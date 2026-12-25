package app.travelcompanion.guide

import java.io.File
import java.io.IOException

/** The plan the traveller loaded, or why there is none. */
sealed interface PlanState {
    data object None : PlanState

    data object Broken : PlanState

    data class Ready(
        val plan: Plan,
    ) : PlanState
}

/** Keeps the loaded plan in [file], inside the app's own storage. */
class PlanStore(
    private val file: File,
) {
    fun read(): PlanState {
        if (!file.exists()) return PlanState.None
        return try {
            parsePlan(file.readText())?.let { PlanState.Ready(it) } ?: PlanState.Broken
        } catch (e: IOException) {
            PlanState.Broken
        }
    }

    /** Keeps [text] when it is a plan; the plan already there stays otherwise. */
    fun save(text: String): Boolean {
        if (parsePlan(text) == null) return false
        return try {
            // Written beside the plan first: a write that fails must not cost the good one.
            val next = File(file.path + ".new")
            next.writeText(text)
            next.renameTo(file) || (file.delete() && next.renameTo(file))
        } catch (e: IOException) {
            false
        }
    }

    fun remove() {
        file.delete()
    }
}
