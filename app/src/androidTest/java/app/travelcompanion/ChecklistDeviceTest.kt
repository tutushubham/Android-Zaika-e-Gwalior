package app.travelcompanion

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

/** The checklists through the app and its real store. Leaves the phone as it found it, except on failure. */
@OptIn(ExperimentalTestApi::class)
class ChecklistDeviceTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val isCheckbox = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)

    /** One node holds the click, the state and the words. */
    private fun row(text: String) = hasText(text) and hasClickAction() and isCheckbox

    private val addButton = hasContentDescription("Add item") and hasClickAction()

    private fun scrollTo(matcher: SemanticsMatcher) = composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(matcher)

    private fun openChecklists() {
        composeRule.waitUntilExactlyOneExists(hasText("Key numbers"), 10_000)
        composeRule.onNode(hasText("Checklists") and hasClickAction()).performClick()
        composeRule.waitUntilExactlyOneExists(addButton, 10_000)
    }

    @Test
    fun aTickAndAnOwnItemAreKeptAndADeletedItemCanBeBroughtBack() {
        val mine = "Test item ${System.currentTimeMillis()}"
        openChecklists()
        scrollTo(row("Travel insurance"))
        composeRule.onNode(row("Travel insurance")).assertIsOff().performClick()
        composeRule.waitUntilExactlyOneExists(row("Travel insurance") and isOn(), 10_000)

        composeRule.onNode(addButton).performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput(mine)
        composeRule.onNodeWithTextAndClick("Add")
        composeRule.waitUntilDoesNotExist(hasSetTextAction(), 10_000)
        scrollTo(row(mine))
        composeRule.onNode(row(mine)).assertIsOff().performClick()
        composeRule.waitUntilExactlyOneExists(row(mine) and isOn(), 10_000)

        composeRule.activityRule.scenario.recreate()
        composeRule.waitUntilExactlyOneExists(addButton, 10_000)
        scrollTo(row(mine))
        composeRule.onNode(row(mine)).assertIsOn()

        composeRule.onNode(hasContentDescription("Delete $mine")).performClick()
        composeRule.waitUntilDoesNotExist(row(mine), 10_000)
        // The offer to undo is made again after a rotation or other recreation.
        composeRule.activityRule.scenario.recreate()
        composeRule.waitUntilExactlyOneExists(hasText("Undo"), 10_000)
        composeRule.onNodeWithTextAndClick("Undo")
        composeRule.waitUntil(10_000) { runCatching { scrollTo(row(mine)) }.isSuccess }
        composeRule.onNode(row(mine)).assertIsOn()

        composeRule.onNode(hasContentDescription("Delete $mine")).performClick()
        composeRule.waitUntilDoesNotExist(row(mine), 10_000)
        scrollTo(row("Travel insurance"))
        composeRule.onNode(row("Travel insurance")).assertIsOn().performClick()
        composeRule.waitUntilExactlyOneExists(row("Travel insurance") and isOff(), 10_000)
    }

    private fun androidx.compose.ui.test.junit4.ComposeTestRule.onNodeWithTextAndClick(text: String) =
        onNode(hasText(text) and hasClickAction()).performClick()
}
