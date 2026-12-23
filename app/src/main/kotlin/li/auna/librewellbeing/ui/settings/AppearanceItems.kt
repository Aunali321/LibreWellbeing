package li.auna.librewellbeing.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppPreferences
import li.auna.librewellbeing.domain.model.ThemeMode
import li.auna.librewellbeing.ui.components.ChoiceRow
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.components.GroupSwitch
import li.auna.librewellbeing.ui.components.ShapedIcon

@Composable
fun AppearanceItems(
    preferences: AppPreferences,
    onTheme: (ThemeMode) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
) {
    GroupPanel(GroupEdges.Top, contentPadding = PaddingValues(16.dp)) {
        Row(
            Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapedIcon(R.drawable.ic_dark_mode)
            Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
        }
        ChoiceRow(
            options = ThemeMode.entries,
            selected = preferences.theme,
            label = { themeName(it) },
            onSelect = onTheme,
            modifier = Modifier.fillMaxWidth(),
            buttonModifier = { Modifier.weight(1f) },
        )
    }
    GroupSwitch(
        title = stringResource(R.string.dynamic_color),
        edges = GroupEdges.Bottom,
        checked = preferences.dynamicColor,
        onCheckedChange = onDynamicColor,
        leading = { ShapedIcon(R.drawable.ic_palette) },
        supporting = { Text(stringResource(R.string.dynamic_color_text)) },
    )
}

@Composable
private fun themeName(theme: ThemeMode): String =
    stringResource(
        when (theme) {
            ThemeMode.SYSTEM -> R.string.theme_system
            ThemeMode.LIGHT -> R.string.theme_light
            ThemeMode.DARK -> R.string.theme_dark
        }
    )
