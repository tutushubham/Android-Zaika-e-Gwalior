package app.travelcompanion.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.VerbatimTtsAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import app.travelcompanion.R

/** One large card per number, emergencies first. A tap opens the dialler; the app never calls. */
@Composable
fun KeyNumbersScreen(
    numbers: List<KeyNumber>,
    onDial: (String) -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    AppScreen(stringResource(R.string.key_numbers), onBack, snackbar) { insets ->
        LazyColumn(
            Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
            contentPadding =
                PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = insets.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(numbers.sortedByDescending { it.isEmergency() }) { entry -> NumberCard(entry, onDial) }
        }
    }
}

@Composable
private fun NumberCard(
    entry: KeyNumber,
    onDial: (String) -> Unit,
) {
    val label = stringResource(R.string.open_dialler)
    val colors =
        if (entry.isEmergency()) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
        } else {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        }
    Card(
        onClick = { onDial(entry.number) },
        colors = colors,
        modifier =
            Modifier.fillMaxWidth().semantics {
                role = Role.Button
                onClick(label) {
                    onDial(entry.number)
                    true
                }
            },
    ) {
        Row(
            Modifier.heightIn(min = 88.dp).padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(entry.name, style = MaterialTheme.typography.titleMediumEmphasized)
                Text(digitByDigit(entry.number), style = MaterialTheme.typography.displaySmall)
            }
            Icon(painterResource(R.drawable.ic_phone), contentDescription = null)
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
