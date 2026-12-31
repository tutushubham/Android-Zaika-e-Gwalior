package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import app.travelcompanion.AppTheme
import app.travelcompanion.R
import app.travelcompanion.design.CityTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** What Today can ask of the app around it. */
class TodayActions(
    val onStamp: (String, Boolean) -> Unit,
    val onPlace: (cityId: String, placeId: String) -> Unit,
    val onSection: (cityId: String, section: Section) -> Unit,
    val onOpenSource: (String) -> Unit,
    val onAllPlaces: () -> Unit,
    val onChecklists: () -> Unit,
)

/** One day of the plan. It opens on [today]; any other day can be looked at. */
@Composable
fun TodayScreen(
    plan: Plan,
    cities: List<City>,
    today: LocalDate,
    done: Set<String>,
    actions: TodayActions,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    val time = plan.timeOn(today)
    // Only a tap is saved: until then the screen follows the calendar, also after being restored.
    var picked by rememberSaveable { mutableStateOf<Int?>(null) }
    val index = (picked ?: (time as? TripTime.During)?.day ?: 0).coerceIn(plan.days.indices)
    val day = remember(plan, index, cities) { plan.today(index, cities) }
    var openShot by rememberSaveable { mutableStateOf<String?>(null) }
    val locale = LocalConfiguration.current.locales[0]
    val date = day.date.format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
    val where = day.cities.joinToString { it.name }

    AppTheme(CityTheme.of(day.cities.firstOrNull()?.theme)) {
        AppScreen(
            // Once the trip is over there is no day to head the screen with.
            if (time == TripTime.After) stringResource(R.string.trip_done) else stringResource(R.string.day_number, index + 1),
            actions.onAllPlaces,
            snackbar,
            subtitle = if (time == TripTime.After) null else "$date · $where",
            actions = {
                IconButton(onClick = actions.onChecklists) {
                    Icon(painterResource(R.drawable.ic_checklist), contentDescription = stringResource(R.string.checklists))
                }
            },
        ) { insets ->
            LazyColumn(
                Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
                contentPadding = listPadding(insets, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "when") { When(time, plan, done, actions.onAllPlaces) }
                if (time != TripTime.After) {
                    item(key = "strip") { DayStrip(plan.days.size, index, (time as? TripTime.During)?.day) { picked = it } }
                    if (day.stops.isNotEmpty()) item(key = "stops") { Stops(day.stops, done, actions) }
                    val first = day.cities.firstOrNull()?.id
                    if (day.pack.isNotEmpty()) item(key = "pack") { Block(R.string.wear_and_pack) { Lines(day.pack) } }
                    if (day.meals.isNotBlank() || day.dishes.isNotEmpty()) {
                        item(key = "eat") {
                            Block(R.string.eat_today) {
                                if (day.meals.isNotBlank()) Text(day.meals)
                                Lines(day.dishes.map { "${it.name} · ${it.price}" })
                                if (first != null && day.dishes.isNotEmpty()) SeeAll { actions.onSection(first, Section.Eat) }
                            }
                        }
                    }
                    if (day.shots.isNotEmpty()) {
                        item(key = "capture") { Capture(day.shots, done, first, actions) { openShot = it } }
                    }
                    if (day.warnings.isNotEmpty()) {
                        item(key = "watch") {
                            Block(R.string.watch_out) {
                                Lines(day.warnings.map { it.text })
                                if (first != null) SeeAll { actions.onSection(first, Section.Know) }
                            }
                        }
                    }
                }
            }
        }
        day.shots.find { tickKey(it.cityId, it.shot.id) == openShot }?.let { found ->
            val key = tickKey(found.cityId, found.shot.id)
            ShotSheet(
                shot = found.shot,
                done = key in done,
                onStamp = { actions.onStamp(key, it) },
                onOpenSource = actions.onOpenSource,
                onDismiss = { openShot = null },
                onOpenPlace =
                    found.shot.place?.let { place ->
                        {
                            openShot = null
                            actions.onPlace(found.cityId, place)
                        }
                    },
            )
        }
    }
}

/** How long to go, or that the trip is over. Nothing during it: the day says enough. */
@Composable
private fun When(
    time: TripTime,
    plan: Plan,
    done: Set<String>,
    onAllPlaces: () -> Unit,
) {
    when (time) {
        is TripTime.Before -> {
            Text(
                pluralStringResource(R.plurals.days_to_go, time.daysToGo, time.daysToGo),
                style = MaterialTheme.typography.headlineMediumEmphasized,
            )
        }

        TripTime.After -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val captured = done.count { !it.startsWith("stop/") }
                Text(pluralStringResource(R.plurals.shots_captured, captured, captured))
                TextButton(onClick = onAllPlaces) { Text(stringResource(R.string.all_places)) }
            }
        }

        is TripTime.During -> {}
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayStrip(
    count: Int,
    chosen: Int,
    today: Int?,
    onChoose: (Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(count) { day ->
            val spoken =
                stringResource(if (day == today) R.string.day_today else R.string.day_number, day + 1)
            ToggleButton(
                checked = day == chosen,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onChoose(day)
                },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = spoken },
            ) { Text(if (day == today) "• ${day + 1}" else "${day + 1}") }
        }
    }
}

@Composable
private fun Stops(
    stops: List<StopItem>,
    done: Set<String>,
    actions: TodayActions,
) {
    val haptics = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        stops.forEachIndexed { index, stop ->
            val ticked = stop.key in done
            val stamp = {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                actions.onStamp(stop.key, !ticked)
            }
            val spoken = stringResource(R.string.stop_spoken, index + 1, stops.size, stop.title)
            SegmentedListItem(
                onClick = {
                    if (stop.cityId != null && stop.placeId != null) actions.onPlace(stop.cityId, stop.placeId) else stamp()
                },
                shapes = ListItemDefaults.segmentedShapes(index, stops.size),
                colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                trailingContent = {
                    Checkbox(
                        checked = ticked,
                        onCheckedChange = { stamp() },
                        modifier = Modifier.semantics { contentDescription = spoken },
                    )
                },
                content = {
                    Text(
                        stop.title,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        textDecoration = if (ticked) TextDecoration.LineThrough else null,
                    )
                },
            )
        }
    }
}

@Composable
private fun Capture(
    shots: List<CityShot>,
    done: Set<String>,
    cityId: String?,
    actions: TodayActions,
    onOpen: (String) -> Unit,
) {
    val captured = shots.count { tickKey(it.cityId, it.shot.id) in done }
    Block(R.string.capture_today) {
        Text(stringResource(R.string.captured_of, captured, shots.size))
        LinearWavyProgressIndicator(progress = { captured.toFloat() / shots.size }, modifier = Modifier.fillMaxWidth())
        shots.filter { tickKey(it.cityId, it.shot.id) !in done }.take(3).forEach {
            ShotCard(it.shot, it.placeName, done = false, onClick = { onOpen(tickKey(it.cityId, it.shot.id)) })
        }
        if (cityId != null) SeeAll { actions.onSection(cityId, Section.Shoot) }
    }
}

@Composable
private fun Block(
    title: Int,
    content: @Composable () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}

@Composable
private fun Lines(lines: List<String>) {
    lines.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
}

@Composable
private fun SeeAll(onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.see_all)) }
}
