package li.auna.librewellbeing.ui.components.ribbon

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.ZoneId
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.ui.format.LocalFormats

private val LabelSteps = listOf(6, 12, 24)

private class PlacedLabel(val text: TextLayoutResult, val left: Float) {
    val right = left + text.size.width
}

@Composable
fun HourAxis(date: LocalDate, range: TimeRange, zone: ZoneId, modifier: Modifier = Modifier) {
    val formats = LocalFormats.current
    val measurer = rememberTextMeasurer()
    val style =
        MaterialTheme.typography.labelSmall.copy(
            color = LocalContentColor.current.copy(alpha = 0.8f)
        )
    val height = with(LocalDensity.current) { style.lineHeight.toDp() }
    Spacer(
        modifier
            .fillMaxWidth()
            .height(height)
            .clearAndSetSemantics {}
            .drawWithCache {
                fun labels(step: Int) =
                    (0..HOURS_PER_DAY step step).map { hour ->
                        val text = measurer.measure(formats.hour(hour % HOURS_PER_DAY), style)
                        val center = range.xOf(hourInstant(date, hour, zone), size.width)
                        val left = center - text.size.width / 2f
                        PlacedLabel(text, left.coerceIn(0f, size.width - text.size.width))
                    }
                val labels =
                    LabelSteps.map(::labels).first { it.haveRoom(8.dp.toPx()) || it.size == 2 }
                onDrawBehind { labels.forEach { drawText(it.text, topLeft = Offset(it.left, 0f)) } }
            }
    )
}

private fun List<PlacedLabel>.haveRoom(gap: Float): Boolean =
    zipWithNext().all { (before, after) -> before.right + gap <= after.left }
