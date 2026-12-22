package app.travelcompanion

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.travelcompanion.phrases.ModelState
import app.travelcompanion.phrases.Phrase
import app.travelcompanion.phrases.PhraseAnswer
import app.travelcompanion.phrases.PhraseHelperContent
import app.travelcompanion.phrases.PhraseSource
import app.travelcompanion.phrases.PhrasesScreen
import app.travelcompanion.phrases.ShowCard
import com.android.tools.screenshot.PreviewTest

private val answer = PhraseAnswer(Phrase("Không cay", "khom kai", "Not spicy"), PhraseSource.Phrasebook)

@Composable
private fun Helper(
    state: ModelState,
    answer: PhraseAnswer? = null,
    noMatch: Boolean = false,
) {
    AppTheme { PhraseHelperContent(state, "no chilli", false, answer, noMatch, {}, {}, {}, {}) }
}

@Composable
private fun Phrases(query: String = "") {
    AppTheme { PhrasesScreen({}, {}, query) { PhraseHelperContent(ModelState.Unavailable, "", false, null, false, {}, {}, {}, {}) } }
}

@PreviewTest
@PhonePreviews
@Composable
fun PhrasesShot() = Phrases()

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun PhrasesNoMatchShot() = Phrases("motorbike")

@PreviewTest
@PhonePreviews
@Composable
fun PhraseAnswerShot() = Helper(ModelState.Ready, answer)

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun PhraseDownloadingShot() = Helper(ModelState.Downloading)

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun PhraseNeedsDownloadShot() = Helper(ModelState.NeedsDownload, noMatch = true)

@PreviewTest
@PhonePreviews
@Composable
fun ShowCardShot() {
    AppTheme { ShowCard("Nhà vệ sinh ở đâu?", "Where is the toilet?", {}) }
}

@PreviewTest
@Preview(widthDp = 360, heightDp = 640)
@Composable
fun ShowCardTurnedShot() {
    AppTheme { ShowCard("Xin chào", "Hello", {}, initiallyTurned = true) }
}
