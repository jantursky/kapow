package com.jantursky.kapow.effects

import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import com.jantursky.kapow.ChangeEffect
import com.jantursky.kapow.ChangePlan
import com.jantursky.kapow.internal.ChangeRunner
import com.jantursky.kapow.internal.EffectContext
import com.jantursky.kapow.internal.ScopedContext
import com.jantursky.kapow.internal.awaitFrameTime
import com.jantursky.kapow.plan
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Plays the links of a [ChangeEffect.Chain]. The stages run one after another, and the links of a stage start
 * together. A stage ends when its first link has finished. A new fire cancels the run in progress, so the chain
 * starts again from its first stage.
 */
internal class ChainRunner(
    definition: List<List<ChangeEffect>>,
) : ChangeRunner() {
    private class Link(
        val plan: ChangePlan,
        val runner: ChangeRunner,
    )

    private val stages: List<List<Link>> =
        definition.map { stage ->
            stage.map { effect -> effect.plan().let { Link(it, it.effect.createRunner()) } }
        }
    private val links: List<Link> = stages.flatten()
    private var run: Job? = null

    override val needsLayer: Boolean get() = links.any { it.runner.needsLayer }

    override fun DrawScope.configureLayer(layer: GraphicsLayer) {
        for (link in links) {
            if (link.runner.needsLayer) with(link.runner) { configureLayer(layer) }
        }
    }

    override fun ContentDrawScope.drawEffect() {
        links.forEachIndexed { index, link ->
            // Only the first link draws the element itself; the rest draw their overlays on top of it.
            val scope = if (index == 0) this else OverlayScope(this)
            with(link.runner) { scope.drawEffect() }
        }
    }

    override fun attach(context: EffectContext) {
        for (link in links) link.runner.attach(context)
    }

    override fun stop() {
        run?.cancel()
        run = null
        for (link in links) link.runner.stop()
    }

    override fun fire(context: EffectContext) {
        run?.cancel()
        val value = changedValue
        run =
            context.scope.launch {
                for (stage in stages) {
                    val started =
                        stage.map { link ->
                            launch {
                                // The link's own launches go into this scope, so it has finished when the scope has.
                                coroutineScope {
                                    awaitFrameTime(link.plan.delay)
                                    link.runner.changedValue = value
                                    link.plan
                                        .limitedTo(context.maxFlashesPerSecond)
                                        .play(link.runner, ScopedContext(context, this))
                                }
                            }
                        }
                    started.first().join()
                }
            }
    }
}

/** A content scope whose [drawContent] does nothing, so an overlay draws over the element without drawing it again. */
private class OverlayScope(
    private val content: ContentDrawScope,
) : ContentDrawScope by content {
    override fun drawContent() = Unit
}
