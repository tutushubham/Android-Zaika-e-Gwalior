package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.design.vietnamese

/** The city's dishes. A row opens in place to say what is in it and how to order. */
@Composable
fun EatScreen(
    cityName: String,
    food: List<Food>,
    onShow: (Food) -> Unit,
    onOpenSource: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    expandedAtStart: String? = null,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf(expandedAtStart) }
    val found = searchFood(food, query)
    AppScreen(stringResource(R.string.eat_in, cityName), onBack, snackbar) { insets ->
        LazyColumn(
            Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()).imePadding(),
            contentPadding = listPadding(insets, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.food_search)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                )
            }
            if (found.isEmpty()) {
                item(key = "none") { Text(stringResource(R.string.food_none)) }
            }
            itemsIndexed(found, key = { _, dish -> dish.id }) { index, dish ->
                val open = expanded == dish.id
                val state = stringResource(if (open) R.string.expanded else R.string.collapsed)
                SegmentedListItem(
                    onClick = { expanded = if (open) null else dish.id },
                    shapes = ListItemDefaults.segmentedShapes(index, found.size),
                    colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.semantics { stateDescription = state },
                    supportingContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (dish.localName.isNotBlank()) Text(vietnamese(dish.localName))
                            Text(dish.price, style = MaterialTheme.typography.labelLargeEmphasized)
                            if (open) FoodDetail(dish, onShow, onOpenSource)
                        }
                    },
                    content = { Text(dish.name, style = MaterialTheme.typography.titleMediumEmphasized) },
                )
            }
        }
    }
}

@Composable
private fun FoodDetail(
    dish: Food,
    onShow: (Food) -> Unit,
    onOpenSource: (String) -> Unit,
) {
    Text(dish.about, style = MaterialTheme.typography.bodyLarge)
    Labelled(R.string.food_contains, dish.contains)
    Labelled(R.string.food_order, dish.order)
    SourceLine(dish.source, dish.checked, onOpenSource)
    if (dish.localName.isNotBlank()) {
        FilledTonalButton(onClick = { onShow(dish) }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.show_to_waiter))
        }
    }
}
