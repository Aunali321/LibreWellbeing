package li.auna.librewellbeing.domain.repository

import kotlinx.coroutines.flow.Flow
import li.auna.librewellbeing.domain.model.ExportProgress
import li.auna.librewellbeing.domain.model.ExportRequest

interface HistoryExporter {
    fun export(request: ExportRequest, documentUri: String): Flow<ExportProgress>
}
