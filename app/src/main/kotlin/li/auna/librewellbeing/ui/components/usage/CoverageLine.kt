@file:OptIn(ExperimentalMaterial3Api::class)

package li.auna.librewellbeing.ui.components.usage

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.Coverage
import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.GapReason
import li.auna.librewellbeing.domain.model.unionDuration
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.RowDuration
import li.auna.librewellbeing.ui.format.LocalFormats
import li.auna.librewellbeing.ui.theme.Dimens

@Composable
fun CoverageLine(coverage: Coverage, zone: ZoneId) {
    var explaining by rememberSaveable { mutableStateOf(false) }
    val missing = coverage.gaps.map { it.range }.unionDuration()
    Row(
        Modifier.clip(CircleShape)
            .clickable(onClickLabel = stringResource(R.string.explain)) { explaining = true }
            .minimumInteractiveComponentSize(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_info), contentDescription = null, Modifier.size(16.dp))
        Text(
            stringResource(R.string.not_recorded, LocalFormats.current.duration(missing)),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    if (explaining) CoverageSheet(coverage.gaps, zone, onDismiss = { explaining = false })
}

@Composable
private fun CoverageSheet(gaps: List<CoverageGap>, zone: ZoneId, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        LazyColumn(
            Modifier.padding(horizontal = Dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.groupGap),
        ) {
            item {
                Column(Modifier.padding(start = 4.dp, bottom = 16.dp)) {
                    Text(
                        stringResource(R.string.coverage_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        stringResource(R.string.coverage_text),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            itemsIndexed(gaps) { index, gap -> GapItem(gap, zone, GroupEdges.of(index, gaps.size)) }
        }
    }
}

@Composable
private fun GapItem(gap: CoverageGap, zone: ZoneId, edges: GroupEdges) {
    val formats = LocalFormats.current
    val day = Instant.ofEpochMilli(gap.range.start).atZone(zone).toLocalDate()
    GroupItem(
        title = stringResource(gap.reason.text),
        edges = edges,
        supporting = { Text("${formats.date(day)}, ${formats.timeRange(gap.range, zone)}") },
        trailing = { RowDuration(gap.range.duration) },
    )
}

@get:StringRes
private val GapReason.text: Int
    get() =
        when (this) {
            GapReason.BEFORE_TRACKING -> R.string.gap_before_tracking
            GapReason.COLLECTION_INTERRUPTED -> R.string.gap_interrupted
            GapReason.CLOCK_CHANGED -> R.string.gap_clock
            GapReason.TRACKING_PAUSED -> R.string.gap_paused
        }
