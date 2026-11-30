package com.jantursky.kapow

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.jantursky.kapow.internal.requireArg
import kotlinx.coroutines.delay

/**
 * A row of a lazy list as [rememberKapowRows] reports it: an item that is shown, or an item that was removed and is
 * still playing its exit.
 */
@Immutable
public class KapowRow<out T> internal constructor(
    /** The key that identifies the item across changes. */
    public val key: Any,
    /** The item this row shows. For a removed row, the item as it was when it left. */
    public val item: T,
    internal val added: Boolean,
    internal val moveCount: Int,
    internal val removing: Boolean,
    internal val exit: KapowExit?,
)

/**
 * Remembers which rows of a list were added, moved or removed since the last composition. Keys must be unique.
 * An item removed while [removal] is set stays in the list, drawn with that exit, until the exit has finished.
 * Without [removal], removed items leave at once.
 *
 * ```
 * val rows = rememberKapowRows(messages, key = { it.id }, removal = KapowExit.poof())
 * LazyColumn {
 *     kapowItems(rows, added = ChangeEffect.sparkle(), moved = ChangeEffect.pulse()) { message ->
 *         Text(message.text)
 *     }
 * }
 * ```
 *
 * @param items the current items, in order.
 * @param key a non-null value per item that stays the same when the item moves, and differs from every other item's.
 * @param removal the exit a removed item plays, or null to remove it at once.
 * @param playOnFirst treats the items of the first composition as added, so they play the `added` effect too.
 */
@Composable
public fun <T> rememberKapowRows(
    items: List<T>,
    key: (T) -> Any?,
    removal: KapowExit? = null,
    playOnFirst: Boolean = false,
): List<KapowRow<T>> {
    val state = remember { RowsState<T>() }
    val rows = remember(items, state.tick.intValue, removal) { state.update(items, key, removal, playOnFirst) }
    for (ghost in state.ghosts.values) {
        key(ghost.key) {
            // The row leaves once its exit has finished. The exit's own delay is part of that time.
            LaunchedEffect(Unit) {
                delay(ghost.exit.delay + ghost.exit.duration)
                state.expire(ghost.key)
            }
        }
    }
    return rows
}

/**
 * Lays out [rows] as items of this list. Each item is keyed by its row, so it keeps its state when it moves. [added]
 * plays once when a row appears after the list was first shown, and [moved] plays once each time a row changes
 * position. A removed row plays its exit from [rememberKapowRows] before it leaves.
 *
 * @param added the effect for a row that was added. Null plays nothing.
 * @param moved the effect for a row that moved. Null plays nothing. Items also keep the placement animation of
 * `animateItem`.
 */
public fun <T> LazyListScope.kapowItems(
    rows: List<KapowRow<T>>,
    added: ChangeEffect? = null,
    moved: ChangeEffect? = null,
    itemContent: @Composable LazyItemScope.(T) -> Unit,
) {
    items(count = rows.size, key = { rows[it].key }) { index ->
        val row = rows[index]
        KapowLazyItem(row, added, moved) { itemContent(row.item) }
    }
}

/** One item of a [kapowItems] list: its placement, its effects and its exit. */
@Composable
internal fun <T> LazyItemScope.KapowLazyItem(
    row: KapowRow<T>,
    added: ChangeEffect?,
    moved: ChangeEffect?,
    content: @Composable () -> Unit,
) {
    var modifier: Modifier = Modifier.animateItem()
    // Played when the row is attached right after it was added, so an item that is recycled later does not replay it.
    if (added != null) modifier = modifier.changeEffect(Unit, added, playOnStart = row.added)
    if (moved != null) modifier = modifier.changeEffect(row.moveCount, moved)
    KapowAnimatedVisibility(
        visible = !row.removing,
        modifier = modifier,
        exit = row.exit ?: KapowExit.None,
    ) {
        content()
    }
}

/** What [rememberKapowRows] keeps between compositions. */
private class RowsState<T> {
    /** The rows shown in the last composition, in order. */
    var previous: List<Pair<Any, T>> = emptyList()
    var previousIndex: Map<Any, Int> = emptyMap()
    var hasComposed = false

    /** How many times each key has moved. A new value plays the moved effect once. */
    val moves = HashMap<Any, Int>()

    /** Rows that left and are still exiting, by key. */
    val ghosts = LinkedHashMap<Any, Ghost<T>>()

    /** Changed when a ghost finishes its exit, so the rows are composed again. */
    val tick = mutableIntStateOf(0)

    fun expire(key: Any) {
        ghosts.remove(key)
        tick.intValue++
    }

    fun update(
        items: List<T>,
        key: (T) -> Any?,
        removal: KapowExit?,
        playOnFirst: Boolean,
    ): List<KapowRow<T>> {
        val keys = items.map { item -> requireNotNull(key(item)) { "key must not be null, was $item" } }
        requireArg(keys.distinct().size == keys.size, "key", "be different for each item", keys)
        val index = HashMap<Any, Int>(keys.size)
        keys.forEachIndexed { i, k -> index[k] = i }

        // Items that left and have an exit to play become ghosts, at the position they had.
        if (removal != null) {
            previous.forEachIndexed { i, (k, item) ->
                if (k !in index && k !in ghosts) ghosts[k] = Ghost(k, item, i, removal)
            }
        }
        for (k in keys) ghosts.remove(k)

        // A row moved only if it is off the longest run of rows that kept their relative order. Rows shifted by an
        // insert or a removal above them did not move.
        for (k in movedKeys(keys, previousIndex)) moves[k] = (moves[k] ?: 0) + 1

        val shown =
            items.mapIndexed { i, item ->
                val k = keys[i]
                val before = previousIndex[k]
                KapowRow(
                    key = k,
                    item = item,
                    added = (hasComposed || playOnFirst) && before == null,
                    moveCount = moves[k] ?: 0,
                    removing = false,
                    exit = null,
                )
            }
        val rows = shown.toMutableList()
        for (ghost in ghosts.values.sortedBy { it.index }) {
            rows.add(minOf(ghost.index, rows.size), KapowRow(ghost.key, ghost.item, false, 0, true, ghost.exit))
        }

        previous = keys.zip(items)
        previousIndex = index
        hasComposed = true
        return rows
    }
}

/**
 * The keys that moved: those present before whose previous index is not part of the longest increasing run of
 * previous indices, read in the new order. Runs in O(n log n).
 */
private fun movedKeys(
    keys: List<Any>,
    previousIndex: Map<Any, Int>,
): Set<Any> {
    val kept = keys.filter { it in previousIndex }
    val seq = IntArray(kept.size) { previousIndex.getValue(kept[it]) }
    val tails = IntArray(seq.size)
    val prev = IntArray(seq.size) { -1 }
    var length = 0
    for (i in seq.indices) {
        var lo = 0
        var hi = length
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (seq[tails[mid]] < seq[i]) lo = mid + 1 else hi = mid
        }
        prev[i] = if (lo > 0) tails[lo - 1] else -1
        tails[lo] = i
        if (lo == length) length++
    }
    val stable = HashSet<Int>()
    var p = if (length > 0) tails[length - 1] else -1
    while (p >= 0) {
        stable += p
        p = prev[p]
    }
    return kept.indices.filter { it !in stable }.mapTo(HashSet()) { kept[it] }
}

private class Ghost<T>(
    val key: Any,
    val item: T,
    val index: Int,
    val exit: KapowExit,
)
