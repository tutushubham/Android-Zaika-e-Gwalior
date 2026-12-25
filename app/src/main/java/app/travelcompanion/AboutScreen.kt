package app.travelcompanion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.currency.RATES_SITE
import app.travelcompanion.guide.AppScreen
import app.travelcompanion.guide.SourceLink
import app.travelcompanion.guide.listPadding
import app.travelcompanion.guide.sourceSites

/** [sources] are the text sources and photo credits of the guides that opened. */
@Composable
fun AboutScreen(
    version: String,
    sources: List<String>,
    onOpenLink: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    hasPlan: Boolean = false,
    onLoadPlan: () -> Unit = {},
    onRemovePlan: () -> Unit = {},
) {
    AppScreen(stringResource(R.string.about), onBack, snackbar) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = insets.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(listPadding(insets, top = 0.dp)),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            Group { Text(stringResource(R.string.about_version, version)) }
            Section(stringResource(R.string.plan_title))
            Group {
                Text(stringResource(R.string.plan_about))
                TextButton(onClick = onLoadPlan) { Text(stringResource(R.string.plan_load)) }
                if (hasPlan) TextButton(onClick = onRemovePlan) { Text(stringResource(R.string.plan_remove)) }
            }
            Section(stringResource(R.string.about_privacy_title))
            Group { Text(stringResource(R.string.about_privacy)) }
            Section(stringResource(R.string.about_rates_title))
            LinkRow(SourceLink(stringResource(R.string.about_rates), RATES_SITE), 0, 1, null, onOpenLink)
            Section(stringResource(R.string.about_sources_title))
            // Credits that are not web addresses follow the linked sites in one block.
            val (sites, credits) = sourceSites(sources).partition { it.url != null }
            sites.forEachIndexed { index, site -> LinkRow(site, index, sites.size, notice(site.site), onOpenLink) }
            if (credits.isNotEmpty()) Group { credits.forEach { Text(it.site) } }
            Section(stringResource(R.string.about_licences_title))
            Group { Text(stringResource(R.string.about_licences)) }
        }
    }
}

/** The credit each site's licence asks for. */
@Composable
private fun notice(site: String): String? =
    when (site) {
        "OpenStreetMap" -> stringResource(R.string.notice_openstreetmap)
        "Wikipedia", "Wikivoyage" -> stringResource(R.string.notice_wiki)
        "GOV.UK" -> stringResource(R.string.notice_govuk)
        else -> null
    }

@Composable
private fun LinkRow(
    link: SourceLink,
    index: Int,
    count: Int,
    notice: String?,
    onOpenLink: (String) -> Unit,
) {
    val url = link.url ?: return
    val label = stringResource(R.string.opens_in_browser)
    SegmentedListItem(
        onClick = { onOpenLink(url) },
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.semantics { onClick(label, action = null) },
        supportingContent = notice?.let { { Text(it) } },
        content = { Text(link.site, style = MaterialTheme.typography.titleMediumEmphasized) },
    )
}

/** A block of text that is not a link. */
@Composable
private fun Group(content: @Composable () -> Unit) {
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun Section(name: String) {
    Text(
        name,
        style = MaterialTheme.typography.titleMediumEmphasized,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp).semantics { heading() },
    )
}
