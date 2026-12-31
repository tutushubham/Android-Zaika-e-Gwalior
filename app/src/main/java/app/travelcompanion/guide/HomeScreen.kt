package app.travelcompanion.guide

import android.widget.Toast
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.dp
import app.travelcompanion.AppTheme
import app.travelcompanion.R
import app.travelcompanion.design.CityTheme
import app.travelcompanion.design.TileArt
import app.travelcompanion.design.categoryKey
import app.travelcompanion.design.englishThenVietnamese
import app.travelcompanion.design.grows
import app.travelcompanion.design.vietnamese

/** At this font scale the tiles take one column each. */
private const val ONE_COLUMN_FONT_SCALE = 1.3f

/** At this font scale the toolbar shows icons only. */
private const val ICONS_ONLY_FONT_SCALE = 1.5f

/** The city, its categories and the tools. Only tools that exist are listed. */
@Composable
fun HomeScreen(
    state: HomeState,
    onCity: (String) -> Unit,
    onCategory: (String) -> Unit,
    onKeyNumbers: () -> Unit,
    onCurrency: () -> Unit,
    onPhrases: () -> Unit,
    onAbout: () -> Unit,
    onSection: (Section) -> Unit = {},
    onToday: (() -> Unit)? = null,
    onChecklists: () -> Unit = {},
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    val theme = CityTheme.of((state as? HomeState.Guide)?.city?.theme)
    AppTheme(theme) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                Tools(
                    onKeyNumbers = onKeyNumbers.takeIf { state is HomeState.Guide },
                    onCurrency = onCurrency,
                    onPhrases = onPhrases,
                )
            },
        ) { insets ->
            val direction = LocalLayoutDirection.current
            val columns = if (LocalDensity.current.fontScale >= ONE_COLUMN_FONT_SCALE) 1 else 2
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start = insets.calculateStartPadding(direction) + 16.dp,
                        end = insets.calculateEndPadding(direction) + 16.dp,
                        top = insets.calculateTopPadding() + 8.dp,
                        bottom = insets.calculateBottomPadding() + 8.dp,
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "header", span = { GridItemSpan(maxLineSpan) }) { Header(state, onCity, onAbout) }
                when (state) {
                    HomeState.Loading -> {
                        item(span = { GridItemSpan(maxLineSpan) }) { Loading(Modifier.heightIn(min = 240.dp)) }
                    }

                    is HomeState.Guide -> {
                        item(key = "sections", span = { GridItemSpan(maxLineSpan) }) {
                            Sections(state.city.sections(), onSection, onToday, onChecklists)
                        }
                        itemsIndexed(
                            state.categories,
                            key = { _, category -> "${state.city.id}/${category.id}" },
                            span = { index, _ -> GridItemSpan(if (index == 0) maxLineSpan else 1) },
                        ) { _, category ->
                            CategoryTile(
                                cityId = state.city.id,
                                category = category,
                                photo = photoModel(state.city.id, category.image),
                                modifier = Modifier.animateItem(),
                            ) { onCategory(category.id) }
                        }
                    }

                    is HomeState.Broken -> {
                        item(span = { GridItemSpan(maxLineSpan) }) { BrokenPanel(state.others, onCity) }
                        // The checklists are about the trip, so a broken city does not take them away.
                        item(span = { GridItemSpan(maxLineSpan) }) { Sections(emptyList(), onSection, onToday, onChecklists) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Header(
    state: HomeState,
    onCity: (String) -> Unit,
    onAbout: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = (state as? HomeState.Guide)?.city?.name ?: stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmallEmphasized,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            TextButton(onClick = onAbout) { Text(stringResource(R.string.about)) }
        }
        if (state is HomeState.Guide && state.choices.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.choices.forEach { choice ->
                    val current = choice.id == state.city.id
                    ToggleButton(
                        checked = current,
                        onCheckedChange = {
                            if (!current) {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onCity(choice.id)
                            }
                        },
                        modifier =
                            Modifier.heightIn(min = 48.dp).semantics {
                                role = Role.RadioButton
                                selected = current
                            },
                    ) { Text(choice.name) }
                }
            }
        }
    }
}

