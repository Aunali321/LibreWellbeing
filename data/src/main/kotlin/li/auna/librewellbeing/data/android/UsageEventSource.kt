package li.auna.librewellbeing.data.android

import android.app.usage.UsageEvents
import android.app.usage.UsageEvents.Event
import android.app.usage.UsageEventsQuery
import android.app.usage.UsageStatsManager
import android.content.pm.PackageManager
import android.os.Build
import li.auna.librewellbeing.domain.tracking.EventKind
import li.auna.librewellbeing.domain.tracking.TrackingEvent

class UsageEventSource(
    private val manager: UsageStatsManager,
    private val packages: PackageManager,
    private val access: DeviceAccess,
) {
    fun read(from: Long, until: Long): List<TrackingEvent>? {
        if (!access.canReadUsage()) return null
        return query(from, until)?.let(::normalize)
    }

    private fun query(from: Long, until: Long): UsageEvents? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM)
            manager.queryEvents(
                UsageEventsQuery.Builder(from, until)
                    .setEventTypes(*KINDS.keys.toIntArray())
                    .build()
            )
        else manager.queryEvents(from, until)

    private fun normalize(events: UsageEvents): List<TrackingEvent> {
        val nonApps = NonAppActivities(packages)
        val instant = mutableListOf<TrackingEvent>()
        return buildList {
            val event = Event()
            while (events.getNextEvent(event)) {
                val kind = KINDS[event.eventType] ?: continue
                if (instant.lastOrNull()?.at != event.timeStamp) instant.clear()
                val next = event.toTrackingEvent(kind, nonApps).copy(order = instant.size)
                val ordinal = instant.count { it.isSameAs(next) }
                instant += next
                add(next.copy(ordinal = ordinal))
            }
        }
    }

    private fun Event.toTrackingEvent(kind: EventKind, nonApps: NonAppActivities): TrackingEvent {
        val app = packageName.orEmpty()
        val activity = className.orEmpty()
        return if (kind !in ACTIVITY_KINDS || nonApps.contains(app, activity))
            TrackingEvent(timeStamp, kind)
        else TrackingEvent(timeStamp, kind, app, activityKey(app, activity))
    }

    private fun TrackingEvent.isSameAs(other: TrackingEvent) =
        kind == other.kind && packageName == other.packageName && activity == other.activity

    private companion object {
        val ACTIVITY_KINDS = setOf(EventKind.RESUMED, EventKind.PAUSED, EventKind.STOPPED)

        val KINDS =
            mapOf(
                Event.ACTIVITY_RESUMED to EventKind.RESUMED,
                Event.ACTIVITY_PAUSED to EventKind.PAUSED,
                Event.ACTIVITY_STOPPED to EventKind.STOPPED,
                Event.SCREEN_INTERACTIVE to EventKind.SCREEN_ON,
                Event.SCREEN_NON_INTERACTIVE to EventKind.SCREEN_OFF,
                Event.KEYGUARD_SHOWN to EventKind.KEYGUARD_SHOWN,
                Event.KEYGUARD_HIDDEN to EventKind.KEYGUARD_HIDDEN,
                Event.DEVICE_SHUTDOWN to EventKind.SHUTDOWN,
                Event.DEVICE_STARTUP to EventKind.STARTUP,
            )
    }
}
