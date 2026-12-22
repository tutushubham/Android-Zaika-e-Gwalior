package app.travelcompanion

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.travelcompanion.design.CityTheme
import app.travelcompanion.design.LocalCityTheme

/** The primary roles a city changes. */
private data class Accent(
    val primary: Color,
    val onPrimary: Color,
    val container: Color,
    val onContainer: Color,
)

private fun accent(
    primary: Long,
    onPrimary: Long,
    container: Long,
    onContainer: Long,
) = Accent(color(primary), color(onPrimary), color(container), color(onContainer))

private fun color(rgb: Long) = Color(0xFF000000 or rgb)

private fun CityTheme.light(): Accent =
    when (this) {
        CityTheme.Jade -> accent(0x00695C, 0xFFFFFF, 0x9EF2DF, 0x00201B)
        CityTheme.Vermilion -> accent(0xA8371F, 0xFFFFFF, 0xFFDAD3, 0x3E0500)
        CityTheme.Sea -> accent(0x00639A, 0xFFFFFF, 0xCEE5FF, 0x001D32)
        CityTheme.Lantern -> accent(0x7C5800, 0xFFFFFF, 0xFFDEA6, 0x271900)
    }

private fun CityTheme.dark(): Accent =
    when (this) {
        CityTheme.Jade -> accent(0x82D5C3, 0x003730, 0x005046, 0x9EF2DF)
        CityTheme.Vermilion -> accent(0xFFB4A4, 0x640F00, 0x872008, 0xFFDAD3)
        CityTheme.Sea -> accent(0x96CCFF, 0x003353, 0x004A76, 0xCEE5FF)
        CityTheme.Lantern -> accent(0xF7BD48, 0x412D00, 0x5E4200, 0xFFDEA6)
    }

/** The neutrals every city shares. Error roles keep Material's defaults. */
private fun lightScheme(
    a: Accent,
    inverse: Color,
): ColorScheme =
    lightColorScheme(
        primary = a.primary,
        onPrimary = a.onPrimary,
        primaryContainer = a.container,
        onPrimaryContainer = a.onContainer,
        inversePrimary = inverse,
        secondary = a.primary,
        onSecondary = a.onPrimary,
        secondaryContainer = a.container,
        onSecondaryContainer = a.onContainer,
        tertiary = color(0x4F4539),
        onTertiary = color(0xFFFFFF),
        tertiaryContainer = color(0xECE0D4),
        onTertiaryContainer = color(0x1F1B17),
        background = color(0xFFF8F4),
        onBackground = color(0x1F1B17),
        surface = color(0xFFF8F4),
        onSurface = color(0x1F1B17),
        surfaceVariant = color(0xECE0D4),
        onSurfaceVariant = color(0x4F4539),
        surfaceTint = a.primary,
        inverseSurface = color(0x342F2B),
        inverseOnSurface = color(0xF9EFE7),
        outline = color(0x817567),
        outlineVariant = color(0xD3C4B4),
        surfaceBright = color(0xFFF8F4),
        surfaceDim = color(0xE3D8CE),
        surfaceContainerLowest = color(0xFFFFFF),
        surfaceContainerLow = color(0xFCF2EA),
        surfaceContainer = color(0xF7ECE2),
        surfaceContainerHigh = color(0xF2E6DB),
        surfaceContainerHighest = color(0xECE0D4),
    )

