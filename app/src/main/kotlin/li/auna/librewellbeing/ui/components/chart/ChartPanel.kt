package li.auna.librewellbeing.ui.components.chart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel

@Composable
fun ChartPanel(
    title: String,
    bars: List<Bar>,
    selected: Int,
    onSelect: (Int) -> Unit,
    edges: GroupEdges,
    modifier: Modifier = Modifier,
) {
    GroupPanel(edges, modifier) {
        FlowRow(
            Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                bars[selected].detail,
                Modifier.clearAndSetSemantics {},
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        BarChart(bars, BarUnit.DURATION, selected, onSelect)
    }
}

@Composable
fun PickableChart(title: String, bars: List<Bar>, length: PeriodLength, edges: GroupEdges) {
    var picked by rememberSaveable(length) { mutableStateOf<Int?>(null) }
    ChartPanel(
        title = title,
        bars = bars,
        selected = picked ?: bars.initial(length),
        onSelect = { picked = it },
        edges = edges,
    )
}
