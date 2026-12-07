@file:Suppress("ktlint:standard:max-line-length")

package com.jantursky.kapow

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.jantursky.kapow.transitions.SHATTER_SEED
import java.lang.reflect.Method
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * The `DeprecationLevel.HIDDEN` overloads keep old binaries linking, so each must still produce what its old
 * signature produced. Kotlin source cannot call them, so the test finds them by reflection and calls the stub the
 * compiler makes for default arguments, which gives the old defaults. The expected effect is the primary overload
 * called with those defaults written out.
 *
 * Five overloads have no all-default form (a required argument or a composable body) and are tested by hand below
 * or named in [exceptions] with the reason.
 */
class CompatibilityOverloadsTest {
    private class Shim(
        val owner: Class<*>,
        val name: String,
        val arity: Int,
        val expected: () -> Any?,
    )

    private val shims =
        listOf(
            Shim(ChangeEffect.Companion::class.java, "spray", 2) {
                ChangeEffect.spray(
                    ParticleContent.shape(),
                    11,
                    ParticlePhysics.Default,
                    TransformOrigin.Center,
                    -30f..30f,
                    0,
                )
            },
            Shim(
                ChangeEffect.Companion::class.java,
                "rise",
                1,
            ) { ChangeEffect.rise(ParticleContent.text("+1"), Dp.Unspecified) },
            Shim(ChangeEffect.Companion::class.java, "shine", 3) {
                ChangeEffect.shine(45f, 1.seconds, Color.White, FastOutSlowInEasing)
            },
            Shim(ChangeEffect.Companion::class.java, "pulse", 4) {
                ChangeEffect.pulse(RectangleShape, Color(0xFF6B62F2), PulseStyle.Stroke(), 1, null)
            },
            Shim(ChangeEffect.Companion::class.java, "glow", 10) {
                ChangeEffect.glow(
                    Color(0xFF6B62F2),
                    16.dp,
                    RectangleShape,
                    1f,
                    0.dp,
                    DpOffset.Zero,
                    0f,
                    null,
                    null,
                    1.5f,
                    false,
                )
            },
            Shim(
                ChangeEffect.Companion::class.java,
                "glow",
                3,
            ) { ChangeEffect.glow(Color(0xFF6B62F2), 16.dp, RectangleShape, 1f) },
            Shim(
                ChangeEffect.Companion::class.java,
                "spin",
                2,
            ) { ChangeEffect.spin(SpinAxis.Y, SpinRate.Default, null) },
            Shim(ChangeEffect.Companion::class.java, "ripple", 4) {
                ChangeEffect.ripple(Color(0x66FFFFFF), RectangleShape, TransformOrigin.Center, 600.milliseconds, 1)
            },
            Shim(ChangeEffect.Companion::class.java, "flash", 2) {
                ChangeEffect.flash(Color.White, 400.milliseconds, 0.85f, BlendMode.SrcAtop)
            },
            Shim(ChangeEffect.Companion::class.java, "burst", 2) { ChangeEffect.burst(Color(0xFFFFB547), 12, 1f) },
            Shim(ChangeEffect.Companion::class.java, "speedLines", 2) {
                ChangeEffect.speedLines(Color(0xFF6B62F2), 12, Dp.Unspecified)
            },
            Shim(
                ChangeEffect.Companion::class.java,
                "sparkle",
                2,
            ) { ChangeEffect.sparkle(Color.White, 6, Dp.Unspecified) },
            Shim(ChangeEffect.Companion::class.java, "fireworks", 2) {
                ChangeEffect.fireworks(ParticleContent.DefaultColors, 28, 100.dp)
            },
            Shim(ChangeEffect.Companion::class.java, "confettiPop", 2) {
                ChangeEffect.confettiPop(ParticleContent.DefaultColors, 28, ParticlePhysics.Default)
            },
            Shim(ChangeEffect.Companion::class.java, "trace", 4) {
                ChangeEffect.trace(RectangleShape, Color(0xFF6B62F2), 3.dp, 1.seconds, 0.4f)
            },
            Shim(ChangeEffect.Companion::class.java, "strike", 3) {
                ChangeEffect.strike(Color(0xFF6B62F2), 2.dp, 600.milliseconds, StrikeDirection.Reading)
            },
            Shim(
                ChangeEffect.Companion::class.java,
                "stamp",
                2,
            ) { ChangeEffect.stamp(1.3f, Color(0xFFB0B0B0), 560.milliseconds) },
            Shim(
                ChangeEffect.Companion::class.java,
                "glitch",
                2,
            ) { ChangeEffect.glitch(300.milliseconds, 6.dp, 0.08f..0.3f) },
            Shim(ConditionalEffect.Companion::class.java, "glow", 7) {
                ConditionalEffect.glow(Color(0xFF6B62F2), 16.dp, RectangleShape, 0.7f, 0f, 2.seconds, 0.25f, false)
            },
            Shim(ConditionalEffect.Companion::class.java, "glow", 3) {
                ConditionalEffect.glow(Color(0xFF6B62F2), 16.dp, RectangleShape, 0.7f)
            },
            Shim(ConditionalEffect.Companion::class.java, "pushDown", 1) { ConditionalEffect.pushDown(0.95f, 0.6f) },
            Shim(
                ConditionalEffect.Companion::class.java,
                "smoke",
                1,
            ) { ConditionalEffect.smoke(Color(0xFF8A8A8A), 1f) },
            Shim(ConditionalEffect.Companion::class.java, "borderBeam", 5) {
                ConditionalEffect.borderBeam(Color(0xFF6B62F2), 2.dp, RectangleShape, 0.25f, 2.seconds, null)
            },
            Shim(ConditionalEffect.Companion::class.java, "marchingAnts", 7) {
                ConditionalEffect.marchingAnts(Color.White, Color.Black, 2.dp, RectangleShape, 6.dp, 4.dp, 24.dp, null)
            },
            Shim(ConditionalEffect.Companion::class.java, "rainbowBorder", 4) {
                ConditionalEffect.rainbowBorder(ConditionalEffect.RainbowColors, 3.dp, RectangleShape, 3.seconds, true)
            },
            Shim(ConditionalEffect.Companion::class.java, "sparkles", 3) {
                ConditionalEffect.sparkles(
                    listOf(Color(0xFFFFF1C2), Color(0xFFFFB547)),
                    18.dp,
                    4,
                    0.8f..1.3f,
                )
            },
            Shim(ConditionalEffect.Companion::class.java, "orbit", 4) {
                ConditionalEffect.orbit(ParticleContent.DefaultColors, 3, 8.dp, 2.5.seconds, 1.6f)
            },
            Shim(
                ConditionalEffect.Companion::class.java,
                "bubbles",
                2,
            ) { ConditionalEffect.bubbles(Color(0xFF9ED8FF), 10.dp, 1f) },
            Shim(ConditionalEffect.Companion::class.java, "flame", 2) {
                ConditionalEffect.flame(ConditionalEffect.FlameColors, 40.dp, null)
            },
            Shim(ConditionalEffect.Companion::class.java, "grayscale", 1) { ConditionalEffect.grayscale(1f, null) },
            Shim(ConditionalEffect.Companion::class.java, "spotlight", 4) {
                ConditionalEffect.spotlight(Color(0x99000000), RectangleShape, 8.dp, 24.dp, 0.dp)
            },
            Shim(ProgressEffect.Companion::class.java, "shine", 2) { ProgressEffect.shine(45f, Color.White, 0.6f) },
            Shim(ProgressEffect.Companion::class.java, "glow", 5) {
                ProgressEffect.glow(Color(0xFF6B62F2), 16.dp, RectangleShape, null, null, false)
            },
            Shim(ProgressEffect.Companion::class.java, "glow", 3) {
                ProgressEffect.glow(Color(0xFF6B62F2), 16.dp, RectangleShape, null)
            },
            Shim(ProgressEffect.Companion::class.java, "iris", 1) { ProgressEffect.iris(TransformOrigin.Center, 0.dp) },
            Shim(ProgressEffect.Companion::class.java, "fill", 2) {
                ProgressEffect.fill(Color(0x993D7BFF), 4.dp, FillDirection.Up)
            },
            Shim(ProgressEffect.Companion::class.java, "trace", 3) {
                ProgressEffect.trace(RectangleShape, Color(0xFF6B62F2), 3.dp, null)
            },
            Shim(
                KapowEnter.Companion::class.java,
                "iris",
                2,
            ) { KapowEnter.iris(TransformOrigin.Center, 450.milliseconds, 0.dp) },
            Shim(KapowEnter.Companion::class.java, "clock", 2) {
                KapowEnter.clock(TransformOrigin.Center, 450.milliseconds, 0.dp, false)
            },
            Shim(KapowEnter.Companion::class.java, "wipe", 2) { KapowEnter.wipe(0f, 450.milliseconds, 0.dp) },
            Shim(KapowEnter.Companion::class.java, "glare", 3) {
                KapowEnter.glare(45f, Color.White, 450.milliseconds, 0.dp, Dp.Unspecified, 1f)
            },
            Shim(KapowEnter.Companion::class.java, "blinds", 4) {
                KapowEnter.blinds(10.dp, BlindsOrientation.Horizontal, false, 450.milliseconds, null, 1f, false)
            },
            Shim(KapowEnter.Companion::class.java, "anvil", 1) {
                KapowEnter.anvil(1400.milliseconds, Dp.Unspecified, 1f, Color(0xFFB0B0B0), 6)
            },
            Shim(KapowEnter.Companion::class.java, "pop", 2) {
                KapowEnter.pop(Color(0xFF6B62F2), 1200.milliseconds, 1f, 1, 12, ParticlePhysics.Default)
            },
            Shim(KapowEnter.Companion::class.java, "dissolve", 2) {
                KapowEnter.dissolve(12.dp, 600.milliseconds, CellShape.Square, 0f, DEFAULT_DISSOLVE_SEED)
            },
            Shim(KapowEnter.Companion::class.java, "curtain", 2) {
                KapowEnter.curtain(BlindsOrientation.Vertical, 450.milliseconds, 0.5f)
            },
            Shim(KapowEnter.Companion::class.java, "shapeIris", 3) {
                KapowEnter.shapeIris(StarShape(), TransformOrigin.Center, 600.milliseconds, 0f, 1f)
            },
            Shim(KapowEnter.Companion::class.java, "checker", 2) {
                KapowEnter.checker(24.dp, 600.milliseconds, CheckerOrder.Together, DEFAULT_CHECKER_SEED)
            },
            Shim(KapowEnter.Companion::class.java, "tear", 3) {
                KapowEnter.tear(0f, 12.dp, 500.milliseconds, 0.4f, DEFAULT_TEAR_RIM)
            },
            Shim(KapowEnter.Companion::class.java, "blob", 2) {
                KapowEnter.blob(TransformOrigin.Center, 600.milliseconds, 9, 0.25f, 53)
            },
            Shim(
                KapowExit.Companion::class.java,
                "iris",
                2,
            ) { KapowExit.iris(TransformOrigin.Center, 450.milliseconds, 0.dp) },
            Shim(KapowExit.Companion::class.java, "clock", 2) {
                KapowExit.clock(TransformOrigin.Center, 450.milliseconds, 0.dp, false)
            },
            Shim(KapowExit.Companion::class.java, "wipe", 2) { KapowExit.wipe(0f, 450.milliseconds, 0.dp) },
            Shim(KapowExit.Companion::class.java, "glare", 3) {
                KapowExit.glare(45f, Color.White, 450.milliseconds, 0.dp, Dp.Unspecified, 1f)
            },
            Shim(KapowExit.Companion::class.java, "blinds", 4) {
                KapowExit.blinds(10.dp, BlindsOrientation.Horizontal, false, 450.milliseconds, null, 1f, false)
            },
            Shim(KapowExit.Companion::class.java, "poof", 2) {
                KapowExit.poof(Color(0xFFC2C2C2), 400.milliseconds, 10, 28.dp, null)
            },
            Shim(KapowExit.Companion::class.java, "dissolve", 2) {
                KapowExit.dissolve(12.dp, 600.milliseconds, CellShape.Square, 0f, DEFAULT_DISSOLVE_SEED)
            },
            Shim(KapowExit.Companion::class.java, "curtain", 2) {
                KapowExit.curtain(BlindsOrientation.Vertical, 450.milliseconds, 0.5f)
            },
            Shim(KapowExit.Companion::class.java, "shapeIris", 3) {
                KapowExit.shapeIris(StarShape(), TransformOrigin.Center, 600.milliseconds, 0f, 1f)
            },
            Shim(KapowExit.Companion::class.java, "checker", 2) {
                KapowExit.checker(24.dp, 600.milliseconds, CheckerOrder.Together, DEFAULT_CHECKER_SEED)
            },
            Shim(KapowExit.Companion::class.java, "tear", 3) {
                KapowExit.tear(0f, 12.dp, 500.milliseconds, 0.4f, DEFAULT_TEAR_RIM)
            },
            Shim(KapowExit.Companion::class.java, "blob", 2) {
                KapowExit.blob(TransformOrigin.Center, 600.milliseconds, 9, 0.25f, 53)
            },
            Shim(KapowExit.Companion::class.java, "shatter", 2) {
                KapowExit.shatter(24, 900.milliseconds, 1f, 1f, TransformOrigin.Center, SHATTER_SEED)
            },
            Shim(KapowExit.Companion::class.java, "disintegrate", 2) {
                KapowExit.disintegrate(Color.Unspecified, 1500.milliseconds, 3.dp, 0f)
            },
        )

