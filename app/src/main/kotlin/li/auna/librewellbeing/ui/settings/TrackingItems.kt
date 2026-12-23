package li.auna.librewellbeing.ui.settings

import android.Manifest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.DevicePermissions
import li.auna.librewellbeing.domain.model.TrackingRules
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.GroupSwitch
import li.auna.librewellbeing.ui.components.ShapedIcon
import li.auna.librewellbeing.ui.system.permissionGate

@Composable
fun TrackingItems(
    rules: TrackingRules,
    permissions: DevicePermissions,
    onPauseDuringCalls: (Boolean) -> Unit,
    onOpenExclusions: () -> Unit,
) {
    val enableCallPause =
        permissionGate(
            permission = Manifest.permission.READ_PHONE_STATE,
            rationale = stringResource(R.string.phone_rationale),
            onGranted = { onPauseDuringCalls(true) },
        )
    GroupSwitch(
        title = stringResource(R.string.pause_during_calls),
        edges = GroupEdges.Middle,
        checked = rules.pauseDuringCalls && permissions.phoneState,
        onCheckedChange = { if (it) enableCallPause() else onPauseDuringCalls(false) },
        leading = { ShapedIcon(R.drawable.ic_call) },
        supporting = {
            SupportingText(
                text = stringResource(R.string.pause_during_calls_text),
                warning =
                    stringResource(R.string.permission_removed).takeIf {
                        rules.pauseDuringCalls && !permissions.phoneState
                    },
            )
        },
    )
    val excluded = rules.excludedPackages.size
    GroupItem(
        title = stringResource(R.string.excluded_apps),
        edges = GroupEdges.Bottom,
        onClick = onOpenExclusions,
        leading = { ShapedIcon(R.drawable.ic_visibility_off) },
        supporting = {
            Text(
                if (excluded == 0) stringResource(R.string.no_excluded_apps)
                else pluralStringResource(R.plurals.excluded_apps, excluded, excluded)
            )
        },
    )
}

@Composable
internal fun SupportingText(text: String, warning: String?) {
    if (warning == null) Text(text) else Text(warning, color = MaterialTheme.colorScheme.error)
}
