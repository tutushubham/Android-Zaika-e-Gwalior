package app.travelcompanion.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.design.LoadingPanel
import coil3.compose.AsyncImage

/** A large top bar with the screen name and Back; it collapses as the content scrolls. */
@Composable
fun AppScreen(
    title: String,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    subtitle: String? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(title, Modifier.semantics { heading() }) },
                subtitle = subtitle?.let { { Text(it) } },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.back))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        content = content,
    )
}

/** A photo from the city's folder, or a plain placeholder of the same size. */
@Composable
fun Photo(
    model: String?,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val blank = MaterialTheme.colorScheme.surfaceVariant
    if (model == null) {
        Box(
            modifier.background(blank).then(
                if (description == null) Modifier else Modifier.semantics { contentDescription = description },
            ),
        )
    } else {
        AsyncImage(
            model = model,
            contentDescription = description,
            modifier = modifier,
            placeholder = ColorPainter(blank),
            error = ColorPainter(blank),
            contentScale = ContentScale.Crop,
        )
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