    /** Hidden overloads this test does not call, with the reason. Each is a single call to its primary overload. */
    private val exceptions =
        mapOf(
            "KapowCounterKt.KapowCounter/-1" to
                "composable: needs a composition, and its body is one call with announce = Off",
            "KapowTypewriterKt.KapowTypewriter/-1" to
                "composable: needs a composition, and its body is one call with announce = Off",
        )

    private val classes: List<Class<*>> =
        listOf(
            ChangeEffect.Companion::class.java,
            ConditionalEffect.Companion::class.java,
            ProgressEffect.Companion::class.java,
            KapowEnter.Companion::class.java,
            KapowExit.Companion::class.java,
            Class.forName("com.jantursky.kapow.EffectModifiersKt"),
            Class.forName("com.jantursky.kapow.KapowSkeletonKt"),
            Class.forName("com.jantursky.kapow.KapowCounterKt"),
            Class.forName("com.jantursky.kapow.KapowTypewriterKt"),
        )

    private fun Class<*>.hiddenMethods(): List<Method> =
        declaredMethods.filter { m ->
            m.isSynthetic && '$' !in m.name && m.getAnnotation(Deprecated::class.java)?.level == DeprecationLevel.HIDDEN
        }

    private fun Class<*>.hidden(
        name: String,
        arity: Int,
    ): Method {
        // A composable also takes the composer and two bit masks, so its parameter count is not its arity.
        val found =
            hiddenMethods().filter {
                (it.name == name || it.name.startsWith("$name-")) &&
                    (arity < 0 || it.parameterCount - receiverCount(it) == arity)
            }
        assertEquals(1, found.size, "one hidden $name with $arity parameters in $simpleName")
        return found.single()
    }

