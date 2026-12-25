package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import kotlinx.coroutines.launch

private fun kindLabel(kind: String) =
    when (kind) {
        "safety" -> R.string.kind_safety
        "scam" -> R.string.kind_scam
        "money" -> R.string.kind_money
        "transport" -> R.string.kind_transport
        "dress" -> R.string.kind_dress
        "etiquette" -> R.string.kind_etiquette
        "price" -> R.string.kind_price
        "hours" -> R.string.kind_hours
        "pack" -> R.string.kind_pack
        else -> R.string.kind_trick
    }

/** The city's tips by kind; a chip jumps to its group, a tip opens to show its source. */
@Composable
fun KnowScreen(
    cityName: String,
    tips: List<Tip>,
    onOpenSource: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    val groups = remember(tips) { tipGroups(tips) }
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    AppScreen(stringResource(R.string.know_in, cityName), onBack, snackbar) { insets ->
        LazyColumn(
            Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
            state = list,
            contentPadding = listPadding(insets, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "chips") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    groups.forEachIndexed { index, (kind, _) ->
                        AssistChip(
                            // The chips are the first item, so a group sits one further down.
                            onClick = { scope.launch { list.animateScrollToItem(index + 1) } },
                            label = { Text(stringResource(kindLabel(kind))) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
            itemsIndexed(groups, key = { _, group -> group.first }) { _, (kind, group) ->
                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    Text(
                        stringResource(kindLabel(kind)),
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        modifier = Modifier.padding(bottom = 8.dp).semantics { heading() },
                    )
                    group.forEachIndexed { index, tip ->
                        val open = expanded == tip.id
                        val state = stringResource(if (open) R.string.expanded else R.string.collapsed)
                        SegmentedListItem(
                            onClick = { expanded = if (open) null else tip.id },
                            shapes = ListItemDefaults.segmentedShapes(index, group.size),
                            colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            modifier = Modifier.semantics { stateDescription = state },
                            supportingContent = if (open) ({ SourceLine(tip.source, tip.checked, onOpenSource) }) else null,
                            content = { Text(tip.text, style = MaterialTheme.typography.bodyLarge) },
                        )
                    }
                }
            }
        }
    }
}
