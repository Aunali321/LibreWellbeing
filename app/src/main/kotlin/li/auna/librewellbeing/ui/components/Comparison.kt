package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.ui.format.LocalFormats

private const val SECOND = 1_000L

@Composable
fun comparisonText(current: Long, previous: Long, length: PeriodLength, partial: Boolean): String {
    val reference =
        stringResource(
            when {
                length == PeriodLength.WEEK -> R.string.than_previous_week
                partial -> R.string.than_yesterday_so_far
                else -> R.string.than_day_before
            }
        )
    val change = current - previous
    val amount = LocalFormats.current.duration(abs(change))
    return when {
        abs(change) < SECOND -> stringResource(R.string.change_same, reference)
        change > 0 -> stringResource(R.string.change_more, amount, reference)
        else -> stringResource(R.string.change_less, amount, reference)
    }
}

@Composable
fun ChangeLabel(current: Long, previous: Long, color: Color = LocalContentColor.current) {
    val change = current - previous
    if (abs(change) < SECOND) return
    val formats = LocalFormats.current
    val more = change > 0
    val spoken =
        stringResource(
            if (more) R.string.change_more_spoken else R.string.change_less_spoken,
            formats.spokenDuration(abs(change)),
        )
    Row(
        Modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(if (more) R.drawable.ic_arrow_upward else R.drawable.ic_arrow_downward),
            contentDescription = null,
            Modifier.size(14.dp),
            tint = color,
        )
        Text(
            formats.duration(abs(change)),
            color = color,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
