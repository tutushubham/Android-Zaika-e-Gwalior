package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.travelcompanion.R

private enum class ShotFilter(
    val label: Int,
) {
    All(R.string.filter_all),
    ToDo(R.string.filter_to_do),
    Done(R.string.filter_done),
}

/** The city's shots as cards to tick off. [done] holds tick keys. */
@Composable
fun ShootScreen(
    city: City,
    done: Set<String>,
    onStamp: (String, Boolean) -> Unit,
    onOpenPlace: (String) -> Unit,
    onOpenSource: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    var filter by rememberSaveable { mutableStateOf(ShotFilter.All) }
    var open by rememberSaveable { mutableStateOf<String?>(null) }

    fun isDone(shot: Shot) = tickKey(city.id, shot.id) in done
    val shown =
        city.shots.filter {
            when (filter) {
                ShotFilter.All -> true
                ShotFilter.ToDo -> !isDone(it)
                ShotFilter.Done -> isDone(it)
            }
        }
    val names = remember(city) { city.places.associate { it.id to it.name } }
    AppScreen(
        stringResource(R.string.capture_in, city.name),
        onBack,
        snackbar,
        subtitle = stringResource(R.string.captured_of, city.shots.count(::isDone), city.shots.size),
    ) { insets ->
        val columns = if (LocalDensity.current.fontScale >= 1.3f) 1 else 2
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
            contentPadding = listPadding(insets, top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalItemSpacing = 12.dp,
        ) {
            item(key = "filters", span = StaggeredGridItemSpan.FullLine) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShotFilter.entries.forEach {
                        FilterChip(
                            selected = filter == it,
                            onClick = { filter = it },
                            label = { Text(stringResource(it.label)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
            if (shown.isEmpty()) {
                item(key = "empty", span = StaggeredGridItemSpan.FullLine) {
                    val message = if (filter == ShotFilter.ToDo) R.string.all_captured else R.string.none_captured
                    Text(stringResource(message), style = MaterialTheme.typography.bodyLarge)
                }
            }
            items(shown, key = { it.id }) { shot ->
                ShotCard(shot, names[shot.place].orEmpty(), isDone(shot), onClick = { open = shot.id })
            }
        }
    }
    city.shots.find { it.id == open }?.let { shot ->
        ShotSheet(
            shot = shot,
            done = isDone(shot),
            onStamp = { onStamp(tickKey(city.id, shot.id), it) },
            onOpenSource = onOpenSource,
            onDismiss = { open = null },
            onOpenPlace =
                shot.place?.let { place ->
                    {
                        open = null
                        onOpenPlace(place)
                    }
                },
        )
    }
}
