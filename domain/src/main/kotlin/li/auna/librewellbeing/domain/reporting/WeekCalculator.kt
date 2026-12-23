package li.auna.librewellbeing.domain.reporting

import java.time.Instant
import java.time.ZoneId
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.WeekReport

class WeekCalculator(private val reports: ReportCalculator) {
    fun weekReport(
        week: ReportPeriod,
        zone: ZoneId,
        slice: UsageSlice,
        apps: Map<String, AppInfo>,
    ): WeekReport {
        val windows =
            week.days.map { PeriodWindow(ReportPeriod.day(it), zone, slice.observedUntil) }
        val total = reports.usageReport(week, zone, slice, apps)
        val days = windows.map { reports.usageReport(it.period, zone, slice, apps) }
        val typical = windows.filter { it.elapsed == it.range && slice.isMostlyCovered(it.range) }
        val hours = averageHours(windows, zone, slice)
        return WeekReport(
            total = total,
            days = days,
            typicalDays = days.filter { day -> typical.any { it.period == day.period } },
            hourlyAverage = hours,
            insights = InsightFinder(total, typical, hours, slice).all(),
        )
    }

    private fun averageHours(
        days: List<PeriodWindow>,
        zone: ZoneId,
        slice: UsageSlice,
    ): List<Long> {
        val observed =
            days
                .flatMap { it.buckets }
                .filter { it.end <= slice.observedUntil && slice.isMostlyCovered(it) }
                .groupBy { Instant.ofEpochMilli(it.start).atZone(zone).hour }
        return List(HOURS_PER_DAY) { hour ->
            val ranges = observed[hour].orEmpty()
            val dates = ranges.distinctBy {
                Instant.ofEpochMilli(it.start).atZone(zone).toLocalDate()
            }
            if (dates.isEmpty()) 0 else ranges.sumOf(slice::screenTimeIn) / dates.size
        }
    }

    private fun UsageSlice.isMostlyCovered(range: TimeRange) =
        coveredFraction(range) >= REPRESENTATIVE_COVERAGE

    private companion object {
        const val HOURS_PER_DAY = 24
        const val REPRESENTATIVE_COVERAGE = 0.5f
    }
}
