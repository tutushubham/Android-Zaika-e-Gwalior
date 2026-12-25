package app.travelcompanion

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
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
        composeRule.onNodeWithContentDescription("Close").performClick()
        composeRule.waitUntilExactlyOneExists(hasText("Search phrases"), 10_000)
    }
}
