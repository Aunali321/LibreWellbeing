package li.auna.librewellbeing.ui.appdetails

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import java.time.Instant
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppUsageReport
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.RowDuration
import li.auna.librewellbeing.ui.components.SectionHeader
import li.auna.librewellbeing.ui.components.foldedGroup
import li.auna.librewellbeing.ui.format.LocalFormats

private const val SHORT_LIST = 6

internal fun LazyListScope.appSessionsSection(
    report: AppUsageReport,
    all: Boolean,
    onShowAll: () -> Unit,
) {
    val sessions = report.sessions.asReversed()
    if (sessions.isEmpty()) return
    item("sessions") { SectionHeader(stringResource(R.string.sessions)) }
    foldedGroup(
        items = sessions,
        key = { it.id },
        short = SHORT_LIST,
        unfolded = all,
        unfoldText = { pluralStringResource(R.plurals.all_sessions, sessions.size, sessions.size) },
        onUnfold = onShowAll,
    ) { entry, edges ->
        SessionItem(entry, report.zone, dated = report.period.length == PeriodLength.WEEK, edges)
    }
}

@Composable
private fun SessionItem(entry: TimelineEntry, zone: ZoneId, dated: Boolean, edges: GroupEdges) {
    val formats = LocalFormats.current
    val day = Instant.ofEpochMilli(entry.range.start).atZone(zone).toLocalDate()
    GroupItem(
        title = formats.timeRange(entry.range, zone),
        edges = edges,
        supporting = if (dated) ({ Text(formats.date(day)) }) else null,
        trailing = { RowDuration(entry.range.duration) },
    )
}
