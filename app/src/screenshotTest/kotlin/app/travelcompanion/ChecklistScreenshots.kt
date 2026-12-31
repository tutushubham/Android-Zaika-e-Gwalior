package app.travelcompanion

import androidx.compose.runtime.Composable
import app.travelcompanion.guide.Checklist
import app.travelcompanion.guide.ChecklistData
import app.travelcompanion.guide.ChecklistGroup
import app.travelcompanion.guide.ChecklistItem
import app.travelcompanion.guide.ChecklistScreen
import app.travelcompanion.guide.OwnItem
import com.android.tools.screenshot.PreviewTest

private val lists =
    Checklist(
        listOf(
            ChecklistGroup(
                "documents",
                "Documents",
                listOf(
                    ChecklistItem("passport", "Passport", "Valid for 6 months past entry.", "https://example.org/visa", "2026-12-23"),
                    ChecklistItem("insurance", "Travel insurance"),
                ),
            ),
        ),
    )
private val own = listOf(OwnItem("own-1", "A very long item of my own that has to wrap over more than one line"))

@Composable
private fun Shown(data: ChecklistData) =
    AppTheme { ChecklistScreen(lists, data, { _, _ -> }, { true }, { true }, {}, {}, {}) }

@PreviewTest
@PhonePreviews
@Composable
private fun ChecklistShot() = Shown(ChecklistData(setOf("documents/insurance"), own))

@PreviewTest
@PhonePreviews
@Composable
private fun ChecklistAllDoneShot() = Shown(ChecklistData(setOf("documents/passport", "documents/insurance")))
