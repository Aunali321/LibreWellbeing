package li.auna.librewellbeing.domain.model

import java.time.LocalDate

enum class ExportFormat(val mimeType: String, val extension: String) {
    JSON("application/json", "json"),
    CSV("text/csv", "csv"),
}

data class ExportRequest(
    val firstDay: LocalDate,
    val lastDay: LocalDate,
    val format: ExportFormat,
) {
    init {
        require(lastDay >= firstDay) { "Export ends before it starts" }
    }
}

sealed interface ExportProgress {
    data class Writing(val fraction: Float) : ExportProgress

    data class Finished(val sessions: Int) : ExportProgress
}
