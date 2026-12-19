@file:OptIn(ExperimentalKapowApi::class)

package com.jantursky.kapow

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** Options for the test effects. Data-class equality is what the custom effect compares. */
data class PulseOptions(
    val strength: Int,
)

/** Records the runner's calls in order, and draws a bar that grows with progress so the frames are visible. */
class RecordingRunner(
    private val log: MutableList<String>,
) : KapowChangeRunner {
    override fun onStart() {
        log += "start"
    }

    override fun onFrame(
        progress: Float,
        scope: ContentDrawScope,
    ) {
        log += "frame"
        scope.drawRect(
            Color.Red,
            size =
                androidx.compose.ui.geometry
                    .Size(scope.size.width * progress, 10f),
        )
    }

    override fun onEnd() {
        log += "end"
    }
}

@OptIn(ExperimentalTestApi::class)
class CustomEffectTest {
    private var value by mutableIntStateOf(0)
    private var tick by mutableIntStateOf(0)
    private val log = mutableListOf<String>()

    @Test
    fun aCustomRunnerGetsStartFramesAndEndInOrder() =
        runEffectTest {
            setEffectContent {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SolidElement(
                        Modifier.offset(150.dp, 150.dp).changeEffect(
                            value,
                            ChangeEffect.custom(PulseOptions(1), 500.milliseconds) { RecordingRunner(log) },
                        ),
                    )
                }
            }
            value++
            // Step frame by frame and capture each one, so every frame is drawn.
            repeat(40) {
                mainClock.advanceTimeByFrame()
                capture()
            }
            assertEquals("start", log.first())
            assertEquals("end", log.last())
            assertTrue(log.count { it == "frame" } >= 2, "several frames drawn: $log")
        }

    @Test
    fun reducedMotionSkipsTheAppRunnerAndDrawsTheBuiltInFallback() =
        runEffectTest {
            setEffectContent(motion = KapowMotion.Reduced) {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SolidElement(
                        Modifier.offset(150.dp, 150.dp).changeEffect(
                            value,
                            ChangeEffect.custom(PulseOptions(1), 500.milliseconds) { RecordingRunner(log) },
                        ),
                    )
                }
            }
            value++
            mainClock.advanceTimeBy(100)
            assertTrue(log.isEmpty(), "the app runner is not called under reduced motion: $log")
        }

    @Test
    fun timesPlaysTheSeriesThroughTheRunner() =
        runEffectTest {
            setEffectContent {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SolidElement(
                        Modifier.offset(150.dp, 150.dp).changeEffect(
                            value,
                            ChangeEffect
                                .custom(PulseOptions(1), 100.milliseconds) { RecordingRunner(log) }
                                .times(3, 300.milliseconds),
                        ),
                    )
                }
            }
            value++
            mainClock.advanceTimeBy(2000)
            assertEquals(3, log.count { it == "start" }, "three plays in the series: $log")
        }

    @Test
    fun cooldownIgnoresAChangeThatArrivesTooSoon() =
        runEffectTest {
            setEffectContent {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SolidElement(
                        Modifier.offset(150.dp, 150.dp).changeEffect(
                            value,
                            ChangeEffect
                                .custom(PulseOptions(1), 100.milliseconds) { RecordingRunner(log) }
                                .cooldown(1.seconds),
                        ),
                    )
                }
            }
            value++
            mainClock.advanceTimeBy(200)
            value++
            mainClock.advanceTimeBy(2000)
            assertEquals(1, log.count { it == "start" }, "the second change is inside the cooldown: $log")
        }

    @Test
    fun theEnableSwitchStopsTheRunner() =
        runEffectTest {
            setEffectContent {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SolidElement(
                        Modifier.offset(150.dp, 150.dp).changeEffect(
                            value,
                            ChangeEffect.custom(PulseOptions(1), 100.milliseconds) { RecordingRunner(log) },
                            isEnabled = false,
                        ),
                    )
                }
            }
            value++
            mainClock.advanceTimeBy(500)
            assertTrue(log.isEmpty(), "a disabled effect starts no runner: $log")
        }

    @Test
    fun anEqualRecreatedEffectDoesNotRestartARunningOne() =
        runEffectTest {
            setEffectContent {
                // Read in composition, so each recomposition makes a new, equal effect.
                val pad = tick.dp
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SolidElement(
                        Modifier.offset(150.dp, 150.dp).size(100.dp + pad).changeEffect(
                            value,
                            ChangeEffect.custom(PulseOptions(1), 1.seconds) { RecordingRunner(log) },
                        ),
                    )
                }
            }
            value++
            mainClock.advanceTimeBy(300)
            tick++
            mainClock.advanceTimeBy(100)
            assertEquals(1, log.count { it == "start" }, "the recomposed effect did not restart: $log")
            assertFalse(log.contains("end"), "the first run is still going: $log")
        }

    @Test
    fun equalOptionsMakeEqualEffectsAndDifferentOptionsDoNot() {
        val a = ChangeEffect.custom(PulseOptions(1), 500.milliseconds) { RecordingRunner(log) }
        val b = ChangeEffect.custom(PulseOptions(1), 500.milliseconds) { RecordingRunner(log) }
        val c = ChangeEffect.custom(PulseOptions(2), 500.milliseconds) { RecordingRunner(log) }
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
        assertNotEquals(a, c)
    }

    @Test
    fun aCustomExitKeepsTheContentUntilItFinishes() =
        runEffectTest {
            var visible by mutableIntStateOf(1)
            setEffectContent {
                KapowAnimatedVisibility(
                    visible = visible == 1,
                    exit =
                        KapowExit.custom(PulseOptions(1), 500.milliseconds) {
                            KapowTransitionMask { progress, size ->
                                Path().apply { addRect(Rect(0f, 0f, size.width * progress, size.height)) }
                            }
                        },
                ) {
                    Box(Modifier.size(100.dp).testTag("panel").background(Color.Red))
                }
            }
            mainClock.advanceTimeBy(1000)
            visible = 0
            mainClock.advanceTimeBy(100)
            assertEquals(1, onAllNodesWithTag("panel").fetchSemanticsNodes(atLeastOneRootRequired = false).size)
            mainClock.advanceTimeBy(1000)
            assertEquals(0, onAllNodesWithTag("panel").fetchSemanticsNodes(atLeastOneRootRequired = false).size)
        }
}
