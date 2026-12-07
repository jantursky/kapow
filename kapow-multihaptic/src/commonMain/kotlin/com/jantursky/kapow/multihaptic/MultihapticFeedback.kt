package com.jantursky.kapow.multihaptic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.jantursky.kapow.KapowFeedback
import com.jantursky.kapow.KapowFeedbackEvent
import top.ltfan.multihaptic.DelayType
import top.ltfan.multihaptic.HapticEffect
import top.ltfan.multihaptic.Primitive
import top.ltfan.multihaptic.PrimitiveType
import top.ltfan.multihaptic.compose.rememberVibrator
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * A [KapowFeedback] that plays each built-in event on the device's vibrator through multihaptic. Custom events
 * are ignored unless [overrides] maps them.
 *
 * ```
 * CompositionLocalProvider(LocalKapowFeedback provides rememberMultihapticFeedback()) { App() }
 * ```
 */
@Composable
public fun rememberMultihapticFeedback(): KapowFeedback = rememberMultihapticFeedback { null }

/**
 * [rememberMultihapticFeedback] where [overrides] is asked first for each event: a haptic it returns is played in
 * place of the built-in one, and null keeps the built-in mapping. That can change one built-in event or map a
 * custom event such as `Custom("coin")`. The handler is kept across recompositions, and [overrides] is read each
 * time an event plays, so a new lambda is the one used.
 */
@Composable
public fun rememberMultihapticFeedback(overrides: (KapowFeedbackEvent) -> HapticEffect?): KapowFeedback {
    val vibrator = rememberVibrator()
    val current by rememberUpdatedState(overrides)
    return remember(vibrator) {
        KapowFeedback { event -> resolveHaptic(event, current)?.let(vibrator::vibrate) }
    }
}

/** The vibration for [event]: what [overrides] returns for it, else the built-in one. */
internal fun resolveHaptic(
    event: KapowFeedbackEvent,
    overrides: (KapowFeedbackEvent) -> HapticEffect?,
): HapticEffect? = overrides(event) ?: hapticEffectFor(event)

/** The vibration for [event], built from multihaptic's predefined primitives, or null for a custom event. */
internal fun hapticEffectFor(event: KapowFeedbackEvent): HapticEffect? =
    when (event) {
        KapowFeedbackEvent.Selection -> {
            effect(tap(PrimitiveType.Tick))
        }

        KapowFeedbackEvent.ImpactLight -> {
            effect(tap(PrimitiveType.Click, 0.4f))
        }

        KapowFeedbackEvent.ImpactMedium -> {
            effect(tap(PrimitiveType.Click, 0.7f))
        }

        KapowFeedbackEvent.ImpactHeavy -> {
            effect(tap(PrimitiveType.Thud))
        }

        KapowFeedbackEvent.Success -> {
            effect(tap(PrimitiveType.QuickRise, 0.6f), tap(PrimitiveType.Click, after = GAP))
        }

        KapowFeedbackEvent.Warning -> {
            effect(tap(PrimitiveType.Click, 0.8f), tap(PrimitiveType.Click, 0.8f, GAP))
        }

        KapowFeedbackEvent.Error -> {
            effect(tap(PrimitiveType.Thud), tap(PrimitiveType.Click, 0.6f, GAP), tap(PrimitiveType.Click, 0.6f, GAP))
        }

        is KapowFeedbackEvent.Custom -> {
            null
        }
    }

private val GAP = 80.milliseconds

private fun tap(
    type: PrimitiveType,
    scale: Float = 1f,
    after: Duration = Duration.ZERO,
): Primitive = Primitive(type, scale, after, DelayType.Pause)

private fun effect(vararg primitives: Primitive): HapticEffect = HapticEffect(primitives.toList())
