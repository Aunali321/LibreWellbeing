package li.auna.librewellbeing.domain.model

import java.time.LocalTime

data class AppPreferences(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val recap: RecapSchedule = RecapSchedule(),
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class RecapSchedule(val enabled: Boolean = false, val time: LocalTime = LocalTime.of(20, 0))
