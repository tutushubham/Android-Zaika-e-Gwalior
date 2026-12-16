package app.travelcompanion.phrases

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * "What do I say?": type a situation, get one Vietnamese phrase. Gemini Nano
 * answers on the phone when it is there; the built-in phrasebook answers
 * everywhere else. The card always says which of the two answered.
 */
@Composable
fun PhraseHelperCard(modifier: Modifier = Modifier) {
    val onDevice = remember { OnDevicePhrases(Generation.getClient()) }
    DisposableEffect(onDevice) { onDispose { onDevice.close() } }

    var modelState by remember { mutableStateOf(ModelState.Checking) }
    var situation by rememberSaveable { mutableStateOf("") }
    var answer by remember { mutableStateOf<PhraseAnswer?>(null) }
    var noMatch by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(onDevice) {
        modelState = safely(ModelState.Unavailable) { onDevice.state() }
        if (modelState == ModelState.Ready) {
            safely(Unit) { onDevice.warmup() }
        } else if (modelState == ModelState.Downloading) {
            modelState = safely(ModelState.Unavailable) { onDevice.downloadAndWarm() }
        }
    }

    val helper =
        remember(modelState) {
            PhraseHelper(if (modelState == ModelState.Ready) onDevice::suggest else null)
        }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.phrases_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(modelState.labelRes()), style = MaterialTheme.typography.bodySmall)
            if (modelState == ModelState.NeedsDownload) {
                Button(onClick = {
                    modelState = ModelState.Downloading
                    scope.launch {
                        modelState = safely(ModelState.Unavailable) { onDevice.downloadAndWarm() }
                    }
                }) { Text(stringResource(R.string.phrases_download)) }
            }
            OutlinedTextField(
                value = situation,
                onValueChange = { situation = it.take(OnDevicePhrases.MAX_SITUATION_CHARS) },
                label = { Text(stringResource(R.string.phrases_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                enabled = situation.isNotBlank() && !busy,
                onClick = {
                    busy = true
                    scope.launch {
                        answer = helper.answer(situation)
                        noMatch = answer == null
                        busy = false
                    }
                },
            ) { Text(stringResource(if (busy) R.string.phrases_thinking else R.string.phrases_ask)) }
            answer?.let { PhraseView(it) }
            if (noMatch) Text(stringResource(R.string.phrases_no_match), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PhraseView(answer: PhraseAnswer) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(answer.phrase.vietnamese, style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.phrases_say, answer.phrase.sayItLike), style = MaterialTheme.typography.bodyMedium)
        Text(answer.phrase.english, style = MaterialTheme.typography.bodyMedium)
        Text(
            stringResource(
                if (answer.source == PhraseSource.OnDevice) R.string.phrases_from_model else R.string.phrases_from_book,
            ),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

private fun ModelState.labelRes(): Int =
    when (this) {
        ModelState.Checking -> R.string.phrases_state_checking
        ModelState.Ready -> R.string.phrases_state_ready
        ModelState.NeedsDownload -> R.string.phrases_state_download
        ModelState.Downloading -> R.string.phrases_state_downloading
        ModelState.Unavailable -> R.string.phrases_state_unavailable
    }

/** Model setup can fail right after a phone is set up or AICore resets; the phrasebook still works then. */
private suspend fun <T> safely(
    fallback: T,
    block: suspend () -> T,
): T =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        fallback
    }
