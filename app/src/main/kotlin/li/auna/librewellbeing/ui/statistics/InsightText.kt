@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package li.auna.librewellbeing.ui.statistics

import androidx.annotation.DrawableRes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.graphics.shapes.RoundedPolygon
import java.time.Instant
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.Insight
import li.auna.librewellbeing.ui.format.LocalFormats

data class InsightText(
    @DrawableRes val icon: Int,
    val shape: RoundedPolygon,
    val label: String,
    val figure: String,
    val text: String,
)

@Composable
fun insightText(insight: Insight, zone: ZoneId): InsightText =
    when (insight) {
        is Insight.LongestSession -> longestSession(insight, zone)
        is Insight.MostOpened -> mostOpened(insight)
        is Insight.PeakHour -> peakHour(insight)
        is Insight.LateNight -> lateNight(insight)
    }

@Composable
private fun longestSession(insight: Insight.LongestSession, zone: ZoneId): InsightText {
    val formats = LocalFormats.current
    val range = insight.session.range
    val day = Instant.ofEpochMilli(range.start).atZone(zone).toLocalDate()
    return InsightText(
        icon = R.drawable.ic_timelapse,
        shape = MaterialShapes.Cookie9Sided,
        label = stringResource(R.string.longest_session),
        figure = formats.duration(range.duration),
        text =
            stringResource(
                R.string.longest_session_text,
                insight.session.app.label,
                formats.date(day),
                formats.exactTime(range.start, zone),
            ),
    )
}

@Composable
private fun mostOpened(insight: Insight.MostOpened) =
    InsightText(
        icon = R.drawable.ic_touch_app,
        shape = MaterialShapes.Clover4Leaf,
        label = stringResource(R.string.most_opened),
        figure = insight.app.label,
        text =
            pluralStringResource(R.plurals.opens_per_day, insight.opensPerDay, insight.opensPerDay),
    )

@Composable
private fun peakHour(insight: Insight.PeakHour): InsightText {
    val formats = LocalFormats.current
    return InsightText(
        icon = R.drawable.ic_schedule,
        shape = MaterialShapes.Sunny,
        label = stringResource(R.string.peak_hour),
        figure = formats.hourRange(insight.hour),
        text = stringResource(R.string.peak_hour_text, formats.duration(insight.average)),
    )
}

@Composable
private fun lateNight(insight: Insight.LateNight) =
    InsightText(
        icon = R.drawable.ic_bedtime,
        shape = MaterialShapes.Cookie6Sided,
        label = stringResource(R.string.late_night),
        figure = pluralStringResource(R.plurals.nights, insight.nights, insight.nights),
        text =
            stringResource(R.string.late_night_text, LocalFormats.current.duration(insight.average)),
    )
