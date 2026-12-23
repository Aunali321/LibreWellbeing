package li.auna.librewellbeing.ui.components.chart

import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp

class BarChartLayout(
    val axisLabels: List<TextLayoutResult>,
    val barLabels: List<TextLayoutResult?>,
    val selectedLabels: List<TextLayoutResult?>,
    val inset: Float,
    val plotTop: Float,
    val plotHeight: Float,
    val slots: BarSlots,
) {
    val plotBottom = plotTop + plotHeight
}

fun CacheDrawScope.barChartLayout(
    bars: List<Bar>,
    axisLabels: List<TextLayoutResult>,
    inset: Float,
    measurer: TextMeasurer,
    style: BarChartStyle,
): BarChartLayout {
    val lineHeight = axisLabels.first().size.height.toFloat()
    return BarChartLayout(
        axisLabels = axisLabels,
        barLabels = bars.map { bar -> bar.label?.let { measurer.measure(it, style.label) } },
        selectedLabels =
            bars.map { bar -> bar.label?.let { measurer.measure(it, style.selectedLabel) } },
        inset = inset,
        plotTop = lineHeight / 2,
        plotHeight = size.height - lineHeight * 1.5f - 8.dp.toPx(),
        slots = BarSlots.of(bars.size, size.width - inset, maxBar = 32.dp.toPx()),
    )
}

fun DrawScope.drawBarChart(
    layout: BarChartLayout,
    bars: List<Bar>,
    scale: BarScale,
    selected: Int?,
    style: BarChartStyle,
) {
    drawAxis(layout, style)
    bars.forEachIndexed { index, bar ->
        val isSelected = index == selected
        val center = layout.inset + layout.slots.center(index)
        bar.value?.let { value ->
            val height = value.toFloat() / scale.max * layout.plotHeight
            val color = if (isSelected) style.selectedBar else style.bar
            drawBar(center, height, layout, color)
        }
        val label = if (isSelected) layout.selectedLabels[index] else layout.barLabels[index]
        label?.let {
            val left = (center - it.size.width / 2f).coerceAtMost(size.width - it.size.width)
            drawText(it, topLeft = Offset(left, size.height - it.size.height))
        }
    }
}

private fun DrawScope.drawAxis(layout: BarChartLayout, style: BarChartStyle) {
    val dashes = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx()))
    layout.axisLabels.forEachIndexed { index, label ->
        val y = layout.plotBottom - layout.plotHeight * index / layout.axisLabels.lastIndex
        drawText(label, topLeft = Offset(0f, y - label.size.height / 2f))
        drawLine(
            style.grid,
            start = Offset(layout.inset, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dashes,
        )
    }
}

private fun DrawScope.drawBar(center: Float, height: Float, layout: BarChartLayout, color: Color) {
    val width = layout.slots.bar
    val visible = height.coerceAtLeast(2.dp.toPx())
    drawRoundRect(
        color,
        topLeft = Offset(center - width / 2, layout.plotBottom - visible),
        size = Size(width, visible),
        cornerRadius = CornerRadius(minOf(width, visible) / 2),
    )
}
