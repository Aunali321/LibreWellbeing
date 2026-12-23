package li.auna.librewellbeing.data.export

import java.io.Writer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import li.auna.librewellbeing.domain.model.UsageReport

class JsonExport(private val writer: Writer) : ExportFile {
    private var isFirstDay = true

    override fun begin(about: ExportAbout) {
        val header =
            JsonHeader(
                generatedAt = about.generatedAt,
                timeZone = about.zone,
                firstDay = about.firstDay,
                lastDay = about.lastDay,
                definitions = about.definitions.associate { it.metric to it.meaning },
            )
        writer.append("{\"schemaVersion\":$EXPORT_VERSION,\"export\":")
        writer.append(Json.encodeToString(header)).append(",\"days\":[")
    }

    override fun write(day: UsageReport) {
        if (!isFirstDay) writer.append(',')
        isFirstDay = false
        writer.append(Json.encodeToString(day.toJson()))
    }

    override fun end() {
        writer.append("]}")
        writer.flush()
    }

    private fun UsageReport.toJson() =
        JsonDay(
            date = period.firstDay.toString(),
            start = zone.format(elapsed.start),
            end = zone.format(elapsed.end),
            screenTimeMs = screenTime,
            opens = opens,
            unlocks = unlocks,
            screenActivations = screenActivations,
            coverage = coverage.fraction,
            gaps =
                coverage.gaps.map {
                    JsonGap(
                        start = zone.format(it.range.start),
                        end = zone.format(it.range.end),
                        reason = it.reason.name.lowercase(),
                    )
                },
            apps =
                apps.map {
                    JsonApp(
                        packageName = it.app.packageName,
                        name = it.app.label,
                        screenTimeMs = it.screenTime,
                        opens = it.opens,
                    )
                },
            sessions =
                timeline
                    .flatMap { it.entries }
                    .map {
                        JsonSession(
                            packageName = it.app.packageName,
                            start = zone.format(it.range.start),
                            end = zone.format(it.range.end),
                            ongoing = it.ongoing,
                        )
                    },
        )
}

@Serializable
private data class JsonHeader(
    val generatedAt: String,
    val timeZone: String,
    val firstDay: String,
    val lastDay: String,
    val definitions: Map<String, String>,
)

@Serializable
private data class JsonDay(
    val date: String,
    val start: String,
    val end: String,
    val screenTimeMs: Long,
    val opens: Int,
    val unlocks: Int,
    val screenActivations: Int,
    val coverage: Float,
    val gaps: List<JsonGap>,
    val apps: List<JsonApp>,
    val sessions: List<JsonSession>,
)

@Serializable private data class JsonGap(val start: String, val end: String, val reason: String)

@Serializable
private data class JsonApp(
    val packageName: String,
    val name: String,
    val screenTimeMs: Long,
    val opens: Int,
)

@Serializable
private data class JsonSession(
    val packageName: String,
    val start: String,
    val end: String,
    val ongoing: Boolean,
)
