package li.auna.librewellbeing.domain.reporting

import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.unionDuration
import li.auna.librewellbeing.domain.tracking.DeviceMoment
import li.auna.librewellbeing.domain.tracking.MomentKind
import li.auna.librewellbeing.domain.tracking.UsageInterval

data class UsageSlice(
    val intervals: List<UsageInterval>,
    val moments: List<DeviceMoment>,
    val gaps: List<CoverageGap>,
    val observedUntil: Long,
) {
    fun intervalsIn(range: TimeRange): List<UsageInterval> = intervals.mapNotNull { interval ->
        interval.range.clip(range)?.let {
            interval.copy(range = it, ongoing = interval.ongoing && it.end == interval.range.end)
        }
    }

    fun screenTimeIn(range: TimeRange): Long =
        intervals.mapNotNull { it.range.clip(range) }.unionDuration()

    fun gapsIn(range: TimeRange): List<CoverageGap> =
        gaps
            .mapNotNull { gap -> gap.range.clip(range)?.let { gap.copy(range = it) } }
            .sortedBy { it.range.start }

    fun coveredFraction(range: TimeRange): Float =
        if (range.duration == 0L) 1f
        else 1f - gapsIn(range).map { it.range }.unionDuration().toFloat() / range.duration

    fun count(kind: MomentKind, range: TimeRange) = moments.count {
        it.kind == kind && it.at in range
    }

    fun only(packageName: String) =
        copy(intervals = intervals.filter { it.packageName == packageName })
}
