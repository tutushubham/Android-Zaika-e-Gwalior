package app.travelcompanion.currency

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.travelcompanion.design.reduceMotion

private const val MIN_SIZE = 32

/**
 * [number] as large as fits one line, never below 32 sp (it then wraps). A digit that changes rolls.
 * The caller says what a screen reader reads.
 */
@Composable
fun RollingNumber(
    number: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val still = reduceMotion()
    val spatial = if (still) snap() else MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = if (still) snap() else MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    // Equal digit widths, so the number does not jitter while digits roll.
    val tabular = style.copy(fontFeatureSettings = "tnum", lineHeight = 1.3.em)
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth

        fun fits(size: Int): Boolean {
            val glyphs = number.map { measurer.measure(it.toString(), tabular.copy(fontSize = size.sp)).size.width }
            return glyphs.sum() <= width
        }

        val largest = style.fontSize.value.toInt()
        val size = (largest downTo MIN_SIZE).firstOrNull(::fits)
        if (size == null) {
            Text(number, style = tabular.copy(fontSize = MIN_SIZE.sp))
            return@BoxWithConstraints
        }
        val fitted = tabular.copy(fontSize = size.sp)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row {
                number.forEachIndexed { index, glyph ->
                    // Counted from the end, so the units stay the units when the number grows.
                    key(number.length - index) {
                        AnimatedContent(
                            targetState = glyph,
                            transitionSpec = {
                                slideInVertically(spatial) { it } + fadeIn(effects) togetherWith
                                    slideOutVertically(spatial) { -it } + fadeOut(effects)
                            },
                            label = "digit",
                        ) { Text(it.toString(), style = fitted) }
                    }
                }
            }
        }
    }
}
