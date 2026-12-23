package li.auna.librewellbeing.ui.export

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.ExportFormat
import li.auna.librewellbeing.ui.components.DetailPage
import li.auna.librewellbeing.ui.components.GroupedList
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExportRoute(onBack: () -> Unit, viewModel: ExportViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val contract = remember(state.format) { CreateDocument(state.format.mimeType) }
    val create =
        rememberLauncherForActivityResult(contract) { uri ->
            uri?.let { viewModel.export(it.toString()) }
        }
    ExportScreen(
        state = state,
        onBack = onBack,
        onRange = viewModel::select,
        onFormat = viewModel::select,
        onSave = { create.launch(state.fileName(LocalDate.now())) },
        onCancel = viewModel::cancel,
        onStartOver = viewModel::startOver,
    )
}

@Composable
fun ExportScreen(
    state: ExportState,
    onBack: () -> Unit,
    onRange: (ExportRange) -> Unit,
    onFormat: (ExportFormat) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onStartOver: () -> Unit,
) {
    DetailPage(stringResource(R.string.export), onBack = onBack) { padding ->
        GroupedList(contentPadding = padding) {
            when (val step = state.step) {
                ExportStep.Choosing -> {
                    item("range") { RangePanel(state.range, onRange) }
                    item("format") { FormatPanel(state.format, onFormat) }
                    item("save") { Column { SaveButton(onSave) } }
                }
                is ExportStep.Writing -> item("writing") { WritingPanel(step.fraction, onCancel) }
                is ExportStep.Finished ->
                    item("finished") { FinishedMessage(step.sessions, onStartOver) }
                ExportStep.Failed -> item("failed") { ExportFailedMessage(onStartOver) }
            }
        }
    }
}

@Composable
private fun SaveButton(onSave: () -> Unit) {
    val height = ButtonDefaults.MediumContainerHeight
    Button(
        onClick = onSave,
        shapes = ButtonDefaults.shapesFor(height),
        modifier = Modifier.padding(top = 22.dp).fillMaxWidth().heightIn(min = height),
        contentPadding = ButtonDefaults.contentPaddingFor(height),
    ) {
        Text(stringResource(R.string.choose_location), style = MaterialTheme.typography.titleMedium)
    }
    Text(
        stringResource(R.string.export_note),
        Modifier.padding(horizontal = 4.dp, vertical = 14.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

private fun ExportState.fileName(today: LocalDate): String =
    with(request(today)) { "librewellbeing-$firstDay-$lastDay.${format.extension}" }
