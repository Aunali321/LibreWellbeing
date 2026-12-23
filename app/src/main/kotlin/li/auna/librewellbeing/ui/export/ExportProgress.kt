package li.auna.librewellbeing.ui.export

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.components.Message

@Composable
internal fun WritingPanel(fraction: Float, onCancel: () -> Unit) {
    val progress by
        animateFloatAsState(fraction, WavyProgressIndicatorDefaults.ProgressAnimationSpec)
    GroupPanel(GroupEdges.Single) {
        Text(
            stringResource(R.string.exporting),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        Text(
            NumberFormat.getPercentInstance().format(fraction),
            style = MaterialTheme.typography.displayMedium,
        )
        LinearWavyProgressIndicator(
            progress = { progress },
            Modifier.fillMaxWidth().padding(vertical = 20.dp),
        )
        FilledTonalButton(onCancel, shapes = ButtonDefaults.shapes(), Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.cancel))
        }
    }
}

@Composable
internal fun FinishedMessage(sessions: Int, onStartOver: () -> Unit) {
    Message(
        icon = R.drawable.ic_check,
        title = stringResource(R.string.export_finished),
        text = pluralStringResource(R.plurals.exported_sessions, sessions, sessions),
    ) {
        StartOverButton(stringResource(R.string.export_again), onStartOver)
    }
}

@Composable
internal fun ExportFailedMessage(onStartOver: () -> Unit) {
    Message(
        icon = R.drawable.ic_error,
        title = stringResource(R.string.export_failed),
        text = stringResource(R.string.export_failed_text),
    ) {
        StartOverButton(stringResource(R.string.try_again), onStartOver)
    }
}

@Composable
private fun StartOverButton(text: String, onClick: () -> Unit) {
    Button(onClick, shapes = ButtonDefaults.shapes(), Modifier.padding(top = 8.dp)) { Text(text) }
}
