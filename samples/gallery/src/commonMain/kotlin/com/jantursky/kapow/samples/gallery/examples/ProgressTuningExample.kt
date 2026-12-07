package com.jantursky.kapow.samples.gallery.examples

import androidx.compose.animation.core.Easing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.jantursky.kapow.ProgressEffect
import com.jantursky.kapow.progressEffect
import com.jantursky.kapow.samples.design.KapowEffectColors
import com.jantursky.kapow.samples.design.KapowText
import com.jantursky.kapow.samples.design.KapowTheme

/** A tank that fills with [progress], reshaped by [curve] and, when [smoothed], followed by a spring. */
@Composable
fun ProgressTuningExample(
    progress: Float,
    curve: Easing,
    smoothed: Boolean,
) {
    val fill = ProgressEffect.fill(KapowEffectColors.cobalt.copy(alpha = 0.7f)).curve(curve)
    Box(
        Modifier
            .size(width = 220.dp, height = 120.dp)
            .progressEffect(if (smoothed) fill.smoothed() else fill) { progress }
            .clip(RoundedCornerShape(16.dp))
            .background(KapowTheme.colors.panel),
        contentAlignment = Alignment.Center,
    ) {
        KapowText("${(progress * 100).toInt()} %", style = KapowTheme.type.headingSm, color = KapowTheme.colors.title)
    }
}
