package li.auna.librewellbeing.background.recap

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import li.auna.librewellbeing.domain.model.RecapSchedule
import li.auna.librewellbeing.domain.repository.PreferencesRepository

class RecapScheduler(private val context: Context, preferences: PreferencesRepository) {
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val settings = preferences.preferences.map { it.recap }.distinctUntilChanged()

    suspend fun followSettings() = settings.collect(::schedule)

    suspend fun schedule() = schedule(settings.first())

    private fun schedule(recap: RecapSchedule) {
        if (recap.enabled) {
            val plan = RecapPlan.next(ZonedDateTime.now(), recap.time)
            alarms.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                plan.at.toInstant().toEpochMilli(),
                alarm(plan.day),
            )
        } else alarms.cancel(alarm(LocalDate.now()))
    }

    private fun alarm(day: LocalDate) =
        PendingIntent.getBroadcast(
            context,
            REQUEST,
            RecapReceiver.intent(context, day),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    private companion object {
        const val REQUEST = 2
    }
}
