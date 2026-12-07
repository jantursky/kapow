package com.jantursky.kapow

import androidx.compose.ui.graphics.Color
import com.jantursky.kapow.transitions.createRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/**
 * Builds one or more effects of every family through the public factories and makes a runner from each, on every
 * target. It draws nothing, because the wasm and iOS test runs have no UI test runtime; it catches a factory,
 * argument check or runner constructor that fails on one platform only.
 */
class FamilySmokeTest {
    private val changeEffects =
        listOf(
            ChangeEffect.spray(),
            ChangeEffect.burst(),
            ChangeEffect.confettiPop(),
            ChangeEffect.fireworks(),
            ChangeEffect.flash(),
            ChangeEffect.glitch(),
            ChangeEffect.glow(),
            ChangeEffect.hearts(),
            ChangeEffect.jump(),
            ChangeEffect.pulse(),
            ChangeEffect.ripple(),
            ChangeEffect.rise(),
            ChangeEffect.shake(),
            ChangeEffect.shine(),
            ChangeEffect.sparkle(),
            ChangeEffect.speedLines(),
            ChangeEffect.spin(),
            ChangeEffect.stamp(),
            ChangeEffect.strike(),
            ChangeEffect.trace(),
            ChangeEffect.sequence(ChangeEffect.spray(), ChangeEffect.shine()),
            ChangeEffect
                .spray()
                .times(2)
                .cooldown(1.seconds)
                .speed(2f),
        )

    private val conditionalEffects =
        listOf(
            ConditionalEffect.borderBeam(),
            ConditionalEffect.breathe(),
            ConditionalEffect.bubbles(),
            ConditionalEffect.confettiRain(),
            ConditionalEffect.flame(),
            ConditionalEffect.glow(),
            ConditionalEffect.grayscale(),
            ConditionalEffect.marchingAnts(),
            ConditionalEffect.orbit(listOf(Color.Red)),
            ConditionalEffect.ping(),
            ConditionalEffect.pushDown(),
            ConditionalEffect.rainbowBorder(),
            ConditionalEffect.repeat(ChangeEffect.spray(), every = 2.seconds),
            ConditionalEffect.shimmer(),
            ConditionalEffect.smoke(),
            ConditionalEffect.sparkles(),
            ConditionalEffect.spotlight(),
        )

    private val progressEffects =
        listOf(
            ProgressEffect.fill(),
            ProgressEffect.glow(),
            ProgressEffect.iris(),
            ProgressEffect.shine(),
            ProgressEffect.trace(),
        )

    // The Android host run has no Android framework, so a runner that builds a Paint when it is made reports a method
    // as "not mocked". That is the test environment, not a defect, and nothing else is let through.
    private fun make(block: () -> Unit): Boolean {
        try {
            block()
            return true
        } catch (e: RuntimeException) {
            if (e.message?.contains("not mocked") == true) return false
            throw e
        }
    }

    @Test
    fun everyChangeEffectMakesARunner() {
        val unmocked = changeEffects.count { !make { it.plan().effect.createRunner() } }
        assertEquals(22, changeEffects.size)
        assertTrue(unmocked <= 1, "only the glitch builds Android paints when made, not $unmocked effects")
    }

    @Test
    fun everyConditionalEffectMakesARunner() {
        for (effect in conditionalEffects) effect.createRunner()
    }

    @Test
    fun everyProgressEffectMakesARunner() {
        for (effect in progressEffects) effect.createRunner()
    }

    @Test
    fun transitionsMakeRunnersWithAndWithoutReducedMotion() {
        val enter =
            listOf(KapowEnter.iris(), KapowEnter.clock(), KapowEnter.wipe(), KapowEnter.pop(), KapowEnter.anvil())
        val exit = listOf(KapowExit.iris(), KapowExit.poof(), KapowExit.shatter(), KapowExit.disintegrate())
        for (e in enter) for (x in exit) for (reduced in listOf(false, true)) createRunner(e.kind, x.kind, reduced)
    }
}
