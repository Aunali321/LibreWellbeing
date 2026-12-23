package li.auna.librewellbeing.ui.format

import android.content.res.Resources
import android.icu.text.DateIntervalFormat
import android.icu.text.MeasureFormat
import android.icu.text.MeasureFormat.FormatWidth
import android.icu.util.DateInterval
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import android.icu.util.TimeZone
import android.text.format.DateFormat
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.TimeRange

class Formats(private val resources: Resources, private val locale: Locale, is24Hour: Boolean) {
    private val narrow = MeasureFormat.getInstance(locale, FormatWidth.NARROW)
    private val wide = MeasureFormat.getInstance(locale, FormatWidth.WIDE)
    private val time = pattern(if (is24Hour) "Hm" else "hma")
    private val exactTime = pattern(if (is24Hour) "Hms" else "hmsa")
    private val exactClock =
        DateTimeFormatter.ofPattern(if (is24Hour) "H:mm:ss" else "h:mm:ss", locale)
    private val counts = NumberFormat.getIntegerInstance(locale)
    private val hour = pattern(if (is24Hour) "H" else "ha")
    private val dates =
        DateIntervalFormat.getInstance("dMMM", locale).apply { timeZone = TimeZone.GMT_ZONE }
    private val weekdayDayMonth = pattern("EEEdMMM")
    private val weekdayDayMonthYear = pattern("EEEdMMMy")

    fun duration(millis: Long): String = exact(narrow, millis)

    fun spokenDuration(millis: Long): String = exact(wide, millis)

    fun roundDuration(millis: Long): String =
        measure(narrow, millis, listOf(MeasureUnit.HOUR to HOUR, MeasureUnit.MINUTE to MINUTE))

    fun count(value: Long): String = counts.format(value)

    fun time(instant: Long, zone: ZoneId): String =
        time.format(Instant.ofEpochMilli(instant).atZone(zone))

    fun exactTime(instant: Long, zone: ZoneId): String =
        exactTime.format(Instant.ofEpochMilli(instant).atZone(zone))

    fun exactClock(instant: Long, zone: ZoneId): String =
        exactClock.format(Instant.ofEpochMilli(instant).atZone(zone))

    fun time(time: LocalTime): String = this.time.format(time)

    fun timeRange(range: TimeRange, zone: ZoneId): String {
        val start = time(range.start, zone)
        val end = time(range.end, zone)
        return if (start == end) start else resources.getString(R.string.range, start, end)
    }

    fun exactTimeRange(range: TimeRange, zone: ZoneId): String =
        resources.getString(
            R.string.range,
            exactTime(range.start, zone),
            exactTime(range.end, zone),
        )

    fun hour(hour: Int): String = this.hour.format(LocalTime.of(hour, 0))

    fun hourRange(hour: Int): String =
        resources.getString(R.string.range, hour(hour), hour((hour + 1) % HOURS_PER_DAY))

    fun weekday(date: LocalDate, style: TextStyle): String =
        date.dayOfWeek.getDisplayName(style, locale)

    fun date(date: LocalDate): String =
        (if (date.isThisYear()) weekdayDayMonth else weekdayDayMonthYear).format(date)

    fun dateRange(first: LocalDate, last: LocalDate): String =
        dates.format(DateInterval(first.utcMillis(), last.utcMillis()))

    private fun exact(format: MeasureFormat, millis: Long): String =
        if (millis in 1 until SECOND)
            resources.getString(
                R.string.duration_less_than,
                format.format(Measure(1, MeasureUnit.SECOND)),
            )
        else
            measure(
                format,
                millis,
                listOf(
                    MeasureUnit.HOUR to HOUR,
                    MeasureUnit.MINUTE to MINUTE,
                    MeasureUnit.SECOND to SECOND,
                ),
            )

    private fun measure(
        format: MeasureFormat,
        millis: Long,
        units: List<Pair<MeasureUnit, Long>>,
    ): String {
        var rest = millis
        val parts = units.mapNotNull { (unit, length) ->
            val amount = rest / length
            rest %= length
            Measure(amount, unit).takeIf { amount > 0 }
        }
        return if (parts.isEmpty()) format.format(Measure(0, units.last().first))
        else format.formatMeasures(*parts.toTypedArray())
    }

    private fun pattern(skeleton: String): DateTimeFormatter =
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)

    private fun LocalDate.utcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    private fun LocalDate.isThisYear() = year == LocalDate.now().year

    private companion object {
        const val SECOND = 1_000L
        const val MINUTE = 60 * SECOND
        const val HOUR = 60 * MINUTE
        const val HOURS_PER_DAY = 24
    }
}
