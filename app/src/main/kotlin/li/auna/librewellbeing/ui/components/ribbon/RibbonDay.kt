package li.auna.librewellbeing.ui.components.ribbon

import java.time.ZoneId
import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.TimelineEntry

data class RibbonDay(
    val range: TimeRange,
    val elapsed: TimeRange?,
    val sessions: List<TimeRange>,
    val gaps: List<TimeRange>,
)

fun ribbonDays(
    period: ReportPeriod,
    zone: ZoneId,
    elapsed: TimeRange,
    entries: List<TimelineEntry>,
    gaps: List<CoverageGap>,
): List<RibbonDay> =
    period.days.map { date ->
        val range = ReportPeriod.day(date).range(zone)
        RibbonDay(
            range = range,
            elapsed = elapsed.clip(range),
            sessions = entries.map { it.range }.filter { it.overlaps(range) },
            gaps = gaps.map { it.range }.filter { it.overlaps(range) },
        )
    }
