package li.auna.librewellbeing.ui.timeline

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
fun BreakRow(row: TimelineRow.Break, modifier: Modifier = Modifier) {
    val formats = LocalFormats.current
    val text = if (row.recorded) R.string.not_used else R.string.not_recorded
    DottedRow(
        text =
            if (row.recorded) formats.duration(row.range.duration)
            else stringResource(text, formats.duration(row.range.duration)),
        spoken = stringResource(text, formats.spokenDuration(row.range.duration)),
        height = 48.dp,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier,
    )
}

@Composable
fun PauseRow(row: TimelineRow.Pause, modifier: Modifier = Modifier) {
    val formats = LocalFormats.current
    DottedRow(
        text = formats.duration(row.range.duration),
        spoken = stringResource(R.string.not_used, formats.spokenDuration(row.range.duration)),
        height = 28.dp,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier,
    )
}

@Composable
private fun DottedRow(
    text: String,
    spoken: String,
    height: Dp,
    style: TextStyle,
    modifier: Modifier,
) {
    RailRow(RailStyle(MaterialTheme.colorScheme.outlineVariant, solid = false), modifier) {
        Text(
            text,
            Modifier.heightIn(min = height).wrapContentHeight().padding(start = 20.dp).semantics {
                contentDescription = spoken
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = style,
        )
    }
}
