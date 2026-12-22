package app.travelcompanion.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// The only experimental Material APIs the app uses are here, so a change in them touches one file.

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CityTheme.shape(): Shape =
    when (this) {
        CityTheme.Jade -> MaterialShapes.Flower
        CityTheme.Vermilion -> MaterialShapes.VerySunny
        CityTheme.Sea -> MaterialShapes.ClamShell
        CityTheme.Lantern -> MaterialShapes.Oval
    }.toShape()

/** The indicator and [label], which a screen reader reads once. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingPanel(
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        val named = Modifier.semantics { contentDescription = label }
        // A preview has no clock: draw one fixed shape, so screenshot tests compare the same frame every run.
        if (LocalInspectionMode.current) {
            ContainedLoadingIndicator(progress = { 0f }, modifier = named)
        } else {
            ContainedLoadingIndicator(named)
        }
        Text(label, Modifier.clearAndSetSemantics {})
    }
}
