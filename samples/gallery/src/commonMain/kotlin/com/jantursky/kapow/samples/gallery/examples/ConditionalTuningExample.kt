package com.jantursky.kapow.samples.gallery.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.jantursky.kapow.ConditionalEffect
import com.jantursky.kapow.conditionalEffect
import com.jantursky.kapow.samples.design.KapowEffectColors
import com.jantursky.kapow.samples.design.KapowText
import com.jantursky.kapow.samples.design.KapowTheme
import kotlin.time.Duration

/** A plan card whose glow waits [startDelay] after it is selected, then fades in over [fadeIn]. */
@Composable
fun ConditionalTuningExample(
    selected: Boolean,
    fadeIn: Duration,
    startDelay: Duration,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier
            .size(width = 220.dp, height = 120.dp)
            .conditionalEffect(
                selected,
                ConditionalEffect
                    .glow(KapowEffectColors.violet, shape = shape)
                    .fadeIn(fadeIn)
                    .startDelay(startDelay),
            ).clip(shape)
            .background(KapowTheme.colors.panel),
        contentAlignment = Alignment.Center,
    ) {
        KapowText("Team plan", style = KapowTheme.type.subheading, color = KapowTheme.colors.title)
    }
}
