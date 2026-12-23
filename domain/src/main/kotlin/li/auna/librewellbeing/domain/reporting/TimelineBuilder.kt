package li.auna.librewellbeing.domain.reporting

import kotlin.time.Duration.Companion.minutes
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.TimelineBlock
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.domain.model.unionDuration
import li.auna.librewellbeing.domain.tracking.SessionLedger.Companion.MAX_BLINK
import li.auna.librewellbeing.domain.tracking.UsageInterval

private val LONGEST_BREAK = 1.minutes.inWholeMilliseconds

fun buildTimeline(intervals: List<UsageInterval>, apps: Map<String, AppInfo>): List<TimelineBlock> =
    buildEntries(intervals, apps)
        .fold(mutableListOf<MutableList<TimelineEntry>>()) { blocks, entry ->
            val end = blocks.lastOrNull()?.maxOf { it.range.end }
            if (end != null && entry.range.start - end <= LONGEST_BREAK) blocks.last() += entry
            else blocks += mutableListOf(entry)
            blocks
        }
        .map(::toBlock)

private fun toBlock(entries: List<TimelineEntry>) =
    TimelineBlock(
        id = entries.first().id,
        range = TimeRange(entries.first().range.start, entries.maxOf { it.range.end }),
        screenTime = entries.map { it.range }.unionDuration(),
        entries = entries,
    )

private fun buildEntries(intervals: List<UsageInterval>, apps: Map<String, AppInfo>) =
    intervals
        .groupBy { it.packageName to it.sessionStart }
        .values
        .flatMap(::joinBlinks)
        .sortedWith(compareBy({ it.range.start }, { it.packageName }))
        .map {
            TimelineEntry(
                id = "${it.packageName}@${it.range.start}",
                app = apps.getValue(it.packageName),
                range = it.range,
                ongoing = it.ongoing,
            )
        }

private fun joinBlinks(session: List<UsageInterval>): List<UsageInterval> =
    session
        .sortedBy { it.range.start }
        .fold(mutableListOf()) { joined, interval ->
            val last = joined.lastOrNull()
            if (last != null && interval.range.start - last.range.end <= MAX_BLINK)
                joined[joined.lastIndex] =
                    interval.copy(range = TimeRange(last.range.start, interval.range.end))
            else joined += interval
            joined
        }
