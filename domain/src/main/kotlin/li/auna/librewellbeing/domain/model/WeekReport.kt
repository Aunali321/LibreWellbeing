package li.auna.librewellbeing.domain.model

data class WeekReport(
    val total: UsageReport,
    val days: List<UsageReport>,
    val typicalDays: List<UsageReport>,
    val hourlyAverage: List<Long>,
    val insights: List<Insight>,
)

sealed interface Insight {
    data class LongestSession(val session: TimelineEntry) : Insight

    data class MostOpened(val app: AppInfo, val opensPerDay: Int) : Insight

    data class PeakHour(val hour: Int, val average: Long) : Insight

    data class LateNight(val nights: Int, val average: Long) : Insight
}
