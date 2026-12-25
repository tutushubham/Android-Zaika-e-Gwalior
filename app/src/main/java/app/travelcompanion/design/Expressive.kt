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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath

// The only experimental Material APIs the app uses are here, so a change in them touches one file.

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun CityTheme.polygon(): RoundedPolygon =
    when (this) {
        CityTheme.Jade -> MaterialShapes.Flower
        CityTheme.Vermilion -> MaterialShapes.VerySunny
        CityTheme.Sea -> MaterialShapes.ClamShell
        CityTheme.Lantern -> MaterialShapes.Oval
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CityTheme.shape(): Shape = polygon().toShape()

/** The city's shape on its way to a circle: [progress] 0 is the shape, 1 the circle. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CityTheme.shapeToCircle(progress: Float): Shape {
    val morph = remember(this) { Morph(polygon(), MaterialShapes.Circle) }
    return remember(morph, progress) { MorphShape(morph, progress.coerceIn(0f, 1f)) }
}

private class MorphShape(
    private val morph: Morph,
    private val progress: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = morph.toPath(progress, android.graphics.Path()).asComposePath()
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}

/** The stamp of something done. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun sealShape(): Shape = MaterialShapes.Cookie9Sided.toShape()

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
