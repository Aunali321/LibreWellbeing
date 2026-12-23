package li.auna.librewellbeing.ui.components.chart

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.ui.format.Formats
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
fun BarChart(
    bars: List<Bar>,
    unit: BarUnit,
    selected: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 148.dp,
) {
    val formats = LocalFormats.current
    val measurer = rememberTextMeasurer()
    val scale = remember(bars, unit) { unit.scaleUpTo(bars.maxOf { it.value ?: 0 }) }
    val style = barChartStyle()
    val axisLabels =
        remember(scale, unit, measurer, formats, style) {
            scale.marks.map { measurer.measure(formats.mark(it, unit), style.label) }
        }
    val density = LocalDensity.current
    val labelHeight = with(density) { style.label.lineHeight.toDp() + 8.dp }
    val inset = with(density) { axisLabels.maxOf { it.size.width }.toDp() + 10.dp }
    // Time runs left to right in every language.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier.fillMaxWidth().height(height + labelHeight).drawWithCache {
                val layout = barChartLayout(bars, axisLabels, inset.toPx(), measurer, style)
                onDrawBehind { drawBarChart(layout, bars, scale, selected, style) }
            }
        ) {
            BarTargets(bars, selected, onSelect, Modifier.matchParentSize().padding(start = inset))
        }
    }
}

@Composable
private fun BarTargets(
    bars: List<Bar>,
    selected: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    Row(modifier.selectableGroup()) {
        bars.forEachIndexed { index, bar ->
            Box(
                Modifier.weight(1f)
                    .fillMaxHeight()
                    .onFocusChanged { if (it.isFocused) onSelect(index) }
                    .selectable(
                        selected = index == selected,
                        interactionSource = null,
                        indication = null,
                        onClick = { onSelect(index) },
                    )
                    .semantics { contentDescription = bar.spoken }
            )
        }
    }
}

private fun Formats.mark(value: Long, unit: BarUnit): String =
    when (unit) {
        BarUnit.DURATION -> roundDuration(value)
        BarUnit.COUNT -> count(value)
    }
