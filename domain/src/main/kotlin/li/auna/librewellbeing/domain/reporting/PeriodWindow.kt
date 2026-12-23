package li.auna.librewellbeing.domain.reporting

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimeRange

class PeriodWindow(val period: ReportPeriod, val zone: ZoneId, observedUntil: Long) {
    val range = period.range(zone)
    val elapsed = TimeRange(range.start, observedUntil.coerceIn(range.start, range.end))

    val previousElapsed: TimeRange =
        period.previous.range(zone).let { previous ->
            if (elapsed == range) previous
            else {
                val end = elapsed.end.local().minusDays(period.length.days).toInstant()
                TimeRange(previous.start, end.toEpochMilli().coerceIn(previous.start, previous.end))
            }
        }

    val buckets: List<TimeRange> =
        when (period.length) {
            PeriodLength.DAY ->
                generateSequence(range.start) { start ->
                        start.local().plusHours(1).toInstant().toEpochMilli().takeIf {
                            it < range.end
                        }
                    }
                    .toList()
                    .let { starts -> starts.zip(starts.drop(1) + range.end, ::TimeRange) }
            PeriodLength.WEEK -> period.days.map { ReportPeriod.day(it).range(zone) }
        }

    private fun Long.local(): ZonedDateTime = Instant.ofEpochMilli(this).atZone(zone)
}
