@file:OptIn(ExperimentalTestApi::class)

package com.jantursky.kapow

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.dp
import com.jantursky.kapow.internal.ChangeRunner
import com.jantursky.kapow.internal.EffectContext
import com.jantursky.kapow.internal.awaitFrameTime
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** An effect that logs when each run starts and ends, so the order of a chain can be checked. */
private class Probe(
    private val label: String,
    private val log: MutableList<String>,
    private val lengthMs: Long,
) : ChangeEffect() {
    override val cooldown: Duration get() = Duration.ZERO

    override fun createRunner(): ChangeRunner =
        object : ChangeRunner() {
            override fun fire(context: EffectContext) {
                log += "$label start"
                context.scope.launch {
                    awaitFrameTime(lengthMs.milliseconds)
                    log += "$label end"
                }
            }
        }
}

class ChainTest {
    private val log = mutableListOf<String>()
    private var value by mutableStateOf(0)
    private var version by mutableStateOf(0)
    private var first = 0
    private var second = 0
    private val countFirst: () -> Unit = { first += 1 }
    private val countSecond: () -> Unit = { second += 1 }

    private fun androidx.compose.ui.test.ComposeUiTest.chainScene(effect: ChangeEffect) {
        setEffectContent(KapowMotion.Full) {
            Box(
                Modifier
                    .size(10.dp)
                    .changeEffect(
                        value,
                        effect,
                        onFinished = if (version == 0) countFirst else countSecond,
                    ),
            )
        }
    }

    @Test
    fun stepsRunInOrder() =
        runEffectTest {
            chainScene(Probe("a", log, 100).then(Probe("b", log, 100)).then(Probe("c", log, 100)))
            value = 1
            mainClock.advanceTimeBy(600)
            assertEquals(listOf("a start", "a end", "b start", "b end", "c start", "c end"), log)
        }

    @Test
    fun aStepEndsWithItsFirstEffect() =
        runEffectTest {
            chainScene(Probe("a", log, 300).together(Probe("b", log, 100)).then(Probe("c", log, 50)))
            value = 1
            mainClock.advanceTimeBy(600)
            // b shares a's step: it starts with a and may end first. c starts only when a, the step's first effect, ends.
            assertEquals(listOf("a start", "b start", "b end", "a end", "c start", "c end"), log)
        }

    @Test
    fun aNewChangeRestartsTheChain() =
        runEffectTest {
            chainScene(Probe("a", log, 200).then(Probe("b", log, 200)))
            value = 1
            mainClock.advanceTimeBy(300)
            value = 2
            mainClock.advanceTimeBy(100)
            assertEquals(listOf("a start", "a end", "b start", "a start"), log)
        }

    @Test
    fun onFinishedRunsOncePerRunIncludingAnInterruptedOne() =
        runEffectTest {
            chainScene(Probe("a", log, 200).then(Probe("b", log, 200)))
            value = 1
            mainClock.advanceTimeBy(300)
            value = 2
            mainClock.advanceTimeBy(600)
            assertEquals(2, first, "the interrupted run and the new run each finish once")
            assertEquals(0, second)
        }

    @Test
    fun aReplacedOnFinishedIsTheOneCalled() =
        runEffectTest {
            chainScene(Probe("a", log, 100))
            value = 1
            mainClock.advanceTimeBy(300)
            assertEquals(1, first)
            version = 1
            mainClock.advanceTimeBy(100)
            assertEquals(1, first)
            value = 2
            mainClock.advanceTimeBy(300)
            assertEquals(1, first)
            assertEquals(1, second, "the lambda read at the end is the current one")
        }

    @Test
    fun aChainCountsAsOneFireForCooldown() =
        runEffectTest {
            chainScene(Probe("a", log, 100).then(Probe("b", log, 100)).cooldown(1000.milliseconds))
            value = 1
            mainClock.advanceTimeBy(50)
            value = 2
            mainClock.advanceTimeBy(600)
            assertEquals(listOf("a start", "a end", "b start", "b end"), log)
        }

    @Test
    fun aNewLambdaRestartsNothing() =
        runEffectTest {
            chainScene(Probe("a", log, 300))
            value = 1
            mainClock.advanceTimeBy(100)
            version = 1
            mainClock.advanceTimeBy(100)
            assertEquals(listOf("a start"), log)
        }

    @Test
    fun aRunningChainRecomposesOnlyForItsValueChange() =
        runEffectTest {
            val counter = CompositionCounter()
            setEffectContent(KapowMotion.Full) {
                counter.Count()
                Box(
                    Modifier
                        .size(10.dp)
                        .changeEffect(
                            value,
                            ChangeEffect.sequence(Probe("a", log, 100), Probe("b", log, 100)),
                            onFinished = { first += 1 },
                        ),
                )
            }
            val before = counter.count
            value = 1
            mainClock.advanceTimeBy(600)
            assertEquals(before + 1, counter.count, "the run itself recomposes nothing, across its frames")
        }
}
