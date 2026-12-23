package app.travelcompanion.phrases

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import app.travelcompanion.R
import app.travelcompanion.design.vietnamese

private const val MIN_SP = 32
private const val MAX_SP = 96
private val whitespace = Regex("""\s+""")

/**
 * The phrase to hold up to someone: inverted colours against glare, the Vietnamese as large
 * as fits, full brightness and the screen kept on while it is open.
 */
@Composable
fun ShowCard(
    vietnameseText: String,
    english: String,
    onClose: () -> Unit,
    initiallyTurned: Boolean = false,
) {
    var turned by rememberSaveable { mutableStateOf(initiallyTurned) }
    BrightAndAwake()
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Column(
            Modifier.safeDrawingPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().rotate(if (turned) 180f else 0f)) {
                val marked = vietnamese(vietnameseText)
                val style = MaterialTheme.typography.displayLargeEmphasized.copy(textAlign = TextAlign.Center)
                // The English line needs room below the Vietnamese.
                val englishRoom = with(LocalDensity.current) { 56.sp.roundToPx() }
                val size = largestThatFits(marked, style, constraints.maxWidth, constraints.maxHeight - englishRoom)
                // Scrolls only when even the smallest size does not fit.
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                ) {
                    Text(marked, style = style.copy(fontSize = size.sp, lineHeight = (size * 1.3f).sp))
                    Text(english, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                }
            }
            TextButton(onClick = { turned = !turned }, modifier = Modifier.heightIn(min = 48.dp)) {
                val tint = MaterialTheme.colorScheme.inverseOnSurface
                Icon(painterResource(R.drawable.ic_flip), contentDescription = null, tint = tint)
                Text(stringResource(R.string.show_turn), Modifier.padding(start = 8.dp), color = tint)
            }
            FilledIconButton(onClick = onClose, modifier = Modifier.padding(top = 8.dp).size(64.dp)) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.close))
            }
        }
    }
}

/** The largest size at which no word is broken and the whole text fits, never below [MIN_SP]. */
@Composable
private fun largestThatFits(
    text: AnnotatedString,
    style: TextStyle,
    width: Int,
    height: Int,
): Int {
    val measurer = rememberTextMeasurer()
    return remember(text, style, width, height, LocalDensity.current) {
        (MAX_SP downTo MIN_SP step 4).firstOrNull { size ->
            val sized = style.copy(fontSize = size.sp, lineHeight = (size * 1.3f).sp)
            text.text.split(whitespace).all { measurer.measure(it, sized, softWrap = false).size.width <= width } &&
                measurer.measure(text, sized, constraints = Constraints(maxWidth = width)).size.height <= height
        } ?: MIN_SP
    }
}

@Composable
private fun BrightAndAwake() {
    val view = LocalView.current
    val window = LocalContext.current.activity()?.window
    val darkTheme = isSystemInDarkTheme()
    DisposableEffect(window, darkTheme) {
        if (window == null) return@DisposableEffect onDispose {}
        val brightness = window.attributes.screenBrightness
        window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL }
        view.keepScreenOn = true
        // The card is inverted, so the system bar icons are too.
        val bars = WindowCompat.getInsetsController(window, view)
        bars.isAppearanceLightStatusBars = darkTheme
        bars.isAppearanceLightNavigationBars = darkTheme
        onDispose {
            window.attributes = window.attributes.apply { screenBrightness = brightness }
            view.keepScreenOn = false
            bars.isAppearanceLightStatusBars = !darkTheme
            bars.isAppearanceLightNavigationBars = !darkTheme
        }
    }
}

private tailrec fun Context.activity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.activity()
        else -> null
    }
