package app.travelcompanion.currency

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.travelcompanion.R

/** The content of the currency sheet: a search field over the currencies, the chosen one marked. */
@Composable
fun CurrencyPicker(
    options: List<CurrencyOption>,
    chosen: String,
    onClose: () -> Unit,
    onChoose: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val found = searchCurrencies(options, query)
    Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) {
            Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.close))
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.currency_search)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        )
        if (found.isEmpty()) {
            Text(stringResource(R.string.currency_search_none), Modifier.padding(vertical = 16.dp))
        }
        LazyColumn {
            items(found, key = { it.code }) { option ->
                val selected = option.code == chosen
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = selected, role = Role.RadioButton) { onChoose(option.code) }
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(option.code, style = MaterialTheme.typography.titleMediumEmphasized)
                        Text(option.name)
                    }
                }
            }
        }
    }
}

/**
 * A sheet from the bottom on a dimmed screen; Back and a tap above it dismiss. Material's own sheet
 * is still experimental. The dialog's window keeps it above the keyboard.
 */
@Composable
fun BottomSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize()) {
            // Not a screen reader target: the sheet has a Close button.
            Box(Modifier.fillMaxWidth().weight(1f).pointerInput(onDismiss) { detectTapGestures { onDismiss() } })
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().weight(9f),
            ) { content() }
        }
    }
}
