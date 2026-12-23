package li.auna.librewellbeing.ui.components

import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun GroupItem(
    title: String,
    edges: GroupEdges,
    modifier: Modifier = Modifier,
    supporting: @Composable (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    SegmentedListItem(
        shapes = groupItemShapes(edges),
        modifier = modifier,
        colors = groupItemColors(),
        verticalAlignment = Alignment.CenterVertically,
        leadingContent = leading,
        trailingContent = trailing,
        supportingContent = supporting,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun GroupItem(
    title: String,
    edges: GroupEdges,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supporting: @Composable (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = groupItemShapes(edges),
        modifier = modifier,
        colors = groupItemColors(),
        verticalAlignment = Alignment.CenterVertically,
        leadingContent = leading,
        trailingContent = trailing,
        supportingContent = supporting,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun GroupSwitch(
    title: String,
    edges: GroupEdges,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supporting: @Composable (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
) {
    SegmentedListItem(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shapes = groupItemShapes(edges),
        modifier = modifier,
        colors = groupItemColors(),
        verticalAlignment = Alignment.CenterVertically,
        leadingContent = leading,
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        supportingContent = supporting,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun groupItemShapes(edges: GroupEdges): ListItemShapes =
    ListItemDefaults.shapes(shape = edges.shape(), selectedShape = edges.shape())

@Composable
private fun groupItemColors() =
    with(MaterialTheme.colorScheme) {
        ListItemDefaults.segmentedColors(
            containerColor = surfaceBright,
            selectedContainerColor = surfaceBright,
            selectedContentColor = onSurface,
            selectedLeadingContentColor = onSurfaceVariant,
            selectedTrailingContentColor = onSurfaceVariant,
            selectedSupportingContentColor = onSurfaceVariant,
        )
    }
