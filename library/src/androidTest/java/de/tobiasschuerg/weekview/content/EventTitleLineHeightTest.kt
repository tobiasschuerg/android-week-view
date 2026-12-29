package de.tobiasschuerg.weekview.content

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.tobiasschuerg.weekview.EventConfig
import de.tobiasschuerg.weekview.internal.EventCompose
import de.tobiasschuerg.weekview.internal.layout.EventOverlapCalculator
import de.tobiasschuerg.weekview.model.Event
import de.tobiasschuerg.weekview.model.TimeSpan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

/** The line spacing of a two-line title follows the font size that auto-size picked. */
@RunWith(AndroidJUnit4::class)
class EventTitleLineHeightTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Composable
    private fun Entry(
        id: String,
        title: String,
        columnWidth: Dp,
    ) {
        EventCompose(
            event =
                Event.Single(
                    id = id,
                    date = LocalDate.of(2025, 9, 2),
                    title = title,
                    shortTitle = title,
                    timeSpan = TimeSpan(LocalTime.of(9, 0), LocalTime.of(11, 0)),
                    textColor = Color.White,
                    backgroundColor = Color.Blue,
                ),
            scalingFactor = 1f,
            eventConfig = EventConfig(alwaysUseFullName = true),
            startTime = LocalTime.of(9, 0),
            columnWidth = columnWidth,
            eventLayout = EventOverlapCalculator.EventLayout(widthFraction = 1f, offsetFraction = 0f, overlapGroup = 0),
            locale = Locale.GERMANY,
        )
    }

    private fun titleLayout(id: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        composeTestRule
            .onNodeWithTag("EventTitle_$id", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { getLayout -> assertTrue(getLayout(layouts)) }
        return layouts.single()
    }

    private fun TextLayoutResult.lineSpacing(): Float {
        assertEquals("title lines", 2, lineCount)
        return getLineBaseline(1) - getLineBaseline(0)
    }

    @Test
    fun shouldShrinkTheLineSpacingWhenAutoSizeShrinksTheTitle() {
        composeTestRule.setContent {
            MaterialTheme {
                Column {
                    // About the width of a day in a five-day week on a phone.
                    Entry(id = "shrunk", title = LONG_TITLE, columnWidth = 68.dp)
                    Entry(id = "wide", title = LONG_TITLE, columnWidth = 300.dp)
                    Entry(id = "regular", title = "Physics Lab", columnWidth = 68.dp)
                }
            }
        }

        // The layout result only reports the requested font size, so take the applied scale from the text width.
        val shrunk = titleLayout("shrunk")
        val fontScale = shrunk.unwrappedWidth() / titleLayout("wide").unwrappedWidth()
        assertTrue("title was not shrunk (scale $fontScale)", fontScale < 0.9f)

        // Line heights are rounded to whole pixels.
        assertEquals(titleLayout("regular").lineSpacing() * fontScale, shrunk.lineSpacing(), 2f)
    }

    private fun TextLayoutResult.unwrappedWidth(): Float = multiParagraph.intrinsics.maxIntrinsicWidth

    private companion object {
        const val LONG_TITLE = "Algorithms & Data Structures"
    }
}
