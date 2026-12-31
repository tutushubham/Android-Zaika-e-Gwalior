package app.travelcompanion.guide

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.design.LoadingPanel
import app.travelcompanion.design.TileArt
import app.travelcompanion.design.grows
import coil3.compose.AsyncImage

/** Around a list on an [AppScreen]: its rows scroll under the navigation bar and can be scrolled clear of it. */
@Composable
fun listPadding(
    insets: PaddingValues,
    top: Dp = 16.dp,
    extraBottom: Dp = 0.dp,
): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = insets.calculateStartPadding(direction) + 16.dp,
        top = top,
        end = insets.calculateEndPadding(direction) + 16.dp,
        bottom = insets.calculateBottomPadding() + 16.dp + extraBottom,
    )
}

/** A large top bar with the screen name and Back; it collapses as the content scrolls. */
@Composable
fun AppScreen(
    title: String,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    subtitle: String? = null,
    bottomBar: @Composable () -> Unit = {},
    headerKey: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    floatingButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                modifier = Modifier.grows(headerKey),
                title = { Text(title, Modifier.semantics { heading() }) },
                subtitle = subtitle?.let { { Text(it) } },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.back))
                    }
                },
                actions = actions,
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = bottomBar,
        floatingActionButton = floatingButton,
        snackbarHost = { SnackbarHost(snackbar) },
        content = content,
    )
}

/** A photo from the city's folder; the tile art of [id] where there is none or it cannot be read. */
@Composable
fun Photo(
    model: String?,
    id: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Box(modifier) {
        TileArt(id)
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = description,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
fun Loading(modifier: Modifier = Modifier) {
    LoadingPanel(stringResource(R.string.loading), modifier)
}

/** For a city or a place that cannot be read. */
@Composable
fun Unavailable(modifier: Modifier = Modifier) {
    Text(stringResource(R.string.city_broken), modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
}