    // Companion functions are instance methods; top-level extensions take the receiver as the first argument.
    private fun receiverCount(method: Method): Int =
        if (java.lang.reflect.Modifier
                .isStatic(method.modifiers)
        ) {
            1
        } else {
            0
        }

    private fun Class<*>.invokeDefaults(
        hidden: Method,
        arity: Int,
    ): Any? {
        val stub = declaredMethods.single { it.name == hidden.name + "\$default" && it.parameterCount == arity + 3 }
        val args = stub.parameterTypes.map { type -> zero(type) }.toMutableList()
        args[0] = ownerInstance()
        args[args.size - 2] = (1 shl arity) - 1
        return stub.invoke(null, *args.toTypedArray())
    }

    private fun Class<*>.ownerInstance(): Any? =
        when (this) {
            ChangeEffect.Companion::class.java -> ChangeEffect.Companion
            ConditionalEffect.Companion::class.java -> ConditionalEffect.Companion
            ProgressEffect.Companion::class.java -> ProgressEffect.Companion
            KapowEnter.Companion::class.java -> KapowEnter.Companion
            KapowExit.Companion::class.java -> KapowExit.Companion
            else -> null
        }

    private fun zero(type: Class<*>): Any? =
        when (type) {
            java.lang.Long.TYPE -> 0L
            java.lang.Float.TYPE -> 0f
            java.lang.Double.TYPE -> 0.0
            java.lang.Integer.TYPE -> 0
            java.lang.Boolean.TYPE -> false
            else -> null
        }

