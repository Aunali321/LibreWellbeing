package li.auna.librewellbeing.ui.components.ribbon

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.domain.model.TimeRange

@Composable
fun DayRibbon(
    day: RibbonDay,
    selected: TimeRange?,
    dimmed: Boolean,
    onPick: (instant: Long, scrubbing: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pick by rememberUpdatedState(onPick)
    val content = LocalContentColor.current
    val inset = MaterialTheme.colorScheme.surfaceBright
    val session = MaterialTheme.colorScheme.primary
    val colors =
        RibbonColors(
            session = if (dimmed) session.copy(alpha = 0.35f) else session,
            track = inset.copy(alpha = 0.7f),
            future = inset.copy(alpha = 0.3f),
            hatch = content.copy(alpha = 0.3f),
        )
    Spacer(
        modifier
            .pointerInput(day.range) {
                detectTapGestures { pick(day.range.instantAt(it.x, size.width.toFloat()), false) }
            }
            .pointerInput(day.range) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { pick(day.range.instantAt(it.x, size.width.toFloat()), true) },
                    onDrag = { change, _ ->
                        change.consume()
                        pick(day.range.instantAt(change.position.x, size.width.toFloat()), true)
                    },
                )
            }
            .drawWithCache {
                val corner = 4.dp.toPx()
                val paths = day.paths(size, corner = size.height / 3, sessionCorner = corner)
                val highlight = selected?.let { day.sessionPath(listOf(it), size, corner) }
                onDrawBehind {
                    drawRibbon(day, paths, colors)
                    highlight?.let { drawPath(it, session) }
                    paths.now?.let { drawNow(it, content) }
                }
            }
    )
}
