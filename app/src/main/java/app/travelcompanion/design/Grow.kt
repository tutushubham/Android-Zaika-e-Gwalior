package app.travelcompanion.design

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.navigation3.ui.LocalNavAnimatedContentScope

/** Set around the navigation; null in previews and tests of one screen, where nothing grows. */
val LocalSharedTransition = compositionLocalOf<SharedTransitionScope?> { null }

/**
 * What carries the same [key] on two screens grows from one into the other, and back again.
 * With the phone's animations off the screens simply change.
 */
@Composable
fun Modifier.grows(key: String?): Modifier {
    val shared = LocalSharedTransition.current
    if (shared == null || key == null || reduceMotion()) return this
    val screen = LocalNavAnimatedContentScope.current
    return with(shared) {
        this@grows.sharedBounds(rememberSharedContentState(key), screen)
    }
}
