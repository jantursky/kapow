package com.jantursky.kapow.samples.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jantursky.kapow.ReducedMotionMode
import com.jantursky.kapow.samples.design.PrimaryPill
import com.jantursky.kapow.samples.gallery.examples.ChangeTuningExample
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds

/** The controls around [ChangeTuningExample]. */
@Composable
internal fun ChangeTuningDemo() {
    var count by remember { mutableIntStateOf(0) }
    var cooldown by remember { mutableFloatStateOf(1500f) }
    var times by remember { mutableFloatStateOf(1f) }
    var mode by remember { mutableStateOf(ReducedMotionMode.Default) }
    ExampleScaffold(
        autoplay = Autoplay(2.seconds + cooldown.millis()) { count++ },
        stage = { ChangeTuningExample(count, cooldown.millis(), times.roundToInt(), mode) },
        code = {
            val steps =
                listOfNotNull(
                    "shine()",
                    "cooldown(${cooldown.millis().kt()})",
                    "times(${times.roundToInt()}, gap = 250.milliseconds)".takeIf { times.roundToInt() > 1 },
                    "reducedMotion(ReducedMotionMode.$mode)".takeIf { mode != ReducedMotionMode.Default },
                )
            changeEffectCode(call("ChangeEffect." + steps.joinToString(".")))
        },
        hint = "Fire twice quickly: the cooldown skips the second.",
        controls = {
            PrimaryPill("Fire", onClick = { count++ })
            ParameterControl(
                "Cooldown",
                cooldown,
                { cooldown = it },
                0f..3000f,
            ) { "${it.millis().inWholeMilliseconds} ms" }
            ParameterControl("Times", times, { times = it }, 1f..4f) { it.roundToInt().toString() }
            ChoiceRow("Reduced", ReducedMotionMode.entries, mode, { mode = it }, { it.label() })
        },
    )
}

/** A short name for the segmented control. */
private fun ReducedMotionMode.label(): String =
    when (this) {
        ReducedMotionMode.Default -> "Own"
        ReducedMotionMode.Nothing -> "None"
        ReducedMotionMode.EndState -> "End"
        ReducedMotionMode.Fade -> "Fade"
    }
