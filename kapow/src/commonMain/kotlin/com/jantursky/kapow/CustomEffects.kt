package com.jantursky.kapow

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import kotlin.time.Duration

/**
 * Marks the experimental custom effect API. Using a declaration marked with it needs an opt-in, because the contract
 * may change before it is promoted. See [KapowChangeRunner], [KapowTransitionMask] and the `custom` factories.
 */
@RequiresOptIn(
    message =
        "Custom effects are experimental and may change in a later release. " +
            "Opt in with @OptIn(ExperimentalKapowApi::class).",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
public annotation class ExperimentalKapowApi

/**
 * The per-element part of an app-defined change effect. Kapow creates one instance for each element the effect is
 * attached to, so state kept in the implementation lasts for that element only.
 *
 * Kapow calls [onStart] when the effect fires, [onFrame] in the draw phase for each frame with the progress from 0 to 1
 * (drawn over the content), and [onEnd] when the effect finishes or is stopped. Under reduced motion Kapow does not call
 * this runner; it plays the built-in brighten or fade instead.
 */
@ExperimentalKapowApi
public interface KapowChangeRunner {
    /** Called when the effect fires, before the first frame. */
    public fun onStart() {}

    /**
     * Draws one frame. [progress] goes from 0 to 1 over the effect's duration. Draw into [scope]; it is the element's
     * own drawing scope, so drawing here is layered on top of the content.
     */
    public fun onFrame(
        progress: Float,
        scope: ContentDrawScope,
    )

    /** Called when the effect finishes, or when it is stopped before it finishes. */
    public fun onEnd() {}
}

/**
 * The part of an app-defined transition that decides what is visible. Kapow cuts everything outside the returned path
 * out of the content, in the same offscreen layer the built-in masks use, so the transition needs no clip of its own.
 */
@ExperimentalKapowApi
public fun interface KapowTransitionMask {
    /**
     * The visible part of the content at [progress], from 0 (hidden) to 1 (shown), for an element of [size]. Points
     * outside the returned path are cut away.
     */
    public fun visibleArea(
        progress: Float,
        size: Size,
    ): Path
}

/**
 * A change effect whose drawing is defined by the app through [KapowChangeRunner]. It works wherever a built-in change
 * effect is accepted and follows the same rules: [times][ChangeEffect.times], cooldown, the enable switch, reduced
 * motion and value equality.
 *
 * Effects are compared by [options] and [duration], not by [runner]. Pass an options object with `data class` equality,
 * and keep the [runner] function the same for equal options, so that recreating the effect on recomposition does not
 * restart a running one.
 *
 * @param options the app's settings for this effect. Equal options make equal effects.
 * @param duration how long one play takes.
 * @param runner creates the app's runner from [options]. Called once for each element the effect is attached to.
 */
@ExperimentalKapowApi
public fun <T : Any> ChangeEffect.Companion.custom(
    options: T,
    duration: Duration,
    runner: (T) -> KapowChangeRunner,
): ChangeEffect = CustomChangeEffect(options, duration, runner)

/**
 * An enter transition whose visible area is defined by the app through [KapowTransitionMask].
 *
 * Equality follows [options] and [duration], as for [ChangeEffect.Companion.custom]. The [mask] function is called once,
 * here, so the returned value holds the mask it creates.
 *
 * @param options the app's settings for this transition. Equal options make equal transitions.
 * @param duration how long the transition takes.
 * @param mask creates the app's mask from [options].
 */
@ExperimentalKapowApi
public fun <T : Any> KapowEnter.Companion.custom(
    options: T,
    duration: Duration,
    mask: (T) -> KapowTransitionMask,
): KapowEnter = KapowEnter(TransitionKind.Custom(options, mask(options)), duration)

/**
 * An exit transition whose visible area is defined by the app through [KapowTransitionMask]. See
 * [KapowEnter.Companion.custom] for equality and for when [mask] is called.
 *
 * @param options the app's settings for this transition. Equal options make equal transitions.
 * @param duration how long the transition takes.
 * @param mask creates the app's mask from [options].
 */
@ExperimentalKapowApi
public fun <T : Any> KapowExit.Companion.custom(
    options: T,
    duration: Duration,
    mask: (T) -> KapowTransitionMask,
): KapowExit = KapowExit(TransitionKind.Custom(options, mask(options)), duration)
