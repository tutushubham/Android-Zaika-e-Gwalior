package app.travelcompanion.guide

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.VerbatimTtsAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import app.travelcompanion.R

/** A tap opens the dialler with the number filled in; the app never calls. */
@Composable
fun KeyNumbersScreen(
    numbers: List<KeyNumber>,
    onDial: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    AppScreen(stringResource(R.string.key_numbers), onBack, snackbar) { insets ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = insets) {
            items(numbers) { entry ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClickLabel = stringResource(R.string.open_dialler), role = Role.Button) {
                            onDial(entry.number)
                        }.heightIn(min = 56.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(entry.name, style = MaterialTheme.typography.titleMedium)
                    Text(digitByDigit(entry.number), style = MaterialTheme.typography.headlineSmall)
                }
            }
        }
    }
}

/** A screen reader says "one one three", not "one hundred and thirteen". */
@OptIn(ExperimentalTextApi::class)
private fun digitByDigit(number: String): AnnotatedString =
    buildAnnotatedString {
        append(number)
        addTtsAnnotation(VerbatimTtsAnnotation(number), 0, number.length)
    }
