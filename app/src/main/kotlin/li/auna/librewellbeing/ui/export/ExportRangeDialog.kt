package li.auna.librewellbeing.ui.export

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerDefaults
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.components.period.rememberPastDates
import li.auna.librewellbeing.ui.components.period.toPickerDate
import li.auna.librewellbeing.ui.components.period.toPickerMillis

@Composable
internal fun ExportRangeDialog(onDismiss: () -> Unit, onRange: (ExportRange) -> Unit) {
    val today = LocalDate.now()
    val state =
        rememberDateRangePickerState(
            initialDisplayedMonthMillis = today.toPickerMillis(),
            selectableDates = rememberPastDates(today),
        )
    val range = state.range()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { range?.let(onRange) },
                shapes = ButtonDefaults.shapes(),
                enabled = range != null,
            ) {
                Text(stringResource(R.string.set))
            }
        },
        dismissButton = {
            TextButton(onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.cancel))
            }
        },
    ) {
        DateRangePicker(
            state,
            Modifier.weight(1f),
            title = {
                DateRangePickerDefaults.DateRangePickerTitle(
                    displayMode = state.displayMode,
                    modifier = Modifier.padding(start = 64.dp, end = 12.dp, top = 20.dp),
                )
            },
        )
    }
}

private fun DateRangePickerState.range(): ExportRange? {
    val first = selectedStartDateMillis ?: return null
    val last = selectedEndDateMillis ?: return null
    return ExportRange.Custom(first.toPickerDate(), last.toPickerDate())
}
