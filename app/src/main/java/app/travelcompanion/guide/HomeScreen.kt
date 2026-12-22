package app.travelcompanion.guide

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.travelcompanion.R

/** The city, its categories and the tools. Only tools that exist are listed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: HomeState,
    onCity: (String) -> Unit,
    onCategory: (String) -> Unit,
    onKeyNumbers: () -> Unit,
    onCurrency: () -> Unit,
    onPhrases: () -> Unit,
    onAbout: () -> Unit,
) {
    Scaffold(
        topBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                if (state is HomeState.Guide) {
                    CityName(state, onCity)
                } else {
                    ScreenTitle(stringResource(R.string.app_name))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state is HomeState.Guide) {
                        TextButton(onClick = onKeyNumbers) { Text(stringResource(R.string.key_numbers)) }
                    }
                    TextButton(onClick = onAbout) { Text(stringResource(R.string.about)) }
                }
            }
        },
    ) { insets ->
        // One column once the text is large, so category names keep their width.
        val cell = 150.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(cell),
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = insets.calculateTopPadding() + 8.dp,
                    bottom = insets.calculateBottomPadding() + 16.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state) {
                HomeState.Loading -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { Loading(Modifier.heightIn(min = 200.dp)) }
                }

                is HomeState.Guide -> {
                    items(state.categories, key = { it.id }) { category ->
                        CategoryCard(category, photoModel(state.city.id, category.image)) { onCategory(category.id) }
                    }
                }

                is HomeState.Broken -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { Unavailable() }
                    items(state.others, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { other ->
                        ToolRow(other.name) { onCity(other.id) }
                    }
                }
            }
            item(key = "tool:currency", span = { GridItemSpan(maxLineSpan) }) {
                ToolRow(stringResource(R.string.tool_currency), onCurrency)
            }
            item(key = "tool:phrases", span = { GridItemSpan(maxLineSpan) }) {
                ToolRow(stringResource(R.string.tool_phrases), onPhrases)
            }
        }
    }
}

@Composable
private fun CityName(
    state: HomeState.Guide,
    onCity: (String) -> Unit,
) {
    if (state.choices.isEmpty()) {
        ScreenTitle(state.city.name)
        return
    }
    var open by remember { mutableStateOf(false) }
    Box {
        ScreenTitle(
            title = stringResource(R.string.city_picker, state.city.name),
            modifier =
                Modifier
                    .clickable(onClickLabel = stringResource(R.string.city_change), role = Role.Button) { open = true }
                    .heightIn(min = 48.dp)
                    .padding(vertical = 10.dp),
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            state.choices.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(choice.name) },
                    onClick = {
                        open = false
                        onCity(choice.id)
                    },
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    photo: String?,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Photo(photo, Modifier.fillMaxWidth().aspectRatio(16f / 10f))
        Text(category.name, Modifier.padding(12.dp), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ToolRow(
    name: String,
    onClick: () -> Unit,
) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Text(name, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
    }
}
