package li.auna.librewellbeing.ui.export

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.ExportFormat
import li.auna.librewellbeing.ui.components.ChoiceRow
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.format.LocalFormats

private val DayCounts = listOf(7L, 30L, 365L, null)

@Composable
internal fun RangePanel(range: ExportRange, onRange: (ExportRange) -> Unit) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val request = ExportState(range = range).request(LocalDate.now())
    GroupPanel(GroupEdges.Top) {
        PanelText(
            label = stringResource(R.string.export_range),
            value = LocalFormats.current.dateRange(request.firstDay, request.lastDay),
        )
        ChoiceRow(
            options = DayCounts,
            selected = (range as? ExportRange.LastDays)?.days,
            label = { rangeName(it) },
            onSelect = { days ->
                if (days == null) picking = true else onRange(ExportRange.LastDays(days))
            },
            modifier = Modifier.fillMaxWidth(),
            buttonModifier = { Modifier.weight(1f) },
        )
    }
    if (picking)
        ExportRangeDialog(
            onDismiss = { picking = false },
            onRange = {
                picking = false
                onRange(it)
            },
        )
}

@Composable
internal fun FormatPanel(format: ExportFormat, onFormat: (ExportFormat) -> Unit) {
    GroupPanel(GroupEdges.Bottom) {
        PanelText(
            label = stringResource(R.string.export_format),
            value =
                stringResource(
                    when (format) {
                        ExportFormat.CSV -> R.string.format_csv_text
                        ExportFormat.JSON -> R.string.format_json_text
                    }
                ),
        )
        ChoiceRow(
            options = ExportFormat.entries.asReversed(),
            selected = format,
            label = { it.name },
            onSelect = onFormat,
            modifier = Modifier.fillMaxWidth(),
            buttonModifier = { Modifier.weight(1f) },
        )
    }
}

@Composable
private fun PanelText(label: String, value: String) {
    Text(
        label,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge,
    )
    Text(value, Modifier.padding(bottom = 16.dp), style = MaterialTheme.typography.headlineSmall)
}

@Composable
private fun rangeName(days: Long?): String =
    stringResource(
        when (days) {
            7L -> R.string.range_week
            30L -> R.string.range_month
            365L -> R.string.range_year
            else -> R.string.range_custom
        }
    )
