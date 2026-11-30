package com.jantursky.kapow

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The colours Kapow's themed helpers use. Provide your own with [LocalKapowColors] to retint them for a part of the
 * composition. Effects that take colour arguments keep those arguments; a colour you pass always wins.
 */
@Immutable
public data class KapowColors(
    /** The fill of a themed skeleton placeholder. */
    val skeleton: Color,
    /** The band of light sweeping over a themed skeleton placeholder. */
    val skeletonShimmer: Color,
    /** The colours of particles, in turn, for an effect that takes a palette. */
    val particles: List<Color>,
    /** The colour of hearts, for an effect that takes a palette. */
    val heart: Color,
)

/** The colours Kapow uses when an app does not provide its own. */
public object KapowDefaults {
    /** The built-in palette: the same colours the effects draw without a palette. */
    public val colors: KapowColors =
        KapowColors(
            skeleton = Color(0xFFD9DCE3),
            skeletonShimmer = Color.White.copy(alpha = 0.5f),
            particles = ParticleContent.DefaultColors,
            heart = Color(0xFFFF4D6D),
        )
}

/**
 * The palette for themed Kapow helpers in this composition. It defaults to [KapowDefaults.colors]. Provide your own
 * above a screen to retint the themed helpers inside it.
 */
public val LocalKapowColors: ProvidableCompositionLocal<KapowColors> =
    staticCompositionLocalOf { KapowDefaults.colors }