/** The city's content, one button each; they wrap when the text is large. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Sections(
    sections: List<Section>,
    onSection: (Section) -> Unit,
    onToday: (() -> Unit)?,
    onChecklists: () -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        onToday?.let {
            Button(onClick = it, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.today)) }
        }
        sections.forEach { section ->
            val label =
                when (section) {
                    Section.Eat -> R.string.eat
                    Section.Shoot -> R.string.shoot
                    Section.Trending -> R.string.trending
                    Section.Know -> R.string.know
                }
            FilledTonalButton(
                onClick = { onSection(section) },
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(label), style = MaterialTheme.typography.labelLargeEmphasized)
            }
        }
        OutlinedButton(
            onClick = onChecklists,
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.checklists), style = MaterialTheme.typography.labelLargeEmphasized)
        }
    }
}

/** A sign: the category's word in Vietnamese, large, over its English name. */
@Composable
private fun CategoryTile(
    cityId: String,
    category: Category,
    photo: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val id = "$cityId/${category.id}"
    val spoken = englishThenVietnamese(category.name, category.localName)
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        // One target that says the English name first, whatever the order on screen.
        modifier =
            modifier.grows(categoryKey(cityId, category.id)).fillMaxWidth().semantics {
                role = Role.Button
                text = spoken
            },
    ) {
        Column(Modifier.clearAndSetSemantics {}) {
            if (photo != null) Photo(photo, id, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
            Box(Modifier.fillMaxWidth().heightIn(min = if (photo == null) 148.dp else 0.dp)) {
                if (photo == null) TileArt(id)
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    category.localName?.takeIf { it.isNotBlank() }?.let {
                        Text(vietnamese(it), style = MaterialTheme.typography.headlineMediumEmphasized)
                    }
                    Text(category.name, style = MaterialTheme.typography.titleMediumEmphasized)
                }
            }
        }
    }
}

@Composable
private fun BrokenPanel(
    others: List<CityChoice>,
    onCity: (String) -> Unit,
) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(Modifier.fillMaxWidth()) {
            TileArt("broken")
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.city_broken), style = MaterialTheme.typography.titleMediumEmphasized)
                others.forEach { other ->
                    Button(onClick = { onCity(other.id) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(other.name) }
                }
            }
        }
    }
}

/** In thumb reach: the converter and key numbers, with phrases as the main action. */
@Composable
private fun Tools(
    onKeyNumbers: (() -> Unit)?,
    onCurrency: () -> Unit,
    onPhrases: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            floatingActionButton = {
                FloatingToolbarDefaults.VibrantFloatingActionButton(onClick = onPhrases) {
                    Icon(
                        painterResource(R.drawable.ic_phrases),
                        contentDescription = stringResource(R.string.tool_phrases),
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
        ) {
            Tool(R.drawable.ic_rate, stringResource(R.string.tool_currency), onCurrency)
            onKeyNumbers?.let { Tool(R.drawable.ic_phone, stringResource(R.string.key_numbers), it) }
        }
    }
}

@Composable
private fun Tool(
    icon: Int,
    label: String,
    onClick: () -> Unit,
) {
    if (LocalDensity.current.fontScale < ICONS_ONLY_FONT_SCALE) {
        TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(painterResource(icon), contentDescription = null)
            Text(label, Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLargeEmphasized)
        }
    } else {
        // Icon only: a long press names it. Material's tooltip is still experimental.
        val context = LocalContext.current
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .combinedClickable(
                    role = Role.Button,
                    onLongClick = { Toast.makeText(context, label, Toast.LENGTH_SHORT).show() },
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) { Icon(painterResource(icon), contentDescription = label) }
    }
}
