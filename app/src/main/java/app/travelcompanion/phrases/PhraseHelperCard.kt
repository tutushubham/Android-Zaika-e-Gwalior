package app.travelcompanion.phrases

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearWavyProgressIndicator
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
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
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
 *
 * Call this above the lazy list and place the returned card inside it, so scrolling the card away
 * does not close the model, cancel a download or drop an answer.
 */
@Composable
fun rememberPhraseHelperCard(onShow: (Phrase) -> Unit): @Composable () -> Unit {
    val onDevice = remember { OnDevicePhrases(Generation.getClient()) }
    DisposableEffect(onDevice) { onDispose { onDevice.close() } }

    var modelState by remember { mutableStateOf(ModelState.Checking) }
    var situation by rememberSaveable { mutableStateOf("") }
    // Saved, so the answer is still there after its show card closes.
    var answer by rememberSaveable(stateSaver = answerSaver) { mutableStateOf<PhraseAnswer?>(null) }
    var noMatch by rememberSaveable { mutableStateOf(false) }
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

    return {
        PhraseHelperContent(
            modelState = modelState,
            situation = situation,
            busy = busy,
            answer = answer,
            noMatch = noMatch,
            onSituation = { situation = it.take(OnDevicePhrases.MAX_SITUATION_CHARS) },
            onDownload = {
                modelState = ModelState.Downloading
                scope.launch {
                    modelState = safely(ModelState.Unavailable) { onDevice.downloadAndWarm() }
                }
            },
            onAsk = {
                busy = true
                scope.launch {
                    answer = helper.answer(situation)
                    noMatch = answer == null
                    busy = false
                }
            },
            onShow = onShow,
        )
    }
}

private val answerSaver =
    listSaver<PhraseAnswer?, String>(
        save = { saved ->
            saved?.let { listOf(it.source.name, it.phrase.vietnamese, it.phrase.sayItLike, it.phrase.english) }.orEmpty()
        },
        restore = { PhraseAnswer(Phrase(it[1], it[2], it[3]), PhraseSource.valueOf(it[0])) },
    )

@Composable
fun PhraseHelperContent(
    modelState: ModelState,
    situation: String,
    busy: Boolean,
    answer: PhraseAnswer?,
    noMatch: Boolean,
    onSituation: (String) -> Unit,
    onDownload: () -> Unit,
    onAsk: () -> Unit,
    onShow: (Phrase) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.phrases_title),
                style = MaterialTheme.typography.titleLargeEmphasized,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(modelState.labelRes()), style = MaterialTheme.typography.bodySmall)
            if (modelState == ModelState.Downloading) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            if (modelState == ModelState.NeedsDownload) {
                Button(onClick = onDownload) { Text(stringResource(R.string.phrases_download)) }
            }
            OutlinedTextField(
                value = situation,
                onValueChange = onSituation,
                label = { Text(stringResource(R.string.phrases_hint)) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(enabled = situation.isNotBlank() && !busy, onClick = onAsk) {
                Text(stringResource(if (busy) R.string.phrases_thinking else R.string.phrases_ask))
            }
            answer?.let {
                val note =
                    stringResource(
                        if (it.source == PhraseSource.OnDevice) R.string.phrases_from_model else R.string.phrases_from_book,
                    )
                PhraseRow(it.phrase, 0, 1, onShow, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, note)
            }
            if (noMatch) {
                Text(
                    stringResource(R.string.phrases_no_match),
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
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