private fun darkScheme(
    a: Accent,
    inverse: Color,
): ColorScheme =
    darkColorScheme(
        primary = a.primary,
        onPrimary = a.onPrimary,
        primaryContainer = a.container,
        onPrimaryContainer = a.onContainer,
        inversePrimary = inverse,
        secondary = a.primary,
        onSecondary = a.onPrimary,
        secondaryContainer = a.container,
        onSecondaryContainer = a.onContainer,
        tertiary = color(0xD3C4B4),
        onTertiary = color(0x342F2B),
        tertiaryContainer = color(0x352F29),
        onTertiaryContainer = color(0xECE0D9),
        background = color(0x17130F),
        onBackground = color(0xECE0D9),
        surface = color(0x17130F),
        onSurface = color(0xECE0D9),
        surfaceVariant = color(0x352F29),
        onSurfaceVariant = color(0xD3C4B4),
        surfaceTint = a.primary,
        inverseSurface = color(0xECE0D9),
        inverseOnSurface = color(0x342F2B),
        outline = color(0x9C8F80),
        outlineVariant = color(0x4F4539),
        surfaceBright = color(0x3E3833),
        surfaceDim = color(0x17130F),
        surfaceContainerLowest = color(0x110E0A),
        surfaceContainerLow = color(0x1F1B17),
        surfaceContainer = color(0x241F1A),
        surfaceContainerHigh = color(0x2E2924),
        surfaceContainerHighest = color(0x352F29),
    )

/** The line height is at least 1.3 times the size, so stacked Vietnamese marks are not cut. */
private fun TextStyle.roomy(
    weight: FontWeight,
    height: TextUnit = lineHeight,
) = copy(fontWeight = weight, lineHeight = height)

private val typography =
    Typography().run {
        copy(
            displayLarge = displayLarge.roomy(displayLarge.fontWeight!!, 76.sp),
            displayMedium = displayMedium.roomy(displayMedium.fontWeight!!, 60.sp),
            displaySmall = displaySmall.roomy(displaySmall.fontWeight!!, 48.sp),
            headlineLarge = headlineLarge.roomy(headlineLarge.fontWeight!!, 42.sp),
            headlineMedium = headlineMedium.roomy(headlineMedium.fontWeight!!, 38.sp),
            titleLarge = titleLarge.roomy(titleLarge.fontWeight!!, 30.sp),
            displayLargeEmphasized = displayLargeEmphasized.roomy(FontWeight.ExtraBold, 76.sp),
            displayMediumEmphasized = displayMediumEmphasized.roomy(FontWeight.ExtraBold, 60.sp),
            displaySmallEmphasized = displaySmallEmphasized.roomy(FontWeight.ExtraBold, 48.sp),
            headlineLargeEmphasized = headlineLargeEmphasized.roomy(FontWeight.Bold, 42.sp),
            headlineMediumEmphasized = headlineMediumEmphasized.roomy(FontWeight.Bold, 38.sp),
            headlineSmallEmphasized = headlineSmallEmphasized.roomy(FontWeight.Bold),
            titleLargeEmphasized = titleLargeEmphasized.roomy(FontWeight.Bold, 30.sp),
            titleMediumEmphasized = titleMediumEmphasized.roomy(FontWeight.Bold),
            labelLargeEmphasized = labelLargeEmphasized.roomy(FontWeight.Bold),
        )
    }

private val shapes =
    Shapes(
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

/** Expressive Material in the city's colour. Dynamic colour is off: the colour says where you are. */
@Composable
fun AppTheme(
    theme: CityTheme = CityTheme.Jade,
    content: @Composable () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val target = if (dark) theme.dark() else theme.light()
    val inverse = if (dark) theme.light().primary else theme.dark().primary
    // A change of city cross-fades; a theme composed for the first time starts at its own colours.
    val spec = MotionScheme.expressive().defaultEffectsSpec<Color>()
    val primary by animateColorAsState(target.primary, spec, label = "primary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "onPrimary")
    val container by animateColorAsState(target.container, spec, label = "container")
    val onContainer by animateColorAsState(target.onContainer, spec, label = "onContainer")
    val accent = Accent(primary, onPrimary, container, onContainer)
    CompositionLocalProvider(LocalCityTheme provides theme) {
        MaterialExpressiveTheme(
            colorScheme = if (dark) darkScheme(accent, inverse) else lightScheme(accent, inverse),
            motionScheme = MotionScheme.expressive(),
            shapes = shapes,
            typography = typography,
            content = content,
        )
    }
}
