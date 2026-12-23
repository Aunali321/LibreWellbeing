package li.auna.librewellbeing.ui.format

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState

val LocalFormats = staticCompositionLocalOf<Formats> { error("No Formats provided") }

@Composable
fun rememberFormats(): Formats {
    val context = LocalContext.current
    val resources = LocalResources.current
    val configuration = LocalConfiguration.current
    // The 12/24 hour setting changes without a configuration change, only while the app is away.
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val is24Hour = remember(lifecycle) { DateFormat.is24HourFormat(context) }
    return remember(resources, configuration, is24Hour) {
        Formats(resources, configuration.locales[0], is24Hour)
    }
}