    @Test
    fun everyHiddenOverloadEqualsItsPrimaryWithTheOldDefaults() {
        for (shim in shims) {
            val method = shim.owner.hidden(shim.name, shim.arity)
            val actual = shim.owner.invokeDefaults(method, shim.arity)
            assertNotNull(actual, "${shim.name}/${shim.arity}")
            assertEquals(shim.expected(), actual, "${shim.owner.simpleName}.${shim.name}/${shim.arity}")
        }
    }

    @Test
    fun theTableNamesEveryHiddenOverload() {
        val found = classes.flatMap { c -> c.hiddenMethods().map { c to it } }
        val known = shims.size + manual.size + exceptions.size
        assertEquals(known, found.size, "a hidden overload is missing from this test, or one was removed")
    }

    private val manual =
        listOf("ConditionalEffect.repeat/2", "EffectModifiersKt.changeEffect/4", "KapowSkeletonKt.kapowSkeleton/9")

    // Duration and Color are inline classes, so reflection passes their raw longs.
    private fun raw(duration: Duration): Long =
        Duration::class.java.getDeclaredMethod("unbox-impl").invoke(duration) as Long

    private fun raw(color: Color): Long = color.value.toLong()

    @Test
    fun repeatKeepsAnInitialDelayOfZero() {
        val owner = ConditionalEffect.Companion::class.java
        val method = owner.hidden("repeat", 2)
        val effect = ChangeEffect.spray()
        val actual = method.invoke(ConditionalEffect.Companion, effect, raw(2.seconds))
        assertEquals(ConditionalEffect.repeat(effect, 2.seconds, Duration.ZERO), actual)
    }

