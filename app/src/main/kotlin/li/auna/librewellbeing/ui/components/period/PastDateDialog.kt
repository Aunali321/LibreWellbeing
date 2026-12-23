package li.auna.librewellbeing.ui.components.period

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import li.auna.librewellbeing.R

/** The Material date pickers count days in UTC, whatever the local zone is. */
fun LocalDate.toPickerMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.toPickerDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Composable
fun rememberPastDates(today: LocalDate): SelectableDates =
    remember(today) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) =
                utcTimeMillis <= today.toPickerMillis()

            override fun isSelectableYear(year: Int) = year <= today.year
        }
    }

@Composable
fun PastDateDialog(
    selected: LocalDate,
    today: LocalDate,
    onDismiss: () -> Unit,
    onDate: (LocalDate) -> Unit,
) {
    val state =
        rememberDatePickerState(
            initialSelectedDateMillis = selected.toPickerMillis(),
            selectableDates = rememberPastDates(today),
        )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onDate(it.toPickerDate()) } },
                shapes = ButtonDefaults.shapes(),
                enabled = state.selectedDateMillis != null,
            ) {
                Text(stringResource(R.string.show))
            }
        },
        dismissButton = {
            TextButton(onClick = { onDate(today) }, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.today))
            }
        },
    ) {
        DatePicker(state)
    }
}
