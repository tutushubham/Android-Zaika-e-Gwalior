package app.travelcompanion

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
        composeRule.onNodeWithText("Back").performClick()
        composeRule.onNodeWithText("About").assertHasClickAction()
    }

    @Test
    fun thePhraseHelperIsReachable() {
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        // The tools follow the categories, which may fill more than the screen.
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Phrases"))
        composeRule.onNodeWithText("Phrases").performClick()
        composeRule.waitUntilExactlyOneExists(hasText("What do I say?"), 10_000)
    }
}
