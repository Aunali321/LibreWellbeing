package li.auna.librewellbeing.ui.timeline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TimeWidth = 62.sp
private val RailWidth = 24.dp

data class RailStyle(val color: Color, val solid: Boolean)

@Composable
fun RailRow(
    style: RailStyle,
    modifier: Modifier = Modifier,
    start: String? = null,
    end: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Times(start, end)
        RailPiece(style)
        content()
    }
}

@Composable
private fun Times(start: String?, end: String?) {
    Column(
        Modifier.width(with(LocalDensity.current) { TimeWidth.toDp() })
            .fillMaxHeight()
            .padding(vertical = 8.dp)
            .clearAndSetSemantics {}
    ) {
        start?.let { Text(it, style = MaterialTheme.typography.labelMedium, maxLines = 1) }
        Spacer(Modifier.weight(1f))
        end?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RailPiece(style: RailStyle) {
    Box(
        Modifier.width(RailWidth).fillMaxHeight().drawBehind {
            val width = if (style.solid) 6.dp.toPx() else 3.dp.toPx()
            val inset = width / 2 + 1.dp.toPx()
            drawLine(
                style.color,
                start = Offset(6.dp.toPx(), inset),
                end = Offset(6.dp.toPx(), size.height - inset),
                strokeWidth = width,
                cap = StrokeCap.Round,
                pathEffect =
                    if (style.solid) null
                    else PathEffect.dashPathEffect(floatArrayOf(0.1f, 8.dp.toPx())),
            )
        }
    )
}
