package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.R

/** What people are sharing, each with where it was seen. */
@Composable
fun TrendingScreen(
    cityName: String,
    trends: List<Trend>,
    onOpenSource: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    AppScreen(stringResource(R.string.trending_in, cityName), onBack, snackbar) { insets ->
        LazyColumn(
            Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
            contentPadding = listPadding(insets, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "note") { Text(stringResource(R.string.trending_note), style = MaterialTheme.typography.bodyMedium) }
            items(trends, key = { it.id }) { trend ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            trend.name,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(trend.about, style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.seen_in, trend.seen), style = MaterialTheme.typography.bodyMedium)
                        SourceLine(trend.source, trend.checked, onOpenSource)
                    }
                }
            }
        }
    }
}
