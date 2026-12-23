package li.auna.librewellbeing.ui.components.period

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.ui.components.ChoiceRow

@Composable
fun PeriodHeader(
    period: ReportPeriod,
    today: LocalDate,
    onDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    FlowRow(
        modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                periodTitle(period, today),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                periodSubtitle(period, today),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actions()
            DateButton(period.lastDay, today, onDate)
        }
    }
}

@Composable
fun LengthChoice(selected: PeriodLength, onSelect: (PeriodLength) -> Unit) =
    ChoiceRow(
        options = PeriodLength.entries,
        selected = selected,
        label = { lengthName(it) },
        onSelect = onSelect,
        containerColor = MaterialTheme.colorScheme.surfaceBright,
    )

@Composable
private fun lengthName(length: PeriodLength): String =
    stringResource(
        when (length) {
            PeriodLength.DAY -> R.string.day
            PeriodLength.WEEK -> R.string.week
        }
    )

@Composable
private fun DateButton(selected: LocalDate, today: LocalDate, onDate: (LocalDate) -> Unit) {
    var picking by rememberSaveable { mutableStateOf(false) }
    FilledTonalIconButton(onClick = { picking = true }, shapes = IconButtonDefaults.shapes()) {
        Icon(painterResource(R.drawable.ic_calendar_month), stringResource(R.string.pick_date))
    }
    if (picking)
        PastDateDialog(
            selected = selected,
            today = today,
            onDismiss = { picking = false },
            onDate = {
                picking = false
                onDate(it)
            },
        )
}
