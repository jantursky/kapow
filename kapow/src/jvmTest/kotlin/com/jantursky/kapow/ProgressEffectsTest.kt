package com.jantursky.kapow

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ProgressEffectsTest {
    private var progress by mutableFloatStateOf(0f)
    private var effect by mutableStateOf(ProgressEffect.iris())

    private fun ComposeUiTest.scene() {
        setEffectContent {
            Box(Modifier.fillMaxSize().background(Color.White)) {
                SolidElement(Modifier.offset(150.dp, 150.dp).progressEffect(effect) { progress })
            }
        }
        mainClock.advanceTimeByFrame()
    }

    private fun ComposeUiTest.at(value: Float) {
        progress = value
        mainClock.advanceTimeByFrame()
    }

    @Test
    fun theIrisRevealsWithProgress() =
        runEffectTest {
            scene()
            assertEquals(Color.White, capture().colorAt(200, 200), "hidden at 0")
            at(0.4f)
            assertEquals(Cobalt, capture().colorAt(200, 200))
            assertEquals(Color.White, capture().colorAt(152, 152))
            at(1f)
            assertEquals(Cobalt, capture().colorAt(152, 152))
        }

    @Test
    fun theIrisFollowsAPlainValue() =
        runEffectTest {
            setEffectContent {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    // Read here, so the lambda captures a plain Float, as a composable parameter would.
                    val value = progress
                    SolidElement(Modifier.offset(150.dp, 150.dp).progressEffect(ProgressEffect.iris()) { value })
                }
            }
            mainClock.advanceTimeByFrame()
            at(0.4f)
            assertEquals(Cobalt, capture().colorAt(200, 200))
            at(1f)
            assertEquals(Cobalt, capture().colorAt(152, 152))
        }

    @Test
    fun theIrisCanStartFromACorner() =
        runEffectTest {
            effect = ProgressEffect.iris(TransformOrigin(0f, 0f))
            scene()
            at(0.3f)
            assertEquals(Cobalt, capture().colorAt(155, 155))
            assertEquals(Color.White, capture().colorAt(245, 245))
        }

    @Test
    fun theShineCrossesWithProgressAndLeavesNoTrace() =
        runEffectTest {
            effect = ProgressEffect.shine()
            scene()
            assertEquals(Cobalt, capture().colorAt(200, 200))
            at(0.5f)
            assertTrue(capture().colorAt(200, 200).luminance > Cobalt.luminance + 0.05f)
            at(1f)
            assertEquals(Cobalt, capture().colorAt(200, 200))
        }

    @Test
    fun swappingTheEffectKeepsTheProgress() =
        runEffectTest {
            scene()
            at(1f)
            effect = ProgressEffect.glow(Color.Red)
            mainClock.advanceTimeByFrame()
            assertTrue(capture().colorAt(258, 200) != Color.White, "a halo at full progress")
        }

    @Test
    fun aSwitchedOffProgressDrawsNothing() =
        runEffectTest {
            var enabled by mutableStateOf(false)
            setEffectContent {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    SolidElement(
                        Modifier.offset(150.dp, 150.dp).progressEffect(effect, { progress }, isEnabled = enabled),
                    )
                }
            }
            mainClock.advanceTimeByFrame()
            at(0.4f)
            assertEquals(Cobalt, capture().colorAt(152, 152), "an off iris leaves the element whole")
            enabled = true
            mainClock.advanceTimeByFrame()
            assertEquals(Color.White, capture().colorAt(152, 152), "an on iris clips the corner at 0.4")
        }

    @Test
    fun feedbackIsSentWhenProgressRisesFromZero() =
        runEffectTest {
            val events = mutableListOf<KapowFeedbackEvent>()
            setEffectContent {
                CompositionLocalProvider(LocalKapowFeedback provides KapowFeedback { events += it }) {
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        SolidElement(
                            Modifier.progressEffect(effect, { progress }, feedback = KapowFeedbackEvent.Selection),
                        )
                    }
                }
            }
            mainClock.advanceTimeByFrame()
            at(0.3f)
            at(0.6f)
            assertEquals(1, events.size, "once for the rise, none while it keeps going")
            at(0f)
            at(0.2f)
            assertEquals(2, events.size)
        }

    @Test
    fun noFeedbackIsSentByDefaultOrWhileSwitchedOff() =
        runEffectTest {
            val events = mutableListOf<KapowFeedbackEvent>()
            setEffectContent {
                CompositionLocalProvider(LocalKapowFeedback provides KapowFeedback { events += it }) {
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        SolidElement(Modifier.progressEffect(effect) { progress })
                        SolidElement(
                            Modifier.progressEffect(
                                effect,
                                { progress },
                                isEnabled = false,
                                feedback = KapowFeedbackEvent.Selection,
                            ),
                        )
                    }
                }
            }
            mainClock.advanceTimeByFrame()
            at(0.5f)
            assertTrue(events.isEmpty())
        }

    @Test
    fun irisKeyFrame() =
        runEffectTest {
            scene()
            at(0.4f)
            onRoot().captureRoboImage("src/jvmTest/screenshots/progress_iris_40.png")
        }

    @Test
    fun glowKeyFrame() =
        runEffectTest {
            effect = ProgressEffect.glow(Color.Red)
            scene()
            at(0.6f)
            onRoot().captureRoboImage("src/jvmTest/screenshots/progress_glow_60.png")
        }

    @Test
    fun shineKeyFrame() =
        runEffectTest {
            effect = ProgressEffect.shine()
            scene()
            at(0.5f)
            onRoot().captureRoboImage("src/jvmTest/screenshots/progress_shine_50.png")
        }
}
