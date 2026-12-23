package li.auna.librewellbeing.domain.repository

import kotlinx.coroutines.flow.Flow
import li.auna.librewellbeing.domain.model.AppUsageReport
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.domain.model.WeekReport

interface UsageReports {
    fun observe(period: ReportPeriod): Flow<UsageReport>

    fun observeApp(packageName: String, period: ReportPeriod): Flow<AppUsageReport>

    fun observeWeek(week: ReportPeriod): Flow<WeekReport>
}
