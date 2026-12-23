package li.auna.librewellbeing.ui.export

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import li.auna.librewellbeing.domain.model.ExportFormat
import li.auna.librewellbeing.domain.model.ExportProgress
import li.auna.librewellbeing.domain.repository.HistoryExporter

class ExportViewModel(private val exporter: HistoryExporter) : ViewModel() {
    private val mutableState = MutableStateFlow(ExportState())
    val state = mutableState.asStateFlow()

    private var writing: Job? = null

    fun select(range: ExportRange) = mutableState.update { it.copy(range = range) }

    fun select(format: ExportFormat) = mutableState.update { it.copy(format = format) }

    fun export(documentUri: String) {
        val request = state.value.request(LocalDate.now())
        show(ExportStep.Writing(0f))
        writing = viewModelScope.launch {
            exporter
                .export(request, documentUri)
                .catch { cause ->
                    if (cause is IOException || cause is SQLException) show(ExportStep.Failed)
                    else throw cause
                }
                .collect { show(it.toStep()) }
        }
    }

    fun cancel() {
        writing?.cancel()
        show(ExportStep.Choosing)
    }

    fun startOver() = show(ExportStep.Choosing)

    private fun show(step: ExportStep) = mutableState.update { it.copy(step = step) }
}

private fun ExportProgress.toStep(): ExportStep =
    when (this) {
        is ExportProgress.Writing -> ExportStep.Writing(fraction)
        is ExportProgress.Finished -> ExportStep.Finished(sessions)
    }
