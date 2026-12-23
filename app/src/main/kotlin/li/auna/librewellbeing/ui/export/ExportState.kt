package li.auna.librewellbeing.ui.export

import java.time.LocalDate
import li.auna.librewellbeing.domain.model.ExportFormat
import li.auna.librewellbeing.domain.model.ExportRequest

sealed interface ExportRange {
    data class LastDays(val days: Long) : ExportRange

    data class Custom(val firstDay: LocalDate, val lastDay: LocalDate) : ExportRange
}

sealed interface ExportStep {
    data object Choosing : ExportStep

    data class Writing(val fraction: Float) : ExportStep

    data class Finished(val sessions: Int) : ExportStep

    data object Failed : ExportStep
}

data class ExportState(
    val range: ExportRange = ExportRange.LastDays(30),
    val format: ExportFormat = ExportFormat.CSV,
    val step: ExportStep = ExportStep.Choosing,
) {
    fun request(today: LocalDate): ExportRequest =
        when (range) {
            is ExportRange.LastDays -> ExportRequest(today.minusDays(range.days - 1), today, format)
            is ExportRange.Custom -> ExportRequest(range.firstDay, range.lastDay, format)
        }
}
