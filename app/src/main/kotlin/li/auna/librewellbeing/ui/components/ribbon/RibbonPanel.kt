package li.auna.librewellbeing.ui.components.ribbon

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.TimelineEntry

private val PickTolerance = TimeUnit.MINUTES.toMillis(25)

@Composable
fun RibbonPanel(
    period: ReportPeriod,
    zone: ZoneId,
    elapsed: TimeRange,
    entries: List<TimelineEntry>,
    gaps: List<CoverageGap>,
    modifier: Modifier = Modifier,
    onShow: ((TimelineEntry) -> Unit)? = null,
    caption: @Composable () -> Unit,
) {
    var selectedId by remember(period) { mutableStateOf<String?>(null) }
    val selected = entries.find { it.id == selectedId }
    val haptics = LocalHapticFeedback.current
    val days =
        remember(period, zone, elapsed, entries, gaps) {
            ribbonDays(period, zone, elapsed, entries, gaps)
        }

    fun pick(instant: Long, scrubbing: Boolean) {
        val id = entries.nearestTo(instant, within = PickTolerance)?.id
        if (scrubbing && id != null && id != selectedId)
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        selectedId = id.takeIf { scrubbing || it != selectedId }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AnimatedContent(selected, contentKey = { it?.id }) { entry ->
            Box(Modifier.fillMaxWidth().heightIn(min = 44.dp), Alignment.CenterStart) {
                if (entry == null) caption()
                else SessionCaption(entry, zone, dated = days.size > 1, onShow)
            }
        }
        // Time runs left to right in every language.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            RibbonRows(
                period,
                zone,
                days,
                entries,
                selected,
                ::pick,
                onSelect = { selectedId = it?.id },
            )
        }
    }
}
