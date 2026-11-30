package com.jantursky.kapow

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.BlendMode
import com.jantursky.kapow.internal.requireArg

/** Where [ParticlePhysics] starts particles, centered on the effect's own origin and sized to the element. */
@Immutable
public sealed class EmissionArea {
    /** Every particle starts at the origin. */
    public data object Point : EmissionArea()

    /** Particles start spread along one edge of the element. */
    public data class Edge(
        /** The side the particles start along. */
        val side: EdgeSide,
    ) : EmissionArea()

    /** Particles start anywhere inside the element's bounds. */
    public data object Rect : EmissionArea()
}

/** A side of an element, for [EmissionArea.Edge]. [Start] and [End] follow the layout direction. */
public enum class EdgeSide { Top, Bottom, Start, End }

/** How a particle effect picks the color of each particle from its list. */
public enum class ColorPick {
    /** The colors in order, starting over after the last. */
    Sequential,

    /** A random color for each particle, from the effect's seed. */
    Random,
}

/**
 * How the particles of an effect launch and move. Every part is optional: a part left out keeps the effect's own
 * value, so `ParticlePhysics.Default` changes nothing. Parts an effect has no use for are ignored; its
 * documentation says which. Angles are in degrees clockwise from pointing right, so -90 is straight up.
 *
 * ```
 * ChangeEffect.spray(physics = ParticlePhysics.of(direction = -90f, spread = 40f, gravity = 600f))
 * ```
 */
