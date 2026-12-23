package li.auna.librewellbeing.domain.tracking

import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.GapReason
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.tracking.EventKind.APP_EXCLUDED
import li.auna.librewellbeing.domain.tracking.EventKind.CLOCK_CHANGED
import li.auna.librewellbeing.domain.tracking.EventKind.CLOCK_SETTLED
import li.auna.librewellbeing.domain.tracking.EventKind.CONTINUED
import li.auna.librewellbeing.domain.tracking.EventKind.HISTORY_LOST
import li.auna.librewellbeing.domain.tracking.EventKind.HISTORY_RESTORED
import li.auna.librewellbeing.domain.tracking.EventKind.KEYGUARD_HIDDEN
import li.auna.librewellbeing.domain.tracking.EventKind.KEYGUARD_SHOWN
import li.auna.librewellbeing.domain.tracking.EventKind.PAUSED
import li.auna.librewellbeing.domain.tracking.EventKind.RESUMED
import li.auna.librewellbeing.domain.tracking.EventKind.SCREEN_OFF
import li.auna.librewellbeing.domain.tracking.EventKind.SCREEN_ON
import li.auna.librewellbeing.domain.tracking.EventKind.SHUTDOWN
import li.auna.librewellbeing.domain.tracking.EventKind.STARTUP
import li.auna.librewellbeing.domain.tracking.EventKind.STOPPED
import li.auna.librewellbeing.domain.tracking.EventKind.TRACKING_PAUSED
import li.auna.librewellbeing.domain.tracking.EventKind.TRACKING_RESUMED

/**
 * Derives usage from events in chronological order. An app is in use exactly while it has a resumed
 * activity and the gate is open. Both are followed independently because Android may report a
 * resume before the screen or keyguard event that belongs to it.
 */
class UsageTracker(initial: TrackerState = TrackerState()) {
    private var gate = initial.gate
    private val activities = ResumedActivities(initial.activities)
    private val sessions = SessionLedger(initial)
    private val openGaps = initial.openGaps.toMutableMap()
    private val moments = mutableListOf<DeviceMoment>()
    private val gaps = mutableListOf<CoverageGap>()

    fun accept(event: TrackingEvent) {
        val at = event.at
        when (event.kind) {
            RESUMED -> {
                sessions.interruptAllBut(event.packageName)
                activities.accept(event)
            }
            CONTINUED,
            PAUSED,
            STOPPED -> activities.accept(event)
            SCREEN_ON -> turnScreenOn(at)
            SCREEN_OFF -> turnScreenOff(at)
            KEYGUARD_SHOWN -> gate = gate.copy(keyguardShown = true)
            KEYGUARD_HIDDEN -> hideKeyguard(at)
            SHUTDOWN,
            STARTUP -> reset(at)
            TRACKING_PAUSED -> pauseTracking(at)
            TRACKING_RESUMED -> resumeTracking(at)
            APP_EXCLUDED -> activities.forgetPackage(event.packageName)
            HISTORY_LOST -> loseTrack(GapReason.COLLECTION_INTERRUPTED, at)
            HISTORY_RESTORED -> endGap(GapReason.COLLECTION_INTERRUPTED, at)
            CLOCK_CHANGED -> loseTrack(GapReason.CLOCK_CHANGED, at)
            CLOCK_SETTLED -> endGap(GapReason.CLOCK_CHANGED, at)
        }
        updateSessions(at)
        if (event.kind == APP_EXCLUDED) sessions.forgetEnded(event.packageName)
    }

    fun result(through: Long) =
        TrackedUsage(
            state =
                TrackerState(
                    gate = gate,
                    activities = activities.all,
                    open = sessions.openSessions,
                    ended = sessions.endedSessions,
                    openGaps = openGaps.toMap(),
                ),
            intervals = sessions.intervals(through),
            moments = moments.toList(),
            gaps = gaps + openGaps.mapNotNull { (reason, start) -> gap(reason, start, through) },
        )

    private fun turnScreenOn(at: Long) {
        if (gate.screenOn != true) recordMoment(MomentKind.SCREEN_ACTIVATION, at)
        gate.darkSince
            ?.takeIf { at - it > SLEEP_SETTLE }
            ?.let { activities.forgetResumedBefore(it) }
        gate = gate.copy(screenOn = true, darkSince = null)
    }

    private fun turnScreenOff(at: Long) {
        activities.forgetPaused()
        gate = gate.copy(screenOn = false, darkSince = gate.darkSince ?: at)
    }

    private fun hideKeyguard(at: Long) {
        if (gate.keyguardShown != false) recordMoment(MomentKind.UNLOCK, at)
        gate = gate.copy(keyguardShown = false)
    }

    private fun pauseTracking(at: Long) {
        activities.clear()
        gate = gate.copy(trackingPaused = true)
        openGaps.putIfAbsent(GapReason.TRACKING_PAUSED, at)
    }

    private fun resumeTracking(at: Long) {
        gate = gate.copy(trackingPaused = false)
        endGap(GapReason.TRACKING_PAUSED, at)
    }

    private fun loseTrack(reason: GapReason, at: Long) {
        reset(at)
        openGaps.putIfAbsent(reason, at)
    }

    private fun reset(at: Long) {
        updateSessions(at, inUse = emptySet())
        activities.clear()
        sessions.forgetEnded()
        gate = Gate(trackingPaused = gate.trackingPaused)
    }

    private fun updateSessions(at: Long, inUse: Set<String> = packagesInUse()) {
        sessions.update(inUse, at, gate.trackingPaused)
        if (!gate.awake) sessions.forgetEnded()
    }

    private fun packagesInUse() =
        if (gate.open) activities.resumed.mapTo(mutableSetOf()) { it.packageName } else emptySet()

    private fun recordMoment(kind: MomentKind, at: Long) {
        if (!gate.trackingPaused) moments += DeviceMoment(at, kind)
    }

    private fun endGap(reason: GapReason, at: Long) {
        openGaps.remove(reason)?.let { start -> gap(reason, start, at)?.let(gaps::add) }
    }

    private fun gap(reason: GapReason, start: Long, end: Long) =
        if (start < end) CoverageGap(TimeRange(start, end), reason) else null

    companion object {
        private const val SLEEP_SETTLE = 5_000L
    }
}
