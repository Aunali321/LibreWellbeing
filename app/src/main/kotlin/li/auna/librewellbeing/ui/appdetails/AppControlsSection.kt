package li.auna.librewellbeing.ui.appdetails

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.GroupSwitch
import li.auna.librewellbeing.ui.components.SectionHeader
import li.auna.librewellbeing.ui.components.ShapedIcon

internal fun LazyListScope.appControlsSection(
    excluded: Boolean,
    onExcluded: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    item("controls") { SectionHeader(stringResource(R.string.controls)) }
    item("exclude") {
        GroupSwitch(
            title = stringResource(R.string.exclude_app),
            edges = GroupEdges.Top,
            checked = excluded,
            onCheckedChange = onExcluded,
            leading = { ShapedIcon(R.drawable.ic_visibility_off) },
            supporting = { Text(stringResource(R.string.exclude_app_text)) },
        )
    }
    item("delete") {
        GroupItem(
            title = stringResource(R.string.delete_history),
            edges = GroupEdges.Bottom,
            onClick = onDelete,
            leading = { ShapedIcon(R.drawable.ic_delete) },
            supporting = { Text(stringResource(R.string.delete_app_text)) },
        )
    }
}
