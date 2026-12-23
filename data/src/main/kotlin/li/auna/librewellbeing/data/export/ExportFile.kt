package li.auna.librewellbeing.data.export

import li.auna.librewellbeing.domain.model.UsageReport

interface ExportFile {
    fun begin(about: ExportAbout)

    fun write(day: UsageReport)

    fun end()
}

data class ExportAbout(
    val generatedAt: String,
    val zone: String,
    val firstDay: String,
    val lastDay: String,
    val definitions: List<MetricDefinition>,
)

data class MetricDefinition(val metric: String, val meaning: String)

const val EXPORT_VERSION = 1
