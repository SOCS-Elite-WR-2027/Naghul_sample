package com.switchcontrol.app.scanner

import com.switchcontrol.app.domain.model.ScanStrategy

/** What the scanner currently highlights. */
data class ScanHighlight(
    val itemIndices: Set<Int> = emptySet(),
    val phase: ScanPhase = ScanPhase.ITEM,
    val row: Int = -1,
    val column: Int = -1
)

enum class ScanPhase { ITEM, ROW, COLUMN }

/**
 * A pure, UI-independent scanning sequence over `itemCount` options.
 *
 * Implementations only decide *what is highlighted* and *what a press selects*.
 * The timer, switch input and feedback live in the Compose controller, which
 * makes the algorithms easy to unit test on the JVM.
 */
interface ScanSequence {
    val itemCount: Int
    fun highlight(): ScanHighlight
    fun next()
    fun previous()

    /**
     * Handles a switch activation.
     * @return the item index to activate, or null when the press only entered a
     * sub-group (row-column scanning) or there is nothing to select.
     */
    fun select(): Int?
    fun reset()
    fun resize(newCount: Int)
}

/** Classic single-switch sequential scanning. */
class SequentialScanEngine(itemCount: Int) : ScanSequence {

    override var itemCount: Int = itemCount.coerceAtLeast(0)
        private set

    private var index: Int = 0

    override fun highlight(): ScanHighlight =
        if (itemCount == 0) ScanHighlight() else ScanHighlight(setOf(index), ScanPhase.ITEM)

    override fun next() {
        if (itemCount == 0) return
        index = (index + 1) % itemCount
    }

    override fun previous() {
        if (itemCount == 0) return
        index = (index - 1 + itemCount) % itemCount
    }

    override fun select(): Int? = if (itemCount == 0) null else index

    override fun reset() {
        index = 0
    }

    override fun resize(newCount: Int) {
        itemCount = newCount.coerceAtLeast(0)
        index = if (itemCount == 0) 0 else index.coerceIn(0, itemCount - 1)
    }
}

/**
 * Two-step row-column scanning: the scanner first walks rows, a press locks a
 * row, then it walks the items inside that row. Fewer presses are needed for
 * large grids, at the cost of a second step.
 */
class RowColumnScanEngine(itemCount: Int, columns: Int = 2) : ScanSequence {

    private var columns: Int = columns.coerceAtLeast(1)

    override var itemCount: Int = itemCount.coerceAtLeast(0)
        private set

    private var rows: List<IntRange> = buildRows()

    private var phase: ScanPhase = ScanPhase.ROW
    private var row: Int = 0
    private var column: Int = 0

    private fun buildRows(): List<IntRange> =
        (0 until itemCount)
            .chunked(columns)
            .map { chunk -> chunk.first()..chunk.last() }

    override fun highlight(): ScanHighlight {
        val currentRow = rows.getOrNull(row) ?: return ScanHighlight(phase = phase)
        return when (phase) {
            ScanPhase.ROW -> ScanHighlight(currentRow.toSet(), ScanPhase.ROW, row, -1)
            ScanPhase.COLUMN -> {
                val index = currentRow.first + column.coerceIn(0, currentRow.count() - 1)
                ScanHighlight(setOf(index), ScanPhase.COLUMN, row, column)
            }
            ScanPhase.ITEM -> ScanHighlight(setOf(currentRow.first), ScanPhase.ITEM)
        }
    }

    override fun next() {
        val currentRow = rows.getOrNull(row) ?: return
        when (phase) {
            ScanPhase.ROW -> row = (row + 1) % rows.size
            ScanPhase.COLUMN -> column = (column + 1) % currentRow.count()
            ScanPhase.ITEM -> Unit
        }
    }

    override fun previous() {
        val currentRow = rows.getOrNull(row) ?: return
        when (phase) {
            ScanPhase.ROW -> row = (row - 1 + rows.size) % rows.size
            ScanPhase.COLUMN -> column = (column - 1 + currentRow.count()) % currentRow.count()
            ScanPhase.ITEM -> Unit
        }
    }

    override fun select(): Int? {
        val currentRow = rows.getOrNull(row) ?: return null
        return when (phase) {
            ScanPhase.ROW -> {
                phase = ScanPhase.COLUMN
                column = 0
                null
            }
            ScanPhase.COLUMN -> currentRow.first + column.coerceIn(0, currentRow.count() - 1)
            ScanPhase.ITEM -> currentRow.first
        }
    }

