package li.auna.librewellbeing.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppUsage
import li.auna.librewellbeing.ui.components.AppIcon
import li.auna.librewellbeing.ui.components.ChangeLabel
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.RowDuration
import li.auna.librewellbeing.ui.format.LocalFormats

private val AmountWidth = 104.dp

@Composable
internal fun AppRow(
    usage: AppUsage,
    metric: Metric,
    highest: Long,
    edges: GroupEdges,
    onClick: () -> Unit,
) {
    val formats = LocalFormats.current
    val opens = pluralStringResource(R.plurals.opens, usage.opens, usage.opens)
    val byOpens = metric == Metric.OPENS
    GroupItem(
        title = usage.app.label,
        edges = edges,
        onClick = onClick,
        leading = { AppIcon(usage.app.packageName) },
        supporting = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (byOpens) formats.duration(usage.screenTime) else opens)
                ShareBar(checkNotNull(usage.amount(metric)).toFloat() / highest)
            }
        },
        trailing = {
            if (byOpens)
                Text(
                    formats.count(usage.opens.toLong()),
                    style = MaterialTheme.typography.titleMedium,
                )
            else
                Column(Modifier.widthIn(min = AmountWidth), horizontalAlignment = Alignment.End) {
                    RowDuration(usage.screenTime)
                    usage.previousScreenTime?.let { ChangeLabel(usage.screenTime, it) }
                }
        },
    )
}

@Composable
private fun ShareBar(share: Float) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.secondaryContainer
    Spacer(
        Modifier.fillMaxWidth().padding(bottom = 4.dp).height(6.dp).drawBehind {
            val radius = CornerRadius(size.height / 2)
            val width = (size.width * share).coerceAtLeast(size.height)
            val left = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - width
            drawRoundRect(track, cornerRadius = radius)
            drawRoundRect(
                color,
                topLeft = Offset(left, 0f),
                size = Size(width, size.height),
                cornerRadius = radius,
            )
        }
    )
}
