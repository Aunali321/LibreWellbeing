package li.auna.librewellbeing.data.repository

import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.model.AppUsageReport
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.domain.model.WeekReport
import li.auna.librewellbeing.domain.reporting.ReportCalculator
import li.auna.librewellbeing.domain.reporting.UsageSlice
import li.auna.librewellbeing.domain.reporting.WeekCalculator
import li.auna.librewellbeing.domain.repository.AppCatalog
import li.auna.librewellbeing.domain.repository.UsageReports

class RoomUsageReports(
    private val slices: UsageSliceReader,
    private val catalog: AppCatalog,
    private val reports: ReportCalculator,
    private val weeks: WeekCalculator,
) : UsageReports {
    override fun observe(period: ReportPeriod): Flow<UsageReport> = observeHistory { zone ->
        val slice = slices.read(period.withPrevious(zone))
        reports.usageReport(period, zone, slice, appsIn(slice))
    }

    override fun observeApp(packageName: String, period: ReportPeriod): Flow<AppUsageReport> =
        observeHistory { zone ->
            val slice = slices.read(period.withPrevious(zone))
            reports.appReport(catalog.info(packageName), period, zone, slice)
        }

    override fun observeWeek(week: ReportPeriod): Flow<WeekReport> = observeHistory { zone ->
        val slice = slices.read(week.withPrevious(zone))
        weeks.weekReport(week, zone, slice, appsIn(slice))
    }

    private fun <T> observeHistory(report: suspend (ZoneId) -> T): Flow<T> =
        slices.changes
            .map { report(ZoneId.systemDefault()) }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)

    private suspend fun appsIn(slice: UsageSlice): Map<String, AppInfo> =
        slice.intervals.map { it.packageName }.distinct().associateWith { catalog.info(it) }

    private fun ReportPeriod.withPrevious(zone: ZoneId) =
        TimeRange(previous.range(zone).start, range(zone).end)
}
