package li.auna.librewellbeing.ui.timeline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.ui.components.AppIcon
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.RowDuration
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
fun EntryRow(
    entry: TimelineEntry,
    zone: ZoneId,
    edges: GroupEdges,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formats = LocalFormats.current
    val times = formats.exactTimeRange(entry.range, zone)
    RailRow(
        style = usedRail(entry.ongoing),
        modifier = modifier,
        start = formats.exactClock(entry.range.start, zone),
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.weight(1f).semantics { contentDescription = times },
            shape = edges.shape(),
            color = MaterialTheme.colorScheme.surfaceBright,
        ) {
            Row(
                Modifier.heightIn(min = 52.dp).padding(start = 20.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(entry.app.packageName, size = 28.dp)
                Text(
                    entry.app.label,
                    Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                )
                RowDuration(entry.range.duration, MaterialTheme.typography.labelLarge)
            }
        }
    }
}
