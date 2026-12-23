package li.auna.librewellbeing.ui.timeline

import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.TimelineBlock
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.domain.model.merged

private const val SHORTEST_BREAK = 1_000L

sealed interface TimelineRow {
    val key: String

    data class Block(val block: TimelineBlock, val open: Boolean?) : TimelineRow {
        override val key = "block ${block.id}"
    }

    data class Entry(val entry: TimelineEntry, val last: Boolean) : TimelineRow {
        override val key = "entry ${entry.id}"
    }

    data class Break(val range: TimeRange, val recorded: Boolean) : TimelineRow {
        override val key = "break ${range.start}"
    }

    data class Pause(val range: TimeRange) : TimelineRow {
        override val key = "pause ${range.start}"
    }
}

fun timelineRows(report: UsageReport, openBlocks: Set<String>): List<TimelineRow> = buildList {
    var reached = report.elapsed.start
    report.timeline.forEach { block ->
        addAll(breaks(TimeRange(reached, block.range.start), report.coverage.gaps))
        val open = if (block.entries.size > 1) block.id in openBlocks else null
        add(TimelineRow.Block(block, open))
        if (open == true) addAll(entryRows(block))
        reached = block.range.end
    }
    addAll(breaks(TimeRange(reached, report.elapsed.end), report.coverage.gaps))
}

private fun entryRows(block: TimelineBlock): List<TimelineRow> = buildList {
    var reached = block.range.start
    block.entries.forEachIndexed { index, entry ->
        if (entry.range.start - reached >= SHORTEST_BREAK)
            add(TimelineRow.Pause(TimeRange(reached, entry.range.start)))
        add(TimelineRow.Entry(entry, last = index == block.entries.lastIndex))
        reached = maxOf(reached, entry.range.end)
    }
}

private fun breaks(range: TimeRange, gaps: List<CoverageGap>): List<TimelineRow.Break> {
    val missing = gaps.mapNotNull { it.range.clip(range) }.merged()
    val edges =
        listOf(range.start) + missing.flatMap { listOf(it.start, it.end) } + listOf(range.end)
    return edges
        .distinct()
        .zipWithNext(::TimeRange)
        .filter { it.duration >= SHORTEST_BREAK }
        .map { part -> TimelineRow.Break(part, recorded = missing.none { part.start in it }) }
}
