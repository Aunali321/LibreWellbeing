package li.auna.librewellbeing.domain.model

import java.time.LocalDate
import java.time.ZoneId

enum class PeriodLength(val days: Long) {
    DAY(1),
    WEEK(7),
}

data class ReportPeriod(val firstDay: LocalDate, val length: PeriodLength) {
    val lastDay: LocalDate
        get() = firstDay.plusDays(length.days - 1)

    val days: List<LocalDate>
        get() = List(length.days.toInt()) { firstDay.plusDays(it.toLong()) }

    val previous: ReportPeriod
        get() = copy(firstDay = firstDay.minusDays(length.days))

    val next: ReportPeriod
        get() = copy(firstDay = firstDay.plusDays(length.days))

    operator fun contains(date: LocalDate) = date in firstDay..lastDay

    fun range(zone: ZoneId) =
        TimeRange(
            firstDay.atStartOfDay(zone).toInstant().toEpochMilli(),
            lastDay.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli(),
        )

    companion object {
        fun day(date: LocalDate) = ReportPeriod(date, PeriodLength.DAY)

        fun weekEnding(date: LocalDate) =
            ReportPeriod(date.minusDays(PeriodLength.WEEK.days - 1), PeriodLength.WEEK)
    }
}
