package app.travelcompanion.guide

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.design.reduceMotion
import app.travelcompanion.design.sealShape
import kotlinx.coroutines.launch

/** The longest own item. */
private const val MAX_ITEM = 100

/** Room under the last line for the floating button. */
private val BUTTON_ROOM = 96.dp

/** One row of the screen, from the data or the traveller's own. */
private class Entry(
    val key: String,
    val text: String,
    val note: String = "",
    val onDelete: (() -> Unit)? = null,
)

/** The lists with their ticks. [onAdd] and [onRemove] answer false when nothing was saved. */
@Composable
fun ChecklistScreen(
    lists: Checklist,
    data: ChecklistData,
    onTick: (key: String, ticked: Boolean) -> Unit,
    onAdd: suspend (String) -> Boolean,
    onRemove: suspend (id: String) -> Boolean,
    onRestore: (Removed) -> Unit,
    onOpenSource: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var removed by rememberSaveable { mutableStateOf<Removed?>(null) }
    val scope = rememberCoroutineScope()

    // Kept as state rather than in the tap, so the offer to undo is made again after a rotation.
    val resources = LocalResources.current
    val restore by rememberUpdatedState(onRestore)
    LaunchedEffect(removed) {
        val gone = removed ?: return@LaunchedEffect
        val result =
            snackbar.showSnackbar(
                resources.getString(R.string.removed_item, gone.item.text),
                resources.getString(R.string.undo),
                duration = SnackbarDuration.Long,
            )
        if (result == SnackbarResult.ActionPerformed) restore(gone)
        removed = null
    }

    val mine =
        data.own.mapIndexed { index, item ->
            Entry(item.id, item.text) {
                val gone = Removed(item, index, item.id in data.done)
                scope.launch { if (onRemove(item.id)) removed = gone }
            }
        }
    val mineName = stringResource(R.string.checklist_mine)
    val groups =
        lists.groups.map { group ->
            group.name to group.items.map { Entry(itemKey(group.id, it.id), it.text, it.note) }
        } + listOfNotNull((mineName to mine).takeIf { mine.isNotEmpty() })
    val (done, total) = lists.progress(data)

    AppScreen(
        stringResource(R.string.checklists),
        onBack,
        snackbar,
        floatingButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                // The button clears its label's semantics, so the icon carries the words for TalkBack.
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.add_item)) },
                text = { Text(stringResource(R.string.add_item)) },
            )
        },
    ) { insets ->
        val padding = listPadding(insets, top = 8.dp, extraBottom = BUTTON_ROOM)
        LazyColumn(
            Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            item(key = "progress") { Progress(done, total) }
            groups.forEachIndexed { number, (name, entries) ->
                // Own items are headed apart from a data group of the same name.
                item(key = "group $number") { Heading(name) }
                entries.forEachIndexed { index, entry ->
                    item(key = entry.key) { Row(entry, index, entries.size, entry.key in data.done, onTick) }
                }
            }
            val sources = lists.noteSources()
            if (sources.isNotEmpty()) {
                item(key = "sources") { Heading(stringResource(R.string.note_sources)) }
                sources.forEach { item(key = "source ${it.source}") { SourceLine(it.source, it.checked, onOpenSource) } }
            }
        }
    }

    if (adding) {
        AddDialog(onAdd = onAdd, onClose = { adding = false })
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmallEmphasized,
        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp).semantics { heading() },
    )
}

/** How far along; the ring turns into the seal once everything is ticked. */
@Composable
private fun Progress(
    done: Int,
    total: Int,
) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val still = reduceMotion()
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val mark: @Composable (Boolean) -> Unit = { complete ->
            Box(Modifier.size(64.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                if (complete) {
                    Box(
                        Modifier.size(64.dp).background(MaterialTheme.colorScheme.primary, sealShape()),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(painterResource(R.drawable.ic_check), null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                } else {
                    CircularWavyProgressIndicator(
                        progress = { if (total == 0) 0f else done.toFloat() / total },
                        modifier = Modifier.size(56.dp),
                        amplitude = { if (still) 0f else WavyProgressIndicatorDefaults.indicatorAmplitude(it) },
                    )
                }
            }
        }
        val complete = total > 0 && done == total
        if (still) {
            mark(complete)
        } else {
            AnimatedContent(
                complete,
                transitionSpec = { scaleIn(spatial) + fadeIn(effects) togetherWith fadeOut(effects) },
                label = "seal",
            ) { mark(it) }
        }
        Text(stringResource(R.string.done_of, done, total), style = MaterialTheme.typography.titleLargeEmphasized)
    }
}

@Composable
private fun Row(
    entry: Entry,
    index: Int,
    count: Int,
    ticked: Boolean,
    onTick: (String, Boolean) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    SegmentedListItem(
        checked = ticked,
        onCheckedChange = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onTick(entry.key, it)
        },
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors =
            ListItemDefaults.segmentedColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                selectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        modifier = Modifier.semantics { role = Role.Checkbox },
        leadingContent = { Checkbox(checked = ticked, onCheckedChange = null) },
        trailingContent =
            entry.onDelete?.let { delete ->
                {
                    val spoken = stringResource(R.string.delete_item, entry.text)
                    IconButton(onClick = delete) { Icon(painterResource(R.drawable.ic_close), contentDescription = spoken) }
                }
            },
        supportingContent = if (entry.note.isBlank()) null else ({ Text(entry.note) }),
        content = { Text(entry.text, style = MaterialTheme.typography.titleMediumEmphasized) },
    )
}

/** Asks for one item. It closes once the item is saved, so a failed save keeps the text. */
@Composable
private fun AddDialog(
    onAdd: suspend (String) -> Boolean,
    onClose: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    val add = {
        val item = text.trim()
        if (item.isNotEmpty() && !saving) {
            saving = true
            scope.launch {
                if (onAdd(item)) onClose()
                saving = false
            }
        }
    }
    AlertDialog(
        onDismissRequest = onClose,
        modifier = Modifier.imePadding(),
        title = { Text(stringResource(R.string.add_item)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(MAX_ITEM) },
                label = { Text(stringResource(R.string.item_field)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add() }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            LaunchedEffect(Unit) { focus.requestFocus() }
        },
        confirmButton = {
            TextButton(onClick = { add() }, enabled = text.isNotBlank()) { Text(stringResource(R.string.add)) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } },
    )
}
