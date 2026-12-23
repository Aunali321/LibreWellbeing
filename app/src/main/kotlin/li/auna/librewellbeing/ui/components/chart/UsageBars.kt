package li.auna.librewellbeing.ui.components.chart

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.UsageBucket
import li.auna.librewellbeing.domain.model.unionDuration
import li.auna.librewellbeing.ui.format.Formats
import li.auna.librewellbeing.ui.format.LocalFormats

private const val LABEL_STEP = 6
private const val LARGE_TEXT = 1.5f

@Composable
fun rememberUsageBars(
    buckets: List<UsageBucket>,
    length: PeriodLength,
    elapsed: TimeRange,
    gaps: List<CoverageGap>,
    zone: ZoneId,
): List<Bar> {
    val formats = LocalFormats.current
    val resources = LocalResources.current
    val largeText = LocalDensity.current.fontScale > LARGE_TEXT
    val dayStyle = if (largeText) TextStyle.NARROW else TextStyle.SHORT
    return remember(buckets, length, elapsed, gaps, zone, formats, resources, dayStyle) {
        buckets.map { bucket ->
            val start = Instant.ofEpochMilli(bucket.range.start).atZone(zone)
            resources.usageBar(
                name = formats.bucketName(start, length),
                label = formats.bucketLabel(start, length, dayStyle),
                value = bucket.screenTime.takeIf { bucket.isKnown(elapsed, gaps) },
                formats = formats,
            )
        }
    }
}

fun Resources.usageBar(name: String, label: String?, value: Long?, formats: Formats): Bar =
    bar(name, label, value, formats::duration, formats::spokenDuration)

fun Resources.bar(
    name: String,
    label: String?,
    value: Long?,
    text: (Long) -> String,
    spoken: (Long) -> String = text,
): Bar {
    fun describe(amount: (Long) -> String) =
        if (value == null) getString(R.string.bar_unknown, name)
        else getString(R.string.bar_value, name, amount(value))
    return Bar(value, label, detail = describe(text), spoken = describe(spoken))
}

private fun Formats.bucketName(start: ZonedDateTime, length: PeriodLength): String =
    when (length) {
        PeriodLength.DAY -> hourRange(start.hour)
        PeriodLength.WEEK -> date(start.toLocalDate())
    }

private fun Formats.bucketLabel(
    start: ZonedDateTime,
    length: PeriodLength,
    dayStyle: TextStyle,
): String? =
    when (length) {
        PeriodLength.DAY -> hour(start.hour).takeIf { start.hour % LABEL_STEP == 0 }
        PeriodLength.WEEK -> weekday(start.toLocalDate(), dayStyle)
    }

@Composable
fun chartTitle(length: PeriodLength): String =
    stringResource(
        when (length) {
            PeriodLength.DAY -> R.string.by_hour
            PeriodLength.WEEK -> R.string.by_day
        }
    )

fun List<Bar>.initial(length: PeriodLength): Int =
    when (length) {
        PeriodLength.DAY -> indices.maxBy { this[it].value ?: -1 }
        PeriodLength.WEEK -> indexOfLast { it.value != null }.coerceAtLeast(0)
    }

private fun UsageBucket.isKnown(elapsed: TimeRange, gaps: List<CoverageGap>): Boolean {
    val past = range.clip(elapsed) ?: return false
    return screenTime > 0 || gaps.mapNotNull { it.range.clip(past) }.unionDuration() < past.duration
}
