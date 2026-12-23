package li.auna.librewellbeing.ui.components.ribbon

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.TimelineEntry

data class PixelRun(val left: Float, val right: Float)

fun TimeRange.xOf(instant: Long, width: Float): Float =
    (instant - start).toFloat() / duration * width

fun TimeRange.instantAt(x: Float, width: Float): Long =
    start + (x.coerceIn(0f, width) / width * duration).toLong()

fun pixelRuns(ranges: List<TimeRange>, day: TimeRange, width: Float): List<PixelRun> =
    ranges
        .mapNotNull { it.clip(day) }
        .sortedBy { it.start }
        .fold(mutableListOf()) { runs, range ->
            val left = floor(day.xOf(range.start, width))
            val right = ceil(day.xOf(range.end, width))
            val last = runs.lastOrNull()
            if (last != null && left <= last.right)
                runs[runs.lastIndex] = last.copy(right = maxOf(last.right, right))
            else runs += PixelRun(left, right)
            runs
        }

fun List<TimelineEntry>.nearestTo(instant: Long, within: Long): TimelineEntry? =
    minByOrNull { it.range.distanceTo(instant) }?.takeIf { it.range.distanceTo(instant) <= within }

private fun TimeRange.distanceTo(instant: Long): Long =
    if (instant in this) 0 else minOf(abs(instant - start), abs(instant - end))

fun hourInstant(date: LocalDate, hour: Int, zone: ZoneId): Long =
    (if (hour == HOURS_PER_DAY) date.plusDays(1).atStartOfDay(zone)
        else date.atTime(LocalTime.of(hour, 0)).atZone(zone))
        .toInstant()
        .toEpochMilli()

const val HOURS_PER_DAY = 24