    /** Leaves the locked row. Called by the Back command; returns true if it moved. */
    fun backToRows(): Boolean {
        if (phase != ScanPhase.COLUMN) return false
        phase = ScanPhase.ROW
        return true
    }

    override fun reset() {
        phase = ScanPhase.ROW
        row = 0
        column = 0
    }

    override fun resize(newCount: Int) {
        itemCount = newCount.coerceAtLeast(0)
        rows = buildRows()
        row = if (rows.isEmpty()) 0 else row.coerceIn(0, rows.lastIndex)
        val currentRow = rows.getOrNull(row)
        column = if (currentRow == null) 0 else column.coerceIn(0, currentRow.count() - 1)
        if (phase == ScanPhase.COLUMN && currentRow == null) phase = ScanPhase.ROW
    }
}

/**
 * Group scanning: walks blocks of related options first, then the items inside
 * the chosen block. Groups are consecutive chunks of [groupSize], which keeps
 * the algorithm reusable for any flat list of elements; screens with semantic
 * containers still get the benefit of fewer presses on long lists.
 */
class GroupScanEngine(itemCount: Int, groupSize: Int = 4) : ScanSequence {

    private val groupSize: Int = groupSize.coerceAtLeast(1)
    private var groups: List<IntRange> = buildGroups(itemCount)

    override var itemCount: Int = itemCount.coerceAtLeast(0)
        private set

    private var phase: ScanPhase = ScanPhase.ROW
    private var group: Int = 0
    private var item: Int = 0

    private fun buildGroups(count: Int): List<IntRange> =
        (0 until count).chunked(this.groupSize).map { chunk -> chunk.first()..chunk.last() }

    private fun currentGroup(): IntRange? = groups.getOrNull(group)

    override fun highlight(): ScanHighlight {
        val range = currentGroup() ?: return ScanHighlight(phase = phase)
        return when (phase) {
            ScanPhase.ROW -> ScanHighlight(range.toSet(), ScanPhase.ROW, group, -1)
            ScanPhase.COLUMN -> {
                val index = range.first + item.coerceIn(0, range.count() - 1)
                ScanHighlight(setOf(index), ScanPhase.COLUMN, group, item)
            }
            ScanPhase.ITEM -> ScanHighlight(setOf(range.first), ScanPhase.ITEM, group)
        }
    }

    override fun next() {
        val range = currentGroup() ?: return
        when (phase) {
            ScanPhase.ROW -> group = (group + 1) % groups.size
            ScanPhase.COLUMN -> item = (item + 1) % range.count()
            ScanPhase.ITEM -> Unit
        }
    }

    override fun previous() {
        val range = currentGroup() ?: return
        when (phase) {
            ScanPhase.ROW -> group = (group - 1 + groups.size) % groups.size
            ScanPhase.COLUMN -> item = (item - 1 + range.count()) % range.count()
            ScanPhase.ITEM -> Unit
        }
    }

    override fun select(): Int? {
        val range = currentGroup() ?: return null
        return when (phase) {
            ScanPhase.ROW -> {
                phase = ScanPhase.COLUMN
                item = 0
                null
            }
            ScanPhase.COLUMN -> range.first + item.coerceIn(0, range.count() - 1)
            ScanPhase.ITEM -> range.first
        }
    }

    override fun reset() {
        phase = ScanPhase.ROW
        group = 0
        item = 0
    }

    override fun resize(newCount: Int) {
        itemCount = newCount.coerceAtLeast(0)
        groups = buildGroups(itemCount)
        group = if (groups.isEmpty()) 0 else group.coerceIn(0, groups.lastIndex)
        val range = currentGroup()
        item = if (range == null) 0 else item.coerceIn(0, range.count() - 1)
        if (phase == ScanPhase.COLUMN && range == null) phase = ScanPhase.ROW
    }
}

/** Builds the sequence matching the user's configured strategy. */
fun createScanSequence(
    strategy: ScanStrategy,
    itemCount: Int,
    columns: Int,
    groupSize: Int = 4
): ScanSequence = when (strategy) {
    ScanStrategy.SEQUENTIAL -> SequentialScanEngine(itemCount)
    ScanStrategy.ROW_COLUMN -> RowColumnScanEngine(itemCount, columns)
    ScanStrategy.GROUP -> GroupScanEngine(itemCount, groupSize)
}
