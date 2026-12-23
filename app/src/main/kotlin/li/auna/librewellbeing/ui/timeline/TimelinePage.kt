package li.auna.librewellbeing.ui.timeline

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.Message
import li.auna.librewellbeing.ui.components.ProblemBanner
import li.auna.librewellbeing.ui.components.TwoPartList
import li.auna.librewellbeing.ui.components.rememberTwoPartState
import li.auna.librewellbeing.ui.components.usage.UsageHero
import li.auna.librewellbeing.ui.components.usage.UsageSummary
import li.auna.librewellbeing.ui.system.CollectionProblem

@Composable
fun TimelinePage(
    report: UsageReport,
    isToday: Boolean,
    problem: CollectionProblem?,
    onOpenApp: (packageName: String) -> Unit,
    onResume: () -> Unit,
) {
    var openBlocks by rememberSaveable { mutableStateOf(emptySet<String>()) }
    val rows = remember(report, openBlocks) { timelineRows(report, openBlocks) }
    val summary = remember(report) { report.summary() }
    val list = rememberTwoPartState()
    val scope = rememberCoroutineScope()
    val mainItems = if (problem == null) 1 else 2

    fun scrollTo(row: Int) {
        scope.launch { list.scrollToSide(row + HEADER_ITEMS, mainItems) }
    }

    TwoPartList(
        state = list,
        main = {
            problem?.let {
                item("problem") { ProblemBanner(it, onResume, Modifier.padding(bottom = 10.dp)) }
            }
            item("hero") {
                UsageHero(summary, GroupEdges.Single) { entry -> scrollTo(rows.indexOf(entry)) }
            }
        },
        side = {
            if (report.timeline.isEmpty() && report.coverage.fraction > 0f)
                item("empty") { NothingUsed() }
            else
                timelineSection(
                    rows = rows,
                    zone = report.zone,
                    onLatest = { scrollTo(rows.lastIndex) }.takeIf { isToday },
                    onToggle = { id ->
                        openBlocks = if (id in openBlocks) openBlocks - id else openBlocks + id
                    },
                    onOpenApp = onOpenApp,
                )
        },
    )
}

private fun List<TimelineRow>.indexOf(entry: TimelineEntry) = indexOfLast {
    it is TimelineRow.Block && it.block.range.start <= entry.range.start
}

private fun UsageReport.summary() =
    UsageSummary(
        period = period,
        zone = zone,
        elapsed = elapsed,
        total = screenTime,
        previousTotal = previousScreenTime,
        entries = timeline.flatMap { it.entries },
        coverage = coverage,
    )

@Composable
private fun NothingUsed() {
    Message(
        icon = R.drawable.ic_bedtime,
        title = stringResource(R.string.nothing_used),
        text = stringResource(R.string.nothing_used_text),
    )
}
