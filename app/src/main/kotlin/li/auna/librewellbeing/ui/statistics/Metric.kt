package li.auna.librewellbeing.ui.statistics

import androidx.annotation.StringRes
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppUsage
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.ui.components.chart.BarUnit
import li.auna.librewellbeing.ui.format.Formats

enum class Metric(@StringRes val label: Int, val unit: BarUnit) {
    USAGE(R.string.usage, BarUnit.DURATION),
    OPENS(R.string.app_opens, BarUnit.COUNT),
    UNLOCKS(R.string.unlocks, BarUnit.COUNT),
}

fun UsageReport.amount(metric: Metric): Long =
    when (metric) {
        Metric.USAGE -> screenTime
        Metric.OPENS -> opens.toLong()
        Metric.UNLOCKS -> unlocks.toLong()
    }

fun AppUsage.amount(metric: Metric): Long? =
    when (metric) {
        Metric.USAGE -> screenTime
        Metric.OPENS -> opens.toLong()
        Metric.UNLOCKS -> null
    }

fun Formats.amount(value: Long, metric: Metric): String =
    when (metric.unit) {
        BarUnit.DURATION -> duration(value)
        BarUnit.COUNT -> count(value)
    }

fun Formats.spokenAmount(value: Long, metric: Metric): String =
    when (metric.unit) {
        BarUnit.DURATION -> spokenDuration(value)
        BarUnit.COUNT -> count(value)
    }
