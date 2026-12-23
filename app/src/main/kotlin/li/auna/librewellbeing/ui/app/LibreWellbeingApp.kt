package li.auna.librewellbeing.ui.app

import android.app.UiModeManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import li.auna.librewellbeing.domain.model.ThemeMode
import li.auna.librewellbeing.ui.components.LocalAppIcons
import li.auna.librewellbeing.ui.format.LocalFormats
import li.auna.librewellbeing.ui.format.rememberFormats
import li.auna.librewellbeing.ui.navigation.AppNavigation
import li.auna.librewellbeing.ui.setup.SetupScreen
import li.auna.librewellbeing.ui.system.ReturnWhenUsageAccessGranted
import li.auna.librewellbeing.ui.theme.LibreWellbeingTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun LibreWellbeingApp(viewModel: AppViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    ApplyNightMode(current.preferences.theme)
    LibreWellbeingTheme(isSystemInDarkTheme(), current.preferences.dynamicColor) {
        CompositionLocalProvider(
            LocalFormats provides rememberFormats(),
            LocalAppIcons provides koinInject(),
        ) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
                if (current.accessMissing) ReturnWhenUsageAccessGranted()
                if (current.firstRun) SetupScreen() else AppNavigation()
            }
        }
    }
}

/** Android keeps this choice, so the splash screen and system bars follow it on the next start. */
@Composable
private fun ApplyNightMode(theme: ThemeMode) {
    val context = LocalContext.current
    LaunchedEffect(theme) {
        context
            .getSystemService(UiModeManager::class.java)
            .setApplicationNightMode(
                when (theme) {
                    ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                    ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                    ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
                }
            )
    }
}
