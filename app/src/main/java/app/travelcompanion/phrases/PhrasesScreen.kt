package app.travelcompanion.phrases

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.travelcompanion.R
import app.travelcompanion.guide.AppScreen

@Composable
fun PhrasesScreen(
    onBack: () -> Unit,
    helper: @Composable () -> Unit = { PhraseHelperCard() },
) {
    AppScreen(stringResource(R.string.tool_phrases), onBack) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            helper()
        }
    }
}
