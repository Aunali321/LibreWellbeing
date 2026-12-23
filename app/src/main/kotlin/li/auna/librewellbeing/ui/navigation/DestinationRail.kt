package li.auna.librewellbeing.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

@Composable
fun DestinationRail(selected: Destination, onSelect: (Destination) -> Unit) {
    WideNavigationRail(
        colors =
            WideNavigationRailDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
    ) {
        Destination.entries.forEach { destination ->
            val current = destination == selected
            WideNavigationRailItem(
                selected = current,
                onClick = { onSelect(destination) },
                icon = {
                    Icon(
                        painterResource(
                            if (current) destination.selectedIcon else destination.icon
                        ),
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(destination.label)) },
                railExpanded = false,
            )
        }
    }
}
