package li.auna.librewellbeing.domain.reporting

import java.time.ZoneId
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.model.AppUsage
import li.auna.librewellbeing.domain.model.AppUsageReport
import li.auna.librewellbeing.domain.model.Coverage
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.UsageBucket
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.domain.model.unionDuration
import li.auna.librewellbeing.domain.tracking.MomentKind
import li.auna.librewellbeing.domain.tracking.UsageInterval

class ReportCalculator {
    fun usageReport(
        period: ReportPeriod,
        zone: ZoneId,
        slice: UsageSlice,
        apps: Map<String, AppInfo>,
    ): UsageReport {
        val window = PeriodWindow(period, zone, slice.observedUntil)
        val intervals = slice.intervalsIn(window.elapsed)
        val usage =
            intervals
                .map { it.packageName }
                .distinct()
                .map { appUsage(apps.getValue(it), window, slice.only(it)) }
                .sortedWith(compareByDescending<AppUsage> { it.screenTime }.thenBy { it.app.label })
        return UsageReport(
            period = period,
            zone = zone,
            elapsed = window.elapsed,
            screenTime = slice.screenTimeIn(window.elapsed),
            opens = usage.sumOf { it.opens },
            unlocks = slice.count(MomentKind.UNLOCK, window.elapsed),
            screenActivations = slice.count(MomentKind.SCREEN_ACTIVATION, window.elapsed),
            previousScreenTime = previousScreenTime(window, slice),
            apps = usage,
            buckets = buckets(window, slice),
            timeline = buildTimeline(intervals, apps),
            coverage = coverage(window, slice),
        )
    }

    fun appReport(
        app: AppInfo,
        period: ReportPeriod,
        zone: ZoneId,
        slice: UsageSlice,
    ): AppUsageReport {
        val window = PeriodWindow(period, zone, slice.observedUntil)
        val own = slice.only(app.packageName)
        val timeline = buildTimeline(own.intervalsIn(window.elapsed), mapOf(app.packageName to app))
        return AppUsageReport(
            period = period,
            zone = zone,
            elapsed = window.elapsed,
            usage = appUsage(app, window, own),
            buckets = buckets(window, own),
            sessions = timeline.flatMap { it.entries },
            coverage = coverage(window, slice),
        )
    }

    private fun appUsage(app: AppInfo, window: PeriodWindow, own: UsageSlice): AppUsage {
        val sessions = own.intervalsIn(window.elapsed).groupBy { it.sessionStart }
        return AppUsage(
            app = app,
            screenTime = own.screenTimeIn(window.elapsed),
            opens = sessions.keys.count { it in window.elapsed },
            longestSession = sessions.values.maxOfOrNull(::duration) ?: 0,
            previousScreenTime = previousScreenTime(window, own),
        )
    }

    private fun duration(session: List<UsageInterval>) = session.map { it.range }.unionDuration()

    private fun previousScreenTime(window: PeriodWindow, slice: UsageSlice): Long? =
        slice.screenTimeIn(window.previousElapsed).takeIf {
            isComplete(window.elapsed, slice) && isComplete(window.previousElapsed, slice)
        }

    private fun isComplete(range: TimeRange, slice: UsageSlice) =
        range.duration > 0 && slice.gapsIn(range).isEmpty()

    private fun buckets(window: PeriodWindow, slice: UsageSlice) =
        window.buckets.map { bucket ->
            UsageBucket(bucket, bucket.clip(window.elapsed)?.let(slice::screenTimeIn) ?: 0)
        }

    private fun coverage(window: PeriodWindow, slice: UsageSlice) =
        Coverage(slice.coveredFraction(window.elapsed), slice.gapsIn(window.elapsed))
}
