package li.auna.librewellbeing.data.export

import java.io.Writer
import li.auna.librewellbeing.domain.model.AppUsage
import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.domain.model.UsageReport

class CsvExport(private val writer: Writer) : ExportFile {
    private data class Row(
        val type: String,
        val day: String = "",
        val start: String = "",
        val end: String = "",
        val packageName: String = "",
        val app: String = "",
        val screenTime: Long? = null,
        val opens: Int? = null,
        val unlocks: Int? = null,
        val screenActivations: Int? = null,
        val coverage: Float? = null,
        val note: String = "",
    )

    override fun begin(about: ExportAbout) {
        writeCells(COLUMNS)
        write(Row("export", note = "version $EXPORT_VERSION"))
        write(Row("export", note = "generated ${about.generatedAt}, time zone ${about.zone}"))
        write(Row("export", start = about.firstDay, end = about.lastDay))
        about.definitions.forEach { write(Row("definition", note = "${it.metric}: ${it.meaning}")) }
    }

    override fun write(day: UsageReport) {
        val date = day.period.firstDay.toString()
        write(
            Row(
                type = "day",
                day = date,
                start = day.zone.format(day.elapsed.start),
                end = day.zone.format(day.elapsed.end),
                screenTime = day.screenTime,
                opens = day.opens,
                unlocks = day.unlocks,
                screenActivations = day.screenActivations,
                coverage = day.coverage.fraction,
            )
        )
        day.apps.forEach { write(row(date, it)) }
        day.timeline.flatMap { it.entries }.forEach { write(row(date, it, day)) }
        day.coverage.gaps.forEach { write(row(date, it, day)) }
    }

    override fun end() = writer.flush()

    private fun row(date: String, usage: AppUsage) =
        Row(
            type = "app",
            day = date,
            packageName = usage.app.packageName,
            app = usage.app.label,
            screenTime = usage.screenTime,
            opens = usage.opens,
        )

    private fun row(date: String, entry: TimelineEntry, day: UsageReport) =
        Row(
            type = "session",
            day = date,
            start = day.zone.format(entry.range.start),
            end = day.zone.format(entry.range.end),
            packageName = entry.app.packageName,
            app = entry.app.label,
            note = if (entry.ongoing) "ongoing" else "",
        )

    private fun row(date: String, gap: CoverageGap, day: UsageReport) =
        Row(
            type = "gap",
            day = date,
            start = day.zone.format(gap.range.start),
            end = day.zone.format(gap.range.end),
            note = gap.reason.name.lowercase(),
        )

    private fun write(row: Row) =
        writeCells(
            listOf(
                row.type,
                row.day,
                row.start,
                row.end,
                row.packageName,
                row.app,
                row.screenTime,
                row.opens,
                row.unlocks,
                row.screenActivations,
                row.coverage,
                row.note,
            )
        )

    private fun writeCells(cells: List<Any?>) {
        writer.append(cells.joinToString(",", postfix = "\r\n") { quote(it?.toString().orEmpty()) })
    }

    /** Spreadsheets run a cell as a formula when it starts with one of these characters. */
    private fun quote(cell: String): String {
        val inert = if (cell.trimStart().firstOrNull() in FORMULA_STARTS) "'$cell" else cell
        return "\"${inert.replace("\"", "\"\"")}\""
    }

    private companion object {
        val FORMULA_STARTS = setOf('=', '+', '-', '@', '\t', '\r')

        val COLUMNS =
            listOf(
                "row_type",
                "day",
                "start",
                "end",
                "package",
                "app",
                "screen_time_ms",
                "opens",
                "unlocks",
                "screen_activations",
                "coverage",
                "note",
            )
    }
}
