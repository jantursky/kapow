package com.jantursky.kapow.samples.gallery

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp
import com.jantursky.kapow.KapowFeedbackEvent
import com.jantursky.kapow.samples.design.KapowCaption
import com.jantursky.kapow.samples.design.KapowEffectColors
import com.jantursky.kapow.samples.design.KapowToggle
import com.jantursky.kapow.samples.design.LabeledSlider
import com.jantursky.kapow.samples.design.SegmentedControl
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** The effect colors of the design system, as a choice. */
internal enum class Swatch(
    val color: Color,
) {
    Amber(KapowEffectColors.amber),
    Coral(KapowEffectColors.coral),
    Violet(KapowEffectColors.violet),
    Cobalt(KapowEffectColors.cobalt),
    Gray(Color(0xFF8A8A8A)),
    ;

    companion object {
        /** The four effect colors, without the neutral gray that only smoke uses. */
        val Palette: List<Swatch> = listOf(Amber, Coral, Violet, Cobalt)
    }
}

/** The shapes the shape-aware effects accept. */
internal enum class ShapeChoice(
    val shape: Shape,
) {
    Rectangle(RectangleShape),
    Rounded(RoundedCornerShape(16.dp)),
    Circle(CircleShape),
}

/** Where an iris or clock starts. */
internal enum class Origin(
    val origin: TransformOrigin,
) {
    Center(TransformOrigin.Center),
    TopStart(TransformOrigin(0f, 0f)),
    BottomEnd(TransformOrigin(1f, 1f)),
}

/** The feedback events the Feedback page can ask for. */
internal enum class FeedbackChoice(
    val event: KapowFeedbackEvent,
) {
    Select(KapowFeedbackEvent.Selection),
    Impact(KapowFeedbackEvent.ImpactMedium),
    Success(KapowFeedbackEvent.Success),
    Error(KapowFeedbackEvent.Error),
}

/** A label with a segmented control beside it. */
@Composable
internal fun <T> ChoiceRow(
    label: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    text: (T) -> String = { it.toString() },
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KapowCaption(label)
        SegmentedControl(options, selected, onSelect, label = text)
    }
}

/** A labeled slider for one numeric parameter, with [text] writing its current value. */
@Composable
internal fun ParameterControl(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    text: (Float) -> String,
) {
    LabeledSlider(label, text(value), value, onChange, range)
}

/** A labeled on/off switch for one boolean parameter. */
@Composable
internal fun SwitchRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    KapowToggle(checked, onChange, label)
}

/** Whole milliseconds of a slider that holds them as a float. */
internal fun Float.millis(): Duration = roundToInt().milliseconds

internal fun Float.oneDecimal(): String = "${(this * 10).roundToInt() / 10f}"

/** Sweeps a progress value from [from] to [to], for the "Play" pill of the progress pages. */
internal suspend fun sweep(
    from: Float = 0f,
    to: Float = 1f,
    update: (Float) -> Unit,
) {
    animate(from, to, animationSpec = tween(1500)) { value, _ -> update(value) }
}

/** Sweeps a progress value from 0 to 1 and back, for autoplay on the progress pages. */
internal suspend fun sweepThereAndBack(update: (Float) -> Unit) {
    sweep(0f, 1f, update)
    sweep(1f, 0f, update)
}