    @Test
    fun theHiddenChangeEffectModifierKeepsPlayOnStartOff() {
        val method = Class.forName("com.jantursky.kapow.EffectModifiersKt").hidden("changeEffect", 4)
        val effect = ChangeEffect.spray()
        val actual = method.invoke(null, Modifier, 1, effect, true, KapowFeedbackEvent.Success)
        assertEquals(Modifier.changeEffect(1, effect, true, KapowFeedbackEvent.Success, false), actual)
    }

    @Test
    fun theHiddenSkeletonModifierHasNoFinishedCallback() {
        val method = Class.forName("com.jantursky.kapow.KapowSkeletonKt").hidden("kapowSkeleton", 9)
        val shape = RoundedCornerShape(8.dp)
        val color = Color(0xFFD9DCE3)
        val shimmerColor = Color.White
        val actual =
            method.invoke(
                null,
                Modifier,
                true,
                shape,
                raw(color),
                true,
                raw(shimmerColor),
                20f,
                raw(1500.milliseconds),
                raw(300.milliseconds),
                FastOutSlowInEasing,
            )
        assertEquals(
            Modifier.kapowSkeleton(
                true,
                shape,
                color,
                true,
                shimmerColor,
                20f,
                1500.milliseconds,
                300.milliseconds,
                FastOutSlowInEasing,
                null,
            ),
            actual,
        )
    }

    @Test
    fun theExceptionsAreStillHidden() {
        for (key in exceptions.keys) {
            val (cls, rest) = key.split(".", limit = 2)
            val (name, arity) = rest.split("/")
            Class.forName("com.jantursky.kapow.$cls").hidden(name, arity.toInt())
        }
    }
}
