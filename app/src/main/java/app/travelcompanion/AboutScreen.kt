package app.travelcompanion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.guide.AppScreen

/** [sources] are the text sources and photo credits of the guides that opened, each once. */
@Composable
fun AboutScreen(
    version: String,
    sources: List<String>,
    onBack: () -> Unit,
) {
    AppScreen(stringResource(R.string.about), onBack) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.about_version, version))
            Section(stringResource(R.string.about_privacy_title))
            Text(stringResource(R.string.about_privacy))
            Section(stringResource(R.string.about_rates_title))
            Text(stringResource(R.string.about_rates))
            Section(stringResource(R.string.about_sources_title))
            sources.forEach { Text(it) }
            Section(stringResource(R.string.about_licences_title))
            Text(stringResource(R.string.about_licences))
        }
    }
}

@Composable
private fun Section(name: String) {
    Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp).semantics { heading() })
}