@Immutable
public class ParticlePhysics internal constructor(
    internal val direction: Float?,
    internal val spread: Float?,
    internal val speed: ClosedFloatingPointRange<Float>?,
    internal val gravity: Float?,
    internal val drag: Float?,
    internal val lifetime: ClosedFloatingPointRange<Float>?,
    internal val size: ClosedFloatingPointRange<Float>?,
    internal val spin: ClosedFloatingPointRange<Float>?,
    internal val startScale: Float?,
    internal val endScale: Float?,
    internal val fade: Easing?,
    internal val emission: EmissionArea?,
    internal val blendMode: BlendMode?,
    internal val colorPick: ColorPick?,
) {
    /** Whether [other] has the same settings. */
    override fun equals(other: Any?): Boolean =
        other is ParticlePhysics &&
            direction == other.direction &&
            spread == other.spread &&
            speed == other.speed &&
            gravity == other.gravity &&
            drag == other.drag &&
            lifetime == other.lifetime &&
            size == other.size &&
            spin == other.spin &&
            startScale == other.startScale &&
            endScale == other.endScale &&
            fade == other.fade &&
            emission == other.emission &&
            blendMode == other.blendMode &&
            colorPick == other.colorPick

    /** A hash of the settings, consistent with [equals]. */
    override fun hashCode(): Int =
        listOf(
            direction,
            spread,
            speed,
            gravity,
            drag,
            lifetime,
            size,
            spin,
            startScale,
            endScale,
            fade,
            emission,
            blendMode,
            colorPick,
        ).hashCode()

    /** The settings as text. */
    override fun toString(): String =
        "ParticlePhysics(direction=$direction, spread=$spread, speed=$speed, gravity=$gravity, drag=$drag, " +
            "lifetime=$lifetime, size=$size, spin=$spin, startScale=$startScale, endScale=$endScale, fade=$fade, " +
            "emission=$emission, blendMode=$blendMode, colorPick=$colorPick)"

    /**
     * A copy with the given parts changed. A part left out keeps this value's setting. A part cannot be cleared back
     * to unset this way; use [of] to build one from scratch.
     */
    public fun copy(
        direction: Float? = this.direction,
        spread: Float? = this.spread,
        speed: ClosedFloatingPointRange<Float>? = this.speed,
        gravity: Float? = this.gravity,
        drag: Float? = this.drag,
        lifetime: ClosedFloatingPointRange<Float>? = this.lifetime,
        size: ClosedFloatingPointRange<Float>? = this.size,
        spin: ClosedFloatingPointRange<Float>? = this.spin,
        startScale: Float? = this.startScale,
        endScale: Float? = this.endScale,
        fade: Easing? = this.fade,
        emission: EmissionArea? = this.emission,
        blendMode: BlendMode? = this.blendMode,
        colorPick: ColorPick? = this.colorPick,
    ): ParticlePhysics =
        of(
            direction = direction,
            spread = spread,
            speed = speed,
            gravity = gravity,
            drag = drag,
            lifetime = lifetime,
            size = size,
            spin = spin,
            startScale = startScale,
            endScale = endScale,
            fade = fade,
            emission = emission,
            blendMode = blendMode,
            colorPick = colorPick,
        )

    /** A value that takes each part from [other] where [other] sets it, and keeps this value's part elsewhere. */
    public fun merge(other: ParticlePhysics): ParticlePhysics =
        copy(
            direction = other.direction ?: direction,
            spread = other.spread ?: spread,
            speed = other.speed ?: speed,
            gravity = other.gravity ?: gravity,
            drag = other.drag ?: drag,
            lifetime = other.lifetime ?: lifetime,
            size = other.size ?: size,
            spin = other.spin ?: spin,
            startScale = other.startScale ?: startScale,
            endScale = other.endScale ?: endScale,
            fade = other.fade ?: fade,
            emission = other.emission ?: emission,
            blendMode = other.blendMode ?: blendMode,
            colorPick = other.colorPick ?: colorPick,
        )

    /** The ready-made [ParticlePhysics] values. */
    public companion object {
        /** Every part left to the effect. */
        public val Default: ParticlePhysics = of()

        /** Particles launch upward in a narrow cone and fall back under gravity. */
        public val Fountain: ParticlePhysics =
            of(direction = -90f, spread = 30f, speed = 200f..400f, gravity = 600f)

        /** Particles burst out in every direction and slow down quickly. */
        public val Explode: ParticlePhysics =
            of(direction = 0f, spread = 360f, speed = 250f..500f, drag = 0.4f)

        /** Particles drift upward slowly and keep rising, like bubbles or embers. */
        public val Float: ParticlePhysics =
            of(direction = -90f, spread = 60f, speed = 20f..50f, gravity = -40f, drag = 0.8f)

        /**
         * @param direction the middle of the launch cone.
         * @param spread the width of the launch cone, from 0 (all one way) to 360 (every way).
         * @param speed the launch speed range, in dp per second.
         * @param gravity how fast particles accelerate downward, in dp per second squared. Negative floats up.
         * @param drag the fraction of speed kept after one second, from just above 0 to 1 (none).
         * @param lifetime how long a particle lives, in seconds, as a range.
         * @param size a factor on the effect's own particle sizes, as a range. 1..1 keeps them.
         * @param spin the turning speed range, in degrees per second.
         * @param startScale the size factor at birth, 0 or more. Particles grow or shrink to [endScale].
         * @param endScale the size factor at the end of life, 0 or more.
         * @param fade maps life progress (0 to 1) to how far the particle has faded (0 visible, 1 gone).
         * @param emission where particles start.
         * @param blendMode how particles blend with what is behind them.
         * @param colorPick how a color is chosen for each particle.
         */
        public fun of(
            direction: Float? = null,
            spread: Float? = null,
            speed: ClosedFloatingPointRange<Float>? = null,
            gravity: Float? = null,
            drag: Float? = null,
            lifetime: ClosedFloatingPointRange<Float>? = null,
            size: ClosedFloatingPointRange<Float>? = null,
            spin: ClosedFloatingPointRange<Float>? = null,
            startScale: Float? = null,
            endScale: Float? = null,
            fade: Easing? = null,
            emission: EmissionArea? = null,
            blendMode: BlendMode? = null,
            colorPick: ColorPick? = null,
        ): ParticlePhysics {
            requireArg(spread == null || spread in 0f..360f, "spread", "be between 0 and 360", spread)
            requireArg(speed == null || speed.start >= 0f, "speed", "not be negative", speed)
            requireArg(drag == null || (drag > 0f && drag <= 1f), "drag", "be above 0 and at most 1", drag)
            requireArg(lifetime == null || lifetime.start > 0f, "lifetime", "be positive", lifetime)
            requireArg(size == null || size.start >= 0f, "size", "not be negative", size)
            requireArg(startScale == null || startScale >= 0f, "startScale", "not be negative", startScale)
            requireArg(endScale == null || endScale >= 0f, "endScale", "not be negative", endScale)
            return ParticlePhysics(
                direction,
                spread,
                speed,
                gravity,
                drag,
                lifetime,
                size,
                spin,
                startScale,
                endScale,
                fade,
                emission,
                blendMode,
                colorPick,
            )
        }
    }
}
