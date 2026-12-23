package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.ui.theme.Dimens

data class Stat(val label: String, val value: String)

@Composable
fun StatRow(vararg stats: Stat) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(Dimens.groupGap),
    ) {
        stats.forEach { StatTile(it, Modifier.weight(1f).fillMaxHeight()) }
    }
}

@Composable
private fun StatTile(stat: Stat, modifier: Modifier) {
    GroupPanel(
        edges = GroupEdges.Middle,
        modifier = modifier.semantics(mergeDescendants = true) {},
        contentPadding = PaddingValues(horizontal = Dimens.groupPadding, vertical = 14.dp),
    ) {
        Text(
            stat.label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        Text(stat.value, style = MaterialTheme.typography.headlineSmall)
    }
}
