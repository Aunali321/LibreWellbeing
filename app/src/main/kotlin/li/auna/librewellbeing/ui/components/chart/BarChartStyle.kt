package li.auna.librewellbeing.ui.components.chart

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

data class BarChartStyle(
    val bar: Color,
    val selectedBar: Color,
    val grid: Color,
    val label: TextStyle,
    val selectedLabel: TextStyle,
)

@Composable
fun barChartStyle(): BarChartStyle {
    val colors = MaterialTheme.colorScheme
    val label = MaterialTheme.typography.labelSmall
    return BarChartStyle(
        bar = colors.primary.copy(alpha = 0.36f),
        selectedBar = colors.primary,
        grid = colors.outlineVariant.copy(alpha = 0.5f),
        label = label.copy(color = colors.onSurfaceVariant),
        selectedLabel = label.copy(color = colors.primary),
    )
}
