package li.auna.librewellbeing.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

@Composable
fun DestinationToolbar(
    visible: Boolean,
    selected: Destination,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val slide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    AnimatedVisibility(
        visible,
        modifier,
        enter = slideInVertically(slide) { it * 2 },
        exit = slideOutVertically(slide) { it * 2 },
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
            modifier = Modifier.selectableGroup(),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Destination.entries.forEach { destination ->
                    DestinationButton(destination, destination == selected) {
                        onSelect(destination)
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationButton(destination: Destination, selected: Boolean, onClick: () -> Unit) {
    val label = stringResource(destination.label)
    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = Modifier.semantics { role = Role.Tab },
        shapes = ToggleButtonShapes(CircleShape, MaterialTheme.shapes.medium, CircleShape),
        colors =
            ToggleButtonDefaults.colors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
    ) {
        Icon(
            painterResource(if (selected) destination.selectedIcon else destination.icon),
            contentDescription = label.takeUnless { selected },
        )
        AnimatedVisibility(
            selected,
            enter = fadeIn() + expandHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()),
            exit = fadeOut() + shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()),
        ) {
            Text(label, Modifier.padding(start = 8.dp), maxLines = 1)
        }
    }
}
