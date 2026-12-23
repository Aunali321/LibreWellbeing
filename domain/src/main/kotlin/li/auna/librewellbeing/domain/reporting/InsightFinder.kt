package li.auna.librewellbeing.domain.reporting

import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.minutes
import li.auna.librewellbeing.domain.model.Insight
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.UsageReport

class InsightFinder(
    private val week: UsageReport,
    private val typicalDays: List<PeriodWindow>,
    private val hourlyAverage: List<Long>,
    private val slice: UsageSlice,
) {
    fun all(): List<Insight> =
        listOfNotNull(peakHour(), mostOpened(), longestSession(), lateNight())

    private fun peakHour(): Insight? {
        val (hour, average) = hourlyAverage.withIndex().maxBy { it.value }
        return Insight.PeakHour(hour, average).takeIf {
            typicalDays.size >= PATTERN_DAYS && average >= NOTABLE_USE
        }
    }

    private fun mostOpened(): Insight? {
        if (typicalDays.size < REPEATED_DAYS) return null
        val (app, opens) =
            week.apps
                .map { it.app to opensOnCoveredDays(it.app.packageName) }
                .maxByOrNull { it.second } ?: return null
        val perDay = (opens.toFloat() / typicalDays.size).roundToInt()
        return Insight.MostOpened(app, perDay).takeIf { perDay >= FREQUENT_OPENS }
    }

    private fun opensOnCoveredDays(packageName: String): Int {
        val sessions = slice.only(packageName).intervals.map { it.sessionStart }.distinct()
        return sessions.count { start -> typicalDays.any { start in it.range } }
    }

    private fun longestSession() =
        week.timeline
            .flatMap { it.entries }
            .maxByOrNull { it.range.duration }
            ?.takeIf { it.range.duration >= LONG_SESSION }
            ?.let(Insight::LongestSession)

    private fun lateNight(): Insight? {
        val nights = typicalDays.map { slice.screenTimeIn(it.night()) }.filter { it >= NOTABLE_USE }
        return if (nights.size < REPEATED_DAYS) null
        else Insight.LateNight(nights.size, average = nights.sum() / nights.size)
    }

    private fun PeriodWindow.night(): TimeRange {
        val end = period.firstDay.atTime(NIGHT_ENDS, 0).atZone(zone).toInstant().toEpochMilli()
        return TimeRange(range.start, end)
    }

    private companion object {
        const val PATTERN_DAYS = 3
        const val REPEATED_DAYS = 2
        const val FREQUENT_OPENS = 5
        const val NIGHT_ENDS = 5
        val NOTABLE_USE = 5.minutes.inWholeMilliseconds
        val LONG_SESSION = 15.minutes.inWholeMilliseconds
    }
}
