package com.jantursky.kapow.samples.design

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TouchTargetTest {
    @Test
    fun theHitAreaOfEveryPillAndTheToggleIsAtLeast44dp() =
        runDesktopComposeUiTest(400, 400) {
            setContent {
                KapowTheme {
                    Column {
                        PrimaryPill("Fire", onClick = {})
                        GhostPill("Reset", onClick = {})
                        KapowToggle(checked = false, onCheckedChange = {}, label = "Haptics")
                    }
                }
            }
            for (label in listOf("Fire", "Reset", "Haptics")) {
                onNodeWithText(label).assertHeightIsAtLeast(44.dp)
            }
        }

    @Test
    fun thePillKeepsItsVisibleSize() =
        runDesktopComposeUiTest(400, 400) {
            setContent { KapowTheme { PrimaryPill("Fire", onClick = {}) } }
            // The text is laid out inside the visible pill, so its box is smaller than the press area.
            val visible = onNodeWithText("Fire", useUnmergedTree = true).fetchSemanticsNode().size.height
            val press = onNodeWithText("Fire").fetchSemanticsNode().size.height
            assertTrue(visible < press, "visible $visible px, press area $press px")
        }
}
