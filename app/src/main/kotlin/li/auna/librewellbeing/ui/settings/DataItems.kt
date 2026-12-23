package li.auna.librewellbeing.ui.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.components.DeleteDialog
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.ShapedIcon

@Composable
fun DataItems(onExport: () -> Unit, onPrivacy: () -> Unit, onDeleteHistory: () -> Unit) {
    var deleting by rememberSaveable { mutableStateOf(false) }
    GroupItem(
        title = stringResource(R.string.export),
        edges = GroupEdges.Top,
        onClick = onExport,
        leading = { ShapedIcon(R.drawable.ic_download) },
        supporting = { Text(stringResource(R.string.export_text)) },
    )
    GroupItem(
        title = stringResource(R.string.privacy),
        edges = GroupEdges.Middle,
        onClick = onPrivacy,
        leading = { ShapedIcon(R.drawable.ic_shield) },
        supporting = { Text(stringResource(R.string.privacy_text)) },
    )
    GroupItem(
        title = stringResource(R.string.delete_history),
        edges = GroupEdges.Bottom,
        onClick = { deleting = true },
        leading = { ShapedIcon(R.drawable.ic_delete) },
        supporting = { Text(stringResource(R.string.delete_history_text)) },
    )
    if (deleting)
        DeleteDialog(
            title = stringResource(R.string.delete_all_title),
            text = stringResource(R.string.delete_all_text),
            onDismiss = { deleting = false },
            onDelete = onDeleteHistory,
        )
}
