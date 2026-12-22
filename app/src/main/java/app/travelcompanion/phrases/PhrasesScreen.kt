package app.travelcompanion.phrases

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.guide.AppScreen

/**
 * The whole phrasebook, browsable with no typing and no network, then the helper for anything else.
 * A search with no match says so and keeps every group on screen.
 */
@Composable
fun PhrasesScreen(
    onBack: () -> Unit,
    onShow: (Phrase) -> Unit,
    initialQuery: String = "",
    helper: @Composable () -> Unit = rememberPhraseHelperCard(onShow),
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    val found = Phrasebook.search(query)
    AppScreen(stringResource(R.string.tool_phrases), onBack) { insets ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(insets)
                    .consumeWindowInsets(insets)
                    .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            item(key = "search") { Search(query) { query = it } }
            if (found.isEmpty()) {
                item(key = "no-match") {
                    Text(
                        stringResource(R.string.phrases_no_match),
                        Modifier.padding(top = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            found.ifEmpty { Phrasebook.search("") }.forEach { (group, phrases) ->
                item(key = group.name) {
                    Text(
                        stringResource(group.labelRes()),
                        Modifier.padding(top = 16.dp, bottom = 8.dp).semantics { heading() },
                        style = MaterialTheme.typography.titleMediumEmphasized,
                    )
                }
                phrases.forEachIndexed { index, phrase ->
                    item(key = phrase.vietnamese) { PhraseRow(phrase, index, phrases.size, onShow) }
                }
            }
            item(key = "helper") {
                androidx.compose.foundation.layout
                    .Box(Modifier.padding(top = 24.dp)) { helper() }
            }
        }
    }
}

@Composable
private fun Search(
    query: String,
    onQuery: (String) -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        label = { Text(stringResource(R.string.phrases_search)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon =
            if (query.isEmpty()) {
                null
            } else {
                {
                    IconButton(onClick = { onQuery("") }) {
                        Icon(
                            painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.phrases_search_clear),
                        )
                    }
                }
            },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun PhraseGroup.labelRes(): Int =
    when (this) {
        PhraseGroup.Greetings -> R.string.phrases_group_greetings
        PhraseGroup.Food -> R.string.phrases_group_food
        PhraseGroup.Shopping -> R.string.phrases_group_shopping
        PhraseGroup.GettingAround -> R.string.phrases_group_getting_around
        PhraseGroup.Help -> R.string.phrases_group_help
    }
