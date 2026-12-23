package li.auna.librewellbeing.ui.components.ribbon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import java.time.format.TextStyle
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
internal fun RibbonRows(
    period: ReportPeriod,
    zone: ZoneId,
    days: List<RibbonDay>,
    entries: List<TimelineEntry>,
    selected: TimelineEntry?,
    onPick: (instant: Long, scrubbing: Boolean) -> Unit,
    onSelect: (TimelineEntry?) -> Unit,
) {
    val single = period.length == PeriodLength.DAY
    val labels = dayLabels(period)
    val labelWidth = labelColumnWidth(labels)
    Column(
        Modifier.ribbonSemantics(period, zone, entries, selected, onSelect),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        days.forEachIndexed { index, day ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                labels.getOrNull(index)?.let {
                    Text(
                        it,
                        Modifier.width(labelWidth).clearAndSetSemantics {},
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                DayRibbon(
                    day = day,
                    selected = selected?.range?.takeIf { it.overlaps(day.range) },
                    dimmed = selected != null,
                    onPick = onPick,
                    modifier = Modifier.weight(1f).height(if (single) 64.dp else 22.dp),
                )
            }
        }
        HourAxis(
            date = period.firstDay,
            range = days.first().range,
            zone = zone,
            modifier = Modifier.fillMaxWidth().padding(start = labelWidth, top = 2.dp),
        )
    }
}

@Composable
private fun dayLabels(period: ReportPeriod): List<String> {
    val formats = LocalFormats.current
    return when (period.length) {
        PeriodLength.DAY -> emptyList()
        PeriodLength.WEEK -> period.days.map { formats.weekday(it, TextStyle.SHORT) }
    }
}

@Composable
private fun labelColumnWidth(labels: List<String>): Dp {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelSmall
    val widest = labels.maxOfOrNull { measurer.measure(it, style).size.width } ?: return 0.dp
    return with(LocalDensity.current) { widest.toDp() } + 10.dp
}
