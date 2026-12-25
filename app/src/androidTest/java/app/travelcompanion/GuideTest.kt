package app.travelcompanion

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Holds for any city content: it names only what the app itself writes. */
@OptIn(ExperimentalTestApi::class)
class GuideTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun keyNumbersOpensAndGoesBack() {
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        composeRule.onNodeWithText("Key numbers").performClick()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("About").assertHasClickAction()
    }

    @Test
    fun aDoubleTapOpensAScreenOnce() {
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        composeRule.onNodeWithText("Key numbers").performTouchInput { doubleClick() }
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("About").assertHasClickAction()
    }

    @Test
    fun homeKeepsItsPlaceWhenTheActivityIsRecreated() {
        // Landscape, so the tiles are taller than the screen whatever its size.
        composeRule.activityRule.scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        composeRule.waitUntil(10_000) { composeRule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        val before = scrolledBy()
        assertTrue(before > 0f)
        composeRule.activityRule.scenario.recreate()
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        assertEquals(before, scrolledBy())
    }

    private fun scrolledBy() =
        composeRule
            .onNode(hasScrollToIndexAction())
            .fetchSemanticsNode()
            .config[SemanticsProperties.VerticalScrollAxisRange]
            .value()

    @Test
    fun thePhraseHelperIsReachable() {
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        composeRule.onNodeWithContentDescription("Phrases").performClick()
        composeRule.waitUntilExactlyOneExists(hasText("Search phrases"), 10_000)
    }

    @Test
    fun aPhraseOpensFullScreenAndCloses() {
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        composeRule.onNodeWithContentDescription("Phrases").performClick()
        // The row is one node that holds the click and says the English, then the Vietnamese.
        val row = hasText("Hello, Xin chào") and hasClickAction()
        composeRule.waitUntilExactlyOneExists(row, 10_000)
        // As a screen reader opens it.
        composeRule.onNode(row).performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntilExactlyOneExists(hasText("Turn to face them"), 10_000)
        // A double tap closes only the card.
        composeRule.onNodeWithContentDescription("Close").performTouchInput { doubleClick() }
        composeRule.waitUntilExactlyOneExists(hasText("Search phrases"), 10_000)
    }
}
