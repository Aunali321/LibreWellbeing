package li.auna.librewellbeing.ui.settings

import android.Manifest
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import java.time.LocalTime
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.DevicePermissions
import li.auna.librewellbeing.domain.model.RecapSchedule
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.GroupSwitch
import li.auna.librewellbeing.ui.components.ShapedIcon
import li.auna.librewellbeing.ui.format.LocalFormats
import li.auna.librewellbeing.ui.system.permissionGate

@Composable
fun RecapItems(
    recap: RecapSchedule,
    permissions: DevicePermissions,
    onRecap: (RecapSchedule) -> Unit,
) {
    val enable =
        permissionGate(
            permission = Manifest.permission.POST_NOTIFICATIONS,
            rationale = stringResource(R.string.notification_rationale),
            onGranted = { onRecap(recap.copy(enabled = true)) },
        )
    var picking by rememberSaveable { mutableStateOf(false) }
    GroupSwitch(
        title = stringResource(R.string.recap_notification),
        edges = GroupEdges.Top,
        checked = recap.enabled && permissions.notifications,
        onCheckedChange = { if (it) enable() else onRecap(recap.copy(enabled = false)) },
        leading = { ShapedIcon(R.drawable.ic_notifications) },
        supporting = {
            SupportingText(
                text = stringResource(R.string.recap_text),
                warning =
                    stringResource(R.string.permission_removed).takeIf {
                        recap.enabled && !permissions.notifications
                    },
            )
        },
    )
    GroupItem(
        title = stringResource(R.string.recap_time),
        edges = GroupEdges.Bottom,
        onClick = { picking = true },
        leading = { ShapedIcon(R.drawable.ic_schedule) },
        supporting = { Text(stringResource(R.string.recap_time_text)) },
        trailing = {
            Text(
                LocalFormats.current.time(recap.time),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
        },
    )
    if (picking)
        RecapTimeDialog(
            time = recap.time,
            onDismiss = { picking = false },
            onTime = {
                picking = false
                onRecap(recap.copy(time = it))
            },
        )
}

@Composable
private fun RecapTimeDialog(time: LocalTime, onDismiss: () -> Unit, onTime: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute)
    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = { TimePickerDialogDefaults.Title(TimePickerDisplayMode.Picker) },
        confirmButton = {
            TextButton(
                onClick = { onTime(LocalTime.of(state.hour, state.minute)) },
                shapes = ButtonDefaults.shapes(),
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
        TimePicker(state)
    }
}
