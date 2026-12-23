package li.auna.librewellbeing.data.export

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.net.toUri
import java.io.FileNotFoundException
import java.io.Writer
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import li.auna.librewellbeing.data.R
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.model.ExportFormat
import li.auna.librewellbeing.domain.model.ExportProgress
import li.auna.librewellbeing.domain.model.ExportRequest
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.repository.HistoryExporter
import li.auna.librewellbeing.domain.repository.UsageReports

class DocumentExporter(
    private val context: Context,
    private val collector: UsageCollector,
    private val reports: UsageReports,
) : HistoryExporter {
    override fun export(request: ExportRequest, documentUri: String): Flow<ExportProgress> =
        flow {
                val uri = documentUri.toUri()
                var sessions: Int? = null
                try {
                    collector.collect()
                    sessions =
                        openWriter(uri).use { writer ->
                            write(request, writer) { emit(ExportProgress.Writing(it)) }
                        }
                } finally {
                    if (sessions == null) delete(uri)
                }
                emit(ExportProgress.Finished(sessions))
            }
            .flowOn(Dispatchers.IO)

    private suspend fun write(
        request: ExportRequest,
        writer: Writer,
        onProgress: suspend (Float) -> Unit,
    ): Int {
        val file =
            when (request.format) {
                ExportFormat.JSON -> JsonExport(writer)
                ExportFormat.CSV -> CsvExport(writer)
            }
        val days = ChronoUnit.DAYS.between(request.firstDay, request.lastDay) + 1
        var sessions = 0
        onProgress(0f)
        file.begin(about(request))
        for (day in 0 until days) {
            val report = reports.observe(ReportPeriod.day(request.firstDay.plusDays(day))).first()
            file.write(report)
            sessions += report.timeline.sumOf { it.entries.size }
            onProgress((day + 1f) / days)
        }
        file.end()
        return sessions
    }

    private fun about(request: ExportRequest): ExportAbout {
        val zone = ZoneId.systemDefault()
        return ExportAbout(
            generatedAt = zone.format(System.currentTimeMillis()),
            zone = zone.id,
            firstDay = request.firstDay.toString(),
            lastDay = minOf(request.lastDay, LocalDate.now(zone)).toString(),
            definitions =
                listOf(
                    MetricDefinition("screenTime", context.getString(R.string.export_screen_time)),
                    MetricDefinition("appUsage", context.getString(R.string.export_app_usage)),
                    MetricDefinition("opens", context.getString(R.string.export_opens)),
                    MetricDefinition("unlocks", context.getString(R.string.export_unlocks)),
                    MetricDefinition(
                        "screenActivations",
                        context.getString(R.string.export_screen_activations),
                    ),
                    MetricDefinition("coverage", context.getString(R.string.export_coverage)),
                ),
        )
    }

    private fun openWriter(uri: Uri): Writer =
        context.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()
            ?: throw FileNotFoundException("The document provider did not open $uri")

    private fun delete(uri: Uri) {
        try {
            DocumentsContract.deleteDocument(context.contentResolver, uri)
        } catch (_: FileNotFoundException) {
            // The provider already dropped the document.
        }
    }
}
