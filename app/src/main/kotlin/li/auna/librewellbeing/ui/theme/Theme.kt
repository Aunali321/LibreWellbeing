package li.auna.librewellbeing.ui.theme

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun LibreWellbeingTheme(
    darkTheme: Boolean,
    dynamicColor: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    MaterialExpressiveTheme(
        colorScheme =
            when {
                dynamicColor && darkTheme -> dynamicDarkColorScheme(context)
                dynamicColor -> dynamicLightColorScheme(context)
                darkTheme -> darkScheme
                else -> lightScheme
            },
        motionScheme = MotionScheme.expressive(),
        typography = typography,
        content = content,
    )
}
