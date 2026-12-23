package li.auna.librewellbeing.ui.components.ribbon

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.domain.model.TimeRange

data class RibbonColors(val session: Color, val track: Color, val future: Color, val hatch: Color)

class RibbonPaths(val outline: Path, val sessions: Path, val gaps: List<PixelRun>, val now: Float?)

fun RibbonDay.paths(size: Size, corner: Float, sessionCorner: Float): RibbonPaths {
    val outline = Path().apply { addRoundRect(RoundRect(size.toRect(), CornerRadius(corner))) }
    return RibbonPaths(
        outline = outline,
        sessions = sessionPath(sessions, size, sessionCorner),
        gaps = pixelRuns(gaps, range, size.width),
        now = elapsed?.takeIf { it.end < range.end }?.let { range.xOf(it.end, size.width) },
    )
}

fun RibbonDay.sessionPath(sessions: List<TimeRange>, size: Size, corner: Float): Path =
    Path().apply {
        pixelRuns(sessions, range, size.width).forEach { run ->
            val radius = minOf(corner, (run.right - run.left) / 2)
            addRoundRect(RoundRect(run.left, 0f, run.right, size.height, CornerRadius(radius)))
        }
    }

fun DrawScope.drawRibbon(day: RibbonDay, paths: RibbonPaths, colors: RibbonColors) {
    val recorded = day.elapsed?.let { day.range.xOf(it.end, size.width) } ?: 0f
    clipPath(paths.outline) {
        drawRect(colors.future)
        drawRect(colors.track, size = Size(recorded, size.height))
        paths.gaps.forEach { drawHatch(it, colors.hatch) }
        drawPath(paths.sessions, colors.session)
    }
}

fun DrawScope.drawNow(x: Float, color: Color) {
    val overshoot = 4.dp.toPx()
    drawLine(
        color,
        start = Offset(x, -overshoot),
        end = Offset(x, size.height + overshoot),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawHatch(run: PixelRun, color: Color) {
    val step = 6.dp.toPx()
    clipRect(left = run.left, right = run.right) {
        var x = run.left - size.height
        while (x < run.right) {
            drawLine(
                color,
                start = Offset(x, size.height),
                end = Offset(x + size.height, 0f),
                strokeWidth = 1.dp.toPx(),
            )
            x += step
        }
    }
}

private fun Size.toRect() = Rect(Offset.Zero, this)
