@file:OptIn(ExperimentalKapowApi::class)

package com.jantursky.kapow

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import com.jantursky.kapow.effects.showsReducedStandIn
import com.jantursky.kapow.internal.ChangeRunner
import com.jantursky.kapow.internal.EffectContext
import com.jantursky.kapow.internal.at
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.time.Duration

/**
 * The change effect behind [ChangeEffect.Companion.custom]. It equals another custom effect with equal options and
 * duration, so an inline definition does not restart a running effect. Its runner is the app's, wrapped so that Kapow
 * owns the timing, the reduced-motion fallback and the end state.
 */
internal class CustomChangeEffect<T : Any>(
    private val options: T,
    private val duration: Duration,
    private val runner: (T) -> KapowChangeRunner,
) : ChangeEffect() {
    override val cooldown: Duration get() = Duration.ZERO

    override fun createRunner(): ChangeRunner = CustomChangeRunner(runner(options), duration)

    override fun equals(other: Any?): Boolean =
        other is CustomChangeEffect<*> && options == other.options && duration == other.duration

    override fun hashCode(): Int = 31 * options.hashCode() + duration.hashCode()

    override fun toString(): String = "CustomChangeEffect($options, $duration)"
}

/**
 * Runs an app's [KapowChangeRunner] on one element. Kapow drives the progress from 0 to 1 over the duration, and under
 * reduced motion it draws the built-in brighten instead of calling the app, as every built-in effect does.
 */
internal class CustomChangeRunner(
    private val app: KapowChangeRunner,
    private val duration: Duration,
) : ChangeRunner() {
    private val progress = Animatable(0f)
    private val brighten = Animatable(0f)
    private var reduced = false
    private var active = false
    private var job: Job? = null

    override fun ContentDrawScope.drawEffect() {
        drawContent()
        // Read both animated values on every draw, not only while the effect runs. A draw that reads them is what
        // subscribes the element to the animations, so each frame of the animation redraws it.
        val frame = progress.value.coerceIn(0f, 1f)
        val alpha = brighten.value
        if (reduced) {
            if (alpha > 0f) drawRect(Color.White, alpha = alpha)
        } else if (active) {
            app.onFrame(frame, this)
        }
    }

    override fun fire(context: EffectContext) {
        job?.cancel()
        val millis = duration.at(context.speed).inWholeMilliseconds.toInt()
        job =
            context.scope.launch {
                reduced = context.isReducedMotion()
                if (reduced) {
                    if (!context.showsReducedStandIn()) return@launch
                    brighten.snapTo(0.5f)
                    brighten.animateTo(0f, tween(millis / 2))
                    return@launch
                }
                app.onStart()
                active = true
                try {
                    progress.snapTo(0f)
                    progress.animateTo(1f, tween(millis, easing = LinearEasing))
                } finally {
                    active = false
                    app.onEnd()
                }
            }
    }

    override fun stop() {
        job?.cancel()
        active = false
    }
}
