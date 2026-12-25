package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.design.grows
import app.travelcompanion.design.placeKey

/** One place. The main actions stay at the bottom, in thumb reach. */
@Composable
fun PlaceScreen(
    cityId: String,
    place: Place,
    onOpenMaps: () -> Unit,
    onShowDriver: (String) -> Unit,
    onOpenSource: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    tips: List<Tip> = emptyList(),
    shots: List<Shot> = emptyList(),
    done: Set<String> = emptySet(),
    onStampShot: (String, Boolean) -> Unit = { _, _ -> },
) {
    var openShot by rememberSaveable { mutableStateOf<String?>(null) }
    // The place's name is the heading below, so the bar says what kind of screen this is.
    AppScreen(
        stringResource(R.string.place),
        onBack,
        snackbar,
        bottomBar = { Actions(place.forDriver(), onOpenMaps, onShowDriver) },
    ) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Header(cityId, place)
            Text(
                place.name,
                style = MaterialTheme.typography.headlineMediumEmphasized,
                modifier = Modifier.semantics { heading() },
            )
            Text(place.about, style = MaterialTheme.typography.bodyLarge)
            if (place.address.isNotBlank()) {
                Card(Modifier.fillMaxWidth()) {
                    SelectionContainer {
                        Text(place.address, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            SourceLine(place.source, place.checked, onOpenSource)
            if (tips.isNotEmpty()) {
                Heading(R.string.good_to_know)
                tips.forEach { tip ->
                    Text(tip.text, style = MaterialTheme.typography.bodyLarge)
                    SourceLine(tip.source, tip.checked, onOpenSource)
                }
            }
            if (shots.isNotEmpty()) {
                Heading(R.string.capture_here)
                shots.forEach { shot ->
                    ShotCard(shot, placeName = "", done = tickKey(cityId, shot.id) in done, onClick = { openShot = shot.id })
                }
            }
        }
    }
    shots.find { it.id == openShot }?.let { shot ->
        ShotSheet(
            shot = shot,
            done = tickKey(cityId, shot.id) in done,
            onStamp = { onStampShot(tickKey(cityId, shot.id), it) },
            onOpenSource = onOpenSource,
            onDismiss = { openShot = null },
        )
    }
}

@Composable
private fun Heading(text: Int) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.headlineSmallEmphasized,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
    )
}

@Composable
private fun Header(
    cityId: String,
    place: Place,
) {
    val height = if (place.image == null) 160.dp else 220.dp
    Photo(
        photoModel(cityId, place.image),
        place.id,
        Modifier
            .grows(placeKey(cityId, place.id))
            .fillMaxWidth()
            .height(height)
            .clip(MaterialTheme.shapes.large),
        description = place.name,
    )
    if (place.image != null) {
        Text(
            stringResource(R.string.photo_credit, place.imageCredit.orEmpty()),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** Stacked on a narrow screen, side by side on a wide one. */
@Composable
private fun Actions(
    forDriver: String?,
    onOpenMaps: () -> Unit,
    onShowDriver: (String) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        FlowRow(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val button = Modifier.weight(1f).widthIn(min = 240.dp).heightIn(min = 48.dp)
            if (forDriver != null) {
                FilledTonalButton(onClick = { onShowDriver(forDriver) }, modifier = button) {
                    Text(stringResource(R.string.show_to_driver))
                }
            }
            Button(onClick = onOpenMaps, modifier = button) { Text(stringResource(R.string.open_in_maps)) }
        }
    }
}
