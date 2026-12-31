package app.travelcompanion.guide

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.travelcompanion.R
import app.travelcompanion.browser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

/** The lists and what was last read, so a rotation does not lose the scroll position while they load again. */
private var readLists: Checklist? = null
private var readData: ChecklistData? = null

/** The checklists wired to the phone: the bundled lists, what was saved and the browser. */
@Composable
fun ChecklistRoute(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val lists by produceState(readLists) {
        value = value ?: withContext(Dispatchers.IO) {
            parseChecklist(
                context.assets
                    .open("checklist.json")
                    .bufferedReader()
                    .use { it.readText() },
            )
        }.also { readLists = it }
    }
    val saved =
        remember {
            context.checklistStore.data
                .catch { if (it is IOException) emit(ChecklistData()) else throw it }
                .onEach { readData = it }
        }
    val data by saved.collectAsState(readData)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val failed = stringResource(R.string.save_failed)

    /** False, and says so, when the change could not be kept. */
    suspend fun save(change: (ChecklistData) -> ChecklistData): Boolean =
        try {
            context.checklistStore.updateData { change(it) }
            true
        } catch (e: IOException) {
            scope.launch { snackbar.showSnackbar(failed) }
            false
        }

    val shownLists = lists
    val shownData = data
    if (shownLists == null || shownData == null) {
        AppScreen(stringResource(R.string.checklists), onBack) { Loading(Modifier.padding(it)) }
        return
    }
    ChecklistScreen(
        lists = shownLists,
        data = shownData,
        onTick = { key, ticked -> scope.launch { save { it.ticked(key, ticked) } } },
        onAdd = { text ->
            val item = OwnItem("own-${UUID.randomUUID()}", text)
            save { it.copy(own = it.own + item) }
        },
        onRemove = { id -> save { it.without(id) } },
        onRestore = { removed -> scope.launch { save { it.restored(removed) } } },
        onOpenSource = browser(snackbar),
        onBack = onBack,
        snackbar = snackbar,
    )
}
