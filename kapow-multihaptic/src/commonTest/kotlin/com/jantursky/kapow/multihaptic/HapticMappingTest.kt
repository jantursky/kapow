package com.jantursky.kapow.multihaptic

import com.jantursky.kapow.KapowFeedbackEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class HapticMappingTest {
    private val builtIn =
        listOf(
            KapowFeedbackEvent.Selection,
            KapowFeedbackEvent.ImpactLight,
            KapowFeedbackEvent.ImpactMedium,
            KapowFeedbackEvent.ImpactHeavy,
            KapowFeedbackEvent.Success,
            KapowFeedbackEvent.Warning,
            KapowFeedbackEvent.Error,
        )

    @Test
    fun everyBuiltInEventVibrates() {
        for (event in builtIn) assertNotNull(hapticEffectFor(event), "$event")
    }

    @Test
    fun eventsFeelDifferent() {
        val effects = builtIn.map { hapticEffectFor(it)!!.primitives }
        assertEquals(effects.size, effects.toSet().size)
    }

    @Test
    fun notificationsAreSequences() {
        assertEquals(1, hapticEffectFor(KapowFeedbackEvent.ImpactHeavy)!!.primitives.size)
        assertEquals(2, hapticEffectFor(KapowFeedbackEvent.Success)!!.primitives.size)
        assertEquals(3, hapticEffectFor(KapowFeedbackEvent.Error)!!.primitives.size)
    }

    @Test
    fun customEventsAreLeftToTheApp() {
        assertNull(hapticEffectFor(KapowFeedbackEvent.Custom("confetti")))
    }

    private val heavy = hapticEffectFor(KapowFeedbackEvent.ImpactHeavy)!!

    @Test
    fun anOverrideReplacesOneBuiltInEventAndLeavesTheRest() {
        val overrides = { event: KapowFeedbackEvent -> if (event == KapowFeedbackEvent.Selection) heavy else null }
        assertEquals(heavy, resolveHaptic(KapowFeedbackEvent.Selection, overrides))
        assertEquals(hapticEffectFor(KapowFeedbackEvent.Success), resolveHaptic(KapowFeedbackEvent.Success, overrides))
    }

    @Test
    fun anOverrideCanMapACustomEvent() {
        val coin = KapowFeedbackEvent.Custom("coin")
        val overrides = { event: KapowFeedbackEvent -> if (event == coin) heavy else null }
        assertEquals(heavy, resolveHaptic(coin, overrides))
        assertNull(resolveHaptic(KapowFeedbackEvent.Custom("other"), overrides))
    }

    @Test
    fun noOverridesKeepEveryBuiltInMapping() {
        for (event in builtIn) assertEquals(hapticEffectFor(event), resolveHaptic(event) { null }, "$event")
    }
}
