package com.jantursky.kapow.samples.gallery

import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jantursky.kapow.samples.design.LabeledSlider
import com.jantursky.kapow.samples.design.PrimaryPill
import com.jantursky.kapow.samples.gallery.examples.ProgressTuningExample
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds

/** The progress curves the Tuning page offers. */
internal enum class CurveChoice(
    val easing: Easing,
    val source: String,
) {
    Linear(LinearEasing, "LinearEasing"),
    EaseIn(androidx.compose.animation.core.EaseIn, "EaseIn"),
    EaseOut(androidx.compose.animation.core.EaseOut, "EaseOut"),
}

/** The controls around [ProgressTuningExample]. */
@Composable
internal fun ProgressTuningDemo() {
    var progress by remember { mutableFloatStateOf(0f) }
    var curve by remember { mutableStateOf(CurveChoice.Linear) }
    var smoothed by remember { mutableStateOf(false) }
    ExampleScaffold(
        autoplay = Autoplay(2.seconds) { progress = if (progress < 0.5f) 1f else 0f },
        stage = { ProgressTuningExample(progress, curve.easing, smoothed) },
        code = {
            val steps =
                listOfNotNull(
                    "fill()",
                    "curve(${curve.source})".takeIf { curve != CurveChoice.Linear },
                    "smoothed()".takeIf { smoothed },
                )
            progressEffectCode(call("ProgressEffect." + steps.joinToString(".")))
        },
        hint = "Jump moves the progress at once. Smoothed follows it.",
        controls = {
            PrimaryPill("Jump", onClick = { progress = if (progress < 0.5f) 1f else 0f })
            LabeledSlider("Progress", "${(progress * 100).roundToInt()} %", progress, { progress = it }, 0f..1f)
            ChoiceRow("Curve", CurveChoice.entries, curve, { curve = it }, { it.name })
            SwitchRow("Smoothed", smoothed) { smoothed = it }
        },
    )
}
