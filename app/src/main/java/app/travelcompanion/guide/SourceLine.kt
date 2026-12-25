package app.travelcompanion.guide

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.R

/** Where a fact came from, as a link when it is one, and when it was checked. */
@Composable
fun SourceLine(
    source: String,
    checked: String,
    onOpenSource: (String) -> Unit,
) {
    val link = sourceLink(source)
    val text = stringResource(R.string.source_named, link.site)
    Column {
        if (link.url == null) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
        } else {
            val spoken = stringResource(R.string.source_link_spoken, link.site)
            TextButton(
                onClick = { onOpenSource(link.url) },
                // Lined up with the text above and below it.
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = spoken },
            ) {
                Text(text)
            }
        }
        Text(
            stringResource(R.string.checked_on, checkedDate(checked, LocalConfiguration.current.locales[0])),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
