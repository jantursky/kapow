package com.jantursky.kapow.samples.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jantursky.kapow.samples.design.PrimaryPill
import com.jantursky.kapow.samples.gallery.examples.ConditionalTuningExample
import kotlin.time.Duration.Companion.seconds

/** The controls around [ConditionalTuningExample]. */
@Composable
internal fun ConditionalTuningDemo() {
    var selected by remember { mutableStateOf(false) }
    var fadeIn by remember { mutableFloatStateOf(600f) }
    var startDelay by remember { mutableFloatStateOf(0f) }
    ExampleScaffold(
        autoplay =
            Autoplay({ if (selected) 2.seconds else 1.5.seconds }) { selected = !selected },
        stage = { ConditionalTuningExample(selected, fadeIn.millis(), startDelay.millis()) },
        code = {
            val steps =
                listOfNotNull(
                    "glow(Color(0xFF6B62F2))",
                    "fadeIn(${fadeIn.millis().kt()})",
                    "startDelay(${startDelay.millis().kt()})".takeIf { startDelay.millis().inWholeMilliseconds > 0 },
                )
            conditionalEffectCode(call("ConditionalEffect." + steps.joinToString(".")), "selected")
        },
        controls = {
            PrimaryPill("Toggle", onClick = { selected = !selected })
            ParameterControl("Fade in", fadeIn, { fadeIn = it }, 0f..2000f) { "${it.millis().inWholeMilliseconds} ms" }
            ParameterControl("Start delay", startDelay, { startDelay = it }, 0f..2000f) {
                "${it.millis().inWholeMilliseconds} ms"
            }
        },
    )
}
