@file:OptIn(ExperimentalTestApi::class)

package com.jantursky.kapow

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.jantursky.kapow.internal.ChangeRunner
import com.jantursky.kapow.internal.EffectContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** An effect that appends its [label] to [log] each time it fires. */
private class Record(
    private val label: String,
    private val log: MutableList<String>,
) : ChangeEffect() {
    override val cooldown: Duration get() = Duration.ZERO

    override fun createRunner(): ChangeRunner =
        object : ChangeRunner() {
            override fun fire(context: EffectContext) {
                log += label
            }
        }
}

class ListItemEffectsTest {
    private val log = mutableListOf<String>()
    private var ids by mutableStateOf(listOf("a", "b", "c", "d", "e"))

    /** Rows are 20 dp tall and tagged "row-<id>", so the window shows all of them. */
    private fun ComposeUiTest.list(
        removal: KapowExit? = null,
        added: ChangeEffect? = null,
        moved: ChangeEffect? = null,
        playOnFirst: Boolean = false,
    ) {
        setEffectContent {
            val rows = rememberKapowRows(ids, key = { it }, removal = removal, playOnFirst = playOnFirst)
            LazyColumn(Modifier.height(400.dp)) {
                kapowItems(rows, added = added, moved = moved) { id ->
                    Box(Modifier.fillMaxWidth().height(20.dp).testTag("row-$id"))
                }
            }
        }
    }

    @Test
    fun aFirstCompositionPlaysNoAddedEffect() =
        runEffectTest {
            list(added = Record("added", log))
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            assertEquals(emptyList(), log)
        }

    @Test
    fun playOnFirstPlaysTheAddedEffectForEveryRowOfTheFirstComposition() =
        runEffectTest {
            list(added = Record("added", log), playOnFirst = true)
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            assertEquals(List(5) { "added" }, log)
        }

    @Test
    fun aRowInsertedAfterFirstCompositionPlaysTheAddedEffectOnce() =
        runEffectTest {
            list(added = Record("added", log))
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "x", "b", "c", "d", "e")
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            assertEquals(listOf("added"), log, "inserting x shifts b..e but moves none of them")
        }

    @Test
    fun aRowMovedFromIndexFourToOnePlaysTheMovedEffectOnce() =
        runEffectTest {
            list(moved = Record("moved", log))
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "e", "b", "c", "d")
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            assertEquals(listOf("moved"), log, "only e moved; a..d kept their order")
        }

    @Test
    fun eachMoveOfARowPlaysTheMovedEffectOnce() =
        runEffectTest {
            list(moved = Record("moved", log))
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "e", "b", "c", "d")
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "b", "c", "d", "e")
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            assertEquals(listOf("moved", "moved"), log)
        }

    @Test
    fun aRemovedRowStaysDuringItsExitAndIsGoneAfterIt() =
        runEffectTest {
            list(removal = KapowExit.poof())
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "c", "d", "e")
            mainClock.advanceTimeByFrame()
            onAllNodesWithTag("row-b").assertCountEquals(1)
            mainClock.advanceTimeBy(100)
            onAllNodesWithTag("row-b").assertCountEquals(1)
            mainClock.advanceTimeBy(800)
            onAllNodesWithTag("row-b").assertCountEquals(0)
        }

    @Test
    fun aGhostIsDroppedAfterItsExitEvenWithNoCallbackToWaitFor() =
        runEffectTest {
            list(removal = KapowExit.poof())
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "c", "d", "e")
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeBy(2000)
            onAllNodesWithTag("row-b").assertCountEquals(0)
        }

    @Test
    fun aRowAddedBackDuringItsExitIsShownOnceNotDuplicated() =
        runEffectTest {
            list(removal = KapowExit.poof())
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "c", "d", "e")
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeBy(100)
            ids = listOf("a", "b", "c", "d", "e")
            mainClock.advanceTimeBy(2000)
            onAllNodesWithTag("row-b").assertCountEquals(1)
            onNodeWithTag("row-b").assertIsDisplayed()
        }

    @Test
    fun aRemovedRowWithNoExitLeavesImmediately() =
        runEffectTest {
            list()
            mainClock.advanceTimeByFrame()
            ids = listOf("a", "c", "d", "e")
            mainClock.advanceTimeByFrame()
            onAllNodesWithTag("row-b").assertCountEquals(0)
        }

    @Test
    fun aMissingKeyFailsNamingTheKey() =
        runEffectTest {
            val error =
                assertFailsWith<IllegalArgumentException> {
                    setEffectContent {
                        rememberKapowRows(ids, key = { if (it == "b") null else it })
                    }
                    mainClock.advanceTimeByFrame()
                }
            assertTrue(error.message.orEmpty().startsWith("key must not be null"), error.message.orEmpty())
        }

    @Test
    fun duplicateKeysFailNamingTheKey() =
        runEffectTest {
            ids = listOf("a", "b", "a")
            val error =
                assertFailsWith<IllegalArgumentException> {
                    setEffectContent {
                        rememberKapowRows(ids, key = { it })
                    }
                    mainClock.advanceTimeByFrame()
                }
            assertTrue(error.message.orEmpty().startsWith("key must "), error.message.orEmpty())
        }
}
