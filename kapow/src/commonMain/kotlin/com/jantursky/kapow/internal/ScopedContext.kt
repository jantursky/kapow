package com.jantursky.kapow.internal

import kotlinx.coroutines.CoroutineScope

/**
 * The context of one run of an effect, with a [scope] of its own. Whatever the run launches goes into that scope, so
 * the run has finished when the scope has. Everything else is the delegate's.
 */
internal class ScopedContext(
    private val delegate: EffectContext,
    override val scope: CoroutineScope,
) : EffectContext by delegate
