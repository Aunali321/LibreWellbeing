package li.auna.librewellbeing.ui.components.ribbon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.ui.components.AppIcon
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
internal fun SessionCaption(
    entry: TimelineEntry,
    zone: ZoneId,
    dated: Boolean,
    onShow: ((TimelineEntry) -> Unit)?,
) {
    val formats = LocalFormats.current
    val day = Instant.ofEpochMilli(entry.range.start).atZone(zone).toLocalDate()
    val details =
        listOfNotNull(
            formats.duration(entry.range.duration),
            formats.date(day).takeIf { dated },
            formats.timeRange(entry.range, zone),
        )
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(entry.app.packageName, size = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(
                entry.app.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(details.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
        }
        onShow?.let {
            FilledTonalIconButton({ it(entry) }) {
                Icon(
                    painterResource(R.drawable.ic_arrow_downward),
                    stringResource(R.string.show_in_timeline),
                )
            }
        }
    }
}
