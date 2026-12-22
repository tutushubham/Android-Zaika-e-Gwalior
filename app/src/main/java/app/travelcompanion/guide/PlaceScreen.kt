package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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

@Composable
fun PlaceScreen(
    cityId: String,
    place: Place,
    onOpenMaps: () -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    // The place's name is the heading below, so the bar says what kind of screen this is.
    AppScreen(stringResource(R.string.place), onBack, snackbar) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Photo(photoModel(cityId, place.image), Modifier.fillMaxWidth().height(220.dp), description = place.name)
            if (place.image != null) {
                Text(
                    stringResource(R.string.photo_credit, place.imageCredit.orEmpty()),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(place.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            Text(place.about, style = MaterialTheme.typography.bodyLarge)
            if (place.address.isNotBlank()) {
                SelectionContainer { Text(place.address, style = MaterialTheme.typography.bodyMedium) }
            }
            Button(onClick = onOpenMaps) { Text(stringResource(R.string.open_in_maps)) }
            Text(
                stringResource(R.string.source_checked, place.source, place.checked),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
