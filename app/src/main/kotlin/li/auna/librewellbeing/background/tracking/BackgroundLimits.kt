package li.auna.librewellbeing.background.tracking

import android.app.ActivityManager
import android.app.usage.UsageEvents.Event
import android.app.usage.UsageStatsManager
import android.app.usage.UsageStatsManager.STANDBY_BUCKET_RESTRICTED
import android.content.Context
import kotlin.time.Duration.Companion.days

class BackgroundLimits(context: Context, private val usage: UsageStatsManager) {
    private val activities = context.getSystemService(ActivityManager::class.java)

    fun apply() =
        activities.isBackgroundRestricted ||
            usage.appStandbyBucket >= STANDBY_BUCKET_RESTRICTED ||
            wasRestrictedLately()

    /** Opening the app lifts the restriction for a while, so the current bucket is not enough. */
    private fun wasRestrictedLately(): Boolean {
        val now = System.currentTimeMillis()
        val events = usage.queryEventsForSelf(now - 1.days.inWholeMilliseconds, now) ?: return false
        val event = Event()
        while (events.getNextEvent(event)) {
            if (
                event.eventType == Event.STANDBY_BUCKET_CHANGED &&
                    event.appStandbyBucket >= STANDBY_BUCKET_RESTRICTED
            )
                return true
        }
        return false
    }
}
