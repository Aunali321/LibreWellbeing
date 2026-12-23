package li.auna.librewellbeing.ui.timeline

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.SectionHeader

internal const val HEADER_ITEMS = 1

internal fun LazyListScope.timelineSection(
    rows: List<TimelineRow>,
    zone: ZoneId,
    onLatest: (() -> Unit)?,
    onToggle: (blockId: String) -> Unit,
    onOpenApp: (packageName: String) -> Unit,
) {
    item("timeline") {
        SectionHeader(stringResource(R.string.timeline)) {
            onLatest?.let {
                TextButton(it, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(R.string.latest))
                }
            }
        }
    }
    items(rows, key = { it.key }, contentType = { it::class }) { row ->
        val motion = Modifier.animateItem()
        when (row) {
            is TimelineRow.Block ->
                BlockRow(
                    row,
                    zone,
                    onClick = {
                        if (row.open == null) onOpenApp(row.block.entries.single().app.packageName)
                        else onToggle(row.block.id)
                    },
                    modifier = motion,
                )
            is TimelineRow.Entry ->
                EntryRow(
                    row.entry,
                    zone,
                    edges = if (row.last) GroupEdges.Bottom else GroupEdges.Middle,
                    onClick = { onOpenApp(row.entry.app.packageName) },
                    modifier = motion,
                )
            is TimelineRow.Break -> BreakRow(row, motion)
            is TimelineRow.Pause -> PauseRow(row, motion)
        }
    }
}
