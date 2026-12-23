package li.auna.librewellbeing.ui.components.ribbon

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.ui.format.Formats
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
internal fun Modifier.ribbonSemantics(
    period: ReportPeriod,
    zone: ZoneId,
    entries: List<TimelineEntry>,
    selected: TimelineEntry?,
    onSelect: (TimelineEntry?) -> Unit,
): Modifier {
    val formats = LocalFormats.current
    val summary = ribbonSummary(period, zone, entries, formats)
    val next = stringResource(R.string.ribbon_next)
    val previous = stringResource(R.string.ribbon_previous)
    val current = selected?.let { spokenSession(it, zone, formats) }
    val index = entries.indexOf(selected)
    return semantics {
        contentDescription = summary
        current?.let { stateDescription = it }
        customActions =
            listOf(
                CustomAccessibilityAction(next) {
                    onSelect(entries.getOrNull(index + 1))
                    true
                },
                CustomAccessibilityAction(previous) {
                    onSelect(entries.getOrNull(if (index < 0) entries.lastIndex else index - 1))
                    true
                },
            )
    }
}

@Composable
private fun ribbonSummary(
    period: ReportPeriod,
    zone: ZoneId,
    entries: List<TimelineEntry>,
    formats: Formats,
): String {
    val longest =
        entries.maxByOrNull { it.range.duration } ?: return stringResource(R.string.ribbon_empty)
    val count = pluralStringResource(R.plurals.sessions, entries.size, entries.size)
    val session = spokenSession(longest, zone, formats)
    return if (period.length.days > 1) stringResource(R.string.ribbon_summary_week, count, session)
    else
        stringResource(
            R.string.ribbon_summary_day,
            count,
            formats.time(entries.first().range.start, zone),
            formats.time(entries.last().range.end, zone),
            session,
        )
}

@Composable
private fun spokenSession(entry: TimelineEntry, zone: ZoneId, formats: Formats): String =
    stringResource(
        R.string.session_spoken,
        entry.app.label,
        formats.timeRange(entry.range, zone),
        formats.spokenDuration(entry.range.duration),
    )
