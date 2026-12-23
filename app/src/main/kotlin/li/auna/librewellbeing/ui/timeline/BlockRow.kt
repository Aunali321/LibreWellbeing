package li.auna.librewellbeing.ui.timeline

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.model.TimelineBlock
import li.auna.librewellbeing.ui.components.AppIconStack
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.format.LocalFormats

private const val MAX_ICONS = 3

@Composable
fun BlockRow(
    row: TimelineRow.Block,
    zone: ZoneId,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val block = row.block
    val formats = LocalFormats.current
    val apps = remember(block) { block.appsByUse() }
    val ongoing = block.entries.any { it.ongoing }
    val times = formats.timeRange(block.range, zone)
    val state = row.open?.let { stringResource(if (it) R.string.expanded else R.string.collapsed) }
    RailRow(
        style = usedRail(ongoing),
        modifier = modifier,
        start = formats.time(block.range.start, zone),
        end =
            when {
                row.open == true -> null
                ongoing -> stringResource(R.string.now)
                else -> formats.time(block.range.end, zone)
            },
    ) {
        Surface(
            onClick = onClick,
            modifier =
                Modifier.weight(1f).semantics {
                    contentDescription = times
                    state?.let { stateDescription = it }
                },
            shape = if (row.open == true) GroupEdges.Top.shape() else GroupEdges.Single.shape(),
            color = MaterialTheme.colorScheme.surfaceBright,
        ) {
            Row(
                Modifier.heightIn(min = 76.dp).padding(start = 20.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BlockText(apps, block.screenTime, Modifier.weight(1f))
                AppIconStack(apps.take(MAX_ICONS).map { it.packageName })
                row.open?.let { UnfoldArrow(it) }
            }
        }
    }
}

@Composable
private fun BlockText(apps: List<AppInfo>, screenTime: Long, modifier: Modifier) {
    val formats = LocalFormats.current
    val spoken = formats.spokenDuration(screenTime)
    Column(modifier.padding(vertical = 12.dp)) {
        Text(
            if (apps.size == 1) apps.first().label
            else stringResource(R.string.and_more, apps.first().label, apps.size - 1),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            formats.duration(screenTime),
            Modifier.semantics { contentDescription = spoken },
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun UnfoldArrow(open: Boolean) {
    val rotation by
        animateFloatAsState(if (open) 180f else 0f, MaterialTheme.motionScheme.fastSpatialSpec())
    Icon(
        painterResource(R.drawable.ic_expand_more),
        contentDescription = null,
        Modifier.graphicsLayer { rotationZ = rotation },
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
internal fun usedRail(ongoing: Boolean) =
    RailStyle(
        if (ongoing) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
        solid = true,
    )

private fun TimelineBlock.appsByUse(): List<AppInfo> =
    entries
        .groupBy { it.app }
        .entries
        .sortedByDescending { (_, uses) -> uses.sumOf { it.range.duration } }
        .map { it.key }
