package li.auna.librewellbeing.ui.system

import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import li.auna.librewellbeing.R

private enum class Explanation {
    ASK_AGAIN,
    OPEN_SETTINGS,
}

@Composable
fun permissionGate(permission: String, rationale: String, onGranted: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val activity = checkNotNull(LocalActivity.current)
    var explanation by rememberSaveable { mutableStateOf<Explanation?>(null) }
    val request =
        rememberLauncherForActivityResult(RequestPermission()) { granted ->
            when {
                granted -> onGranted()
                !activity.shouldShowRequestPermissionRationale(permission) ->
                    explanation = Explanation.OPEN_SETTINGS
            }
        }
    explanation?.let { current ->
        RationaleDialog(
            text = rationale,
            confirm =
                when (current) {
                    Explanation.ASK_AGAIN -> stringResource(R.string.next)
                    Explanation.OPEN_SETTINGS -> stringResource(R.string.open_settings)
                },
            onDismiss = { explanation = null },
            onConfirm = {
                explanation = null
                when (current) {
                    Explanation.ASK_AGAIN -> request.launch(permission)
                    Explanation.OPEN_SETTINGS -> context.openAppSettings()
                }
            },
        )
    }
    return {
        when {
            context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED ->
                onGranted()
            activity.shouldShowRequestPermissionRationale(permission) ->
                explanation = Explanation.ASK_AGAIN
            else -> request.launch(permission)
        }
    }
}

@Composable
private fun RationaleDialog(
    text: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.permission_needed)) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onConfirm, shapes = ButtonDefaults.shapes()) { Text(confirm) }
        },
        dismissButton = {
            TextButton(onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.not_now))
            }
        },
    )
}
