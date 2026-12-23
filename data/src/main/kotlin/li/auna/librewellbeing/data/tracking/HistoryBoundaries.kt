package li.auna.librewellbeing.data.tracking

import li.auna.librewellbeing.domain.tracking.ActivityRecord
import li.auna.librewellbeing.domain.tracking.EventKind
import li.auna.librewellbeing.domain.tracking.TrackingEvent

private const val BEFORE_ANDROID_EVENTS = -1
private const val BEFORE_CONTINUED_USE = -2

fun boundary(kind: EventKind, at: Long) =
    TrackingEvent(at = at, kind = kind, order = BEFORE_CONTINUED_USE)

fun continuedUse(open: ActivityRecord, at: Long) =
    List(open.resumed) { ordinal ->
        TrackingEvent(
            at = at,
            kind = EventKind.CONTINUED,
            packageName = open.packageName,
            activity = open.activity,
            order = BEFORE_ANDROID_EVENTS,
            ordinal = ordinal,
        )
    }

fun lossOf(from: Long, until: Long) =
    listOf(boundary(EventKind.HISTORY_LOST, from), boundary(EventKind.HISTORY_RESTORED, until))

/**
 * After a power loss Android forgets what it had not written yet and dates the shutdown to its last
 * write. A startup without a shutdown since [collectedUntil] therefore hides an unknown stretch.
 */
fun powerLoss(collectedUntil: Long, events: List<TrackingEvent>): List<TrackingEvent> {
    val recent = events.filter { it.at >= collectedUntil }
    val startup = recent.firstOrNull { it.kind == EventKind.STARTUP } ?: return emptyList()
    val shutdownKnown = recent.any { it.kind == EventKind.SHUTDOWN && it.at <= startup.at }
    return if (shutdownKnown) emptyList() else lossOf(collectedUntil, startup.at)
}
