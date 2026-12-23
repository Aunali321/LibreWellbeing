package li.auna.librewellbeing.background.recap

import android.content.res.Resources
import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Duration.Companion.milliseconds
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.UsageReport

class RecapText(private val resources: Resources, private val report: UsageReport) {
    private val locale = resources.configuration.locales[0]
    private val durations = MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.SHORT)

    fun title(today: LocalDate): String {
        val day = report.period.firstDay
        val duration = format(report.screenTime)
        return when (day) {
            today -> resources.getString(R.string.recap_title_today, duration)
            today.minusDays(1) -> resources.getString(R.string.recap_title_yesterday, duration)
            else -> {
                val date = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
                resources.getString(R.string.recap_title_day, date.format(day), duration)
            }
        }
    }

    fun body(): String =
        listOfNotNull(
                resources.getQuantityString(R.plurals.recap_opens, report.opens, report.opens),
                report.apps.firstOrNull()?.let {
                    resources.getString(
                        R.string.recap_most_used,
                        it.app.label,
                        format(it.screenTime),
                    )
                },
                resources.getString(R.string.recap_partial).takeUnless { report.coverage.complete },
            )
            .joinToString(" ")

    private fun format(milliseconds: Long): String =
        milliseconds.milliseconds.toComponents { hours, minutes, _, _ ->
            val measures =
                listOfNotNull(
                    Measure(hours, MeasureUnit.HOUR).takeIf { hours > 0 },
                    Measure(minutes, MeasureUnit.MINUTE).takeIf { hours == 0L || minutes > 0 },
                )
            durations.formatMeasures(*measures.toTypedArray())
        }
}
