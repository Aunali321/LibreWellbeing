package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import li.auna.librewellbeing.ui.format.LocalFormats

private const val NumberMarks = ".,"

@Composable
fun HeroDuration(millis: Long, modifier: Modifier = Modifier) {
    val formats = LocalFormats.current
    val spoken = formats.spokenDuration(millis)
    HeroText(
        quietUnits(formats.duration(millis)),
        modifier.semantics { contentDescription = spoken },
    )
}

@Composable
fun RowDuration(millis: Long, style: TextStyle = MaterialTheme.typography.titleMedium) {
    val formats = LocalFormats.current
    val spoken = formats.spokenDuration(millis)
    Text(
        formats.duration(millis),
        Modifier.widthIn(min = with(LocalDensity.current) { 64.sp.toDp() }).semantics {
            contentDescription = spoken
        },
        color = MaterialTheme.colorScheme.onSurface,
        style = style,
        textAlign = TextAlign.End,
        maxLines = 1,
    )
}

@Composable
fun HeroText(text: AnnotatedString, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.displayLarge
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = LocalContentColor.current),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 32.sp, maxFontSize = style.fontSize),
    )
}

fun quietUnits(amount: String): AnnotatedString = buildAnnotatedString {
    amount.forEach { character ->
        if (character.isDigit() || character in NumberMarks) append(character)
        else withStyle(SpanStyle(fontSize = 0.6.em)) { append(character) }
    }
}
