package li.auna.librewellbeing.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.Insight
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.components.SectionHeader
import li.auna.librewellbeing.ui.components.ShapedIcon

fun LazyListScope.insightsSection(insights: List<Insight>, zone: ZoneId) {
    if (insights.isEmpty()) return
    item("insights") { SectionHeader(stringResource(R.string.insights)) }
    itemsIndexed(insights, key = { _, insight -> insight::class.java.simpleName }) { index, insight
        ->
        InsightCard(insightText(insight, zone), GroupEdges.of(index, insights.size))
    }
}

@Composable
private fun InsightCard(insight: InsightText, edges: GroupEdges) {
    GroupPanel(edges, Modifier.semantics(mergeDescendants = true) {}) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapedIcon(
                insight.icon,
                shape = insight.shape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                size = 56.dp,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    insight.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(insight.figure, style = MaterialTheme.typography.headlineSmall)
                Text(
                    insight.text,
                    Modifier.padding(top = 2.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
