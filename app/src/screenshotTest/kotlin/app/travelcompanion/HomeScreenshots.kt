package app.travelcompanion

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest

// The phrase card needs the on-device model, so the home screen is shot without it.
@PreviewTest
@Preview(name = "light", widthDp = 360, heightDp = 640)
@Preview(name = "dark", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "large-text", widthDp = 360, heightDp = 640, fontScale = 2f)
@Composable
fun HomeScreenShot() {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        HomeScreen(phraseHelper = {})
    }
}
