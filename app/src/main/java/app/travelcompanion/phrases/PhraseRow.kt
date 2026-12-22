package app.travelcompanion.phrases

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import app.travelcompanion.R
import app.travelcompanion.design.englishThenVietnamese
import app.travelcompanion.design.vietnamese

/**
 * One phrase in a segmented group; a tap shows it full screen. A screen reader hears
 * the English first, then the Vietnamese. [note] says where a generated phrase came from.
 */
@Composable
fun PhraseRow(
    phrase: Phrase,
    index: Int,
    count: Int,
    onShow: (Phrase) -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
) {
    val label = stringResource(R.string.show_full_screen)
    val say = stringResource(R.string.phrases_say, phrase.sayItLike)
    val spoken = englishThenVietnamese(phrase.english, phrase.vietnamese)
    SegmentedListItem(
        onClick = { onShow(phrase) },
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier =
            modifier.semantics {
                text = spoken
                onClick(label) {
                    onShow(phrase)
                    true
                }
            },
        content = {
            Column(Modifier.clearAndSetSemantics {}) {
                Text(vietnamese(phrase.vietnamese), style = MaterialTheme.typography.headlineSmallEmphasized)
                Text(say, style = MaterialTheme.typography.bodyMedium)
                Text(phrase.english, style = MaterialTheme.typography.bodyLarge)
                note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        },
    )
}
