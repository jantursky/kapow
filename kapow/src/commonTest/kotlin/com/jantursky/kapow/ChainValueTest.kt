package com.jantursky.kapow

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ChainValueTest {
    private val spray = ChangeEffect.spray()
    private val hearts = ChangeEffect.hearts()
    private val glow = ChangeEffect.glow()

    @Test
    fun equalChainsAreEqual() {
        assertEquals(spray.then(hearts), spray.then(hearts))
        assertEquals(spray.together(hearts), spray.together(hearts))
    }

    @Test
    fun thenStartsANewStep() {
        assertEquals(ChangeEffect.Chain(listOf(listOf(spray), listOf(hearts))), spray.then(hearts))
    }

    @Test
    fun togetherJoinsTheCurrentStep() {
        assertEquals(ChangeEffect.Chain(listOf(listOf(spray, hearts))), spray.together(hearts))
        assertEquals(
            ChangeEffect.Chain(listOf(listOf(spray), listOf(hearts, glow))),
            spray.then(hearts).together(glow),
        )
    }

    @Test
    fun sequenceFoldsToThen() {
        assertEquals(spray.then(hearts).then(glow), ChangeEffect.sequence(spray, hearts, glow))
    }

    @Test
    fun sequenceNeedsAnEffect() {
        assertFailsWith<IllegalArgumentException> { ChangeEffect.sequence() }
    }
}
