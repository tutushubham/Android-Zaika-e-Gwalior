package app.travelcompanion.currency

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.guide.AppScreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurrencyScreen(
    state: CurrencyState,
    onBack: () -> Unit,
    onAmount: (String) -> Unit,
    onSwap: () -> Unit,
    onChoose: (String) -> Unit,
    onRetry: () -> Unit,
    onAttribution: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    var choosing by rememberSaveable { mutableStateOf(false) }
    AppScreen(stringResource(R.string.tool_currency), onBack, snackbar) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = state.amount,
                onValueChange = onAmount,
                label = { Text(stringResource(R.string.currency_amount, state.from)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                val chooser: @Composable () -> Unit = {
                    val label = stringResource(R.string.currency_choose)
                    OutlinedButton(
                        onClick = { choosing = true },
                        enabled = state.options.isNotEmpty(),
                        modifier =
                            Modifier.semantics {
                                if (state.options.isNotEmpty()) {
                                    onClick(label) {
                                        choosing = true
                                        true
                                    }
                                }
                            },
                    ) { Text(stringResource(R.string.currency_choice, state.second)) }
                }
                if (state.swapped) chooser() else Text(state.base, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.currency_to), style = MaterialTheme.typography.titleMedium)
                if (state.swapped) Text(state.base, style = MaterialTheme.typography.titleMedium) else chooser()
                TextButton(onClick = onSwap) { Text(stringResource(R.string.currency_swap)) }
            }
            Rate(state, onRetry)
            TextButton(onClick = onAttribution) { Text(stringResource(R.string.currency_attribution)) }
        }
    }
    if (choosing) {
        CurrencyPicker(
            options = state.options,
            onDismiss = { choosing = false },
            onChoose = {
                choosing = false
                onChoose(it)
            },
        )
    }
}

/** The result with the day of its rate, read as one and announced when it changes. */
@Composable
private fun Rate(
    state: CurrencyState,
    onRetry: () -> Unit,
) {
    val date = state.rateDate
    if (date != null) {
        Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
            state.result?.let {
                Text(stringResource(R.string.currency_result, it, state.to), style = MaterialTheme.typography.displaySmall)
            }
            val line = if (state.offline) R.string.currency_offline else R.string.currency_rate_of
            Text(stringResource(line, date))
        }
    } else if (state.offline) {
        Text(stringResource(R.string.currency_no_rate), style = MaterialTheme.typography.bodyLarge)
    } else if (state.refreshing) {
        val label = stringResource(R.string.loading)
        CircularProgressIndicator(Modifier.semantics { contentDescription = label })
        Text(label)
    }
    if (state.offline) {
        Button(onClick = onRetry, enabled = !state.refreshing) { Text(stringResource(R.string.currency_retry)) }
    }
}

@Composable
private fun CurrencyPicker(
    options: List<CurrencyOption>,
    onDismiss: () -> Unit,
    onChoose: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.currency_pick_title)) },
        text = {
            LazyColumn {
                items(options, key = { it.code }) { option ->
                    Text(
                        "${option.code}  ${option.name}",
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onChoose(option.code) }
                            .heightIn(min = 48.dp)
                            .padding(vertical = 12.dp),
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
